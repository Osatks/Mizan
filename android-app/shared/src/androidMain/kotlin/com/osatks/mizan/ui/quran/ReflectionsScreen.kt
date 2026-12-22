package com.osatks.mizan.ui.quran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osatks.mizan.i18n.LocalStrings
import com.osatks.mizan.quran.AyahNote
import com.osatks.mizan.quran.AyahNotes
import com.osatks.mizan.quran.NoteColor
import com.osatks.mizan.quran.NoteSort
import com.osatks.mizan.quran.QuranData
import com.osatks.mizan.quran.QuranMeta
import com.osatks.mizan.quran.QuranPrefs
import com.osatks.mizan.quran.noteExcerpt
import com.osatks.mizan.ui.Note
import com.osatks.mizan.ui.Segmented
import com.osatks.mizan.ui.ToolPage
import com.osatks.mizan.ui.pressScale
import com.osatks.mizan.ui.sharedCard
import com.osatks.mizan.ui.starBackdrop
import com.osatks.mizan.ui.theme.Gold
import com.osatks.mizan.ui.theme.LocalDark

/**
 * «تدبّراتي»: كل ما كتبه القارئ على الآيات، ببحث فيه، وتصفية بالألوان المستعملة، وترتيب (الأحدث أو ترتيب المصحف).
 * البطاقة: موضع الآية وأولها وما كُتب عليها؛ لمسها يفتح الآية في المصحف، والقلم يفتح ورقة الكتابة عليها.
 */
@Composable
fun ReflectionsScreen(open: (String) -> Unit, onBack: () -> Unit) {
    remember { AyahNotes.ensure(); QuranPrefs.ensure() }
    val s = LocalStrings.current
    val book = AyahNotes.book
    var q by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(NoteSort.RECENT) }
    var color by rememberSaveable { mutableStateOf<NoteColor?>(null) }
    val text by produceState(QuranData.cached(QuranData.UTHMANI)) { value = QuranData.uthmani() }
    val filters = remember(book) { noteFilters(book) }
    // لون لم يبق عليه شيء لا يُصفّى به
    val shownColor = color?.takeIf { it in filters }
    val list = remember(book, q, sort, shownColor, s) { book.list(sort, shownColor, q) { s.ayahRef(it) } }

    ToolPage(s.myNotes, s.myNotesSub, onBack, sharedKey = REFLECTIONS_ROUTE, icon = NoteIcon, spacing = 10.dp, columns = true, plainIcon = true) {
        if (book.size == 0) {
            full(key = "empty") { NotesEmpty(open) }
            return@ToolPage
        }
        full(key = "search") { QuranSearchField(q, s.noteSearchHint) { q = it } }
        if (filters.isNotEmpty()) full(key = "colors") { ColorFilter(filters, shownColor) { color = it } }
        if (book.size > 1) full(key = "sort") {
            Segmented(listOf(NoteSort.RECENT.name to s.noteSortRecent, NoteSort.MUSHAF.name to s.noteSortMushaf), sort.name) { sort = NoteSort.valueOf(it) }
        }
        if (list.isEmpty()) full(key = "none") { Note(s.noteNoMatch) }
        else cells(list.size, { "n${list[it].index}" }) { NoteCard(list[it], text, open) }
    }
}

/** لا تدبّرات بعد: ريشة في نجمة، وكيف يُكتب أول تدبّر، وزر يفتح المصحف حيث وقف القارئ */
@Composable
private fun NotesEmpty(open: (String) -> Unit) {
    val s = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(132.dp).clip(CircleShape).starBackdrop(Gold.copy(alpha = .55f), 60.dp, Alignment.Center, 0.dp, 0.dp, 90_000, stroke = 3f), contentAlignment = Alignment.Center) {
            Icon(NoteIcon, null, Modifier.size(44.dp), tint = cs.primary)
        }
        Text(s.noteEmpty, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = cs.onSurface, textAlign = TextAlign.Center)
        Text(s.noteEmptyHint, style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
        FilledTonalButton(onClick = { open(continueRoute()) }, Modifier.padding(top = 6.dp)) {
            Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(20.dp))
            Spacer(Modifier.size(8.dp))
            Text(if (QuranPrefs.last >= 0) s.continueReading else s.quranTitle, maxLines = 1)
        }
    }
}

/** التصفية بالألوان المستعملة: «الكل»، ثم كبسولة لكل لون بنقطته واسمه */
@Composable
private fun ColorFilter(colors: List<NoteColor>, selected: NoteColor?, onSelect: (NoteColor?) -> Unit) {
    val s = LocalStrings.current
    val dark = LocalDark.current
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup().semantics { contentDescription = s.noteColorLabel },
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterPill(s.noteAllColors, null, selected == null) { onSelect(null) }
        colors.forEach { c -> FilterPill(s.noteColors[c.ordinal], noteColor(c, dark), selected == c) { onSelect(if (selected == c) null else c) } }
    }
}

@Composable
private fun FilterPill(label: String, dot: Color?, on: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick, shape = CircleShape, color = if (on) cs.primary else cs.surface,
        border = BorderStroke(1.dp, if (on) cs.primary else cs.outlineVariant), interactionSource = src,
        modifier = Modifier.pressScale(src, .94f).semantics { role = Role.RadioButton; this.selected = on },
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (dot != null) Box(Modifier.size(12.dp).background(dot, CircleShape).border(1.dp, if (on) cs.onPrimary.copy(alpha = .7f) else Color.Transparent, CircleShape))
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, color = if (on) cs.onPrimary else cs.onSurfaceVariant)
        }
    }
}

/** بطاقة تدبّر: حافتها بلونه، وموضع الآية وتاريخه، وأول الآية بخط المصحف، ومقتطف مما كُتب */
@Composable
internal fun NoteCard(n: AyahNote, text: Array<String>?, open: (String) -> Unit) {
    val s = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val src = remember { MutableInteractionSource() }
    val (surah, ayah) = QuranMeta.locate(n.index)
    val tint = noteColor(n.color, LocalDark.current)
    Surface(
        onClick = { open(surahRoute(surah, ayah, "hit")) }, shape = RoundedCornerShape(18.dp), color = cs.surface,
        border = BorderStroke(1.dp, cs.outlineVariant), interactionSource = src, modifier = Modifier.fillMaxWidth().pressScale(src, .98f),
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(tint))
            Column(Modifier.weight(1f).padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AyahMarker(ayah, Modifier.size(28.dp), 10.sp)
                    HSpace(8.dp)
                    Column(Modifier.weight(1f)) {
                        Text(s.ayahRef(n.index), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = cs.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        noteDate(s, n)?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, maxLines = 1) }
                    }
                    IconButton(onClick = { open(noteRoute(n.index)) }) { Icon(Icons.Filled.Edit, s.noteEdit, Modifier.size(19.dp), tint = cs.onSurfaceVariant) }
                }
                if (text != null) Text(
                    QuranData.withoutBismillah(text, n.index), Modifier.fillMaxWidth().padding(end = 8.dp),
                    style = quranStyle(18), color = cs.onSurface.copy(alpha = .82f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    noteExcerpt(n.text), Modifier.fillMaxWidth().padding(top = 2.dp, end = 8.dp),
                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Content, lineHeight = 25.sp),
                    color = cs.onSurface, maxLines = 4, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** مدخل «تدبّراتي» في قسم «المحفوظة»: عددها وآخر ما كُتب، أو ما هي إن لم يُكتب شيء بعد */
@Composable
internal fun NotesEntry(open: (String) -> Unit) {
    val s = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val book = AyahNotes.book
    val latest = remember(book) { book.list(NoteSort.RECENT).firstOrNull() }
    val src = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(20.dp)
    Surface(
        onClick = { open(REFLECTIONS_ROUTE) }, shape = shape, color = cs.primaryContainer.copy(alpha = .55f),
        border = BorderStroke(1.dp, Gold.copy(alpha = .45f)), interactionSource = src,
        modifier = Modifier.fillMaxWidth().sharedCard(REFLECTIONS_ROUTE, shape).pressScale(src, .98f),
    ) {
        Row(
            Modifier.starBackdrop(Gold.copy(alpha = .16f), 62.dp, Alignment.CenterEnd, 14.dp, 0.dp, 120_000).padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(cs.surface), contentAlignment = Alignment.Center) {
                Icon(NoteIcon, null, Modifier.size(24.dp), tint = cs.primary)
            }
            HSpace(12.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.myNotes, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (book.size > 0) Box(Modifier.clip(CircleShape).background(Gold.copy(alpha = .24f)).padding(horizontal = 9.dp, vertical = 1.dp)) {
                        Text("${book.size}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = cs.onSurface)
                    }
                }
                Text(
                    latest?.let { noteExcerpt(it.text, 120) } ?: s.guideNotesDesc,
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content),
                    color = cs.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = cs.primary)
        }
    }
}
