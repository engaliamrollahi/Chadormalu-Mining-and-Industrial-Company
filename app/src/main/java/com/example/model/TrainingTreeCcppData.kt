package com.example.model

import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan

internal fun ccppTreeNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP",
    codeSegment = "CH-IND-CCPP",
    title = "نیروگاه سیکل ترکیبی سرو (CCPP)",
    subtitle = "توربین گاز V94.2، بویلر HRSG، توربین بخار ACC و پست ۴۰۰kV",
    summary = "بلوک ۴۹۲ مگاواتی سیکل ترکیبی (۲ توربین گاز ۱۶۶ MW + ۲ بویلر بازیاب + ۱ توربین بخار ۱۶۰ MW) منطبق بر دفترچه ۱۷۱ صفحه‌ای V94.2.",
    badgeText = "کد CCPP",
    imageRes = R.drawable.img_combined_cycle_plant,
    accentColor = MapnaCyan,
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
          accentColor = MapnaCyan,
          children =
            listOf(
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
          title = "بویلرهای بازیاب حرارت دوفشاره (BLR / HRSG)",
          subtitle = "اکونومایزر، درام HP/LP، اواپراتور و سوپرهیتر (10HAD)",
          summary = "بازیابی انرژی اگزوز ۵۴۱°C با دبی ۵۲۵ kg/s بدون مصرف سوخت پایه و تغذیه بخار توربین بخار.",
          badgeText = "کد BLR",
          imageRes = R.drawable.img_combined_cycle_plant,
          accentColor = EmeraldEco,
          children =
            listOf(
              TrainingTreeNode(
                id = "IND_CCPP_BLR_HRSG",
                codeSegment = "CH-IND-CCPP-BLR-HRSG-DRM",
                title = "بویلر بازیاب و درام HP/LP (10HAD10BB001)",
                subtitle = "کنترل سه‌عنصری سطح درام، شیرهای اطمینان و Blowdown",
                summary = "مشخصات کامل مبدل‌های حرارتی دوفشاره، مسیر پرج قبل از استارت توربین گاز و حفاظت سطح درام.",
                badgeText = "CH / KKS",
                imageRes = R.drawable.img_combined_cycle_plant,
                accentColor = EmeraldEco,
                detail =
                  TreeEquipmentDetail(
                    chadormaluCode = "CH-IND-CCPP-BLR-HRSG-DRM",
                    siemensKksCode = "10HAD10BB001",
                    codeBreakdown = "CH ← IND ← CCPP ← BLR(بویلر) ← HRSG ← DRM(درام بخار)",
                    kksBreakdown = "10(واحد) • HAD10(مولد بخار بازیاب) • BB001(مخزن/درام فشار بالا)",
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
                    electricalNotes = listOf("تغذیه پمپ‌های تغذیه بویلر BFP از باس ۶.۶kV (10BBA) و موتوروالوهای درام از باس اضطراری ۴۰۰V (BME)."),
                    instrumentationNotes = listOf("۳ ترنسمیتر سطح اختلاف‌فشار درام (2oo3)، ترنسمیتر دبی بخار/آب، ترموکوپل دمای سوپرهیتر و آنالایزر شیمیایی پیوسته."),
                    schematicType = SchematicType.HRSG_BOILER_DRUM,
                  ),
              ),
            ),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_STM",
          codeSegment = "CH-IND-CCPP-STM",
          title = "توربین بخار، کندانسور هوایی ACC و چرخه آب (STM)",
          subtitle = "توربین بخار ۱۶۰ MW، ACC، دی‌ائراتور، CEP، CPP و BFP",
          summary = "کامل‌ترین چیدمان بخش بخار کویری برای حداقل مصرف آب و حداکثر توان در نیروگاه سرو.",
          badgeText = "کد STM",
          imageRes = R.drawable.img_eq_steam_acc_1796577654268,
          accentColor = ChadormaluAmber,
          children =
            listOf(
              TrainingTreeNode(
                id = "IND_CCPP_STM_ACC",
                codeSegment = "CH-IND-CCPP-STM-ACC-CON",
                title = "توربین بخار ۱۶۰ MW و کندانسور هوایی ACC",
                subtitle = "ساختار A-Frame، اجکتور خلأ، پمپ CEP و مصرف آب < ۵٪ برج تر",
                summary = "بررسی کارکرد کندانسور هواخنک کویری، کنترل خلأ توسط فن‌ها و بازگردانی کندانس به بویلر.",
                badgeText = "CH / KKS",
                imageRes = R.drawable.img_eq_steam_acc_1796577654268,
                accentColor = ChadormaluAmber,
                detail =
                  TreeEquipmentDetail(
                    chadormaluCode = "CH-IND-CCPP-STM-ACC-CON",
                    siemensKksCode = "10MAC10AM001 / MAG / LCB",
                    codeBreakdown = "CH ← IND ← CCPP ← STM(بخار) ← ACC(کندانسور هوایی) ← CON(تقطیر)",
                    kksBreakdown = "MAC(توربین بخار) • MAG(کندانسور ACC) • LCB(پمپ کندانس) • LAA(دی‌ائراتور)",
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
              ),
            ),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_ELC",
          codeSegment = "CH-IND-CCPP-ELC",
          title = "سیستم برق، ترانس GSU و پست ۴۰۰/۲۳۰ کیلوولت (ELC)",
          subtitle = "باس ۲۰kV، ۶.۶kV، ۴۰۰V اضطراری، باتری‌خانه BUB و کلیدخانه",
          summary = "ساختار تغذیه داخلی نیروگاه، سنکرون ژنراتور با شبکه و انتقال توان ۴۹۲ مگاوات.",
          badgeText = "کد ELC",
          imageRes = R.drawable.img_eq_substation_tx_1796577611826,
          accentColor = IronTerracotta,
          children =
            listOf(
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
                    siemensKksCode = "10BAT10GT001 / BBA / BKA / BUB",
                    codeBreakdown = "CH ← IND ← CCPP ← ELC(برق) ← GSU(ترانس اصلی) ← SWY(پست فشار قوی)",
                    kksBreakdown = "BAT(ترانس اصلی GSU) • BKA(یونیت ترانس) • BBA(باس ۶.۶kV) • BBF/BME(اضطراری) • BUB(باتری DC)",
                    overview = "برق تولیدی ژنراتور با ولتاژ ۲۰kV به دو شاخه می‌رود: مسیر اصلی از طریق بریکر ژنراتور (GCB) و ترانس افزاینده GSU به پست ۴۰۰/۲۳۰kV و مسیر فرعی به ترانس مصرف داخلی (Unit Transformer).",
                    roleInSystem = "تحویل پایدار ۴۹۲ MW به شبکه سراسری و تضمین برق اضطراری پمپ‌ها در بلک‌اوت.",
                    workingPrinciple = "هنگام استارت واحد و پیش از بسته شدن بریکر ژنراتور، برق مصرف داخلی از شبکه و باس Start-up گرفته شده و پس از سنکرون روی ترانس یونیت BKA منتقل می‌شود.",
                    operationNotes =
                      listOf(
                        "شرایط ۵ گانه سنکرون: برابری ولتاژ، برابری فرکانس (۵۰Hz)، توالی فاز صحیح و اختلاف زاویه نزدیک به صفر.",
                        "در قطعی شبکه (Blackout)، دیزل‌ژنراتور بلافاصله استارت شده و باس اضطراری BME (شامل پمپ لوب‌اویل AC و شارژرهای BUB) را تغذیه می‌کند.",
                        "تا لحظه روشن‌شدن دیزل، پمپ DC روغن روانکاری (MBV22) از باتری‌خانه BUB نیرو می‌گیرد.",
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
              ),
            ),
        ),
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
          subtitle = "کد زیمنس: 10MBV22AP001 • تغذیه باتری ۲۲۰V DC برای نجات یاتاقان در بلک‌اوت",
          summary = "نگهداشتن فیلم روغن روی یاتاقان‌های داغ توربین و ژنراتور هنگام قطع کامل برق AC و توقف روتور.",
          badgeText = "MBV22AP001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = IronTerracotta,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-LUB-PMPDC",
              siemensKksCode = "10MBV22AP001",
              codeBreakdown = "CH(چادرملو) ← IND(صنعت) ← CCPP(سیکل ترکیبی) ← TRB(توربین) ← LUB(لوب‌اویل) ← PMPDC(پمپ DC)",
              kksBreakdown = "10(واحد) ← MBV(سیستم لوب‌اویل توربین) ← 22(مدار پمپاژ اضطراری DC) ← AP001(پمپ شماره ۱)",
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
                  "تغذیه مستقیم از باس ۲۲۰ ولت DC باتری‌خانه نیروگاه (کد KKS باس: 10BUB) با استارتر مقاومتی دوپله‌ای DC.",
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
          subtitle = "کد زیمنس: 10MBV31AP001 • فشار ۲۶۰/۱۵۰ بار زیر یاتاقان‌های کمپرسور و توربین",
          summary = "ایجاد بالشتک روغن فشار بسیار بالا زیر شفت سنگین توربین تا در دور صفر و ترنینگ‌گیر اصطکاک خشک رخ ندهد.",
          badgeText = "MBV31AP001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = MapnaCyan,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-LUB-PMPTRB",
              siemensKksCode = "10MBV31AP001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← LUB(لوب‌اویل) ← PMPTRB(پمپ جکینگ توربین)",
              kksBreakdown = "10 ← MBV(روغن توربین) ← 31(سیستم جکینگ فشار بالای توربین) ← AP001(پمپ پیستونی)",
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
          subtitle = "کد زیمنس: 10MKV11AP001 • روانکاری هیدرواستاتیک یاتاقان‌های ژنراتور ۲۰kV",
          summary = "تامین فشار بالای روغن در دو سر یاتاقان روتور ژنراتور جهت محافظت هنگام استارت SFC و توقف در دور پایین.",
          badgeText = "MKV11AP001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = EmeraldEco,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-LUB-PMPGEN",
              siemensKksCode = "10MKV11AP001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← LUB(لوب‌اویل) ← PMPGEN(پمپ جکینگ ژنراتور)",
              kksBreakdown = "10 ← MKV(سیستم روغن ژنراتور) ← 11(زیرمدار جکینگ ژنراتور) ← AP001(پمپ جکینگ)",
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
          subtitle = "کد زیمنس: 10MBV21AP001/002 • MBV10BB001 • فن‌های Oil Mist",
          summary = "قلب مدار روانکاری دائمی شامل دو پمپ ۱۰۰٪ AC، فیلترهای دوقلوی تعویض‌پذیر زیر بار، کولر و فن بخارگیر.",
          badgeText = "MBV21AP001",
          imageRes = R.drawable.img_combined_cycle_plant,
          accentColor = ChadormaluAmber,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-LUB-PMPMN",
              siemensKksCode = "10MBV21AP001 / AP002 / MBV10BB001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← LUB(لوب‌اویل) ← PMPMN(پمپ اصلی، مخزن، فیلتر و کولر)",
              kksBreakdown = "10 ← MBV10BB001(تانک ۱۳٬۵۰۰L) ← MBV21AP001/002(پمپ‌های ۱ و ۲ AC) ← AT001(فیلتر دوتایی) ← AH001(کولر)",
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
          subtitle = "کد زیمنس: 10MBV40AA001 • قانون ۲۴h خنک‌کاری و قانون ۱ به ۲ استارت",
          summary = "جلوگیری از قوس‌برداشتن حرارتی شفت سنگین توربین هنگام توقف و آماده‌سازی مکانیکی روتور برای استارت.",
          badgeText = "MBV40AA001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = IronTerracotta,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-LUB-TRNGR",
              siemensKksCode = "10MBV40AA001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← LUB(لوب‌اویل) ← TRNGR(ترنینگ‌گیر)",
              kksBreakdown = "10 ← MBV40(واحد چرخش آرام هیدرولیک) ← AA001(شیر تغذیه چرخ توربین ترنینگ)",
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
          title = "اسکید هیدرولیک ۱۶۰ bar و مدار Trip Oil (10MBX)",
          subtitle = "کد زیمنس: 10MBX10AP001 / BB001 • روغن HLP32",
          summary = "تامین فشار ۱۶۰ بار برای بازنگه‌داشتن ESV سوخت و حرکت دقیق جک پره‌های ورودی کمپرسور IGV.",
          badgeText = "10MBX10AP001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = IronTerracotta,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-HYD-SKD",
              siemensKksCode = "10MBX10AP001 / BB001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← HYD(هیدرولیک) ← SKD(اسکید ۱۶۰ بار)",
              kksBreakdown = "10 ← MBX10(روغن کنترل هیدرولیک) ← AP001(پمپ ۱۶۰ بار) ← BB001(آکومولاتور نیتروژن)",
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

private fun fuelBranchNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP_TRB_FUEL",
    codeSegment = "CH-IND-CCPP-TRB-GAS / FO",
    title = "سیستم سوخت گاز طبیعی و گازوئیل (GAS / FO)",
    subtitle = "اسکید گاز ۱۴–۲۵ bar (MBP) • پمپ ۲۰۰kW گازوئیل (MBN)",
    summary = "تامین دوگانه‌سوز توربین با قابلیت تغییر سوخت آنلاین و انتقال خودکار Diffusion/Premix.",
    badgeText = "MBP / MBN",
    imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
    accentColor = ChadormaluAmber,
    children =
      listOf(
        TrainingTreeNode(
          id = "IND_CCPP_TRB_GAS",
          codeSegment = "CH-IND-CCPP-TRB-GAS-SKD",
          title = "اسکید سوخت گاز طبیعی، ESV و شیرهای Diffusion/Premix",
          subtitle = "کد زیمنس: 10MBP11AA001 / EKE11 • Run Back <۱۶.۵ bar",
          summary = "تصفیه، گرمایش، تست نشتی و کنترل دو مسیره گاز به رینگ‌های برنر محفظه احتراق.",
          badgeText = "10MBP11AA001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = ChadormaluAmber,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-GAS-SKD",
              siemensKksCode = "10MBP11AA001 / EKE11",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← GAS(سوخت گاز) ← SKD(اسکید MBP)",
              kksBreakdown = "10 ← MBP(مدار سوخت گاز توربین) ← EKE11(اسکرابر/هیتر) ← AA001(شیر ESV)",
              overview = "گاز طبیعی ایستگاه CGS پس از عبور از اسکرابر رطوبت‌گیر و فیلتر کارتریجی در فشار ۱۴ تا ۲۵ بار وارد اسکید MBP می‌شود.",
              roleInSystem = "کنترل دقیق دبی سوخت برای تنظیم دور (۳۰۰۰ rpm)، بار فعال (MW) و کنترل دمای احتراق و آلایندگی NOx.",
              workingPrinciple = "ابتدا در استارت و تا بار ~۲۰ MW گاز از مسیر Diffusion و پایلوت تزریق می‌شود، سپس نرم‌افزار کنترلی به آرامی شیر Premix را باز کرده و Diffusion را کاهش می‌دهد تا شعله پیش‌آمیخته کم‌NOx شکل بگیرد.",
              operationNotes =
                listOf(
                  "اگر فشار گاز ورودی به زیر ۱۶.۵ bar افت کند، توربین بدون تریپ بلافاصله فرمان Run Back خودکار صادر کرده و بار را کاهش می‌دهد.",
                  "در هر فرمان استارت، آزمون خودکار نشتی بین شیرهای قطع اضطراری ESV و Vent انجام می‌شود.",
                ),
              sgcAndTrips =
                listOf(
                  "افت فشار بسیار پایین خط گاز یا دمای خارج از محدوده پس از آبگیری اسکرابر موجب تریپ یا تغییر سوخت به گازوئیل (FCO) می‌شود.",
                  "بسته‌شدن دوگانه شیرهای قطع سریع در کمتر از ۳۰۰ میلی‌ثانیه به محض تخلیه Trip Oil.",
                ),
              pidNotes = listOf("ورودی ۱۶–۲۵ bar -> اسکرابر و فیلتر دوگانه -> گرم‌کن گازی/آبی -> دو شیر متوالی ESV + Vent Valve -> انشعاب شیرهای Diffusion، Premix و Pilot."),
              electricalNotes = listOf("مدارات ضدجرقه منطقه‌بندی‌شده (Ex-proof Zone 1/2)، بوبین‌های ۲۴V DC تریپ ESV و موتورگرم‌کن برقی در استارت سرد."),
              instrumentationNotes = listOf("ترنسمیتر فشار ورودی و پس از کنترل‌ولو، فلومتر دبی گاز، ترنسمیتر ΔP اسکرابر و سنسورهای گازمتر نشتی LEL درون انکلوژر."),
              schematicType = SchematicType.FUEL_GAS_SKID,
            ),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_TRB_FO",
          codeSegment = "CH-IND-CCPP-TRB-FO-PMP",
          title = "پمپ فشار قوی ۲۰۰ کیلوواتی سوخت گازوئیل (FO / MBN)",
          subtitle = "کد زیمنس: 10MBN12AP001 / AA032 • مدار برگشت و FCO",
          summary = "سوخت پشتیبان مایع برای استمرار تولید مجتمع فولاد و گندله در روزهای محدودیت گاز زمستانی.",
          badgeText = "10MBN12AP001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = IronTerracotta,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-FO-PMP",
              siemensKksCode = "10MBN12AP001 / AA032",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← FO(سوخت مایع) ← PMP(پمپ اسکرو ۲۰۰ kW)",
              kksBreakdown = "10 ← MBN12(مدار پمپاژ گازوئیل) ← AP001(پمپ اسکرو ۲۰۰ کیلووات) ← AA032(شیر کنترل برگشت)",
              overview = "پمپ اسکرو فشارقوی ۲۰۰ کیلوواتی سیستم MBN سوخت گازوئیل تصفیه‌شده از واحد Forwarding را تا فشار بالای تزریق رینگ برنرها بالا می‌برد.",
              roleInSystem = "تضمین تامین سوخت جایگزین بدون خاموشی واحد از طریق انتقال آنلاین سوخت (Fast Change-Over).",
              workingPrinciple = "پمپ دبی ثابتی را با فشار بالا به رینگ نازل‌های چرخشی (Swirl Nozzles) ۸ برنر می‌فرستد و کنترل دبی تزریق‌شده به داخل محفظه با باز و بسته‌کردن شیر کنترل برگشت (Return Control Valve AA032) تنظیم می‌گردد.",
              operationNotes =
                listOf(
                  "مدار پیش‌گرم‌کن و چرخش دائمی آماده به‌کار پیش از FCO باید هواگیری و از نظر فشار و دما آماده باشد.",
                  "پس از اتمام کار با گازوئیل و بازگشت به گاز، آب‌پاشی/پرج خطوط سوخت مایع برای جلوگیری از کک‌شدن در نازل‌ها انجام می‌شود.",
                ),
              sgcAndTrips =
                listOf(
                  "دمای بالای سوخت گازوئیل (> ۵۵°C) باعث کاهش ویسکوزیته و احتمال گیرپاج پمپ اسکرو و تریپ خط سوخت مایع می‌شود.",
                  "افت فشار خط رفت زیر ۱.۵ bar بلافاصله حفاظت سوخت مایع را تحریک می‌کند.",
                ),
              pidNotes = listOf("ایستگاه Forwarding -> فیلتر دوگانه MBN -> پمپ اسکرو ۲۰۰kW (AP001) + شیر اطمینان -> ESV گازوئیل -> تقسیم‌کننده جریان به ۸ برنر + خط برگشت کنترل‌شده توسط AA032."),
              electricalNotes = listOf("موتور ۲۰۰ کیلووات با درایو/کنتاکتور فشارقوی و اینترلاک شیرهای برقی ESV."),
              instrumentationNotes = listOf("سنسورهای دما (>۵۵°C)، ترنسمیتر فشار رفت و برگشت، فلومتر توزیع یکنواخت شاخه‌های ۸ برنر."),
              schematicType = SchematicType.FUEL_OIL_200KW,
            ),
        ),
      ),
  )

private fun airIntakeAndSurgeBranchNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP_TRB_AIR",
    codeSegment = "CH-IND-CCPP-TRB-AIR",
    title = "سیستم هوای ورودی، پالس‌جت و ضدسرج کمپرسور (AIR)",
    subtitle = "۱۲۰۰ فیلتر کارتریجی (MBL) • درب انفجاری ۱۸۰۰Pa • شیرهای Blow-Off طبقات ۵ و ۱۰ و IGV",
    summary = "حفاظت قلب کمپرسور ۱۶ طبقه V94.2 در برابر ریزگرد کویری اردکان، یخ‌زدگی و پدیده مخرب سرج.",
    badgeText = "کد AIR / MBL",
    imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
    accentColor = MapnaCyan,
    children =
      listOf(
        TrainingTreeNode(
          id = "IND_CCPP_TRB_AIR_PLS",
          codeSegment = "CH-IND-CCPP-TRB-AIR-PLS",
          title = "خانه فیلتر ۱۲۰۰ کارتریجی، پالس‌جت و Anti-Icing (MBL)",
          subtitle = "کد زیمنس: 10MBL10AT001 / CT002 • ضربه ۰.۰۲s در ΔP=80 mmH₂O",
          summary = "فیلتراسیون هوای ورودی، مکانیزم تمیزکاری بادی خودکار و دریچه انفجاری ۱۸۰۰ پاسکال.",
          badgeText = "10MBL10AT001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = MapnaCyan,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-AIR-PLS",
              siemensKksCode = "10MBL10AT001 / CT002",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← AIR(هوای ورودی) ← PLS(فیلتر پالس‌جت)",
              kksBreakdown = "10 ← MBL10(سیستم هوای ورودی) ← AT001(خانه فیلتر ۱۲۰۰ عددی) ← CT002(اختلاف فشار)",
              overview = "توربین V94.2 در هر ثانیه بیش از ۵۱۰ کیلوگرم هوا می‌مکد. خانه فیلتر با ۱۲۰۰ کارتریج و ۳۲ سایلنسر کاهش نویز، ذرات کویری اردکان را پیش از رسیدن به پره‌های کمپرسور تصفیه می‌کند.",
              roleInSystem = "حفظ راندمان آیرودینامیکی کمپرسور، جلوگیری از فرسایش پره‌ها و پیشگیری از تشکیل یخ روی دهانه ورودی در زمستان.",
              workingPrinciple = "هنگام تجمع گردوغبار و رسیدن اختلاف فشار (ΔP) روی کارتریج‌ها به ۸۰ میلی‌متر ستون آب (80 mmH2O)، سیستم پالس‌جت هر ۳۵ ثانیه پالس هوای فشرده ۰.۰۲ ثانیه‌ای را برعکس جریان به ردیف‌های فیلتر شلیک می‌کند.",
              operationNotes =
                listOf(
                  "سیستم Anti-Icing در دمای پایین و رطوبت بالا، بخشی از هوای گرم خروجی کمپرسور را برای جلوگیری از تشکیل یخ و کنده شدن تکه یخ به دهانه ورودی تزریق می‌کند.",
                  "نگهداشتن فشار هوای ابزاردقیق خشک و بدون روغن برای عملکرد صحیح نازل‌های پالس‌جت ضروری است.",
                ),
              sgcAndTrips =
                listOf(
                  "در صورت گرفتگی شدید فیلترها و افت خلأ داخل داکت مکش به حدود ۱۸۰۰ پاسکال، درب‌های انفجاری (Implosion Doors) به صورت مکانیکی باز شده تا هوا مستقیماً وارد و پوسته کمپرسور خرد نشود.",
                  "آلارم ΔP اول و تریپ ΔP بحرانی روی ترنسمیترهای ۲ از ۳ خانه فیلتر.",
                ),
              pidNotes = listOf("توری پیش‌تصفیه و باران‌گیر -> ۱۲۰۰ فیلتر کارتریجی (AT001) + منیفولد هوای پالس‌جت -> ۳۲ سایلنسر -> لوله گرم Anti-Icing -> درب اطمینان ۱۸۰۰Pa -> مکش کمپرسور."),
              electricalNotes = listOf("تابلوی PLC ترتیب‌دهنده شوتینگ سلنوئیدهای پالس‌جت (۲۴V DC) در محوطه خانه فیلتر."),
              instrumentationNotes = listOf("ترنسمیتر اختلاف فشار (ΔP mmH2O)، ترموکوپل و رطوبت‌سنج هوای محیط ورودی و لیمیت‌سوئیچ بازشدن درب‌های انفجاری."),
              schematicType = SchematicType.AIR_INTAKE_BLOWOFF,
            ),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_TRB_AIR_BLW",
          codeSegment = "CH-IND-CCPP-TRB-AIR-BLW",
          title = "شیرهای Blow-Off طبقات ۵ و ۱۰ و پره‌های IGV (MBA11)",
          subtitle = "کد زیمنس: 10MBA11AA001..004 • بسته‌شدن در ۲۲۸۰ و ۲۹۴۰ rpm",
          summary = "مقابله با سرج و استال کمپرسور ۱۶ طبقه در سرعت‌های میانی و بهینه‌سازی توان سیکل ترکیبی با IGV.",
          badgeText = "10MBA11AA001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = EmeraldEco,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-AIR-BLW",
              siemensKksCode = "10MBA11AA001..004",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← AIR ← BLW(ضدسرج Blow-Off و IGV)",
              kksBreakdown = "10 ← MBA11(پوسته و طبقات کمپرسور) ← AA001..004(شیرهای بلیـد/بلوآف طبقات ۵ و ۱۰)",
              overview = "هنگام استارت و افزایش دور کمپرسور ۱۶ طبقه، پره‌های ردیف‌های اول هوای زیادی می‌کشند در حالی که ردیف‌های عقبی هنوز ظرفیت عبور کل آن را ندارند؛ این عدم تعادل منجر به سرج (برگشت شدید جریان هوا) می‌شود.",
              roleInSystem = "تخلیه حساب‌شده هوا از طبقات میانی ۵ و ۱۰ جهت عبور ایمن از ناحیه سرج و تنظیم دبی کل هوا توسط IGV.",
              workingPrinciple = "دو جفت شیر Blow-Off در زمان استارت باز هستند تا هوا به اگزوز/داکت تخلیه شود؛ با بالارفتن دور، شیرهای طبقه ۱۰ در حدود ۲٬۲۸۰ rpm و شیرهای طبقه ۵ در ۲٬۹۴۰ rpm بسته می‌شوند. پره‌های IGV نیز از ۱۰۲° (حداقل بار/خنک) تا ۱۴۲° (باز کامل) تغییر زاویه می‌دهند (موقعیت استارت ۱۲۸°).",
              operationNotes =
                listOf(
                  "بسته‌ماندن پره IGV در بار جزئی باعث حفظ دمای بالای گاز اگزوز (۵۴۱°C) می‌شود که راندمان بویلر HRSG را بالا نگه می‌دارد.",
                  "در هر فرمان Trip یا افت ناگهانی دور، تمام شیرهای Blow-Off در کسری از ثانیه باز می‌شوند.",
                ),
              sgcAndTrips =
                listOf(
                  "خطای وضعیت (Limit Switch) یا عدم بسته‌شدن متقارن شیرهای Blow-Off طبقات ۵/۱۰ از سنکرون جلوگیری یا واحد را تریپ می‌دهد.",
                  "انحراف زاویه واقعی IGV از ست‌پوینت هیدرولیک > آستانه ایمنی سبب تریپ توربین می‌شود.",
                ),
              pidNotes = listOf("دهانه ورودی پره‌های متغیر IGV -> کمپرسور ۱۶ طبقه (انشعاب طبقه ۵ به AA001/002 و طبقه ۱۰ به AA003/004) -> خط تخلیه سایلنسردار به اگزوز داکت."),
              electricalNotes = listOf("تغذیه سلنوئیدهای پنوماتیک-هیدرولیک کنترل Blow-Off و سرووولوهای ۲۴V جک IGV."),
              instrumentationNotes = listOf("سنسورهای موقعیت باز/بسته شیرهای Blow-Off (2oo3 هر شیر) و ترنسمیتر موقعیت دوگانه (LVDT) رینگ چرخان IGV."),
              schematicType = SchematicType.AIR_INTAKE_BLOWOFF,
            ),
        ),
      ),
  )

private fun ccwAndIgnitionAndTsiBranchNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP_TRB_SUB3",
    codeSegment = "CH-IND-CCPP-TRB-CCW / IGN / TSI",
    title = "مدار CCW (PGC)، گاز جرقه‌زن (MBQ) و حفاظت VM600 (TSI)",
    subtitle = "سرج‌تانک ۳–۴ بار • پروپان ۷۰°C • لرزش ۱۴.۷mm/s / ۹۰µm و Humming",
    summary = "تجهیزات خنک‌کاری بسته بدون برج تر، پایلوت استارت مطمئن و سامانه ابزار دقیق پایش و حفاظت توربین.",
    badgeText = "CCW / IGN / TSI",
    imageRes = R.drawable.img_eq_accb_combiner_1796577654071,
    accentColor = EmeraldEco,
    children =
      listOf(
        TrainingTreeNode(
          id = "IND_CCPP_TRB_CCW",
          codeSegment = "CH-IND-CCPP-TRB-CCW-PMP",
          title = "مدار بسته آب خنک‌کننده CCW و رادیاتور فن‌دار (PGC)",
          subtitle = "کد زیمنس: 10PGC10AP001 / BB001 • فشار ۳–۴ بار با استارت پله‌ای فن",
          summary = "انتقال گرمای روغن روانکاری و ژنراتور به هوا با آب دمین و ضدیخ در محیط خشک کویر.",
          badgeText = "10PGC10AP001",
          imageRes = R.drawable.img_eq_steam_acc_1796577654268,
          accentColor = MapnaCyan,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-CCW-PMP",
              siemensKksCode = "10PGC10AP001 / BB001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← CCW(آب خنک‌کن بسته) ← PMP(پمپ و رادیاتور)",
              kksBreakdown = "10 ← PGC10(سیستم خنک‌کاری بسته توربین/ژنراتور) ← AP001(پمپ سیرکوله) ← BB001(سرج تانک)",
              overview = "مدار بسته CCW (۱۰۰٪ فاقد تبخیر و رسوب) آب دمین مخلوط با ضدیخ و بازدارنده خوردگی را با فشار ۳ تا ۴ بار در مبدل‌های روغن روانکاری و کولرهای هوای ژنراتور به گردش درمی‌آورد.",
              roleInSystem = "کنترل حرارت روغن یاتاقان‌ها و سیم‌پیچ ژنراتور ۲۰kV بدون هدررفت آب صنعتی.",
              workingPrinciple = "دو پمپ سیرکولاسیون آب گرم خروجی از مبدل‌ها را به رادیاتورهای خشک فن‌دار پمپاژ کرده و پس از خنک‌کاری مجدد به کولرها برمی‌گردانند؛ انبساط حجمی آب در سرج تانک بالایی جبران می‌شود.",
              operationNotes =
                listOf(
                  "فن‌های رادیاتور به صورت پله‌ای (Stage-by-Stage) استارت می‌شوند تا از کشیدن جریان هجومی ناگهانی روی باس ۴۰۰V جلوگیری شود.",
                  "شارژ نیتروژن یا بالشتک فشار سرج تانک برای ممانعت از کاویتاسیون در دهش پمپ‌ها مرتباً کنترل می‌شود.",
                ),
              sgcAndTrips =
                listOf(
                  "اگر پمپ اصلی خراب شود پمپ رزرو فوراً وارد می‌شود؛ افت فشار یا سطح بحرانی سرج تانک پس از هشدار به توقف ایمن می‌انجامد.",
                ),
              pidNotes = listOf("سرج تانک جبران‌ساز BB001 -> پمپ‌های PGC10AP001/002 -> هدر سرد به کولر روغن MBV و کولر ژنراتور MKF -> کلکتور گرم -> رادیاتورهای خشک فن‌دار."),
              electricalNotes = listOf("تغذیه پمپ‌ها و بانک فن‌ها از تابلوی مرکز کنترل موتور ۴۰۰V (BFA/BMA) با اینترلاک استارت تاخیری فن‌ها."),
              instrumentationNotes = listOf("سنسور سطح سرج تانک (LT)، ترنسمیتر فشار (۳–۴ bar) و سنسورهای دمای کلکتور سرد جهت کنترل تعداد فن‌های روشن."),
              schematicType = SchematicType.CCW_CLOSED_LOOP,
            ),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_TRB_IGN",
          codeSegment = "CH-IND-CCPP-TRB-IGN-VAP",
          title = "سیستم گاز جرقه‌زن، تبخیرکننده پروپان و شمع جرقه (MBQ)",
          subtitle = "کد زیمنس: 10MBQ10AA091 / AH001 • دمای ۷۰°C و شعله پایلوت",
          summary = "ایجاد شعله اولیه پایدار در هر دو محفظه احتراق سیلویی پس از اتمام عملیات پرج.",
          badgeText = "10MBQ10AA091",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = ChadormaluAmber,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-IGN-VAP",
              siemensKksCode = "10MBQ10AA091 / AH001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← IGN(جرقه/پروپان) ← VAP(تبخیرکننده)",
              kksBreakdown = "10 ← MBQ10(گاز جرقه‌زن استارت) ← AH001(هیتر تبخیر ۷۰°C) ← AA091(شیر برقی قطع)",
              overview = "سیستم MBQ گاز پروپان مایع را در هیتر/تبخیرکننده در دمای ۷۰ درجه سانتی‌گراد به گاز خشک تبدیل کرده و به همراه ترانس‌های جرقه‌زن ولتاژ بالا، شعله اولیه را داخل هر دو محفظه احتراق تشکیل می‌دهد.",
              roleInSystem = "روشن‌کردن ایمن و همزمان هر دو محفظه احتراق در پنجره زمانی مشخص هنگام استارت از دور استارتر SFC.",
              workingPrinciple = "پس از پایان پرج هوا، جرقه‌زن‌ها قوس الکتریکی زده و شیرهای MBQ پروپان باز می‌شوند؛ به محض رویت شعله پایدار توسط سنسورهای UV/IR و تثبیت مشعل اصلی، مسیر پروپان ایزوله و پرج می‌شود.",
              operationNotes =
                listOf(
                  "دمای تبخیرکننده ۷۰°C باید پیش از درخواست استارت به حد نامی رسیده باشد تا مایع پروپان وارد مشعل نشود.",
                ),
              sgcAndTrips =
                listOf(
                  "اگر طی پنجره زمانی ~۱۰–۱۵ ثانیه، هر دو محفظه احتراق رویت شعله (Flame On) را ثبت نکنند، SGC فرمان Fail to Ignite و قطع کل سوخت را صادر می‌کند.",
                ),
              pidNotes = listOf("مخزن پروپان مایع -> تبخیرکننده برقی ۷۰°C (AH001) -> رگولاتور فشار و فیلتر -> دو شیر برقی سری با شیر ونت میانی -> انشعاب چپ و راست محفظه‌های احتراق."),
              electricalNotes = listOf("ترانسفورماتورهای جرقه HV (۵ تا ۱۰ کیلوولت) با کابل نسوز و بوبین‌های ۲۴V DC شیرهای برقی."),
              instrumentationNotes = listOf("حسگرهای دوگانه شعله (UV/IR) دارای شاتر تست خودکار، ترموستات تبخیرکننده و پرشرسوئیچ خط پروپان."),
              schematicType = SchematicType.IGNITION_PROPANE,
            ),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_TRB_TSI",
          codeSegment = "CH-IND-CCPP-TRB-TSI-VM600",
          title = "سامانه پایش و حفاظت توربین (TSI / Meggitt VM600)",
          subtitle = "کد زیمنس: 10MBD11CY101 / CJP03 • ABS ۱۴.۷ mm/s • Rel ۹۰ µm • CP104",
          summary = "پایش برخط ارتعاش، جابجایی محوری، فاز KeyPhasor، نوسان احتراق و منطق ثبت خطای اول (First Trip).",
          badgeText = "VM600 / CJP03",
          imageRes = R.drawable.img_eq_accb_combiner_1796577654071,
          accentColor = IronTerracotta,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-TSI-VM600",
              siemensKksCode = "10MBD11CY101 / CJP03 / CP104",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← TSI(حفاظت و ارتعاش) ← VM600(رک Meggitt)",
              kksBreakdown = "10 ← MBD11(اندازه‌گیری لرزش) ← CY101(پراب گردابی TQ402) ← CJP03(تابلوی حفاظت زیمنس)",
              overview = "رک VM600 مگیت (کارت‌های MPC4 و IOC4) همراه با تابلوهای حفاظتی CJP03/04، نبض مکانیکی و حرارتی توربین گاز V94.2 را در هر میلی‌ثانیه اندازه‌گیری می‌کند.",
              roleInSystem = "جلوگیری از خسارت فاجعه‌بار یاتاقان‌ها، برخورد پره به کیسینگ و ناپایداری احتراق با اجرای حفاظت سخت‌افزاری SIL.",
              workingPrinciple = "سنسورهای پیزوالکتریک CA202 لرزش مطلق بدنه (mm/s)، پراب‌های جریان‌گردابی TQ402 لرزش نسبی شفت (µm/pp) و سنسورهای فشار دینامیکی CP104 هامینگ احتراق را مستقیماً به کارت پردازشگر تحویل می‌دهند.",
              operationNotes =
                listOf(
                  "حداکثر حد ایمن لرزش مطلق بدنه ۱۴.۷ mm/s و لرزش نسبی شفت ۹۰ µm/pp است.",
                  "درصد نوسان احتراق (Humming) روی کارت CP104 در مد Premix باید زیر ۱.۴٪ کنترل شود؛ افزایش آن نشانه بهم‌خوردن نسبت سوخت/هوا یا ضعف برنر است.",
                  "سیستم First-Up عامل واقعی نخستین تریپ را قفل و نمایش می‌دهد تا خطاهای ثانویه ناشی از توقف توربین به اشتباه تشخیص داده نشوند.",
                ),
              sgcAndTrips =
                listOf(
                  "اختلاف دمای بیش از حد بین ۶ ترموکوپل متقاطع اگزوز (OTC / Diff Temp) به سرعت نشانگر خاموشی یک برنر یا آسیب محفظه و موجب تریپ می‌شود.",
                  "بیش‌سرعت مکانیکی و الکترونیکی در ۳٬۲۴۰ rpm (۱۰۸٪ دور نامی) به‌صورت مستقل خط Trip Oil را تخلیه می‌کند.",
                ),
              pidNotes = listOf("نقاط اندازه‌گیری: یاتاقان کمپرسور ۱ و یاتاقان توربین ۲ (X/Y و Axial)، محفظه احتراق چپ و راست (UV/IR و CP104)، چرخ سرعت و رینگ ۶ تایی اگزوز."),
              electricalNotes = listOf("رک 19-inch ABE040 با دو پاورساپلای افزونه RPS6U، رله‌های خشک حفاظت Hardwired به زنجیره تریپ ESV و باس ارتباطی DCS."),
              instrumentationNotes = listOf("پراب‌های CA202 (مطلق)، TQ402 (نسبی و KeyPhasor)، سنسور شعله UV/IR شاتردار، CP104 (پالس احتراق) و ۶ زون ترموکوپل OTC."),
              schematicType = SchematicType.TSI_VM600_PROTECTION,
            ),
        ),
      ),
  )
