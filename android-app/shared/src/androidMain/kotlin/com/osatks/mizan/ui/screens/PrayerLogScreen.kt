package com.osatks.mizan.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osatks.mizan.core.AppSettings
import com.osatks.mizan.core.DayShape
import com.osatks.mizan.core.Hijri
import com.osatks.mizan.core.PrayerLog
import com.osatks.mizan.core.PrayerLogState
import com.osatks.mizan.core.PrayerMark
import com.osatks.mizan.core.minusDays
import com.osatks.mizan.core.plusDays
import com.osatks.mizan.core.plusMonths
import com.osatks.mizan.core.withDayOfMonth
import com.osatks.mizan.core.iso
import com.osatks.mizan.i18n.LocalStrings
import com.osatks.mizan.i18n.Strings
import com.osatks.mizan.i18n.greg
import com.osatks.mizan.i18n.hijri
import com.osatks.mizan.i18n.prayer
import com.osatks.mizan.i18n.time
import com.osatks.mizan.i18n.weekday
import com.osatks.mizan.ui.DayInk
import com.osatks.mizan.ui.FormStepperControl
import com.osatks.mizan.ui.GlassMenu
import com.osatks.mizan.ui.LocalPageActive
import com.osatks.mizan.ui.MenuEntry
import com.osatks.mizan.ui.MenuGroupGap
import com.osatks.mizan.ui.MenuItem
import com.osatks.mizan.ui.Motion
import com.osatks.mizan.ui.PrayerCheck
import com.osatks.mizan.ui.Reveal
import com.osatks.mizan.ui.RollingText
import com.osatks.mizan.ui.SectionCard
import com.osatks.mizan.ui.Segmented
import com.osatks.mizan.ui.ToolPage
import com.osatks.mizan.ui.dayInk
import com.osatks.mizan.ui.drawDayCell
import com.osatks.mizan.ui.drawMarkStar
import com.osatks.mizan.ui.drawPrayerRing
import com.osatks.mizan.ui.pressScale
import com.osatks.mizan.ui.star8Path
import com.osatks.mizan.ui.starBackdrop
import com.osatks.mizan.ui.theme.BrandGreenDeep
import com.osatks.mizan.ui.theme.Gold
import com.osatks.mizan.ui.theme.HeroBrush
import com.osatks.mizan.ui.theme.themed
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/**
 * سجل الصلاة: بطاقة اليوم (حلقة بخمسة أقواس حول نجمة ثمانية، والصلوات الخمس تُسجَّل بلمسة، والأيام السابقة بالسهمين)،
 * والتقدّم في آخر سبعة أيام وفي الشهر، والقضاء — كما في iPhone (NativePrayerLog.swift). الحال كلها في [PrayerLog]،
 * فما يُسجَّل هنا يظهر في شاشة المواقيت والرئيسية في اللحظة نفسها.
 */
@Composable
fun PrayerLogScreen(onBack: () -> Unit) {
    val s = LocalStrings.current
    remember { PrayerLog.ensure() }
    val st = PrayerLog.state
    // الوقت بالموقع المختار كل دقيقة والصفحة ظاهرة: يدخل وقت صلاة فتُفتح، ويبدأ يوم جديد عند الفجر
    var now by remember { mutableStateOf(PrayerLog.now()) }
    val active = LocalPageActive.current
    val place = AppSettings.place
    LaunchedEffect(active, place) {
        while (true) {
            now = PrayerLog.now()
            if (!active) break
            delay(60_000L - Clock.System.now().toEpochMilliseconds() % 60_000L + 50L)
        }
    }
    val method = AppSettings.method
    val hanafi = AppSettings.hanafi
    val today = remember(now, place, method, hanafi) { PrayerLog.today(now) }
    val oldest = remember(today) { PrayerLog.oldest(today) }
    // اليوم المعروض؛ null: اليوم نفسه، فيتبع تبدّله
    var picked by rememberSaveable { mutableStateOf<Int?>(null) }
    val day = picked?.let { LocalDate.fromEpochDays(it) }?.takeIf { it < today && it >= oldest } ?: today
    var toTop by remember { mutableIntStateOf(0) }
    val show: (LocalDate) -> Unit = { d -> picked = if (d >= today) null else d.coerceAtLeast(oldest).toEpochDays() }

    ToolPage(s.plogTitle, s.plogSubtitle, onBack, sharedKey = "prayerlog", icon = TOOL_ICONS["prayerlog"], toTop = toTop) {
        if (!AppSettings.placeSet) item(key = "place") { LocationNeededCard() }
        item(key = "day") { DayCard(s, st, day, today, oldest, now, show) }
        if (st.empty) item(key = "start") { StartCard(s) }
        side(key = "progress") { ProgressCard(s, st, day, today, oldest, now) { d -> show(d); toTop++ } }
        side(key = "qada") { QadaCard(s, st) }
    }
}

/** حجم خط يكبر مع إعداد النظام حتى [max] نقطة فقط: لنص في خانة ثابتة المقاس (داخل النجمة وفي الشبكة) */
@Composable
private fun capped(size: Float, max: Float): TextUnit = with(LocalDensity.current) { minOf(size.sp.toPx(), max.dp.toPx()).toSp() }

// ---------- بطاقة اليوم ----------

@Composable
private fun DayCard(s: Strings, st: PrayerLogState, day: LocalDate, today: LocalDate, oldest: LocalDate, now: LocalDateTime, show: (LocalDate) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Surface(
        shape = RoundedCornerShape(24.dp), color = cs.surface, border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = .8f)),
        shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            DayHero(s, st, day, today, oldest, show)
            Column(Modifier.padding(horizontal = 10.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // يوم آخر ينزلق من جهة السهم المضغوط، كما في شاشة المواقيت
                AnimatedContent(
                    targetState = day,
                    transitionSpec = {
                        val sign = (if (targetState > initialState) 1 else -1) * (if (rtl) -1 else 1)
                        val slide = if (Motion.reduced) 0 else 3
                        (slideInHorizontally(tween(Motion.MEDIUM, easing = Motion.Decelerate)) { w -> if (slide == 0) 0 else sign * w / slide } + fadeIn(tween(Motion.MEDIUM))) togetherWith
                            (slideOutHorizontally(tween(Motion.MEDIUM, easing = Motion.Decelerate)) { w -> if (slide == 0) 0 else -sign * w / slide } + fadeOut(tween(Motion.SHORT))) using
                            SizeTransform(clip = false)
                    },
                    label = "logDay",
                ) { d ->
                    val times = remember(d, AppSettings.place, AppSettings.method, AppSettings.hanafi) { PrayerUtil.times(d) }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PrayerLog.KEYS.forEach { k ->
                            PrayerRow(
                                s, d, k, st.mark(d, k), entered = PrayerLog.entered(d, times, k, now), now,
                                // قبل اختيار الموقع لا يُعرف وقت الصلاة فيه
                                time = if (AppSettings.placeSet) s.time(times[k]) else null,
                            )
                        }
                    }
                }
                if (PlogView.fresh(st)) Text(s.plogHint, Modifier.padding(horizontal = 8.dp), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                ExcuseRow(s, st, day)
            }
        }
    }
}

/** أعلى بطاقة اليوم بتدرج لون التطبيق: السهمان والتاريخان، والحلقة وعدد ما صُلّي داخل نجمتها، وحال اليوم أو العودة إلى اليوم */
@Composable
private fun DayHero(s: Strings, st: PrayerLogState, day: LocalDate, today: LocalDate, oldest: LocalDate, show: (LocalDate) -> Unit) {
    val marks = st.day(day)
    val done = marks.count { it.done }
    val shape = st.shape(day)
    Column(
        Modifier.fillMaxWidth().background(HeroBrush)
            .starBackdrop(Color.White.copy(alpha = .05f), 120.dp, Alignment.BottomEnd, 10.dp, 10.dp, 120_000)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HeroArrow(Icons.AutoMirrored.Filled.KeyboardArrowLeft, s.prevDay, enabled = day > oldest) { show(day.minusDays(1)) }
            Column(
                Modifier.weight(1f).padding(horizontal = 6.dp).semantics(mergeDescendants = true) { heading() },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("${s.weekday(day)} ${s.greg(day)}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(s.hijri(Hijri.toHijri(day)), color = Color.White.copy(alpha = .8f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            }
            HeroArrow(Icons.AutoMirrored.Filled.KeyboardArrowRight, s.nextDay, enabled = day < today) { show(day.plusDays(1)) }
        }
        Spacer(Modifier.height(12.dp))
        val status = when (shape) { DayShape.FULL -> s.plogDayFull; DayShape.EXCUSED -> s.plogDayExcused; else -> s.plogOf(done) }
        Box(
            Modifier.size(136.dp).semantics { contentDescription = status; liveRegion = LiveRegionMode.Polite },
            contentAlignment = Alignment.Center,
        ) {
            DayRing(marks, shape, day)
            if (shape != DayShape.EXCUSED) CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                val ink by animateColorAsState(if (shape == DayShape.FULL) BrandGreenDeep.themed else Color.White, tween(Motion.MEDIUM), label = "ringInk")
                Row(Modifier.clearAndSetSemantics {}, verticalAlignment = Alignment.CenterVertically) {
                    RollingText("$done", MaterialTheme.typography.headlineLarge.copy(fontSize = capped(32f, 34f), lineHeight = capped(40f, 42f), fontWeight = FontWeight.Black), ink)
                    Text("/5", color = ink.copy(alpha = .75f), fontSize = capped(16f, 17f), fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        // سطر الحال بارتفاع ثابت، فلا تتحرك الصفوف تحته
        Box(Modifier.heightIn(min = 36.dp), contentAlignment = Alignment.Center) {
            when {
                day != today -> {
                    val src = remember { MutableInteractionSource() }
                    Row(
                        Modifier.pressScale(src, .95f).clip(CircleShape).background(Color.White.copy(alpha = .16f))
                            .clickable(src, ripple(), role = Role.Button) { show(today) }.padding(horizontal = 16.dp, vertical = 8.dp),
                    ) { Text(s.today, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
                }
                shape == DayShape.FULL || shape == DayShape.EXCUSED ->
                    Text(status, Modifier.clearAndSetSemantics {}, color = Gold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                else -> Text(s.plogToday, color = Color.White.copy(alpha = .85f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun HeroArrow(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Box(
        Modifier.size(44.dp).alpha(if (enabled) 1f else .3f).pressScale(src, .88f).clip(CircleShape).background(Color.White.copy(alpha = .14f))
            .clickable(src, ripple(), enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(24.dp)) }
}

/**
 * حلقة اليوم: خمسة أقواس تمتلئ ذهباً صلاةً بعد صلاة، وفي وسطها نجمة ثمانية تُضاء حين يكتمل اليوم وتخرج منها نجمة
 * تتلاشى مرة واحدة (لا مع فتح يوم مكتمل من قبل، ولا والحركة مقلَّلة)
 */
@Composable
private fun DayRing(marks: List<PrayerMark>, shape: DayShape, day: LocalDate) {
    val still = Motion.reduced
    val fills = PrayerLog.KEYS.indices.map { i ->
        animateFloatAsState(if (marks[i].done) 1f else 0f, if (still) snap() else spring(dampingRatio = .78f, stiffness = 170f), label = "arc$i")
    }
    val full = shape == DayShape.FULL
    val lit by animateFloatAsState(if (full) 1f else 0f, if (still) snap() else spring(dampingRatio = .5f, stiffness = 210f), label = "star")
    val halo = remember { Animatable(1f) }
    var was by remember(day) { mutableStateOf(full) }
    LaunchedEffect(day, full) {
        if (full && !was && !still) { was = true; halo.snapTo(0f); halo.animateTo(1f, tween(1100, easing = Motion.Decelerate)) } else { was = full; halo.snapTo(1f) }
    }
    Canvas(Modifier.fillMaxSize()) {
        val c = Offset(size.width / 2, size.height / 2)
        val stroke = 8.dp.toPx()
        val r = size.minDimension / 2 - stroke / 2 - 1.dp.toPx()
        drawPrayerRing(
            c, r, stroke, Color.White.copy(alpha = .16f), fill = { fills[it].value },
            // ما صُلّي بعد وقته أخفت قليلاً
            color = { i -> if (marks[i] == PrayerMark.LATE) Gold.copy(alpha = .62f) else Gold },
        )
        heroStar(c, r * .66f, lit, soft = shape == DayShape.EXCUSED)
        val h = halo.value
        if (h < 1f) drawPath(star8Path(c, r * (.66f + h * .62f)), Gold.copy(alpha = (1f - h) * .7f), style = Stroke(2.dp.toPx(), join = StrokeJoin.Round))
    }
}

private fun DrawScope.heroStar(c: Offset, r: Float, lit: Float, soft: Boolean) {
    val star = star8Path(c, r)
    drawPath(star, Color.White.copy(alpha = if (soft) .16f else .07f))
    drawPath(star, Color.White.copy(alpha = .26f), style = Stroke(1.2.dp.toPx(), join = StrokeJoin.Round))
    if (lit > .01f) drawPath(star8Path(c, r * (.7f + .3f * lit)), Gold.copy(alpha = lit.coerceIn(0f, 1f)))
}

/** أيقونات خيارات الصلاة */
private fun optionIcon(m: PrayerMark): ImageVector = when (m) {
    PrayerMark.PRAYED -> Icons.Filled.Check
    PrayerMark.JAMAAH -> Icons.Filled.Groups
    PrayerMark.LATE -> Icons.Filled.History
    PrayerMark.MISSED -> Icons.Filled.Replay
    PrayerMark.EXCUSED -> Icons.Filled.Spa
    PrayerMark.NONE -> Icons.Filled.Close
}

/** صف صلاة: لمسة تسجّلها، وضغطة مطولة (أو زر الخيارات) تختار حالها؛ والتي لم يدخل وقتها خافتة بوقتها */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PrayerRow(s: Strings, d: LocalDate, key: String, mark: PrayerMark, entered: Boolean, now: LocalDateTime, time: String?) {
    val cs = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    var menu by remember { mutableStateOf(false) }
    val src = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(16.dp)
    val bg by animateColorAsState(if (mark.done) cs.primaryContainer.copy(alpha = .75f) else cs.background.copy(alpha = .6f), tween(Motion.MEDIUM), label = "logRow")
    val options = if (entered) remember(d, key, now, mark) { PlogView.options(d, key, now, mark) } else emptyList()
    val pick: (PrayerMark) -> Unit = { m ->
        if (PrayerLog.mark(d, key, m)) haptic.prayerMarked(m != PrayerMark.NONE, m.done && PrayerLog.state.full(d))
    }
    val state = PlogView.state(s, mark, entered)
    Row(
        Modifier.fillMaxWidth().pressScale(src, .985f).clip(shape).background(bg)
            .combinedClickable(
                src, ripple(), enabled = entered, role = Role.Checkbox, onLongClickLabel = s.plogOptions,
                onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); menu = true },
            ) { haptic.togglePrayer(d, key) }
            .semantics(mergeDescendants = true) {
                stateDescription = state
                if (!entered) disabled()
                customActions = options.filter { it != mark }.map { m -> CustomAccessibilityAction(PlogView.name(s, m)) { pick(m); true } }
            }
            .alpha(if (entered) 1f else .55f)
            .heightIn(min = 60.dp).padding(start = 12.dp, end = if (entered) 2.dp else 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PrayerCheck(mark, 30.dp, enabled = entered)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(s.prayer(key), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = if (mark.done) cs.onPrimaryContainer else cs.onSurface)
            if (mark != PrayerMark.NONE) Text(
                state, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.bodySmall,
                fontWeight = if (mark == PrayerMark.JAMAAH) FontWeight.SemiBold else FontWeight.Normal, color = cs.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        if (time != null) Text(time, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurfaceVariant, maxLines = 1)
        if (entered) Box {
            val more = remember { MutableInteractionSource() }
            Box(
                // قارئ الشاشة يصل إلى الخيارات من إجراءات الصف نفسه
                Modifier.size(width = 40.dp, height = 44.dp).clip(CircleShape).clickable(more, ripple()) { menu = true }.clearAndSetSemantics {},
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.MoreVert, null, Modifier.size(20.dp), tint = cs.onSurfaceVariant.copy(alpha = .7f)) }
            GlassMenu(menu, { menu = false }, menuEntries(s, options, mark, pick), title = s.prayer(key), width = 230.dp)
        }
    }
}

/** خيارات الصلاة في القائمة: ما صُلّي منها، ثم العذر، ثم إزالة التسجيل */
private fun menuEntries(s: Strings, options: List<PrayerMark>, mark: PrayerMark, pick: (PrayerMark) -> Unit): List<MenuEntry> = buildList {
    options.forEach { m ->
        if (m == PrayerMark.EXCUSED || (m == PrayerMark.NONE && PrayerMark.EXCUSED !in options)) add(MenuGroupGap)
        add(MenuItem(PlogView.name(s, m), optionIcon(m), checked = m == mark && m != PrayerMark.NONE) { pick(m) })
    }
}

/** «هذا اليوم بعذر»: زر هادئ أسفل البطاقة، وحين يُعلَّم يظهر معناه ورفعه. لا يظهر ليوم صُلّيت صلواته كلها */
@Composable
private fun ExcuseRow(s: Strings, st: PrayerLogState, day: LocalDate) {
    val marks = st.day(day)
    val excused = marks.any { it == PrayerMark.EXCUSED }
    if (!excused && marks.all { it.done }) return
    val cs = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val src = remember { MutableInteractionSource() }
    Column(Modifier.padding(horizontal = 2.dp)) {
        Reveal(excused) {
            Text(s.plogExcuseDesc, Modifier.padding(horizontal = 6.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        Row(
            Modifier.pressScale(src, .97f).clip(CircleShape)
                .clickable(src, ripple(), role = Role.Button) {
                    haptic.performHapticFeedback(if (excused) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                    PrayerLog.excuseDay(day, !excused)
                }
                .heightIn(min = 44.dp).padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(if (excused) Icons.Filled.Close else Icons.Filled.Spa, null, Modifier.size(17.dp), tint = cs.onSurfaceVariant)
            Spacer(Modifier.width(8.dp))
            Text(if (excused) s.plogExcuseUndo else s.plogExcuseDay, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = cs.onSurfaceVariant)
        }
    }
}

/** قبل أول تسجيل: دعوة هادئة، وأين يُحفظ السجل */
@Composable
private fun StartCard(s: Strings) {
    val cs = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(22.dp), color = cs.primaryContainer, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(46.dp)) {
                val c = Offset(size.width / 2, size.height / 2)
                val r = size.minDimension / 2 - 1.dp.toPx()
                drawPath(star8Path(c, r), Gold.copy(alpha = .22f))
                drawPath(star8Path(c, r), Gold, style = Stroke(1.4.dp.toPx(), join = StrokeJoin.Round))
                drawPath(star8Path(c, r * .42f), Gold)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(s.plogEmptyTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = cs.onPrimaryContainer)
                Spacer(Modifier.height(2.dp))
                Text(s.plogEmptyBody, style = MaterialTheme.typography.bodyMedium, color = cs.onPrimaryContainer.copy(alpha = .85f))
            }
        }
    }
}

// ---------- التقدّم ----------

/** آخر سبعة أيام (جدول الصلوات بنجوم صغيرة) أو الشهر (حلقة لكل يوم، ونجمة لليوم المكتمل)، وأرقام الفترة المعروضة */
@Composable
private fun ProgressCard(s: Strings, st: PrayerLogState, day: LocalDate, today: LocalDate, oldest: LocalDate, now: LocalDateTime, onOpen: (LocalDate) -> Unit) {
    var view by rememberSaveable { mutableStateOf(PlogView.MONTH) }
    // الشهر المعروض شهوراً قبل الحالي
    var back by rememberSaveable { mutableIntStateOf(0) }
    val month = today.withDayOfMonth(1).plusMonths(-back)
    val ink = dayInk()
    SectionCard(s.plogProgress) {
        Segmented(listOf(PlogView.WEEK to s.plogWeek, PlogView.MONTH to s.monthLabel), view) { view = it }
        if (view == PlogView.WEEK) WeekTable(s, PlogView.week(st, today), day, today, ink, onOpen)
        else MonthGrid(s, st, month, day, today, ink, canBack = month > oldest, canForward = back > 0, move = { back = (back + it).coerceAtLeast(0) }, onOpen = onOpen)
        Legend(s, view, ink)
        if (st.months.isEmpty()) Text(s.plogProgressEmpty, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        else {
            val stats = remember(st, view, month, today, now) { if (view == PlogView.WEEK) PlogView.weekStats(today, now) else PlogView.monthStats(month, today, now) }
            val streak = remember(st, today) { st.streak(today) }
            Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LogTile(if (stats.expected > 0) PlogView.percent(stats) else "—", s.plogRate)
                LogTile("${stats.jamaah}", s.plogJamaah)
                LogTile("$streak", s.plogStreak)
            }
        }
    }
}

@Composable
private fun RowScope.LogTile(value: String, label: String) {
    Surface(
        Modifier.weight(1f).fillMaxHeight().semantics(mergeDescendants = true) {}, shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .7f),
    ) {
        Column(Modifier.padding(vertical = 12.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            RollingText(value, MaterialTheme.typography.titleLarge, MaterialTheme.colorScheme.primary)
            Text(label, fontSize = 12.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** الأيام السبعة أعمدةً والصلوات صفوفاً؛ العمود كله يُلمس فيُفتح يومه */
@Composable
private fun WeekTable(s: Strings, cells: List<PlogCell>, day: LocalDate, today: LocalDate, ink: DayInk, onOpen: (LocalDate) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val head = 46.dp
    val row = 34.dp
    Row {
        Column(Modifier.weight(2.1f).clearAndSetSemantics {}) {
            Spacer(Modifier.height(head))
            PrayerLog.KEYS.forEach { k ->
                Box(Modifier.height(row), contentAlignment = Alignment.CenterStart) {
                    Text(s.prayer(k), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        cells.forEach { c ->
            val src = remember { MutableInteractionSource() }
            val shape = RoundedCornerShape(12.dp)
            Column(
                Modifier.weight(1f).pressScale(src, .94f).clip(shape)
                    .background(if (c.date == day) cs.primaryContainer.copy(alpha = .8f) else Color.Transparent)
                    .then(if (c.date == today) Modifier.border(1.4.dp, Gold, shape) else Modifier)
                    .clickable(src, ripple(), role = Role.Button) { onOpen(c.date) }
                    .clearAndSetSemantics {
                        contentDescription = "${s.weekday(c.date)} ${s.greg(c.date)}"; stateDescription = PlogView.describe(s, c)
                        selected = c.date == day; role = Role.Button
                    }
                    .padding(bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.height(head), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(s.weekdaysShort[c.date.dayOfWeek.iso - 1], fontSize = capped(10f, 12f), lineHeight = capped(13f, 15f), color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${c.date.dayOfMonth}", fontSize = capped(14f, 17f), lineHeight = capped(18f, 21f), fontWeight = FontWeight.Bold, color = if (c.date == today) cs.primary else cs.onSurface)
                }
                c.marks.forEach { m -> Canvas(Modifier.fillMaxWidth().height(row)) { drawMarkStar(m, ink, 9.dp.toPx()) } }
            }
        }
    }
}

/** شبكة الشهر: اسمه بين سهمين، وأيامه حلقات ونجوم؛ لمس يوم يفتحه في بطاقة اليوم */
@Composable
private fun MonthGrid(
    s: Strings, st: PrayerLogState, month: LocalDate, day: LocalDate, today: LocalDate, ink: DayInk,
    canBack: Boolean, canForward: Boolean, move: (Int) -> Unit, onOpen: (LocalDate) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GridArrow(Icons.AutoMirrored.Filled.KeyboardArrowLeft, s.prevMonth, canBack) { move(1) }
            RollingText(PlogView.monthTitle(s, month), MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp), cs.onSurface, Modifier.weight(1f), TextAlign.Center)
            GridArrow(Icons.AutoMirrored.Filled.KeyboardArrowRight, s.nextMonth, canForward) { move(-1) }
        }
        Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
            PlogView.WEEKDAYS.forEach {
                Text(s.weekdaysShort[it], Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, color = cs.onSurfaceVariant, maxLines = 1)
            }
        }
        AnimatedContent(
            targetState = month,
            transitionSpec = {
                val sign = (if (targetState > initialState) 1 else -1) * (if (rtl) -1 else 1)
                val on = !Motion.reduced
                (slideInHorizontally(tween(Motion.MEDIUM, easing = Motion.Decelerate)) { w -> if (on) sign * w / 2 else 0 } + fadeIn(tween(Motion.MEDIUM))) togetherWith
                    (slideOutHorizontally(tween(Motion.MEDIUM, easing = Motion.Decelerate)) { w -> if (on) -sign * w / 2 else 0 } + fadeOut(tween(Motion.SHORT))) using
                    SizeTransform(clip = true)
            },
            label = "logMonth",
        ) { m ->
            val cells = remember(st, m, today) { PlogView.month(st, m, today) }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                cells.chunked(7).forEach { week ->
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (i in 0 until 7) {
                            val c = week.getOrNull(i)
                            if (c == null) Spacer(Modifier.weight(1f)) else DayCell(s, c, c.date == day, c.date == today, ink, Modifier.weight(1f)) { onOpen(c.date) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GridArrow(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Box(
        Modifier.size(40.dp).alpha(if (enabled) 1f else .35f).pressScale(src, .88f).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(src, ripple(), enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp)) }
}

@Composable
private fun DayCell(s: Strings, c: PlogCell, selected: Boolean, isToday: Boolean, ink: DayInk, modifier: Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val src = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier.aspectRatio(1f).pressScale(src, .88f).clip(shape)
            .background(if (selected) cs.primaryContainer.copy(alpha = .8f) else Color.Transparent)
            .then(if (isToday) Modifier.border(1.4.dp, Gold, shape) else Modifier)
            .clickable(src, ripple(), enabled = !c.future, role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = s.greg(c.date)
                if (!c.future) stateDescription = PlogView.describe(s, c)
                this.selected = selected
                role = Role.Button
            }
            .drawBehind { if (!c.future) drawDayCell(c.shape, c.marks, ink) },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "${c.date.dayOfMonth}", fontSize = capped(12f, 15f), fontWeight = if (c.shape == DayShape.EMPTY) FontWeight.Medium else FontWeight.Bold, maxLines = 1,
            color = when { c.shape == DayShape.FULL && !c.future -> cs.onPrimary; c.future -> cs.onSurfaceVariant.copy(alpha = .4f); else -> cs.onSurface },
        )
    }
}

/** معاني الرموز في الشبكة المعروضة */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legend(s: Strings, view: String, ink: DayInk) {
    FlowRow(Modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (view == PlogView.WEEK) {
            listOf(PrayerMark.PRAYED, PrayerMark.JAMAAH, PrayerMark.LATE).forEach { m -> LegendItem(PlogView.name(s, m)) { drawMarkStar(m, ink, size.minDimension / 2 - 1.dp.toPx()) } }
        } else {
            val some = listOf(PrayerMark.PRAYED, PrayerMark.PRAYED, PrayerMark.PRAYED, PrayerMark.NONE, PrayerMark.NONE)
            LegendItem(s.plogPartial) { drawPrayerRing(center, size.minDimension / 2 - 2.dp.toPx(), 2.dp.toPx(), ink.track, { if (some[it].done) 1f else 0f }, { ink.done }) }
            LegendItem(s.plogDayFull) { drawDayCell(DayShape.FULL, some, ink) }
            LegendItem(s.plogDayExcused) { drawDayCell(DayShape.EXCUSED, some, ink) }
        }
    }
}

@Composable
private fun LegendItem(text: String, draw: DrawScope.() -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(18.dp)) { draw() }
        Spacer(Modifier.width(5.dp))
        Text(text, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ---------- القضاء ----------

/** القضاء: مجموع الباقي، ولكل صلاة عددها بزرَّي − و + و«قضيت واحدة»، ومتى تكتمل إن قُضيت واحدة من كل صلاة كل يوم */
@Composable
private fun QadaCard(s: Strings, st: PrayerLogState) {
    val cs = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    SectionCard(s.plogQadaTitle) {
        Column(Modifier.semantics(mergeDescendants = true) {}) {
            RollingText("${st.qadaTotal}", MaterialTheme.typography.headlineLarge.copy(fontSize = 36.sp, fontWeight = FontWeight.Black), cs.primary)
            Text(s.plogQadaLeft, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
        }
        PrayerLog.KEYS.forEach { k ->
            QadaRow(s, k, st.qadaOf(k)) { haptic.performHapticFeedback(HapticFeedbackType.Confirm); PrayerLog.qadaDone(k) }
        }
        Reveal(st.qadaTotal > 0) {
            Text(s.plogQadaPlan(s.daysCount(st.qadaDays.toLong())), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = cs.onSurface)
        }
        Text(s.plogQadaAuto, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
    }
}

@Composable
private fun QadaRow(s: Strings, key: String, count: Int, onDone: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(16.dp), color = cs.background.copy(alpha = .6f)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(PRAYER_ICONS[key] ?: Icons.Outlined.Schedule, null, Modifier.size(18.dp), tint = Gold)
                    Spacer(Modifier.width(8.dp))
                    Text(s.prayer(key), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = cs.onSurface)
                }
                Reveal(count > 0) {
                    val src = remember { MutableInteractionSource() }
                    Row(
                        Modifier.padding(top = 8.dp).pressScale(src, .94f).clip(CircleShape).background(cs.primaryContainer)
                            .clickable(src, ripple(), role = Role.Button, onClick = onDone)
                            .clearAndSetSemantics { contentDescription = "${s.plogQadaDone}: ${s.prayer(key)}" }
                            .heightIn(min = 36.dp).padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Check, null, Modifier.size(16.dp), tint = cs.primary)
                        Spacer(Modifier.width(6.dp))
                        Text(s.plogQadaDone, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = cs.primary)
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.semantics { contentDescription = "${s.prayer(key)}: $count" }) {
                RollingText("$count", MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp), if (count > 0) cs.primary else cs.onSurfaceVariant, Modifier.clearAndSetSemantics {})
            }
            Spacer(Modifier.width(10.dp))
            FormStepperControl(count, { v -> if (v > count) PrayerLog.qadaPlus(key) else if (v < count) PrayerLog.qadaDone(key) }, 0, PrayerLog.MAX_QADA)
        }
    }
}
