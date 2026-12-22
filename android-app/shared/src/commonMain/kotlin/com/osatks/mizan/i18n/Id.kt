package com.osatks.mizan.i18n

import com.osatks.mizan.i18n.pack.Template
import com.osatks.mizan.core.InhNote
import com.osatks.mizan.core.ShareType

/** Bahasa Indonesia tidak mengubah kata benda setelah bilangan: "1 hari", "5 hari" */
private fun idN(n: Long, unit: String) = "$n $unit"

object Id : Strings {
    // ---------- General ----------
    override val appName = "Mizan"
    override val appTagline = "Alat bantu Muslim"
    override val tabHome = "Beranda"
    override val tabPrayer = "Salat"
    override val tabQibla = "Kiblat"
    override val tabTasbih = "Tasbih"
    override val tabSettings = "Setelan"
    override val back = "Kembali"
    override val share = "Bagikan"
    override val shareSignature = "— Aplikasi Mizan"
    override val today = "Hari ini"
    override val tomorrow = "Besok"
    override fun inDays(n: Long) = idN(n, "hari") + " lagi"
    override fun daysCount(n: Long) = idN(n, "hari")
    override val decrease = "Kurangi"
    override val increase = "Tambah"
    override val noLimit = "Tanpa batas"
    override val noResults = "Tidak ada hasil"
    override val unitGram = "g"
    override val unitKg = "kg"
    override val unitKm = "km"
    override val am = "AM"
    override val pm = "PM"

    // ---------- Calendar ----------
    override val hijriMonths = listOf(
        "Muharam", "Safar", "Rabiulawal", "Rabiulakhir", "Jumadilawal", "Jumadilakhir",
        "Rajab", "Syakban", "Ramadan", "Syawal", "Zulkaidah", "Zulhijah"
    )
    override val gregMonths = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )
    override val weekdays = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    override val weekdaysShort = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
    override fun hijriDate(d: Int, m: Int, y: Int) = "$d ${hijriMonths[m - 1]} $y H"
    override fun gregDate(d: Int, m: Int, y: Int) = "$d ${gregMonths[m - 1]} $y"
    override fun hijriMonthTitle(m: Int, y: Int) = "${hijriMonths[m - 1]} $y H"
    override val hijriYearSuffix = "H"
    override val gregYearSuffix = "M"
    override val dayLabel = "Tanggal"
    override val monthLabel = "Bulan"
    override val yearLabel = "Tahun"

    // ---------- Home ----------
    override val tools = mapOf(
        "zakat" to Named("Kalkulator Zakat", "Uang, emas, dan saham beserta nisabnya"),
        "inheritance" to Named("Kalkulator Waris", "Pembagian harta warisan sesuai ilmu faraid"),
        "prayer" to Named("Jadwal Salat", "Pengingat azan dan hitung mundur langsung"),
        "qibla" to Named("Arah Kiblat", "Kompas dengan sensor ponsel Anda"),
        "hijri" to Named("Tanggal Hijriah", "Konversi tanggal, kalender Ummul Qura"),
        "events" to Named("Hari Besar Islam", "Ramadan, dua hari raya, dan Arafah"),
        "tasbih" to Named("Tasbih", "Penghitung zikir dengan bacaan siap pakai"),
        "adhkar" to Named("Zikir & Doa", "Hisnul Muslim dan zikir harian, beserta dalilnya"),
        "fitr" to Named("Zakat Fitrah", "Dengan sha' atau dengan uang"),
        "age" to Named("Kalkulator Usia", "Dalam tahun Hijriah dan Masehi"),
        "fidya" to Named("Fidyah & Kafarat", "Utang puasa dan pelanggaran sumpah"),
        "mosques" to Named("Masjid Terdekat", "Masjid terdekat beserta petunjuk arah"),
        "fasting" to Named("Pencatat Puasa", "Ramadan, qadha, dan puasa sunah"),
        "prayerlog" to Named("Catatan Salat", "Salat lima waktu dan qadha"),
        "kids" to Named("Pojok Anak", "Surah pendek, Asmaul Husna, doa, dan papan bintang"),
    )
    override val toolKeywords = mapOf(
        "zakat" to "zakat zakah sedekah harta mal maal emas perak nisab uang tabungan saham",
        "inheritance" to "waris warisan ahli faraid faraidh mawaris pusaka tirkah wasiat",
        "prayer" to "salat shalat sholat solat azan adzan subuh zuhur dzuhur dhuhur asar ashar magrib maghrib isya jadwal waktu",
        "qibla" to "kiblat qiblat kakbah ka'bah kabah mekkah makkah kompas arah",
        "hijri" to "kalender tanggal hijriah hijriyah hijri masehi konversi islam ummul qura",
        "events" to "ramadan ramadhan idulfitri idul fitri lebaran iduladha idul adha arafah asyura hari raya libur",
        "tasbih" to "zikir dzikir tasbih penghitung hitungan biji wirid",
        "adhkar" to "zikir dzikir doa hisnul muslim pagi petang tidur ramadhan adzkar",
        "fitr" to "fitrah fitri sha' sa beras idulfitri lebaran",
        "age" to "umur usia ulang tahun lahir kelahiran",
        "fidya" to "fidyah fidya kafarat kaffarah kafarah sumpah puasa memberi makan",
        "mosques" to "masjid musala mushola musholla surau dekat terdekat peta arah rute",
        "fasting" to "puasa shaum ramadan qadha qada ganti sunah sunnah sahur buka iftar arafah asyura tasua syawal ayyamul bidh senin kamis",
        "prayerlog" to "catatan salat shalat sholat pelacak jurnal qadha qada ganti terlewat berjamaah halangan haid beruntun",
        "kids" to "anak anak-anak hafalan menghafal juz amma surah pendek asmaul husna nama allah doa bintang belajar",
    )
    override val toolsTitle = "Fitur"
    override fun nextPrayerIn(city: String) = "Salat berikutnya · $city"
    override val searchHint = "Cari fitur, kota, zikir…"

    // ---------- Search ----------
    override val searchTitle = "Cari"
    override val searchToolsGroup = "Fitur"
    override val searchCitiesGroup = "Kota"
    override val searchPrayersGroup = "Jadwal salat hari ini"
    override val searchEventsGroup = "Hari besar"
    override val searchDhikrGroup = "Zikir"
    override val searchSettingsGroup = "Setelan"
    override val searchEmpty = "Cari fitur, kota, zikir, hari besar, dan setelan"
    override val setAsMyCity = "Gunakan untuk jadwal salat"
    override fun searchNoResults(q: String) = "Tidak ada hasil untuk “${q}”"

    // ---------- Prayer ----------
    override val prayers = mapOf(
        "fajr" to "Subuh", "sunrise" to "Terbit", "dhuhr" to "Zuhur",
        "asr" to "Asar", "maghrib" to "Magrib", "isha" to "Isya"
    )
    override val prayerTitle = "Jadwal Salat"
    override fun nextPrayerLabel(name: String) = "Salat berikutnya: $name"
    override fun atTime(time: String) = "pukul $time"
    override val prevDay = "Hari sebelumnya"
    override val nextDay = "Hari berikutnya"
    override val monthTable = "Jadwal bulanan"
    override val hideMonthTable = "Sembunyikan jadwal"
    override fun monthTableTitle(m: Int, y: Int) = "Jadwal ${gregMonths[m - 1]} $y"
    override val colDay = "Tgl"
    override val locationAndMethod = "Lokasi & metode hitung"
    override val useMyLocation = "Gunakan lokasi saya saat ini"
    override val locating = "Mencari lokasi Anda…"
    override val orPickCity = "Atau pilih kota"
    override val pickCity = "Pilih kota"
    override val searchCity = "Cari kota"
    override val myLocation = "Lokasi saya"
    override val calcMethod = "Metode perhitungan"
    override val methods = mapOf(
        "makkah" to "Ummul Qura (Arab Saudi)",
        "mwl" to "Liga Muslim Dunia",
        "egypt" to "Otoritas Survei Umum Mesir",
        "dubai" to "UEA (Dubai)",
        "kuwait" to "Kuwait",
        "qatar" to "Qatar",
        "jordan" to "Yordania",
        "palestine" to "Palestina (Dar al-Ifta)",
        "lebanon" to "Lebanon (Dar al-Fatwa)",
        "syria" to "Suriah",
        "libya" to "Libya",
        "bahrain" to "Bahrain",
        "brunei" to "Brunei",
        "azerbaijan" to "Dewan Muslim Kaukasus (Azerbaijan)",
        "uzbekistan" to "Dewan Muslim Uzbekistan",
        "kazakhstan" to "Dewan Muslim Kazakhstan",
        "tatarstan" to "Dewan Muslim Tatarstan",
        "uk" to "Jadwal Terpadu London (Inggris)",
        "paris" to "Masjid Agung Paris",
        "europe" to "Metode Terpadu Eropa (Istanbul 2021)",
        "bosnia" to "Komunitas Islam Bosnia dan Herzegovina",
        "morocco" to "Maroko",
        "algeria" to "Aljazair",
        "tunisia" to "Tunisia",
        "karachi" to "Universitas Ilmu-Ilmu Islam, Karachi",
        "turkey" to "Diyanet (Turki)",
        "tehran" to "Institut Geofisika, Universitas Teheran",
        "indonesia" to "Kementerian Agama RI",
        "malaysia" to "JAKIM (Malaysia)",
        "singapore" to "MUIS (Singapura)",
        "russia" to "Dewan Spiritual Muslim Rusia",
        "isna" to "Amerika Utara (ISNA)",
        "france" to "Persatuan Organisasi Islam Prancis",
    )
    override val asrMethod = "Perhitungan Asar"
    override val asrStandard = "Jumhur (Syafi'i, Maliki, Hambali)"
    override val asrHanafi = "Hanafi"
    override val latLng = "Lintang / bujur"
    override val adhanAlert = "Pengingat azan"
    override val adhanAlertDesc = "Notifikasi saat setiap waktu salat tiba"
    override val timesMayDiffer = "Waktu bisa berbeda satu atau dua menit dari jadwal resmi di negara Anda."
    override fun endsAt(t: String) = "Berakhir $t"
    override fun iqamaAt(t: String) = "Ikamah $t"
    override val iqamaTitle = "Waktu ikamah"
    override val iqamaDesc = "Menit antara azan dan ikamah di masjid Anda; 0 menyembunyikannya."
    override val prayerEndsNote = "Waktu Subuh berakhir saat matahari terbit, Zuhur saat masuk Asar, Asar saat matahari terbenam (menundanya hingga matahari menguning makruh), Magrib saat mega merah hilang, dan waktu ikhtiar Isya berakhir pada tengah malam, sedangkan waktu daruratnya hingga Subuh."
    override val locationFound = "Lokasi ditemukan ✓"
    override val locationFailed = "Gagal mendapatkan lokasi Anda. Pastikan layanan lokasi aktif."
    override val locationDenied = "Izin lokasi tidak diberikan. Pilih kota Anda dari daftar."
    override val cities = mapOf(
        "makkah" to "Mekkah", "madinah" to "Madinah", "riyadh" to "Riyadh", "jeddah" to "Jeddah",
        "dammam" to "Dammam", "abha" to "Abha", "dubai" to "Dubai", "abudhabi" to "Abu Dhabi", "sharjah" to "Sharjah",
        "kuwait" to "Kota Kuwait", "doha" to "Doha", "manama" to "Manama", "muscat" to "Muskat",
        "cairo" to "Kairo", "alexandria" to "Iskandariyah", "aswan" to "Aswan", "amman" to "Amman",
        "jerusalem" to "Yerusalem (Al-Quds)", "gaza" to "Gaza", "beirut" to "Beirut", "damascus" to "Damaskus", "aleppo" to "Aleppo",
        "baghdad" to "Bagdad", "basra" to "Basra", "erbil" to "Erbil", "sanaa" to "Sana'a", "aden" to "Aden",
        "khartoum" to "Khartoum", "tripoli" to "Tripoli", "benghazi" to "Benghazi", "tunis" to "Tunis",
        "algiers" to "Aljir", "oran" to "Oran", "rabat" to "Rabat", "casablanca" to "Casablanca",
        "marrakesh" to "Marrakesh", "nouakchott" to "Nouakchott", "mogadishu" to "Mogadishu", "djibouti" to "Djibouti",
        "istanbul" to "Istanbul", "ankara" to "Ankara", "karachi" to "Karachi", "lahore" to "Lahore",
        "islamabad" to "Islamabad", "delhi" to "Delhi", "mumbai" to "Mumbai", "hyderabad" to "Hyderabad",
        "dhaka" to "Dhaka", "chittagong" to "Chittagong", "kabul" to "Kabul", "tehran" to "Teheran", "mashhad" to "Masyhad",
        "tashkent" to "Tashkent", "baku" to "Baku", "almaty" to "Almaty", "moscow" to "Moskwa", "kazan" to "Kazan",
        "grozny" to "Grozny", "kualalumpur" to "Kuala Lumpur", "penang" to "Penang", "singapore" to "Singapura",
        "brunei" to "Bandar Seri Begawan", "jakarta" to "Jakarta", "surabaya" to "Surabaya", "bandung" to "Bandung",
        "medan" to "Medan", "makassar" to "Makassar", "lagos" to "Lagos", "kano" to "Kano", "dakar" to "Dakar",
        "sarajevo" to "Sarajevo", "london" to "London", "birmingham" to "Birmingham", "paris" to "Paris",
        "marseille" to "Marseille", "lyon" to "Lyon", "brussels" to "Brussel", "amsterdam" to "Amsterdam",
        "berlin" to "Berlin", "hamburg" to "Hamburg", "cologne" to "Köln", "munich" to "München",
        "vienna" to "Wina", "stockholm" to "Stockholm", "newyork" to "New York", "chicago" to "Chicago",
        "losangeles" to "Los Angeles", "toronto" to "Toronto", "montreal" to "Montreal", "sydney" to "Sydney",
    )
    override val palestine = "Palestina"

    // ---------- Notifications ----------
    override val channelName = "Jadwal salat"
    override val channelDesc = "Pengingat saat setiap waktu salat tiba"
    override fun prayerNowTitle(prayer: String) = "Waktunya salat $prayer"
    override fun prayerNowText(city: String) = "$city — marilah salat"
    // ---------- Adhan & alerts ----------
    override val adhanSettings = "Azan & pengingat"
    override val adhanSettingsSub = "Muazin, pengingat tiap salat, dan getaran"
    override val alertPerPrayer = "Pengingat tiap salat"
    override val alertModeAdhan = "Azan"
    override val alertModeVibrate = "Getar saja"
    override val alertModeSilent = "Notifikasi senyap"
    override val alertModeOff = "Tanpa pengingat"
    override val alertModesHint = "“Azan” memutar azan lengkap, “Getar saja” bergetar tanpa suara, “Notifikasi senyap” menampilkan notifikasi tanpa suara, dan “Tanpa pengingat” tidak mengirim apa pun untuk salat itu."
    override val endAlertTitle = "Sebelum waktu habis"
    override val endAlertHint = "Pengingat lembut dengan suara notifikasi biasa sesaat sebelum waktu salat habis. Waktu berakhirnya sama dengan yang tampil di halaman jadwal salat: Subuh saat matahari terbit, Zuhur saat masuk Asar, Asar saat matahari terbenam, Magrib saat mega hilang, dan Isya pada tengah malam."
    override val endAlertBefore = "Menit sebelum berakhir"
    override fun endAlertNotice(prayer: String, n: Int) = "Waktu $prayer tinggal $n menit lagi"
    override fun endAlertBody(t: String) = "Waktunya berakhir pukul $t — masih ada waktu untuk salat."
    override val muezzinTitle = "Muazin"
    override val fajrAdhanTitle = "Azan Subuh"
    override val fajrAdhanHint = "Azan Subuh ditambah “Ash-shalatu khairun minan naum” (salat lebih baik daripada tidur)."
    override val fajrSameAsOthers = "Sama dengan salat lainnya"
    override val muezzinNames = mapOf(
        "asim" to "Asim Javed",
        "klcc" to "Masjid KLCC, Kuala Lumpur",
        "mirza" to "Moazzambeg Mirza, Ahmedabad",
        "adam" to "Adam-synagda (Wikimedia Commons)",
        "kalkan_fajr" to "Subuh — Kalkan, Turki",
        "madinah" to "Masjid Nabawi, Madinah",
        "andrewler" to "Andrewler (Wikimedia Commons)",
        "aaqib" to "Aaqib Azeez",
        "fouad" to "Fouad Adan",
        "fouad_fajr" to "Subuh — Fouad Adan",
        "kas_fajr" to "Subuh — Kaş, Turki",
        "malmo_fajr" to "Subuh — Besim Azemi, Malmö",
        "shalqar" to "Masjid Shalqar, Kazakhstan",
    )
    override val playAdhan = "Putar azan"
    override val stopAdhan = "Hentikan"
    override val vibrationTitle = "Pola getaran"
    override val vibeNames = mapOf("short" to "Pendek", "double" to "Ketuk dua kali", "triple" to "Ketuk tiga kali", "long" to "Panjang", "heartbeat" to "Detak jantung", "pulse" to "3 denyut", "wave" to "Gelombang", "rise" to "Makin kuat", "gentle" to "Lembut", "strong" to "Kuat", "knock" to "Ketukan pintu", "rapid" to "Cepat")
    override val tryVibration = "Coba getaran"
    override val adhanStopHint = "Ketuk “Hentikan” di notifikasi atau tekan tombol volume untuk menghentikan azan. Jika ponsel dalam mode senyap atau getar, pengingat mengikuti mode itu."
    override val adhanIosNote = "iPhone membatasi suara notifikasi hingga 30 detik, jadi notifikasi memutar awal azan; azan lengkap diputar jika Mizan terbuka saat waktu salat. Notifikasi bergetar dengan pola iPhone sendiri (Pengaturan › Suara & Haptik); pola di sini terasa saat Mizan terbuka."
    override val recordingSources = "Sumber rekaman"

    // ---------- Qibla ----------
    override val qiblaTitle = "Arah Kiblat"
    override val noCompass = "Perangkat Anda tidak memiliki kompas. Arahkan secara manual sesuai sudut di bawah."
    override val facingQibla = "✓ Anda sudah menghadap kiblat"
    override fun turnRight(deg: Int) = "Putar ponsel ke kanan ${deg}°"
    override fun turnLeft(deg: Int) = "Putar ponsel ke kiri ${deg}°"
    override val qiblaAngle = "Sudut kiblat dari utara sejati"
    override fun towards(dir: String) = "Ke arah $dir"
    override val directions = listOf("utara", "timur laut", "timur", "tenggara", "selatan", "barat daya", "barat", "barat laut")
    override val location = "Lokasi"
    override val distanceToKaaba = "Jarak ke Kakbah"
    override val phoneHeading = "Arah ponsel"
    override val compassLowAccuracy = "Akurasi kompas rendah: gerakkan ponsel membentuk angka 8 untuk kalibrasi, jauh dari logam dan perangkat elektronik."
    override val qiblaTip = "Untuk mengubah lokasi, gunakan halaman Jadwal Salat. Pegang ponsel mendatar dan jauh dari logam agar hasilnya akurat."

    // ---------- Nearby mosques ----------
    override val mosquesTitle = "Masjid Terdekat"
    override val mosquesSubtitle = "Masjid yang paling dekat dengan Anda"
    override val mosque = "Masjid"
    override val unitM = "m"
    override val mosquesLoading = "Mencari masjid di dekat Anda…"
    override val mosquesEmpty = "Tidak ada masjid yang ditemukan di sekitar"
    override val mosquesEmptyHint = "Masjid di daerah Anda mungkin belum ada di peta. Coba cari di aplikasi peta."
    override val mosquesError = "Gagal memuat masjid"
    override val mosquesErrorHint = "Periksa koneksi internet Anda, lalu coba lagi."
    override val mosquesLocationFailed = "Lokasi Anda tidak dapat ditentukan. Pastikan layanan lokasi aktif, lalu coba lagi."
    override val mosquesNeedLocation = "Izinkan Mizan menggunakan lokasi Anda untuk melihat masjid terdekat, atau pilih kota Anda di halaman Jadwal Salat."
    override fun mosquesNearSaved(place: String) = "Menampilkan masjid di dekat ${place}, lokasi yang tersimpan di aplikasi."
    override val openInMaps = "Cari di Peta"
    override val mosqueDirections = "Petunjuk arah ke masjid"
    override val appleMaps = "Apple Maps"
    override val googleMaps = "Google Maps"
    override val osmAttribution = "© kontributor OpenStreetMap"
    override val mosquesPrivacyOsm = "Untuk mencari, perkiraan lokasi Anda (hingga sekitar 100 m) dikirim ke layanan OpenStreetMap tanpa apa pun yang mengidentifikasi Anda atau perangkat Anda. Mizan tidak menyimpannya."
    override val mosquesPrivacyApple = "Untuk mencari, lokasi Anda dikirim ke Apple Maps, seperti di aplikasi Peta. Mizan tidak menyimpannya."
    override val mosquesMap = "Peta masjid terdekat"

    // ---------- Tasbih ----------
    override val tasbihTitle = "Tasbih Digital"
    override val tasbihSubtitle = "Ketuk lingkaran untuk menghitung"
    override val modeFree = "Zikir bebas"
    override val modeAfterPrayer = "Setelah salat"
    override fun ofGoal(n: Int) = "dari $n"
    override val nextDhikr = "Lanjut ke zikir berikutnya"
    override val completedHundred = "Semoga Allah menerima amal Anda ✓ Genap seratus"
    override fun completedN(n: Int) = "Selesai $n ✓"
    override val reset = "Reset"
    override val undo = "Urungkan"
    override val chooseDhikr = "Pilih zikir"
    override val targetCount = "Jumlah target"
    override val yourStats = "Statistik Anda"
    override val roundsDone = "putaran selesai"
    override val todayCount = "hari ini"
    override val totalCount = "total"
    override val dhikrLabels = listOf(
        "Subhanallah", "Alhamdulillah", "Allahu Akbar", "La ilaha illallah", "Astaghfirullah",
        "Subhanallahi wa bihamdihi", "Subhanallahil 'azhim", "La haula wa la quwwata illa billah", "Selawat Nabi ﷺ",
    )
    override val dhikrMeanings = listOf(
        "Mahasuci Allah",
        "Segala puji bagi Allah",
        "Allah Mahabesar",
        "Tiada tuhan selain Allah",
        "Aku memohon ampun kepada Allah",
        "Mahasuci Allah dan segala puji bagi-Nya",
        "Mahasuci Allah Yang Mahaagung",
        "Tiada daya dan kekuatan kecuali dengan pertolongan Allah",
        "Ya Allah, limpahkanlah selawat kepada Muhammad",
    )
    override val tamamMeaning = "Tiada tuhan selain Allah semata, tiada sekutu bagi-Nya. Milik-Nya kerajaan dan milik-Nya segala puji, dan Dia Mahakuasa atas segala sesuatu."
    override val tapToCount = "Ketuk untuk menghitung"

    // ---------- Zakat ----------
    override val zakatTitle = "Kalkulator Zakat"
    override val zakatSubtitle = "2,5% dari harta yang mencapai nisab dan genap setahun (haul)"
    override val partCash = "Uang tunai & saldo"
    override val partReceivables = "Piutang yang bisa ditagih"
    override val partGold = "Emas"
    override val partSilver = "Perak"
    override val partStocks = "Saham"
    override val partTrade = "Barang dagangan"
    override val enterGoldPrice = "Masukkan harga emas untuk menghitung nisab"
    override val enterSilverPrice = "Masukkan harga perak untuk menghitung nisab"
    override val nisabReached = "✓ Harta Anda mencapai nisab — wajib zakat"
    override val belowNisab = "Di bawah nisab — tidak wajib zakat"
    override val enterAssets = "Masukkan harta Anda"
    override val zakatDue = "Zakat yang wajib dibayar"
    override val totalAssets = "Total harta wajib zakat"
    override val deductedDebts = "Utang yang dikurangkan"
    override val netBase = "Harta bersih wajib zakat"
    override val nisabValue = "Nilai nisab"
    override val approxEquals = "Setara sekitar"
    override fun goldGrams24(g: String) = "$g g emas 24 karat"
    override val shareResult = "Bagikan hasil"
    override fun zakatShareText(zakat: String, base: String) = "Zakat saya: $zakat (harta wajib zakat $base)"
    override val settingsAndPrices = "Setelan & harga"
    override val currency = "Mata uang"
    override val nisabBasis = "Nisab untuk uang"
    override val nisabGold = "Emas (85 g)"
    override val nisabSilver = "Perak (595 g)"
    override val goldPrice24 = "Harga 1 g emas 24 karat"
    override val goldPriceHint = "Dari toko emas atau situs harga tepercaya di negara Anda"
    override val silverPrice = "Harga 1 g perak (opsional)"
    override val cashSection = "Uang tunai & saldo"
    override val cashInHand = "Uang tunai di tangan"
    override val bankBalances = "Saldo bank dan dompet digital"
    override val receivablesField = "Piutang yang Anda harapkan kembali"
    override val otherMoney = "Uang lainnya"
    override val goldSilverSection = "Emas & perak (dalam gram)"
    override fun goldKarat(k: Int) = "Emas $k karat"
    override val pureSilver = "Perak murni"
    override val includeJewelry = "Sertakan perhiasan yang dipakai (pendapat Hanafi, dan lebih hati-hati)"
    override val jewelryField = "Di antaranya, perhiasan yang dipakai (setara 21 karat)"
    override val jewelryHint = "Dikecualikan menurut jumhur: perhiasan untuk dipakai sendiri tidak dizakati"
    override val investSection = "Investasi & perdagangan"
    override val stocksTrade = "Saham untuk diperdagangkan (nilai pasar)"
    override val stocksLong = "Saham jangka panjang (bagian wajib zakat)"
    override val tradeGoods = "Barang dagangan (nilai stok)"
    override val deductSection = "Pengurang"
    override val debtsField = "Utang Anda yang jatuh tempo tahun ini"
    override val debtsHint = "Hanya cicilan yang jatuh tempo dalam tahun zakat"
    override val breakdownTitle = "Zakat per jenis harta"
    override val zakatNote = "Data Anda tetap di perangkat Anda. Allah menyebut delapan golongan penerima zakat (asnaf) dalam Surah At-Taubah (9:60)."

    // ---------- Zakat al-Fitr ----------
    override val fitrTitle = "Zakat Fitrah"
    override val fitrSubtitle = "Ditunaikan sebelum salat Id"
    override val foodAmountDue = "Jumlah makanan yang dikeluarkan"
    override val totalCashValue = "Total nilai uang"
    override fun forPeople(n: Int) = "untuk " + idN(n.toLong(), "orang")
    override val peopleCount = "Jumlah jiwa yang ditanggung (termasuk Anda)"
    override val modeFood = "Makanan (sha')"
    override val modeMoney = "Nilai uang"
    override val foodType = "Jenis makanan"
    override val foods = mapOf(
        "rice" to "Beras", "riceSafe" to "Beras (lebih hati-hati)", "wheat" to "Gandum",
        "dates" to "Kurma", "barley" to "Jelai", "other" to "Takaran lain…",
    )
    override fun approxKg(kg: String) = "sekitar $kg kg"
    override val saWeight = "Berat satu sha' dalam kg"
    override val kgPrice = "Harga per kg (opsional)"
    override val kgPriceHint = "Untuk memperkirakan biaya makanan"
    override val saPerPerson = "Satu sha' per orang"
    override val approxCost = "Perkiraan biaya"
    override val valuePerPerson = "Nilai zakat fitrah per jiwa"
    override val valuePerPersonHint = "Ditetapkan setiap tahun oleh lembaga resmi di negara Anda"
    override val valueNote = "Membayar dengan uang adalah pendapat Hanafi; jumhur ulama mengeluarkan makanan."
    override val fitrTimingNote = "Waktu penunaian: sebelum salat Id. Boleh didahulukan sehari atau dua hari, tetapi tidak boleh ditunda melewati salat tanpa uzur. Diberikan kepada fakir dan miskin."

    // ---------- Fidya & Kaffarah ----------
    override val fidyaTitle = "Fidyah & Kafarat"
    override val fidyaSubtitle = "Takaran makanan dalam kilogram dan nilainya"
    override val tabFidya = "Fidyah"
    override val tabOath = "Sumpah"
    override val tabIntercourse = "Jimak"
    override val fidyaResult = "Fidyah puasa yang ditinggalkan"
    override fun fidyaSub(days: Int) = "Untuk " + idN(days.toLong(), "hari") + " — satu orang miskin per hari"
    override val fidyaNote = "Bagi yang tidak mampu berpuasa secara permanen, seperti lansia atau orang sakit menahun. Boleh memberi makan satu orang miskin untuk semua hari, atau beberapa orang."
    override val oathResult = "Kafarat melanggar sumpah"
    override fun oathSub(oaths: Int) = if (oaths > 1) idN(oaths.toLong(), "kafarat") + " × 10 orang miskin" else "Memberi makan 10 orang miskin"
    override val oathAlternative = "Jika tidak mampu"
    override fun fastDays(n: Int) = "Puasa " + idN(n.toLong(), "hari")
    override val oathNote = "Pilih antara memberi makan sepuluh orang miskin, memberi mereka pakaian, atau memerdekakan budak; yang tidak mampu, berpuasa tiga hari (Surah Al-Ma'idah 5:89)."
    override val intercourseResult = "Kafarat jimak di siang hari Ramadan"
    override val intercourseSub = "Memberi makan 60 orang miskin jika tidak mampu berpuasa"
    override val ifStartToday = "Jika mulai berpuasa hari ini, selesai pada"
    override val twoMonthsDuration = "Lama dua bulan Hijriah"
    override val intercourseNote = "Secara berurutan: memerdekakan budak; jika tidak bisa, berpuasa dua bulan berturut-turut; jika tidak mampu, memberi makan enam puluh orang miskin — disertai mengqada puasa hari itu dan bertobat."
    override val daysField = "Jumlah hari"
    override val oathsField = "Jumlah kafarat"
    override val feedMeasure = "Makanan per orang miskin"
    override val muddOption = "Satu mud — sekitar 0,75 kg (Maliki & Syafi'i)"
    override val halfSaOption = "Setengah sha' — sekitar 1,5 kg (fatwa kontemporer)"
    override val poorCount = "Orang miskin / porsi makan"
    override val approxValue = "Perkiraan nilai"

    // ---------- Fasting tracker ----------
    override val fastingTitle = "Puasa"
    override val fastingSubtitle = "Ramadan, qadha, dan puasa sunah"
    override val fastingNow = "Hari ini Anda berpuasa"
    override val fastingVoluntaryToday = "Puasa sunah hari ini"
    override val fastingTodayHint = "Aktifkan jika Anda berpuasa hari ini untuk melihat hitung mundur ke akhir sahur dan ke waktu berbuka, serta mencatat hari ini."
    override val fastingForbiddenToday = "Hari ini adalah hari raya atau hari Tasyrik, yang tidak dipuasai."
    override val fastingFasted = "Puasa"
    override val fastingMissed = "Tidak puasa"
    override val fastingUnmarked = "Belum ditandai"
    override val fastingRamadanHint = "Ketuk hari untuk menandai puasa, ketuk lagi untuk tidak puasa, dan sekali lagi untuk menghapus. Hari yang tidak puasa ditambahkan ke utang qadha."
    override val fastingQadaTitle = "Utang puasa (qadha)"
    override val fastingQadaOwed = "Hari yang harus diganti"
    override val fastingMadeUp = "Saya mengganti satu hari"
    override val fastingHistory = "Riwayat"
    override val fastingNothingYet = "Belum ada catatan"
    override val fastingLogAdded = "Hari ditambahkan"
    override val fastingLogRemoved = "Hari dihapus"
    override val fastingLogMadeUp = "Hari diganti"
    override val fastingLogMissed = "Tidak puasa di Ramadan"
    override val fastingSunnahTitle = "Puasa sunah"
    override val fastingUpcoming = "Hari mendatang"
    override val fastingKinds = mapOf(
        "arafah" to "Hari Arafah", "tasua" to "Tasua (9 Muharram)", "ashura" to "Asyura (10 Muharram)", "shawwal" to "Enam hari Syawal", "white" to "Ayyamul Bidh (13–15)", "monday" to "Senin", "thursday" to "Kamis",
    )
    override val fastingLogged = "Puasa sunah tercatat"
    override fun fastingShawwal(done: Int) = "Enam hari Syawal: ${done} dari 6"
    override val fastingRemind = "Ingatkan pada malam sebelumnya"
    override fun fastingRemindDesc(time: String) = "Notifikasi pukul ${time} pada malam sebelum hari puasa sunah"
    override fun fastingRemindTitle(what: String) = "Besok: ${what}"
    override val fastingRemindBody = "Pengingat puasa sunah besok"
    override val fastingChannel = "Pengingat puasa"

    // ---------- Prayer log ----------
    override val plogTitle = "Catatan Salat"
    override val plogSubtitle = "Salat lima waktu dan qadha"
    override val plogHint = "Ketuk salat setelah Anda menunaikannya; tekan lama untuk pilihan lain"
    override val plogOnTime = "Tepat waktu"
    override val plogJamaah = "Berjamaah"
    override val plogLate = "Setelah waktunya"
    override val plogMissed = "Terlewat"
    override val plogToQada = "Masuk daftar qadha"
    override val plogExcused = "Berhalangan"
    override val plogClear = "Hapus tanda"
    override val plogUnmarked = "Belum dicatat"
    override val plogNotYet = "Belum masuk waktunya"
    override val plogOptions = "Pilihan pencatatan"
    override val plogToday = "Salat hari ini"
    override fun plogOf(done: Int) = "${done} dari 5"
    override val plogDayFull = "Hari lengkap"
    override val plogDayExcused = "Hari berhalangan"
    override val plogExcuseDay = "Tandai sebagai hari berhalangan"
    override val plogExcuseUndo = "Batalkan halangan"
    override val plogExcuseDesc = "Misalnya saat haid atau nifas: salat hari itu tidak dihitung dan rangkaian hari lengkap tetap berlanjut."
    override val plogProgress = "Perkembangan"
    override val plogWeek = "7 hari terakhir"
    override val plogPartial = "Sebagian salat"
    override val plogRate = "Ditunaikan"
    override val plogStreak = "Hari lengkap berturut-turut"
    override val plogEmptyTitle = "Mulailah dengan satu salat"
    override val plogEmptyBody = "Ketuk salat yang sudah Anda tunaikan hari ini. Catatan ini hanya milik Anda, tersimpan di perangkat dan cadangan Anda."
    override val plogProgressEmpty = "Hari-hari Anda muncul di sini setelah salat pertama dicatat."
    override val plogQadaTitle = "Qadha salat"
    override val plogQadaLeft = "Salat yang perlu diqadha"
    override val plogQadaAuto = "Salat yang ditandai “Terlewat” otomatis ditambahkan di sini."
    override val plogQadaDone = "Satu sudah diqadha"
    override fun plogQadaPlan(days: String) = "Dengan satu qadha untuk tiap salat per hari: ${days}"

    // ---------- Hijri converter ----------
    override val hijriTitle = "Tanggal Hijriah"
    override val hijriSubtitle = "Kalender Ummul Qura"
    override val correspondingHijri = "Tanggal Hijriah yang sesuai"
    override val correspondingGreg = "Tanggal Masehi yang sesuai"
    override val enterGregYear = "Masukkan tahun antara 1882 dan 2174"
    override val enterHijriYear = "Masukkan tahun Hijriah antara 1300 dan 1600"
    override val gregToHijri = "Masehi → Hijriah"
    override val hijriToGreg = "Hijriah → Masehi"
    override val todayDate = "Tanggal hari ini"
    override val prevMonth = "Bulan sebelumnya"
    override val nextMonth = "Bulan berikutnya"
    override val calendarHint = "Angka besar adalah tanggal Hijriah, angka kecil Masehi. Ketuk tanggal untuk mengonversinya."
    override val moonNote = "Tanggal bisa berbeda satu hari di beberapa negara karena perbedaan rukyat hilal."

    // ---------- Age ----------
    override val ageTitle = "Kalkulator Usia"
    override val ageSubtitle = "Dalam tahun Hijriah dan Masehi"
    override val ageGregorian = "Usia Anda (Masehi)"
    override fun ymd(y: Int, m: Int, d: Int) = "${idN(y.toLong(), "tahun")} ${idN(m.toLong(), "bulan")} ${idN(d.toLong(), "hari")}"
    override fun inHijri(age: String) = "Hijriah: $age"
    override val birthGreg = "Tanggal lahir (Masehi)"
    override val birthHijri = "Tanggal lahir (Hijriah)"
    override val birthWeekday = "Hari lahir"
    override val nextBirthday = "Ulang tahun berikutnya"
    override val birthdayToday = "Hari ini 🎉"
    override val tileDays = "hari"
    override val tileWeeks = "minggu"
    override val tileHours = "jam"
    override val yourAge = "Usia Anda"
    override val birthAfterToday = "Tanggal lahir setelah hari ini"
    override val enterBirth = "Masukkan tanggal lahir Anda"
    override val birthDate = "Tanggal lahir"
    override val gregorian = "Masehi"
    override val hijri = "Hijriah"

    // ---------- Islamic events ----------
    override val eventsTitle = "Hari Besar Islam"
    override val eventsSubtitle = "Hitung mundur menurut kalender Ummul Qura"
    override val events = mapOf(
        "ramadan" to Named("Ramadan", "Bulan puasa, salat malam, dan tilawah Al-Qur'an."),
        "lastTen" to Named("Sepuluh malam terakhir", "Di dalamnya ada Lailatul Qadar, lebih baik daripada seribu bulan."),
        "eidFitr" to Named("Idulfitri", "Zakat fitrah ditunaikan sebelum salat Idulfitri."),
        "shawwal" to Named("Puasa enam hari Syawal", "Barang siapa berpuasa Ramadan lalu mengiringinya dengan enam hari di bulan Syawal, maka seperti berpuasa sepanjang masa (HR. Muslim)."),
        "dhulHijjah" to Named("Sepuluh hari awal Zulhijah", "Hari-hari terbaik di dunia; dianjurkan memperbanyak amal saleh dan takbir."),
        "arafah" to Named("Hari Arafah", "Puasanya menghapus dosa setahun yang lalu dan setahun yang akan datang, bagi yang tidak berhaji (HR. Muslim)."),
        "eidAdha" to Named("Iduladha", "Hari penyembelihan kurban, diikuti tiga hari Tasyrik."),
        "newYear" to Named("Tahun Baru Islam", "Awal tahun Hijriah yang baru."),
        "ashura" to Named("Hari Asyura", "Puasanya menghapus dosa setahun yang lalu (HR. Muslim); dianjurkan pula berpuasa pada tanggal 9."),
    )
    override val unitDays = "hari"
    override val unitHours = "jam"
    override val unitMinutes = "menit"
    override val unitSeconds = "detik"
    override val eventsNote = "Tanggal bersifat perkiraan (Ummul Qura) dan bisa berbeda satu hari sesuai rukyat hilal di negara Anda."

    // ---------- Inheritance ----------
    override val inhTitle = "Kalkulator Waris"
    override val inhSubtitle = "Pembagian harta warisan sesuai ilmu faraid"
    override val aslLabel = "Asal masalah"
    override val awlCase = "Masalah 'aul (bagian melebihi harta)"
    override val raddCase = "Masalah radd (sisa dikembalikan)"
    override val adilCase = "Masalah 'adilah (seimbang)"
    override fun tashihFrom(n: Long) = "Ditashih menjadi " + idN(n, "bagian")
    override val sharesTitle = "Bagian tiap ahli waris"
    override fun blockedBy(by: String) = "Terhalang oleh $by"
    override fun perPerson(v: String) = "masing-masing $v"
    override val shareDivision = "Bagikan pembagian waris"
    override fun divisionShareText(list: String) = "Pembagian warisan: $list"
    override val listSeparator = ", "
    override val addHeirs = "Tambahkan ahli waris dari daftar di bawah"
    override val deceasedAndEstate = "Pewaris & harta peninggalan"
    override val deceasedMale = "Pewaris laki-laki"
    override val deceasedFemale = "Pewaris perempuan"
    override val estateTotal = "Total harta peninggalan"
    override val funeralCosts = "Biaya pengurusan jenazah dan pemakaman"
    override val deceasedDebts = "Utang pewaris"
    override val bequest = "Wasiat (untuk bukan ahli waris)"
    override val bequestHint = "Tidak lebih dari sepertiga sisa setelah utang, kecuali disetujui ahli waris"
    override val netEstate = "Harta bersih yang dibagi"
    override val bequestCapped = "(wasiat dibatasi sepertiga)"
    override val newCase = "Mulai perhitungan baru"
    override val inhDisclaimer = "Hasil ini bersifat panduan berdasarkan pendapat jumhur. Tidak menggantikan pengadilan agama atau ahli faraid."
    override val heirs = mapOf(
        "husband" to "Suami", "wife" to "Istri", "father" to "Ayah", "mother" to "Ibu",
        "gf" to "Kakek (dari ayah)", "gmm" to "Nenek (dari ibu)", "gmf" to "Nenek (dari ayah)",
        "son" to "Anak laki-laki", "daughter" to "Anak perempuan", "gson" to "Cucu laki-laki dari putra", "gdau" to "Cucu perempuan dari putra",
        "fb" to "Saudara laki-laki kandung", "fs" to "Saudara perempuan kandung", "pb" to "Saudara laki-laki seayah", "ps" to "Saudara perempuan seayah",
        "mb" to "Saudara laki-laki seibu", "ms" to "Saudara perempuan seibu", "fnep" to "Putra saudara laki-laki kandung", "pnep" to "Putra saudara laki-laki seayah",
        "fun" to "Paman kandung (saudara ayah)", "pun" to "Paman seayah (saudara ayah)", "fcous" to "Putra paman kandung", "pcous" to "Putra paman seayah",
    )
    override val heirGroups = mapOf(
        "spouses" to "Suami/istri", "ascendants" to "Orang tua & kakek-nenek", "descendants" to "Anak & cucu",
        "siblings" to "Saudara & saudari", "distant" to "Kerabat laki-laki jauh",
    )
    override val blockers = mapOf(
        "gf" to "kakek",
        "twoDaughters" to "dua anak perempuan (dua pertiga telah genap)",
        "descendant" to "keturunan yang mewarisi",
        "fbAfterMuadda" to "saudara laki-laki kandung (setelah mu'addah)",
        "fsTookRest" to "saudara perempuan kandung yang mengambil sisa",
        "gfAndSiblings" to "kakek dan para saudara",
        "twoFullSisters" to "dua saudara perempuan kandung",
        "fsGhayr" to "saudara perempuan kandung ('asabah bersama anak perempuan)",
    )
    override fun shareType(t: ShareType, radd: Boolean) = when (t) {
        ShareType.FARD -> "Bagian pasti"
        ShareType.FARD_TASIB -> "Bagian pasti + 'asabah"
        ShareType.FARD_TAKMILA -> "Bagian pasti (melengkapi dua pertiga)"
        ShareType.TASIB -> "'Asabah"
        ShareType.TASIB_BIL_GHAYR -> "'Asabah melalui saudara laki-laki"
        ShareType.TASIB_MAA_GHAYR -> "'Asabah bersama anak perempuan"
        ShareType.TASIB_MAA_JADD -> "'Asabah bersama kakek"
        ShareType.FARD_THEN_MUQASAMA -> "Bagian pasti, lalu muqasamah"
        ShareType.JADD_MUQASAMA -> "Bersama saudara: muqasamah"
        ShareType.JADD_THIRD_ESTATE -> "Bersama saudara: sepertiga harta"
        ShareType.JADD_THIRD_REST -> "Bersama saudara: sepertiga sisa"
        ShareType.JADD_SIXTH -> "Bersama saudara: seperenam harta"
    } + if (radd) " + radd" else ""
    override fun inhNote(n: InhNote) = when (n) {
        InhNote.MatSiblingsShare -> "Saudara seibu berbagi sepertiga sama rata, laki-laki dan perempuan sama besar."
        InhNote.Umariyya -> "Ini salah satu dari dua masalah 'Umariyyah (Gharrawain): ibu mendapat sepertiga sisa setelah bagian suami/istri."
        InhNote.GrandmothersShare -> "Kedua nenek berbagi seperenam."
        InhNote.FullSistersGhayr -> "Saudara perempuan kandung menjadi 'asabah bersama anak perempuan."
        InhNote.Akdariyya -> "Ini masalah Akdariyah: saudara perempuan diberi setengah dan kakek seperenam, sehingga masalah naik ('aul) menjadi 9; lalu bagian keduanya digabung dan dibagi dua banding satu, sehingga menjadi 27."
        is InhNote.JaddRule -> "Bersama saudara, kakek mengambil yang paling menguntungkan baginya: muqasamah, atau " +
            (if (n.otherFard) "sepertiga sisa, atau seperenam harta" else "sepertiga harta") +
            " — pendapat jumhur (Maliki, Syafi'i, Hambali). Abu Hanifah berpendapat kakek menghalangi saudara seperti ayah."
        InhNote.Muadda -> "Saudara seayah diperhitungkan terhadap kakek (mu'addah), lalu bagian mereka dikembalikan kepada saudara kandung bila diperlukan."
        is InhNote.NothingLeft -> "Tidak ada sisa setelah bagian pasti, sehingga ahli waris 'asabah (${nameOf(n.winner)}) tidak mendapat apa-apa."
        InhNote.Mushtaraka -> "Ini masalah Musytarakah (Himariyah): Malikiyah dan Syafi'iyah menyertakan saudara kandung bersama saudara seibu dalam sepertiga; hasil di sini mengikuti pendapat Hanafiyah dan Hanabilah."
        is InhNote.Awl -> "Jumlah bagian pasti melebihi asal masalah, sehingga dinaikkan dari ${n.asl} menjadi ${n.awl} ('aul) dan setiap bagian berkurang secara proporsional."
        InhNote.Radd -> "Tidak ada ahli waris 'asabah, sehingga sisa harta dikembalikan kepada ashabul furud sesuai proporsi bagiannya, kecuali suami/istri."
        InhNote.SpouseOnlyRadd -> "Ahli waris satu-satunya adalah suami/istri: banyak ulama kontemporer dan sejumlah undang-undang keluarga mengembalikan sisa kepadanya; ulama terdahulu memberikannya kepada zawil arham, lalu baitulmal."
        InhNote.NoHeirs -> "Tidak ada ashabul furud maupun 'asabah; harta diberikan kepada zawil arham, lalu baitulmal. Rujuklah ke pengadilan yang berwenang."
    }

    // ---------- Quran ----------
    override val tabQuran = "Al-Qur'an"
    override val quranTitle = "Al-Qur'an Al-Karim"
    override val quranSubtitle = "Ketuk ayat mana pun untuk membaca tafsirnya"
    override val surahsTab = "Surah"
    override val juzTab = "Juz"
    override val bookmarksTab = "Tersimpan"
    override val continueReading = "Lanjutkan membaca"
    override val startReading = "Mulai membaca"
    override val meccan = "Makkiyah"
    override val medinan = "Madaniyah"
    override fun ayahCount(n: Int) = idN(n.toLong(), "ayat")
    override fun juzName(n: Int) = "Juz $n"
    override fun pageName(n: Int) = "Halaman $n"
    override fun surahAyah(surah: String, ayah: Int) = "$surah · Ayat $ayah"
    override val surahNames = listOf(
        "Al-Fatihah", "Al-Baqarah", "Ali 'Imran", "An-Nisa'", "Al-Ma'idah", "Al-An'am",
        "Al-A'raf", "Al-Anfal", "At-Taubah", "Yunus", "Hud", "Yusuf",
        "Ar-Ra'd", "Ibrahim", "Al-Hijr", "An-Nahl", "Al-Isra'", "Al-Kahf",
        "Maryam", "Taha", "Al-Anbiya'", "Al-Hajj", "Al-Mu'minun", "An-Nur",
        "Al-Furqan", "Asy-Syu'ara'", "An-Naml", "Al-Qasas", "Al-'Ankabut", "Ar-Rum",
        "Luqman", "As-Sajdah", "Al-Ahzab", "Saba'", "Fatir", "Yasin",
        "As-Saffat", "Sad", "Az-Zumar", "Gafir", "Fussilat", "Asy-Syura",
        "Az-Zukhruf", "Ad-Dukhan", "Al-Jasiyah", "Al-Ahqaf", "Muhammad", "Al-Fath",
        "Al-Hujurat", "Qaf", "Az-Zariyat", "At-Tur", "An-Najm", "Al-Qamar",
        "Ar-Rahman", "Al-Waqi'ah", "Al-Hadid", "Al-Mujadilah", "Al-Hasyr", "Al-Mumtahanah",
        "As-Saff", "Al-Jumu'ah", "Al-Munafiqun", "At-Tagabun", "At-Talaq", "At-Tahrim",
        "Al-Mulk", "Al-Qalam", "Al-Haqqah", "Al-Ma'arij", "Nuh", "Al-Jinn",
        "Al-Muzzammil", "Al-Muddassir", "Al-Qiyamah", "Al-Insan", "Al-Mursalat", "An-Naba'",
        "An-Nazi'at", "'Abasa", "At-Takwir", "Al-Infitar", "Al-Mutaffifin", "Al-Insyiqaq",
        "Al-Buruj", "At-Tariq", "Al-A'la", "Al-Gasyiyah", "Al-Fajr", "Al-Balad",
        "Asy-Syams", "Al-Lail", "Ad-Duha", "Asy-Syarh", "At-Tin", "Al-'Alaq",
        "Al-Qadr", "Al-Bayyinah", "Az-Zalzalah", "Al-'Adiyat", "Al-Qari'ah", "At-Takasur",
        "Al-'Asr", "Al-Humazah", "Al-Fil", "Quraisy", "Al-Ma'un", "Al-Kausar",
        "Al-Kafirun", "An-Nasr", "Al-Lahab", "Al-Ikhlas", "Al-Falaq", "An-Nas",
    )
    override val searchQuranHint = "Cari surah atau kata dalam ayat…"
    override val searchQuranGroup = "Surah"
    override val searchAyahsGroup = "Ayat"
    override val searchTheQuran = "Cari di Al-Qur'an"
    override val mushafView = "Tampilan mushaf"
    override val ayahView = "Ayat per ayat"
    override val textLarger = "Perbesar teks"
    override val textSmaller = "Perkecil teks"
    override val tafsirTitle = "Tafsir"
    override val tafsirMuyassar = "Tafsir Al-Muyassar"
    override val tafsirJalalayn = "Tafsir Jalalain"
    override val translationOfMeanings = "Terjemahan makna"
    override val bookmarkAyah = "Simpan ayat"
    override val removeBookmark = "Hapus dari Tersimpan"
    override val copy = "Salin"
    override val copied = "Disalin ✓"
    override val prevAyah = "Ayat sebelumnya"
    override val nextAyah = "Ayat berikutnya"
    override val prevSurah = "Surah sebelumnya"
    override val nextSurah = "Surah berikutnya"
    override val noBookmarks = "Belum ada ayat tersimpan. Buka sebuah ayat, lalu ketuk ikon penanda untuk menyimpannya."
    override val noteAction = "Tadabur"
    override val myNotes = "Tadabur saya"
    override val myNotesSub = "Renungan Anda atas ayat-ayat, hanya untuk Anda"
    override val notePlaceholder = "Apa yang Anda renungkan dari ayat ini?"
    override val noteSaving = "Menyimpan…"
    override val noteSaved = "Tersimpan"
    override val noteFull = "Ruang untuk tadabur sudah penuh. Persingkat teks atau hapus tadabur lama agar tersimpan."
    override val noteDeleteQ = "Hapus tadabur ini?"
    override val noteDeleteBody = "Tadabur yang dihapus tidak dapat dikembalikan."
    override val noteDeleted = "Tadabur dihapus"
    override val noteColors = listOf("Tanpa warna", "Hijau", "Biru", "Merah muda", "Ungu")
    override val noteColorLabel = "Warna"
    override val noteShareLabel = "Tadabur saya:"
    override val noteSearchHint = "Cari di tadabur Anda"
    override val noteSortRecent = "Terbaru"
    override val noteSortMushaf = "Urutan mushaf"
    override val noteAllColors = "Semua"
    override val noteEmpty = "Belum ada tadabur"
    override val noteEmptyHint = "Tekan lama ayat mana pun di mushaf, pilih “Tadabur”, lalu tulis renungan Anda."
    override val noteNoMatch = "Tidak ada tadabur yang cocok"
    override val noteEdit = "Edit tadabur"
    override val noteOnAyah = "Anda menulis tadabur untuk ayat ini"
    override val savedAyahs = "Ayat tersimpan"
    override val quranLoading = "Membuka mushaf…"
    override fun hizbName(n: Int) = "Hizb $n"
    override val khatmaTitle = "Khataman saya"
    override val khatmaPlanLabel = "Selesai dalam"
    override fun planDays(days: Int) = if (days == 0) "Tanpa batas" else "$days hari"
    override fun pagesRead(read: Int, total: Int) = "$read / $total halaman"
    override val todayPortion = "Wirid hari ini"
    override fun streakDays(n: Int) = "Beruntun: $n hari"
    override fun daysLeftLabel(n: Int) = "Sisa hari: $n"
    override val portionDone = "Wirid hari ini selesai ✓"
    override val khatmaDone = "Khatam ✓ Semoga Allah menerimanya"
    override val newKhatma = "Mulai khataman baru"
    override fun khatmasCompleted(n: Int) = "Khatam selesai: $n"
    override val continuePortion = "Lanjutkan wirid"
    override val pagesTab = "Halaman"
    override val goToPage = "Ke halaman"
    override val openPage = "Buka halaman"
    override val goButton = "Buka"
    override val lastReadChip = "Terakhir dibaca"
    override val prevPage = "Halaman sebelumnya"
    override val nextPage = "Halaman berikutnya"
    override val typePageHint = "Ketik nomor halaman"
    override fun pageSpan(from: Int, to: Int) = "Halaman ${from}–$to"
    override val ayahOfDay = "Ayat hari ini"
    override val focusMode = "Mode fokus"
    override val exitFocus = "Keluar dari mode fokus"
    override val silenceTitle = "Senyapkan notifikasi saat membaca?"
    override val silenceBody = "Dalam mode fokus, Mizan dapat menyalakan Jangan Ganggu dan mematikannya lagi saat Anda selesai membaca. Android akan meminta izin sekali."
    override val allow = "Izinkan"
    override val notNow = "Nanti saja"
    override val tafsirLibrary = "Perpustakaan tafsir"
    override val tafsirLibrarySub = "Unduh tafsir dan pilih mana yang tampil saat Anda menyentuh ayat"
    override val onDevice = "Di perangkat ini"
    override val availableDownloads = "Tersedia untuk diunduh"
    override val download = "Unduh"
    override fun downloadingPct(pct: Int) = "Mengunduh… $pct%"
    override val cancel = "Batal"
    override val delete = "Hapus"
    override fun deleteTafsirQ(name: String) = "Hapus “${name}” dari perangkat ini?"
    override val showInTafsir = "Tampilkan di tafsir"
    override val builtIn = "Bawaan"
    override fun sizeMb(mb: String) = "≈ $mb MB"
    override val downloadFailed = "Gagal mengunduh. Periksa koneksi internet Anda."
    override val retry = "Coba lagi"
    override val moreTafsirs = "Tafsir lainnya"
    override val tafsirLibraryNote = "Tafsir diunduh dari koleksi terbuka tafsir_api (bersumber dari quran.com dan QUL). Internet hanya dipakai untuk unduhan ini; setelah itu tafsir bisa dibuka tanpa koneksi."
    override val downloadsTitle = "Unduhan"
    override val downloadsSub = "Terjemahan, hadis, dan zikir dalam bahasa lain, rekaman azan, dan halaman mushaf"
    override fun downloadsUsed(size: String) = "$size diunduh di perangkat ini"
    override val downloadsNone = "Belum ada yang diunduh"
    override val downloadsNote = "Diunduh dari situs Mizan, lalu berfungsi tanpa internet. Terjemahan bahasa aplikasi terunduh dengan sendirinya; yang Anda hapus tidak kembali kecuali Anda mengunduhnya lagi."
    override val dlTranslations = "Terjemahan Al-Qur’an dan tafsir"
    override val dlHadith = "Terjemahan hadis hari ini"
    override val dlAdhkar = "Terjemahan zikir"
    override val dlAdhan = "Rekaman azan"
    override val dlMushaf = "Halaman mushaf"
    override val deletePages = "Hapus halaman yang diunduh"
    override val deletePagesQ = "Hapus halaman mushaf yang diunduh? Halaman akan diunduh lagi saat dibuka."
    override fun downloadSized(mb: String) = "Unduh ($mb MB)"
    override val translationMissing = "Terjemahan makna dalam bahasa Anda belum ada di perangkat ini."
    override val hadithMissing = "Terjemahan hadis dalam bahasa Anda belum ada di perangkat ini."
    override fun ayahRange(from: Int, to: Int) = "Tafsir ayat ${from}–$to"
    override val recitation = "Murotal"
    override val reciter = "Qari"
    override val playRecitation = "Putar murotal"
    override val pauseRecitation = "Jeda"
    override val stopRecitation = "Hentikan murotal"
    override val repeatAyah = "Ulangi setiap ayat"
    override val listenFromHere = "Dengarkan dari ayat ini"
    override val listen = "Dengar"
    override val save = "Simpan"
    override val saved = "Tersimpan"
    override val ayahActionsHint = "Tekan lama ayat mana pun untuk tafsir, mendengarkan, menyimpan, menyalin atau membagikan"
    override val audioNote = "Murotal diputar dari EveryAyah.com. Ayat yang sudah Anda dengarkan disimpan di perangkat dan bisa diputar tanpa internet."
    override val audioError = "Murotal tidak dapat diputar. Periksa koneksi internet Anda."
    override val hifzMode = "Hafalan"
    override val revealNext = "Tampilkan berikutnya"
    override val hideAll = "Sembunyikan semua"
    override val hifzHint = "Bacalah dari hafalan, lalu ketuk ayat yang tersembunyi untuk memeriksanya."
    override val displayTitle = "Tampilan"
    override val pageColor = "Warna halaman"
    override val toneAuto = "Otomatis"
    override val toneSepia = "Sepia"
    override val toneNight = "Malam"
    override val toneDepth = "3D"
    override val toneDepthNight = "3D Malam"
    override val brightness = "Kecerahan"
    override val brightnessSystem = "Kecerahan perangkat"
    override val textSizeLabel = "Ukuran teks"
    override val continueFocus = "Lanjutkan dalam mode fokus"
    override val smartPresets = "Pengaturan cerdas"
    override val presetListen = "Dengar"
    override val presetMemorize = "Hafalan"
    override val presetReview = "Murajaah"
    override val smartHint = "Hafalan: setiap ayat 3 kali dengan jeda untuk mengulanginya setelah qari. Murajaah: seluruh surah, sedikit lebih cepat."
    override val range = "Rentang"
    override val rangeContinue = "Terus"
    override val rangePage = "Halaman ini"
    override val rangeSurah = "Surah ini"
    override val rangeCustom = "Kustom"
    override val fromAyah = "Dari"
    override val toAyah = "Sampai"
    override val repeatRange = "Ulangi rentang"
    override val pauseAfter = "Jeda setelah setiap ayat"
    override val off = "Mati"
    override val pauseAyahLength = "Sepanjang ayat"
    override fun seconds(n: Int) = "$n dtk"
    override val speed = "Kecepatan"
    override val sleepTimer = "Pengatur waktu tidur"
    override fun minutes(n: Int) = "$n mnt"
    override val evidenceTitle = "Dalil dan pendapat ulama"
    override val evidenceSub = "Sumber hukum ini: Al-Qur'an, Sunnah, dan mazhab-mazhab fikih"
    override val proofQuran = "Al-Qur'an"
    override val proofHadith = "Hadis"
    override val proofConsensus = "Ijmak"
    override val proofScholars = "Pendapat ulama"
    override val zakatTypesTitle = "Lima jenis zakat"
    override val zakatTypesSub = "Pilih jenis harta untuk menghitung zakatnya dan melihat dalilnya"
    override val zkMoneyName = "Uang, emas, dan perak"
    override val zkMoneyDesc = "Uang tunai, tabungan, emas, dan perak: 2,5% sekali setelah mencapai nisab selama setahun hijriah"
    override val zkTradeName = "Barang dagangan dan saham"
    override val zkTradeDesc = "Barang untuk dijual dan saham, dinilai di akhir tahun"
    override val zkLivestockName = "Hewan ternak"
    override val zkLivestockDesc = "Unta, sapi, kambing, dan domba yang digembalakan, setelah mencapai nisab"
    override val zkCropsName = "Hasil tanaman dan buah"
    override val zkCropsDesc = "Saat panen: sepersepuluh atau setengahnya, sesuai cara pengairan"
    override val zkMineralsName = "Barang tambang dan harta karun"
    override val zkMineralsDesc = "Seperlima dari harta karun, 2,5% dari barang tambang"
    override val zkCombinedNote = "Uang, emas, perak, dan barang dagangan digabung dalam satu nisab, sehingga dihitung bersama dalam satu halaman."
    override val camels = "Unta"
    override val cattle = "Sapi"
    override val sheepGoats = "Domba dan kambing"
    override val unitHead = "ekor"
    override val livestockDue = "Zakat hewan ternak"
    override val nothingDue = "Tidak wajib zakat"
    override fun livestockNisab(n: Int) = "Nisab: $n"
    override val grazingCondition = "Digembalakan di padang rumput bebas hampir sepanjang tahun"
    override val yearCondition = "Dimiliki selama setahun hijriah penuh"
    override val conditionsNotMet = "Tidak ada zakat sampai kedua syarat terpenuhi; hewan yang disiapkan untuk dijual dihitung bersama barang dagangan."
    override fun livestockKind(kind: String) = when (kind) { "shah" -> "domba atau kambing"; "bintMakhad" -> "bint makhad (unta betina 1 tahun)"; "bintLabun" -> "bint labun (unta betina 2 tahun)"; "hiqqah" -> "hiqqah (unta betina 3 tahun)"; "jadhaah" -> "jadha'ah (unta betina 4 tahun)"; "tabi" -> "tabi' (anak sapi 1 tahun)"; "musinnah" -> "musinnah (sapi 2 tahun)"; else -> kind }
    override val cropsWeight = "Berat hasil panen"
    override val irrigation = "Pengairan"
    override val irrRain = "Tanpa biaya (hujan, mata air)"
    override val irrIrrigated = "Dengan biaya (pompa, air beli)"
    override val irrMixed = "Separuh-separuh"
    override val cropsDue = "Zakat hasil panen"
    override fun cropsNisab(kg: String) = "Nisab: sekitar $kg kg"
    override val zkRate = "Kadar"
    override val rikazValue = "Nilai harta karun (rikaz)"
    override val mineralValue = "Nilai barang tambang yang diambil"
    override val mineralsDue = "Zakat barang tambang dan harta karun"
    override val obSkip = "Lewati"
    override val obNext = "Lanjut"
    override val obStart = "Mulai"
    override val obLocationTitle = "Di mana Anda?"
    override val obLocationBody = "Lokasi Anda diperlukan untuk menghitung waktu salat dan arah kiblat dengan tepat. Lokasi tetap di perangkat Anda dan tidak pernah dikirim ke server."
    override val obHelloTitle = "Assalamu’alaikum"
    override val obHelloBody = "Selamat datang di Mizan. Mari kita siapkan bersama dalam beberapa langkah singkat, dimulai dari bahasa Anda."
    override val obTodayTimes = "Waktu salat hari ini"
    override val obAdhanTitle = "Dengarkan azan"
    override val obAdhanBody = "Pengingat setiap kali waktu salat tiba, dengan suara yang Anda sukai."
    override val obMoreVoices = "Suara lainnya ada di Setelan, bagian Azan & pengingat."
    override val obStyleTitle = "Gaya Anda"
    override val obStyleBody = "Pilih tampilan Mizan. Layar langsung berubah saat Anda mengetuk."
    override val obTryTitle = "Cobalah"
    override val obTryBody = "Ketuk butir tasbih tiga kali, ucapkan “Subhanallah” di setiap ketukan."
    override val obTryDone = "Bagus! Tasbih lengkap menanti Anda di Fitur."
    override val obBead = "Butir tasbih"
    override val obDoneTitle = "Semua siap"
    override val obDoneBody = "Semua sudah tersimpan. Anda bisa mengubahnya atau membuka panduan aplikasi dari Setelan kapan saja."
    override val obCity = "Kota"
    override val obNotSet = "Belum diatur"
    override val obOn = "Aktif"
    override val obOff = "Mati"
    override fun obStep(n: Int, total: Int) = "Langkah $n dari $total"
    override val locationNeeded = "Tentukan lokasi Anda untuk melihat waktu salat yang tepat di kota Anda"
    override val appGuide = "Panduan aplikasi"
    override val appGuideSub = "Tur singkat tentang apa saja yang bisa dilakukan Mizan"
    override fun guideProgress(done: Int, total: Int) = "Dicoba $done dari $total"
    override val guideTry = "Coba"
    override val guideTried = "Sudah dicoba"
    override val guideNew = "Baru"
    override val guideWhatsNew = "Yang baru di Mizan"
    override val guideSecWorship = "Ibadah"
    override val guideSecQuran = "Al-Qur'an"
    override val guideSecTools = "Zikir & alat"
    override val guideSecMore = "Lainnya"
    override val guideGotIt = "Mengerti"
    override val guideEndDesc = "Pengingat lembut beberapa menit sebelum waktu salat berakhir"
    override val guideMushafTitle = "Mushaf Madinah"
    override val guideMushafDesc = "Halaman Mushaf seperti cetakannya, dengan warna halaman dan tampilan 3D"
    override val guidePageDesc = "Pilih halaman di tab Halaman dan lihat Mushaf membalik ke sana"
    override val guideTafsirDesc = "Tafsir dan terjemahan makna dalam banyak bahasa, diunduh sekali dan bisa dipakai tanpa internet"
    override val guideKhatmaTitle = "Khataman & wirid harian"
    override val guideKhatmaDesc = "Rencana khataman membagi Al-Qur'an menjadi bacaan harian dan memantau konsistensi Anda"
    override val guideMemorizeTitle = "Mode hafalan"
    override val guideMemorizeDesc = "Ayat disembunyikan agar Anda membaca dari hafalan, lalu sentuh ayat untuk memeriksanya"
    override val guideNotesDesc = "Tulis renungan Anda atas sebuah ayat dengan warna pilihan, dan buka lagi kapan saja"
    override val guideHadithTitle = "Hadis hari ini"
    override val guideHadithDesc = "Satu hadis sahih setiap hari beserta penjelasan dan faedahnya"
    override val guideCalcTitle = "Zakat, waris & kalkulator"
    override val guideCalcDesc = "Zakat segala jenis, waris, fidyah dan kafarat, setiap hukum dengan dalilnya"
    override val guideWidgetsTitle = "Widget layar utama"
    override val guideWidgetsDesc = "Salat berikutnya, jadwal hari ini, zikir sesuai waktu dan ayat hari ini di layar Anda"
    override val guideWidgetsIosTitle = "Widget, Layar Terkunci & Watch"
    override val guideWidgetsIosDesc = "Widget untuk Layar Utama dan Layar Terkunci, hitung mundur salat di Aktivitas Langsung, dan Mizan di Apple Watch"
    override val guideSpotlightTitle = "Cari dari pencarian iPhone"
    override val guideSpotlightDesc = "Ketik nama surah atau ayat di pencarian iPhone dan buka langsung di Mizan"
    override val guideShortcutsTitle = "Pintasan ikon aplikasi"
    override val guideShortcutsDesc = "Tekan lama ikon Mizan untuk langsung ke kiblat, tasbih, atau lanjut membaca"
    override val guideBackupDesc = "Simpan salinan pengaturan, khataman, dan ayat tersimpan Anda. Mizan juga dicadangkan otomatis ke akun Google Anda"
    override val guideBackupIosDesc = "Simpan salinan pengaturan, khataman, dan ayat tersimpan Anda, lalu selaraskan di semua perangkat dengan iCloud"
    override val guideShareTitle = "Bagikan ayat sebagai story"
    override val guideShareDesc = "Gambar elegan ukuran story untuk ayat apa pun, beserta maknanya dalam bahasa Anda"
    override val guideWidgetSteps = listOf("Tekan lama area kosong di layar utama", "Ketuk Widget", "Cari Mizan dan seret widget ke tempatnya")
    override val guideWidgetIosSteps = listOf("Sentuh dan tahan Layar Utama sampai ikon bergoyang", "Ketuk Edit › Tambah Widget dan cari Mizan", "Untuk Layar Terkunci: sentuh dan tahan, ketuk Sesuaikan, lalu tambahkan widget Mizan")
    override val guideSpotlightSteps = listOf("Geser ke bawah dari tengah Layar Utama", "Ketik nama surah atau ayat, misalnya Al-Kahfi", "Ketuk hasilnya untuk membukanya langsung di Mizan")
    override val guideShortcutSteps = listOf("Tekan lama ikon Mizan", "Pilih pintasan: lanjut membaca, kiblat, atau tasbih", "Atau seret pintasan ke layar utama agar cukup sekali ketuk")
    override val guideShareSteps = listOf("Buka surah mana pun dan sentuh sebuah ayat", "Ketuk Bagikan, lalu pilih Gambar", "Pilih warna dan makna, lalu bagikan ke story Anda")
    override val quranSources = "Teks Al-Qur'an (rasm Utsmani) dari Proyek Tanzil (tanzil.net). Tafsir Al-Muyassar (Kompleks Raja Fahd), Tafsir Jalalain, dan terjemahan makna dari tanzil.net/trans. Fon Al-Qur'an: Amiri Quran, berlisensi SIL Open Font License. Murotal: EveryAyah.com."

    // ---------- Settings ----------
    override val settingsTitle = "Setelan"
    override val appearance = "Tampilan"
    override val themeAuto = "Otomatis"
    override val themeLight = "Terang"
    override val themeDark = "Gelap"
    override val appColor = "Warna aplikasi"
    override val accentNames = listOf("Zamrud", "Toska", "Biru", "Ungu", "Merah muda", "Marun", "Oranye", "Madu", "Cokelat", "Grafit")
    override val language = "Bahasa"
    override val deviceLanguage = "Bahasa perangkat"
    override val use24h = "Format 24 jam"
    override val use24hDesc = "Tampilkan waktu dalam format 24 jam"
    override val exactAlarm = "Pengingat tepat waktu"
    override val exactAlarmDesc = "Izinkan alarm presisi agar pengingat azan berbunyi tepat waktu"
    override val about = "Tentang"
    override val aboutName = "Mizan — Alat bantu Muslim"
    override val adhkarNow = "Sekarang"
    override val dhikrEvidence = "Dalil"
    override val dhikrSource = "Sumber"
    override val dhikrGrade = "Derajat hadis"
    override val dhikrNarrator = "Perawi"
    override val dhikrVirtue = "Keutamaan"
    override val dhikrQuranRef = "Dari Al-Qur’an"
    override val dhikrDone = "Anda telah menyelesaikan zikir ini. Semoga Allah menerimanya"
    override val dhikrTapHint = "Ketuk zikir untuk menghitung, dan “Dalil” untuk melihat sumber dan derajatnya"
    override fun dhikrTimes(n: Int) = Template.format("{n, plural, other {# kali}}", mapOf("n" to n), "id")
    override fun dhikrItems(n: Int) = Template.format("{n, plural, other {# zikir}}", mapOf("n" to n), "id")
    // ---------- ركن الأطفال ----------
    override val kidsSurahs = "Surah pendek"
    override val kidsSurahsSub = "Baca, dengarkan, dan tirukan sang qari"
    override val kidsNames = "Asmaul Husna"
    override val kidsNamesSub = "Geser untuk mengenal setiap nama, beserta ayat yang memuatnya"
    override val kidsDuas = "Doa sehari-hari"
    override val kidsDuasSub = "Doa pendek untuk makan, tidur, keluar rumah, dan lainnya"
    override val kidsStars = "Papan bintang"
    override val kidsStarsSub = "Orang tua mengetuk surah setelah anak menghafalnya"
    override fun kidsStarCount(n: Int) = Template.format("{n, plural, other {# bintang}}", mapOf("n" to n), "id")
    override val kidsMarkMemorized = "Sudah hafal? Beri bintang"
    override val kidsMemorized = "Sudah hafal"
    override val kidsRepeatAfterMe = "Tirukan aku"
    override val kidsListen = "Dengarkan…"
    override val kidsYourTurn = "Giliranmu! Ucapkan ayatnya"
    override val kidsWellDone = "Hebat! Masya Allah"
    override val kidsTapAyah = "Ketuk ayat untuk mulai dari situ"
    override val kidsPrevName = "Nama sebelumnya"
    override val kidsNextName = "Nama berikutnya"
    override val moreLanguages = "Unduh bahasa lain"
    override val langPackHint = "Bahasa diunduh dari situs Mizan beserta terjemahan Al-Qur’annya, lalu dapat dipakai tanpa internet."
    override val update = "Perbarui"
    override fun version(v: String) = "Versi $v"
    override val aboutText = "Aplikasi gratis berisi fitur yang dibutuhkan Muslim setiap hari: zakat, waris, jadwal salat, kiblat, tanggal Hijriah, dan tasbih. " +
        "Hukum mengikuti pendapat jumhur fukaha, jadwal salat menggunakan rumus astronomi, dan tanggal mengikuti kalender Ummul Qura."
    override val privacy = "Privasi"
    override val privacyText = "Aplikasi tidak mengumpulkan data pribadi apa pun dan hanya menggunakan internet saat Anda memintanya: untuk memutar murotal serta mengunduh tafsir, paket bahasa, dan rekaman azan yang Anda pilih. Lokasi Anda hanya digunakan di perangkat Anda untuk menghitung waktu salat dan kiblat, dan pengaturan serta angka Anda tetap di perangkat Anda."
    override val disclaimer = "Hasil bersifat panduan. Untuk persoalan agama pribadi Anda, rujuklah kepada ulama yang berkompeten dan lembaga resmi."
    override val backupTitle = "Cadangan & Sinkronisasi"
    override val backupSave = "Simpan cadangan"
    override val backupSaveSub = "Berkas berisi pengaturan, ayat tersimpan, khataman, dan tasbih Anda"
    override val backupRestore = "Pulihkan dari cadangan"
    override val backupRestoreSub = "Dari berkas yang disimpan Mizan di perangkat ini atau perangkat lain"
    override val backupConfirmTitle = "Pulihkan cadangan ini?"
    override fun backupConfirmBody(date: String) = "Cadangan dari $date akan menggantikan data saat ini di perangkat ini."
    override val backupRestoreAction = "Pulihkan"
    override val backupSaved = "Cadangan disimpan"
    override val backupSaveFailed = "Tidak dapat menyimpan cadangan"
    override val backupRestored = "Data Anda telah dipulihkan"
    override val backupRestoreFailed = "Tidak dapat memulihkan cadangan. Coba lagi."
    override val backupReadFailed = "Tidak dapat membuka berkas"
    override val backupInvalid = "Berkas ini bukan cadangan Mizan"
    override val backupTooNew = "Cadangan ini berasal dari versi Mizan yang lebih baru. Perbarui aplikasi lalu coba lagi."
    override val backupAutoNote = "Android juga mencadangkan pengaturan Mizan ke akun Google Anda secara otomatis, dan memulihkannya saat Anda memasang aplikasi di ponsel baru dengan akun yang sama."
    override val backupPrivacyNote = "Cadangan adalah berkas milik Anda sendiri: tidak berisi kata sandi dan tidak pernah dikirim ke server kami."
    override val icloudSync = "Sinkronkan dengan iCloud"
    override val icloudSyncSub = "Data yang sama di perangkat Anda yang masuk dengan Akun Apple yang sama"
    override fun icloudLastSync(time: String) = "Terakhir disinkronkan: $time"
    override val icloudUnavailable = "Tidak dapat terhubung ke iCloud"
    override val icloudOfferTitle = "Ada data dari perangkat lain di iCloud"
    override fun icloudOfferBody(date: String) = "Disimpan pada $date. Pulihkan data ini sebagai pengganti data perangkat ini, atau pertahankan data perangkat ini dan simpan ke iCloud?"
    override val icloudKeepLocal = "Pertahankan data perangkat ini"
    // ---------- المتجر والمشاركة والأذونات ----------
    override val rateApp = "Beri rating Mizan"
    override val rateAppSub = "Ulasan Anda membantu orang lain menemukan aplikasi ini"
    override val shareApp = "Bagikan Mizan"
    override val shareAppSub = "Kirim aplikasi ini ke keluarga dan teman"
    override fun shareAppText(link: String) = "Mizan: waktu salat, kiblat, Al-Qur'an, zakat, dan waris dalam satu aplikasi gratis tanpa iklan\n$link"
    override val licenses = "Sumber dan lisensi"
    override val licensesSub = "Teks Al-Qur'an, tafsir, murattal, rekaman azan, dan font"
    override val openSettings = "Buka Pengaturan"
    override val locationOffTitle = "Akses lokasi nonaktif"
    override val locationOffBody = "Mizan tidak diizinkan menggunakan lokasi Anda. Anda dapat mengizinkannya di Pengaturan, atau memilih kota dari daftar."
    override val notifyOffTitle = "Notifikasi nonaktif"
    override val notifyOffBody = "Mizan tidak diizinkan mengirim notifikasi, sehingga pengingat azan tidak dapat sampai. Anda dapat mengizinkannya di Pengaturan."
    override val clear = "Hapus"
    override val close = "Tutup"
    // ---------- iPhone: Lock Screen and Dynamic Island ----------
    override val liveCountdown = "Hitung mundur langsung di Layar Terkunci"
    override val liveCountdownDesc = "Saat Anda keluar dari Mizan kurang dari 3 jam sebelum salat, hitung mundurnya tampil di Layar Terkunci dan Dynamic Island."
    override val liveActivitiesOff = "Aktivitas Langsung dimatikan untuk Mizan. Nyalakan di Pengaturan › Mizan."
}
