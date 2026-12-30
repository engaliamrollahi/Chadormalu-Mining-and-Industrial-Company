package com.example.util

import com.example.data.UserGender

/**
 * Smart local detector for inferring [UserGender] from Persian or English first names.
 * Handles common Iranian honorific titles (آقای، خانم، مهندس، دکتر، جناب، سرکار و ...)
 * as well as compound Persian names (محمدرضا، امیرعلی، فاطمه‌زهرا، سیده زهرا و ...).
 */
object PersianNameGenderDetector {

  private val explicitMaleTitles = setOf("آقای", "آقا", "جناب", "حاجی", "حاج", "mr", "mr.", "sir")
  private val explicitFemaleTitles = setOf("خانم", "سرکار", "بانو", "سیده", "حاجیه", "mrs", "mrs.", "ms", "ms.", "miss")

  private val neutralPrefixes =
    setOf(
      "مهندس", "دکتر", "استاد", "سید", "حاج", "حجت", "الاسلام",
      "الاسلام والمسلمین", "سرهنگ", "سرگرد", "کاپیتان", "eng", "eng.", "dr", "dr.",
      "mr", "mr.", "mrs", "mrs.", "ms", "ms.",
    )

  private val maleExactNames =
    setOf(
      "علی", "محمد", "رضا", "حسین", "حسن", "مهدی", "امیر", "سعید", "محسن", "احمد",
      "محمود", "مصطفی", "مجتبی", "مرتضی", "عباس", "جواد", "کاظم", "صادق", "باقر", "هادی",
      "کریم", "رحیم", "حمید", "وحید", "مجید", "فرید", "نوید", "امید", "سجاد", "میلاد",
      "میثم", "عرفان", "ایمان", "احسان", "پیمان", "کیوان", "شایان", "آرش", "آرمان", "آرتین",
      "آراد", "آرین", "آرمین", "بهزاد", "بهرنگ", "بهنام", "بهرام", "بهمن", "بابک", "پژمان",
      "پویا", "پوریا", "پارسا", "پرهام", "پیام", "پدرام", "توحید", "تیمور", "جلال", "جمال",
      "جمشید", "جهانگیر", "حامد", "حسام", "حبیب", "حنیف", "خسرو", "خشایار", "داریوش", "داوود",
      "داود", "دانیال", "رامین", "رحمان", "رسول", "روح", "ساسان", "سامان", "سالار", "سپهر",
      "سروش", "سینا", "سیامک", "سیروس", "سهراب", "سهیل", "شاهین", "شهاب", "شهرام", "شهروز",
      "شهریار", "شروین", "صدرا", "عادل", "عارف", "عمران", "عیسی", "غلام", "غلامرضا", "غلامعلی",
      "فرهاد", "فرزاد", "فرشاد", "فرشید", "فرزین", "فرهنگ", "فرامرز", "فردین", "فؤاد", "فواد",
      "قاسم", "قربان", "قدیر", "کامران", "کامبیز", "کامیار", "کورش", "کوروش", "کیان", "کیارش",
      "کیومرث", "لقمان", "مانی", "مازیار", "ماهان", "متین", "مسعود", "منصور", "منوچهر", "میعاد",
      "مهران", "مهرداد", "معین", "مؤید", "موسی", "مقداد", "ناصر", "نادر", "نیما", "هاشم",
      "هومن", "همایون", "یاسر", "یوسف", "یونس", "یحیی", "یعقوب", "یاشار", "اسماعیل", "ابراهیم",
      "اسحاق", "الیاس", "اکبر", "اصغر", "ایرج", "اشکان", "افشین", "اکرم‌الدین", "بنیامین", "بصیر",
      "پرویز", "ذبیح", "ربیع", "رمضان", "زبیر", "زکریا", "زیاد", "سبحان", "سلیمان", "سلمان",
      "شعیب", "صالح", "صفا", "ضیا", "طاها", "طه", "عزیز", "عطاء", "علیرضا", "علینقی",
      "فتح", "فضل", "کمال", "لطیف", "مختار", "مظفر", "مناف", "نعمت", "نصیر", "وجیه",
      "هوشنگ", "یدالله", "فریدون", "گودرز", "سیاوش", "بیژن", "اردشیر", "رستم", "زال", "برزو",
      "فراز", "رامتین", "رادین", "آرسام", "سامیار", "برسام", "ویهان", "ماهور", "آیهان", "آدرین",
      "کارن", "رایان", "ایلیا", "طاهر", "ناصری", "صفدر", "قنبر", "رجبعلی", "رمضانعلی", "نوروز",
      "نوروزعلی", "ذبیح‌الله", "علی‌اکبر", "علی‌اصغر", "محمدرضا", "محمدعلی", "محمدحسین", "محمدحسن",
      "محمدجواد", "محمدباقر", "محمدصادق", "محمدمهدی", "محمدامین", "محمدطاها", "امیرعلی", "امیرحسین",
      "امیررضا", "امیرمهدی", "امیرمحمد", "حمیدرضا", "علی‌رضا", "سیدعلی", "سیدمحمد", "سیدرضا",
      "سیدحسین", "سیدمهدی", "عبدالله", "عبدالرضا", "عبدالحسین", "عبدالرحمان", "عبدالعلی", "عبدالمجید",
      "غلامحسین", "عنایت", "حشمت", "شاپور", "اسفندیار", "شجاع", "تقی", "نقی", "عسگر",
      "عسکری", "عباسعلی", "صفر", "صفرعلی", "قربانعلی", "محرم", "میرزا", "مراد", "مظلوم",
      "نصرالله", "نصر", "ولی", "ولی‌الله", "حبیب‌الله", "رحمت", "رحمت‌الله", "عزت", "عزت‌الله",
      "قدرت", "قدرت‌الله", "نعمت‌الله", "حجت‌الله", "روح‌الله", "فرج", "فرج‌الله", "سعیدرضا", "مهدیار",
      // English male names
      "ali", "mohammad", "muhammad", "reza", "hossein", "hassan", "mehdi", "mahdi", "amir",
      "saeed", "said", "mohsen", "ahmad", "ahmed", "mahmoud", "mostafa", "mojtaba", "morteza",
      "abbas", "javad", "sadegh", "hadi", "hamid", "vahid", "majid", "farid", "navid", "omid",
      "sajjad", "milad", "meisam", "erfan", "iman", "ehsan", "peyman", "keyvan", "shayan", "arash",
      "arman", "artin", "arad", "aryan", "armin", "behzad", "behnam", "bahram", "bahman", "babak",
      "pouya", "pouria", "parsa", "parham", "payam", "pedram", "jalal", "jamshid", "hamed", "hesam",
      "darioush", "dariush", "davood", "daniel", "ramin", "rasoul", "sasan", "saman", "salar",
      "sepehr", "soroush", "sina", "siamak", "siavash", "cyrus", "sirous", "sohrab", "soheil",
      "shahin", "shahab", "shahram", "shahriar", "sadra", "adel", "farhad", "farzad", "farshad",
      "farshid", "farzin", "fardin", "ghasem", "kamran", "kambiz", "kourosh", "kian", "mani",
      "mahan", "matin", "masoud", "mansour", "mehran", "mehrdad", "moein", "naser", "nader", "nima",
      "hooman", "yaser", "yousef", "younes", "ebrahim", "esmaeil", "akbar", "asghar", "iraj",
      "ashkan", "afshin", "john", "david", "michael", "james", "robert", "alex", "eric", "mark",
      "peter", "paul", "kevin", "jason", "brian", "ryan", "adam", "tom", "ben", "sam", "george",
    )

  private val femaleExactNames =
    setOf(
      "زهرا", "فاطمه", "مریم", "زینب", "سارا", "ساره", "نرگس", "نسترن", "نسیم", "نسرین",
      "نازنین", "نازیلا", "ندا", "نگین", "نگار", "نغمه", "نیلوفر", "نوشین", "ناهید", "نازلی",
      "الهام", "الناز", "اعظم", "اکرم", "افسانه", "افروز", "آرزو", "آزاده", "آزیتا", "آتنا",
      "آیدا", "آیسان", "آیلار", "آوا", "آناهیتا", "آنیتا", "ارغوان", "اسما", "اسماء", "امینه",
      "بتول", "بهاره", "بهار", "بهناز", "بیتا", "پریا", "پریسا", "پرستو", "پریناز", "پروین",
      "پگاه", "پانته‌آ", "پانتها", "پونه", "ترانه", "تینا", "تارا", "تبسم", "تهمینه", "ثمین",
      "ثنا", "ثمر", "جمیله", "جوانه", "حدیث", "حدیثه", "حنانه", "حسنا", "حوریه", "حمیده",
      "خدیجه", "خاطره", "درسا", "دریا", "دلارام", "دلربا", "دنیا", "دیبا", "راحله", "راضیه",
      "رامیلا", "ریحانه", "رقیه", "رویا", "روشا", "رعنا", "رومینا", "زهره", "زیبا", "ژاله",
      "ژینا", "سحر", "سمیرا", "سمیه", "سمانه", "ساناز", "ستاره", "سودابه", "سوسن", "سهیلا",
      "سپیده", "سرور", "سولماز", "سایه", "سوگند", "ساحل", "سیما", "شادن", "شادی", "شبنم",
      "شقایق", "شکوفه", "شمیم", "شیرین", "شیما", "شیوا", "شهرزاد", "شهره", "شهناز", "شهلا",
      "صدف", "صدیقه", "صفورا", "صغری", "صبا", "ضحی", "طاهره", "طیبه", "طوبی", "طنز",
      "طناز", "عاطفه", "عالیه", "عسل", "عصمت", "عفت", "غزل", "غزاله", "فائزه", "فریبا",
      "فرزانه", "فرشته", "فروغ", "فریده", "فهیمه", "فوزیه", "کبری", "کتایون", "کیمیا", "کوثر",
      "گلناز", "گلاره", "گیتی", "گلاویژ", "لادن", "لاله", "لیلا", "لیلی", "لعیا", "مریم",
      "مهسا", "مهشید", "مهناز", "مهتاب", "مهری", "مهرناز", "مهرانه", "مهین", "ملیحه", "ملیسا",
      "مونا", "مینا", "مینو", "میترا", "مژگان", "مژده", "مرضیه", "مرجان", "معصومه", "منیره",
      "منیژه", "مائده", "مبینا", "ملیکا", "محدثه", "محبوبه", "محیا", "مدیحه", "مطهره", "مهدیه",
      "مهدیس", "منا", "نیوشا", "نیکا", "نیکی", "نفیسه", "نعیمه", "نجمه", "نجیبه", "نرجس",
      "هاجر", "هانیه", "هدی", "هدیه", "هستی", "هلیا", "هما", "هنگامه", "هاله", "یاسمن",
      "یاسمین", "یگانه", "یلدا", "یکتا", "یسنا", "زهراسادات", "فاطمه‌زهرا", "سیده", "ام‌کلثوم",
      "آرمیتا", "آوین", "آیسو", "الینا", "باران", "برکه", "بهنوش", "پارمیس", "پرنیا", "تسنیم",
      "حلیمه", "حمیرا", "دلنواز", "رها", "رزیتا", "زری", "ستایش", "سروناز", "سوگل", "شکیبا",
      "شهداد", "صنم", "عذرا", "فتانه", "فرنوش", "فربا", "گلنوش", "ماهک", "ماهچهره", "ملورین",
      "نارگل", "نوا", "نور", "هیلدا", "یاس", "زکیه", "رفعت", "شوکت", "صفیه", "طراوت",
      "فرخنده", "فاطمه", "زینب", "نورالهدی", "انسیه", "صدیق", "زینت", "کوکب", "توران", "اختر",
      "اشرف", "پوری", "شمسی", "مهوش", "نزهت", "قدسی", "شهربانو", "پریوش", "معزز", "تاجی",
      "سیتاره", "مارال", "مهگل", "آذین", "آذر", "ژولیده", "بنفشه", "پروانه", "ثمیرا", "شراره",
      // English female names
      "zahra", "fatemeh", "fatima", "maryam", "zeinab", "zainab", "sara", "sarah", "narges",
      "nastaran", "nasim", "nasrin", "nazanin", "neda", "negin", "negar", "naghmeh", "niloufar",
      "nahid", "elham", "elnaz", "azam", "akram", "afsaneh", "arezoo", "azadeh", "azita", "atena",
      "aida", "ava", "anahita", "anita", "arghavan", "bahareh", "bahar", "behnaz", "bita", "paria",
      "parisa", "parastoo", "parinaz", "parvin", "pegah", "taraneh", "tina", "tara", "samin",
      "sana", "hadis", "hadiseh", "hannaneh", "hosna", "hamideh", "khadijeh", "dorsa", "darya",
      "donya", "diba", "raheleh", "razieh", "reyhaneh", "roghayeh", "roya", "rana", "romina",
      "zohreh", "ziba", "zhaleh", "sahar", "samira", "somayeh", "samaneh", "sanaz", "setareh",
      "soosan", "soheila", "sepideh", "solmaz", "sogand", "sima", "shadi", "shabnam", "shaghayegh",
      "shirin", "shima", "shiva", "shahrzad", "shahnaz", "shahla", "sadaf", "sedigheh", "saba",
      "tahereh", "tayebeh", "tannaz", "atefeh", "asal", "ghazal", "ghazaleh", "faezeh", "fariba",
      "farzaneh", "fereshteh", "forough", "farideh", "fahimeh", "katayoun", "kimia", "kowsar",
      "ladan", "laleh", "leila", "leyli", "mahsa", "mahshid", "mahnaz", "mahtab", "mehri", "melika",
      "mona", "mina", "minoo", "mitra", "mozhgan", "mozhdeh", "marzieh", "marjan", "masoumeh",
      "maedeh", "mobina", "mohaddeseh", "mahboubeh", "mahya", "mahdieh", "mahdis", "niousha",
      "nika", "niki", "nafisheh", "hajar", "hanieh", "hedieh", "hasti", "helia", "homa", "haleh",
      "yasaman", "yasmin", "yeganeh", "yalda", "yekta", "yasna", "baran", "setayesh", "raha",
      "anna", "maria", "emma", "sophia", "olivia", "emily", "jessica", "laura", "lisa", "rachel",
      "julia", "hannah", "claire", "kate", "helen", "nina", "maya", "eva",
    )

  private val maleCompoundRoots =
    listOf("محمد", "علی", "امیر", "حسین", "حسن", "رضا", "مهدی", "احمد", "عباس", "حمید", "غلام", "عبدال", "الله")

  private val femaleCompoundRoots =
    listOf("فاطمه", "زهرا", "سادات", "مریم", "بانو", "گل", "ناز", "مهناز", "پری")

  /**
   * Normalizes Persian/Arabic letter variants (ي→ی, ك→ک, removes ZWNJ/tatweel/diacritics).
   */
  fun normalizePersian(raw: String): String {
    return raw
      .trim()
      .lowercase()
      .replace('ي', 'ی')
      .replace('ى', 'ی')
      .replace('ك', 'ک')
      .replace('ة', 'ه')
      .replace('ؤ', 'و')
      .replace('إ', 'ا')
      .replace('أ', 'ا')
      .replace('آ', 'ا')
      .replace("\u200c", "") // remove ZWNJ
      .replace("\u0640", "") // remove tatweel
      .replace(Regex("[\u064B-\u065F\u0670]"), "") // remove diacritics
  }

  /**
   * Infers [UserGender] automatically from a personnel full name.
   * Returns [UserGender.UNSPECIFIED] if the name is empty, generic (e.g. "کاربر مهمان"),
   * or genuinely ambiguous.
   */
  fun inferGender(fullName: String): UserGender {
    val cleaned =
      fullName
        .replace(Regex("[()\\-_,./\\\\|]+"), " ")
        .trim()
    if (cleaned.isEmpty()) return UserGender.UNSPECIFIED

    val lowerRaw = normalizePersian(cleaned)
    if (
      lowerRaw.contains("مهمان") ||
      lowerRaw.contains("بازدیدکننده") ||
      lowerRaw.contains("بازدید کننده") ||
      lowerRaw.contains("همکار پرسنل") ||
      lowerRaw == "guest" ||
      lowerRaw == "visitor"
    ) {
      return UserGender.UNSPECIFIED
    }

    val rawTokens = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }
    val normalizedTokens = rawTokens.map { normalizePersian(it) }.filter { it.isNotBlank() }
    if (normalizedTokens.isEmpty()) return UserGender.UNSPECIFIED

    // 1. Check explicit honorific titles first
    for (tok in normalizedTokens.take(3)) {
      if (tok in explicitFemaleTitles) return UserGender.FEMALE
      if (tok in explicitMaleTitles) return UserGender.MALE
    }

    // 2. Skip generic prefixes like مهندس/دکتر/سید to find the first given name token
    val firstNameIdx =
      normalizedTokens.indexOfFirst { tok ->
        tok !in neutralPrefixes && tok !in explicitMaleTitles && tok !in explicitFemaleTitles
      }
    if (firstNameIdx == -1) return UserGender.UNSPECIFIED

    val firstName = normalizedTokens[firstNameIdx]
    // Normalized versions of exact dictionaries (memoized lazily on first access)
    val normMale = normalizedMaleNames
    val normFemale = normalizedFemaleNames

    val isMaleExact = firstName in normMale
    val isFemaleExact = firstName in normFemale
    if (isMaleExact && !isFemaleExact) return UserGender.MALE
    if (isFemaleExact && !isMaleExact) return UserGender.FEMALE

    // Also try with two tokens concatenated (e.g., "محمد رضا" -> "محمدرضا", "فاطمه زهرا" -> "فاطمهزهرا")
    if (firstNameIdx + 1 < normalizedTokens.size) {
      val combined = firstName + normalizedTokens[firstNameIdx + 1]
      if (combined in normMale && combined !in normFemale) return UserGender.MALE
      if (combined in normFemale && combined !in normMale) return UserGender.FEMALE
    }

    // 3. Check normalized roots for compound Persian names
    val hasMalePrefix = firstNameIdx > 0 && normalizedTokens[firstNameIdx - 1] == "سید"
    if (hasMalePrefix && firstName !in normFemale) return UserGender.MALE

    val maleRootHit = normalizedMaleRoots.any { root -> firstName.startsWith(root) || firstName.endsWith(root) }
    val femaleRootHit = normalizedFemaleRoots.any { root -> firstName.startsWith(root) || firstName.endsWith(root) }
    if (maleRootHit && !femaleRootHit) return UserGender.MALE
    if (femaleRootHit && !maleRootHit) return UserGender.FEMALE

    return UserGender.UNSPECIFIED
  }

  private val normalizedMaleNames: Set<String> by lazy { maleExactNames.map { normalizePersian(it) }.toSet() }
  private val normalizedFemaleNames: Set<String> by lazy { femaleExactNames.map { normalizePersian(it) }.toSet() }
  private val normalizedMaleRoots: List<String> by lazy { maleCompoundRoots.map { normalizePersian(it) } }
  private val normalizedFemaleRoots: List<String> by lazy { femaleCompoundRoots.map { normalizePersian(it) } }
}
