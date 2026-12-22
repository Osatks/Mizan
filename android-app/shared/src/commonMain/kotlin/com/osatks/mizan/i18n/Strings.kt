package com.osatks.mizan.i18n

import com.osatks.mizan.core.InhNote
import com.osatks.mizan.core.ShareType

/** اسم ووصف قصير (أداة، مناسبة، ...) */
data class Named(val name: String, val desc: String)

/**
 * كل نصوص التطبيق. لكل لغة كائن يطبّق هذه الواجهة، فإذا نقص نص في أي لغة فشل البناء.
 *
 * Every user-visible text. Each language is one object implementing this interface, so a missing
 * text is a compile error. Maps are checked by StringsTest (every key of the Arabic map must exist).
 * Numbers passed in are already formatted; functions that take Int/Long must handle plurals.
 */
interface Strings {
    // ---------- General ----------
    val appName: String                 // ميزان / Mizan
    val appTagline: String              // أدوات المسلم / Muslim tools
    val tabHome: String
    val tabPrayer: String
    val tabQibla: String
    val tabTasbih: String
    val tabSettings: String
    val back: String
    val share: String                   // chooser title
    val shareSignature: String          // appended to shared text: "— تطبيق ميزان"
    val today: String                   // "today" (as a button / relative day)
    val tomorrow: String
    /** relative future day for n >= 2: "in 5 days" */
    fun inDays(n: Long): String
    /** a plain count of days: "30 days" */
    fun daysCount(n: Long): String
    val decrease: String
    val increase: String
    val noLimit: String                 // unlimited target
    val noResults: String
    val unitGram: String                // g
    val unitKg: String                  // kg
    val unitKm: String                  // km
    val am: String
    val pm: String

    // ---------- Calendar ----------
    /** 12 Hijri month names (Muharram … Dhu al-Hijjah), standalone form for pickers */
    val hijriMonths: List<String>
    /** 12 Gregorian month names, standalone form for pickers */
    val gregMonths: List<String>
    /** 7 weekday names, Monday first */
    val weekdays: List<String>
    /** 7 very short weekday names for a calendar header, Monday first */
    val weekdaysShort: List<String>
    /** full Hijri date, month 1..12: "3 Rabi' al-Thani 1448 AH" */
    fun hijriDate(d: Int, m: Int, y: Int): String
    /** full Gregorian date, month 1..12: "15 October 2026" */
    fun gregDate(d: Int, m: Int, y: Int): String
    /** Hijri month title: "Rabi' al-Thani 1448 AH" */
    fun hijriMonthTitle(m: Int, y: Int): String
    val hijriYearSuffix: String         // AH
    val gregYearSuffix: String          // CE
    val dayLabel: String                // field label "Day"
    val monthLabel: String
    val yearLabel: String

    // ---------- Home ----------
    /** keys: zakat inheritance prayer prayerlog qibla mosques hijri events fasting tasbih adhkar kids fitr age fidya */
    val tools: Map<String, Named>
    /** extra search words per tool (same keys as [tools]), space separated */
    val toolKeywords: Map<String, String>
    val toolsTitle: String
    fun nextPrayerIn(city: String): String  // "Next prayer · Riyadh"
    val searchHint: String

    // ---------- Search ----------
    val searchTitle: String
    val searchToolsGroup: String
    val searchCitiesGroup: String
    val searchPrayersGroup: String
    val searchEventsGroup: String
    val searchDhikrGroup: String
    val searchSettingsGroup: String
    val searchEmpty: String             // hint under empty field: what you can search for
    val setAsMyCity: String             // subtitle on a city result
    fun searchNoResults(q: String): String

    // ---------- Prayer ----------
    /** keys: fajr sunrise dhuhr asr maghrib isha */
    val prayers: Map<String, String>
    val prayerTitle: String
    fun nextPrayerLabel(name: String): String   // "Next prayer: Asr"
    fun atTime(time: String): String            // "at 3:15 PM"
    val prevDay: String
    val nextDay: String
    val monthTable: String
    val hideMonthTable: String
    fun monthTableTitle(m: Int, y: Int): String // "October 2026 timetable"
    val colDay: String                          // column header "Day"
    val locationAndMethod: String
    val useMyLocation: String
    val locating: String
    val orPickCity: String
    val pickCity: String
    val searchCity: String
    val myLocation: String                      // a GPS place not near a known city
    val calcMethod: String
    /** keys: makkah mwl egypt dubai kuwait qatar jordan morocco algeria tunisia karachi turkey tehran indonesia malaysia singapore russia isna france */
    val methods: Map<String, String>
    val asrMethod: String
    val asrStandard: String                     // majority (Shafi'i, Maliki, Hanbali)
    val asrHanafi: String
    val latLng: String
    val adhanAlert: String
    val adhanAlertDesc: String
    val timesMayDiffer: String
    fun endsAt(t: String): String               // under a prayer time: "Ends 6:21 AM" (t is already formatted)
    fun iqamaAt(t: String): String              // under a prayer time: "Iqama 5:29 AM"
    val iqamaTitle: String                      // section title
    val iqamaDesc: String                       // minutes after the adhan per prayer; 0 hides it
    val prayerEndsNote: String                  // how the end of each prayer's time is determined
    val locationFound: String
    val locationFailed: String
    val locationDenied: String
    /** city names by key (see PrayTimes.CITIES) */
    val cities: Map<String, String>
    val palestine: String                       // country name used for PS

    // ---------- Notifications ----------
    val channelName: String
    val channelDesc: String
    fun prayerNowTitle(prayer: String): String  // "It's time for Asr"
    fun prayerNowText(city: String): String     // "Riyadh — come to prayer"
    // ---------- Adhan & alerts ----------
    val adhanSettings: String                   // screen title and settings row: "Adhan & alerts"
    val adhanSettingsSub: String                // row subtitle: muezzin, alert for each prayer, vibration
    val alertPerPrayer: String                  // section title: "Alert for each prayer"
    val alertModeAdhan: String                  // alert mode: plays the adhan
    val alertModeVibrate: String                // alert mode: "Vibrate only"
    val alertModeSilent: String                 // alert mode: "Silent notification"
    val alertModeOff: String                    // alert mode: "No alert"
    val alertModesHint: String                  // explains the four modes
    val endAlertTitle: String                   // section title and notification channel: "Before the time ends" (a reminder shortly before a prayer's time runs out)
    val endAlertHint: String                    // gentle reminder with the usual notification sound; end times as on the prayer times page
    val endAlertBefore: String                  // label above the minute choices (10, 15, 20, 30): "Minutes before the end"
    fun endAlertNotice(prayer: String, n: Int): String // notification title: "15 minutes left for Dhuhr"
    fun endAlertBody(t: String): String         // notification text: "Its time ends at 3:12 PM — there is still time to pray." (t is already formatted)
    val muezzinTitle: String                    // section title: "Muezzin"
    val fajrAdhanTitle: String                  // section title: "Fajr adhan"
    val fajrAdhanHint: String                   // the Fajr adhan adds "prayer is better than sleep"
    val fajrSameAsOthers: String                // Fajr option: "Same as the other prayers"
    /** recording names by id (see core/AdhanCatalog.kt) */
    val muezzinNames: Map<String, String>
    val playAdhan: String                       // content description of the play button: "Play adhan"
    val stopAdhan: String                       // stop button and notification action: "Stop"
    val vibrationTitle: String                  // section title: "Vibration pattern"
    /** keys: short double triple long heartbeat pulse wave rise gentle strong knock rapid (core/Adhan.kt VibePattern) */
    val vibeNames: Map<String, String>
    val tryVibration: String                    // button: "Try vibration"
    val adhanStopHint: String                   // Android: how to stop the adhan; silent/vibrate phone mode is followed
    val adhanIosNote: String                    // iOS: 30-second notification sounds, full adhan when the app is open, system vibration
    val recordingSources: String                // section title: "Recording sources"

    // ---------- Qibla ----------
    val qiblaTitle: String
    val noCompass: String
    val facingQibla: String
    fun turnRight(deg: Int): String
    fun turnLeft(deg: Int): String
    val qiblaAngle: String
    fun towards(dir: String): String
    /** 8 compass directions starting at North, clockwise */
    val directions: List<String>
    val location: String
    val distanceToKaaba: String
    val phoneHeading: String
    val compassLowAccuracy: String
    val qiblaTip: String

    // ---------- Nearby mosques ----------
    val mosquesTitle: String                    // page title: "Nearby Mosques"
    val mosquesSubtitle: String                 // under the title: "The closest mosques to where you are"
    val mosque: String                          // a mosque with no name on the map; also the maps search word: "Mosque"
    val unitM: String                           // metres: "m"
    val mosquesLoading: String                  // "Looking for mosques near you…"
    val mosquesEmpty: String                    // "No mosques found nearby"
    val mosquesEmptyHint: String                // they may not be on the map yet; try your maps app
    val mosquesError: String                    // "Couldn't load mosques"
    val mosquesErrorHint: String                // check your internet connection and try again
    val mosquesLocationFailed: String           // the current location could not be found; check location services
    val mosquesNeedLocation: String             // allow location to see mosques near you, or choose your city on the Prayer Times page
    fun mosquesNearSaved(place: String): String // "Showing mosques near Riyadh, the location saved in the app."
    val openInMaps: String                      // button: search for mosques in the maps app
    val mosqueDirections: String                // accessibility action on a mosque: "Directions to the mosque"
    val appleMaps: String                       // "Apple Maps"
    val googleMaps: String                      // "Google Maps"
    val osmAttribution: String                  // "© OpenStreetMap contributors" (required by the OSM licence)
    val mosquesPrivacyOsm: String               // Android: the approximate location (about 100 m) is sent to OpenStreetMap, with no identifier
    val mosquesPrivacyApple: String             // iPhone: the location is sent to Apple Maps, as in the Maps app; Mizan doesn't keep it
    val mosquesMap: String                      // accessibility label of the map: "Map of nearby mosques"

    // ---------- Tasbih ----------
    val tasbihTitle: String
    val tasbihSubtitle: String
    val modeFree: String
    val modeAfterPrayer: String
    fun ofGoal(n: Int): String                  // "of 33"
    val nextDhikr: String
    val completedHundred: String
    fun completedN(n: Int): String
    val reset: String
    val undo: String
    val chooseDhikr: String
    val targetCount: String
    val yourStats: String
    val roundsDone: String
    val todayCount: String
    val totalCount: String
    /** 9 short labels for the adhkar (same order as the Arabic texts): Subhan Allah … salawat */
    val dhikrLabels: List<String>
    /** 9 meanings shown under the Arabic text; Arabic leaves them empty */
    val dhikrMeanings: List<String>
    /** meaning of "La ilaha illa Allah wahdahu la sharika lah ..."; empty in Arabic */
    val tamamMeaning: String
    val tapToCount: String

    // ---------- Zakat ----------
    val zakatTitle: String
    val zakatSubtitle: String
    val partCash: String
    val partReceivables: String
    val partGold: String
    val partSilver: String
    val partStocks: String
    val partTrade: String
    val enterGoldPrice: String
    val enterSilverPrice: String
    val nisabReached: String
    val belowNisab: String
    val enterAssets: String
    val zakatDue: String
    val totalAssets: String
    val deductedDebts: String
    val netBase: String
    val nisabValue: String
    val approxEquals: String
    fun goldGrams24(g: String): String
    val shareResult: String
    fun zakatShareText(zakat: String, base: String): String
    val settingsAndPrices: String
    val currency: String
    val nisabBasis: String
    val nisabGold: String
    val nisabSilver: String
    val goldPrice24: String
    val goldPriceHint: String
    val silverPrice: String
    val cashSection: String
    val cashInHand: String
    val bankBalances: String
    val receivablesField: String
    val otherMoney: String
    val goldSilverSection: String
    fun goldKarat(k: Int): String
    val pureSilver: String
    val includeJewelry: String
    val jewelryField: String
    val jewelryHint: String
    val investSection: String
    val stocksTrade: String
    val stocksLong: String
    val tradeGoods: String
    val deductSection: String
    val debtsField: String
    val debtsHint: String
    val breakdownTitle: String
    val zakatNote: String

    // ---------- Zakat al-Fitr ----------
    val fitrTitle: String
    val fitrSubtitle: String
    val foodAmountDue: String
    val totalCashValue: String
    fun forPeople(n: Int): String               // "for 3 people"
    val peopleCount: String
    val modeFood: String
    val modeMoney: String
    val foodType: String
    /** keys: rice riceSafe wheat dates barley other */
    val foods: Map<String, String>
    fun approxKg(kg: String): String            // "about 2.5 kg"
    val saWeight: String
    val kgPrice: String
    val kgPriceHint: String
    val saPerPerson: String
    val approxCost: String
    val valuePerPerson: String
    val valuePerPersonHint: String
    val valueNote: String
    val fitrTimingNote: String

    // ---------- Fidya & Kaffarah ----------
    val fidyaTitle: String
    val fidyaSubtitle: String
    val tabFidya: String
    val tabOath: String
    val tabIntercourse: String
    val fidyaResult: String
    fun fidyaSub(days: Int): String
    val fidyaNote: String
    val oathResult: String
    fun oathSub(oaths: Int): String
    val oathAlternative: String
    fun fastDays(n: Int): String
    val oathNote: String
    val intercourseResult: String
    val intercourseSub: String
    val ifStartToday: String
    val twoMonthsDuration: String
    val intercourseNote: String
    val daysField: String
    val oathsField: String
    val feedMeasure: String
    val muddOption: String
    val halfSaOption: String
    val poorCount: String
    val approxValue: String

    // ---------- Fasting tracker ----------
    val fastingTitle: String                     // tool page title: "Fasting"
    val fastingSubtitle: String                  // Ramadan, make-up days and voluntary fasts
    val fastingNow: String                       // badge on today's card: "You're fasting today"
    val fastingVoluntaryToday: String            // switch: "Voluntary fast today" (logs today)
    val fastingTodayHint: String                 // under the switch: turn it on to see the suhoor and iftar countdowns
    val fastingForbiddenToday: String            // today is Eid or a day of Tashreeq: no fasting (factual)
    val fastingFasted: String                    // Ramadan day state and tile label: "Fasted"
    val fastingMissed: String                    // "Missed" (added to the make-up days)
    val fastingUnmarked: String                  // "Not marked"
    val fastingRamadanHint: String               // tap: fasted, again: missed, again: clear; missed days add to make-up days
    val fastingQadaTitle: String                 // section title: "Make-up days (qada)"
    val fastingQadaOwed: String                  // big number label: "Days to make up"
    val fastingMadeUp: String                    // button: "I made up a day"
    val fastingHistory: String                   // "History"
    val fastingNothingYet: String                // empty history: "Nothing recorded yet"
    val fastingLogAdded: String                  // history line: "Day added"
    val fastingLogRemoved: String                // history line: "Day removed"
    val fastingLogMadeUp: String                 // history line: "Day made up"
    val fastingLogMissed: String                 // history line: "Missed in Ramadan"
    val fastingSunnahTitle: String               // section title: "Voluntary fasts"
    val fastingUpcoming: String                  // "Coming days" (voluntary fast days)
    /** reasons for a voluntary fast day, keys: arafah tasua ashura shawwal white monday thursday */
    val fastingKinds: Map<String, String>
    val fastingLogged: String                    // label of the number of logged voluntary fasts
    fun fastingShawwal(done: Int): String        // "Six days of Shawwal: 2 of 6"
    val fastingRemind: String                    // switch: "Remind me the evening before"
    fun fastingRemindDesc(time: String): String  // time is formatted: a notification at 9:00 PM before a voluntary fast day
    fun fastingRemindTitle(what: String): String // notification title: "Tomorrow: Monday · White Days"
    val fastingRemindBody: String                // notification text
    val fastingChannel: String                   // Android notification channel: "Fasting reminders"

    // ---------- Prayer log ----------
    val plogTitle: String                        // tool page title: "Prayer Log"
    val plogSubtitle: String                     // the five daily prayers and make-ups
    val plogHint: String                         // under the prayers: tap when prayed, touch and hold for more options
    val plogOnTime: String                       // mark: prayed in its time
    val plogJamaah: String                       // mark: prayed in congregation; also a count label
    val plogLate: String                         // mark: prayed after its time had passed
    val plogMissed: String                       // mark in the menu: missed (gentle, factual)
    val plogToQada: String                       // shown under a prayer marked missed: it is on the make-up list
    val plogExcused: String                      // mark: excused (for example during menses)
    val plogClear: String                        // menu: remove the mark
    val plogUnmarked: String                     // nothing logged for this prayer yet (screen reader)
    val plogNotYet: String                       // this prayer's time has not begun (screen reader)
    val plogOptions: String                      // button that opens the marks menu (screen reader)
    val plogToday: String                        // "Today's prayers" (followed by 3/5)
    fun plogOf(done: Int): String                // "3 of 5"
    val plogDayFull: String                      // all five prayers of the day are done
    val plogDayExcused: String                   // a day marked excused
    val plogExcuseDay: String                    // discreet button: mark this day excused
    val plogExcuseUndo: String                   // discreet button: remove the excuse from this day
    val plogExcuseDesc: String                   // what an excused day means in the app: not counted, does not break the run of full days
    val plogProgress: String                     // section title: "Progress"
    val plogWeek: String                         // segment: "Last 7 days" (the other one is monthLabel)
    val plogPartial: String                      // legend: some of the day's prayers
    val plogRate: String                         // label under the percentage of prayers done
    val plogStreak: String                       // label under a number: full days in a row
    val plogEmptyTitle: String                   // empty log: "Start with one prayer"
    val plogEmptyBody: String                    // empty log: how to begin, and that the log is private
    val plogProgressEmpty: String                // progress section before anything is logged
    val plogQadaTitle: String                    // section title: make-up prayers (qada)
    val plogQadaLeft: String                     // big number label: prayers left to make up
    val plogQadaAuto: String                     // a prayer marked missed is added here automatically
    val plogQadaDone: String                     // small button: "I made one up"
    fun plogQadaPlan(days: String): String       // one of each prayer a day finishes in this many days; days is formatted (daysCount), so end with it after a colon

    // ---------- Hijri converter ----------
    val hijriTitle: String
    val hijriSubtitle: String
    val correspondingHijri: String
    val correspondingGreg: String
    val enterGregYear: String
    val enterHijriYear: String
    val gregToHijri: String
    val hijriToGreg: String
    val todayDate: String
    val prevMonth: String
    val nextMonth: String
    val calendarHint: String
    val moonNote: String

    // ---------- Age ----------
    val ageTitle: String
    val ageSubtitle: String
    val ageGregorian: String
    fun ymd(y: Int, m: Int, d: Int): String     // "30 years 2 months 5 days"
    fun inHijri(age: String): String            // "Hijri: …"
    val birthGreg: String
    val birthHijri: String
    val birthWeekday: String
    val nextBirthday: String
    val birthdayToday: String
    val tileDays: String                        // label under a big number: "days"
    val tileWeeks: String
    val tileHours: String
    val yourAge: String
    val birthAfterToday: String
    val enterBirth: String
    val birthDate: String
    val gregorian: String
    val hijri: String

    // ---------- Islamic events ----------
    val eventsTitle: String
    val eventsSubtitle: String
    /** keys: ramadan lastTen eidFitr shawwal dhulHijjah arafah eidAdha newYear ashura */
    val events: Map<String, Named>
    val unitDays: String                        // countdown tile labels
    val unitHours: String
    val unitMinutes: String
    val unitSeconds: String
    val eventsNote: String

    // ---------- Inheritance ----------
    val inhTitle: String
    val inhSubtitle: String
    val aslLabel: String
    val awlCase: String
    val raddCase: String
    val adilCase: String
    fun tashihFrom(n: Long): String
    val sharesTitle: String
    fun blockedBy(by: String): String
    fun perPerson(v: String): String
    val shareDivision: String
    fun divisionShareText(list: String): String
    val listSeparator: String                   // "، " / ", "
    val addHeirs: String
    val deceasedAndEstate: String
    val deceasedMale: String
    val deceasedFemale: String
    val estateTotal: String
    val funeralCosts: String
    val deceasedDebts: String
    val bequest: String
    val bequestHint: String
    val netEstate: String
    val bequestCapped: String
    val newCase: String
    val inhDisclaimer: String
    /** heir names by Inheritance.HEIRS key */
    val heirs: Map<String, String>
    /** keys: spouses ascendants descendants siblings distant */
    val heirGroups: Map<String, String>
    /** names for Inheritance.BLOCKERS keys (other blockers are heir keys) */
    val blockers: Map<String, String>
    fun shareType(t: ShareType, radd: Boolean): String
    fun inhNote(n: InhNote): String
    /** display name of a blocker / winning heir key */
    fun nameOf(key: String): String = blockers[key] ?: heirs[key] ?: key

    // ---------- Quran ----------
    val tabQuran: String                // short tab label: "Quran"
    val quranTitle: String              // "The Holy Quran"
    val quranSubtitle: String           // "Tap any ayah to read its tafsir"
    val surahsTab: String               // "Surahs"
    val juzTab: String                  // "Juz"
    val bookmarksTab: String            // "Saved"
    val continueReading: String         // "Continue reading"
    val startReading: String            // "Start reading"
    val meccan: String                  // "Meccan"
    val medinan: String                 // "Medinan"
    /** number of ayahs, with plural: "7 ayahs", "1 ayah" */
    fun ayahCount(n: Int): String
    /** "Juz 30" */
    fun juzName(n: Int): String
    /** page of the Madinah Mushaf: "Page 604" */
    fun pageName(n: Int): String
    /** one ayah: "Al-Baqarah · Ayah 255" */
    fun surahAyah(surah: String, ayah: Int): String
    /** the 114 surah names in this language, in order (Al-Fatihah … An-Nas) */
    val surahNames: List<String>
    val searchQuranHint: String         // "Search a surah, or words in the ayahs…"
    val searchQuranGroup: String        // search result group: "Surahs"
    val searchAyahsGroup: String        // search result group: "Ayahs"
    val searchTheQuran: String          // Android app-icon shortcut (long-press menu, launcher search): "Search the Quran"
    val mushafView: String              // "Mushaf view"
    val ayahView: String                // "Ayah by ayah"
    val textLarger: String              // "Larger text"
    val textSmaller: String             // "Smaller text"
    val tafsirTitle: String             // "Tafsir"
    val tafsirMuyassar: String          // name of the Arabic tafsir: "Tafsir al-Muyassar"
    val tafsirJalalayn: String          // name of the Arabic tafsir: "Tafsir al-Jalalayn"
    val translationOfMeanings: String   // "Translation of the meanings"
    val bookmarkAyah: String            // "Save ayah"
    val removeBookmark: String          // "Remove from saved"
    val copy: String                    // "Copy"
    val copied: String                  // "Copied ✓"
    val prevAyah: String                // "Previous ayah"
    val nextAyah: String                // "Next ayah"
    val prevSurah: String               // "Previous surah"
    val nextSurah: String               // "Next surah"
    val noBookmarks: String             // "No saved ayahs yet. Open an ayah and tap the bookmark to save it."
    val noteAction: String             // ayah action and the note's name on a button: write a personal reflection on the ayah: "Reflect"
    val myNotes: String                // screen and guide card: the user's own reflections on ayahs: "My reflections"
    val myNotesSub: String             // subtitle of that screen: what the user pondered in the ayahs, private to them
    val notePlaceholder: String        // empty text field in the editor: "What did you reflect on in this ayah?"
    val noteSaving: String             // autosave state while typing: "Saving…"
    val noteSaved: String              // autosave state: "Saved"
    val noteFull: String               // the storage for reflections is full: shorten the text or delete an earlier one
    val noteDeleteQ: String            // confirmation title: "Delete this reflection?"
    val noteDeleteBody: String         // confirmation text: it can't be recovered
    val noteDeleted: String            // toast: "Reflection deleted"
    /** note colour tags in NoteColor order: no colour, green, blue, rose, violet */
    val noteColors: List<String>
    val noteColorLabel: String         // label of the colour tags: "Color"
    val noteShareLabel: String         // in shared text, above what the user wrote (a personal reflection, not tafsir): "My reflection:"
    val noteSearchHint: String         // search field: "Search your reflections"
    val noteSortRecent: String         // sort option: "Most recent"
    val noteSortMushaf: String         // sort option: "Mushaf order"
    val noteAllColors: String          // colour filter: "All"
    val noteEmpty: String              // nothing written yet: "No reflections yet"
    val noteEmptyHint: String          // how to write one: long-press an ayah and choose noteAction (quote its exact text)
    val noteNoMatch: String            // search or filter found nothing: "No matching reflections"
    val noteEdit: String               // accessibility: "Edit reflection"
    val noteOnAyah: String             // read by screen readers on an ayah with a note: "You wrote a reflection on this ayah"
    val savedAyahs: String             // heading in the Saved tab above the bookmarked ayahs: "Saved ayahs"
    val quranLoading: String            // "Opening the Mushaf…"
    /** "Hizb 9" */
    fun hizbName(n: Int): String
    val khatmaTitle: String             // "My khatma"
    val khatmaPlanLabel: String         // "Finish in"
    fun planDays(days: Int): String     // chip: "30 days"; 0 = no deadline
    fun pagesRead(read: Int, total: Int): String   // "120 / 604 pages"
    val todayPortion: String            // "Today's portion"
    fun streakDays(n: Int): String      // "Streak: 5 days"
    fun daysLeftLabel(n: Int): String   // "Days left: 12"
    val portionDone: String             // "Today's portion done ✓"
    val khatmaDone: String              // "Khatma complete ✓ May Allah accept it"
    val newKhatma: String               // "Start a new khatma"
    fun khatmasCompleted(n: Int): String // "Completed khatmas: 2"
    val continuePortion: String         // "Continue my portion"
    val pagesTab: String                // Quran index tab next to Surahs and Juz: "Pages" (choose a page of the Madinah Mushaf)
    val goToPage: String                // reader top-bar button and page-picker title: "Go to page"
    val openPage: String                // page picker button in the Quran index: "Open page"
    val goButton: String                // page picker button in the reader: "Go"
    val lastReadChip: String            // page picker chip to the page read last: "Last read"
    val prevPage: String                // page picker − button (screen reader): "Previous page"
    val nextPage: String                // page picker + button (screen reader): "Next page"
    val typePageHint: String            // tapping the big page number lets you type it: "Type a page number"
    fun pageSpan(from: Int, to: Int): String  // juz grid in the page picker: "Pages 1–21"
    val ayahOfDay: String               // "Ayah of the day" (home-screen widget)
    val focusMode: String               // "Focus mode" (Quran reading without the header)
    val exitFocus: String               // "Exit focus mode"
    val silenceTitle: String            // "Silence notifications while reading?"
    val silenceBody: String             // Do Not Disturb explanation, Android asks once
    val allow: String                   // "Allow"
    val notNow: String                  // "Not now"
    val tafsirLibrary: String           // "Tafsir library"
    val tafsirLibrarySub: String        // "Download tafsirs and choose which ones appear when you tap an ayah"
    val onDevice: String                // "On this device"
    val availableDownloads: String      // "Available to download"
    val download: String                // "Download"
    fun downloadingPct(pct: Int): String // "Downloading… 42%"
    val cancel: String                  // "Cancel"
    val delete: String                  // "Delete"
    fun deleteTafsirQ(name: String): String // "Delete “X” from this device?"
    val showInTafsir: String            // "Show in tafsir" (switch)
    val builtIn: String                 // "Built in" (bundled with the app)
    fun sizeMb(mb: String): String      // "≈ 9.8 MB"
    val downloadFailed: String          // "Download failed. Check your internet connection."
    val retry: String                   // "Try again"
    val moreTafsirs: String             // "More tafsirs" (chip in the tafsir sheet)
    val tafsirLibraryNote: String       // source credit + internet only for downloads
    // ---------- Downloads (Settings): content downloaded from the Mizan website ----------
    val downloadsTitle: String         // Settings row and screen title: "Downloads"
    val downloadsSub: String           // translations, hadith and adhkar in other languages, adhan recordings and Mushaf pages
    fun downloadsUsed(size: String): String // "{size} downloaded on this device" (size like "12.3 MB")
    val downloadsNone: String          // "Nothing downloaded yet"
    val downloadsNote: String          // downloaded from the Mizan website, then offline; the app language's content downloads by itself; deleted items stay deleted
    val dlTranslations: String         // Downloads section: "Quran translations and tafsirs"
    val dlHadith: String               // Downloads section: "Hadith of the day translations"
    val dlAdhkar: String               // Downloads section: "Adhkar translations"
    val dlAdhan: String                // Downloads section: "Adhan recordings"
    val dlMushaf: String               // Downloads row: "Mushaf pages" (downloaded page fonts)
    val deletePages: String            // button: "Delete downloaded pages"
    val deletePagesQ: String           // dialog: delete the downloaded Mushaf pages? They download again when opened
    fun downloadSized(mb: String): String // button: "Download (1.4 MB)"
    val translationMissing: String     // the translation of the meanings in your language is not on this device yet
    val hadithMissing: String          // the hadith translation in your language is not on this device yet
    fun ayahRange(from: Int, to: Int): String // "Commentary on ayahs 8–10"
    val recitation: String              // "Recitation" (audio sheet title)
    val reciter: String                 // "Reciter"
    val playRecitation: String          // "Play recitation"
    val pauseRecitation: String         // "Pause"
    val stopRecitation: String          // "Stop recitation"
    val repeatAyah: String              // "Repeat each ayah"
    val listenFromHere: String          // "Listen from this ayah" (tafsir sheet)
    val listen: String                  // "Listen" (ayah actions bar)
    val save: String                    // "Save" (bookmark an ayah)
    val saved: String                   // "Saved"
    val ayahActionsHint: String         // first-time hint for the long-press ayah bar
    val audioNote: String               // streaming source + offline cache
    val audioError: String              // "Couldn't play the recitation. Check your internet connection."
    val hifzMode: String                // "Memorization" (hide ayahs)
    val revealNext: String              // "Reveal next" (ayah)
    val hideAll: String                 // "Hide all"
    val hifzHint: String                // "Recite from memory, then tap a hidden ayah to check it."
    val displayTitle: String            // "Display" (page color, brightness, text size)
    val pageColor: String               // "Page color"
    val toneAuto: String                // "Auto" (follows app theme)
    val toneSepia: String               // "Sepia"
    val toneNight: String               // "Night"
    val toneDepth: String               // "3D": الكلمات بارزة فوق الورقة تتحرك مع ميل الجهاز
    val toneDepthNight: String          // "3D Night": ثلاثي الأبعاد على ورق ليلي
    val brightness: String              // "Brightness"
    val brightnessSystem: String        // "Device brightness" (switch)
    val textSizeLabel: String           // "Text size"
    val continueFocus: String           // "Continue in focus mode"
    val smartPresets: String            // "Smart presets"
    val presetListen: String            // "Listen"
    val presetMemorize: String          // "Memorize"
    val presetReview: String            // "Review"
    val smartHint: String               // explains the Memorize and Review presets
    val range: String                   // "Range" (which ayahs to recite)
    val rangeContinue: String           // "Keep going"
    val rangePage: String               // "This page"
    val rangeSurah: String              // "This surah"
    val rangeCustom: String             // "Custom"
    val fromAyah: String                // "From"
    val toAyah: String                  // "To"
    val repeatRange: String             // "Repeat the range"
    val pauseAfter: String              // "Pause after each ayah" (time to repeat it)
    val off: String                     // "Off"
    val pauseAyahLength: String         // "Ayah length" (pause as long as the ayah)
    fun seconds(n: Int): String         // "2 s"
    val speed: String                   // "Speed"
    val sleepTimer: String              // "Sleep timer"
    fun minutes(n: Int): String         // "15 min"
    val evidenceTitle: String           // section title
    val evidenceSub: String             // subtitle
    val proofQuran: String              // kind label
    val proofHadith: String             // kind label
    val proofConsensus: String          // kind label
    val proofScholars: String           // kind label
    val zakatTypesTitle: String         // hub title
    val zakatTypesSub: String           // hub subtitle
    val zkMoneyName: String             // type
    val zkMoneyDesc: String             // type desc
    val zkTradeName: String             // type
    val zkTradeDesc: String             // type desc
    val zkLivestockName: String         // type
    val zkLivestockDesc: String         // type desc
    val zkCropsName: String             // type
    val zkCropsDesc: String             // type desc
    val zkMineralsName: String          // type
    val zkMineralsDesc: String          // type desc
    val zkCombinedNote: String          // note
    val camels: String                  // label
    val cattle: String                  // label
    val sheepGoats: String              // label
    val unitHead: String                // unit for animals
    val livestockDue: String            // result title
    val nothingDue: String              // result
    fun livestockNisab(n: Int): String  // "Nisab: 40"
    val grazingCondition: String        // checkbox
    val yearCondition: String           // checkbox
    val conditionsNotMet: String        // note
    fun livestockKind(kind: String): String  // animal due by key: shah bintMakhad bintLabun hiqqah jadhaah tabi musinnah
    val cropsWeight: String             // field
    val irrigation: String              // label
    val irrRain: String                 // option
    val irrIrrigated: String            // option
    val irrMixed: String                // option
    val cropsDue: String                // result title
    fun cropsNisab(kg: String): String  // "Nisab: about 612 kg"
    val zkRate: String                  // label
    val rikazValue: String              // field
    val mineralValue: String            // field
    val mineralsDue: String             // result title
    val obSkip: String                  // onboarding
    val obNext: String                  // onboarding
    val obStart: String                 // onboarding
    val obLocationTitle: String         // onboarding: last page asks for the location ("Where are you?")
    val obLocationBody: String          // why the location is needed; it stays on the device
    val obHelloTitle: String            // greeting on the first setup step: "Assalamu alaikum"
    val obHelloBody: String             // welcome; set Mizan up together in a few quick steps, starting with the language
    val obTodayTimes: String            // title of the live preview card: "Today's prayer times"
    val obAdhanTitle: String            // setup step title: "Hear the adhan"
    val obAdhanBody: String             // an alert as each prayer time begins, in the voice you like
    val obMoreVoices: String            // more voices are in Settings › Adhan & alerts
    val obStyleTitle: String            // setup step title and summary row: "Your style"
    val obStyleBody: String             // choose how Mizan looks; the screen changes as you tap
    val obTryTitle: String              // setup step title: "Try it" (a tiny tasbih)
    val obTryBody: String               // tap the bead three times, saying "SubhanAllah" with each tap
    val obTryDone: String               // after the third tap: well done, the full tasbih is in Tools
    val obBead: String                  // accessibility label of the bead: "Tasbih bead"
    val obDoneTitle: String             // last setup step: "You're all set"
    val obDoneBody: String              // everything is saved; change it or open the app guide from Settings anytime
    val obCity: String                  // summary row: "City"
    val obNotSet: String                // summary value when no city was chosen: "Not set yet"
    val obOn: String                    // summary value: adhan alerts "On"
    val obOff: String                   // summary value: adhan alerts "Off"
    fun obStep(n: Int, total: Int): String  // setup progress, read by screen readers: "Step 2 of 6"
    val locationNeeded: String          // banner on Home/Prayer while no location has been chosen
    val appGuide: String                // settings row
    val appGuideSub: String             // settings row subtitle
    // ---------- App guide: the feature tour opened from Settings ----------
    fun guideProgress(done: Int, total: Int): String // progress line in the app guide: "Tried 3 of 19" (features opened from the guide, of all of them)
    val guideTry: String               // card button that opens the feature from the app guide: "Try it"
    val guideTried: String             // state of a card already opened from the guide, read by screen readers: "Tried"
    val guideNew: String               // small badge on the newest features: "New"
    val guideWhatsNew: String          // card at the top of the guide listing the newest features: "What's new in Mizan"
    val guideSecWorship: String        // guide section: "Worship"
    val guideSecQuran: String          // guide section: "Quran"
    val guideSecTools: String          // guide section: "Adhkar & tools"
    val guideSecMore: String           // guide section: "More"
    val guideGotIt: String             // closes a how-to sheet in the guide: "Got it"
    val guideEndDesc: String           // guide card under endAlertTitle: a gentle reminder minutes before a prayer's time runs out
    val guideMushafTitle: String       // guide card: "Madinah Mushaf"
    val guideMushafDesc: String        // the printed Mushaf pages, with page colours and a 3D view
    val guidePageDesc: String          // guide card under goToPage: pick a page in the Pages tab and watch the Mushaf turn to it
    val guideTafsirDesc: String        // guide card under tafsirLibrary: tafsirs and translations in many languages, downloaded once, offline
    val guideKhatmaTitle: String       // guide card: "Khatma & daily wird"
    val guideKhatmaDesc: String        // a khatma plan splits the Quran into a daily portion and tracks the streak
    val guideMemorizeTitle: String     // guide card: "Memorization mode"
    val guideMemorizeDesc: String      // ayahs are hidden to recite from memory; tap one to check it
    val guideNotesDesc: String         // guide card under myNotes: write what you ponder in an ayah, in a color you choose, and return to it
    val guideHadithTitle: String       // guide card: "Hadith of the day"
    val guideHadithDesc: String        // an authentic hadith every day with its explanation and lessons
    val guideCalcTitle: String         // guide card: "Zakat, inheritance & calculators"
    val guideCalcDesc: String          // zakat of every kind, inheritance, fidya and expiation, each ruling with its evidence
    val guideWidgetsTitle: String      // Android guide card: "Home Screen widgets"
    val guideWidgetsDesc: String       // Android: the next prayer, today's times, adhkar and the ayah of the day on the Home Screen
    val guideWidgetsIosTitle: String   // iPhone guide card: "Widgets, Lock Screen & Watch"
    val guideWidgetsIosDesc: String    // iPhone: Home and Lock Screen widgets, the countdown in Live Activities, and Mizan on Apple Watch
    val guideSpotlightTitle: String    // iPhone guide card: "Search from iPhone Search"
    val guideSpotlightDesc: String     // iPhone: type a surah or ayah in iPhone Search and open it in Mizan
    val guideShortcutsTitle: String    // Android guide card: "App icon shortcuts"
    val guideShortcutsDesc: String     // Android: touch and hold the Mizan icon for the qibla, tasbih or continue reading
    val guideBackupDesc: String        // Android only: save a backup file; Mizan also backs up to the Google account automatically
    val guideBackupIosDesc: String     // iPhone: save a backup file and sync across devices with iCloud
    val guideShareTitle: String        // guide card: "Share an ayah as a story"
    val guideShareDesc: String         // an elegant story-sized image of any ayah, with the meaning in your language
    val guideWidgetSteps: List<String> // Android how-to sheet: 3 steps to add a Home Screen widget
    val guideWidgetIosSteps: List<String> // iPhone how-to sheet: 3 steps to add Home Screen and Lock Screen widgets
    val guideSpotlightSteps: List<String> // iPhone how-to sheet: 3 steps to find a surah from iPhone Search
    val guideShortcutSteps: List<String> // Android how-to sheet: 3 steps to use the app icon shortcuts
    val guideShareSteps: List<String>  // how-to sheet: 3 steps to share an ayah as a story image
    /** About: where the Quran text, tafsir, translations and font come from. Keep the two URLs exactly. */
    val quranSources: String

    // ---------- Settings ----------
    val settingsTitle: String
    val appearance: String
    val themeAuto: String
    val themeLight: String
    val themeDark: String
    val appColor: String
    /** أسماء ألوان التطبيق بترتيب Accent */
    val accentNames: List<String>
    val language: String
    val deviceLanguage: String
    val use24h: String
    val use24hDesc: String
    val exactAlarm: String
    val exactAlarmDesc: String
    val about: String
    val aboutName: String
    // ---------- Adhkar ----------
    val adhkarNow: String              // badge on the section suggested for this time of day: "Now"
    val dhikrEvidence: String          // button + sheet title: "Evidence"
    val dhikrSource: String            // "Source" (book and hadith number)
    val dhikrGrade: String             // "Grade" of the hadith
    val dhikrNarrator: String          // "Narrator"
    val dhikrVirtue: String            // "Virtue"
    val dhikrQuranRef: String          // "From the Holy Quran"
    val dhikrDone: String              // shown when a section is completed
    val dhikrTapHint: String           // tap to count, tap Evidence for the source
    fun dhikrTimes(n: Int): String     // "3 times" (repeat count)
    fun dhikrItems(n: Int): String     // "24 adhkar" (section size)
    // ---------- Kids' Corner (title and description: tools["kids"]) ----------
    val kidsSurahs: String             // section: "Short surahs"
    val kidsSurahsSub: String          // "Read, listen and repeat after the reciter"
    val kidsNames: String              // section: "Names of Allah"
    val kidsNamesSub: String           // swipe through the names, each with an ayah where it appears
    val kidsDuas: String               // section: "Everyday duas"
    val kidsDuasSub: String            // short duas for eating, sleeping, going out and more
    val kidsStars: String              // section: "Star chart"
    val kidsStarsSub: String           // a parent taps a surah once the child has memorized it
    fun kidsStarCount(n: Int): String  // "7 stars"
    val kidsMarkMemorized: String      // button for the parent: "Memorized? Give a star"
    val kidsMemorized: String          // the surah has its star: "Memorized"
    val kidsRepeatAfterMe: String      // play button and card title: "Repeat after me"
    val kidsListen: String             // while the reciter recites the ayah: "Listen…"
    val kidsYourTurn: String           // the pause after it, for the child to repeat: "Your turn! Say the ayah"
    val kidsWellDone: String           // celebration when a surah is finished or memorized
    val kidsTapAyah: String            // hint: "Tap an ayah to start from it"
    val kidsPrevName: String           // accessibility: "Previous name"
    val kidsNextName: String           // accessibility: "Next name"
    val moreLanguages: String          // section in the language sheet: "Download more languages"
    val langPackHint: String           // languages come from the Mizan website, then work offline with their Quran translation
    val update: String                 // button: "Update"
    fun version(v: String): String
    val aboutText: String
    val privacy: String
    val privacyText: String
    val disclaimer: String
    // ---------- Backup & sync (Settings) ----------
    val backupTitle: String            // Settings group: "Backup & Sync"
    val backupSave: String             // row: "Save backup"
    val backupSaveSub: String          // a file with your settings, saved ayahs, khatma and tasbih
    val backupRestore: String          // row: "Restore from backup"
    val backupRestoreSub: String       // from a file Mizan saved on this or another device
    val backupConfirmTitle: String     // dialog title: "Restore this backup?"
    fun backupConfirmBody(date: String): String // the backup from {date} replaces the current data on this device
    val backupRestoreAction: String    // dialog button: "Restore"
    val backupSaved: String            // message: "Backup saved"
    val backupSaveFailed: String       // message: the backup could not be saved
    val backupRestored: String         // message: your data has been restored
    val backupRestoreFailed: String    // message: restoring failed, try again
    val backupReadFailed: String       // message: the chosen file could not be opened
    val backupInvalid: String          // message: the file is not a Mizan backup
    val backupTooNew: String           // message: the backup is from a newer Mizan; update the app
    val backupAutoNote: String         // Android only: Android also backs up to the Google account and restores on a new phone
    val backupPrivacyNote: String      // the backup is the user's own file: no passwords, never sent to our servers
    val icloudSync: String             // iPhone switch: "Sync with iCloud"
    val icloudSyncSub: String          // the same data on devices signed in to the same Apple Account
    fun icloudLastSync(time: String): String // "Last synced: {time}"
    val icloudUnavailable: String      // message: iCloud could not be reached
    val icloudOfferTitle: String       // dialog title: iCloud has data from another device
    fun icloudOfferBody(date: String): String // saved on {date}: restore it here, or keep this device's data and save it to iCloud?
    val icloudKeepLocal: String        // dialog button: keep this device's data
    // ---------- Store, sharing, permissions ----------
    val rateApp: String                // Settings row: "Rate Mizan"
    val rateAppSub: String             // a review helps others find the app
    val shareApp: String               // Settings row: "Share Mizan"
    val shareAppSub: String            // send the app to family and friends
    fun shareAppText(link: String): String  // share-sheet text: one line about the app, then the store link
    val licenses: String               // About row: "Sources and licences"
    val licensesSub: String            // Quran text, tafsirs, recitations, adhan recordings and the font
    val openSettings: String           // button: open the system Settings app for Mizan
    val locationOffTitle: String       // dialog title when location permission is denied
    val locationOffBody: String        // allow it in Settings, or choose the city from the list
    val notifyOffTitle: String         // dialog title when notification permission is denied
    val notifyOffBody: String          // allow it in Settings to receive adhan alerts
    val clear: String                  // icon button: clear the search field
    val close: String                  // icon button: close
    // ---------- iPhone: Lock Screen and Dynamic Island ----------
    val liveCountdown: String          // Adhan & alerts switch: "Live countdown on the Lock Screen"
    val liveCountdownDesc: String      // leaving the app less than 3 hours before a prayer shows its countdown on the Lock Screen and in the Dynamic Island
    val liveActivitiesOff: String      // Live Activities are turned off for Mizan in the iPhone Settings app
}
