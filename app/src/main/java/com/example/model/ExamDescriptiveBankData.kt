package com.example.model

internal val examDescriptiveBankQuestions: List<ExamDescriptiveQuestion> =
  listOf(
    // ================= 1. صنعتی -> نیروگاه -> سیکل ترکیبی -> گازی -> لوب اویل (۴ سوال) =================
    ExamDescriptiveQuestion(
      id = "desc_lub_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.LUBE_OIL),
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "11MBV22AP001 / MBV21",
      question = "فرض کنید حین کارکرد توربین گاز V94.2 در بار کامل، به‌صورت ناگهانی کل برق AC نیروگاه قطع شود (Total Blackout). زنجیره عملکرد پمپ‌های سیستم لوب‌اویل (AC و DC)، شیر NRV و منبع تغذیه باتری‌خانه را برای جلوگیری از آسیب یاتاقان‌ها تشریح کنید.",
      rubricHint = "به افت فشار < ۱.۸ bar، خروج هر دو پمپ AC، استارت پمپ ۲۲۰V DC (11MBV22AP001) از باس 11BUB، فشار ۱.۵ bar و نقش شیر یک‌طرفه NRV اشاره کنید.",
      keyConcepts = listOf("۱.۸", "۲۲۰", "BUB", "NRV", "۱.۵", "یاتاقان"),
      sampleModelAnswer =
        "در شرایط بلک‌اوت و از دست‌رفتن پمپ‌های اصلی و رزرو AC (11MBV21AP001/002)، به‌محض اینکه فشار کلکتور اصلی توسط سنسورهای 2oo3 (11MBV20CP101/102/103) به زیر ۱.۸ bar برسد یا قطع برق باس 11BME تشخیص داده شود، پمپ اضطراری ۲۲۰ ولت DC (کد 11MBV22AP001) مستقیماً از باتری‌خانه 11BUB استارت می‌شود. پمپ DC روغن را از تانک ۱۳٬۵۰۰ لیتری مکش کرده و از طریق شیر یک‌طرفه NRV با فشار حدود ۱.۵ bar به کلکتور یاتاقان‌ها تزریق می‌کند تا در طول دوره توقف روتور (Coast-down) فیلم روغن روی یاتاقان‌ها حفظ شود.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_lub_2",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.LUBE_OIL),
      difficulty = ExamDifficulty.OPERATOR,
      kksOrCode = "11MBV10AT001 / TCV",
      question = "در بازدید دوره‌ای از اسکید لوب‌اویل متوجه افزایش اختلاف فشار (ΔP) روی فیلتر دوتایی 11MBV10AT001 می‌شوید. مراحل صحیح و ایمن تعویض فیلتر زیر بار بدون ایجاد شوک فشار یا تریپ واحد را بنویسید.",
      rubricHint = "از پرکردن محفظه رزرو با شیر هم‌فشار/بای‌پس، هواگیری کامل از ونت بالا، چرخش آرام اهرم Changeover و شستشوی کارتریج قبلی بنویسید.",
      keyConcepts = listOf("هواگیری", "رزرو", "اهر", "تعویض", "فشار"),
      sampleModelAnswer =
        "ابتدا محفظه فیلتر آماده به‌کار (Standby) را پس از اطمینان از سلامت کارتریج جدید، از طریق شیر پرکن/بالانس به‌آرامی با روغن پر می‌کنیم. سپس شیر ونت (هواگیری) بالای محفظه رزرو را باز کرده تا تمام هوا خارج شده و جریان یکنواخت روغن دیده شود، آنگاه ونت را می‌بندیم. در نهایت اهرم شیر تعویض (Changeover Valve) را یکپارچه و بدون مکث به سمت محفظه جدید می‌چرخانیم تا فشار کلکتور نیفتد و سپس محفظه کثیف را برای سرویس ایزوله و تخلیه می‌کنیم.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_lub_3",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.LUBE_OIL),
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "11MBV10BB001 / Oil Mist",
      question = "چرا حفظ سطح مجاز روغن مخزن ۱۳٬۵۰۰ لیتری (بین ۲۹۰ تا ۵۴۰ میلی‌متر)، دمای بالای ۱۰°C قبل از استارت و خلأ فن‌های Oil Mist Extractor برای سلامت کلکتور لوب‌اویل و یاتاقان‌ها ضروری است؟",
      rubricHint = "به جلوگیری از کاویتاسیون/سرریز، ویسکوزیته و گرم‌شدن با هیتر، و ممانعت از نشت بخار روغن از سیل یاتاقان‌ها با خلأ منفی اشاره کنید.",
      keyConcepts = listOf("کاویتاسیون", "۱۰", "هیتر", "ویسکوزیته", "Oil Mist", "نشت"),
      sampleModelAnswer =
        "افت سطح مخزن زیر ۲۹۰mm باعث ورود هوا و کاویتاسیون در مکش پمپ‌ها و افت فشار کلکتور می‌شود و سطح بالای ۵۴۰mm خطر سرریز و کف‌کردن دارد. دمای زیر ۱۰°C به دلیل افزایش شدید ویسکوزیته مانع جریان روان روغن و اضافه‌بار پمپ می‌شود که با هیتر تانک رفع می‌گردد. همچنین فن‌های Oil Mist Extractor با ایجاد خلأ ملایم در فضای بخار بالای تانک ۱۳٬۵۰۰ لیتری، بخارات روغن را مکش و تصفیه کرده و از نشت روغن از آب‌بند یاتاقان‌های داغ توربین و ژنراتور جلوگیری می‌کنند.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_lub_4",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.LUBE_OIL),
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "11MBV20 / Pre-Start",
      question = "اهمیت انجام آزمون Pre-Start پمپ اضطراری DC پیش از هر راه‌اندازی توربین گاز و نقش شیر سه‌راهه ترموستاتیک (TCV) کولرهای CCW در پایداری فشار یاتاقان چیست؟",
      rubricHint = "به اطمینان از آمادگی باتری و استارتر مقاومتی DC قبل از احتراق، و تنظیم دمای کلکتور روی ۴۵–۵۵°C توسط TCV اشاره کنید.",
      keyConcepts = listOf("Pre-Start", "۴۵", "۵۵", "TCV", "CCW"),
      sampleModelAnswer =
        "آزمون Pre-Start پیش از روشن‌شدن پمپ‌های AC نشان می‌دهد که مدار باتری ۲۲۰V، استارتر مقاومتی دوپله‌ای DC، موتور پمپ MBV22 و سنسورهای فشار کاملاً سالم هستند تا در بحران بلک‌اوت غافلگیری رخ ندهد. شیر ترموستاتیک سه‌راهه TCV نیز با مخلوط‌کردن روغن خنک‌شده کولر CCW و مسیر بای‌پس، دمای کلکتور را دقیقاً در بازه ۴۵ تا ۵۵°C نگه می‌دارد تا گران‌روی روغن در حد بهینه بماند.",
    ),

    // ================= 2. گازی -> جکینگ، هیدرولیک، سوخت، هوا، VM600 =================
    ExamDescriptiveQuestion(
      id = "desc_jck_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.JACKING_TURNING),
      difficulty = ExamDifficulty.OPERATOR,
      kksOrCode = "11MBV31 / MBV40AA001",
      question = "تفاوت مکانیزم روانکاری هیدرواستاتیک (جکینگ) و هیدرودینامیک در توربین V94.2 چیست و چرا پس از شات‌دان از حالت گرم رعایت ۲۴ ساعت ترنینگ‌گیر الزامی است؟",
      rubricHint = "فشار ۲۶۰/۱۵۰ bar جکینگ زیر ۸۰۰ rpm، تشکیل گوه روغن بالای ۸۰۰ rpm، و جلوگیری از خمش حرارتی (Thermal Bowing) شفت در توقف را توضیح دهید.",
      keyConcepts = listOf("۲۶۰", "۱۵۰", "۸۰۰", "۲۴", "خمش حرارتی"),
      sampleModelAnswer =
        "در دور صفر و دور پایین (ترنینگ‌گیر ۱۲۰ rpm) وزن ده‌ها تنی روتور توسط پمپ جکینگ MBV31 و MKV11 با فشار ۲۶۰ bar (لحظه بلندکردن) و ۱۵۰ bar به‌صورت هیدرواستاتیک بلند می‌شود. بالای ~۸۰۰ rpm سرعت محیطی شفت گوه روغن هیدرودینامیک می‌سازد و جکینگ خارج می‌گردد. پس از شات‌دان گرم، به علت اختلاف دمای بخش بالایی و پایینی پوسته، روتور اگر متوقف بماند دچار قوس حرارتی (Thermal Bowing) می‌شود؛ بنابراین حداقل ۲۴ ساعت چرخش مداوم ترنینگ‌گیر و رعایت قانون ۱ به ۲ در توقف‌های مقطعی الزامی است.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_hyd_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.HYDRAULIC_160),
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "11MBX10AP001 / IGV",
      question = "ساختار ایمنی Fail-Safe خط Trip Oil ۱۶۰ بار چگونه در حوادث باعث قطع فوری سوخت می‌شود و آکومولاتورهای نیتروژن چه نقشی در پاسخ سریع دارند؟",
      rubricHint = "بی‌برق‌شدن سلنوئیدهای افزونه، تخلیه سریع روغن ۱۶۰ بار، بسته شدن شیرهای ESV توسط فنر زیر ۰.۳ ثانیه و جبران دبی لحظه‌ای توسط آکومولاتور.",
      keyConcepts = listOf("۱۶۰", "Trip Oil", "ESV", "۰.۳", "نیتروژن"),
      sampleModelAnswer =
        "در سیستم هیدرولیک MBX، روغن با فشار ۱۶۰ بار روی پیستون شیرهای قطع اضطراری ESV فشار وارد کرده و آن‌ها را در برابر فنر قدرتمند بسته نگه می‌دارد. به محض بروز تریپ، شیرهای برقی خط Trip Oil بی‌برق شده و فشار سریعاً به مخزن تخلیه می‌شود؛ در نتیجه فنر شیرهای ESV را در کمتر از ۰.۳ ثانیه می‌بندد. آکومولاتورهای شارژشده از نیتروژن نیز در نوسانات لحظه‌ای مصرف سرووولوهای IGV و سوخت، افت فشار کلکتور ۱۶۰ bar را جبران می‌کنند.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_fuel_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.FUEL_SYSTEM),
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "11MBP / MBN / FCO",
      question = "در روزهای محدودیت گاز و نیاز به تغییر سوخت آنلاین (Fast Change-Over) از گاز طبیعی به گازوئیل، چه آماده‌سازی‌هایی روی سیستم ۲۰۰ کیلوواتی MBN لازم است و چرا پس از برگشت به گاز خطوط مایع پرج می‌شوند؟",
      rubricHint = "هواگیری و پیش‌گرمایش خط گازوئیل، پایش دمای < ۵۵°C برای حفظ ویسکوزیته پمپ اسکرو، و جلوگیری از کک‌شدن نازل‌های برنر پس از بازگشت به گاز.",
      keyConcepts = listOf("FCO", "هواگیری", "۵۵", "اسکرو", "کک"),
      sampleModelAnswer =
        "پیش از انتقال سوخت FCO باید مدار چرخش آماده به‌کار گازوئیل هواگیری شده و فشار/دما در محدوده ایمن (زیر ۵۵°C برای جلوگیری از افت ویسکوزیته و گیرپاج پمپ اسکرو ۲۰۰kW) تایید شود. پس از بازگشت به گاز طبیعی، باقی‌ماندن قطرات گازوئیل در گرمای شدید برنرها موجب کربن‌گرفتن و کک‌شدن نازل‌ها می‌شود؛ لذا خطوط بلافاصله با آب‌پاشی/پرج تخلیه می‌گردند.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_air_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.AIR_COMBUSTION),
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "11MBA11 / MBL10",
      question = "نحوه همکاری شیرهای Blow-Off طبقات ۵ و ۱۰ با پره‌های ورودی IGV را هم در جلوگیری از سرج کمپرسور هنگام استارت و هم در افزایش راندمان بویلر HRSG در بار جزئی توضیح دهید.",
      rubricHint = "تخلیه هوای طبقات میانی تا دورهای ۲۲۸۰ و ۲۹۴۰ rpm، تنظیم IGV بین ۱۰۲ تا ۱۴۲ درجه و حفظ دمای ۵۴۱°C اگزوز در بار جزئی.",
      keyConcepts = listOf("سرج", "۲۲۸۰", "۲۹۴۰", "IGV", "۵۴۱"),
      sampleModelAnswer =
        "در استارت کمپرسور ۱۶ طبقه V94.2، دبی ورودی از ظرفیت طبقات عقبی بیشتر است؛ لذا شیرهای Blow-Off طبقات ۱۰ و ۵ هوا را تخلیه کرده و با افزایش دور به‌ترتیب در ۲۲۸۰ و ۲۹۴۰ rpm بسته می‌شوند تا سرج رخ ندهد. در بار جزئی نیز پره‌های IGV (بازه ۱۰۲° تا ۱۴۲°) بسته‌تر می‌مانند تا دبی هوا کاهش یابد و دمای گاز اگزوز حدود ۵۴۱°C برای تولید بخار پربازده در بویلر HRSG حفظ شود.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_tsi_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.GAS_TURBINE, ExamSubSystem.TSI_IGNITION),
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "VM600 / TSI / CCW",
      question = "اهمیت پایش جابه‌جایی محوری (Axial Displacement) و لرزش نسبی شفت در سامانه VM600 و همچنین نقش خنک‌کاری حلقه بسته CCW در توربین گاز V94.2 چیست؟",
      rubricHint = "به سنسورهای Eddy Current، جلوگیری از برخورد روتور و استاتور در یاتاقان تراست با منطق 2oo3 و خنک‌کاری روغن و شعله‌بین با آب CCW اشاره کنید.",
      keyConcepts = listOf("محوری", "VM600", "2oo3", "تراست", "CCW"),
      sampleModelAnswer =
        "سامانه TSI (VM600) با پراب‌های بدون تماس Eddy Current جابه‌جایی محوری و ارتعاش X/Y یاتاقان‌ها را اندازه می‌گیرد تا پیش از برخورد پره‌های متحرک و ثابت در اثر فشار تراست، با منطق 2oo3 واحد را تریپ کند. سیستم آب خنک‌کن حلقه بسته CCW نیز حرارت کولرهای لوب‌اویل، اسکید هیدرولیک و بدنه اسکنر/پشتیبانی محفظه احتراق را به‌صورت آب تصفیه‌شده دفع می‌کند.",
    ),

    // ================= 3. بویلر HRSG و پمپ BFWP =================
    ExamDescriptiveQuestion(
      id = "desc_hrsg_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.HRSG_BFWP, ExamSubSystem.HRSG_PURGE_DRUM),
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "11HAD / 11HAY00EU001",
      question = "تفاوت شرایط اجرای پرج سرد (Cold Purge) و پرج گرم (Hot Purge) در بویلر HRSG نیروگاه سرو چیست و چرا کنترل سطح درام از تک‌عنصری به سه‌عنصری تغییر می‌کند؟",
      rubricHint = "شرایط فشار ۱۰ bar / دمای ۲۵۰°C / زمان ۸–۱۰ در برابر ۵ دقیقه و دمای اگزوز ۱۵۰ در برابر ۴۴۰°C، و مقابله با Shrink & Swell بالای ۳۰٪ دبی.",
      keyConcepts = listOf("۱۰", "۲۵۰", "۵ دقیقه", "سه‌عنصری", "Shrink", "Swell"),
      sampleModelAnswer =
        "پرج سرد زمانی که فشار < ۱۰ bar یا دما ≤ ۲۵۰°C (یا روی گازوئیل) باشد در دود زیر ۱۵۰°C و دور ۷۰۰/۹۰۰ rpm طی ۸ تا ۱۰ دقیقه انجام می‌شود؛ درحالی‌که پرج گرم در ≥ ۱۰ bar و > ۲۵۰°C با سوخت گاز و دود زیر ۴۴۰°C در ۵ دقیقه اجرا می‌گردد. زیر ۳۰٪ بار به علت ناچیزبودن خطای دبی‌سنج، کنترل تک‌عنصری سطح درام فعال است و بالای ۳۰٪ دبی با کنترل سه‌عنصری (سطح درام + دبی آب + دبی بخار) اثرات Shrink و Swell مهار می‌شود.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_bfwp_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.HRSG_BFWP, ExamSubSystem.BFWP_PUMPS),
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "10LAC10AP001 / Hyosung",
      question = "فلسفه خط حداقل جریان (Minimum Flow - LAC30/40) و خط بالانسینگ (LAC33/53) در پمپ فشارقوی دوفشاره BFWP هیوسانگ را شرح دهید.",
      rubricHint = "جلوگیری از تبخیر و کاویتاسیون در دبی کم با بازگشت به دی‌ائراتور، و خنثی‌کردن رانش محوری (Axial Thrust) شفت چندطبقه.",
      keyConcepts = listOf("حداقل جریان", "دی‌ائراتور", "کاویتاسیون", "بالانسینگ", "محوری"),
      sampleModelAnswer =
        "خطوط مین‌فلو LAC30 (بخش HP) و LAC40 (بخش LP) در هنگام استارت و کم‌باری، بخشی از آب را به دی‌ائراتور برمی‌گردانند تا با تضمین حداقل دبی خنک‌کاری از جوش‌آمدن آب داخل پروانه‌ها و کاویتاسیون جلوگیری شود. خط بالانسینگ LAC33 نیز اختلاف فشار عظیم پشت آخرین طبقه (>۱۱۵ bar) را متعادل کرده تا نیروی رانش محوری (Axial Thrust) شفت روی یاتاقان تراست به حداقل برسد.",
    ),

    // ================= 4. توربین بخار، TSE، MAW/MAL، ACC =================
    ExamDescriptiveQuestion(
      id = "desc_stm_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.STEAM_TURBINE, ExamSubSystem.STEAM_SGC_TSE),
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "10MAY01EP001 / EP181",
      question = "سامانه کنترل تنش حرارتی TSE (WIN_TS) چگونه با کمک بلوک WTF و ارسال فیدبک 10CJA00DT110 از رخنه‌کردن ترک حرارتی در روتور و شیرهای توربین بخار جلوگیری می‌کند؟",
      rubricHint = "سنجش ۵۰٪ و ۱۰۰٪ دما در ESV1/CV1 و مدل شفت HP، محاسبه ddT در پنجره ±30K، محدودکردن نرخ دور/بار و ارسال دمای بهینه بخار به دی‌سوپرهیتر بویلر.",
      keyConcepts = listOf("ddT", "WTF", "ESV", "شفت", "دی‌سوپرهیتر"),
      sampleModelAnswer =
        "TSE اختلاف دمای میان سطح گرم داخلی (۱۰۰٪) و عمق میانی (۵۰٪) دیواره ESV1، CV1 و مدل RC سه‌مرحله‌ای شفت HP را محاسبه کرده و کمترین حاشیه ایمن ddT را وارد بلوک WTF می‌کند. در پنجره ±30K، شیب افزایش دور (تا ±۶۰۰ rpm/min) و بار (تا ±۱۰٪/min) متناسب با تنش مجاز تنظیم می‌شود. هم‌زمان دمای بهینه بخار (EP181) از طریق سیگنال 10CJA00DT110 به کنترلر دی‌سوپرهیتر LAE10DT001 بویلر برای هماهنگی دمای بخار ارسال می‌گردد.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_stm_2",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.STEAM_TURBINE, ExamSubSystem.STEAM_BYPASS_MAW_MAL),
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "10MAW / MAL / MAC01",
      question = "ارتباط بین عملکرد سیستم آب‌بند MAW (Seal Steam)، تله‌های درین MAL و اسپری هود اگزوز (LP Hood Spray) هنگام استارت و کارکرد با بای‌پس توربین بخار را شرح دهید.",
      rubricHint = "جلوگیری از ورود هوا به خلأ ACC توسط MAW، تخلیه کندانس سرد خطوط با MAL، و الزام روشن‌بودن SGC Seal Steam برای عملکرد Hood Spray.",
      keyConcepts = listOf("خلأ", "درین", "MAL", "MAW", "Hood Spray"),
      sampleModelAnswer =
        "سیستم MAW پیش از کشیدن خلأ در کندانسور هوایی ACC، بخار آب‌بند را به گلندهای جلو و عقب شفت می‌فرستد تا هوا به داخل توربین مکیده نشود. سیستم MAL پیش از بازشدن ESV و در مسیر گرم‌شدن، کندانس آب‌جمع‌شده را تخلیه می‌کند تا ضربه آبی و سایش پره رخ ندهد. همچنین در زمان استارت و بار زیر ۳۲ MW که تلفات بادخوری دمای اگزوز LP را بالا می‌برد، ۹ نازل LP Hood Spray فعال می‌شوند؛ شرط حیاتی این است که SGC آب‌بند MAW حتماً در حالت ON باشد.",
    ),

    // ================= 5. برق نیروگاه و Key SLD =================
    ExamDescriptiveQuestion(
      id = "desc_elc_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.CCPP, ExamSystemGroup.CCPP_ELECTRICAL),
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "10BAT / BKA / BUB",
      question = "مسیر تغییر منبع تغذیه مصرف داخلی واحد (Buses BBA/BBE) را از حالت توقف و استارت تا پس از سنکرون ژنراتور ۲۰kV به شبکه و همچنین رفتار در شرایط Blackout شرح دهید.",
      rubricHint = "باس Start-Up از شبکه قبل از سنکرون، انتقال به ترانس یونیت BKA بعد از سنکرون، باتری BUB ۲۲۰V DC برای ثانیه اول بلک‌اوت و سپس دیزل ژنراتور روی باس BME.",
      keyConcepts = listOf("Start-Up", "BKA", "سنکرون", "BUB", "دیزل", "BME"),
      sampleModelAnswer =
        "در استارت واحد و پیش از بسته‌شدن بریکر ژنراتور GCB، مصرف داخلی ۶.۶kV و ۴۰۰V از باس راه‌انداز (Start-Up Transformer) متصل به شبکه تامین می‌شود. پس از تطبیق شرایط ۵ گانه سنکرون و وصل بریکر، تغذیه به‌صورت بدون وقفه به ترانس اختصاصی یونیت 10BKA منتقل می‌شود. در حادثه Blackout و افت ولتاژ، بارهای DC فوری روی باتری‌خانه BUB باقی می‌مانند و دیزل‌ژنراتور اضطراری بلافاصله باس ایمن BME را برق‌دار می‌کند.",
    ),

    // ================= 6. خورشیدی، ترکر، سولارواش =================
    ExamDescriptiveQuestion(
      id = "desc_sol_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.SOLAR, ExamSystemGroup.SOLAR_PV_INV),
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "50BRU10GT001 / SOP 5-1-4 & 5-1-6",
      question = "در نیروگاه خورشیدی امید، روش گام‌به‌گام ایمن بررسی اینورتر KACO پس از گزارش قطع مانیتورینگ (SOP 5-1-4) و تفاوت خطر اتصالی قطب منفی (-) با قطب مثبت (+) در آرک DC چیست؟",
      rubricHint = "قفل T درب و سوکت RJ45، بررسی سوییچ فیبر در LV پست کمپکت و RTU؛ نداشتن فیوز روی قطب منفی (-) و لزوم قطع ACCB + کلید روتاری.",
      keyConcepts = listOf("RJ45", "فیبر", "ACCB", "روتاری", "منفی"),
      sampleModelAnswer =
        "برای رفع قطع مانیتورینگ (SOP 5-1-4) پس از بازکردن ۲ قفل T درب اینورتر، سوکت شبکه RJ45 پشت درب چک می‌شود و سپس لینک فیبر در کمد LV پست کمپکت و تابلو RTU اتاق فرمان بررسی می‌گردد. در بحث ایمنی DC (SOP 5-1-6)، پیش از هر کاری باید MCCB داخل ACCB و سپس کلید روتاری اینورتر قطع شوند؛ زیرا فیوز فشنگی فقط از قطب مثبت (+) محافظت می‌کند و اتصال زمین یا اتصال کوتاه روی قطب منفی (-) بدون قطع فیوز مستقیماً به اینورتر آسیب می‌زند.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_sol_2",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.SOLAR, ExamSystemGroup.SOLAR_TRACKER),
      difficulty = ExamDifficulty.OPERATOR,
      kksOrCode = "50PVT10 / SOP 5-1-1 & 5-1-9",
      question = "اگر در سایت امید اختلاف زاویه لاین‌های ترکر بیش از ۲۰° مشاهده شد (SOP 5-1-1) یا کلمپ محور لغزش داشت (SOP 5-1-9)، چگونه زمان واقعی خطا را از خطای کاذب ابری تفکیک و ایمن اصلاح می‌کنید؟",
      rubricHint = "اختلاف در هوای ابری یا ساعت ۱۱–۱۳ طبیعی است؛ قطع مینیاتوری ۱۰A و اتصال کوتاه پایه ۷ و ۸ برد EK-S1؛ تنظیم مکانیکی کلمپ فقط در ۰° یا ۱۰۵°.",
      keyConcepts = listOf("ابری", "۱۱", "۱۰A", "۷ و ۸", "۰°", "۱۰۵°"),
      sampleModelAnswer =
        "در ساعت ۱۱ تا ۱۳ (خورشید عمود) یا هوای ابری، نوسان زاویه بدون فالت سخت‌افزاری طبیعی است. در آفتاب کامل، ابتدا مینیاتوری ۱۰A داخل ACCB به مدت ۱–۵ دقیقه قطع و وصل می‌شود و در صورت ماندن LED قرمز برد EK-S1، پایه‌های ۷ و ۸ سوکت سرویس موقتاً اتصال کوتاه می‌شوند. برای رفع لغزش مکانیکی کلمپ، ترکر حتماً باید در نقطه ثقل صفر گرانشی (زاویه ۰° یا ۱۰۵°) قرار گیرد و سپس با شل‌کردن ۴ پیچ آلن ستون‌ها تراز شود.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_sol_accb",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.SOLAR, ExamSystemGroup.SOLAR_ACCB_POST),
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "50BAT10GT001 / SOP 5-1-10",
      question = "مراحل ایمن ایزولاسیون و ارت‌کردن ترانس ۲۵۰۰kVA پست کمپکت ۷ سلولی در سایت امید (SOP 5-1-10) و بررسی‌های لازم پیش از وصل مجدد خطادیده را بنویسید.",
      rubricHint = "قطع دژنکتور ۲۰kV و خروج کلید، بازکردن قفل ارت بالایی، بازکردن قفل ارت پایینی و بستن تیغه‌های ارت؛ چک حباب رله بوخهلتز، دما و UPS ۲۲۰V.",
      keyConcepts = listOf("دژنکتور", "ارت بالایی", "ارت پایینی", "بوخهلتز", "UPS"),
      sampleModelAnswer =
        "در مانور بی‌ترانس کردن (SOP 5-1-10) ابتدا دژنکتور ۲۰kV قطع و کلید آن آزاد می‌شود؛ سپس قفل ارت بالایی باز شده و با آزادشدن آن، قفل ارت پایینی باز و اهرم ارت با مشاهده چشمی بسته شدن تیغه‌ها درگیر می‌شود. در بازگشت به مدار، شارژ فنر کلیدهای MV/LV، سلامت UPS ۲۲۰V و بررسی حباب رله بوخهلتز، شیر فشار و دمای روغن/سیم‌پیچ الزامی است.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_sol_3",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.POWER_PLANT, ExamPlantUnit.SOLAR_WASH),
      difficulty = ExamDifficulty.OPERATOR,
      kksOrCode = "50PWS10AM001 / 6-Jack",
      question = "وظیفه ۶ جک هیدرولیک ربات سولارواش روی تراکتور تبریز ۴۷۵ چیست و نقش دو سنسور آلتراسونیک جلو و عقب برس در ایمنی پنل‌ها را توضیح دهید.",
      rubricHint = "جک ۱ چرخش، ۲ ارتفاع بوم، ۳ افقی، ۴ قفل/ارتفاع، ۵ تیلت ±۶۰°، ۶ کاور؛ فاصله‌سنجی سنسورهای آلتراسونیک برای جلوگیری از فشار روی شیشه.",
      keyConcepts = listOf("آلتراسونیک", "۶۰", "تیلت", "شیشه", "بوم"),
      sampleModelAnswer =
        "جک ۱ چرخش پایه، جک ۲ بالا و پایین بوم اصلی، جک ۳ باز و بسته افقی، جک ۴ تنظیم ارتفاع و قفل، جک ۵ تغییر زاویه تیلت ±۶۰° برای هم‌راستایی با میز ترکر و جک ۶ کاور برس را هدایت می‌کنند. دو سنسور آلتراسونیک جلو و عقب برس به‌طور پیوسته فاصله تا سطح پنل را به PLC سیماتیک گزارش می‌دهند تا از فشار مکانیکی و شکستن شیشه یا فاصله گرفتن بیش‌ازحد برس جلوگیری شود.",
    ),

    // ================= 7. گندله، احیا، فولاد و معدن =================
    ExamDescriptiveQuestion(
      id = "desc_pel_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.PELLET_DRI),
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "21FEA10AC001 / 20FDA",
      question = "چگونه کیفیت رطوبت گندله خام (بنتونیت و آب پاشش) در دیسک گندله‌ساز روی پخت کوره و سپس راندمان کوره شفت مگامدول احیای مستقیم ۱.۵۵ میلیون تنی تاثیر می‌گذارد؟",
      rubricHint = "تنظیم رطوبت ۸.۵–۹.۵٪ و استحکام خام برای عبور از سرند، تخلخل کافی گندله پخته برای نفوذ گازهای احیای H2/CO در رآکتور ۹۵۰°C و پوشش نیتروژن تخلیه.",
      keyConcepts = listOf("بنتونیت", "تخلخل", "H2", "CO", "نیتروژن"),
      sampleModelAnswer =
        "در دیسک گندله‌ساز (۴۵–۵۵°)، رطوبت ۸.۵–۹.۵٪ و بنتونیت استحکام خام و قطر همگن ۹–۱۶mm می‌سازد تا در سرند خرد نشود. پخت اصولی، گندله متخلخل ایجاد می‌کند که در مگامدول احیای مستقیم اجازه نفوذ عمیق گاز H2/CO در ۹۵۰°C را بدهد و فلزشدگی به ۹۲–۹۶٪ برسد؛ در خروجی نیز گاز نیتروژن مانع اکسیداسیون مجدد آهن اسفنجی می‌شود.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_stl_1",
      scope = ExamQuestionScope(ExamSector.INDUSTRIAL, ExamDivision.STEEL_ARFA),
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "30GAA / 00BCT 230kV",
      question = "عملکرد هماهنگ پست ۲۳۰ کیلوولت ارفع (OLTC و SVC) و کوره قوس الکتریکی UHP فولادسازی را در کنترل کیفیت توان شبکه و پایداری ذوب ۱۶۰۰°C توضیح دهید.",
      rubricHint = "تغییر تپ ترانس‌های OLTC برای تنظیم ولتاژ قوس، حذف فلیکر و توان راکتیو با SVC/بانک خازنی در پست ارفع و شارژ پیوسته DRI زیر سرباره پفکی.",
      keyConcepts = listOf("OLTC", "SVC", "فلیکر", "DRI", "پفکی"),
      sampleModelAnswer =
        "پست ۲۳۰kV ارفع برق فشارقوی شبکه و نیروگاه سرو را به سطح ۳۳/۶۶kV کوره قوس کاهش می‌دهد و با تجهیزات SVC نوسانات شدید جریان راکتیو و فلیکر کوره EAF را جبران می‌کند. در کوره نیز ترانس با ۳۳ پله OLTC طول قوس را تنظیم کرده و با شارژ پیوسته آهن اسفنجی از سقف در پوشش سرباره پفکی، مذاب یکنواخت ۱۶۰۰°C آماده ریخته‌گری CCM می‌شود.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_min_1",
      scope = ExamQuestionScope(ExamSector.MINING, ExamDivision.SAGHAND_MINE),
      difficulty = ExamDifficulty.OPERATOR,
      kksOrCode = "10ENA10AC001",
      question = "در سنگ‌شکن ژیراتوری معدن چادرملو، پیش‌نیازهای روغن روانکاری قبل از استارت موتور ۶۰۰–۷۵۰ کیلوواتی و واکنش سیستم هیدروست هنگام ورود قطعه فلزی ناخردشدنی کدام است؟",
      rubricHint = "گرمایش و جریان روغن یاتاقان اکسنتریک و اسپایدر، رله قفل روتور، و افزایش فشار جک هیدروست و بازشدن شیر تخلیه سریع.",
      keyConcepts = listOf("اکسنتریک", "اسپایدر", "هیدروست", "تخلیه سریع", "۶.۶"),
      sampleModelAnswer =
        "پیش از استارت موتور ۶.۶kV، پکیج روغن گردشی یاتاقان اکسنتریک و اسپایدر باید روشن شده و دمای برگشتی روغن و فشار آن تایید شود. هنگام ورود ناگهانی آهن‌پاره (Tramp Iron)، فشار جک هیدروست زیر شفت اصلی به سرعت بالا رفته و سوپاپ تخلیه سریع باز می‌شود تا محور پایین برود و قطعه بدون شکستن شفت عبور کند.",
    ),
    ExamDescriptiveQuestion(
      id = "desc_min_2",
      scope = ExamQuestionScope(ExamSector.MINING, ExamDivision.CONCENTRATE),
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "10ENB10 / 10ENC10",
      question = "چرا حفظ مدار بسته آسیاب‌های SAG/Ball با هیدروسیکلون و کنترل دقیق فاصله درام سپراتورهای مغناطیسی LIMS/WHIMS برای رسیدن به عیار بالای ۶۷٪ آهن کنسانتره حیاتی است؟",
      rubricHint = "آزادسازى دانه‌های مگنتیت تا ابعاد میکرونی، پایش فشار یاتاقان ترانیون، جلوگیری از ورود باطله سیلیس/فسفر و بازیافت آب تیکنر و آپاتیت.",
      keyConcepts = listOf("هیدروسیکلون", "ترانیون", "مگنتیت", "۶۷", "آپاتیت"),
      sampleModelAnswer =
        "در مدار بسته آسیاب‌های SAG/Ball (با پیش‌شرط فشار روغن یاتاقان ترانیون) و هیدروسیکلون، دانه‌های مگنتیت و هماتیت تا اندازه آزادسازی میکرونی خرد می‌شوند. سپس در سپراتورهای LIMS با تنظیم دقیق فاصله وان تا درام و آب شستشو، ذرات مگنتیت از سیلیس و فسفر جدا شده و کنسانتره‌ای با عیار بالای ۶۷٪ به‌دست می‌آید، در حالی که باطله برای بازیابی هماتیت و آپاتیت به WHIMS و فلوتاسیون هدایت و آب در تیکنر بازیابی می‌گردد.",
    ),
  ) +
    examDescPart1() +
    examDescPart2() +
    examDescPart3() +
    examDescPart4() +
    examDescPart5() +
    examDescPart6() +
    examDescPart7() +
    examDescPart8() +
    examDescPart9()

