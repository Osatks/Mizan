package com.osatks.mizan.core


/**
 * تطبيع نصوص البحث ليجد المستخدم ما يريد مهما كتب: يحذف التشكيل والعلامات، ويوحّد صور الألف والياء
 * والتاء المربوطة والحروف الفارسية والأردية مع مقابلها العربي، ويحوّل الأرقام الشرقية إلى لاتينية.
 */
object Search {
    private val MARKS = Regex("\\p{Mn}+")
    private val SPACES = Regex("[\\s\\p{P}\\p{S}]+")

    /**
     * التطبيع حرف بحرف من جدول يُملأ حين يُطلب كل حرف أول مرة (بقواعد [letters] نفسها)، فيُطبَّع المصحف كله في بضعة أجزاء
     * من الألف من الثانية بدل ثلاثة تعبيرات نمطية لكل آية. ما لا يُطبَّع حرفاً بحرف (Σ، والرموز خارج الجدول) يمر بـ [slow]
     */
    fun normalize(text: String): String {
        val out = StringBuilder(text.length)
        var gap = false
        for (ch in text) {
            val v = mapped(ch)
            when (v) {
                REMOVED -> continue
                ' ' -> { gap = true; continue }
                SLOW -> if (ch != 'ো' && ch != 'ৌ') return slow(text)
            }
            if (gap) { if (out.isNotEmpty()) out.append(' '); gap = false }
            when {
                v != SLOW -> out.append(v)
                // حركتان بنغاليتان تتفككان إلى حرفين
                ch == 'ো' -> out.append('\u09C7').append('\u09BE')
                else -> out.append('\u09C7').append('\u09D7')
            }
        }
        return out.toString().trim()
    }

    /** في الجدول: لم يُحسب بعد (صفر)، أو يُحذف، أو لا يكفيه حرف واحد؛ والمسافة فاصل بين كلمتين */
    private const val REMOVED = '\uFFFE'
    private const val SLOW = '\uFFFF'
    /** اللاتينية والكيريلية والعربية والبنغالية وعلامات الترقيم (0…2FFF)، ثم الصيغ العربية (FB00…FFFF) */
    private const val LOW = 0x3000
    private const val HIGH = 0xFB00
    private val table = CharArray(LOW + 0x10000 - HIGH)

    private fun mapped(ch: Char): Char {
        val c = ch.code
        val i = when {
            c < LOW -> c
            c >= HIGH -> LOW + c - HIGH
            else -> return SLOW
        }
        val known = table[i]
        if (known != '\u0000') return known
        // خيطان قد يحسبان الحرف نفسه معاً، والنتيجة واحدة
        return single(ch).also { table[i] = it }
    }

    private fun single(ch: Char): Char {
        // Σ في آخر الكلمة تصغيرها ς، وفي غيره σ
        if (ch == 'Σ') return SLOW
        val r = letters(ch.toString())
        return when {
            r.isEmpty() -> REMOVED
            r.length > 1 || r[0] >= REMOVED -> SLOW
            SPACES.matches(r) -> ' '
            else -> r[0]
        }
    }

    /** التطبيع بالتعبيرات النمطية: يُبنى منه الجدول، ويُستعمل للنصوص التي لا يكفيها */
    internal fun slow(text: String): String = letters(text).replace(SPACES, " ").trim()

    private fun letters(text: String): String {
        val decomposed = com.osatks.mizan.platform.Platform.decompose(text.lowercase())
        val sb = StringBuilder(decomposed.length)
        for (ch in decomposed.replace(MARKS, "")) {
            sb.append(
                when (ch) {
                    'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                    'ة' -> 'ه'
                    'ى', 'ی', 'ے', 'ئ' -> 'ي'
                    'ک' -> 'ك'
                    'ہ', 'ھ', 'ۀ' -> 'ه'
                    'ؤ' -> 'و'
                    'ı' -> 'i'
                    // التطويل والوصلات، والفواصل العليا في الأسماء المنقولة (En'âm، Al-A'raf) تُحذف ولا تفصل الكلمة
                    'ـ', '\u200C', '\u200D', '\'', '\u2019', '\u2018', '\u02BC', '\u02BB', '\u02BE', '\u02BF', '`' -> continue
                    in '٠'..'٩' -> '0' + (ch - '٠')
                    in '۰'..'۹' -> '0' + (ch - '۰')
                    in '০'..'৯' -> '0' + (ch - '০')
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    /**
     * درجة التطابق: 0 = لا تطابق. كل كلمات البحث يجب أن توجد؛ وتعلو الدرجة إذا بدأ الاسم بها
     * أو بدأت بها كلمة فيه.
     */
    fun score(query: List<String>, name: String, extra: String = ""): Int {
        if (query.isEmpty()) return 0
        val n = normalize(name)
        val all = "$n ${normalize(extra)}"
        var total = 0
        for (q in query) {
            total += when {
                n.startsWith(q) -> 30
                n.contains(" $q") -> 20
                n.contains(q) -> 12
                all.contains(" $q") || all.startsWith(q) -> 8
                all.contains(q) -> 4
                else -> return 0
            }
        }
        return total
    }

    fun terms(q: String): List<String> = normalize(q).split(' ').filter { it.isNotEmpty() }
}
