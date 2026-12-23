package com.osatks.mizan

import com.osatks.mizan.platform.PrayerAlerts
import com.osatks.mizan.platform.init
import android.animation.ValueAnimator
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.osatks.mizan.quran.QuranData
import com.osatks.mizan.ui.quran.QuranScreen
import com.osatks.mizan.ui.quran.SURAH_ROUTE
import com.osatks.mizan.ui.quran.SurahScreen
import com.osatks.mizan.ui.quran.surahRoute
import com.osatks.mizan.ui.quran.CONTINUE_ROUTE
import com.osatks.mizan.ui.quran.continueRoute
import com.osatks.mizan.i18n.LocalLang
import com.osatks.mizan.core.AppSettings
import com.osatks.mizan.core.Demo
import com.osatks.mizan.i18n.Lang
import com.osatks.mizan.i18n.LocaleSync
import com.osatks.mizan.notify.PrayerAlarms
import com.osatks.mizan.ui.FloatingTabBar
import com.osatks.mizan.ui.LanguageHost
import com.osatks.mizan.ui.LocalBottomInset
import com.osatks.mizan.ui.LocalNavScope
import com.osatks.mizan.ui.LocalSharedScope
import com.osatks.mizan.ui.Motion
import com.osatks.mizan.ui.TABS
import com.osatks.mizan.ui.screens.AgeScreen
import com.osatks.mizan.ui.screens.EventsScreen
import com.osatks.mizan.ui.screens.FidyaScreen
import com.osatks.mizan.ui.screens.FitrScreen
import com.osatks.mizan.ui.screens.HijriScreen
import com.osatks.mizan.ui.screens.HomeScreen
import com.osatks.mizan.ui.screens.InheritanceScreen
import com.osatks.mizan.ui.screens.PrayerScreen
import com.osatks.mizan.ui.screens.QiblaScreen
import com.osatks.mizan.ui.screens.SearchScreen
import com.osatks.mizan.ui.screens.SettingsScreen
import com.osatks.mizan.ui.screens.TasbihScreen
import com.osatks.mizan.ui.screens.ZakatScreen
import com.osatks.mizan.ui.theme.MizanTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    /** جدولة الأذان وقنوات الإشعارات مع هذا الفتح: بعد أول إطار، أو عند المغادرة قبله */
    private var launchWork: LaunchWork? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppSettings.init(this)
        com.osatks.mizan.core.SharedStates.create()
        // الكود المشترك يطلب جدولة التنبيهات وتحديث قناتها عبر هذين
        PrayerAlerts.onReschedule = { PrayerAlarms.scheduleNext(it) }
        PrayerAlerts.onLanguageChanged = { PrayerAlarms.ensureChannel(it) }
        // اسم موقع GPS وصل من محدد المواقع: تُحدَّث أدوات الشاشة الرئيسية به
        com.osatks.mizan.core.PlaceNames.onNamed = { com.osatks.mizan.widget.Widgets.updateAll(applicationContext) }
        // إن أُغلق التطبيق أثناء القراءة في وضع التركيز يُعاد «عدم الإزعاج» كما كان
        com.osatks.mizan.ui.quran.QuietReading.restore()
        Motion.reduced = !ValueAnimator.areAnimatorsEnabled()
        // للقطات الشاشة والاختبار: --es lang en
        intent?.getStringExtra("lang")?.let { if (it == Lang.SYSTEM || Lang.of(it) != null) LocaleSync.choose(it) }
        LocaleSync.pull(this)
        enableEdgeToEdge()
        // فتح شاشة محددة عند التشغيل (للاختصارات ولقطات الشاشة): --es route prayer؛ و«تابع القراءة» آخر آية قُرئت
        val startRoute = intent?.getStringExtra("route")?.let { if (it == CONTINUE_ROUTE) continueRoute() else it }
        // القنوات والمنبّهات في الخلفية بعد أول إطار (LaunchWork). ومعها إن فُتح من اختصار أيقونة التطبيق: يُبلَّغ المشغّل
        // فيرتّب الاختصارات بحسب الاستعمال
        val opened = intent
        launchWork = LaunchWork.start(this) { AppShortcuts.reportUsed(applicationContext, opened) }
        // أداة أذكار الوقت تفتح قسم الأذكار المناسب للوقت
        intent?.getStringExtra("section")?.let { com.osatks.mizan.widget.WidgetLaunch.adhkarSection = it }
        Demo.enabled = intent?.getBooleanExtra("demo", false) == true
        // لقطات الشاشة: لون التطبيق يُختار من الأمر نفسه
        if (Demo.enabled) intent?.getStringExtra("accent")?.let { AppSettings.updateAccent(it) }
        // لقطات المتجر: موقع ثابت (المدينة المنورة) بدل بطاقة «حدّد موقعك»، والمصحف بصفحاته في كل اللغات
        if (Demo.enabled && !AppSettings.placeSet) AppSettings.updatePlace(com.osatks.mizan.core.Place.of(com.osatks.mizan.core.PrayTimes.CITIES[1]))
        if (Demo.enabled) { com.osatks.mizan.quran.QuranPrefs.ensure(); com.osatks.mizan.quran.QuranPrefs.updateMode("mushaf") }
        // لقطات الشاشة: لون صفحة المصحف من الأمر نفسه (--es tone depth)، وبدونه حسب مظهر التطبيق
        if (Demo.enabled) com.osatks.mizan.quran.QuranPrefs.updateTone(intent?.getStringExtra("tone").orEmpty())
        setContent {
            LanguageHost {
                // اختصارات أيقونة التطبيق بلغة الواجهة: تُنشر أول مرة، ومن جديد كلما تغيّرت اللغة (AppShortcuts.kt)
                val lang = LocalLang.current
                LaunchedEffect(lang) { withContext(Dispatchers.Default) { AppShortcuts.publish(applicationContext, lang) } }
                LaunchedEffect(Unit) { withFrameNanos { }; launchWork?.go() }
                MizanTheme { MizanApp(startRoute) }
            }
        }
    }

    // أذان سُمع أوله في المنبّه (أول تكبيرتين): يكمل الآن من حيث توقف (AdhanResume)
    override fun onResume() {
        super.onResume()
        com.osatks.mizan.core.AdhanResume.appVisible = true
        com.osatks.mizan.core.AdhanResume.handOff = { com.osatks.mizan.notify.AdhanService.handOff(this) }
        com.osatks.mizan.core.AdhanResume.onAppActive()
    }

    override fun onPause() {
        super.onPause()
        com.osatks.mizan.core.AdhanResume.appVisible = false
    }

    // تُحدَّث أدوات الشاشة الرئيسية بما تغير (الختمة، المدينة، اللغة) عند مغادرة التطبيق
    override fun onStop() {
        super.onStop()
        launchWork?.go()
        com.osatks.mizan.widget.Widgets.updateAll(this)
    }

    // اللغة تتغير دون إعادة إنشاء النشاط (configChanges) لتبقى حركة التبديل سلسة
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        LocaleSync.pull(this)
    }
}

