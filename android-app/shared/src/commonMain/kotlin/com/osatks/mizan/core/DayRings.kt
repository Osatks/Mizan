package com.osatks.mizan.core

import androidx.compose.runtime.Immutable
import com.osatks.mizan.quran.QuranProgress
import com.osatks.mizan.ui.screens.doneToday
import kotlinx.datetime.LocalDate

/**
 * «يومك»: ما أُنجز من صلوات اليوم وورد القرآن وأذكار الصباح والمساء، كل واحد حلقة. قيمة ثابتة تُحسب من السجلات نفسها
 * ([PrayerLog] و[QuranProgress] وأذكار اليوم)، فلا يُسجَّل هنا شيء جديد.
 */
@Immutable
data class DayRings(
    /** الصلوات المسجَّلة اليوم، وما كان منها بعذر */
    val prayed: Int, val excused: Int,
    /** صفحات اليوم، وورد اليوم؛ 0: لا خطة فلا حلقة */
    val pages: Int, val goal: Int,
    val morning: Boolean, val evening: Boolean,
) {
    /** ما يُنتظر من صلوات اليوم: المعذور فيها لا تُنتظر */
    val prayers: Int get() = (PrayerLog.KEYS.size - excused).coerceAtLeast(0)
    val adhkar: Int get() = (if (morning) 1 else 0) + (if (evening) 1 else 0)

    /** امتلاء كل حلقة (0 إلى 1)؛ null: لا حلقة */
    val prayerRing: Float? get() = if (prayers == 0) null else (prayed / prayers.toFloat()).coerceIn(0f, 1f)
    val quranRing: Float? get() = if (goal <= 0) null else (pages / goal.toFloat()).coerceIn(0f, 1f)
    val adhkarRing: Float get() = adhkar / 2f

    val complete: Boolean get() = listOfNotNull(prayerRing, quranRing, adhkarRing).all { it >= 1f }
    val fresh: Boolean get() = prayed == 0 && pages == 0 && adhkar == 0

    companion object {
        /** نجمة اكتمال اليوم تتفتح مرة: رقم اليوم الذي تفتحت فيه (على هذا الجهاز، لا في النسخة الاحتياطية) */
        const val K_STAR = "device_day_star"

        fun current(): DayRings {
            PrayerLog.ensure()
            QuranProgress.ensure()
            val marks = PrayerLog.state.day(PrayerLog.today())
            return DayRings(
                prayed = marks.count { it.done }, excused = marks.count { it == PrayerMark.EXCUSED },
                pages = QuranProgress.todayCount, goal = if (planned()) QuranProgress.dailyGoal() else 0,
                morning = doneToday("morning"), evening = doneToday("evening"),
            )
        }

        /** بدأ ختمة أو اختار مدتها: قبل ذلك لا يُطالَب بورد لم يختره */
        private fun planned(): Boolean =
            QuranProgress.readCount > 0 || AppSettings.getInt("k_plan", -1) > 0 || AppSettings.getString("k_start", "").isNotEmpty()

        private fun day(): Int = LocalDate.now().toEpochDay().toInt()

        fun starSeen(): Boolean = AppSettings.getInt(K_STAR, -1) == day()
        fun markStar() { if (!starSeen()) AppSettings.putInt(K_STAR, day()) }
    }
}
