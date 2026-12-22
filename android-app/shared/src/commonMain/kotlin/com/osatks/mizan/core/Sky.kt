package com.osatks.mizan.core

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDateTime
import kotlin.math.PI
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.pow

/**
 * «سماء ميزان»: لون السماء في ترويسة الرئيسية بحسب الوقت الحقيقي في مكان المستخدم، من مواقيت يومه.
 * ليل بنجومه، ثم ما قبل الفجر، فضوء الفجر، فالشروق، فنهار صافٍ، فذهب العصر، فالغروب، فالشفق، فالليل.
 *
 * الألوان مراسٍ ثابتة ([SkyTone]) عند أوقات اليوم، وما بينها يُمزج في OKLab (كما تراه العين) فلا يقفز لون بين دقيقة وأخرى.
 * الحساب كله هنا بلا واجهة: أندرويد يرسمه في LivingSky، وiPhone يأخذه جاهزاً (NativeHome.ios.kt)، فالسماء واحدة فيهما.
 */
@Immutable
data class Sky(
    /** ألوان التدرج من السمت إلى الأفق عند [Sky.STOPS] (ARGB) */
    val colors: List<Int>,
    /** ظهور النجوم: 0 نهاراً و1 في جوف الليل */
    val stars: Float,
    /** الشمس في السماء (وإلا القمر) */
    val day: Boolean,
    /** موضع الشمس أو القمر على القوس: 0 عند طلوعه و1 عند غروبه */
    val pos: Float,
    /** لون قرصه، ولون الوهج حوله وشدّته */
    val orb: Int, val glow: Int, val glowAlpha: Float,
    /** لون العمران البعيد في الأفق (الأفق نفسه أغمق قليلاً) */
    val far: Int,
    /** النص على أعلى السماء ([TEXT_ZONE]) فاتح، وإلا داكن */
    val lightText: Boolean,
    /** أوقات الصلاة على القوس */
    val ticks: List<SkyTick>,
) {
    /** لون العنوان على السماء، ولون السطر الذي تحته */
    val ink: Int get() = if (lightText) INK_LIGHT else INK_DARK
    val inkSoft: Int get() = if (lightText) INK_LIGHT_SOFT else INK_DARK_SOFT

    /** لون السماء عند ارتفاع [y] من الترويسة (0 أعلاها و1 الأفق) */
    fun at(y: Float): Int = gradientAt(colors, y)

    companion object {
        val STOPS = listOf(0f, .40f, .63f, .82f, 1f)
        /** ما يقع فيه اسم التطبيق وسطره من ارتفاع الترويسة، بأكبر الخطوط */
        const val TEXT_ZONE = .40f
        val INK_LIGHT = argb(0xFFFFFF)
        val INK_LIGHT_SOFT = argb(0xEEF3F6)
        val INK_DARK = argb(0x0A1720)
        val INK_DARK_SOFT = argb(0x142733)
    }
}

/** وقت صلاة على القوس؛ [passed]: مضى */
@Immutable
data class SkyTick(val key: String, val pos: Float, val passed: Boolean)

/** مرساة: ألوان السماء عند وقت من اليوم. [light]: كم فيها من النهار (يخفت به المظهر الداكن) */
private class SkyTone(
    val stars: Float, val light: Float, val orb: Oklab, val glow: Oklab, val glowAlpha: Float, val colors: List<Oklab>,
) {
    constructor(stars: Float, light: Float, orb: Int, glow: Int, glowAlpha: Float, vararg colors: Int) :
        this(stars, light, Oklab.of(argb(orb)), Oklab.of(argb(glow)), glowAlpha, colors.map { Oklab.of(argb(it)) })

    fun mix(o: SkyTone, t: Float): SkyTone {
        fun n(a: Float, b: Float) = a + (b - a) * t
        return if (t <= 0f) this else if (t >= 1f) o else SkyTone(
            n(stars, o.stars), n(light, o.light), orb.mix(o.orb, t), glow.mix(o.glow, t), n(glowAlpha, o.glowAlpha),
            List(colors.size) { colors[it].mix(o.colors[it], t) },
        )
    }
}

private object Tones {
    val NIGHT = SkyTone(1f, 0f, 0xF3EBD3, 0x8FA6CC, .20f, 0x070C1F, 0x0D1732, 0x152544, 0x1F3657, 0x2F4A68)
    val FAJR = SkyTone(.62f, 0f, 0xF3EBD3, 0xC9B9B4, .28f, 0x0C1532, 0x172850, 0x2A4369, 0x53698D, 0xA7A4B0)
    val DAWN = SkyTone(.12f, .15f, 0xFFE3BE, 0xFFC79A, .55f, 0x1A2954, 0x30457A, 0x66699B, 0xBD8E9F, 0xF1BF9C)
    val SUNRISE = SkyTone(0f, .60f, 0xFFE9C4, 0xFFD9A0, .75f, 0x28497A, 0x3F6793, 0x8199B3, 0xE3B797, 0xFBDFAE)
    val MORNING = SkyTone(0f, .90f, 0xFFF3D2, 0xFFEBC0, .55f, 0x20567F, 0x326D8C, 0x6EA0B6, 0xB4CFD0, 0xEFE7D0)
    val DAY = SkyTone(0f, 1f, 0xFFF8E2, 0xFFF4D4, .50f, 0x1D5680, 0x2D6E96, 0x639CBB, 0xA3C8D4, 0xDDEAE5)
    val ASR = SkyTone(0f, .90f, 0xFFEFC6, 0xFFE2A6, .60f, 0x275877, 0x3D6E87, 0x83A3A8, 0xCDC4A6, 0xF2DDAE)
    val GOLDEN = SkyTone(0f, .70f, 0xFFDFA0, 0xFFCB7E, .75f, 0x304C72, 0x4F6788, 0x9A8F92, 0xDFAF82, 0xF8D092)
    val SUNSET = SkyTone(.05f, .35f, 0xFFC07A, 0xFFA867, .80f, 0x282C5C, 0x51447A, 0x9F5B7C, 0xE08663, 0xFABD72)
    val DUSK = SkyTone(.40f, .10f, 0xF6E6C8, 0xD98F86, .40f, 0x151D46, 0x282D5F, 0x4F4177, 0x8D5B82, 0xCD8A7C)
    val ISHA = SkyTone(.85f, 0f, 0xF3EBD3, 0x8E8FB4, .24f, 0x0A112B, 0x121F42, 0x1F3256, 0x36466B, 0x5E6080)

    /** في المظهر الداكن يخفت النهار نحو هذا اللون، فلا يبهر فوق صفحة داكنة */
    val DEEP = Oklab.of(argb(0x0B1220))
}

/** السماء الآن: [now] وقت المكان و[times] مواقيت يومه؛ [dark] في المظهر الداكن (نهار أهدأ) */
fun skyAt(now: LocalDateTime, times: PrayerTimes, dark: Boolean = false): Sky =
    skyAt(now.hour + now.minute / 60.0 + now.second / 3600.0, times, dark)

/**
 * السماء عند الساعة [now] من اليوم (كسرية، 0 إلى 24). دالة خالصة: المدخل نفسه يعطي السماء نفسها.
 * اليوم يُقاس من الزوال (الظهر) اثنتي عشرة ساعة قبله وبعده، فعشاء بعد منتصف الليل وفجر قبله في موضعهما.
 * وفي العروض العليا قد لا يكون للوقت وجود (NaN): في نهار لا ليل له تدور الشمس فوق الأفق وتذهّب السماء عند منتصف الليل،
 * وفي ليل لا نهار له لا يزيد وسط اليوم على ضوء الفجر.
 */
fun skyAt(now: Double, times: PrayerTimes, dark: Boolean = false): Sky {
    val noon = if (times.dhuhr.isNaN()) 12.0 else times.dhuhr
    /** الساعة نفسها في اليوم الذي أوسطه الزوال */
    fun wrap(h: Double): Double = noon - 12 + (h - noon + 12).mod(24.0)

    val sunrise = if (times.sunrise.isNaN()) Double.NaN else wrap(times.sunrise)
    val sunset = if (times.maghrib.isNaN()) Double.NaN else wrap(times.maghrib)
    val hasDay = !sunrise.isNaN() && !sunset.isNaN() && sunrise < noon && sunset > noon
    // لا شروق ولا غروب: إن لم يكن فجر أيضاً فالشمس لا تنزل عن الأفق، وإن كان فهي لا تبلغه
    val midnightSun = !hasDay && times.fajr.isNaN()

    val fajr = times.fajr.takeIf { !it.isNaN() }?.let(::wrap)
    val isha = times.isha.takeIf { !it.isNaN() }?.let(::wrap)
    val asr = times.asr.takeIf { !it.isNaN() }?.let(::wrap)

    // دورة الألوان من جوف الليل إلى مثله: أوسط ما بين العشاء والفجر
    var start = noon - 12
    val anchors = ArrayList<Pair<Double, SkyTone>>(16)
    /** المراسي مرتبة دائماً: ما سبق الذي قبله يُضمّ إليه */
    fun add(at: Double, tone: SkyTone) { anchors += at.coerceIn(anchors.lastOrNull()?.first ?: start, start + 24) to tone }
    when {
        hasDay -> {
            // صيف الشمال: الشمس تنزل قليلاً ثم تعود، فالليل شفق لا يسودّ ولو حُسب الفجر قبيل الشروق
            val length = sunrise + 24 - sunset
            val depth = ((length - 3) / 5).toFloat().coerceIn(0f, 1f)
            val twilight = minOf(1.0, length * .25)
            // وشتاؤه: شمس لا ترتفع عن الأفق، فنهاره القصير ذهبيّ كله
            val high = ((sunset - sunrise - 1) / 5).toFloat().coerceIn(0f, 1f)
            val f = minOf(fajr?.takeIf { it < sunrise } ?: (sunrise - minOf(1.5, length * .35)), sunrise - twilight)
            val i = maxOf(isha?.takeIf { it > sunset } ?: (sunset + minOf(1.5, length * .35)), sunset + twilight)
            val first = Tones.DAWN.mix(Tones.FAJR, depth)
            val last = Tones.DUSK.mix(Tones.ISHA, depth)
            val span = (f + 24 - i).coerceAtLeast(0.0)
            val darkest = last.mix(first, .5f).mix(Tones.DUSK.mix(Tones.NIGHT, depth), (span / 3).toFloat().coerceAtMost(1f))
            start = i + span / 2 - 24
            val a = asr?.takeIf { it > noon && it < sunset } ?: (noon + (sunset - noon) * .6)
            add(start, darkest)
            add(f - minOf(1.1, (f - start) * .5), darkest)
            add(f, first)
            add(f + (sunrise - f) * .55, Tones.DAWN)
            add(sunrise, Tones.SUNRISE)
            add(sunrise + minOf(1.3, (noon - sunrise) * .3), Tones.SUNRISE.mix(Tones.MORNING, high))
            add(noon, Tones.GOLDEN.mix(Tones.DAY, high))
            add(a, Tones.GOLDEN.mix(Tones.ASR, high))
            add(sunset - minOf(.8, (sunset - a) * .35), Tones.GOLDEN)
            add(sunset, Tones.SUNSET)
            add(sunset + (i - sunset) * .42, Tones.DUSK)
            add(i, last)
            add(i + minOf(1.2, (start + 24 - i) * .5), darkest)
            add(start + 24, darkest)
        }
        midnightSun -> {
            add(start, Tones.GOLDEN)
            add(noon - 8, Tones.SUNRISE)
            add(noon - 5, Tones.MORNING)
            add(noon, Tones.DAY)
            add(asr?.takeIf { it > noon } ?: (noon + 5), Tones.ASR)
            add(start + 24, Tones.GOLDEN)
        }
        else -> {
            val f = fajr?.takeIf { it < noon } ?: (noon - 4)
            val i = isha?.takeIf { it > noon } ?: (noon + 4)
            add(start, Tones.NIGHT)
            add(f - minOf(1.1, (f - start) * .5), Tones.NIGHT)
            add(f, Tones.FAJR)
            add(noon - (noon - f) * .3, Tones.DAWN)
            add(noon + (i - noon) * .3, Tones.DUSK)
            add(i, Tones.ISHA)
            add(i + minOf(1.2, (start + 24 - i) * .5), Tones.NIGHT)
            add(start + 24, Tones.NIGHT)
        }
    }

    val t = start + (now - start).mod(24.0)
    val n = (1 until anchors.size).firstOrNull { t <= anchors[it].first } ?: (anchors.size - 1)
    val (t0, a) = anchors[n - 1]
    val (t1, b) = anchors[n]
    val f = if (t1 - t0 < 1e-9) 1f else ((t - t0) / (t1 - t0)).toFloat().coerceIn(0f, 1f)
    val tone = a.mix(b, f)
    val lab = tone.colors.map { it.mix(Tones.DEEP, if (dark) .06f + .30f * tone.light else 0f) }
    val colors = lab.map { it.toArgb() }

    val day = if (hasDay) wrap(now) in sunrise..sunset else midnightSun
    // الليل من الغروب إلى الشروق التالي؛ وبلا شروق ولا غروب دورة القمر أو الشمس كلها حول الزوال
    val night = if (hasDay) sunrise + 24 - sunset else 24.0
    fun place(h: Double): Double = when {
        !hasDay && midnightSun -> (wrap(h) - noon + 12) / 24
        !hasDay -> (wrap(h) - noon).mod(24.0) / 24
        day -> (wrap(h) - sunrise) / (sunset - sunrise)
        else -> (wrap(h) - sunset).mod(24.0) / night
    }
    val pos = place(now).coerceIn(0.0, 1.0)
    val keys = when {
        !hasDay -> PrayTimes.PRAYERS
        day -> listOf("sunrise", "dhuhr", "asr", "maghrib")
        else -> listOf("maghrib", "isha", "fajr", "sunrise")
    }
    val ticks = keys.filter { !times[it].isNaN() }.mapNotNull { k ->
        // طرفا القوس نفسهما: الشروق والمغرب
        val p = when {
            hasDay && k == (if (day) "sunrise" else "maghrib") -> 0.0
            hasDay && k == (if (day) "maghrib" else "sunrise") -> 1.0
            else -> place(times[k])
        }
        if (p in 0.0..1.0) SkyTick(k, p.toFloat(), p <= pos) else null
    }

    fun worst(ink: Int): Double = (0..8).minOf { contrast(ink, gradientAt(colors, Sky.TEXT_ZONE * it / 8)) }
    return Sky(
        colors = colors,
        stars = tone.stars,
        day = day,
        pos = pos.toFloat(),
        orb = tone.orb.toArgb(),
        glow = tone.glow.toArgb(),
        glowAlpha = tone.glowAlpha,
        far = lab[4].mix(lab[2], .42f).toArgb(),
        lightText = worst(Sky.INK_LIGHT_SOFT) >= worst(Sky.INK_DARK_SOFT),
        ticks = ticks,
    )
}

/**
 * وجه القمر في ليلة من الشهر الهجري. [lit]: الجهة المضيئة (1 يمين و-1 يسار)، و[edge]: حد الظل على القطر نفسه من -1 إلى 1
 * (1: هلال لا يكاد يُرى، و0: نصف القمر، و-1: بدر). القمر المتزايد مضيء من جهة الغرب: اليمين شمال خط الاستواء واليسار جنوبه.
 */
@Immutable
data class MoonFace(val lit: Int, val edge: Float) {
    /** النسبة المضيئة من القرص */
    val share: Float get() = (1 - edge) / 2

    companion object {
        private const val MONTH = 29.53
        /** أرقّ هلال يُرسم: هلال الليلة الأولى أدقّ من أن يُرى في قرص صغير */
        private const val THINNEST = .84f

        /** [night]: ليلة الشهر (1 ليلة الهلال)؛ [south]: المكان جنوب خط الاستواء */
        fun of(night: Int, south: Boolean = false): MoonFace {
            val age = night.coerceIn(1, 30) / MONTH
            val waxing = age < .5
            return MoonFace(if (waxing != south) 1 else -1, cos(2 * PI * age).toFloat().coerceAtMost(THINNEST))
        }

        /** ليلة القمر الآن: الليلة تتبع اليوم الذي بعدها، فبعد المغرب ليلةُ الغد. null خارج التقويم */
        fun night(now: LocalDateTime, times: PrayerTimes): Int? {
            val h = now.hour + now.minute / 60.0
            val noon = if (times.dhuhr.isNaN()) 12.0 else times.dhuhr
            val evening = if (times.maghrib.isNaN()) noon + 6 else times.maghrib
            return Hijri.toHijri(if (h >= evening) now.date.plusDays(1) else now.date)?.d
        }
    }
}

// ---------- الألوان ----------

private fun argb(rgb: Int): Int = rgb or (0xFF shl 24)

private fun lin(c: Double): Double = if (c <= .04045) c / 12.92 else ((c + .055) / 1.055).pow(2.4)
private fun gam(c: Double): Double = if (c <= .0031308) 12.92 * c else 1.055 * c.pow(1 / 2.4) - .055

/** لون في OKLab (Björn Ottosson): المزج فيه لا يمرّ بالرمادي ولا تقفز إضاءته */
private class Oklab(val l: Float, val a: Float, val b: Float) {
    fun mix(o: Oklab, t: Float) = if (t <= 0f) this else Oklab(l + (o.l - l) * t, a + (o.a - a) * t, b + (o.b - b) * t)

    fun toArgb(): Int {
        val x = (l + .3963377774 * a + .2158037573 * b).pow(3)
        val y = (l - .1055613458 * a - .0638541728 * b).pow(3)
        val z = (l - .0894841775 * a - 1.2914855480 * b).pow(3)
        fun ch(v: Double) = (gam(v.coerceIn(0.0, 1.0)) * 255 + .5).toInt().coerceIn(0, 255)
        val r = ch(4.0767416621 * x - 3.3077115913 * y + .2309699292 * z)
        val g = ch(-1.2684380046 * x + 2.6097574011 * y - .3413193965 * z)
        val bl = ch(-.0041960863 * x - .7034186147 * y + 1.7076147010 * z)
        return argb((r shl 16) or (g shl 8) or bl)
    }

    companion object {
        fun of(c: Int): Oklab {
            val r = lin((c shr 16 and 255) / 255.0); val g = lin((c shr 8 and 255) / 255.0); val b = lin((c and 255) / 255.0)
            val l = cbrt(.4122214708 * r + .5363325363 * g + .0514459929 * b)
            val m = cbrt(.2119034982 * r + .6806995451 * g + .1073969566 * b)
            val s = cbrt(.0883024619 * r + .2817188376 * g + .6299787005 * b)
            return Oklab(
                (.2104542553 * l + .7936177850 * m - .0040720468 * s).toFloat(),
                (1.9779984951 * l - 2.4285922050 * m + .4505937099 * s).toFloat(),
                (.0259040371 * l + .7827717662 * m - .8086757660 * s).toFloat(),
            )
        }
    }
}

/** لون تدرج السماء [colors] عند ارتفاع [y]: Skia و CoreGraphics تمزجان ما بين نقاطه في sRGB نفسه */
private fun gradientAt(colors: List<Int>, y: Float): Int {
    val s = Sky.STOPS
    val i = (1 until s.size).firstOrNull { y <= s[it] } ?: (s.size - 1)
    return mixSrgb(colors[i - 1], colors[i], ((y - s[i - 1]) / (s[i] - s[i - 1])).coerceIn(0f, 1f))
}

internal fun mixSrgb(a: Int, b: Int, t: Float): Int {
    fun ch(s: Int): Int { val x = a shr s and 255; val y = b shr s and 255; return (x + (y - x) * t + .5f).toInt() }
    return argb((ch(16) shl 16) or (ch(8) shl 8) or ch(0))
}

private fun luminance(c: Int): Double =
    .2126 * lin((c shr 16 and 255) / 255.0) + .7152 * lin((c shr 8 and 255) / 255.0) + .0722 * lin((c and 255) / 255.0)

/** نسبة التباين بين لونين (WCAG) */
internal fun contrast(a: Int, b: Int): Double {
    val x = luminance(a); val y = luminance(b)
    return (maxOf(x, y) + .05) / (minOf(x, y) + .05)
}
