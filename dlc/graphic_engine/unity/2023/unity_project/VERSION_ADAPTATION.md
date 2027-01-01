<div dir="rtl">

# سازگاری پروژه Unity 2023

- **نسخه هدف Unity Editor:** `2023.2.20f1`
- **بسته URP:** `com.unity.render-pipelines.universal` نسخه `16.0.6`
- **واردکننده مدل ۳D:** `com.unity.cloud.gltfast` نسخه `6.14.1`
- **ویژگی‌های این نسخه:** URP 16 Forward+ با سایه‌های نرم و بازتاب خورشید بهبودیافته

## محل قرار دادن خروجی‌های رندر

پس از رندر یا خروجی گرفتن از صحنه، فایل‌های امن داده/رسانه (`.glb`، `.gltf`، `.png`، `.jpg`، `.webp`) را داخل پوشه:
`dlc/graphic_engine/unity/2023/renders/`
قرار دهید و در `renders/renders_index.json` معرفی کنید، سپس اسکریپت `dlc/graphic_engine/sync_manifest.py` را اجرا کنید.

> **یادآوری:** پوشه `unity_project/` فقط برای باز کردن در Unity Editor روی کامپیوتر شما است و فایل‌های اسکریپت `.cs` توسط اپ اندروید دانلود نمی‌شوند (مطابق سیاست Google Play).

</div>
