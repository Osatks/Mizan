package com.osatks.mizan.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import com.osatks.mizan.i18n.Strings

/** [symbol]: رمز SF Symbols للتبويب في شريط النظام (iOS 26)، ويُعرض بنسخته الممتلئة ([symbol].fill) كما في تطبيقات Apple */
data class TabItem(val route: String, val label: (Strings) -> String, val on: ImageVector, val off: ImageVector, val symbol: String)

val TABS = listOf(
    TabItem("home", { it.tabHome }, Icons.Filled.Home, Icons.Outlined.Home, "house"),
    TabItem("prayer", { it.tabPrayer }, Icons.Filled.Schedule, Icons.Outlined.Schedule, "clock"),
    TabItem("quran", { it.tabQuran }, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "book"),
    // الأدوات (الحاسبات والتواريخ والمسبحة…) في تبويب خاص؛ والمسبحة بلمسة من الرئيسية
    TabItem("tools", { it.toolsTitle }, Icons.Filled.GridView, Icons.Outlined.GridView, "square.grid.2x2"),
    TabItem("settings", { it.tabSettings }, Icons.Filled.Settings, Icons.Outlined.Settings, "gearshape"),
)

/** اسم في سطر واحد يصغر خطه حتى يتسع (إلى [minSize])، ثم يُختصر بنقاط إن بقي أطول */
@Composable
internal fun FitLabel(text: String, color: () -> Color, style: TextStyle, minSize: TextUnit, modifier: Modifier = Modifier) {
    BasicText(
        text, modifier, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis,
        color = { color() },
        autoSize = remember(minSize, style.fontSize) { FitSize(minSize, style.fontSize) },
    )
}

/**
 * حالة شريط النظام في iOS (IosNav.kt في iosMain، ويقرؤها LiquidTabBarState.swift) نصاً JSON:
 * التبويبات بأسمائها ورموزها، والمختار (null في صفحة ليست تبويباً فيبقى اختيار الشريط كما هو)، والظهور،
 * واتجاه الكتابة، والوضع الداكن، ولون التطبيق (#RRGGBB).
 */
internal fun tabBarStateJson(s: Strings, current: String?, visible: Boolean, rtl: Boolean, dark: Boolean, accent: Color): String =
    com.osatks.mizan.i18n.pack.Json.write(
        mapOf(
            "tabs" to TABS.map { mapOf("route" to it.route, "title" to it.label(s), "symbol" to it.symbol) },
            "selected" to current?.takeIf { r -> TABS.any { it.route == r } },
            "visible" to visible,
            "rtl" to rtl,
            "dark" to dark,
            "accent" to "#" + (accent.toArgb() and 0xFFFFFF).toString(16).padStart(6, '0').uppercase(),
        )
    )

// ---------- قائمة التنقل الجانبية ----------

/**
 * المقاس الكامل إن اتسع له المكان (وهو الغالب: قياس واحد)، وإلا أكبر مقاس يتسع بنصف نقطة. والمقاس التلقائي في Compose
 * (StepBased) يبحث في كل المقاسات دائماً: ستة قياسات أو أكثر لكل نص، فتتعثر الرئيسية حين تعود ترويستها وشبكتها إلى الشاشة.
 */
private data class FitSize(private val min: TextUnit, private val max: TextUnit) : TextAutoSize {
    override fun androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope.getFontSize(
        constraints: androidx.compose.ui.unit.Constraints, text: androidx.compose.ui.text.AnnotatedString,
    ): TextUnit {
        fun fits(size: TextUnit) = performLayout(constraints, text, size).let { it.lineCount == 0 || !it.isLineEllipsized(it.lineCount - 1) }
        if (fits(max)) return max
        // بين أصغر مقاس (يُقبل ولو لم يتسع) وأكبر مقاس لم يتسع
        var lo = 0; var hi = ((max.value - min.value) * 2).toInt()
        while (hi - lo > 1) { val mid = (lo + hi) / 2; if (fits((min.value + mid / 2f).sp)) lo = mid else hi = mid }
        return (min.value + lo / 2f).sp
    }
}
