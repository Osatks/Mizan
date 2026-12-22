package com.osatks.mizan

import com.osatks.mizan.core.DayShape
import com.osatks.mizan.core.PrayerLog
import com.osatks.mizan.core.PrayerLogState
import com.osatks.mizan.core.PrayerMark
import com.osatks.mizan.core.PrayerTimes
import com.osatks.mizan.core.plusDays
import com.osatks.mizan.i18n.Lang
import com.osatks.mizan.ui.screens.PlogCell
import com.osatks.mizan.ui.screens.PlogView
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** سجل الصلاة: التسجيل والقضاء والأيام المتتالية والإحصاء والحفظ */
class PrayerLogTest {
    private val day = LocalDate(2026, 12, 20)
    private fun full(s: PrayerLogState, d: LocalDate, m: PrayerMark = PrayerMark.PRAYED) =
        PrayerLog.KEYS.fold(s) { a, k -> a.with(d, k, m) }

    @Test fun marksAreIndependentPerDayAndPrayer() {
        val s = PrayerLogState().with(day, "asr", PrayerMark.JAMAAH).with(LocalDate(2026, 12, 31), "isha", PrayerMark.LATE)
        assertEquals(PrayerMark.JAMAAH, s.mark(day, "asr"))
        assertEquals(PrayerMark.NONE, s.mark(day, "maghrib"))
        assertEquals(PrayerMark.NONE, s.mark(day.plusDays(1), "asr"))
        assertEquals(PrayerMark.LATE, s.mark(LocalDate(2026, 12, 31), "isha"))
        assertEquals(PrayerLogState(), s.with(day, "asr", PrayerMark.NONE).with(LocalDate(2026, 12, 31), "isha", PrayerMark.NONE))
        assertEquals(s, s.with(day, "sunrise", PrayerMark.PRAYED))
    }

    @Test fun missedGoesToQadaAndBack() {
        var s = PrayerLogState().with(day, "fajr", PrayerMark.MISSED)
        assertEquals(listOf(1, 0, 0, 0, 0), s.qada)
        s = s.with(day, "fajr", PrayerMark.MISSED)
        assertEquals(1, s.qadaTotal)
        s = s.with(day, "fajr", PrayerMark.LATE)
        assertEquals(0, s.qadaTotal)
        assertEquals(0, s.withQada("fajr", -1).qadaTotal)
    }

    @Test fun streakCountsFullDaysAndIgnoresUnfinishedToday() {
        var s = PrayerLogState()
        for (i in 1..3) s = full(s, day.plusDays(-i))
        assertEquals(3, s.streak(day))
        s = s.with(day, "fajr", PrayerMark.PRAYED)
        assertEquals(3, s.streak(day))
        assertEquals(4, full(s, day).streak(day))
        assertEquals(1, s.with(day.plusDays(-2), "asr", PrayerMark.MISSED).streak(day))
    }

    @Test fun excusedDaysNeitherBreakNorCount() {
        var s = full(full(PrayerLogState(), day.plusDays(-1)), day.plusDays(-3))
        s = full(s, day.plusDays(-2), PrayerMark.EXCUSED)
        assertEquals(2, s.streak(day))
        val st = s.stats(day.plusDays(-3), day.plusDays(-1)) { _, _ -> true }
        assertEquals(10, st.expected)
        assertEquals(1f, st.rate)
        assertEquals(0, s.qadaTotal)
    }

    @Test fun statsStartAtFirstRecordAndSkipPrayersNotEntered() {
        val s = full(PrayerLogState(), day.plusDays(-1)).with(day, "fajr", PrayerMark.JAMAAH).with(day.plusDays(-1), "isha", PrayerMark.LATE)
        val st = s.stats(day.plusDays(-29), day) { d, k -> d < day || k == "fajr" || k == "dhuhr" }
        assertEquals(7, st.expected)
        assertEquals(6, st.done)
        assertEquals(1, st.jamaah)
        assertEquals(1, st.late)
        assertEquals(0, PrayerLogState().stats(day, day) { _, _ -> true }.expected)
    }

    @Test fun roundTripAndDamagedText() {
        val s = full(PrayerLogState(), day).with(LocalDate(2026, 1, 31), "isha", PrayerMark.MISSED)
        assertEquals(s, PrayerLog.decode(PrayerLog.encodeLog(s), s.qada.joinToString(",")))
        assertEquals(PrayerLogState(), PrayerLog.decode("garbage;2026-13=pp;=;2026-1=p", "x,,"))
        assertEquals(PrayerMark.NONE, PrayerLog.decode("2026-12=??p", "").mark(LocalDate(2026, 12, 1), "fajr"))
        val many = PrayerLog.decode((1..40).joinToString(";") { "${2020 + it / 12}-${(it % 12 + 1).toString().padStart(2, '0')}=p" }, "")
        assertTrue(many.months.size == PrayerLog.MAX_MONTHS)
    }

    @Test fun dayShapes() {
        assertEquals(DayShape.EMPTY, PrayerLogState().shape(day))
        val one = PrayerLogState().with(day, "fajr", PrayerMark.LATE)
        assertEquals(DayShape.PARTIAL, one.shape(day))
        assertEquals(1, one.done(day))
        assertEquals(DayShape.PARTIAL, PrayerLogState().with(day, "fajr", PrayerMark.MISSED).shape(day))
        assertEquals(DayShape.FULL, full(PrayerLogState(), day).shape(day))
        assertEquals(DayShape.EXCUSED, full(PrayerLogState(), day, PrayerMark.EXCUSED).shape(day))
        // بدأ العذر في أثناء اليوم: ما صُلّي قبله يكمل اليوم
        val part = full(PrayerLogState(), day, PrayerMark.EXCUSED).with(day, "fajr", PrayerMark.PRAYED)
        assertTrue(part.full(day))
    }

    @Test fun qadaPlanAndEmptiness() {
        assertTrue(PrayerLogState().empty)
        val s = PrayerLogState().withQada("isha", 7).withQada("fajr", 3)
        assertFalse(s.empty)
        assertEquals(7, s.qadaOf("isha"))
        assertEquals(0, s.qadaOf("sunrise"))
        assertEquals(10, s.qadaTotal)
        assertEquals(7, s.qadaDays)
        assertFalse(PrayerLogState().with(day, "asr", PrayerMark.JAMAAH).empty)
    }

    /** الأشهر المعروضة هي المحفوظة نفسها: 24 شهراً آخرها الحالي */
    @Test fun oldestDayMatchesWhatIsKept() {
        assertEquals(LocalDate(2025, 1, 1), PrayerLog.oldest(day))
        assertEquals(LocalDate(2025, 2, 1), PrayerLog.oldest(LocalDate(2027, 1, 31)))
    }

    @Test fun hoursKeepCountingAfterMidnight() {
        assertEquals(24.5, PrayerLog.hoursSince(day, LocalDateTime(2026, 12, 21, 0, 30)), 1e-9)
        assertEquals(13.25, PrayerLog.hoursSince(day, LocalDateTime(2026, 12, 20, 13, 15)), 1e-9)
    }

    // ---------- دخول الوقت وخروجه ----------

    private fun at(d: LocalDate, h: Int, m: Int) = LocalDateTime(d.year, d.monthNumber, d.dayOfMonth, h, m)
    private val winter = PrayerTimes(5.2, 6.6, 11.9, 14.8, 17.2, 18.7)
    /** صيف العروض العليا: يدخل العشاء بعد منتصف الليل */
    private val summer = PrayerTimes(2.5, 4.6, 13.1, 17.6, 21.6, 24.6)

    @Test fun prayerOpensAtItsTime() {
        assertFalse(PrayerLog.begun(day, winter, "dhuhr", at(day, 11, 53)))
        assertTrue(PrayerLog.begun(day, winter, "dhuhr", at(day, 11, 54)))
        assertFalse(PrayerLog.begun(day.plusDays(1), winter, "fajr", at(day, 23, 0)))
        assertTrue(PrayerLog.begun(day.plusDays(-1), winter, "isha", at(day, 2, 0)))
        // عشاء يدخل في 00:36 من اليوم التالي
        assertFalse(PrayerLog.begun(day, summer, "isha", at(day, 23, 50)))
        assertFalse(PrayerLog.begun(day, summer, "isha", at(day.plusDays(1), 0, 20)))
        assertTrue(PrayerLog.begun(day, summer, "isha", at(day.plusDays(1), 0, 40)))
        // وقت تعذّر حسابه: يُفتح بعد انتهاء يومه
        val none = winter.copy(asr = Double.NaN)
        assertFalse(PrayerLog.begun(day, none, "asr", at(day, 20, 0)))
        assertTrue(PrayerLog.begun(day, none, "asr", at(day.plusDays(1), 1, 0)))
    }

    @Test fun prayerEndsWithTheNextOneAndIshaAtFajr() {
        assertFalse(PrayerLog.over(day, winter, "fajr", at(day, 6, 0), day))
        assertTrue(PrayerLog.over(day, winter, "fajr", at(day, 6, 40), day))
        assertFalse(PrayerLog.over(day, winter, "dhuhr", at(day, 14, 0), day))
        assertTrue(PrayerLog.over(day, winter, "dhuhr", at(day, 15, 0), day))
        assertFalse(PrayerLog.over(day, winter, "isha", at(day.plusDays(1), 4, 0), day))
        assertTrue(PrayerLog.over(day, winter, "isha", at(day.plusDays(1), 6, 0), day.plusDays(1)))
        assertFalse(PrayerLog.over(day, summer, "maghrib", at(day.plusDays(1), 0, 20), day))
    }

    // ---------- ما تعرضه الشاشة ----------

    @Test fun monthGridStartsUnderItsWeekday() {
        // أول ديسمبر 2026 ثلاثاء: قبله الأحد والاثنين
        val g = PlogView.month(full(PrayerLogState(), day), LocalDate(2026, 12, 1), day)
        assertEquals(2, g.takeWhile { it == null }.size)
        assertEquals(31, g.count { it != null })
        assertEquals(DayShape.FULL, g[2 + 19]!!.shape)
        assertFalse(g[2 + 19]!!.future)
        assertTrue(g[2 + 20]!!.future)
        // شهر أوله أحد بلا فراغ
        assertEquals(LocalDate(2026, 11, 1), PlogView.month(PrayerLogState(), LocalDate(2026, 11, 1), day).first()!!.date)
    }

    @Test fun weekEndsToday() {
        val w = PlogView.week(PrayerLogState(), day)
        assertEquals(7, w.size)
        assertEquals(day.plusDays(-6), w.first().date)
        assertEquals(day, w.last().date)
        assertTrue(w.none { it.future })
    }

    /** لكل حال اسم مختلف بكل لغة، والعدد يظهر في وصف اليوم، ووصف الفائتة أنها في قائمة القضاء */
    @Test fun namesInEveryLanguage() {
        TestPacks.load()
        for (l in Lang.entries) {
            val s = l.strings
            val names = PrayerMark.entries.map { PlogView.name(s, it) }
            assertEquals("${l.code} $names", names.size, names.toSet().size)
            assertEquals(s.plogToQada, PlogView.state(s, PrayerMark.MISSED))
            assertEquals(s.plogNotYet, PlogView.state(s, PrayerMark.NONE, entered = false))
            assertTrue("${l.code} ${s.plogOf(3)}", s.plogOf(3).contains("3") && s.plogOf(3).contains("5"))
            val plan = s.plogQadaPlan(s.daysCount(12))
            assertTrue("${l.code} $plan", plan.endsWith(s.daysCount(12)))
            val c = PlogCell(day, List(5) { if (it < 2) PrayerMark.PRAYED else PrayerMark.NONE }, DayShape.PARTIAL, false)
            assertEquals(s.plogOf(2), PlogView.describe(s, c))
        }
    }

    @Test fun hintStopsAfterTheFirstPrayers() {
        assertTrue(PlogView.fresh(PrayerLogState()))
        assertFalse(PlogView.fresh(full(full(PrayerLogState(), day), day.plusDays(-1))))
    }
}
