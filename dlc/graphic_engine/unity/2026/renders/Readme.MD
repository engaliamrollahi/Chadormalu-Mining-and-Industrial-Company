<div dir="rtl">

# پوشه رندرهای خروجی Unity 2026

هر زمان از پروژه `dlc/graphic_engine/unity/2026/unity_project/` رندر یا مدل سه‌بعدی (`.glb`، `.gltf`، `.png`، `.jpg`، `.webp`) گرفتید، آن را در همین پوشه (`renders/`) قرار دهید.

سپس نام فایل را در `renders_index.json` (مثلاً فیلد `primaryGlbModel` یا آرایه `assets`) وارد کنید و دستور زیر را از ریشه مخزن بزنید تا هش `SHA-256` در `dlc/manifest.json` به‌روز شود:

```bash
python dlc/graphic_engine/sync_manifest.py
```

بعد از push به گیت‌هاب، هر کاربری که **Unity 2026** را از `DLC Manager` دانلود کند، برنامه به‌صورت خودکار پروفایل رندر و فایل‌های داخل `renders/` را روی نمای سه‌بعدی اعمال می‌کند.

</div>
