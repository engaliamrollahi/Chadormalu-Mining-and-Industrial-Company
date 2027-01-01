<div dir="rtl">

# 🎮 پوشه `unity_project/` — پروژه مستقل پیمایش سه‌بعدی (Unity 6 LTS + URP)

این پوشه یک پروژه مجزای **Unity 6 LTS (6000.0.45f1)** با پایپ‌لاین گرافیکی **URP** برای ارتقای آینده پیمایش سه‌بعدی نیروگاه خورشیدی و مجتمع‌ها است.
در حالت فعلی برنامه اندروید از موتور سبک داخلی `OpenGL ES 2.0` استفاده می‌کند و تا زمانی که این پروژه در Unity Editor خروجی (`Export`) نشود، نیازی به نصب Unity برای بیلدکردن برنامه اندروید ندارید.

## ساختار کلیدی
- `Assets/_Chadormalu/`: صحنه نیروگاه خورشیدی، اسکریپت‌های C# کنترل کاراکتر/دوربین/کیفیت و دارایی‌های گرافیکی.
- `Packages/`: وابستگی‌های یونیتی (مثل `com.unity.cloud.gltfast`).
- `ProjectSettings/`: تنظیمات پروژه و گرافیک یونیتی.
- `Tools/`: ابزارهای تولید و اعتبارسنجی دارایی‌ها.
- مستندات تخصصی داخل این پوشه: `README_UNITY_POC.md`، `GAMEPLAY_ACCEPTANCE_REPORT.md`، `BENCHMARK_AND_ADAPTIVE_QUALITY_REPORT.md` و `VISUAL_QUALITY_AND_PROFILING_REPORT.md`.

## راهنمای ۰ تا ۱۰۰ باز کردن در Unity (مخصوص مبتدی‌ها)
1. **Unity Hub** را نصب کنید و نسخه `6000.0.45f1 (LTS)` را همراه با ماژول **Android Build Support (SDK + NDK + OpenJDK)** نصب نمایید.
2. روی **Open ← Add project from disk** بزنید و همین پوشه `unity_project/` را انتخاب کنید.
3. برای خروجی‌گرفتن و اتصال به پروژه اندروید، راهنمای معماری در [docs/UNITY_INTEGRATION_ARCHITECTURE.md](../docs/UNITY_INTEGRATION_ARCHITECTURE.md) را مطالعه کنید.

</div>
