package com.osatks.mizan.ui.screens

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitViewController
import com.osatks.mizan.core.AppSettings
import com.osatks.mizan.core.DayShape
import com.osatks.mizan.core.Hijri
import com.osatks.mizan.core.PrayerLog
import com.osatks.mizan.core.PrayerMark
import com.osatks.mizan.core.iso
import com.osatks.mizan.core.plusMonths
import com.osatks.mizan.core.withDayOfMonth
import com.osatks.mizan.i18n.LocalLang
import com.osatks.mizan.i18n.LocalStrings
import com.osatks.mizan.i18n.greg
import com.osatks.mizan.i18n.hijri
import com.osatks.mizan.i18n.pack.Json
import com.osatks.mizan.i18n.prayer
import com.osatks.mizan.i18n.time
import com.osatks.mizan.i18n.weekday
import com.osatks.mizan.ui.LocalBottomInset
import com.osatks.mizan.ui.LocalLeadingInset
import com.osatks.mizan.ui.LocalPageActive
import com.osatks.mizan.ui.SplitMax
import com.osatks.mizan.ui.StatusBarStyle
import com.osatks.mizan.ui.TextColumnMax
import com.osatks.mizan.ui.gutters
import com.osatks.mizan.ui.theme.BrandGreen
import com.osatks.mizan.ui.theme.BrandGreenDeep
import com.osatks.mizan.ui.theme.Gold
import com.osatks.mizan.ui.theme.GoldDeep
import com.osatks.mizan.ui.theme.LocalAccent
import com.osatks.mizan.ui.theme.LocalDark
import com.osatks.mizan.ui.theme.recolor
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import platform.Foundation.NSNotificationCenter
import platform.UIKit.UIViewController

/**
 * جسر سجل الصلاة من النظام (iosApp/iosApp/NativePrayerLog.swift)، على مثال [NativeFasting]: الحال من [PrayerLog] JSON
 * مع الإشعار [STATE]، وكل لمس يعود إلى [NativePrayerLogSession] فيغيّر [PrayerLog] وتُعاد الحال هنا وفي كل شاشة تعرضه.
 */
object NativePrayerLog {
    const val STATE = "MizanPrayerLogState"

    private var factory: ((NativePrayerLogSession) -> UIViewController)? = null

    fun attach(make: (NativePrayerLogSession) -> UIViewController) {
        factory = make
    }

    internal val available: Boolean get() = factory != null

    internal fun make(session: NativePrayerLogSession): UIViewController = factory!!.invoke(session)
}

class NativePrayerLogSession internal constructor() {
    var state: String = ""
        private set

    internal var onBack: () -> Unit = {}
    internal var onShow: (Int) -> Unit = {}
    internal var onView: (String) -> Unit = {}
    internal var onMonth: (Int) -> Unit = {}
    internal var onRefresh: () -> Unit = {}

    internal fun prime(json: String) {
        if (state.isEmpty()) state = json
    }

    internal fun publish(json: String) {
        if (json == state) return
        state = json
        NSNotificationCenter.defaultCenter.postNotificationName(NativePrayerLog.STATE, this)
    }

    fun back() = onBack()

    /** عاد التطبيق إلى الواجهة: تُعاد الحال الآن (مؤقّت الدقيقة يتوقف والجهاز نائم) */
    fun refresh() = onRefresh()

    /** يفتح يوماً برقمه (الأيام منذ 1970)؛ اليوم الحالي وما بعده: اليوم */
    fun show(day: Int) = onShow(day)

    /** "week" أو "month" */
    fun view(key: String) = onView(key)

    /** [delta] شهر إلى الأمام أو الوراء */
    fun month(delta: Int) = onMonth(delta)

    /** لمسة واحدة: تُسجَّل مصلّاة أو يُرفع تسجيلها */
    fun toggle(day: Int, key: String) { PrayerLog.toggle(LocalDate.fromEpochDays(day), key) }

    /** حال من الخيارات برمزها ([PrayerMark.code]) */
    fun mark(day: Int, key: String, code: String) {
        PrayerLog.mark(LocalDate.fromEpochDays(day), key, PrayerMark.of(code.firstOrNull() ?: '0'))
    }

    fun excuse(day: Int, on: Boolean) = PrayerLog.excuseDay(LocalDate.fromEpochDays(day), on)

    fun qadaPlus(key: String) = PrayerLog.qadaPlus(key)

    /** زر − و«قضيت واحدة» */
    fun qadaDone(key: String) = PrayerLog.qadaDone(key)
}

private fun hex(c: Color): String = "#" + (c.toArgb().toLong() and 0xFFFFFFFFL).toString(16).padStart(8, '0')

private fun codes(marks: List<PrayerMark>): String = marks.joinToString("") { it.code.toString() }

/**
 * سجل الصلاة بواجهة النظام (SwiftUI في iOS: iosApp/iosApp/NativePrayerLog.swift): بطاقة اليوم بحلقته ونجمته والصلوات
 * الخمس وخياراتها، والتقدّم في الأسبوع والشهر، والقضاء — كما في PrayerLogScreen.kt.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun NativePrayerLogView(onBack: (() -> Unit)?, modifier: Modifier) {
    val session = remember { NativePrayerLogSession() }
    val backS by rememberUpdatedState(onBack)
    val s = LocalStrings.current
    val lang = LocalLang.current
    val dark = LocalDark.current
    remember { PrayerLog.ensure() }
    StatusBarStyle(lightContent = dark)

    // اليوم المعروض (null: اليوم نفسه)، والعرض المختار، والشهر المعروض شهوراً قبل الحالي
    var picked by rememberSaveable { mutableStateOf<Int?>(null) }
    var view by rememberSaveable { mutableStateOf(PlogView.MONTH) }
    var backMonths by rememberSaveable { mutableIntStateOf(0) }
    var wake by remember { mutableIntStateOf(0) }

    // الحال تُبنى كل دقيقة والصفحة ظاهرة: يدخل وقت صلاة فتُفتح، ويبدأ يوم جديد عند الفجر
    var minute by remember { mutableIntStateOf(0) }
    val active = LocalPageActive.current
    LaunchedEffect(active, wake) {
        while (active) {
            minute++
            delay(60_000 - Clock.System.now().toEpochMilliseconds() % 60_000 + 50)
        }
    }
    val st = PrayerLog.state
    val place = AppSettings.place
    val placeSet = AppSettings.placeSet
    val method = AppSettings.method
    val hanafi = AppSettings.hanafi
    val now = remember(minute, active, place) { PrayerLog.now() }
    val today = remember(now, method, hanafi) { PrayerLog.today(now) }
    val oldest = remember(today) { PrayerLog.oldest(today) }
    val todayS by rememberUpdatedState(today)
    DisposableEffect(session) {
        session.onBack = { backS?.invoke() }
        session.onShow = { d -> picked = if (d >= todayS.toEpochDays()) null else d }
        session.onView = { view = it }
        session.onMonth = { d -> backMonths = (backMonths - d).coerceAtLeast(0) }
        session.onRefresh = { wake++ }
        onDispose { session.onBack = {}; session.onShow = {}; session.onView = {}; session.onMonth = {}; session.onRefresh = {} }
    }
    val day = picked?.let { LocalDate.fromEpochDays(it) }?.takeIf { it < today && it >= oldest } ?: today
    val times = remember(day, place, method, hanafi) { PrayerUtil.times(day) }
    val month = today.withDayOfMonth(1).plusMonths(-backMonths)

    val marks = st.day(day)
    val done = marks.count { it.done }
    val shape = st.shape(day)
    fun shapeKey(d: DayShape) = d.name.lowercase()

    val dayCard = linkedMapOf<String, Any?>(
        "epoch" to day.toEpochDays(),
        "title" to "${s.weekday(day)} ${s.greg(day)}", "hijri" to s.hijri(Hijri.toHijri(day)),
        "isToday" to (day == today), "canPrev" to (day > oldest), "canNext" to (day < today),
        "done" to done, "shape" to shapeKey(shape), "marks" to codes(marks),
        "status" to when (shape) { DayShape.FULL -> s.plogDayFull; DayShape.EXCUSED -> s.plogDayExcused; else -> s.plogOf(done) },
        "rows" to PrayerLog.KEYS.mapIndexed { i, k ->
            val entered = PrayerLog.entered(day, times, k, now)
            linkedMapOf<String, Any?>(
                "key" to k, "name" to s.prayer(k), "time" to if (placeSet) s.time(times[k]) else null,
                "mark" to marks[i].code.toString(), "state" to PlogView.state(s, marks[i], entered), "entered" to entered,
                "options" to if (!entered) emptyList<Any>() else PlogView.options(day, k, now, marks[i]).map { m ->
                    linkedMapOf("code" to m.code.toString(), "label" to PlogView.name(s, m))
                },
            )
        },
        "excused" to marks.any { it == PrayerMark.EXCUSED }, "canExcuse" to !marks.all { it.done },
        "hint" to if (PlogView.fresh(st)) s.plogHint else null,
    )

    val week = view == PlogView.WEEK
    val cells = remember(st, view, month, today) { if (week) PlogView.week(st, today) else PlogView.month(st, month, today) }
    val stats = remember(st, view, month, today, now) { if (week) PlogView.weekStats(today, now) else PlogView.monthStats(month, today, now) }
    val streak = remember(st, today) { st.streak(today) }
    val progress = linkedMapOf<String, Any?>(
        "title" to s.plogProgress, "view" to view, "weekLabel" to s.plogWeek, "monthLabel" to s.monthLabel,
        "monthTitle" to PlogView.monthTitle(s, month), "monthId" to month.toEpochDays(),
        "canBack" to (month > oldest), "canForward" to (backMonths > 0), "prevMonth" to s.prevMonth, "nextMonth" to s.nextMonth,
        "weekdays" to PlogView.WEEKDAYS.map { s.weekdaysShort[it] },
        "prayers" to PrayerLog.KEYS.map { s.prayer(it) },
        "lead" to cells.count { it == null },
        "days" to cells.filterNotNull().map { c ->
            linkedMapOf<String, Any?>(
                "epoch" to c.date.toEpochDays(), "n" to c.date.dayOfMonth, "weekday" to s.weekdaysShort[c.date.dayOfWeek.iso - 1],
                "marks" to codes(c.marks), "shape" to shapeKey(c.shape), "future" to c.future,
                "selected" to (c.date == day), "today" to (c.date == today),
                "label" to if (week) "${s.weekday(c.date)} ${s.greg(c.date)}" else s.greg(c.date), "state" to PlogView.describe(s, c),
            )
        },
        "onTime" to s.plogOnTime, "jamaah" to s.plogJamaah, "late" to s.plogLate,
        "partial" to s.plogPartial, "full" to s.plogDayFull, "excused" to s.plogDayExcused,
        "empty" to if (st.months.isEmpty()) s.plogProgressEmpty else null,
        "tiles" to listOf(
            linkedMapOf("value" to if (stats.expected > 0) PlogView.percent(stats) else "—", "label" to s.plogRate),
            linkedMapOf("value" to "${stats.jamaah}", "label" to s.plogJamaah),
            linkedMapOf("value" to "$streak", "label" to s.plogStreak),
        ),
    )

    val qada = linkedMapOf<String, Any?>(
        "title" to s.plogQadaTitle, "total" to st.qadaTotal, "left" to s.plogQadaLeft, "auto" to s.plogQadaAuto,
        "done" to s.plogQadaDone, "max" to PrayerLog.MAX_QADA,
        "plan" to if (st.qadaTotal > 0) s.plogQadaPlan(s.daysCount(st.qadaDays.toLong())) else null,
        "items" to PrayerLog.KEYS.map { k -> linkedMapOf("key" to k, "name" to s.prayer(k), "count" to st.qadaOf(k)) },
    )

    BoxWithConstraints(modifier) {
        val lead = LocalLeadingInset.current
        // عمودان على الشاشة العريضة كما في ToolPage (اليوم في الأول، والتقدّم والقضاء في الثاني)
        val wide = maxWidth - lead >= 840.dp
        val g = gutters(maxWidth, if (wide) SplitMax else TextColumnMax, lead)
        val cs = MaterialTheme.colorScheme
        val accent = LocalAccent.current
        val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + LocalBottomInset.current + 20.dp
        val json = Json.write(
            linkedMapOf<String, Any?>(
                "rtl" to lang.rtl, "dark" to dark,
                "top" to top.value.toDouble(), "bottom" to bottom.value.toDouble(),
                "start" to g.start.value.toDouble(), "end" to g.end.value.toDouble(), "lead" to lead.value.toDouble(),
                "wide" to wide,
                "canBack" to (onBack != null), "back" to s.back,
                "title" to s.plogTitle, "subtitle" to s.plogSubtitle,
                "prevDay" to s.prevDay, "nextDay" to s.nextDay, "todayLabel" to s.today, "todayPrayers" to s.plogToday,
                "optionsLabel" to s.plogOptions,
                "excuseDay" to s.plogExcuseDay, "excuseUndo" to s.plogExcuseUndo, "excuseDesc" to s.plogExcuseDesc,
                "day" to dayCard,
                "intro" to if (st.empty) linkedMapOf("title" to s.plogEmptyTitle, "body" to s.plogEmptyBody) else null,
                "progress" to progress, "qada" to qada,
                "c" to linkedMapOf(
                    "primary" to hex(cs.primary), "primaryContainer" to hex(cs.primaryContainer),
                    "onPrimaryContainer" to hex(cs.onPrimaryContainer), "background" to hex(cs.background),
                    "surface" to hex(cs.surface), "onSurface" to hex(cs.onSurface), "onSurfaceVariant" to hex(cs.onSurfaceVariant),
                    "outlineVariant" to hex(cs.outlineVariant), "gold" to hex(Gold), "goldDeep" to hex(GoldDeep),
                    "hero1" to hex(BrandGreen.recolor(accent)), "hero2" to hex(BrandGreenDeep.recolor(accent)),
                ),
                "onPrimary" to hex(cs.onPrimary),
            )
        )
        session.prime(json)
        SideEffect { session.publish(json) }
        UIKitViewController(
            factory = { NativePrayerLog.make(session) },
            modifier = Modifier.fillMaxSize(),
            properties = UIKitInteropProperties(
                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                isNativeAccessibilityEnabled = true,
            ),
        )
    }
}
