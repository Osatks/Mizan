package com.osatks.mizan

import com.osatks.mizan.adhkar.Adhkar
import com.osatks.mizan.core.Hijri
import com.osatks.mizan.core.PrayTimes
import com.osatks.mizan.core.Search
import com.osatks.mizan.core.plusDays
import com.osatks.mizan.core.toEpochDay
import com.osatks.mizan.hadith.Hadiths
import com.osatks.mizan.i18n.Lang
import com.osatks.mizan.i18n.pack.Json
import com.osatks.mizan.i18n.pack.LangPack
import com.osatks.mizan.perf.Reference
import com.osatks.mizan.quran.AyahIndexText
import com.osatks.mizan.quran.Madinah
import com.osatks.mizan.quran.QuranData
import com.osatks.mizan.quran.Sources
import com.osatks.mizan.quran.ayahOfDay
import com.osatks.mizan.widget.WidgetData
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

/** المسارات التي سُرّعت تعطي النتيجة نفسها على البيانات الحقيقية كلها، مقارنةً بالتنفيذ السابق ([Reference]) */
class FastPathsTest {
    @Before
    fun setUp() {
        TestPacks.load()
        QuranData.open = { TestAssets.read(it) }
        Hadiths.open = { TestAssets.read(it) }
        Adhkar.open = { TestAssets.read(it) }
        Madinah.open = { TestAssets.read(it) }
    }

    /** نصوص المصحف والتفاسير والترجمات كلها (بكل اللغات) */
    private val texts: List<String> get() =
        listOf(QuranData.UTHMANI, QuranData.CLEAN) + TestAssets.list("tafsir").filter { it.endsWith(".txt") }.map { "tafsir/$it" }

    @Test
    fun ayahsParseTheSame() {
        assertTrue(texts.size >= 15)
        for (p in texts) TestAssets.read(p)!!.let { assertArrayEquals(p, Reference.parse(it), QuranData.parse(it)) }
        // أسطر ويندوز، وتعليق، وأسطر ناقصة أو خارج الحدود، ومسافات حول النص
        val odd = "# x\r\n1|1| أ ب \r\n\r\n1|2|\t\r\n1|99|z\r\n115|1|z\n|1|z\n1||z\n1|3\nx|1|z\n2|286|آخر\n1|4|أ|ب\n+1|5|plus\n 1|6|sp\n1|+7|p\n+|2|z\n001|0003|zeros".encodeToByteArray()
        assertArrayEquals(Reference.parse(odd), QuranData.parse(odd))
    }

    @Test
    fun normalizeIsTheSame() {
        for (p in texts) for (t in QuranData.parse(TestAssets.read(p)!!)) assertEquals(p, Reference.normalize(t), Search.normalize(t))
        // كل نصوص الواجهة والأحاديث والأذكار، وكل حرف في Unicode وحده وبين كلمتين
        val seen = HashSet<String>()
        fun walk(v: Any?) {
            when (v) {
                is String -> if (seen.add(v)) assertEquals(Reference.normalize(v), Search.normalize(v))
                is Map<*, *> -> v.forEach { (k, x) -> walk(k); walk(x) }
                is List<*> -> v.forEach(::walk)
            }
        }
        for (dir in listOf("hadith", "adhkar", "lang")) for (n in TestAssets.list(dir).filter { it.endsWith(".json") })
            walk(Json.parse(TestAssets.read("$dir/$n")!!.decodeToString()))
        assertTrue(seen.size > 10_000)
        for (c in 0..0xFFFF) {
            val ch = c.toChar()
            for (t in listOf("$ch", "a$ch", "$ch b", "ab $ch cd", " $ch$ch ")) assertEquals("U+%04X".format(c), Reference.normalize(t), Search.normalize(t))
        }
        for (t in listOf("ΣΊΣΥΦΟΣ", "İstanbul IĞDIR ı", "En'âm، Al-A'raf", "کو کوئی", "😀 أهلاً", "আমার সোনার বাংলা ৌো", "  \u00A0 x \u00A0 ", ""))
            assertEquals(Reference.normalize(t), Search.normalize(t))
    }

    @Test
    fun ayahTextIsTheSame() {
        for (p in listOf(QuranData.UTHMANI, QuranData.CLEAN)) {
            val t = QuranData.parse(TestAssets.read(p)!!)
            for (i in t.indices) {
                assertEquals("$p $i", Reference.withoutBismillah(t, i), QuranData.withoutBismillah(t, i))
                assertEquals("$p $i", Reference.stripMarks(t[i]), AyahIndexText.stripMarks(t[i]))
            }
            val short = Reference.shortAyahs(t)
            val day = LocalDate(2026, 1, 1)
            for (d in 0 until 800) {
                val on = day.plusDays(d)
                assertEquals(short[(on.toEpochDay() * 7919L).mod(short.size.toLong()).toInt()], ayahOfDay(t, on))
            }
        }
        // نص غير الذي حُفظت آياته القصيرة
        val two = QuranData.parse(TestAssets.read("tafsir/en.sahih.txt")!!)
        val short = Reference.shortAyahs(two)
        assertEquals(short[(LocalDate(2026, 1, 1).toEpochDay() * 7919L).mod(short.size.toLong()).toInt()], ayahOfDay(two, LocalDate(2026, 1, 1)))
        assertEquals("  a\tb  c ".let(Reference::stripMarks), AyahIndexText.stripMarks("  a\tb  c "))
    }

    /** آيات قليلة تُقرأ وحدها من الملف كما تُقرأ معه كله (ومنها الأوزبكية المحوَّلة إلى اللاتينية) */
    @Test
    fun pickedAyahsAreTheSame() = runBlocking {
        val some = listOf(0, 7, 293, 1235, 2140, 6235)
        for (src in Sources.ALL) {
            QuranData.forget("tafsir/${src.id}.txt")
            val picked = QuranData.pick(src.id, some)!!
            val all = QuranData.source(src.id)
            assertEquals(src.id, some.associateWith { all[it] }, picked)
            assertEquals(src.id, picked, QuranData.pick(src.id, some))
            QuranData.forget("tafsir/${src.id}.txt")
        }
        assertNull(QuranData.pick("xx.none", some))
    }

    @Test
    fun jsonReadsAndWritesTheSame() {
        val files = TestAssets.roots.flatMap { r -> r.walkTopDown().filter { it.isFile && it.extension == "json" }.toList() }
        assertTrue(files.size > 600)
        for (f in files) {
            val text = f.readText()
            val v = Json.parse(text)
            assertEquals(f.name, Reference.json(text), v)
            // نوع العدد (Long أو Double) والترتيب داخل النص المكتوب
            assertEquals(f.name, Reference.write(v), Json.write(v))
        }
        val odd = listOf(
            """{"a":"x\"y\\z\n\u0041\/","b":[1,-2,3.5,1e3,-0,00012,123456789012345678901],"c":{},"d":[],"e":[true,false,null]}""",
            "\u00A0{ \"k\" :\t1 }\n", "\"\"", "\"a\\\\\"", "12", "-7", "[\"\\\"\",\"b\"]", "[1 , 2]", """["\\","\\\\","a\\\"b"]""",
        )
        for (t in odd) { assertEquals(t, Reference.json(t), Json.parse(t)); assertEquals(t, Reference.write(Reference.json(t)), Json.write(Json.parse(t))) }
        for (t in listOf("", "{", "[1", "{\"a\"}", "{\"a\":1,}", "\"abc", "\"a\\", "\"\\u12", "[1 2]", "{1:2}", "tru", "1 2", "-", "{\"a\":1}x", "٣x")) {
            val old = runCatching { Reference.json(t) }.exceptionOrNull()
            val now = runCatching { Json.parse(t) }.exceptionOrNull()
            assertEquals(t, old?.javaClass, now?.javaClass)
        }
        val hard = mapOf("k\"" to "\u0001\u001F\n\t\r\\\"", "s" to listOf("أ", "\\"), "x" to 1.5, "e" to "")
        assertEquals(Reference.write(hard), Json.write(hard))
    }

    /** القراءة المؤجلة: كل مفتاح كما لو قُرئ الملف كله، بأي ترتيب طُلب، وما تُجووز يُقرأ من مكانه */
    @Test
    @Suppress("UNCHECKED_CAST")
    fun lazyJsonIsTheSame() {
        for (p in listOf("adhkar/en.json", "adhkar/adhkar.json", "hadith/ar.json", "lang/kk.json", "lang/uz.json")) {
            val text = TestAssets.read(p)!!.decodeToString()
            val all = Reference.json(text) as Map<String, Any?>
            val keys = all.keys + "missing"
            for (order in listOf(keys.toList(), keys.reversed())) {
                val whole = Json.Doc(text)
                val later = Json.Doc(text, later = all.keys)
                for (k in order) {
                    assertEquals("$p $k", all[k], whole[k])
                    assertEquals("$p $k", all[k], (later[k] as Json.Slice?)?.read())
                }
            }
        }
        val text = TestAssets.read("hadith/en.json")!!.decodeToString()
        val all = (Reference.json(text) as Map<String, Any?>)["items"] as Map<String, Any?>
        val split = Json.Doc(text, split = "items")["items"] as Map<String, Json.Slice>
        assertEquals(all.keys.toList(), split.keys.toList())
        for ((id, v) in split) assertEquals(id, all[id], v.read())
    }

    @Test
    @Suppress("UNCHECKED_CAST")
    fun hadithsAdhkarAndPacksAreTheSame() {
        for (n in TestAssets.list("hadith").filter { it.endsWith(".json") }) {
            val code = n.removeSuffix(".json")
            val items = (Reference.json(TestAssets.read("hadith/$n")!!.decodeToString()) as Map<String, Any?>)["items"] as Map<String, Map<String, Any?>>
            for ((id, m) in items) {
                val h = Hadiths.get(id, code)
                val t = (if (code == "ar") h?.ar else h?.tr) ?: continue // ما ليس في الأصل العربي لا يُعرض
                assertEquals(
                    "$code $id", listOf(m["title"], m["text"], m["expl"], m["benefits"], m["grade"], m["takhrij"]).map { it ?: "" },
                    listOf(t.title, t.text, t.expl, t.benefits, t.grade, t.takhrij),
                )
            }
        }
        // عنوان القسم وحده، قبل قراءة الأقسام وبعدها
        val raw = (Reference.json(TestAssets.read("adhkar/adhkar.json")!!.decodeToString()) as Map<String, Any?>)["sections"] as List<Map<String, Any?>>
        for (m in raw) assertEquals(m["title"], Adhkar.titleAr(m["id"] as String))
        for (x in Adhkar.sections()) assertEquals(x.titleAr, Adhkar.titleAr(x.id))
        assertNull(Adhkar.titleAr("none"))
        for (n in listOf("kk", "uz")) {
            val o = Reference.json(TestAssets.read("lang/$n.json")!!.decodeToString()) as Map<String, Any?>
            val p = LangPack.parse(TestAssets.read("lang/$n.json")!!.decodeToString())
            assertEquals(o["code"], p.code); assertEquals((o["version"] as Long).toInt(), p.version); assertEquals(o["native"], p.native)
            assertEquals(o["evidence"], p.evidence); assertEquals(o["strings"], p.strings); assertEquals(o["adhkar"], p.adhkar)
            p.check()
        }
        // ملف تلف بعد حفظه: لا يسقط به التطبيق، ونصوصه بالإنجليزية
        val head = """"format":1,"english":"X","rtl":false,"decimal":",","group":" ","version":3,"currency":"USD","quran":null,"tafsirs":[],"tafsirFallback":[]"""
        val bad = """{"code":"xx","native":"X",$head,"strings":{"a":"""
        assertTrue(runCatching { LangPack.parse(bad).check() }.isFailure)
        assertEquals(emptyMap<String, Any?>(), LangPack.parse(bad).strings)
    }

    /** المواقيت المحفوظة هي المحسوبة نفسها، لكل المدن وطرقها وأيام متفرقة، ولا يُخلط بين مكانين أو طريقتين */
    @Test
    fun rememberedPrayerTimesAreTheSame() {
        val start = LocalDate(2026, 1, 1)
        repeat(2) {
            for (c in PrayTimes.CITIES) for (d in 0 until 400 step 37) for (hanafi in listOf(false, true)) {
                val day = start.plusDays(d)
                val fresh = PrayTimes.compute(day, c.lat, c.lng, c.tz, PrayTimes.method(c.method), hanafi, c.elev)
                val kept = PrayTimes.compute(day, c.lat, c.lng, c.tz, c.method, hanafi, c.elev)
                assertEquals("${c.key} $day", fresh, kept)
                assertEquals("${c.key} $day", fresh, PrayTimes.compute(day, c.lat, c.lng, c.tz, c.method, hanafi, c.elev))
            }
        }
        val c = PrayTimes.CITIES[0]
        for (m in PrayTimes.METHODS) assertEquals(
            m.key, PrayTimes.compute(start, c.lat, c.lng, c.tz, m, false, 500), PrayTimes.compute(start, c.lat, c.lng, c.tz, m.key, false, 500),
        )
        // منطقة غير معروفة: بمنطقة الجهاز كما كانت، ولا تُحفظ
        assertEquals(PrayTimes.compute(start, 1.0, 2.0, "No/Where", PrayTimes.METHODS[0], false), PrayTimes.compute(start, 1.0, 2.0, "No/Where", PrayTimes.METHODS[0].key, false))
    }

    @Test
    fun widgetTitlesNeedNoAdhkar() {
        // عنوان نافذة الأذكار في الرئيسية بكل لغة كما كان من الأقسام كاملة
        val day = LocalDate(2026, 12, 22)
        val c = PrayTimes.CITIES[1]
        val windows = com.osatks.mizan.widget.AdhkarClock.range(day, 7, { PrayTimes.compute(it, c.lat, c.lng, c.tz, c.method, false, c.elev) }) { Hijri.toHijri(it) }
        for (lang in Lang.entries) for (w in windows) {
            val wt = com.osatks.mizan.widget.WidgetText.of(lang.code)
            val tr = Adhkar.tr(lang)
            val id = if (w.kind == "night") "sleep" else w.kind
            val expected = when (w.kind) {
                "dhikr" -> wt.dhikr; "friday" -> wt.friday; "arafah" -> wt.arafah; "iftar" -> wt.iftar; "lastThird" -> wt.lastThird; "afterPrayer" -> wt.after
                else -> if (lang == Lang.AR) Adhkar.section(id)?.titleAr ?: id else tr.sections[id]?.first ?: Adhkar.section(id)?.titleAr ?: id
            }
            assertEquals("${lang.code} ${w.kind}", expected, WidgetData.title(w, lang, wt, tr))
        }
    }

    /** أسطر صفحات مصحف المدينة الـ604 كما في ملفاتها */
    @Test
    @Suppress("UNCHECKED_CAST")
    fun mushafPagesAreTheSame() {
        for (page in 1..Madinah.PAGES) {
            val o = Reference.json(File("src/commonMain/assets/madinah/p$page.json").readText()) as Map<String, Any?>
            val lines = Madinah.lines(page)
            val raw = o["l"] as List<List<Any?>?>
            assertEquals(raw.size, lines.size)
            raw.forEachIndexed { i, a ->
                when (val l = lines[i]) {
                    is com.osatks.mizan.quran.MadinahLine.Ayah -> {
                        assertEquals("a", a!![0]); assertEquals(a[2], l.glyphs)
                        assertEquals((a[3] as List<Long>).map { it.toInt() }, l.ayahs.toList()); assertEquals((a[4] as List<Long>).map { it.toInt() }.toSet(), l.ends)
                    }
                    is com.osatks.mizan.quran.MadinahLine.Header -> assertEquals(listOf("s", l.surah.toLong()), a)
                    com.osatks.mizan.quran.MadinahLine.Basmala -> assertEquals("b", a!![0])
                    null -> assertTrue(a == null || a[0] !in listOf("a", "b", "s"))
                }
            }
        }
    }
}
