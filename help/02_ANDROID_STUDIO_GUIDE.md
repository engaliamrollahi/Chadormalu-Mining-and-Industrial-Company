<div dir="rtl">

# 🤖 آموزش ۰ تا ۱۰۰ کار با Android Studio (کدنویسی، منوها و کامپایل)

این راهنما برای کسی نوشته شده که می‌خواهد پروژه **سوپر اپلیکیشن چادرملو** (`com.aistudio.chadormalu.kmpqxz`) را داخل **Android Studio** باز کند، کدهای Kotlin و Jetpack Compose را بفهمد و تغییر دهد، و فایل `APK` / `AAB` بسازد.

---

## گام ۱: باز کردن پروژه و همگام‌سازی Gradle

1. **Android Studio** (جدیدترین نسخه پایدار) را باز کنید.
2. روی **`Open`** بزنید و **پوشه ریشه مخزن** (همان جایی که `settings.gradle.kts` و `app/` قرار دارند) را انتخاب کنید:
   ```text
   C:\ChadormaluApp\
   ```
   > **دقت کنید:** اینجا برعکس یونیتی است! در Android Studio ریشه پروژه را باز می‌کنیم، نه `unity_project/` و نه `app/`.
3. منتظر بمانید نوار **Gradle Sync** در پایین صفحه کامل شود (نیازمند اینترنت است تا کتابخانه‌ها از Google و MavenCentral دریافت شوند).
4. اگر پیام `JDK` یا `Gradle Sync failed` دیدید:
   - **`File → Settings → Build, Execution, Deployment → Build Tools → Gradle`**
   - گزینه **Gradle JDK** را روی `Embedded JDK` / `jbr-17` یا `jbr-21` قرار دهید و دوباره **`Sync Now`** (آیکون فیل کوچک بالا راست) را بزنید.

---

## گام ۲: آشنایی با منوها و پنل‌های مهم Android Studio

| بخش / منو | جایگاه | کاربرد برای مبتدی |
| :--- | :--- | :--- |
| **Project Panel** | ستون چپ | مرور پوشه‌ها و فایل‌ها (برای دیدن ساختار واقعی روی حالت **`Project`** بگذارید، نه فقط `Android`) |
| **Sync Project with Gradle Files** | آیکون فیل بالا راست | بعد از هر تغییر در `build.gradle.kts` یا `libs.versions.toml` باید زده شود |
| **Build Variants** | تب پایین/چپ | انتخاب بین حالت **`debug`** (تست) و **`release`** (انتشار نهایی) |
| **Run (▶️)** | نوار بالا | نصب و اجرای اپ روی گوشی متصل (USB Debugging) یا امولاتور |
| **Logcat** | پنل پایین | دیدن خطاها، کرش‌ها و لاگ‌های زنده اپ هنگام اجرا روی گوشی |
| **Build → Generate App Bundles or APKs** | منوی بالا | ساخت سریع فایل `.apk` یا `.aab` از طریق رابط گرافیکی |
| **Build → Generate Signed App Bundle or APK** | منوی بالا | امضا کردن فایل نهایی با Keystore برای انتشار در گوگل‌پلی |
| **Terminal** | پنل پایین | اجرای مستقیم دستورات `./gradlew` (در ویندوز: `.\gradlew.bat`) |
| **Version Control / Git** | منوی بالا یا تب چپ | دیدن تغییرات، Commit و Push کردن روی گیت‌هاب |

---

## گام ۳: ساختار کدهای پروژه (`app/src/main/java/com/example/`)

معماری پروژه **MVVM + Clean Modular** است و تمام فایل‌ها زیر ۵۰۰ خط نگه داشته شده‌اند تا خواندنشان برای مبتدی ساده باشد:

```text
app/src/main/java/com/example/
├── ChadormaluApp.kt       # کلاس Application (راه‌اندازی اولیه اپ)
├── MainActivity.kt        # نقطه شروع نمایش Compose و مدیریت Edge-to-Edge
├── model/                 # مدل‌های داده (سایت‌ها، تجهیزات، پرسنل، آمار)
├── data/                  # مخازن داده، DataStore تنظیمات و فایل‌های JSON
├── viewmodel/             # مدیریت وضعیت (StateFlow) و منطق بین UI و داده
├── navigation/            # مسیرهای تایپ‌سیف (Navigation Compose) و BackHandler
├── ai/                    # استودیوی Google Gemini (Firebase AI Logic + پرامپت سمت‌محور)
├── audio/                 # گوینده آنلاین Cloud TTS و موتور آفلاین Android TTS
├── dlc/                   # مدیر دانلود و بررسی هش SHA-256 برای dlc/ (فقط داده)
├── graphics/              # کاتالوگ ۱۰ سطح گرافیک، بنچمارک OpenGL ES و کیفیت تطبیقی
├── walkthrough/           # پل ارتباطی JSON نسخه ۱ با UnityWalkthroughActivity
├── i18n/                  # پشتیبانی دو زبانه فارسی / انگلیسی
├── util/                  # ابزارهای کمکی (تشخیص جنسیت، تقویم شمسی، ولیدیشن ورود و...)
└── ui/
    ├── screens/           # صفحات اصلی (Home, Settings, Profile, AI, News, VirtualTour...)
    ├── components/        # ویجت‌های قابل استفاده مجدد (کارت‌ها، منوی شیشه‌ای، دکمه‌ها)
    ├── walkthrough3d/     # موتور سه‌بعدی OpenGL ES بومی با مقیاس واقعی گوگل‌مپ
    └── theme/             # Theme.kt، رنگ‌ها، تایپوگرافی و فونت‌های محلی
```

### کجا برای هر کار بروید؟
- **ویرایش متن‌های فارسی یا نام برنامه:** `app/src/main/res/values/strings.xml` (و همگام‌سازی `name` در `metadata.json` ریشه).
- **اضافه کردن/تغییر تصاویر:** `app/src/main/res/drawable/`.
- **تغییر رنگ‌ها و فونت‌ها:** `app/src/main/java/com/example/ui/theme/`.
- **اضافه کردن یک صفحه جدید:**
  1. یک فایل Composable جدید در `ui/screens/` بسازید.
  2. مسیر آن را در `navigation/` تعریف کنید.
  3. داخل صفحه‌های فرعی `BackHandler` قرار دهید تا دکمه بازگشت اندروید درست کار کند.
  4. برای دکمه‌ها و کنترل‌های تعاملی حداقل اندازه لمسی **`48.dp`** و `contentDescription` و `Modifier.testTag("...")` بگذارید.
- **قانون مهم کدنویسی UI:** هیچ‌وقت رنگ Hex را داخل Composable هاردکد نکنید؛ از `MaterialTheme.colorScheme` و `LocalAppVisualConfig` استفاده کنید تا با تغییر تنظیمات تم/رنگ کاربر، صفحه جدید هم خودکار هماهنگ شود.

---

## گام ۴: دستورات کامپایل و تست (در Terminal)

در ویندوز (PowerShell یا CMD) به جای `./gradlew` بنویسید `.\gradlew.bat`:

| کار | دستور لینوکس/مک | دستور ویندوز |
| :--- | :--- | :--- |
| **ساخت APK تستی (Debug)** | `./gradlew :app:assembleDebug` | `.\gradlew.bat :app:assembleDebug` |
| **اجرای تمام تست‌های واحد (JVM)** | `./gradlew :app:testDebugUnitTest` | `.\gradlew.bat :app:testDebugUnitTest` |
| **ساخت AAB انتشار (Release)** | `./gradlew :app:bundleRelease` | `.\gradlew.bat :app:bundleRelease` |
| **ساخت APK انتشار (Release)** | `./gradlew :app:assembleRelease` | `.\gradlew.bat :app:assembleRelease` |

### محل ذخیره فایل‌های ساخته‌شده:
- **APK تستی:** `app\build\outputs\apk\debug\app-debug.apk`
- **APK انتشار:** `app\build\outputs\apk\release\`
- **AAB گوگل‌پلی:** `app\build\outputs\bundle\release\app-release.aab`

---

## گام ۵: افزایش نسخه هنگام انتشار در گوگل‌پلی

هر بار که می‌خواهید فایل جدیدی در **Google Play Console** آپلود کنید، باید در `app/build.gradle.kts` عدد **`versionCode`** را بزرگ‌تر از آخرین نسخه آپلودشده در کنسول کنید:
```kotlin
versionCode = 94      // مثال برای نسخه بعدی (فعلی: 93)
versionName = "94.0"
```

### ⚠️ موارد کاملاً ممنوع:
1. هرگز **`applicationId = "com.aistudio.chadormalu.kmpqxz"`** را تغییر ندهید (پلی‌کنسول برنامه را قبول نمی‌کند).
2. هرگز **`namespace = "com.example"`** را تغییر ندهید (کل ایمپورت‌های `R` می‌شکند).
3. هرگز **`signingConfigs`** یا فایل‌های **`debug.keystore*`** را حذف یا تغییر ندهید.
4. کلیدهای محرمانه و API Key را در کد هاردکد نکنید. (هوش مصنوعی جمنای با **Firebase AI Logic** بدون API Key متصل می‌شود.)
5. فایل `local.properties` را هرگز به گیت‌هاب Push نکنید.

---

## گام ۶: بررسی خطاها با Logcat (وقتی اپ روی گوشی اجرا نمی‌شود)

1. در پنل پایین **Logcat** را باز کنید.
2. گوشی خودتان را با فیلتر نام پکیج انتخاب کنید:
   ```text
   package:com.aistudio.chadormalu.kmpqxz
   ```
3. اگر کرش کرد، فیلتر `level:error` را اضافه کنید و خط قرمز با عبارت `FATAL EXCEPTION` را بخوانید؛ دقیقاً نام فایل Kotlin و شماره خط خطا را به شما نشان می‌دهد.

</div>
