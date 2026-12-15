package com.example.model

internal val extraDatasheets: List<EquipmentDatasheet> =
  listOf(
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-LUB-PMPDC",
      modelName = "Emergency DC Lube Oil Centrifugal Pump (11MBV22AP001)",
      manufacturer = "Siemens / V94.2 Auxiliary Skids",
      standardOrCode = "API 614 • Siemens KKS: 11MBV22AP001 (G12=12 • بلوک۲: 21/22)",
      summary = "پمپ اضطراری DC مدار روغن روانکاری یاتاقان‌های توربین و ژنراتور با تغذیه مستقیم باتری‌های ۲۲۰V DC برای حفاظت از روتور در قطع برق AC.",
      specs =
        listOf(
          DatasheetSpec("کد چادرملو / زیمنس", "CH-IND-CCPP-TRB-LUB-PMPDC  /  11MBV22AP001"),
          DatasheetSpec("فشار طراحی روی کلکتور", "حداقل 1.5 bar (فعال‌شدن خودکار در افت فشار زیر 1.8 bar)"),
          DatasheetSpec("منبع تغذیه الکتریکی", "باس DC اضطراری واحد 11BUB (۲۲۰ ولت جریان مستقیم)"),
          DatasheetSpec("اینترلاک و منطق کنترل (SGC)", "استارت خودکار در Step راه‌اندازی، بلک‌اوت، یا شکست پمپ‌های AC"),
          DatasheetSpec("منبع تغذیه مکش و حفاظت", "مکش مستقیم از تانک ۱۳٬۵۰۰ لیتری با شیر یک‌طرفه (NRV) روی دهش"),
        ),
      referenceSource = "V94.2 Lube Oil System (171p Manual)",
      referenceUrl = "https://www.siemens-energy.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-LUB-PMPTRB",
      modelName = "Turbine High-Pressure Jacking Oil Pump (11MBV31AP001)",
      manufacturer = "Siemens / High-Pressure Positive Displacement",
      standardOrCode = "API 614 • Siemens KKS: 11MBV31AP001",
      summary = "پمپ جکینگ فشار قوی جهت تزریق روغن تحت فشار به کف یاتاقان‌های کمپرسور و توربین در دور پایین و استارت ترنینگ‌گیر.",
      specs =
        listOf(
          DatasheetSpec("کد چادرملو / زیمنس", "CH-IND-CCPP-TRB-LUB-PMPTRB  /  11MBV31AP001"),
          DatasheetSpec("فشار استارت / فشار پیوسته", "260 bar در لحظه بلندکردن روتور / 150 bar پایدار در دور پایین"),
          DatasheetSpec("شرط قطع خودکار پمپ", "رسیدن سرعت روتور به بالای حدود 800 rpm (شکل‌گیری فیلم هیدرودینامیک)"),
          DatasheetSpec("نکته حیاتی ترنینگ‌گیر", "بدون رسیدن فشار جکینگ به حد مجاز، فرمان درگیری ترنینگ‌گیر مسدود می‌شود"),
        ),
      referenceSource = "V94.2 Jacking & Bearing Manual",
      referenceUrl = "https://www.siemens-energy.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-LUB-PMPGEN",
      modelName = "Generator Jacking Oil Pump (11MKV11AP001)",
      manufacturer = "Siemens Energy Generator Aux",
      standardOrCode = "API 614 • Siemens KKS: 11MKV11AP001",
      summary = "پمپ فشار بالای جکینگ اویل سمت ژنراتور برای ایجاد بالشتک روغن هیدرواستاتیک زیر یاتاقان‌های ژنراتور ۲۰kV در دور پایین.",
      specs =
        listOf(
          DatasheetSpec("کد چادرملو / زیمنس", "CH-IND-CCPP-TRB-LUB-PMPGEN  /  11MKV11AP001"),
          DatasheetSpec("محدوده فشار جکینگ ژنراتور", "160 تا 260 bar با شیرهای اطمینان و سوئیچ فشار مجزا"),
          DatasheetSpec("تامین روغن مکش", "انشعاب فشار پایین از کلکتور اصلی روغن روانکاری (MBV) پس از فیلتر"),
          DatasheetSpec("همکاری با مدار ترنینگ", "عملکرد همزمان با MBV31 جهت حذف اصطکاک خشک در دور ~120 rpm"),
        ),
      referenceSource = "V94.2 Generator Lube & Jacking Docs",
      referenceUrl = "https://www.siemens-energy.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-LUB-PMPMN",
      modelName = "Main & Auxiliary AC Lube Oil Pumps + 13,500L Tank + Coolers/Filters",
      manufacturer = "Siemens / V94.2 Lube Oil Console",
      standardOrCode = "API 614 • Siemens KKS: 11MBV21AP001/002 • 11MBV10BB001",
      summary = "مجموعه کامل تانک ۱۳۵۰۰ لیتری، پمپ‌های ۱۰۰٪ AC (اصلی و رزرو)، فیلترهای دوتایی و مبدل‌های خنک‌کن روغن روانکاری یاتاقان‌ها.",
      specs =
        listOf(
          DatasheetSpec("حجم تانک و دمای استارت", "13,500 لیتر • حداقل دمای مجاز استارت: 10°C (مجهز به هیتر برقی)"),
          DatasheetSpec("حدود تریپ سطح تانک", "سطح بالا High-High > 540 mm • سطح پایین Low-Low < 290 mm"),
          DatasheetSpec("پیکربندی پمپ‌های AC", "2×100% پمپ اصلی و کمکی AC + مدار بازبینی فیلتر دوگانه با اهرم تعویض"),
          DatasheetSpec("سیستم بخارگیر (Oil Mist)", "فن‌های اگزاست جهت حفظ فشار منفی خفیف داخل تانک و عدم نشت بخار روغن"),
          DatasheetSpec("حفظ دمای روغن (TCV)", "دمای ورودی یاتاقان 45–55°C از طریق مبدل جریان مخالف با مدار CCW"),
        ),
      referenceSource = "V94.2 Main Lube Oil Datasheet",
      referenceUrl = "https://www.siemens-energy.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-LUB-TRNGR",
      modelName = "Hydraulic Turning Gear & Interval Turning System (11MBV40AA001)",
      manufacturer = "Siemens V94.2 Hydraulic Turning Unit",
      standardOrCode = "OEM Cool-Down Spec • KKS: 11MBV40AA001",
      summary = "سامانه چرخش آرام هیدرولیکی روتور پس از خاموشی جهت خنک‌کاری یکنواخت و جلوگیری از خمش حرارتی (Thermal Bowing).",
      specs =
        listOf(
          DatasheetSpec("سرعت چرخش آرام", "حدود 120 rpm توسط توربین هیدرولیک کوچک تغذیه‌شده از روغن جکینگ"),
          DatasheetSpec("قانون اجباری ۲۴ ساعته", "چرخش پیوسته به مدت 24 ساعت بلافاصله پس از خاموش‌شدن واحد"),
          DatasheetSpec("قانون ۱ به ۲ استارت مجدد", "اگر روتور برای مدتی Standstill ماند، به ازای هر 2 ساعت توقف = 1 ساعت TG قبل استارت"),
          DatasheetSpec("مد چرخش مقطعی (Interval)", "چرخش دوره‌ای در حالت توقف طولانی بدون نیاز به روانکاری دائم ۱۰۰٪"),
        ),
      referenceSource = "V94.2 Cool-Down & Turning Gear O&M",
      referenceUrl = "https://www.siemens-energy.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-HYD-SKD",
      modelName = "160 bar Hydraulic Control & Trip Oil Skid (HLP32)",
      manufacturer = "Siemens / Bosch Rexroth Hydraulic Power Unit",
      standardOrCode = "ISO VG 32 / DIN 51524-2 • KKS: 11MBX10AP001 / BB001",
      summary = "اسکید هیدرولیک ۱۶۰ بار تأمین‌کننده فشار عملگرهای پره‌های IGV و مدار حفاظت سریع Trip Oil شیرهای سوخت ESV.",
      specs =
        listOf(
          DatasheetSpec("کد چادرملو / زیمنس", "CH-IND-CCPP-TRB-HYD-SKD  /  11MBX10AP001"),
          DatasheetSpec("فشار اسمی و نوع روغن", "160 bar • روغن هیدرولیک HLP 32 با پالایش میکرونی پیوسته"),
          DatasheetSpec("عملکرد Trip Oil روی ESV", "پاک‌شدن فشار خط فرمان هنگام تریپ باعث بسته شدن فنری شیر ESV در < 0.3 s می‌شود"),
          DatasheetSpec("تجهیزات تثبیت و آکومولاتور", "۲ پمپ AC (Duty/Standby) + آکومولاتورهای نیتروژن + کولر روغن مجزا"),
        ),
      referenceSource = "V94.2 MBX Hydraulic Skid Manual",
      referenceUrl = "https://www.siemens-energy.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-GAS-SKD",
      modelName = "Natural Gas Fuel Skid, Scrubber & Diffusion/Premix Valves",
      manufacturer = "Siemens / Gas Conditioning Package",
      standardOrCode = "NFPA 85 • Siemens KKS: 11MBP11AA001 / EKE11",
      summary = "اسکید آماده‌سازی گاز طبیعی (۱۴–۲۵ bar)، شامل اسکرابر، تست خودکار نشتی شیرها و مسیرهای موازی Diffusion و Premix.",
      specs =
        listOf(
          DatasheetSpec("فشار تغذیه و Run Back", "14 تا 25 bar • کاهش فشار به < 16.5 bar سبب Run Back خودکار بار می‌شود"),
          DatasheetSpec("حفاظت نشتی (Leakage Test)", "تست فشار بین دو شیر ESV پیش از هر فرمان استارت؛ در صورت نشتی استارت لغو می‌شود"),
          DatasheetSpec("مدهای احتراق ۸ برنر", "Diffusion در استارت تا ~20 MW، سپس انتقال بدون وقفه به Premix جهت کاهش NOx"),
          DatasheetSpec("پایش نوسان احتراق", "کنترل همزمان با کارت CP104 (Humming < 1.4%) برای پیشگیری از خاموشی یا ضربه شعله"),
        ),
      referenceSource = "V94.2 MBP Fuel Gas System",
      referenceUrl = "https://www.siemens-energy.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-FO-PMP",
      modelName = "High-Pressure Diesel Fuel Oil Screw Pump 200 kW (11MBN)",
      manufacturer = "Siemens / Leistritz Screw Pump",
      standardOrCode = "API 610 / NFPA 85 • KKS: 11MBN12AP001 / AA032",
      summary = "پمپ اسکرو فشارقوی ۲۰۰ کیلوواتی تغذیه گازوئیل رینگ برنرها همراه با کنترل‌ولو خط برگشت و حفاظت دمای >۵۵°C.",
      specs =
        listOf(
          DatasheetSpec("توان الکتروموتور پمپ", "200 kW (باس 6.6 kV یا ولتاژ بالا با کوپلینگ مستقیم)"),
          DatasheetSpec("آستانه‌های تریپ خط سوخت مایع", "دمای بالای گازوئیل > 55°C • افت فشار خط رفت < 1.5 bar"),
          DatasheetSpec("انتقال سریع سوخت (FCO)", "امکان تغییر سوخت آنلاین گاز به گازوئیل و بالعکس در حین بارگیری توربین"),
          DatasheetSpec("مسیر برگشت (Return Control)", "تنظیم میزان تزریق با تغییر دبی برگشتی توسط کنترل‌ولو AA032"),
        ),
      referenceSource = "V94.2 MBN Fuel Oil Package",
      referenceUrl = "https://www.siemens-energy.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-AIR-PLS",
      modelName = "Air Intake Filtration House (1200 Cartridges + Pulse-Jet + Anti-Icing)",
      manufacturer = "سیستم فیلتراسیون هوای ورودی کویری V94.2",
      standardOrCode = "ISO 16890 • Siemens KKS: 11MBL10AT001 / CT002",
      summary = "خانه فیلتر ۱۲۰۰ کارتریجی با پالس‌جت خودکار در ΔP=80 mmH2O، سایلنسرها، سیستم ضدیخ و درب انفجاری ۱۸۰۰ Pa.",
      specs =
        listOf(
          DatasheetSpec("ظرفیت فیلتراسیون و سایلنسر", "1,200 عدد فیلتر کارتریجی + 32 سایلنسر کاهش نویز"),
          DatasheetSpec("چرخه‌ پالس‌جت خودکار", "فعال در ΔP = 80 mmH2O (شوت هوای فشرده ۰.۰۲ ثانیه به فاصله ۳۵ ثانیه)"),
          DatasheetSpec("درب اطمینان (Implosion Door)", "بازشدن مکانیکی در خلأ بیش از 1,800 Pa برای نجات کمپرسور از فروپاشی"),
          DatasheetSpec("ضدیخ‌زدگی (Anti-Icing)", "تزریق هوای گرم از طبقات میانی کمپرسور به دهانه ورودی در هوای سرد و مرطوب"),
        ),
      referenceSource = "V94.2 Air Intake Manual",
      referenceUrl = "https://www.siemens-energy.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-AIR-BLW",
      modelName = "Compressor Anti-Surge Blow-Off Valves (Stage 5 & 10) + IGV",
      manufacturer = "Siemens Compressor Bleed & IGV Package",
      standardOrCode = "OEM Surge Protection • KKS: 11MBA11AA001..004",
      summary = "شیرهای تخلیه هوای میانی طبقات ۵ و ۱۰ کمپرسور برای جلوگیری از سرج در استارت/شات‌دان به همراه عملگر پره‌های راهنمای ورودی IGV.",
      specs =
        listOf(
          DatasheetSpec("زمان‌بندی بسته‌شدن در استارت", "طبقه ۱۰ در 2,280 rpm و طبقه ۵ در 2,940 rpm بسته می‌شوند"),
          DatasheetSpec("عملکرد هنگام تریپ یا شات‌دان", "بازشدن فوری برای تخلیه حجم فشرده‌شده هوا و جلوگیری از جریان معکوس (Surge)"),
          DatasheetSpec("دامنه پره‌های IGV", "102° (حداقل بار/تایم خنک) تا 142° (بازشدن کامل؛ موقعیت استارت 128°)"),
          DatasheetSpec("حفاظت اختلاف موقعیت", "در خطای زاویه واقعی IGV نسبت به دستور (> حد مجاز)، واحد تریپ یا لودلیمیت می‌شود"),
        ),
      referenceSource = "V94.2 Compressor Protection Manual",
      referenceUrl = "https://www.siemens-energy.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-CCW-PMP",
      modelName = "Closed-Loop Cooling Water System (CCW / 11MPR10)",
      manufacturer = "Power Plant Closed-Circuit Cooling",
      standardOrCode = "ASME B31.1 • KKS: 11MPR10AP001 / BB001 (G12=12 • بلوک۲: 21/22)",
      summary = "مدار آب خنک‌کن بسته با آب دمین و ضدیخ در فشار ۳–۴ بار، سرج تانک، مبدل روغن/ژنراتور و رادیاتورهای فن‌دار پله‌ای.",
      specs =
        listOf(
          DatasheetSpec("فشار کاری و سیال", "3.0 تا 4.0 bar • آب دمین تصفیه‌شده + محلول ضدیخ و ضدخوردگی"),
          DatasheetSpec("اجزای کلیدی مدار", "پمپ‌های سیرکولاسیون (Duty/Standby)، سرج تانک تحت فشار، مبدل‌ها و فن‌کولرها"),
          DatasheetSpec("خنک‌کاری تجهیزات هدف", "کولرهای روغن روانکاری MBV و کولرهای هوای مدار بسته ژنراتور ۲۰ کیلوولت"),
          DatasheetSpec("کنترل استارت فن‌ها", "راه‌اندازی پله‌ای فن‌ها برای جلوگیری از افت ولتاژ باس مصرف داخلی ۴۰۰V"),
        ),
      referenceSource = "V94.2 MPR Closed Cooling System",
      referenceUrl = "https://www.siemens-energy.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-IGN-VAP",
      modelName = "Propane Ignition Gas Package, Vaporizer & Spark Igniters (11MBQ)",
      manufacturer = "Siemens V94.2 Ignition Package",
      standardOrCode = "NFPA 85 • KKS: 11MBQ10AA091 / AH001",
      summary = "سامانه گاز پروپان جرقه‌زن همراه با بخارساز الکتریکی ۷۰ درجه سانتی‌گراد، مشعل‌های کمکی و ترانس‌های جرقه دو محفظه احتراق.",
      specs =
        listOf(
          DatasheetSpec("سوخت کمکی جرقه‌زن", "مخزن گاز پروپان مایع + تبخیرکننده کنترل‌شده در دمای ~70°C"),
          DatasheetSpec("سیکل عمل در استارت", "پرج کامل توربین/بویلر <- روشن شدن جرقه و بازشدن MBQ <- تشخیص شعله توسط UV/IR"),
          DatasheetSpec("آزمون و ایمنی", "دارای شیر قطع دوگانه، مانیتورینگ فشار مخزن پروپان و قطع بلافاصله پس از تثبیت شعله اصلی"),
        ),
      referenceSource = "V94.2 MBQ Ignition System",
      referenceUrl = "https://www.siemens-energy.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-CCPP-TRB-TSI-VM600",
      modelName = "Meggitt Vibro-Meter VM600 Turbine Supervisory Instrumentation (TSI)",
      manufacturer = "Meggitt Vibro-Meter (Switzerland)",
      standardOrCode = "API 670 / SIL 1 • KKS: 11MBD11CY101 / CJP03",
      summary = "سیستم پایش ارتعاش مطلق/نسبی، KeyPhasor، نوسان احتراق (CP104 Humming) و حسگر شعله UV/IR با منطق First Trip.",
      specs =
        listOf(
          DatasheetSpec("کد چادرملو / زیمنس", "CH-IND-CCPP-TRB-TSI-VM600  /  11MBD11CY101 & CJP03"),
          DatasheetSpec("لرزش مطلق بدنه (CA202 پیزو)", "آلارم/حد بحرانی 14.7 mm/s برای یاتاقان‌های توربین و ژنراتور"),
          DatasheetSpec("لرزش نسبی شفت (TQ402 گردابی)", "حد آستانه 90 µm/pp + پراب سرعت و مرجع فاز KeyPhasor"),
          DatasheetSpec("سنسور نوسان احتراق (CP104)", "محدوده ایمن Premix زیر 1.4% برای پیشگیری از Humming مخرب"),
          DatasheetSpec("حفاظت شعله (Flame Scanner)", "سنسورهای UV/IR دوگانه در محفظه‌های چپ و راست مجهز به شاتر خودآزما"),
        ),
      referenceSource = "Meggitt VM600 & V94.2 CJP Protection",
      referenceUrl = "https://www.meggittsensing.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-SUBST-ARF-230KV-TRF",
      modelName = "Arfa 230/33 kV Substation Transformers & AIS/SF6 Switchgear",
      manufacturer = "ایران‌ترانسفو / تجهیزات فشارقوی زیمنس/پارس‌سوئیچ",
      standardOrCode = "IEC 62271 / IEC 60076 • KKS: 00BCT10GT001",
      summary = "پست برق ۲۳۰ کیلوولت مجاور نیروگاه سرو چادرملو جهت دریافت توان نیروگاهی و تغذیه کوره‌های قوس فولاد ارفع و واحدهای صنعتی.",
      specs =
        listOf(
          DatasheetSpec("کد چادرملو / زیمنس", "CH-IND-SUBST-ARF-230KV-TRF  /  00BCT10GT001"),
          DatasheetSpec("سطوح ولتاژ پست ارفع", "خطوط ورودی/خروجی 230 kV و فیدرهای صنعتی 33/66 kV"),
          DatasheetSpec("کلیدخانه و بریکرها", "بریکرهای گازی SF6، سکسیونرهای باس و خط، ترانس جریان CT/PT"),
          DatasheetSpec("رله‌های حفاظتی و دیسپاچینگ", "حفاظت دیفرانسیل باس و ترانس (87B/87T)، دیستانس (21) و RTU دیسپاچینگ"),
        ),
      referenceSource = "Regional Grid & Arfa Substation Profile",
      referenceUrl = "https://www.irantransfo.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-MIN-SAGH-CRU-PRM-GYR",
      modelName = "Primary Gyratory Ore Crusher (Heavy-Duty 60\"×89\" Class)",
      manufacturer = "Metso / Fuller-Traylor",
      standardOrCode = "Iron Ore Comminution • KKS: 10ENA10AC001",
      summary = "سنگ‌شکن اولیه ژیراتوری با تنظیم هیدرولیکی محور اصلی برای خردایش کانسنگ سنگ‌آهن معدن چادرملو تا ۱٬۶۰۰ تن/ساعت.",
      specs =
        listOf(
          DatasheetSpec("ظرفیت بهره‌برداری", "تا 1,600 تن/ساعت (محدوده دهانه خروجی OSS از 165 تا 230 mm)"),
          DatasheetSpec("توان الکتروموتور محرک", "600 تا 750 kW با سیستم روغن گردشی تحت فشار و هیدروست"),
          DatasheetSpec("ساختار بدنه و محور", "فولاد ریخته‌گری سنگین Top/Bottom Shell + شفت فورج‌شده و اسپایدر"),
        ),
      referenceSource = "Metso Mining Gyratory Crusher DS",
      referenceUrl = "https://www.metso.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-MIN-CONC-GRD-SAG-ML1",
      modelName = "Semi-Autogenous Grinding (SAG) & Ball Mill Concentrator",
      manufacturer = "FLSmidth / Metso",
      standardOrCode = "Wet Iron Ore Grinding • KKS: 10ENB10AM001",
      summary = "آسیاب نیمه‌خودشکن تر در خطوط ۱ تا ۶ کارخانه تغلیظ چادرملو برای تولید بیش از ۱۰ میلیون تن کنسانتره در سال.",
      specs =
        listOf(
          DatasheetSpec("ظرفیت خطوط تغلیظ چادرملو", "بیش از 10 میلیون تن کنسانتره در سال (خطوط ۱ تا ۶)"),
          DatasheetSpec("توان درایو و نسبت L/D", "درایوهای 5 تا 20+ MW • نسبت L/D بین 0.35 تا 0.50"),
          DatasheetSpec("اجزای سایشی داخلی", "لاینرها و لیفترهای قابل تعویض به همراه بار گلوله فولادی آلیاژی"),
        ),
      referenceSource = "Metso & FLSmidth Grinding DS",
      referenceUrl = "https://www.metso.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-MIN-CONC-SEP-MAG-LMS",
      modelName = "Wet Drum Magnetic Separators (LIMS / WHIMS)",
      manufacturer = "Metso / Outotec Mineral Processing",
      standardOrCode = "Wet Magnetic Separation • KKS: 10ENC10AT001",
      summary = "جداکننده مغناطیسی درام تر شدت پایین و بالا برای بازیابی مگنتیت و هماتیت با خلوص گندله‌سازی.",
      specs =
        listOf(
          DatasheetSpec("شدت میدان مغناطیسی LIMS", "1,000 تا 5,000 Gauss (فریت استرانسیم و نئودیمیم)"),
          DatasheetSpec("ابعاد استاندارد درام", "قطر 750 تا 1,200 mm • عرض 1,500 تا 3,000 mm • توان 3–15 kW"),
          DatasheetSpec("محصول و بازیابی آب", "کنسانتره پرعیار + محصول جانبی آپاتیت + برگشت آب از تیکنرها"),
        ),
      referenceSource = "Metso Magnetic Separation DS",
      referenceUrl = "https://www.metso.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-PEL-GRN-BLD-DSC",
      modelName = "Industrial Iron Ore Pelletizing (Balling) Disc",
      manufacturer = "سیستم گندله‌سازی اردکان",
      standardOrCode = "DR-Grade Agglomeration • KKS: 20FDA10AM001",
      summary = "دیسک گندله‌ساز زاویه قابل تنظیم ۴۵°–۵۵° با ظرفیت خط ۳.۴ میلیون تن گندله خام و پخته در سال.",
      specs =
        listOf(
          DatasheetSpec("ظرفیت خط گندله‌سازی", "3.4 میلیون تن گندله در سال"),
          DatasheetSpec("قطر، زاویه و سرعت دیسک", "قطر 3–7.5 m • زاویه 45–55° • سرعت 4–10 rpm با VFD"),
          DatasheetSpec("استاندارد گندله خروجی", "قطر 9–16 mm • عیار Fe ≥ 67% • استحکام فشاری ≥ 250 kg/pellet"),
        ),
      referenceSource = "Pelletizing & DR-Grade Specs",
      referenceUrl = "https://www.midrex.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-DRI-RFR-MEG-SHF",
      modelName = "Megamodule Direct Reduced Iron (DRI) Shaft Reactor",
      manufacturer = "MIDREX® Megamod Technology",
      standardOrCode = "Counter-Current DRI Reactor • KKS: 21FEA10AC001",
      summary = "کوره شفت احیای مستقیم ۱.۵۵ میلیون تنی اردکان با متالیزاسیون ۹۲–۹۶٪ و تغذیه گاز احیای H2/CO.",
      specs =
        listOf(
          DatasheetSpec("ظرفیت و فلزشدگی", "1.55 میلیون تن DRI در سال • درجه فلزشدگی 92–96%"),
          DatasheetSpec("ترکیب کربن و گاز احیا", "کربن محصول 1.0–2.5% (Fe3C) • نسبت H2/CO ≈ 1.5–2.0"),
          DatasheetSpec("ایمنی انبارش DRI", "پوشش گاز خنثی نیتروژن جهت پیشگیری از اکسیداسیون مجدد"),
        ),
      referenceSource = "MIDREX Technologies DS",
      referenceUrl = "https://www.midrex.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-DRI-RFR-CAT-REF",
      modelName = "Catalytic Steam-CO2 Gas Reformer & Compressors",
      manufacturer = "MIDREX Catalytic Reformer",
      standardOrCode = "API 617 / High-Temp Reforming • KKS: 21FEB10AH001",
      summary = "ریفرمر کاتالیستی تیوب‌های نیکل-کروم در دمای ۹۰۰–۱٬۰۰۰°C همراه با کمپرسورهای فرآیندی گردش گاز.",
      specs =
        listOf(
          DatasheetSpec("دمای تیوب‌های کاتالیست", "900°C تا 1,000°C با سیستم بازیابی حرارت دودکش"),
          DatasheetSpec("کمپرسورهای فرآیندی", "کمپرسورهای API 617 با خنک‌کاری بین‌مرحله‌ای و سیل گاز"),
          DatasheetSpec("کنترل ایمنی و احتراق", "پایش نشت LEL و تریپ اضطراری پیوسته DCS"),
        ),
      referenceSource = "MIDREX Reformer Spec",
      referenceUrl = "https://www.midrex.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-STEEL-MLT-EAF-UHP",
      modelName = "Ultra-High Power Electric Arc Furnace (UHP-EAF)",
      manufacturer = "Tenova / Steelmaking Line Ardakan",
      standardOrCode = "Continuous DRI-Feeding EAF • KKS: 30GAA10AC001",
      summary = "کوره قوس الکتریکی با ظرفیت ۱ میلیون تن شمش در سال و شارژ پیوسته آهن اسفنجی از سقف.",
      specs =
        listOf(
          DatasheetSpec("ظرفیت و وزن ذوب", "1 میلیون تن شمش/سال • Tap Weight: 100–180 تن"),
          DatasheetSpec("زمان Tap-to-Tap و تغذیه DRI", "35–55 دقیقه • شارژ پیوسته 27–35 kg/min per MW"),
          DatasheetSpec("انرژی مصرفی و سرباره", "500–650 kWh/t (سرد) • کنترل سرباره پفکی (Foamy Slag)"),
        ),
      referenceSource = "Tenova EAF Reference",
      referenceUrl = "https://www.tenova.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-STEEL-CST-CCM-BLT",
      modelName = "Multi-Strand Curved-Mold Continuous Casting Machine (CCM)",
      manufacturer = "کاستینگ مداوم چندشاخه فولادسازی اردکان",
      standardOrCode = "Curved-Mold CCM • KKS: 30GAB10AM001",
      summary = "ماشین ریخته‌گری مداوم قالب خمیده برای تولید شمش‌های بیلت و بلوم با خلوص متالورژیکی بالا.",
      specs =
        listOf(
          DatasheetSpec("مقاطع خروجی شمش", "بیلت: 130×130 تا 200×200 mm • بلوم: تا 300×400 mm"),
          DatasheetSpec("سرعت ریخته‌گری و شعاع", "سرعت 2.0–4.5 m/min • شعاع قوس R = 8–12 m"),
          DatasheetSpec("تجهیزات قالب و برش", "قالب مسی آب‌گرد + نوسانگر + اسپری ثانویه و برش هیدرولیک/اکسیژن"),
        ),
      referenceSource = "Continuous Casting Industrial Spec",
      referenceUrl = "https://www.tenova.com",
    ),
    EquipmentDatasheet(
      equipmentCode = "CH-IND-STEEL-ELC-OLT-TRF",
      modelName = "UHP EAF Furnace Transformer (OLTC) & Pulse-Jet Baghouse",
      manufacturer = "ترانسفورماتور کوره قوس + بگ‌هاوس فولادسازی",
      standardOrCode = "IEC 60076-1 • KKS: 30BAT10GT001",
      summary = "ترانس ۹۰–۱۵۰ MVA مجهز به تپ‌چنجر زیربار ۳۳ پله و غبارگیر فیلتر کیسه‌ای پالس‌جت سالن ذوب.",
      specs =
        listOf(
          DatasheetSpec("توان و جریان ثانویه", "90–150 MVA • ولتاژ ثانویه 300–1,200 V با جریان > 100 kA"),
          DatasheetSpec("تپ‌چنجر زیربار (OLTC)", "۱۶ تا ۳۳ پله سرعت‌بالا مقاومتی برای کلیدزنی مکرر روزانه"),
          DatasheetSpec("سیستم غبارگیر بگ‌هاوس", "100,000–500,000 ACFM • کیسه‌های PTFE/Nomex پالس‌جت 90–100 psi"),
        ),
      referenceSource = "EAF Transformer & Baghouse Spec",
      referenceUrl = "https://www.gevernova.com",
    ),
  )
