package com.osatks.mizan.i18n

/**
 * نصوص بطاقة «يومك» في الرئيسية (حلقات الصلاة والقرآن والأذكار) بلغات التطبيق كلها، كما في [HomeText].
 * تشجيع بلا لوم: لا «فاتك» ولا «لم تُكمل».
 */
class DayText(
    val title: String,
    /** تحت العنوان: في أول اليوم، وفي أثنائه، وحين يكتمل */
    val fresh: String, val going: String, val complete: String,
    val prayers: String, val quran: String, val adhkar: String,
    /** أذكار الصباح والمساء باختصار */
    val morning: String, val evening: String,
    /** تحت السطر قبل أي تسجيل */
    val prayersHint: String, val quranHint: String,
    /** صلوات اليوم كلها بعذر */
    val excused: String,
    private val of: String,
) {
    /** "3 من 5" */
    fun of(done: Int, total: Int): String = of.replace("{n}", "$done").replace("{t}", "$total")

    companion object {
        fun of(code: String): DayText = when (code) {
            "ar" -> DayText("يومك", "يوم جديد بين يديك", "خطوة بعد خطوة", "اكتمل يومك، تقبّل الله منك", "الصلوات", "ورد القرآن", "الأذكار", "الصباح", "المساء",
                "لمسة بعد كل صلاة", "ابدأ بصفحة", "بعذر", "{n} من {t}")
            "fr" -> DayText("Votre journée", "Une nouvelle journée s’ouvre à vous", "Pas à pas", "Journée accomplie, qu’Allah l’accepte de vous", "Prières", "Lecture du Coran", "Adhkar", "Matin", "Soir",
                "Un toucher après chaque prière", "Commencez par une page", "Dispense", "{n} sur {t}")
            "tr" -> DayText("Günün", "Önünde yeni bir gün var", "Adım adım", "Günün tamamlandı, Allah kabul etsin", "Namazlar", "Kur’an virdi", "Zikirler", "Sabah", "Akşam",
                "Her namazdan sonra bir dokunuş", "Bir sayfayla başla", "Mazeretli", "{n} / {t}")
            "ur" -> DayText("آپ کا دن", "ایک نیا دن آپ کے سامنے ہے", "قدم بہ قدم", "آپ کا دن مکمل ہوا، اللہ قبول فرمائے", "نمازیں", "قرآن کا ورد", "اذکار", "صبح", "شام",
                "ہر نماز کے بعد ایک لمس", "ایک صفحے سے شروع کریں", "عذر", "{t} میں سے {n}")
            "id" -> DayText("Harimu", "Hari baru ada di hadapanmu", "Selangkah demi selangkah", "Harimu lengkap, semoga Allah menerimanya", "Salat", "Wirid Al-Qur’an", "Zikir", "Pagi", "Petang",
                "Satu ketukan setelah setiap salat", "Mulailah dengan satu halaman", "Uzur", "{n} dari {t}")
            "ms" -> DayText("Hari anda", "Hari baharu di hadapan anda", "Selangkah demi selangkah", "Hari anda lengkap, semoga Allah menerimanya", "Solat", "Wirid al-Quran", "Zikir", "Pagi", "Petang",
                "Satu ketikan selepas setiap solat", "Mulakan dengan satu halaman", "Uzur", "{n} daripada {t}")
            "fa" -> DayText("روز شما", "روزی تازه پیش روی شماست", "گام‌به‌گام", "روزتان کامل شد، خدا قبول کند", "نمازها", "ورد قرآن", "اذکار", "صبح", "شام",
                "یک لمس پس از هر نماز", "با یک صفحه آغاز کنید", "دارای عذر", "{n} از {t}")
            "bn" -> DayText("আপনার দিন", "আপনার সামনে একটি নতুন দিন", "ধাপে ধাপে", "আপনার দিন পূর্ণ হয়েছে, আল্লাহ কবুল করুন", "নামাজ", "কুরআনের অংশ", "জিকির", "সকাল", "সন্ধ্যা",
                "প্রতি নামাজের পর একটি ট্যাপ", "এক পৃষ্ঠা দিয়ে শুরু করুন", "ওজর", "{t}-এর মধ্যে {n}")
            "ru" -> DayText("Ваш день", "Перед вами новый день", "Шаг за шагом", "День завершён, да примет Аллах", "Молитвы", "Чтение Корана", "Азкары", "Утро", "Вечер",
                "Одно касание после каждой молитвы", "Начните с одной страницы", "Уважительная причина", "{n} из {t}")
            "de" -> DayText("Dein Tag", "Ein neuer Tag liegt vor dir", "Schritt für Schritt", "Dein Tag ist erfüllt, möge Allah es annehmen", "Gebete", "Koranlesung", "Adhkar", "Morgen", "Abend",
                "Ein Tippen nach jedem Gebet", "Beginne mit einer Seite", "Entschuldigt", "{n} von {t}")
            "es" -> DayText("Tu día", "Tienes un nuevo día por delante", "Paso a paso", "Tu día está completo, que Allah lo acepte", "Oraciones", "Lectura del Corán", "Adhkar", "Mañana", "Tarde",
                "Un toque después de cada oración", "Empieza con una página", "Con excusa", "{n} de {t}")
            "uk" -> DayText("Ваш день", "Перед вами новий день", "Крок за кроком", "День завершено, нехай прийме Аллах", "Молитви", "Читання Корану", "Азкари", "Ранок", "Вечір",
                "Один дотик після кожної молитви", "Почніть з однієї сторінки", "Поважна причина", "{n} з {t}")
            "uz" -> DayText("Kuningiz", "Oldingizda yangi kun", "Qadam-baqadam", "Kuningiz to‘la bo‘ldi, Alloh qabul qilsin", "Namozlar", "Qur’on virdi", "Zikrlar", "Tong", "Kech",
                "Har namozdan keyin bir teginish", "Bir sahifadan boshlang", "Uzrli", "{t} dan {n}")
            "kk" -> DayText("Күніңіз", "Алдыңызда жаңа күн", "Қадам сайын", "Күніңіз толық болды, Алла қабыл етсін", "Намаздар", "Құран оқу", "Зікірлер", "Таң", "Кеш",
                "Әр намаздан кейін бір түрту", "Бір беттен бастаңыз", "Үзірлі", "{t} ішінен {n}")
            else -> DayText("Your day", "A new day is ahead of you", "Step by step", "Your day is complete, may Allah accept it from you", "Prayers", "Quran reading", "Adhkar", "Morning", "Evening",
                "One tap after each prayer", "Begin with a page", "Excused", "{n} of {t}")
        }
    }
}
