package com.osatks.mizan.i18n

import com.osatks.mizan.i18n.pack.Template
import com.osatks.mizan.core.InhNote
import com.osatks.mizan.core.ShareType

/** Türkçede sayıdan sonra isim çoğul eki almaz: "1 gün", "5 gün" */
private fun tr(n: Long, word: String) = "$n $word"

object Tr : Strings {
    // ---------- General ----------
    override val appName = "Mizan"
    override val appTagline = "Müslümanın araçları"
    override val tabHome = "Ana Sayfa"
    override val tabPrayer = "Namaz"
    override val tabQibla = "Kıble"
    override val tabTasbih = "Tespih"
    override val tabSettings = "Ayarlar"
    override val back = "Geri"
    override val share = "Paylaş"
    override val shareSignature = "— Mizan uygulaması"
    override val today = "Bugün"
    override val tomorrow = "Yarın"
    override fun inDays(n: Long) = tr(n, "gün") + " sonra"
    override fun daysCount(n: Long) = tr(n, "gün")
    override val decrease = "Azalt"
    override val increase = "Artır"
    override val noLimit = "Sınırsız"
    override val noResults = "Sonuç yok"
    override val unitGram = "g"
    override val unitKg = "kg"
    override val unitKm = "km"
    override val am = "ÖÖ"
    override val pm = "ÖS"

    // ---------- Calendar ----------
    override val hijriMonths = listOf(
        "Muharrem", "Safer", "Rebiülevvel", "Rebiülahir", "Cemaziyelevvel", "Cemaziyelahir",
        "Recep", "Şaban", "Ramazan", "Şevval", "Zilkade", "Zilhicce"
    )
    override val gregMonths = listOf(
        "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
        "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
    )
    override val weekdays = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar")
    override val weekdaysShort = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    override fun hijriDate(d: Int, m: Int, y: Int) = "$d ${hijriMonths[m - 1]} $y H."
    override fun gregDate(d: Int, m: Int, y: Int) = "$d ${gregMonths[m - 1]} $y"
    override fun hijriMonthTitle(m: Int, y: Int) = "${hijriMonths[m - 1]} $y H."
    override val hijriYearSuffix = "H."
    override val gregYearSuffix = "M."
    override val dayLabel = "Gün"
    override val monthLabel = "Ay"
    override val yearLabel = "Yıl"

    // ---------- Home ----------
    override val tools = mapOf(
        "zakat" to Named("Zekât Hesaplama", "Nisaba göre para, altın ve hisseler"),
        "inheritance" to Named("Miras Hesaplama", "Ferâiz hükümlerine göre miras taksimi"),
        "prayer" to Named("Namaz Vakitleri", "Ezan bildirimi ve canlı geri sayım"),
        "qibla" to Named("Kıble Yönü", "Telefonun sensörleriyle çalışan pusula"),
        "hijri" to Named("Hicri Tarih", "Tarih çevirme, Ümmü'l-Kurâ takvimi"),
        "events" to Named("Dinî Günler", "Ramazan, iki bayram ve Arefe"),
        "tasbih" to Named("Tespih", "Hazır zikirlerle zikir sayacı"),
        "adhkar" to Named("Zikirler", "Hısnu’l-Müslim ve günlük zikirler, delilleriyle"),
        "fitr" to Named("Fitre", "Sâ' ölçüsüyle veya bedel olarak"),
        "age" to Named("Yaş Hesaplama", "Hicri ve Miladi yıllarla"),
        "fidya" to Named("Fidye ve Kefaret", "Tutulamayan oruçlar ve bozulan yeminler"),
        "mosques" to Named("Yakındaki Camiler", "En yakın camiler ve yol tarifi"),
        "fasting" to Named("Oruç Takibi", "Ramazan, kaza ve nafile oruçlar"),
        "prayerlog" to Named("Namaz Takibi", "Beş vakit namaz ve kaza"),
        "kids" to Named("Çocuk Köşesi", "Kısa sureler, Allah’ın isimleri, dualar ve yıldızlar"),
    )
    override val toolKeywords = mapOf(
        "zakat" to "zekat zekât sadaka mal servet altın altin gümüş gumus nisap nisab para birikim hisse",
        "inheritance" to "miras mirasçı mirasci varis vâris feraiz ferâiz terike tereke vasiyet",
        "prayer" to "namaz salat ezan vakit vakti imsak sabah öğle ogle ikindi akşam aksam yatsı yatsi",
        "qibla" to "kıble kible kabe kâbe mekke pusula yön yon",
        "hijri" to "takvim tarih çevir cevir hicri miladi ümmülkura ummulkura",
        "events" to "ramazan bayram arefe aşure asure kandil dini günler gunler",
        "tasbih" to "tespih tesbih zikir zikirmatik sayaç sayac tesbihat",
        "adhkar" to "zikir zikirler dua hisnul müslim sabah akşam uyku ramazan ezkar",
        "fitr" to "fitre fıtır fitir sadaka sa bayram",
        "age" to "yaş yas doğum dogum günü gunu yıl yil",
        "fidya" to "fidye kefaret keffaret yemin oruç oruc doyurma",
        "mosques" to "cami camii camiler mescit mescid yakın yakin harita yol tarifi",
        "fasting" to "oruç savm ramazan kaza nafile sünnet sahur iftar arefe aşure tasua şevval eyyamı biyz beyaz günler pazartesi perşembe",
        "prayerlog" to "namaz takip takibi çetele kayıt kaza kılınmadı cemaat mazeret hayız üst üste beş vakit",
        "kids" to "çocuk cocuk çocuklar ezber hafızlık amme cüzü kısa sureler esmaül hüsna allahın isimleri dualar yıldız öğren",
    )
    override val toolsTitle = "Araçlar"
    override fun nextPrayerIn(city: String) = "Sonraki vakit · $city"
    override val searchHint = "Araç, şehir, zikir ara…"

    // ---------- Search ----------
    override val searchTitle = "Ara"
    override val searchToolsGroup = "Araçlar"
    override val searchCitiesGroup = "Şehirler"
    override val searchPrayersGroup = "Bugünün namaz vakitleri"
    override val searchEventsGroup = "Dinî günler"
    override val searchDhikrGroup = "Zikirler"
    override val searchSettingsGroup = "Ayarlar"
    override val searchEmpty = "Araç, şehir, zikir, dinî gün ve ayar arayın"
    override val setAsMyCity = "Namaz vakitleri için kullan"
    override fun searchNoResults(q: String) = "“${q}” için sonuç yok"

    // ---------- Prayer ----------
    override val prayers = mapOf(
        "fajr" to "İmsak", "sunrise" to "Güneş", "dhuhr" to "Öğle",
        "asr" to "İkindi", "maghrib" to "Akşam", "isha" to "Yatsı"
    )
    override val prayerTitle = "Namaz Vakitleri"
    override fun nextPrayerLabel(name: String) = "Sonraki vakit: $name"
    override fun atTime(time: String) = "saat $time"
    override val prevDay = "Önceki gün"
    override val nextDay = "Sonraki gün"
    override val monthTable = "Aylık çizelge"
    override val hideMonthTable = "Çizelgeyi gizle"
    override fun monthTableTitle(m: Int, y: Int) = "${gregMonths[m - 1]} $y namaz vakitleri"
    override val colDay = "Gün"
    override val locationAndMethod = "Konum ve hesaplama"
    override val useMyLocation = "Mevcut konumumu kullan"
    override val locating = "Konumunuz bulunuyor…"
    override val orPickCity = "Veya bir şehir seçin"
    override val pickCity = "Şehir seçin"
    override val searchCity = "Şehir ara"
    override val myLocation = "Konumum"
    override val calcMethod = "Hesaplama yöntemi"
    override val methods = mapOf(
        "makkah" to "Ümmü'l-Kurâ (Suudi Arabistan)",
        "mwl" to "Müslüman Dünya Birliği",
        "egypt" to "Mısır Genel Ölçme Kurumu",
        "dubai" to "BAE (Dubai)",
        "kuwait" to "Kuveyt",
        "qatar" to "Katar",
        "jordan" to "Ürdün",
        "palestine" to "Filistin (Dâru’l-İftâ)",
        "lebanon" to "Lübnan (Dâru’l-Fetvâ)",
        "syria" to "Suriye",
        "libya" to "Libya",
        "bahrain" to "Bahreyn",
        "brunei" to "Brunei",
        "azerbaijan" to "Kafkasya Müslümanları İdaresi (Azerbaycan)",
        "uzbekistan" to "Özbekistan Müslümanları Dinî İdaresi",
        "kazakhstan" to "Kazakistan Müslümanları Dinî İdaresi",
        "tatarstan" to "Tataristan Müslümanları Dinî İdaresi",
        "uk" to "Londra Birleşik Takvimi (Birleşik Krallık)",
        "paris" to "Paris Büyük Camii",
        "europe" to "Avrupa Birleşik Yöntemi (İstanbul 2021)",
        "bosnia" to "Bosna-Hersek İslam Birliği",
        "morocco" to "Fas",
        "algeria" to "Cezayir",
        "tunisia" to "Tunus",
        "karachi" to "İslami İlimler Üniversitesi, Karaçi",
        "turkey" to "Diyanet (Türkiye)",
        "tehran" to "Tahran Üniversitesi Jeofizik Enstitüsü",
        "indonesia" to "Din İşleri Bakanlığı (Endonezya)",
        "malaysia" to "JAKIM (Malezya)",
        "singapore" to "MUIS (Singapur)",
        "russia" to "Rusya Müslümanları Dinî İdaresi",
        "isna" to "Kuzey Amerika (ISNA)",
        "france" to "Fransa İslami Kuruluşlar Birliği",
    )
    override val asrMethod = "İkindi hesabı"
    override val asrStandard = "Cumhur (Şafii, Maliki, Hanbeli)"
    override val asrHanafi = "Hanefi"
    override val latLng = "Enlem / boylam"
    override val adhanAlert = "Ezan bildirimi"
    override val adhanAlertDesc = "Her namaz vakti girdiğinde bildirim"
    override val timesMayDiffer = "Vakitler, ülkenizin resmî takviminden bir iki dakika farklı olabilir."
    override fun endsAt(t: String) = "Biter $t"
    override fun iqamaAt(t: String) = "Kamet $t"
    override val iqamaTitle = "Kamet vakitleri"
    override val iqamaDesc = "Camiinizde ezan ile kamet arasındaki dakika; 0 gizler."
    override val prayerEndsNote = "Sabah namazının vakti güneşin doğuşuyla, öğle ikindinin girişiyle, ikindi güneşin batışıyla (güneş sararıncaya kadar geciktirmek mekruhtur), akşam kızıl şafağın kaybolmasıyla biter; yatsının muhtar vakti gece yarısında sona erer, zaruret vakti ise sabaha kadar sürer."
    override val locationFound = "Konum bulundu ✓"
    override val locationFailed = "Konum alınamadı. Konum hizmetlerinin açık olduğundan emin olun."
    override val locationDenied = "Konum izni verilmedi. Şehrinizi listeden seçin."
    override val cities = mapOf(
        "makkah" to "Mekke", "madinah" to "Medine", "riyadh" to "Riyad", "jeddah" to "Cidde",
        "dammam" to "Dammam", "abha" to "Ebha", "dubai" to "Dubai", "abudhabi" to "Abu Dabi", "sharjah" to "Şarika",
        "kuwait" to "Kuveyt", "doha" to "Doha", "manama" to "Manama", "muscat" to "Maskat",
        "cairo" to "Kahire", "alexandria" to "İskenderiye", "aswan" to "Asvan", "amman" to "Amman",
        "jerusalem" to "Kudüs (el-Kuds)", "gaza" to "Gazze", "beirut" to "Beyrut", "damascus" to "Şam", "aleppo" to "Halep",
        "baghdad" to "Bağdat", "basra" to "Basra", "erbil" to "Erbil", "sanaa" to "Sana", "aden" to "Aden",
        "khartoum" to "Hartum", "tripoli" to "Trablus", "benghazi" to "Bingazi", "tunis" to "Tunus",
        "algiers" to "Cezayir", "oran" to "Vahran", "rabat" to "Rabat", "casablanca" to "Kazablanka",
        "marrakesh" to "Marakeş", "nouakchott" to "Nuakşot", "mogadishu" to "Mogadişu", "djibouti" to "Cibuti",
        "istanbul" to "İstanbul", "ankara" to "Ankara", "karachi" to "Karaçi", "lahore" to "Lahor",
        "islamabad" to "İslamabad", "delhi" to "Delhi", "mumbai" to "Mumbai", "hyderabad" to "Haydarabad",
        "dhaka" to "Dakka", "chittagong" to "Çittagong", "kabul" to "Kabil", "tehran" to "Tahran", "mashhad" to "Meşhed",
        "tashkent" to "Taşkent", "baku" to "Bakü", "almaty" to "Almatı", "moscow" to "Moskova", "kazan" to "Kazan",
        "grozny" to "Grozni", "kualalumpur" to "Kuala Lumpur", "penang" to "Penang", "singapore" to "Singapur",
        "brunei" to "Bandar Seri Begawan", "jakarta" to "Cakarta", "surabaya" to "Surabaya", "bandung" to "Bandung",
        "medan" to "Medan", "makassar" to "Makassar", "lagos" to "Lagos", "kano" to "Kano", "dakar" to "Dakar",
        "sarajevo" to "Saraybosna", "london" to "Londra", "birmingham" to "Birmingham", "paris" to "Paris",
        "marseille" to "Marsilya", "lyon" to "Lyon", "brussels" to "Brüksel", "amsterdam" to "Amsterdam",
        "berlin" to "Berlin", "hamburg" to "Hamburg", "cologne" to "Köln", "munich" to "Münih",
        "vienna" to "Viyana", "stockholm" to "Stockholm", "newyork" to "New York", "chicago" to "Şikago",
        "losangeles" to "Los Angeles", "toronto" to "Toronto", "montreal" to "Montreal", "sydney" to "Sidney",
    )
    override val palestine = "Filistin"

    // ---------- Notifications ----------
    override val channelName = "Namaz vakitleri"
    override val channelDesc = "Her namaz vakti girdiğinde bildirim"
    override fun prayerNowTitle(prayer: String) = "$prayer vakti girdi"
    override fun prayerNowText(city: String) = "$city — haydi namaza"
    // ---------- Adhan & alerts ----------
    override val adhanSettings = "Ezan ve uyarılar"
    override val adhanSettingsSub = "Müezzin, her vakit için uyarı ve titreşim"
    override val alertPerPrayer = "Her vakit için uyarı"
    override val alertModeAdhan = "Ezan"
    override val alertModeVibrate = "Yalnızca titreşim"
    override val alertModeSilent = "Sessiz bildirim"
    override val alertModeOff = "Uyarı yok"
    override val alertModesHint = "“Ezan” ezanın tamamını çalar, “Yalnızca titreşim” sessizce titrer, “Sessiz bildirim” sessiz bir bildirim gösterir, “Uyarı yok” o vakit için hiçbir şey göndermez."
    override val endAlertTitle = "Vakit çıkmadan önce"
    override val endAlertHint = "Namaz vakti çıkmadan kısa süre önce, olağan bildirim sesiyle nazik bir hatırlatma. Her vaktin bitişi namaz vakitleri sayfasında gösterilendir: sabah güneşin doğuşuyla, öğle ikindinin girişiyle, ikindi güneşin batışıyla, akşam şafağın kaybolmasıyla, yatsı ise gece yarısında biter."
    override val endAlertBefore = "Bitişten kaç dakika önce"
    override fun endAlertNotice(prayer: String, n: Int) = "$prayer vaktinin çıkmasına $n dakika kaldı"
    override fun endAlertBody(t: String) = "Vaktin çıkış saati: $t — kılmak için hâlâ vakit var."
    override val muezzinTitle = "Müezzin"
    override val fajrAdhanTitle = "Sabah ezanı"
    override val fajrAdhanHint = "Sabah ezanında “Es-salâtü hayrun mine’n-nevm” (namaz uykudan hayırlıdır) eklenir."
    override val fajrSameAsOthers = "Diğer vakitlerle aynı"
    override val muezzinNames = mapOf(
        "asim" to "Asim Javed",
        "klcc" to "KLCC Camii, Kuala Lumpur",
        "mirza" to "Moazzambeg Mirza, Ahmedabad",
        "adam" to "Adam-synagda (Wikimedia Commons)",
        "kalkan_fajr" to "Sabah ezanı — Kalkan",
        "madinah" to "Mescid-i Nebevî, Medine",
        "andrewler" to "Andrewler (Wikimedia Commons)",
        "aaqib" to "Aaqib Azeez",
        "fouad" to "Fouad Adan",
        "fouad_fajr" to "Sabah ezanı — Fouad Adan",
        "kas_fajr" to "Sabah ezanı — Kaş",
        "malmo_fajr" to "Sabah ezanı — Besim Azemi, Malmö",
        "shalqar" to "Şalkar Camii, Kazakistan",
    )
    override val playAdhan = "Ezanı dinle"
    override val stopAdhan = "Durdur"
    override val vibrationTitle = "Titreşim türü"
    override val vibeNames = mapOf("short" to "Kısa", "double" to "Çift dokunuş", "triple" to "Üçlü dokunuş", "long" to "Uzun", "heartbeat" to "Kalp atışı", "pulse" to "3 darbe", "wave" to "Dalga", "rise" to "Yükselen", "gentle" to "Yumuşak", "strong" to "Güçlü", "knock" to "Kapı çalma", "rapid" to "Hızlı")
    override val tryVibration = "Titreşimi dene"
    override val adhanStopHint = "Ezanı durdurmak için bildirimdeki “Durdur”a dokunun veya bir ses tuşuna basın. Telefon sessiz ya da titreşim modundaysa uyarı o moda uyar."
    override val adhanIosNote = "iPhone bildirim seslerini 30 saniyeyle sınırlar; bu yüzden bildirimde ezanın başı çalar, vakit girdiğinde Mizan açıksa ezanın tamamı çalar. Bildirimler iPhone’un kendi titreşimiyle titrer (Ayarlar › Sesler ve Dokunuş); buradaki türler Mizan açıkken hissedilir."
    override val recordingSources = "Kayıt kaynakları"

    // ---------- Qibla ----------
    override val qiblaTitle = "Kıble Yönü"
    override val noCompass = "Cihazınızda pusula yok. Aşağıdaki açıya göre elle yönlendirin."
    override val facingQibla = "✓ Kıbleye dönüksünüz"
    override fun turnRight(deg: Int) = "Telefonu ${deg}° sağa çevirin"
    override fun turnLeft(deg: Int) = "Telefonu ${deg}° sola çevirin"
    override val qiblaAngle = "Coğrafi kuzeye göre kıble açısı"
    override fun towards(dir: String) = "Yön: $dir"
    override val directions = listOf("kuzey", "kuzeydoğu", "doğu", "güneydoğu", "güney", "güneybatı", "batı", "kuzeybatı")
    override val location = "Konum"
    override val distanceToKaaba = "Kâbe'ye uzaklık"
    override val phoneHeading = "Telefonun yönü"
    override val compassLowAccuracy = "Pusula hassasiyeti düşük: kalibre etmek için telefonu metal ve elektronik cihazlardan uzakta 8 çizerek hareket ettirin."
    override val qiblaTip = "Konumu değiştirmek için Namaz Vakitleri sayfasını kullanın. Doğru ölçüm için telefonu düz ve metallerden uzak tutun."

    // ---------- Nearby mosques ----------
    override val mosquesTitle = "Yakındaki Camiler"
    override val mosquesSubtitle = "Size en yakın camiler"
    override val mosque = "Cami"
    override val unitM = "m"
    override val mosquesLoading = "Yakındaki camiler aranıyor…"
    override val mosquesEmpty = "Yakında cami bulunamadı"
    override val mosquesEmptyHint = "Bölgenizdeki camiler henüz haritada olmayabilir. Harita uygulamanızda aramayı deneyin."
    override val mosquesError = "Camiler yüklenemedi"
    override val mosquesErrorHint = "İnternet bağlantınızı kontrol edip tekrar deneyin."
    override val mosquesLocationFailed = "Konumunuz belirlenemedi. Konum servislerinin açık olduğundan emin olup tekrar deneyin."
    override val mosquesNeedLocation = "Yakındaki camileri görmek için Mizan'ın konumunuzu kullanmasına izin verin ya da Namaz Vakitleri sayfasından şehrinizi seçin."
    override fun mosquesNearSaved(place: String) = "Uygulamada kayıtlı konum olan ${place} yakınındaki camiler gösteriliyor."
    override val openInMaps = "Haritada ara"
    override val mosqueDirections = "Camiye yol tarifi"
    override val appleMaps = "Apple Haritalar"
    override val googleMaps = "Google Haritalar"
    override val osmAttribution = "© OpenStreetMap katkıda bulunanlar"
    override val mosquesPrivacyOsm = "Arama için yaklaşık konumunuz (yaklaşık 100 m hassasiyetle), sizi veya cihazınızı tanımlayan hiçbir bilgi olmadan OpenStreetMap hizmetine gönderilir. Mizan bunu saklamaz."
    override val mosquesPrivacyApple = "Arama için konumunuz, Haritalar uygulamasında olduğu gibi Apple Haritalar'a gönderilir. Mizan bunu saklamaz."
    override val mosquesMap = "Yakındaki camilerin haritası"

    // ---------- Tasbih ----------
    override val tasbihTitle = "Dijital Tespih"
    override val tasbihSubtitle = "Saymak için daireye dokunun"
    override val modeFree = "Serbest zikir"
    override val modeAfterPrayer = "Namaz sonrası"
    override fun ofGoal(n: Int) = "/ $n"
    override val nextDhikr = "Sonraki zikre geçin"
    override val completedHundred = "Allah kabul etsin ✓ Yüzü tamamladınız"
    override fun completedN(n: Int) = "$n tamamlandı ✓"
    override val reset = "Sıfırla"
    override val undo = "Geri al"
    override val chooseDhikr = "Zikir seçin"
    override val targetCount = "Hedef sayı"
    override val yourStats = "İstatistikleriniz"
    override val roundsDone = "tamamlanan tur"
    override val todayCount = "bugün"
    override val totalCount = "toplam"
    override val dhikrLabels = listOf(
        "Sübhanallah", "Elhamdülillah", "Allahu Ekber", "Lâ ilâhe illallah", "Estağfirullah",
        "Sübhanallahi ve bihamdihi", "Sübhanallahil-azîm", "Lâ havle ve lâ kuvvete illâ billâh", "Peygamber'e salavat ﷺ",
    )
    override val dhikrMeanings = listOf(
        "Allah'ı her türlü noksanlıktan tenzih ederim",
        "Hamd Allah'a mahsustur",
        "Allah en büyüktür",
        "Allah'tan başka ilah yoktur",
        "Allah'tan bağışlanma dilerim",
        "Allah'ı hamd ile tesbih ederim",
        "Yüce Allah'ı tesbih ederim",
        "Güç ve kuvvet ancak Allah'tandır",
        "Allah'ım, Muhammed'e salât eyle",
    )
    override val tamamMeaning = "Allah'tan başka ilah yoktur; O tektir, ortağı yoktur. Mülk O'nundur, hamd O'na mahsustur. O her şeye kadirdir."
    override val tapToCount = "Saymak için dokunun"

    // ---------- Zakat ----------
    override val zakatTitle = "Zekât Hesaplama"
    override val zakatSubtitle = "Nisaba ulaşan ve üzerinden bir kameri yıl geçen malın %2,5'i"
    override val partCash = "Nakit ve bakiyeler"
    override val partReceivables = "Tahsili umulan alacaklar"
    override val partGold = "Altın"
    override val partSilver = "Gümüş"
    override val partStocks = "Hisseler"
    override val partTrade = "Ticaret malları"
    override val enterGoldPrice = "Nisabı hesaplamak için altın fiyatını girin"
    override val enterSilverPrice = "Nisabı hesaplamak için gümüş fiyatını girin"
    override val nisabReached = "✓ Malınız nisaba ulaştı — zekât farz"
    override val belowNisab = "Nisabın altında — zekât gerekmez"
    override val enterAssets = "Varlıklarınızı girin"
    override val zakatDue = "Verilecek zekât"
    override val totalAssets = "Zekâta tabi toplam varlık"
    override val deductedDebts = "Düşülen borçlar"
    override val netBase = "Zekâta tabi net varlık"
    override val nisabValue = "Nisap değeri"
    override val approxEquals = "Yaklaşık karşılığı"
    override fun goldGrams24(g: String) = "$g g 24 ayar altın"
    override val shareResult = "Sonucu paylaş"
    override fun zakatShareText(zakat: String, base: String) = "Vermem gereken zekât: $zakat (zekâta tabi varlık $base)"
    override val settingsAndPrices = "Ayarlar ve fiyatlar"
    override val currency = "Para birimi"
    override val nisabBasis = "Para için esas alınan nisap"
    override val nisabGold = "Altın (85 g)"
    override val nisabSilver = "Gümüş (595 g)"
    override val goldPrice24 = "24 ayar altının gram fiyatı"
    override val goldPriceHint = "Kuyumcudan veya ülkenizdeki güvenilir bir fiyat sitesinden"
    override val silverPrice = "Gümüşün gram fiyatı (isteğe bağlı)"
    override val cashSection = "Nakit ve bakiyeler"
    override val cashInHand = "Eldeki nakit"
    override val bankBalances = "Banka ve cüzdan bakiyeleri"
    override val receivablesField = "Geri ödenmesini beklediğiniz alacaklar"
    override val otherMoney = "Diğer paralar"
    override val goldSilverSection = "Altın ve gümüş (gram)"
    override fun goldKarat(k: Int) = "$k ayar altın"
    override val pureSilver = "Saf gümüş"
    override val includeJewelry = "Kullanılan ziynet eşyasını dahil et (Hanefi görüşü, daha ihtiyatlı)"
    override val jewelryField = "Bunun kullanılan ziynet kısmı (21 ayar karşılığı)"
    override val jewelryHint = "Kullanılan ziynete zekât düşmediği yönündeki cumhur görüşüne göre hariç tutulur"
    override val investSection = "Yatırım ve ticaret"
    override val stocksTrade = "Alım satım için hisseler (piyasa değeri)"
    override val stocksLong = "Uzun vadeli hisseler (zekâta tabi kısım)"
    override val tradeGoods = "Ticaret malları (stok değeri)"
    override val deductSection = "Düşülecekler"
    override val debtsField = "Bu yıl vadesi gelen borçlarınız"
    override val debtsHint = "Yalnızca zekât yılı içinde ödenecek taksitler"
    override val breakdownTitle = "Mal türüne göre zekât"
    override val zakatNote = "Verileriniz yalnızca cihazınızda kalır. Allah, zekâtın verileceği sekiz sınıfı Tevbe suresinde (9:60) bildirmiştir."

    // ---------- Zakat al-Fitr ----------
    override val fitrTitle = "Fitre"
    override val fitrSubtitle = "Bayram namazından önce verilir"
    override val foodAmountDue = "Verilecek gıda miktarı"
    override val totalCashValue = "Toplam nakit bedel"
    override fun forPeople(n: Int) = tr(n.toLong(), "kişi") + " için"
    override val peopleCount = "Fitresini verdiğiniz kişi sayısı (siz dahil)"
    override val modeFood = "Gıda (sâ')"
    override val modeMoney = "Nakit bedel"
    override val foodType = "Gıda türü"
    override val foods = mapOf(
        "rice" to "Pirinç", "riceSafe" to "Pirinç (daha ihtiyatlı)", "wheat" to "Buğday",
        "dates" to "Hurma", "barley" to "Arpa", "other" to "Başka miktar…",
    )
    override fun approxKg(kg: String) = "yaklaşık $kg kg"
    override val saWeight = "Bir sâ' ağırlığı (kg)"
    override val kgPrice = "Kilogram fiyatı (isteğe bağlı)"
    override val kgPriceHint = "Gıdanın yaklaşık maliyetini hesaplamak için"
    override val saPerPerson = "Kişi başı bir sâ'"
    override val approxCost = "Tahmini maliyet"
    override val valuePerPerson = "Kişi başı fitre bedeli"
    override val valuePerPersonHint = "Ülkenizdeki resmî kurum tarafından her yıl açıklanır"
    override val valueNote = "Bedel olarak vermek Hanefi görüşüdür; cumhur gıda olarak verir."
    override val fitrTimingNote = "Veriliş zamanı: bayram namazından önce. Bir iki gün önceden verilebilir, ancak mazeretsiz olarak namazdan sonraya bırakılmamalıdır. Fakirlere ve yoksullara verilir."

    // ---------- Fidya & Kaffarah ----------
    override val fidyaTitle = "Fidye ve Kefaret"
    override val fidyaSubtitle = "Doyurma miktarları kilogram ve bedel olarak"
    override val tabFidya = "Fidye"
    override val tabOath = "Yemin"
    override val tabIntercourse = "Cima"
    override val fidyaResult = "Tutulamayan oruçların fidyesi"
    override fun fidyaSub(days: Int) = tr(days.toLong(), "gün") + " için — her gün için bir fakir"
    override val fidyaNote = "Yaşlılık veya iyileşme umudu olmayan hastalık gibi sebeplerle oruç tutmaktan sürekli aciz olan kişi içindir. Tüm günler için tek bir fakir veya birkaç kişi doyurulabilir."
    override val oathResult = "Yemin kefareti"
    override fun oathSub(oaths: Int) = if (oaths > 1) tr(oaths.toLong(), "kefaret") + " × 10 fakir" else "10 fakiri doyurmak"
    override val oathAlternative = "Gücü yetmezse"
    override fun fastDays(n: Int) = tr(n.toLong(), "gün") + " oruç"
    override val oathNote = "On fakiri doyurmak, giydirmek veya bir köle azat etmek arasında seçim yapılır; buna gücü yetmeyen üç gün oruç tutar (Mâide suresi 5:89)."
    override val intercourseResult = "Ramazan gündüzü cinsel ilişki kefareti"
    override val intercourseSub = "Oruç tutamazsa 60 fakiri doyurmak"
    override val ifStartToday = "Bugün oruca başlarsanız bitiş tarihi"
    override val twoMonthsDuration = "İki kameri ayın süresi"
    override val intercourseNote = "Sırasıyla: bir köle azat etmek; mümkün değilse iki ay aralıksız oruç tutmak; buna da gücü yetmezse altmış fakiri doyurmak — ayrıca o günün kazası ve tövbe gerekir."
    override val daysField = "Gün sayısı"
    override val oathsField = "Kefaret sayısı"
    override val feedMeasure = "Fakir başına gıda"
    override val muddOption = "Bir müd — yaklaşık 0,75 kg (Maliki ve Şafii)"
    override val halfSaOption = "Yarım sâ' — yaklaşık 1,5 kg (çağdaş fetvalar)"
    override val poorCount = "Fakir / öğün sayısı"
    override val approxValue = "Yaklaşık bedel"

    // ---------- Fasting tracker ----------
    override val fastingTitle = "Oruç"
    override val fastingSubtitle = "Ramazan, kaza ve nafile oruçlar"
    override val fastingNow = "Bugün oruçlusunuz"
    override val fastingVoluntaryToday = "Bugün nafile oruç"
    override val fastingTodayHint = "Bugün oruçluysanız açın: sahurun bitişine ve iftara geri sayım görünür, gün kaydedilir."
    override val fastingForbiddenToday = "Bugün bayram ya da teşrik günlerinden biri; bu günlerde oruç tutulmaz."
    override val fastingFasted = "Tutuldu"
    override val fastingMissed = "Tutulmadı"
    override val fastingUnmarked = "İşaretsiz"
    override val fastingRamadanHint = "Bir güne dokunun: oruç tutuldu; tekrar dokunun: tutulmadı; bir kez daha: işaret silinir. Tutulmayan günler kaza günlerine eklenir."
    override val fastingQadaTitle = "Kaza orucu"
    override val fastingQadaOwed = "Kaza edilecek gün"
    override val fastingMadeUp = "Bir gün kaza ettim"
    override val fastingHistory = "Geçmiş"
    override val fastingNothingYet = "Henüz kayıt yok"
    override val fastingLogAdded = "Gün eklendi"
    override val fastingLogRemoved = "Gün silindi"
    override val fastingLogMadeUp = "Gün kaza edildi"
    override val fastingLogMissed = "Ramazan’da tutulmadı"
    override val fastingSunnahTitle = "Nafile oruçlar"
    override val fastingUpcoming = "Yaklaşan günler"
    override val fastingKinds = mapOf(
        "arafah" to "Arefe günü", "tasua" to "Tasua (9 Muharrem)", "ashura" to "Aşure (10 Muharrem)", "shawwal" to "Şevval’in altı günü", "white" to "Eyyâm-ı biyz (13–15)", "monday" to "Pazartesi", "thursday" to "Perşembe",
    )
    override val fastingLogged = "Kaydedilen nafile oruç"
    override fun fastingShawwal(done: Int) = "Şevval’in altı günü: ${done}/6"
    override val fastingRemind = "Bir önceki akşam hatırlat"
    override fun fastingRemindDesc(time: String) = "Nafile oruç gününden bir önceki akşam bildirim (saat ${time})"
    override fun fastingRemindTitle(what: String) = "Yarın: ${what}"
    override val fastingRemindBody = "Yarınki nafile oruç için hatırlatma"
    override val fastingChannel = "Oruç hatırlatmaları"

    // ---------- Prayer log ----------
    override val plogTitle = "Namaz Takibi"
    override val plogSubtitle = "Beş vakit namaz ve kaza"
    override val plogHint = "Kıldığınız namaza dokunun; diğer seçenekler için basılı tutun"
    override val plogOnTime = "Vaktinde"
    override val plogJamaah = "Cemaatle"
    override val plogLate = "Vaktinden sonra"
    override val plogMissed = "Kılınmadı"
    override val plogToQada = "Kaza listesinde"
    override val plogExcused = "Mazeretli"
    override val plogClear = "İşareti kaldır"
    override val plogUnmarked = "İşaretlenmedi"
    override val plogNotYet = "Vakti henüz girmedi"
    override val plogOptions = "İşaretleme seçenekleri"
    override val plogToday = "Bugünün namazları"
    override fun plogOf(done: Int) = "5 vakitten ${done}"
    override val plogDayFull = "Tam gün"
    override val plogDayExcused = "Mazeretli gün"
    override val plogExcuseDay = "Bu günü mazeretli işaretle"
    override val plogExcuseUndo = "Mazereti kaldır"
    override val plogExcuseDesc = "Örneğin hayız veya nifas hâlinde: o günün namazları sayılmaz, art arda tam günler kesilmez."
    override val plogProgress = "İlerleme"
    override val plogWeek = "Son 7 gün"
    override val plogPartial = "Bazı namazlar"
    override val plogRate = "Kılınan"
    override val plogStreak = "Art arda tam gün"
    override val plogEmptyTitle = "Bir namazla başlayın"
    override val plogEmptyBody = "Bugün kıldığınız bir namaza dokunun. Bu kayıt yalnızca sizindir; cihazınızda ve yedeğinizde saklanır."
    override val plogProgressEmpty = "İlk namazı işaretledikten sonra günleriniz burada görünür."
    override val plogQadaTitle = "Kaza namazları"
    override val plogQadaLeft = "Kaza edilecek namaz"
    override val plogQadaAuto = "“Kılınmadı” olarak işaretlenen namaz buraya kendiliğinden eklenir."
    override val plogQadaDone = "Birini kaza ettim"
    override fun plogQadaPlan(days: String) = "Her gün her vakitten bir kaza ile: ${days}"

    // ---------- Hijri converter ----------
    override val hijriTitle = "Hicri Tarih"
    override val hijriSubtitle = "Ümmü'l-Kurâ takvimi"
    override val correspondingHijri = "Karşılık gelen Hicri tarih"
    override val correspondingGreg = "Karşılık gelen Miladi tarih"
    override val enterGregYear = "1882 ile 2174 arasında bir yıl girin"
    override val enterHijriYear = "1300 ile 1600 arasında bir Hicri yıl girin"
    override val gregToHijri = "Miladi → Hicri"
    override val hijriToGreg = "Hicri → Miladi"
    override val todayDate = "Bugünün tarihi"
    override val prevMonth = "Önceki ay"
    override val nextMonth = "Sonraki ay"
    override val calendarHint = "Büyük sayı Hicri, küçük sayı Miladi tarihtir. Çevirmek için bir güne dokunun."
    override val moonNote = "Hilalin görülmesine bağlı olarak tarih bazı ülkelerde bir gün farklı olabilir."

    // ---------- Age ----------
    override val ageTitle = "Yaş Hesaplama"
    override val ageSubtitle = "Hicri ve Miladi yıllarla"
    override val ageGregorian = "Yaşınız (Miladi)"
    override fun ymd(y: Int, m: Int, d: Int) = "${tr(y.toLong(), "yıl")} ${tr(m.toLong(), "ay")} ${tr(d.toLong(), "gün")}"
    override fun inHijri(age: String) = "Hicri: $age"
    override val birthGreg = "Doğum tarihi (Miladi)"
    override val birthHijri = "Doğum tarihi (Hicri)"
    override val birthWeekday = "Doğduğunuz gün"
    override val nextBirthday = "Sonraki doğum günü"
    override val birthdayToday = "Bugün 🎉"
    override val tileDays = "gün"
    override val tileWeeks = "hafta"
    override val tileHours = "saat"
    override val yourAge = "Yaşınız"
    override val birthAfterToday = "Doğum tarihi bugünden sonra"
    override val enterBirth = "Doğum tarihinizi girin"
    override val birthDate = "Doğum tarihi"
    override val gregorian = "Miladi"
    override val hijri = "Hicri"

    // ---------- Islamic events ----------
    override val eventsTitle = "Dinî Günler"
    override val eventsSubtitle = "Ümmü'l-Kurâ takvimine göre geri sayım"
    override val events = mapOf(
        "ramadan" to Named("Ramazan", "Oruç, gece ibadeti ve Kur'an tilaveti ayı."),
        "lastTen" to Named("Son on gece", "Aralarında bin aydan hayırlı olan Kadir Gecesi vardır."),
        "eidFitr" to Named("Ramazan Bayramı", "Fitre, bayram namazından önce verilir."),
        "shawwal" to Named("Şevval'in altı günü", "Kim Ramazan orucunu tutar, ardından Şevval'den altı gün oruç tutarsa, ömür boyu oruç tutmuş gibi olur (Müslim)."),
        "dhulHijjah" to Named("Zilhiccenin ilk on günü", "Dünyanın en faziletli günleri; salih ameller ve tekbir müstehaptır."),
        "arafah" to Named("Arefe Günü", "Hacda olmayanlar için bu günün orucu geçmiş ve gelecek yılın günahlarına kefarettir (Müslim)."),
        "eidAdha" to Named("Kurban Bayramı", "Kurban kesme günü; ardından üç teşrik günü gelir."),
        "newYear" to Named("Hicri Yılbaşı", "Yeni bir Hicri yılın başlangıcı."),
        "ashura" to Named("Aşure Günü", "Bu günün orucu geçmiş yılın günahlarına kefarettir (Müslim); dokuzuncu günün de birlikte tutulması müstehaptır."),
    )
    override val unitDays = "gün"
    override val unitHours = "saat"
    override val unitMinutes = "dk"
    override val unitSeconds = "sn"
    override val eventsNote = "Tarihler yaklaşıktır (Ümmü'l-Kurâ) ve ülkenizdeki hilal gözlemine göre bir gün farklı olabilir."

    // ---------- Inheritance ----------
    override val inhTitle = "Miras Hesaplama"
    override val inhSubtitle = "Ferâiz hükümlerine göre miras taksimi"
    override val aslLabel = "Mesele aslı (asl)"
    override val awlCase = "Avl meselesi (paylar terikeyi aşıyor)"
    override val raddCase = "Redd meselesi (artan geri verilir)"
    override val adilCase = "Âdile (denk) mesele"
    override fun tashihFrom(n: Long) = tr(n, "paya") + " tashih edildi"
    override val sharesTitle = "Mirasçıların payları"
    override fun blockedBy(by: String) = "$by tarafından hacbedildi"
    override fun perPerson(v: String) = "kişi başı $v"
    override val shareDivision = "Taksimi paylaş"
    override fun divisionShareText(list: String) = "Miras taksimi: $list"
    override val listSeparator = ", "
    override val addHeirs = "Aşağıdaki listeden mirasçıları ekleyin"
    override val deceasedAndEstate = "Vefat eden ve terike"
    override val deceasedMale = "Vefat eden erkek"
    override val deceasedFemale = "Vefat eden kadın"
    override val estateTotal = "Toplam terike"
    override val funeralCosts = "Cenaze ve defin masrafları"
    override val deceasedDebts = "Vefat edenin borçları"
    override val bequest = "Vasiyet (mirasçı olmayana)"
    override val bequestHint = "Mirasçılar onaylamadıkça borçlardan sonra kalanın üçte birini aşamaz"
    override val netEstate = "Taksim edilecek net terike"
    override val bequestCapped = "(vasiyet üçte bir ile sınırlandı)"
    override val newCase = "Yeni mesele başlat"
    override val inhDisclaimer = "Sonuç, cumhurun görüşüne dayalı bir rehberdir; şer'î mahkemenin veya ferâiz âliminin yerini tutmaz."
    override val heirs = mapOf(
        "husband" to "Koca", "wife" to "Karı", "father" to "Baba", "mother" to "Anne",
        "gf" to "Dede (babanın babası)", "gmm" to "Anneanne", "gmf" to "Babaanne",
        "son" to "Oğul", "daughter" to "Kız", "gson" to "Oğlun oğlu", "gdau" to "Oğlun kızı",
        "fb" to "Öz erkek kardeş", "fs" to "Öz kız kardeş", "pb" to "Baba bir erkek kardeş", "ps" to "Baba bir kız kardeş",
        "mb" to "Anne bir erkek kardeş", "ms" to "Anne bir kız kardeş", "fnep" to "Öz erkek kardeşin oğlu", "pnep" to "Baba bir erkek kardeşin oğlu",
        "fun" to "Öz amca", "pun" to "Baba bir amca", "fcous" to "Öz amcanın oğlu", "pcous" to "Baba bir amcanın oğlu",
    )
    override val heirGroups = mapOf(
        "spouses" to "Eşler", "ascendants" to "Anne-baba ve dede-nineler", "descendants" to "Çocuklar ve torunlar",
        "siblings" to "Kardeşler", "distant" to "Uzak erkek akrabalar",
    )
    override val blockers = mapOf(
        "gf" to "Dede",
        "twoDaughters" to "İki kız (üçte iki tamamlandı)",
        "descendant" to "Mirasçı çocuk veya torun",
        "fbAfterMuadda" to "Öz erkek kardeş (muadde sonrası)",
        "fsTookRest" to "Kalanı alan öz kız kardeş",
        "gfAndSiblings" to "Dede ve kardeşler",
        "twoFullSisters" to "İki öz kız kardeş",
        "fsGhayr" to "Öz kız kardeş (kızlarla birlikte asabe)",
    )
    override fun shareType(t: ShareType, radd: Boolean) = when (t) {
        ShareType.FARD -> "Farz pay"
        ShareType.FARD_TASIB -> "Farz pay + asabe"
        ShareType.FARD_TAKMILA -> "Farz pay (üçte ikiyi tamamlama)"
        ShareType.TASIB -> "Asabe"
        ShareType.TASIB_BIL_GHAYR -> "Erkek kardeşiyle asabe"
        ShareType.TASIB_MAA_GHAYR -> "Kızlarla birlikte asabe"
        ShareType.TASIB_MAA_JADD -> "Dedeyle birlikte asabe"
        ShareType.FARD_THEN_MUQASAMA -> "Farz pay, sonra mukaseme"
        ShareType.JADD_MUQASAMA -> "Kardeşlerle: mukaseme"
        ShareType.JADD_THIRD_ESTATE -> "Kardeşlerle: terikenin üçte biri"
        ShareType.JADD_THIRD_REST -> "Kardeşlerle: kalanın üçte biri"
        ShareType.JADD_SIXTH -> "Kardeşlerle: terikenin altıda biri"
    } + if (radd) " + redd" else ""
    override fun inhNote(n: InhNote) = when (n) {
        InhNote.MatSiblingsShare -> "Anne bir kardeşler üçte biri, erkek-kadın ayrımı olmaksızın eşit olarak paylaşır."
        InhNote.Umariyya -> "Bu, iki Ömeriyye meselesinden biridir: anne, eşin payından sonra kalanın üçte birini alır."
        InhNote.GrandmothersShare -> "İki nine altıda biri paylaşır."
        InhNote.FullSistersGhayr -> "Öz kız kardeşler, kızlarla birlikte asabe olur."
        InhNote.Akdariyya -> "Bu, Ekderiyye meselesidir: kız kardeşe yarım, dedeye altıda bir verilir ve mesele 9'a avl eder; sonra ikisinin payı birleştirilip erkeğe iki, kadına bir oranında bölünür ve mesele 27 paya tashih edilir."
        is InhNote.JaddRule -> "Dede, kardeşlerle birlikteyken kendisi için en elverişli olanı alır: mukaseme (paylaşma) veya " +
            (if (n.otherFard) "kalanın üçte biri ya da terikenin altıda biri" else "terikenin üçte biri") +
            " — cumhurun görüşü (Maliki, Şafii, Hanbeli). Ebû Hanîfe ise dedenin, baba gibi kardeşleri hacbettiği görüşündedir."
        InhNote.Muadda -> "Baba bir kardeşler mukasemede dedeye karşı sayıldı (muadde), ardından gerektiğinde payları öz kardeşlere geri verilir."
        is InhNote.NothingLeft -> "Farz paylardan sonra bir şey kalmadığı için asabe olan mirasçı (${nameOf(n.winner)}) bir şey alamaz."
        InhNote.Mushtaraka -> "Bu, Müşterike (Himariyye) meselesidir: Malikiler ve Şafiiler öz kardeşleri üçte birde anne bir kardeşlere ortak eder; buradaki sonuç Hanefi ve Hanbeli görüşüne göredir."
        is InhNote.Awl -> "Farz paylar mesele aslını aştığı için mesele aslı ${n.asl} yerine ${n.awl} alındı (avl) ve her pay orantılı olarak azaldı."
        InhNote.Radd -> "Asabe bulunmadığından artan kısım, eşler hariç farz sahiplerine payları oranında geri verilir (redd)."
        InhNote.SpouseOnlyRadd -> "Tek mirasçı eştir: birçok çağdaş âlim ve bazı aile kanunları kalanı ona iade eder; önceki âlimler ise zevi'l-erhâma, sonra beytülmâle vermiştir."
        InhNote.NoHeirs -> "Farz sahibi veya asabe mirasçı yoktur; terike zevi'l-erhâma, sonra beytülmâle geçer. Yetkili mahkemeye başvurun."
    }

    // ---------- Quran ----------
    override val tabQuran = "Kur'an"
    override val quranTitle = "Kur'an-ı Kerim"
    override val quranSubtitle = "Tefsirini okumak için bir ayete dokunun"
    override val surahsTab = "Sureler"
    override val juzTab = "Cüzler"
    override val bookmarksTab = "Kaydedilenler"
    override val continueReading = "Okumaya devam et"
    override val startReading = "Okumaya başla"
    override val meccan = "Mekkî"
    override val medinan = "Medenî"
    override fun ayahCount(n: Int) = tr(n.toLong(), "ayet")
    override fun juzName(n: Int) = "$n. Cüz"
    override fun pageName(n: Int) = "Sayfa $n"
    override fun surahAyah(surah: String, ayah: Int) = "$surah · $ayah. Ayet"
    override val surahNames = listOf(
        "Fâtiha", "Bakara", "Âl-i İmrân", "Nisâ", "Mâide", "En'âm",
        "A'râf", "Enfâl", "Tevbe", "Yûnus", "Hûd", "Yûsuf",
        "Ra'd", "İbrâhim", "Hicr", "Nahl", "İsrâ", "Kehf",
        "Meryem", "Tâhâ", "Enbiyâ", "Hac", "Mü'minûn", "Nûr",
        "Furkân", "Şuarâ", "Neml", "Kasas", "Ankebût", "Rûm",
        "Lokmân", "Secde", "Ahzâb", "Sebe'", "Fâtır", "Yâsîn",
        "Sâffât", "Sâd", "Zümer", "Mü'min", "Fussilet", "Şûrâ",
        "Zuhruf", "Duhân", "Câsiye", "Ahkâf", "Muhammed", "Fetih",
        "Hucurât", "Kâf", "Zâriyât", "Tûr", "Necm", "Kamer",
        "Rahmân", "Vâkıa", "Hadîd", "Mücâdele", "Haşr", "Mümtehine",
        "Saf", "Cuma", "Münâfikûn", "Teğâbün", "Talâk", "Tahrîm",
        "Mülk", "Kalem", "Hâkka", "Meâric", "Nûh", "Cin",
        "Müzzemmil", "Müddessir", "Kıyâme", "İnsân", "Mürselât", "Nebe'",
        "Nâziât", "Abese", "Tekvîr", "İnfitâr", "Mutaffifîn", "İnşikâk",
        "Bürûc", "Târık", "A'lâ", "Gâşiye", "Fecr", "Beled",
        "Şems", "Leyl", "Duhâ", "İnşirâh", "Tîn", "Alak",
        "Kadr", "Beyyine", "Zilzâl", "Âdiyât", "Kâria", "Tekâsür",
        "Asr", "Hümeze", "Fîl", "Kureyş", "Mâûn", "Kevser",
        "Kâfirûn", "Nasr", "Tebbet", "İhlâs", "Felak", "Nâs",
    )
    override val searchQuranHint = "Sure veya ayetlerde kelime ara…"
    override val searchQuranGroup = "Sureler"
    override val searchAyahsGroup = "Ayetler"
    override val searchTheQuran = "Kur'an'da ara"
    override val mushafView = "Mushaf görünümü"
    override val ayahView = "Ayet ayet"
    override val textLarger = "Yazıyı büyüt"
    override val textSmaller = "Yazıyı küçült"
    override val tafsirTitle = "Tefsir"
    override val tafsirMuyassar = "Müyesser Tefsiri"
    override val tafsirJalalayn = "Celâleyn Tefsiri"
    override val translationOfMeanings = "Meal"
    override val bookmarkAyah = "Ayeti kaydet"
    override val removeBookmark = "Kaydedilenlerden çıkar"
    override val copy = "Kopyala"
    override val copied = "Kopyalandı ✓"
    override val prevAyah = "Önceki ayet"
    override val nextAyah = "Sonraki ayet"
    override val prevSurah = "Önceki sure"
    override val nextSurah = "Sonraki sure"
    override val noBookmarks = "Henüz kaydedilmiş ayet yok. Kaydetmek için bir ayeti açıp yer imi simgesine dokunun."
    override val noteAction = "Tefekkür"
    override val myNotes = "Tefekkürlerim"
    override val myNotesSub = "Ayetler üzerine düşündükleriniz, yalnızca size özel"
    override val notePlaceholder = "Bu ayette neler düşündünüz?"
    override val noteSaving = "Kaydediliyor…"
    override val noteSaved = "Kaydedildi"
    override val noteFull = "Tefekkürler için ayrılan alan doldu. Kaydetmek için metni kısaltın veya önceki bir tefekkürü silin."
    override val noteDeleteQ = "Bu tefekkür silinsin mi?"
    override val noteDeleteBody = "Silindikten sonra geri getirilemez."
    override val noteDeleted = "Tefekkür silindi"
    override val noteColors = listOf("Renksiz", "Yeşil", "Mavi", "Pembe", "Mor")
    override val noteColorLabel = "Renk"
    override val noteShareLabel = "Tefekkürüm:"
    override val noteSearchHint = "Tefekkürlerinizde arayın"
    override val noteSortRecent = "En yeni"
    override val noteSortMushaf = "Mushaf sırası"
    override val noteAllColors = "Tümü"
    override val noteEmpty = "Henüz bir tefekkür yazmadınız"
    override val noteEmptyHint = "Mushafta bir ayete uzun basın, “Tefekkür” seçeneğine dokunun ve o ayette düşündüklerinizi yazın."
    override val noteNoMatch = "Eşleşen tefekkür yok"
    override val noteEdit = "Tefekkürü düzenle"
    override val noteOnAyah = "Bu ayet için bir tefekkür yazdınız"
    override val savedAyahs = "Kaydedilen ayetler"
    override val quranLoading = "Mushaf açılıyor…"
    override fun hizbName(n: Int) = "$n. Hizb"
    override val khatmaTitle = "Hatmim"
    override val khatmaPlanLabel = "Süre"
    override fun planDays(days: Int) = if (days == 0) "Süresiz" else "$days gün"
    override fun pagesRead(read: Int, total: Int) = "$read / $total sayfa"
    override val todayPortion = "Bugünkü vird"
    override fun streakDays(n: Int) = "Seri: $n gün"
    override fun daysLeftLabel(n: Int) = "Kalan gün: $n"
    override val portionDone = "Bugünkü vird tamam ✓"
    override val khatmaDone = "Hatim tamamlandı ✓ Allah kabul etsin"
    override val newKhatma = "Yeni hatim başlat"
    override fun khatmasCompleted(n: Int) = "Tamamlanan hatimler: $n"
    override val continuePortion = "Virdime devam et"
    override val pagesTab = "Sayfalar"
    override val goToPage = "Sayfaya git"
    override val openPage = "Sayfayı aç"
    override val goButton = "Git"
    override val lastReadChip = "Son okunan"
    override val prevPage = "Önceki sayfa"
    override val nextPage = "Sonraki sayfa"
    override val typePageHint = "Sayfa numarası yaz"
    override fun pageSpan(from: Int, to: Int) = "Sayfa ${from}–$to"
    override val ayahOfDay = "Günün ayeti"
    override val focusMode = "Odak modu"
    override val exitFocus = "Odak modundan çık"
    override val silenceTitle = "Okurken bildirimler susturulsun mu?"
    override val silenceBody = "Odak modunda Mizan «Rahatsız Etmeyin»i açabilir ve okumayı bitirdiğinizde yeniden kapatır. Android bunun için bir kez izin isteyecek."
    override val allow = "İzin ver"
    override val notNow = "Şimdi değil"
    override val tafsirLibrary = "Tefsir kütüphanesi"
    override val tafsirLibrarySub = "Tefsir indirin ve bir ayete dokunduğunuzda hangilerinin görüneceğini seçin"
    override val onDevice = "Bu cihazda"
    override val availableDownloads = "İndirilebilir"
    override val download = "İndir"
    override fun downloadingPct(pct: Int) = "İndiriliyor… %$pct"
    override val cancel = "İptal"
    override val delete = "Sil"
    override fun deleteTafsirQ(name: String) = "“${name}” bu cihazdan silinsin mi?"
    override val showInTafsir = "Tefsirde göster"
    override val builtIn = "Yerleşik"
    override fun sizeMb(mb: String) = "≈ $mb MB"
    override val downloadFailed = "İndirme başarısız. İnternet bağlantınızı kontrol edin."
    override val retry = "Tekrar dene"
    override val moreTafsirs = "Diğer tefsirler"
    override val tafsirLibraryNote = "Tefsirler açık tafsir_api koleksiyonundan (quran.com ve QUL kaynaklı) indirilir. İnternet yalnızca bu indirmeler için kullanılır; sonrasında çevrimdışı çalışırlar."
    override val downloadsTitle = "İndirilenler"
    override val downloadsSub = "Diğer dillerde meal, hadis ve zikirler, ezan kayıtları ve Mushaf sayfaları"
    override fun downloadsUsed(size: String) = "Bu cihazda $size indirildi"
    override val downloadsNone = "Henüz bir şey indirilmedi"
    override val downloadsNote = "Mizan web sitesinden indirilir, sonra internetsiz çalışır. Uygulama dilinizin meali kendiliğinden iner; sildikleriniz siz yeniden indirmedikçe geri gelmez."
    override val dlTranslations = "Kur’an mealleri ve tefsirler"
    override val dlHadith = "Günün hadisi çevirileri"
    override val dlAdhkar = "Zikir çevirileri"
    override val dlAdhan = "Ezan kayıtları"
    override val dlMushaf = "Mushaf sayfaları"
    override val deletePages = "İndirilen sayfaları sil"
    override val deletePagesQ = "İndirilen Mushaf sayfaları silinsin mi? Açtığınızda yeniden inerler."
    override fun downloadSized(mb: String) = "İndir ($mb MB)"
    override val translationMissing = "Dilinizdeki meal henüz bu cihazda değil."
    override val hadithMissing = "Dilinizdeki hadis çevirisi henüz bu cihazda değil."
    override fun ayahRange(from: Int, to: Int) = "${from}–$to. ayetlerin tefsiri"
    override val recitation = "Tilavet"
    override val reciter = "Kâri"
    override val playRecitation = "Tilaveti dinle"
    override val pauseRecitation = "Duraklat"
    override val stopRecitation = "Tilaveti durdur"
    override val repeatAyah = "Her ayeti tekrarla"
    override val listenFromHere = "Bu ayetten itibaren dinle"
    override val listen = "Dinle"
    override val save = "Kaydet"
    override val saved = "Kaydedildi"
    override val ayahActionsHint = "Tefsir, dinleme, kaydetme, kopyalama veya paylaşma için bir ayete uzun basın"
    override val audioNote = "Tilavetler EveryAyah.com üzerinden çalınır. Dinlediğiniz ayetler cihazınıza kaydedilir ve internetsiz de çalışır."
    override val audioError = "Tilavet çalınamadı. İnternet bağlantınızı kontrol edin."
    override val hifzMode = "Hıfz"
    override val revealNext = "Sonrakini göster"
    override val hideAll = "Tümünü gizle"
    override val hifzHint = "Ezberden okuyun, sonra kontrol etmek için gizli ayete dokunun."
    override val displayTitle = "Görünüm"
    override val pageColor = "Sayfa rengi"
    override val toneAuto = "Otomatik"
    override val toneSepia = "Sepya"
    override val toneNight = "Gece"
    override val toneDepth = "3B"
    override val toneDepthNight = "3B Gece"
    override val brightness = "Parlaklık"
    override val brightnessSystem = "Cihaz parlaklığı"
    override val textSizeLabel = "Yazı boyutu"
    override val continueFocus = "Odak modunda devam et"
    override val smartPresets = "Akıllı ayarlar"
    override val presetListen = "Dinle"
    override val presetMemorize = "Ezberle"
    override val presetReview = "Tekrar et"
    override val smartHint = "Ezberle: her ayet 3 kez, kâriden sonra tekrarlamanız için bir duraklamayla. Tekrar et: surenin tamamı, biraz daha hızlı."
    override val range = "Aralık"
    override val rangeContinue = "Kesintisiz"
    override val rangePage = "Bu sayfa"
    override val rangeSurah = "Bu sure"
    override val rangeCustom = "Özel"
    override val fromAyah = "Başlangıç"
    override val toAyah = "Bitiş"
    override val repeatRange = "Aralığı tekrarla"
    override val pauseAfter = "Her ayetten sonra duraklat"
    override val off = "Kapalı"
    override val pauseAyahLength = "Ayet uzunluğu"
    override fun seconds(n: Int) = "$n sn"
    override val speed = "Hız"
    override val sleepTimer = "Uyku zamanlayıcısı"
    override fun minutes(n: Int) = "$n dk"
    override val evidenceTitle = "Deliller ve âlimlerin görüşleri"
    override val evidenceSub = "Bu hükmün kaynağı: Kur'an, Sünnet ve mezhepler"
    override val proofQuran = "Kur'an"
    override val proofHadith = "Hadis"
    override val proofConsensus = "İcmâ"
    override val proofScholars = "Âlimlerin görüşleri"
    override val zakatTypesTitle = "Zekâtın beş türü"
    override val zakatTypesSub = "Zekâtını hesaplamak ve delillerini görmek için bir mal türü seçin"
    override val zkMoneyName = "Para, altın ve gümüş"
    override val zkMoneyDesc = "Nakit, birikim, altın ve gümüş: nisaba ulaşıp üzerinden bir kameri yıl geçince bir kez %2,5"
    override val zkTradeName = "Ticaret malları ve hisseler"
    override val zkTradeDesc = "Satış için tutulan mallar ve hisseler, yıl sonunda değerlenir"
    override val zkLivestockName = "Hayvanlar"
    override val zkLivestockDesc = "Nisaba ulaşan, merada otlayan deve, sığır, koyun ve keçiler"
    override val zkCropsName = "Ekinler ve meyveler"
    override val zkCropsDesc = "Hasatta: sulamaya göre onda bir veya yirmide bir"
    override val zkMineralsName = "Madenler ve define"
    override val zkMineralsDesc = "Defineden beşte bir, madenlerden %2,5"
    override val zkCombinedNote = "Para, altın, gümüş ve ticaret malları tek bir nisabda birleştirilir; bu yüzden tek sayfada birlikte hesaplanır."
    override val camels = "Develer"
    override val cattle = "Sığırlar"
    override val sheepGoats = "Koyun ve keçiler"
    override val unitHead = "baş"
    override val livestockDue = "Hayvanlara düşen zekât"
    override val nothingDue = "Zekât düşmez"
    override fun livestockNisab(n: Int) = "Nisab: $n"
    override val grazingCondition = "Yılın çoğunda serbest merada otlar"
    override val yearCondition = "Tam bir kameri yıl mülkiyette kalmış"
    override val conditionsNotMet = "İki şart da gerçekleşmeden zekât düşmez; satış için tutulan hayvanlar ticaret mallarıyla birlikte hesaplanır."
    override fun livestockKind(kind: String) = when (kind) { "shah" -> "koyun veya keçi"; "bintMakhad" -> "bint makhad (1 yaşında dişi deve)"; "bintLabun" -> "bint labun (2 yaşında dişi deve)"; "hiqqah" -> "hiqqah (3 yaşında dişi deve)"; "jadhaah" -> "jadha'ah (4 yaşında dişi deve)"; "tabi" -> "tabi' (1 yaşında buzağı)"; "musinnah" -> "musinnah (2 yaşında inek)"; else -> kind }
    override val cropsWeight = "Hasat ağırlığı"
    override val irrigation = "Sulama"
    override val irrRain = "Masrafsız (yağmur, kaynak suyu)"
    override val irrIrrigated = "Masraflı (pompa, satın alınan su)"
    override val irrMixed = "Yarı yarıya"
    override val cropsDue = "Hasattan düşen zekât"
    override fun cropsNisab(kg: String) = "Nisab: yaklaşık $kg kg"
    override val zkRate = "Oran"
    override val rikazValue = "Definenin (rikâz) değeri"
    override val mineralValue = "Çıkarılan madenlerin değeri"
    override val mineralsDue = "Maden ve defineden düşen zekât"
    override val obSkip = "Atla"
    override val obNext = "İleri"
    override val obStart = "Başlayın"
    override val obLocationTitle = "Neredesiniz?"
    override val obLocationBody = "Namaz vakitlerini ve kıbleyi doğru hesaplamak için konumunuz gerekir. Konumunuz cihazınızda kalır, hiçbir sunucuya gönderilmez."
    override val obHelloTitle = "Esselâmü aleyküm"
    override val obHelloBody = "Mizan’a hoş geldiniz. Birkaç kısa adımda birlikte kuralım; önce dilinizi seçin."
    override val obTodayTimes = "Bugünün namaz vakitleri"
    override val obAdhanTitle = "Ezanı duyun"
    override val obAdhanBody = "Her vakit girdiğinde, sevdiğiniz sesle bir uyarı."
    override val obMoreVoices = "Diğer sesler Ayarlar’da, Ezan ve uyarılar bölümünde."
    override val obStyleTitle = "Tarzınız"
    override val obStyleBody = "Mizan’ın görünümünü seçin. Dokundukça ekran değişir."
    override val obTryTitle = "Deneyin"
    override val obTryBody = "Tespih tanesine üç kez dokunun, her dokunuşta “Sübhanallah” deyin."
    override val obTryDone = "Harika! Tespihin tamamı Araçlar’da sizi bekliyor."
    override val obBead = "Tespih tanesi"
    override val obDoneTitle = "Her şey hazır"
    override val obDoneBody = "Her şey kaydedildi. Dilediğiniz zaman Ayarlar’dan değiştirebilir veya uygulama rehberini açabilirsiniz."
    override val obCity = "Şehir"
    override val obNotSet = "Henüz seçilmedi"
    override val obOn = "Açık"
    override val obOff = "Kapalı"
    override fun obStep(n: Int, total: Int) = "Adım $n / $total"
    override val locationNeeded = "Şehrinizin doğru namaz vakitlerini görmek için konumunuzu belirleyin"
    override val appGuide = "Uygulama rehberi"
    override val appGuideSub = "Mizan'ın neler yapabildiğine kısa bir bakış"
    override fun guideProgress(done: Int, total: Int) = "$total özellikten $done tanesi denendi"
    override val guideTry = "Dene"
    override val guideTried = "Denendi"
    override val guideNew = "Yeni"
    override val guideWhatsNew = "Mizan'da yenilikler"
    override val guideSecWorship = "İbadet"
    override val guideSecQuran = "Kur'an"
    override val guideSecTools = "Zikirler ve araçlar"
    override val guideSecMore = "Daha fazla"
    override val guideGotIt = "Anladım"
    override val guideEndDesc = "Bir namazın vakti çıkmadan birkaç dakika önce nazik bir hatırlatma"
    override val guideMushafTitle = "Medine Mushafı"
    override val guideMushafDesc = "Basılı Mushaf sayfaları; sayfa renkleri ve 3B görünümle"
    override val guidePageDesc = "Sayfalar sekmesinden bir sayfa seçin ve Mushaf'ın o sayfaya çevrilişini izleyin"
    override val guideTafsirDesc = "Birçok dilde tefsir ve meal; bir kez indirilir, internetsiz çalışır"
    override val guideKhatmaTitle = "Hatim ve günlük vird"
    override val guideKhatmaDesc = "Hatim planı Kur'an'ı günlük bölümlere ayırır ve düzeninizi takip eder"
    override val guideMemorizeTitle = "Hıfz modu"
    override val guideMemorizeDesc = "Ayetler gizlenir, ezberden okursunuz; kontrol etmek için ayete dokunun"
    override val guideNotesDesc = "Bir ayette düşündüklerinizi seçtiğiniz renkle yazın, dilediğinizde geri dönün"
    override val guideHadithTitle = "Günün hadisi"
    override val guideHadithDesc = "Her gün açıklaması ve faydalarıyla sahih bir hadis"
    override val guideCalcTitle = "Zekât, miras ve hesaplayıcılar"
    override val guideCalcDesc = "Her türlü zekât, miras, fidye ve kefaret; her hüküm deliliyle"
    override val guideWidgetsTitle = "Ana ekran widget'ları"
    override val guideWidgetsDesc = "Sıradaki namaz, bugünün vakitleri, vaktin zikirleri ve günün ayeti ekranınızda"
    override val guideWidgetsIosTitle = "Widget'lar, kilit ekranı ve Watch"
    override val guideWidgetsIosDesc = "Ana ekran ve kilit ekranı için widget'lar, Canlı Etkinlikler'de namaz geri sayımı ve Apple Watch'ta Mizan"
    override val guideSpotlightTitle = "iPhone aramasından arayın"
    override val guideSpotlightDesc = "iPhone aramasına bir sure veya ayet yazın, doğrudan Mizan'da açılsın"
    override val guideShortcutsTitle = "Uygulama simgesi kısayolları"
    override val guideShortcutsDesc = "Kıble, tesbih veya kaldığınız okumaya gitmek için Mizan simgesine basılı tutun"
    override val guideBackupDesc = "Ayarlarınızın, hatminizin ve kaydettiğiniz ayetlerin bir kopyasını alın. Mizan ayrıca Google hesabınıza otomatik olarak yedeklenir"
    override val guideBackupIosDesc = "Ayarlarınızın, hatminizin ve kaydettiğiniz ayetlerin bir kopyasını alın ve iCloud ile cihazlarınız arasında eşitleyin"
    override val guideShareTitle = "Bir ayeti hikâye olarak paylaşın"
    override val guideShareDesc = "Herhangi bir ayet için hikâye boyutunda şık bir görsel, kendi dilinizde anlamıyla"
    override val guideWidgetSteps = listOf("Ana ekranda boş bir yere basılı tutun", "Widget'lar'a dokunun", "Mizan'ı bulun ve bir widget'ı yerine sürükleyin")
    override val guideWidgetIosSteps = listOf("Simgeler oynayana kadar ana ekrana dokunup basılı tutun", "Düzenle › Widget Ekle'ye dokunun ve Mizan'ı arayın", "Kilit ekranı için: ona basılı tutun, Özelleştir'e dokunun ve bir Mizan widget'ı ekleyin")
    override val guideSpotlightSteps = listOf("Ana ekranın ortasından aşağı kaydırın", "Bir sure veya ayet yazın, örneğin Kehf", "Doğrudan Mizan'da açmak için sonuca dokunun")
    override val guideShortcutSteps = listOf("Mizan simgesine basılı tutun", "Bir kısayol seçin: okumaya devam, kıble veya tesbih", "Ya da kısayolu ana ekrana sürükleyin, tek dokunuşla ulaşın")
    override val guideShareSteps = listOf("Herhangi bir sureyi açıp bir ayete dokunun", "Paylaş'a dokunun ve Görsel'i seçin", "Rengi ve anlamı seçip hikâyenizde paylaşın")
    override val quranSources = "Kur'an metni (resm-i Osmânî) Tanzil Projesi'nden (tanzil.net); Müyesser Tefsiri (Kral Fahd Kompleksi), Celâleyn Tefsiri ve mealler ise tanzil.net/trans adresinden alınmıştır. Mushaf yazı tipi: Amiri Quran, SIL Open Font License. Tilavetler: EveryAyah.com."

    // ---------- Settings ----------
    override val settingsTitle = "Ayarlar"
    override val appearance = "Görünüm"
    override val themeAuto = "Otomatik"
    override val themeLight = "Açık"
    override val themeDark = "Koyu"
    override val appColor = "Uygulama rengi"
    override val accentNames = listOf("Zümrüt", "Turkuaz", "Mavi", "Mor", "Pembe", "Bordo", "Turuncu", "Bal", "Kahverengi", "Grafit")
    override val language = "Dil"
    override val deviceLanguage = "Cihaz dili"
    override val use24h = "24 saat biçimi"
    override val use24hDesc = "Saatleri 24 saat biçiminde göster"
    override val exactAlarm = "Tam zamanlı bildirimler"
    override val exactAlarmDesc = "Ezan bildiriminin zamanında gelmesi için tam alarmlara izin verin"
    override val about = "Hakkında"
    override val aboutName = "Mizan — Müslümanın araçları"
    override val adhkarNow = "Şimdi"
    override val dhikrEvidence = "Delil"
    override val dhikrSource = "Kaynak"
    override val dhikrGrade = "Hadisin derecesi"
    override val dhikrNarrator = "Râvi"
    override val dhikrVirtue = "Fazileti"
    override val dhikrQuranRef = "Kur’an-ı Kerim’den"
    override val dhikrDone = "Bu zikirleri tamamladınız. Allah kabul etsin"
    override val dhikrTapHint = "Saymak için zikre, kaynağını ve derecesini görmek için “Delil”e dokunun"
    override fun dhikrTimes(n: Int) = Template.format("{n, plural, other {# kez}}", mapOf("n" to n), "tr")
    override fun dhikrItems(n: Int) = Template.format("{n, plural, other {# zikir}}", mapOf("n" to n), "tr")
    // ---------- ركن الأطفال ----------
    override val kidsSurahs = "Kısa sureler"
    override val kidsSurahsSub = "Oku, dinle ve kariden sonra tekrarla"
    override val kidsNames = "Allah’ın güzel isimleri"
    override val kidsNamesSub = "Her ismi, geçtiği bir ayetle tanımak için kaydır"
    override val kidsDuas = "Günlük dualar"
    override val kidsDuasSub = "Yemek, uyku, dışarı çıkma ve daha fazlası için kısa dualar"
    override val kidsStars = "Yıldız tablosu"
    override val kidsStarsSub = "Çocuk sureyi ezberleyince anne ya da baba ona dokunur"
    override fun kidsStarCount(n: Int) = Template.format("{n, plural, other {# yıldız}}", mapOf("n" to n), "tr")
    override val kidsMarkMemorized = "Ezberledi mi? Yıldız ver"
    override val kidsMemorized = "Ezberlendi"
    override val kidsRepeatAfterMe = "Benimle tekrarla"
    override val kidsListen = "Dinle…"
    override val kidsYourTurn = "Sıra sende! Ayeti söyle"
    override val kidsWellDone = "Aferin! Maşallah"
    override val kidsTapAyah = "Başlamak için bir ayete dokun"
    override val kidsPrevName = "Önceki isim"
    override val kidsNextName = "Sonraki isim"
    override val moreLanguages = "Başka diller indir"
    override val langPackHint = "Diller, Kur’an mealleriyle birlikte Mizan web sitesinden indirilir ve sonra internetsiz çalışır."
    override val update = "Güncelle"
    override fun version(v: String) = "Sürüm $v"
    override val aboutText = "Bir Müslümanın her gün ihtiyaç duyduğu araçları sunan ücretsiz bir uygulama: zekât, miras, namaz vakitleri, kıble, Hicri tarih ve tespih. " +
        "Hükümler fakihlerin çoğunluğunun görüşüne dayanır; namaz vakitleri astronomik formüllerle hesaplanır, tarihler Ümmü'l-Kurâ takvimini esas alır."
    override val privacy = "Gizlilik"
    override val privacyText = "Uygulama hiçbir kişisel veri toplamaz ve internete yalnızca siz istediğinizde başvurur: tilavetleri dinletmek ve seçtiğiniz tefsirleri, dil paketlerini ve ezan kayıtlarını indirmek için. Konumunuz yalnızca cihazınızda namaz vakitlerini ve kıbleyi hesaplamak için kullanılır; ayarlarınız ve rakamlarınız cihazınızda kalır."
    override val disclaimer = "Sonuçlar yol göstericidir. Kendi dinî sorularınız için yetkin âlimlere ve resmî kurumlara başvurun."
    override val backupTitle = "Yedekleme ve Eşitleme"
    override val backupSave = "Yedek kaydet"
    override val backupSaveSub = "Ayarlarınız, kaydettiğiniz ayetler, hatminiz ve tespihinizle bir dosya"
    override val backupRestore = "Yedekten geri yükle"
    override val backupRestoreSub = "Mizan’ın bu cihazda veya başka bir cihazda kaydettiği bir dosyadan"
    override val backupConfirmTitle = "Bu yedek geri yüklensin mi?"
    override fun backupConfirmBody(date: String) = "$date tarihli yedek, bu cihazdaki mevcut verilerin yerini alacak."
    override val backupRestoreAction = "Geri yükle"
    override val backupSaved = "Yedek kaydedildi"
    override val backupSaveFailed = "Yedek kaydedilemedi"
    override val backupRestored = "Verileriniz geri yüklendi"
    override val backupRestoreFailed = "Yedek geri yüklenemedi. Lütfen tekrar deneyin."
    override val backupReadFailed = "Dosya açılamadı"
    override val backupInvalid = "Bu dosya bir Mizan yedeği değil"
    override val backupTooNew = "Bu yedek Mizan’ın daha yeni bir sürümünden. Uygulamayı güncelleyip tekrar deneyin."
    override val backupAutoNote = "Android de Mizan ayarlarını Google hesabınıza otomatik olarak yedekler ve uygulamayı aynı hesapla yeni bir telefona yüklediğinizde geri yükler."
    override val backupPrivacyNote = "Yedek size ait bir dosyadır: parola içermez ve hiçbir sunucumuza gönderilmez."
    override val icloudSync = "iCloud ile eşitle"
    override val icloudSyncSub = "Aynı Apple Hesabı ile oturum açmış cihazlarınızda aynı veriler"
    override fun icloudLastSync(time: String) = "Son eşitleme: $time"
    override val icloudUnavailable = "iCloud’a ulaşılamadı"
    override val icloudOfferTitle = "iCloud’da başka bir cihazdan veriler var"
    override fun icloudOfferBody(date: String) = "$date tarihinde kaydedildi. Bu cihazın verileri yerine geri yüklensin mi, yoksa bu cihazın verileri korunup iCloud’a mı kaydedilsin?"
    override val icloudKeepLocal = "Bu cihazın verilerini koru"
    // ---------- المتجر والمشاركة والأذونات ----------
    override val rateApp = "Mizan'ı değerlendir"
    override val rateAppSub = "Değerlendirmeniz başkalarının uygulamayı bulmasına yardımcı olur"
    override val shareApp = "Mizan'ı paylaş"
    override val shareAppSub = "Uygulamayı ailenize ve arkadaşlarınıza gönderin"
    override fun shareAppText(link: String) = "Mizan: namaz vakitleri, kıble, Kur'an, zekât ve miras tek bir ücretsiz ve reklamsız uygulamada\n$link"
    override val licenses = "Kaynaklar ve lisanslar"
    override val licensesSub = "Kur'an metni, tefsirler, tilavetler, ezan kayıtları ve yazı tipi"
    override val openSettings = "Ayarları aç"
    override val locationOffTitle = "Konum erişimi kapalı"
    override val locationOffBody = "Mizan'ın konumunuzu kullanmasına izin verilmedi. Ayarlar'dan izin verebilir veya şehrinizi listeden seçebilirsiniz."
    override val notifyOffTitle = "Bildirimler kapalı"
    override val notifyOffBody = "Mizan'ın bildirim göndermesine izin verilmedi, bu yüzden ezan uyarıları size ulaşamaz. Ayarlar'dan izin verebilirsiniz."
    override val clear = "Temizle"
    override val close = "Kapat"
    // ---------- iPhone: Lock Screen and Dynamic Island ----------
    override val liveCountdown = "Kilit ekranında canlı geri sayım"
    override val liveCountdownDesc = "Bir namaza 3 saatten az kala Mizan'dan çıktığınızda geri sayımı kilit ekranında ve Dynamic Island'da görünür."
    override val liveActivitiesOff = "Mizan için Canlı Etkinlikler kapalı. Ayarlar › Mizan'dan açabilirsiniz."
}
