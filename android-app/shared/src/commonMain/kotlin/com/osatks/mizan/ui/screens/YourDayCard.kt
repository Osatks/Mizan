package com.osatks.mizan.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osatks.mizan.core.DayRings
import com.osatks.mizan.i18n.DayText
import com.osatks.mizan.i18n.LocalLang
import com.osatks.mizan.i18n.LocalStrings
import com.osatks.mizan.i18n.Strings
import com.osatks.mizan.quran.QuranProgress
import com.osatks.mizan.ui.FitLabel
import com.osatks.mizan.ui.Motion
import com.osatks.mizan.ui.pressScale
import com.osatks.mizan.ui.star8
import com.osatks.mizan.ui.theme.Accent
import com.osatks.mizan.ui.theme.Gold
import com.osatks.mizan.ui.theme.GoldDeep
import com.osatks.mizan.ui.theme.LocalAccent
import com.osatks.mizan.ui.theme.LocalDark
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** سطر في بطاقة «يومك»: [key] الحلقة (prayers أو quran أو adhkar)، و[route] ما يفتحه */
@Immutable
internal class DayLine(val key: String, val route: String, val title: String, val sub: String, val done: Boolean)

/** الأسطر الثلاثة بنصوصها (لأندرويد وiPhone): قبل أول تسجيل دعوة لطيفة لا صفر */
internal fun dayLines(r: DayRings, t: DayText, s: Strings): List<DayLine> = listOf(
    DayLine(
        "prayers", "prayerlog", t.prayers,
        when { r.prayers == 0 -> t.excused; r.prayed == 0 -> t.prayersHint; else -> t.of(r.prayed, r.prayers) },
        r.prayerRing.let { it == null || it >= 1f },
    ),
    DayLine(
        "quran", "quran", t.quran,
        when {
            // من قرأ أكثر من ورده: «21 من 21» وعلامة التمام، لا «25 من 21»
            r.goal > 0 && r.pages > 0 -> t.of(minOf(r.pages, r.goal), r.goal)
            r.goal <= 0 && QuranProgress.readCount > 0 -> s.pagesRead(QuranProgress.readCount, QuranProgress.PAGES)
            else -> t.quranHint
        },
        r.quranRing.let { it != null && it >= 1f },
    ),
    DayLine(
        "adhkar", "adhkar", t.adhkar,
        listOf(t.morning to r.morning, t.evening to r.evening).joinToString(" · ") { (name, done) -> if (done) "$name ✓" else name },
        r.adhkarRing >= 1f,
    ),
)

internal fun dayMessage(r: DayRings, t: DayText): String = when { r.complete -> t.complete; r.fresh -> t.fresh; else -> t.going }

/** لون حلقة الأذكار: أزرق الشفق، أو مرجاني إن كان لون التطبيق قريباً من الأزرق، فتتميز الحلقات بكل لون */
internal fun adhkarTint(a: Accent): Color {
    val d = abs(a.hue - 262f).let { minOf(it, 360 - it) }
    return if (d < 60f && a != Accent.GRAPHITE) Color(0xFFCF7F6E) else Color(0xFF7189C4)
}

/**
 * «يومك»: ثلاث حلقات متداخلة (الصلوات بلون التطبيق، والورد بالذهبي، والأذكار بأزرق الشفق) وبجانبها أسطرها، كل سطر يفتح مكانه.
 * حين تكتمل كلها تتفتح في الوسط نجمة ذهبية مرة في اليوم ثم تبقى.
 */
@Composable
internal fun YourDayCard(rings: DayRings, wide: Boolean, modifier: Modifier, open: (String) -> Unit) {
    val s = LocalStrings.current
    val t = DayText.of(LocalLang.current.code)
    val cs = MaterialTheme.colorScheme
    val tints = mapOf("prayers" to cs.primary, "quran" to if (LocalDark.current) Gold else GoldDeep, "adhkar" to adhkarTint(LocalAccent.current))
    val lines = dayLines(rings, t, s)
    Surface(
        shape = RoundedCornerShape(22.dp), color = cs.surface, border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = .6f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 10.dp, top = 14.dp, bottom = 12.dp)) {
            Text(t.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = cs.primary, modifier = Modifier.semantics { heading() })
            Text(dayMessage(rings, t), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Rings(rings, listOf(cs.primary, Gold, adhkarTint(LocalAccent.current)), Modifier.size(116.dp))
                Spacer(Modifier.width(10.dp))
                if (wide) Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    lines.forEach { Line(it, tints.getValue(it.key), Modifier.weight(1f), open) }
                } else Column(Modifier.weight(1f)) {
                    lines.forEach { Line(it, tints.getValue(it.key), Modifier.fillMaxWidth(), open) }
                }
            }
        }
    }
}

@Composable
private fun Line(l: DayLine, tint: Color, modifier: Modifier, open: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val src = remember { MutableInteractionSource() }
    val go = { open(l.route) }
    Row(
        modifier.heightIn(min = 48.dp).pressScale(src, .97f).clip(RoundedCornerShape(14.dp)).clickable(interactionSource = src, indication = null, onClick = go)
            .clearAndSetSemantics { contentDescription = "${l.title}: ${l.sub}"; role = Role.Button; onClick { go(); true } }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(ICONS.getValue(l.key), null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            FitLabel(l.title, { cs.onSurface }, MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), 11.sp)
            Text(l.sub, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (l.done) Icon(Icons.Filled.Check, null, tint = tint, modifier = Modifier.padding(start = 4.dp).size(18.dp))
    }
}

private val ICONS = mapOf(
    "prayers" to Icons.Filled.Mosque, "quran" to Icons.AutoMirrored.Filled.MenuBook, "adhkar" to Icons.Filled.AutoAwesome,
)

/** الحلقات من الخارج إلى الداخل؛ ما لا يُنتظر اليوم (null) لا حلقة له. القيم كلها في أسطرها، فقارئ الشاشة يتجاوز الرسم */
@Composable
private fun Rings(r: DayRings, colors: List<Color>, modifier: Modifier) {
    val values = listOf(r.prayerRing, r.quranRing, r.adhkarRing)
    val list = values.indices.filter { values[it] != null }
    // تبدأ مما عُرض آخر مرة: عند العودة من السجل تكبر الحلقة من حيث كانت، ولا تُعاد حركتها إن لم يتغير شيء
    val shown = remember { List(3) { Animatable(if (Motion.reduced) values[it] ?: 0f else lastRings[it]) } }
    LaunchedEffect(r) {
        list.forEachIndexed { n, i ->
            val v = values[i] ?: 0f
            lastRings[i] = v
            launch {
                if (Motion.reduced) { shown[i].snapTo(v); return@launch }
                delay(120L * n)
                shown[i].animateTo(v, tween(900, easing = Motion.Emphasized))
            }
        }
    }
    val star = remember { Path().apply { star8(Offset.Zero, 1f) } }
    val seen = remember(r.complete) { !r.complete || DayRings.starSeen() }
    val bloom = remember(r.complete) { Animatable(if (seen || Motion.reduced) 1f else 0f) }
    LaunchedEffect(r.complete) {
        if (!r.complete || seen) return@LaunchedEffect
        DayRings.markStar()
        if (Motion.reduced) return@LaunchedEffect
        delay(900)
        bloom.animateTo(1f, tween(1300, easing = Bloom))
    }
    val faint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .28f)
    Box(
        modifier.clearAndSetSemantics {}.drawBehind {
            val w = 10.dp.toPx()
            val gap = 4.dp.toPx()
            list.forEachIndexed { n, i ->
                val c = colors[i]
                val inset = w / 2 + n * (w + gap)
                val box = Size(size.width - 2 * inset, size.height - 2 * inset)
                drawArc(c, 0f, 360f, false, Offset(inset, inset), box, alpha = .15f, style = Stroke(w))
                val v = shown[i].value
                if (v > .002f) drawArc(c, -90f, 360f * v, false, Offset(inset, inset), box, style = Stroke(w, cap = StrokeCap.Round))
            }
            centre(star, r.complete, bloom.value, faint)
        }
    )
}

/** آخر امتلاء عُرض لكل حلقة */
private val lastRings = FloatArray(3)

/** الوسط: نجمة ثمانية رفيعة الخط، تمتلئ ذهباً وتشعّ حين يكتمل اليوم */
private fun DrawScope.centre(star: Path, complete: Boolean, bloom: Float, faint: Color) {
    val c = Offset(size.width / 2, size.height / 2)
    val r = 11.dp.toPx()
    fun put(k: Float, turn: Float, block: DrawScope.() -> Unit) =
        translate(c.x, c.y) { rotate(turn, Offset.Zero) { scale(k, k, Offset.Zero) { block() } } }
    if (!complete || bloom < 1f) put(r * .8f, 0f) { drawPath(star, faint, style = Stroke(1.2.dp.toPx() / (r * .8f))) }
    if (!complete) return
    if (bloom > 0f && bloom < 1f) drawCircle(Gold, r * (1f + 1.6f * bloom), c, alpha = .30f * (1f - bloom))
    if (bloom > 0f) put(r * bloom, 45f * (1f - bloom)) { drawPath(star, Gold, alpha = bloom.coerceIn(0f, 1f)) }
}

private val Bloom = CubicBezierEasing(.2f, .9f, .25f, 1.15f)
