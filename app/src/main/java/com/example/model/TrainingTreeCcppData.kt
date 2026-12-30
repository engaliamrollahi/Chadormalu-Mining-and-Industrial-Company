package com.example.model

import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan

internal fun ccppTreeNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP",
    codeSegment = "CH-IND-CCPP",
    title = "نیروگاه سیکل ترکیبی سرو (CCPP)",
    subtitle = "توربین گاز V94.2، بویلر HRSG و BFWP، توربین بخار TSE/STC/ACC و کلیدخانه SLD",
    summary = "۲ بلوک سیکل ترکیبی (بلوک ۱: G11/G12 [کد 11/12] + S1 [کد 10]؛ بلوک ۲: G21/G22 [کد 21/22] + S2 [کد 20]) منطبق بر کتابچه‌ها و نقشه‌های فنی.",
    badgeText = "کد CCPP",
    imageRes = R.drawable.img_combined_cycle_plant,
    accentColor = IndustrialCyan,
    children =
      listOf(
        TrainingTreeNode(
          id = "IND_CCPP_TRB",
          codeSegment = "CH-IND-CCPP-TRB",
          title = "بخش توربین گاز و سیستم‌های کمکی (TRB)",
          subtitle = "لوب‌اویل، هیدرولیک ۱۶۰ bar، سوخت، Air Intake، CCW، جرقه و VM600",
          summary = "تمام زیرمجموعه‌های توربین گاز زیمنس SGT5-2000E (V94.2) به صورت درخت کاشی‌شده تا سطح تک‌تجهیز.",
          badgeText = "کد TRB",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = IndustrialCyan,
          children =
            listOf(
              sgt5GeneralOverviewNode(),
              lubeOilBranchNode(),
              hydraulicBranchNode(),
              fuelBranchNode(),
              airIntakeAndSurgeBranchNode(),
              ccwAndIgnitionAndTsiBranchNode(),
            ),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_BLR",
          codeSegment = "CH-IND-CCPP-BLR",
          title = "بویلر بازیاب HRSG و پمپ تغذیه BFWP (BLR)",
          subtitle = "درام HP/LP، پرج سرد/گرم، ۱۹ تریپ HRSG و پمپ دوفشاره Hyosung",
          summary = "بازیابی انرژی اگزوز ۵۴۱°C، توالی کامل استارت/شات‌دان HRSG و حفاظت‌های پمپ تغذیه بویلر.",
          badgeText = "کد BLR",
          imageRes = R.drawable.img_combined_cycle_plant,
          accentColor = EmeraldEco,
          children =
            listOf(hrsgMainDrumNode()) + hrsgExpandedBranchChildren(),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_STM",
          codeSegment = "CH-IND-CCPP-STM",
          title = "توربین بخار، کنترل TSE/STC، بای‌پس، MAW/MAL و ACC",
          subtitle = "SGC 01–35، تنش TSE، کنترلر FM458، بای‌پس ASA/USP، آب‌بند MAW، درین MAL و ACC",
          summary = "پوشش کامل جزبه‌جز بخش بخار نیروگاه سرو از استارت توربین ۱۶۰MW و آب‌بند/درین تا کندانسور هوایی ۴ استریتی.",
          badgeText = "کد STM",
          imageRes = R.drawable.img_eq_steam_acc_1796577654268,
          accentColor = ChadormaluAmber,
          children =
            steamTurbineSubSystemsChildren() + listOf(steamAccOverviewNode()),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_ELC",
          codeSegment = "CH-IND-CCPP-ELC",
          title = "سیستم برق، ترانس GSU و نقشه‌های Key SLD (ELC)",
          subtitle = "کلیدخانه ۴۰۰/۲۳۰kV، تابلوهای Common 00BCC–BUB و بلوک ۱ (10/11/12BBE) و بلوک ۲ (20/21/22BBE)",
          summary = "ساختار تغذیه داخلی عمومی و بلوک نیروگاهی، UPS/DC، سنکرون ژنراتور و انتقال توان ۴۹۲ مگاوات.",
          badgeText = "کد ELC",
          imageRes = R.drawable.img_eq_substation_tx_1796577611826,
          accentColor = IronTerracotta,
          children =
            listOf(gsuSubstationMainNode()) + electricalSldBranchChildren(),
        ),
      ),
  )

private fun hrsgMainDrumNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP_BLR_HRSG",
    codeSegment = "CH-IND-CCPP-BLR-HRSG-DRM",
    title = "بویلر بازیاب و درام HP/LP (11HAD10BB001)",
    subtitle = "کنترل سه‌عنصری سطح درام، شیرهای اطمینان و Blowdown",
    summary = "مشخصات کامل مبدل‌های حرارتی دوفشاره، مسیر پرج قبل از استارت توربین گاز و حفاظت سطح درام.",
    badgeText = "CH / KKS",
    imageRes = R.drawable.img_combined_cycle_plant,
    accentColor = EmeraldEco,
    detail =
      TreeEquipmentDetail(
        chadormaluCode = "CH-IND-CCPP-BLR-HRSG-DRM",
        siemensKksCode = "11HAD10BB001",
        codeBreakdown = "CH ← IND ← CCPP ← BLR(بویلر) ← HRSG ← DRM(درام بخار)",
        kksBreakdown = "11(HRSG 11؛ HRSG 12=12 و بلوک۲=21/22) • HAD10(مولد بخار بازیاب) • BB001(مخزن/درام فشار بالا)",
        overview = "بویلر بازیاب حرارت (HRSG) پل ارتباطی میان سیکل برایتون (توربین گاز) و سیکل رانکین (توربین بخار) است. دود ۵۴۱°C خروجی دیفیوزر توربین گاز پس از عبور از مشعل کمکی وارد دسته‌لوله‌های سوپرهیتر، اواپراتور و اکونومایزر می‌شود.",
        roleInSystem = "تولید بخار فوق‌گرم در دو فشار HP و LP برای توربین بخار ۱۶۰ مگاواتی و افزایش راندمان بلوک از ۳۴.۷٪ به ۵۲.۵٪.",
        workingPrinciple = "آب تغذیه توسط پمپ BFP به اکونومایزر وارد و پیش‌گرم می‌شود، در درام HP/LP و اواپراتور به بخار اشباع تبدیل شده و پس از جداسازی رطوبت در درام، وارد سوپرهیتر می‌گردد.",
        operationNotes =
          listOf(
            "دمای گاز اگزوز ورودی در بار کامل حدود ۵۴۱°C با دبی جرمی ۵۲۵ kg/s است.",
            "کیفیت آب بویلر (pH، هدایت الکتریکی و سیلیس) با دوزینگ شیمیایی و Blowdown پیوسته کنترل می‌شود.",
            "در تغییر بار سریع، کنترل سه‌عنصری (سطح درام + دبی آب + دبی بخار) از پدیده‌های Shrink و Swell جلوگیری می‌کند.",
          ),
        sgcAndTrips =
          listOf(
            "پرج اجباری ۵ دقیقه‌ای محفظه دود پیش از فرمان جرقه توربین گاز برای تخلیه گازهای نسوخته.",
            "تریپ سطح بسیار پایین (Low-Low) یا بسیار بالا (High-High) درام فشار بالا با منطق 2oo3.",
            "عملکرد شیرهای اطمینان مکانیکی (Safety Valves) و بای‌پس بخار هنگام عدم آمادگی توربین بخار.",
          ),
        pidNotes = listOf("اکونومایزر (LAA/LAB) -> درام HP (HAD10BB001) + درام LP (HAD20BB001) -> اواپراتور گردش طبیعی -> سوپرهیتر + دی‌سوپرهیتر کنترل دما."),
        electricalNotes = listOf("تغذیه پمپ‌های تغذیه بویلر BFP از باس ۶.۶kV بخار (10BBE01/02؛ بلوک۲: 20BBE) و موتوروالوهای درام از باس ۴۰۰V (11/12BJA-B)."),
        instrumentationNotes = listOf("۳ ترنسمیتر سطح اختلاف‌فشار درام (2oo3)، ترنسمیتر دبی بخار/آب، ترموکوپل دمای سوپرهیتر و آنالایزر شیمیایی پیوسته."),
        schematicType = SchematicType.HRSG_BOILER_DRUM,
      ),
  )

private fun steamAccOverviewNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP_STM_ACC",
    codeSegment = "CH-IND-CCPP-STM-ACC-CON",
    title = "توربین بخار ۱۶۰ MW و نمای کلی کندانسور هوایی ACC",
    subtitle = "ساختار A-Frame، اجکتور خلأ، پمپ CEP و مصرف آب < ۵٪ برج تر",
    summary = "بررسی کارکرد کندانسور هواخنک کویری، کنترل خلأ توسط فن‌ها و بازگردانی کندانس به بویلر.",
    badgeText = "CH / KKS",
    imageRes = R.drawable.img_eq_steam_acc_1796577654268,
    accentColor = ChadormaluAmber,
    detail =
      TreeEquipmentDetail(
        chadormaluCode = "CH-IND-CCPP-STM-ACC-CON",
        siemensKksCode = "10MAC10AM001 / 10MAG / 10LCB",
        codeBreakdown = "CH ← IND ← CCPP ← STM(بخار) ← ACC(کندانسور هوایی) ← CON(تقطیر)",
        kksBreakdown = "10(بخار S1؛ بلوک۲ S2=20) • MAC(توربین بخار) • MAG(کندانسور ACC) • LCB(پمپ کندانس) • LAA(دی‌ائراتور)",
        overview = "توربین بخار ۱۶۰ مگاواتی بخار تولیدی دو بویلر HRSG را دریافت و با خنک‌کاری خشک هوایی در سازه A-Frame (ACC) بدون مصرف آب تبخیری کندانس می‌کند.",
        roleInSystem = "تولید یک‌سوم برق کل نیروگاه بدون نیاز به سوخت اضافه و حفظ آب چرخه در اقلیم کویری اردکان.",
        workingPrinciple = "بخار اشباع خروجی آخرین طبقه توربین بخار وارد کلکتور بزرگ بالای لوله‌های پره‌دار ACC شده و با جریان هوای اجباری فن‌های VFD به آب مقطر تبدیل و در تانک کندانس جمع می‌شود.",
        operationNotes =
          listOf(
            "اجکتورهای بخار و پمپ‌های خلأ هوای غیرقابل تقطیر را قبل و حین کار از ACC تخلیه می‌کنند تا فشار زیر ۰.۲ bar حفظ شود.",
            "پمپ‌های CEP آب را پس از عبور از سیستم پولیشینگ (CPP) به دی‌ائراتور می‌فرستند.",
            "در زمستان سرعت فن‌ها کنترل می‌شود تا از یخ‌زدگی لوله‌های کناره‌ای ACC پیشگیری شود.",
          ),
        sgcAndTrips =
          listOf(
            "تریپ فشار بالا (افت خلأ شدید) کندانسور جهت جلوگیری از گرمایش اصطکاکی آخرین ردیف پره‌های توربین بخار.",
            "کاهش بار خودکار در دمای بسیار بالای محیط تابستان و تمیزکاری دوره‌ای فین‌های آلومینیومی.",
          ),
        pidNotes = listOf("توربین بخار (MAC) -> داکت اگزوز به سلول‌های A-Frame ACC (MAG) -> هات‌ول -> پمپ‌های CEP (LCB) -> تصفیه CPP -> دی‌ائراتور (LAA)."),
        electricalNotes = listOf("فن‌های عظیم ACC مجهز به درایو VFD از باس ۴۰۰V/690V؛ کنترل گروهی از PLC کندانسور در ارتباط با DCS."),
        instrumentationNotes = listOf("سنسورهای فشار مطلق خلأ (Vacuum 2oo3)، دما در مسیرهای لوله‌ها (ضدیخ) و سطح تانک هات‌ول."),
        schematicType = SchematicType.STEAM_ACC_CYCLE,
      ),
  )

private fun gsuSubstationMainNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP_ELC_GSU",
    codeSegment = "CH-IND-CCPP-ELC-GSU-SWY",
    title = "ترانس GSU، کلیدخانه ۴۰۰kV و مصرف داخلی BKA/BME/BUB",
    subtitle = "رله ۸۷T، سنکرونایزر و دیزل‌ژنراتور اضطراری",
    summary = "مسیر انتقال توان از استاتور ۲۰ کیلوولت به شبکه ۴۰۰/۲۳۰ کیلوولت و تغذیه مصرف داخلی.",
    badgeText = "CH / KKS",
    imageRes = R.drawable.img_eq_substation_tx_1796577611826,
    accentColor = IronTerracotta,
    detail =
      TreeEquipmentDetail(
        chadormaluCode = "CH-IND-CCPP-ELC-GSU-SWY",
        siemensKksCode = "11BAT10GT001 / 10BAT10 / 10BBE / BUB",
        codeBreakdown = "CH ← IND ← CCPP ← ELC(برق) ← GSU(ترانس اصلی) ← SWY(پست فشار قوی)",
        kksBreakdown = "11/12(G11/12) و 10(S1) • BAT(ترانس GSU) • BKA(یونیت ترانس) • BBE(باس ۶.۶kV) • BME(اضطراری) • BUB(باتری DC) • بلوک۲: 21/22 و 20",
        overview = "برق تولیدی ژنراتور با ولتاژ ۲۰kV به دو شاخه می‌رود: مسیر اصلی از طریق بریکر ژنراتور (GCB) و ترانس افزاینده GSU به پست ۴۰۰/۲۳۰kV و مسیر فرعی به ترانس مصرف داخلی (Unit Transformer).",
        roleInSystem = "تحویل پایدار توان بلوک‌های ۱ و ۲ به شبکه سراسری و تضمین برق اضطراری پمپ‌ها در بلک‌اوت.",
        workingPrinciple = "هنگام استارت واحد و پیش از بسته شدن بریکر ژنراتور، برق مصرف داخلی از شبکه و باس Start-up گرفته شده و پس از سنکرون روی ترانس یونیت BKA منتقل می‌شود.",
        operationNotes =
          listOf(
            "شرایط ۵ گانه سنکرون: برابری ولتاژ، برابری فرکانس (۵۰Hz)، توالی فاز صحیح و اختلاف زاویه نزدیک به صفر.",
            "در قطعی شبکه (Blackout)، دیزل‌ژنراتور بلافاصله استارت شده و باس اضطراری BME (شامل پمپ لوب‌اویل AC و شارژرهای BUB) را تغذیه می‌کند.",
            "تا لحظه روشن‌شدن دیزل، پمپ DC روغن روانکاری (11MBV22) از باتری‌خانه 11BUB نیرو می‌گیرد.",
          ),
        sgcAndTrips =
          listOf(
            "حفاظت دیفرانسیل ژنراتور و ترانس (87G / 87T) موجب تریپ کلاس A (قطع همزمان سوخت + تحریک + بریکر).",
            "رله بوخهلتز و فشار ناگهانی روی تانک اصلی GSU با اخطار مرحله اول و تریپ مرحله دوم.",
          ),
        pidNotes = listOf("ترانس اصلی BAT: سیستم خنک‌کاری ONAN/ONAF/OFAF با رله دما، رله بوخهلتز، شیر ضدحریق دلیوج و تانک کنزرواتور."),
        electricalNotes = listOf("ژنراتور 20kV (UBA) -> باس‌داکت ایزوله‌فاز IPB -> بریکر GCB -> ترانس GSU (20/400kV) -> کلیدخانه SF6 -> خطوط ۴۰۰/۲۳۰kV."),
        instrumentationNotes = listOf("رله‌های عددی حفاظتی زیمنس SIPROTEC، آنالایزر آنلاین گاز روغن (DGA)، ترنسمیتر دمای سیم‌پیچ/روغن و سنکروچک."),
        schematicType = SchematicType.SUBSTATION_SWY,
      ),
  )

private fun lubeOilBranchNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP_TRB_LUB",
    codeSegment = "CH-IND-CCPP-TRB-LUB",
    title = "سیستم روغن روانکاری، جکینگ و ترنینگ‌گیر (LUB)",
    subtitle = "تانک ۱۳٬۵۰۰L، پمپ‌های اصلی، پمپ DC اضطراری، جکینگ توربین/ژنراتور و ترنینگ‌گیر",
    summary = "مهم‌ترین سیستم حیاتی توربین (کد چادرملو LUB / کد زیمنس MBV و MKV)؛ بدون سلامت روانکاری هیچ استارتی ممکن نیست.",
    badgeText = "کد LUB / MBV",
    imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
    accentColor = ChadormaluAmber,
    children =
      listOf(
        TrainingTreeNode(
          id = "IND_CCPP_TRB_LUB_PMPDC",
          codeSegment = "CH-IND-CCPP-TRB-LUB-PMPDC",
          title = "پمپ اضطراری DC روغن روانکاری (PMPDC)",
          subtitle = "کد زیمنس: 11MBV22AP001 • تغذیه باتری ۲۲۰V DC برای نجات یاتاقان در بلک‌اوت",
          summary = "نگهداشتن فیلم روغن روی یاتاقان‌های داغ توربین و ژنراتور هنگام قطع کامل برق AC و توقف روتور.",
          badgeText = "11MBV22AP001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = IronTerracotta,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-LUB-PMPDC",
              siemensKksCode = "11MBV22AP001",
              codeBreakdown = "CH(چادرملو) ← IND(صنعت) ← CCPP(سیکل ترکیبی) ← TRB(توربین) ← LUB(لوب‌اویل) ← PMPDC(پمپ DC)",
              kksBreakdown = "11(واحد G11؛ G12=12 و بلوک۲=21/22) ← MBV(سیستم لوب‌اویل توربین) ← 22(مدار پمپاژ اضطراری DC) ← AP001(پمپ شماره ۱)",
              overview = "پمپ اضطراری DC لوب‌اویل یک پمپ سانتریفیوژ مستقیماً متصل به موتور جریان مستقیم ۲۲۰ ولت است که در صورت قطع برق AC، شکست هر دو پمپ اصلی/کمکی AC یا افت فشار کلکتور زیر حد مجاز، بلافاصله وارد مدار می‌شود.",
              roleInSystem = "آخرین خط دفاعی برای نجات یاتاقان‌های ژورنال و تراست توربین V94.2 در شرایط Blackout و دوره Coast-down پس از تریپ.",
              workingPrinciple = "پمپ مکش خود را مستقیماً از تانک ۱۳٬۵۰۰ لیتری می‌گیرد و از طریق شیر یک‌طرفه (NRV) خروجی، روغن را پیش از کولر و فیلتر به کلکتور تغذیه یاتاقان‌ها تزریق می‌کند تا فشار بالای ۱.۵ bar حفظ شود.",
              operationNotes =
                listOf(
                  "حداقل دمای روغن تانک برای استارت ایمن باید بالای ۱۰°C باشد؛ در هوای سرد هیترهای مخزن روغن را گرم نگه می‌دارند.",
                  "در هر استارت واحد (پیش از راه‌اندازی پمپ‌های AC)، سلامت عملکرد اتوماتیک پمپ DC به عنوان Pre-Start Test آزموده می‌شود.",
                  "فشار تحویلی پمپ DC روی کلکتور برای محافظت یاتاقان حدود ۱.۵ bar است؛ پس از تثبیت پمپ AC با فشار بالاتر، NRV مسیر DC بسته می‌ماند.",
                ),
              sgcAndTrips =
                listOf(
                  "فرمان استارت خودکار پمپ DC (Logic Auto-Start): افت فشار کلکتور روغن < ۱.۸ bar، قطع ولتاژ باس ۴۰۰V BME، یا فرمان تریپ توربین بدون پمپ AC.",
                  "اگر در حالت توقف از دور بالا، فشار روغن زیر ۰.۸ bar برود و پمپ DC نتواند جبران کند، هشدار بحرانی آسیب یاتاقان صادر می‌شود.",
                  "کلیه حفاظت‌های سطح تانک (< ۲۹۰mm و > ۵۴۰mm) روی تابلوی حفاظتی پایش می‌شوند.",
                ),
              pidNotes =
                listOf(
                  "مکش: کف تانک ۱۳٬۵۰۰ لیتری (MBV10BB001) با صافی سبدی ورودی و شیر ایزولاسیون قفل‌شده در وضعیت باز (LOTO Open).",
                  "دهش: شیر یک‌طرفه NRV جهت جلوگیری از برگشت روغن از پمپ‌های اصلی AC به سمت پمپ DC هنگام کارکرد عادی.",
                  "مسیر: اتصال به کلکتور اصلی روغن روانکاری پیش از مبدل‌های خنک‌کن (CCW) و فیلتر دوتایی (MBV10AT001).",
                ),
              electricalNotes =
                listOf(
                  "تغذیه مستقیم از باس ۲۲۰ ولت DC باتری‌خانه واحد (کد KKS باس: 11BUB) با استارتر مقاومتی دوپله‌ای DC.",
                  "دارای کلید انتخاب محلی/از دور (Local/Remote) و پایش مداوم قطع فیوز یا عدم آمادگی فیدر DC در اتاق کنترل CCR.",
                  "منبع تغذیه کاملاً مستقل از دیزل‌ژنراتور و ترانس‌های AC برای تضمین کارکرد در خاموشی مطلق (Total Blackout).",
                ),
              instrumentationNotes =
                listOf(
                  "ترنسمیترها و سوئیچ‌های فشار روی کلکتور اصلی (MBV20CP101/102/103 با منطق 2oo3) محرک استارت اضطراری پمپ DC هستند.",
                  "پایش جریان موتور DC و کنتاکت کمکی کنتاکتور برای تایید واقعی گردش پمپ در SGC و DCS.",
                  "دماسنج مخزن و کلکتور و سنسورهای سطح (LT) جهت جلوگیری از کاویتاسیون یا سرریز تانک.",
                ),
              schematicType = SchematicType.LUBE_OIL_PUMP_DC,
            ),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_TRB_LUB_PMPTRB",
          codeSegment = "CH-IND-CCPP-TRB-LUB-PMPTRB",
          title = "پمپ جکینگ اویل توربین (PMPTRB)",
          subtitle = "کد زیمنس: 11MBV31AP001 • فشار ۲۶۰/۱۵۰ بار زیر یاتاقان‌های کمپرسور و توربین",
          summary = "ایجاد بالشتک روغن فشار بسیار بالا زیر شفت سنگین توربین تا در دور صفر و ترنینگ‌گیر اصطکاک خشک رخ ندهد.",
          badgeText = "11MBV31AP001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = IndustrialCyan,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-LUB-PMPTRB",
              siemensKksCode = "11MBV31AP001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← LUB(لوب‌اویل) ← PMPTRB(پمپ جکینگ توربین)",
              kksBreakdown = "11(G11؛ G12=12 و بلوک۲=21/22) ← MBV(روغن توربین) ← 31(سیستم جکینگ فشار بالای توربین) ← AP001(پمپ پیستونی)",
              overview = "وزن روتور یکپارچه کمپرسور و توربین V94.2 ده‌ها تن است و در سرعت‌های پایین فیلم روغن روانکاری عادی (۲ بار) قادر به بلندکردن شفت نیست. پمپ جکینگ توربین روغن را از کلکتور تمیز گرفته و با فشار بسیار بالا مستقیماً به شیارهای کف یاتاقان‌های توربین تزریق می‌کند.",
              roleInSystem = "بلندکردن میکرونی محور توربین از روی بابیت یاتاقان، کاهش گشتاور استارت ترنینگ‌گیر و اجازه چرخش آرام ۲۴ ساعته.",
              workingPrinciple = "پمپ جابه‌جایی مثبت مکش خود را پس از فیلترهای روغن روانکاری (فشار ~۲ bar) دریافت کرده و با فشار ۲۶۰ bar در لحظه بلندکردن اولیه (Breakaway) و ۱۵۰ bar در ادامه دور پایین به جیب‌های تحتانی یاتاقان می‌فرستد.",
              operationNotes =
                listOf(
                  "فشار جکینگ توربین پیش از شروع چرخش باید در بازه ۱۵۰ تا ۲۶۰ bar تایید شود؛ بدون آن ترنینگ‌گیر فرمان نمی‌گیرد.",
                  "در دورهای بالاتر از حدود ۸۰۰ rpm، شفت به طور طبیعی روی گوه روغن هیدرودینامیک شناور می‌شود و پمپ جکینگ از مدار خارج می‌گردد.",
                  "در هنگام خاموش‌شدن واحد، با کاهش دور به زیر ~۸۰۰–۶۰۰ rpm پمپ جکینگ مجدداً به صورت خودکار وارد مدار می‌شود.",
                ),
              sgcAndTrips =
                listOf(
                  "اینترلاک اجباری SGC: قطع یا افت فشار جکینگ در زمان ترنینگ‌گیر باعث توقف چرخش آرام و اعلام آلارم خطای یاتاقان می‌شود.",
                  "تنظیم دقیق شیرهای کنترل فشار (Orifice/Throttle Valve) روی هر یاتاقان برای توزیع متوازن فشار چپ و راست.",
                ),
              pidNotes = listOf("مکش: کلکتور روغن فیلترشده MBV (۲ bar) -> پمپ فشارقوی MBV31AP001 -> شیر اطمینان (PRV) -> مانیفولد توزیع یاتاقان‌های ۱ و ۲ با شیر یک‌طرفه و نازل تنظیم‌دبی."),
              electricalNotes = listOf("موتور سه‌فاز ۴۰۰ ولت AC با تغذیه از باس مصرف داخلی ایمن (BME) که در قطعی شبکه به دیزل‌ژنراتور متصل می‌شود."),
              instrumentationNotes = listOf("گیج‌های فشار بالا (۰–۴۰۰ bar) پای هر یاتاقان، سوئیچ و ترنسمیتر فشار کلکتور جکینگ (MBV31CP101) و نشانگر جریان."),
              schematicType = SchematicType.JACKING_OIL_PUMP,
            ),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_TRB_LUB_PMPGEN",
          codeSegment = "CH-IND-CCPP-TRB-LUB-PMPGEN",
          title = "پمپ جکینگ اویل ژنراتور (PMPGEN)",
          subtitle = "کد زیمنس: 11MKV11AP001 • روانکاری هیدرواستاتیک یاتاقان‌های ژنراتور ۲۰kV",
          summary = "تامین فشار بالای روغن در دو سر یاتاقان روتور ژنراتور جهت محافظت هنگام استارت SFC و توقف در دور پایین.",
          badgeText = "11MKV11AP001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = EmeraldEco,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-LUB-PMPGEN",
              siemensKksCode = "11MKV11AP001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← LUB(لوب‌اویل) ← PMPGEN(پمپ جکینگ ژنراتور)",
              kksBreakdown = "11(G11؛ G12=12 و بلوک۲=21/22) ← MKV(سیستم روغن ژنراتور) ← 11(زیرمدار جکینگ ژنراتور) ← AP001(پمپ جکینگ)",
              overview = "اگرچه توربین و ژنراتور با یک کلکتور مشترک روغن روانکاری می‌شوند، به دلیل فاصله و وزن متمرکز روتور ژنراتور، پمپ جکینگ اختصاصی MKV11 فشار روغن زیر یاتاقان‌های جلو و عقب ژنراتور را تضمین می‌کند.",
              roleInSystem = "کاهش گشتاور استارت مبدل SFC در آغاز چرخش ژنراتور به‌عنوان موتور و محافظت یاتاقان ژنراتور در ترنینگ‌گیر.",
              workingPrinciple = "انشعاب فشار پایین از روغن فیلترشده وارد مکش پمپ پیستونی MKV11 شده و روغن با فشار ۱۶۰ تا ۲۶۰ بار پس از عبور از شیرهای یک‌طرفه و اریفیس‌ها به زیر ژورنال یاتاقان‌های ژنراتور تزریق می‌گردد.",
              operationNotes =
                listOf(
                  "همگام با پمپ جکینگ توربین (MBV31) استارت شده و پس از گذر از دور بحرانی و رسیدن به ~۸۰۰ rpm متوقف می‌شود.",
                  "فشار هر دو یاتاقان سمت توربین و سمت تحریک ژنراتور در راند بازدید اپراتور روی گیج‌های محلی کنترل می‌شود.",
                ),
              sgcAndTrips =
                listOf(
                  "عدم رسیدن فشار کلکتور MKV11 به حد مجاز، شرط آماده‌به‌کاری ترنینگ‌گیر و استارت SFC را مسدود نگه می‌دارد.",
                  "شیر اطمینان برگشتی روی پمپ در برابر بسته‌ماندن تصادفی شیر خروجی از انفجار شلنگ‌های فشار قوی جلوگیری می‌کند.",
                ),
              pidNotes = listOf("انشعاب کلکتور روغن تمیز -> صافی حفاظتی -> پمپ MKV11AP001 -> شیر اطمینان -> خطوط فشارقوی یاتاقان‌های جلو/عقب ژنراتور."),
              electricalNotes = listOf("تغذیه سه‌فاز ۴۰۰V از تابلوی مصرف داخلی اضطراری BME با حفاظت اضافه جریان و پایش استارت خودکار در مد استندبای."),
              instrumentationNotes = listOf("ترنسمیترهای فشار جکینگ MKV11CP101 و سوئیچ‌های دمای فلز یاتاقان‌های ژنراتور (RTD) متصل به سیستم پایش PLC/DCS."),
              schematicType = SchematicType.JACKING_OIL_PUMP,
            ),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_TRB_LUB_PMPMN",
          codeSegment = "CH-IND-CCPP-TRB-LUB-PMPMN",
          title = "تانک ۱۳٬۵۰۰L، پمپ‌های اصلی AC، فیلترها و کولر روغن (PMPMN)",
          subtitle = "کد زیمنس: 11MBV21AP001/002 • 11MBV10BB001 • فن‌های Oil Mist",
          summary = "قلب مدار روانکاری دائمی شامل دو پمپ ۱۰۰٪ AC، فیلترهای دوقلوی تعویض‌پذیر زیر بار، کولر و فن بخارگیر.",
          badgeText = "11MBV21AP001",
          imageRes = R.drawable.img_combined_cycle_plant,
          accentColor = ChadormaluAmber,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-LUB-PMPMN",
              siemensKksCode = "11MBV21AP001 / AP002 / 11MBV10BB001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← LUB(لوب‌اویل) ← PMPMN(پمپ اصلی، مخزن، فیلتر و کولر)",
              kksBreakdown = "11(G11؛ G12=12 و بلوک۲=21/22) ← MBV10BB001(تانک ۱۳٬۵۰۰L) ← MBV21AP001/002(پمپ‌های ۱ و ۲ AC) ← AT001(فیلتر) ← AH001(کولر)",
              overview = "کلکتور روانکاری یاتاقان‌ها و سیستم جکینگ و هیدرولیک همگی توسط تانک اصلی ۱۳٬۵۰۰ لیتری و دو پمپ گریزازمرکز ۱۰۰٪ AC (یکی در حال کار Duty و دیگری آماده به‌کار Standby) تغذیه می‌شوند.",
              roleInSystem = "حفظ مستمر فشار ~۲ bar و دمای بهینه ۴۵–۵۵°C روغن تمیز برای تمام یاتاقان‌های توربین و ژنراتور در شرایط تمام‌بار.",
              workingPrinciple = "روغن پس از خروج از پمپ AC وارد مبدل حرارتی (کولر آب-روغن جریان مخالف CCW با شیر سه‌راهه ترموستاتیک TCV) و سپس وارد فیلتر دوتایی میکرونی شده و به سمت یاتاقان‌ها و برگشت به تانک حرکت می‌کند.",
              operationNotes =
                listOf(
                  "محدوده سطح تانک روغن باید مداوم پایش شود: بالای ۵۴۰mm (تریپ High-High) و پایین ۲۹۰mm (تریپ Low-Low).",
                  "فن‌های بخارگیر (Oil Mist Extractor) با ایجاد خلأ ملایم در فضای بالای تانک، بخار روغن را فیلتر و از نشت از آب‌بندها جلوگیری می‌کنند.",
                  "هنگام بالارفتن ΔP روی فیلتر دوگانه، با پرکردن و هواگیری محفظه رزرو، اهرم تعویض بدون توقف واحد تغییر داده می‌شود.",
                ),
              sgcAndTrips =
                listOf(
                  "در صورت تریپ یا افت فشار پمپ Duty، پمپ رزرو (Standby) زیر ۱ ثانیه وارد مدار می‌شود و در شکست هر دو پمپ، پمپ DC روشن می‌شود.",
                  "دمای بسیار بالای کلکتور روغن (> ۶۵–۷۰°C) پس از هشدار اولیه، تریپ حفاظتی واحد را فعال می‌کند.",
                ),
              pidNotes = listOf("تانک ۱۳٬۵۰۰L (با هیتر و فن Oil Mist) -> ۲ پمپ موازی AC + NRV -> کولرهای دوگانه با شیر سه‌راهه TCV -> فیلتر دوتایی با ولو تعویض -> کلکتور تغذیه یاتاقان‌ها."),
              electricalNotes = listOf("پمپ‌های AP001 و AP002 از دو باس‌بار مجزای ۴۰۰V (یا ۶۹۰V) با تغذیه اضطراری BME تغذیه می‌شوند تا خرابی یک شینه مدار را قطع نکند."),
              instrumentationNotes = listOf("ترنسمیترهای سطح مخزن (LT)، سوئیچ اختلاف فشار فیلتر دوتایی (ΔP)، ترنسمیتر دما قبل/بعد کولر (TT) و سوئیچ‌های فشار کلکتور (2oo3)."),
              schematicType = SchematicType.LUBE_OIL_SYSTEM_MAIN,
            ),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_TRB_LUB_TRNGR",
          codeSegment = "CH-IND-CCPP-TRB-LUB-TRNGR",
          title = "ترنینگ‌گیر هیدرولیکی و مد Interval (TRNGR)",
          subtitle = "کد زیمنس: 11MBV40AA001 • قانون ۲۴h خنک‌کاری و قانون ۱ به ۲ استارت",
          summary = "جلوگیری از قوس‌برداشتن حرارتی شفت سنگین توربین هنگام توقف و آماده‌سازی مکانیکی روتور برای استارت.",
          badgeText = "11MBV40AA001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = IronTerracotta,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-LUB-TRNGR",
              siemensKksCode = "11MBV40AA001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← LUB(لوب‌اویل) ← TRNGR(ترنینگ‌گیر)",
              kksBreakdown = "11(G11؛ G12=12 و بلوک۲=21/22) ← MBV40(واحد چرخش آرام هیدرولیک) ← AA001(شیر تغذیه چرخ توربین ترنینگ)",
              overview = "پس از توقف توربین گاز به دلیل اختلاف دمای شدید بین نیمه بالایی داغ و نیمه پایینی خنک‌تر پوسته، اگر روتور ساکن بماند دچار خمش حرارتی (Thermal Bowing) شده و در استارت بعدی لرزش شدید و سایش پره رخ می‌دهد.",
              roleInSystem = "چرخش مداوم و آرام روتور در حدود ۱۲۰ دور در دقیقه در دوره خنک‌شدن یا پیش از راه‌اندازی توربین.",
              workingPrinciple = "هنگامی که فشار پمپ‌های جکینگ تایید شد، شیر برقی-هیدرولیکی MBV40AA001 باز شده و جت روغن پرفشار پره‌های چرخ توربین هیدرولیکی (Pelton/Impulse) سوار بر کوپلینگ را به حرکت درمی‌آورد.",
              operationNotes =
                listOf(
                  "پس از هر شات‌دان از حالت گرم، توربین باید حداقل ۲۴ ساعت پیوسته در وضعیت ترنینگ‌گیر بچرخد.",
                  "قانون طلایی ۱ به ۲: اگر روتور در دوره توقف برای مدتی ساکن (Standstill) ماند، پیش از استارت مجدد باید به ازای هر ۲ ساعت توقف، ۱ ساعت روی ترنینگ‌گیر باشد تا شفت صاف شود.",
                  "در توقف‌های طولانی، می‌توان از مد چرخش مقطعی (Interval Turning) با مصرف کمتر روغن و برق استفاده کرد.",
                ),
              sgcAndTrips =
                listOf(
                  "پایش مستمر سرعت توسط پراب‌های سرعت در دوران ترنینگ‌گیر؛ توقف ناگهانی شفت در حین دمای بالا آلارم فوری روتور لاک می‌دهد.",
                  "در قطع برق سراسری و در دسترس نبودن جکینگ AC، تنها تا ایمن‌شدن دما باید از باتری و باس اضطراری صیانت کرد.",
                ),
              pidNotes = listOf("انشعاب روغن کلکتور / پمپ -> شیر کنترلی MBV40AA001 -> نازل‌های پاشش روی چرخ ترنینگ‌گیر روی کوپلینگ -> تخلیه آزاد به تانک."),
              electricalNotes = listOf("تغذیه بوبین‌های فرمان سلنوئید و کنترلر ۲۴V DC از سیستم فرمان SGC."),
              instrumentationNotes = listOf("پراب‌های سرعت پایین (Zero Speed / Turning Speed Detection) و سنسورهای فشار جکینگ به‌عنوان پیش‌نیاز درگیری."),
              schematicType = SchematicType.TURNING_GEAR_HYD,
            ),
        ),
      ),
  )

private fun hydraulicBranchNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP_TRB_HYD",
    codeSegment = "CH-IND-CCPP-TRB-HYD",
    title = "سیستم روغن هیدرولیک ۱۶۰ bar (HYD / MBX)",
    subtitle = "اسکید هیدرولیک، آکومولاتورها، Trip Oil شیرهای ESV و پره‌های IGV",
    summary = "مدار قدرت هیدرولیک برای حفاظت سریع قطع سوخت زیر ۳۰۰ میلی‌ثانیه و تنظیم زاویه IGV.",
    badgeText = "کد HYD / MBX",
    imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
    accentColor = IronTerracotta,
    children =
      listOf(
        TrainingTreeNode(
          id = "IND_CCPP_TRB_HYD_SKD",
          codeSegment = "CH-IND-CCPP-TRB-HYD-SKD",
          title = "اسکید هیدرولیک ۱۶۰ bar و مدار Trip Oil (11MBX)",
          subtitle = "کد زیمنس: 11MBX10AP001 / BB001 • روغن HLP32",
          summary = "تامین فشار ۱۶۰ بار برای بازنگه‌داشتن ESV سوخت و حرکت دقیق جک پره‌های ورودی کمپرسور IGV.",
          badgeText = "11MBX10AP001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = IronTerracotta,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-HYD-SKD",
              siemensKksCode = "11MBX10AP001 / BB001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← HYD(هیدرولیک) ← SKD(اسکید ۱۶۰ بار)",
              kksBreakdown = "11(G11؛ G12=12 و بلوک۲=21/22) ← MBX10(روغن کنترل هیدرولیک) ← AP001(پمپ ۱۶۰ بار) ← BB001(آکومولاتور نیتروژن)",
              overview = "مدار کنترل هیدرولیک توربین گاز V94.2 در فشار ۱۶۰ bar و با روغن مقاوم HLP 32 کار می‌کند و دو وظیفه حیاتی دارد: تامین فشار ایمنی Trip Oil و تامین نیروی اکچویتورهای پره IGV و کنترل‌ولوهای سوخت.",
              roleInSystem = "ایمن‌سازی فوری قطع سوخت در حوادث (Fail-Safe) و کنترل دقیق موقعیت پره‌های ورودی هوا.",
              workingPrinciple = "دو پمپ پیستونی ۱۰۰٪ (اصلی و رزرو) فشار ۱۶۰ bar را ساخته و با کمک آکومولاتورهای شارژشده از نیتروژن، افت لحظه‌ای فشار هنگام بازشدن سریع شیرها را جبران می‌کنند.",
              operationNotes =
                listOf(
                  "شارژ نیتروژن آکومولاتورها در بازدیدهای دوره‌ای چک می‌شود تا نوسان فشار در کلکتور هیدرولیک رخ ندهد.",
                  "فیلترهای خروجی پمپ با دقت بالا ذرات میکرونی را می‌گیرند تا سرووولوهای ظریف IGV و شیرهای سوخت گیر نکنند.",
                ),
              sgcAndTrips =
                listOf(
                  "در زمان بروز Trip، شیرهای سلنوئید خط Trip Oil بی‌برق شده و فشار ۱۶۰ bar به سرعت تخلیه می‌شود تا فنر قدرتمند شیرهای ESV در <۰.۳ ثانیه مسیر سوخت را ببندد.",
                  "افت فشار هیدرولیک زیر آستانه بحرانی خود مستقیماً موجب تریپ ایمن واحد می‌شود.",
                ),
              pidNotes = listOf("مخزن هیدرولیک -> ۲ پمپ پیستونی ۱۶۰ bar -> فیلتر فشارقوی دوگانه -> کلکتور آکومولاتور BB001 -> خط Trip Oil به ESV و Servo Valveهای IGV."),
              electricalNotes = listOf("تغذیه پمپ‌های ۴۰۰V به همراه دو شیر برقی افزونه (Redundant) روی بلوک حفاظت Trip Oil."),
              instrumentationNotes = listOf("ترنسمیتر فشار ۱۶۰ bar با منطق 2oo3، سوئیچ‌های ΔP فیلترها و سنسورهای بازخورد موقعیت LVDT روی جک IGV."),
              schematicType = SchematicType.HYDRAULIC_160_BAR,
            ),
        ),
      ),
  )
