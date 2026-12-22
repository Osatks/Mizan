package com.osatks.mizan.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.LongState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import com.osatks.mizan.adhkar.Adhkar
import com.osatks.mizan.core.AppSettings
import com.osatks.mizan.core.Hijri
import com.osatks.mizan.core.PrayTimes
import com.osatks.mizan.core.PrayerTimes
import com.osatks.mizan.core.plusDays
import com.osatks.mizan.i18n.Lang
import com.osatks.mizan.quran.QuranData
import com.osatks.mizan.quran.QuranMeta
import com.osatks.mizan.quran.ayahOfDay
import com.osatks.mizan.widget.AdhkarClock
import com.osatks.mizan.widget.WidgetData
import com.osatks.mizan.widget.WidgetText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

// ما تشترك فيه الرئيسيتان (HomeScreen و NativeHome.ios.kt): وقت الصفحة، وما يُحسب خارج الخيط الرئيسي

/** أذكار الوقت: عنوانها، والقسم الذي تفتحه */
@Immutable
internal class NowAdhkar(val title: String, val section: String)

/** آية اليوم: نصها بلا بسملة، وموضعها */
@Immutable
internal class DayAyah(val text: String, val surah: Int, val ayah: Int)

/** الثانية الحالية (epoch) على حدود الثواني: لا يقرؤها إلا نص العدّاد نفسه، فلا يُعاد تركيب غيره كل ثانية */
@Composable
internal fun rememberSecond(active: Boolean): LongState {
    val second = remember { mutableLongStateOf(Clock.System.now().epochSeconds) }
    LaunchedEffect(active) {
        while (active) {
            val ms = Clock.System.now().toEpochMilliseconds()
            second.longValue = ms / 1000
            delay(1000 - ms % 1000 + 5)
        }
    }
    return second
}

/**
 * الوقت الآن في مكان المستخدم كما تراه الصفحة ([homeMoment]): قيمته ثابتة حتى تنقضي الدقيقة أو يدخل وقت من المواقيت، فتُعاد
 * الصفحة مرة في الدقيقة لا كل ثانية. ويُحسب من جديد مع العودة إلى الصفحة ([active]) في الإطار نفسه، وبعد نوم الجهاز في ثانية.
 */
@Composable
internal fun rememberHomeNow(second: LongState, active: Boolean): LocalDateTime {
    val now by remember(active, AppSettings.place, AppSettings.method, AppSettings.hanafi) {
        var times: Pair<LocalDate, PrayerTimes>? = null
        derivedStateOf {
            second.longValue
            val n = PrayerUtil.now()
            val t = times?.takeIf { it.first == n.date } ?: (n.date to PrayerUtil.times(n.date)).also { times = it }
            homeMoment(n, t.second)
        }
    }
    return now
}

/** بداية الدقيقة الحالية، أو لحظة دخول آخر وقت إن دخل في أثنائها */
internal fun homeMoment(now: LocalDateTime, times: PrayerTimes): LocalDateTime {
    val minute = LocalDateTime(now.year, now.monthNumber, now.dayOfMonth, now.hour, now.minute)
    val entered = PrayTimes.PRAYERS.map { times[it] }.filter { !it.isNaN() }.map { PrayerUtil.at(now.date, it) }.filter { it <= now }.maxOrNull()
    return if (entered != null && entered > minute) entered else minute
}

/** آخر ما حُسب لكل خانة: العودة إلى الرئيسية تجده جاهزاً، فلا تظهر البطاقات فارغة ثم تمتلئ */
private val lastReady = HashMap<String, Pair<Any, Any?>>()

/** قيمة ثقيلة (قراءة ملف أو مرور على المصحف) تُحسب خارج الخيط الرئيسي حين يتغير مفتاحها، وتبقى السابقة حتى تجهز */
@Composable
private fun <T : Any> offMain(slot: String, key: Any, compute: suspend () -> T?): State<T?> {
    @Suppress("UNCHECKED_CAST")
    val ready = remember { lastReady[slot]?.takeIf { it.first == key }?.second as T? }
    return produceState(ready, key) {
        if (lastReady[slot]?.first == key && value != null) return@produceState
        val v = withContext(Dispatchers.Default) { runCatching { compute() }.getOrNull() }
        lastReady[slot] = key to v
        value = v
    }
}

/** أذكار الوقت (أداة «أذكار الوقت» نفسها): النافذة من مواقيت أمس واليوم وغد، وعنوانها من ملف الأذكار */
@Composable
internal fun rememberNowAdhkar(now: LocalDateTime, lang: Lang): State<NowAdhkar?> =
    offMain("adhkar", listOf(now.date, now.hour, now.minute, AppSettings.place, AppSettings.method, AppSettings.hanafi, lang)) {
        AdhkarClock.range(now.date.plusDays(-1), 2, { d -> PrayerUtil.times(d) }, { d -> Hijri.toHijri(d) })
            .firstOrNull { now >= it.start && now < it.end }
            ?.let { NowAdhkar(WidgetData.title(it, lang, WidgetText.of(lang.code), Adhkar.tr(lang)), it.section) }
    }

/** آية اليوم: اختيارها يمرّ على المصحف كله */
@Composable
internal fun rememberDayAyah(today: LocalDate): State<DayAyah?> = offMain("ayah", today) {
    val text = QuranData.uthmani()
    val idx = ayahOfDay(text, today)
    val (surah, ayah) = QuranMeta.locate(idx)
    DayAyah(QuranData.withoutBismillah(text, idx), surah, ayah)
}
