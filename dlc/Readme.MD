<div dir="rtl">

# 📦 پوشه `dlc/` — مرکز یکپارچه بسته‌های داده و آپدیت درون‌برنامه‌ای (نسخه ۹۰.۰)

این پوشه محل نگهداری **تمام محتوای قابل‌بروزرسانی** سوپر اپلیکیشن چادرملو روی گیت‌هاب است.
از نسخه **89.0** پوشه‌های `3D View Source` و `Voice Packs` دیگر در ریشه گیت‌هاب نیستند و همگی داخل همین پوشه `dlc/` مرتب شده‌اند و از نسخه **90.0** فید آنلاین اخبار نیز در `dlc/news/` قرار دارد.

> ⚠️ **نکته مهم سیاست گوگل‌پلی (DCL):**
> گوگل‌پلی دانلود، نصب یا اجرای فایل‌های کد اجرایی (`.apk`، `.dex`، `.jar`، `.so`) از گیت‌هاب را **ممنوع** کرده است. بنابراین داخل `dlc/` فقط فایل‌های **داده و رسانه** (`.json`, `.glb`, `.png`, `.jpg`, `.wav`, `.ogg`, `.mp3`, `.md`, `.txt`) قرار دارند. اگر روزی بخواهید کد برنامه را به ماژول‌های جداگانه تقسیم کنید، روش استاندارد **Google Play Feature Delivery** داخل فایل `AAB` در کنسول گوگل‌پلی است.

---

## 🗂️ ساختار داخل این پوشه

| زیرپوشه | کاربرد | راهنمای کامل |
| :--- | :--- | :--- |
| `exam/` | کاتالوگ ۵۰۰ سوال تستی + ۵۰۰ تشریحی | [exam/Readme.MD](exam/Readme.MD) |
| `library/` | ۱۷ فایل JSON دوره‌های آموزشی و واژه‌نامه | [library/Readme.MD](library/Readme.MD) |
| `walkthrough_3d/source/` | مدل‌های سه‌بعدی `.glb`، بافت‌های PBR و نقشه‌ها | [walkthrough_3d/source/Readme.MD](walkthrough_3d/source/Readme.MD) |
| `voice_packs/` | ساختار ۴ بسته صوتی (`fa-IR`, `en-US`, `en-GB`, `en-IN`) | [voice_packs/Readme.MD](voice_packs/Readme.MD) |
| `news/` | فید آنلاین اخبار و اطلاعیه‌های چادرملو (`news_feed.json`) | [news/Readme.MD](news/Readme.MD) |
| `manifest.json` | فهرست مرکزی ۴ ماژول DLC همراه با اندازه و هش `SHA-256` | خودکار توسط اسکریپت ساخته می‌شود |

---

## 🛠️ آموزش ۰ تا ۱۰۰ آپدیت دستی محتوا برای مبتدی‌ها

### قدم ۱: فایل مورد نظر را ویرایش یا جایگزین کنید
برای مثال، اگر می‌خواهید مدل جدیدی به پیمایش سه‌بعدی اضافه کنید، آن را داخل `dlc/walkthrough_3d/source/models/` بگذارید.

### قدم ۲: هش `SHA-256` فایل `manifest.json` را دوباره بسازید
برنامه با مقایسه `SHA-256` می‌فهمد دقیقاً کدام فایل عوض شده تا کاربرانی که یک‌بار دانلود کرده‌اند **فقط همان فایل تغییرکرده** را دوباره بگیرند (Delta Sync).
در ترمینال (ریشه پروژه) این دستور پایتون را اجرا کنید:
```bash
python3 -c '
import hashlib, json, os
root = "dlc"
mpath = os.path.join(root, "manifest.json")
with open(mpath, "r", encoding="utf-8") as f:
    data = json.load(f)
for mod in data["modules"]:
    for fe in mod["files"]:
        fp = os.path.join(root, fe["path"])
        if os.path.isfile(fp):
            fe["sizeBytes"] = os.path.getsize(fp)
            with open(fp, "rb") as bf:
                fe["sha256"] = hashlib.sha256(bf.read()).hexdigest()
with open(mpath, "w", encoding="utf-8") as f:
    json.dump(data, f, ensure_ascii=False, indent=2)
print("manifest.json updated!")
'
```

### قدم ۳: تغییرات را روی شاخه `main` گیت‌هاب پوش (Push) کنید
```bash
git add dlc/
git commit -m "Update DLC content"
git push origin main
```

### قدم ۴: تست در برنامه
داخل برنامه، **منوی سه‌خطی ← DLC Manager** (یا **تنظیمات ← سرعت و باتری / اشتراک و خروجی ← مرکز یکپارچه بسته‌های DLC**) را بزنید و روی **«بررسی گیت‌هاب»** کلیک کنید.

</div>
