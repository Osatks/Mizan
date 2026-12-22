package com.osatks.mizan

import com.osatks.mizan.core.Backup
import com.osatks.mizan.core.BackupStore
import com.osatks.mizan.i18n.Lang
import com.osatks.mizan.quran.AyahNote
import com.osatks.mizan.quran.DraftStatus
import com.osatks.mizan.quran.NoteBook
import com.osatks.mizan.quran.NoteColor
import com.osatks.mizan.quran.NoteDraft
import com.osatks.mizan.quran.NoteSave
import com.osatks.mizan.quran.NoteSort
import com.osatks.mizan.quran.NoteStore
import com.osatks.mizan.quran.QuranMeta
import com.osatks.mizan.quran.noteExcerpt
import com.osatks.mizan.quran.noteShareText
import com.osatks.mizan.ui.quran.noteFilters
import com.osatks.mizan.ui.quran.noteRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** تدبّرات الآيات: صيغة الحفظ لا تضيّع نصاً، والإضافة والتعديل والحذف، والبحث والترتيب، والحجم دون حد iCloud */
class AyahNotesTest {
    init { TestPacks.load() }

    private val kursi = QuranMeta.index(2, 255)
    private val tricky = listOf(
        "سطر أول\nسطر ثانٍ\n\nوسطر بعد فراغ",
        "فواصل: a|b|c, 1|2|3|g| ; = \" \\ / { } <b>&amp;",
        "رموز 🤲🏽 🌙 👨‍👩‍👧 وتشكيل: بِسْمِ ٱللَّهِ ﴿١﴾ ۝",
        "mixed العربية with English ‏وعلامة اتجاه‎ ok",
        "1|x|y|z|",
        "বাংলা অনুচ্ছেদ — «اردو» — Қазақша",
    )

    private fun note(i: Int, text: String, at: Long = 5L, c: NoteColor = NoteColor.NONE) = AyahNote(i, text, 1L, at, c)

    private fun book(vararg n: AyahNote) = NoteBook(n.associateBy { it.index })

    // ---------- الصيغة ----------

    @Test fun roundTripKeepsEveryCharacter() {
        for (t in tricky) for (c in NoteColor.entries) {
            val n = AyahNote(kursi, t, 1_764_064_800_000L, 1_764_064_900_123L, c)
            assertEquals(n, NoteStore.decode(kursi, NoteStore.encode(n)))
        }
    }

    @Test fun keysAreSurahAndAyah() {
        assertEquals("qn_2_255", NoteStore.key(kursi))
        for (i in listOf(0, 6, 7, kursi, QuranMeta.AYAHS - 1)) assertEquals(i, NoteStore.index(NoteStore.key(i)))
        for (k in listOf("qn_", "qn_2", "qn_2_287", "qn_0_1", "qn_115_1", "qn_a_b", "qn_2_255_1", "q_last", "qn_-1_2")) assertNull(k, NoteStore.index(k))
        assertTrue(Backup.included(NoteStore.key(kursi)))
    }

    /** قيمة تالفة لا تضيّع نصها ولا تمس غيرها */
    @Test fun malformedInputLosesNothing() {
        assertEquals("نص بلا صيغة", NoteStore.decode(3, "نص بلا صيغة")!!.text)
        // صيغة أحدث: النص المحفوظ كله يبقى ظاهراً
        assertEquals("2|جديد|نص", NoteStore.decode(3, "2|جديد|نص")!!.text)
        NoteStore.decode(3, "1|تالف|-5|؟|باقٍ|كله")!!.let {
            assertEquals("باقٍ|كله", it.text)
            assertEquals(0L, it.created); assertEquals(0L, it.updated); assertEquals(NoteColor.NONE, it.color)
        }
        assertNull(NoteStore.decode(3, ""))
        assertNull(NoteStore.decode(3, "1|5|5|g|  \n"))
        val all = NoteStore.decodeAll(
            linkedMapOf(
                "qn_1_1" to "1|5|6|g|سليم", "qn_1_2" to "تالف", "qn_1_3" to 42L, "qn_9_999" to "1|5|6|g|لا آية", "q_marks" to "1,2",
            )
        )
        assertEquals(setOf(0, 1), all.notes.keys)
        assertEquals(NoteColor.GREEN, all[0]!!.color)
        assertEquals("تالف", all[1]!!.text)
    }

    @Test fun cleanDropsWhatStorageCannotHold() {
        assertEquals("أ\nب\nج\tد", NoteStore.clean("أ\r\nب\rج\tد"))
        assertEquals("ab", NoteStore.clean("a\u0000\u0007\u001B\uFFFF\uD83Eb"))
        assertEquals("🤲", NoteStore.clean("\uDD32🤲"))
        // الحد لا يقطع رمزاً تعبيرياً في وسطه
        assertEquals("abc", NoteStore.clean("abc🌙", 4))
        assertEquals("abc🌙", NoteStore.clean("abc🌙d", 5))
        assertEquals(NoteStore.MAX_CHARS, NoteStore.clean("ا".repeat(5000)).length)
        for (t in tricky) assertEquals(t, NoteStore.clean(t))
    }

    // ---------- الإضافة والتعديل والحذف ----------

    @Test fun addUpdateDelete() {
        val (one, r1) = NoteBook().with(kursi, "  أول  ", NoteColor.BLUE, 100L)
        assertEquals(NoteSave.SAVED, r1)
        assertEquals(AyahNote(kursi, "أول", 100L, 100L, NoteColor.BLUE), one[kursi])
        val (two, r2) = one.with(kursi, "ثانٍ", NoteColor.BLUE, 200L)
        assertEquals(NoteSave.SAVED, r2)
        assertEquals(AyahNote(kursi, "ثانٍ", 100L, 200L, NoteColor.BLUE), two[kursi])
        // لا جديد: الوقت لا يتغير
        val (same, r3) = two.with(kursi, "ثانٍ ", NoteColor.BLUE, 300L)
        assertEquals(NoteSave.UNCHANGED, r3); assertSame(two, same)
        assertEquals(NoteColor.ROSE, two.with(kursi, "ثانٍ", NoteColor.ROSE, 300L).first[kursi]!!.color)
        // الفارغ لا يُحفظ ولا يمحو المحفوظ
        assertSame(two, two.with(kursi, " \n ", NoteColor.BLUE, 300L).first)
        assertSame(two, two.with(QuranMeta.AYAHS, "خارج", NoteColor.NONE, 1L).first)
        assertEquals(0, two.without(kursi).size)
        assertSame(two, two.without(3))
        assertEquals("الأصل لا يتغير", 1, two.size)
    }

    // ---------- البحث والترتيب ----------

    @Test fun searchIgnoresTashkeelAndLetterForms() {
        val s = Lang.AR.strings
        val ref: (Int) -> String = { i -> QuranMeta.locate(i).let { (a, b) -> s.surahAyah(s.surahNames[a - 1], b) } }
        val b = book(
            note(kursi, "الرَّحْمَةُ تسبقُ الغضب\nوالطمأنينة"),
            note(QuranMeta.index(18, 10), "الثبات رحمة", c = NoteColor.GREEN),
            note(QuranMeta.index(112, 1), "Ikhlas means sincerity"),
        )
        fun hits(q: String, c: NoteColor? = null) = b.list(NoteSort.MUSHAF, c, q, ref).map { it.index }
        assertEquals(listOf(kursi, QuranMeta.index(18, 10)), hits("رحمه"))
        assertEquals(listOf(kursi), hits("الرحمة الطمأنينه"))
        assertEquals(listOf(QuranMeta.index(112, 1)), hits("SINCERITY"))
        // باسم السورة، وبالإحالة بأي أرقام
        assertEquals(listOf(QuranMeta.index(18, 10)), hits("الكهف"))
        assertEquals(listOf(kursi), hits("2:255"))
        assertEquals(listOf(kursi), hits("٢:٢٥٥"))
        assertEquals(emptyList<Int>(), hits("غير موجود"))
        assertEquals(listOf(QuranMeta.index(18, 10)), hits("رحمة", NoteColor.GREEN))
        assertEquals(3, hits("  ").size)
    }

    @Test fun sortsByMushafOrMostRecent() {
        val b = book(note(50, "أ", at = 10), note(3, "ب", at = 30), note(900, "ج", at = 20), note(1, "د", at = 20))
        assertEquals(listOf(1, 3, 50, 900), b.list(NoteSort.MUSHAF).map { it.index })
        assertEquals(listOf(3, 1, 900, 50), b.list(NoteSort.RECENT).map { it.index })
        assertEquals(emptyList<NoteColor>(), noteFilters(b))
        assertEquals(listOf(NoteColor.NONE, NoteColor.VIOLET), noteFilters(NoteBook(b.notes + (7 to note(7, "هـ", c = NoteColor.VIOLET)))))
    }

    // ---------- الحجم ----------

    /** أقصى ما يُحفظ من تدبّرات بأي لغة يبقى دون حد المزامنة (900 كيلوبايت) ودون حصة iCloud بترميز UTF-16 */
    @Test fun fullNotebookFitsInICloud() {
        for (unit in listOf("ا", "a", "আ", "🌙", "\n\"", "é|")) for (length in listOf(2000, 40)) {
            val text = "x" + unit.repeat((length - 2) / unit.length) + "x"
            var b = NoteBook()
            var full = false
            for (i in 0 until QuranMeta.AYAHS) {
                val (next, r) = b.with(i, text, NoteColor.GREEN, 1_764_064_800_000L)
                if (r == NoteSave.FULL) { full = true; break }
                b = next
            }
            assertTrue("$unit×$length reaches the limit", full)
            // السعة المعلنة لأطول التدبّرات العربية (نص كله علامات هروب، وهو غير واقعي، يسع نحو نصفها)
            if (unit == "ا") assertTrue("$length: ${b.size}", b.size >= if (length == 2000) 140 else 2500)
            val values: Map<String, Any> = b.notes.values.associate { NoteStore.key(it.index) to NoteStore.encode(it) }
            val json = Backup.encode(values, 1L, "ios", "2.5.4")
            assertTrue("$unit utf8 ${json.encodeToByteArray().size}", json.encodeToByteArray().size < 700_000)
            assertTrue("$unit utf16 ${json.length * 2}", json.length * 2 < 700_000)
            assertEquals(b.notes, NoteStore.decodeAll(Backup.decode(json).data).notes)
        }
    }

    @Test fun fullNotebookStillAllowsShortening() {
        val b = book(note(1, "ا".repeat(300)), note(2, "ب".repeat(300)))
        assertEquals(NoteSave.FULL, b.with(3, "جديد", NoteColor.NONE, 9L, maxTotal = b.cost).second)
        assertEquals(NoteSave.FULL, b.with(1, "ا".repeat(301), NoteColor.NONE, 9L, maxTotal = b.cost - 50).second)
        assertEquals(NoteSave.SAVED, b.with(1, "أقصر", NoteColor.NONE, 9L, maxTotal = b.cost - 500).second)
        assertEquals("لون آخر لا يزيد الحجم", NoteSave.SAVED, b.with(1, "ا".repeat(300), NoteColor.ROSE, 9L, maxTotal = 10).second)
    }

    /** النسخة الاحتياطية تحمل التدبّرات وتستبدلها عند الاستعادة */
    @Test fun travelsWithTheBackup() {
        val device = LinkedHashMap<String, Any>(mapOf("qn_1_1" to "1|1|1||قديم", "accent" to "rose"))
        val store = object : BackupStore {
            override fun snapshot(): Map<String, Any> = LinkedHashMap(device)
            override fun put(k: String, v: Any) { device[k] = v }
            override fun remove(k: String) { device.remove(k) }
        }
        val values = tricky.mapIndexed { i, t -> NoteStore.key(100 + i) to NoteStore.encode(note(100 + i, t)) }.toMap()
        Backup.apply(store, Backup.decode(Backup.encode(values, 1L, "android", "2.5.4")).data)
        val back = NoteStore.decodeAll(store.snapshot())
        assertEquals(tricky, (0 until tricky.size).map { back[100 + it]!!.text })
        assertNull(back[0])
    }

    // ---------- المسودة ----------

    private class Desk(var stored: AyahNote? = null, var full: Boolean = false) {
        var writes = 0
        val draft = NoteDraft(7, stored, { t, c ->
            if (full) NoteSave.FULL else { writes++; stored = AyahNote(7, t.trim(), 1L, 2L, c); NoteSave.SAVED }
        }, { stored = null })
    }

    @Test fun draftSavesItself() {
        val d = Desk()
        assertEquals(DraftStatus.EMPTY, d.draft.status)
        d.draft.tag(NoteColor.GREEN)
        d.draft.flush()
        assertNull("لون بلا نص لا يُحفظ", d.stored)
        d.draft.type("كتبت")
        assertEquals(DraftStatus.PENDING, d.draft.status)
        d.draft.flush()
        assertEquals(DraftStatus.SAVED, d.draft.status)
        assertEquals(NoteColor.GREEN, d.stored!!.color)
        d.draft.flush()
        assertEquals("لا كتابة بلا تغيير", 1, d.writes)
        d.draft.type("كتبت أكثر")
        assertFalse(d.draft.finish())
        assertEquals("ما لم يُحفظ يُحفظ عند الإغلاق", "كتبت أكثر", d.stored!!.text)
    }

    @Test fun clearingTextDeletesOnlyOnClose() {
        val d = Desk(note(7, "محفوظ"))
        d.draft.type("")
        d.draft.flush()
        assertNotNull("المسح أثناء الكتابة لا يحذف", d.stored)
        assertTrue(d.draft.finish())
        assertNull(d.stored)
        assertFalse(d.draft.finish())
        // وحذف صريح: لا يُعاد حفظ شيء عند الإغلاق
        val e = Desk(note(7, "محفوظ"))
        e.draft.delete()
        assertNull(e.stored)
        assertFalse(e.draft.finish())
        assertNull(e.stored)
        // تدبّر جديد أُغلق فارغاً: لا شيء
        assertFalse(Desk().draft.finish())
    }

    @Test fun draftRespectsLimitAndFullStorage() {
        val d = Desk(full = true)
        d.draft.type("ا".repeat(3000))
        assertEquals(NoteStore.MAX_CHARS, d.draft.text.length)
        d.draft.flush()
        assertEquals(DraftStatus.FULL, d.draft.status)
        assertEquals("النص باقٍ في الورقة", NoteStore.MAX_CHARS, d.draft.text.length)
        d.full = false
        d.draft.type("أقصر")
        d.draft.flush()
        assertEquals(DraftStatus.SAVED, d.draft.status)
        // نص محفوظ أطول من الحد (نسخة معدّلة) لا يُقصّ
        val long = Desk(note(7, "ا".repeat(2500)))
        long.draft.type("ا".repeat(2400))
        assertEquals(2400, long.draft.text.length)
    }

    // ---------- النصوص ----------

    @Test fun textsInEveryLanguage() {
        for (l in Lang.entries) {
            val s = l.strings
            assertEquals(l.code, NoteColor.entries.size, s.noteColors.size)
            assertEquals("${l.code} distinct colours", s.noteColors.size, s.noteColors.toSet().size)
            // زر ضمن ستة أزرار في شريط الآية
            assertTrue("${l.code}: ${s.noteAction}", s.noteAction.length <= 10)
            // الإرشاد يذكر الزر باسمه كما يظهر
            assertTrue("${l.code}: ${s.noteEmptyHint}", s.noteEmptyHint.contains(s.noteAction))
            val shared = noteShareText(s, "نص الآية", "البقرة 255", " ما كتبت \n")
            assertEquals("﴿نص الآية﴾\n[البقرة 255]\n\n${s.noteShareLabel}\nما كتبت", shared)
            // لا يُذكر التخزين السحابي في نصوص التدبّر
            for (t in listOf(s.myNotesSub, s.noteEmptyHint, s.noteFull, s.guideNotesDesc)) assertFalse(t, t.contains("iCloud") || t.contains("Google"))
        }
        assertEquals("surah/2?ayah=255&from=note", noteRoute(kursi))
    }

    @Test fun excerptIsOneLine() {
        assertEquals("أول ثانٍ", noteExcerpt(" أول \n\n ثانٍ "))
        assertEquals("abcd…", noteExcerpt("abcd efgh", 5))
        assertEquals("ab…", noteExcerpt("ab🌙cd", 3))
    }
}
