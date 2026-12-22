package com.osatks.mizan.ui.quran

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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitViewController
import com.osatks.mizan.i18n.LocalLang
import com.osatks.mizan.i18n.LocalStrings
import com.osatks.mizan.i18n.Strings
import com.osatks.mizan.i18n.pack.Json
import com.osatks.mizan.quran.AyahNote
import com.osatks.mizan.quran.AyahNotes
import com.osatks.mizan.quran.NoteColor
import com.osatks.mizan.quran.NoteSort
import com.osatks.mizan.quran.QuranData
import com.osatks.mizan.quran.QuranMeta
import com.osatks.mizan.quran.QuranPrefs
import com.osatks.mizan.quran.arabicDigits
import com.osatks.mizan.quran.noteExcerpt
import com.osatks.mizan.ui.LocalBottomInset
import com.osatks.mizan.ui.LocalLeadingInset
import com.osatks.mizan.ui.SplitMax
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
 * جسر «تدبّراتي» من النظام (iosApp/iosApp/NativeNotes.swift)، على مثال [NativeQuran]: القائمة بعد البحث والتصفية والترتيب
 * JSON مع الإشعار [STATE]، وSwift يخبر بنص البحث واللون والترتيب وبما يُفتح.
 */
object NativeReflections {
    const val STATE = "MizanReflectionsState"

    private var factory: ((NativeReflectionsSession) -> UIViewController)? = null

    fun attach(make: (NativeReflectionsSession) -> UIViewController) {
        factory = make
    }

    internal fun make(session: NativeReflectionsSession): UIViewController = factory!!.invoke(session)
}

class NativeReflectionsSession internal constructor() {
    var state: String = ""
        private set

    internal var onOpen: (String) -> Unit = {}
    internal var onBack: () -> Unit = {}
    internal var onQuery: (String) -> Unit = {}
    internal var onSort: (String) -> Unit = {}
    internal var onColor: (String) -> Unit = {}

    internal fun prime(json: String) {
        if (state.isEmpty()) state = json
    }

    internal fun publish(json: String) {
        if (json == state) return
        state = json
        NSNotificationCenter.defaultCenter.postNotificationName(NativeReflections.STATE, this)
    }

    fun open(route: String) = onOpen(route)
    fun back() = onBack()
    fun query(text: String) = onQuery(text)

    /** RECENT أو MUSHAF */
    fun sort(key: String) = onSort(key)

    /** اسم اللون من [NoteColor]، أو فارغ للكل */
    fun color(key: String) = onColor(key)
}

private fun hex(c: Color): String = "#" + (c.toArgb().toLong() and 0xFFFFFFFFL).toString(16).padStart(8, '0')

/** بطاقة تدبّر كما ترسمها ReflectionCard في Swift (هنا وفي نتائج البحث في تبويب القرآن) */
internal fun reflectionItem(s: Strings, n: AyahNote, quran: Array<String>?, dark: Boolean): Map<String, Any?> {
    val (surah, ayah) = QuranMeta.locate(n.index)
    return linkedMapOf(
        "key" to "n${n.index}", "ref" to s.ayahRef(n.index), "num" to arabicDigits(ayah), "date" to noteDate(s, n),
        "ayah" to quran?.let { QuranData.withoutBismillah(it, n.index) }, "text" to noteExcerpt(n.text),
        "color" to hex(noteColor(n.color, dark)), "route" to surahRoute(surah, ayah, "hit"), "edit" to noteRoute(n.index),
    )
}

/**
 * «تدبّراتي» بواجهة النظام (SwiftUI): بحث، وتصفية بالألوان المستعملة، وترتيب، وبطاقات — كما في ReflectionsScreen في أندرويد.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun NativeReflectionsView(open: (String) -> Unit, onBack: (() -> Unit)?, modifier: Modifier) {
    remember { AyahNotes.ensure(); QuranPrefs.ensure() }
    val session = remember { NativeReflectionsSession() }
    val openS by rememberUpdatedState(open)
    val backS by rememberUpdatedState(onBack)
    var q by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(NoteSort.RECENT.name) }
    var color by rememberSaveable { mutableStateOf("") }
    DisposableEffect(session) {
        session.onOpen = { openS(it) }
        session.onBack = { backS?.invoke() }
        session.onQuery = { q = it }
        session.onSort = { k -> if (NoteSort.entries.any { it.name == k }) sort = k }
        session.onColor = { color = it }
        onDispose { session.onOpen = {}; session.onBack = {}; session.onQuery = {}; session.onSort = {}; session.onColor = {} }
    }
    val s = LocalStrings.current
    val lang = LocalLang.current
    val dark = LocalDark.current
    StatusBarStyle(lightContent = dark)
    val text by produceState(QuranData.cached(QuranData.UTHMANI)) { value = runCatching { QuranData.uthmani() }.getOrNull() }
    val book = AyahNotes.book
    val filters = remember(book) { noteFilters(book) }
    // لون لم يبق عليه شيء لا يُصفّى به
    val shown = filters.firstOrNull { it.name == color }
    val items = remember(book, q, sort, shown, s, text, dark) {
        book.list(NoteSort.valueOf(sort), shown, q) { s.ayahRef(it) }.map { reflectionItem(s, it, text, dark) }
    }

    BoxWithConstraints(modifier) {
        val lead = LocalLeadingInset.current
        val wide = maxWidth - lead >= 840.dp
        val g = gutters(maxWidth, if (wide) SplitMax else TextColumnMax, lead)
        val cs = MaterialTheme.colorScheme
        val accent = LocalAccent.current
        val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + LocalBottomInset.current + 20.dp
        val json = Json.write(
            linkedMapOf<String, Any?>(
                "rtl" to lang.rtl, "dark" to dark, "wide" to wide, "canBack" to (onBack != null),
                "top" to top.value.toDouble(), "bottom" to bottom.value.toDouble(),
                "start" to g.start.value.toDouble(), "end" to g.end.value.toDouble(), "lead" to lead.value.toDouble(),
                "back" to s.back, "title" to s.myNotes, "subtitle" to s.myNotesSub,
                "hint" to s.noteSearchHint, "clear" to s.clear, "query" to q, "edit" to s.noteEdit,
                "count" to book.size, "items" to items,
                "empty" to if (book.size > 0) null else linkedMapOf(
                    "title" to s.noteEmpty, "hint" to s.noteEmptyHint,
                    "button" to (if (QuranPrefs.last >= 0) s.continueReading else s.quranTitle), "route" to continueRoute(),
                ),
                "none" to if (book.size > 0 && items.isEmpty()) s.noteNoMatch else null,
                "sorts" to listOf(NoteSort.RECENT.name to s.noteSortRecent, NoteSort.MUSHAF.name to s.noteSortMushaf)
                    .map { (k, l) -> linkedMapOf("key" to k, "label" to l, "on" to (k == sort)) },
                "colorsLabel" to s.noteColorLabel,
                "colors" to if (filters.isEmpty()) emptyList<Any>() else listOf(
                    linkedMapOf("key" to "", "label" to s.noteAllColors, "dot" to null, "on" to (shown == null)),
                ) + filters.map { c ->
                    linkedMapOf("key" to c.name, "label" to s.noteColors[c.ordinal], "dot" to hex(noteColor(c, dark)), "on" to (c == shown))
                },
                "onPrimary" to hex(cs.onPrimary), "surfaceVariant" to hex(cs.surfaceVariant),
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
            factory = { NativeReflections.make(session) },
            modifier = Modifier.fillMaxSize(),
            properties = UIKitInteropProperties(
                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                isNativeAccessibilityEnabled = true,
            ),
        )
    }
}
