<div dir="rtl">

# 🎮 آموزش ۰ تا ۱۰۰ خروجی گرفتن از Unity روی ویندوز و آپلود در مخزن

این راهنما دقیقاً مطابق اسکریپت‌های واقعی داخل [`unity_project/Assets/_Chadormalu/Editor/BuildAndroidExport.cs`](../unity_project/Assets/_Chadormalu/Editor/BuildAndroidExport.cs) و [`Packages/manifest.json`](../unity_project/Packages/manifest.json) نوشته شده است.

> **چرا لازم است شما روی ویندوز خروجی بگیرید؟**  
> محیط ابری ساخت اپلیکیشن (AI Studio) شامل **Unity Editor**، ماژول **IL2CPP** و ابزارهای تولید باینری یونیتی نیست؛ بنابراین خروجی `unityLibrary` باید روی سیستم ویندوز شما تولید شود و سپس وارد مخزن شود تا به ماژول `:app` اندروید لینک گردد.

---

## گام ۱: دانلود یا کلون پروژه روی یک مسیر کوتاه ویندوز

> **بسیار مهم (خطای Path Too Long در ویندوز):** هرگز پروژه را داخل پوشه‌هایی با نام فارسی، فاصله یا مسیر خیلی طولانی (مثل `Desktop/پروژه جدید چادرملو/...`) قرار ندهید!

1. یک پوشه کوتاه در ریشه درایو بسازید، مثلاً:
   ```text
   C:\ChadormaluApp\
   ```
2. مخزن گیت‌هاب را درون آن کلون یا اکسترکت کنید تا ساختار این‌گونه باشد:
   ```text
   C:\ChadormaluApp\
   ├── app\
   ├── dlc\
   ├── help\
   ├── settings.gradle.kts
   └── unity_project\   <-- این پوشه را در Unity Hub باز می‌کنیم
   ```

---

## گام ۲: بررسی نصب بودن تمام پیش‌نیازها در Unity Hub

1. **Unity Hub** را باز کنید و به بخش **Installs** بروید.
2. پروژه اکنون با **حالت سازگاری دوطرفه (`2022.1.24f1` و Unity 6 LTS)** تنظیم شده است (`unity_project/ProjectSettings/ProjectVersion.txt` روی **`2022.1.24f1`** و `URP` روی **`13.1.9`** پین شده‌اند؛ اگر بعداً روی Unity 6 LTS باز کردید کافی است `URP` را به `17.0.3` برگردانید).
   - روی دکمه چرخ‌دنده (⚙️) کنار نسخه یونیتی بزنید ← **`Add modules`**.
3. تیک همه موارد زیر باید **روشن (Installed)** باشد:
   - ✅ **Android Build Support**
     - ✅ **OpenJDK**
     - ✅ **Android SDK & NDK Tools**
4. برای بررسی مسیرها، بعد از باز شدن Unity Editor از منوی **`Edit → Preferences → External Tools`** مطمئن شوید گزینه‌های `JDK`، `Android SDK`، `Android NDK` و `Gradle` همگی روی **Installed with Unity (recommended)** هستند و هشدار قرمز ندارد.

> **یادآوری صادقانه:** خروجی `2022.1.24f1` برای تست و اتصال اولیه به برنامه کاملاً مناسب است، اما برای انتشار نهایی در Google Play (`targetSdk = 36` و الزام 16KB Page Size) در آینده از **Unity 6 LTS (`6000.0.x`)** استفاده کنید.

---

## گام ۳: باز کردن `unity_project` در Unity Hub

1. در Unity Hub روی **`Add` → `Add project from disk`** کلیک کنید.
2. **فقط پوشه `unity_project`** (نه کل `C:\ChadormaluApp`) را انتخاب کنید:
   ```text
   C:\ChadormaluApp\unity_project
   ```
3. نسخه Editor را روی **`2022.1.24f1`** (یا در صورت ارتقای آینده `6000.0.x`) تنظیم کرده و روی نام پروژه کلیک کنید تا باز شود.
4. **اولین اجرا چند دقیقه طول می‌کشد** تا یونیتی پکیج‌ها را دانلود و ایندکس کند:
   - پکیج **`com.unity.cloud.gltfast` نسخه `6.14.1`** از قبل در `Packages/manifest.json` ثبت شده است (سازگار با `2021.3.46f1+`).
   - پکیج **`com.unity.render-pipelines.universal` نسخه `13.1.9`** (مخصوص `2022.1.24f1`) از قبل ثبت شده است.
   - منتظر بمانید تا نوار پیشرفت پایین صفحه کاملاً تمام شود.

---

## گام ۴: تغییر پلتفرم به Android و بررسی تنظیمات

1. از منوی بالا: **`File → Build Profiles`** (یا در نسخه‌های قدیمی‌تر `Build Settings`).
2. پلتفرم **Android** را انتخاب کنید و روی **`Switch Platform`** بزنید. (اگر قبلاً روی Android است، این مرحله را رد کنید.)
3. وارد **`Edit → Project Settings → Player → Android`** شوید. اسکریپت خروجی ما بیشتر مقادیر را خودکار ست می‌کند، اما خوب است بدانید مقادیر هدف دقیقاً این‌ها هستند:
   - **Color Space:** `Linear`
   - **Graphics APIs:** `Vulkan` و `OpenGLES3` (به‌ترتیب)
   - **Minimum API Level:** `Android 7.0 (API 24)`
   - **Target API Level:** `API 36`
   - **Scripting Backend:** `IL2CPP`
   - **Target Architectures:** `ARM64`
   - **Export Project:** فعال (`true`)
   - **نکته حیاتی:** نام بسته داخلی کتابخانه را در یونیتی روی `com.unity3d.player` نگه دارید؛ `applicationId` برنامه اصلی (`com.aistudio.chadormalu.kmpqxz`) فقط در `app/build.gradle.kts` اندروید است و نباید دست بخورد!

---

## گام ۵: بازبینی کنسول و بررسی نبود خطای قرمز

1. از منوی بالا **`Window → General → Console`** را باز کنید (یا کلید `Ctrl + Shift + C`).
2. اگر خطای قرمز (`Error`) وجود دارد:
   - دکمه **`Clear`** را بزنید؛ اگر خطا دوباره برنگشت مشکلی نیست.
   - اگر خطای مربوط به `glTFast` داشتید، مطمئن شوید اینترنت/تحریم‌شکن برقرار است تا Package Manager پکیج `com.unity.cloud.gltfast` (`6.14.1`) را دانلود کند، سپس منوی `Assets → Refresh` را بزنید.

---

## گام ۶: اجرای دقیق منوهای ساخت صحنه، اعتبارسنجی و Export

در نوار منوی بالای Unity Editor یک منوی اختصاصی به نام **`Chadormalu`** وجود دارد. دقیقاً به ترتیب زیر عمل کنید:

### ۱) ساخت صحنه تولید (اجباری)
```text
Chadormalu → 1. Assemble Production Solar Plant Scene (Strict)
```
- تمام ۱۰ مدل `.glb` و ۱۸ بافت PBR را بررسی می‌کند.
- فایل `TerrainData` را روی دیسک ذخیره می‌کند (`Assets/_Chadormalu/Art/Generated/DesertGravelTerrain.asset`).
- صحنه تولید `Assets/_Chadormalu/Scenes/ChadormaluSolarPlant.unity` را به‌همراه تمام اسکریپت‌های پل ارتباطی، کاراکتر، دوربین، خودرو، کیفیت و بنچمارک می‌سازد.
- در Console پیام موفقیت بدون خطای قرمز را ببینید.

### ۲) (اختیاری ولی توصیه‌شده) ثبت اسکرین‌شات و بررسی سلامت بصری
```text
Chadormalu → Visual Validation → Run Scene Visual Hygiene Audit
Chadormalu → Visual Validation → 2. Capture Upgraded Viewpoints
```
- اسکرین‌شات‌ها درون `unity_project/Docs/Screenshots/` ذخیره می‌شوند تا کیفیت واقعی قبل از بیلد دیده شود.

### ۳) اعتبارسنجی پیش از خروجی
```text
Chadormalu → Validate Production Solar Plant Scene
```
این بررسی چک می‌کند که:
- هیچ اسکریپت گم‌شده (`Missing Script`) وجود نداشته باشد.
- تمام کامپوننت‌های اجباری (`AndroidBridgeReceiver`، `SolarPlantGameplayBootstrap`، `MobileTouchInput`، `PlayerMotor`، `CharacterAnimationDriver`، `ThirdPersonCameraController`، `ServiceVehicleController`، `InteractionScanner`، `InteractionPanelUI`، `QualityTierApplier`، `SolarPlantVisualQualityController`، `AdaptiveQualityGovernor`، `UnitySceneBenchmarkRunner` و `MainCamera`) متصل باشند.
- هیچ آبجکت موقت دارای نام `"Fallback"` در صحنه نباشد.
- گیم‌آبجکت پل ارتباطی `AndroidBridge` موجود باشد.
- در Console پیام سبز/سفید زیر را خواهید دید:
  ```text
  [Chadormalu] Pre-flight validation passed for 'Assets/_Chadormalu/Scenes/ChadormaluSolarPlant.unity'.
  ```

### ۴) گرفتن خروجی نهایی `unityLibrary`
```text
Chadormalu → Export Android unityLibrary (Production Solar Plant)
```
- به‌طور خودکار تنظیمات Player Settings (`Linear`, `Vulkan/OpenGLES3`, `minSdk 24`, `targetSdk 36`, `IL2CPP`, `ARM64`, `Export Project`) را اعمال می‌کند.
- چند دقیقه طول می‌کشد (در اولین بار ممکن است ۵ تا ۱۵ دقیقه زمان ببرد).
- پس از اتمام، در Console این پیام ظاهر می‌شود:
  ```text
  [Chadormalu] Exported production unityLibrary (...) to C:\ChadormaluApp\unity_export in XX.Xs
  ```

### (اختیاری) خروجی گرفتن با خط فرمان ویندوز (Batchmode)
اگر ترجیح می‌دهید بدون کلیک در UI خروجی بگیرید، در `Command Prompt` یا `PowerShell`:
```powershell
"C:\Program Files\Unity\Hub\Editor\6000.0.45f1\Editor\Unity.exe" -batchmode -quit -nographics -projectPath "C:\ChadormaluApp\unity_project" -buildTarget Android -executeMethod Chadormalu.Editor.BuildAndroidExport.ExportUnityLibrary -logFile "C:\ChadormaluApp\unity_export.log"
```

---

## گام ۷: خروجی کجا ساخته شد و چه فایل‌هایی ساخته می‌شوند؟

اسکریپت `BuildAndroidExport.cs` مقدار `ExportPath = "../unity_export"` دارد؛ یعنی دقیقاً **یک پوشه بالاتر از `unity_project`** (در ریشه مخزن شما):

```text
C:\ChadormaluApp\unity_export\
├── build.gradle
├── gradle.properties
├── local.properties          <-- آپلود نکنید!
├── settings.gradle
├── launcher\                 <-- اپلیکیشن تست مستقل یونیتی (نیاز نیست!)
└── unityLibrary\             <-- مهم‌ترین پوشه! همین را باید آپلود کنید
    ├── build.gradle
    ├── libs\
    │   └── unity-classes.jar
    └── src\
        └── main\
            ├── AndroidManifest.xml
            ├── assets\
            ├── jniLibs\arm64-v8a\   (کتابخانه‌های .so شامل libunity.so و libil2cpp.so)
            └── Il2CppOutputProject\
```

---

## گام ۸: دقیقاً کجا آپلود کنید و چه چیزهایی را آپلود نکنید؟

### ✅ فقط این را آپلود کنید:
- **پوشه `unity_export/unityLibrary/`** (که از مسیر `C:\ChadormaluApp\unity_export\unityLibrary\` ساخته شده است).

### روش اول (بهترین روش — مستقیم در GitHub):
1. پوشه `unity_export\unityLibrary\` را درون ریشه مخزن خود قرار دهید:
   ```text
   https://github.com/<نام-کاربری>/ChadormaluApp/tree/main/unity_export/unityLibrary
   ```
2. تغییرات را Commit و Push کنید.
3. **نکته حجم فایل‌ها:** اگر فایل `libil2cpp.so` یا دارایی‌ها بزرگ‌تر از **۱۰۰ مگابایت** بود، گیت‌هاب معمولی خطا می‌دهد. در این صورت:
   - یا از **Git LFS** استفاده کنید (`git lfs install` ← `git lfs track "*.so" "*.jar" "*.resource"`),
   - یا پوشه `unityLibrary` را **زیپ (`unityLibrary.zip`)** کنید و در یک **GitHub Release** (یا فایل آپلودی در چت/فضای ابری مستقیم) قرار دهید و لینک/فایل را ارسال کنید.

### روش دوم (ارسال فایل فشرده):
1. روی پوشه `unityLibrary` داخل `C:\ChadormaluApp\unity_export\` راست‌کلیک ← **`Compress to ZIP file`**.
2. مطمئن شوید نام آن `unityLibrary.zip` است و مستقیم پوشه `unityLibrary/` داخلش قرار دارد.

### ❌ این فایل‌ها و پوشه‌ها را هرگز آپلود نکنید!
| پوشه / فایل | دلیل |
| :--- | :--- |
| `unity_project/Library/` | کش بسیار سنگین (چند گیگابایتی)؛ یونیتی خودش می‌سازد |
| `unity_project/Temp/` | فایل‌های موقت هنگام اجرا |
| `unity_project/Logs/` | لاگ‌های محلی |
| `unity_project/obj/` و `Build/` | خروجی‌های موقت کامپایلر |
| `unity_export/local.properties` | مسیر SDK سیستم شما؛ نباید روی مخزن باشد |
| `unity_export/launcher/` | پروژه اجرایی تستی جداگانه یونیتی (ما اپلیکیشن اصلی `:app` را داریم) |

> **نکته:** اگر قبل از Push می‌خواهید پوشه `unity_export/unityLibrary/src/main/assets/` را هم ببینید، بدانید که این فایل‌ها دقیقاً دارایی‌های صحنه ۳D هستند و باید داخل `unityLibrary/` باقی بمانند.

---

## گام ۹: بعد از آپلود، دقیقاً چه اتفاقی می‌افتد؟

به‌محض اینکه پوشه `unity_export/unityLibrary/` در مخزن قرار گرفت و در چت اعلام کنید («خروجی یونیتی را آپلود کردم»):
1. ما ماژول `:unityLibrary` را به `settings.gradle.kts` اضافه می‌کنیم (با رعایت `RepositoriesMode.FAIL_ON_PROJECT_REPOS`).
2. وابستگی `implementation(project(":unityLibrary"))` را به `app/build.gradle.kts` متصل می‌کنیم (بدون هیچ تغییری در `applicationId = "com.aistudio.chadormalu.kmpqxz"` و `namespace = "com.example"` و `signingConfigs`).
3. فایل‌های manifest و تداخل احتمالی کتابخانه‌ها/ABI را تنظیم و تست بیلد (`compile_applet` + `testDebugUnitTest`) را اجرا می‌کنیم.
4. از آن لحظه `UnityWalkthroughActivity` به‌جای صفحه تشخیصی، **صحنه واقعی Unity 6 LTS URP** را در داخل اپلیکیشن اجرا خواهد کرد!

---

## 🧰 خطاهای رایج ویندوز و راه‌حل سریع

| پیام خطا | علت | راه‌حل |
| :--- | :--- | :--- |
| `com.unity.cloud.gltfast is missing` | پکیج glTFast دانلود یا شناخته نشده | در `Window → Package Manager` بررسی کنید `glTFast 6.14.1` نصب باشد؛ در `Packages/manifest.json` از قبل درج شده است |
| `Android NDK not found` / `JDK not found` | ماژول‌های فرعی Android نصب نیست | Unity Hub ← Installs ← چرخ‌دنده ← `Add modules` ← تیک `OpenJDK` و `Android SDK & NDK Tools` |
| `Path too long` / خطای `clang.exe` در IL2CPP | طولانی بودن مسیر یا وجود فاصله/حروف فارسی | کل پروژه را به `C:\ChadormaluApp\` منتقل کنید |
| `placeholder fallback GameObject found` | صحنه Fallback باز بوده است | منوی `Chadormalu → 1. Assemble Production Solar Plant Scene (Strict)` را بزنید |
| `missing MonoBehaviour script reference` | یک فایل `.cs` دچار خطای کامپایل شده | Console را باز کنید، اولین خطای قرمز را برطرف کنید تا یونیتی اسکریپت‌ها را ری‌کامپایل کند |
| خطای **GitHub file size limit (100MB)** | حجم بالای `libil2cpp.so` یا `assets` | از **Git LFS** یا آپلود **`unityLibrary.zip` در GitHub Releases** استفاده کنید |
| خطای `Building Library failed` یا کمبود فضا | پر شدن درایو C | حداقل **۱۵ تا ۲۰ گیگابایت** فضای خالی برای کش Unity و IL2CPP لازم است |

</div>
