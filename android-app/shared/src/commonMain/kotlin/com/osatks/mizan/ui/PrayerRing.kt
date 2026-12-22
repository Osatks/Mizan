package com.osatks.mizan.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.osatks.mizan.core.DayShape
import com.osatks.mizan.core.PrayerMark
import com.osatks.mizan.ui.theme.BrandGreen
import com.osatks.mizan.ui.theme.BrandGreenDeep
import com.osatks.mizan.ui.theme.Gold
import com.osatks.mizan.ui.theme.themed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * رسوم سجل الصلاة (بلا مكتبة رسوم بيانية): علامة الصلاة، وحلقة اليوم بخمسة أقواس، والنجمة الثمانية لليوم المكتمل.
 * لغة الألوان واحدة فيها كلها وفي iPhone (NativePrayerLog.swift): لون التطبيق لما صُلّي في وقته، والذهبي للجماعة،
 * والمفرّغ لما بعد الوقت، والمحايد لما سوى ذلك (لا أحمر).
 */

/** محيط النجمة الثمانية المصمتة (مربعان متراكبان): ستة عشر رأساً، فتُملأ بلون شفاف بلا تراكب */
fun star8Path(center: Offset, radius: Float): Path = Path().apply {
    for (i in 0 until 16) {
        val r = if (i % 2 == 0) radius else radius * STAR_INNER
        val a = (i * 22.5 - 90.0) * PI / 180.0
        val x = center.x + r * cos(a).toFloat()
        val y = center.y + r * sin(a).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** نصف قطر الزوايا الداخلة من الخارجة: cos(45°) / cos(22.5°) */
private const val STAR_INNER = 0.7654f

/**
 * حلقة اليوم: خمسة أقواس من أعلاها مع عقارب الساعة، بترتيب الصلوات. [fill] امتلاء كل قوس (0 إلى 1)، و[color] لونه،
 * و[track] لون القوس الفارغ.
 */
fun DrawScope.drawPrayerRing(center: Offset, radius: Float, stroke: Float, track: Color, fill: (Int) -> Float, color: (Int) -> Color) {
    val box = Size(radius * 2, radius * 2)
    val at = Offset(center.x - radius, center.y - radius)
    // أطراف الأقواس مستديرة، فتُحسب استدارتها من الفراغ بينها
    val cap = (stroke / radius * 180 / PI).toFloat()
    val gap = cap + 7f
    val style = Stroke(stroke, cap = StrokeCap.Round)
    for (i in 0 until 5) {
        val start = -90f + i * 72f + gap / 2
        val sweep = 72f - gap
        drawArc(track, start, sweep, false, at, box, style = style)
        val f = fill(i).coerceIn(0f, 1f)
        if (f > 0.02f) drawArc(color(i), start, sweep * f, false, at, box, style = style)
    }
}

/** ألوان خلية اليوم في الشبكات */
class DayInk(val done: Color, val late: Color, val jamaah: Color, val track: Color, val faint: Color)

/** يوم في شبكة الشهر: حلقة بما صُلّي منه، ونجمة ثمانية بلون التطبيق وحافة ذهبية إن اكتمل، ودائرة منقّطة إن كان بعذر */
fun DrawScope.drawDayCell(shape: DayShape, marks: List<PrayerMark>, ink: DayInk) {
    val c = Offset(size.width / 2, size.height / 2)
    val r = size.minDimension / 2 - 3.dp.toPx()
    when (shape) {
        DayShape.FULL -> {
            val star = star8Path(c, r + .5.dp.toPx())
            drawPath(star, ink.done)
            drawPath(star, ink.jamaah, style = Stroke(1.2.dp.toPx(), join = StrokeJoin.Round))
        }
        DayShape.EXCUSED -> drawCircle(
            ink.faint, r - 1.dp.toPx(), c,
            style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 4.2.dp.toPx()))),
        )
        else -> drawPrayerRing(
            c, r - 1.dp.toPx(), 2.8.dp.toPx(), ink.track,
            fill = { i -> if (marks[i].done) 1f else 0f },
            color = { i -> when (marks[i]) { PrayerMark.JAMAAH -> ink.jamaah; PrayerMark.LATE -> ink.late; else -> ink.done } },
        )
    }
}

/** صلاة واحدة في جدول الأسبوع: نجمة صغيرة ممتلئة أو مفرّغة، أو شرطة للمعذور، أو دائرة للقضاء، أو نقطة لما لم يُسجَّل */
fun DrawScope.drawMarkStar(mark: PrayerMark, ink: DayInk, radius: Float) {
    val c = Offset(size.width / 2, size.height / 2)
    when (mark) {
        PrayerMark.PRAYED -> drawPath(star8Path(c, radius), ink.done)
        PrayerMark.JAMAAH -> drawPath(star8Path(c, radius), ink.jamaah)
        PrayerMark.LATE -> drawPath(star8Path(c, radius * .92f), ink.done, style = Stroke(1.5.dp.toPx(), join = StrokeJoin.Round))
        PrayerMark.MISSED -> drawCircle(ink.faint, radius * .56f, c, style = Stroke(1.5.dp.toPx()))
        PrayerMark.EXCUSED -> drawLine(ink.faint, Offset(c.x - radius * .5f, c.y), Offset(c.x + radius * .5f, c.y), 1.8.dp.toPx(), StrokeCap.Round)
        PrayerMark.NONE -> drawCircle(ink.track, 2.8.dp.toPx(), c)
    }
}

/** ألوان الشبكات من مظهر التطبيق */
@Composable
fun dayInk(): DayInk {
    val cs = MaterialTheme.colorScheme
    return DayInk(cs.primary, cs.primary.copy(alpha = .45f), Gold, cs.outlineVariant, cs.onSurfaceVariant.copy(alpha = .55f))
}

/**
 * علامة الصلاة: دائرة فارغة تمتلئ بارتداد لطيف وتُرسم فيها علامة صح ذهبية. الجماعة دائرة ذهبية، وما بعد الوقت دائرة
 * مفرّغة، والفائتة سهم دائري (إلى القضاء)، والمعذور شرطة. رسم فقط: اللمس ووصف قارئ الشاشة على من يضعها.
 */
@Composable
fun PrayerCheck(mark: PrayerMark, size: Dp, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val cs = MaterialTheme.colorScheme
    val disc = BrandGreen.themed
    val deep = BrandGreenDeep.themed
    val still = Motion.reduced
    val on by animateFloatAsState(if (mark.done) 1f else 0f, if (still) snap() else spring(dampingRatio = .46f, stiffness = 420f), label = "checkOn")
    val tick by animateFloatAsState(
        if (mark.done) 1f else 0f,
        when { still -> snap(); mark.done -> tween(Motion.MEDIUM, 80, Motion.Decelerate); else -> tween(90) }, label = "checkTick",
    )
    val gold by animateFloatAsState(if (mark == PrayerMark.JAMAAH) 1f else 0f, if (still) snap() else tween(Motion.MEDIUM), label = "checkGold")
    val hollow by animateFloatAsState(if (mark == PrayerMark.LATE) 1f else 0f, if (still) snap() else tween(Motion.SHORT), label = "checkHollow")
    val rest = cs.onSurfaceVariant
    Canvas(modifier.size(size)) {
        val c = Offset(this.size.width / 2, this.size.height / 2)
        val r = this.size.minDimension / 2 - 1.dp.toPx()
        val line = (r * .17f).coerceAtLeast(1.5.dp.toPx())
        val ring = rest.copy(alpha = if (enabled) .5f else .2f)
        val quiet = 1f - on.coerceIn(0f, 1f)
        if (quiet > 0f) drawCircle(ring, r - line / 2, c, alpha = quiet, style = Stroke(1.5.dp.toPx()))
        if (on > 0.01f) {
            drawCircle(lerp(disc, Gold, gold), r * on, c, alpha = 1f - hollow)
            if (hollow > 0f) drawCircle(cs.primary, (r - line / 2) * on, c, alpha = hollow, style = Stroke(1.6.dp.toPx()))
        }
        if (tick > 0.01f) drawTick(c, r, tick, lerp(lerp(Gold, deep, gold), cs.primary, hollow), line)
        when (mark) {
            PrayerMark.MISSED -> drawReplay(c, r * .46f, rest, line * .8f)
            PrayerMark.EXCUSED -> drawLine(rest, Offset(c.x - r * .36f, c.y), Offset(c.x + r * .36f, c.y), line, StrokeCap.Round)
            else -> {}
        }
    }
}

/** علامة صح تُرسم من بدايتها حتى [t] (0 إلى 1) */
private fun DrawScope.drawTick(c: Offset, r: Float, t: Float, color: Color, stroke: Float) {
    val a = Offset(c.x - r * .42f, c.y + r * .04f)
    val b = Offset(c.x - r * .10f, c.y + r * .36f)
    val e = Offset(c.x + r * .44f, c.y - r * .30f)
    // الذراع القصيرة ثلث الطريق
    val p = Path().apply {
        moveTo(a.x, a.y)
        val s = (t / .34f).coerceAtMost(1f)
        lineTo(a.x + (b.x - a.x) * s, a.y + (b.y - a.y) * s)
        if (t > .34f) {
            val l = (t - .34f) / .66f
            lineTo(b.x + (e.x - b.x) * l, b.y + (e.y - b.y) * l)
        }
    }
    drawPath(p, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** سهم دائري صغير: الصلاة في قائمة القضاء */
private fun DrawScope.drawReplay(c: Offset, r: Float, color: Color, stroke: Float) {
    drawArc(color, -60f, 285f, false, Offset(c.x - r, c.y - r), Size(r * 2, r * 2), style = Stroke(stroke, cap = StrokeCap.Round))
    // رأس السهم عند بداية القوس (يمين الأعلى) متجهاً عكس عقارب الساعة
    val a = -60.0 * PI / 180
    val tip = Offset(c.x + r * cos(a).toFloat(), c.y + r * sin(a).toFloat())
    val w = r * .62f
    val head = Path().apply {
        moveTo(tip.x - w * .9f, tip.y - w * .28f)
        lineTo(tip.x + w * .30f, tip.y - w * .75f)
        lineTo(tip.x + w * .18f, tip.y + w * .62f)
        close()
    }
    drawPath(head, color)
}
