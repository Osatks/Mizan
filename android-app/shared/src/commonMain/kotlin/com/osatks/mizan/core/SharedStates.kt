package com.osatks.mizan.core

import com.osatks.mizan.content.ContentStore
import com.osatks.mizan.i18n.pack.LanguagePacks
import com.osatks.mizan.quran.AyahNotes
import com.osatks.mizan.quran.Madinah
import com.osatks.mizan.quran.QuranPrefs
import com.osatks.mizan.quran.QuranProgress
import com.osatks.mizan.quran.TafsirLibrary

/**
 * حالات Compose المشتركة بين الواجهة والعمل في الخلفية (الصيام وسجل الصلاة والختمة…) تُنشأ مع كائناتها عند أول استعمال.
 * إن كان أول استعمال من خيط في الخلفية (جدولة التنبيهات عند التشغيل) والشاشة تُرسم في اللحظة نفسها، لم ترها لقطة الرسم
 * فأُغلق التطبيق: «Reading a state that was created after the snapshot was taken» (شاشة الصيام، لقطات الموقع 23 ديسمبر 2026).
 * لذلك تُنشأ كلها هنا على الخيط الرئيسي قبل أول رسم. الإنشاء وحده بلا قراءة من التخزين، فلا يؤخّر فتح التطبيق.
 */
object SharedStates {
    fun create(): Int = listOf<Any?>(
        Fasting.state, PrayerLog.state, Tasbih.state, Kids.stars, AyahNotes.book, QuranProgress.readCount, QuranPrefs.last,
        TafsirLibrary.version, ContentStore.version, Madinah.fontsVersion, LanguagePacks.checking, AdhanSounds.progress,
    ).size
}
