package com.osatks.mizan.quran

import com.osatks.mizan.core.toEpochDay
import com.osatks.mizan.platform.Lock
import com.osatks.mizan.platform.locked
import kotlinx.datetime.LocalDate

/** آية قصيرة (تسع الأداة) تُختار بثبات لكل يوم */
fun ayahOfDay(text: Array<String>, day: LocalDate): Int {
    val short = ShortAyahs.of(text)
    return short[(day.toEpochDay() * 7919L).mod(short.size.toLong()).toInt()]
}

/** الآيات القصيرة (بين 40 و160 حرفاً بلا البسملة) مرة لكل نص: تطلبها الرئيسية والأدوات لأيام كثيرة من النص نفسه */
private object ShortAyahs {
    private val lock = Lock()
    private var text: Array<String>? = null
    private var short = IntArray(0)

    fun of(t: Array<String>): IntArray = lock.locked {
        if (text !== t) {
            val out = IntArray(t.size)
            var n = 0
            for (i in t.indices) {
                // نص أقصر من 40 لا يطول بحذف البسملة، فلا يُبحث عنها فيه
                val len = t[i].length
                if (len >= 40 && len - QuranData.bismillahEnd(t, i) in 40..160) out[n++] = i
            }
            short = out.copyOf(n)
            text = t
        }
        short
    }
}
