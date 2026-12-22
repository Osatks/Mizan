package com.osatks.mizan.ui.quran

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import com.osatks.mizan.i18n.Strings
import com.osatks.mizan.i18n.greg
import com.osatks.mizan.quran.AyahNote
import com.osatks.mizan.quran.NoteBook
import com.osatks.mizan.quran.NoteColor
import com.osatks.mizan.quran.QuranMeta
import com.osatks.mizan.ui.theme.LocalDark
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** مسار «تدبّراتي» */
const val REFLECTIONS_ROUTE = "reflections"

/** أيقونة التدبّر أينما ظهر: ريشة وصحيفة */
internal val NoteIcon: ImageVector get() = Icons.Filled.HistoryEdu

/** يفتح الآية ومعها ورقة الكتابة عليها (زر التعديل في «تدبّراتي») */
fun noteRoute(index: Int): String = QuranMeta.locate(index).let { (surah, ayah) -> surahRoute(surah, ayah, "note") }

/**
 * ورقة الكتابة على الآية [index] داخل لوحة القراءة: الآية بخط المصحف على ورق القارئ، وحقل الكتابة بحفظ تلقائي، والألوان،
 * والمشاركة والحذف. في أندرويد من Compose (AyahNote.android.kt)، وفي iOS ورقة النظام (NativeNotes.swift).
 */
@Composable
internal expect fun AyahNoteContent(index: Int, text: Array<String>, onDone: () -> Unit)

/** لون التدبّر على ورق [p] (الفاتح أو الليلي) */
internal fun noteColor(c: NoteColor, p: MushafPalette): Color = noteColor(c, p.night)

internal fun noteColor(c: NoteColor, onDark: Boolean): Color = Color(c.argb(onDark))

private val MushafPalette.night: Boolean get() = paper.luminance() < .4f

/**
 * لون الإبراز على ورق القارئ: لون التطبيق ما وافق الورق مظهره، وذهب المصحف إن خالفه (ورق ليلي في المظهر الفاتح والعكس)
 * فيبقى مقروءاً
 */
@Composable
internal fun paperAccent(p: MushafPalette): Color = if (p.night == LocalDark.current) MaterialTheme.colorScheme.primary else p.goldDeep

/** ما يُكتب على ورق القارئ [p]: نصوصه وأيقوناته بحبر الورق لا بألوان مظهر التطبيق */
@Composable
internal fun OnPaper(p: MushafPalette, content: @Composable () -> Unit) {
    val base = MaterialTheme.colorScheme
    val accent = paperAccent(p)
    // نفس الألوان نفس النسخة: نسخة جديدة في كل مرة تعيد بناء ما تحتها كله
    val cs = remember(base, p, accent) { base.copy(onSurface = p.ink, onSurfaceVariant = p.muted, primary = accent) }
    MaterialTheme(cs, MaterialTheme.shapes, MaterialTheme.typography) {
        CompositionLocalProvider(LocalContentColor provides p.ink, content = content)
    }
}

/** ألوان علامات الآيات المكتوب عليها في الصفحة [page]، شفافةً كما تُرسم داخل علامة الآية: يُرى اللون ويبقى الرقم واضحاً فوقه */
internal fun pageNoteMarks(book: NoteBook, page: Int, p: MushafPalette): Map<Int, Color> {
    if (book.size == 0) return emptyMap()
    val out = LinkedHashMap<Int, Color>()
    val alpha = if (p.night) .30f else .42f
    for (i in QuranMeta.pageRange(page)) book[i]?.let { out[i] = noteColor(it.color, p).copy(alpha = alpha) }
    return out
}

/**
 * علامة التدبّر في صفحة المصحف: قلب علامة نهاية الآية يتلوّن بلونه خلف حلقتها ورقمها، فلا يُزاد على الصفحة حبر
 * ولا يمس حرفاً ولا حركة. تُرسم في طبقة أشرطة التظليل تحت النص، فلا يُعاد رسم الكلمات حين تتغير.
 */
internal fun DrawScope.drawNoteMarks(l: PageLayout, marks: Map<Int, Color>, paint: GlyphPaint, qp: MadinahPaints?) {
    if (marks.isEmpty()) return
    val madinah = l.qcf > 0 && qp != null
    if (madinah) qp!!.page.textSize = l.textSize
    for (row in l.rows) {
        if (row !is TextRow) continue
        for (pl in row.words) {
            if (pl.word.marker == null) continue
            val c = marks[pl.word.index] ?: continue
            if (madinah) {
                // مركز علامة المجمع من حدودها الفعلية (تختلف قليلاً من صفحة إلى أخرى)، والقرص داخل حلقتها
                val y = qBaseline(row.top, row.height, l.textSize)
                val b = qp!!.page.bounds(pl.text)
                drawCircle(c, l.textSize * MADINAH_MARK_R, Offset(pl.left + pl.dx + (b[0] + b[2]) / 2, y + (b[1] + b[3]) / 2))
            } else {
                // حلقة خط أميري مستطيلة قليلاً
                val y = baseline(row.top, row.height, l.textSize)
                val w = l.textSize * 1.16f; val h = l.textSize * 0.70f
                drawRoundRect(
                    c, Offset(pl.left + l.textSize * RING_CX - w / 2, y - l.textSize * RING_CY - h / 2), Size(w, h),
                    CornerRadius(h * 0.48f),
                )
            }
        }
    }
}

/** نصف قطر قرص اللون داخل علامة الآية في خطوط المجمع، نسبةً إلى المقاس (الحلقة نفسها نحو 0.4) */
private const val MADINAH_MARK_R = 0.36f

/** تاريخ آخر تعديل بلغة الواجهة، أو null إن لم يُعرف */
internal fun noteDate(s: Strings, n: AyahNote): String? {
    val ms = n.updated.takeIf { it > 0 } ?: return null
    return runCatching { s.greg(Instant.fromEpochMilliseconds(ms).toLocalDateTime(TimeZone.currentSystemDefault()).date) }.getOrNull()
}

/** ألوان التدبّرات الموجودة (لتصفيتها)؛ فارغة إن كانت كلها بلون واحد */
internal fun noteFilters(book: NoteBook): List<NoteColor> =
    NoteColor.entries.filter { c -> book.notes.values.any { it.color == c } }.takeIf { it.size > 1 }.orEmpty()
