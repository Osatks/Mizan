package com.osatks.mizan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osatks.mizan.core.DayShape
import com.osatks.mizan.core.PrayerLog
import com.osatks.mizan.core.PrayerLogState
import com.osatks.mizan.core.PrayerMark
import com.osatks.mizan.core.PrayerStats
import com.osatks.mizan.core.iso
import com.osatks.mizan.core.lengthOfMonth
import com.osatks.mizan.core.minusDays
import com.osatks.mizan.core.plusDays
import com.osatks.mizan.i18n.LocalStrings
import com.osatks.mizan.i18n.Strings
import com.osatks.mizan.i18n.prayer
import com.osatks.mizan.ui.PrayerCheck
import com.osatks.mizan.ui.pressScale
import com.osatks.mizan.ui.theme.Gold
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.math.roundToInt

/** يوم في شبكتَي سجل الصلاة (الأسبوع والشهر) */
internal class PlogCell(val date: LocalDate, val marks: List<PrayerMark>, val shape: DayShape, val future: Boolean)

/** ما تشترك فيه واجهتا سجل الصلاة (PrayerLogScreen.kt في أندرويد و NativePrayerLog.swift في iOS): الأيام المعروضة والنصوص والخيارات */
internal object PlogView {
    const val WEEK = "week"
    const val MONTH = "month"

    private fun cell(st: PrayerLogState, d: LocalDate, today: LocalDate) = PlogCell(d, st.day(d), st.shape(d), d > today)

    /** آخر سبعة أيام، واليوم آخرها */
    fun week(st: PrayerLogState, today: LocalDate): List<PlogCell> = (6 downTo 0).map { cell(st, today.minusDays(it), today) }

    /** أيام شهر، وقبلها فراغات (null) حتى يقع أولها تحت يومه؛ الأسبوع يبدأ بالأحد كما في تقويم التاريخ الهجري */
    fun month(st: PrayerLogState, first: LocalDate, today: LocalDate): List<PlogCell?> =
        List(first.dayOfWeek.iso % 7) { null } + (0 until first.lengthOfMonth()).map { cell(st, first.plusDays(it), today) }

    /** ترتيب أسماء الأيام فوق شبكة الشهر (من weekdaysShort التي تبدأ بالاثنين) */
    val WEEKDAYS = listOf(6, 0, 1, 2, 3, 4, 5)

    fun weekStats(today: LocalDate, now: LocalDateTime): PrayerStats = PrayerLog.stats(today.minusDays(6), today, now)

    fun monthStats(first: LocalDate, today: LocalDate, now: LocalDateTime): PrayerStats =
        PrayerLog.stats(first, minOf(first.plusDays(first.lengthOfMonth() - 1), today), now)

    fun percent(st: PrayerStats): String = "${(st.rate * 100).roundToInt()}%"

    fun monthTitle(s: Strings, d: LocalDate): String = "${s.gregMonths[d.monthNumber - 1]} ${d.year}"

    /** اسم حال الصلاة في قائمة الخيارات */
    fun name(s: Strings, m: PrayerMark): String = when (m) {
        PrayerMark.NONE -> s.plogClear
        PrayerMark.PRAYED -> s.plogOnTime
        PrayerMark.JAMAAH -> s.plogJamaah
        PrayerMark.LATE -> s.plogLate
        PrayerMark.MISSED -> s.plogMissed
        PrayerMark.EXCUSED -> s.plogExcused
    }

    /** ما يُكتب تحت اسم الصلاة (ويقرؤه قارئ الشاشة): الفائتة «في قائمة القضاء» */
    fun state(s: Strings, m: PrayerMark, entered: Boolean = true): String = when {
        m == PrayerMark.NONE -> if (entered) s.plogUnmarked else s.plogNotYet
        m == PrayerMark.MISSED -> s.plogToQada
        else -> name(s, m)
    }

    /** وصف يوم في الشبكة لقارئ الشاشة */
    fun describe(s: Strings, c: PlogCell): String = when (c.shape) {
        DayShape.FULL -> s.plogDayFull
        DayShape.EXCUSED -> s.plogDayExcused
        else -> s.plogOf(c.marks.count { it.done })
    }

    /** خيارات الصلاة: «بعد وقتها» و«فاتت» بعد خروج وقتها فقط، والإزالة لما سُجّل */
    fun options(d: LocalDate, key: String, now: LocalDateTime, current: PrayerMark): List<PrayerMark> = buildList {
        add(PrayerMark.PRAYED)
        add(PrayerMark.JAMAAH)
        val over = PrayerLog.ended(d, key, now)
        if (over || current == PrayerMark.LATE) add(PrayerMark.LATE)
        if (over || current == PrayerMark.MISSED) add(PrayerMark.MISSED)
        add(PrayerMark.EXCUSED)
        if (current != PrayerMark.NONE) add(PrayerMark.NONE)
    }

    /** يُعرض سطر الإرشاد حتى تُسجَّل أول صلوات */
    fun fresh(st: PrayerLogState): Boolean = st.months.values.sumOf { m -> m.count { it != '0' } } < 8
}

/** اهتزاز التسجيل: تأكيد حين يكتمل اليوم، ونقرة حين تُسجَّل صلاة، وأخف منها حين تُرفع */
internal fun HapticFeedback.prayerMarked(marked: Boolean, dayFull: Boolean) = performHapticFeedback(
    when { !marked -> HapticFeedbackType.ToggleOff; dayFull -> HapticFeedbackType.Confirm; else -> HapticFeedbackType.ToggleOn }
)

/** لمسة تسجّل الصلاة أو ترفع تسجيلها، باهتزازها */
internal fun HapticFeedback.togglePrayer(d: LocalDate, key: String) {
    if (!PrayerLog.toggle(d, key)) return
    prayerMarked(PrayerLog.state.mark(d, key) != PrayerMark.NONE, PrayerLog.state.full(d))
}

/** علامة صغيرة في نهاية صف الصلاة في شاشة المواقيت: لمسة تسجّلها في سجل الصلاة (وقبل وقتها خافتة لا تُلمس) */
@Composable
internal fun PrayerRowCheck(d: LocalDate, key: String, entered: Boolean, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val haptic = LocalHapticFeedback.current
    val mark = PrayerLog.state.mark(d, key)
    val src = remember { MutableInteractionSource() }
    val label = "${s.plogTitle}: ${s.prayer(key)}"
    val state = PlogView.state(s, mark, entered)
    Box(
        modifier.size(44.dp).pressScale(src, .86f).clip(CircleShape)
            .toggleable(mark.done, src, ripple(), enabled = entered, role = Role.Checkbox) { haptic.togglePrayer(d, key) }
            .semantics { contentDescription = label; stateDescription = state },
        contentAlignment = Alignment.Center,
    ) { PrayerCheck(mark, 25.dp, enabled = entered) }
}

/** سطر رفيع في شاشة المواقيت: «صلوات اليوم 3/5» بخمس شرطات صغيرة، يفتح سجل الصلاة */
@Composable
internal fun PrayerLogLine(d: LocalDate, onOpen: () -> Unit) {
    val s = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val marks = PrayerLog.state.day(d)
    val done = marks.count { it.done }
    val src = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(14.dp)
    val label = "${s.plogToday}: ${s.plogOf(done)}"
    Row(
        Modifier.fillMaxWidth().pressScale(src, .98f).clip(shape).background(cs.primaryContainer.copy(alpha = .55f))
            .clickable(src, ripple(), role = Role.Button, onClickLabel = s.plogTitle, onClick = onOpen)
            .heightIn(min = 44.dp).padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)
            .clearAndSetSemantics { contentDescription = label },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(s.plogToday, Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = cs.onPrimaryContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.width(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            marks.forEach { m ->
                Box(
                    Modifier.width(13.dp).height(4.dp).clip(CircleShape).background(
                        when { m == PrayerMark.JAMAAH -> Gold; m == PrayerMark.LATE -> cs.primary.copy(alpha = .5f); m.done -> cs.primary; else -> cs.onSurfaceVariant.copy(alpha = .22f) }
                    )
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text("$done/5", style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = cs.primary)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(20.dp), tint = cs.onSurfaceVariant)
    }
}
