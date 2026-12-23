package com.osatks.mizan.ui.screens

import com.osatks.mizan.core.*
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.ui.graphics.luminance
import com.osatks.mizan.ui.quran.surahName
import com.osatks.mizan.ui.theme.GoldDeep
import com.osatks.mizan.i18n.time
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LongState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LocalPinnableContainer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osatks.mizan.core.AppSettings
import com.osatks.mizan.core.Hijri
import com.osatks.mizan.i18n.LocalLang
import com.osatks.mizan.i18n.LocalStrings
import com.osatks.mizan.i18n.hijri
import com.osatks.mizan.i18n.placeName
import com.osatks.mizan.i18n.prayer
import com.osatks.mizan.i18n.weekday
import com.osatks.mizan.quran.QuranPrefs
import com.osatks.mizan.quran.QuranProgress
import com.osatks.mizan.ui.FitLabel
import com.osatks.mizan.ui.LivingSky
import com.osatks.mizan.ui.SkyArt
import com.osatks.mizan.ui.theme.LocalDark
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.osatks.mizan.ui.LocalBottomInset
import com.osatks.mizan.ui.LocalLeadingInset
import com.osatks.mizan.ui.gutters
import androidx.compose.foundation.layout.BoxWithConstraints
import com.osatks.mizan.ui.GlassTopBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import com.osatks.mizan.ui.quran.ContinueCard
import com.osatks.mizan.ui.quran.quranStyle
import com.osatks.mizan.ui.RevealState
import com.osatks.mizan.ui.RollingText
import com.osatks.mizan.ui.starBackdrop
import com.osatks.mizan.ui.pressScale
import com.osatks.mizan.ui.reveal
import com.osatks.mizan.ui.sharedCard
import com.osatks.mizan.ui.sharedIcon
import com.osatks.mizan.ui.theme.Gold
import com.osatks.mizan.ui.theme.HeroBrush
import kotlinx.datetime.LocalDate

/** ترتيب الأدوات وأيقوناتها (تشترك فيها الرئيسية والبحث ورؤوس الصفحات) */
val TOOL_ORDER = listOf("zakat", "inheritance", "prayer", "prayerlog", "qibla", "mosques", "adhkar", "hijri", "events", "fasting", "tasbih", "kids", "fitr", "age", "fidya")
val TOOL_ICONS: Map<String, ImageVector> = mapOf(
    "zakat" to Icons.Filled.AccountBalanceWallet,
    "inheritance" to Icons.Filled.Groups,
    "prayer" to Icons.Filled.Schedule,
    "qibla" to Icons.Filled.Explore,
    "mosques" to Icons.Filled.Mosque,
    "hijri" to Icons.Filled.DateRange,
    "events" to Icons.Filled.Event,
    "tasbih" to Icons.Filled.TouchApp,
    "adhkar" to Icons.Filled.AutoAwesome,
    "fitr" to Icons.Filled.Eco,
    "age" to Icons.Filled.Cake,
    "fidya" to Icons.Filled.VolunteerActivism,
    "fasting" to Icons.Filled.NightsStay,
    "prayerlog" to Icons.Filled.EventAvailable,
    "kids" to Icons.Filled.ChildCare,
)

@Composable
fun HomeScreen(open: (String) -> Unit) {
    QuranPrefs.ensure()
    QuranProgress.ensure()
    PrayerLog.ensure()
    // في iOS تُعرض هذه قبل اختيار الموقع فقط (ففيها طلبه)، وبعده الرئيسية بواجهة النظام (PlatformRoute.ios.kt)
    val s = LocalStrings.current
    val lang = LocalLang.current
    val ht = com.osatks.mizan.i18n.HomeText.of(lang.code)
    var showLang by remember { mutableStateOf(false) }
    // العدّ كل ثانية والصفحة ظاهرة فقط (تبقى حية تحت غيرها في iOS)، ولا يقرؤه إلا نص العدّاد: الصفحة نفسها تُعاد
    // مرة في الدقيقة، أو حين يدخل وقت
    val active = com.osatks.mizan.ui.LocalPageActive.current
    val second = rememberSecond(active)
    val now = rememberHomeNow(second, active)
    val today = now.date
    val next = remember(now, AppSettings.place, AppSettings.method, AppSettings.hanafi) { PrayerUtil.next() }
    val times = remember(today, AppSettings.place, AppSettings.method, AppSettings.hanafi) { PrayerUtil.times(today) }
    val dark = LocalDark.current
    val sky = remember(now, times, dark) { skyAt(now, times, dark) }
    val rings = remember(now, active, PrayerLog.state, QuranProgress.todayCount, QuranProgress.planDays) { DayRings.current() }
    val reveal = com.osatks.mizan.ui.rememberRevealState()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val haze = rememberHazeState()
    val lead = LocalLeadingInset.current
    BoxWithConstraints(Modifier.fillMaxSize()) { androidx.compose.runtime.key(com.osatks.mizan.ui.theme.LocalThemeKey.current) {
    // المحتوى في الوسط بعرض أقصاه 1040 (والأدوات في تبويبها: ToolsScreen)
    val g = gutters(maxWidth, HomeMax, lead)
    val list = rememberLazyListState()
    val pad = Modifier.padding(start = g.start, end = g.end)
    // هاتف بالعرض: سماء أقصر، فتبقى المواقيت في متناول النظر
    val band = if (maxHeight < 480.dp) 76.dp else SkyArt.BAND.dp
    val wide = maxWidth - g.start - g.end >= 640.dp
    LazyColumn(state = list, modifier = Modifier.fillMaxSize().hazeSource(haze), contentPadding = PaddingValues(bottom = 20.dp + bottom + LocalBottomInset.current)) {
        kept {
            HomeHeader(sky, times, next, now, second, g.start, g.end, band, reveal, open, onLanguage = { showLang = true })
        }
        if (!AppSettings.placeSet) kept {
            // قبل اختيار الموقع: نطلبه بدل عرض مواقيت مكة على أنها مواقيت المستخدم
            LocationNeededCard(pad.padding(top = 16.dp))
        }
        kept {
            SectionHeader(
                com.osatks.mizan.widget.WidgetText.of(lang.code).prayerTimes, pad.padding(top = 10.dp).reveal(reveal, 4),
                trailing = s.placeName(AppSettings.place), trailingIcon = Icons.Outlined.LocationOn,
            ) { open("prayer") }
        }
        kept { PrayerGrid(times, next, now, second, pad.reveal(reveal, 5)) { open("prayer") } }
        kept { YourDayCard(rings, wide, pad.padding(top = 14.dp).reveal(reveal, 6), open) }
        kept { SectionHeader(ht.daily, pad.padding(top = 22.dp).reveal(reveal, 6)) }
        kept { DailyRow(pad.reveal(reveal, 7), open) }
        kept {
            // القرآن الكريم: متابعة القراءة من آخر موضع، أو البدء
            Box(pad.padding(top = 18.dp).reveal(reveal, 8)) {
                if (QuranPrefs.last >= 0) ContinueCard(QuranPrefs.last, open) else QuranStartCard { open("quran") }
            }
        }
        kept { AyahOfDayCard(today, pad.padding(top = 14.dp).reveal(reveal, 9), open) }
        kept { HadithOfDayCard(today, pad.padding(top = 14.dp).reveal(reveal, 9), open) }
    }
    // حروف شريط الحالة تتبع السماء ما دامت تحته، ثم مظهر التطبيق حين يمرّ الشريط الزجاجي فوق الصفحة
    GlassTopBar(list, haze, s.appName, onBack = null, headerLight = sky.lightText)
} }
    if (showLang) LanguageSheet { showLang = false }
}

/**
 * جزء من الرئيسية يبقى بعد أن يخرج من الشاشة: القائمة القصيرة لا تستحق أن تُهدم سماؤها وبطاقاتها وتُبنى مع كل صعود ونزول.
 * أول ظهور يبقى كسولاً، فلا يثقل الفتح.
 */
private fun LazyListScope.kept(content: @Composable () -> Unit) = item {
    val container = LocalPinnableContainer.current
    DisposableEffect(container) {
        val pin = container?.pin()
        onDispose { pin?.release() }
    }
    content()
}

/** أقصى عرض لمحتوى الرئيسية على الشاشات العريضة */
private val HomeMax = 1040.dp

/** ما يظهر من لون السطح في شرائح الترويسة وأزرارها: السماء تلوّنها قليلاً، وما عليها مقروء في كل وقت (SkyTest) */
internal const val CHIP_ALPHA = .92f

/**
 * ترويسة الرئيسية: «سماء ميزان» بلون الوقت في مكان المستخدم ([LivingSky])، واسم التطبيق، وزرّا البحث واللغة،
 * وبطاقة اليوم (اسم اليوم بخط المصحف، والتاريخان الهجري والميلادي)، وبجانبها أذكار الوقت بلمسة، والصلاة القادمة؛
 * وتحتها ([band]) قوس الشمس أو القمر فوق الأفق
 */
@Composable
private fun HomeHeader(
    sky: Sky, times: PrayerTimes, next: NextPrayer, now: kotlinx.datetime.LocalDateTime, second: LongState,
    start: androidx.compose.ui.unit.Dp, end: androidx.compose.ui.unit.Dp, band: androidx.compose.ui.unit.Dp,
    reveal: RevealState, open: (String) -> Unit, onLanguage: () -> Unit,
) {
    val s = LocalStrings.current
    val moon = remember(now.date, now.hour, times, AppSettings.place) { MoonFace.of(MoonFace.night(now, times) ?: 12, south = AppSettings.place.lat < 0) }
    val enter = remember { reveal.shouldAnimate(0) }
    Box(Modifier.fillMaxWidth()) {
        LivingSky(sky, moon, MaterialTheme.colorScheme.background, band, enter, Modifier.matchParentSize())
        Column(Modifier.statusBarsPadding().padding(start = start + 4.dp, end = end + 4.dp, top = 14.dp, bottom = band)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.reveal(reveal, 0)) {
                Column(Modifier.weight(1f)) {
                    Text(s.appName, color = Color(sky.ink), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(s.appTagline, color = Color(sky.inkSoft), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                RoundButton(Icons.Filled.Search, s.searchHint, Modifier.sharedCard("search-bar", CircleShape)) { open("search") }
                Spacer(Modifier.width(10.dp))
                RoundButton(Icons.Filled.Language, s.language) { onLanguage() }
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.reveal(reveal, 1)) {
                DayCard(now.date, Modifier.weight(1f))
                Column(Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NowAdhkarButton(now, open)
                    NextChip(next, second)
                }
            }
        }
    }
}

/** زر دائري شفاف في الترويسة */
@Composable
private fun RoundButton(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick, shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = CHIP_ALPHA),
        shadowElevation = 2.dp, interactionSource = src, modifier = modifier.size(46.dp).pressScale(src, 0.9f),
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp)) }
    }
}

/** بطاقة اليوم: اسم اليوم بخط المصحف (بالعربية)، وتحته الهجري والميلادي: الشهر، فاليوم كبيراً، فالسنة */
@Composable
private fun DayCard(date: LocalDate, modifier: Modifier) {
    val s = LocalStrings.current
    val lang = LocalLang.current
    val cs = MaterialTheme.colorScheme
    val h = Hijri.toHijri(date)
    Surface(shape = RoundedCornerShape(22.dp), color = cs.surface, shadowElevation = 3.dp, modifier = modifier) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            val weekday = s.weekday(date)
            if (lang.code == "ar") Text(weekday, style = quranStyle(30), color = cs.primary, maxLines = 1)
            else FitLabel(weekday, { cs.primary }, MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold), 12.sp)
            Box(Modifier.padding(vertical = 8.dp).fillMaxWidth().height(1.dp).background(cs.outlineVariant))
            Row(Modifier.height(IntrinsicSize.Min)) {
                DateColumn(h?.let { s.hijriMonths[it.m - 1] } ?: "", h?.d?.toString() ?: "", h?.y?.toString() ?: "", Modifier.weight(1f))
                Box(Modifier.width(1.dp).fillMaxHeight().background(cs.outlineVariant))
                DateColumn(s.gregMonths[date.monthNumber - 1], date.dayOfMonth.toString(), date.year.toString(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DateColumn(month: String, day: String, year: String, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    Column(modifier.padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        FitLabel(month, { cs.onSurfaceVariant }, MaterialTheme.typography.labelSmall, 8.sp)
        FitLabel(day, { cs.onSurface }, MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold), 12.sp)
        FitLabel(year, { cs.onSurfaceVariant }, MaterialTheme.typography.labelMedium, 8.sp)
    }
}

/** أذكار الوقت الآن (أداة «أذكار الوقت» نفسها): زر يفتح قسمها مباشرة. مكانه محجوز حتى يجهز عنوانه، فلا تقفز البطاقات */
@Composable
private fun NowAdhkarButton(now: kotlinx.datetime.LocalDateTime, open: (String) -> Unit) {
    val adhkar by rememberNowAdhkar(now, LocalLang.current)
    val ink = MaterialTheme.colorScheme.onSurface
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = { adhkar?.let { com.osatks.mizan.widget.WidgetLaunch.adhkarSection = it.section }; open("adhkar") },
        shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp,
        interactionSource = src, modifier = Modifier.fillMaxWidth().pressScale(src, 0.97f),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.AutoAwesome, null, tint = Gold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Crossfade(adhkar?.title ?: "", animationSpec = tween(com.osatks.mizan.ui.Motion.SHORT), label = "adhkar") {
                FitLabel(it, { ink }, MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), 11.sp)
            }
        }
    }
}

/** الصلاة القادمة والعدّ إليها في شريحة تحت أذكار الوقت بطرازها، فتُقرأ فوق السماء في كل وقت */
@Composable
private fun NextChip(next: NextPrayer, second: LongState) {
    val name = LocalStrings.current.prayer(next.key)
    val cs = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // الشاشات الضيقة والخط الكبير: العدّاد أولاً كاملاً، ثم الاسم، ثم الرمز (بديلاً عن الاسم إن لم يتسع)
        val scale = androidx.compose.ui.platform.LocalDensity.current.fontScale
        val room = maxWidth - 44.dp
        val named = room >= 104.dp * scale
        val icon = room >= if (named) 104.dp * scale + 26.dp else 62.dp * scale + 24.dp
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(cs.surface.copy(alpha = CHIP_ALPHA))
                // العدّاد خانات منفصلة: يُقرأ جملة واحدة لا رقماً رقماً
                .clearAndSetSemantics { contentDescription = "$name: ${left(next, second)}" }
                .padding(start = 14.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
        ) {
            if (icon) {
                Icon(PRAYER_ICONS[next.key] ?: Icons.Outlined.Schedule, null, tint = cs.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            if (named) FitLabel(name, { cs.onSurfaceVariant }, MaterialTheme.typography.bodyMedium, 10.sp, Modifier.weight(1f)) else Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(6.dp))
            Box(Modifier.clip(RoundedCornerShape(12.dp)).background(Gold.copy(alpha = .22f)).padding(horizontal = 8.dp, vertical = 5.dp)) {
                NextCountdown(next, second)
            }
        }
    }
}

/** ما بقي إلى الصلاة القادمة الآن */
private fun left(next: NextPrayer, second: LongState): String {
    second.longValue
    return PrayerUtil.hms(durationBetween(PrayerUtil.now(), next.at))
}

/** العدّاد وحده يُعاد كل ثانية */
@Composable
private fun NextCountdown(next: NextPrayer, second: LongState) =
    RollingText(left(next, second), MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), MaterialTheme.colorScheme.onSurface)

/** رموز الأوقات: الفجر نجوم، والشروق والمغرب أفق، والظهر شمس، والعصر شمس مائلة، والعشاء قمر */
internal val PRAYER_ICONS: Map<String, ImageVector> = mapOf(
    "fajr" to Icons.Outlined.AutoAwesome,
    "sunrise" to Icons.Outlined.WbTwilight,
    "dhuhr" to Icons.Outlined.WbSunny,
    "asr" to Icons.Outlined.LightMode,
    "maghrib" to Icons.Outlined.WbTwilight,
    "isha" to Icons.Outlined.NightsStay,
)

/** عنوان قسم، وفي نهايته معلومة صغيرة (الموقع) إن وُجدت */
@Composable
private fun SectionHeader(title: String, modifier: Modifier, trailing: String? = null, trailingIcon: ImageVector? = null, onClick: (() -> Unit)? = null) {
    val cs = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = cs.primary, modifier = Modifier.weight(1f))
        if (trailing != null) {
            Row(
                Modifier.clip(RoundedCornerShape(12.dp)).let { if (onClick != null) it.clickable(onClick = onClick) else it }.padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(trailing, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (trailingIcon != null) { Spacer(Modifier.width(4.dp)); Icon(trailingIcon, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp)) }
            }
        }
    }
}

/**
 * مواقيت اليوم: ستة أوقات في شبكة، والصلاة الحاضرة مظللة بلون التطبيق ومعها ما مضى على أذانها، والقادمة بحدّ ذهبي
 * ومعها العدّ إليها
 */
@Composable
private fun PrayerGrid(times: PrayerTimes, next: NextPrayer, now: kotlinx.datetime.LocalDateTime, second: LongState, modifier: Modifier, onClick: () -> Unit) {
    val s = LocalStrings.current
    val ht = com.osatks.mizan.i18n.HomeText.of(LocalLang.current.code)
    val keys = PrayTimes.PRAYERS.filter { !times[it].isNaN() }
    val current = keys.lastOrNull { it != "sunrise" && PrayerUtil.at(now.date, times[it]) <= now }?.takeIf { cur ->
        // الحاضرة حتى الوقت الذي بعدها (الشروق ينهي الفجر)
        val after = keys.getOrNull(keys.indexOf(cur) + 1)
        after == null || now < PrayerUtil.at(now.date, times[after])
    }
    Column(modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        keys.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.height(IntrinsicSize.Max)) {
                row.forEach { k ->
                    val isCur = k == current
                    val isNext = k == next.key && next.at.date == now.date
                    PrayerCell(
                        k, s.prayer(k), s.time(times[k]), isCur, isNext, if (isCur) ht.sinceAdhan else null,
                        // الحاضرة تعدّ ما مضى على أذانها، والقادمة ما بقي إليها
                        if (isCur) PrayerUtil.at(now.date, times[k]) else if (isNext) next.at else null, second,
                        Modifier.weight(1f).fillMaxHeight(), onClick,
                    )
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun PrayerCell(
    key: String, name: String, time: String, current: Boolean, next: Boolean, label: String?, counter: kotlinx.datetime.LocalDateTime?,
    second: LongState, modifier: Modifier, onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val bg = if (current) cs.primaryContainer else cs.surface
    val fg = if (current) cs.onPrimaryContainer else cs.onSurface
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick, shape = RoundedCornerShape(20.dp), color = bg,
        border = if (next) BorderStroke(1.5.dp, Gold) else BorderStroke(1.dp, cs.outlineVariant.copy(alpha = .6f)),
        shadowElevation = if (current) 2.dp else 0.dp, interactionSource = src, modifier = modifier.pressScale(src, 0.96f),
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(PRAYER_ICONS[key] ?: Icons.Outlined.Schedule, null, tint = if (current || next) Gold else cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(6.dp))
            Text(name, style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = .8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            // الخط الكبير على شاشة ضيقة: يصغر الوقت والعدّاد قليلاً بدل أن يُقصّا
            FitLabel(time, { fg }, MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), 10.sp)
            if (counter != null) {
                Spacer(Modifier.height(4.dp))
                if (label != null) Text(label, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = .7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                CellCounter(counter, second, if (current) cs.primary else GoldDeep)
            }
        }
    }
}

/** عدّاد خانة الصلاة: المدة بين الآن و[at]، قبله أو بعده */
@Composable
private fun CellCounter(at: kotlinx.datetime.LocalDateTime, second: LongState, color: Color) {
    second.longValue
    FitLabel(
        PrayerUtil.hms(durationBetween(PrayerUtil.now(), at).absoluteValue), { color },
        MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold), 9.sp,
    )
}

/** أدوات كل يوم في دوائر ملوّنة هادئة: الأذكار، والمسبحة، والقبلة، والمواقيت */
@Composable
private fun DailyRow(modifier: Modifier, open: (String) -> Unit) {
    val s = LocalStrings.current
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    // أيقونات محددة (لا مصمتة) كما في iPhone
    val icons = mapOf("adhkar" to Icons.Outlined.AutoAwesome, "tasbih" to Icons.Outlined.TouchApp, "qibla" to Icons.Outlined.Explore, "prayer" to Icons.Outlined.Schedule)
    val items = listOf(
        Triple("adhkar", Color(0xFFDDEFE3), Color(0xFF26443A)),
        Triple("tasbih", Color(0xFFF1EBDD), Color(0xFF4A4232)),
        Triple("qibla", Color(0xFFE9E3F3), Color(0xFF3E3550)),
        Triple("prayer", Color(0xFFFBE3E3), Color(0xFF523234)),
    )
    Row(modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        items.forEach { (key, light, deep) ->
            val src = remember { MutableInteractionSource() }
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).clickable(interactionSource = src, indication = null) { open(key) }.pressScale(src, 0.92f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.size(66.dp).clip(CircleShape).background(if (dark) deep else light), contentAlignment = Alignment.Center) {
                    Icon(icons[key] ?: TOOL_ICONS.getValue(key), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.height(6.dp))
                // الأسماء الطويلة («Qibla Direction») على سطرين بدل أن تُقطع
                Text(
                    s.tools.getValue(key).name, Modifier.padding(horizontal = 2.dp), style = MaterialTheme.typography.labelLarge.copy(lineHeight = 17.sp),
                    color = MaterialTheme.colorScheme.onSurface, textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** آية اليوم (آية الأدوات نفسها) بخط المصحف ومعناها بلغة الواجهة؛ لمسها يفتح تفسيرها */
@Composable
private fun AyahOfDayCard(today: LocalDate, modifier: Modifier, open: (String) -> Unit) {
    val s = LocalStrings.current
    val ht = com.osatks.mizan.i18n.HomeText.of(LocalLang.current.code)
    val cs = MaterialTheme.colorScheme
    val ayah = rememberDayAyah(today).value ?: return
    val sn = ayah.surah; val an = ayah.ayah
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = { open(com.osatks.mizan.ui.quran.surahRoute(sn, an, "tafsir")) },
        shape = RoundedCornerShape(22.dp), color = cs.surface, border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = .6f)),
        interactionSource = src, modifier = modifier.fillMaxWidth().pressScale(src, 0.98f),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = Gold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.ayahOfDay, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = cs.primary, modifier = Modifier.weight(1f))
                Text(ht.tafsir, style = MaterialTheme.typography.labelLarge, color = GoldDeep, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                ayah.text, style = quranStyle(22, androidx.compose.ui.text.style.TextAlign.Center),
                color = cs.onSurface, modifier = Modifier.fillMaxWidth(), maxLines = 6, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Text(s.surahAyah(s.surahName(sn), an), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

/** حديث اليوم (حديث الأداة نفسه): طرفه بالعربية وترجمته بلغة الواجهة؛ لمسه يفتح الحديث وشرحه */
@Composable
private fun HadithOfDayCard(today: LocalDate, modifier: Modifier, open: (String) -> Unit) {
    val lang = LocalLang.current
    val ht = com.osatks.mizan.i18n.HomeText.of(lang.code)
    val cs = MaterialTheme.colorScheme
    val h by androidx.compose.runtime.produceState<com.osatks.mizan.hadith.Hadith?>(null, today, lang, com.osatks.mizan.content.ContentStore.version) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching { com.osatks.mizan.hadith.Hadiths.forDay(today, lang.code) }.getOrNull()
        }
    }
    val hadith = h ?: return
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = { open("hadith") },
        shape = RoundedCornerShape(22.dp), color = cs.surface, border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = .6f)),
        interactionSource = src, modifier = modifier.fillMaxWidth().pressScale(src, 0.98f),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.FormatQuote, null, tint = Gold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(ht.hadithOfDay, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = cs.primary, modifier = Modifier.weight(1f))
                Text(ht.explanation, style = MaterialTheme.typography.labelLarge, color = GoldDeep, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "«${hadith.ar.title}»",
                style = MaterialTheme.typography.titleMedium.copy(
                    textDirection = androidx.compose.ui.text.style.TextDirection.Rtl, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 30.sp,
                ),
                color = cs.onSurface, modifier = Modifier.fillMaxWidth(), maxLines = 4, overflow = TextOverflow.Ellipsis,
            )
            hadith.tr?.let { tr ->
                Spacer(Modifier.height(6.dp))
                Text(
                    tr.title, style = MaterialTheme.typography.bodyMedium.copy(textAlign = androidx.compose.ui.text.style.TextAlign.Center),
                    color = cs.onSurfaceVariant, modifier = Modifier.fillMaxWidth(), maxLines = 3, overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(6.dp))
            val main = hadith.tr ?: hadith.ar
            Text(
                listOf(main.grade, main.takhrij).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

/** بطاقة القرآن الكريم قبل أول قراءة؛ تتحول إلى رأس صفحة المصحف */
@Composable
private fun QuranStartCard(onClick: () -> Unit) {
    val s = LocalStrings.current
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick, shape = RoundedCornerShape(22.dp), color = Color.Transparent, interactionSource = src,
        modifier = Modifier.fillMaxWidth().sharedCard("card-quran", RoundedCornerShape(22.dp)).pressScale(src, 0.97f)
    ) {
        Row(
            Modifier.background(HeroBrush).starBackdrop(Color.White.copy(alpha = .07f), 60.dp, Alignment.CenterEnd, (-30).dp, 0.dp, 90_000).padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.sharedIcon("icon-quran").size(46.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .14f)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = Gold) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(s.quranTitle, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                Text(s.startReading, color = Gold, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
            Text("ٱلْقُرْءَانُ", color = Color.White, style = quranStyle(26))
        }
    }
}
