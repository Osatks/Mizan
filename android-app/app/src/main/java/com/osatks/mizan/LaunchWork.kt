package com.osatks.mizan

import android.content.Context
import android.os.Process
import com.osatks.mizan.notify.PrayerAlarms
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

/**
 * ما يلزم مع كل فتح للتطبيق ولا ينتظره أول إطار: قنوات الإشعارات، وجدولة الأذان وتذكيراته (عشرات النداءات إلى خدمات
 * النظام كانت تجري على خيط الواجهة قبل أن تُرسم الرئيسية). خيط مستقل عن النشاط يبدأ عند أول إطار، أو حين يغادر المستخدم
 * قبله، أو بعد [WAIT_MS] على الأكثر؛ فتُجدَّد المنبّهات مع كل فتح ولو أُغلق فوراً. والمستقبلات (الإقلاع، وتغيّر الوقت،
 * ووقوع المنبّه نفسه) تجدول بنفسها ولا تعتمد على هذا.
 */
class LaunchWork private constructor(private val gate: CountDownLatch) {
    /** ظهر أول إطار، أو غادر المستخدم: يبدأ العمل الآن (النداء الثاني لا أثر له) */
    fun go() = gate.countDown()

    companion object {
        private const val WAIT_MS = 2_000L

        fun start(ctx: Context, extra: () -> Unit = {}): LaunchWork {
            val app = ctx.applicationContext
            val gate = CountDownLatch(1)
            thread(name = "launch") {
                runCatching { gate.await(WAIT_MS, TimeUnit.MILLISECONDS) }
                // أولوية أقل من الواجهة وأعلى من الخلفية: تُنجز سريعاً ولا تزاحم أول حركة
                runCatching { Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT + Process.THREAD_PRIORITY_LESS_FAVORABLE) }
                // كل منها وحده: تعذّر أحدها (خدمة من الجهة المصنّعة) لا يُسقط الباقي ولا التطبيق
                runCatching { PrayerAlarms.scheduleNext(app) }
                runCatching { PrayerAlarms.ensureChannel(app) }
                runCatching(extra)
            }
            return LaunchWork(gate)
        }
    }
}
