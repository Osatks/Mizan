package com.osatks.mizan.ui.screens

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitViewController
import com.osatks.mizan.core.AppSettings
import com.osatks.mizan.core.Place
import com.osatks.mizan.i18n.LocalLang
import com.osatks.mizan.i18n.LocalStrings
import com.osatks.mizan.i18n.pack.Json
import com.osatks.mizan.platform.LocationResult
import com.osatks.mizan.platform.Platform
import com.osatks.mizan.platform.PrayerAlerts
import com.osatks.mizan.platform.rememberLocationRequest
import com.osatks.mizan.ui.LocalBottomInset
import com.osatks.mizan.ui.LocalLeadingInset
import com.osatks.mizan.ui.StatusBarStyle
import com.osatks.mizan.ui.TextColumnMax
import com.osatks.mizan.ui.gutters
import com.osatks.mizan.ui.theme.BrandGreen
import com.osatks.mizan.ui.theme.BrandGreenDeep
import com.osatks.mizan.ui.theme.Gold
import com.osatks.mizan.ui.theme.GoldDeep
import com.osatks.mizan.ui.theme.LocalAccent
import com.osatks.mizan.ui.theme.LocalDark
import com.osatks.mizan.ui.theme.recolor
import platform.Foundation.NSNotificationCenter
import platform.UIKit.UIViewController

/**
 * جسر دليل التطبيق من النظام (iosApp/iosApp/NativeGuide.swift)، على مثال [NativeLicenses]: Kotlin يرسل الأقسام والميزات
 * وما جُرِّب منها وحال الموقع JSON مع الإشعار [STATE]، وSwift يخبره باللمس ([NativeGuideSession.act]).
 */
object NativeGuide {
    const val STATE = "MizanGuideState"

    private var factory: ((NativeGuideSession) -> UIViewController)? = null

    fun attach(make: (NativeGuideSession) -> UIViewController) {
        factory = make
    }

    internal val available: Boolean get() = factory != null

    internal fun make(session: NativeGuideSession): UIViewController = factory!!.invoke(session)
}

class NativeGuideSession internal constructor() {
    var state: String = ""
        private set

    internal var onAction: (String, String) -> Unit = { _, _ -> }

    internal fun prime(json: String) {
        if (state.isEmpty()) state = json
    }

    internal fun publish(json: String) {
        if (json == state) return
        state = json
        NSNotificationCenter.defaultCenter.postNotificationName(NativeGuide.STATE, this)
    }

    /**
     * لمسة من Swift: try (والقيمة مفتاح الميزة: تُعلَّم مجرَّبة وتُفتح شاشتها إن كان لها شاشة؛ وورقة الخطوات في Swift)،
     * locate («استعمل موقعي»)، city (قائمة المدن)، back
     */
    fun act(key: String, value: String) = onAction(key, value)
}

private fun hex(c: Color): String = "#" + (c.toArgb().toLong() and 0xFFFFFFFFL).toString(16).padStart(8, '0')

/**
 * دليل التطبيق في iOS (المسار guide من الإعدادات): البيانات والتقدم وطلب الموقع هنا كما في [GuideScreen] بأندرويد،
 * والرسم في Swift. الموقع بالطلب نفسه الذي في الترحيب (IosWelcome): الإذن ونتيجته، ونافذة الرفض وقائمة المدن فوق الصفحة.
 */
@Composable
internal fun IosGuide(open: (String) -> Unit, back: () -> Unit) {
    val s = LocalStrings.current
    var locating by remember { mutableStateOf(false) }
    var pickCity by remember { mutableStateOf(false) }
    var denied by remember { mutableStateOf(false) }
    val locate = rememberLocationRequest { r ->
        locating = false
        when (r) {
            is LocationResult.Found -> { AppSettings.updatePlace(r.place); PrayerAlerts.reschedule(); Platform.toast(s.locationFound) }
            LocationResult.Failed -> Platform.toast(s.locationFailed)
            LocationResult.Denied -> denied = true
        }
    }
    fun act(k: String, x: String) {
        when (k) {
            "try" -> {
                val f = GuideTour.features(true).firstOrNull { it.key == x } ?: return
                GuideProgress.mark(f.key)
                when (val r = f.route) {
                    null -> {}
                    GuideTour.HOST -> back()
                    else -> open(r)
                }
            }
            "locate" -> { if (!locating) { locating = true; locate() } }
            "city" -> { pickCity = true }
            "back" -> back()
            else -> {}
        }
    }
    NativeGuideView(locating = locating, onAction = { k, x -> act(k, x) }, modifier = Modifier.fillMaxSize())
    if (denied) LocationDeniedDialog(onPickCity = { denied = false; pickCity = true }, onDismiss = { denied = false })
    if (pickCity) CityPickerSheet(AppSettings.place.key.takeIf { AppSettings.placeSet && !AppSettings.place.gps }, onDismiss = { pickCity = false }) { c ->
        AppSettings.updatePlace(Place.of(c))
        PrayerAlerts.reschedule()
    }
}

/**
 * دليل التطبيق بواجهة النظام (SwiftUI في iOS: iosApp/iosApp/NativeGuide.swift) بطراز الرئيسية: ترويستها، وشريط ما جُرِّب،
 * وبطاقة الموقع ما دام غير محدد، وبطاقة الجديد، ثم بطاقات الميزات بأقسامها — كما في [GuideScreen].
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeGuideView(locating: Boolean, onAction: (String, String) -> Unit, modifier: Modifier) {
    val session = remember { NativeGuideSession() }
    val actS by rememberUpdatedState(onAction)
    DisposableEffect(session) {
        session.onAction = { k, x -> actS(k, x) }
        onDispose { session.onAction = { _, _ -> } }
    }
    val s = LocalStrings.current
    val lang = LocalLang.current
    val dark = LocalDark.current
    StatusBarStyle(lightContent = dark)
    val tried = GuideProgress.tried
    val features = remember { GuideTour.features(true) }
    BoxWithConstraints(modifier) {
        val lead = LocalLeadingInset.current
        val g = gutters(maxWidth, TextColumnMax, lead)
        val cs = MaterialTheme.colorScheme
        val accent = LocalAccent.current
        val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + LocalBottomInset.current + 20.dp
        val done = features.count { it.key in tried }
        // ميزة للواجهة: steps خطوات ورقتها (أيقونة ونص) لما لا شاشة له، وفارغة لما له شاشة
        fun feature(f: GuideTour.Feature): Map<String, Any?> {
            val icons = guideStepIcons(f.key, true)
            return linkedMapOf(
                "key" to f.key, "title" to s.guideTitle(f.key, true), "desc" to s.guideDesc(f.key, true),
                "tried" to (f.key in tried), "new" to f.new, "screen" to (f.route != null),
                "steps" to s.guideSteps(f.key, true).mapIndexed { i, t -> linkedMapOf("icon" to icons.getOrElse(i) { "" }, "text" to t) },
            )
        }
        val json = Json.write(
            linkedMapOf<String, Any?>(
                "rtl" to lang.rtl, "dark" to dark,
                "top" to top.value.toDouble(), "bottom" to bottom.value.toDouble(),
                "start" to g.start.value.toDouble(), "end" to g.end.value.toDouble(), "lead" to lead.value.toDouble(),
                "back" to s.back, "title" to s.appGuide, "subtitle" to s.appGuideSub,
                "progress" to s.guideProgress(done, features.size), "done" to done, "total" to features.size,
                "tryLabel" to s.guideTry, "triedLabel" to s.guideTried, "newLabel" to s.guideNew, "gotIt" to s.guideGotIt,
                // بطاقة الموقع ما دام غير محدد (الأزرار كما في خطوة الموقع من الترحيب)
                "showLocation" to !AppSettings.placeSet, "locating" to locating,
                "locTitle" to s.locationNeeded, "locBody" to s.obLocationBody,
                "useMyLocation" to s.useMyLocation, "locatingText" to s.locating, "pickCity" to s.pickCity,
                // الجديد في ميزان: يختفي متى جُرِّب كله
                "whatsNew" to s.guideWhatsNew,
                "news" to GuideTour.newest(true).takeIf { n -> n.any { it.key !in tried } }.orEmpty().map { feature(it) },
                "sections" to GuideTour.sections(true).map { sec ->
                    linkedMapOf("key" to sec.key, "title" to s.guideSection(sec.key), "features" to sec.features.map { feature(it) })
                },
                "c" to linkedMapOf(
                    "primary" to hex(cs.primary), "primaryContainer" to hex(cs.primaryContainer),
                    "onPrimaryContainer" to hex(cs.onPrimaryContainer), "background" to hex(cs.background),
                    "surface" to hex(cs.surface), "onSurface" to hex(cs.onSurface), "onSurfaceVariant" to hex(cs.onSurfaceVariant),
                    "outlineVariant" to hex(cs.outlineVariant), "gold" to hex(Gold), "goldDeep" to hex(GoldDeep),
                    "hero1" to hex(BrandGreen.recolor(accent)), "hero2" to hex(BrandGreenDeep.recolor(accent)),
                ),
            )
        )
        session.prime(json)
        SideEffect { session.publish(json) }
        UIKitViewController(
            factory = { NativeGuide.make(session) },
            modifier = Modifier.fillMaxSize(),
            properties = UIKitInteropProperties(
                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                isNativeAccessibilityEnabled = true,
            ),
        )
    }
}
