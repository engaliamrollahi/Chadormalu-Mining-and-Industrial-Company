<div dir="rtl">

# پوشه گرافیک انجین (`dlc/graphic_engine/`)

این پوشه محل نگهداری **موتورهای گرافیکی سه‌گانه برنامه** است:

- `opengl/` — **OpenGL ES 2.0 / 3.0** (موتور پیش‌فرض و بومی داخل برنامه)
- `unity/2022/` تا `unity/2026/` — در هر سال:
  - `unity_project/` — پروژه کامل Unity تنظیم‌شده برای همان نسخه سال (۲۰۲۲: `2022.1.24f1` / URP `13.1.9` • ۲۰۲۳: `2023.2.20f1` / URP `16.0.6` • ۲۰۲۴: `6000.0.45f1` / URP `17.0.3` • ۲۰۲۵: `6000.1.0f1` / URP `17.1.0` • ۲۰۲۶: `6000.3.0f1` / URP `17.3.0`)
  - `renders/` — محل قرار دادن فایل‌های رندر و مدل‌های `.glb` / تصاویر خروجی
  - `engine_profile.json` / `render_pipeline.json` / `quality_tiers.json` / `scene_manifest.json` — پروفایل‌هایی که پس از دانلود از `DLC Manager` به‌طور واقعی روی نمای سه‌بعدی اعمال می‌شوند
- `unreal/ue4/`، `unreal/ue5/` و `unreal/ue6/` — پروفایل‌های Unreal Engine مشتق‌شده از پروفایل‌های Unity به همراه پوشه `renders/`

## به‌روزرسانی خودکار مانیفست پس از گذاشتن رندر جدید

```bash
python dlc/graphic_engine/sync_manifest.py
```

## رعایت کامل سیاست Google Play (Data-Only)

پروژه‌های `unity_project/` فقط برای توسعه و رندر گرفتن در Unity Editor داخل مخزن نگهداری می‌شوند و در `dlc/manifest.json` نمایه **نمی‌شوند**. فقط فایل‌های داده و رسانه امن (`.json`، `.md`، `.glb`، `.gltf`، `.png`، `.jpg`، `.webp`) داخل `dlc/manifest.json` قرار می‌گیرند و هیچ فایل اجرایی یا اسکریپتی (`.apk`، `.dex`، `.jar`، `.so`، `.cs`) توسط برنامه دانلود نمی‌شود.

</div>
