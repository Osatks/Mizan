package com.osatks.mizan.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/** حال صلاة في السجل؛ [code] رمزها المحفوظ */
enum class PrayerMark(val code: Char) {
    /** لم تُسجَّل */
    NONE('0'),
    /** صلاها في وقتها */
    PRAYED('p'),
    /** صلاها في جماعة */
    JAMAAH('j'),
    /** صلاها بعد خروج وقتها */
    LATE('l'),
    /** فاتته: تُضاف إلى القضاء */
    MISSED('m'),
    /** معذور (كالحائض والنفساء): لا قضاء عليها ولا تنقطع بها الأيام المتتالية */
    EXCUSED('e');

    /** صُلّيت، في وقتها أو بعده */
    val done: Boolean get() = this == PRAYED || this == JAMAAH || this == LATE

    companion object {
        fun of(c: Char): PrayerMark = entries.firstOrNull { it.code == c } ?: NONE
    }
}

/** إحصاء فترة: المصلّاة، والتي في جماعة، والمتأخرة، والفائتة، وعدد ما يُنتظر منها (بلا المعذور فيها) */
data class PrayerStats(val done: Int, val jamaah: Int, val late: Int, val missed: Int, val expected: Int) {
    /** نسبة ما صُلّي مما دخل وقته (0 إلى 1) */
    val rate: Float get() = if (expected <= 0) 0f else (done.toFloat() / expected).coerceIn(0f, 1f)
}

/**
 * سجل الصلوات الخمس والقضاء. قيمة ثابتة تُحسب منها الحال التالية، فتُختبر بلا تخزين ولا واجهة (كما في [FastingState]).
 * [months]: لكل شهر ميلادي (yyyy-mm) نص بطول 155: خمسة رموز [PrayerMark] لكل يوم، بترتيب [PrayerLog.KEYS].
 */
data class PrayerLogState(
    val months: Map<String, String> = emptyMap(),
    /** الفوائت الباقية لكل صلاة، بترتيب [PrayerLog.KEYS] */
    val qada: List<Int> = List(PrayerLog.KEYS.size) { 0 },
) {
    private fun index(date: LocalDate, prayer: Int) = (date.dayOfMonth - 1) * PrayerLog.KEYS.size + prayer

    fun mark(date: LocalDate, key: String): PrayerMark {
        val i = PrayerLog.KEYS.indexOf(key)
        if (i < 0) return PrayerMark.NONE
        return PrayerMark.of(months[PrayerLog.month(date)]?.getOrNull(index(date, i)) ?: '0')
    }

    fun day(date: LocalDate): List<PrayerMark> = PrayerLog.KEYS.map { mark(date, it) }

    /** يسجّل صلاة: الفائتة تزيد قضاءها واحدة، ورفع الفوات ينقصه */
    fun with(date: LocalDate, key: String, target: PrayerMark): PrayerLogState {
        val i = PrayerLog.KEYS.indexOf(key)
        if (i < 0) return this
        val old = mark(date, key)
        if (old == target) return this
        val m = PrayerLog.month(date)
        val chars = (months[m] ?: "").padEnd(PrayerLog.MONTH_SIZE, '0').toCharArray()
        chars[index(date, i)] = target.code
        val text = chars.concatToString()
        val next = if (text.all { it == '0' }) months - m else months + (m to text)
        val delta = (if (target == PrayerMark.MISSED) 1 else 0) - (if (old == PrayerMark.MISSED) 1 else 0)
        return copy(months = next).withQada(key, delta)
    }

    /** يزيد فوائت صلاة أو ينقصها؛ لا تنزل عن صفر */
    fun withQada(key: String, delta: Int): PrayerLogState {
        val i = PrayerLog.KEYS.indexOf(key)
        if (i < 0 || delta == 0) return this
        return copy(qada = qada.mapIndexed { k, n -> if (k == i) (n + delta).coerceIn(0, PrayerLog.MAX_QADA) else n })
    }

    /**
     * إحصاء الأيام من [from] إلى [to]. [entered]: هل دخل وقت صلاة في يوم (صلوات اليوم التي لم تدخل لا تُنتظر)؛
     * وما قبل أول يوم مسجَّل لا يُحسب تقصيراً.
     */
    fun stats(from: LocalDate, to: LocalDate, entered: (LocalDate, String) -> Boolean): PrayerStats {
        var done = 0; var jamaah = 0; var late = 0; var missed = 0; var expected = 0
        val first = firstDay() ?: return PrayerStats(0, 0, 0, 0, 0)
        var d = if (from < first) first else from
        while (d <= to) {
            for (k in PrayerLog.KEYS) {
                val m = mark(d, k)
                if (m == PrayerMark.EXCUSED) continue
                if (m == PrayerMark.NONE && !entered(d, k)) continue
                expected++
                if (m.done) done++
                when (m) { PrayerMark.JAMAAH -> jamaah++; PrayerMark.LATE -> late++; PrayerMark.MISSED -> missed++; else -> {} }
            }
            d = d.plusDays(1)
        }
        return PrayerStats(done, jamaah, late, missed, expected)
    }

    /** أول يوم فيه تسجيل */
    fun firstDay(): LocalDate? {
        val m = months.keys.minOrNull() ?: return null
        val i = months.getValue(m).indexOfFirst { it != '0' }
        if (i < 0) return null
        return runCatching { LocalDate(m.substring(0, 4).toInt(), m.substring(5, 7).toInt(), i / PrayerLog.KEYS.size + 1) }.getOrNull()
    }

    /**
     * الأيام المتتالية التي صُلّيت فيها الخمس حتى [today]. اليوم يُحسب إن اكتمل، ولا يقطعها إن لم ينتهِ بعد؛
     * وصلاة المعذور لا تقطعها، ويوم العذر كله لا يُعدّ منها.
     */
    fun streak(today: LocalDate): Int {
        fun full(d: LocalDate) = day(d).all { it.done || it == PrayerMark.EXCUSED }
        var d = if (full(today)) today else today.minusDays(1)
        var n = 0
        // حد أقصى للدوران: السجل يحفظ سنتين
        repeat(PrayerLog.MAX_MONTHS * 31) {
            if (!full(d)) return n
            if (day(d).any { it.done }) n++
            d = d.minusDays(1)
        }
        return n
    }

    val qadaTotal: Int get() = qada.sum()
}

/** سجل الصلاة على هذا الجهاز: يُحفظ في الإعدادات بمفاتيح pl_*، فيدخل النسخة الاحتياطية ومزامنة iCloud تلقائياً */
object PrayerLog {
    /** الصلوات المسجَّلة بترتيب رموزها في اليوم */
    val KEYS = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")
    const val MONTH_SIZE = 155
    const val MAX_MONTHS = 24
    const val MAX_QADA = 9999

    const val K_LOG = "pl_log"
    const val K_QADA = "pl_qada"

    private var loaded = false

    var state by mutableStateOf(PrayerLogState())
        private set

    fun month(d: LocalDate): String = d.toString().substring(0, 7)

    fun ensure() {
        if (loaded) return
        loaded = true
        AppSettings.init()
        state = decode(AppSettings.getString(K_LOG, ""), AppSettings.getString(K_QADA, ""))
    }

    /** بعد استعادة نسخة احتياطية */
    fun reload() { loaded = false; ensure() }

    fun decode(log: String, qada: String): PrayerLogState {
        val codes = PrayerMark.entries.map { it.code }.toSet()
        val months = log.split(';').mapNotNull { e ->
            val m = e.substringBefore('=')
            val v = e.substringAfter('=', "")
            if (!MONTH.matches(m) || v.isEmpty()) return@mapNotNull null
            m to v.map { if (it in codes) it else '0' }.joinToString("").take(MONTH_SIZE).padEnd(MONTH_SIZE, '0')
        }.sortedByDescending { it.first }.take(MAX_MONTHS).toMap()
        val q = qada.split(',').map { it.toIntOrNull() ?: 0 }
        return PrayerLogState(months, List(KEYS.size) { (q.getOrNull(it) ?: 0).coerceIn(0, MAX_QADA) })
    }

    fun encodeLog(s: PrayerLogState): String =
        s.months.entries.sortedByDescending { it.key }.take(MAX_MONTHS).joinToString(";") { "${it.key}=${it.value.trimEnd('0')}" }

    private val MONTH = Regex("\\d{4}-(0[1-9]|1[0-2])")

    private fun set(s: PrayerLogState) {
        val old = state
        if (s == old) return
        state = s
        if (s.months != old.months) AppSettings.putString(K_LOG, encodeLog(s))
        if (s.qada != old.qada) AppSettings.putString(K_QADA, s.qada.joinToString(","))
    }

    private fun times(d: LocalDate): PrayerTimes {
        val p = AppSettings.place
        return PrayTimes.compute(d, p.lat, p.lng, p.tz, AppSettings.method, AppSettings.hanafi, p.elev)
    }

    fun now(): LocalDateTime = nowIn(AppSettings.place.tz)

    /** يوم الصلاة الآن: بعد منتصف الليل وقبل الفجر ما زال يوم أمس (عشاؤه تُسجَّل فيه) */
    fun today(now: LocalDateTime = now()): LocalDate {
        val fajr = times(now.date).fajr
        val h = now.hour + now.minute / 60.0
        return if (!fajr.isNaN() && h < fajr) now.date.minusDays(1) else now.date
    }

    /** هل دخل وقت الصلاة [key] في يوم [d]: لا تُسجَّل صلاة قبل وقتها */
    fun entered(d: LocalDate, key: String, now: LocalDateTime = now()): Boolean {
        if (d < now.date) return true
        if (d > now.date) return false
        val t = times(d)[key]
        return !t.isNaN() && now.hour + now.minute / 60.0 + now.second / 3600.0 >= t
    }

    /** يسجّل حال صلاة دخل وقتها؛ false إن لم يدخل بعد */
    fun mark(d: LocalDate, key: String, m: PrayerMark): Boolean {
        ensure()
        if (m != PrayerMark.NONE && !entered(d, key)) return false
        set(state.with(d, key, m))
        return true
    }

    /** لمسة واحدة: تُسجَّل مصلّاة، ولمسة ثانية ترفع التسجيل */
    fun toggle(d: LocalDate, key: String): Boolean {
        ensure()
        return mark(d, key, if (state.mark(d, key) == PrayerMark.NONE) PrayerMark.PRAYED else PrayerMark.NONE)
    }

    /** صلوات اليوم كلها بعذر، أو رفع العذر عنها */
    fun excuseDay(d: LocalDate, on: Boolean) {
        ensure()
        var s = state
        for (k in KEYS) {
            val m = s.mark(d, k)
            if (on && !m.done) s = s.with(d, k, PrayerMark.EXCUSED)
            if (!on && m == PrayerMark.EXCUSED) s = s.with(d, k, PrayerMark.NONE)
        }
        set(s)
    }

    fun qadaPlus(key: String) { ensure(); set(state.withQada(key, +1)) }

    /** قضى صلاة فائتة */
    fun qadaDone(key: String) { ensure(); set(state.withQada(key, -1)) }

    fun stats(from: LocalDate, to: LocalDate, now: LocalDateTime = now()): PrayerStats {
        ensure()
        return state.stats(from, to) { d, k -> entered(d, k, now) }
    }
}
