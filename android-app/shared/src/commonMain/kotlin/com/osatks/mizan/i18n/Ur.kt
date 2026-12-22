package com.osatks.mizan.i18n

import com.osatks.mizan.i18n.pack.Template
import com.osatks.mizan.core.InhNote
import com.osatks.mizan.core.ShareType

/** اردو میں عدد کے ساتھ اسم: 1 مہینہ، 2 مہینے */
private fun ur(n: Long, one: String, many: String) = if (n == 1L) "1 $one" else "$n $many"

object Ur : Strings {
    // ---------- عمومی ----------
    override val appName = "میزان"
    override val appTagline = "مسلمانوں کے لیے ٹولز"
    override val tabHome = "ہوم"
    override val tabPrayer = "نماز"
    override val tabQibla = "قبلہ"
    override val tabTasbih = "تسبیح"
    override val tabSettings = "ترتیبات"
    override val back = "واپس"
    override val share = "شیئر کریں"
    override val shareSignature = "— میزان ایپ"
    override val today = "آج"
    override val tomorrow = "کل"
    override fun inDays(n: Long) = ur(n, "دن", "دن") + " بعد"
    override fun daysCount(n: Long) = ur(n, "دن", "دن")
    override val decrease = "کم کریں"
    override val increase = "زیادہ کریں"
    override val noLimit = "کوئی حد نہیں"
    override val noResults = "کوئی نتیجہ نہیں"
    override val unitGram = "گرام"
    override val unitKg = "کلو"
    override val unitKm = "کلومیٹر"
    override val am = "قبل دوپہر"
    override val pm = "بعد دوپہر"

    // ---------- کیلنڈر ----------
    override val hijriMonths = listOf(
        "محرم", "صفر", "ربیع الاول", "ربیع الثانی", "جمادی الاول", "جمادی الثانی",
        "رجب", "شعبان", "رمضان", "شوال", "ذوالقعدہ", "ذوالحجہ"
    )
    override val gregMonths = listOf(
        "جنوری", "فروری", "مارچ", "اپریل", "مئی", "جون",
        "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر"
    )
    override val weekdays = listOf("پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ", "اتوار")
    override val weekdaysShort = listOf("پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ", "اتوار")
    override fun hijriDate(d: Int, m: Int, y: Int) = "$d ${hijriMonths[m - 1]} ${y}ھ"
    override fun gregDate(d: Int, m: Int, y: Int) = "$d ${gregMonths[m - 1]} ${y}ء"
    override fun hijriMonthTitle(m: Int, y: Int) = "${hijriMonths[m - 1]} ${y}ھ"
    override val hijriYearSuffix = "ھ"
    override val gregYearSuffix = "ء"
    override val dayLabel = "دن"
    override val monthLabel = "مہینہ"
    override val yearLabel = "سال"

    // ---------- ہوم ----------
    override val tools = mapOf(
        "zakat" to Named("زکوٰۃ کیلکولیٹر", "نقدی، سونا اور شیئرز، نصاب کے ساتھ"),
        "inheritance" to Named("وراثت کیلکولیٹر", "علم فرائض کے مطابق ترکے کی تقسیم"),
        "prayer" to Named("اوقات نماز", "اذان کی اطلاع اور الٹی گنتی"),
        "qibla" to Named("سمت قبلہ", "فون کے سینسرز سے چلنے والا قطب نما"),
        "hijri" to Named("ہجری تاریخ", "تاریخ کی تبدیلی، ام القریٰ کیلنڈر"),
        "events" to Named("اسلامی ایام", "رمضان، عیدین اور یوم عرفہ"),
        "tasbih" to Named("تسبیح", "تیار اذکار کے ساتھ ذکر کاؤنٹر"),
        "adhkar" to Named("اذکار", "حصن المسلم اور دن رات کے اذکار، دلائل کے ساتھ"),
        "fitr" to Named("صدقۂ فطر", "صاع کے حساب سے یا قیمت سے"),
        "age" to Named("عمر کیلکولیٹر", "ہجری اور عیسوی سالوں میں"),
        "fidya" to Named("فدیہ و کفارہ", "چھوٹے روزے اور ٹوٹی قسمیں"),
        "mosques" to Named("قریبی مساجد", "سب سے قریبی مساجد، راستے کے ساتھ"),
        "fasting" to Named("روزوں کا حساب", "رمضان، قضا اور نفلی روزے"),
        "prayerlog" to Named("نمازوں کا حساب", "پانچ نمازیں اور قضا"),
        "kids" to Named("بچوں کا گوشہ", "چھوٹی سورتیں، اللہ کے نام، دعائیں اور ستاروں کا چارٹ"),
    )
    override val toolKeywords = mapOf(
        "zakat" to "زکوۃ زکاۃ زکات مال سونا چاندی نصاب رقم بچت شیئرز حصص صدقہ خیرات zakat zakaat",
        "inheritance" to "وراثت میراث ترکہ ترکے ورثاء وارث فرائض وصیت wirasat virasat",
        "prayer" to "نماز صلوۃ صلاۃ اذان اوقات وقت فجر ظہر عصر مغرب عشاء namaz salah azan",
        "qibla" to "قبلہ کعبہ مکہ قطب نما کمپاس سمت رخ qibla kaaba",
        "hijri" to "ہجری عیسوی تاریخ کیلنڈر تقویم تبدیلی اسلامی ام القری چاند hijri",
        "events" to "رمضان عید عرفہ عاشورہ محرم تہوار ایام شب قدر ramzan eid",
        "tasbih" to "تسبیح ذکر اذکار کاؤنٹر گنتی وظیفہ tasbeeh zikr",
        "adhkar" to "اذکار ذکر دعا دعائیں حصن المسلم صبح شام سونا رمضان azkar",
        "fitr" to "فطرہ فطرانہ صدقہ فطر صاع عید fitrana",
        "age" to "عمر سالگرہ پیدائش سال umar",
        "fidya" to "فدیہ کفارہ قسم روزہ روزے کھانا مسکین fidya kaffara",
        "mosques" to "مسجد مساجد جامع مسجد قریب نقشہ راستہ جماعت masjid mosque",
        "fasting" to "روزہ روزے صوم رمضان قضا نفل سنت سحری افطار عرفہ عاشورہ تاسوعا شوال ایام بیض پیر جمعرات",
        "prayerlog" to "نماز نمازیں حساب ریکارڈ قضا چھوٹی ہوئی جماعت عذر لگاتار فجر ظہر عصر مغرب عشاء prayer log",
        "kids" to "بچے بچہ بچوں حفظ پارہ عم چھوٹی سورتیں اسماء الحسنیٰ اللہ کے نام دعائیں ستارے سیکھنا kids",
    )
    override val toolsTitle = "ٹولز"
    override fun nextPrayerIn(city: String) = "اگلی نماز · $city"
    override val searchHint = "ٹولز، شہر، اذکار تلاش کریں…"

    // ---------- تلاش ----------
    override val searchTitle = "تلاش"
    override val searchToolsGroup = "ٹولز"
    override val searchCitiesGroup = "شہر"
    override val searchPrayersGroup = "آج کے اوقات نماز"
    override val searchEventsGroup = "اسلامی ایام"
    override val searchDhikrGroup = "اذکار"
    override val searchSettingsGroup = "ترتیبات"
    override val searchEmpty = "ٹولز، شہر، اذکار، اسلامی ایام اور ترتیبات تلاش کریں"
    override val setAsMyCity = "اوقات نماز کے لیے منتخب کریں"
    override fun searchNoResults(q: String) = "”${q}“ کے لیے کوئی نتیجہ نہیں"

    // ---------- نماز ----------
    override val prayers = mapOf(
        "fajr" to "فجر", "sunrise" to "طلوع آفتاب", "dhuhr" to "ظہر",
        "asr" to "عصر", "maghrib" to "مغرب", "isha" to "عشاء"
    )
    override val prayerTitle = "اوقات نماز"
    override fun nextPrayerLabel(name: String) = "اگلی نماز: $name"
    override fun atTime(time: String) = "بوقت $time"
    override val prevDay = "پچھلا دن"
    override val nextDay = "اگلا دن"
    override val monthTable = "ماہانہ نقشۂ اوقات"
    override val hideMonthTable = "نقشہ چھپائیں"
    override fun monthTableTitle(m: Int, y: Int) = "${gregMonths[m - 1]} $y کے اوقات نماز"
    override val colDay = "تاریخ"
    override val locationAndMethod = "مقام اور طریقۂ حساب"
    override val useMyLocation = "میرا موجودہ مقام استعمال کریں"
    override val locating = "آپ کا مقام معلوم کیا جا رہا ہے…"
    override val orPickCity = "یا شہر منتخب کریں"
    override val pickCity = "شہر منتخب کریں"
    override val searchCity = "شہر تلاش کریں"
    override val myLocation = "میرا مقام"
    override val calcMethod = "طریقۂ حساب"
    override val methods = mapOf(
        "makkah" to "ام القریٰ (سعودی عرب)",
        "mwl" to "رابطہ عالم اسلامی",
        "egypt" to "مصری جنرل سروے اتھارٹی",
        "dubai" to "متحدہ عرب امارات (دبئی)",
        "kuwait" to "کویت",
        "qatar" to "قطر",
        "jordan" to "اردن",
        "palestine" to "فلسطین (دار الافتاء)",
        "lebanon" to "لبنان (دار الفتویٰ)",
        "syria" to "شام",
        "libya" to "لیبیا",
        "bahrain" to "بحرین",
        "brunei" to "برونائی",
        "azerbaijan" to "مسلمانانِ قفقاز بورڈ (آذربائیجان)",
        "uzbekistan" to "مسلمانانِ ازبکستان دینی بورڈ",
        "kazakhstan" to "مسلمانانِ قازقستان روحانی انتظامیہ",
        "tatarstan" to "مسلمانانِ تاتارستان روحانی انتظامیہ",
        "uk" to "لندن متحدہ نظام الاوقات (برطانیہ)",
        "paris" to "جامع مسجد پیرس",
        "europe" to "متحدہ یورپی طریقہ (استنبول 2021)",
        "bosnia" to "اسلامی کمیونٹی بوسنیا و ہرزیگووینا",
        "morocco" to "مراکش",
        "algeria" to "الجزائر",
        "tunisia" to "تیونس",
        "karachi" to "جامعۃ العلوم الاسلامیہ، کراچی",
        "turkey" to "Diyanet (ترکیہ)",
        "tehran" to "انسٹی ٹیوٹ آف جیو فزکس، تہران یونیورسٹی",
        "indonesia" to "وزارت مذہبی امور (انڈونیشیا)",
        "malaysia" to "JAKIM (ملائیشیا)",
        "singapore" to "MUIS (سنگاپور)",
        "russia" to "روسی مسلمانوں کی دینی انتظامیہ",
        "isna" to "شمالی امریکہ (ISNA)",
        "france" to "فرانس کی اسلامی تنظیموں کا اتحاد",
    )
    override val asrMethod = "عصر کا حساب"
    override val asrStandard = "جمہور (شافعی، مالکی، حنبلی)"
    override val asrHanafi = "حنفی"
    override val latLng = "عرض بلد / طول بلد"
    override val adhanAlert = "اذان کی اطلاع"
    override val adhanAlertDesc = "ہر نماز کا وقت شروع ہونے پر اطلاع"
    override val timesMayDiffer = "اوقات آپ کے ملک کے سرکاری کیلنڈر سے ایک دو منٹ مختلف ہو سکتے ہیں۔"
    override fun endsAt(t: String) = "ختم $t"
    override fun iqamaAt(t: String) = "اقامت $t"
    override val iqamaTitle = "اقامت کے اوقات"
    override val iqamaDesc = "آپ کی مسجد میں اذان اور اقامت کے درمیان منٹ؛ 0 سے چھپ جائے گی۔"
    override val prayerEndsNote = "فجر کا وقت طلوعِ آفتاب پر، ظہر کا عصر کے داخل ہونے پر، عصر کا غروبِ آفتاب پر (سورج زرد ہونے تک تاخیر مکروہ ہے)، اور مغرب کا سرخ شفق غائب ہونے پر ختم ہوتا ہے؛ عشاء کا مختار وقت آدھی رات تک ہے اور ضرورت کا وقت فجر تک رہتا ہے۔"
    override val locationFound = "مقام مل گیا ✓"
    override val locationFailed = "آپ کا مقام معلوم نہیں ہو سکا۔ یقینی بنائیں کہ لوکیشن سروس آن ہے۔"
    override val locationDenied = "مقام کی اجازت نہیں دی گئی۔ فہرست سے اپنا شہر منتخب کریں۔"
    override val cities = mapOf(
        "makkah" to "مکہ مکرمہ", "madinah" to "مدینہ منورہ", "riyadh" to "ریاض", "jeddah" to "جدہ",
        "dammam" to "دمام", "abha" to "ابہا", "dubai" to "دبئی", "abudhabi" to "ابوظہبی", "sharjah" to "شارجہ",
        "kuwait" to "کویت سٹی", "doha" to "دوحہ", "manama" to "منامہ", "muscat" to "مسقط",
        "cairo" to "قاہرہ", "alexandria" to "اسکندریہ", "aswan" to "اسوان", "amman" to "عمّان",
        "jerusalem" to "بیت المقدس (القدس)", "gaza" to "غزہ", "beirut" to "بیروت", "damascus" to "دمشق", "aleppo" to "حلب",
        "baghdad" to "بغداد", "basra" to "بصرہ", "erbil" to "اربیل", "sanaa" to "صنعاء", "aden" to "عدن",
        "khartoum" to "خرطوم", "tripoli" to "طرابلس", "benghazi" to "بن غازی", "tunis" to "تیونس",
        "algiers" to "الجزائر", "oran" to "وہران", "rabat" to "رباط", "casablanca" to "کاسابلانکا",
        "marrakesh" to "مراکش", "nouakchott" to "نواکشوط", "mogadishu" to "موغادیشو", "djibouti" to "جبوتی",
        "istanbul" to "استنبول", "ankara" to "انقرہ", "karachi" to "کراچی", "lahore" to "لاہور",
        "islamabad" to "اسلام آباد", "delhi" to "دہلی", "mumbai" to "ممبئی", "hyderabad" to "حیدرآباد",
        "dhaka" to "ڈھاکہ", "chittagong" to "چٹاگانگ", "kabul" to "کابل", "tehran" to "تہران", "mashhad" to "مشہد",
        "tashkent" to "تاشقند", "baku" to "باکو", "almaty" to "الماتی", "moscow" to "ماسکو", "kazan" to "قازان",
        "grozny" to "گروزنی", "kualalumpur" to "کوالالمپور", "penang" to "پینانگ", "singapore" to "سنگاپور",
        "brunei" to "بندر سری بیگاوان", "jakarta" to "جکارتہ", "surabaya" to "سورابایا", "bandung" to "بانڈونگ",
        "medan" to "میدان", "makassar" to "ماکاسر", "lagos" to "لاگوس", "kano" to "کانو", "dakar" to "ڈاکار",
        "sarajevo" to "سرائیوو", "london" to "لندن", "birmingham" to "برمنگھم", "paris" to "پیرس",
        "marseille" to "مارسے", "lyon" to "لیون", "brussels" to "برسلز", "amsterdam" to "ایمسٹرڈیم",
        "berlin" to "برلن", "hamburg" to "ہیمبرگ", "cologne" to "کولون", "munich" to "میونخ",
        "vienna" to "ویانا", "stockholm" to "اسٹاک ہوم", "newyork" to "نیویارک", "chicago" to "شکاگو",
        "losangeles" to "لاس اینجلس", "toronto" to "ٹورنٹو", "montreal" to "مونٹریال", "sydney" to "سڈنی",
    )
    override val palestine = "فلسطین"

    // ---------- اطلاعات ----------
    override val channelName = "اوقات نماز"
    override val channelDesc = "ہر نماز کا وقت شروع ہونے پر اطلاع"
    override fun prayerNowTitle(prayer: String) = "نماز $prayer کا وقت ہو گیا"
    override fun prayerNowText(city: String) = "$city — حی علی الصلوٰۃ"
    // ---------- Adhan & alerts ----------
    override val adhanSettings = "اذان اور اطلاعات"
    override val adhanSettingsSub = "مؤذن، ہر نماز کی اطلاع اور ارتعاش"
    override val alertPerPrayer = "ہر نماز کی اطلاع"
    override val alertModeAdhan = "اذان"
    override val alertModeVibrate = "صرف ارتعاش"
    override val alertModeSilent = "خاموش اطلاع"
    override val alertModeOff = "کوئی اطلاع نہیں"
    override val alertModesHint = "«اذان» پوری اذان چلاتا ہے، «صرف ارتعاش» آواز کے بغیر تھرتھراتا ہے، «خاموش اطلاع» بغیر آواز کے اطلاع دکھاتا ہے، اور «کوئی اطلاع نہیں» اس نماز کے لیے کچھ نہیں بھیجتا۔"
    override val endAlertTitle = "وقت ختم ہونے سے پہلے"
    override val endAlertHint = "نماز کا وقت ختم ہونے سے کچھ دیر پہلے عام اطلاعی آواز کے ساتھ ایک نرم یاد دہانی۔ ہر وقت کا اختتام وہی ہے جو اوقاتِ نماز کے صفحے پر دکھایا جاتا ہے: فجر طلوعِ آفتاب پر، ظہر عصر کے داخل ہونے پر، عصر غروبِ آفتاب پر، مغرب شفق غائب ہونے پر، اور عشاء آدھی رات کو۔"
    override val endAlertBefore = "اختتام سے کتنے منٹ پہلے"
    override fun endAlertNotice(prayer: String, n: Int) = "$prayer کا وقت ختم ہونے میں $n منٹ باقی ہیں"
    override fun endAlertBody(t: String) = "اس کا وقت $t پر ختم ہوگا — ابھی نماز پڑھنے کا وقت باقی ہے۔"
    override val muezzinTitle = "مؤذن"
    override val fajrAdhanTitle = "فجر کی اذان"
    override val fajrAdhanHint = "فجر کی اذان میں «الصلاة خير من النوم» (نماز نیند سے بہتر ہے) کا اضافہ ہوتا ہے۔"
    override val fajrSameAsOthers = "باقی نمازوں کی طرح"
    override val muezzinNames = mapOf(
        "asim" to "عاصم جاوید",
        "klcc" to "مسجد KLCC، کوالالمپور",
        "mirza" to "معظم بیگ مرزا، احمد آباد",
        "adam" to "آدم (Wikimedia Commons)",
        "kalkan_fajr" to "فجر — کالکان، ترکی",
        "madinah" to "مسجدِ نبوی، مدینہ منورہ",
        "andrewler" to "اینڈریولر (Wikimedia Commons)",
        "aaqib" to "عاقب عزیز",
        "fouad" to "فؤاد اذان",
        "fouad_fajr" to "فجر — فؤاد اذان",
        "kas_fajr" to "فجر — کاش، ترکی",
        "malmo_fajr" to "فجر — بسیم عزمی، مالمو",
        "shalqar" to "شالقار مسجد، قازقستان",
    )
    override val playAdhan = "اذان سنیں"
    override val stopAdhan = "روکیں"
    override val vibrationTitle = "ارتعاش کا انداز"
    override val vibeNames = mapOf("short" to "مختصر", "double" to "دو تھپکیاں", "triple" to "تین تھپکیاں", "long" to "طویل", "heartbeat" to "دھڑکن", "pulse" to "تین جھٹکے", "wave" to "لہر", "rise" to "بڑھتا ہوا", "gentle" to "ہلکا", "strong" to "زوردار", "knock" to "دستک", "rapid" to "تیز تیز")
    override val tryVibration = "ارتعاش آزمائیں"
    override val adhanStopHint = "اذان روکنے کے لیے اطلاع میں «روکیں» یا آواز کا کوئی بٹن دبائیں۔ فون خاموش یا ارتعاش پر ہو تو اطلاع اسی کے مطابق ہوگی۔"
    override val adhanIosNote = "iPhone اطلاع کی آواز کو 30 سیکنڈ تک محدود رکھتا ہے، اس لیے اطلاع میں اذان کا ابتدائی حصہ سنائی دیتا ہے، اور نماز کے وقت میزان کھلا ہو تو پوری اذان چلتی ہے۔ اطلاعات iPhone کے اپنے انداز سے تھرتھراتی ہیں (Settings › Sounds & Haptics)؛ یہاں کے انداز میزان کھلا ہونے پر محسوس ہوتے ہیں۔"
    override val recordingSources = "ریکارڈنگ کے ماخذ"

    // ---------- قبلہ ----------
    override val qiblaTitle = "سمت قبلہ"
    override val noCompass = "آپ کے آلے میں قطب نما نہیں ہے۔ نیچے دیے گئے زاویے کے مطابق اس کا رخ خود درست کریں۔"
    override val facingQibla = "✓ آپ کا رخ قبلہ کی طرف ہے"
    override fun turnRight(deg: Int) = "فون کو ${deg}° دائیں گھمائیں"
    override fun turnLeft(deg: Int) = "فون کو ${deg}° بائیں گھمائیں"
    override val qiblaAngle = "حقیقی شمال سے قبلہ کا زاویہ"
    override fun towards(dir: String) = "$dir کی طرف"
    override val directions = listOf("شمال", "شمال مشرق", "مشرق", "جنوب مشرق", "جنوب", "جنوب مغرب", "مغرب", "شمال مغرب")
    override val location = "مقام"
    override val distanceToKaaba = "کعبہ سے فاصلہ"
    override val phoneHeading = "فون کا رخ"
    override val compassLowAccuracy = "قطب نما کی درستی کم ہے: اسے کیلیبریٹ کرنے کے لیے فون کو 8 کی شکل میں گھمائیں، اور دھات اور برقی آلات سے دور رہیں۔"
    override val qiblaTip = "مقام بدلنے کے لیے اوقات نماز کا صفحہ استعمال کریں۔ درست ریڈنگ کے لیے فون کو سیدھا لٹا کر اور دھات سے دور رکھیں۔"

    // ---------- قریبی مساجد ----------
    override val mosquesTitle = "قریبی مساجد"
    override val mosquesSubtitle = "آپ کے سب سے قریب مساجد"
    override val mosque = "مسجد"
    override val unitM = "میٹر"
    override val mosquesLoading = "قریبی مساجد تلاش کی جا رہی ہیں…"
    override val mosquesEmpty = "قریب کوئی مسجد نہیں ملی"
    override val mosquesEmptyHint = "ممکن ہے آپ کے علاقے کی مساجد ابھی نقشے پر درج نہ ہوں۔ نقشے کی ایپ میں تلاش کر کے دیکھیں۔"
    override val mosquesError = "مساجد لوڈ نہیں ہو سکیں"
    override val mosquesErrorHint = "اپنا انٹرنیٹ کنکشن چیک کریں اور دوبارہ کوشش کریں۔"
    override val mosquesLocationFailed = "آپ کا مقام معلوم نہیں ہو سکا۔ یقینی بنائیں کہ لوکیشن سروس آن ہے، پھر دوبارہ کوشش کریں۔"
    override val mosquesNeedLocation = "قریبی مساجد دیکھنے کے لیے میزان کو اپنا مقام استعمال کرنے کی اجازت دیں، یا اوقات نماز کے صفحے پر اپنا شہر منتخب کریں۔"
    override fun mosquesNearSaved(place: String) = "ایپ میں محفوظ مقام ${place} کے قریب کی مساجد دکھائی جا رہی ہیں۔"
    override val openInMaps = "نقشے میں تلاش کریں"
    override val mosqueDirections = "مسجد تک راستہ"
    override val appleMaps = "Apple Maps"
    override val googleMaps = "Google Maps"
    override val osmAttribution = "© OpenStreetMap کے معاونین"
    override val mosquesPrivacyOsm = "تلاش کے لیے آپ کا اندازاً مقام (تقریباً 100 میٹر تک) OpenStreetMap سروس کو بھیجا جاتا ہے، بغیر کسی ایسی چیز کے جو آپ یا آپ کے آلے کی شناخت کرے۔ میزان اسے محفوظ نہیں کرتا۔"
    override val mosquesPrivacyApple = "تلاش کے لیے آپ کا مقام Apple Maps کو بھیجا جاتا ہے، جیسے Maps ایپ میں ہوتا ہے۔ میزان اسے محفوظ نہیں کرتا۔"
    override val mosquesMap = "قریبی مساجد کا نقشہ"

    // ---------- تسبیح ----------
    override val tasbihTitle = "ڈیجیٹل تسبیح"
    override val tasbihSubtitle = "گننے کے لیے دائرے کو چھوئیں"
    override val modeFree = "آزاد ذکر"
    override val modeAfterPrayer = "نماز کے بعد"
    override fun ofGoal(n: Int) = "$n میں سے"
    override val nextDhikr = "اگلے ذکر کی طرف بڑھیں"
    override val completedHundred = "اللہ قبول فرمائے ✓ آپ نے سو مکمل کر لیے"
    override fun completedN(n: Int) = "$n مکمل ✓"
    override val reset = "ری سیٹ"
    override val undo = "کالعدم"
    override val chooseDhikr = "ذکر منتخب کریں"
    override val targetCount = "ہدف کی تعداد"
    override val yourStats = "آپ کے اعداد و شمار"
    override val roundsDone = "مکمل چکر"
    override val todayCount = "آج"
    override val totalCount = "مجموعی"
    override val dhikrLabels = listOf(
        "سبحان اللہ", "الحمد للہ", "اللہ اکبر", "لا الٰہ الا اللہ", "استغفر اللہ",
        "سبحان اللہ وبحمدہ", "سبحان اللہ العظیم", "لا حول ولا قوۃ الا باللہ", "نبی ﷺ پر درود",
    )
    override val dhikrMeanings = listOf(
        "اللہ پاک ہے",
        "تمام تعریفیں اللہ کے لیے ہیں",
        "اللہ سب سے بڑا ہے",
        "اللہ کے سوا کوئی معبود نہیں",
        "میں اللہ سے بخشش مانگتا ہوں",
        "اللہ پاک ہے اور اسی کی حمد ہے",
        "اللہ پاک ہے، جو عظمت والا ہے",
        "اللہ کی مدد کے بغیر نہ کوئی طاقت ہے نہ قوت",
        "اے اللہ! محمد ﷺ پر رحمتیں نازل فرما",
    )
    override val tamamMeaning = "اللہ کے سوا کوئی معبود نہیں، وہ اکیلا ہے، اس کا کوئی شریک نہیں۔ اسی کی بادشاہی ہے اور اسی کے لیے سب تعریف ہے، اور وہ ہر چیز پر قادر ہے۔"
    override val tapToCount = "گننے کے لیے چھوئیں"

    // ---------- زکوٰۃ ----------
    override val zakatTitle = "زکوٰۃ کیلکولیٹر"
    override val zakatSubtitle = "اس مال کا 2.5% جو نصاب کو پہنچے اور اس پر قمری سال گزر جائے"
    override val partCash = "نقدی اور بیلنس"
    override val partReceivables = "قابل وصول قرضے"
    override val partGold = "سونا"
    override val partSilver = "چاندی"
    override val partStocks = "شیئرز"
    override val partTrade = "مال تجارت"
    override val enterGoldPrice = "نصاب معلوم کرنے کے لیے سونے کی قیمت درج کریں"
    override val enterSilverPrice = "نصاب معلوم کرنے کے لیے چاندی کی قیمت درج کریں"
    override val nisabReached = "✓ آپ کا مال نصاب کو پہنچ گیا — زکوٰۃ واجب ہے"
    override val belowNisab = "نصاب سے کم — زکوٰۃ واجب نہیں"
    override val enterAssets = "اپنے اثاثے درج کریں"
    override val zakatDue = "واجب الادا زکوٰۃ"
    override val totalAssets = "کل قابل زکوٰۃ اثاثے"
    override val deductedDebts = "منہا کیے گئے قرضے"
    override val netBase = "خالص قابل زکوٰۃ مال"
    override val nisabValue = "نصاب کی مالیت"
    override val approxEquals = "تقریباً برابر"
    override fun goldGrams24(g: String) = "$g گرام 24 قیراط سونا"
    override val shareResult = "نتیجہ شیئر کریں"
    override fun zakatShareText(zakat: String, base: String) = "میری واجب الادا زکوٰۃ: $zakat (قابل زکوٰۃ مال $base)"
    override val settingsAndPrices = "ترتیبات اور قیمتیں"
    override val currency = "کرنسی"
    override val nisabBasis = "نقدی کے لیے نصاب کا معیار"
    override val nisabGold = "سونا (85 گرام)"
    override val nisabSilver = "چاندی (595 گرام)"
    override val goldPrice24 = "24 قیراط سونے کی فی گرام قیمت"
    override val goldPriceHint = "کسی سنار یا اپنے ملک کی معتبر ریٹ ویب سائٹ سے"
    override val silverPrice = "چاندی کی فی گرام قیمت (اختیاری)"
    override val cashSection = "نقدی اور بیلنس"
    override val cashInHand = "ہاتھ میں نقدی"
    override val bankBalances = "بینک اور والیٹ بیلنس"
    override val receivablesField = "آپ کے دیے ہوئے قرضے جن کی واپسی متوقع ہے"
    override val otherMoney = "دیگر رقوم"
    override val goldSilverSection = "سونا اور چاندی (گرام میں)"
    override fun goldKarat(k: Int) = "$k قیراط سونا"
    override val pureSilver = "خالص چاندی"
    override val includeJewelry = "زیر استعمال زیورات بھی شامل کریں (احناف کا قول، اور زیادہ محتاط)"
    override val jewelryField = "ان میں سے زیر استعمال زیورات (21 قیراط کے مساوی)"
    override val jewelryHint = "جمہور کے نزدیک ذاتی استعمال کے زیورات پر زکوٰۃ نہیں، اس لیے انہیں نکال دیا جاتا ہے"
    override val investSection = "سرمایہ کاری اور تجارت"
    override val stocksTrade = "خرید و فروخت کے لیے شیئرز (مارکیٹ ویلیو)"
    override val stocksLong = "طویل مدتی شیئرز (قابل زکوٰۃ حصہ)"
    override val tradeGoods = "مال تجارت (اسٹاک کی مالیت)"
    override val deductSection = "کٹوتیاں"
    override val debtsField = "آپ پر واجب قرضے جو اس سال ادا کرنے ہیں"
    override val debtsHint = "صرف زکوٰۃ کے سال میں واجب الادا قسطیں"
    override val breakdownTitle = "مال کی قسم کے لحاظ سے زکوٰۃ"
    override val zakatNote = "آپ کا ڈیٹا صرف آپ کے آلے پر رہتا ہے۔ اللہ تعالیٰ نے سورۃ التوبہ (9:60) میں زکوٰۃ کے آٹھ مصارف بیان فرمائے ہیں۔"

    // ---------- صدقۂ فطر ----------
    override val fitrTitle = "صدقۂ فطر"
    override val fitrSubtitle = "نماز عید سے پہلے ادا کیا جاتا ہے"
    override val foodAmountDue = "ادا کی جانے والی غذا کی مقدار"
    override val totalCashValue = "کل نقد مالیت"
    override fun forPeople(n: Int) = if (n == 1) "1 فرد کی طرف سے" else "$n افراد کی طرف سے"
    override val peopleCount = "جن کی طرف سے ادا کر رہے ہیں (اپنے سمیت)"
    override val modeFood = "غذا (صاع)"
    override val modeMoney = "نقد قیمت"
    override val foodType = "غذا کی قسم"
    override val foods = mapOf(
        "rice" to "چاول", "riceSafe" to "چاول (زیادہ محتاط)", "wheat" to "گندم",
        "dates" to "کھجور", "barley" to "جَو", "other" to "دوسری مقدار…",
    )
    override fun approxKg(kg: String) = "تقریباً $kg کلو"
    override val saWeight = "ایک صاع کا وزن (کلو میں)"
    override val kgPrice = "فی کلو قیمت (اختیاری)"
    override val kgPriceHint = "غذا کی تخمینی لاگت جاننے کے لیے"
    override val saPerPerson = "فی کس ایک صاع"
    override val approxCost = "تخمینی لاگت"
    override val valuePerPerson = "فی کس صدقۂ فطر کی رقم"
    override val valuePerPersonHint = "ہر سال آپ کے ملک کا سرکاری ادارہ اعلان کرتا ہے"
    override val valueNote = "قیمت ادا کرنا احناف کا قول ہے؛ جمہور غذا دیتے ہیں۔"
    override val fitrTimingNote = "ادائیگی کا وقت: نماز عید سے پہلے۔ ایک دو دن پہلے بھی دیا جا سکتا ہے، لیکن بغیر عذر نماز کے بعد تک مؤخر کرنا جائز نہیں۔ یہ فقراء اور مساکین کو دیا جاتا ہے۔"

    // ---------- فدیہ و کفارہ ----------
    override val fidyaTitle = "فدیہ و کفارہ"
    override val fidyaSubtitle = "کھانا کھلانے کی مقدار، کلو اور قیمت میں"
    override val tabFidya = "روزے کا فدیہ"
    override val tabOath = "قسم"
    override val tabIntercourse = "جماع"
    override val fidyaResult = "چھوٹے روزوں کا فدیہ"
    override fun fidyaSub(days: Int) = (if (days == 1) "1 دن" else "$days دنوں") + " کا — ہر دن کے بدلے ایک مسکین"
    override val fidyaNote = "اس شخص کے لیے جو مستقل طور پر روزہ رکھنے سے عاجز ہو، جیسے بہت بوڑھا یا ایسا مریض جس کی شفا کی امید نہ ہو۔ تمام دنوں کا کھانا ایک مسکین کو بھی دیا جا سکتا ہے اور کئی مساکین کو بھی۔"
    override val oathResult = "قسم کا کفارہ"
    override fun oathSub(oaths: Int) = if (oaths > 1) "$oaths کفارے × 10 مساکین" else "10 مساکین کو کھانا کھلانا"
    override val oathAlternative = "استطاعت نہ ہو تو"
    override fun fastDays(n: Int) = if (n == 1) "1 دن کا روزہ" else "$n دن کے روزے"
    override val oathNote = "دس مساکین کو کھانا کھلانا، یا انہیں کپڑے پہنانا، یا ایک غلام آزاد کرنا؛ جو اس کی استطاعت نہ رکھے وہ تین دن روزے رکھے (سورۃ المائدہ 5:89)۔"
    override val intercourseResult = "رمضان کے دن میں جماع کا کفارہ"
    override val intercourseSub = "روزوں کی طاقت نہ ہو تو 60 مساکین کو کھانا"
    override val ifStartToday = "اگر آج روزے شروع کریں تو اختتام ہوگا"
    override val twoMonthsDuration = "دو قمری مہینوں کی مدت"
    override val intercourseNote = "ترتیب وار: غلام آزاد کرنا؛ ممکن نہ ہو تو مسلسل دو مہینے روزے رکھنا؛ اس کی طاقت نہ ہو تو ساٹھ مساکین کو کھانا کھلانا — ساتھ ہی اس دن کی قضا اور توبہ۔"
    override val daysField = "دنوں کی تعداد"
    override val oathsField = "کفاروں کی تعداد"
    override val feedMeasure = "فی مسکین غذا کی مقدار"
    override val muddOption = "ایک مُد — تقریباً 0.75 کلو (مالکی و شافعی)"
    override val halfSaOption = "نصف صاع — تقریباً 1.5 کلو (معاصر فتاویٰ)"
    override val poorCount = "مساکین / کھانوں کی تعداد"
    override val approxValue = "تخمینی قیمت"

    // ---------- Fasting tracker ----------
    override val fastingTitle = "روزہ"
    override val fastingSubtitle = "رمضان، قضا اور نفلی روزے"
    override val fastingNow = "آج آپ روزے سے ہیں"
    override val fastingVoluntaryToday = "آج نفلی روزہ"
    override val fastingTodayHint = "آج روزہ ہو تو اسے آن کریں: سحری کے اختتام اور افطار تک الٹی گنتی دکھائی دے گی اور دن درج ہو جائے گا۔"
    override val fastingForbiddenToday = "آج عید یا ایامِ تشریق میں سے ہے، جن میں روزہ نہیں رکھا جاتا۔"
    override val fastingFasted = "روزہ رکھا"
    override val fastingMissed = "چھوٹ گیا"
    override val fastingUnmarked = "نشان نہیں"
    override val fastingRamadanHint = "دن پر ٹیپ کریں تو روزہ نشان زد ہوگا، دوبارہ ٹیپ پر چھوٹا ہوا، اور تیسری بار مٹ جائے گا۔ چھوٹے ہوئے دن قضا میں شامل ہو جاتے ہیں۔"
    override val fastingQadaTitle = "قضا روزے"
    override val fastingQadaOwed = "باقی قضا روزے"
    override val fastingMadeUp = "ایک قضا رکھ لی"
    override val fastingHistory = "ریکارڈ"
    override val fastingNothingYet = "ابھی کچھ درج نہیں"
    override val fastingLogAdded = "ایک دن شامل"
    override val fastingLogRemoved = "ایک دن حذف"
    override val fastingLogMadeUp = "ایک قضا ادا"
    override val fastingLogMissed = "رمضان میں چھوٹا"
    override val fastingSunnahTitle = "نفلی روزے"
    override val fastingUpcoming = "آنے والے دن"
    override val fastingKinds = mapOf(
        "arafah" to "یومِ عرفہ", "tasua" to "تاسوعا", "ashura" to "عاشورہ", "shawwal" to "شوال کے چھ روزے", "white" to "ایامِ بیض", "monday" to "پیر", "thursday" to "جمعرات",
    )
    override val fastingLogged = "درج نفلی روزے"
    override fun fastingShawwal(done: Int) = "شوال کے چھ روزے: 6 میں سے ${done}"
    override val fastingRemind = "ایک دن پہلے شام کو یاد دلائیں"
    override fun fastingRemindDesc(time: String) = "نفلی روزے سے پہلے والی شام ${time} بجے اطلاع"
    override fun fastingRemindTitle(what: String) = "کل: ${what}"
    override val fastingRemindBody = "کل کے نفلی روزے کی یاد دہانی"
    override val fastingChannel = "روزے کی یاد دہانیاں"

    // ---------- Prayer log ----------
    override val plogTitle = "نمازوں کا حساب"
    override val plogSubtitle = "پانچ نمازیں اور قضا"
    override val plogHint = "نماز پڑھنے کے بعد اس پر ٹیپ کریں؛ مزید اختیارات کے لیے دبا کر رکھیں"
    override val plogOnTime = "وقت پر"
    override val plogJamaah = "جماعت سے"
    override val plogLate = "وقت کے بعد"
    override val plogMissed = "چھوٹ گئی"
    override val plogToQada = "قضا کی فہرست میں"
    override val plogExcused = "عذر"
    override val plogClear = "نشان ہٹائیں"
    override val plogUnmarked = "نشان نہیں"
    override val plogNotYet = "ابھی اس کا وقت نہیں ہوا"
    override val plogOptions = "نشان کے اختیارات"
    override val plogToday = "آج کی نمازیں"
    override fun plogOf(done: Int) = "5 میں سے ${done}"
    override val plogDayFull = "مکمل دن"
    override val plogDayExcused = "عذر کا دن"
    override val plogExcuseDay = "اس دن کو عذر کا دن شمار کریں"
    override val plogExcuseUndo = "عذر ہٹائیں"
    override val plogExcuseDesc = "مثلاً حیض یا نفاس میں: اس دن کی نمازیں شمار نہیں ہوتیں اور لگاتار مکمل دنوں کا سلسلہ جاری رہتا ہے۔"
    override val plogProgress = "پیش رفت"
    override val plogWeek = "پچھلے 7 دن"
    override val plogPartial = "کچھ نمازیں"
    override val plogRate = "ادا کی گئیں"
    override val plogStreak = "لگاتار مکمل دن"
    override val plogEmptyTitle = "ایک نماز سے آغاز کریں"
    override val plogEmptyBody = "آج پڑھی ہوئی کسی بھی نماز پر ٹیپ کریں۔ یہ حساب صرف آپ کا ہے؛ آپ کے آلے پر اور آپ کے بیک اپ میں محفوظ رہتا ہے۔"
    override val plogProgressEmpty = "پہلی نماز درج کرنے کے بعد آپ کے دن یہاں نظر آئیں گے۔"
    override val plogQadaTitle = "قضا نمازیں"
    override val plogQadaLeft = "باقی قضا نمازیں"
    override val plogQadaAuto = "«چھوٹ گئی» کے نشان والی نماز یہاں خود بخود شامل ہو جاتی ہے۔"
    override val plogQadaDone = "ایک قضا پڑھ لی"
    override fun plogQadaPlan(days: String) = "روزانہ ہر نماز کی ایک قضا پڑھنے سے: ${days}"

    // ---------- ہجری تاریخ ----------
    override val hijriTitle = "ہجری تاریخ"
    override val hijriSubtitle = "ام القریٰ کیلنڈر"
    override val correspondingHijri = "مطابق ہجری تاریخ"
    override val correspondingGreg = "مطابق عیسوی تاریخ"
    override val enterGregYear = "1882 اور 2174 کے درمیان سال درج کریں"
    override val enterHijriYear = "1300 اور 1600 کے درمیان ہجری سال درج کریں"
    override val gregToHijri = "عیسوی ← ہجری"
    override val hijriToGreg = "ہجری ← عیسوی"
    override val todayDate = "آج کی تاریخ"
    override val prevMonth = "پچھلا مہینہ"
    override val nextMonth = "اگلا مہینہ"
    override val calendarHint = "بڑا عدد ہجری ہے اور چھوٹا عیسوی۔ کسی دن کو تبدیل کرنے کے لیے اسے چھوئیں۔"
    override val moonNote = "رؤیت ہلال کے فرق کی وجہ سے بعض ممالک میں تاریخ ایک دن مختلف ہو سکتی ہے۔"

    // ---------- عمر ----------
    override val ageTitle = "عمر کیلکولیٹر"
    override val ageSubtitle = "ہجری اور عیسوی سالوں میں"
    override val ageGregorian = "آپ کی عمر (عیسوی)"
    override fun ymd(y: Int, m: Int, d: Int) = "${ur(y.toLong(), "سال", "سال")} ${ur(m.toLong(), "مہینہ", "مہینے")} ${ur(d.toLong(), "دن", "دن")}"
    override fun inHijri(age: String) = "ہجری: $age"
    override val birthGreg = "تاریخ پیدائش (عیسوی)"
    override val birthHijri = "تاریخ پیدائش (ہجری)"
    override val birthWeekday = "پیدائش کا دن"
    override val nextBirthday = "اگلی سالگرہ"
    override val birthdayToday = "آج 🎉"
    override val tileDays = "دن"
    override val tileWeeks = "ہفتے"
    override val tileHours = "گھنٹے"
    override val yourAge = "آپ کی عمر"
    override val birthAfterToday = "تاریخ پیدائش آج کے بعد کی ہے"
    override val enterBirth = "اپنی تاریخ پیدائش درج کریں"
    override val birthDate = "تاریخ پیدائش"
    override val gregorian = "عیسوی"
    override val hijri = "ہجری"

    // ---------- اسلامی ایام ----------
    override val eventsTitle = "اسلامی ایام"
    override val eventsSubtitle = "ام القریٰ کیلنڈر کے مطابق الٹی گنتی"
    override val events = mapOf(
        "ramadan" to Named("رمضان المبارک", "روزوں، قیام اللیل اور تلاوت قرآن کا مہینہ۔"),
        "lastTen" to Named("آخری عشرہ", "اسی میں شب قدر ہے جو ہزار مہینوں سے بہتر ہے۔"),
        "eidFitr" to Named("عید الفطر", "اس کی نماز سے پہلے صدقۂ فطر ادا کیا جاتا ہے۔"),
        "shawwal" to Named("شوال کے چھ روزے", "جس نے رمضان کے روزے رکھے پھر اس کے بعد شوال کے چھ روزے رکھے، گویا اس نے عمر بھر روزے رکھے (مسلم)۔"),
        "dhulHijjah" to Named("عشرۂ ذوالحجہ", "دنیا کے افضل ترین دن؛ ان میں نیک اعمال اور تکبیر مستحب ہیں۔"),
        "arafah" to Named("یوم عرفہ", "غیر حاجی کے لیے اس کا روزہ گزشتہ اور آئندہ سال کا کفارہ ہے (مسلم)۔"),
        "eidAdha" to Named("عید الاضحیٰ", "قربانی کا دن، جس کے بعد ایام تشریق کے تین دن ہیں۔"),
        "newYear" to Named("اسلامی سال نو", "نئے ہجری سال کا آغاز۔"),
        "ashura" to Named("یوم عاشورہ", "اس کا روزہ گزشتہ سال کا کفارہ ہے (مسلم)؛ اس کے ساتھ 9 محرم کا روزہ رکھنا مستحب ہے۔"),
    )
    override val unitDays = "دن"
    override val unitHours = "گھنٹے"
    override val unitMinutes = "منٹ"
    override val unitSeconds = "سیکنڈ"
    override val eventsNote = "تاریخیں تخمینی ہیں (ام القریٰ) اور آپ کے ملک میں رؤیت ہلال کے مطابق ایک دن مختلف ہو سکتی ہیں۔"

    // ---------- وراثت ----------
    override val inhTitle = "وراثت کیلکولیٹر"
    override val inhSubtitle = "علم فرائض کے مطابق ترکے کی تقسیم"
    override val aslLabel = "اصل مسئلہ"
    override val awlCase = "مسئلۂ عول (حصے ترکے سے بڑھ گئے)"
    override val raddCase = "مسئلۂ رد (زائد ترکہ واپس)"
    override val adilCase = "مسئلۂ عادلہ"
    override fun tashihFrom(n: Long) = "تصحیح: " + ur(n, "حصہ", "حصے")
    override val sharesTitle = "ہر وارث کا حصہ"
    override fun blockedBy(by: String) = "محجوب (حاجب: $by)"
    override fun perPerson(v: String) = "فی کس $v"
    override val shareDivision = "تقسیم شیئر کریں"
    override fun divisionShareText(list: String) = "تقسیم ترکہ: $list"
    override val listSeparator = "، "
    override val addHeirs = "نیچے دی گئی فہرست سے ورثاء شامل کریں"
    override val deceasedAndEstate = "میت اور ترکہ"
    override val deceasedMale = "میت مرد ہے"
    override val deceasedFemale = "میت عورت ہے"
    override val estateTotal = "کل ترکہ"
    override val funeralCosts = "تجہیز و تکفین کے اخراجات"
    override val deceasedDebts = "میت کے قرضے"
    override val bequest = "وصیت (غیر وارث کے لیے)"
    override val bequestHint = "قرضوں کے بعد باقی کے ایک تہائی سے زیادہ نہیں، الا یہ کہ ورثاء رضامند ہوں"
    override val netEstate = "قابل تقسیم خالص ترکہ"
    override val bequestCapped = "(وصیت ایک تہائی تک محدود)"
    override val newCase = "نیا مسئلہ شروع کریں"
    override val inhDisclaimer = "نتیجہ جمہور کے قول پر مبنی رہنمائی ہے۔ یہ شرعی عدالت یا علم فرائض کے ماہر عالم کا متبادل نہیں۔"
    override val heirs = mapOf(
        "husband" to "شوہر", "wife" to "بیوی", "father" to "باپ", "mother" to "ماں",
        "gf" to "دادا", "gmm" to "نانی", "gmf" to "دادی",
        "son" to "بیٹا", "daughter" to "بیٹی", "gson" to "پوتا", "gdau" to "پوتی",
        "fb" to "حقیقی بھائی", "fs" to "حقیقی بہن", "pb" to "باپ شریک بھائی", "ps" to "باپ شریک بہن",
        "mb" to "ماں شریک بھائی", "ms" to "ماں شریک بہن", "fnep" to "حقیقی بھتیجا", "pnep" to "باپ شریک بھائی کا بیٹا",
        "fun" to "حقیقی چچا", "pun" to "باپ شریک چچا", "fcous" to "حقیقی چچا کا بیٹا", "pcous" to "باپ شریک چچا کا بیٹا",
    )
    override val heirGroups = mapOf(
        "spouses" to "زوجین", "ascendants" to "والدین اور دادا دادی", "descendants" to "اولاد اور پوتے پوتیاں",
        "siblings" to "بہن بھائی", "distant" to "دور کے مرد رشتہ دار",
    )
    override val blockers = mapOf(
        "gf" to "دادا",
        "twoDaughters" to "دو بیٹیاں (دو تہائی مکمل)",
        "descendant" to "وارث اولاد",
        "fbAfterMuadda" to "حقیقی بھائی (معادّہ کے بعد)",
        "fsTookRest" to "باقی ترکہ لینے والی حقیقی بہن",
        "gfAndSiblings" to "دادا اور بہن بھائی",
        "twoFullSisters" to "دو حقیقی بہنیں",
        "fsGhayr" to "حقیقی بہن (بیٹیوں کے ساتھ عصبہ)",
    )
    override fun shareType(t: ShareType, radd: Boolean) = when (t) {
        ShareType.FARD -> "مقررہ حصہ"
        ShareType.FARD_TASIB -> "مقررہ حصہ + عصبہ"
        ShareType.FARD_TAKMILA -> "مقررہ حصہ (دو تہائی کی تکمیل)"
        ShareType.TASIB -> "عصبہ"
        ShareType.TASIB_BIL_GHAYR -> "عصبہ بالغیر"
        ShareType.TASIB_MAA_GHAYR -> "عصبہ مع الغیر"
        ShareType.TASIB_MAA_JADD -> "دادا کے ساتھ عصبہ"
        ShareType.FARD_THEN_MUQASAMA -> "مقررہ حصہ، پھر مقاسمہ"
        ShareType.JADD_MUQASAMA -> "بہن بھائیوں کے ساتھ: مقاسمہ"
        ShareType.JADD_THIRD_ESTATE -> "بہن بھائیوں کے ساتھ: کل ترکے کا تہائی"
        ShareType.JADD_THIRD_REST -> "بہن بھائیوں کے ساتھ: باقی کا تہائی"
        ShareType.JADD_SIXTH -> "بہن بھائیوں کے ساتھ: کل ترکے کا چھٹا حصہ"
    } + if (radd) " + رد" else ""
    override fun inhNote(n: InhNote) = when (n) {
        InhNote.MatSiblingsShare -> "ماں شریک بہن بھائی ایک تہائی میں برابر کے شریک ہوتے ہیں، مرد اور عورت یکساں۔"
        InhNote.Umariyya -> "یہ دو عمریہ مسائل (غرّاوین) میں سے ایک ہے: ماں کو شوہر یا بیوی کے حصے کے بعد باقی کا ایک تہائی ملتا ہے۔"
        InhNote.GrandmothersShare -> "دادی اور نانی چھٹے حصے میں شریک ہیں۔"
        InhNote.FullSistersGhayr -> "حقیقی بہنیں بیٹیوں کے ساتھ عصبہ مع الغیر بن جاتی ہیں۔"
        InhNote.Akdariyya -> "یہ مسئلۂ اکدریہ ہے: بہن کو نصف اور دادا کو چھٹا حصہ دیا جاتا ہے، جس سے مسئلہ 9 تک عول کرتا ہے؛ پھر دونوں کے حصے جمع کر کے مرد کو عورت سے دگنا کے حساب سے تقسیم کیے جاتے ہیں، اور تصحیح 27 سے ہوتی ہے۔"
        is InhNote.JaddRule -> "بہن بھائیوں کے ساتھ دادا وہ لیتا ہے جو اس کے لیے زیادہ بہتر ہو: مقاسمہ، یا " +
            (if (n.otherFard) "باقی کا تہائی، یا کل ترکے کا چھٹا حصہ" else "کل ترکے کا تہائی") +
            " — یہ جمہور (مالکیہ، شافعیہ، حنابلہ) کا قول ہے۔ امام ابو حنیفہ کے نزدیک دادا باپ کی طرح بہن بھائیوں کو محجوب کر دیتا ہے۔"
        InhNote.Muadda -> "باپ شریک بہن بھائیوں کو دادا کے مقابلے میں شمار کیا گیا (معادّہ)، پھر ضرورت کے مطابق ان کا حصہ حقیقی بہن بھائیوں کو لوٹا دیا جاتا ہے۔"
        is InhNote.NothingLeft -> "ذوی الفروض کے بعد کچھ باقی نہیں بچا، اس لیے عصبہ (${nameOf(n.winner)}) کو کچھ نہیں ملتا۔"
        InhNote.Mushtaraka -> "یہ مسئلۂ مشترکہ (حماریہ) ہے: مالکیہ اور شافعیہ حقیقی بہن بھائیوں کو ماں شریک بہن بھائیوں کے ساتھ تہائی میں شریک کرتے ہیں؛ یہاں نتیجہ احناف اور حنابلہ کے قول کے مطابق ہے۔"
        is InhNote.Awl -> "مقررہ حصے اصل مسئلہ سے بڑھ گئے، اس لیے مسئلہ ${n.asl} سے ${n.awl} تک عول کیا گیا اور ہر حصہ اسی تناسب سے کم ہو گیا۔"
        InhNote.Radd -> "کوئی عصبہ نہیں، اس لیے زائد ترکہ زوجین کے سوا ذوی الفروض پر ان کے حصوں کے تناسب سے رد کیا گیا۔"
        InhNote.SpouseOnlyRadd -> "شوہر/بیوی کے سوا کوئی وارث نہیں: بہت سے معاصر علماء اور کئی عائلی قوانین باقی ترکہ انہی کو لوٹاتے ہیں؛ متقدمین کے نزدیک یہ ذوی الارحام کو، پھر بیت المال کو جاتا ہے۔"
        InhNote.NoHeirs -> "نہ کوئی ذوی الفروض ہے نہ عصبہ؛ ترکہ ذوی الارحام کو، پھر بیت المال کو جاتا ہے۔ متعلقہ عدالت سے رجوع کریں۔"
    }

    // ---------- قرآن مجید ----------
    override val tabQuran = "قرآن"
    override val quranTitle = "قرآن مجید"
    override val quranSubtitle = "تفسیر پڑھنے کے لیے کسی بھی آیت کو چھوئیں"
    override val surahsTab = "سورتیں"
    override val juzTab = "پارے"
    override val bookmarksTab = "محفوظ کردہ"
    override val continueReading = "تلاوت جاری رکھیں"
    override val startReading = "تلاوت شروع کریں"
    override val meccan = "مکی"
    override val medinan = "مدنی"
    override fun ayahCount(n: Int) = ur(n.toLong(), "آیت", "آیات")
    override fun juzName(n: Int) = "پارہ $n"
    override fun pageName(n: Int) = "صفحہ $n"
    override fun surahAyah(surah: String, ayah: Int) = "$surah · آیت $ayah"
    override val surahNames = listOf(
        "الفاتحہ", "البقرہ", "آل عمران", "النساء", "المائدہ", "الانعام",
        "الاعراف", "الانفال", "التوبہ", "یونس", "ہود", "یوسف",
        "الرعد", "ابراہیم", "الحجر", "النحل", "الاسراء", "الکہف",
        "مریم", "طٰہٰ", "الانبیاء", "الحج", "المؤمنون", "النور",
        "الفرقان", "الشعراء", "النمل", "القصص", "العنکبوت", "الروم",
        "لقمان", "السجدہ", "الاحزاب", "سبا", "فاطر", "یٰسین",
        "الصافات", "صٓ", "الزمر", "غافر", "فصلت", "الشوریٰ",
        "الزخرف", "الدخان", "الجاثیہ", "الاحقاف", "محمد", "الفتح",
        "الحجرات", "قٓ", "الذاریات", "الطور", "النجم", "القمر",
        "الرحمٰن", "الواقعہ", "الحدید", "المجادلہ", "الحشر", "الممتحنہ",
        "الصف", "الجمعہ", "المنافقون", "التغابن", "الطلاق", "التحریم",
        "الملک", "القلم", "الحاقہ", "المعارج", "نوح", "الجن",
        "المزمل", "المدثر", "القیامہ", "الانسان", "المرسلات", "النبا",
        "النازعات", "عبس", "التکویر", "الانفطار", "المطففین", "الانشقاق",
        "البروج", "الطارق", "الاعلیٰ", "الغاشیہ", "الفجر", "البلد",
        "الشمس", "اللیل", "الضحیٰ", "الشرح", "التین", "العلق",
        "القدر", "البینہ", "الزلزلہ", "العادیات", "القارعہ", "التکاثر",
        "العصر", "الہمزہ", "الفیل", "قریش", "الماعون", "الکوثر",
        "الکافرون", "النصر", "المسد", "الاخلاص", "الفلق", "الناس",
    )
    override val searchQuranHint = "سورت یا آیات کے الفاظ تلاش کریں…"
    override val searchQuranGroup = "سورتیں"
    override val searchAyahsGroup = "آیات"
    override val searchTheQuran = "قرآن میں تلاش کریں"
    override val mushafView = "مصحف کی صورت"
    override val ayahView = "آیت بہ آیت"
    override val textLarger = "متن بڑا کریں"
    override val textSmaller = "متن چھوٹا کریں"
    override val tafsirTitle = "تفسیر"
    override val tafsirMuyassar = "التفسیر المیسر"
    override val tafsirJalalayn = "تفسیر جلالین"
    override val translationOfMeanings = "ترجمۂ معانی"
    override val bookmarkAyah = "آیت محفوظ کریں"
    override val removeBookmark = "محفوظ کردہ سے ہٹائیں"
    override val copy = "کاپی کریں"
    override val copied = "کاپی ہو گیا ✓"
    override val prevAyah = "پچھلی آیت"
    override val nextAyah = "اگلی آیت"
    override val prevSurah = "پچھلی سورت"
    override val nextSurah = "اگلی سورت"
    override val noBookmarks = "ابھی تک کوئی آیت محفوظ نہیں کی گئی۔ محفوظ کرنے کے لیے آیت کھولیں اور بک مارک کو چھوئیں۔"
    override val noteAction = "تدبّر"
    override val myNotes = "میرے تدبّرات"
    override val myNotesSub = "آیات پر آپ کا غور و فکر، صرف آپ کے لیے"
    override val notePlaceholder = "اس آیت میں آپ نے کیا غور کیا؟"
    override val noteSaving = "محفوظ ہو رہا ہے…"
    override val noteSaved = "محفوظ ہو گیا"
    override val noteFull = "تدبّرات کی جگہ بھر گئی ہے۔ محفوظ کرنے کے لیے متن مختصر کریں یا کوئی پرانا تدبّر حذف کریں۔"
    override val noteDeleteQ = "یہ تدبّر حذف کریں؟"
    override val noteDeleteBody = "حذف کرنے کے بعد اسے واپس نہیں لایا جا سکتا۔"
    override val noteDeleted = "تدبّر حذف ہو گیا"
    override val noteColors = listOf("بغیر رنگ", "سبز", "نیلا", "گلابی", "بنفشی")
    override val noteColorLabel = "رنگ"
    override val noteShareLabel = "میرا تدبّر:"
    override val noteSearchHint = "اپنے تدبّرات میں تلاش کریں"
    override val noteSortRecent = "تازہ ترین"
    override val noteSortMushaf = "مصحف کی ترتیب"
    override val noteAllColors = "سب"
    override val noteEmpty = "ابھی تک کوئی تدبّر نہیں لکھا"
    override val noteEmptyHint = "مصحف میں کسی آیت کو دبائے رکھیں، «تدبّر» چنیں اور لکھیں کہ آپ نے اس میں کیا غور کیا۔"
    override val noteNoMatch = "کوئی مماثل تدبّر نہیں"
    override val noteEdit = "تدبّر میں ترمیم"
    override val noteOnAyah = "آپ نے اس آیت پر تدبّر لکھا ہے"
    override val savedAyahs = "محفوظ کردہ آیات"
    override val quranLoading = "مصحف کھولا جا رہا ہے…"
    override fun hizbName(n: Int) = "حزب $n"
    override val khatmaTitle = "میرا ختم"
    override val khatmaPlanLabel = "مدت"
    override fun planDays(days: Int) = if (days == 0) "بغیر مدت" else "$days دن"
    override fun pagesRead(read: Int, total: Int) = "$read / $total صفحات"
    override val todayPortion = "آج کا ورد"
    override fun streakDays(n: Int) = "مسلسل دن: $n"
    override fun daysLeftLabel(n: Int) = "باقی دن: $n"
    override val portionDone = "آج کا ورد مکمل ✓"
    override val khatmaDone = "ختمِ قرآن مکمل ✓ اللہ قبول فرمائے"
    override val newKhatma = "نیا ختم شروع کریں"
    override fun khatmasCompleted(n: Int) = "مکمل ختم: $n"
    override val continuePortion = "اپنا ورد جاری رکھیں"
    override val pagesTab = "صفحات"
    override val goToPage = "صفحے پر جائیں"
    override val openPage = "صفحہ کھولیں"
    override val goButton = "جائیں"
    override val lastReadChip = "آخری پڑھا"
    override val prevPage = "پچھلا صفحہ"
    override val nextPage = "اگلا صفحہ"
    override val typePageHint = "صفحہ نمبر لکھیں"
    override fun pageSpan(from: Int, to: Int) = "صفحات ${from}–$to"
    override val ayahOfDay = "آج کی آیت"
    override val focusMode = "فوکس موڈ"
    override val exitFocus = "فوکس موڈ سے باہر نکلیں"
    override val silenceTitle = "پڑھتے وقت اطلاعات خاموش کریں؟"
    override val silenceBody = "فوکس موڈ میں میزان «ڈسٹرب نہ کریں» آن کر سکتا ہے اور پڑھنا ختم ہونے پر اسے دوبارہ بند کر دیتا ہے۔ اینڈرائیڈ ایک بار اس کی اجازت مانگے گا۔"
    override val allow = "اجازت دیں"
    override val notNow = "ابھی نہیں"
    override val tafsirLibrary = "تفاسیر کی لائبریری"
    override val tafsirLibrarySub = "تفاسیر ڈاؤن لوڈ کریں اور منتخب کریں کہ آیت پر ٹیپ کرنے پر کون سی دکھائی دیں"
    override val onDevice = "آپ کے آلے پر"
    override val availableDownloads = "ڈاؤن لوڈ کے لیے دستیاب"
    override val download = "ڈاؤن لوڈ"
    override fun downloadingPct(pct: Int) = "ڈاؤن لوڈ ہو رہا ہے… $pct%"
    override val cancel = "منسوخ"
    override val delete = "حذف کریں"
    override fun deleteTafsirQ(name: String) = "«${name}» کو اس آلے سے حذف کریں؟"
    override val showInTafsir = "تفسیر میں دکھائیں"
    override val builtIn = "ایپ میں شامل"
    override fun sizeMb(mb: String) = "تقریباً $mb MB"
    override val downloadFailed = "ڈاؤن لوڈ ناکام ہوا۔ اپنا انٹرنیٹ کنکشن چیک کریں۔"
    override val retry = "دوبارہ کوشش کریں"
    override val moreTafsirs = "مزید تفاسیر"
    override val tafsirLibraryNote = "تفاسیر کھلے ذخیرے tafsir_api (ماخذ quran.com اور QUL) سے ڈاؤن لوڈ ہوتی ہیں۔ انٹرنیٹ صرف انہی ڈاؤن لوڈز کے لیے استعمال ہوتا ہے؛ اس کے بعد یہ بغیر انٹرنیٹ کام کرتی ہیں۔"
    override val downloadsTitle = "ڈاؤن لوڈز"
    override val downloadsSub = "دوسری زبانوں میں تراجم، احادیث اور اذکار، اذان کی ریکارڈنگز اور مصحف کے صفحات"
    override fun downloadsUsed(size: String) = "اس آلے پر $size ڈاؤن لوڈ شدہ"
    override val downloadsNone = "ابھی کچھ ڈاؤن لوڈ نہیں ہوا"
    override val downloadsNote = "یہ میزان کی ویب سائٹ سے ڈاؤن لوڈ ہوتے ہیں، پھر انٹرنیٹ کے بغیر چلتے ہیں۔ ایپ کی زبان کا ترجمہ خود ڈاؤن لوڈ ہو جاتا ہے؛ جو آپ حذف کریں وہ دوبارہ ڈاؤن لوڈ کیے بغیر واپس نہیں آتا۔"
    override val dlTranslations = "قرآن کے تراجم اور تفاسیر"
    override val dlHadith = "حدیثِ روز کے تراجم"
    override val dlAdhkar = "اذکار کے تراجم"
    override val dlAdhan = "اذان کی ریکارڈنگز"
    override val dlMushaf = "مصحف کے صفحات"
    override val deletePages = "ڈاؤن لوڈ شدہ صفحات حذف کریں"
    override val deletePagesQ = "مصحف کے ڈاؤن لوڈ شدہ صفحات حذف کریں؟ کھولنے پر یہ دوبارہ ڈاؤن لوڈ ہو جائیں گے۔"
    override fun downloadSized(mb: String) = "ڈاؤن لوڈ ($mb MB)"
    override val translationMissing = "آپ کی زبان میں معانی کا ترجمہ ابھی اس آلے پر نہیں ہے۔"
    override val hadithMissing = "آپ کی زبان میں حدیث کا ترجمہ ابھی اس آلے پر نہیں ہے۔"
    override fun ayahRange(from: Int, to: Int) = "آیات ${from}–$to کی تفسیر"
    override val recitation = "تلاوت"
    override val reciter = "قاری"
    override val playRecitation = "تلاوت سنیں"
    override val pauseRecitation = "روکیں"
    override val stopRecitation = "تلاوت بند کریں"
    override val repeatAyah = "ہر آیت دہرائیں"
    override val listenFromHere = "اس آیت سے سنیں"
    override val listen = "سنیں"
    override val save = "محفوظ کریں"
    override val saved = "محفوظ"
    override val ayahActionsHint = "تفسیر، سننے، محفوظ کرنے، کاپی یا شیئر کرنے کے لیے کسی آیت کو دبائے رکھیں"
    override val audioNote = "تلاوتیں EveryAyah.com سے چلتی ہیں۔ جو آیات آپ سن چکے ہیں وہ آپ کے آلے پر محفوظ ہو جاتی ہیں اور انٹرنیٹ کے بغیر بھی چلتی ہیں۔"
    override val audioError = "تلاوت نہیں چل سکی۔ اپنا انٹرنیٹ کنکشن چیک کریں۔"
    override val hifzMode = "حفظ"
    override val revealNext = "اگلی دکھائیں"
    override val hideAll = "سب چھپائیں"
    override val hifzHint = "یاد سے پڑھیں، پھر جانچنے کے لیے چھپی ہوئی آیت کو چھوئیں۔"
    override val displayTitle = "ڈسپلے"
    override val pageColor = "صفحے کا رنگ"
    override val toneAuto = "خودکار"
    override val toneSepia = "سیپیا"
    override val toneNight = "رات"
    override val toneDepth = "سہ جہتی"
    override val toneDepthNight = "سہ جہتی رات"
    override val brightness = "چمک"
    override val brightnessSystem = "آلے کی چمک"
    override val textSizeLabel = "متن کا سائز"
    override val continueFocus = "فوکس موڈ میں جاری رکھیں"
    override val smartPresets = "سمارٹ ترتیبات"
    override val presetListen = "سنیں"
    override val presetMemorize = "حفظ"
    override val presetReview = "دہرائی"
    override val smartHint = "حفظ: ہر آیت ۳ بار، قاری کے بعد دہرانے کے لیے وقفے کے ساتھ۔ دہرائی: پوری سورت، ذرا تیز۔"
    override val range = "حصہ"
    override val rangeContinue = "مسلسل"
    override val rangePage = "یہ صفحہ"
    override val rangeSurah = "یہ سورت"
    override val rangeCustom = "اپنی مرضی"
    override val fromAyah = "سے"
    override val toAyah = "تک"
    override val repeatRange = "حصہ دہرائیں"
    override val pauseAfter = "ہر آیت کے بعد وقفہ"
    override val off = "بند"
    override val pauseAyahLength = "آیت جتنا"
    override fun seconds(n: Int) = "$n سیکنڈ"
    override val speed = "رفتار"
    override val sleepTimer = "سلیپ ٹائمر"
    override fun minutes(n: Int) = "$n منٹ"
    override val evidenceTitle = "دلائل اور فقہاء کے اقوال"
    override val evidenceSub = "یہ حکم کہاں سے ہے: قرآن، سنت اور فقہی مذاہب"
    override val proofQuran = "قرآن"
    override val proofHadith = "حدیث"
    override val proofConsensus = "اجماع"
    override val proofScholars = "فقہاء کے اقوال"
    override val zakatTypesTitle = "زکوٰۃ کی پانچ اقسام"
    override val zakatTypesSub = "مال کی کوئی قسم منتخب کریں تاکہ اس کی زکوٰۃ کا حساب کریں اور دلیل دیکھیں"
    override val zkMoneyName = "نقدی، سونا اور چاندی"
    override val zkMoneyDesc = "نقدی، بچت، سونا اور چاندی: نصاب پر قمری سال گزرنے کے بعد ایک بار 2.5%"
    override val zkTradeName = "مال تجارت اور شیئرز"
    override val zkTradeDesc = "فروخت کے لیے رکھا گیا سامان اور شیئرز، سال کے آخر کی قیمت پر"
    override val zkLivestockName = "مویشی"
    override val zkLivestockDesc = "چرنے والے اونٹ، گائے، بھیڑ اور بکریاں، نصاب پورا ہونے پر"
    override val zkCropsName = "فصلیں اور پھل"
    override val zkCropsDesc = "کٹائی کے وقت: آبپاشی کے لحاظ سے عشر یا نصف عشر"
    override val zkMineralsName = "معدنیات اور دفینہ"
    override val zkMineralsDesc = "دفینے کا پانچواں حصہ، معدنیات کا 2.5%"
    override val zkCombinedNote = "نقدی، سونا، چاندی اور مال تجارت ایک ہی نصاب میں جمع کیے جاتے ہیں، اس لیے ان کا حساب ایک ہی صفحے پر اکٹھا ہوتا ہے۔"
    override val camels = "اونٹ"
    override val cattle = "گائے"
    override val sheepGoats = "بھیڑ بکریاں"
    override val unitHead = "راس"
    override val livestockDue = "مویشیوں کی واجب زکوٰۃ"
    override val nothingDue = "کوئی زکوٰۃ واجب نہیں"
    override fun livestockNisab(n: Int) = "نصاب: $n"
    override val grazingCondition = "سال کا اکثر حصہ کھلی چراگاہ میں چرتے ہیں"
    override val yearCondition = "پورا قمری سال ملکیت میں رہے"
    override val conditionsNotMet = "دونوں شرطیں پوری ہونے تک زکوٰۃ نہیں؛ فروخت کے لیے رکھے گئے جانور مال تجارت میں شمار ہوتے ہیں۔"
    override fun livestockKind(kind: String) = when (kind) { "shah" -> "بھیڑ یا بکری"; "bintMakhad" -> "بنت مخاض (ایک سالہ اونٹنی)"; "bintLabun" -> "بنت لبون (دو سالہ اونٹنی)"; "hiqqah" -> "حِقّہ (تین سالہ اونٹنی)"; "jadhaah" -> "جذعہ (چار سالہ اونٹنی)"; "tabi" -> "تبیع (ایک سالہ بچھڑا)"; "musinnah" -> "مسنّہ (دو سالہ گائے)"; else -> kind }
    override val cropsWeight = "پیداوار کا وزن"
    override val irrigation = "آبپاشی"
    override val irrRain = "بغیر خرچ (بارش، چشمے)"
    override val irrIrrigated = "خرچ کے ساتھ (پمپ، خریدا ہوا پانی)"
    override val irrMixed = "آدھا آدھا"
    override val cropsDue = "پیداوار کی واجب زکوٰۃ"
    override fun cropsNisab(kg: String) = "نصاب: تقریباً $kg کلو"
    override val zkRate = "شرح"
    override val rikazValue = "دفینے (رکاز) کی مالیت"
    override val mineralValue = "نکالی گئی معدنیات کی مالیت"
    override val mineralsDue = "معدنیات اور دفینے کی واجب زکوٰۃ"
    override val obSkip = "چھوڑیں"
    override val obNext = "اگلا"
    override val obStart = "شروع کریں"
    override val obLocationTitle = "آپ کہاں ہیں؟"
    override val obLocationBody = "نماز کے اوقات اور قبلہ کی درست سمت کے لیے آپ کا مقام درکار ہے۔ یہ آپ کے آلے پر ہی رہتا ہے اور کسی سرور پر نہیں بھیجا جاتا۔"
    override val obHelloTitle = "السلام علیکم"
    override val obHelloBody = "میزان میں خوش آمدید۔ آئیے چند آسان مراحل میں اسے مل کر ترتیب دیں، پہلے اپنی زبان منتخب کریں۔"
    override val obTodayTimes = "آج کے نماز کے اوقات"
    override val obAdhanTitle = "اذان سنیں"
    override val obAdhanBody = "ہر نماز کا وقت شروع ہونے پر اطلاع، آپ کی پسند کی آواز میں۔"
    override val obMoreVoices = "مزید آوازیں ترتیبات میں «اذان اور اطلاعات» کے حصے میں ملیں گی۔"
    override val obStyleTitle = "آپ کا انداز"
    override val obStyleBody = "منتخب کریں کہ میزان کیسا دکھائی دے؛ ہر لمس کے ساتھ اسکرین بدل جاتی ہے۔"
    override val obTryTitle = "آزما کر دیکھیں"
    override val obTryBody = "دانے کو تین بار چھوئیں، اور ہر بار کہیں: سبحان اللہ۔"
    override val obTryDone = "شاباش! مکمل تسبیح «ٹولز» میں آپ کی منتظر ہے۔"
    override val obBead = "تسبیح کا دانہ"
    override val obDoneTitle = "سب تیار ہے"
    override val obDoneBody = "سب کچھ محفوظ ہو گیا۔ آپ کسی بھی وقت ترتیبات سے اسے بدل سکتے ہیں یا ایپ گائیڈ کھول سکتے ہیں۔"
    override val obCity = "شہر"
    override val obNotSet = "ابھی طے نہیں ہوا"
    override val obOn = "فعال"
    override val obOff = "بند"
    override fun obStep(n: Int, total: Int) = "مرحلہ $n از $total"
    override val locationNeeded = "اپنے شہر کے درست اوقاتِ نماز دیکھنے کے لیے اپنا مقام منتخب کریں"
    override val appGuide = "ایپ گائیڈ"
    override val appGuideSub = "میزان کی خصوصیات کا مختصر تعارف"
    override fun guideProgress(done: Int, total: Int) = "$total میں سے $done آزمائے"
    override val guideTry = "آزمائیں"
    override val guideTried = "آزما لیا"
    override val guideNew = "نیا"
    override val guideWhatsNew = "میزان میں نیا کیا ہے"
    override val guideSecWorship = "عبادت"
    override val guideSecQuran = "قرآن"
    override val guideSecTools = "اذکار اور ٹولز"
    override val guideSecMore = "مزید"
    override val guideGotIt = "سمجھ گیا"
    override val guideEndDesc = "نماز کا وقت ختم ہونے سے چند منٹ پہلے ایک نرم یاد دہانی"
    override val guideMushafTitle = "مصحفِ مدینہ"
    override val guideMushafDesc = "مصحف کے صفحات جیسے چھپے ہیں، صفحے کے رنگوں اور سہ جہتی منظر کے ساتھ"
    override val guidePageDesc = "«صفحات» ٹیب سے کوئی صفحہ چنیں اور مصحف کو وہاں تک پلٹتے دیکھیں"
    override val guideTafsirDesc = "بہت سی زبانوں میں تفاسیر اور ترجمے، ایک بار ڈاؤن لوڈ کریں اور بغیر انٹرنیٹ استعمال کریں"
    override val guideKhatmaTitle = "ختم اور روزانہ ورد"
    override val guideKhatmaDesc = "ختم کا منصوبہ قرآن کو روزانہ حصوں میں بانٹتا ہے اور آپ کی پابندی پر نظر رکھتا ہے"
    override val guideMemorizeTitle = "حفظ موڈ"
    override val guideMemorizeDesc = "آیات چھپ جاتی ہیں تاکہ آپ یاد سے پڑھیں، پھر جانچنے کے لیے آیت کو چھوئیں"
    override val guideNotesDesc = "آیت پر اپنا غور و فکر اپنی پسند کے رنگ میں لکھیں اور جب چاہیں دوبارہ دیکھیں"
    override val guideHadithTitle = "آج کی حدیث"
    override val guideHadithDesc = "ہر روز ایک صحیح حدیث، اس کی شرح اور فوائد کے ساتھ"
    override val guideCalcTitle = "زکوٰۃ، وراثت اور کیلکولیٹر"
    override val guideCalcDesc = "ہر قسم کی زکوٰۃ، وراثت، فدیہ اور کفارہ، ہر حکم اس کی دلیل کے ساتھ"
    override val guideWidgetsTitle = "ہوم اسکرین ویجٹس"
    override val guideWidgetsDesc = "اگلی نماز، آج کے اوقات، وقت کے اذکار اور آج کی آیت آپ کی اسکرین پر"
    override val guideWidgetsIosTitle = "ویجٹس، لاک اسکرین اور Watch"
    override val guideWidgetsIosDesc = "ہوم اور لاک اسکرین کے لیے ویجٹس، لائیو ایکٹیویٹیز میں نماز کی الٹی گنتی، اور Apple Watch پر میزان"
    override val guideSpotlightTitle = "iPhone سرچ سے تلاش کریں"
    override val guideSpotlightDesc = "iPhone سرچ میں سورت یا آیت لکھیں اور سیدھا میزان میں کھولیں"
    override val guideShortcutsTitle = "ایپ آئیکن شارٹ کٹس"
    override val guideShortcutsDesc = "قبلہ، تسبیح یا پڑھائی جاری رکھنے کے لیے میزان کے آئیکن کو دبا کر رکھیں"
    override val guideBackupDesc = "اپنی ترتیبات، ختم اور محفوظ آیات کی کاپی محفوظ کریں۔ میزان خود بخود آپ کے Google اکاؤنٹ میں بھی بیک اپ ہوتا ہے"
    override val guideBackupIosDesc = "اپنی ترتیبات، ختم اور محفوظ آیات کی کاپی محفوظ کریں اور iCloud کے ذریعے اپنے آلات میں ہم آہنگ رکھیں"
    override val guideShareTitle = "آیت کو اسٹوری کے طور پر شیئر کریں"
    override val guideShareDesc = "کسی بھی آیت کی اسٹوری سائز کی خوبصورت تصویر، آپ کی زبان میں معنی کے ساتھ"
    override val guideWidgetSteps = listOf("ہوم اسکرین پر خالی جگہ کو دبا کر رکھیں", "«ویجٹس» پر ٹیپ کریں", "میزان تلاش کریں اور ویجٹ کو اس کی جگہ گھسیٹیں")
    override val guideWidgetIosSteps = listOf("ہوم اسکرین کو دبا کر رکھیں یہاں تک کہ آئیکن ہلنے لگیں", "«ترمیم» › «ویجٹ شامل کریں» پر ٹیپ کریں اور میزان تلاش کریں", "لاک اسکرین کے لیے: اسے دبا کر رکھیں، «حسب ضرورت» پر ٹیپ کریں اور میزان ویجٹ شامل کریں")
    override val guideSpotlightSteps = listOf("ہوم اسکرین کے درمیان سے نیچے سوائپ کریں", "سورت یا آیت لکھیں، جیسے «الکہف»", "نتیجے پر ٹیپ کریں تاکہ وہ سیدھا میزان میں کھلے")
    override val guideShortcutSteps = listOf("میزان کے آئیکن کو دبا کر رکھیں", "شارٹ کٹ چنیں: پڑھائی جاری رکھیں، قبلہ یا تسبیح", "یا شارٹ کٹ کو ہوم اسکرین پر گھسیٹیں تاکہ ایک ٹیپ پر رہے")
    override val guideShareSteps = listOf("کوئی بھی سورت کھولیں اور آیت کو چھوئیں", "«شیئر» پر ٹیپ کریں اور «تصویر» چنیں", "رنگ اور معنی چنیں، پھر اپنی اسٹوری میں شیئر کریں")
    override val quranSources = "قرآن مجید کا متن (رسم عثمانی) تنزیل پروجیکٹ (tanzil.net) سے لیا گیا ہے۔ التفسیر المیسر (شاہ فہد کمپلیکس)، تفسیر جلالین اور معانی کے تراجم tanzil.net/trans سے لیے گئے ہیں۔ قرآنی فونٹ: Amiri Quran، جو SIL اوپن فونٹ لائسنس کے تحت دستیاب ہے۔ تلاوتیں: EveryAyah.com۔"

    // ---------- ترتیبات ----------
    override val settingsTitle = "ترتیبات"
    override val appearance = "ظاہری شکل"
    override val themeAuto = "خودکار"
    override val themeLight = "روشن"
    override val themeDark = "تاریک"
    override val appColor = "ایپ کا رنگ"
    override val accentNames = listOf("زمردی", "فیروزی", "نیلا", "جامنی", "گلابی", "عنابی", "نارنجی", "شہدی", "بھورا", "سرمئی")
    override val language = "زبان"
    override val deviceLanguage = "آلے کی زبان"
    override val use24h = "24 گھنٹے کی گھڑی"
    override val use24hDesc = "اوقات 24 گھنٹے کے فارمیٹ میں دکھائیں"
    override val exactAlarm = "عین وقت پر اطلاع"
    override val exactAlarmDesc = "عین وقت کے الارم کی اجازت دیں تاکہ اذان کی اطلاع بروقت آئے"
    override val about = "ایپ کے بارے میں"
    override val aboutName = "میزان — مسلمانوں کے لیے ٹولز"
    override val adhkarNow = "ابھی کا وقت"
    override val dhikrEvidence = "دلیل"
    override val dhikrSource = "ماخذ"
    override val dhikrGrade = "حدیث کا درجہ"
    override val dhikrNarrator = "راوی"
    override val dhikrVirtue = "فضیلت"
    override val dhikrQuranRef = "قرآن کریم سے"
    override val dhikrDone = "آپ نے یہ اذکار مکمل کر لیے، اللہ قبول فرمائے"
    override val dhikrTapHint = "گننے کے لیے ذکر پر، اور ماخذ و درجہ دیکھنے کے لیے «دلیل» پر ٹیپ کریں"
    override fun dhikrTimes(n: Int) = Template.format("{n, plural, one {ایک بار} other {# بار}}", mapOf("n" to n), "ur")
    override fun dhikrItems(n: Int) = Template.format("{n, plural, other {# اذکار}}", mapOf("n" to n), "ur")
    // ---------- ركن الأطفال ----------
    override val kidsSurahs = "چھوٹی سورتیں"
    override val kidsSurahsSub = "پڑھو، سنو اور قاری کے بعد دہراؤ"
    override val kidsNames = "اللہ کے پیارے نام"
    override val kidsNamesSub = "ہر نام کو جاننے کے لیے سوائپ کرو، اس آیت کے ساتھ جس میں وہ آیا ہے"
    override val kidsDuas = "روزمرہ کی دعائیں"
    override val kidsDuasSub = "کھانے، سونے، باہر جانے اور دوسرے کاموں کی چھوٹی دعائیں"
    override val kidsStars = "ستاروں کا چارٹ"
    override val kidsStarsSub = "بچہ سورت یاد کر لے تو والدین اس پر ٹیپ کریں"
    override fun kidsStarCount(n: Int) = Template.format("{n, plural, one {# ستارہ} other {# ستارے}}", mapOf("n" to n), "ur")
    override val kidsMarkMemorized = "یاد ہو گئی؟ ستارہ دیں"
    override val kidsMemorized = "یاد ہو گئی"
    override val kidsRepeatAfterMe = "میرے ساتھ دہراؤ"
    override val kidsListen = "سنو…"
    override val kidsYourTurn = "اب تمہاری باری! آیت پڑھو"
    override val kidsWellDone = "شاباش! ماشاءاللہ"
    override val kidsTapAyah = "جس آیت سے شروع کرنا ہو اس پر ٹیپ کرو"
    override val kidsPrevName = "پچھلا نام"
    override val kidsNextName = "اگلا نام"
    override val moreLanguages = "مزید زبانیں ڈاؤن لوڈ کریں"
    override val langPackHint = "زبانیں قرآن کے ترجمے سمیت میزان کی ویب سائٹ سے ڈاؤن لوڈ ہوتی ہیں، پھر انٹرنیٹ کے بغیر چلتی ہیں۔"
    override val update = "اپ ڈیٹ"
    override fun version(v: String) = "ورژن $v"
    override val aboutText = "ایک مفت ایپ جس میں وہ ٹولز ہیں جن کی ایک مسلمان کو روزانہ ضرورت ہوتی ہے: زکوٰۃ، وراثت، اوقات نماز، قبلہ، ہجری تاریخ اور تسبیح۔ " +
        "احکام جمہور فقہاء کے مطابق ہیں، اوقات نماز فلکیاتی فارمولوں سے نکالے جاتے ہیں، اور تاریخیں ام القریٰ کیلنڈر کے مطابق ہیں۔"
    override val privacy = "رازداری"
    override val privacyText = "ایپ کوئی ذاتی ڈیٹا جمع نہیں کرتی اور انٹرنیٹ صرف آپ کے کہنے پر استعمال کرتی ہے: تلاوت چلانے اور آپ کی منتخب کردہ تفاسیر، زبان کے پیک اور اذان کی ریکارڈنگز ڈاؤن لوڈ کرنے کے لیے۔ آپ کا مقام صرف آپ کے آلے پر اوقاتِ نماز اور قبلہ کے حساب کے لیے استعمال ہوتا ہے، اور آپ کی ترتیبات اور اعداد آپ کے آلے پر ہی رہتے ہیں۔"
    override val disclaimer = "نتائج رہنمائی کے لیے ہیں۔ اپنے ذاتی شرعی مسائل میں مستند علماء اور سرکاری اداروں سے رجوع کریں۔"
    override val backupTitle = "بیک اپ اور ہم آہنگی"
    override val backupSave = "بیک اپ محفوظ کریں"
    override val backupSaveSub = "آپ کی ترتیبات، محفوظ کردہ آیات، ختم اور تسبیح پر مشتمل فائل"
    override val backupRestore = "بیک اپ سے بحال کریں"
    override val backupRestoreSub = "اس آلے یا کسی اور آلے پر میزان کی محفوظ کردہ فائل سے"
    override val backupConfirmTitle = "یہ بیک اپ بحال کریں؟"
    override fun backupConfirmBody(date: String) = "$date کا بیک اپ اس آلے پر موجود ڈیٹا کی جگہ لے لے گا۔"
    override val backupRestoreAction = "بحال کریں"
    override val backupSaved = "بیک اپ محفوظ ہو گیا"
    override val backupSaveFailed = "بیک اپ محفوظ نہیں ہو سکا"
    override val backupRestored = "آپ کا ڈیٹا بحال ہو گیا"
    override val backupRestoreFailed = "بیک اپ بحال نہیں ہو سکا، دوبارہ کوشش کریں"
    override val backupReadFailed = "فائل نہیں کھل سکی"
    override val backupInvalid = "یہ فائل میزان کا بیک اپ نہیں ہے"
    override val backupTooNew = "یہ بیک اپ میزان کے نئے ورژن کا ہے؛ ایپ اپ ڈیٹ کر کے دوبارہ کوشش کریں"
    override val backupAutoNote = "اینڈرائیڈ بھی میزان کی ترتیبات خودکار طور پر آپ کے Google اکاؤنٹ میں محفوظ کرتا ہے، اور اسی اکاؤنٹ کے ساتھ نئے فون پر ایپ انسٹال کرنے پر انہیں بحال کر دیتا ہے۔"
    override val backupPrivacyNote = "بیک اپ آپ کی اپنی فائل ہے: اس میں کوئی پاس ورڈ نہیں، اور یہ ہمارے کسی سرور پر نہیں بھیجی جاتی۔"
    override val icloudSync = "iCloud کے ساتھ ہم آہنگی"
    override val icloudSyncSub = "ایک ہی Apple اکاؤنٹ والے آپ کے آلات پر ایک جیسا ڈیٹا"
    override fun icloudLastSync(time: String) = "آخری ہم آہنگی: $time"
    override val icloudUnavailable = "iCloud تک رسائی نہیں ہو سکی"
    override val icloudOfferTitle = "iCloud میں کسی دوسرے آلے کا ڈیٹا موجود ہے"
    override fun icloudOfferBody(date: String) = "یہ $date کو محفوظ ہوا تھا۔ کیا اسے اس آلے کے ڈیٹا کی جگہ بحال کریں، یا اس آلے کا ڈیٹا رکھ کر iCloud میں محفوظ کریں؟"
    override val icloudKeepLocal = "اس آلے کا ڈیٹا رکھیں"
    // ---------- المتجر والمشاركة والأذونات ----------
    override val rateApp = "میزان کو ریٹ کریں"
    override val rateAppSub = "آپ کا ریویو دوسروں کو ایپ تک پہنچنے میں مدد دیتا ہے"
    override val shareApp = "میزان شیئر کریں"
    override val shareAppSub = "ایپ اپنے گھر والوں اور دوستوں کو بھیجیں"
    override fun shareAppText(link: String) = "میزان: نماز کے اوقات، قبلہ، قرآن، زکوٰۃ اور وراثت ایک مفت ایپ میں، بغیر اشتہارات کے\n$link"
    override val licenses = "ماخذ اور لائسنس"
    override val licensesSub = "قرآن کا متن، تفاسیر، تلاوتیں، اذان کی ریکارڈنگز اور فونٹ"
    override val openSettings = "سیٹنگز کھولیں"
    override val locationOffTitle = "مقام تک رسائی بند ہے"
    override val locationOffBody = "میزان کو آپ کا مقام استعمال کرنے کی اجازت نہیں ملی۔ آپ سیٹنگز میں اجازت دے سکتے ہیں یا فہرست سے اپنا شہر چن سکتے ہیں۔"
    override val notifyOffTitle = "اطلاعات بند ہیں"
    override val notifyOffBody = "میزان کو اطلاعات بھیجنے کی اجازت نہیں ملی، اس لیے اذان کے الرٹ آپ تک نہیں پہنچ سکتے۔ آپ سیٹنگز میں اجازت دے سکتے ہیں۔"
    override val clear = "صاف کریں"
    override val close = "بند کریں"
    // ---------- iPhone: Lock Screen and Dynamic Island ----------
    override val liveCountdown = "لاک اسکرین پر براہِ راست الٹی گنتی"
    override val liveCountdownDesc = "جب آپ کسی نماز سے 3 گھنٹے سے کم پہلے میزان سے باہر جائیں تو اس کی الٹی گنتی لاک اسکرین اور Dynamic Island میں دکھائی دیتی ہے۔"
    override val liveActivitiesOff = "میزان کے لیے Live Activities بند ہیں۔ انہیں Settings › Mizan سے آن کریں۔"
}
