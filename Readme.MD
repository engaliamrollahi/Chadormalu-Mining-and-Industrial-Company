<div dir="rtl">

# اپلیکیشن جامع شرکت معدنی و صنعتی چادرملو (کچاد)

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Version](https://img.shields.io/badge/Version-27.0-F59E0B?style=flat-square)
![MinSDK](https://img.shields.io/badge/MinSDK-24%20%7C%20TargetSDK-36-0F766E?style=flat-square)

یک اپلیکیشن اندرویدی بومی مهندسی، آموزشی و کاربردی برای معرفی کامل زنجیره ارزش **شرکت معدنی و صنعتی چادرملو** (از استخراج سنگ‌آهن در معدن تا گندله‌سازی، احیا مستقیم، فولادسازی و نیروگاه‌های سیکل ترکیبی و خورشیدی)، همراه با **موتور طراحی سه‌بعدی فیروزه‌ای و چوب سلطنتی**، **استودیوی هوش مصنوعی دوگانه (Gemini + OpenAI ChatGPT) و گوینده ابری AI TTS**، **پروفایل و همگام‌سازی ابری Firebase**، **۹۳ قهرمان و تالار ۱۰۰ دستاورد**، **موتور صدا و موسیقی آفلاین** و **بسته‌بندی و اشتراک‌گذاری همگانی برنامه**.

---

## ویژگی‌ها و قابلیت‌های کلیدی (نسخه ۲۷.۰)

| بخش | توضیحات و قابلیت‌ها |
| :--- | :--- |
| **هویت بصری سه‌بعدی و تم‌سازی** | پشتیبانی کامل **Edge-to-Edge**، `WindowInsets` و تغییر خودکار جهت **RTL/LTR**؛ ناوبری تطبیقی (`NavigationBar` در گوشی و `NavigationRail` در تبلت/تاشو)؛ طراحی کاشی فیروزه‌ای و چوب سلطنتی (`RoyalGeometricBackdrop`، `Elevated3DBevelCard`، `SectionCrownHeader`، `BouncyActionButton`)؛ **۱۰+۱ پالت رنگی آماده + انتخاب‌گر زنده Hex**، **۶ فونت باندل‌شده (`Vazirmatn`، `Lalezar`، `Readex Pro`، `Rubik`، `Noto Naskh`، `Amiri`) + فونت سیستم + وارد کردن `.ttf`/`.otf` دلخواه**، **۳ زبان زنده (فارسی رسمی، فارسی خودمونی متناسب با سن و جنسیت، انگلیسی)**، ۳ حالت گوشه کارت، پیش‌تنظیم سرعت، سطح انیمیشن، کیفیت گرافیک و **ذخیره باتری** |
| **استودیوی تنظیمات حرفه‌ای** | نوار خلاصه وضعیت زنده در بالا + **پایشگر زنده VPN** (با دو `NetworkCallback` مجزا برای شبکه اصلی و تونل VPN)؛ ۶ فیلتر افقی و کارت‌های آکاردئونی کشویی؛ مشاور متنی AI؛ و **بازنشانی سه‌گانه** (ظاهر و صدا / آمار و کارنامه / بازنشانی کامل) |
| **هوش مصنوعی دوگانه و AI TTS** | جابه‌جایی زنده بین **Google Gemini** (`Firebase.ai` + App Check و Failover خودکار) و **OpenAI ChatGPT** (پخش جریانی SSE با پشتیبانی `BuildConfig`/Secrets)؛ ۷ لحن شخصیت‌پردازی با پیش‌نمایش زنده؛ **گوینده ابری AI TTS** با پخش قطعه‌ای و پیش‌بارگذاری همزمان برای فارسی (`fa-IR`) و انگلیسی (`en-US`/`en-GB`/`en-IN`) و **خوش‌آمدگویی صوتی هوشمند** |
| **پروفایل، احراز هویت و تالار ۱۰۰ دستاورد** | **ورود رسمی گوگل** (Jetpack `CredentialManager`) + استخراج JWT + همگام‌سازی امن **Cloud Firestore**؛ ورود با نام کاربری/رمز یا `+98` + مودال کد ۶ رقمی 2FA؛ تاریخ تولد **شمسی (جلالی)** و محاسبه سن؛ انتخاب‌گر آواتار ۳بخشی (گالری Photo Picker + ۱۲ آواتار مدرن سه‌بعدی + **۹۳ قهرمان بازی** در ۳ ژانر)؛ سیستم **سکه و نوار انرژی ۱۵ تایی**؛ کارنامه حرفه‌ای با تحلیل AI و **تالار ۱۰۰ دستاورد** |
| **موتور صدا، موسیقی و اشتراک‌گذاری** | موتور سنتز صوتی آفلاین (**۲۰ قطعه موسیقی** در ۵ ژانر + **۸ بسته SFX**) با تنظیم ولوم مجزا، لرزش لمسی، بیداری صفحه‌نمایش و تأیید پیش از خروج؛ **خروجی همگانی برنامه (APK / XAPK / بسته آرشیوی AAB)** در پوشه `Downloads` با **۴ معماری (`armeabi-v7a`، `arm64-v8a`، `x86`، `x86_64`)** و اشتراک‌گذاری امن با `FileProvider` |
| **درباره، تاریخچه ۱۰تایی و راهنما** | معرفی توسعه‌دهنده (**علی امراللهی**)، بخش حمایت مالی کافه‌تی و نمونه کارها، کارت‌های استور (پلی، کافه‌بازار، مایکت، گیت‌هاب)، بررسی زنده نسخه جدید از **GitHub Releases**، تاریخچه ۱۰تایی تغییرات (نسخه‌های ۱۸.۰ تا ۲۷.۰) با خلاصه‌ساز و **پیش‌بین AI نسخه بعدی** و بخش راهنما با پرسش‌وپاسخ AI |
| **واحدهای چادرملو، کتابخانه و سامانه‌ها** | تمام صفحات تخصصی معدن، گندله‌سازی، احیا مستقیم، فولادسازی، سیکل ترکیبی (۱۸ اسلاید)، نیروگاه خورشیدی امید + سولارواش، **۲۶ تجهیز با تصویر و دیتاشیت**، واژه‌نامه ۷۵ اصطلاحی، اسکنر/سازنده بارکد و مرورگر درون‌برنامه‌ای سامانه‌ها با اتوفیل گوگل و سامسونگ |

---

## فناوری‌ها و معماری پروژه

- **زبان و UI:** Kotlin، Jetpack Compose، Material Design 3، Edge-to-Edge، StateFlow + ViewModel + Coroutines + DataStore Preferences
- **ناوبری:** Navigation Compose با کلیدهای `@Serializable` و پشتیبانی کامل `BackHandler`
- **بک‌اند و هوش مصنوعی:** Firebase Authentication (Credential Manager Google Sign-In)، Cloud Firestore (همگام‌سازی امن با قوانین zero-trust)، Firebase AI Logic (`Firebase.ai`) + App Check، و OpenAI SSE Client
- **دوربین، بارکد و رسانه:** CameraX، ML Kit Barcode Scanning، ZXing Core، Photo Picker (`PickVisualMedia`) بدون نیاز به مجوزهای ذخیره‌سازی

---

## راه‌اندازی و اجرا

1. مخزن را کلون کرده و پروژه را در **Android Studio** (دارای JDK 17 و Android SDK 36) باز کنید.
2. فایل `app/google-services.json` برای پروژه Firebase پیکربندی شده است. برای استفاده اختیاری از مدل‌های **OpenAI ChatGPT**، مقدار `OPENAI_API_KEY` را در پنل **Secrets** در AI Studio (یا فایل `.env` محلی مطابق `.env.example`) وارد کنید؛ سرویس **Google Gemini** بدون نیاز به کلید API و از طریق **Firebase AI Logic + App Check** به‌صورت خودکار کار می‌کند.
3. برای ساخت APK سازگار با تمام دستگاه‌ها (اندروید ۷.۰ به بالا):

```bash
gradle :app:assembleDebug
```

---

## توسعه‌دهنده و ارتباط

طراحی و توسعه توسط **علی امراللهی**

- **تلگرام:** [@EngAliAmr](https://t.me/EngAliAmr)
- **وب‌سایت:** [engaliamrollahi.github.io](https://engaliamrollahi.github.io)
- **گیت‌هاب:** [github.com/EngAliAmrollahi](https://github.com/EngAliAmrollahi)

</div>
