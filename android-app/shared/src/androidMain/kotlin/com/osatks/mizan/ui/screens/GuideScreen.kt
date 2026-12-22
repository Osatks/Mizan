package com.osatks.mizan.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osatks.mizan.core.AppSettings
import com.osatks.mizan.i18n.LocalStrings
import com.osatks.mizan.ui.ToolPage
import com.osatks.mizan.ui.pressScale
import com.osatks.mizan.ui.theme.Gold
import kotlinx.coroutines.launch

/** لون النص على الذهبي (كما في أزرار الترحيب) */
private val Ink = Color(0xFF1E1A14)

/** أيقونة كل ميزة في الدليل (مفاتيح GuideTour) */
private fun featureIcon(key: String): ImageVector = when (key) {
    "prayer" -> Icons.Filled.Schedule
    "endAlerts" -> Icons.Filled.Alarm
    "qibla" -> Icons.Filled.Explore
    "mosques" -> Icons.Filled.Mosque
    "fasting" -> Icons.Filled.NightsStay
    "prayerlog" -> Icons.Filled.EventAvailable
    "mushaf" -> Icons.AutoMirrored.Filled.MenuBook
    "goPage" -> Icons.Filled.FindInPage
    "tafsirs" -> Icons.AutoMirrored.Filled.LibraryBooks
    "khatma" -> Icons.Filled.TaskAlt
    "reflections" -> com.osatks.mizan.ui.quran.NoteIcon
    "memorize" -> Icons.Filled.Psychology
    "adhkar" -> Icons.Filled.AutoAwesome
    "tasbih" -> Icons.Filled.TouchApp
    "hadith" -> Icons.Filled.FormatQuote
    "calculators" -> Icons.Filled.Calculate
    "kids" -> Icons.Filled.ChildCare
    "widgets" -> Icons.Filled.Widgets
    "shortcuts" -> Icons.Filled.GridView
    "backup" -> Icons.Filled.Backup
    "share" -> Icons.Filled.Share
    else -> Icons.Filled.Star
}

/** أيقونات خطوات الورقة (guideStepIcons) */
private fun stepIcon(key: String): ImageVector = when (key) {
    "touch" -> Icons.Filled.TouchApp
    "grid" -> Icons.Filled.Widgets
    "drag" -> Icons.Filled.PanTool
    "list" -> Icons.Filled.GridView
    "add" -> Icons.Filled.Add
    "lock" -> Icons.Filled.Lock
    "search" -> Icons.Filled.Search
    "type" -> Icons.Filled.FormatSize
    "open" -> Icons.AutoMirrored.Filled.OpenInNew
    "book" -> Icons.AutoMirrored.Filled.MenuBook
    "share" -> Icons.Filled.Share
    "palette" -> Icons.Filled.Palette
    else -> Icons.Filled.Star
}

/**
 * دليل التطبيق (من الإعدادات): صفحة تُمرَّر بطراز التطبيق — الرأس الفاتح وبطاقات بيضاء ومربعات أيقونات بإطار ذهبي —
 * فيها شريط ما جُرِّب، وبطاقة الموقع ما دام غير محدد، وبطاقة الجديد، ثم الميزات بأقسامها (GuideTour).
 * «جرّبها» يفتح شاشة الميزة مباشرة ويُعلَّم عليها بالصح، وما لا شاشة له يفتح ورقة بخطواته.
 * لا صفحات ولا «التالي»: كل شيء في قائمة واحدة.
 */
@Composable
fun GuideScreen(open: (String) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    val ios = com.osatks.mizan.ui.IsIos
    val sections = remember(ios) { GuideTour.sections(ios) }
    val newest = remember(ios) { GuideTour.newest(ios) }
    val tried = GuideProgress.tried
    var sheet by rememberSaveable { mutableStateOf<String?>(null) }
    val go: (GuideTour.Feature) -> Unit = { f ->
        GuideProgress.mark(f.key)
        when (val r = f.route) {
            null -> { sheet = f.key }
            GuideTour.HOST -> onBack()
            else -> open(r)
        }
    }
    ToolPage(s.appGuide, s.appGuideSub, onBack, icon = Icons.Filled.Explore, plainIcon = true) {
        // ما جُرِّب من ميزات هذا النظام وعددها كلها
        item(key = "progress") { ProgressCard(GuideTour.features(ios).count { it.key in tried }, GuideTour.features(ios).size) }
        // الموقع أولاً ما دام غير محدد: الأزرار نفسها التي في الترحيب (LocationButtons)، وفيها طلب الإذن ونتيجته
        if (!AppSettings.placeSet) item(key = "location") { LocationCard() }
        if (newest.any { it.key !in tried }) item(key = "new") { WhatsNewCard(newest, tried, ios, go) }
        for (sec in sections) {
            item(key = "sec-${sec.key}") {
                Text(
                    s.guideSection(sec.key), Modifier.padding(start = 12.dp, end = 12.dp, top = 6.dp).semantics { heading() },
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            for (f in sec.features) item(key = "f-${f.key}") { FeatureCard(f, f.key in tried, ios) { go(f) } }
        }
    }
    sheet?.let { key -> HowToSheet(key, ios) { sheet = null } }
}

/** بطاقة بيضاء بزوايا 22 وحد رفيع (كبطاقات الإعدادات والتراخيص) */
@Composable
private fun GuideCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier.fillMaxWidth()
            .shadow(1.dp, shape, ambientColor = Color.Black.copy(alpha = .04f), spotColor = Color.Black.copy(alpha = .06f))
            .clip(shape).background(cs.surface).border(1.dp, cs.outlineVariant.copy(alpha = .8f), shape)
            .padding(16.dp),
        content = content,
    )
}

/** مربع الأيقونة بإطار ذهبي رفيع */
@Composable
private fun GoldTile(icon: ImageVector, size: Int = 46) {
    val shape = RoundedCornerShape((size * 0.3f).dp)
    Box(
        Modifier.size(size.dp).clip(shape).background(Gold.copy(alpha = .14f)).border(1.dp, Gold.copy(alpha = .6f), shape),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size((size * 0.44f).dp)) }
}

/** «جرّبت 3 من 19» وشريط ذهبي يمتلئ */
@Composable
private fun ProgressCard(done: Int, total: Int) {
    val s = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val frac by animateFloatAsState(if (total == 0) 0f else done.toFloat() / total, tween(600), label = "guideProgress")
    GuideCard {
        Text(s.guideProgress(done, total), style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold), color = cs.onSurface)
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(cs.outlineVariant.copy(alpha = .5f))) {
            Box(Modifier.fillMaxWidth(frac).fillMaxHeight().clip(CircleShape).background(Gold))
        }
    }
}

/** حدّد موقعك: بالأزرار نفسها التي في خطوة الموقع من الترحيب (تطلب الإذن وتحدد المدينة، أو تفتح قائمة المدن) */
@Composable
private fun LocationCard() {
    val s = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    GuideCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GoldTile(Icons.Filled.Place)
            Spacer(Modifier.width(12.dp))
            Text(s.locationNeeded, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = cs.onSurface)
        }
        Spacer(Modifier.height(8.dp))
        Text(s.obLocationBody, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = cs.onSurfaceVariant)
        Spacer(Modifier.height(14.dp))
        LocationButtons(onHero = false, modifier = Modifier.fillMaxWidth())
    }
}

/** شارة «جديد» ذهبية صغيرة */
@Composable
private fun NewBadge() {
    Text(
        LocalStrings.current.guideNew,
        Modifier.clip(CircleShape).background(Gold).padding(horizontal = 8.dp, vertical = 2.dp),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = Ink,
    )
}

/** الجديد في ميزان: حبوب بأسماء الميزات الأحدث، كل حبة تفتح ميزتها كما يفعل «جرّبها» */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WhatsNewCard(newest: List<GuideTour.Feature>, tried: Set<String>, ios: Boolean, go: (GuideTour.Feature) -> Unit) {
    val s = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    GuideCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.AutoAwesome, null, tint = Gold, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                s.guideWhatsNew, Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = cs.onSurface,
            )
            NewBadge()
        }
        Spacer(Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (f in newest) {
                val done = f.key in tried
                val src = remember { MutableInteractionSource() }
                Row(
                    Modifier.pressScale(src).clip(CircleShape)
                        .background(if (done) cs.primary.copy(alpha = .10f) else Gold.copy(alpha = .14f))
                        .border(1.dp, if (done) cs.primary.copy(alpha = .3f) else Gold.copy(alpha = .55f), CircleShape)
                        // نقر بلا تموّج (الحبة ترتد بـ pressScale) ودور الزر لقارئ الشاشة
                        .clickable(interactionSource = src, indication = null, role = Role.Button) { go(f) }
                        .heightIn(min = 36.dp).padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(if (done) Icons.Filled.CheckCircle else featureIcon(f.key), null, tint = cs.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.guideTitle(f.key, ios), style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold), color = cs.onSurface, maxLines = 1)
                }
            }
        }
    }
}

/**
 * بطاقة ميزة: المربع الذهبي، والعنوان (وشارة «جديد» أو علامة الصح بعد التجربة)، وسطر الوصف، وزر «جرّبها».
 * العنوان عنوانٌ لقارئ الشاشة، وعلامة الصح تُقرأ «جرّبتها».
 */
@Composable
private fun FeatureCard(f: GuideTour.Feature, tried: Boolean, ios: Boolean, onTry: () -> Unit) {
    val s = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    GuideCard {
        Row(verticalAlignment = Alignment.Top) {
            GoldTile(featureIcon(f.key))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        s.guideTitle(f.key, ios), Modifier.weight(1f, fill = false).semantics { heading() },
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                        color = cs.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    if (f.new && !tried) { Spacer(Modifier.width(8.dp)); NewBadge() }
                    AnimatedVisibility(tried, enter = scaleIn(spring(dampingRatio = 0.5f)), exit = scaleOut()) {
                        Icon(
                            Icons.Filled.CheckCircle, null,
                            Modifier.padding(start = 6.dp).size(20.dp).semantics { contentDescription = s.guideTried },
                            tint = cs.primary,
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(s.guideDesc(f.key, ios), style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp), color = cs.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(12.dp))
        val src = remember { MutableInteractionSource() }
        Button(
            onClick = onTry, interactionSource = src,
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink),
            contentPadding = PaddingValues(horizontal = 22.dp),
            modifier = Modifier.align(Alignment.End).heightIn(min = 40.dp).pressScale(src),
        ) { Text(s.guideTry, style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold), maxLines = 1) }
    }
}

/** ورقة «كيف؟» لما لا شاشة له: خطوتان أو ثلاث، لكل خطوة رقمها وأيقونة بسيطة ونصها، ثم «فهمت» */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HowToSheet(key: String, ios: Boolean, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = { scope.launch { sheet.hide() }.invokeOnCompletion { onDismiss() } }
    val steps = s.guideSteps(key, ios)
    val icons = guideStepIcons(key, ios)
    GlassSheet(onDismissRequest = onDismiss, sheetState = sheet, background = cs.background) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GoldTile(featureIcon(key), size = 40)
                Spacer(Modifier.width(12.dp))
                Text(
                    s.guideTitle(key, ios), Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold), color = cs.onSurface,
                )
            }
            Spacer(Modifier.height(16.dp))
            GuideCard {
                steps.forEachIndexed { i, text ->
                    if (i > 0) Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // رقم الخطوة في دائرة ذهبية
                        Box(Modifier.size(26.dp).clip(CircleShape).background(Gold), contentAlignment = Alignment.Center) {
                            Text("${i + 1}", style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold), color = Ink)
                        }
                        Spacer(Modifier.width(10.dp))
                        GoldTile(stepIcon(icons.getOrElse(i) { "" }), size = 36)
                        Spacer(Modifier.width(12.dp))
                        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 21.sp), color = cs.onSurface)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = close, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink),
            ) { Text(s.guideGotIt, fontWeight = FontWeight.Bold) }
        }
    }
}
