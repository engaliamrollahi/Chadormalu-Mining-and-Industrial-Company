package com.example.model

data class DatasheetSpec(
  val parameter: String,
  val value: String,
)

data class EquipmentDatasheet(
  val equipmentCode: String,
  val modelName: String,
  val manufacturer: String,
  val standardOrCode: String,
  val summary: String,
  val specs: List<DatasheetSpec>,
  val referenceSource: String,
  val referenceUrl: String,
)

object EquipmentDatasheetRepository {

  val datasheets: List<EquipmentDatasheet> =
    listOf(
      EquipmentDatasheet(
        equipmentCode = "CH-IND-SOLAR-PV-MOD-TRN",
        modelName = "Trina Solar Vertex Half-Cell (345 / 505 / 535 / 550W) + HIS H1Z2Z2-K",
        manufacturer = "Trina Solar • Jention • HIS Renewables",
        standardOrCode = "IEC 61215 / IEC 61730 / EN 50618 • KKS: 50PVS10EA001",
        summary = "دیتاشیت ماژول‌های تک‌کریستال Half-Cell سری TSM-DE19 (۲۸٬۶۸۴ پنل در ۲۰۲ لاین) و کابل فتوولتائیک ۶mm² HIS Solar.",
        specs =
          listOf(
            DatasheetSpec("توان نامی ماژول (Pmax)", "535 Wp / 550 Wp (و سری 345/505 W)"),
            DatasheetSpec("راندمان ماژول (ηm)", "20.5% تا 22.0%"),
            DatasheetSpec("ولتاژ مدار باز (Voc)", "37.3 V (535W) / 37.9 V (550W)"),
            DatasheetSpec("جریان اتصال کوتاه (Isc)", "18.36 A (535W) / 18.52 A (550W)"),
            DatasheetSpec("حداکثر ولتاژ سیستم / ضریب دمایی", "1500 V DC • ضریب دمایی -0.34 %/°C"),
            DatasheetSpec("نصب مکانیکی و ابعاد", "2384 × 1096 × 30 mm • 28.3 kg • ۴ لقمه نگه‌دارنده و دیود بای‌پس"),
            DatasheetSpec("تحمل بار برف / باد", "5400 Pa (مثبت) / 2400 Pa (منفی)"),
            DatasheetSpec("مشخصات کابل DC سایت", "۲۳۴٬۰۰۰ متر کابل 6mm² HIS H1Z2Z2-K (دو جفت ۸تایی موازی به هر اینورتر)"),
          ),
        referenceSource = "Trina Solar, HIS Renewables & Omid Solar O&M",
        referenceUrl = "https://www.trinasolar.com",
      ),
      EquipmentDatasheet(
        equipmentCode = "CH-IND-SOLAR-INV-KAC-60TL",
        modelName = "KACO Blueplanet 60.0 TL3 (Three-Phase String Inverter)",
        manufacturer = "KACO new energy (Germany)",
        standardOrCode = "IEC 62109-1/-2 / IP65 • KKS: 50BRU10GT001",
        summary = "اینورتر استرینگ سه‌فاز بدون ترانس ۶۰kVA با استارت تزریق ۶۷۰V DC، کلید روتاری روی درب و فیوز فشنگی محافظ قطب مثبت.",
        specs =
          listOf(
            DatasheetSpec("حداکثر توان پیشنهادی PV", "90,000 Wp (۲۰۲ دستگاه در ۵ بلوک)"),
            DatasheetSpec("محدوده ولتاژ MPPT / کاری", "580 – 900 V DC (کاری تا 1050 V / بدون‌بار 1100 V)"),
            DatasheetSpec("ولتاژ نامی و استارت تزریق", "600 V نامی • شروع تزریق خودکار در 670 V DC"),
            DatasheetSpec("حداکثر جریان ورودی / اتصال کوتاه", "107 A / 190 A (1 MPPT)"),
            DatasheetSpec("توان و ولتاژ خروجی AC", "60,000 VA • 230/400 V (3/N/PE) • 50 Hz (3×86.7 A)"),
            DatasheetSpec("راندمان / THD", "98.5% حداکثر / 98.1% اروپایی • THD < 1.6%"),
            DatasheetSpec("حفاظت و درب ایمنی", "IP65 • ۲ چفت قفل T + کلید روتاری + فیوز فشنگی قطب + DC"),
            DatasheetSpec("اتصال شبکه و اتاق فرمان", "Ethernet / RS485 / سوکت شبکه داخلی متصل به سوییچ فیبر LV و RTU"),
          ),
        referenceSource = "KACO new energy & Omid Solar O&M",
        referenceUrl = "https://kaco-newenergy.com",
      ),
      EquipmentDatasheet(
        equipmentCode = "CH-IND-SOLAR-TRK-DEG-EKS1",
        modelName = "DEGERtracker S100 Series (403 EKS1 Motors & Gearboxes)",
        manufacturer = "DEGERenergie (Germany)",
        standardOrCode = "CE / EN ISO 1461 • KKS: 50PVT10AM001",
        summary = "ردیاب تک‌محوره شرق‌به‌غرب با ۴۰۳ موتور و گیربکس EKS1، افزایش تولید حدود ۳۰٪ و موقعیت ایمن طوفان ۵۵ درجه.",
        specs =
          listOf(
            DatasheetSpec("دامنه چرخش روزانه", "۰° (شرق) تا ۱۰۵° (غرب)؛ بازگشت شبانه به ۰° چهار ساعت بعد غروب (~۲۱–۲۲)"),
            DatasheetSpec("عملگر مکانیکی", "۴۰۳ موتور DC مدل EKS1 + ۴۰۳ گیربکس + ۴۰۳ زاویه‌سنج"),
            DatasheetSpec("حفاظت باد (Safe Position)", "زاویه امن ۵۵° هنگام باد > 12 m/s؛ خروج خودکار پس از افت به < 8 m/s"),
            DatasheetSpec("حفاظت برف و طوفان بارانی", "زاویه ۰° در برف؛ بارانی: ۶–۱۲ صبح ۳۰°، ۱۲–۲۱ شب ۹۰°، پس از ۲۱ صفر°"),
            DatasheetSpec("تنظیم کلمپ محور در لغزش", "در گرانش ۰° یا ۱۰۵° با آچار آلن + چکش پلاستیکی (تیم ۲–۳ نفره)"),
            DatasheetSpec("سازه و تغذیه", "فولاد گالوانیزه گرم EN ISO 1461 • تغذیه 100–240 V AC (فیوز 10A ACCB)"),
          ),
        referenceSource = "DEGERenergie & Omid Solar Manual",
        referenceUrl = "https://www.degerenergie.de",
      ),
      EquipmentDatasheet(
        equipmentCode = "CH-IND-SOLAR-TRK-SEN-MLD",
        modelName = "DEGER EK-S1 Controller + MLD Light Sensor + D100 Wind/Snow",
        manufacturer = "DEGERenergie (Germany)",
        standardOrCode = "IP55 Protection • KKS: 50PVT20CF001",
        summary = "۲۰۴ تابلوی کنترل EK-S1، ۲۰۴ حسگر ردیابی نور MLD و ۳ حسگر بادوبرف D100 با قابلیت ریست سخت‌افزاری پایه ۷ و ۸.",
        specs =
          listOf(
            DatasheetSpec("کنترلرهای میدان EK-S1", "۲۰۴ دستگاه • LED سبز (تغذیه ۱۰A) و LED قرمز (خطا/فالت)"),
            DatasheetSpec("روش ریست فالت سنسور", "اتصال کوتاه موقت پایه‌های ۷ و ۸ سوکت داخل تابلو EK-S1"),
            DatasheetSpec("رفع هنگ کنترلر یا اختلاف >۲۰°", "قطع کلید مینیاتوری ۱۰A ترکر در ACCB به‌مدت ۱ تا ۵ دقیقه"),
            DatasheetSpec("سنسورهای ردیاب نور (MLD)", "۲۰۴ عدد • خطای ابری بین ساعت ۱۱–۱۳ به‌دلیل اوج زاویه خورشید نیازمند ریست نیست"),
            DatasheetSpec("سنسورهای باد و برف D100", "۳ عدد (از جمله BL3-R21 و BL5-R31) جهت ارسال فرمان ۵۵° کل روت‌ها"),
          ),
        referenceSource = "DEGERenergie Control & O&M Doc",
        referenceUrl = "https://www.degerenergie.de",
      ),
      EquipmentDatasheet(
        equipmentCode = "CH-IND-SOLAR-ACCB-ZGP-BOX",
        modelName = "AC Combiner Box (ACCB — 5-Way MCCB + 10A Tracker MCB)",
        manufacturer = "پارس زنگان / تابلوسازی صنعتی",
        standardOrCode = "IEC 61439 / IP65 • KKS: 50BFA10GH001",
        summary = "۵۰ تابلوی ACCB در ۵ بلوک (BL1..BL5)؛ تجمیع‌کننده خروجی ۴ اینورتر همراه با کلید زاپاس (به‌جز ACCB-137 و ACCB-202) و فیوز ۱۰A ترکر.",
        specs =
          listOf(
            DatasheetSpec("ساختار داخلی هر باکس", "۵ کلید ACCB (۴ اینورتر + ۱ Spare، به‌جز باکس 137 و 202 بدون Spare)"),
            DatasheetSpec("تغذیه ترکرها در ACCB", "۱ فیوز مینیاتوری 10A مدار کنترل EK-S1 (روت ۲/۳ قبل خط اول ۵۵°)"),
            DatasheetSpec("تقسیم‌بندی روت‌ها و لاین‌ها", "روت ۱: لاین ۱–۷۶ • روت ۳: لاین ۷۷–۱۳۲ • روت ۲: لاین ۱۳۳–۲۰۲"),
            DatasheetSpec("اتصال به پست‌های ۲۵۰۰kVA", "هر ۱۰ ACCB (یک بلوک کامل BL1..BL5) متصل به ۱ پست کمپکت"),
            DatasheetSpec("ولتاژ کاری و استاندارد", "400 V AC 50 Hz • محفظه IP65 ضدگردوغبار و UV کویر"),
          ),
        referenceSource = "IEC 61439 & Omid Solar 50 ACCB Map",
        referenceUrl = "https://webstore.iec.ch",
      ),
      EquipmentDatasheet(
        equipmentCode = "CH-IND-SOLAR-SUB-CMP-2500",
        modelName = "Iran Transfo 2500 kVA Oil Transformer + ZanganPars 7-Cell Compact",
        manufacturer = "ایران‌ترانسفو / زنگان‌پارس",
        standardOrCode = "IEC 60076 / Tavanir • KKS: 50BAT10GT001",
        summary = "۵ پست کمپکت ۷ سلولی هرکدام با ترانس ۲۵۰۰kVA (۴۰۰V/20kV)، اینترلاک کلید دژنکتور/اهرم ارت دوگانه و رله بوخهلتز.",
        specs =
          listOf(
            DatasheetSpec("توان و نسبت تبدیل", "2500 kVA • 20 kV / 0.4 kV • 50 Hz • Dyn11 (ONAN)"),
            DatasheetSpec("تجهیزات حفاظتی ترانس", "رله بوخهلتز (کنترل حباب)، فشار، دمای روغن/سیم‌پیچ و UPS ۲۲۰V"),
            DatasheetSpec("ترتیب ایمن بی‌ترانس‌کردن", "۱) قطع دژنکتور و بردن کلید  ۲) قفل ارت بالا  ۳) قفل و بستن ارت پایین"),
            DatasheetSpec("برق‌دار کردن مجدد (Reverse)", "بازکردن ارت و چک چشمی تیغه‌ها، شارژ فنر MV/LV و زدن Close Command کلید LV"),
            DatasheetSpec("امپدانس و عایق", "Z% = 6% • BIL = 125 kV • تپ چنجر ±2×2.5%"),
          ),
        referenceSource = "Iran Transfo & Omid Solar SOP 5-1-10",
        referenceUrl = "https://www.irantransfo.com",
      ),
      EquipmentDatasheet(
        equipmentCode = "CH-IND-SOLAR-OPM-SW-WASH",
        modelName = "C.P.G Pars 6-Jack Solar Wash + ITM Tabriz 475 Tractor",
        manufacturer = "سی‌پی‌جی پارس • تراکتورسازی تبریز (ITMCo)",
        standardOrCode = "Siemens SIMATIC S7 PLC • KKS: 50PWS10AM001",
        summary = "ربات شستشوی ۶ جکه (۲۰۰kg روی تراکتور ۴۷۵)، کنترل‌شده با PLC زیمنس، HMI لمسی، ریموت ۹ ردیفه و ۲ سنسور آلتراسونیک.",
        specs =
          listOf(
            DatasheetSpec("۶ جک هیدرولیک سولارواش", "جک ۱(چرخش ۰–۱۸۰°/کار ۹۰°)، ۲(بازو ۹۰–۱۵۰°)، ۳(افقی ۰–۱۷۰°)، ۴(ارتفاع/قفل)، ۵(تیلت ±۶۰°)، ۶(کاور برس)"),
            DatasheetSpec("ریموت کنترل بی‌سیم (۹ ردیف)", "۱چپ امرجنسی / ۱راست روتاری سبز / ۲–۶ جک‌های ۱–۵ / ۷چپ استارت / ۷راست جک ۶"),
            DatasheetSpec("محدودیت‌های فصلی و حرارتی", "آب مقطر/پرمیت (ΔT با پنل ≤ 10°C)؛ تابستان شب ۳۵°؛ زمستان صبح ۷۵° و عصر ۳۵°"),
            DatasheetSpec("ایمنی و جاده (HSE)", "توقف مطلق در باد > 10 m/s یا بارش (تا خشک‌شدن کامل جاده خاکی)؛ شکستگی جک = توقف + پرمیت پارسه"),
            DatasheetSpec("موتور تراکتور و گرم‌شدن هیدرولیک", "تراکتور ۴۷۵ (۷۵ HP دیزل)؛ در سرمای زمستان ۱۵–۳۰ دقیقه زمان گرم‌شدن هیدرولیک لازم است"),
          ),
        referenceSource = "C.P.G Pars Solar Wash O&M Manual (20p)",
        referenceUrl = "https://www.itm.co.ir",
      ),
      EquipmentDatasheet(
        equipmentCode = "CH-IND-SOLAR-MET-LFT-IPC",
        modelName = "Lufft WS600-UMB + Meteo Control Data Loggers + Dual IPC",
        manufacturer = "Lufft (OTT HydroMet) • meteocontrol",
        standardOrCode = "Modbus-RTU / RS485 / IP66 • KKS: 50CYA10CK001",
        summary = "ایستگاه هواشناسی اولتراسونیک-راداری Lufft متصل به ۱۰ دیتالاگر و ۲ ماژول IPC در کمد LV پست‌های کمپکت ۴ و ۵.",
        specs =
          listOf(
            DatasheetSpec("سنسورهای جوی Lufft WS600", "باد 0–75 m/s، دما -50..+60°C، رطوبت 0–100%، فشار و رادار بارش ۲۴ GHz"),
            DatasheetSpec("تجهیزات کنترل و دیتالاگر", "۱۰ دیتالاگر Meteo Control + سوییچ فیبر نوری + اتاق فرمان RTU"),
            DatasheetSpec("رفع اختلال ترکر در اتاق فرمان (SOP 5-1-3)", "خروج کابل USB آبی ماژول IPC در بخش LV پست ۴ و ۵ به مدت ۱ تا ۵ دقیقه پیش از ریست IPC"),
            DatasheetSpec("تغذیه و حفاظت محیطی", "24 V DC • درجه حفاظت IP66 • پروتکل RS485 دو سیمی"),
          ),
        referenceSource = "Lufft, meteocontrol & Omid Solar SOP 5-1-3",
        referenceUrl = "https://www.meteocontrol.com",
      ),
      EquipmentDatasheet(
        equipmentCode = "CH-IND-CCPP-TRB-SYS-SGT5",
        modelName = "Siemens SGT5-2000E (V94.2) Heavy-Duty Gas Turbine (166 MW)",
        manufacturer = "Siemens Energy (SGT5-2000E / V94.2)",
        standardOrCode = "ISO 2314 / 50 Hz • KKS: 11MBA10AM001 (G11/12=11/12 • G21/22=21/22)",
        summary = "توربین گاز تک‌شفت ۱۶۶ مگاواتی با کمپرسور ۱۶ طبقه (نسبت فشار ۱۲:۱)، ۲ محفظه احتراق سیلویی، ۸ برنر هیبرید و ۶ زون دمایی اگزوز.",
        specs =
          listOf(
            DatasheetSpec("توان ISO و حداکثر مکانیکی", "166 MW الکتریکی • حداکثر مکانیکی 173 MW (۳۴.۷٪ ساده / ۵۲.۵٪ ترکیبی)"),
            DatasheetSpec("سرعت نامی / استارت / تریپ", "3,000 rpm (50 Hz) • SFC فعال ~۲۱۰۰–۲۳۰۰ rpm • تریپ بیش‌سرعت در ۳۲۴۰ rpm (۱۰۸٪)"),
            DatasheetSpec("کمپرسور و پره‌های IGV", "۱۶ طبقه • نسبت فشار ۱۲:۱ • زاویه IGV از ۱۰۲° (حداقل بار) تا ۱۴۲° (حداکثر باز)، استارت ۱۲۸°"),
            DatasheetSpec("سیستم احتراق هیبرید Low-NOx", "۲ محفظه چپ/راست، ۸ برنر + ۸ پایلوت • سوئیچ Diffusion به Premix در ~۲۰ MW"),
            DatasheetSpec("شیرهای ضدسرج (Blow-Off)", "طبقات ۵ و ۱۰ کمپرسور (بستن در ۲۲۸۰ و ۲۹۴۰ rpm هنگام بالا رفتن دور)"),
            DatasheetSpec("محافظت دمای اگزوز (OTC / Diff)", "دمای اگزوز ۵۴۱°C (۵۲۵ kg/s) • ۶ زون ترموکوپل + ۶ ترمومتر متقاطع دیفرانسیل محفظه‌ها"),
          ),
        referenceSource = "V94.2 General & Specialized O&M (171p)",
        referenceUrl = "https://www.siemens-energy.com",
      ),
      EquipmentDatasheet(
        equipmentCode = "CH-IND-CCPP-BLR-HRSG-DRM",
        modelName = "Dual-Pressure Heat Recovery Steam Generator (HRSG)",
        manufacturer = "بویلر بازیاب دوفشاره HP/LP با مشعل کمکی",
        standardOrCode = "ASME Boiler Code I • KKS: 11HAD10BB001 (HRSG 11/12 و 21/22)",
        summary = "بویلر بازیاب دوفشاره دریافت‌کننده دود ۵۴۱°C با دبی ۵۲۵ kg/s جهت تولید بخار فوق‌گرم برای توربین بخار ۱۶۰ مگاواتی.",
        specs =
          listOf(
            DatasheetSpec("چیدمان بلوک‌های سرو چادرملو", "۲ بلوک 2×2×1 (بلوک ۱: G11/G12 کد 11/12 و بخار S1 کد 10 • بلوک ۲: G21/G22 کد 21/22 و بخار S2 کد 20)"),
            DatasheetSpec("دما و دبی گاز داغ ورودی", "541°C • 525 kg/s + امکان مشعل اضافی Duct Firing در پیک"),
            DatasheetSpec("بخش‌های اصلی داخلی بویلر", "اکونومایزر، درام بخار HP/LP، اواپراتور سیرکولاسیون و سوپرهیتر"),
            DatasheetSpec("کنترل ایمن درام و پرج (Purge)", "کنترل سطح سه‌عنصری + تخلیه پیوسته/متناوب Blowdown و پرج الزامی پیش از جرقه"),
          ),
        referenceSource = "Combined Cycle HRSG Engineering",
        referenceUrl = "https://www.siemens-energy.com",
      ),
      EquipmentDatasheet(
        equipmentCode = "CH-IND-CCPP-STM-ACC-CON",
        modelName = "Condensing Steam Turbine (160 MW) + Air-Cooled Condenser (ACC)",
        manufacturer = "توربین بخار متراکم‌شونده + کندانسور هوایی کویری",
        standardOrCode = "ASME PTC 6 / HEI • KKS: 10MAC10 / 10MAG / 10LCB (بلوک ۲: 20)",
        summary = "توربین بخار ۱۶۰ مگاواتی ۳۰۰۰ دور متصل به کندانسور هواخنک A-Frame جهت کاهش مصرف آب بالای ۹۵٪ در اقلیم اردکان.",
        specs =
          listOf(
            DatasheetSpec("توان و سرعت نامی", "160 MW @ 3,000 rpm (جمع بلوک 492 MW ISO)"),
            DatasheetSpec("سامانه‌های مکمل بخار", "دی‌ائراتور هوازدایی، تصفیه کندانس CPP، پمپ‌های CEP، بوستر/BFP و اجکتور خلأ"),
            DatasheetSpec("سیستم خنک‌کاری خشک ACC", "لوله‌های فین‌دار آلومینیوم-فولاد A-Frame با فن‌های محوری دورمتغیر (فشار ۰.۱–۰.۲۵ bar)"),
            DatasheetSpec("مزیت حیاتی منطقه‌ای", "عدم نیاز به برج خنک‌کن تر؛ صرفه‌جویی چشمگیر آب در منطقه اردکان"),
          ),
        referenceSource = "HEI ACC & CCPP Steam Cycle",
        referenceUrl = "https://www.siemens-energy.com",
      ),
      EquipmentDatasheet(
        equipmentCode = "CH-IND-CCPP-ELC-GSU-SWY",
        modelName = "GSU Power Transformer, LCC 6.6kV/400V & 230/400kV Switchyard",
        manufacturer = "ایران‌ترانسفو / زیمنس / ABB",
        standardOrCode = "IEC 60076 / IEEE C57.12 • KKS: 11BAT10 (GT) / 10BAT10 (ST) • BBE / BKA",
        summary = "پست فشارقوی ۲۳۰/۴۰۰ کیلوولت، ترانس‌های GSU (گازی 11/12BAT و بخار 10BAT در بلوک ۱؛ 21/22BAT و 20BAT در بلوک ۲)، ترانس یونیت BKA و باس‌های اضطراری BME/BUB.",
        specs =
          listOf(
            DatasheetSpec("ترانس‌های قدرت و مصرف داخلی", "11/12BAT10GT001 (GSU گازی) و 10BAT10GT001 (GSU بخار S1) • 11/12BKA (یونیت GT) • بلوک ۲: 21/22 و 20"),
            DatasheetSpec("باس‌های ولتاژ در ساختمان LCC", "باس 15.75/20kV (UBA) • باس 6.6kV (11/12BBE گازی و 10BBE بخار) • باس 400V (BFA/BMA/BJA) • باس اضطراری BME"),
            DatasheetSpec("باتری‌خانه و تغذیه DC", "11/12BUB (DC گازی)، 10BUB (بخار S1) و 00BUB (مشترک سایت) + دیزل‌ژنراتور اضطراری و سیستم سنکرون"),
            DatasheetSpec("حفاظت کلیدی الکتریکی", "رله دیفرانسیل 87G/87T، بوخهلتز، اضافه/کاهش ولتاژ، فرکانس و فاصله (Distance)"),
          ),
        referenceSource = "V94.2 Electrical KKS & Switchyard Spec",
        referenceUrl = "https://www.irantransfo.com",
      ),
    ) + extraDatasheets

  private val byCode: Map<String, EquipmentDatasheet> = datasheets.associateBy { it.equipmentCode }

  fun findByCode(code: String): EquipmentDatasheet? {
    val clean = code.trim()
    if (clean.isEmpty()) return null
    val directlyMatched = byCode[clean]
    if (directlyMatched != null) return directlyMatched
    val catalogCode = EquipmentCatalog.findByCode(clean)?.code ?: return null
    return byCode[catalogCode]
  }
}
