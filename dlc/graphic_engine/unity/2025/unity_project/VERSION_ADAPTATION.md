<div dir="rtl">

# سازگاری پروژه Unity 2025

- **نسخه هدف Unity Editor:** `6000.1.0f1`
- **بسته URP:** `com.unity.render-pipelines.universal` نسخه `17.1.0`
- **واردکننده مدل ۳D:** `com.unity.cloud.gltfast` نسخه `6.14.1`
- **ویژگی‌های این نسخه:** URP 17.1+ با Adaptive Probe Volumes (APV) و بافت ASTC 4x4

## محل قرار دادن خروجی‌های رندر

پس از رندر یا خروجی گرفتن از صحنه، فایل‌های امن داده/رسانه (`.glb`، `.gltf`، `.png`، `.jpg`، `.webp`) را داخل پوشه:
`dlc/graphic_engine/unity/2025/renders/`
قرار دهید و در `renders/renders_index.json` معرفی کنید، سپس اسکریپت `dlc/graphic_engine/sync_manifest.py` را اجرا کنید.

> **یادآوری:** پوشه `unity_project/` فقط برای باز کردن در Unity Editor روی کامپیوتر شما است و فایل‌های اسکریپت `.cs` توسط اپ اندروید دانلود نمی‌شوند (مطابق سیاست Google Play).

</div>
