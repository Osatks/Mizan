package com.osatks.mizan.ui.quran

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.osatks.mizan.i18n.LocalStrings
import com.osatks.mizan.platform.Platform
import com.osatks.mizan.quran.AyahNotes
import com.osatks.mizan.quran.DraftStatus
import com.osatks.mizan.quran.NoteColor
import com.osatks.mizan.quran.NoteDraft
import com.osatks.mizan.quran.NoteStore
import com.osatks.mizan.quran.QuranData
import com.osatks.mizan.quran.QuranMeta
import com.osatks.mizan.quran.noteShareText
import com.osatks.mizan.ui.ActionRole
import com.osatks.mizan.ui.DialogAction
import com.osatks.mizan.ui.Motion
import com.osatks.mizan.ui.Note
import com.osatks.mizan.ui.PlatformDialog
import com.osatks.mizan.ui.pressScale
import com.osatks.mizan.ui.shareText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/**
 * ورقة الكتابة على آية: رأسها (علامة الآية وموضعها، وحال الحفظ، والمشاركة والحذف)، ثم الآية بخط المصحف على ورق القارئ،
 * ثم ورقة مسطّرة للكتابة، وفي أسفلها الألوان. الحفظ تلقائي بعد هدوء قصير وعند الإغلاق ومغادرة التطبيق ([NoteDraft]).
 */
@Composable
internal actual fun AyahNoteContent(index: Int, text: Array<String>, onDone: () -> Unit) {
    val s = LocalStrings.current
    val p = mushafPalette()
    val draft = remember(index) { AyahNotes.draft(index) }
    val (surah, ayah) = remember(index) { QuranMeta.locate(index) }
    val ayahText = remember(index, text) { QuranData.withoutBismillah(text, index) }
    val ref = s.surahAyah(s.surahName(surah), ayah)
    var confirm by remember(index) { mutableStateOf(false) }
    val focus = remember { FocusRequester() }

    // النص في حالة الحقل نفسها (TextFieldState)، والمسودة تتبعه ثم تُحفظ بعد هدوء قصير. ولا يُقرأ نصها هنا مباشرة:
    // كل حرف يعيد حينها بناء الورقة كلها، وفيها آية بخط المصحف
    val field = remember(draft) { TextFieldState(draft.text) }
    val sync = { draft.type(field.text.toString()) }
    LaunchedEffect(draft, field) {
        snapshotFlow { field.text.toString() to draft.color }.collectLatest { (t, _) ->
            draft.type(t)
            if (draft.status == DraftStatus.PENDING) { delay(NoteDraft.DEBOUNCE_MS); draft.flush() }
        }
    }
    val written by remember(draft) { derivedStateOf { draft.text.isNotBlank() } }
    val deleted by rememberUpdatedState(s.noteDeleted)
    DisposableEffect(draft) { onDispose { sync(); if (draft.finish()) Platform.toast(deleted) } }
    // مغادرة التطبيق: يُحفظ ما لم يُحفظ بعد
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, draft) {
        val observer = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_PAUSE) { sync(); draft.flush() } }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    // تدبّر جديد: لوحة المفاتيح تظهر بعد أن تكتمل حركة الورقة؛ والمكتوب من قبل يُقرأ أولاً
    LaunchedEffect(draft) { if (!draft.stored) { delay(Motion.MEDIUM + 60L); runCatching { focus.requestFocus() } } }

    OnPaper(p) { Column(Modifier.fillMaxWidth().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            AyahMarker(ayah, Modifier.size(40.dp), 14.sp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(s.noteAction, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(ref, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SaveState(draft.status)
            // المشاركة والحذف لما كُتب فقط
            AnimatedVisibility(written, enter = fadeIn(), exit = fadeOut()) {
                IconButton(onClick = { sync(); draft.flush(); shareText(s, noteShareText(s, ayahText, ref, draft.text)) }) {
                    Icon(Icons.Filled.Share, s.share, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            AnimatedVisibility(draft.stored, enter = fadeIn(), exit = fadeOut()) {
                IconButton(onClick = { confirm = true }) {
                    Icon(Icons.Filled.DeleteOutline, s.delete, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AyahPaper(ayah, ayahText, p)
            NotePaper(field, draft.limit, p, focus)
            if (draft.status == DraftStatus.FULL) Box(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) { Note(s.noteFull, warn = true) }
        }
        Row(
            Modifier.fillMaxWidth().padding(start = 14.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(Modifier.weight(1f).selectableGroup().semantics { contentDescription = s.noteColorLabel }) {
                NoteColor.entries.forEach { c -> NoteSwatch(c, noteColor(c, p), draft.color == c) { if (c != draft.color) draft.tag(c) } }
            }
            NoteCounter(draft)
        }
    } }

    if (confirm) PlatformDialog(
        onDismissRequest = { confirm = false },
        title = s.noteDeleteQ, message = s.noteDeleteBody,
        actions = listOf(
            DialogAction(s.cancel, ActionRole.Cancel) { confirm = false },
            DialogAction(s.delete, ActionRole.Destructive) { confirm = false; field.clearText(); draft.delete(); Platform.toast(s.noteDeleted); onDone() },
        ),
    )
}

/** عدّاد الحروف، حين يقترب النص من حدّه فقط */
@Composable
private fun NoteCounter(draft: NoteDraft) {
    val near by remember(draft) { derivedStateOf { draft.text.length >= NoteDraft.COUNTER_FROM } }
    if (near) Text(
        "${draft.text.length} / ${draft.limit}",
        style = MaterialTheme.typography.labelMedium.copy(textDirection = TextDirection.Ltr),
        color = if (draft.text.length >= draft.limit) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** حال الحفظ بجانب الأزرار: «جارٍ الحفظ…» ثم علامة صح و«حُفظ» */
@Composable
private fun SaveState(status: DraftStatus) {
    val s = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    AnimatedContent(status, transitionSpec = { fadeIn(tween(Motion.SHORT)) togetherWith fadeOut(tween(Motion.SHORT)) }, label = "saveState") { st ->
        Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            when (st) {
                DraftStatus.EMPTY -> {}
                DraftStatus.PENDING -> Text(s.noteSaving, style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant, maxLines = 1)
                DraftStatus.SAVED -> {
                    Icon(Icons.Filled.Check, null, Modifier.size(16.dp), tint = cs.primary)
                    Text(s.noteSaved, style = MaterialTheme.typography.labelMedium, color = cs.primary, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                DraftStatus.FULL -> Icon(Icons.Filled.CloudOff, null, Modifier.size(18.dp), tint = cs.secondary)
            }
        }
    }
}

/**
 * الآية على ورق القارئ بحافة ذهبية رفيعة: ثلاثة أسطر (واثنان ولوحة المفاتيح ظاهرة)، ولمسها يعرضها كلها إن طالت
 */
@Composable
private fun AyahPaper(ayah: Int, ayahText: String, p: MushafPalette) {
    val shape = RoundedCornerShape(20.dp)
    var open by remember(ayah, ayahText) { mutableStateOf(false) }
    var cut by remember(ayah, ayahText) { mutableStateOf(false) }
    // الحركة مع اللمس وحده: أول عرض للآية بمقاسه النهائي
    var touched by remember(ayah, ayahText) { mutableStateOf(false) }
    val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    Column(
        Modifier.fillMaxWidth().clip(shape).drawBehind { drawPaper(p) }.border(1.dp, p.gold.copy(alpha = .55f), shape)
            .clickable(enabled = cut || open) { touched = true; open = !open }
            .then(if (Motion.reduced || !touched) Modifier else Modifier.animateContentSize(tween(Motion.MEDIUM, easing = Motion.Emphasized)))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            remember(ayah, ayahText) { buildAnnotatedString { append(ayahText); append('\u00A0'); appendAyahEnd(ayah) } },
            Modifier.fillMaxWidth(), style = quranStyle(22), color = p.ink, inlineContent = ayahEndContent(22.sp, p.marker, p.ink),
            maxLines = if (open) Int.MAX_VALUE else if (typing) 2 else 3, overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!open) cut = it.hasVisualOverflow },
        )
        if (cut && !open) Icon(Icons.Filled.MoreHoriz, null, Modifier.size(18.dp), tint = p.goldDeep)
    }
}

/** ورقة الكتابة: أسطرها مسطّرة بذهب خافت كصفحة دفتر، تتبع أسطر النص نفسها */
@Composable
private fun NotePaper(field: TextFieldState, limit: Int, p: MushafPalette, focus: FocusRequester) {
    val s = LocalStrings.current
    var lines by remember { mutableStateOf<TextLayoutResult?>(null) }
    val style = MaterialTheme.typography.bodyLarge.copy(
        color = p.ink, fontSize = 17.sp, lineHeight = LINE.sp, textDirection = TextDirection.Content,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
    val rule = p.gold.copy(alpha = .28f)
    BasicTextField(
        state = field,
        // ما زاد على الحد يُقصّ من آخره (ولصق نص طويل يبقى أوله)
        inputTransformation = { if (length > limit) replace(NoteStore.cut(asCharSequence().toString(), limit).length, length, "") },
        textStyle = style, cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        onTextLayout = { result -> lines = result() },
        modifier = Modifier.fillMaxWidth().focusRequester(focus),
        decorator = { inner ->
            Box(
                Modifier.fillMaxWidth().heightIn(min = (LINE * 5).dp).drawBehind {
                    val step = LINE.sp.toPx()
                    val count = lines?.lineCount ?: 1
                    var y = 0f
                    for (i in 0 until count) { y = lines?.getLineBottom(i) ?: step; drawLine(rule, Offset(0f, y), Offset(size.width, y), 1.dp.toPx()) }
                    while (y + step <= size.height + 1f) { y += step; drawLine(rule, Offset(0f, y), Offset(size.width, y), 1.dp.toPx()) }
                },
            ) {
                if (field.text.isEmpty()) Text(s.notePlaceholder, style = style, color = p.muted.copy(alpha = .8f))
                inner()
            }
        },
    )
}

/** ارتفاع سطر الكتابة */
private const val LINE = 32

/** لون من ألوان التدبّر: دائرة بلونه، والمختار بحلقة وعلامة صح */
@Composable
internal fun NoteSwatch(c: NoteColor, color: Color, selected: Boolean, onClick: () -> Unit) {
    val s = LocalStrings.current
    val src = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(if (selected) 1f else .82f, spring(dampingRatio = .6f, stiffness = 500f), label = "swatch")
    Box(
        Modifier.size(44.dp).pressScale(src, .88f)
            .selectable(selected, interactionSource = src, indication = null, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = s.noteColors[c.ordinal] },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(30.dp).scale(scale).clip(CircleShape).background(color)
                .border(if (selected) 2.5.dp else 0.dp, if (selected) MaterialTheme.colorScheme.onSurface.copy(alpha = .75f) else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(selected, enter = fadeIn() + scaleIn(), exit = fadeOut()) {
                Icon(Icons.Filled.Check, null, Modifier.size(16.dp), tint = if (color.luminance() > .42f) Color(0xFF1E1A14) else Color.White)
            }
        }
    }
}
