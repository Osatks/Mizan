package com.osatks.mizan.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.osatks.mizan.core.Place

/** تنبيهات الأذان: تُعاد جدولتها بعد أي تغيير في الموقع أو طريقة الحساب أو الإعداد */
expect object PrayerAlerts {
    fun reschedule()

    /** تغيّرت لغة الواجهة: تُحدَّث نصوص قناة الإشعارات أو الإشعارات المجدولة */
    fun languageChanged()

    /** أندرويد 12+: صفحة «المنبهات الدقيقة» في الإعدادات (لا توجد في iOS) */
    val hasExactAlarmSettings: Boolean
    fun openExactAlarmSettings()
}

/** نتيجة طلب الموقع */
sealed interface LocationResult {
    data class Found(val place: Place) : LocationResult
    data object Failed : LocationResult
    data object Denied : LocationResult
}

/** يطلب إذن الموقع ثم يحدده؛ يعيد دالة تبدأ الطلب */
@Composable
expect fun rememberLocationRequest(onResult: (LocationResult) -> Unit): () -> Unit

/** يفعّل التنبيهات أو يوقفها، ويطلب إذن الإشعارات عند التفعيل إن لزم؛ onResult بالحالة النهائية */
@Composable
expect fun rememberNotifyToggle(onResult: (Boolean) -> Unit): (Boolean) -> Unit

/** لغة الجهاز داخل الواجهة (تتحدث إن غيّرها المستخدم في أندرويد والتطبيق مفتوح) */
@Composable
expect fun systemLanguageTag(): String

/**
 * اتجاه الجهاز من الشمال الحقيقي بالدرجات (للقبلة). القيم حالةٌ تتغير في مكانها: الاتجاه يصل عشرات المرات في الثانية،
 * فلا يُعاد به إلا ما يقرؤه (رسم البوصلة، ورقم الاتجاه) لا الشاشة التي طلبتها
 */
@Stable
class Compass(available: Boolean) {
    var heading by mutableFloatStateOf(0f)
        internal set
    var available by mutableStateOf(available)
        internal set
    var accuracyLow by mutableStateOf(false)
        internal set
}

@Composable
expect fun rememberCompass(lat: Double, lng: Double): Compass
