<div dir="rtl">

# 📱 پوشه `app/` — ماژول اصلی برنامه اندروید (Android App Module)

این پوشه قلب اصلی سوپر اپلیکیشن چادرملو است. تمام کدهای **Kotlin / Jetpack Compose**، تصاویر، فونت‌ها، تنظیمات بیلد و تست‌های واحد داخل همین پوشه قرار دارند.

---

## 🗂️ راهنمای محتویات

| فایل یا پوشه | توضیح ساده |
| :--- | :--- |
| `build.gradle.kts` | تنظیمات نسخه (`versionCode`/`versionName`)، SDKها، کتابخانه‌ها و امضای برنامه |
| `google-services.json` | فایل اتصال خودکار به Firebase (هوش مصنوعی جمنای، احراز هویت و Firestore) |
| `proguard-rules.pro` | قوانین فشرده‌سازی و محافظت کد در نسخه نهایی (`Release`) |
| `src/main/java/com/example/` | کل کدهای برنامه — [راهنمای کامل](src/main/java/com/example/Readme.MD) |
| `src/main/res/` | تصاویر (`drawable/`)، فونت‌ها (`font/`)، آیکون برنامه و متن‌ها (`values/strings.xml`) |
| `src/main/assets/` | فایل‌های JSON کتابخانه فنی آفلاین — [راهنمای کامل](src/main/assets/Readme.MD) |
| `src/test/` | تست‌های خودکار JVM و Robolectric |

---

## 🚀 آموزش ۰ تا ۱۰۰ کامپایل کردن پروژه (مخصوص مبتدی‌ها)

### قدم ۱: نصب ابزارهای مورد نیاز
1. **Android Studio** (جدیدترین نسخه پایدار) را نصب کنید.
2. داخل Android Studio، منوی **File ← Open** را بزنید و پوشه اصلی مخزن را انتخاب کنید.
3. صبر کنید تا نوار پایین صفحه (`Gradle Sync`) به پایان برسد و کتابخانه‌ها دانلود شوند.

### قدم ۲: تنظیم نسخه برنامه
هر زمان نسخه جدید می‌سازید، داخل `app/build.gradle.kts` فقط این دو خط را عوض کنید (به `applicationId` و `signingConfigs` دست نزنید):
```kotlin
versionCode = 89
versionName = "89.0"
```

### قدم ۳: ساخت APK تستی و اجرای تست‌ها
در ترمینال داخل Android Studio بزنید:
```bash
# ساخت نسخه Debug برای نصب روی گوشی
./gradlew :app:assembleDebug

# اجرای کل تست‌های خودکار برنامه
./gradlew :app:testDebugUnitTest
```
فایل نصبی `app-debug.apk` در مسیر زیر ساخته می‌شود:
`app/build/outputs/apk/debug/app-debug.apk`

### قدم ۴: ساخت بسته نهایی گوگل‌پلی (AAB)
```bash
./gradlew :app:bundleRelease
```
برای نسخه نهایی (`Release`) متغیرهای امضای کلید (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) باید از طریق محیط امن تنظیم شوند.

</div>
