package com.osatks.mizan

import com.osatks.mizan.core.PrayerLog
import com.osatks.mizan.core.PrayerLogState
import com.osatks.mizan.core.PrayerMark
import com.osatks.mizan.core.plusDays
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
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
}
