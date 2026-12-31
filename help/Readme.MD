<div dir="rtl">

# 📚 مرکز آموزش کامل ۰ تا ۱۰۰ (`help/`)

به پوشه آموزش جامع **سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو** خوش آمدید!  
این مستندات به‌طور ویژه برای **شروع از صفر (حتی برای کاربران مبتدی)** نوشته شده‌اند تا بدون سردرگمی بتوانید پروژه را روی **ویندوز** باز کنید، از **Unity 6 LTS** خروجی اندروید بگیرید، در **Android Studio** کدنویسی و کامپایل کنید، بخش‌های مختلف اپلیکیشن را بشناسید و محتوای `dlc/` را بدون نیاز به ساخت دوباره APK به‌روزرسانی کنید.

> **یادآوری مهم:** این پوشه فقط مستندات آموزشی است و هیچ تغییری در کد یا نسخه اپلیکیشن (`93.0`) ایجاد نمی‌کند.

---

## 🗺️ فهرست راهنماها (به ترتیب مطالعه)

| شماره | فایل راهنما | چه چیزی یاد می‌گیرید؟ | مناسب چه کسی؟ |
| :---: | :--- | :--- | :--- |
| **۰۱** | **[01_UNITY_EXPORT_AND_UPLOAD.md](01_UNITY_EXPORT_AND_UPLOAD.md)** | آموزش ۰ تا ۱۰۰ خروجی گرفتن از **Unity 6 LTS روی ویندوز**، مسیر خروجی `unity_export/unityLibrary`، چک‌لیست فایل‌های مجاز/ممنوع برای آپلود، و نحوه قرار دادن در گیت‌هاب برای اتصال به اپ | اگر Unity را نصب کرده‌اید و می‌خواهید خروجی ۳D واقعی بگیرید |
| **۰۲** | **[02_ANDROID_STUDIO_GUIDE.md](02_ANDROID_STUDIO_GUIDE.md)** | آموزش منوها، پنل‌ها، ساختار کدهای Kotlin/Compose، کدنویسی استاندارد، اجرا، لاگ‌گیری و ساخت **APK / AAB / تست** در **Android Studio** | اگر می‌خواهید کد اپ را بخوانید، ویرایش کنید یا خروجی نصبی بگیرید |
| **۰۳** | **[03_UNITY_EDITOR_AND_MENUS.md](03_UNITY_EDITOR_AND_MENUS.md)** | معرفی پنل‌های **Unity Editor**، جدول کامل **۷ منوی اختصاصی `Chadormalu/...`**، صحنه‌ها (`ChadormaluPoc` و `ChadormaluSolarPlant`)، اسکریپت‌ها، تولید مجدد مدل‌ها و پل JSON نسخه ۱ | اگر می‌خواهید محیط ۳D، مدل‌ها و نورپردازی را در یونیتی ویرایش کنید |
| **۰۴** | **[04_APP_SECTIONS_AND_DLC_GUIDE.md](04_APP_SECTIONS_AND_DLC_GUIDE.md)** | نقشه کامل **صفحات و منوهای داخل اپلیکیشن** (صفحه اصلی، منوی شیشه‌ای ۳×۶، تنظیمات ۸ تایی، هوش مصنوعی، آمار تولید، تور مجازی، اخبار) و آموزش به‌روزرسانی **`dlc/`** بدون کامپایل دوباره | اگر می‌خواهید بخش‌های اپ را بشناسید یا آزمون/کتابخانه/اخبار/۳D را آپدیت کنید |

---

## ⚡ مسیر سریع بر اساس هدف شما

### سناریو ۱: «یونیتی را روی ویندوز نصب کردم، فقط می‌خواهم خروجی بگیرم و آپلود کنم»
1. مستقیماً سراغ **[01_UNITY_EXPORT_AND_UPLOAD.md](01_UNITY_EXPORT_AND_UPLOAD.md)** بروید.
2. پوشه `unity_project/` را در **Unity Hub** با نسخه **`6000.0.45f1`** باز کنید.
3. از منوی بالای یونیتی **`Chadormalu → 1. Assemble Production Solar Plant Scene (Strict)`** و سپس **`Chadormalu → Export Android unityLibrary (Production Solar Plant)`** را بزنید.
4. فقط پوشه **`unity_export/unityLibrary/`** (بدون `Library/` و `Temp/`) را در گیت‌هاب پوش یا زیپ کنید.

### سناریو ۲: «می‌خواهم در Android Studio پروژه را کامپایل یا ویرایش کنم»
1. به **[02_ANDROID_STUDIO_GUIDE.md](02_ANDROID_STUDIO_GUIDE.md)** مراجعه کنید.
2. پوشه **ریشه مخزن** (که `settings.gradle.kts` در آن است) را در Android Studio باز کنید.
3. دستورات کلیدی:
   - بیلد تستی: `./gradlew :app:assembleDebug`
   - اجرای تست‌ها: `./gradlew :app:testDebugUnitTest`
   - خروجی گوگل‌پلی: `./gradlew :app:bundleRelease`

### سناریو ۳: «می‌خواهم اخبار، آزمون، کتابخانه، سورس ۳D یا پک صوتی را عوض کنم بدون ساخت APK»
1. بخش `dlc/` در **[04_APP_SECTIONS_AND_DLC_GUIDE.md](04_APP_SECTIONS_AND_DLC_GUIDE.md)** و همچنین [`../dlc/Readme.MD`](../dlc/Readme.MD) را بخوانید.

---

## ⚠️ قوانین طلایی که نباید بشکنید

- **شناسه بسته (`applicationId`):** همواره باید `com.aistudio.chadormalu.kmpqxz` باقی بماند (در Play Console ثبت شده است).
- **فضای نام (`namespace`):** همواره باید `com.example` باقی بماند.
- **امضای برنامه (`signingConfigs` و `debug.keystore*`):** هرگز دستکاری یا حذف نکنید.
- **نسخه پروژه در GitHub:** از افزودن پوشه‌های سنگین موقت مثل `Library/`، `Temp/`، `Logs/`، `obj/` و `Build/` درون مخزن اکیداً خودداری کنید.
- **فایل `local.properties`:** روی مخزن گیت‌هاب کامیت نکنید (فقط محلی روی سیستم خودتان است).

---

## 🔗 پیوند به مستندات تکمیلی مخزن

- [صفحه اصلی معرفی مخزن (`Readme.MD`)](../Readme.MD)
- [راهنمای پروژه یونیتی (`unity_project/Readme.MD`)](../unity_project/Readme.MD)
- [جزئیات فنی و معماری اتصال یونیتی (`docs/UNITY_INTEGRATION_ARCHITECTURE.md`)](../docs/UNITY_INTEGRATION_ARCHITECTURE.md)
- [گزارش کیفیت بصری و پروفایلینگ (`unity_project/VISUAL_QUALITY_AND_PROFILING_REPORT.md`)](../unity_project/VISUAL_QUALITY_AND_PROFILING_REPORT.md)
- [مرکز بسته‌های قابل‌بروزرسانی (`dlc/Readme.MD`)](../dlc/Readme.MD)

</div>
