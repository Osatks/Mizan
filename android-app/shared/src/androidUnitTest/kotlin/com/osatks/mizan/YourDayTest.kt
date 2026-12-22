package com.osatks.mizan

import com.osatks.mizan.core.DayRings
import com.osatks.mizan.core.PrayerTimes
import com.osatks.mizan.i18n.DayText
import com.osatks.mizan.i18n.Lang
import com.osatks.mizan.ui.screens.adhkarTint
import com.osatks.mizan.ui.screens.dayLines
import com.osatks.mizan.ui.screens.dayMessage
import com.osatks.mizan.ui.screens.homeMoment
import com.osatks.mizan.ui.theme.Accent
import com.osatks.mizan.ui.theme.schemeFor
import kotlinx.datetime.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** «يومك»: الحلقات وأسطرها، ونصوصها بكل لغة، ولحظة تجدد الرئيسية */
class YourDayTest {
    init { TestPacks.load() }

    private fun rings(prayed: Int = 0, excused: Int = 0, pages: Int = 0, goal: Int = 21, morning: Boolean = false, evening: Boolean = false) =
        DayRings(prayed, excused, pages, goal, morning, evening)

    @Test
    fun ringsFollowTheRecords() {
        val r = rings(prayed = 3, pages = 7, morning = true)
        assertEquals(.6f, r.prayerRing!!, 1e-6f)
        assertEquals(7 / 21f, r.quranRing!!, 1e-6f)
        assertEquals(.5f, r.adhkarRing, 1e-6f)
        assertFalse(r.complete)
        assertTrue(rings(5, 0, 25, 21, true, true).complete)
        // ما زاد على الورد لا يتجاوز الحلقة
        assertEquals(1f, rings(pages = 40).quranRing!!, 0f)
    }

    /** بلا خطة لا حلقة للقرآن ولا يُنتظر منها شيء؛ والمعذورة لا تُنتظر منها صلاة */
    @Test
    fun whatIsNotExpectedHasNoRing() {
        assertNull(rings(goal = 0).quranRing)
        assertTrue(rings(prayed = 5, goal = 0, morning = true, evening = true).complete)
        assertNull(rings(excused = 5).prayerRing)
        assertTrue(rings(excused = 5, goal = 0, morning = true, evening = true).complete)
        assertEquals(1f, rings(prayed = 2, excused = 3).prayerRing!!, 0f)
    }

    @Test
    fun arabicLines() {
        val t = DayText.of("ar"); val s = Lang.AR.strings
        assertEquals(listOf("prayerlog", "quran", "adhkar"), dayLines(rings(), t, s).map { it.route })
        assertEquals(listOf("لمسة بعد كل صلاة", "ابدأ بصفحة", "الصباح · المساء"), dayLines(rings(), t, s).map { it.sub })
        assertEquals("يوم جديد بين يديك", dayMessage(rings(), t))
        val some = dayLines(rings(prayed = 3, pages = 7, morning = true), t, s)
        assertEquals(listOf("3 من 5", "7 من 21", "الصباح ✓ · المساء"), some.map { it.sub })
        assertTrue(some.none { it.done })
        val all = rings(5, 0, 21, 21, true, true)
        assertTrue(dayLines(all, t, s).all { it.done })
        assertEquals("اكتمل يومك، تقبّل الله منك", dayMessage(all, t))
        assertEquals("بعذر", dayLines(rings(excused = 5), t, s)[0].sub)
    }

    /** كل لغة بنصوصها هي لا بالإنجليزية، والعددان في موضعيهما، ولا ذكر لنظام غير iPhone في نص يُعرض فيه */
    @Test
    fun textInEveryLanguage() {
        val en = DayText.of("en")
        for (l in Lang.entries) {
            val t = DayText.of(l.code)
            val all = listOf(t.title, t.fresh, t.going, t.complete, t.prayers, t.quran, t.adhkar, t.morning, t.evening, t.prayersHint, t.quranHint, t.excused)
            assertTrue(l.code, all.all { it.isNotBlank() })
            assertTrue(l.code, all.none { it.contains("Android", true) || it.contains("Google", true) || '{' in it })
            if (l.code != "en") assertTrue(l.code, t.title != en.title && t.fresh != en.fresh && t.complete != en.complete)
            val of = t.of(3, 21)
            assertTrue("${l.code}: $of", '3' in of && "21" in of && '{' !in of)
        }
    }

    /** لون حلقة الأذكار لا يلتبس بلون التطبيق في الحلقة الخارجية */
    @Test
    fun adhkarRingStandsApartFromTheAccent() {
        for (a in Accent.entries) for (dark in listOf(false, true)) {
            val p = schemeFor(a, dark).primary; val c = adhkarTint(a)
            val d = kotlin.math.abs(p.red - c.red) + kotlin.math.abs(p.green - c.green) + kotlin.math.abs(p.blue - c.blue)
            assertTrue("$a $dark $d", d > .25f)
        }
    }

    /** الصفحة تتجدد مع الدقيقة، ومع لحظة دخول الوقت في أثنائها، ولا تتجدد بينهما */
    @Test
    fun homeMomentChangesWithMinuteAndPrayer() {
        val t = PrayerTimes(5.0, 6.4, 12 + 7 / 60.0 + 30 / 3600.0, 15.4, 17.75, 19.25)
        fun at(m: Int, s: Int) = homeMoment(LocalDateTime(2026, 3, 1, 12, m, s, 400_000_000), t)
        assertEquals(LocalDateTime(2026, 3, 1, 12, 7), at(7, 0))
        assertEquals(at(7, 0), at(7, 28))
        val entered = at(7, 31)
        assertTrue(entered > at(7, 28) && entered.second in 29..30)
        assertEquals(entered, at(7, 59))
        assertEquals(LocalDateTime(2026, 3, 1, 12, 8), at(8, 1))
    }
}
