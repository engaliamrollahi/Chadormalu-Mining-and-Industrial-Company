<div dir="rtl">

# 🧩 آموزش ۰ تا ۱۰۰ پنل‌ها، اسکریپت‌ها و منوهای Unity Editor

این راهنما تمام بخش‌های مهم پروژه [`unity_project/`](../unity_project/Readme.MD) و **تمام ۷ منوی اختصاصی `Chadormalu/...`** در Unity Editor را برای مبتدی‌ها و توسعه‌دهندگان ۳D توضیح می‌دهد.

---

## ۱. آشنایی با پنل‌های اصلی Unity Editor

| پنل | جایگاه پیش‌فرض | چه کاری انجام می‌دهد؟ |
| :--- | :--- | :--- |
| **Hierarchy** | چپ | فهرست تمام آبجکت‌های داخل صحنه باز فعلی (`Terrain`، ساختمان‌ها، `AndroidBridge`، کاراکتر، خودرو، دوربین) |
| **Scene** | وسط | نمای ویرایشی سه‌بعدی برای حرکت آزاد (راست‌کلیک + `WASD`) و جابه‌جایی مدل‌ها |
| **Game** | کنار Scene | دقیقاً همان چیزی که کاربر در موبایل می‌بیند (وقتی دکمه **Play ▶️** را بزنید فعال می‌شود) |
| **Inspector** | راست | تنظیمات و اسکریپت‌های متصل به هر آبجکت انتخاب‌شده |
| **Project** | پایین | درخت فایل‌های پروژه داخل پوشه `Assets/` (مشابه Project Panel در Android Studio) |
| **Console** | تب کنار Project | پیام‌های سبز/زرد/قرمز اسکریپت‌ها و گزارش اعتبارسنجی بیلد |
| **Package Manager** | `Window → Package Manager` | مدیریت پکیج‌ها؛ برای ما دو پکیج کلیدی `glTFast (6.14.1)` و `URP (17.0.3)` اینجا هستند |

---

## ۲. جدول کامل ۷ منوی اختصاصی `Chadormalu/...` در نوار بالا

تمام این منوها توسط اسکریپت‌های پوشه `Assets/_Chadormalu/Editor/` ساخته می‌شوند:

| مسیر منو | فایل اسکریپت | کاربرد |
| :--- | :--- | :--- |
| **`Chadormalu → 1. Assemble Production Solar Plant Scene (Strict)`** | `SolarPlantEnvironmentBuilder.cs` | بازسازی دقیق و سخت‌گیرانه صحنه تولید `ChadormaluSolarPlant.unity` با مدل‌های واقعی `.glb`، ۱۸ بافت PBR، `TerrainData` پایدار و تمام کنترلرها (در صورت نبود حتی یک فایل خطا می‌دهد) |
| **`Chadormalu → 2. Assemble Dev Fallback Scene (Allow Primitives)`** | `SolarPlantEnvironmentBuilder.cs` | صرفاً برای تست سریع توسعه با اشکال هندسی ساده (خروجی Production با این صحنه **مسدود** می‌شود) |
| **`Chadormalu → Validate Production Solar Plant Scene`** | `BuildAndroidExport.cs` | اجرای کامل چک‌لیست ایمنی پیش از خروجی: نبود `Missing Script`، اتصال تمام کامپوننت‌های اجباری، ذخیره بودن `TerrainData`، نبود آبجکت `Fallback` و وجود `AndroidBridge` |
| **`Chadormalu → Export Android unityLibrary (Production Solar Plant)`** | `BuildAndroidExport.cs` | بازسازی صحنه تولید + اعتبارسنجی + تنظیم خودکار Player Settings (`Linear`, `Vulkan/OpenGLES3`, `API 24..36`, `IL2CPP`, `ARM64`) + Export به پوشه `../unity_export/` |
| **`Chadormalu → Visual Validation → 1. Capture Baseline Viewpoints`** | `VisualValidationCaptureTool.cs` | ثبت ۴ تصویر PNG از زوایای ثابت برای مقایسه **قبل** از تغییرات بصری در `Docs/Screenshots/baseline/` |
| **`Chadormalu → Visual Validation → 2. Capture Upgraded Viewpoints`** | `VisualValidationCaptureTool.cs` | ثبت همان ۴ زاویه ثابت برای مقایسه **بعد** از تغییرات بصری در `Docs/Screenshots/upgraded/` |
| **`Chadormalu → Visual Validation → Run Scene Visual Hygiene Audit`** | `VisualValidationCaptureTool.cs` | بررسی سلامت متریال‌ها (نبود متریال صورتی/خطا)، نسبت `near/far` دوربین برای جلوگیری از Z-fighting و تعداد اشیای شفاف |

---

## ۳. ساختار پوشه‌های مهم داخل `unity_project/`

```text
unity_project/
├── Packages/manifest.json              # پکیج‌های glTFast 6.14.1 و URP 13.1.9 (مناسب 2022.1.24f1)
├── ProjectSettings/ProjectVersion.txt  # نسخه Unity: 2022.1.24f1 (دارای #if سازگار با Unity 6 LTS)
├── Tools/generate_solar_plant_assets.py # اسکریپت پایتون برای تولید مجدد مدل‌ها و بافت‌ها
└── Assets/_Chadormalu/
    ├── Art/
    │   ├── Models/                     # ۱۰ مدل ماژولار .glb (پنل، اینورتر، ترانس، کنترل، خودرو و...)
    │   ├── Textures/                   # ۱۸ بافت PBR (Albedo, Normal, Metallic/Roughness)
    │   └── Generated/                  # DesertGravelTerrain.asset (داده پایدار زمین)
    ├── Editor/                         # ۴ اسکریپت منوهای بالا و ابزار Export
    ├── Scenes/
    │   ├── ChadormaluPoc.unity         # صحنه اولیه پروتوتایپ
    │   └── ChadormaluSolarPlant.unity  # صحنه نهایی تولید (ساخته‌شده با منوی 1)
    ├── Scripts/
    │   ├── Bridge/                     # پل ارتباطی JSON نسخه ۱ با اندروید (AndroidBridge)
    │   ├── Environment/                # تنظیمات چیدمان و سازنده محیط نیروگاه خورشیدی
    │   ├── Gameplay/                   # موتور حرکت کاراکتر، انیمیشن و دوربین سوم‌شخص
    │   ├── Graphics/                   # ۱۰ سطح کیفیت، کنترلر URP، بنچمارک و حاکم تطبیقی
    │   ├── Input/                      # جوی‌استیک و کنترل لمسی موبایل
    │   ├── Interaction/                # اسکنر تعامل با تجهیزات و پنل اطلاعات
    │   └── Vehicle/                    # کنترلر خودروی خدماتی (ورود/رانندگی/خروج)
    └── Tests/                          # تست‌های منطقی Unity (GameplayLogicTests و...)
```

---

## ۴. تولید مجدد یا ویرایش ۱۰ مدل `.glb` و ۱۸ بافت PBR

فهرست ۱۰ مدل موجود در `Assets/_Chadormalu/Art/Models/`:
- `control_building_lod0.glb` (ساختمان کنترل O&M)
- `electrical_cabinet_lod0.glb` (تابلو برق)
- `inverter_station_lod0.glb` (ایستگاه اینورتر)
- `pad_transformer_lod0.glb` (ترانسفورماتور)
- `perimeter_fence_segment_lod0.glb` (حصار پیرامونی)
- `pv_tracker_table_lod0.glb` و `pv_tracker_table_lod1.glb` (میز ردیاب خورشیدی دو سطح LOD)
- `service_road_cable_trench_lod0.glb` (جاده خدماتی و ترنچ کابل)
- `service_vehicle_proxy_lod0.glb` (پروکسی خودروی خدماتی)
- `hse_engineer_proxy_lod0.glb` (پروکسی مهندس HSE)

برای بازتولید آن‌ها با اسکریپت پایتون از ریشه پروژه:
```powershell
python unity_project/Tools/generate_solar_plant_assets.py
```
سپس در Unity منوی **`Chadormalu → 1. Assemble Production Solar Plant Scene (Strict)`** را دوباره اجرا کنید.

> **نکته برای گرافیک بسیار بهتر:** اگر فایل‌های مدل واقعی و باکیفیت‌تر (از Blender / 3ds Max / SketchUp) دارید، کافی است با فرمت `.glb` (یا `.fbx`) جایگزین کنید، بافت‌های PBR باکیفیت‌تر در `Textures/` بگذارید، و همین منوی ۱ را بزنید تا صحنه بازسازی شود.

---

## ۵. پل ارتباطی اندروید ↔ یونیتی (JSON نسخه ۱)

ارتباط بین برنامه اندروید و یونیتی از طریق یک گیم‌آبجکت مشخص با نام **`AndroidBridge`** انجام می‌شود:

- **اندروید ← یونیتی:**
  `UnityPlayer.UnitySendMessage("AndroidBridge", "ReceiveCommand", json)`
- **یونیتی ← اندروید:**
  `com.example.walkthrough.bridge.UnityBridgeCallback.onUnityEvent(json)`

پارامترهای مهمی که اندروید به یونیتی می‌فرستد (`BridgeCommandEnvelope`):
- `worldId` (نقشه موردنظر)
- `qualityLevel` (سطح کیفیت ۱ تا ۱۰ هماهنگ با تنظیمات گرافیک برنامه)
- `dayPhase` (زمان روز: `DAY` و ...)
- `language` (`fa` / `en`)
- `isDarkTheme`، `isLowRamDevice`، `thermalStatus`، `isPowerSaveMode`
- `adaptiveQualityEnabled` و `startBenchmarkOnOpen`

> **هشدار:** هرگز نام گیم‌آبجکت **`AndroidBridge`** یا نام کلاس/متد **`UnityBridgeCallback.onUnityEvent`** را تغییر ندهید، چون در غیر این صورت ارتباط با برنامه اندروید قطع می‌شود!

</div>
