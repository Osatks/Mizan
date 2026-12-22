package com.osatks.mizan

import androidx.compose.ui.graphics.toArgb
import com.osatks.mizan.core.MoonFace
import com.osatks.mizan.core.PrayTimes
import com.osatks.mizan.core.PrayerTimes
import com.osatks.mizan.core.Sky
import com.osatks.mizan.core.atTime
import com.osatks.mizan.core.contrast
import com.osatks.mizan.core.mixSrgb
import com.osatks.mizan.core.plusDays
import com.osatks.mizan.core.skyAt
import com.osatks.mizan.ui.SkyArt
import com.osatks.mizan.ui.TextPen
import com.osatks.mizan.ui.screens.CHIP_ALPHA
import com.osatks.mizan.ui.theme.Accent
import com.osatks.mizan.ui.theme.schemeFor
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** «سماء ميزان»: تُفحص اليوم كله كل خمس دقائق في مدن مختلفة، ومنها ما لا شروق فيه أو لا غروب */
class SkyTest {
    private val year = listOf(1, 3, 6, 9, 12).map { LocalDate(2026, it, 21) }

    /** المدن المعروفة، ثم شمال الدائرة القطبية حيث تغيب بعض الأوقات (NaN) */
    private fun days(): List<Pair<String, PrayerTimes>> {
        val cities = listOf("makkah", "cairo", "istanbul", "jakarta", "london", "stockholm", "sydney", "karachi").map { PrayTimes.city(it)!! }
        val known = cities.flatMap { c -> year.map { "${c.key} $it" to PrayTimes.compute(it, c.lat, c.lng, c.tz, c.method, false, c.elev) } }
        val polar = listOf(65.0, 69.65, 78.2).flatMap { lat ->
            listOf("mwl", "europe", "makkah").flatMap { m -> year.map { "$lat $m $it" to PrayTimes.compute(it, lat, 18.95, "Europe/Oslo", m, false) } }
        }
        val broken = listOf(
            "كلها مجهولة" to PrayerTimes(Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN),
            "بلا فجر ولا عشاء" to PrayerTimes(Double.NaN, 5.0, 12.5, 16.9, 20.2, Double.NaN),
            "عشاء بعد منتصف الليل" to PrayerTimes(1.2, 3.4, 13.1, 17.5, 22.4, 24.6),
        )
        return known + polar + broken
    }

    private val every5 = (0 until 24 * 12).map { it / 12.0 }

    @Test
    fun polarSamplesReallyLackTimes() {
        val all = days().map { it.second }
        assertTrue(all.any { it.sunrise.isNaN() && it.fajr.isNaN() })
        assertTrue(all.any { it.sunrise.isNaN() && !it.fajr.isNaN() })
    }

    @Test
    fun textOnTheSkyIsAlwaysReadable() {
        for ((name, t) in days()) for (dark in listOf(false, true)) for (h in every5) {
            val s = skyAt(h, t, dark)
            for (i in 0..20) {
                val bg = s.at(Sky.TEXT_ZONE * i / 20)
                assertTrue("$name $h dark=$dark title", contrast(s.ink, bg) >= 4.5)
                assertTrue("$name $h dark=$dark tagline ${contrast(s.inkSoft, bg)}", contrast(s.inkSoft, bg) >= 4.5)
            }
        }
    }

    /** شريحة الصلاة القادمة وزرّا الترويسة شفافة قليلاً: ما عليها مقروء فوق كل ما قد يكون تحتها، بكل ألوان التطبيق */
    @Test
    fun chipsOnTheSkyAreReadableInEveryAccent() {
        val t = PrayTimes.city("makkah")!!.let { PrayTimes.compute(LocalDate(2026, 3, 21), it.lat, it.lng, it.tz, it.method, false) }
        for (a in Accent.entries) for (dark in listOf(false, true)) {
            val cs = schemeFor(a, dark)
            for (h in every5) {
                val s = skyAt(h, t, dark)
                for (i in 0..10) {
                    val bg = mixSrgb(s.at(i / 10f), cs.surface.toArgb(), CHIP_ALPHA)
                    assertTrue("$a $dark $h name", contrast(cs.onSurface.toArgb(), bg) >= 4.5)
                    assertTrue("$a $dark $h label", contrast(cs.onSurfaceVariant.toArgb(), bg) >= 4.5)
                    assertTrue("$a $dark $h icon ${contrast(cs.primary.toArgb(), bg)}", contrast(cs.primary.toArgb(), bg) >= 4.5)
                }
            }
        }
    }

    /** لا قفزة في اللون بين دقيقة وأخرى، ولا عند منتصف الليل */
    @Test
    fun coloursChangeSmoothlyAllDay() {
        fun ch(c: Int, s: Int) = c shr s and 255
        for ((name, t) in days()) for (dark in listOf(false, true)) {
            var prev = skyAt(23 + 59 / 60.0, t, dark)
            for (m in 0 until 24 * 60) {
                val s = skyAt(m / 60.0, t, dark)
                for (k in s.colors.indices) for (sh in listOf(0, 8, 16)) {
                    val d = abs(ch(s.colors[k], sh) - ch(prev.colors[k], sh))
                    // أسرع ما يكون في العروض العليا حين يقصر الشفق
                    assertTrue("$name minute $m stop $k: $d", d <= 12)
                }
                prev = s
            }
        }
    }

    @Test
    fun starsAtNightOnlyAndSunByDay() {
        val c = PrayTimes.city("riyadh")!!
        val t = PrayTimes.compute(LocalDate(2026, 3, 21), c.lat, c.lng, c.tz, c.method, false)
        assertEquals(1f, skyAt(1.0, t).stars, .001f)
        assertEquals(0f, skyAt(t.dhuhr, t).stars, .001f)
        assertFalse(skyAt(t.fajr, t).day)
        assertTrue(skyAt(t.sunrise + .01, t).day)
        assertTrue(skyAt(t.maghrib - .01, t).day)
        assertFalse(skyAt(t.maghrib + .01, t).day)
        // الشمس عند طرفي القوس في الشروق والمغرب، وقرب وسطه في الظهر
        assertEquals(0f, skyAt(t.sunrise + .001, t).pos, .01f)
        assertEquals(1f, skyAt(t.maghrib - .001, t).pos, .01f)
        assertEquals(.5f, skyAt(t.dhuhr, t).pos, .02f)
        // والقمر يبدأ من طرفه عند المغرب، ويبلغ آخره عند الشروق
        assertEquals(0f, skyAt(t.maghrib + .001, t).pos, .01f)
        assertEquals(1f, skyAt(t.sunrise - .001, t).pos, .01f)
    }

    @Test
    fun everythingStaysInRange() {
        for ((name, t) in days()) for (h in every5) {
            val s = skyAt(h, t)
            assertTrue("$name $h", s.pos in 0f..1f && s.stars in 0f..1f && s.glowAlpha in 0f..1f)
            assertEquals(Sky.STOPS.size, s.colors.size)
            assertTrue("$name $h ticks", s.ticks.all { it.pos in 0f..1f && it.passed == (it.pos <= s.pos + 1e-6f) })
        }
    }

    @Test
    fun ticksFollowTheDay() {
        val c = PrayTimes.city("makkah")!!
        val t = PrayTimes.compute(LocalDate(2026, 3, 21), c.lat, c.lng, c.tz, c.method, false)
        val noon = skyAt(t.dhuhr + .1, t).ticks
        assertEquals(listOf("sunrise", "dhuhr", "asr", "maghrib"), noon.map { it.key })
        assertEquals(listOf(true, true, false, false), noon.map { it.passed })
        val night = skyAt(t.isha + .1, t).ticks
        assertEquals(listOf("maghrib", "isha", "fajr", "sunrise"), night.map { it.key })
        assertEquals(listOf(true, true, false, false), night.map { it.passed })
        assertEquals(night.map { it.pos }.sorted(), night.map { it.pos })
    }

    /** في مدار لا تغيب شمسه: شمس طوال اليوم، وفي ليله الطويل نجوم ولا شمس */
    @Test
    fun midnightSunAndPolarNight() {
        val june = PrayTimes.compute(LocalDate(2026, 6, 21), 69.65, 18.95, "Europe/Oslo", "mwl", false)
        assertTrue(every5.all { skyAt(it, june).day && skyAt(it, june).stars == 0f })
        val december = PrayTimes.compute(LocalDate(2026, 12, 21), 69.65, 18.95, "Europe/Oslo", "mwl", false)
        assertTrue(every5.none { skyAt(it, december).day })
        assertEquals(1f, skyAt(0.0, december).stars, .001f)
        assertTrue(skyAt(december.dhuhr, december).stars < .4f)
    }

    @Test
    fun moonFollowsTheHijriNight() {
        assertTrue("هلال أول ليلة", MoonFace.of(1).share in .05f.. .10f)
        assertTrue("بدر", MoonFace.of(14).share > .97f && MoonFace.of(15).share > .97f)
        assertEquals(.5f, MoonFace.of(7).share, .12f)
        assertEquals(.5f, MoonFace.of(22).share, .12f)
        assertTrue((1..14).all { MoonFace.of(it).lit == 1 } && (16..30).all { MoonFace.of(it).lit == -1 })
        // جنوب خط الاستواء ينقلب الوجه
        assertEquals(-1, MoonFace.of(4, south = true).lit)
        // ليلة الخميس تبدأ من مغرب الأربعاء
        val d = LocalDate(2026, 3, 21)
        val c = PrayTimes.city("makkah")!!
        val t = PrayTimes.compute(d, c.lat, c.lng, c.tz, c.method, false)
        val before = MoonFace.night(d.atTime(12, 0), t)!!
        assertEquals(MoonFace.night(d.plusDays(1).atTime(3, 0), t), MoonFace.night(d.atTime(22, 0), t))
        assertEquals(before + 1, MoonFace.night(d.atTime(22, 0), t))
    }

    /** المسار النصي الذي يقرؤه Swift: أوامر معروفة بعدد أرقامها، بلا أس ولا NaN */
    @Test
    fun skylinePathIsPlainSvg() {
        for (w in listOf(320f, 360f, 430f, 768f, 1194f, 1366f)) for (draw in listOf<(Float, TextPen) -> Unit>(SkyArt::near, SkyArt::far)) {
            val tokens = TextPen().also { draw(w, it) }.toString().split(' ')
            var i = 0
            while (i < tokens.size) {
                val n = mapOf("M" to 2, "L" to 2, "C" to 6, "Z" to 0)[tokens[i]] ?: error("$w: ${tokens[i]}")
                repeat(n) { k -> assertTrue(tokens[i + 1 + k], tokens[i + 1 + k].matches(Regex("-?\\d+(\\.\\d+)?"))) }
                i += n + 1
            }
        }
        val stars = SkyArt.stars()
        assertTrue(stars.all { it.x in 0f..1f && it.y in 0f..1f && it.alpha in 0f..1f && it.group in 0 until SkyArt.GROUPS })
    }
}
