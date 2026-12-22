package com.osatks.mizan.i18n

import com.osatks.mizan.i18n.pack.Template
import com.osatks.mizan.core.InhNote
import com.osatks.mizan.core.ShareType

/** Русские формы числа: 1, 21… → one; 2–4, 22–24… → few; остальные (0, 5–20, 11–14…) → many */
private fun ruPlural(n: Long, one: String, few: String, many: String): String {
    val m10 = n % 10
    val m100 = n % 100
    val w = when {
        m10 == 1L && m100 != 11L -> one
        m10 in 2L..4L && m100 !in 12L..14L -> few
        else -> many
    }
    return "$n $w"
}

/** Родительный падеж месяцев для полных дат: «15 октября 2026 г.» */
private val ruGregMonthsGen = listOf(
    "января", "февраля", "марта", "апреля", "мая", "июня",
    "июля", "августа", "сентября", "октября", "ноября", "декабря"
)
private val ruHijriMonthsGen = listOf(
    "Мухаррама", "Сафара", "Раби аль-авваля", "Раби ас-сани", "Джумада аль-уля", "Джумада аль-ахира",
    "Раджаба", "Шаабана", "Рамадана", "Шавваля", "Зуль-када", "Зуль-хиджа"
)

object Ru : Strings {
    // ---------- General ----------
    override val appName = "Мизан"
    override val appTagline = "Инструменты мусульманина"
    override val tabHome = "Главная"
    override val tabPrayer = "Намаз"
    override val tabQibla = "Кибла"
    override val tabTasbih = "Тасбих"
    override val tabSettings = "Настройки"
    override val back = "Назад"
    override val share = "Поделиться"
    override val shareSignature = "— приложение «Мизан»"
    override val today = "Сегодня"
    override val tomorrow = "Завтра"
    override fun inDays(n: Long) = "через " + ruPlural(n, "день", "дня", "дней")
    override fun daysCount(n: Long) = ruPlural(n, "день", "дня", "дней")
    override val decrease = "Уменьшить"
    override val increase = "Увеличить"
    override val noLimit = "Без лимита"
    override val noResults = "Ничего не найдено"
    override val unitGram = "г"
    override val unitKg = "кг"
    override val unitKm = "км"
    override val am = "AM"
    override val pm = "PM"

    // ---------- Calendar ----------
    override val hijriMonths = listOf(
        "Мухаррам", "Сафар", "Раби аль-авваль", "Раби ас-сани", "Джумада аль-уля", "Джумада аль-ахира",
        "Раджаб", "Шаабан", "Рамадан", "Шавваль", "Зуль-када", "Зуль-хиджа"
    )
    override val gregMonths = listOf(
        "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
        "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    )
    override val weekdays = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
    override val weekdaysShort = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
    override fun hijriDate(d: Int, m: Int, y: Int) = "$d ${ruHijriMonthsGen[m - 1]} $y г. х."
    override fun gregDate(d: Int, m: Int, y: Int) = "$d ${ruGregMonthsGen[m - 1]} $y г."
    override fun hijriMonthTitle(m: Int, y: Int) = "${hijriMonths[m - 1]} $y г. х."
    override val hijriYearSuffix = "г. х."
    override val gregYearSuffix = "г."
    override val dayLabel = "День"
    override val monthLabel = "Месяц"
    override val yearLabel = "Год"

    // ---------- Home ----------
    override val tools = mapOf(
        "zakat" to Named("Калькулятор закята", "Деньги, золото и акции с учётом нисаба"),
        "inheritance" to Named("Калькулятор наследства", "Раздел наследства по правилам фараида"),
        "prayer" to Named("Время намаза", "Уведомления об азане и обратный отсчёт"),
        "qibla" to Named("Направление киблы", "Компас на датчиках вашего телефона"),
        "hijri" to Named("Дата по хиджре", "Перевод дат, календарь Умм аль-Кура"),
        "events" to Named("Исламские даты", "Рамадан, оба байрама и день Арафа"),
        "tasbih" to Named("Тасбих", "Счётчик зикров с готовыми формулами"),
        "adhkar" to Named("Азкары", "«Крепость мусульманина» и ежедневные азкары с доказательствами"),
        "fitr" to Named("Закят аль-Фитр", "Мерой саа или деньгами"),
        "age" to Named("Калькулятор возраста", "В годах по хиджре и григорианских"),
        "fidya" to Named("Фидья и каффара", "Пропущенный пост и нарушенные клятвы"),
        "mosques" to Named("Мечети поблизости", "Ближайшие мечети и маршрут к ним"),
        "fasting" to Named("Учёт поста", "Рамадан, возмещение и добровольный пост"),
        "prayerlog" to Named("Дневник намаза", "Пять намазов и возмещение пропущенных"),
        "kids" to Named("Детский уголок", "Короткие суры, имена Аллаха, мольбы и звёзды"),
    )
    override val toolKeywords = mapOf(
        "zakat" to "закят закат зякят закях садака милостыня богатство золото серебро нисаб деньги сбережения акции имущество",
        "inheritance" to "наследство наследование наследники фараид фараиз мирас завещание доли раздел",
        "prayer" to "намаз молитва салят салат азан фаджр зухр аср магриб иша время расписание",
        "qibla" to "кибла кыйбла кааба мекка компас направление",
        "hijri" to "календарь дата хиджра хиджри исламский перевод конвертер умм аль-кура",
        "events" to "рамадан рамазан ураза курбан байрам праздник арафа ашура кадр",
        "tasbih" to "зикр зикры азкары чётки четки счётчик счетчик тасбих",
        "adhkar" to "азкары зикр дуа мольба крепость мусульманина утро вечер сон рамадан",
        "fitr" to "фитр фитра закят садака ураза байрам саа",
        "age" to "возраст день рождения годы лет",
        "fidya" to "фидья фидия каффара каффарат искупление клятва пост кормление",
        "mosques" to "мечеть мечети масджид джума рядом поблизости карта маршрут",
        "fasting" to "пост ураза саум рамадан рамазан каза возмещение сунна добровольный сухур ифтар арафа ашура шавваль белые дни понедельник четверг",
        "prayerlog" to "дневник намаз учёт отметить трекер каза возмещение пропущенный джамаат освобождение подряд молитва",
        "kids" to "дети детей ребёнок ребенок заучивание хифз джуз амма короткие суры имена аллаха асма мольбы дуа звёзды звезды",
    )
    override val toolsTitle = "Инструменты"
    override fun nextPrayerIn(city: String) = "Следующий намаз · $city"
    override val searchHint = "Поиск инструментов, городов, зикров…"

    // ---------- Search ----------
    override val searchTitle = "Поиск"
    override val searchToolsGroup = "Инструменты"
    override val searchCitiesGroup = "Города"
    override val searchPrayersGroup = "Время намазов сегодня"
    override val searchEventsGroup = "Даты"
    override val searchDhikrGroup = "Зикры"
    override val searchSettingsGroup = "Настройки"
    override val searchEmpty = "Ищите инструменты, города, зикры, даты и настройки"
    override val setAsMyCity = "Использовать для времени намаза"
    override fun searchNoResults(q: String) = "По запросу «${q}» ничего не найдено"

    // ---------- Prayer ----------
    override val prayers = mapOf(
        "fajr" to "Фаджр", "sunrise" to "Восход", "dhuhr" to "Зухр",
        "asr" to "Аср", "maghrib" to "Магриб", "isha" to "Иша"
    )
    override val prayerTitle = "Время намаза"
    override fun nextPrayerLabel(name: String) = "Следующий намаз: $name"
    override fun atTime(time: String) = "в $time"
    override val prevDay = "Предыдущий день"
    override val nextDay = "Следующий день"
    override val monthTable = "Расписание на месяц"
    override val hideMonthTable = "Скрыть расписание"
    override fun monthTableTitle(m: Int, y: Int) = "Расписание на ${gregMonths[m - 1].lowercase()} $y г."
    override val colDay = "День"
    override val locationAndMethod = "Местоположение и расчёт"
    override val useMyLocation = "Использовать моё местоположение"
    override val locating = "Определяем местоположение…"
    override val orPickCity = "Или выберите город"
    override val pickCity = "Выберите город"
    override val searchCity = "Поиск города"
    override val myLocation = "Моё местоположение"
    override val calcMethod = "Метод расчёта"
    override val methods = mapOf(
        "makkah" to "Умм аль-Кура (Саудовская Аравия)",
        "mwl" to "Лига исламского мира",
        "egypt" to "Египетское управление геодезии",
        "dubai" to "ОАЭ (Дубай)",
        "kuwait" to "Кувейт",
        "qatar" to "Катар",
        "jordan" to "Иордания",
        "palestine" to "Палестина (Дар аль-Ифта)",
        "lebanon" to "Ливан (Дар аль-Фатва)",
        "syria" to "Сирия",
        "libya" to "Ливия",
        "bahrain" to "Бахрейн",
        "brunei" to "Бруней",
        "azerbaijan" to "Управление мусульман Кавказа (Азербайджан)",
        "uzbekistan" to "Управление мусульман Узбекистана",
        "kazakhstan" to "Духовное управление мусульман Казахстана",
        "tatarstan" to "Духовное управление мусульман Татарстана",
        "uk" to "Единое расписание Лондона (Великобритания)",
        "paris" to "Большая мечеть Парижа",
        "europe" to "Единый европейский метод (Стамбул 2021)",
        "bosnia" to "Исламская община Боснии и Герцеговины",
        "morocco" to "Марокко",
        "algeria" to "Алжир",
        "tunisia" to "Тунис",
        "karachi" to "Университет исламских наук, Карачи",
        "turkey" to "Diyanet (Турция)",
        "tehran" to "Институт геофизики Тегеранского университета",
        "indonesia" to "Министерство по делам религий (Индонезия)",
        "malaysia" to "JAKIM (Малайзия)",
        "singapore" to "MUIS (Сингапур)",
        "russia" to "Духовное управление мусульман России",
        "isna" to "Северная Америка (ISNA)",
        "france" to "Союз исламских организаций Франции",
    )
    override val asrMethod = "Расчёт времени Асра"
    override val asrStandard = "Большинство (шафииты, маликиты, ханбалиты)"
    override val asrHanafi = "Ханафитский"
    override val latLng = "Широта / долгота"
    override val adhanAlert = "Уведомление об азане"
    override val adhanAlertDesc = "Уведомление при наступлении времени каждого намаза"
    override val timesMayDiffer = "Время может отличаться на минуту-две от официального расписания вашей страны."
    override fun endsAt(t: String) = "До $t"
    override fun iqamaAt(t: String) = "Икама $t"
    override val iqamaTitle = "Время икамы"
    override val iqamaDesc = "Минуты между азаном и икамой в вашей мечети; 0 скрывает её."
    override val prayerEndsNote = "Время фаджра заканчивается с восходом солнца, зухра — с наступлением асра, асра — с закатом (откладывать его до пожелтения солнца нежелательно), магриба — с исчезновением красной вечерней зари; избранное время иши заканчивается в полночь, а вынужденное длится до фаджра."
    override val locationFound = "Местоположение определено ✓"
    override val locationFailed = "Не удалось определить местоположение. Убедитесь, что геолокация включена."
    override val locationDenied = "Доступ к местоположению не предоставлен. Выберите город из списка."
    override val cities = mapOf(
        "makkah" to "Мекка", "madinah" to "Медина", "riyadh" to "Эр-Рияд", "jeddah" to "Джидда",
        "dammam" to "Даммам", "abha" to "Абха", "dubai" to "Дубай", "abudhabi" to "Абу-Даби", "sharjah" to "Шарджа",
        "kuwait" to "Эль-Кувейт", "doha" to "Доха", "manama" to "Манама", "muscat" to "Маскат",
        "cairo" to "Каир", "alexandria" to "Александрия", "aswan" to "Асуан", "amman" to "Амман",
        "jerusalem" to "Иерусалим (аль-Кудс)", "gaza" to "Газа", "beirut" to "Бейрут", "damascus" to "Дамаск", "aleppo" to "Алеппо",
        "baghdad" to "Багдад", "basra" to "Басра", "erbil" to "Эрбиль", "sanaa" to "Сана", "aden" to "Аден",
        "khartoum" to "Хартум", "tripoli" to "Триполи", "benghazi" to "Бенгази", "tunis" to "Тунис",
        "algiers" to "Алжир", "oran" to "Оран", "rabat" to "Рабат", "casablanca" to "Касабланка",
        "marrakesh" to "Марракеш", "nouakchott" to "Нуакшот", "mogadishu" to "Могадишо", "djibouti" to "Джибути",
        "istanbul" to "Стамбул", "ankara" to "Анкара", "karachi" to "Карачи", "lahore" to "Лахор",
        "islamabad" to "Исламабад", "delhi" to "Дели", "mumbai" to "Мумбаи", "hyderabad" to "Хайдарабад",
        "dhaka" to "Дакка", "chittagong" to "Читтагонг", "kabul" to "Кабул", "tehran" to "Тегеран", "mashhad" to "Мешхед",
        "tashkent" to "Ташкент", "baku" to "Баку", "almaty" to "Алматы", "moscow" to "Москва", "kazan" to "Казань",
        "grozny" to "Грозный", "kualalumpur" to "Куала-Лумпур", "penang" to "Пинанг", "singapore" to "Сингапур",
        "brunei" to "Бандар-Сери-Бегаван", "jakarta" to "Джакарта", "surabaya" to "Сурабая", "bandung" to "Бандунг",
        "medan" to "Медан", "makassar" to "Макасар", "lagos" to "Лагос", "kano" to "Кано", "dakar" to "Дакар",
        "sarajevo" to "Сараево", "london" to "Лондон", "birmingham" to "Бирмингем", "paris" to "Париж",
        "marseille" to "Марсель", "lyon" to "Лион", "brussels" to "Брюссель", "amsterdam" to "Амстердам",
        "berlin" to "Берлин", "hamburg" to "Гамбург", "cologne" to "Кёльн", "munich" to "Мюнхен",
        "vienna" to "Вена", "stockholm" to "Стокгольм", "newyork" to "Нью-Йорк", "chicago" to "Чикаго",
        "losangeles" to "Лос-Анджелес", "toronto" to "Торонто", "montreal" to "Монреаль", "sydney" to "Сидней",
    )
    override val palestine = "Палестина"

    // ---------- Notifications ----------
    override val channelName = "Время намаза"
    override val channelDesc = "Уведомление при наступлении времени каждого намаза"
    override fun prayerNowTitle(prayer: String) = "Наступило время намаза $prayer"
    override fun prayerNowText(city: String) = "$city — спешите на намаз"
    // ---------- Adhan & alerts ----------
    override val adhanSettings = "Азан и оповещения"
    override val adhanSettingsSub = "Муэдзин, оповещение для каждой молитвы и вибрация"
    override val alertPerPrayer = "Оповещение для каждой молитвы"
    override val alertModeAdhan = "Азан"
    override val alertModeVibrate = "Только вибрация"
    override val alertModeSilent = "Беззвучное уведомление"
    override val alertModeOff = "Без оповещения"
    override val alertModesHint = "«Азан» воспроизводит азан полностью, «Только вибрация» вибрирует без звука, «Беззвучное уведомление» показывает уведомление без звука, а «Без оповещения» ничего не присылает для этой молитвы."
    override val endAlertTitle = "Перед окончанием времени"
    override val endAlertHint = "Мягкое напоминание обычным звуком уведомления незадолго до окончания времени намаза. Время окончания — то же, что на странице времени намазов: фаджр — с восходом солнца, зухр — с наступлением асра, аср — с закатом, магриб — с исчезновением вечерней зари, иша — в полночь."
    override val endAlertBefore = "За сколько минут до конца"
    override fun endAlertNotice(prayer: String, n: Int) = "До конца времени намаза $prayer осталось ${ruPlural(n.toLong(), "минута", "минуты", "минут")}"
    override fun endAlertBody(t: String) = "Время заканчивается в $t — ещё есть время совершить намаз."
    override val muezzinTitle = "Муэдзин"
    override val fajrAdhanTitle = "Азан на Фаджр"
    override val fajrAdhanHint = "В азан на Фаджр добавляется «Ас-саляту хайрун мина-н-наум» (молитва лучше сна)."
    override val fajrSameAsOthers = "Как для остальных молитв"
    override val muezzinNames = mapOf(
        "asim" to "Асим Джавед",
        "klcc" to "Мечеть KLCC, Куала-Лумпур",
        "mirza" to "Моаззам-бег Мирза, Ахмадабад",
        "adam" to "Адам (Викисклад)",
        "kalkan_fajr" to "Фаджр — Калкан, Турция",
        "madinah" to "Мечеть Пророка, Медина",
        "andrewler" to "Andrewler (Викисклад)",
        "aaqib" to "Акиб Азиз",
        "fouad" to "Фуад Адан",
        "fouad_fajr" to "Фаджр — Фуад Адан",
        "kas_fajr" to "Фаджр — Каш, Турция",
        "malmo_fajr" to "Фаджр — Бесим Аземи, Мальмё",
        "shalqar" to "Мечеть Шалкара, Казахстан",
    )
    override val playAdhan = "Слушать азан"
    override val stopAdhan = "Остановить"
    override val vibrationTitle = "Вибрация"
    override val vibeNames = mapOf("short" to "Короткая", "double" to "Двойная", "triple" to "Тройная", "long" to "Длинная", "heartbeat" to "Сердцебиение", "pulse" to "3 импульса", "wave" to "Волна", "rise" to "Нарастающая", "gentle" to "Мягкая", "strong" to "Сильная", "knock" to "Стук", "rapid" to "Частая")
    override val tryVibration = "Проверить вибрацию"
    override val adhanStopHint = "Чтобы остановить азан, нажмите «Остановить» в уведомлении или кнопку громкости. Если телефон в беззвучном режиме или на вибрации, оповещение следует этому режиму."
    override val adhanIosNote = "iPhone ограничивает звук уведомления 30 секундами, поэтому в уведомлении звучит начало азана, а полностью азан звучит, если Мизан открыт во время молитвы. Уведомления вибрируют по шаблону самого iPhone (Настройки › Звуки, тактильные сигналы); шаблоны здесь ощущаются, когда Мизан открыт."
    override val recordingSources = "Источники записей"

    // ---------- Qibla ----------
    override val qiblaTitle = "Направление киблы"
    override val noCompass = "В вашем устройстве нет компаса. Направьте его вручную по углу ниже."
    override val facingQibla = "✓ Вы повёрнуты к кибле"
    override fun turnRight(deg: Int) = "Поверните телефон вправо на ${deg}°"
    override fun turnLeft(deg: Int) = "Поверните телефон влево на ${deg}°"
    override val qiblaAngle = "Угол киблы от истинного севера"
    override fun towards(dir: String) = "Направление: $dir"
    override val directions = listOf("север", "северо-восток", "восток", "юго-восток", "юг", "юго-запад", "запад", "северо-запад")
    override val location = "Местоположение"
    override val distanceToKaaba = "Расстояние до Каабы"
    override val phoneHeading = "Направление телефона"
    override val compassLowAccuracy = "Низкая точность компаса: поводите телефоном восьмёркой для калибровки, вдали от металла и электроники."
    override val qiblaTip = "Чтобы сменить местоположение, откройте страницу «Время намаза». Для точности держите телефон горизонтально и вдали от металла."

    // ---------- Nearby mosques ----------
    override val mosquesTitle = "Мечети поблизости"
    override val mosquesSubtitle = "Ближайшие к вам мечети"
    override val mosque = "Мечеть"
    override val unitM = "м"
    override val mosquesLoading = "Ищем мечети поблизости…"
    override val mosquesEmpty = "Мечети поблизости не найдены"
    override val mosquesEmptyHint = "Возможно, мечети вашего района ещё не отмечены на карте. Попробуйте поискать в приложении карт."
    override val mosquesError = "Не удалось загрузить мечети"
    override val mosquesErrorHint = "Проверьте подключение к интернету и попробуйте снова."
    override val mosquesLocationFailed = "Не удалось определить ваше местоположение. Убедитесь, что геолокация включена, и попробуйте снова."
    override val mosquesNeedLocation = "Разрешите Мизану использовать ваше местоположение, чтобы увидеть мечети поблизости, или выберите город на странице «Время намаза»."
    override fun mosquesNearSaved(place: String) = "Показаны мечети рядом с местом «${place}», сохранённым в приложении."
    override val openInMaps = "Искать на карте"
    override val mosqueDirections = "Маршрут до мечети"
    override val appleMaps = "Apple Карты"
    override val googleMaps = "Google Карты"
    override val osmAttribution = "© участники OpenStreetMap"
    override val mosquesPrivacyOsm = "Для поиска ваше примерное местоположение (с точностью около 100 м) отправляется в сервис OpenStreetMap без каких-либо данных о вас или вашем устройстве. Мизан его не сохраняет."
    override val mosquesPrivacyApple = "Для поиска ваше местоположение отправляется в Apple Карты, как в приложении «Карты». Мизан его не сохраняет."
    override val mosquesMap = "Карта мечетей поблизости"

    // ---------- Tasbih ----------
    override val tasbihTitle = "Электронный тасбих"
    override val tasbihSubtitle = "Нажимайте на круг для счёта"
    override val modeFree = "Свободный зикр"
    override val modeAfterPrayer = "После намаза"
    override fun ofGoal(n: Int) = "из $n"
    override val nextDhikr = "Переходите к следующему зикру"
    override val completedHundred = "Да примет Аллах ✓ Вы завершили сотню"
    override fun completedN(n: Int) = "Выполнено: $n ✓"
    override val reset = "Сбросить"
    override val undo = "Отменить"
    override val chooseDhikr = "Выберите зикр"
    override val targetCount = "Цель счёта"
    override val yourStats = "Ваша статистика"
    override val roundsDone = "кругов"
    override val todayCount = "сегодня"
    override val totalCount = "всего"
    override val dhikrLabels = listOf(
        "Субханаллах", "Альхамдулиллях", "Аллаху акбар", "Ля иляха илляллах", "Астагфируллах",
        "Субханаллахи ва бихамдихи", "Субханаллахиль-Азым", "Ля хауля ва ля куввата илля биллях", "Салават Пророку ﷺ",
    )
    override val dhikrMeanings = listOf(
        "Пречист Аллах",
        "Хвала Аллаху",
        "Аллах Велик",
        "Нет божества, кроме Аллаха",
        "Прошу прощения у Аллаха",
        "Пречист Аллах, и хвала Ему",
        "Пречист Аллах Великий",
        "Нет мощи и силы ни у кого, кроме Аллаха",
        "О Аллах, благослови Мухаммада",
    )
    override val tamamMeaning = "Нет божества, кроме одного лишь Аллаха, у Которого нет сотоварища. Ему принадлежит власть, Ему хвала, и Он над всякой вещью мощен."
    override val tapToCount = "Нажмите для счёта"

    // ---------- Zakat ----------
    override val zakatTitle = "Калькулятор закята"
    override val zakatSubtitle = "2,5% от имущества, достигшего нисаба, по истечении лунного года"
    override val partCash = "Наличные и счета"
    override val partReceivables = "Долги к возврату"
    override val partGold = "Золото"
    override val partSilver = "Серебро"
    override val partStocks = "Акции"
    override val partTrade = "Товары"
    override val enterGoldPrice = "Введите цену золота для расчёта нисаба"
    override val enterSilverPrice = "Введите цену серебра для расчёта нисаба"
    override val nisabReached = "✓ Имущество достигло нисаба — закят обязателен"
    override val belowNisab = "Ниже нисаба — закят не обязателен"
    override val enterAssets = "Введите ваше имущество"
    override val zakatDue = "Сумма закята"
    override val totalAssets = "Всё облагаемое имущество"
    override val deductedDebts = "Вычтенные долги"
    override val netBase = "Чистая база закята"
    override val nisabValue = "Размер нисаба"
    override val approxEquals = "Примерно равно"
    override fun goldGrams24(g: String) = "$g г золота 24 карата"
    override val shareResult = "Поделиться результатом"
    override fun zakatShareText(zakat: String, base: String) = "Мой закят: $zakat (облагаемое имущество $base)"
    override val settingsAndPrices = "Настройки и цены"
    override val currency = "Валюта"
    override val nisabBasis = "Нисаб для денег"
    override val nisabGold = "Золото (85 г)"
    override val nisabSilver = "Серебро (595 г)"
    override val goldPrice24 = "Цена 1 г золота 24 карата"
    override val goldPriceHint = "У ювелира или на надёжном сайте цен в вашей стране"
    override val silverPrice = "Цена 1 г серебра (необязательно)"
    override val cashSection = "Наличные и счета"
    override val cashInHand = "Наличные на руках"
    override val bankBalances = "Остатки на счетах и в кошельках"
    override val receivablesField = "Долги, которые вам должны вернуть"
    override val otherMoney = "Другие деньги"
    override val goldSilverSection = "Золото и серебро (в граммах)"
    override fun goldKarat(k: Int) = "Золото " + ruPlural(k.toLong(), "карат", "карата", "карат")
    override val pureSilver = "Чистое серебро"
    override val includeJewelry = "Учитывать носимые украшения (мнение ханафитов, более осторожное)"
    override val jewelryField = "Из них носимые украшения (в пересчёте на 21 карат)"
    override val jewelryHint = "Не учитываются по мнению большинства: на украшения для личного пользования закят не выплачивается"
    override val investSection = "Инвестиции и торговля"
    override val stocksTrade = "Акции для торговли (рыночная стоимость)"
    override val stocksLong = "Долгосрочные акции (облагаемая часть)"
    override val tradeGoods = "Товары для торговли (стоимость запасов)"
    override val deductSection = "Вычеты"
    override val debtsField = "Ваши долги со сроком оплаты в этом году"
    override val debtsHint = "Только платежи, приходящиеся на год закята"
    override val breakdownTitle = "Закят по видам имущества"
    override val zakatNote = "Ваши данные остаются на устройстве. Восемь категорий получателей закята Аллах назвал в суре ат-Тауба (9:60)."

    // ---------- Zakat al-Fitr ----------
    override val fitrTitle = "Закят аль-Фитр"
    override val fitrSubtitle = "Выплачивается до праздничного намаза"
    override val foodAmountDue = "Сколько продуктов отдать"
    override val totalCashValue = "Общая сумма деньгами"
    override fun forPeople(n: Int) = "за " + ruPlural(n.toLong(), "человека", "человек", "человек")
    override val peopleCount = "За скольких человек (включая себя)"
    override val modeFood = "Продукты (саа)"
    override val modeMoney = "Деньгами"
    override val foodType = "Вид продукта"
    override val foods = mapOf(
        "rice" to "Рис", "riceSafe" to "Рис (с запасом)", "wheat" to "Пшеница",
        "dates" to "Финики", "barley" to "Ячмень", "other" to "Другое количество…",
    )
    override fun approxKg(kg: String) = "около $kg кг"
    override val saWeight = "Вес одного саа в кг"
    override val kgPrice = "Цена за кг (необязательно)"
    override val kgPriceHint = "Чтобы оценить стоимость продуктов"
    override val saPerPerson = "Один саа на человека"
    override val approxCost = "Примерная стоимость"
    override val valuePerPerson = "Закят аль-Фитр на человека"
    override val valuePerPersonHint = "Ежегодно объявляется официальным органом вашей страны"
    override val valueNote = "Выплата деньгами — мнение ханафитов; большинство выплачивают продуктами."
    override val fitrTimingNote = "Когда выплачивать: до праздничного намаза. Можно на день-два раньше, но без уважительной причины нельзя откладывать на после намаза. Выдаётся бедным и нуждающимся."

    // ---------- Fidya & Kaffarah ----------
    override val fidyaTitle = "Фидья и каффара"
    override val fidyaSubtitle = "Объём кормления в килограммах и деньгах"
    override val tabFidya = "Фидья"
    override val tabOath = "Клятва"
    override val tabIntercourse = "Близость"
    override val fidyaResult = "Фидья за пропущенный пост"
    override fun fidyaSub(days: Int) = "За " + ruPlural(days.toLong(), "день", "дня", "дней") + " — по бедняку на каждый день"
    override val fidyaNote = "Для тех, кто навсегда не в силах поститься, например пожилых или хронически больных. Можно накормить одного бедняка за все дни или нескольких."
    override val oathResult = "Каффара за нарушенную клятву"
    override fun oathSub(oaths: Int) = if (oaths > 1) ruPlural(oaths.toLong(), "каффара", "каффары", "каффар") + " × 10 бедняков" else "Накормить 10 бедняков"
    override val oathAlternative = "Если не в силах"
    override fun fastDays(n: Int) = "Поститься " + ruPlural(n.toLong(), "день", "дня", "дней")
    override val oathNote = "На выбор: накормить десять бедняков, одеть их или освободить раба; кто не может — постится три дня (сура аль-Маида, 5:89)."
    override val intercourseResult = "Каффара за близость днём в Рамадан"
    override val intercourseSub = "Накормить 60 бедняков, если нет сил поститься"
    override val ifStartToday = "Если начать сегодня, пост закончится"
    override val twoMonthsDuration = "Длительность двух лунных месяцев"
    override val intercourseNote = "По порядку: освободить раба; если невозможно — поститься два месяца подряд; если нет сил — накормить шестьдесят бедняков; а также восполнить день и покаяться."
    override val daysField = "Количество дней"
    override val oathsField = "Количество каффар"
    override val feedMeasure = "Еда на одного бедняка"
    override val muddOption = "Один мудд — около 0,75 кг (маликиты и шафииты)"
    override val halfSaOption = "Половина саа — около 1,5 кг (современные фетвы)"
    override val poorCount = "Бедняков / порций"
    override val approxValue = "Примерная стоимость"

    // ---------- Fasting tracker ----------
    override val fastingTitle = "Пост"
    override val fastingSubtitle = "Рамадан, возмещение и добровольный пост"
    override val fastingNow = "Сегодня вы поститесь"
    override val fastingVoluntaryToday = "Добровольный пост сегодня"
    override val fastingTodayHint = "Включите, если сегодня поститесь: появится отсчёт до конца сухура и до ифтара, а день будет записан."
    override val fastingForbiddenToday = "Сегодня праздник или один из дней ташрика, в которые не постятся."
    override val fastingFasted = "Пост"
    override val fastingMissed = "Пропуск"
    override val fastingUnmarked = "Не отмечено"
    override val fastingRamadanHint = "Коснитесь дня, чтобы отметить пост, ещё раз — пропуск, и ещё раз — снять отметку. Пропущенные дни добавляются к дням возмещения."
    override val fastingQadaTitle = "Возмещение постов (каза)"
    override val fastingQadaOwed = "Дней к возмещению"
    override val fastingMadeUp = "Один день возмещён"
    override val fastingHistory = "История"
    override val fastingNothingYet = "Пока ничего не записано"
    override val fastingLogAdded = "День добавлен"
    override val fastingLogRemoved = "День убран"
    override val fastingLogMadeUp = "День возмещён"
    override val fastingLogMissed = "Пропуск в Рамадан"
    override val fastingSunnahTitle = "Добровольный пост"
    override val fastingUpcoming = "Ближайшие дни"
    override val fastingKinds = mapOf(
        "arafah" to "День Арафа", "tasua" to "Тасуа (9 мухаррама)", "ashura" to "Ашура (10 мухаррама)", "shawwal" to "Шесть дней шавваля", "white" to "Белые дни (13–15)", "monday" to "Понедельник", "thursday" to "Четверг",
    )
    override val fastingLogged = "Записано добровольных постов"
    override fun fastingShawwal(done: Int) = "Шесть дней шавваля: ${done} из 6"
    override val fastingRemind = "Напоминать накануне вечером"
    override fun fastingRemindDesc(time: String) = "Уведомление в ${time} накануне дня добровольного поста"
    override fun fastingRemindTitle(what: String) = "Завтра: ${what}"
    override val fastingRemindBody = "Напоминание о добровольном посте завтра"
    override val fastingChannel = "Напоминания о посте"

    // ---------- Prayer log ----------
    override val plogTitle = "Дневник намаза"
    override val plogSubtitle = "Пять намазов и возмещение"
    override val plogHint = "Коснитесь намаза, когда совершите его; удерживайте, чтобы открыть другие варианты"
    override val plogOnTime = "Вовремя"
    override val plogJamaah = "В джамаате"
    override val plogLate = "После своего времени"
    override val plogMissed = "Пропущен"
    override val plogToQada = "В списке возмещения"
    override val plogExcused = "Освобождение"
    override val plogClear = "Убрать отметку"
    override val plogUnmarked = "Не отмечен"
    override val plogNotYet = "Его время ещё не наступило"
    override val plogOptions = "Варианты отметки"
    override val plogToday = "Намазы сегодня"
    override fun plogOf(done: Int) = "${done} из 5"
    override val plogDayFull = "Полный день"
    override val plogDayExcused = "День освобождения"
    override val plogExcuseDay = "Отметить как день освобождения"
    override val plogExcuseUndo = "Снять освобождение"
    override val plogExcuseDesc = "Например, при хайде или нифасе: намазы этого дня не учитываются, а череда полных дней не прерывается."
    override val plogProgress = "Прогресс"
    override val plogWeek = "Последние 7 дней"
    override val plogPartial = "Часть намазов"
    override val plogRate = "Совершено"
    override val plogStreak = "Полных дней подряд"
    override val plogEmptyTitle = "Начните с одного намаза"
    override val plogEmptyBody = "Коснитесь любого намаза, который вы совершили сегодня. Дневник только ваш: он хранится на устройстве и в вашей резервной копии."
    override val plogProgressEmpty = "Ваши дни появятся здесь после первой отметки."
    override val plogQadaTitle = "Возмещение намазов (каза)"
    override val plogQadaLeft = "Намазов к возмещению"
    override val plogQadaAuto = "Намаз с отметкой «Пропущен» добавляется сюда автоматически."
    override val plogQadaDone = "Один возмещён"
    override fun plogQadaPlan(days: String) = "Если возмещать по одному каждого намаза в день: ${days}"

    // ---------- Hijri converter ----------
    override val hijriTitle = "Дата по хиджре"
    override val hijriSubtitle = "Календарь Умм аль-Кура"
    override val correspondingHijri = "Соответствующая дата по хиджре"
    override val correspondingGreg = "Соответствующая григорианская дата"
    override val enterGregYear = "Введите год от 1882 до 2174"
    override val enterHijriYear = "Введите год хиджры от 1300 до 1600"
    override val gregToHijri = "Григорианский → хиджра"
    override val hijriToGreg = "Хиджра → григорианский"
    override val todayDate = "Сегодняшняя дата"
    override val prevMonth = "Предыдущий месяц"
    override val nextMonth = "Следующий месяц"
    override val calendarHint = "Крупное число — дата по хиджре, мелкое — григорианская. Нажмите на день, чтобы перевести его."
    override val moonNote = "В некоторых странах дата может отличаться на день из-за наблюдения новой луны."

    // ---------- Age ----------
    override val ageTitle = "Калькулятор возраста"
    override val ageSubtitle = "В годах по хиджре и григорианских"
    override val ageGregorian = "Ваш возраст (григорианский)"
    override fun ymd(y: Int, m: Int, d: Int) = "${ruPlural(y.toLong(), "год", "года", "лет")} ${ruPlural(m.toLong(), "месяц", "месяца", "месяцев")} ${ruPlural(d.toLong(), "день", "дня", "дней")}"
    override fun inHijri(age: String) = "По хиджре: $age"
    override val birthGreg = "Дата рождения (григорианская)"
    override val birthHijri = "Дата рождения (по хиджре)"
    override val birthWeekday = "День недели рождения"
    override val nextBirthday = "Следующий день рождения"
    override val birthdayToday = "Сегодня 🎉"
    override val tileDays = "дней"
    override val tileWeeks = "недель"
    override val tileHours = "часов"
    override val yourAge = "Ваш возраст"
    override val birthAfterToday = "Дата рождения позже сегодняшней"
    override val enterBirth = "Введите дату рождения"
    override val birthDate = "Дата рождения"
    override val gregorian = "Григорианский"
    override val hijri = "По хиджре"

    // ---------- Islamic events ----------
    override val eventsTitle = "Исламские даты"
    override val eventsSubtitle = "Обратный отсчёт по календарю Умм аль-Кура"
    override val events = mapOf(
        "ramadan" to Named("Рамадан", "Месяц поста, ночных молитв и чтения Корана."),
        "lastTen" to Named("Последние десять ночей", "Среди них — Ночь Предопределения, которая лучше тысячи месяцев."),
        "eidFitr" to Named("Ураза-байрам", "Закят аль-Фитр выплачивается до праздничного намаза."),
        "shawwal" to Named("Шесть дней Шавваля", "Кто постился в Рамадан, а затем добавил к нему шесть дней Шавваля, тот словно постился всю жизнь (Муслим)."),
        "dhulHijjah" to Named("Первые десять дней Зуль-хиджа", "Лучшие дни этого мира; в них желательны благие дела и такбир."),
        "arafah" to Named("День Арафа", "Пост в этот день искупает прошлый и следующий год для тех, кто не совершает хадж (Муслим)."),
        "eidAdha" to Named("Курбан-байрам", "День жертвоприношения, за ним следуют три дня ташрика."),
        "newYear" to Named("Исламский Новый год", "Начало нового года по хиджре."),
        "ashura" to Named("День Ашура", "Пост в этот день искупает прошлый год (Муслим); желательно поститься и 9-го числа."),
    )
    override val unitDays = "дней"
    override val unitHours = "часов"
    override val unitMinutes = "мин"
    override val unitSeconds = "сек"
    override val eventsNote = "Даты приблизительные (Умм аль-Кура) и могут отличаться на день в зависимости от наблюдения луны в вашей стране."

    // ---------- Inheritance ----------
    override val inhTitle = "Калькулятор наследства"
    override val inhSubtitle = "Раздел наследства по правилам фараида"
    override val aslLabel = "Основание случая (асль)"
    override val awlCase = "Случай с аулем (доли превышают наследство)"
    override val raddCase = "Случай с раддом (возврат излишка)"
    override val adilCase = "Сбалансированный случай"
    override fun tashihFrom(n: Long) = "Исправлено до " + ruPlural(n, "доли", "долей", "долей")
    override val sharesTitle = "Доля каждого наследника"
    override fun blockedBy(by: String) = "Исключение (хаджб): $by"
    override fun perPerson(v: String) = "каждому $v"
    override val shareDivision = "Поделиться разделом"
    override fun divisionShareText(list: String) = "Раздел наследства: $list"
    override val listSeparator = ", "
    override val addHeirs = "Добавьте наследников из списка ниже"
    override val deceasedAndEstate = "Умерший и наследство"
    override val deceasedMale = "Умерший — мужчина"
    override val deceasedFemale = "Умершая — женщина"
    override val estateTotal = "Всё наследство"
    override val funeralCosts = "Расходы на подготовку и похороны"
    override val deceasedDebts = "Долги умершего"
    override val bequest = "Завещание (не наследнику)"
    override val bequestHint = "Не более трети остатка после долгов, если наследники не согласятся на большее"
    override val netEstate = "Чистое наследство к разделу"
    override val bequestCapped = "(завещание ограничено третью)"
    override val newCase = "Новый случай"
    override val inhDisclaimer = "Результат — ориентир по мнению большинства учёных. Он не заменяет шариатский суд или знатока фараида."
    override val heirs = mapOf(
        "husband" to "Муж", "wife" to "Жена", "father" to "Отец", "mother" to "Мать",
        "gf" to "Дед по отцу", "gmm" to "Бабушка по матери", "gmf" to "Бабушка по отцу",
        "son" to "Сын", "daughter" to "Дочь", "gson" to "Сын сына", "gdau" to "Дочь сына",
        "fb" to "Полнородный брат", "fs" to "Полнородная сестра", "pb" to "Единокровный брат", "ps" to "Единокровная сестра",
        "mb" to "Единоутробный брат", "ms" to "Единоутробная сестра", "fnep" to "Сын полнородного брата", "pnep" to "Сын единокровного брата",
        "fun" to "Полнородный дядя по отцу", "pun" to "Единокровный дядя по отцу", "fcous" to "Сын полнородного дяди по отцу", "pcous" to "Сын единокровного дяди по отцу",
    )
    override val heirGroups = mapOf(
        "spouses" to "Супруги", "ascendants" to "Родители, деды и бабушки", "descendants" to "Дети и внуки",
        "siblings" to "Братья и сёстры", "distant" to "Дальние родственники-мужчины",
    )
    override val blockers = mapOf(
        "gf" to "дед",
        "twoDaughters" to "две дочери (две трети уже взяты)",
        "descendant" to "наследующий потомок",
        "fbAfterMuadda" to "полнородный брат (после муадды)",
        "fsTookRest" to "полнородная сестра, взявшая остаток",
        "gfAndSiblings" to "дед с братьями и сёстрами",
        "twoFullSisters" to "две полнородные сестры",
        "fsGhayr" to "полнородная сестра (асаба с дочерьми)",
    )
    override fun shareType(t: ShareType, radd: Boolean) = when (t) {
        ShareType.FARD -> "Фиксированная доля"
        ShareType.FARD_TASIB -> "Фиксированная доля + остаток"
        ShareType.FARD_TAKMILA -> "Фиксированная доля (до двух третей)"
        ShareType.TASIB -> "Асаба (остаток)"
        ShareType.TASIB_BIL_GHAYR -> "Асаба через брата"
        ShareType.TASIB_MAA_GHAYR -> "Асаба вместе с дочерьми"
        ShareType.TASIB_MAA_JADD -> "Асаба вместе с дедом"
        ShareType.FARD_THEN_MUQASAMA -> "Фиксированная доля, затем раздел"
        ShareType.JADD_MUQASAMA -> "С братьями: раздел"
        ShareType.JADD_THIRD_ESTATE -> "С братьями: треть наследства"
        ShareType.JADD_THIRD_REST -> "С братьями: треть остатка"
        ShareType.JADD_SIXTH -> "С братьями: шестая часть наследства"
    } + if (radd) " + радд" else ""
    override fun inhNote(n: InhNote) = when (n) {
        InhNote.MatSiblingsShare -> "Единоутробные братья и сёстры делят треть поровну, без различия между мужчинами и женщинами."
        InhNote.Umariyya -> "Это один из двух случаев «Умарийя»: мать получает треть остатка после доли мужа или жены."
        InhNote.GrandmothersShare -> "Две бабушки делят шестую часть."
        InhNote.FullSistersGhayr -> "Полнородные сёстры вместе с дочерьми становятся асаба."
        InhNote.Akdariyya -> "Это случай «Акдария»: сестре назначается половина, деду — шестая часть, и основание увеличивается до 9 (ауль); затем их доли объединяются и делятся в соотношении два к одному, что даёт 27."
        is InhNote.JaddRule -> "При братьях и сёстрах дед получает самое выгодное для себя: раздел, или " +
            (if (n.otherFard) "треть остатка, или шестую часть наследства" else "треть наследства") +
            " — мнение большинства (маликиты, шафииты, ханбалиты). Абу Ханифа считал, что дед, как и отец, исключает братьев и сестёр."
        InhNote.Muadda -> "Единокровные братья и сёстры засчитывались против деда (муадда), затем их доля при необходимости переходит к полнородным."
        is InhNote.NothingLeft -> "После фиксированных долей ничего не осталось, поэтому наследник-асаба (${nameOf(n.winner)}) ничего не получает."
        InhNote.Mushtaraka -> "Это случай «Муштарака» (Химария): маликиты и шафииты допускают, чтобы полнородные братья и сёстры делили треть с единоутробными; здесь результат дан по мнению ханафитов и ханбалитов."
        is InhNote.Awl -> "Фиксированные доли превысили основание, поэтому оно увеличено с ${n.asl} до ${n.awl} (ауль), и каждая доля пропорционально уменьшилась."
        InhNote.Radd -> "Наследников-асаба нет, поэтому излишек возвращается обладателям долей пропорционально их долям, кроме супругов."
        InhNote.SpouseOnlyRadd -> "Единственный наследник — супруг или супруга: многие современные учёные и ряд семейных законов возвращают ему остаток; ранние учёные отдавали его дальним родственникам (зауль-архам), затем в казну."
        InhNote.NoHeirs -> "Нет ни обладателей долей, ни асаба; наследство переходит к дальним родственникам (зауль-архам), затем в казну. Обратитесь в компетентный суд."
    }

    // ---------- Quran ----------
    override val tabQuran = "Коран"
    override val quranTitle = "Священный Коран"
    override val quranSubtitle = "Нажмите на аят, чтобы прочитать тафсир"
    override val surahsTab = "Суры"
    override val juzTab = "Джузы"
    override val bookmarksTab = "Закладки"
    override val continueReading = "Продолжить чтение"
    override val startReading = "Начать чтение"
    override val meccan = "Мекканская"
    override val medinan = "Мединская"
    override fun ayahCount(n: Int) = ruPlural(n.toLong(), "аят", "аята", "аятов")
    override fun juzName(n: Int) = "Джуз $n"
    override fun pageName(n: Int) = "Страница $n"
    override fun surahAyah(surah: String, ayah: Int) = "$surah · аят $ayah"
    override val surahNames = listOf(
        "Аль-Фатиха", "Аль-Бакара", "Аль Имран", "Ан-Ниса", "Аль-Маида", "Аль-Анам",
        "Аль-Араф", "Аль-Анфаль", "Ат-Тауба", "Йунус", "Худ", "Йусуф",
        "Ар-Раад", "Ибрахим", "Аль-Хиджр", "Ан-Нахль", "Аль-Исра", "Аль-Кахф",
        "Марьям", "Та Ха", "Аль-Анбийа", "Аль-Хаджж", "Аль-Муминун", "Ан-Нур",
        "Аль-Фуркан", "Аш-Шуара", "Ан-Намль", "Аль-Касас", "Аль-Анкабут", "Ар-Рум",
        "Лукман", "Ас-Саджда", "Аль-Ахзаб", "Саба", "Фатыр", "Йа Син",
        "Ас-Саффат", "Сад", "Аз-Зумар", "Гафир", "Фуссылат", "Аш-Шура",
        "Аз-Зухруф", "Ад-Духан", "Аль-Джасийа", "Аль-Ахкаф", "Мухаммад", "Аль-Фатх",
        "Аль-Худжурат", "Каф", "Аз-Зарийат", "Ат-Тур", "Ан-Наджм", "Аль-Камар",
        "Ар-Рахман", "Аль-Вакиа", "Аль-Хадид", "Аль-Муджадила", "Аль-Хашр", "Аль-Мумтахана",
        "Ас-Сафф", "Аль-Джумуа", "Аль-Мунафикун", "Ат-Тагабун", "Ат-Талак", "Ат-Тахрим",
        "Аль-Мульк", "Аль-Калам", "Аль-Хакка", "Аль-Мааридж", "Нух", "Аль-Джинн",
        "Аль-Муззаммиль", "Аль-Муддассир", "Аль-Кийама", "Аль-Инсан", "Аль-Мурсалят", "Ан-Наба",
        "Ан-Назиат", "Абаса", "Ат-Таквир", "Аль-Инфитар", "Аль-Мутаффифин", "Аль-Иншикак",
        "Аль-Бурудж", "Ат-Тарик", "Аль-Аля", "Аль-Гашийа", "Аль-Фаджр", "Аль-Балад",
        "Аш-Шамс", "Аль-Лайл", "Ад-Духа", "Аш-Шарх", "Ат-Тин", "Аль-Алак",
        "Аль-Кадр", "Аль-Баййина", "Аз-Залзала", "Аль-Адийат", "Аль-Кариа", "Ат-Такасур",
        "Аль-Аср", "Аль-Хумаза", "Аль-Филь", "Курейш", "Аль-Маун", "Аль-Каусар",
        "Аль-Кафирун", "Ан-Наср", "Аль-Масад", "Аль-Ихлас", "Аль-Фалак", "Ан-Нас",
    )
    override val searchQuranHint = "Поиск суры или слов в аятах…"
    override val searchQuranGroup = "Суры"
    override val searchAyahsGroup = "Аяты"
    override val searchTheQuran = "Поиск в Коране"
    override val mushafView = "Режим мусхафа"
    override val ayahView = "По аятам"
    override val textLarger = "Увеличить шрифт"
    override val textSmaller = "Уменьшить шрифт"
    override val tafsirTitle = "Тафсир"
    override val tafsirMuyassar = "Тафсир аль-Муяссар"
    override val tafsirJalalayn = "Тафсир аль-Джалалайн"
    override val translationOfMeanings = "Перевод смыслов"
    override val bookmarkAyah = "Сохранить аят"
    override val removeBookmark = "Удалить из закладок"
    override val copy = "Копировать"
    override val copied = "Скопировано ✓"
    override val prevAyah = "Предыдущий аят"
    override val nextAyah = "Следующий аят"
    override val prevSurah = "Предыдущая сура"
    override val nextSurah = "Следующая сура"
    override val noBookmarks = "Сохранённых аятов пока нет. Откройте аят и нажмите на значок закладки, чтобы сохранить его."
    override val noteAction = "Тадаббур"
    override val myNotes = "Мои размышления"
    override val myNotesSub = "Ваши размышления над аятами, только для вас"
    override val notePlaceholder = "Над чем вы размышляли в этом аяте?"
    override val noteSaving = "Сохранение…"
    override val noteSaved = "Сохранено"
    override val noteFull = "Место для размышлений заполнено. Сократите текст или удалите прежнее размышление, чтобы сохранить."
    override val noteDeleteQ = "Удалить это размышление?"
    override val noteDeleteBody = "После удаления его нельзя восстановить."
    override val noteDeleted = "Размышление удалено"
    override val noteColors = listOf("Без цвета", "Зелёный", "Синий", "Розовый", "Фиолетовый")
    override val noteColorLabel = "Цвет"
    override val noteShareLabel = "Моё размышление:"
    override val noteSearchHint = "Поиск в ваших размышлениях"
    override val noteSortRecent = "Сначала новые"
    override val noteSortMushaf = "Порядок мусхафа"
    override val noteAllColors = "Все"
    override val noteEmpty = "Размышлений пока нет"
    override val noteEmptyHint = "Удерживайте любой аят в мусхафе, выберите «Тадаббур» и запишите свои размышления."
    override val noteNoMatch = "Подходящих размышлений нет"
    override val noteEdit = "Изменить размышление"
    override val noteOnAyah = "Вы написали размышление об этом аяте"
    override val savedAyahs = "Сохранённые аяты"
    override val quranLoading = "Открываем мусхаф…"
    override fun hizbName(n: Int) = "Хизб $n"
    override val khatmaTitle = "Мой хатм"
    override val khatmaPlanLabel = "Срок"
    override fun planDays(days: Int) = if (days == 0) "Без срока" else "$days дн."
    override fun pagesRead(read: Int, total: Int) = "$read / $total стр."
    override val todayPortion = "Чтение на сегодня"
    override fun streakDays(n: Int) = "Дней подряд: $n"
    override fun daysLeftLabel(n: Int) = "Осталось дней: $n"
    override val portionDone = "Чтение на сегодня выполнено ✓"
    override val khatmaDone = "Хатм завершён ✓ Да примет Аллах"
    override val newKhatma = "Начать новый хатм"
    override fun khatmasCompleted(n: Int) = "Завершённых хатмов: $n"
    override val continuePortion = "Продолжить чтение"
    override val pagesTab = "Страницы"
    override val goToPage = "Перейти к странице"
    override val openPage = "Открыть страницу"
    override val goButton = "Перейти"
    override val lastReadChip = "Последнее чтение"
    override val prevPage = "Предыдущая страница"
    override val nextPage = "Следующая страница"
    override val typePageHint = "Ввести номер страницы"
    override fun pageSpan(from: Int, to: Int) = "Стр. ${from}–$to"
    override val ayahOfDay = "Аят дня"
    override val focusMode = "Режим фокуса"
    override val exitFocus = "Выйти из режима фокуса"
    override val silenceTitle = "Отключать уведомления во время чтения?"
    override val silenceBody = "В режиме фокуса Мизан может включать «Не беспокоить» и выключать его, когда вы закончите читать. Android один раз попросит разрешение."
    override val allow = "Разрешить"
    override val notNow = "Не сейчас"
    override val tafsirLibrary = "Библиотека тафсиров"
    override val tafsirLibrarySub = "Скачивайте тафсиры и выбирайте, какие показывать при нажатии на аят"
    override val onDevice = "На этом устройстве"
    override val availableDownloads = "Доступно для загрузки"
    override val download = "Скачать"
    override fun downloadingPct(pct: Int) = "Загрузка… $pct%"
    override val cancel = "Отмена"
    override val delete = "Удалить"
    override fun deleteTafsirQ(name: String) = "Удалить «${name}» с устройства?"
    override val showInTafsir = "Показывать в тафсире"
    override val builtIn = "Встроенный"
    override fun sizeMb(mb: String) = "≈ $mb МБ"
    override val downloadFailed = "Не удалось скачать. Проверьте подключение к интернету."
    override val retry = "Повторить"
    override val moreTafsirs = "Другие тафсиры"
    override val tafsirLibraryNote = "Тафсиры загружаются из открытой коллекции tafsir_api (по данным quran.com и QUL). Интернет используется только для этих загрузок; после них тафсиры работают офлайн."
    override val downloadsTitle = "Загрузки"
    override val downloadsSub = "Переводы, хадисы и азкары на других языках, записи азана и страницы мусхафа"
    override fun downloadsUsed(size: String) = "На этом устройстве загружено: $size"
    override val downloadsNone = "Пока ничего не загружено"
    override val downloadsNote = "Загружаются с сайта Мизан и затем работают без интернета. Перевод на язык приложения загружается сам; удалённое не вернётся, пока вы не загрузите его снова."
    override val dlTranslations = "Переводы Корана и тафсиры"
    override val dlHadith = "Переводы хадиса дня"
    override val dlAdhkar = "Переводы азкаров"
    override val dlAdhan = "Записи азана"
    override val dlMushaf = "Страницы мусхафа"
    override val deletePages = "Удалить загруженные страницы"
    override val deletePagesQ = "Удалить загруженные страницы мусхафа? Они снова загрузятся, когда вы их откроете."
    override fun downloadSized(mb: String) = "Скачать ($mb МБ)"
    override val translationMissing = "Перевода смыслов на вашем языке пока нет на этом устройстве."
    override val hadithMissing = "Перевода хадиса на вашем языке пока нет на этом устройстве."
    override fun ayahRange(from: Int, to: Int) = "Тафсир аятов ${from}–$to"
    override val recitation = "Чтение Корана"
    override val reciter = "Чтец"
    override val playRecitation = "Слушать чтение"
    override val pauseRecitation = "Пауза"
    override val stopRecitation = "Остановить чтение"
    override val repeatAyah = "Повтор каждого аята"
    override val listenFromHere = "Слушать с этого аята"
    override val listen = "Слушать"
    override val save = "Сохранить"
    override val saved = "Сохранено"
    override val ayahActionsHint = "Удерживайте аят, чтобы открыть тафсир, послушать, сохранить, скопировать или поделиться"
    override val audioNote = "Чтение воспроизводится с EveryAyah.com. Прослушанные аяты сохраняются на устройстве и воспроизводятся без интернета."
    override val audioError = "Не удалось воспроизвести чтение. Проверьте подключение к интернету."
    override val hifzMode = "Заучивание"
    override val revealNext = "Показать следующий"
    override val hideAll = "Скрыть все"
    override val hifzHint = "Прочитайте по памяти, затем коснитесь скрытого аята, чтобы проверить себя."
    override val displayTitle = "Отображение"
    override val pageColor = "Цвет страницы"
    override val toneAuto = "Авто"
    override val toneSepia = "Сепия"
    override val toneNight = "Ночь"
    override val toneDepth = "3D"
    override val toneDepthNight = "3D ночь"
    override val brightness = "Яркость"
    override val brightnessSystem = "Яркость устройства"
    override val textSizeLabel = "Размер текста"
    override val continueFocus = "Продолжить в режиме фокуса"
    override val smartPresets = "Умные настройки"
    override val presetListen = "Слушать"
    override val presetMemorize = "Заучивать"
    override val presetReview = "Повторять"
    override val smartHint = "Заучивать: каждый аят 3 раза с паузой, чтобы повторить за чтецом. Повторять: вся сура, чуть быстрее."
    override val range = "Отрывок"
    override val rangeContinue = "Подряд"
    override val rangePage = "Эта страница"
    override val rangeSurah = "Эта сура"
    override val rangeCustom = "Свой"
    override val fromAyah = "С"
    override val toAyah = "По"
    override val repeatRange = "Повторять отрывок"
    override val pauseAfter = "Пауза после каждого аята"
    override val off = "Выкл."
    override val pauseAyahLength = "Длина аята"
    override fun seconds(n: Int) = "$n с"
    override val speed = "Скорость"
    override val sleepTimer = "Таймер сна"
    override fun minutes(n: Int) = "$n мин"
    override val evidenceTitle = "Доводы и мнения учёных"
    override val evidenceSub = "Откуда это положение: Коран, Сунна и правовые школы"
    override val proofQuran = "Коран"
    override val proofHadith = "Хадис"
    override val proofConsensus = "Иджма"
    override val proofScholars = "Мнения учёных"
    override val zakatTypesTitle = "Пять видов закята"
    override val zakatTypesSub = "Выберите вид имущества, чтобы рассчитать его закят и увидеть доводы"
    override val zkMoneyName = "Деньги, золото и серебро"
    override val zkMoneyDesc = "Наличные, сбережения, золото и серебро: 2,5% один раз, когда нисаб продержался лунный год"
    override val zkTradeName = "Товары и акции"
    override val zkTradeDesc = "Товары для продажи и акции, оцениваемые в конце года"
    override val zkLivestockName = "Скот"
    override val zkLivestockDesc = "Пасущиеся верблюды, коровы, овцы и козы при достижении нисаба"
    override val zkCropsName = "Урожай и плоды"
    override val zkCropsDesc = "При сборе урожая: десятая или половина десятой части, в зависимости от орошения"
    override val zkMineralsName = "Полезные ископаемые и клады"
    override val zkMineralsDesc = "Пятая часть клада, 2,5% от полезных ископаемых"
    override val zkCombinedNote = "Деньги, золото, серебро и товары объединяются в один нисаб, поэтому рассчитываются вместе на одной странице."
    override val camels = "Верблюды"
    override val cattle = "Коровы"
    override val sheepGoats = "Овцы и козы"
    override val unitHead = "голов"
    override val livestockDue = "Закят со скота"
    override val nothingDue = "Закят не обязателен"
    override fun livestockNisab(n: Int) = "Нисаб: $n"
    override val grazingCondition = "Большую часть года пасётся на вольном пастбище"
    override val yearCondition = "Находится во владении полный лунный год"
    override val conditionsNotMet = "Закята нет, пока не выполнены оба условия; животные, предназначенные для продажи, учитываются вместе с товарами."
    override fun livestockKind(kind: String) = when (kind) { "shah" -> "овца или коза"; "bintMakhad" -> "бинт махад (верблюдица 1 года)"; "bintLabun" -> "бинт лябун (верблюдица 2 лет)"; "hiqqah" -> "хикка (верблюдица 3 лет)"; "jadhaah" -> "джаза (верблюдица 4 лет)"; "tabi" -> "таби (телёнок 1 года)"; "musinnah" -> "мусинна (корова 2 лет)"; else -> kind }
    override val cropsWeight = "Вес урожая"
    override val irrigation = "Орошение"
    override val irrRain = "Без затрат (дождь, источники)"
    override val irrIrrigated = "С затратами (насосы, покупная вода)"
    override val irrMixed = "Наполовину"
    override val cropsDue = "Закят с урожая"
    override fun cropsNisab(kg: String) = "Нисаб: около $kg кг"
    override val zkRate = "Ставка"
    override val rikazValue = "Стоимость клада (риказ)"
    override val mineralValue = "Стоимость добытых ископаемых"
    override val mineralsDue = "Закят с ископаемых и клада"
    override val obSkip = "Пропустить"
    override val obNext = "Далее"
    override val obStart = "Начать"
    override val obLocationTitle = "Где вы находитесь?"
    override val obLocationBody = "Ваше местоположение нужно, чтобы точно рассчитать время намаза и направление киблы. Оно остаётся на устройстве и никуда не отправляется."
    override val obHelloTitle = "Ассаляму алейкум"
    override val obHelloBody = "Добро пожаловать в Мизан. Давайте настроим его вместе за несколько шагов — начнём с языка."
    override val obTodayTimes = "Время намаза сегодня"
    override val obAdhanTitle = "Слышать азан"
    override val obAdhanBody = "Оповещение в начале каждого намаза — голосом, который вам нравится."
    override val obMoreVoices = "Другие голоса — в Настройках, в разделе «Азан и оповещения»."
    override val obStyleTitle = "Ваш стиль"
    override val obStyleBody = "Выберите, как выглядит Мизан. Экран меняется сразу при касании."
    override val obTryTitle = "Попробуйте"
    override val obTryBody = "Коснитесь бусины три раза, говоря при каждом касании «СубханАллах»."
    override val obTryDone = "Отлично! Полный тасбих ждёт вас в разделе «Инструменты»."
    override val obBead = "Бусина тасбиха"
    override val obDoneTitle = "Всё готово"
    override val obDoneBody = "Всё сохранено. В Настройках можно в любое время это изменить или открыть обзор приложения."
    override val obCity = "Город"
    override val obNotSet = "Пока не выбран"
    override val obOn = "Вкл."
    override val obOff = "Выкл."
    override fun obStep(n: Int, total: Int) = "Шаг $n из $total"
    override val locationNeeded = "Укажите своё местоположение, чтобы видеть точное время намаза для вашего города"
    override val appGuide = "Обзор приложения"
    override val appGuideSub = "Краткий обзор того, что умеет Мизан"
    override fun guideProgress(done: Int, total: Int) = "Опробовано $done из $total"
    override val guideTry = "Попробовать"
    override val guideTried = "Опробовано"
    override val guideNew = "Новое"
    override val guideWhatsNew = "Новое в Мизане"
    override val guideSecWorship = "Поклонение"
    override val guideSecQuran = "Коран"
    override val guideSecTools = "Азкары и инструменты"
    override val guideSecMore = "Ещё"
    override val guideGotIt = "Понятно"
    override val guideEndDesc = "Мягкое напоминание за несколько минут до окончания времени намаза"
    override val guideMushafTitle = "Мединский мусхаф"
    override val guideMushafDesc = "Печатные страницы мусхафа с цветами страницы и 3D-видом"
    override val guidePageDesc = "Выберите страницу во вкладке «Страницы» и смотрите, как мусхаф перелистывается к ней"
    override val guideTafsirDesc = "Тафсиры и переводы смыслов на многих языках: скачиваются один раз и работают без интернета"
    override val guideKhatmaTitle = "Хатм и ежедневный вирд"
    override val guideKhatmaDesc = "План хатма делит Коран на ежедневные части и следит за вашим постоянством"
    override val guideMemorizeTitle = "Режим заучивания"
    override val guideMemorizeDesc = "Аяты скрываются, вы читаете по памяти и касаетесь аята, чтобы проверить себя"
    override val guideNotesDesc = "Записывайте размышления об аяте выбранным цветом и возвращайтесь к ним в любое время"
    override val guideHadithTitle = "Хадис дня"
    override val guideHadithDesc = "Достоверный хадис каждый день с разъяснением и уроками"
    override val guideCalcTitle = "Закят, наследство и калькуляторы"
    override val guideCalcDesc = "Закят всех видов, наследство, фидья и искупление, каждое решение с доводом"
    override val guideWidgetsTitle = "Виджеты на главный экран"
    override val guideWidgetsDesc = "Следующий намаз, время на сегодня, азкары по времени и аят дня на вашем экране"
    override val guideWidgetsIosTitle = "Виджеты, экран блокировки и Watch"
    override val guideWidgetsIosDesc = "Виджеты для экрана «Домой» и экрана блокировки, обратный отсчёт в «Живых активностях» и Мизан на Apple Watch"
    override val guideSpotlightTitle = "Поиск через поиск iPhone"
    override val guideSpotlightDesc = "Введите суру или аят в поиске iPhone и откройте их сразу в Мизане"
    override val guideShortcutsTitle = "Ярлыки значка приложения"
    override val guideShortcutsDesc = "Нажмите и удерживайте значок Мизана, чтобы перейти к кибле, тасбиху или продолжить чтение"
    override val guideBackupDesc = "Сохраните копию настроек, хатма и сохранённых аятов. Мизан также автоматически копируется в ваш аккаунт Google"
    override val guideBackupIosDesc = "Сохраните копию настроек, хатма и сохранённых аятов и синхронизируйте их между устройствами через iCloud"
    override val guideShareTitle = "Поделиться аятом в истории"
    override val guideShareDesc = "Изящное изображение формата истории для любого аята со смыслом на вашем языке"
    override val guideWidgetSteps = listOf("Нажмите и удерживайте пустое место на главном экране", "Выберите «Виджеты»", "Найдите Мизан и перетащите виджет на место")
    override val guideWidgetIosSteps = listOf("Коснитесь экрана «Домой» и удерживайте, пока значки не начнут покачиваться", "Нажмите «Править» › «Добавить виджет» и найдите Мизан", "Для экрана блокировки: коснитесь и удерживайте его, нажмите «Настроить» и добавьте виджет Мизана")
    override val guideSpotlightSteps = listOf("Смахните вниз от середины экрана «Домой»", "Введите суру или аят, например «Аль-Кахф»", "Коснитесь результата, чтобы открыть его сразу в Мизане")
    override val guideShortcutSteps = listOf("Нажмите и удерживайте значок Мизана", "Выберите ярлык: продолжить чтение, кибла или тасбих", "Или перетащите ярлык на главный экран, чтобы он был под рукой")
    override val guideShareSteps = listOf("Откройте любую суру и коснитесь аята", "Нажмите «Поделиться» и выберите «Изображение»", "Выберите цвет и смысл и поделитесь в своей истории")
    override val quranSources = "Текст Корана (начертание Усмани) взят из проекта Tanzil (tanzil.net). «Тафсир аль-Муяссар» (Комплекс имени короля Фахда), «Тафсир аль-Джалалайн» и переводы смыслов — с сайта tanzil.net/trans. Шрифт Корана: Amiri Quran, лицензия SIL Open Font License. Чтение Корана: EveryAyah.com."

    // ---------- Settings ----------
    override val settingsTitle = "Настройки"
    override val appearance = "Оформление"
    override val themeAuto = "Авто"
    override val themeLight = "Светлая"
    override val themeDark = "Тёмная"
    override val appColor = "Цвет приложения"
    override val accentNames = listOf("Изумрудный", "Бирюзовый", "Синий", "Фиолетовый", "Розовый", "Бордовый", "Оранжевый", "Медовый", "Коричневый", "Графитовый")
    override val language = "Язык"
    override val deviceLanguage = "Язык устройства"
    override val use24h = "24-часовой формат"
    override val use24hDesc = "Показывать время в 24-часовом формате"
    override val exactAlarm = "Точные уведомления"
    override val exactAlarmDesc = "Разрешите точные будильники, чтобы уведомление об азане приходило вовремя"
    override val about = "О приложении"
    override val aboutName = "Мизан — инструменты мусульманина"
    override val adhkarNow = "Сейчас"
    override val dhikrEvidence = "Довод"
    override val dhikrSource = "Источник"
    override val dhikrGrade = "Степень хадиса"
    override val dhikrNarrator = "Передатчик"
    override val dhikrVirtue = "Достоинство"
    override val dhikrQuranRef = "Из Священного Корана"
    override val dhikrDone = "Вы завершили эти азкары. Да примет Аллах от вас"
    override val dhikrTapHint = "Нажмите на зикр, чтобы считать, и на «Довод», чтобы увидеть источник и степень"
    override fun dhikrTimes(n: Int) = Template.format("{n, plural, one {# раз} few {# раза} many {# раз} other {# раза}}", mapOf("n" to n), "ru")
    override fun dhikrItems(n: Int) = Template.format("{n, plural, one {# зикр} few {# зикра} many {# зикров} other {# зикра}}", mapOf("n" to n), "ru")
    // ---------- ركن الأطفال ----------
    override val kidsSurahs = "Короткие суры"
    override val kidsSurahsSub = "Читай, слушай и повторяй за чтецом"
    override val kidsNames = "Имена Аллаха"
    override val kidsNamesSub = "Листай и знакомься с каждым именем и аятом, где оно упоминается"
    override val kidsDuas = "Мольбы на каждый день"
    override val kidsDuasSub = "Короткие мольбы для еды, сна, выхода из дома и не только"
    override val kidsStars = "Звёздная таблица"
    override val kidsStarsSub = "Родитель отмечает суру, когда ребёнок выучит её наизусть"
    override fun kidsStarCount(n: Int) = Template.format("{n, plural, one {# звезда} few {# звезды} many {# звёзд} other {# звезды}}", mapOf("n" to n), "ru")
    override val kidsMarkMemorized = "Выучено? Поставь звезду"
    override val kidsMemorized = "Выучено"
    override val kidsRepeatAfterMe = "Повторяй за мной"
    override val kidsListen = "Слушай…"
    override val kidsYourTurn = "Твоя очередь! Повтори аят"
    override val kidsWellDone = "Молодец! Ма шаа Аллах"
    override val kidsTapAyah = "Нажми на аят, чтобы начать с него"
    override val kidsPrevName = "Предыдущее имя"
    override val kidsNextName = "Следующее имя"
    override val moreLanguages = "Скачать другие языки"
    override val langPackHint = "Языки загружаются с сайта Mizan вместе с переводом Корана и затем работают без интернета."
    override val update = "Обновить"
    override fun version(v: String) = "Версия $v"
    override val aboutText = "Бесплатное приложение с инструментами, которые нужны мусульманину каждый день: закят, наследство, время намаза, кибла, дата по хиджре и тасбих. " +
        "Расчёты следуют мнению большинства правоведов, время намаза вычисляется по астрономическим формулам, а даты — по календарю Умм аль-Кура."
    override val privacy = "Конфиденциальность"
    override val privacyText = "Приложение не собирает никаких персональных данных и пользуется интернетом только по вашему запросу: чтобы воспроизводить чтение Корана и загружать выбранные вами тафсиры, языковые пакеты и записи азана. Ваше местоположение используется только на устройстве для расчёта времени намаза и киблы, а ваши настройки и данные остаются на устройстве."
    override val disclaimer = "Результаты носят справочный характер. По личным религиозным вопросам обращайтесь к знающим учёным и официальным организациям."
    override val backupTitle = "Резервная копия и синхронизация"
    override val backupSave = "Сохранить резервную копию"
    override val backupSaveSub = "Файл с вашими настройками, сохранёнными аятами, хатмом и тасбихом"
    override val backupRestore = "Восстановить из резервной копии"
    override val backupRestoreSub = "Из файла, сохранённого Мизаном на этом или другом устройстве"
    override val backupConfirmTitle = "Восстановить эту резервную копию?"
    override fun backupConfirmBody(date: String) = "Резервная копия от $date заменит текущие данные на этом устройстве."
    override val backupRestoreAction = "Восстановить"
    override val backupSaved = "Резервная копия сохранена"
    override val backupSaveFailed = "Не удалось сохранить резервную копию"
    override val backupRestored = "Ваши данные восстановлены"
    override val backupRestoreFailed = "Не удалось восстановить резервную копию. Попробуйте ещё раз."
    override val backupReadFailed = "Не удалось открыть файл"
    override val backupInvalid = "Этот файл не является резервной копией Мизана"
    override val backupTooNew = "Эта резервная копия создана более новой версией Мизана. Обновите приложение и попробуйте снова."
    override val backupAutoNote = "Android также автоматически сохраняет настройки Мизана в вашем аккаунте Google и восстанавливает их, когда вы устанавливаете приложение на новый телефон с тем же аккаунтом."
    override val backupPrivacyNote = "Резервная копия — это ваш собственный файл: в ней нет паролей, и она никогда не отправляется на наши серверы."
    override val icloudSync = "Синхронизация с iCloud"
    override val icloudSyncSub = "Одинаковые данные на ваших устройствах с одним аккаунтом Apple"
    override fun icloudLastSync(time: String) = "Последняя синхронизация: $time"
    override val icloudUnavailable = "Не удалось подключиться к iCloud"
    override val icloudOfferTitle = "В iCloud есть данные с другого устройства"
    override fun icloudOfferBody(date: String) = "Сохранены $date. Восстановить их вместо данных этого устройства или оставить данные этого устройства и сохранить их в iCloud?"
    override val icloudKeepLocal = "Оставить данные этого устройства"
    // ---------- المتجر والمشاركة والأذونات ----------
    override val rateApp = "Оценить Мизан"
    override val rateAppSub = "Ваш отзыв помогает другим найти приложение"
    override val shareApp = "Поделиться Мизаном"
    override val shareAppSub = "Отправьте приложение родным и друзьям"
    override fun shareAppText(link: String) = "Мизан: время намаза, кибла, Коран, закят и наследство в одном бесплатном приложении без рекламы\n$link"
    override val licenses = "Источники и лицензии"
    override val licensesSub = "Текст Корана, тафсиры, чтение, записи азана и шрифт"
    override val openSettings = "Открыть настройки"
    override val locationOffTitle = "Доступ к геопозиции выключен"
    override val locationOffBody = "Мизану не разрешено использовать вашу геопозицию. Разрешите это в настройках или выберите город из списка."
    override val notifyOffTitle = "Уведомления выключены"
    override val notifyOffBody = "Мизану не разрешено отправлять уведомления, поэтому оповещения об азане не придут. Разрешите их в настройках."
    override val clear = "Очистить"
    override val close = "Закрыть"
    // ---------- iPhone: Lock Screen and Dynamic Island ----------
    override val liveCountdown = "Обратный отсчёт на экране блокировки"
    override val liveCountdownDesc = "Если вы выходите из Мизана менее чем за 3 часа до намаза, обратный отсчёт до него показывается на экране блокировки и в Dynamic Island."
    override val liveActivitiesOff = "Live Activities для Мизана выключены. Включите их в Настройках › Mizan."
}
