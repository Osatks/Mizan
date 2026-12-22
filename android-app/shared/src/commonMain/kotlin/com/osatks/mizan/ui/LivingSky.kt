package com.osatks.mizan.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.osatks.mizan.core.MoonFace
import com.osatks.mizan.core.Sky
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** قلم مسارات Compose: وحداته نقاط (dp) تُحوّل إلى بكسل */
private class PathPen(private val path: Path, private val k: Float) : ArtPen {
    override fun move(x: Float, y: Float) = path.moveTo(x * k, y * k)
    override fun line(x: Float, y: Float) = path.lineTo(x * k, y * k)
    override fun cubic(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) = path.cubicTo(x1 * k, y1 * k, x2 * k, y2 * k, x3 * k, y3 * k)
    override fun close() = path.close()
}

/** مسارات الأفق والقوس بمقاس الترويسة: تُبنى مرة لكل مقاس، لا مع كل رسم ولا مع كل دقيقة */
private class SkyPaths {
    private var size = Size.Unspecified
    private var band = -1f
    var near = Path(); private set
    var far = Path(); private set
    var arc = Path(); private set
    var tick = Path(); private set
    var stars: List<SkyStar> = emptyList(); private set
    /** طرفا القوس وارتفاعه بالبكسل، وخط الأفق */
    var x0 = 0f; private set
    var x1 = 0f; private set
    var rise = 0f; private set
    var horizon = 0f; private set

    fun fit(s: Size, density: Float, bandPx: Float) {
        if (s == size && bandPx == band) return
        size = s; band = bandPx
        val w = s.width / density
        near = Path().also { SkyArt.near(w, PathPen(it, density)) }
        far = Path().also { SkyArt.far(w, PathPen(it, density)) }
        stars = SkyArt.stars((w / 4.3f).toInt().coerceIn(80, 220))
        horizon = s.height - SkyArt.GROUND * density
        rise = bandPx - (SkyArt.GROUND + 14) * density
        x0 = 26 * density; x1 = s.width - 26 * density
        arc = Path().apply {
            for (i in 0..72) { val p = on(i / 72f); if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
        }
        tick = Path().apply { star8(Offset.Zero, 3.6f * density) }
    }

    /** نقطة على القوس: 0 طرف الطلوع و1 طرف الغروب */
    fun on(t: Float) = Offset(x0 + (x1 - x0) * t, horizon - rise * sin(PI * t).toFloat())
}

/** نجمة ثمانية في مسار (المربعان المتراكبان نفسهما في [drawStar8]) */
internal fun Path.star8(c: Offset, r: Float) {
    for (sq in 0..1) {
        for (i in 0..3) {
            val a = (sq * 45.0 + i * 90.0 - 90.0) * PI / 180.0
            val x = c.x + r * cos(a).toFloat()
            val y = c.y + r * sin(a).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

/** قرص القمر بوجهه: المضيء نصف دائرة من جهته، يحدّه من الداخل حدّ الظل (نصف قطع ناقص) */
internal fun Path.moon(face: MoonFace, r: Float) {
    val k = .5523f
    moveTo(0f, -r)
    arcTo(Rect(-r, -r, r, r), -90f, 180f * face.lit, false)
    val w = r * face.edge * face.lit
    cubicTo(w * k, r, w, r * k, w, 0f)
    cubicTo(w, -r * k, w * k, -r, 0f, -r)
    close()
}

/**
 * «سماء ميزان» خلفيةً لترويسة الرئيسية: التدرج ونجمة ثمانية تكاد لا تُرى، ثم النجوم، ثم القوس وأوقات الصلاة عليه والشمس أو
 * القمر، ثم الأفق: قباب ومآذن بلون الصفحة ([page]) كأن السماء خلف ورقها.
 *
 * ثلاث طبقات منفصلة حتى لا يعيد وميض النجوم رسم غيرها، ولا تُقرأ حالة متحركة إلا أثناء الرسم: لا إعادة تركيب مع الحركة.
 * [enter]: الشمس تصعد إلى موضعها عند أول فتح. [band] ارتفاع ما تحت البطاقات من السماء.
 */
@Composable
internal fun LivingSky(sky: Sky, moon: MoonFace, page: Color, band: Dp, enter: Boolean, modifier: Modifier = Modifier) {
    val paths = remember { SkyPaths() }
    val moonPath = remember(moon) { MoonPath(moon) }
    val pos = remember { Animatable(if (enter) (sky.pos - .16f).coerceAtLeast(0f) else sky.pos) }
    val shown = remember { Animatable(if (enter) 0f else 1f) }
    LaunchedEffect(Unit) { if (Motion.reduced) shown.snapTo(1f) else shown.animateTo(1f, tween(900)) }
    LaunchedEffect(sky.pos) {
        when {
            Motion.reduced || abs(sky.pos - pos.value) < .004f -> pos.snapTo(sky.pos)
            // شروق أو غروب والصفحة مفتوحة: القرص الجديد يظهر من طرفه
            sky.pos < pos.value - .1f -> { pos.snapTo(sky.pos); shown.snapTo(0f); shown.animateTo(1f, tween(900)) }
            else -> pos.animateTo(sky.pos, tween(1500, easing = Motion.Decelerate))
        }
    }

    Box(modifier) {
        Box(
            Modifier.fillMaxSize().graphicsLayer { }.drawWithCache {
                val fill = Brush.verticalGradient(*Array(Sky.STOPS.size) { Sky.STOPS[it] to Color(sky.colors[it]) })
                onDrawBehind {
                    drawRect(fill)
                    val rtl = layoutDirection == LayoutDirection.Rtl
                    drawStar8(Offset(if (rtl) size.width else 0f, 4.dp.toPx()), 150.dp.toPx(), Color.White.copy(alpha = .055f), 1.3.dp.toPx())
                }
            }
        )
        if (sky.stars > .01f) Stars(sky.stars, paths, band)
        Box(
            Modifier.fillMaxSize().clipToBounds().graphicsLayer { }.drawBehind {
                paths.fit(size, density, band.toPx())
                val o = paths.on(pos.value).let { if (layoutDirection == LayoutDirection.Rtl) Offset(size.width - it.x, it.y) else it }
                glow(sky, o, pos.value, shown.value)
                mirrored {
                    drawPath(paths.arc, Color.White, alpha = .32f, style = Stroke(1.1.dp.toPx(), cap = StrokeCap.Round))
                    // ما قُطع من القوس أوضح مما بقي
                    clipRect(right = paths.on(pos.value).x) {
                        drawPath(paths.arc, Color.White, alpha = .80f, style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
                    }
                    for (t in sky.ticks) {
                        val p = paths.on(t.pos)
                        translate(p.x, p.y) { drawPath(paths.tick, if (t.passed) Color.White else TickGold) }
                    }
                }
                if (sky.day) sun(sky, o, shown.value) else moon(sky, o, moonPath, shown.value)
                mirrored {
                    translate(0f, paths.horizon) {
                        drawPath(paths.far, Color(sky.far), alpha = .55f)
                        drawPath(paths.near, page)
                    }
                }
            }
        )
    }
}

private val TickGold = Color(0xFFF2D58A)

private class MoonPath(private val face: MoonFace) {
    private var r = 0f
    private var path = Path()
    fun at(radius: Float): Path {
        if (radius != r) { r = radius; path = Path().apply { moon(face, radius) } }
        return path
    }
}

/** في العربية يسير اليوم من اليمين إلى اليسار كما تُقرأ مواقيته: القوس والأفق معكوسان (والقمر لا، فوجهه في السماء واحد) */
private inline fun DrawScope.mirrored(block: DrawScope.() -> Unit) =
    if (layoutDirection == LayoutDirection.Rtl) scale(-1f, 1f) { block() } else block()

/** الوهج حول القرص: يتسع كلما اقترب من الأفق، فيملأ جهة الشروق والغروب */
private fun DrawScope.glow(sky: Sky, o: Offset, pos: Float, shown: Float) {
    val low = 1f - sin(PI * pos.coerceIn(0f, 1f)).toFloat()
    val c = Color(sky.glow)
    val a = sky.glowAlpha * shown
    val r = (70 + 150 * low).dp.toPx()
    // دائرة بقدره لا الترويسة كلها: ما وراءه شفاف فلا يُرسم
    drawCircle(Brush.radialGradient(0f to c.copy(alpha = a), .35f to c.copy(alpha = a * .38f), 1f to c.copy(alpha = 0f), center = o, radius = r), r, o)
}

private fun DrawScope.sun(sky: Sky, o: Offset, shown: Float) {
    val c = Color(sky.orb)
    drawCircle(c, 17.dp.toPx(), o, alpha = .28f * shown)
    drawCircle(c, 9.5.dp.toPx(), o, alpha = shown)
}

private fun DrawScope.moon(sky: Sky, o: Offset, path: MoonPath, shown: Float) {
    val r = 9.5.dp.toPx()
    val c = Color(sky.orb)
    // جسم القمر المظلم يحجب القوس والنجوم خلفه، ويُرى خافتاً كما في الليالي الأولى
    drawCircle(Color(sky.at(o.y / size.height)), r, o, alpha = shown)
    drawCircle(c, r, o, alpha = .18f * shown)
    translate(o.x, o.y) { rotate(-18f, Offset.Zero) { drawPath(path.at(r), c, alpha = shown) } }
}

/**
 * النجوم في طبقتها: ثلاث مجموعات تخفت وتضيء ببطء شديد (تسع ثوانٍ)، ست مرات في الثانية لا مع كل إطار؛
 * وتثبت مع «تقليل الحركة»، وفي الصفحة المغطاة بغيرها
 */
@Composable
private fun Stars(amount: Float, paths: SkyPaths, band: Dp) {
    val phase = remember { mutableFloatStateOf(0f) }
    val active = LocalPageActive.current
    LaunchedEffect(active) {
        if (Motion.reduced || IsIos || !active) return@LaunchedEffect
        val start = withFrameMillis { it }
        while (true) {
            delay(165)
            withFrameMillis { phase.floatValue = ((it - start) % TWINKLE_MS) / TWINKLE_MS.toFloat() }
        }
    }
    Box(
        Modifier.fillMaxSize().graphicsLayer { }.drawBehind {
            paths.fit(size, density, band.toPx())
            val p = phase.floatValue
            val dim = FloatArray(SkyArt.GROUPS) { amount * (.84f + .16f * sin(2 * PI * (p + it / SkyArt.GROUPS.toFloat())).toFloat()) }
            for (s in paths.stars) {
                drawCircle(StarWhite, s.r * density, Offset(s.x * size.width, s.y * size.height), alpha = (s.alpha * dim[s.group]).coerceIn(0f, 1f))
            }
        }
    )
}

private const val TWINKLE_MS = 9_000L
private val StarWhite = Color(0xFFFFFAED)
