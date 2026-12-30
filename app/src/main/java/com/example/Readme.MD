<div dir="rtl">

# 💻 پوشه `app/src/main/java/com/example/` — کدهای اصلی برنامه (Kotlin)

کل منطق و رابط کاربری برنامه با زبان **Kotlin** و فریم‌ورک **Jetpack Compose + Material 3** در این بسته‌ها (Packages) تقسیم شده است تا هر بخش مرتب، سبک و خوانا باشد.

---

## 🗂️ نقشه بسته‌های کد

| پوشه | وظیفه |
| :--- | :--- |
| `MainActivity.kt` | نقطه ورود برنامه، تنظیمات تمام‌صفحه (Edge-to-Edge)، ناوبری اصلی و دیالوگ خروج/DLC |
| `ChadormaluApp.kt` | کلاس پایه Application |
| `ai/` | هوش مصنوعی گوگل جمنای (`DualAiRepository`)، گوینده دوگانه آنلاین/آفلاین (`CloudTtsEngine`) و مدیر بسته‌های صوتی (`VoicePackDlcManager`) |
| `audio/` | موتور موسیقی پس‌زمینه و افکت‌های صوتی آفلاین |
| `data/` | ذخیره تنظیمات با `DataStore` (`UserPreferencesRepository`)، کاتالوگ سمت‌ها و حساب کاربر |
| `dlc/` | مرکز یکپارچه DLC (`DlcHubManager` و `DlcHubDialog`) متصل به پوشه `dlc/` گیت‌هاب |
| `graphics/` | سیستم ۱۰ سطح گرافیکی و بنچمارک واقعی OpenGL ES |
| `i18n/` | ترجمه‌ها و تنظیمات فارسی/انگلیسی و راست‌به‌چپ (RTL) |
| `model/` | مدل داده‌ها، تاریخچه تغییرات (`ChangelogData.kt`)، بانک ۱٬۰۰۰ سوال آزمون، دوره‌های آموزشی و ساختار صفحه اصلی |
| `navigation/` | مسیرهای ناوبری تایپ‌امن (`AppRoute`) |
| `ui/` | تمام صفحات (`screens/`)، اجزای مشترک مثل منوی شیشه‌ای ۳×۳ (`components/GlobalAppOverlays.kt`)، رنگ‌ها/فونت‌ها (`theme/`) و موتور ۳D (`walkthrough3d/`) |
| `util/` | ابزارهای کمکی مثل تقویم شمسی، اسکنر/تولید بارکد، اتوفیل گذرواژه گوگل و بررسی VPN |
| `viewmodel/` | مدیریت وضعیت برنامه (`AppViewModel`, `AiAssistantViewModel`) |
| `walkthrough/` | پل ارتباطی با Unity (`UnityRuntimeBridge`) و آپدیت‌کننده محتوای ۳D (`Walkthrough3dContentUpdater`) |

---

## 🎓 نکته مهم برای مبتدی‌ها
- اگر می‌خواهید **رنگ یا تم** را عوض کنید ← بروید سراغ `ui/theme/`.
- اگر می‌خواهید **منوی سه‌خطی** را ویرایش کنید ← بروید سراغ `ui/components/GlobalAppOverlays.kt`.
- اگر می‌خواهید **صدای گوینده (TTS)** را تغییر دهید ← بروید سراغ `ai/CloudTtsEngine.kt`.
- اگر می‌خواهید **متن نسخه جدید** را ثبت کنید ← بروید سراغ `model/ChangelogData.kt`.

</div>
