package com.osatks.mizan.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.osatks.mizan.core.AppSettings
import com.osatks.mizan.i18n.Strings

/**
 * دليل التطبيق (من الإعدادات): جولة في الميزات بأقسامها، لكل ميزة بطاقة بزر «جرّبها» يفتح شاشتها مباشرة،
 * أو ورقة صغيرة بخطوات مصورة لما لا شاشة له (الأدوات على الشاشة الرئيسية، وبحث iPhone، واختصارات الأيقونة، ومشاركة القصة).
 * يرسمه GuideScreen في أندرويد و NativeGuide.swift في iOS (عبر IosGuide)؛ والبيانات والنصوص هنا مشتركة بينهما.
 */
internal object GuideTour {
    const val WORSHIP = "worship"
    const val QURAN = "quran"
    const val TOOLS = "tools"
    const val MORE = "more"

    /**
     * ميزة في الدليل: [key] مفتاحها (والأيقونة والنصوص به)، و[route] مسار شاشتها في ROUTES، أو null فتُعرض خطواتها في ورقة،
     * و[new] شارة «جديد» عليها وفي بطاقة الجديد أعلى الدليل.
     */
    class Feature(val key: String, val route: String?, val new: Boolean = false)

    class Section(val key: String, val features: List<Feature>)

    /**
     * تبويب الإعدادات الذي يُفتح منه الدليل: «جرّبها» لميزة فيه (النسخ الاحتياطي) يرجع إليه بدل فتحه، فالانتقال إلى
     * التبويب نفسه كان يعيد الدليل (أندرويد يستعيد مكدّس التبويب) أو يغلقه دون أن يظهر شيء جديد
     */
    const val HOST = "settings"

    /** الأقسام بترتيبها لكل نظام: بحث iPhone في iOS وحده، واختصارات الأيقونة في أندرويد وحده */
    fun sections(ios: Boolean): List<Section> = listOf(
        Section(
            WORSHIP, listOf(
                Feature("prayer", "prayer"),
                Feature("prayerlog", "prayerlog", new = true),
                // تنبيه «قبل خروج الوقت» في صفحة الأذان والتنبيهات
                Feature("endAlerts", "adhan", new = true),
                Feature("qibla", "qibla"),
                Feature("mosques", "mosques", new = true),
                Feature("fasting", "fasting", new = true),
            )
        ),
        Section(
            QURAN, listOf(
                // المصحف وتبويب الصفحات والختمة في تبويب القرآن، ووضع الحفظ من القارئ فيه
                Feature("mushaf", "quran"),
                Feature("goPage", "quran", new = true),
                Feature("tafsirs", "tafsirs"),
                Feature("khatma", "quran"),
                Feature("memorize", "quran"),
                // «تدبّراتي»: القائمة الفارغة تشرح كيف يُكتب أول تدبّر
                Feature("reflections", "reflections", new = true),
            )
        ),
        Section(
            TOOLS, listOf(
                Feature("adhkar", "adhkar"),
                Feature("tasbih", "tasbih"),
                Feature("hadith", "hadith"),
                // الحاسبات كلها في تبويب الأدوات
                Feature("calculators", "tools"),
                Feature("kids", "kids", new = true),
            )
        ),
        Section(
            MORE, buildList {
                add(Feature("widgets", null))
                if (ios) add(Feature("spotlight", null, new = true)) else add(Feature("shortcuts", null))
                // النسخ الاحتياطي والمزامنة في الإعدادات
                add(Feature("backup", "settings", new = true))
                add(Feature("share", null))
            }
        ),
    )

    /** كل ميزات الدليل بترتيبها */
    fun features(ios: Boolean): List<Feature> = sections(ios).flatMap { it.features }

    /** الميزات الأحدث (بطاقة «الجديد في ميزان») */
    fun newest(ios: Boolean): List<Feature> = features(ios).filter { it.new }
}

/**
 * ما جُرِّب من الدليل (فُتح من «جرّبها»): مفاتيح الميزات مفصولة بفواصل في الإعداد [KEY]. حالة Compose، فتظهر علامة الصح
 * وشريط التقدم حال العودة إلى الدليل. البادئة guide_ لا تدخل النسخة الاحتياطية (تقدّم في جولة على هذا الجهاز).
 */
internal object GuideProgress {
    const val KEY = "guide_tried"

    var tried: Set<String> by mutableStateOf(load())
        private set

    // قبل تهيئة الإعدادات (اختبارات JVM) لا شيء مجرَّب
    private fun load(): Set<String> = if (AppSettings.ready) parse(AppSettings.getString(KEY)) else emptySet()

    internal fun parse(v: String): Set<String> = v.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun mark(key: String) {
        if (key in tried) return
        tried = tried + key
        if (AppSettings.ready) AppSettings.putString(KEY, tried.sorted().joinToString(","))
    }

    /** عدد ما جُرِّب من ميزات هذا النظام */
    fun count(ios: Boolean): Int = GuideTour.features(ios).count { it.key in tried }
}

/** اسم قسم الدليل بلغة الواجهة */
internal fun Strings.guideSection(key: String): String = when (key) {
    GuideTour.WORSHIP -> guideSecWorship
    GuideTour.QURAN -> guideSecQuran
    GuideTour.TOOLS -> guideSecTools
    else -> guideSecMore
}

/** عنوان الميزة بلغة الواجهة: ما له اسم في الأدوات يُؤخذ منها كما يظهر في التطبيق */
internal fun Strings.guideTitle(key: String, ios: Boolean): String = when (key) {
    "prayer", "prayerlog", "qibla", "mosques", "fasting", "adhkar", "tasbih", "kids" -> tools.getValue(key).name
    "endAlerts" -> endAlertTitle
    "mushaf" -> guideMushafTitle
    "goPage" -> goToPage
    "tafsirs" -> tafsirLibrary
    "khatma" -> guideKhatmaTitle
    "memorize" -> guideMemorizeTitle
    "reflections" -> myNotes
    "hadith" -> guideHadithTitle
    "calculators" -> guideCalcTitle
    "widgets" -> if (ios) guideWidgetsIosTitle else guideWidgetsTitle
    "spotlight" -> guideSpotlightTitle
    "shortcuts" -> guideShortcutsTitle
    "backup" -> backupTitle
    "share" -> guideShareTitle
    else -> key
}

/** سطر الوصف تحت العنوان. النسخ الاحتياطي: iCloud في iOS، وحساب Google في أندرويد وحده */
internal fun Strings.guideDesc(key: String, ios: Boolean): String = when (key) {
    "prayer", "prayerlog", "qibla", "mosques", "fasting", "adhkar", "tasbih", "kids" -> tools.getValue(key).desc
    "endAlerts" -> guideEndDesc
    "mushaf" -> guideMushafDesc
    "goPage" -> guidePageDesc
    "tafsirs" -> guideTafsirDesc
    "khatma" -> guideKhatmaDesc
    "memorize" -> guideMemorizeDesc
    "reflections" -> guideNotesDesc
    "hadith" -> guideHadithDesc
    "calculators" -> guideCalcDesc
    "widgets" -> if (ios) guideWidgetsIosDesc else guideWidgetsDesc
    "spotlight" -> guideSpotlightDesc
    "shortcuts" -> guideShortcutsDesc
    "backup" -> if (ios) guideBackupIosDesc else guideBackupDesc
    "share" -> guideShareDesc
    else -> ""
}

/** خطوات ورقة «كيف؟» لما لا شاشة له؛ فارغة لما له شاشة */
internal fun Strings.guideSteps(key: String, ios: Boolean): List<String> = when (key) {
    "widgets" -> if (ios) guideWidgetIosSteps else guideWidgetSteps
    "spotlight" -> guideSpotlightSteps
    "shortcuts" -> guideShortcutSteps
    "share" -> guideShareSteps
    else -> emptyList()
}

/**
 * مفاتيح أيقونات خطوات الورقة بترتيبها (رموز بسيطة لا صور): touch ضغطة مطولة، grid قائمة الأدوات، add إضافة، lock شاشة القفل،
 * search بحث، type كتابة، open فتح في التطبيق، list الاختصارات، drag سحب، book سورة، share مشاركة، palette اللون والمعنى
 */
internal fun guideStepIcons(key: String, ios: Boolean): List<String> = when (key) {
    "widgets" -> if (ios) listOf("touch", "add", "lock") else listOf("touch", "grid", "drag")
    "spotlight" -> listOf("search", "type", "open")
    "shortcuts" -> listOf("touch", "list", "drag")
    "share" -> listOf("book", "share", "palette")
    else -> emptyList()
}
