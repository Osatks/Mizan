@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.osatks.mizan.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.osatks.mizan.core.ALERT_PRAYERS
import com.osatks.mizan.core.AlertMode
import com.osatks.mizan.core.AppSettings
import com.osatks.mizan.core.EndAlerts
import com.osatks.mizan.core.Fasting
import com.osatks.mizan.core.Muezzins
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import com.osatks.mizan.core.LocationHelper
import com.osatks.mizan.core.PrayTimes
import com.osatks.mizan.core.now
import com.osatks.mizan.core.plusDays
import com.osatks.mizan.i18n.Lang
import com.osatks.mizan.i18n.placeName
import com.osatks.mizan.i18n.prayer
import com.osatks.mizan.i18n.time
import kotlinx.cinterop.useContents
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusDenied
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLAuthorizationStatusRestricted
import platform.CoreLocation.kCLLocationAccuracyKilometer
import platform.CoreLocation.CLLocation
import platform.Foundation.NSDateComponents
import platform.Foundation.NSError
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationPresentationOptionBanner
import platform.UserNotifications.UNNotificationPresentationOptionList
import platform.UserNotifications.UNNotificationPresentationOptionSound
import platform.UserNotifications.UNNotificationPresentationOptions
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_queue_create

/**
 * تنبيهات الأذان في iOS: إشعارات محلية مجدولة مسبقاً لأيام قادمة (لا يوجد منبّه يعمل في الخلفية).
 * تُعاد جدولتها عند فتح التطبيق وعند تغيير الإعدادات، والحد الأقصى في iOS 64 إشعاراً.
 *
 * الأذان في الإشعار أول تكبيرتين ثم يتلاشى (adhan_<id>.caf)، ويكمل من هناك إن فُتح التطبيق بعده (AdhanResume)،
 * ويُسمع كاملاً إن كان التطبيق مفتوحاً.
 * «اهتزاز فقط»: لا يهتز إشعار iOS بلا صوت، فيُعطى صوتاً صامتاً (mizan_vibrate.caf) يصحبه اهتزاز النظام حسب إعدادات الهاتف.
 *
 * تذكير «قبل خروج الوقت» ([EndAlerts]) بصوت الإشعار الافتراضي، ويأخذ ما بقي من الحد بعد إشعارات الأذان كلها:
 * الأذان أولاً دائماً، ثم التذكيرات بترتيبها الزمني حتى يمتلئ الحد، فتقل أيام التذكير القادمة إن لزم ولا يسقط أذان.
 */
actual object PrayerAlerts {
    private const val DAYS = 7
    /** أقصى عدد للإشعارات المنتظرة في iOS (ما زاد يتجاهله النظام) */
    private const val LIMIT = 64
    const val VIBRATE_SOUND = "mizan_vibrate.caf"

    /** تذكيرات صيام التطوع: قليلة، بعد الأذان وقبل تذكيرات خروج الوقت */
    private const val FAST_MAX = 3

    actual fun reschedule() {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        // التطبيق مفتوح عند دخول الوقت: الأذان كاملاً أو نمط الاهتزاز المختار بدل صوت الإشعار
        if (center.delegate == null) center.delegate = alertPresenter
        // عشرات الطلبات إلى خدمة الإشعارات (تُطلب مع كل فتح): على طابور متسلسل لا على خيط الواجهة. تُقرأ الإعدادات عند
        // التنفيذ، فآخر طلب يجدول بآخر إعداد
        dispatch_async(queue) { schedule(center) }
    }

    private val queue = dispatch_queue_create("mizan.alerts", null)

    private fun schedule(center: UNUserNotificationCenter) {
        center.removeAllPendingNotificationRequests()
        val s = Lang.current.strings
        val p = AppSettings.place
        val today = LocalDate.now()
        // عدد إشعارات الأذان المضافة: ما بقي من الحد للتذكيرات
        var added = 0
        if (AppSettings.notify) for (offset in 0 until DAYS) {
            val day = today.plusDays(offset)
            val t = PrayTimes.compute(day, p.lat, p.lng, p.tz, AppSettings.method, AppSettings.hanafi, p.elev)
            for (key in ALERT_PRAYERS) {
                val mode = AppSettings.alertMode(key)
                if (mode == AlertMode.OFF) continue
                val h = t[key]
                if (h.isNaN()) continue
                val minutes = (h * 60).toInt()
                val comps = NSDateComponents().apply {
                    year = day.year.toLong(); month = day.monthNumber.toLong(); this.day = day.dayOfMonth.toLong()
                    hour = (minutes / 60).toLong(); minute = (minutes % 60).toLong()
                }
                val content = UNMutableNotificationContent().apply {
                    setTitle(s.prayerNowTitle(s.prayer(key)))
                    setBody(s.prayerNowText(s.placeName(p)))
                    setUserInfo(mapOf<Any?, Any?>("prayer" to key, "mode" to mode.key))
                    setSound(
                        when (mode) {
                            AlertMode.ADHAN -> UNNotificationSound.soundNamed(Muezzins.forPrayer(key).iosSound)
                            AlertMode.VIBRATE -> UNNotificationSound.soundNamed(VIBRATE_SOUND)
                            else -> null
                        }
                    )
                }
                val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(comps, false)
                center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier("adhan-$day-$key", content, trigger), null)
                added++
            }
        }
        // ثم تذكير الصيام (ثلاثة على الأكثر)، ثم «قبل خروج الوقت» فيما بقي من الحد
        val fast = scheduleFasting(center, minOf(FAST_MAX, LIMIT - added))
        scheduleEndAlerts(center, today, LIMIT - added - fast)
    }

    /**
     * تذكيرات «قبل خروج الوقت» لأيام الأذان نفسها، بترتيبها الزمني وبحد أقصى [budget] (ما تركه الأذان من الحد):
     * يطول مداها أو يقصر حسب عدد الصلوات المفعّلة، وتُكمَل عند كل فتح للتطبيق. مستقلة عن تنبيه الأذان.
     * لا تحمل مفتاح "prayer" فلا يشغّل [AlertPresenter] لها أذاناً حين يكون التطبيق مفتوحاً.
     */
    private fun scheduleEndAlerts(center: UNUserNotificationCenter, today: LocalDate, budget: Int) {
        val prayers = AppSettings.endAlerts
        if (prayers.isEmpty() || budget <= 0) return
        val s = Lang.current.strings
        val p = AppSettings.place
        val minutes = AppSettings.endAlertMinutes
        val alerts = EndAlerts.upcoming(today, DAYS, LocalDateTime.now(), prayers, minutes) { day ->
            PrayTimes.compute(day, p.lat, p.lng, p.tz, AppSettings.method, AppSettings.hanafi, p.elev)
        }
        for (a in alerts.take(budget)) {
            val at = a.at
            val comps = NSDateComponents().apply {
                year = at.year.toLong(); month = at.monthNumber.toLong(); this.day = at.dayOfMonth.toLong()
                hour = at.hour.toLong(); minute = at.minute.toLong()
            }
            val content = UNMutableNotificationContent().apply {
                setTitle(s.endAlertNotice(s.prayer(a.prayer), minutes))
                setBody(s.endAlertBody(s.time(a.endHours)))
                setUserInfo(mapOf<Any?, Any?>("endPrayer" to a.prayer))
                setSound(UNNotificationSound.defaultSound)
            }
            val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(comps, false)
            center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier("end-${a.day}-${a.prayer}", content, trigger), null)
        }
    }

    /** تذكير صيام التطوع (مطفأ افتراضياً): مساء اليوم السابق لأقرب [budget] يوماً، بوقت الموقع كإشعارات الأذان؛ يعيد عددها */
    private fun scheduleFasting(center: UNUserNotificationCenter, budget: Int): Int {
        if (budget <= 0) return 0
        Fasting.ensure()
        if (!Fasting.state.remind) return 0
        val s = Lang.current.strings
        var count = 0
        for ((at, day) in Fasting.reminders(budget)) {
            val comps = NSDateComponents().apply {
                year = at.year.toLong(); month = at.monthNumber.toLong(); this.day = at.dayOfMonth.toLong()
                hour = at.hour.toLong(); minute = at.minute.toLong()
            }
            val content = UNMutableNotificationContent().apply {
                setTitle(s.fastingRemindTitle(day.kinds.joinToString(" · ") { s.fastingKinds[it.key] ?: it.key }))
                setBody(s.fastingRemindBody)
                setSound(UNNotificationSound.defaultSound)
            }
            val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(comps, false)
            center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier("fast-${day.date}", content, trigger), null)
            count++
        }
        return count
    }

    actual fun languageChanged() = reschedule()

    actual val hasExactAlarmSettings: Boolean = false
    actual fun openExactAlarmSettings() {}
}

/** إشعار الأذان والتطبيق في الواجهة: يُعرض بلا صوته، ويُشغَّل الأذان كاملاً أو نمط الاهتزاز المختار */
// صنف لا object: Kotlin/Native لا يقبل object يرث صنفاً من Objective-C عند الربط. نسخة واحدة تبقى حية
// (مفوَّض مركز الإشعارات مرجع ضعيف)
private val alertPresenter = AlertPresenter()

private class AlertPresenter : NSObject(), UNUserNotificationCenterDelegateProtocol {
    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        willPresentNotification: UNNotification,
        withCompletionHandler: (UNNotificationPresentationOptions) -> Unit
    ) {
        val info = willPresentNotification.request.content.userInfo
        val prayer = info["prayer"] as? String
        val show = UNNotificationPresentationOptionBanner or UNNotificationPresentationOptionList
        if (prayer == null) return withCompletionHandler(show or UNNotificationPresentationOptionSound)
        when (AlertMode.of(info["mode"] as? String)) {
            AlertMode.ADHAN -> {
                // التطبيق مفتوح: الأذان كاملاً، ولا يُكمَل مرة أخرى عند العودة إليه
                com.osatks.mizan.core.AdhanResume.done(prayer)
                AdhanAudio.alertPrayer = prayer
                AdhanAudio.play(Muezzins.forPrayer(prayer), preview = false) {}
            }
            AlertMode.VIBRATE -> AdhanAudio.vibrate(AppSettings.vibePattern)
            else -> {}
        }
        withCompletionHandler(show)
    }
}

@Composable
actual fun rememberNotifyToggle(onResult: (Boolean) -> Unit): (Boolean) -> Unit = remember {
    { on ->
        if (!on) onResult(false)
        else UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound
        ) { granted, _ -> runOnMain { onResult(granted) } }
    }
}

/** يحدد الموقع مرة واحدة عبر CoreLocation */
private class LocationRequest(val onResult: (LocationResult) -> Unit) : NSObject(), CLLocationManagerDelegateProtocol {
    val manager = CLLocationManager().apply { desiredAccuracy = kCLLocationAccuracyKilometer }
    private var done = false

    fun start() {
        manager.delegate = this
        when (manager.authorizationStatus) {
            kCLAuthorizationStatusNotDetermined -> manager.requestWhenInUseAuthorization()
            kCLAuthorizationStatusDenied, kCLAuthorizationStatusRestricted -> finish(LocationResult.Denied)
            else -> manager.requestLocation()
        }
    }

    private fun finish(r: LocationResult) {
        if (done) return
        done = true
        manager.delegate = null
        onResult(r)
    }

    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
        when (manager.authorizationStatus) {
            kCLAuthorizationStatusAuthorizedWhenInUse, kCLAuthorizationStatusAuthorizedAlways -> manager.requestLocation()
            kCLAuthorizationStatusDenied, kCLAuthorizationStatusRestricted -> finish(LocationResult.Denied)
            else -> {}
        }
    }

    override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
        val loc = didUpdateLocations.lastOrNull() as? CLLocation ?: return finish(LocationResult.Failed)
        loc.coordinate.useContents { finish(LocationResult.Found(LocationHelper.placeFrom(latitude, longitude))) }
    }

    override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) = finish(LocationResult.Failed)
}

/** الطلب الجاري (يبقى مرجعه حتى تصل النتيجة) */
private var current: LocationRequest? = null

@Composable
actual fun rememberLocationRequest(onResult: (LocationResult) -> Unit): () -> Unit = remember {
    {
        current = LocationRequest { r -> current = null; onResult(r) }.also { it.start() }
    }
}

@Composable
actual fun systemLanguageTag(): String = Platform.systemLanguage()

/**
 * البوصلة: اتجاه الجهاز من CoreLocation. الاتجاه وحده لا يحتاج إذن الموقع، فلا يُطلب الإذن بفتح شاشة القبلة
 * (يُطلب فقط بزر «استعمل موقعي»). إن كان الإذن ممنوحاً من قبل تُشغَّل تحديثات موقع تقريبية أيضاً،
 * فيعطي النظام الشمال الحقيقي؛ وإلا فالشمال المغناطيسي.
 */
private class HeadingWatcher(val onHeading: (Float, Boolean) -> Unit) : NSObject(), CLLocationManagerDelegateProtocol {
    val manager = CLLocationManager().apply { desiredAccuracy = kCLLocationAccuracyKilometer }
    private var locating = false
    fun start() {
        manager.delegate = this
        manager.headingFilter = 1.0
        when (manager.authorizationStatus) {
            kCLAuthorizationStatusAuthorizedWhenInUse, kCLAuthorizationStatusAuthorizedAlways -> { locating = true; manager.startUpdatingLocation() }
            else -> {}
        }
        manager.startUpdatingHeading()
    }
    fun stop() {
        manager.stopUpdatingHeading()
        if (locating) manager.stopUpdatingLocation()
        manager.delegate = null
    }
    override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {}
    override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {}
    // دقة البوصلة منخفضة: يعرض iOS شاشة معايرته (حرّك الهاتف على شكل 8)
    override fun locationManagerShouldDisplayHeadingCalibration(manager: CLLocationManager): Boolean = true

    override fun locationManager(manager: CLLocationManager, didUpdateHeading: platform.CoreLocation.CLHeading) {
        val h = if (didUpdateHeading.trueHeading >= 0) didUpdateHeading.trueHeading else didUpdateHeading.magneticHeading
        onHeading(h.toFloat(), didUpdateHeading.headingAccuracy < 0 || didUpdateHeading.headingAccuracy > 25)
    }
}

@Composable
actual fun rememberCompass(lat: Double, lng: Double): Compass {
    val available = remember { CLLocationManager.headingAvailable() }
    val compass = remember { Compass(available) }
    androidx.compose.runtime.DisposableEffect(available) {
        val w = if (available) HeadingWatcher { h, l -> compass.heading = h; compass.accuracyLow = l }.also { it.start() } else null
        onDispose { w?.stop() }
    }
    return compass
}
