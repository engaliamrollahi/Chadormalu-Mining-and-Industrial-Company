package com.example.model

import com.example.R

internal fun solarCad3dBlueprints(): List<Cad3dBlueprint> =
  listOf(
    Cad3dBlueprint(
      id = "cad3d_solar_pv_inverter",
      titleFa = "آرایه فتوولتائیک Half-Cell و ایستگاه اینورتر KACO 60kVA",
      subtitleFa = "۲۸٬۶۸۴ پنل در ۲۰۲ لاین، ۲۳۴km کابل ۶mm²، کانکتور MC4 و اینورتر ۶۰.۰TL3",
      kksGroup = "50PVS / 50BRU",
      sourceRef = "دفترچه ۴۵ صفحه‌ای O&M نیروگاه خورشیدی امید چادرملو (SOP 5-1-4 و 5-1-6)",
      category = Cad3dPlantCategory.SOLAR,
      imageRes = R.drawable.img_cad3d_solar_pv_inverter_1798061056252,
      aspectRatio = 4f / 3f,
      linkedSchematicTypes = listOf(SchematicType.SOLAR_PV_INVERTER),
      engineeringNote =
        "هشدار ایمنی حیاتی: فیوز فشنگی فقط از قطب مثبت (+) محافظت می‌کند! پیش از بازکردن درب اینورتر یا رفع اتصالی DC، حتماً ابتدا کلید داخل ACCB و سپس کلید روتاری اینورتر را قطع کنید.",
      callouts =
        listOf(
          Cad3dCalloutPin(1, "ماژول‌های خورشیدی Half-Cell (Trina/Jention)", "50PVS10EA001", "پنل‌های ۳۴۵W/۵۰۵W/۵۵۰W تک‌کریستال نیم‌برش با ۴ لقمه آلومینیومی و تلفات I²R یک‌چهارم.", 0.42f, 0.25f),
          Cad3dCalloutPin(2, "ریل آلومینیومی و لقمه‌های نگه‌دارنده", "50PVS10GM001", "سازه زیربندی مقاوم در برابر باد کویر و اتصال ایمن ۴ نقطه روی هر قاب پنل.", 0.68f, 0.29f),
          Cad3dCalloutPin(3, "مسیر کابل‌کشی DC ۶mm² و کانکتور MC4", "50PVS10EC001", "۲۳۴ کیلومتر کابل مقاوم در برابر UV برای انتقال ولتاژ ۶۷۰ تا ۱۰۰۰V DC استرینگ‌ها.", 0.63f, 0.50f),
          Cad3dCalloutPin(4, "اینورتر استرینگ KACO 60.0TL3", "50BRU10GT001", "۲۰۲ دستگاه مبدل DC/AC سه‌فاز ۴۰۰V با راندمان ۹۸.۵٪، شروع تزریق در ۶۷۰V و قفل‌های T درب.", 0.80f, 0.49f),
          Cad3dCalloutPin(5, "کلید قطع بار روتاری DC", "50BRU10GS001", "ایزولاسیون فیزیکی طرف DC اینورتر پس از قطع کلید AC از داخل باکس کمباینر.", 0.82f, 0.60f),
          Cad3dCalloutPin(6, "هیت‌سینک خنک‌کاری و حفاظت موج‌گیر SPD", "50BRU10AH001", "دفع حرارت پل سه‌سطحی IGBT و محافظت در برابر اضافه‌ولتاژهای صاعقه.", 0.72f, 0.51f),
          Cad3dCalloutPin(7, "مسیر کاندوئیت خروجی AC به ACCB", "50BFA10WC001", "کابل خروجی سه‌فاز ۴۰۰V و لینک ارتباطی RS485/Ethernet به سوییچ فیبر پست کمپکت.", 0.74f, 0.80f),
        ),
    ),
    Cad3dBlueprint(
      id = "cad3d_solar_tracker",
      titleFa = "سیستم ردیاب خورشیدی تک‌محوره (DEGER EKS1) و حسگرها",
      subtitleFa = "۴۰۳ موتور و گیربکس حلزونی، تیوب گشتاور، برد EK-S1، حسگر نور MLD و باد D100",
      kksGroup = "50PVT10 / 50PVT20",
      sourceRef = "دفترچه ۴۵ صفحه‌ای O&M نیروگاه خورشیدی امید (SOP 5-1-1، 5-1-2 و 5-1-9)",
      category = Cad3dPlantCategory.SOLAR,
      imageRes = R.drawable.img_cad3d_solar_tracker_1798061058838,
      aspectRatio = 4f / 3f,
      linkedSchematicTypes = listOf(SchematicType.SOLAR_TRACKER_EKS1),
      engineeringNote =
        "بازه‌ی حرکت روزانه ۰° تا ۱۰۵° است. در باد >۱۲ m/s تمام لاین‌ها به زاویه امن ۵۵° قفل می‌شوند. تنظیم کلمپ فقط در نقطه ثقل صفر (۰° یا ۱۰۵°) و ریست سخت‌افزاری برد از پایه‌های ۷ و ۸ انجام می‌شود.",
      callouts =
        listOf(
          Cad3dCalloutPin(1, "گیربکس حلزونی DEGER EKS1 و موتور ۲۴V DC", "50PVT10AM001", "۴۰۳ مجموعه موتورگیربکس کاهنده جهت چرخش میزهای ۳۶ پنلی و افزایش ۳۰٪ بازده تولید.", 0.49f, 0.44f),
          Cad3dCalloutPin(2, "تیوب گشتاور و کلمپ ۴ پیچ آلن محور", "50PVT10GM002", "انتقال متقارن گشتاور به قاب پنل‌ها؛ دارای روش ترازگیری دقیق در زاویه ۰° یا ۱۰۵°.", 0.34f, 0.50f),
          Cad3dCalloutPin(3, "ستون پایه گالوانیزه و بیس‌پلیت", "50PVT10GU001", "تحمل بار بادهای کویری اردکان و لنگراندازی سازه متحرک ردیاب.", 0.47f, 0.82f),
          Cad3dCalloutPin(4, "باکس کنترلر محلی EK-S1", "50PVT20CF001", "۲۰۴ برد کنترل تغذیه‌شده از فیوز ۱۰A داخل ACCB با LED سبز/قرمز و پین ریست ۷ و ۸.", 0.52f, 0.64f),
          Cad3dCalloutPin(5, "سنسور نور و بیشترین تابش MLD", "50PVT20CS001", "سلول‌های نوری متقاطع با سایه‌بان برای قفل‌کردن زاویه عمود بر مستقیم‌ترین تابش خورشید.", 0.74f, 0.08f),
          Cad3dCalloutPin(6, "دکل حسگر سرعت باد ایمن D100", "50PVT20CS002", "۳ دکل استراتژیک جهت فرمان قفل ایمن ۵۵° در وزش باد بالای ۱۲ m/s تا افت پایدار به زیر ۸ m/s.", 0.82f, 0.34f),
        ),
    ),
    Cad3dBlueprint(
      id = "cad3d_solar_accb_sub",
      titleFa = "تابلو جمع‌کننده ACCB و پست کمپکت ۷ سلولی ۲۵۰۰kVA",
      subtitleFa = "۵۰ باکس زنگان‌پارس، کلیدهای MCCB + زاپاس، ترانس ایران‌ترانسفو ۴۰۰V/20kV و سلول‌های SF6",
      kksGroup = "50BFA / 50BAT",
      sourceRef = "دفترچه ۴۵ صفحه‌ای O&M نیروگاه خورشیدی امید (SOP 5-1-10 مانور بی‌ترانس و ارت)",
      category = Cad3dPlantCategory.SOLAR,
      imageRes = R.drawable.img_cad3d_solar_accb_sub_1798061056419,
      aspectRatio = 4f / 3f,
      linkedSchematicTypes = emptyList(),
      engineeringNote =
        "مانور ایمن بی‌ترانس‌کردن ترانس ۲۵۰۰kVA: ابتدا قطع دژنکتور ۲۰kV و خروج کلید آن، سپس بازکردن قفل ارت بالایی و در نهایت بستن تیغه ارت پایینی با مشاهده چشمی و بررسی بوخهلتز پیش از وصل مجدد.",
      callouts =
        listOf(
          Cad3dCalloutPin(1, "۵ کلید MCCB تجمیع داخل باکس ACCB", "50BFA10GH001", "۴ کلید فعال برای ۴ اینورتر KACO + ۱ کلید Spare (به جز باکس‌های انتهایی ۱۳۷ و ۲۰۲).", 0.18f, 0.34f),
          Cad3dCalloutPin(2, "فیوز مینیاتوری ۱۰A تغذیه ردیاب‌ها", "50BFA10GS010", "تغذیه مجزای خط ترکرها از داخل هر کمباینر و قطع سریع جهت ریست فالت برد EK-S1.", 0.16f, 0.50f),
          Cad3dCalloutPin(3, "محفظه فشار ضعیف LV و سوئیچ فیبر", "50BFA20GH001", "تابلوی ۱۶ فیدر ۴۰۰V، کلید اصلی هوایی (ACB)، UPS ۲۲۰V و سوئیچ فیبرنوری/RTU پست.", 0.56f, 0.55f),
          Cad3dCalloutPin(4, "ترانس افزاینده ۲۵۰۰kVA (۴۰۰V/۲۰kV)", "50BAT10GT001", "۵ دستگاه ترانسفورماتور ایران‌ترانسفو Dyn11 مجهز به رادیاتور ONAN و کنزرواتور روغن.", 0.72f, 0.45f),
          Cad3dCalloutPin(5, "رله بوخهلتز و کنزرواتور روغن", "50BAT10CG001", "پایش گازهای خطای داخلی و دمای سیم‌پیچ/روغن پیش از هرگونه وصل مجدد پس از تریپ.", 0.67f, 0.25f),
          Cad3dCalloutPin(6, "کلیدخانه ۷ سلولی ۲۰kV SF6 با ارت اینترلاک‌دار", "50BJA10", "مدار رینگ ۲۰kV خروجی بلوک‌های ۱ تا ۵ با اینترلاک مکانیکی کلید ارت بالا/پایین.", 0.85f, 0.38f),
        ),
    ),
    Cad3dBlueprint(
      id = "cad3d_solar_wash_meteo",
      titleFa = "ربات ۶ جکه سولارواش و ایستگاه هواشناسی Lufft / IPC",
      subtitleFa = "تراکتور تبریز ۴۷۵، دکل هیدرولیک برس، تانکر آب پرمیت و دکل اولتراسونیک/پیرانومتر",
      kksGroup = "50PWS / 50CYA",
      sourceRef = "کتابچه ۲۰ صفحه‌ای سولارواش سی‌پی‌جی پارس + بخش هواشناسی دفترچه O&M (SOP 5-1-3)",
      category = Cad3dPlantCategory.SOLAR,
      imageRes = R.drawable.img_cad3d_solar_wash_meteo_1798061060520,
      aspectRatio = 4f / 3f,
      linkedSchematicTypes =
        listOf(SchematicType.SOLAR_WASH_HYDRAULIC, SchematicType.METEO_IPC_NETWORK),
      engineeringNote =
        "قانون ایمنی شستشو: فقط آب مقطر پرمیت با اختلاف دمای ΔT ≤ ۱۰°C نسبت به شیشه پنل و توقف مطلق در باد >۱۰ m/s. در اختلال ترکر اتاق فرمان، قبل از ریست IPC کابل USB آبی کمد LV پست ۴ و ۵ را ۱–۵ دقیقه جدا کنید.",
      callouts =
        listOf(
          Cad3dCalloutPin(1, "تراکتور حامل تبریز ۴۷۵ و سیستم PLC", "50PWS10AM001", "تغذیه ۱۲/۲۴V DC کنترلر SIMATIC، پنل لمسی HMI و ریموت بی‌سیم ۹ ردیفه اپراتور.", 0.17f, 0.56f),
          Cad3dCalloutPin(2, "تانکر آب مقطر پرمیت و پمپ پاشش", "50PWS10BB001", "تأمین آب بدون املاح جهت پیشگیری از رسوب و شوک حرارتی شیشه پنل‌ها.", 0.39f, 0.72f),
          Cad3dCalloutPin(3, "بازوی مفصلی ۶ جکه هیدرولیک", "50PWS10AH001", "شیر ۵ راهه و ۶ جک چرخش پایه، ارتفاع، بازشدن افقی، تیلت ±۶۰° و کاور ایمنی برس.", 0.32f, 0.40f),
          Cad3dCalloutPin(4, "برس چرخان و ۲ سنسور آلتراسونیک", "50PWS10CS001", "کنترل خودکار فاصله ایمن برس از شیشه پنل و نازل‌های پاشش آب موازی ردیف.", 0.51f, 0.25f),
          Cad3dCalloutPin(5, "سنسور باد، بارش راداری و پیرانومتر Lufft", "50CYA10CS001", "اندازه‌گیری برخط تابش (W/m²)، سرعت/جهت باد اولتراسونیک، دما، رطوبت و بارش.", 0.78f, 0.14f),
          Cad3dCalloutPin(6, "کابینت دیتالاگر Meteo Control و IPC", "50CYA10CK001", "جمع‌آوری دیتای ۱۰ دیتالاگر blue'Log و ارسال روی فیبر نوری به SCADA اتاق فرمان.", 0.81f, 0.58f),
          Cad3dCalloutPin(7, "پنل تغذیه کمکی و کاندوئیت فیبر نوری", "50CYA10EC001", "ارتباط ایزوله RS485 و تغذیه ۲۴V DC پایدار از UPS پست کمپکت.", 0.81f, 0.38f),
        ),
    ),
  )
