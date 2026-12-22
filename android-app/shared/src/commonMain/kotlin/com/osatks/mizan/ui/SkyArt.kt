package com.osatks.mizan.ui

import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** قلم يرسم مساراً: مسار Compose في أندرويد، ونص (كمسارات SVG) يقرؤه Swift في iPhone، فالرسم واحد في الاثنين */
internal interface ArtPen {
    fun move(x: Float, y: Float)
    fun line(x: Float, y: Float)
    fun cubic(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float)
    fun close()
}

/** «M x y L x y C x1 y1 x2 y2 x y Z» مفصولة بمسافات، بدقة جزء من عشرين من النقطة */
internal class TextPen : ArtPen {
    private val b = StringBuilder()
    private fun put(v: Float) { b.append(' ').append((v * 20).roundToInt() / 20f) }
    private fun op(c: Char) { if (b.isNotEmpty()) b.append(' '); b.append(c) }
    override fun move(x: Float, y: Float) { op('M'); put(x); put(y) }
    override fun line(x: Float, y: Float) { op('L'); put(x); put(y) }
    override fun cubic(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
        op('C'); put(x1); put(y1); put(x2); put(y2); put(x3); put(y3)
    }
    override fun close() { op('Z') }
    override fun toString() = b.toString()
}

/** نجمة في السماء: موضعها كسور من عرض الترويسة وارتفاعها، ونصف قطرها بالنقاط، ولمعانها، ومجموعتها في الوميض */
internal class SkyStar(val x: Float, val y: Float, val r: Float, val alpha: Float, val group: Int)

/**
 * رسم الأفق في ترويسة الرئيسية: قباب ومآذن مبسّطة من خطوط هذا التطبيق (ليست مبنى بعينه)، كأنها قُصّت من ورق الصفحة نفسها:
 * الطبقة القريبة بلون الصفحة، والبعيدة بلون الأفق. الوحدة نقطة (dp)، والصفر على خط الأرض، والأعلى سالب.
 */
internal object SkyArt {
    /** ارتفاع الأرض تحت خط الأفق، وما تحتاجه السماء من الارتفاع للقوس والأفق */
    const val GROUND = 16f
    const val BAND = 108f
    /** مجموعات النجوم في الوميض البطيء */
    const val GROUPS = 3

    /** الأفق القريب بعرض [w] */
    fun near(w: Float, p: ArtPen) {
        hills(p, w, 4f, 5f, 2.6f)
        val wide = w > 620f
        town(p, 0f, if (wide) w * .05f else w * .10f, 4f, 3, 3f, 6f)
        if (!wide) {
            mosque(p, w * .205f, 2f, .74f)
            small(p, w * .915f, 3f, .62f)
        } else {
            // الشاشات العريضة: العمران على الجانبين والوسط مفتوح
            mosque(p, w * .13f, 2f, .86f)
            small(p, w * .30f, 3f, .60f)
            small(p, w * .74f, 3f, .56f)
            mosque(p, w * .90f, 3f, .70f)
        }
    }

    /** الأفق البعيد الباهت خلفه */
    fun far(w: Float, p: ArtPen) {
        hills(p, w, 0f, 7f, 1f)
        town(p, 0f, w, 0f, 5, 5f, 13f)
        val step = 390f
        var x = 0f
        while (x < w) {
            small(p, x + step * .47f, -3f, .62f)
            mosque(p, x + step * .74f, -4f, .50f)
            x += step
        }
    }

    /** نجوم موزعة بثبات (البذرة واحدة)، أكثرها دقيق وأعلاها أكثف */
    fun stars(count: Int = 90): List<SkyStar> {
        val r = Random(7)
        return List(count) { i ->
            val x = r.nextFloat()
            val u = r.nextFloat()
            val y = u * (.55f + .45f * u) * .92f + .01f
            val q = r.nextFloat()
            SkyStar(x, y, .45f + .95f * q * q * q * q, (.45f + .55f * r.nextFloat()) * (1 - .75f * y), i % GROUPS)
        }
    }

    // ---------- الأشكال ----------

    private fun box(p: ArtPen, x0: Float, x1: Float, b: Float, t: Float) {
        p.move(x0, b); p.line(x0, t); p.line(x1, t); p.line(x1, b); p.close()
    }

    private fun circle(p: ArtPen, cx: Float, cy: Float, r: Float) {
        val k = r * .5523f
        p.move(cx - r, cy)
        p.cubic(cx - r, cy - k, cx - k, cy - r, cx, cy - r)
        p.cubic(cx + k, cy - r, cx + r, cy - k, cx + r, cy)
        p.cubic(cx + r, cy + k, cx + k, cy + r, cx, cy + r)
        p.cubic(cx - k, cy + r, cx - r, cy + k, cx - r, cy)
        p.close()
    }

    /** قبة مدببة برأسها (الجامور) */
    private fun dome(p: ArtPen, cx: Float, b: Float, r: Float, h: Float, top: Boolean = true) {
        p.move(cx - r, b)
        p.cubic(cx - r * 1.05f, b - h * .50f, cx - r * .46f, b - h * .82f, cx, b - h)
        p.cubic(cx + r * .46f, b - h * .82f, cx + r * 1.05f, b - h * .50f, cx + r, b)
        p.close()
        if (!top) return
        val f = max(3.2f, r * .34f)
        p.move(cx - .55f, b - h + 1.2f); p.line(cx - .3f, b - h - f); p.line(cx + .3f, b - h - f); p.line(cx + .55f, b - h + 1.2f); p.close()
        circle(p, cx, b - h - f * .42f, .95f)
    }

    /** مئذنة: بدن يضيق إلى الأعلى، وشرفة، وعنق، ورأس مدبب */
    private fun minaret(p: ArtPen, cx: Float, b: Float, h: Float, w: Float) {
        val q = w / 2
        val y = b - h * .62f
        val y2 = b - h * .84f
        p.move(cx - q * 1.12f, b + 8); p.line(cx - q * .92f, y); p.line(cx + q * .92f, y); p.line(cx + q * 1.12f, b + 8); p.close()
        p.move(cx - q * .9f, y + w * .55f); p.line(cx - q * 1.75f, y - w * .1f); p.line(cx - q * 1.75f, y - w * .5f)
        p.line(cx + q * 1.75f, y - w * .5f); p.line(cx + q * 1.75f, y - w * .1f); p.line(cx + q * .9f, y + w * .55f); p.close()
        box(p, cx - q * .66f, cx + q * .66f, y, y2)
        box(p, cx - q, cx + q, y2 + w * .12f, y2 - w * .16f)
        dome(p, cx, y2, q * .78f, h * .115f, top = false)
        p.move(cx - .42f, b - h * .94f); p.line(cx - .2f, b - h - 1); p.line(cx + .2f, b - h - 1); p.line(cx + .42f, b - h * .94f); p.close()
    }

    /** مصلى بقبة كبيرة على رقبة، وقباب متدرجة حولها، ومئذنة واحدة عالية */
    private fun mosque(p: ArtPen, cx: Float, b: Float, k: Float) {
        box(p, cx - 44 * k, cx + 58 * k, b + 8, b - 12 * k)
        box(p, cx - 22 * k, cx + 22 * k, b, b - 17 * k)
        box(p, cx - 17.5f * k, cx + 17.5f * k, b, b - 21 * k)
        dome(p, cx, b - 20.6f * k, 17.5f * k, 21 * k)
        dome(p, cx + 31 * k, b - 11.6f * k, 9.4f * k, 11.5f * k)
        dome(p, cx + 48.5f * k, b - 11.6f * k, 6.4f * k, 8 * k, top = false)
        dome(p, cx - 32 * k, b - 11.6f * k, 7.6f * k, 9.4f * k, top = false)
        minaret(p, cx - 48 * k, b, 68 * k, 5.4f * k)
    }

    /** مسجد حيّ صغير: قبة ومئذنة */
    private fun small(p: ArtPen, cx: Float, b: Float, k: Float) {
        box(p, cx - 24 * k, cx + 20 * k, b + 8, b - 11 * k)
        box(p, cx - 11.5f * k, cx + 11.5f * k, b, b - 14 * k)
        dome(p, cx, b - 13.6f * k, 11 * k, 13.5f * k)
        dome(p, cx - 17.5f * k, b - 10.6f * k, 5 * k, 6 * k, top = false)
        minaret(p, cx + 26 * k, b, 50 * k, 4.8f * k)
    }

    /** بيوت منخفضة متجاورة، على بعضها قبيبات */
    private fun town(p: ArtPen, from: Float, to: Float, b: Float, seed: Int, lo: Float, hi: Float) {
        val r = Random(seed)
        var x = from - 4
        while (x < to) {
            val w = 12 + 18 * r.nextFloat()
            val h = lo + (hi - lo) * r.nextFloat()
            box(p, x, x + w, b + 8, b - h)
            if (r.nextFloat() < .22f) dome(p, x + w / 2, b - h + .4f, w * .26f, w * .34f, top = false)
            x += w - .3f
        }
    }

    /** الأرض: تلال هادئة تملأ ما تحت الأفق */
    private fun hills(p: ArtPen, w: Float, b: Float, a: Float, phase: Float) {
        val n = max(6, (w / 65).roundToInt())
        fun y(i: Int) = b - a * (.5f + .5f * sin(phase + i * 1.9f))
        p.move(-2f, b + 40); p.line(-2f, y(0)); p.line(0f, y(0))
        for (i in 0 until n) {
            val x0 = w * i / n; val x1 = w * (i + 1) / n; val m = (x0 + x1) / 2
            p.cubic(m, y(i), m, y(i + 1), x1, y(i + 1))
        }
        p.line(w + 2, b + 40); p.close()
    }
}
