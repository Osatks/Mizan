package com.osatks.mizan.i18n.pack

import com.osatks.mizan.platform.Lock
import com.osatks.mizan.platform.locked

/**
 * قارئ JSON صغير لحزم اللغات (يعمل في اختبارات JVM بخلاف org.json في أندرويد).
 * الكائن Map<String, Any?> مرتب، والمصفوفة List<Any?>، والأرقام Double أو Long، و null.
 */
object Json {
    fun parse(text: String): Any? = Reader(text).run { val v = value(); ws(); if (i != s.length) fail("trailing data"); v }

    @Suppress("UNCHECKED_CAST")
    fun obj(text: String): Map<String, Any?> = parse(text) as? Map<String, Any?> ?: throw IllegalArgumentException("JSON object expected")

    /**
     * كائن كبير تُقرأ مفاتيحه حين تُطلب بترتيبها في النص، فلا يُحلَّل ما بعد المطلوب: يُسجَّل تعريف حزمة اللغة دون نصوصها، ويُعرف
     * عنوان قسم من الأذكار دون الأذكار. [later]: مفاتيح لا تُحلَّل قيمها وإن مرّ بها، بل تُعاد أماكنها ([Slice])؛ و[split]:
     * مفتاح كائن تُعاد عناصره كلها أماكن (مفتاح ← [Slice]، كحديث واحد من ٣٦٦).
     */
    class Doc(text: String, private val later: Set<String> = emptySet(), private val split: String? = null) {
        private val reader = Reader(text)
        private val seen = LinkedHashMap<String, Any?>()
        private val lock = Lock()
        private var more: Boolean

        init {
            reader.ws()
            if (text.getOrNull(reader.i) != '{') throw IllegalArgumentException("JSON object expected")
            more = reader.begin()
        }

        operator fun get(key: String): Any? = lock.locked {
            while (more && key !in seen) more = reader.entry(seen, later, split)
            seen[key]
        }
    }

    /** قيمة في النص لم تُحلَّل بعد */
    class Slice internal constructor(private val text: String, private val from: Int) {
        fun read(): Any? = Reader(text, from).value()
    }

    private class Reader(val s: String, var i: Int = 0) {
        /** أقرب شرطة مائلة بعد الموضع (-1 لا توجد): تُعرف بها النصوص التي بلا رموز هروب فتُقتطع كما هي */
        private var slash = -2

        fun fail(m: String): Nothing = throw IllegalArgumentException("JSON: $m at $i")
        fun ws() { while (i < s.length) { val c = s[i]; if (c > ' ' && c.code < 0x80 || !c.isWhitespace()) return; i++ } }
        fun value(): Any? {
            ws()
            if (i >= s.length) fail("unexpected end")
            return when (val c = s[i]) {
                '{' -> obj()
                '[' -> arr()
                '"' -> str()
                't' -> word("true", true)
                'f' -> word("false", false)
                'n' -> word("null", null)
                else -> if (c == '-' || c.isDigit()) num() else fail("unexpected '$c'")
            }
        }
        fun word(w: String, v: Any?): Any? { if (!s.startsWith(w, i)) fail("bad literal"); i += w.length; return v }
        fun num(): Any {
            val st = i
            // العدد الصحيح (أكثر الأعداد: الفهارس والتكرار والإصدار) بلا نص مؤقت
            var p = i
            val neg = s[p] == '-'
            if (neg) p++
            val digits = p
            var n = 0L
            while (p < s.length && s[p] in '0'..'9' && p - digits < 18) n = n * 10 + (s[p++] - '0')
            if (p > digits && (p == s.length || !(s[p].isDigit() || s[p] in "+-.eE"))) { i = p; return if (neg) -n else n }
            while (i < s.length && (s[i].isDigit() || s[i] in "+-.eE")) i++
            val t = s.substring(st, i)
            return t.toLongOrNull() ?: t.toDoubleOrNull() ?: fail("bad number")
        }
        fun str(): String {
            i++
            val end = s.indexOf('"', i)
            if (end < 0) { i = s.length; fail("unterminated string") }
            if (!escaped(end)) return s.substring(i, end).also { i = end + 1 }
            // ما بين رموز الهروب يُنسخ قطعة واحدة
            val b = StringBuilder(end - i + 16)
            while (true) {
                val q = s.indexOf('"', i)
                if (q < 0) { i = s.length; fail("unterminated string") }
                if (!escaped(q)) { b.append(s.substring(i, q)); i = q + 1; return b.toString() }
                b.append(s.substring(i, slash))
                i = slash + 1
                if (i >= s.length) fail("bad escape")
                when (val e = s[i++]) {
                    'n' -> b.append('\n'); 't' -> b.append('\t'); 'r' -> b.append('\r')
                    'b' -> b.append('\b'); 'f' -> b.append('\u000C')
                    'u' -> { if (i + 4 > s.length) fail("bad escape"); b.append(s.substring(i, i + 4).toInt(16).toChar()); i += 4 }
                    else -> b.append(e)
                }
            }
        }
        /** أفي النص من [i] إلى [end] رمز هروب؟ */
        private fun escaped(end: Int): Boolean {
            if (slash != -1 && slash < i) slash = s.indexOf('\\', i)
            return slash in 0 until end
        }
        /** يتجاوز نصاً دون نسخه */
        private fun skipStr() {
            i++
            while (true) {
                val end = s.indexOf('"', i)
                if (end < 0) { i = s.length; fail("unterminated string") }
                if (!escaped(end)) { i = end + 1; return }
                i = slash + 2
            }
        }
        /** يتجاوز قيمة دون تحليلها (تُطابَق الأقواس وتُتجاوز النصوص) */
        fun skip() {
            ws()
            if (i >= s.length) fail("unexpected end")
            var depth = 0
            while (true) {
                if (i >= s.length) fail("unexpected end")
                when (s[i]) {
                    '"' -> skipStr()
                    '{', '[' -> { depth++; i++ }
                    '}', ']' -> { depth--; i++ }
                    ',', ':', ' ', '\n', '\r', '\t' -> { i++; continue }
                    else -> { while (i < s.length && s[i] !in ",:}] \n\r\t") i++ }
                }
                if (depth <= 0) return
            }
        }
        fun arr(): List<Any?> {
            i++
            val out = ArrayList<Any?>()
            ws(); if (s.getOrNull(i) == ']') { i++; return out }
            while (true) {
                out += value(); ws()
                when (s.getOrNull(i++)) { ',' -> continue; ']' -> return out; else -> fail("',' or ']' expected") }
            }
        }
        /** [later] و null: كل العناصر أماكن ([Slice]) بلا تحليل */
        fun obj(later: Set<String>? = emptySet()): Map<String, Any?> {
            val out = LinkedHashMap<String, Any?>()
            if (begin()) while (entry(out, later)) { /* العنصر التالي */ }
            return out
        }
        /** يدخل الكائن؛ false إن كان فارغاً */
        fun begin(): Boolean {
            i++; ws()
            if (s.getOrNull(i) != '}') return true
            i++
            return false
        }
        /** يقرأ عنصراً (مفتاحاً وقيمته) إلى [out]؛ false إن كان الأخير */
        fun entry(out: MutableMap<String, Any?>, later: Set<String>?, split: String? = null): Boolean {
            ws(); if (s.getOrNull(i) != '"') fail("key expected")
            val k = str(); ws()
            if (s.getOrNull(i++) != ':') fail("':' expected")
            ws()
            out[k] = when {
                later == null || (later.isNotEmpty() && k in later) -> Slice(s, i).also { skip() }
                split != null && k == split && s.getOrNull(i) == '{' -> obj(null)
                else -> value()
            }
            ws()
            return when (s.getOrNull(i++)) { ',' -> true; '}' -> false; else -> fail("',' or '}' expected") }
        }
    }

    /** كتابة منسقة (للقالب الإنجليزي الذي يُترجم منه) */
    fun write(v: Any?, indent: String = ""): String = buildString { put(this, v, indent) }

    private fun put(b: StringBuilder, v: Any?, ind: String) {
        val next = "$ind  "
        when (v) {
            null -> b.append("null")
            is String -> quote(b, v)
            is Boolean, is Number -> b.append(v.toString())
            is Map<*, *> -> {
                if (v.isEmpty()) { b.append("{}"); return }
                b.append("{\n")
                v.entries.forEachIndexed { n, (k, x) ->
                    b.append(next); quote(b, k.toString()); b.append(": "); put(b, x, next)
                    b.append(if (n < v.size - 1) ",\n" else "\n")
                }
                b.append(ind).append('}')
            }
            is List<*> -> {
                if (v.isEmpty()) { b.append("[]"); return }
                // قوائم النصوص القصيرة في سطر واحد
                if (v.all { it is String && it.length < 40 } && v.size <= 12) {
                    b.append('['); v.forEachIndexed { n, x -> if (n > 0) b.append(", "); quote(b, x as String) }; b.append(']'); return
                }
                b.append("[\n")
                v.forEachIndexed { n, x -> b.append(next); put(b, x, next); b.append(if (n < v.size - 1) ",\n" else "\n") }
                b.append(ind).append(']')
            }
            else -> quote(b, v.toString())
        }
    }

    private fun quote(b: StringBuilder, s: String) {
        b.append('"')
        // أكثر النصوص بلا ما يُهرَّب، فتُكتب قطعة واحدة لا حرفاً حرفاً
        var from = 0
        for (i in s.indices) {
            val c = s[i]
            if (c >= ' ' && c != '"' && c != '\\') continue
            if (i > from) b.append(s.substring(from, i))
            from = i + 1
            when (c) {
                '"' -> b.append("\\\""); '\\' -> b.append("\\\\"); '\n' -> b.append("\\n"); '\t' -> b.append("\\t"); '\r' -> b.append("\\r")
                else -> b.append("\\u").append(c.code.toString(16).padStart(4, '0'))
            }
        }
        if (from == 0) b.append(s) else if (from < s.length) b.append(s.substring(from))
        b.append('"')
    }
}
