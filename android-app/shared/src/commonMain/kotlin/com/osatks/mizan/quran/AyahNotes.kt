package com.osatks.mizan.quran

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.osatks.mizan.core.AppSettings
import com.osatks.mizan.core.Backup
import com.osatks.mizan.core.Search
import com.osatks.mizan.i18n.Strings

/**
 * لون التدبّر: أربعة ألوان هادئة يصنّف بها القارئ ما كتبه، أو بلا لون (ذهب المصحف). [code] رمزه المحفوظ،
 * و[light] على الورق الفاتح و[dark] على الورق الليلي (ARGB): اللون نفسه في المصحف والقائمة وورقة الكتابة.
 */
enum class NoteColor(val code: String, val light: Long, val dark: Long) {
    NONE("", 0xFFCDA349, 0xFFDDB860),
    GREEN("g", 0xFF5E8C6A, 0xFF8FBF9C),
    BLUE("b", 0xFF5B7FA6, 0xFF8FB3D9),
    ROSE("r", 0xFFB5656B, 0xFFDD9CA0),
    VIOLET("v", 0xFF8470A8, 0xFFB5A3D9);

    fun argb(onDark: Boolean): Long = if (onDark) dark else light

    companion object {
        /** رمز غير معروف (من إصدار أحدث) يُقرأ بلا لون */
        fun of(code: String): NoteColor = entries.firstOrNull { it.code == code } ?: NONE
    }
}

/** تدبّر واحد على الآية [index] (فهرسها في المصحف كله)؛ الوقتان بالميلي ثانية منذ 1970، و0 إن لم يُعرفا */
data class AyahNote(
    val index: Int, val text: String, val created: Long, val updated: Long, val color: NoteColor = NoteColor.NONE,
) {
    /** النص مطبَّعاً للبحث (مرة واحدة لكل تدبّر) */
    val normalized: String by lazy(LazyThreadSafetyMode.NONE) { Search.normalize(text) }
}

/** نتيجة الحفظ */
enum class NoteSave {
    SAVED,
    /** لا جديد فيه */
    UNCHANGED,
    /** امتلأت مساحة التدبّرات ([NoteStore.MAX_TOTAL]): لم يُحفظ، ويبقى المحفوظ قبله كما هو */
    FULL,
}

enum class NoteSort { RECENT, MUSHAF }

/**
 * صيغة الحفظ: لكل تدبّر مفتاح وحده «qn_2_255» (السورة والآية)، وقيمته «1|أُنشئ|عُدّل|اللون|النص».
 * النص آخر الحقول ويُكتب كما هو، ففواصله وأسطره ورموزه لا تلتبس بالصيغة؛ وتلف قيمة لا يمس غيرها.
 */
object NoteStore {
    const val PREFIX = "qn_"
    private const val VERSION = "1"

    /** أطول تدبّر يُكتب (حروف UTF-16) */
    const val MAX_CHARS = 2000

    /**
     * مساحة التدبّرات كلها بالبايت: دون حد مزامنة iCloud (تُرسل البيانات كلها في أقل من 900 كيلوبايت، CloudSync.ios.kt)
     * بما يترك متسعاً لسائر الإعدادات. تسع نحو 145 تدبّراً عربياً بأقصى طول (ونحو 98 بالبنغالية: ثلاثة بايتات للحرف)،
     * أو نحو ألف بطول معتاد (250 حرفاً).
     */
    const val MAX_TOTAL = 600_000

    /** ما يزيده كل تدبّر في المستند: مفتاحه وفواصله وأوقاته */
    private const val OVERHEAD = 120

    fun key(index: Int): String = QuranMeta.locate(index).let { (s, a) -> "$PREFIX${s}_$a" }

    /** فهرس الآية من مفتاحها، أو null لمفتاح ليس لتدبّر آية */
    fun index(key: String): Int? {
        if (!key.startsWith(PREFIX)) return null
        val parts = key.removePrefix(PREFIX).split('_')
        if (parts.size != 2) return null
        val s = parts[0].toIntOrNull() ?: return null
        val a = parts[1].toIntOrNull() ?: return null
        if (s !in 1..QuranMeta.SURAHS || a !in 1..QuranMeta.COUNTS[s - 1]) return null
        return QuranMeta.index(s, a)
    }

    /** أول [max] حرفاً، دون أن يُقطع رمز تعبيري في وسطه */
    fun cut(text: String, max: Int): String {
        if (text.length <= max) return text
        val end = if (max > 0 && text[max - 1].isHighSurrogate()) max - 1 else max
        return text.substring(0, end)
    }

    /**
     * النص كما يُحفظ: الأسطر بـ \n وحدها، وبلا حروف التحكم وأنصاف الرموز (لا يقبلها ملف الإعدادات في كل نظام،
     * وقد تُفسد قراءته كله)، ولا يتجاوز [max]
     */
    fun clean(text: String, max: Int = MAX_CHARS): String {
        val b = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                c == '\r' -> { b.append('\n'); if (text.getOrNull(i + 1) == '\n') i++ }
                c == '\n' || c == '\t' -> b.append(c)
                c < ' ' || c == '\u007F' || c == '\uFFFE' || c == '\uFFFF' -> {}
                c.isHighSurrogate() -> if (text.getOrNull(i + 1)?.isLowSurrogate() == true) { b.append(c).append(text[i + 1]); i++ }
                c.isLowSurrogate() -> {}
                else -> b.append(c)
            }
            i++
        }
        return cut(b.toString(), max)
    }

    fun encode(n: AyahNote): String = "$VERSION|${n.created}|${n.updated}|${n.color.code}|${n.text}"

    /**
     * يقرأ قيمة محفوظة. ما لا يطابق الصيغة (حقل تالف، أو صيغة إصدار أحدث) لا يضيع: يُعرض النص المحفوظ كما هو،
     * ولا يُكتب فوقه حتى يعدّله صاحبه. null للفارغ وحده.
     */
    fun decode(index: Int, raw: String): AyahNote? {
        val p = raw.split('|', limit = 5)
        val note = if (p.size == 5 && p[0] == VERSION) {
            val created = p[1].toLongOrNull()?.coerceAtLeast(0) ?: 0L
            AyahNote(index, p[4], created, p[2].toLongOrNull()?.coerceAtLeast(0) ?: created, NoteColor.of(p[3]))
        } else AyahNote(index, raw, 0L, 0L)
        return note.takeIf { it.text.isNotBlank() }
    }

    /** كل التدبّرات من مخزن الإعدادات؛ المفاتيح والقيم الغريبة تُتجاوز وتبقى في مكانها */
    fun decodeAll(values: Map<String, Any>): NoteBook {
        val out = LinkedHashMap<Int, AyahNote>()
        for ((k, v) in values) {
            val i = index(k) ?: continue
            decode(i, v as? String ?: continue)?.let { out[i] = it }
        }
        return NoteBook(out)
    }

    /** حجم التدبّر في مستند المزامنة بالبايت بأوسع الترميزين (UTF-8 و UTF-16)، ومعه حروف الهروب في JSON */
    fun cost(text: String): Int {
        var n = OVERHEAD
        for (c in text) n += when {
            c == '\n' || c == '\t' || c == '"' || c == '\\' -> 4
            c.code < 0x800 || c.isSurrogate() -> 2
            else -> 3
        }
        return n
    }
}

/** تدبّرات القارئ كلها: قيمة ثابتة تُحسب منها الحال التالية، فتُختبر بلا تخزين ولا واجهة */
class NoteBook(val notes: Map<Int, AyahNote> = emptyMap()) {
    val size: Int get() = notes.size
    val cost: Int by lazy(LazyThreadSafetyMode.NONE) { notes.values.sumOf { NoteStore.cost(it.text) } }

    operator fun get(index: Int): AyahNote? = notes[index]

    /** يكتب تدبّر الآية أو يعدّله؛ وقت الإنشاء يبقى، والنص الفارغ لا يُحفظ */
    fun with(index: Int, text: String, color: NoteColor, now: Long, maxTotal: Int = NoteStore.MAX_TOTAL): Pair<NoteBook, NoteSave> {
        val t = NoteStore.clean(text, Int.MAX_VALUE).trim()
        val old = notes[index]
        if (index !in 0 until QuranMeta.AYAHS || t.isEmpty()) return this to NoteSave.UNCHANGED
        if (old != null && old.text == t && old.color == color) return this to NoteSave.UNCHANGED
        val before = old?.let { NoteStore.cost(it.text) } ?: 0
        val after = NoteStore.cost(t)
        // الاختصار مسموح دائماً ولو امتلأت المساحة
        if (after > before && cost - before + after > maxTotal) return this to NoteSave.FULL
        val note = AyahNote(index, t, old?.created?.takeIf { it > 0 } ?: now, now, color)
        return NoteBook(notes + (index to note)) to NoteSave.SAVED
    }

    fun without(index: Int): NoteBook = if (index in notes) NoteBook(notes - index) else this

    /**
     * التدبّرات للعرض: كل كلمات [query] في النص أو في اسم السورة والآية ([ref])، أو إحالة مثل «2:255»،
     * وبلون [color] إن اختير، بترتيب المصحف أو الأحدث تعديلاً أولاً
     */
    fun list(sort: NoteSort = NoteSort.RECENT, color: NoteColor? = null, query: String = "", ref: (Int) -> String = { "" }): List<AyahNote> {
        val terms = Search.terms(query)
        val at = if (terms.isEmpty()) null else QuranSearch.parseRef(query)
        val found = notes.values.filter { n ->
            (color == null || n.color == color) &&
                (terms.isEmpty() || n.index == at || run {
                    val place by lazy(LazyThreadSafetyMode.NONE) { Search.normalize(ref(n.index)) }
                    terms.all { it in n.normalized || it in place }
                })
        }
        return when (sort) {
            NoteSort.MUSHAF -> found.sortedBy { it.index }
            NoteSort.RECENT -> found.sortedWith(compareByDescending<AyahNote> { it.updated }.thenBy { it.index })
        }
    }
}

/**
 * «تدبّراتي»: ما يكتبه القارئ من تأمّله في الآيات. خاص به: لا يُفهرس في بحث النظام ولا يخرج من التطبيق إلا بمشاركته،
 * ويُحفظ في الإعدادات (المفاتيح qn_*) فيدخل النسخة الاحتياطية ومزامنة iCloud إن فعّلها.
 */
object AyahNotes {
    private var loaded = false

    var book by mutableStateOf(NoteBook())
        private set

    /** يزيد مع كل تغيير: يقرؤه قارئ النظام في iOS ليعيد رسم علامات الصفحة (NativeMushaf) */
    var revision by mutableIntStateOf(0)
        private set

    fun ensure() {
        if (loaded) return
        loaded = true
        AppSettings.init()
        book = NoteStore.decodeAll(AppSettings.backupStore.snapshot())
        revision++
    }

    /** بعد استعادة نسخة احتياطية */
    fun reload() { loaded = false; ensure() }

    fun note(index: Int): AyahNote? = book[index]

    /** لون علامة الآية، أو null إن لم يُكتب عليها شيء */
    fun mark(index: Int): NoteColor? = book[index]?.color

    fun save(index: Int, text: String, color: NoteColor): NoteSave {
        ensure()
        val (next, result) = book.with(index, text, color, Backup.nowMillis())
        if (result == NoteSave.SAVED) {
            book = next
            revision++
            next[index]?.let { AppSettings.putString(NoteStore.key(index), NoteStore.encode(it)) }
        }
        return result
    }

    fun delete(index: Int) {
        ensure()
        if (index !in book.notes) return
        book = book.without(index)
        revision++
        AppSettings.remove(NoteStore.key(index))
    }

    /** مسودة الكتابة على الآية [index]، بما حُفظ عليها إن كان */
    fun draft(index: Int): NoteDraft {
        ensure()
        return NoteDraft(index, note(index), { t, c -> save(index, t, c) }, { delete(index) })
    }
}

/** حال المسودة كما تظهر أعلى ورقة الكتابة */
enum class DraftStatus {
    /** لم يُكتب شيء بعد */
    EMPTY,
    /** تغيّر لم يُحفظ بعد: يُحفظ بعد هدوء قصير ([NoteDraft.DEBOUNCE_MS]) */
    PENDING,
    SAVED,
    /** امتلأت المساحة: النص باقٍ في الورقة ولم يُحفظ */
    FULL,
}

/**
 * ورقة الكتابة على آية: الحفظ تلقائي بعد هدوء قصير وعند إغلاقها. النص الفارغ لا يُحفظ أثناء الكتابة (قد يعيد القارئ
 * كتابته)، فإن أُغلقت الورقة وهو فارغ حُذف التدبّر. مشتركة بين أندرويد و iOS، والواجهتان ترسمان حالها فقط.
 */
class NoteDraft internal constructor(
    val index: Int, initial: AyahNote?,
    private val write: (String, NoteColor) -> NoteSave, private val erase: () -> Unit,
) {
    var text by mutableStateOf(initial?.text ?: "")
        private set
    var color by mutableStateOf(initial?.color ?: NoteColor.NONE)
        private set
    var status by mutableStateOf(if (initial != null) DraftStatus.SAVED else DraftStatus.EMPTY)
        private set
    /** على الآية تدبّر محفوظ (يظهر معه زر الحذف) */
    var stored by mutableStateOf(initial != null)
        private set

    /** الحد في هذه الورقة: نص أطول محفوظ من قبل (نسخة معدّلة يدوياً) لا يُقصّ، ويُختصر فقط */
    val limit: Int = maxOf(NoteStore.MAX_CHARS, initial?.text?.length ?: 0)

    fun type(v: String) {
        val t = NoteStore.cut(v, limit)
        if (t == text) return
        text = t
        touch()
    }

    /** يختار لوناً، ولمس اللون المختار نفسه يرفعه */
    fun tag(c: NoteColor) {
        color = if (c == color) NoteColor.NONE else c
        touch()
    }

    private fun touch() { status = if (text.isBlank()) DraftStatus.EMPTY else DraftStatus.PENDING }

    /** يحفظ ما تغيّر الآن */
    fun flush() {
        if (text.isBlank() || status == DraftStatus.SAVED) return
        status = when (write(text, color)) {
            NoteSave.FULL -> DraftStatus.FULL
            else -> { stored = true; DraftStatus.SAVED }
        }
    }

    /** أُغلقت الورقة: يُحفظ الباقي، ويُحذف التدبّر إن مُسح نصه كله. true إن حُذف */
    fun finish(): Boolean {
        flush()
        if (text.isNotBlank() || !stored) return false
        erase()
        stored = false
        return true
    }

    /** حذف بطلب القارئ (بعد التأكيد) */
    fun delete() {
        text = ""
        status = DraftStatus.EMPTY
        if (stored) erase()
        stored = false
    }

    companion object {
        /** هدوء بعد آخر حرف قبل الحفظ */
        const val DEBOUNCE_MS = 600L
        /** يظهر عدّاد الحروف حين يقترب النص من الحد */
        const val COUNTER_FROM = 1700
    }
}

/** نص المشاركة: الآية وموضعها ثم ما كتبه القارئ، موسوماً بأنه تدبّر شخصي */
fun noteShareText(s: Strings, ayahText: String, ref: String, note: String): String =
    "﴿$ayahText﴾\n[$ref]\n\n${s.noteShareLabel}\n${note.trim()}"

/** سطر واحد من التدبّر للبطاقات ونتائج البحث: الأسطر تُجمع بمسافات */
fun noteExcerpt(text: String, max: Int = 220): String {
    val one = text.split('\n').map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")
    return if (one.length <= max) one else NoteStore.cut(one, max).trimEnd() + "…"
}
