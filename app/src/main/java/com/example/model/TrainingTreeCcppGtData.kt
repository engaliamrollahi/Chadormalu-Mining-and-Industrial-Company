package com.example.model

import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan

internal fun fuelBranchNode(): TrainingTreeNode =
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
          subtitle = "کد زیمنس: 11MBP11AA001 / EKE11 • Run Back <۱۶.۵ bar",
          summary = "تصفیه، گرمایش، تست نشتی و کنترل دو مسیره گاز به رینگ‌های برنر محفظه احتراق.",
          badgeText = "11MBP11AA001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = ChadormaluAmber,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-GAS-SKD",
              siemensKksCode = "11MBP11AA001 / EKE11",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← GAS(سوخت گاز) ← SKD(اسکید MBP)",
              kksBreakdown = "11(G11؛ G12=12، بلوک۲=21/22) ← MBP(مدار سوخت گاز توربین) ← EKE11(اسکرابر/هیتر) ← AA001(شیر ESV)",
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
          subtitle = "کد زیمنس: 11MBN12AP001 / AA032 • مدار برگشت و FCO",
          summary = "سوخت پشتیبان مایع برای استمرار تولید مجتمع فولاد و گندله در روزهای محدودیت گاز زمستانی.",
          badgeText = "11MBN12AP001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = IronTerracotta,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-FO-PMP",
              siemensKksCode = "11MBN12AP001 / AA032",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← FO(سوخت مایع) ← PMP(پمپ اسکرو ۲۰۰ kW)",
              kksBreakdown = "11(G11؛ G12=12، بلوک۲=21/22) ← MBN12(مدار پمپاژ گازوئیل) ← AP001(پمپ اسکرو ۲۰۰ کیلووات) ← AA032(شیر کنترل برگشت)",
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

internal fun airIntakeAndSurgeBranchNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP_TRB_AIR",
    codeSegment = "CH-IND-CCPP-TRB-AIR",
    title = "سیستم هوای ورودی، پالس‌جت و ضدسرج کمپرسور (AIR)",
    subtitle = "۱۲۰۰ فیلتر کارتریجی (MBL) • درب انفجاری ۱۸۰۰Pa • شیرهای Blow-Off طبقات ۵ و ۱۰ و IGV",
    summary = "حفاظت قلب کمپرسور ۱۶ طبقه V94.2 در برابر ریزگرد کویری اردکان، یخ‌زدگی و پدیده مخرب سرج.",
    badgeText = "کد AIR / MBL",
    imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
    accentColor = IndustrialCyan,
    children =
      listOf(
        TrainingTreeNode(
          id = "IND_CCPP_TRB_AIR_PLS",
          codeSegment = "CH-IND-CCPP-TRB-AIR-PLS",
          title = "خانه فیلتر ۱۲۰۰ کارتریجی، پالس‌جت و Anti-Icing (MBL)",
          subtitle = "کد زیمنس: 11MBL10AT001 / CT002 • ضربه ۰.۰۲s در ΔP=80 mmH₂O",
          summary = "فیلتراسیون هوای ورودی، مکانیزم تمیزکاری بادی خودکار و دریچه انفجاری ۱۸۰۰ پاسکال.",
          badgeText = "11MBL10AT001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = IndustrialCyan,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-AIR-PLS",
              siemensKksCode = "11MBL10AT001 / CT002",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← AIR(هوای ورودی) ← PLS(فیلتر پالس‌جت)",
              kksBreakdown = "11(G11؛ G12=12، بلوک۲=21/22) ← MBL10(سیستم هوای ورودی) ← AT001(خانه فیلتر ۱۲۰۰ عددی) ← CT002(اختلاف فشار)",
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
          subtitle = "کد زیمنس: 11MBA11AA001..004 • بسته‌شدن در ۲۲۸۰ و ۲۹۴۰ rpm",
          summary = "مقابله با سرج و استال کمپرسور ۱۶ طبقه در سرعت‌های میانی و بهینه‌سازی توان سیکل ترکیبی با IGV.",
          badgeText = "11MBA11AA001",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = EmeraldEco,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-AIR-BLW",
              siemensKksCode = "11MBA11AA001..004",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← AIR ← BLW(ضدسرج Blow-Off و IGV)",
              kksBreakdown = "11(G11؛ G12=12، بلوک۲=21/22) ← MBA11(پوسته و طبقات کمپرسور) ← AA001..004(شیرهای بلیـد/بلوآف طبقات ۵ و ۱۰)",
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

internal fun ccwAndIgnitionAndTsiBranchNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP_TRB_SUB3",
    codeSegment = "CH-IND-CCPP-TRB-CCW / IGN / TSI",
    title = "مدار CCW (MPR)، گاز جرقه‌زن (MBQ) و حفاظت VM600 (TSI)",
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
          title = "مدار بسته آب خنک‌کننده CCW و رادیاتور فن‌دار (MPR)",
          subtitle = "کد زیمنس: 11MPR10AP001 / BB001 • فشار ۳–۴ بار با استارت پله‌ای فن",
          summary = "انتقال گرمای روغن روانکاری و ژنراتور به هوا با آب دمین و ضدیخ در محیط خشک کویر.",
          badgeText = "11MPR10AP001",
          imageRes = R.drawable.img_eq_steam_acc_1796577654268,
          accentColor = IndustrialCyan,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-CCW-PMP",
              siemensKksCode = "11MPR10AP001 / BB001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← CCW(آب خنک‌کن بسته) ← PMP(پمپ و رادیاتور)",
              kksBreakdown = "11(G11؛ G12=12، بلوک۲=21/22) ← MPR10(سیستم خنک‌کاری بسته توربین/ژنراتور) ← AP001(پمپ سیرکوله) ← BB001(سرج تانک)",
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
              pidNotes = listOf("سرج تانک جبران‌ساز BB001 -> پمپ‌های MPR10AP001/002 -> هدر سرد به کولر روغن MBV و کولر ژنراتور MKF -> کلکتور گرم -> رادیاتورهای خشک فن‌دار."),
              electricalNotes = listOf("تغذیه پمپ‌ها و بانک فن‌ها از تابلوی مرکز کنترل موتور ۴۰۰V (BFA/BMA) با اینترلاک استارت تاخیری فن‌ها."),
              instrumentationNotes = listOf("سنسور سطح سرج تانک (LT)، ترنسمیتر فشار (۳–۴ bar) و سنسورهای دمای کلکتور سرد جهت کنترل تعداد فن‌های روشن."),
              schematicType = SchematicType.CCW_CLOSED_LOOP,
            ),
        ),
        TrainingTreeNode(
          id = "IND_CCPP_TRB_IGN",
          codeSegment = "CH-IND-CCPP-TRB-IGN-VAP",
          title = "سیستم گاز جرقه‌زن، تبخیرکننده پروپان و شمع جرقه (MBQ)",
          subtitle = "کد زیمنس: 11MBQ10AA091 / AH001 • دمای ۷۰°C و شعله پایلوت",
          summary = "ایجاد شعله اولیه پایدار در هر دو محفظه احتراق سیلویی پس از اتمام عملیات پرج.",
          badgeText = "11MBQ10AA091",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          accentColor = ChadormaluAmber,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-IGN-VAP",
              siemensKksCode = "11MBQ10AA091 / AH001",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← IGN(جرقه/پروپان) ← VAP(تبخیرکننده)",
              kksBreakdown = "11(G11؛ G12=12، بلوک۲=21/22) ← MBQ10(گاز جرقه‌زن استارت) ← AH001(هیتر تبخیر ۷۰°C) ← AA091(شیر برقی قطع)",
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
          subtitle = "کد زیمنس: 11MBD11CY101 / CJP03 • ABS ۱۴.۷ mm/s • Rel ۹۰ µm • CP104",
          summary = "پایش برخط ارتعاش، جابجایی محوری، فاز KeyPhasor، نوسان احتراق و منطق ثبت خطای اول (First Trip).",
          badgeText = "VM600 / CJP03",
          imageRes = R.drawable.img_eq_accb_combiner_1796577654071,
          accentColor = IronTerracotta,
          detail =
            TreeEquipmentDetail(
              chadormaluCode = "CH-IND-CCPP-TRB-TSI-VM600",
              siemensKksCode = "11MBD11CY101 / CJP03 / CP104",
              codeBreakdown = "CH ← IND ← CCPP ← TRB ← TSI(حفاظت و ارتعاش) ← VM600(رک Meggitt)",
              kksBreakdown = "11(G11؛ G12=12، بلوک۲=21/22) ← MBD11(اندازه‌گیری لرزش) ← CY101(پراب گردابی TQ402) ← CJP03(تابلوی حفاظت زیمنس)",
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

internal fun sgt5GeneralOverviewNode(): TrainingTreeNode =
  TrainingTreeNode(
    id = "IND_CCPP_TRB_SGT5",
    codeSegment = "CH-IND-CCPP-TRB-SYS-SGT5",
    title = "توربین گاز زیمنس SGT5-2000E (V94.2 / ۱۶۶ MW)",
    subtitle = "کد زیمنس: 11MBA10AM001 • کمپرسور ۱۶ طبقه • ۲ محفظه سیلویی",
    summary = "معماری کلی توربین گاز ۱۶۶ مگاواتی V94.2 شامل کمپرسور، محفظه احتراق هیبرید Low-NOx، پره‌های IGV و حفاظت OTC.",
    badgeText = "SGT5-2000E",
    imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
    accentColor = IndustrialCyan,
    detail =
      TreeEquipmentDetail(
        chadormaluCode = "CH-IND-CCPP-TRB-SYS-SGT5",
        siemensKksCode = "11MBA10AM001 / 11MBX",
        codeBreakdown = "CH ← IND ← CCPP ← TRB(توربین) ← SYS(مجموعه اصلی) ← SGT5(مدل V94.2)",
        kksBreakdown = "11(واحد G11؛ G12=12 و بلوک۲=21/22) ← MBA10(توربین گاز اصلی) ← AM001(روتور و بدنه تک‌شفت ۳۰۰۰ rpm)",
        overview = "توربین گاز تک‌شفت SGT5-2000E (V94.2) نیروگاه سرو با توان ایزو ۱۶۶ MW و دور نامی ۳٬۰۰۰ rpm دارای کمپرسور ۱۶ طبقه با نسبت فشار ۱۲:۱، دو محفظه احتراق سیلویی چپ و راست و توربین انبساطی ۴ طبقه است.",
        roleInSystem = "تولید توان پایه الکتریکی (۳۴.۷٪ راندمان ساده) و تامین گاز داغ اگزوز ۵۴۱°C با دبی ۵۲۵ kg/s برای بویلر بازیاب HRSG (دستیابی به ۵۲.۵٪ راندمان سیکل ترکیبی).",
        workingPrinciple = "هوای فشرده‌شده توسط کمپرسور با سوخت گاز یا گازوئیل در ۸ برنر هیبرید محترق شده و گازهای پرفشار پس از انبساط روی ۴ ردیف پره‌های توربین، روتور و ژنراتور ۲۰۶ MVA را به چرخش درمی‌آورند.",
        operationNotes =
          listOf(
            "زاویه پره‌های ورودی کمپرسور (IGV) از ۱۰۲° در حداقل بار تا ۱۴۲° در حداکثر باز تنظیم می‌شود (زاویه استارت ۱۲۸°).",
            "انتقال سوخت از شعله Diffusion به مد کم‌NOx Premix در حدود بار ۲۰ MW انجام می‌شود.",
            "شیرهای Blow-Off طبقات ۵ و ۱۰ هنگام صعود دور به ترتیب در ۲٬۲۸۰ rpm و ۲٬۹۴۰ rpm بسته می‌شوند.",
          ),
        sgcAndTrips =
          listOf(
            "تریپ بیش‌سرعت مکانیکی و الکترونیکی در ۳٬۲۴۰ rpm (۱۰۸٪ سرعت نامی).",
            "پایین‌رفتن فشار سیستم هیدرولیک MBX یا Trip Oil باعث بسته شدن آنی شیرهای ESV می‌گردد.",
          ),
        pidNotes = listOf("فیلتر هوای ورودی (MBL) -> کمپرسور ۱۶ طبقه و IGV -> دو محفظه احتراق (MBA/MBS) -> ۴ طبقه توربین -> دیفیوزر اگزوز ۵۴۱°C."),
        electricalNotes = listOf("ژنراتور ۲۰۶ MVA خنک‌شده با هوا (TEWAC)، استارتر استاتیک SFC تا ۲٬۳۰۰ rpm و کلید ژنراتور ۱۵.۷۵ kV."),
        instrumentationNotes = listOf("۶ زون ترموکوپل اگزوز (OTC) + ۶ ترموکوپل متقاطع محفظه‌ها، کارت نوسان احتراق CP104 و رک لرزش VM600."),
        schematicType = SchematicType.TSI_VM600_PROTECTION,
      ),
  )

