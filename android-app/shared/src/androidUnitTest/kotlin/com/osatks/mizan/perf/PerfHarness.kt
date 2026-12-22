package com.osatks.mizan.perf

import com.osatks.mizan.TestAssets
import com.osatks.mizan.adhkar.Adhkar
import com.osatks.mizan.content.Sha256
import com.osatks.mizan.core.Hijri
import com.osatks.mizan.core.Place
import com.osatks.mizan.core.PrayTimes
import com.osatks.mizan.core.Search
import com.osatks.mizan.core.plusDays
import com.osatks.mizan.hadith.Hadiths
import com.osatks.mizan.i18n.Lang
import com.osatks.mizan.i18n.pack.Json
import com.osatks.mizan.i18n.pack.LangPack
import com.osatks.mizan.quran.AyahIndexText
import com.osatks.mizan.quran.Madinah
import com.osatks.mizan.quran.QuranData
import com.osatks.mizan.quran.ayahOfDay
import com.osatks.mizan.widget.AdhkarClock
import com.osatks.mizan.widget.WidgetData
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.junit.Ignore
import org.junit.Test
import java.io.File

/**
 * قياس أزمنة المسارات الثقيلة على JVM (تهيئة ثم وسيط التكرارات)، للمقارنة قبل التغيير وبعده لا لأرقام مطلقة:
 * الهاتف أبطأ مرات. متوقف افتراضياً (@Ignore)؛ يُشغَّل بحذفها، أو مباشرة من مجلد shared:
 *   java -cp <مسار اختبارات :shared> com.osatks.mizan.perf.PerfHarness
 * وبالوسيط ‎-Xint يقيس المفسِّر وحده، وهو أقرب إلى أول تشغيل قبل أن يُترجم الكود. لا يستعمل إلا ما في النسخ السابقة أيضاً.
 */
@Ignore("قياس يدوي")
class PerfHarness {
    companion object {
        @JvmStatic fun main(args: Array<String>) = PerfHarness().all()
    }

    private val interpreted = java.lang.management.ManagementFactory.getRuntimeMXBean().inputArguments.any { it == "-Xint" }
    private val out = StringBuilder()

    /** يمحو ما حفظه كائن في الذاكرة حتى يُقاس الطلب الأول */
    private fun forget(o: Any, vararg fields: String) = fields.forEach { n ->
        val f = runCatching { o.javaClass.getDeclaredField(n) }.getOrNull() ?: return@forEach
        f.isAccessible = true
        val v = f.get(o)
        if (v is com.osatks.mizan.platform.SyncMap<*, *>) v.clear() else f.set(o, null)
    }

    private fun bench(name: String, repeats: Int = 21, before: () -> Unit = {}, block: () -> Any?) {
        var sink = 0
        val warm = if (interpreted) 1 else 60
        val limit = System.nanoTime() + 4_000_000_000L
        for (i in 0 until warm) { before(); sink += block().hashCode(); if (System.nanoTime() > limit) break }
        val n = if (interpreted) 5 else repeats
        val times = LongArray(n) { before(); val t = System.nanoTime(); sink += block().hashCode(); System.nanoTime() - t }
        times.sort()
        val line = "%-46s median %10.3f ms   min %10.3f ms".format(java.util.Locale.ROOT, name, times[n / 2] / 1e6, times[0] / 1e6)
        println(line); out.append(line).append('\n')
        if (sink == 42) println("·")
    }

    @Test
    fun all() = runBlocking {
        QuranData.open = { TestAssets.read(it) }
        Hadiths.open = { TestAssets.read(it) }
        Adhkar.open = { TestAssets.read(it) }
        Madinah.open = { TestAssets.read(it) }
        fun bytes(p: String) = TestAssets.read(p)!!
        fun text(p: String) = bytes(p).decodeToString()

        // المصحف والبحث
        val uthmaniBytes = bytes(QuranData.UTHMANI)
        val cleanBytes = bytes(QuranData.CLEAN)
        val uthmani = QuranData.parse(uthmaniBytes)
        val clean = QuranData.parse(cleanBytes)
        bench("QuranData.parse uthmani (1.4 MB)") { QuranData.parse(uthmaniBytes).size }
        bench("QuranData.parse clean (0.8 MB)") { QuranData.parse(cleanBytes).size }
        bench("Search.normalize 6236 clean ayahs") { clean.sumOf { Search.normalize(it).length } }
        bench("Search.normalize 6236 uthmani ayahs") { uthmani.sumOf { Search.normalize(it).length } }
        val en = QuranData.parse(bytes("tafsir/en.sahih.txt"))
        bench("Search.normalize 6236 English ayahs") { en.sumOf { Search.normalize(it).length } }
        val day = LocalDate(2026, 12, 22)
        var n = 0
        // نص جديد في كل مرة: أول طلب بعد التشغيل
        var fresh = uthmani
        bench("ayahOfDay, first request", before = { fresh = uthmani.copyOf() }) { ayahOfDay(fresh, day) }
        bench("ayahOfDay, 7 days (widgets)", before = { fresh = uthmani.copyOf() }) { (0 until 7).sumOf { ayahOfDay(fresh, day.plusDays(it)) } }
        bench("AyahIndexText keywords+alternates, 1000 ayahs") {
            (0 until 1000).sumOf { AyahIndexText.keywords(clean[it], uthmani[it]).size + AyahIndexText.alternates(clean[it], uthmani[it]).size }
        }

        // JSON
        for (p in listOf("hadith/ar.json", "hadith/en.json", "adhkar/adhkar.json", "adhkar/en.json", "lang/kk.json")) {
            val t = text(p)
            bench("Json.obj $p (${t.length / 1000}k chars)") { Json.obj(t).size }
        }
        val kk = bytes("lang/kk.json"); val uz = bytes("lang/uz.json")
        bench("startup: language packs kk + uz") { LangPack.parse(kk.decodeToString()).version + LangPack.parse(uz.decodeToString()).version }
        val files = arrayOf("files", "order")
        bench("Home: hadith of the day (ar), first request", before = { forget(Hadiths, *files) }) { Hadiths.forDay(day, "ar")!!.ar.title }
        bench("Home: hadith of the day (en), first request", before = { forget(Hadiths, *files) }) { Hadiths.forDay(day, "en")!!.tr!!.title }
        val now = LocalDateTime(2026, 12, 22, 7, 0)
        val place = Place.of(PrayTimes.CITIES[1])
        fun times(d: LocalDate) = PrayTimes.compute(d, place.lat, place.lng, place.tz, "makkah", false, 0)
        for (lang in listOf(Lang.AR, Lang.EN)) {
            bench("Home: title of the time's adhkar (${lang.code}), first request", before = { forget(Adhkar, "cached", "titles"); Adhkar.clearTranslations() }) {
                val w = AdhkarClock.at(now, ::times, { Hijri.toHijri(it) })
                WidgetData.title(w, lang, com.osatks.mizan.widget.WidgetText.of(lang.code), Adhkar.tr(lang))
            }
        }
        bench("Adhkar.sections, first request", before = { forget(Adhkar, "cached") }) { Adhkar.sections().size }

        // المواقيت
        bench("PrayTimes.compute, 365 different days") { (0 until 365).sumOf { times(day.plusDays(it + (n++ % 7) * 400)).fajr } }
        bench("one second of Home: next prayer + today, x1000") { (0 until 1000).sumOf { times(day).fajr + times(day.plusDays(it % 2)).isha } }
        bench("AdhkarClock.range, 8 days") { AdhkarClock.range(day, 8, ::times) { Hijri.toHijri(it) }.size }

        // مصحف المدينة، والبصمة، ولقطة الأدوات في iOS
        bench("Madinah.lines, 604 pages", before = { forget(Madinah, "pages") }) { (1..604).sumOf { Madinah.lines(it).size } }
        bench("Sha256, 1.4 MB") { Sha256.hex(uthmaniBytes) }
        var snap: Map<String, Any?> = emptyMap()
        fun snapshot() = runBlocking {
            WidgetData.snapshot(7, now, Lang.EN, place, "makkah", false, false, "emerald", "system", com.osatks.mizan.core.IQAMA_DEFAULT)
        }
        QuranData.uthmani(); QuranData.source("en.sahih")
        bench("iOS widget snapshot, texts loaded") { snapshot().also { snap = it }.size }
        bench("Json.write snapshot") { Json.write(snap).length }

        System.getProperty("perf.out")?.let { File(it).writeText(out.toString()) }
        Unit
    }
}
