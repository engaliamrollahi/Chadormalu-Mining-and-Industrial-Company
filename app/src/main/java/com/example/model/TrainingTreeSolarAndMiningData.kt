package com.example.model

import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

internal fun solarTreeNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_SOLAR",
    codeSegment = "CH-IND-SOLAR",
    title = "نیروگاه‌های خورشیدی چادرملو (SOLAR)",
    subtitle = "۱۰ مگاواتی امید (ترکردار)، پرتو (ثابت)، بهاباد و ۱۰۰MW خضرآباد + سولارواش",
    summary = "تقسیم‌بندی درختی کامل نیروگاه خورشیدی امید بر اساس دفترچه ۴۵ صفحه‌ای O&M و کتابچه ۲۰ صفحه‌ای سولارواش + جزئیات تئوری PV.",
    badgeText = "کد SOLAR",
    imageRes = R.drawable.img_solar_power_plant,
    accentColor = SolarSunGold,
    children =
      listOf(
        TrainingTreeNode(
          id = "IND_SOLAR_PV",
          codeSegment = "CH-IND-SOLAR-PV / INV",
          title = "بخش DC و تبدیل قدرت (پنل Half-Cell و اینورتر KACO)",
          subtitle = "۲۸٬۶۸۴ پنل در ۲۰۲ لاین، ۲۳۴ کیلومتر کابل ۶mm² و ۲۰۲ اینورتر ۶۰kVA",
          summary = "از سلول نیم‌برش Trina/Jention و آرایش کابل‌کشی ۸تایی تا تبدیل ۶۷۰V DC به ۴۰۰V AC توسط KACO.",
          badgeText = "PV / INV",
          imageRes = R.drawable.img_eq_solar_inverter_1796577611695,
          accentColor = SolarSunGold,
          children =
            listOf(
              TrainingTreeNode(
                id = "IND_SOLAR_PV_NODE",
                codeSegment = "CH-IND-SOLAR-PV-MOD-TRN",
                title = "آرایه فتوولتائیک Half-Cell و کابل‌کشی DC",
                subtitle = "کد زیمنس: 50PVS10EA001 • ۲۰۲ لاین دومیزی ۷۲ پنلی در ۵ بلوک",
                summary = "مشخصات سلول تک‌کریستال Half-Cell، دیود بای‌پس، ۴ لقمه نگه‌دارنده، Voc و عیب‌یابی آرک DC و کانکتور MC4.",
                badgeText = "50PVS10EA001",
                imageRes = R.drawable.img_solar_power_plant,
                accentColor = SolarSunGold,
                detail =
                  TreeEquipmentDetail(
                    chadormaluCode = "CH-IND-SOLAR-PV-MOD-TRN",
                    siemensKksCode = "50PVS10EA001",
                    codeBreakdown = "CH ← IND ← SOLAR ← PV(فتوولتائیک) ← MOD(ماژول) ← TRN(Trina/Jention)",
                    kksBreakdown = "50(نیروگاه امید) ← PVS10(بخش تولید فتوولتائیک) ← EA001(استرینگ‌ها و کابل‌های DC)",
                    overview = "نیروگاه ۱۰ مگاواتی امید دارای ۲۸٬۶۸۴ پنل در ۲۰۲ لاین و ۳۰ هکتار مساحت است. هر لاین شامل ۲ میز است که در هر میز ۳۶ پنل (مجموعاً ۷۲ پنل در هر لاین با دو استرینگ ۱۸تایی سری در هر میز و مجموع ۳ ردیف موازی در برخی آرایش‌ها) نصب شده است.",
                    roleInSystem = "جذب تابش مستقیم خورشید و تولید ولتاژ جریان مستقیم حدود ۶۷۰ تا ۱۰۰۰ ولت جهت تغذیه ورودی اینورترهای KACO.",
                    workingPrinciple = "سلول‌های پیوند P-N نیمه‌هادی سیلیکونی با دریافت فوتون (انرژی > باند ممنوعه ~۱.۱ eV) جفت الکترون-حفره آزاد می‌کنند؛ فناوری Half-Cell جریان داخلی را نصف و تلفات مقاومتی (I²R) را یک‌چهارم می‌نماید.",
                    operationNotes =
                      listOf(
                        "مدل‌های پنل موجود: Trina 345W، Trina 505W و Jention 550W با مجموع ۲۳۴٬۰۰۰ متر کابل HIS Solar ۶ میلی‌متر مربع.",
                        "هر پنل با ۴ لقمه آلومینیومی به ریل محکم می‌شود و از دیود بای‌پس داخل جانکشن‌باکس برای جلوگیری از Hot-Spot در سایه بهره می‌برد.",
                        "در لاین‌های پرتردد جاده خاکی و زمان تعویض پنل یا عایق‌کاری MC4، دستکش و تجهیزات عایق ۱۰۰۰V الزامی است.",
                      ),
                    sgcAndTrips =
                      listOf(
                        "در بروز آرک یا اتصالی DC (SOP 5-1-6): ابتدا کلید داخل ACCB قطع، سپس کلید روتاری روی درب اینورتر چرخانده و فیوزهای فشنگی چک می‌شوند.",
                        "نکته بسیار مهم: فیوز فشنگی فقط از کابل قطب مثبت (+) محافظت می‌کند و در اتصالی قطب منفی (-)، اینورتر بدون سوختن فیوز آسیب می‌بیند؛ بنابراین اتصال منفی با ترموویژن و انبرعایق سریعاً عایق‌کاری می‌شود.",
                      ),
                    pidNotes = listOf("چیدمان فیزیکی: ۲۸٬۶۸۴ ماژول -> ۴ استرینگ به ازای هر لاین -> جفت کابل‌های ۸تایی + و - با کانکتور استاندارد MC4 -> باس DC ورودی اینورتر."),
                    electricalNotes = listOf("Voc مدار باز ≈ 37.3–37.9V per panel • حداکثر ولتاژ استرینگ با ضریب سرمای زمستانی زیر ۱۱۰۰V DC ایمن است."),
                    instrumentationNotes = listOf("پایش پیوسته جریان/ولتاژ DC و مقاومت عایقی Riso به زمین داخل مدار ورودی هر اینورتر و دوربین حرارتی (Thermography) دوره‌ای."),
                    schematicType = SchematicType.SOLAR_PV_INVERTER,
                  ),
              ),
              TrainingTreeNode(
                id = "IND_SOLAR_INV_NODE",
                codeSegment = "CH-IND-SOLAR-INV-KAC-60TL",
                title = "اینورتر استرینگ KACO 60.0TL3 (50BRU10GT001)",
                subtitle = "شروع تزریق ۶۷۰V DC • خروجی ۶۰kVA سه‌فاز ۴۰۰V • راندمان ۹۸.۵٪",
                summary = "ساختار داخلی مبدل، قفل‌های T درب، کلید روتاری، فیوز فشنگی قطب مثبت و رفع قطع مانیتورینگ شبکه.",
                badgeText = "50BRU10GT001",
                imageRes = R.drawable.img_eq_solar_inverter_1796577611695,
                accentColor = IndustrialCyan,
                detail =
                  TreeEquipmentDetail(
                    chadormaluCode = "CH-IND-SOLAR-INV-KAC-60TL",
                    siemensKksCode = "50BRU10GT001",
                    codeBreakdown = "CH ← IND ← SOLAR ← INV(اینورتر) ← KAC(KACO) ← 60TL(۶۰ کیلووات)",
                    kksBreakdown = "50 ← BRU10(مبدل استاتیک DC/AC) ← GT001(اینورتر سه‌فاز ۲۰۲ عددی)",
                    overview = "در نیروگاه امید ۲۰۲ دستگاه اینورتر KACO Blueplanet 60.0TL3 زیر میزها یا پای تابلوهای میدان نصب شده است و هر ۴ دستگاه به یک کمباینرباکس ACCB متصل می‌شوند.",
                    roleInSystem = "تبدیل توان متغیر DC پنل‌ها با ردیابی نقطه بیشینه توان (MPPT) به برق سه‌فاز ۴۰۰ ولت سنکرون با شبکه.",
                    workingPrinciple = "هنگامی که طلوع خورشید ولتاژ آرایه را به آستانه استارت ۶۷۰ ولت DC می‌رساند، اینورتر پس از خودآزمایی عایقی و قفل فاز شبکه (۵۰Hz)، کلید داخلی AC را بسته و تزریق توان را آغاز می‌کند.",
                    operationNotes =
                      listOf(
                        "اینورتر هیچ‌گاه نباید با کشیدن فیوز زیر بار بدون قطع کلید ACCB و روتاری باز شود.",
                        "در قطعی مانیتورینگ اینورتر در اتاق فرمان (SOP 5-1-4): بازکردن ۲ قفل T روی درب، چک کردن سوکت شبکه RJ45 پشت درب، چک‌کردن سوییچ فیبر در بخش LV پست کمپکت و بررسی تابلو RTU.",
                      ),
                    sgcAndTrips =
                      listOf(
                        "در خطای ایزولاسیون زمین (Insulation Fault) یا افت ولتاژ/فرکانس خارج از استاندارد شبکه، تزریق بلافاصله قطع می‌شود.",
                        "دوباره متصل‌شدن پس از بازگشت پایداری شبکه به صورت خودکار و با تاخیر ایمنی استاندارد انجام می‌گیرد.",
                      ),
                    pidNotes = listOf("دو دسته ورودی ۸کابلی MC4 (+ و -) -> کلید قطع بار DC روتاری -> فیلتر و فیوزهای فشنگی + -> پل IGBT سه سطحی -> کنتاکتور خروجی AC به سمت ACCB."),
                    electricalNotes = listOf("خروجی ۶۰ kVA در ۴۰۰ ولت AC (۳ فاز + نول + ارت) با حداکثر جریان ۳×۸۶.۷ آمپر و حفاظت SPD موج‌گیر طرف DC و AC."),
                    instrumentationNotes = listOf("مدار MPPT دیجیتال، سنسور دمای هیت‌سینک (کاهش توان در گرمای بالای کویر) و پورت RS485/Ethernet متصل به سوییچ فیبر پست کمپکت."),
                    schematicType = SchematicType.SOLAR_PV_INVERTER,
                  ),
              ),
            ),
        ),
        TrainingTreeNode(
          id = "IND_SOLAR_TRK",
          codeSegment = "CH-IND-SOLAR-TRK",
          title = "سیستم ردیاب خورشیدی تک‌محوره (TRK / DEGER)",
          subtitle = "۴۰۳ موتور و گیربکس EKS1 • ۲۰۴ برد EK-S1 • ۲۰۴ MLD • ۳ سنسور D100",
          summary = "مکانیزم ردیابی نور، زوایای امن ۵۵° باد و ۰° برف، رفع اختلاف زاویه >۲۰° و نحوه ریست برد.",
          badgeText = "DEGER EKS1",
          imageRes = R.drawable.img_eq_solar_tracker_1796577653098,
          accentColor = EmeraldEco,
          children =
            listOf(
              TrainingTreeNode(
                id = "IND_SOLAR_TRK_MTR",
                codeSegment = "CH-IND-SOLAR-TRK-DEG-EKS1",
                title = "موتور، گیربکس EKS1 و کلمپ محور ردیاب",
                subtitle = "مسیر روزانه ۰°–۱۰۵° • حالت امن ۵۵° در باد >۱۲ m/s",
                summary = "کارکرد مکانیکی میزهای دوگانه ترکر، تعادل گرانشی، رفع لغزش کلمپ و حفاظت در برابر برف و طوفان.",
                badgeText = "50PVT10AM001",
                imageRes = R.drawable.img_eq_solar_tracker_1796577653098,
                accentColor = EmeraldEco,
                detail =
                  TreeEquipmentDetail(
                    chadormaluCode = "CH-IND-SOLAR-TRK-DEG-EKS1",
                    siemensKksCode = "50PVT10AM001",
                    codeBreakdown = "CH ← IND ← SOLAR ← TRK(ردیاب) ← DEG(DEGER) ← EKS1(موتور و گیربکس)",
                    kksBreakdown = "50 ← PVT10(مکانیزم محرک ردیاب تک‌محوره) ← AM001(۴۰۳ موتور DC و گیربکس)",
                    overview = "در سایت امید برای حرکت ۲۰۲ لاین (۴۰۴ میز، یک میز معیوب/ثابت با جمع ۴۰۳ فعال)، از ۴۰۳ موتور و گیربکس DEGER EKS1 استفاده شده که حدود ۳۰٪ بازده تولید انرژی را نسبت به سازه ثابت افزایش می‌دهد.",
                    roleInSystem = "تغییر پیوسته زاویه عمود بر تابش خورشید از شرق (۰°) به غرب (۱۰۵°) در تمام طول روز.",
                    workingPrinciple = "موتورهای DC تغذیه‌شده از تابلوی EK-S1 از طریق گیربکس کاهنده میل‌محور دو شاخه را می‌چرخانند؛ ۴ ساعت پس از غروب آفتاب (حدود ۲۱ تا ۲۲ شب)، سیستم خودکار کل سایت را به ۰° برمی‌گرداند.",
                    operationNotes =
                      listOf(
                        "اگر کلمپ محور لغزش داشت (SOP 5-1-9): ترکر را فقط در حالت ۰° یا ۱۰۵° (نقطه ثقل صفر گرانشی) ببرید؛ سپس با تیم ۲–۳ نفره، شل‌کردن ۴ پیچ آلن دو ستون و ضربه آرام چکش پلاستیکی تراز می‌شود.",
                        "در بارش برف (SOP 5-1-8) فرمان ۰° افقی یا حالت پیش‌فرض ایمن داده می‌شود؛ در بارندگی ۶–۱۲ صبح زاویه ۳۰°، ۱۲–۲۱ شب ۹۰° و بالای ۲۱ صفر درجه است تا آسیب هجومی باد به حداقل برسد.",
                      ),
                    sgcAndTrips =
                      listOf(
                        "در سرعت باد بیش از ۱۲ متر بر ثانیه، سنسورهای D100 تمام لاین‌های مسیر را به زاویه ایمن ۵۵ درجه (Safe Position) قفل می‌کنند تا افت پایدار باد به زیر ۸ m/s.",
                        "در رفع عیب خط لاین‌های قفل‌شده روی ۵۵° (SOP 5-1-2)، قطع مینیاتوری خط و ریست رفرنس در لاین سنسور باد (مثلاً BL3-R21 و BL5-R31) انجام می‌شود.",
                      ),
                    pidNotes = listOf("ستون پایه گالوانیزه -> گیربکس حلزونی EKS1 + موتور DC -> کوپلینگ ۴ پیچ آلن به تیوب گشتاور میز ۳۶ پنلی."),
                    electricalNotes = listOf("تغذیه خط ترکر با سیم از فیوز مینیاتوری ۱۰A داخل هر ACCB -> مبدل تغذیه DC داخل کنترلر EK-S1 -> موتور ۲۴V DC."),
                    instrumentationNotes = listOf("۴۰۳ حسگر زاویه‌سنج (Inclination Sensor) نصب‌شده روی لبه سازه، ۲۰۴ سنسور نور MLD و ۳ سنسور جوی D100."),
                    schematicType = SchematicType.SOLAR_TRACKER_EKS1,
                  ),
              ),
              TrainingTreeNode(
                id = "IND_SOLAR_TRK_CTL",
                codeSegment = "CH-IND-SOLAR-TRK-SEN-MLD",
                title = "کنترلر EK-S1 و حسگرهای MLD / D100 / زاویه‌سنج",
                subtitle = "کد زیمنس: 50PVT20CF001 • ریست سخت‌افزاری با پایه ۷ و ۸",
                summary = "منطق عیب‌یابی LED قرمز روی برد، تشخیص خطای ابری ساعت ۱۱–۱۳ و رفع عدم شناخت EKS1.",
                badgeText = "50PVT20CF001",
                imageRes = R.drawable.img_eq_solar_tracker_1796577653098,
                accentColor = SolarSunGold,
                detail =
                  TreeEquipmentDetail(
                    chadormaluCode = "CH-IND-SOLAR-TRK-SEN-MLD",
                    siemensKksCode = "50PVT20CF001",
                    codeBreakdown = "CH ← IND ← SOLAR ← TRK ← SEN(سنسور و برد) ← MLD(کنترل نور/باد)",
                    kksBreakdown = "50 ← PVT20(الکترونیک ردیاب) ← CF001(۲۰۴ تابلوی EK-S1 + حسگرهای MLD و D100)",
                    overview = "هر تابلوی EK-S1 با تکیه بر سنسور ثبت بیشترین تابش (MLD) و حسگرهای زاویه، فرمان چرخش و هم‌گام‌سازی میزها را صادر می‌کند.",
                    roleInSystem = "تصمیم‌گیری محلی زاویه بهینه تابش و اطاعت فوری از فرمان ایمن ۵۵° یا اتاق فرمان IPC.",
                    workingPrinciple = "سنسور MLD دارای سلول‌های نوری در زوایای متقاطع با سایه‌بان است که اختلاف جریان ناشی از تابش مستقیم یا بازتاب ابری را به برد گزارش می‌دهد و موتور را تا تساوی نوری می‌چرخاند.",
                    operationNotes =
                      listOf(
                        "اختلاف زاویه >۲۰° (SOP 5-1-1): در هوای ابری یا ساعت ۱۱:۰۰ تا ۱۳:۰۰ که خورشید عمود است، ممکن است لاین‌ها کمی اختلاف زاویه نشان دهند و نیاز به ریست ندارد.",
                        "در صورت تداوم فالت در آفتاب کامل: مینیاتوری ۱۰A داخل ACCB به مدت ۱ تا ۵ دقیقه قطع و وصل می‌شود؛ اگر چراغ قرمز EK-S1 باقی ماند، پایه‌های ۷ و ۸ سوکت داخل برد موقتاً اتصال کوتاه می‌شود.",
                        "برای جلوگیری از ریست ناخواسته همه لاین‌ها هنگام خاموشی مینیاتوری روت ۲ و ۳، کلید تغذیه پیش از خط اول قفل ۵۵° (یا لاین سنسور باد مرجع) بررسی می‌گردد.",
                      ),
                    sgcAndTrips =
                      listOf(
                        "در صورت خطای عدم شناسایی کنترلر (SOP 5-1-5)، ابتدا برق ورودی و سلامت کابل‌کشی شبکه مودباس تا ACCB و پست بررسی می‌گردد.",
                      ),
                    pidNotes = listOf("جانمایی روی دکل: سنسور MLD بالای میز + باکس EK-S1 پشت ستون + حسگر زاویه متصل به تیوب + ۳ دکل باد D100 در موقعیت‌های استراتژیک."),
                    electricalNotes = listOf("ورودی ۲۳۰V AC از فیوز ۱۰A کمباینر ACCB، برد قدرت رله‌ای راست/چپ موتور و ترمینال سوکت ۸ پین سرویس (پین ۷ و ۸ ریست)."),
                    instrumentationNotes = listOf("چراغ نشانگر سبز (تغذیه برقرار) و قرمز (اخطار/فالت)، باس ارتباطی به اتاق فرمان IPC و پالس زاویه‌سنج."),
                    schematicType = SchematicType.SOLAR_TRACKER_EKS1,
                  ),
              ),
            ),
        ),
        TrainingTreeNode(
          id = "IND_SOLAR_AC_SUB",
          codeSegment = "CH-IND-SOLAR-ACCB / SUB / MET",
          title = "۵۰ باکس ACCB، ۵ پست کمپکت ۲۵۰۰kVA و هواشناسی IPC",
          subtitle = "تفکیک روت ۱، ۲، ۳ • ایزولاسیون دژنکتور/ارت بالا-پایین • Lufft + USB آبی IPC",
          summary = "بخش AC جمع‌آوری نیرو، تبدیل به ۲۰kV و پایش متئوکنترل.",
          badgeText = "ACCB / 2500kVA",
          imageRes = R.drawable.img_eq_substation_tx_1796577611826,
          accentColor = IronTerracotta,
          children =
            listOf(
              TrainingTreeNode(
                id = "IND_SOLAR_ACCB_NODE",
                codeSegment = "CH-IND-SOLAR-ACCB-ZGP-BOX",
                title = "تابلو جمع‌کننده ۵۰ عددی ACCB (بلوک ۱ تا ۵)",
                subtitle = "کد زیمنس: 50BFA10GH001 • ۴ کلید فعال + ۱ Spare + فیوز ۱۰A ترکر",
                summary = "نقشه روت ۱ (۱–۷۶)، روت ۳ (۷۷–۱۳۲) و روت ۲ (۱۳۳–۲۰۲) با استثنای بدون زاپاس باکس ۱۳۷ و ۲۰۲.",
                badgeText = "50BFA10GH001",
                imageRes = R.drawable.img_eq_accb_combiner_1796577654071,
                accentColor = ChadormaluAmber,
                detail =
                  TreeEquipmentDetail(
                    chadormaluCode = "CH-IND-SOLAR-ACCB-ZGP-BOX",
                    siemensKksCode = "50BFA10GH001",
                    codeBreakdown = "CH ← IND ← SOLAR ← ACCB ← ZGP(زنگان‌پارس) ← BOX(۵۰ باکس)",
                    kksBreakdown = "50 ← BFA10(تابلو ۴۰۰V تجمیع) ← GH001(۵۰ دستگاه کمباینرباکس BL1 تا BL5)",
                    overview = "۵۰ عدد ACCB در ۵ بلوک میدانی (هر بلوک ۱۰ کمباینر متصل به یک پست ۲۵۰۰kVA) جریان AC خروجی ۴ اینورتر KACO را تجمیع و از طریق کابل اصلی به پست کمپکت می‌رساند.",
                    roleInSystem = "ایزولاسیون موضعی هر اینورتر یا تغذیه خط ترکرها بدون خاموش‌کردن کل نیروگاه.",
                    workingPrinciple = "داخل هر ACCB پنج کلید MCCB وجود دارد (۴ عدد برای اینورترها و ۱ عدد Spare، به‌جز باکس‌های انتهایی ۱۳۷ و ۲۰۲ که فاقد کلید زاپاس هستند) به‌علاوه یک مینیاتوری ۱۰A برای ترکر.",
                    operationNotes =
                      listOf(
                        "مسیر ۳ روت سایت: روت ۱ شامل لاین‌های ۱ تا ۷۶، روت ۳ شامل ۷۷ تا ۱۳۲ و روت ۲ شامل ۱۳۳ تا ۲۰۲.",
                        "قطع کلید ACCB پیش‌نیاز اجباری بازکردن درب اینورتر و انجام تست آرک DC است.",
                      ),
                    sgcAndTrips = listOf("تریپ حرارتی-مغناطیسی MCCB در اتصال کوتاه کابل AC یا اضافه بار هر شاخه اینورتر."),
                    pidNotes = listOf("۴ کابل ۴۰۰V از ۴ اینورتر KACO + کلید ۱ Spare -> شینه‌بندی مس ACCB + فیوز ۱۰A ترکر -> کابل قدرت فشار ضعیف به بی LV پست کمپکت."),
                    electricalNotes = listOf("سیستم TN-S / TT با کلیدهای اتوماتیک کمپکت MCCB 400V، سرج ارستر کلاس II و باکس IP65 ضدآفتاب."),
                    instrumentationNotes = listOf("سنسور دمای داخل باکس و نشانگر وضعیت قطع/وصل کلیدها جهت نگهداری پیشگیرانه."),
                    schematicType = SchematicType.SUBSTATION_SWY,
                  ),
              ),
              TrainingTreeNode(
                id = "IND_SOLAR_SUB_NODE",
                codeSegment = "CH-IND-SOLAR-SUB-CMP-2500",
                title = "پست کمپکت ۷ سلولی و ترانس ۲۵۰۰kVA (ایران‌ترانسفو)",
                subtitle = "کد زیمنس: 50BAT10GT001 • مانور بی‌ترانس و ارت دوگانه بالا/پایین",
                summary = "روش دقیق ۱۰-مرحله‌ای ایمن ایزوله‌کردن و ارت‌کردن ترانس ۲۵۰۰kVA و برق‌دارکردن مجدد.",
                badgeText = "50BAT10GT001",
                imageRes = R.drawable.img_eq_substation_tx_1796577611826,
                accentColor = IronTerracotta,
                detail =
                  TreeEquipmentDetail(
                    chadormaluCode = "CH-IND-SOLAR-SUB-CMP-2500",
                    siemensKksCode = "50BAT10GT001",
                    codeBreakdown = "CH ← IND ← SOLAR ← SUB(پست) ← CMP(کمپکت ۷ سلولی) ← 2500(۲۵۰۰kVA)",
                    kksBreakdown = "50 ← BAT10(پست‌های کمپکت ۱ تا ۵) ← GT001(ترانس ۴۰۰V/20kV ۲۵۰۰kVA)",
                    overview = "۵ پست کمپکت زنگان‌پارس هرکدام با یک ترانسفورماتور ۲.۵ مگاولت‌آمپر ایران‌ترانسفو، برق ۴۰۰V دریافتی از ۱۰ ACCB را به ۲۰ کیلوولت رینگ خروجی سایت تبدیل می‌کنند.",
                    roleInSystem = "تبدیل ولتاژ، حفاظت شبکه فشار متوسط ۲۰kV و میزبانی تجهیزات RTU، فیبر نوری و ماژول‌های IPC.",
                    workingPrinciple = "سلول‌های ۲۰kV دارای اینترلاک کلید مکانیکی هستند به طوری که کلید آزادشده از دژنکتور بازشده، اجازه بازکردن قفل ارت بالایی و سپس قفل و بستن اهرم ارت پایینی را می‌دهد.",
                    operationNotes =
                      listOf(
                        "بی‌ترانس کردن ایمن (SOP 5-1-10): ۱) قطع دژنکتور ۲۰kV و خروج کلید آن، ۲) بازکردن قفل ارت بالایی، ۳) بازکردن قفل ارت پایینی و بستن ارت با مشاهده چشمی تیغه‌ها.",
                        "در بازگشت به مدار (Reverse): حتماً شارژ فنر کلیدهای MV و LV، وضعیت UPS ۲۲۰V و زدن فرمان Close Command کلید LV چک شود.",
                        "در صورت وقوع خطا، پیش از هرگونه وصل مجدد: بررسی حباب داخل رله بوخهلتز، شیر فشار، دمای روغن و دمای سیم‌پیچ الزامی است.",
                      ),
                    sgcAndTrips = listOf("تریپ فوری رله بوخهلتز، ترمومتر دمای بالای روغن/سیم‌پیچ و رله اضافه جریان/اتصال زمین ۲۰ کیلوولت."),
                    pidNotes = listOf("مخزن روغن ترانس ONAN + کنزرواتور + رله بوخهلتز در لوله رابط + سیلیکاژل تنفسی + نشانگر سطح روغن و دما."),
                    electricalNotes = listOf("تابلو ۱۶ فیدر LV (درب ۴۰۰V) -> ترانس Dyn11 400V/20kV -> سلول‌های ورودی/خروجی و ترانس ۷ سلولی SF6 20kV با اهرم ارت اینترلاک‌دار."),
                    instrumentationNotes = listOf("رله دیجیتال ۲۰kV، کنتاکت بوخهلتز آلارم/تریپ، گیج فشار و دمای دوکنتاکته و سیستم تغذیه UPS ۲۲۰V در کمد LV."),
                    schematicType = SchematicType.SUBSTATION_SWY,
                  ),
              ),
              TrainingTreeNode(
                id = "IND_SOLAR_MET_NODE",
                codeSegment = "CH-IND-SOLAR-MET-LFT-IPC",
                title = "هواشناسی Lufft، دیتالاگر Meteo Control و IPC",
                subtitle = "کد زیمنس: 50CYA10CK001 • کمد LV پست ۴ و ۵ • کابل USB آبی IPC",
                summary = "رفع خطای قطع ارتباط ترکر با اتاق فرمان و پایش ۱۰ دیتالاگر و ایستگاه راداری Lufft.",
                badgeText = "50CYA10CK001",
                imageRes = R.drawable.img_eq_weather_station_1796577653773,
                accentColor = IndustrialCyan,
                detail =
                  TreeEquipmentDetail(
                    chadormaluCode = "CH-IND-SOLAR-MET-LFT-IPC",
                    siemensKksCode = "50CYA10CK001",
                    codeBreakdown = "CH ← IND ← SOLAR ← MET(هواشناسی) ← LFT(Lufft/Meteo) ← IPC(کنترلر اتاق فرمان)",
                    kksBreakdown = "50 ← CYA10(سیستم مانیتورینگ و SCADA سایت) ← CK001(Lufft + ۱۰ دیتالاگر + ۲ IPC)",
                    overview = "۱۰ دیتالاگر Meteo Control داده‌های تمام ۲۸۶۸۴ پنل و ۲۰۲ اینورتر را به همراه اطلاعات ایستگاه هواشناسی اولتراسونیک-راداری Lufft جمع‌آوری و از طریق بستر فیبر نوری به اتاق فرمان ارسال می‌کنند.",
                    roleInSystem = "نظارت برخط بر تولید مگاوات‌ساعتی، تابش (W/m²)، سرعت باد و کنترل مرکزی ردیاب‌ها.",
                    workingPrinciple = "واحدهای کنترل ترکر IPC مستقر در بخش ابزار دقیق کمد LV پست‌های کمپکت ۴ و ۵ دستورهای عمومی باد/برف یا زاویه دستی را از طریق درگاه USB/Modbus به لاین‌ها منتقل می‌کنند.",
                    operationNotes =
                      listOf(
                        "اختلال ترکر در اتاق فرمان (SOP 5-1-3): به کمد LV پست کمپکت ۴ و ۵ مراجعه کرده و پیش از فشردن دکمه ریست سخت‌افزاری IPC، حتماً کابل USB آبی متصل به ماژول را به مدت ۱ تا ۵ دقیقه قطع و مجدداً وصل کنید.",
                        "در اختلال مانیتورینگ، لینک سبز روی سوییچ شبکه و مبدل فیبر نوری در هر پست و تابلو RTU اتاق فرمان کنترل شود.",
                      ),
                    sgcAndTrips = listOf("عدم ارسال دیتا از دیتالاگر به سرور باعث ثبت آفلاین و ارسال گزارش هشدار مانیتورینگ در اسکادا می‌شود."),
                    pidNotes = listOf("دکل هواشناسی Lufft (ارتفاع استاندارد کنار بلوک) -> کابل RS485 شیلددار -> کمد ابزار دقیق LV پست کمپکت."),
                    electricalNotes = listOf("تغذیه ۲۴V DC پایدارشده از UPS موجود در پست کمپکت به همراه محافظ ولتاژ شبکه RS485 و فیبر نوری ایزوله."),
                    instrumentationNotes = listOf("آرایه Lufft WS600 (باد اولتراسونیک، دما، فشار، رطوبت و رادار بارش ۲۴GHz)، پییرانومتر و ۱۰ دیتالاگر blue'Log."),
                    schematicType = SchematicType.METEO_IPC_NETWORK,
                  ),
              ),
            ),
        ),
        TrainingTreeNode(
          id = "IND_SOLAR_OPM",
          codeSegment = "CH-IND-SOLAR-OPM-SW",
          title = "نگهداری، شستشو و ایمنی سولارواش (OPM / SW)",
          subtitle = "ربات ۶ جکه سی‌پی‌جی پارس روی تراکتور تبریز ۴۷۵ + PLC سیماتیک",
          summary = "تمام جزئیات کتابچه ۲۰ صفحه‌ای سولارواش، ۶ جک، ریموت ۹ ردیفه، فصل‌بندی و چک‌لیست PM.",
          badgeText = "Solar Wash 6-Jack",
          imageRes = R.drawable.img_eq_solar_wash_1796577611245,
          accentColor = EmeraldEco,
          children =
            listOf(
              TrainingTreeNode(
                id = "IND_SOLAR_SW_NODE",
                codeSegment = "CH-IND-SOLAR-OPM-SW-WASH",
                title = "دستگاه شستشوی سولارواش و تراکتور ۴۷۵ (50PWS10AM001)",
                subtitle = "۶ جک هیدرولیک • ۱۱ گام استارت/بستن • زاویه ۳۵°/۷۵° و ΔT ≤ ۱۰°C",
                summary = "شرح کامل جک‌های ۱ تا ۶، دکمه‌های ریموت، قوانین آب پرمیت، سرما، جاده خاکی و PM دوره‌ای.",
                badgeText = "50PWS10AM001",
                imageRes = R.drawable.img_eq_solar_wash_1796577611245,
                accentColor = EmeraldEco,
                detail =
                  TreeEquipmentDetail(
                    chadormaluCode = "CH-IND-SOLAR-OPM-SW-WASH",
                    siemensKksCode = "50PWS10AM001",
                    codeBreakdown = "CH ← IND ← SOLAR ← OPM(بهره‌برداری و نگهداری) ← SW(سولارواش) ← WASH(ربات ۶ جکه)",
                    kksBreakdown = "50 ← PWS10(ناوگان شستشو و آب مقطر) ← AM001(ساختار مکانیکی ۶ جک سی‌پی‌جی پارس)",
                    overview = "ربات سولارواش نصب‌شده بر روی تراکتور تبریز ۴۷۵ با کنترل PLC زیمنس SIMATIC، نمایشگر لمسی HMI و ریموت بی‌سیم، شستشوی ۲۸٬۶۸۴ پنل سایت امید را بدون آسیب و در کوتاه‌ترین زمان انجام می‌دهد.",
                    roleInSystem = "پاکسازی گردوغبار کویری اردکان از شیشه پنل‌ها برای جلوگیری از افت ۱۵–۳۰٪ تولید نیروگاه.",
                    workingPrinciple = "پمپ هیدرولیک پشت تراکتور روغن تحت فشار را به شیر ۵ راهه دکل می‌فرستد؛ ۶ جک هیدرولیک (جک ۱ چرخش پایه، ۲ بالا/پایین بوم اصلی، ۳ باز/بسته افقی، ۴ ارتفاع/قفل، ۵ زاویه تیلت ±۶۰°، ۶ کاور برس) برس چرخان را موازی سطح پنل نگه می‌دارند.",
                    operationNotes =
                      listOf(
                        "اختلاف دمای آب تانکر (فقط آب مقطر پرمیت) با دمای شیشه پنل نباید از ۱۰°C بیشتر شود تا شوک حرارتی شیشه را نشکند.",
                        "زاویه شستشو در تابستان: شب هنگام روی ۳۵°؛ در زمستان: صبح ۷۵° و عصر ۳۵° (همیشه پشت به آفتاب برای دید اپراتور).",
                        "در سرمای زمستان برای گرم‌شدن روغن هیدرولیک ۱۵ تا ۳۰ دقیقه حرکت کند سیستم طبیعی است؛ پس از بارندگی روی جاده خاکی تا خشک‌شدن کامل ورود ممنوع است.",
                      ),
                    sgcAndTrips =
                      listOf(
                        "توقف مطلق شستشو در سرعت باد بیش از ۱۰ متر بر ثانیه و هنگام مشاهده شکستگی جک یا نشت شدید (با گرفتن پرمیت از سامانه پارسه).",
                        "حفظ کنترل ایمنی ۲ سنسور آلتراسونیک جلو و عقب برس جهت ممانعت از له شدن یا فاصله گرفتن بیش‌ازحد از شیشه پنل.",
                      ),
                    pidNotes = listOf("مخزن هیدرولیک تراکتور -> پمپ PTO/عقب -> شیر برقی ۵ راهه (دارای اهرم قفل دستی میانی) -> ۶ جک دوطرفه + هیدروموتور برس + تانک آب پرمیت با پمپ پاشش نازل‌ها."),
                    electricalNotes = listOf("تغذیه ۱۲/۲۴V DC از دینام و باتری تراکتور ۴۷۵ به تابلوی PLC سیماتیک، آنتن گیرنده ریموت بی‌سیم (۲ باتری AA سری هر ۶ ماه) و دکمه‌های Emergency Stop."),
                    instrumentationNotes = listOf("پنل لمسی HMI داخل کابین، ۲ سنسور فاصله‌سنج آلتراسونیک، میکروسوییچ‌های محدودکننده کورس جک‌ها و کلید ۹ ردیفه ریموت کنترل."),
                    schematicType = SchematicType.SOLAR_WASH_HYDRAULIC,
                  ),
              ),
            ),
        ),
      ),
  )

internal fun pelletAndDriTreeNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_PEL_DRI",
    codeSegment = "CH-IND-PEL / DRI",
    title = "گندله‌سازی و احیا مستقیم اردکان (PEL / DRI)",
    subtitle = "دیسک گندله‌ساز ۳.۴M تنی • مگامدول ۱.۵۵M تنی MIDREX • ریفرمر کاتالیستی",
    summary = "تبدیل کنسانتره معدن به گندله پخته پرفلز و سپس احیا با گاز H2/CO به آهن اسفنجی با فلزشدگی ۹۲–۹۶٪.",
    badgeText = "PEL / DRI",
    imageRes = R.drawable.img_ghadir_dri,
    accentColor = EmeraldEco,
    children =
      listOf(
        TrainingTreeNode(
          id = "IND_PEL_NODE",
          codeSegment = "CH-IND-PEL-GRN-BLD-DSC",
          title = "دیسک گندله‌ساز صنعتی اردکان (PEL)",
          subtitle = "کد زیمنس: 20FDA10AM001 • ۳.۴ میلیون تن/سال • قطر گندله ۹–۱۶mm",
          summary = "فرآیند گلوله‌سازی کنسانتره با بنتونیت در زاویه ۴۵° تا ۵۵° و انتقال به کوره پخت تراولینگ گریت.",
          badgeText = "20FDA10AM001",
          imageRes = R.drawable.img_eq_pellet_dri_1796577655034,
          accentColor = EmeraldEco,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-PEL-GRN-BLD-DSC",
              siemensKksCode = "20FDA10AM001",
              codeBreakdown = "CH ← IND ← PEL(گندله‌سازی) ← GRN(گندله خام) ← BLD(گردکننده) ← DSC(دیسک)",
              kksBreakdown = "20(واحد گندله) ← FDA10(بالمیل و دیسک‌ها) ← AM001(دیسک گندله‌ساز)",
              overview = "دیسک‌های گندله‌سازی کنسانتره مرطوب مخلوط با بنتونیت را به گلوله‌های کروی همگن با استحکام خام مناسب برای عبور از سرند غلتکی تبدیل می‌کنند.",
              roleInSystem = "تأمین خوراک استاندارد کوره پخت گندله و تغذیه واحد احیای مستقیم.",
              workingPrinciple = "تنظیم همزمان زاویه دیسک (۴۵–۵۵°)، سرعت VFD (۴–۱۰ rpm) و موقعیت نازل‌های پاشش آب سبب جوانه‌زنی و رشد کنترل‌شده گندله در بازه ۹ تا ۱۶ میلی‌متر می‌شود.",
              operationNotes = listOf("تنظیم رطوبت کنسانتره خوراک (حدود ۸.۵ تا ۹.۵٪) و عملکرد پیوسته تیغه اسکریپر کف دیسک حیاتی است."),
              sgcAndTrips = listOf("اضافه‌بار جریان موتور گیربکس یا گرفتگی شوت تغذیه بلافاصله نوار تغذیه و پاشش آب را قطع می‌کند."),
              pidNotes = listOf("مخلوط کنسانتره+بنتونیت -> دیسک چرخان با پاشش آب چندنازله -> سرند غلتکی برگشتی/محصول -> کوره پخت گندله."),
              electricalNotes = listOf("درایو سرعت متغیر VFD ۴۰۰/۶۹۰V و کنترلر سرعت اسکریپر چرخان."),
              instrumentationNotes = listOf("توزین نوار وزن (Weightometer)، دبی‌سنج آب پاشش، جریان سنج درایو VFD و دوربین آنالایزر دانه."),
              schematicType = SchematicType.PELLET_DRI_STEEL,
            ),
        ),
        TrainingTreeNode(
          id = "IND_DRI_NODE",
          codeSegment = "CH-IND-DRI-RFR-MEG-SHF",
          title = "رآکتور احیا مستقیم مگامدول و ریفرمر کاتالیستی (DRI)",
          subtitle = "کد زیمنس: 21FEA10AC001 & 21FEB10AH001 • ۱.۵۵ میلیون تن/سال",
          summary = "احیای گازی گندله در دمای ۹۰۰–۱٬۰۰۰°C با متالیزاسیون ۹۲–۹۶٪.",
          badgeText = "21FEA10AC001",
          imageRes = R.drawable.img_ghadir_dri,
          accentColor = ChadormaluAmber,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-DRI-RFR-MEG-SHF",
              siemensKksCode = "21FEA10AC001 / 21FEB10AH001",
              codeBreakdown = "CH ← IND ← DRI(احیا مستقیم) ← RFR(احیا/ریفرمر) ← MEG(مگامدول) ← SHF(شفت)",
              kksBreakdown = "21(واحد احیا) ← FEA10AC001(کوره شفت احیا) • FEB10AH001(ریفرمر کاتالیستی)",
              overview = "کوره شفت مگامدول اردکان با فناوری گازمحور ضدرجریان، اکسیژن اکسید آهن را حذف و آهن اسفنجی با فلزشدگی بالا تولید می‌کند.",
              roleInSystem = "تامین مستقیم آهن اسفنجی سرد یا داغ برای کوره‌های قوس الکتریکی فولادسازی.",
              workingPrinciple = "گاز طبیعی و بخار/CO2 در تیوب‌های کاتالیست نیکل ریفرمر به H2 و CO تبدیل و با دمای ~۹۵۰°C به ناحیه میانی رآکتور تزریق می‌شوند تا همزمان با نزول گرانشی گندله، احیا کامل گردد.",
              operationNotes = listOf("نسبت گاز H2/CO حدود ۱.۵ تا ۲ و پوشش گاز خنثی نیتروژن در قیف تخلیه برای جلوگیری از اکسیداسیون ضروری است."),
              sgcAndTrips = listOf("نشت گاز احیا، افزایش دمای ناحیه خنک‌کن یا افت فشار گاز سیل خروجی موجب شات‌دان ایمن و تزریق نیتروژن می‌شود."),
              pidNotes = listOf("تیوب‌های ریفرمر (۹۵۰°C) -> رینگ تزریق باستل کوره شفت -> ناحیه احیا و خنک‌کن گازی -> اسکرابر گاز بالا -> کمپرسور گردش API 617."),
              electricalNotes = listOf("کمپرسورهای گاز فرآیندی ۶.۶/۱۰ کیلوولت با سیستم تغذیه افزونه و باس اضطراری شیرهای نیتروژن."),
              instrumentationNotes = listOf("آنالایزر پیوسته H2/CO/CO2/CH4، ترنسمیتر فشار سیل لوله‌ها، ترموکوپل‌های طبقات کوره و حسگرهای سمی CO."),
              schematicType = SchematicType.PELLET_DRI_STEEL,
            ),
        ),
      ),
  )

internal fun steelAndArfaSubstationTreeNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_STEEL_SUBST",
    codeSegment = "CH-IND-STEEL / SUBST",
    title = "فولادسازی اردکان و پست ۲۳۰ کیلوولت ارفع",
    subtitle = "کوره قوس EAF، ریخته‌گری CCM، ترانس کوره OLTC و پست ۲۳۰kV ارفع",
    summary = "نهایت زنجیره ارزش در چادرملو: ذوب با کوره قوس، ریخته‌گری شمش و پست ارفع همجوار نیروگاه سرو.",
    badgeText = "STEEL / ARFA",
    imageRes = R.drawable.img_steel_plant,
    accentColor = IronTerracotta,
    children =
      listOf(
        TrainingTreeNode(
          id = "IND_STEEL_EAF",
          codeSegment = "CH-IND-STEEL-MLT-EAF-UHP",
          title = "کوره قوس الکتریکی UHP و ریخته‌گری مداوم CCM",
          subtitle = "کد زیمنس: 30GAA10AC001 / 30GAB10AM001 • ۱ میلیون تن شمش/سال",
          summary = "شارژ پیوسته آهن اسفنجی DRI از سقف، ذوب در ۳۵–۵۵ دقیقه و شمش‌ریزی بیلت و بلوم.",
          badgeText = "30GAA10AC001",
          imageRes = R.drawable.img_steel_plant,
          accentColor = IronTerracotta,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-STEEL-MLT-EAF-UHP",
              siemensKksCode = "30GAA10AC001 / 30BAT10GT001",
              codeBreakdown = "CH ← IND ← STEEL(فولادسازی) ← MLT(ذوب) ← EAF(قوس الکتریکی) ← UHP",
              kksBreakdown = "30(کارخانه فولاد) ← GAA10(کوره ذوب EAF) ← BAT10GT001(ترانس OLTC 33 پله)",
              overview = "فولاد مذاب در کوره قوس الکتریکی با شارژ پیوسته آهن اسفنجی و تزریق اکسیژن/کربن برای سرباره پفکی (Foamy Slag) تولید شده و پس از پالایش در LF به ماشین CCM هدایت می‌شود.",
              roleInSystem = "تبدیل ۱ میلیون تنی آهن اسفنجی به شمش بیلت و بلوم استاندارد.",
              workingPrinciple = "الکترودهای گرافیتی سه فاز با جریان بالای ۱۰۰ کیلوآمپر از طریق ترانسفورماتور مجهز به OLTC قوس پایدار ایجاد کرده و مذاب ۱۶۰۰°C را آماده می‌کنند.",
              operationNotes = listOf("پایداری دمای آب پانل‌های سقف و دیواره کوره و عملکرد تمیزکاری پالس‌جت بگ‌هاوس (۹۰–۱۰۰ psi) حیاتی است."),
              sgcAndTrips = listOf("نشت آب از پانل‌های خنک‌کننده داخل مذاب یا قطع پمپ‌های آب قالب CCM فورا کوره را تریپ و دکل الکترودها را بالا می‌کشد."),
              pidNotes = listOf("قیف شارژ پیوسته DRI -> کوره EAF با پانل آب‌گرد -> داکت تخلیه دود + بگ‌هاوس PTFE -> کوره پاتیلی LF -> تاندیش و قالب مسی CCM."),
              electricalNotes = listOf("فیدر فشارقوی ۳۳/۶۶kV + جبران‌ساز راکتیو SVC + ترانس ۹۰–۱۵۰ MVA دارای OLTC ۳۳ پله."),
              instrumentationNotes = listOf("رگولاتور الکترود امپدانس، دبی و دمای تمام شاخه‌های آب خنک‌کن (Delta-T Leak Detection)، فشار ΔP بگ‌هاوس و سطح مذاب قالب."),
              schematicType = SchematicType.PELLET_DRI_STEEL,
            ),
        ),
        TrainingTreeNode(
          id = "IND_SUBST_ARF",
          codeSegment = "CH-IND-SUBST-ARF-230KV-TRF",
          title = "پست برق ۲۳۰ کیلوولت ارفع (کنار نیروگاه سرو)",
          subtitle = "کد زیمنس: 00BCT10GT001 • ارتباط نیروگاه سیکل ترکیبی با مجتمع فولاد ارفع و چادرملو",
          summary = "مشخصات پست فوق‌توزیع ۲۳۰/۳۳/۶۶ کیلوولت مجاور نیروگاه سرو چادرملو در دشت اردکان.",
          badgeText = "ARFA 230kV",
          imageRes = R.drawable.img_arfa_substation,
          accentColor = IndustrialCyan,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-SUBST-ARF-230KV-TRF",
              siemensKksCode = "00BCT10GT001 / BAA",
              codeBreakdown = "CH ← IND ← SUBST(پست فوق‌توزیع) ← ARF(ارفع) ← 230KV ← TRF(ترانس قدرت)",
              kksBreakdown = "00(مشترک سایت) ← BCT10(ترانس ۲۳۰/۳۳ كيلوولت پست ارفع) ← GT001 ← BAA(شینه ۲۳۰kV SF6)",
              overview = "پست ۲۳۰ کیلوولت ارفع در جوار نیروگاه سیکل ترکیبی سرو و در حاشیه کیلومتر ۲۵ جاده اردکان-نائین واقع شده و نقش گره راهبردی تبادل برق بین نیروگاه و مجتمع فولادسازی ارفع/چادرملو را بر عهده دارد.",
              roleInSystem = "کاهش ولتاژ ۲۳۰kV خط انتقال به ۳۳kV و ۶۶kV جهت تغذیه مستقیم کوره‌های قوس پرمصرف و صنایع همجوار.",
              workingPrinciple = "خطوط دو مداره ۲۳۰ کیلوولت وارد بریکرهای گازی SF6 و باس‌بار دوبل شده و از طریق ترانسفورماتورهای قدرت کاهنده دارای OLTC، توان پایدار و تنظیم‌شده را به باس صنعتی ارسال می‌کنند.",
              operationNotes =
                listOf(
                  "فشار گاز SF6 بریکرها در دو سطح اخطار و قفل عملکرد (Lockout) روزانه کنترل می‌شود.",
                  "تجهیزات جبران‌سازی راکتیو (SVC / بانک خازنی) برای خنثی‌کردن فلیکر و هارمونیک کوره قوس در پست هماهنگ هستند.",
                ),
              sgcAndTrips =
                listOf(
                  "رله‌های حفاظتی دیفرانسیل باس (87B)، دیفرانسیل ترانس (87T)، دیستانس خط (21) و بوخهلتز با تغذیه دوگانه DC 110/220V.",
                ),
              pidNotes = listOf("تجهیزات ترانس قدرت: تانک اصلی + رادیاتور فن‌دار + کنزرواتور + رله بوخهلتز + حفاظت و اطفای حریق + چاه ارت کلیدخانه."),
              electricalNotes = listOf("ورودی ۲۳۰kV از نیروگاه سرو/شبکه -> سکسیونر و CT/PT -> بریکر SF6 -> شینه ۲۳۰kV -> ترانس ۲۳۰/۳۳kV -> بریکرهای ۳۳kV تغذیه فولاد ارفع."),
              instrumentationNotes = listOf("رله‌های عددی IED شبکه، سیستم مانیتورینگ SCADA/RTU متصل به دیسپاچینگ منطقه‌ای یزد و ترنسمیتر فشار SF6."),
              schematicType = SchematicType.SUBSTATION_SWY,
            ),
        ),
      ),
  )

internal fun buildMiningTreeChildren(): List<TrainingTreeNode> =
  listOf(
    TrainingTreeNode(
      id = "MIN_CRU_PRIMARY",
      codeSegment = "CH-MIN-SAGH-CRU",
      title = "معدن روباز و خردایش اولیه (SAGH / CRU)",
      subtitle = "سنگ‌شکن ژیراتوری ۶۰×۸۹ با ظرفیت ۱٬۶۰۰ تن/ساعت و نوارنقاله‌ها",
      summary = "دریافت کانسنگ از دامپتراک‌های معدنی، خردایش اولیه و ارسال به پایل همگن‌سازی کارخانه تغلیظ.",
      badgeText = "CH-MIN-SAGH",
      imageRes = R.drawable.img_mining_complex,
      accentColor = ChadormaluAmber,
      children =
        listOf(
          TrainingTreeNode(
            id = "MIN_CRU_GYR",
            codeSegment = "CH-MIN-SAGH-CRU-PRM-GYR",
            title = "سنگ‌شکن ژیراتوری اولیه (10ENA10AC001)",
            subtitle = "قدرت موتور ۶۰۰–۷۵۰ kW • تنظیم هیدرولیک محور اصلی (Hydroset)",
            summary = "مشخصات مکانیکی منتل، کانکیو، مدار روغن گردشی و حفاظت هیدروست ضدآهن‌پاره.",
            badgeText = "10ENA10AC001",
            imageRes = R.drawable.img_eq_mining_mill_1796577613351,
            accentColor = ChadormaluAmber,
            detail =
              TreeEquipmentDetail(
                chadormaluCode = "CH-MIN-SAGH-CRU-PRM-GYR",
                siemensKksCode = "10ENA10AC001",
                codeBreakdown = "CH ← MIN(معدن) ← SAGH(بخش معدن) ← CRU(خردایش) ← PRM(اولیه) ← GYR(ژیراتوری)",
                kksBreakdown = "10 ← ENA10(سنگ‌شکنی اولیه) ← AC001(سنگ‌شکن ژیراتوری ۶۰×۸۹)",
                overview = "سنگ‌شکن ژیراتوری در گودال تخلیه معدن چادرملو قرار داشته و سنگ‌آهن استخراجی با ابعاد بزرگ را در یک گذر به اندازه قابل حمل روی نوارنقاله (OSS: 165–230mm) خرد می‌کند.",
                roleInSystem = "نقطه آغاز تمام زنجیره تامین سنگ‌آهن کارخانه تغلیظ و خطوط گندله چادرملو.",
                workingPrinciple = "محور اصلی مخروطی درون حفره مخروطی معکوس حرکت چرخشی خارج از مرکز (Gyration) انجام می‌دهد و با تنظیم ارتفاع جک هیدروست زیر محور، دهانه خروجی کنترل می‌شود.",
                operationNotes = listOf("روغن گردشی یاتاقان اکسنتریک و اسپایدر فوقانی پیش از استارت موتور باید گرم و فشار برگشت کنترل شود."),
                sgcAndTrips = listOf("عبور قطعات فلزی ناخردشدنی (Tramp Iron) فشار جک هیدروست را بالا برده و سوپاپ تخلیه سریع را برای نجات شفت باز می‌کند."),
                pidNotes = listOf("پکیج روغن روانکاری اکسنتریک (پمپ+کولر+فیلتر) + مدار هیدروست زیر شفت اصلی + سیستم آب‌پاش سرکوب غبار."),
                electricalNotes = listOf("موتور فشارمتوسط ۶۰۰–۷۵۰ kW از باس ۶.۶kV معدن همراه با رله قفل روتور (Locked Rotor) و اینترلاک نوار تخلیه پایین‌دست."),
                instrumentationNotes = listOf("سنسور فشار هیدروست (نشانه بار واقعی خردایش)، رادار سطح پیت تخلیه، RTD دمای روغن برگشتی و سنسور سرعت پینیون."),
                schematicType = SchematicType.MINING_ORE_PLANT,
              ),
          ),
        ),
    ),
    TrainingTreeNode(
      id = "MIN_CONC_PROCESS",
      codeSegment = "CH-MIN-CONC",
      title = "کارخانه تغلیظ چادرملو (خطوط ۱ تا ۶ — CONC)",
      subtitle = "آسیاب‌های نیمه‌خودشکن (SAG)، آسیاب گلوله‌ای و جداکننده‌های مغناطیسی LIMS/WHIMS",
      summary = "تولید بیش از ۱۰ میلیون تن کنسانتره سنگ‌آهن در سال با پرعیارسازی چندمرحله‌ای.",
      badgeText = "CH-MIN-CONC",
      imageRes = R.drawable.img_eq_mining_mill_1796577613351,
      accentColor = EmeraldEco,
      children =
        listOf(
          TrainingTreeNode(
            id = "MIN_CONC_SAG",
            codeSegment = "CH-MIN-CONC-GRD-SAG-ML1",
            title = "آسیاب‌های SAG و Ball Mill خطوط تغلیظ (10ENB10AM001)",
            subtitle = "درایوهای ۵ تا ۲۰+ MW • نسبت L/D بین ۰.۳۵–۰.۵۰",
            summary = "مدار بسته‌ی خردایش تر همراه با هیدروسیکلون‌ها برای آزادسازی دانه‌های مگنتیت و هماتیت.",
            badgeText = "10ENB10AM001",
            imageRes = R.drawable.img_eq_mining_mill_1796577613351,
            accentColor = IndustrialCyan,
            detail =
              TreeEquipmentDetail(
                chadormaluCode = "CH-MIN-CONC-GRD-SAG-ML1",
                siemensKksCode = "10ENB10AM001",
                codeBreakdown = "CH ← MIN ← CONC(تغلیظ) ← GRD(آسیاب) ← SAG(نیمه‌خودشکن) ← ML1",
                kksBreakdown = "10 ← ENB10(سالن آسیاب‌ها) ← AM001(آسیاب تر خط ۱)",
                overview = "آسیاب نیمه‌خودشکن (SAG) با ترکیب کانسنگ درشت و درصد مشخصی از گلوله فولادی در آب، ذرات سنگ را خرد و از طریق ترومل و پمپ اسلاری به مدار بال‌میل و سپراتور هدایت می‌کند.",
                roleInSystem = "رساندن دانه‌بندی دوغاب سنگ‌آهن به ابعاد میکرونی (دانه آزاد) برای حداکثر راندمان جداسازی مغناطیسی.",
                workingPrinciple = "چرخش درام استوانه‌ای لاینرهای داخلی را بالا می‌برد تا بار سقوط کرده و تحت ضربه و سایش خرد شود.",
                operationNotes = listOf("پایش مداوم فشار روغن یاتاقان ترانیون (Hydrostatic Trunnion Bearing) پیش‌نیاز اجباری استارت آسیاب است."),
                sgcAndTrips = listOf("افت فشار پمپ‌های جکینگ یاتاقان ترانیون، دمای بالای سیم‌پیچ موتور درایو یا سرریز حوضچه اسلاری بلافاصله خط را متوقف می‌کند."),
                pidNotes = listOf("نوار خوراک کانسنگ + خط آب فرآیندی -> درام SAG -> الک ترومل -> پمپ دوغاب به هیدروسیکلون -> بال‌میل."),
                electricalNotes = listOf("موتورهای دوقلو یا Gearless ۵–۲۰ MW در ولتاژ ۶.۶kV یا سطوح بالاتر با درایو کنترل دور VFD و بانک خازنی."),
                instrumentationNotes = listOf("سنسور بار صوتی (Acoustic/Bearing Pressure Load)، دبی‌سنج مغناطیسی دوغاب، دانسیتومتر هسته‌ای/چگالی‌سنج و RTD یاتاقان ترانیون."),
                schematicType = SchematicType.MINING_ORE_PLANT,
              ),
          ),
          TrainingTreeNode(
            id = "MIN_CONC_MAG",
            codeSegment = "CH-MIN-CONC-SEP-MAG-LMS",
            title = "جداکننده‌های مغناطیسی تر (LIMS / WHIMS)",
            subtitle = "کد زیمنس: 10ENC10AT001 • میدان ۱٬۰۰۰–۵٬۰۰۰ گوس و بازیابی آپاتیت",
            summary = "تفکیک مگنتیت و هماتیت با شدت میدان پایین/بالا و بازیافت آب تیکنرها.",
            badgeText = "10ENC10AT001",
            imageRes = R.drawable.img_mining_complex,
            accentColor = EmeraldEco,
            detail =
              TreeEquipmentDetail(
                chadormaluCode = "CH-MIN-CONC-SEP-MAG-LMS",
                siemensKksCode = "10ENC10AT001",
                codeBreakdown = "CH ← MIN ← CONC ← SEP(جداسازی) ← MAG(مغناطیسی) ← LMS(درام تر)",
                kksBreakdown = "10 ← ENC10(پرعیارسازی) ← AT001(سپراتور درام تر)",
                overview = "سپراتورهای مغناطیسی درام تر ذرات فرومغناطیس مگنتیت را به سطح درام چرخان استنلس‌استیل چسبانده و از دوغاب غیرمغناطیسی سیلیس و فسفر (باطله) جدا می‌کنند.",
                roleInSystem = "ارتقای عیار آهن کنسانتره به بالای ۶۷٪ و تولید محصول جانبی آپاتیت به همراه تصفیه و برگشت آب.",
                workingPrinciple = "قطب‌های آهنربایی ثابت داخل استوانه درام با چرخش پوسته بیرونی، ذرات آهن را از ناحیه تغذیه بیرون کشیده و پس از شستشو در ناحیه تخلیه رها می‌سازند.",
                operationNotes = listOf("تنظیم دقیق فاصله حوضچه تا درام و جریان آب شستشو از ورود سیلیس باطله به کنسانتره جلوگیری می‌کند."),
                sgcAndTrips = listOf("توقف چرخش درام یا پمپ آب تغذیه در حضور اسلاری سبب سرریز یا رسوب‌گذاری سریع در وان می‌شود."),
                pidNotes = listOf("دوغاب خروجی سیکلون -> وان تغذیه LIMS (تولید کنسانتره مگنتیت) -> باطله به WHIMS/فلوتاسیون (بازیابی هماتیت و آپاتیت) -> فیلترپرس و تیکنر آب."),
                electricalNotes = listOf("گیربکس‌موتورهای ۳ تا ۱۵ کیلووات ۴۰۰V با رله اضافه جریان برای هر تانک درام."),
                instrumentationNotes = listOf("گیج جریان آب اسپری، لیمیت‌سوئیچ چرخش درام (Zero Speed Switch) و آنالایزر عیار آنلاین XRF."),
                schematicType = SchematicType.MINING_ORE_PLANT,
              ),
          ),
        ),
    ),
  )
