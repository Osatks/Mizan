package com.osatks.mizan.i18n

import com.osatks.mizan.i18n.pack.Template
import com.osatks.mizan.core.InhNote
import com.osatks.mizan.core.ShareType

private fun en(n: Long, one: String, many: String) = if (n == 1L) "1 $one" else "$n $many"

object En : Strings {
    // ---------- General ----------
    override val appName = "Mizan"
    override val appTagline = "Muslim tools"
    override val tabHome = "Home"
    override val tabPrayer = "Prayer"
    override val tabQibla = "Qibla"
    override val tabTasbih = "Tasbih"
    override val tabSettings = "Settings"
    override val back = "Back"
    override val share = "Share"
    override val shareSignature = "— Mizan app"
    override val today = "Today"
    override val tomorrow = "Tomorrow"
    override fun inDays(n: Long) = "in " + en(n, "day", "days")
    override fun daysCount(n: Long) = en(n, "day", "days")
    override val decrease = "Decrease"
    override val increase = "Increase"
    override val noLimit = "No limit"
    override val noResults = "No results"
    override val unitGram = "g"
    override val unitKg = "kg"
    override val unitKm = "km"
    override val am = "AM"
    override val pm = "PM"

    // ---------- Calendar ----------
    override val hijriMonths = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Jumada al-Ula", "Jumada al-Akhirah",
        "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )
    override val gregMonths = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    override val weekdays = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    override val weekdaysShort = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    override fun hijriDate(d: Int, m: Int, y: Int) = "$d ${hijriMonths[m - 1]} $y AH"
    override fun gregDate(d: Int, m: Int, y: Int) = "$d ${gregMonths[m - 1]} $y"
    override fun hijriMonthTitle(m: Int, y: Int) = "${hijriMonths[m - 1]} $y AH"
    override val hijriYearSuffix = "AH"
    override val gregYearSuffix = "CE"
    override val dayLabel = "Day"
    override val monthLabel = "Month"
    override val yearLabel = "Year"

    // ---------- Home ----------
    override val tools = mapOf(
        "zakat" to Named("Zakat Calculator", "Money, gold and shares with the nisab"),
        "inheritance" to Named("Inheritance Calculator", "Divide an estate by the rules of fara'id"),
        "prayer" to Named("Prayer Times", "Adhan alerts and a live countdown"),
        "qibla" to Named("Qibla Direction", "A compass driven by your phone's sensors"),
        "hijri" to Named("Hijri Date", "Convert dates, Umm al-Qura calendar"),
        "events" to Named("Islamic Events", "Ramadan, the two Eids and Arafah"),
        "tasbih" to Named("Tasbih", "Dhikr counter with ready adhkar"),
        "adhkar" to Named("Adhkar", "Fortress of the Muslim and daily adhkar, with evidence"),
        "fitr" to Named("Zakat al-Fitr", "By the sa' or by value"),
        "age" to Named("Age Calculator", "In Hijri and Gregorian years"),
        "fidya" to Named("Fidya & Kaffarah", "Missed fasts and broken oaths"),
        "mosques" to Named("Nearby Mosques", "The closest mosques, with directions"),
        "fasting" to Named("Fasting tracker", "Ramadan, make-up days and voluntary fasts"),
        "prayerlog" to Named("Prayer Log", "Your five daily prayers and make-ups"),
        "kids" to Named("Kids’ Corner", "Short surahs, Allah’s names, duas and a star chart"),
    )
    override val toolKeywords = mapOf(
        "zakat" to "zakah charity wealth gold silver nisab money savings shares",
        "inheritance" to "inheritance estate heirs faraid will mirath",
        "prayer" to "salah salat adhan azan fajr dhuhr asr maghrib isha namaz",
        "qibla" to "kaaba mecca makkah compass direction",
        "hijri" to "calendar date convert islamic umm al-qura",
        "events" to "ramadan eid arafah ashura holidays",
        "tasbih" to "dhikr zikr counter beads adhkar",
        "adhkar" to "adhkar azkar dhikr dua supplication hisn fortress morning evening sleep ramadan",
        "fitr" to "fitrah fitra sa eid",
        "age" to "birthday birth years",
        "fidya" to "fidyah kaffara expiation oath fasting feeding",
        "mosques" to "mosque mosques masjid masjids nearby near me map directions jamaat congregation",
        "fasting" to "fasting fast sawm siyam ramadan qada makeup make-up sunnah voluntary suhoor iftar arafah ashura shawwal white days monday thursday",
        "prayerlog" to "prayer log tracker salah salat namaz track habit logged qada makeup make-up missed congregation jamaah excused streak",
        "kids" to "kids children child memorize hifz juz amma short surahs names of allah asma husna duas stars learn",
    )
    override val toolsTitle = "Tools"
    override fun nextPrayerIn(city: String) = "Next prayer · $city"
    override val searchHint = "Search tools, cities, adhkar…"

    // ---------- Search ----------
    override val searchTitle = "Search"
    override val searchToolsGroup = "Tools"
    override val searchCitiesGroup = "Cities"
    override val searchPrayersGroup = "Today's prayer times"
    override val searchEventsGroup = "Events"
    override val searchDhikrGroup = "Adhkar"
    override val searchSettingsGroup = "Settings"
    override val searchEmpty = "Search tools, cities, adhkar, events and settings"
    override val setAsMyCity = "Use for prayer times"
    override fun searchNoResults(q: String) = "No results for “${q}”"

    // ---------- Prayer ----------
    override val prayers = mapOf(
        "fajr" to "Fajr", "sunrise" to "Sunrise", "dhuhr" to "Dhuhr",
        "asr" to "Asr", "maghrib" to "Maghrib", "isha" to "Isha"
    )
    override val prayerTitle = "Prayer Times"
    override fun nextPrayerLabel(name: String) = "Next prayer: $name"
    override fun atTime(time: String) = "at $time"
    override val prevDay = "Previous day"
    override val nextDay = "Next day"
    override val monthTable = "Monthly timetable"
    override val hideMonthTable = "Hide timetable"
    override fun monthTableTitle(m: Int, y: Int) = "${gregMonths[m - 1]} $y timetable"
    override val colDay = "Day"
    override val locationAndMethod = "Location & calculation"
    override val useMyLocation = "Use my current location"
    override val locating = "Finding your location…"
    override val orPickCity = "Or choose a city"
    override val pickCity = "Choose a city"
    override val searchCity = "Search for a city"
    override val myLocation = "My location"
    override val calcMethod = "Calculation method"
    override val methods = mapOf(
        "makkah" to "Umm al-Qura (Saudi Arabia)",
        "mwl" to "Muslim World League",
        "egypt" to "Egyptian General Authority of Survey",
        "dubai" to "UAE (Dubai)",
        "kuwait" to "Kuwait",
        "qatar" to "Qatar",
        "jordan" to "Jordan",
        "palestine" to "Palestine (Dar al-Iftaa)",
        "lebanon" to "Lebanon (Dar al-Fatwa)",
        "syria" to "Syria",
        "libya" to "Libya",
        "bahrain" to "Bahrain",
        "brunei" to "Brunei",
        "azerbaijan" to "Caucasian Muslims Board (Azerbaijan)",
        "uzbekistan" to "Muslim Board of Uzbekistan",
        "kazakhstan" to "Spiritual Administration of Muslims of Kazakhstan",
        "tatarstan" to "Spiritual Administration of Muslims of Tatarstan",
        "uk" to "London Unified Timetable (UK)",
        "paris" to "Grand Mosque of Paris",
        "europe" to "Unified European method (Istanbul 2021)",
        "bosnia" to "Islamic Community of Bosnia and Herzegovina",
        "morocco" to "Morocco",
        "algeria" to "Algeria",
        "tunisia" to "Tunisia",
        "karachi" to "University of Islamic Sciences, Karachi",
        "turkey" to "Diyanet (Türkiye)",
        "tehran" to "Institute of Geophysics, University of Tehran",
        "indonesia" to "Ministry of Religious Affairs (Indonesia)",
        "malaysia" to "JAKIM (Malaysia)",
        "singapore" to "MUIS (Singapore)",
        "russia" to "Spiritual Administration of Muslims of Russia",
        "isna" to "North America (ISNA)",
        "france" to "Union of Islamic Organisations of France",
    )
    override val asrMethod = "Asr calculation"
    override val asrStandard = "Majority (Shafi'i, Maliki, Hanbali)"
    override val asrHanafi = "Hanafi"
    override val latLng = "Latitude / longitude"
    override val adhanAlert = "Adhan alert"
    override val adhanAlertDesc = "A notification when each prayer time begins"
    override val timesMayDiffer = "Times may differ by a minute or two from your country's official calendar."
    override fun endsAt(t: String) = "Ends $t"
    override fun iqamaAt(t: String) = "Iqama $t"
    override val iqamaTitle = "Iqama times"
    override val iqamaDesc = "Minutes between the adhan and the iqama at your mosque; 0 hides it."
    override val prayerEndsNote = "Fajr ends at sunrise, Dhuhr when Asr begins, Asr at sunset (delaying it until the sun turns yellow is disliked), Maghrib when the red twilight disappears, and the chosen time of Isha ends at midnight, while its time of necessity lasts until Fajr."
    override val locationFound = "Location found ✓"
    override val locationFailed = "Couldn't get your location. Make sure location services are on."
    override val locationDenied = "Location permission was not granted. Choose your city from the list."
    override val cities = mapOf(
        "makkah" to "Makkah", "madinah" to "Madinah", "riyadh" to "Riyadh", "jeddah" to "Jeddah",
        "dammam" to "Dammam", "abha" to "Abha", "dubai" to "Dubai", "abudhabi" to "Abu Dhabi", "sharjah" to "Sharjah",
        "kuwait" to "Kuwait City", "doha" to "Doha", "manama" to "Manama", "muscat" to "Muscat",
        "cairo" to "Cairo", "alexandria" to "Alexandria", "aswan" to "Aswan", "amman" to "Amman",
        "jerusalem" to "Jerusalem (Al-Quds)", "gaza" to "Gaza", "beirut" to "Beirut", "damascus" to "Damascus", "aleppo" to "Aleppo",
        "baghdad" to "Baghdad", "basra" to "Basra", "erbil" to "Erbil", "sanaa" to "Sana'a", "aden" to "Aden",
        "khartoum" to "Khartoum", "tripoli" to "Tripoli", "benghazi" to "Benghazi", "tunis" to "Tunis",
        "algiers" to "Algiers", "oran" to "Oran", "rabat" to "Rabat", "casablanca" to "Casablanca",
        "marrakesh" to "Marrakesh", "nouakchott" to "Nouakchott", "mogadishu" to "Mogadishu", "djibouti" to "Djibouti",
        "istanbul" to "Istanbul", "ankara" to "Ankara", "karachi" to "Karachi", "lahore" to "Lahore",
        "islamabad" to "Islamabad", "delhi" to "Delhi", "mumbai" to "Mumbai", "hyderabad" to "Hyderabad",
        "dhaka" to "Dhaka", "chittagong" to "Chittagong", "kabul" to "Kabul", "tehran" to "Tehran", "mashhad" to "Mashhad",
        "tashkent" to "Tashkent", "baku" to "Baku", "almaty" to "Almaty", "moscow" to "Moscow", "kazan" to "Kazan",
        "grozny" to "Grozny", "kualalumpur" to "Kuala Lumpur", "penang" to "Penang", "singapore" to "Singapore",
        "brunei" to "Bandar Seri Begawan", "jakarta" to "Jakarta", "surabaya" to "Surabaya", "bandung" to "Bandung",
        "medan" to "Medan", "makassar" to "Makassar", "lagos" to "Lagos", "kano" to "Kano", "dakar" to "Dakar",
        "sarajevo" to "Sarajevo", "london" to "London", "birmingham" to "Birmingham", "paris" to "Paris",
        "marseille" to "Marseille", "lyon" to "Lyon", "brussels" to "Brussels", "amsterdam" to "Amsterdam",
        "berlin" to "Berlin", "hamburg" to "Hamburg", "cologne" to "Cologne", "munich" to "Munich",
        "vienna" to "Vienna", "stockholm" to "Stockholm", "newyork" to "New York", "chicago" to "Chicago",
        "losangeles" to "Los Angeles", "toronto" to "Toronto", "montreal" to "Montreal", "sydney" to "Sydney",
    )
    override val palestine = "Palestine"

    // ---------- Notifications ----------
    override val channelName = "Prayer times"
    override val channelDesc = "An alert when each prayer time begins"
    override fun prayerNowTitle(prayer: String) = "It's time for $prayer"
    override fun prayerNowText(city: String) = "$city — come to prayer"
    // ---------- Adhan & alerts ----------
    override val adhanSettings = "Adhan & alerts"
    override val adhanSettingsSub = "Muezzin, alert for each prayer and vibration"
    override val alertPerPrayer = "Alert for each prayer"
    override val alertModeAdhan = "Adhan"
    override val alertModeVibrate = "Vibrate only"
    override val alertModeSilent = "Silent notification"
    override val alertModeOff = "No alert"
    override val alertModesHint = "Adhan plays the full call to prayer, Vibrate only vibrates without sound, Silent notification shows a notification without sound, and No alert sends nothing for that prayer."
    override val endAlertTitle = "Before the time ends"
    override val endAlertHint = "A gentle reminder, with the usual notification sound, shortly before a prayer's time runs out. Each end time is the one shown on the prayer times page: Fajr at sunrise, Dhuhr when Asr begins, Asr at sunset, Maghrib when the twilight disappears, and Isha at midnight."
    override val endAlertBefore = "Minutes before the end"
    override fun endAlertNotice(prayer: String, n: Int) = "$n minutes left for $prayer"
    override fun endAlertBody(t: String) = "Its time ends at $t — there is still time to pray."
    override val muezzinTitle = "Muezzin"
    override val fajrAdhanTitle = "Fajr adhan"
    override val fajrAdhanHint = "The Fajr adhan adds “As-salatu khayrun min an-nawm” (prayer is better than sleep)."
    override val fajrSameAsOthers = "Same as the other prayers"
    override val muezzinNames = mapOf(
        "asim" to "Asim Javed",
        "klcc" to "KLCC mosque, Kuala Lumpur",
        "mirza" to "Moazzambeg Mirza, Ahmedabad",
        "adam" to "Adam-synagda (Wikimedia Commons)",
        "kalkan_fajr" to "Fajr — Kalkan, Turkey",
        "madinah" to "The Prophet's Mosque, Madinah",
        "andrewler" to "Andrewler (Wikimedia Commons)",
        "aaqib" to "Aaqib Azeez",
        "fouad" to "Fouad Adan",
        "fouad_fajr" to "Fajr — Fouad Adan",
        "kas_fajr" to "Fajr — Kaş, Turkey",
        "malmo_fajr" to "Fajr — Besim Azemi, Malmö",
        "shalqar" to "Shalqar mosque, Kazakhstan",
    )
    override val playAdhan = "Play adhan"
    override val stopAdhan = "Stop"
    override val vibrationTitle = "Vibration pattern"
    override val vibeNames = mapOf("short" to "Short", "double" to "Double tap", "triple" to "Triple tap", "long" to "Long", "heartbeat" to "Heartbeat", "pulse" to "Pulse ×3", "wave" to "Wave", "rise" to "Rising", "gentle" to "Gentle", "strong" to "Strong", "knock" to "Knock", "rapid" to "Rapid")
    override val tryVibration = "Try vibration"
    override val adhanStopHint = "Tap Stop in the notification or press a volume key to stop the adhan. When the phone is on silent or vibrate, the alert follows that mode."
    override val adhanIosNote = "iPhone limits notification sounds to 30 seconds, so the notification plays the opening of the adhan; the full adhan plays when Mizan is open at prayer time. Notifications vibrate with the iPhone’s own pattern (Settings › Sounds & Haptics); the patterns here are felt while Mizan is open."
    override val recordingSources = "Recording sources"

    // ---------- Qibla ----------
    override val qiblaTitle = "Qibla Direction"
    override val noCompass = "Your device has no compass. Point it by hand using the angle below."
    override val facingQibla = "✓ You are facing the Qibla"
    override fun turnRight(deg: Int) = "Turn your phone right by ${deg}°"
    override fun turnLeft(deg: Int) = "Turn your phone left by ${deg}°"
    override val qiblaAngle = "Qibla angle from true north"
    override fun towards(dir: String) = "Towards the $dir"
    override val directions = listOf("north", "north-east", "east", "south-east", "south", "south-west", "west", "north-west")
    override val location = "Location"
    override val distanceToKaaba = "Distance to the Kaaba"
    override val phoneHeading = "Phone heading"
    override val compassLowAccuracy = "Low compass accuracy: move your phone in a figure 8 to calibrate it, away from metal and electronics."
    override val qiblaTip = "To change your location, use the Prayer Times page. Hold the phone flat and away from metal for an accurate reading."

    // ---------- Nearby mosques ----------
    override val mosquesTitle = "Nearby Mosques"
    override val mosquesSubtitle = "The closest mosques to where you are"
    override val mosque = "Mosque"
    override val unitM = "m"
    override val mosquesLoading = "Looking for mosques near you…"
    override val mosquesEmpty = "No mosques found nearby"
    override val mosquesEmptyHint = "Mosques in your area may not be on the map yet. Try searching in your maps app."
    override val mosquesError = "Couldn't load mosques"
    override val mosquesErrorHint = "Check your internet connection and try again."
    override val mosquesLocationFailed = "Couldn't find your location. Make sure location services are on, then try again."
    override val mosquesNeedLocation = "Allow Mizan to use your location to see the mosques near you, or choose your city on the Prayer Times page."
    override fun mosquesNearSaved(place: String) = "Showing mosques near ${place}, the location saved in the app."
    override val openInMaps = "Search in Maps"
    override val mosqueDirections = "Directions to the mosque"
    override val appleMaps = "Apple Maps"
    override val googleMaps = "Google Maps"
    override val osmAttribution = "© OpenStreetMap contributors"
    override val mosquesPrivacyOsm = "To search, your approximate location (to about 100 m) is sent to the OpenStreetMap service, with nothing that identifies you or your device. Mizan doesn't keep it."
    override val mosquesPrivacyApple = "To search, your location is sent to Apple Maps, as in the Maps app. Mizan doesn't keep it."
    override val mosquesMap = "Map of nearby mosques"

    // ---------- Tasbih ----------
    override val tasbihTitle = "Digital Tasbih"
    override val tasbihSubtitle = "Tap the circle to count"
    override val modeFree = "Free dhikr"
    override val modeAfterPrayer = "After prayer"
    override fun ofGoal(n: Int) = "of $n"
    override val nextDhikr = "Move on to the next dhikr"
    override val completedHundred = "May Allah accept it from you ✓ You completed the hundred"
    override fun completedN(n: Int) = "Completed $n ✓"
    override val reset = "Reset"
    override val undo = "Undo"
    override val chooseDhikr = "Choose a dhikr"
    override val targetCount = "Target count"
    override val yourStats = "Your stats"
    override val roundsDone = "rounds done"
    override val todayCount = "today"
    override val totalCount = "all time"
    override val dhikrLabels = listOf(
        "SubhanAllah", "Alhamdulillah", "Allahu Akbar", "La ilaha illallah", "Astaghfirullah",
        "SubhanAllahi wa bihamdih", "SubhanAllahil-Azim", "La hawla wa la quwwata illa billah", "Salawat on the Prophet ﷺ",
    )
    override val dhikrMeanings = listOf(
        "Glory be to Allah",
        "All praise is for Allah",
        "Allah is the Greatest",
        "There is no god but Allah",
        "I seek Allah's forgiveness",
        "Glory be to Allah and praise be to Him",
        "Glory be to Allah, the Magnificent",
        "There is no might nor power except by Allah",
        "O Allah, send blessings upon Muhammad",
    )
    override val tamamMeaning = "There is no god but Allah alone, with no partner. His is the dominion and His is the praise, and He has power over all things."
    override val tapToCount = "Tap to count"

    // ---------- Zakat ----------
    override val zakatTitle = "Zakat Calculator"
    override val zakatSubtitle = "2.5% of wealth that reaches the nisab and is held for a lunar year"
    override val partCash = "Cash & balances"
    override val partReceivables = "Recoverable loans"
    override val partGold = "Gold"
    override val partSilver = "Silver"
    override val partStocks = "Shares"
    override val partTrade = "Trade goods"
    override val enterGoldPrice = "Enter the gold price to work out the nisab"
    override val enterSilverPrice = "Enter the silver price to work out the nisab"
    override val nisabReached = "✓ Your wealth reached the nisab — zakat is due"
    override val belowNisab = "Below the nisab — no zakat is due"
    override val enterAssets = "Enter your assets"
    override val zakatDue = "Zakat due"
    override val totalAssets = "Total zakatable assets"
    override val deductedDebts = "Debts deducted"
    override val netBase = "Net zakatable wealth"
    override val nisabValue = "Nisab value"
    override val approxEquals = "Roughly equal to"
    override fun goldGrams24(g: String) = "$g g of 24K gold"
    override val shareResult = "Share the result"
    override fun zakatShareText(zakat: String, base: String) = "My zakat due: $zakat (zakatable wealth $base)"
    override val settingsAndPrices = "Settings & prices"
    override val currency = "Currency"
    override val nisabBasis = "Nisab used for money"
    override val nisabGold = "Gold (85 g)"
    override val nisabSilver = "Silver (595 g)"
    override val goldPrice24 = "Price of 1 g of 24K gold"
    override val goldPriceHint = "From a jeweller or a trusted price site in your country"
    override val silverPrice = "Price of 1 g of silver (optional)"
    override val cashSection = "Cash & balances"
    override val cashInHand = "Cash in hand"
    override val bankBalances = "Bank and wallet balances"
    override val receivablesField = "Loans owed to you that you expect back"
    override val otherMoney = "Other money"
    override val goldSilverSection = "Gold & silver (in grams)"
    override fun goldKarat(k: Int) = "${k}K gold"
    override val pureSilver = "Pure silver"
    override val includeJewelry = "Include jewellery worn for adornment (Hanafi view, and the more cautious)"
    override val jewelryField = "Of which, jewellery in use (21K equivalent)"
    override val jewelryHint = "Excluded under the majority view that jewellery for personal use has no zakat"
    override val investSection = "Investments & trade"
    override val stocksTrade = "Shares held for trading (market value)"
    override val stocksLong = "Long-term shares (zakatable portion)"
    override val tradeGoods = "Trade goods (stock value)"
    override val deductSection = "Deductions"
    override val debtsField = "Debts you owe that fall due this year"
    override val debtsHint = "Only instalments due within the zakat year"
    override val breakdownTitle = "Zakat by type of wealth"
    override val zakatNote = "Your data stays on your device. Allah names the eight recipients of zakat in Surah at-Tawbah (9:60)."

    // ---------- Zakat al-Fitr ----------
    override val fitrTitle = "Zakat al-Fitr"
    override val fitrSubtitle = "Given before the Eid prayer"
    override val foodAmountDue = "Amount of food to give"
    override val totalCashValue = "Total cash value"
    override fun forPeople(n: Int) = if (n == 1) "for 1 person" else "for $n people"
    override val peopleCount = "People you pay for (including yourself)"
    override val modeFood = "Food (sa')"
    override val modeMoney = "Cash value"
    override val foodType = "Type of food"
    override val foods = mapOf(
        "rice" to "Rice", "riceSafe" to "Rice (more cautious)", "wheat" to "Wheat",
        "dates" to "Dates", "barley" to "Barley", "other" to "Other amount…",
    )
    override fun approxKg(kg: String) = "about $kg kg"
    override val saWeight = "Weight of one sa' in kg"
    override val kgPrice = "Price per kg (optional)"
    override val kgPriceHint = "To estimate what the food will cost"
    override val saPerPerson = "One sa' per person"
    override val approxCost = "Estimated cost"
    override val valuePerPerson = "Zakat al-Fitr value per person"
    override val valuePerPersonHint = "Announced each year by the official body in your country"
    override val valueNote = "Paying the value is the Hanafi view; the majority give food."
    override val fitrTimingNote = "When to give: before the Eid prayer. It may be given a day or two early, but must not be delayed past the prayer without excuse. It goes to the poor and needy."

    // ---------- Fidya & Kaffarah ----------
    override val fidyaTitle = "Fidya & Kaffarah"
    override val fidyaSubtitle = "Feeding amounts in kilograms and value"
    override val tabFidya = "Fasting fidya"
    override val tabOath = "Oath"
    override val tabIntercourse = "Intercourse"
    override val fidyaResult = "Fidya for missed fasts"
    override fun fidyaSub(days: Int) = "For ${en(days.toLong(), "day", "days")} — one poor person per day"
    override val fidyaNote = "For someone permanently unable to fast, such as the elderly or the chronically ill. One poor person may be fed for all the days, or several people."
    override val oathResult = "Kaffarah for a broken oath"
    override fun oathSub(oaths: Int) = if (oaths > 1) "$oaths kaffarahs × 10 poor people" else "Feed 10 poor people"
    override val oathAlternative = "If unable"
    override fun fastDays(n: Int) = "Fast " + en(n.toLong(), "day", "days")
    override val oathNote = "Choose between feeding ten poor people, clothing them, or freeing a slave; whoever cannot, fasts three days (Surah al-Ma'idah 5:89)."
    override val intercourseResult = "Kaffarah for intercourse during a Ramadan day"
    override val intercourseSub = "Feed 60 poor people if unable to fast"
    override val ifStartToday = "If you start fasting today, you finish on"
    override val twoMonthsDuration = "Length of the two lunar months"
    override val intercourseNote = "In order: free a slave; if not possible, fast two consecutive months; if not able, feed sixty poor people — along with making up the day and repenting."
    override val daysField = "Number of days"
    override val oathsField = "Number of kaffarahs"
    override val feedMeasure = "Food per poor person"
    override val muddOption = "One mudd — about 0.75 kg (Maliki & Shafi'i)"
    override val halfSaOption = "Half a sa' — about 1.5 kg (contemporary fatwas)"
    override val poorCount = "Poor people / meals"
    override val approxValue = "Approximate value"

    // ---------- Fasting tracker ----------
    override val fastingTitle = "Fasting"
    override val fastingSubtitle = "Ramadan, make-up days and voluntary fasts"
    override val fastingNow = "You're fasting today"
    override val fastingVoluntaryToday = "Voluntary fast today"
    override val fastingTodayHint = "Turn it on if you fast today to see the countdowns to the end of suhoor and to iftar, and to log the day."
    override val fastingForbiddenToday = "Today is Eid or one of the days of Tashreeq, on which there is no fasting."
    override val fastingFasted = "Fasted"
    override val fastingMissed = "Missed"
    override val fastingUnmarked = "Not marked"
    override val fastingRamadanHint = "Tap a day to mark it fasted, again to mark it missed, and once more to clear it. Missed days are added to your make-up days."
    override val fastingQadaTitle = "Make-up days (qada)"
    override val fastingQadaOwed = "Days to make up"
    override val fastingMadeUp = "I made up a day"
    override val fastingHistory = "History"
    override val fastingNothingYet = "Nothing recorded yet"
    override val fastingLogAdded = "Day added"
    override val fastingLogRemoved = "Day removed"
    override val fastingLogMadeUp = "Day made up"
    override val fastingLogMissed = "Missed in Ramadan"
    override val fastingSunnahTitle = "Voluntary fasts"
    override val fastingUpcoming = "Coming days"
    override val fastingKinds = mapOf(
        "arafah" to "Day of Arafah", "tasua" to "Tasu'a (9 Muharram)", "ashura" to "Ashura (10 Muharram)", "shawwal" to "Six days of Shawwal", "white" to "White Days (13–15)", "monday" to "Monday", "thursday" to "Thursday",
    )
    override val fastingLogged = "Voluntary fasts logged"
    override fun fastingShawwal(done: Int) = "Six days of Shawwal: ${done} of 6"
    override val fastingRemind = "Remind me the evening before"
    override fun fastingRemindDesc(time: String) = "A notification at ${time} on the evening before a voluntary fast day"
    override fun fastingRemindTitle(what: String) = "Tomorrow: ${what}"
    override val fastingRemindBody = "A reminder of tomorrow's voluntary fast"
    override val fastingChannel = "Fasting reminders"

    // ---------- Prayer log ----------
    override val plogTitle = "Prayer Log"
    override val plogSubtitle = "Your five prayers and make-ups"
    override val plogHint = "Tap a prayer once you have prayed it; touch and hold for more options"
    override val plogOnTime = "On time"
    override val plogJamaah = "In congregation"
    override val plogLate = "After its time"
    override val plogMissed = "Missed"
    override val plogToQada = "On the make-up list"
    override val plogExcused = "Excused"
    override val plogClear = "Clear"
    override val plogUnmarked = "Not logged"
    override val plogNotYet = "Its time has not begun"
    override val plogOptions = "Logging options"
    override val plogToday = "Today’s prayers"
    override fun plogOf(done: Int) = "${done} of 5"
    override val plogDayFull = "Complete day"
    override val plogDayExcused = "Excused day"
    override val plogExcuseDay = "Mark this day excused"
    override val plogExcuseUndo = "Remove the excuse"
    override val plogExcuseDesc = "For example during menses or postnatal bleeding: the day’s prayers are not counted, and your run of complete days continues."
    override val plogProgress = "Progress"
    override val plogWeek = "Last 7 days"
    override val plogPartial = "Some prayers"
    override val plogRate = "Prayed"
    override val plogStreak = "Complete days in a row"
    override val plogEmptyTitle = "Start with one prayer"
    override val plogEmptyBody = "Tap any prayer you have prayed today. The log is yours alone, kept on your device and in your backup."
    override val plogProgressEmpty = "Your days appear here after the first prayer you log."
    override val plogQadaTitle = "Make-up prayers (qada)"
    override val plogQadaLeft = "Prayers left to make up"
    override val plogQadaAuto = "A prayer marked “Missed” is added here automatically."
    override val plogQadaDone = "Made one up"
    override fun plogQadaPlan(days: String) = "Making up one of each prayer a day: ${days}"

    // ---------- Hijri converter ----------
    override val hijriTitle = "Hijri Date"
    override val hijriSubtitle = "Umm al-Qura calendar"
    override val correspondingHijri = "Matching Hijri date"
    override val correspondingGreg = "Matching Gregorian date"
    override val enterGregYear = "Enter a year between 1882 and 2174"
    override val enterHijriYear = "Enter a Hijri year between 1300 and 1600"
    override val gregToHijri = "Gregorian → Hijri"
    override val hijriToGreg = "Hijri → Gregorian"
    override val todayDate = "Today's date"
    override val prevMonth = "Previous month"
    override val nextMonth = "Next month"
    override val calendarHint = "The large number is Hijri, the small one Gregorian. Tap a day to convert it."
    override val moonNote = "The date may differ by a day in some countries because of moon sighting."

    // ---------- Age ----------
    override val ageTitle = "Age Calculator"
    override val ageSubtitle = "In Hijri and Gregorian years"
    override val ageGregorian = "Your age (Gregorian)"
    override fun ymd(y: Int, m: Int, d: Int) = "${en(y.toLong(), "year", "years")} ${en(m.toLong(), "month", "months")} ${en(d.toLong(), "day", "days")}"
    override fun inHijri(age: String) = "Hijri: $age"
    override val birthGreg = "Date of birth (Gregorian)"
    override val birthHijri = "Date of birth (Hijri)"
    override val birthWeekday = "Day of birth"
    override val nextBirthday = "Next birthday"
    override val birthdayToday = "Today 🎉"
    override val tileDays = "days"
    override val tileWeeks = "weeks"
    override val tileHours = "hours"
    override val yourAge = "Your age"
    override val birthAfterToday = "The date of birth is after today"
    override val enterBirth = "Enter your date of birth"
    override val birthDate = "Date of birth"
    override val gregorian = "Gregorian"
    override val hijri = "Hijri"

    // ---------- Islamic events ----------
    override val eventsTitle = "Islamic Events"
    override val eventsSubtitle = "Countdown by the Umm al-Qura calendar"
    override val events = mapOf(
        "ramadan" to Named("Ramadan", "The month of fasting, night prayer and reciting the Quran."),
        "lastTen" to Named("The last ten nights", "Among them is Laylat al-Qadr, better than a thousand months."),
        "eidFitr" to Named("Eid al-Fitr", "Zakat al-Fitr is given before its prayer."),
        "shawwal" to Named("Six days of Shawwal", "Whoever fasts Ramadan and follows it with six days of Shawwal, it is as if he fasted for a lifetime (Muslim)."),
        "dhulHijjah" to Named("First ten days of Dhu al-Hijjah", "The best days of the world; good deeds and takbir are recommended."),
        "arafah" to Named("Day of Arafah", "Fasting it expiates the past year and the coming one, for those not on Hajj (Muslim)."),
        "eidAdha" to Named("Eid al-Adha", "The day of sacrifice, followed by the three days of Tashriq."),
        "newYear" to Named("Islamic New Year", "The start of a new Hijri year."),
        "ashura" to Named("Day of Ashura", "Fasting it expiates the past year (Muslim); fasting the 9th with it is recommended."),
    )
    override val unitDays = "days"
    override val unitHours = "hours"
    override val unitMinutes = "min"
    override val unitSeconds = "sec"
    override val eventsNote = "Dates are approximate (Umm al-Qura) and may differ by a day with the moon sighting in your country."

    // ---------- Inheritance ----------
    override val inhTitle = "Inheritance Calculator"
    override val inhSubtitle = "Divide an estate by the rules of fara'id"
    override val aslLabel = "Base of the case (asl)"
    override val awlCase = "Case with 'awl (shares exceed the estate)"
    override val raddCase = "Case with radd (surplus returned)"
    override val adilCase = "Balanced case"
    override fun tashihFrom(n: Long) = "Corrected to $n shares"
    override val sharesTitle = "Each heir's share"
    override fun blockedBy(by: String) = "Excluded by $by"
    override fun perPerson(v: String) = "each $v"
    override val shareDivision = "Share the division"
    override fun divisionShareText(list: String) = "Estate division: $list"
    override val listSeparator = ", "
    override val addHeirs = "Add the heirs from the list below"
    override val deceasedAndEstate = "Deceased & estate"
    override val deceasedMale = "Deceased is male"
    override val deceasedFemale = "Deceased is female"
    override val estateTotal = "Total estate"
    override val funeralCosts = "Funeral and burial costs"
    override val deceasedDebts = "Debts of the deceased"
    override val bequest = "Bequest (to a non-heir)"
    override val bequestHint = "No more than a third of what remains after debts, unless the heirs agree"
    override val netEstate = "Net estate to divide"
    override val bequestCapped = "(bequest limited to one third)"
    override val newCase = "Start a new case"
    override val inhDisclaimer = "The result is a guide based on the majority view. It does not replace a Sharia court or a scholar of fara'id."
    override val heirs = mapOf(
        "husband" to "Husband", "wife" to "Wife", "father" to "Father", "mother" to "Mother",
        "gf" to "Paternal grandfather", "gmm" to "Maternal grandmother", "gmf" to "Paternal grandmother",
        "son" to "Son", "daughter" to "Daughter", "gson" to "Son's son", "gdau" to "Son's daughter",
        "fb" to "Full brother", "fs" to "Full sister", "pb" to "Paternal half-brother", "ps" to "Paternal half-sister",
        "mb" to "Maternal half-brother", "ms" to "Maternal half-sister", "fnep" to "Full brother's son", "pnep" to "Paternal half-brother's son",
        "fun" to "Full paternal uncle", "pun" to "Paternal half-uncle", "fcous" to "Full paternal uncle's son", "pcous" to "Paternal half-uncle's son",
    )
    override val heirGroups = mapOf(
        "spouses" to "Spouses", "ascendants" to "Parents & grandparents", "descendants" to "Children & grandchildren",
        "siblings" to "Brothers & sisters", "distant" to "Distant male relatives",
    )
    override val blockers = mapOf(
        "gf" to "the grandfather",
        "twoDaughters" to "the two daughters (two thirds complete)",
        "descendant" to "an inheriting descendant",
        "fbAfterMuadda" to "the full brother (after mu'addah)",
        "fsTookRest" to "the full sister taking the remainder",
        "gfAndSiblings" to "the grandfather and siblings",
        "twoFullSisters" to "the two full sisters",
        "fsGhayr" to "the full sister (residuary with daughters)",
    )
    override fun shareType(t: ShareType, radd: Boolean) = when (t) {
        ShareType.FARD -> "Fixed share"
        ShareType.FARD_TASIB -> "Fixed share + residue"
        ShareType.FARD_TAKMILA -> "Fixed share (completing two thirds)"
        ShareType.TASIB -> "Residuary"
        ShareType.TASIB_BIL_GHAYR -> "Residuary through a brother"
        ShareType.TASIB_MAA_GHAYR -> "Residuary with daughters"
        ShareType.TASIB_MAA_JADD -> "Residuary with the grandfather"
        ShareType.FARD_THEN_MUQASAMA -> "Fixed share, then shared"
        ShareType.JADD_MUQASAMA -> "With siblings: sharing"
        ShareType.JADD_THIRD_ESTATE -> "With siblings: a third of the estate"
        ShareType.JADD_THIRD_REST -> "With siblings: a third of the remainder"
        ShareType.JADD_SIXTH -> "With siblings: a sixth of the estate"
    } + if (radd) " + radd" else ""
    override fun inhNote(n: InhNote) = when (n) {
        InhNote.MatSiblingsShare -> "Maternal half-siblings share one third equally, male and female alike."
        InhNote.Umariyya -> "This is one of the two 'Umariyyah cases: the mother takes a third of what remains after the spouse's share."
        InhNote.GrandmothersShare -> "The two grandmothers share one sixth."
        InhNote.FullSistersGhayr -> "Full sisters become residuaries together with the daughters."
        InhNote.Akdariyya -> "This is the Akdariyyah case: the sister is given a half and the grandfather a sixth, raising the case to 9; their shares are then pooled and split two to one, giving 27."
        is InhNote.JaddRule -> "With siblings, the grandfather takes whichever is best for him: sharing, or " +
            (if (n.otherFard) "a third of the remainder, or a sixth of the estate" else "a third of the estate") +
            " — the majority view (Maliki, Shafi'i, Hanbali). Abu Hanifa held that the grandfather excludes the siblings like the father."
        InhNote.Muadda -> "Paternal half-siblings were counted against the grandfather (mu'addah), then their share returns to the full siblings where needed."
        is InhNote.NothingLeft -> "Nothing remains after the fixed shares, so the residuary heir (${nameOf(n.winner)}) receives nothing."
        InhNote.Mushtaraka -> "This is the Mushtarakah (Himariyyah) case: Malikis and Shafi'is let the full siblings share the third with the maternal siblings; the result here follows the Hanafi and Hanbali view."
        is InhNote.Awl -> "The fixed shares exceeded the base, so the case was raised from ${n.asl} to ${n.awl} ('awl) and every share shrinks in proportion."
        InhNote.Radd -> "There is no residuary heir, so the surplus is returned to the sharers in proportion to their shares, except the spouses."
        InhNote.SpouseOnlyRadd -> "The only heir is the spouse: many contemporary scholars and several family laws return the remainder to them; earlier scholars gave it to distant kindred, then the public treasury."
        InhNote.NoHeirs -> "There is no sharer or residuary heir; the estate goes to distant kindred, then the public treasury. Refer to the competent court."
    }

    // ---------- Quran ----------
    override val tabQuran = "Quran"
    override val quranTitle = "The Holy Quran"
    override val quranSubtitle = "Tap any ayah to read its tafsir"
    override val surahsTab = "Surahs"
    override val juzTab = "Juz"
    override val bookmarksTab = "Saved"
    override val continueReading = "Continue reading"
    override val startReading = "Start reading"
    override val meccan = "Meccan"
    override val medinan = "Medinan"
    override fun ayahCount(n: Int) = en(n.toLong(), "ayah", "ayahs")
    override fun juzName(n: Int) = "Juz $n"
    override fun pageName(n: Int) = "Page $n"
    override fun surahAyah(surah: String, ayah: Int) = "$surah · Ayah $ayah"
    override val surahNames = listOf(
        "Al-Fatihah", "Al-Baqarah", "Ali 'Imran", "An-Nisa", "Al-Ma'idah", "Al-An'am",
        "Al-A'raf", "Al-Anfal", "At-Tawbah", "Yunus", "Hud", "Yusuf",
        "Ar-Ra'd", "Ibrahim", "Al-Hijr", "An-Nahl", "Al-Isra", "Al-Kahf",
        "Maryam", "Taha", "Al-Anbiya", "Al-Hajj", "Al-Mu'minun", "An-Nur",
        "Al-Furqan", "Ash-Shu'ara", "An-Naml", "Al-Qasas", "Al-'Ankabut", "Ar-Rum",
        "Luqman", "As-Sajdah", "Al-Ahzab", "Saba", "Fatir", "Ya-Sin",
        "As-Saffat", "Sad", "Az-Zumar", "Ghafir", "Fussilat", "Ash-Shura",
        "Az-Zukhruf", "Ad-Dukhan", "Al-Jathiyah", "Al-Ahqaf", "Muhammad", "Al-Fath",
        "Al-Hujurat", "Qaf", "Adh-Dhariyat", "At-Tur", "An-Najm", "Al-Qamar",
        "Ar-Rahman", "Al-Waqi'ah", "Al-Hadid", "Al-Mujadilah", "Al-Hashr", "Al-Mumtahanah",
        "As-Saff", "Al-Jumu'ah", "Al-Munafiqun", "At-Taghabun", "At-Talaq", "At-Tahrim",
        "Al-Mulk", "Al-Qalam", "Al-Haqqah", "Al-Ma'arij", "Nuh", "Al-Jinn",
        "Al-Muzzammil", "Al-Muddaththir", "Al-Qiyamah", "Al-Insan", "Al-Mursalat", "An-Naba",
        "An-Nazi'at", "'Abasa", "At-Takwir", "Al-Infitar", "Al-Mutaffifin", "Al-Inshiqaq",
        "Al-Buruj", "At-Tariq", "Al-A'la", "Al-Ghashiyah", "Al-Fajr", "Al-Balad",
        "Ash-Shams", "Al-Layl", "Ad-Duha", "Ash-Sharh", "At-Tin", "Al-'Alaq",
        "Al-Qadr", "Al-Bayyinah", "Az-Zalzalah", "Al-'Adiyat", "Al-Qari'ah", "At-Takathur",
        "Al-'Asr", "Al-Humazah", "Al-Fil", "Quraysh", "Al-Ma'un", "Al-Kawthar",
        "Al-Kafirun", "An-Nasr", "Al-Masad", "Al-Ikhlas", "Al-Falaq", "An-Nas",
    )
    override val searchQuranHint = "Search a surah, or words in the ayahs…"
    override val searchQuranGroup = "Surahs"
    override val searchAyahsGroup = "Ayahs"
    override val searchTheQuran = "Search the Quran"
    override val mushafView = "Mushaf view"
    override val ayahView = "Ayah by ayah"
    override val textLarger = "Larger text"
    override val textSmaller = "Smaller text"
    override val tafsirTitle = "Tafsir"
    override val tafsirMuyassar = "Tafsir al-Muyassar"
    override val tafsirJalalayn = "Tafsir al-Jalalayn"
    override val translationOfMeanings = "Translation of the meanings"
    override val bookmarkAyah = "Save ayah"
    override val removeBookmark = "Remove from saved"
    override val copy = "Copy"
    override val copied = "Copied ✓"
    override val prevAyah = "Previous ayah"
    override val nextAyah = "Next ayah"
    override val prevSurah = "Previous surah"
    override val nextSurah = "Next surah"
    override val noBookmarks = "No saved ayahs yet. Open an ayah and tap the bookmark to save it."
    override val noteAction = "Reflect"
    override val myNotes = "My reflections"
    override val myNotesSub = "What you pondered in the ayahs, private to you"
    override val notePlaceholder = "What did you reflect on in this ayah?"
    override val noteSaving = "Saving…"
    override val noteSaved = "Saved"
    override val noteFull = "The space for reflections is full. Shorten the text or delete an earlier reflection to save it."
    override val noteDeleteQ = "Delete this reflection?"
    override val noteDeleteBody = "It can't be recovered after it is deleted."
    override val noteDeleted = "Reflection deleted"
    override val noteColors = listOf("No color", "Green", "Blue", "Rose", "Violet")
    override val noteColorLabel = "Color"
    override val noteShareLabel = "My reflection:"
    override val noteSearchHint = "Search your reflections"
    override val noteSortRecent = "Most recent"
    override val noteSortMushaf = "Mushaf order"
    override val noteAllColors = "All"
    override val noteEmpty = "No reflections yet"
    override val noteEmptyHint = "Long-press any ayah in the Mushaf, choose “Reflect” and write what you pondered in it."
    override val noteNoMatch = "No matching reflections"
    override val noteEdit = "Edit reflection"
    override val noteOnAyah = "You wrote a reflection on this ayah"
    override val savedAyahs = "Saved ayahs"
    override val quranLoading = "Opening the Mushaf…"
    override fun hizbName(n: Int) = "Hizb $n"
    override val khatmaTitle = "My khatma"
    override val khatmaPlanLabel = "Finish in"
    override fun planDays(days: Int) = if (days == 0) "No deadline" else "$days days"
    override fun pagesRead(read: Int, total: Int) = "$read / $total pages"
    override val todayPortion = "Today's portion"
    override fun streakDays(n: Int) = "Streak: " + en(n.toLong(), "day", "days")
    override fun daysLeftLabel(n: Int) = "Days left: $n"
    override val portionDone = "Today's portion done ✓"
    override val khatmaDone = "Khatma complete ✓ May Allah accept it"
    override val newKhatma = "Start a new khatma"
    override fun khatmasCompleted(n: Int) = "Completed khatmas: $n"
    override val continuePortion = "Continue my portion"
    override val pagesTab = "Pages"
    override val goToPage = "Go to page"
    override val openPage = "Open page"
    override val goButton = "Go"
    override val lastReadChip = "Last read"
    override val prevPage = "Previous page"
    override val nextPage = "Next page"
    override val typePageHint = "Type a page number"
    override fun pageSpan(from: Int, to: Int) = "Pages ${from}–$to"
    override val ayahOfDay = "Ayah of the day"
    override val focusMode = "Focus mode"
    override val exitFocus = "Exit focus mode"
    override val silenceTitle = "Silence notifications while reading?"
    override val silenceBody = "In focus mode, Mizan can turn on Do Not Disturb and turn it off again when you stop reading. Android will ask you to allow this once."
    override val allow = "Allow"
    override val notNow = "Not now"
    override val tafsirLibrary = "Tafsir library"
    override val tafsirLibrarySub = "Download tafsirs and choose which ones appear when you tap an ayah"
    override val onDevice = "On this device"
    override val availableDownloads = "Available to download"
    override val download = "Download"
    override fun downloadingPct(pct: Int) = "Downloading… $pct%"
    override val cancel = "Cancel"
    override val delete = "Delete"
    override fun deleteTafsirQ(name: String) = "Delete “${name}” from this device?"
    override val showInTafsir = "Show in tafsir"
    override val builtIn = "Built in"
    override fun sizeMb(mb: String) = "≈ $mb MB"
    override val downloadFailed = "Download failed. Check your internet connection."
    override val retry = "Try again"
    override val moreTafsirs = "More tafsirs"
    override val tafsirLibraryNote = "Tafsirs are downloaded from the open tafsir_api collection (from quran.com and QUL). The internet is used only for these downloads; after that they work offline."
    override val downloadsTitle = "Downloads"
    override val downloadsSub = "Translations, hadith and adhkar in other languages, adhan recordings and Mushaf pages"
    override fun downloadsUsed(size: String) = "$size downloaded on this device"
    override val downloadsNone = "Nothing downloaded yet"
    override val downloadsNote = "Downloaded from the Mizan website, then they work offline. The translation for your app language downloads by itself; what you delete stays deleted until you download it again."
    override val dlTranslations = "Quran translations and tafsirs"
    override val dlHadith = "Hadith of the day translations"
    override val dlAdhkar = "Adhkar translations"
    override val dlAdhan = "Adhan recordings"
    override val dlMushaf = "Mushaf pages"
    override val deletePages = "Delete downloaded pages"
    override val deletePagesQ = "Delete the downloaded Mushaf pages? They download again when you open them."
    override fun downloadSized(mb: String) = "Download ($mb MB)"
    override val translationMissing = "The translation of the meanings in your language isn’t on this device yet."
    override val hadithMissing = "The hadith translation in your language isn’t on this device yet."
    override fun ayahRange(from: Int, to: Int) = "Commentary on ayahs ${from}–$to"
    override val recitation = "Recitation"
    override val reciter = "Reciter"
    override val playRecitation = "Play recitation"
    override val pauseRecitation = "Pause"
    override val stopRecitation = "Stop recitation"
    override val repeatAyah = "Repeat each ayah"
    override val listenFromHere = "Listen from this ayah"
    override val listen = "Listen"
    override val save = "Save"
    override val saved = "Saved"
    override val ayahActionsHint = "Long-press any ayah to read its tafsir, listen, save, copy or share"
    override val audioNote = "Recitations play from EveryAyah.com. Ayahs you have listened to are saved on your device and play without internet."
    override val audioError = "Couldn’t play the recitation. Check your internet connection."
    override val hifzMode = "Memorization"
    override val revealNext = "Reveal next"
    override val hideAll = "Hide all"
    override val hifzHint = "Recite from memory, then tap a hidden ayah to check it."
    override val displayTitle = "Display"
    override val pageColor = "Page color"
    override val toneAuto = "Auto"
    override val toneSepia = "Sepia"
    override val toneNight = "Night"
    override val toneDepth = "3D"
    override val toneDepthNight = "3D Night"
    override val brightness = "Brightness"
    override val brightnessSystem = "Device brightness"
    override val textSizeLabel = "Text size"
    override val continueFocus = "Continue in focus mode"
    override val smartPresets = "Smart presets"
    override val presetListen = "Listen"
    override val presetMemorize = "Memorize"
    override val presetReview = "Review"
    override val smartHint = "Memorize: each ayah 3 times with a pause to repeat it after the reciter. Review: the whole surah, a little faster."
    override val range = "Range"
    override val rangeContinue = "Keep going"
    override val rangePage = "This page"
    override val rangeSurah = "This surah"
    override val rangeCustom = "Custom"
    override val fromAyah = "From"
    override val toAyah = "To"
    override val repeatRange = "Repeat the range"
    override val pauseAfter = "Pause after each ayah"
    override val off = "Off"
    override val pauseAyahLength = "Ayah length"
    override fun seconds(n: Int) = "$n s"
    override val speed = "Speed"
    override val sleepTimer = "Sleep timer"
    override fun minutes(n: Int) = "$n min"
    override val evidenceTitle = "Evidence and scholars' views"
    override val evidenceSub = "Where this ruling comes from: the Quran, the Sunnah and the schools of law"
    override val proofQuran = "Quran"
    override val proofHadith = "Hadith"
    override val proofConsensus = "Consensus"
    override val proofScholars = "Scholars' views"
    override val zakatTypesTitle = "The five types of zakat"
    override val zakatTypesSub = "Choose a kind of wealth to calculate its zakat and see the evidence"
    override val zkMoneyName = "Money, gold and silver"
    override val zkMoneyDesc = "Cash, savings, gold and silver: 2.5% once at the nisab for a lunar year"
    override val zkTradeName = "Trade goods and shares"
    override val zkTradeDesc = "Goods for sale and shares, valued at the end of the year"
    override val zkLivestockName = "Livestock"
    override val zkLivestockDesc = "Grazing camels, cattle, sheep and goats at the nisab"
    override val zkCropsName = "Crops and fruit"
    override val zkCropsDesc = "At harvest: a tenth or half a tenth, by irrigation"
    override val zkMineralsName = "Minerals and buried treasure"
    override val zkMineralsDesc = "A fifth of buried treasure, 2.5% of minerals"
    override val zkCombinedNote = "Money, gold, silver and trade goods are combined into one nisab, so they are calculated together on one page."
    override val camels = "Camels"
    override val cattle = "Cattle"
    override val sheepGoats = "Sheep and goats"
    override val unitHead = "head"
    override val livestockDue = "Zakat due on livestock"
    override val nothingDue = "No zakat due"
    override fun livestockNisab(n: Int) = "Nisab: $n"
    override val grazingCondition = "Grazes on open pasture most of the year"
    override val yearCondition = "Owned for a full lunar year"
    override val conditionsNotMet = "No zakat until both conditions are met; animals held for sale are counted with trade goods."
    override fun livestockKind(kind: String) = when (kind) { "shah" -> "sheep or goat"; "bintMakhad" -> "bint makhad (1-year she-camel)"; "bintLabun" -> "bint labun (2-year she-camel)"; "hiqqah" -> "hiqqah (3-year she-camel)"; "jadhaah" -> "jadha'ah (4-year she-camel)"; "tabi" -> "tabi' (1-year calf)"; "musinnah" -> "musinnah (2-year cow)"; else -> kind }
    override val cropsWeight = "Harvest weight"
    override val irrigation = "Irrigation"
    override val irrRain = "No cost (rain, springs)"
    override val irrIrrigated = "At cost (pumps, bought water)"
    override val irrMixed = "Half and half"
    override val cropsDue = "Zakat due from the harvest"
    override fun cropsNisab(kg: String) = "Nisab: about $kg kg"
    override val zkRate = "Rate"
    override val rikazValue = "Value of buried treasure (rikaz)"
    override val mineralValue = "Value of extracted minerals"
    override val mineralsDue = "Zakat due on minerals and treasure"
    override val obSkip = "Skip"
    override val obNext = "Next"
    override val obStart = "Get started"
    override val obLocationTitle = "Where are you?"
    override val obLocationBody = "Your location is needed to compute accurate prayer times and the qibla. It stays on your device and is never sent to a server."
    override val obHelloTitle = "Assalamu alaikum"
    override val obHelloBody = "Welcome to Mizan. Let’s set it up together in a few quick steps, starting with your language."
    override val obTodayTimes = "Today’s prayer times"
    override val obAdhanTitle = "Hear the adhan"
    override val obAdhanBody = "Get an alert as each prayer time begins, in the voice you love."
    override val obMoreVoices = "More voices are in Settings, under Adhan & alerts."
    override val obStyleTitle = "Your style"
    override val obStyleBody = "Choose how Mizan looks. The screen changes as you tap."
    override val obTryTitle = "Try it"
    override val obTryBody = "Tap the bead three times, saying “SubhanAllah” with each tap."
    override val obTryDone = "Well done! The full tasbih is waiting in Tools."
    override val obBead = "Tasbih bead"
    override val obDoneTitle = "You’re all set"
    override val obDoneBody = "Everything is saved. You can change it, or open the app guide, from Settings anytime."
    override val obCity = "City"
    override val obNotSet = "Not set yet"
    override val obOn = "On"
    override val obOff = "Off"
    override fun obStep(n: Int, total: Int) = "Step $n of $total"
    override val locationNeeded = "Set your location to see the right prayer times for your city"
    override val appGuide = "App guide"
    override val appGuideSub = "A quick tour of what Mizan can do"
    override fun guideProgress(done: Int, total: Int) = "Tried $done of $total"
    override val guideTry = "Try it"
    override val guideTried = "Tried"
    override val guideNew = "New"
    override val guideWhatsNew = "What's new in Mizan"
    override val guideSecWorship = "Worship"
    override val guideSecQuran = "Quran"
    override val guideSecTools = "Adhkar & tools"
    override val guideSecMore = "More"
    override val guideGotIt = "Got it"
    override val guideEndDesc = "A gentle reminder a few minutes before a prayer's time runs out"
    override val guideMushafTitle = "Madinah Mushaf"
    override val guideMushafDesc = "The printed Mushaf pages, with page colours and a 3D view"
    override val guidePageDesc = "Pick a page in the Pages tab and watch the Mushaf turn to it"
    override val guideTafsirDesc = "Tafsirs and translations of the meanings in many languages, downloaded once and used offline"
    override val guideKhatmaTitle = "Khatma & daily wird"
    override val guideKhatmaDesc = "A khatma plan splits the Quran into a daily portion and tracks your streak"
    override val guideMemorizeTitle = "Memorization mode"
    override val guideMemorizeDesc = "Ayahs are hidden so you recite from memory, then tap one to check it"
    override val guideNotesDesc = "Write what you ponder in an ayah, in a color you choose, and return to it anytime"
    override val guideHadithTitle = "Hadith of the day"
    override val guideHadithDesc = "An authentic hadith every day with its explanation and lessons"
    override val guideCalcTitle = "Zakat, inheritance & calculators"
    override val guideCalcDesc = "Zakat of every kind, inheritance, fidya and expiation, each ruling with its evidence"
    override val guideWidgetsTitle = "Home Screen widgets"
    override val guideWidgetsDesc = "The next prayer, today's times, adhkar for the moment and the ayah of the day on your screen"
    override val guideWidgetsIosTitle = "Widgets, Lock Screen & Watch"
    override val guideWidgetsIosDesc = "Widgets for the Home and Lock Screens, the prayer countdown in Live Activities, and Mizan on Apple Watch"
    override val guideSpotlightTitle = "Search from iPhone Search"
    override val guideSpotlightDesc = "Type a surah or ayah in iPhone Search and open it straight in Mizan"
    override val guideShortcutsTitle = "App icon shortcuts"
    override val guideShortcutsDesc = "Touch and hold the Mizan icon to jump to the qibla, tasbih or where you stopped reading"
    override val guideBackupDesc = "Save a copy of your settings, khatma and saved ayahs. Mizan also backs up to your Google account automatically"
    override val guideBackupIosDesc = "Save a copy of your settings, khatma and saved ayahs, and keep them in sync across your devices with iCloud"
    override val guideShareTitle = "Share an ayah as a story"
    override val guideShareDesc = "An elegant story-sized image of any ayah, with the meaning in your language"
    override val guideWidgetSteps = listOf("Touch and hold an empty spot on your Home Screen", "Tap Widgets", "Find Mizan and drag a widget into place")
    override val guideWidgetIosSteps = listOf("Touch and hold the Home Screen until the icons jiggle", "Tap Edit › Add Widget and search for Mizan", "For the Lock Screen: touch and hold it, tap Customize, then add a Mizan widget")
    override val guideSpotlightSteps = listOf("Swipe down from the middle of the Home Screen", "Type a surah or ayah, such as Al-Kahf", "Tap the result to open it straight in Mizan")
    override val guideShortcutSteps = listOf("Touch and hold the Mizan icon", "Pick a shortcut: continue reading, qibla or tasbih", "Or drag a shortcut onto your Home Screen to keep it one tap away")
    override val guideShareSteps = listOf("Open any surah and tap an ayah", "Tap Share, then choose Image", "Pick a colour and the meaning, then share it to your story")
    override val quranSources = "Quran text (Uthmani script) from the Tanzil Project (tanzil.net). Tafsir al-Muyassar (King Fahd Complex), Tafsir al-Jalalayn and the translations of the meanings from tanzil.net/trans. Quran font: Amiri Quran, SIL Open Font License. Recitations: EveryAyah.com."

    // ---------- Settings ----------
    override val settingsTitle = "Settings"
    override val appearance = "Appearance"
    override val themeAuto = "Auto"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val appColor = "App color"
    override val accentNames = listOf("Emerald", "Teal", "Blue", "Purple", "Pink", "Maroon", "Orange", "Honey", "Brown", "Graphite")
    override val language = "Language"
    override val deviceLanguage = "Device language"
    override val use24h = "24-hour clock"
    override val use24hDesc = "Show times in 24-hour format"
    override val exactAlarm = "Exact-time alerts"
    override val exactAlarmDesc = "Allow exact alarms so the adhan alert arrives on time"
    override val about = "About"
    override val aboutName = "Mizan — Muslim tools"
    override val adhkarNow = "Now"
    override val dhikrEvidence = "Evidence"
    override val dhikrSource = "Source"
    override val dhikrGrade = "Grade"
    override val dhikrNarrator = "Narrator"
    override val dhikrVirtue = "Virtue"
    override val dhikrQuranRef = "From the Holy Quran"
    override val dhikrDone = "You completed these adhkar. May Allah accept it from you"
    override val dhikrTapHint = "Tap a dhikr to count it, and Evidence to see its source and grade"
    override fun dhikrTimes(n: Int) = Template.format("{n, plural, one {once} other {# times}}", mapOf("n" to n), "en")
    override fun dhikrItems(n: Int) = Template.format("{n, plural, one {# dhikr} other {# adhkar}}", mapOf("n" to n), "en")
    // ---------- ركن الأطفال ----------
    override val kidsSurahs = "Short surahs"
    override val kidsSurahsSub = "Read, listen and repeat after the reciter"
    override val kidsNames = "Names of Allah"
    override val kidsNamesSub = "Swipe to meet each name, with an ayah where it appears"
    override val kidsDuas = "Everyday duas"
    override val kidsDuasSub = "Short duas for eating, sleeping, going out and more"
    override val kidsStars = "Star chart"
    override val kidsStarsSub = "A parent taps a surah once the child has memorized it"
    override fun kidsStarCount(n: Int) = Template.format("{n, plural, one {# star} other {# stars}}", mapOf("n" to n), "en")
    override val kidsMarkMemorized = "Memorized? Give a star"
    override val kidsMemorized = "Memorized"
    override val kidsRepeatAfterMe = "Repeat after me"
    override val kidsListen = "Listen…"
    override val kidsYourTurn = "Your turn! Say the ayah"
    override val kidsWellDone = "Well done! Masha’Allah"
    override val kidsTapAyah = "Tap an ayah to start from it"
    override val kidsPrevName = "Previous name"
    override val kidsNextName = "Next name"
    override val moreLanguages = "Download more languages"
    override val langPackHint = "Languages are downloaded from the Mizan website together with their Quran translation, then work offline."
    override val update = "Update"
    override fun version(v: String) = "Version $v"
    override val aboutText = "A free app with the tools a Muslim needs every day: zakat, inheritance, prayer times, qibla, the Hijri date and a tasbih. " +
        "Rulings follow the majority of jurists, prayer times use astronomical formulas, and dates follow the Umm al-Qura calendar."
    override val privacy = "Privacy"
    override val privacyText = "The app collects no personal data and uses the internet only when you ask: to play recitations and to download the tafsirs, language packs and adhan recordings you choose. Your location is used only on your device to compute prayer times and the qibla, and your settings and numbers stay on your device."
    override val disclaimer = "Results are a guide. For your own religious questions, refer to qualified scholars and official bodies."
    override val backupTitle = "Backup & Sync"
    override val backupSave = "Save backup"
    override val backupSaveSub = "A file with your settings, saved ayahs, khatma and tasbih"
    override val backupRestore = "Restore from backup"
    override val backupRestoreSub = "From a file Mizan saved on this or another device"
    override val backupConfirmTitle = "Restore this backup?"
    override fun backupConfirmBody(date: String) = "The backup from $date will replace the current data on this device."
    override val backupRestoreAction = "Restore"
    override val backupSaved = "Backup saved"
    override val backupSaveFailed = "Couldn’t save the backup"
    override val backupRestored = "Your data has been restored"
    override val backupRestoreFailed = "Couldn’t restore the backup. Please try again."
    override val backupReadFailed = "Couldn’t open the file"
    override val backupInvalid = "This file isn’t a Mizan backup"
    override val backupTooNew = "This backup comes from a newer version of Mizan. Update the app and try again."
    override val backupAutoNote = "Android also backs up Mizan’s settings to your Google account automatically, and restores them when you install the app on a new phone with the same account."
    override val backupPrivacyNote = "The backup is your own file: it holds no passwords and is never sent to any server of ours."
    override val icloudSync = "Sync with iCloud"
    override val icloudSyncSub = "The same data on your devices signed in to the same Apple Account"
    override fun icloudLastSync(time: String) = "Last synced: $time"
    override val icloudUnavailable = "Couldn’t reach iCloud"
    override val icloudOfferTitle = "iCloud has data from another device"
    override fun icloudOfferBody(date: String) = "Saved on $date. Restore it in place of this device’s data, or keep this device’s data and save it to iCloud?"
    override val icloudKeepLocal = "Keep this device’s data"
    // ---------- المتجر والمشاركة والأذونات ----------
    override val rateApp = "Rate Mizan"
    override val rateAppSub = "A review helps others find the app"
    override val shareApp = "Share Mizan"
    override val shareAppSub = "Send the app to family and friends"
    override fun shareAppText(link: String) = "Mizan: prayer times, qibla, Quran, zakat and inheritance in one free app with no ads\n$link"
    override val licenses = "Sources and licences"
    override val licensesSub = "Quran text, tafsirs, recitations, adhan recordings and the font"
    override val openSettings = "Open Settings"
    override val locationOffTitle = "Location access is off"
    override val locationOffBody = "Mizan isn't allowed to use your location. You can allow it in Settings, or choose your city from the list."
    override val notifyOffTitle = "Notifications are off"
    override val notifyOffBody = "Mizan isn't allowed to send notifications, so adhan alerts can't reach you. You can allow them in Settings."
    override val clear = "Clear"
    override val close = "Close"
    // ---------- iPhone: Lock Screen and Dynamic Island ----------
    override val liveCountdown = "Live countdown on the Lock Screen"
    override val liveCountdownDesc = "When you leave Mizan less than 3 hours before a prayer, its countdown shows on the Lock Screen and in the Dynamic Island."
    override val liveActivitiesOff = "Live Activities are turned off for Mizan. Turn them on in Settings › Mizan."
}
