package com.osatks.mizan

import com.osatks.mizan.core.Backup
import com.osatks.mizan.i18n.Lang
import com.osatks.mizan.ui.screens.GuideProgress
import com.osatks.mizan.ui.screens.GuideTour
import com.osatks.mizan.ui.screens.guideDesc
import com.osatks.mizan.ui.screens.guideSection
import com.osatks.mizan.ui.screens.guideStepIcons
import com.osatks.mizan.ui.screens.guideSteps
import com.osatks.mizan.ui.screens.guideTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** دليل التطبيق: أقسامه وميزاته كما تقرؤها الواجهتان (GuideScreen.kt و NativeGuide.swift) ونصوصها بكل اللغات */
class GuideTourTest {
    init { TestPacks.load() }

    /** كل ميزة إما تفتح مساراً معروفاً، وإما لها ورقة خطوات بأيقوناتها */
    @Test
    fun everyFeatureOpensSomething() {
        for (ios in listOf(false, true)) {
            val all = GuideTour.features(ios)
            assertEquals("unique keys", all.size, all.map { it.key }.toSet().size)
            assertEquals(listOf(GuideTour.WORSHIP, GuideTour.QURAN, GuideTour.TOOLS, GuideTour.MORE), GuideTour.sections(ios).map { it.key })
            for (f in all) {
                val steps = Lang.EN.strings.guideSteps(f.key, ios)
                if (f.route != null) {
                    assertTrue("${f.key} → ${f.route}", isRoute(f.route!!))
                    assertTrue("${f.key} has a screen and steps", steps.isEmpty())
                } else {
                    assertTrue("${f.key} needs steps", steps.size in 2..3)
                    assertEquals("${f.key} step icons", steps.size, guideStepIcons(f.key, ios).size)
                }
            }
        }
    }

    /** بحث iPhone في iOS وحده، واختصارات الأيقونة في أندرويد وحده */
    @Test
    fun platformOnlyFeatures() {
        val android = GuideTour.features(false).map { it.key }
        val ios = GuideTour.features(true).map { it.key }
        assertTrue("shortcuts" in android && "shortcuts" !in ios)
        assertTrue("spotlight" in ios && "spotlight" !in android)
        assertEquals(setOf("prayerlog", "endAlerts", "mosques", "fasting", "goPage", "reflections", "kids", "backup", "spotlight"), GuideTour.newest(true).map { it.key }.toSet())
    }

    /** لكل ميزة عنوان ووصف بكل لغة، ونص iOS لا يذكر النظام الآخر */
    @Test
    fun textsInEveryLanguage() {
        val banned = Regex("(?i)android|google|play store|أندرويد")
        for (l in Lang.entries) {
            val s = l.strings
            for (ios in listOf(false, true)) {
                for (sec in GuideTour.sections(ios)) {
                    assertFalse(s.guideSection(sec.key).isBlank())
                    for (f in sec.features) {
                        val title = s.guideTitle(f.key, ios)
                        val desc = s.guideDesc(f.key, ios)
                        assertFalse("${l.code} ${f.key} title", title.isBlank() || title == f.key)
                        assertFalse("${l.code} ${f.key} desc", desc.isBlank())
                        s.guideSteps(f.key, ios).forEach { assertFalse("${l.code} ${f.key} step", it.isBlank()) }
                        if (ios) {
                            val all = listOf(title, desc) + s.guideSteps(f.key, true)
                            all.forEach { assertFalse("${l.code} iOS ${f.key}: $it", banned.containsMatchIn(it)) }
                        }
                    }
                }
            }
            val p = s.guideProgress(3, 19)
            assertTrue("${l.code} progress: $p", p.contains("3") && p.contains("19"))
        }
    }

    /** ما جُرِّب يُحفظ مفاتيح مفصولة بفواصل، ولا يدخل النسخة الاحتياطية */
    @Test
    fun progressIsLocal() {
        assertEquals(setOf("qibla", "kids"), GuideProgress.parse("qibla, kids,,"))
        assertEquals(emptySet<String>(), GuideProgress.parse(""))
        assertFalse(Backup.included(GuideProgress.KEY))
    }
}
