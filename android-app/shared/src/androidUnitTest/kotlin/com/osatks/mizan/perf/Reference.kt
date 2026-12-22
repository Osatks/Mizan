package com.osatks.mizan.perf

import com.osatks.mizan.quran.QuranMeta
import java.text.Normalizer

/**
 * التنفيذ السابق للمسارات التي سُرّعت كما كان حرفياً، ليُقارن به الجديد على البيانات الحقيقية كلها ([FastPathsTest]).
 * لا يُستعمل في التطبيق.
 */
internal object Reference {
    // ---------- المصحف ----------
    fun parse(bytes: ByteArray): Array<String> {
        val out = arrayOfNulls<String>(QuranMeta.AYAHS)
        bytes.decodeToString().lineSequence().let { lines ->
            lines.forEach { line ->
                if (line.isEmpty() || line[0] == '#') return@forEach
                val a = line.indexOf('|')
                val b = line.indexOf('|', a + 1)
                if (a <= 0 || b <= a) return@forEach
                val surah = line.substring(0, a).toIntOrNull() ?: return@forEach
                val ayah = line.substring(a + 1, b).toIntOrNull() ?: return@forEach
                if (surah !in 1..QuranMeta.SURAHS || ayah !in 1..QuranMeta.COUNTS[surah - 1]) return@forEach
                out[QuranMeta.index(surah, ayah)] = line.substring(b + 1).trim()
            }
        }
        return Array(QuranMeta.AYAHS) { out[it] ?: "" }
    }

    fun withoutBismillah(text: Array<String>, index: Int): String {
        val (surah, ayah) = QuranMeta.locate(index)
        val t = text[index]
        if (ayah != 1 || surah == 1 || surah == 9) return t
        val words = t.split(' ')
        if (words.size <= 4) return t
        val head = words.take(4).joinToString(" ")
        return if (normalize(head) == normalize(text[0])) words.drop(4).joinToString(" ") else t
    }

    fun shortAyahs(text: Array<String>): List<Int> = text.indices.filter { withoutBismillah(text, it).length in 40..160 }

    // ---------- البحث ----------
    private val MARKS = Regex("\\p{Mn}+")
    private val SPACES = Regex("[\\s\\p{P}\\p{S}]+")

    fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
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
                    'ـ', '\u200C', '\u200D', '\'', '\u2019', '\u2018', '\u02BC', '\u02BB', '\u02BE', '\u02BF', '`' -> continue
                    in '٠'..'٩' -> '0' + (ch - '٠')
                    in '۰'..'۹' -> '0' + (ch - '۰')
                    in '০'..'৯' -> '0' + (ch - '০')
                    else -> ch
                }
            )
        }
        return sb.toString().replace(SPACES, " ").trim()
    }

    fun stripMarks(text: String): String = buildString(text.length) {
        for (ch in text) {
            when {
                ch in 'ً'..'ٟ' || ch == 'ٰ' || ch in 'ۖ'..'ۭ' || ch == 'ـ' -> {}
                ch == 'ٱ' -> append('ا')
                else -> append(ch)
            }
        }
    }.replace(Regex("\\s+"), " ").trim()

    // ---------- JSON ----------
    fun json(text: String): Any? = Reader(text).run { val v = value(); ws(); if (i != s.length) fail("trailing data"); v }

    private class Reader(val s: String) {
        var i = 0
        fun fail(m: String): Nothing = throw IllegalArgumentException("JSON: $m at $i")
        fun ws() { while (i < s.length && s[i].isWhitespace()) i++ }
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
            while (i < s.length && (s[i].isDigit() || s[i] in "+-.eE")) i++
            val t = s.substring(st, i)
            return t.toLongOrNull() ?: t.toDoubleOrNull() ?: fail("bad number")
        }
        fun str(): String {
            i++
            val b = StringBuilder()
            while (true) {
                if (i >= s.length) fail("unterminated string")
                val c = s[i++]
                when (c) {
                    '"' -> return b.toString()
                    '\\' -> {
                        if (i >= s.length) fail("bad escape")
                        when (val e = s[i++]) {
                            'n' -> b.append('\n'); 't' -> b.append('\t'); 'r' -> b.append('\r')
                            'b' -> b.append('\b'); 'f' -> b.append('\u000C')
                            'u' -> { if (i + 4 > s.length) fail("bad escape"); b.append(s.substring(i, i + 4).toInt(16).toChar()); i += 4 }
                            else -> b.append(e)
                        }
                    }
                    else -> b.append(c)
                }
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
        fun obj(): Map<String, Any?> {
            i++
            val out = LinkedHashMap<String, Any?>()
            ws(); if (s.getOrNull(i) == '}') { i++; return out }
            while (true) {
                ws(); if (s.getOrNull(i) != '"') fail("key expected")
                val k = str(); ws()
                if (s.getOrNull(i++) != ':') fail("':' expected")
                out[k] = value(); ws()
                when (s.getOrNull(i++)) { ',' -> continue; '}' -> return out; else -> fail("',' or '}' expected") }
            }
        }
    }

    fun write(v: Any?): String = buildString { put(this, v, "") }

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
        for (c in s) when (c) {
            '"' -> b.append("\\\""); '\\' -> b.append("\\\\"); '\n' -> b.append("\\n"); '\t' -> b.append("\\t"); '\r' -> b.append("\\r")
            else -> if (c < ' ') b.append("\\u").append(c.code.toString(16).padStart(4, '0')) else b.append(c)
        }
        b.append('"')
    }
}
