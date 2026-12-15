package com.example.model

internal fun examDescPart1(): List<ExamDescriptiveQuestion> =
  listOf(
    desc(
      id = "desc_se_01",
      scope = ExamScopes.ELEC_SWGR,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q01 / BRA / BLS-BFE",
      question = "تغذیه‌های اسکید دایورتر دمپر (Diverter Damper Skid) از چه باس‌هایی تأمین می‌گردد؟",
      rubricHint = "سه تغذیه ۲۳۰ ولت AC باس BRA، ۲۳۰ ولت AC تابلو BLS باس BFE و ۴۰۰ ولت AC باس BFE را ذکر کنید.",
      keyConcepts = listOf("BRA", "BLS", "BFE", "230", "400"),
      sampleModelAnswer =
        "اسکید دایورتر دمپر دارای سه مسیر تغذیه است:\n" +
          "۱) تغذیه 230V AC از باس ایمن BRA\n" +
          "۲) تغذیه 230V AC از تابلو BLS واقع در باس BFE\n" +
          "۳) تغذیه قدرت 400V AC از باس BFE.",
      discipline = ExamDiscipline.ELECTRICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_02",
      scope = ExamScopes.ELEC_GEN,
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "SE-Q02 / 12BAC01 / GCB",
      question = "در صورت نیاز به ایزوله کامل کلید GCB، چه فعالیت‌هایی انجام می‌شود و نیاز به ایزوله کدام فیدرها و کلیدها می‌باشد؟",
      rubricHint = "جدول ۱۱ ردیفه ایزولاسیون واحد گازی G12 (12BAC01) شامل کلیدهای ارت Q81/Q82/Q8، بریکر Q0 و سکسیونر Q9 پست، دو تغذیه AC از BLS/BFE، تغذیه ترانس 12SEE و دو تغذیه 220V DC از BUC/BUE و BUD را ذکر کنید.",
      keyConcepts = listOf("12BAC01", "Q81", "Q82", "Q0", "Q9", "BUC", "BUD"),
      sampleModelAnswer =
        "جهت ایزولاسیون کامل کلید GCB واحد گازی ۲ (12BAC01 در G12؛ در G11 کد 11BAC01 و در واحد بخار S1 کد 10BAC01)، ۱۱ فیدر و کلید زیر به‌ترتیب باز و ارت می‌شوند:\n" +
          "• 12BAC01: GENERATOR CIRCUIT BREAKER (GCB) -> OPEN\n" +
          "• 12BAC-Q81: GCB EARTH SWITCH - GENERATOR SIDE (Q81) -> EARTH\n" +
          "• 12BAC-Q82: GCB EARTH SWITCH - GENERATOR SIDE (Q82) -> EARTH\n" +
          "• 12SUBSTATION-Q8: G12 EARTH SWITCH IN SUB STATION (Q8) -> EARTH\n" +
          "• 12SUBSTATION-Q0: G12 CIRCUIT BREAKER IN SUB STATION (Q0) -> OPEN\n" +
          "• 12SUBSTATION-Q9: G12 DISCONNECTOR SWITCH IN SUB STATION (Q9) -> OPEN\n" +
          "• 12BAC01GH001-56.22/F: تغذیه AC شماره ۱ (باس BFE تابلو BLS)\n" +
          "• 12BAC01GH001-56.14/F: تغذیه AC شماره ۲ (باس BFE تابلو BLS)\n" +
          "• 12MKC01GT001/F: OUTGOING TO 12SEE TRANSFORMER (یا 11SEE در G11)\n" +
          "• 12BAC01GH001-1.7/F: تغذیه DC شماره ۱ (220V DC در BUC/BUE)\n" +
          "• 12BAC01GH001-31.9/F: تغذیه DC شماره ۲ (220V DC در BUD).",
      discipline = ExamDiscipline.ELECTRICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_03",
      scope = ExamScopes.ELEC_SWGR,
      difficulty = ExamDifficulty.OPERATOR,
      kksOrCode = "SE-Q03 / BJA-BJB",
      question = "مهم‌ترین تجهیزات باس BJA/BJB واقع در سوئیچگیر بخار را نام ببرید.",
      rubricHint = "تغذیه پمپ‌ها و فن‌های سیستم MAX (تخلیه/خنک‌کاری کمکی واحد بخار) روی باس BJA/BJB است.",
      keyConcepts = listOf("MAX", "پمپ", "فن", "BJA", "BJB"),
      sampleModelAnswer =
        "مهم‌ترین تجهیزات تغذیه‌شونده از باس‌های BJA/BJB واقع در سوئیچگیر واحد بخار شامل پمپ‌ها و فن‌های سیستم MAX است.",
      discipline = ExamDiscipline.ELECTRICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_04",
      scope = ExamScopes.ELEC_SWGR,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q04 / AUX COOLING 24VDC",
      question = "تغذیه ۲۴ ولت DC سیستم AUX COOLING چگونه تأمین می‌شود؟",
      rubricHint = "تبدیل از باس ۲۲۰V DC (BUB/BUC) یا منبع تغذیه رکتیفایر/مبدل DC-DC اختصاصی کنترل ACS از تابلوهای توزیع ۲۴ ولت.",
      keyConcepts = listOf("24", "220", "BUB", "BUC", "مبدل"),
      sampleModelAnswer =
        "تغذیه ۲۴ ولت DC مدار فرمان و شیرهای سیستم AUX COOLING (ACS) از طریق مبدل‌های ریداندنت 220V DC به 24V DC متصل به باس‌های ۲۲۰ ولت DC باتری‌خانه (BUB/BUC) تأمین می‌شود تا در زمان بی‌برقی AC نیز مدار کنترلی و ولوهای اضطراری بدون وقفه عمل کنند.",
      discipline = ExamDiscipline.ELECTRICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_05",
      scope = ExamScopes.ELEC_SWGR,
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "SE-Q05 / BUB-BUC 220VDC",
      question = "در صورت بی‌برق شدن باس‌های ۲۲۰VDC (BUB-BUC) سوئیچگیر بخار، چه جزایری تحت تأثیر قرار می‌گیرند؟",
      rubricHint = "مدارهای حفاظت/فرمان کلیدهای ۶.۶kV و ۴۰۰V، تغذیه ۲۴V DC سیستم کنترل و اینورترهای BRA، روشنایی اضطراری DC و تجهیزات حیاتی DC واحد بخار.",
      keyConcepts = listOf("حفاظت", "اینورتر", "BRA", "۲۴", "روانکاری"),
      sampleModelAnswer =
        "با از دست رفتن باس‌های 220V DC (BUB-BUC) سوئیچگیر بخار، تغذیه ورودی DC اینورترهای باس BRA (مصرف‌کننده‌های حساس ابزاردقیق)، مبدل‌های ۲۴ ولت DC رَک‌های کنترل/MAPCS، بوبین‌های فرمان و تریپ کلیدهای MV/LV، تغذیه مدار پمپ DC اضطراری لوب‌اویل و رله‌های حفاظتی واحد بخار دچار اختلال و بی‌برقی می‌شود.",
      discipline = ExamDiscipline.ELECTRICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_06",
      scope = ExamScopes.ST_ACC,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q06 / ACC / EJECTOR",
      question = "تفاوت مکانیزم خلأگیری توسط اجکتور و فن‌های کندانسور چیست؟ آیا می‌شود در صورت نبود چند فن از اجکتورهای بیشتری استفاده کرد؟",
      rubricHint = "اجکتور تنها گاز غیرقابل تقطیر (هوا) را می‌کشد؛ فن‌ها با کندانس بخار خلأ می‌سازند؛ در نبود فن‌ها، اجکتور هاگینگ فقط بخار را هدر می‌دهد.",
      keyConcepts = listOf("تخلیه هوا", "کندانس", "اجکتور", "هاگینگ", "بخار"),
      sampleModelAnswer =
        "اجکتورها تنها وظیفه تخلیه هوا و گازهای غیرقابل تقطیر موجود در سیستم را بر عهده دارند و زمانی که هوایی در کندانسور نباشد نیازی به اجکتور نیست؛ درحالی‌که فن‌های ACC با چگالیدن (کندانس) بخار خروجی توربین ایجاد خلأ می‌کنند. در صورتی که فن‌ها به هر دلیلی قادر به تأمین خلأ مورد نیاز نباشند، استفاده از اجکتور هاگینگ یا اجکتورهای بیشتر تنها باعث هدررفت بخار شده و تأثیر چندانی بر بهبود خلأ ندارد.",
      discipline = ExamDiscipline.MECHANICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_07",
      scope = ExamScopes.HRSG_SAFETY,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q07 / DRIP LEG / STARTUP VENT",
      question = "علت اینکه ولوهای دریپ لگ HP و LP و نیز ولوهای استارت‌آپ HP و LP در فشارهای پایین باز و در فشارهای بالا بسته باشند چیست؟ اگر باز نشوند چه عواقبی دارد؟",
      rubricHint = "استارت‌آپ (HP<4bar, LP<2bar) مانع خلأ درام در شات‌دان می‌شود؛ دریپ لگ (HP<10bar, LP<4bar) کندانس هارپ‌های سوپرهیتر را برای پیشگیری از تنش و خوردگی تخلیه می‌کند.",
      keyConcepts = listOf("4bar", "2bar", "10bar", "خلأ", "هارپ", "خوردگی"),
      sampleModelAnswer =
        "ولوهای استارت‌آپ HP و LP پس از شات‌دان بویلر و افت فشار (HP زیر 4 bar و LP زیر 2 bar) باز می‌شوند تا از ایجاد خلأ در مجموعه درام و خطوط متصل جلوگیری کنند؛ عدم باز شدن آن‌ها و ایجاد خلأ باعث آسیب به تجهیزاتی می‌شود که برای فشار بالای اتمسفر طراحی شده‌اند و تعمیرات را بسیار خطرناک می‌سازد. ولوهای دریپ لگ HP و LP نیز پس از افت فشار (HP زیر 10 bar و LP زیر 4 bar) باز شده و کندانس‌های تشکیل‌شده در هارپ‌های سوپرهیتر را تخلیه می‌کنند؛ در صورت تخلیه نشدن، هارپ‌ها دچار تنش حرارتی و خوردگی می‌شوند.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_08",
      scope = ExamScopes.ST_ACC,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q08 / CONDENSER PRESSURE",
      question = "فشار کندانسور چه تأثیری بر روی توان تولیدی واحد بخار دارد و علت اینکه فشار بالای کندانسور به‌عنوان حفاظت برای توربین محسوب می‌شود چیست؟",
      rubricHint = "طبق چرخه رانکین کاهش فشار کندانسور توان را بالا می‌برد؛ فشار بالا باعث کاهش سرعت بخار، تغییر زاویه برخورد و سایش نوک پره‌های ردیف آخر، جریان گردابی و تشکیل کندانس و خوردگی می‌شود.",
      keyConcepts = listOf("رانکین", "سرعت", "زاویه", "گردابی", "خوردگی"),
      sampleModelAnswer =
        "طبق چرخه ترمودینامیکی رانکین هرچه فشار کندانسور کمتر باشد توان تولیدی توربین بخار بیشتر می‌شود، زیرا سرعت فلوی بخار عبوری از پره‌ها افزایش یافته و کار مکانیکی بیشتری تولید می‌کند. با افزایش فشار کندانسور، سرعت بخار کم شده و زاویه برخورد با پره‌های متحرک ردیف‌های آخر نامناسب می‌شود که موجب خوردگی نوک پره‌ها و پیدایش جریان گردابی و افزایش دما می‌گردد؛ همچنین ممکن است بخار پیش از خروج در ردیف آخر تبدیل به کندانس شود و ضربه و فرسایش شدید بزند.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_09",
      scope = ExamScopes.ST_SGC,
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "SE-Q09 / ST LUBE LEAK",
      question = "در صورت بروز نشتی در سیستم روغن روانکاری واحد بخار در زمان در سرویس بودن واحد، چه اقدامی می‌بایست انجام داد؟",
      rubricHint = "تفکیک محل نشتی قبل/بعد هدر مشترک، تریپ واحد در نشتی شدید، استارت فوری پمپ DC، ایزوله پمپ‌های AC، استارت جکینگ در 500 rpm، چک ولو ترنینگ‌گیر در 2 Hz و ادامه برنینگ‌گیر تا حد ایمن تانک.",
      keyConcepts = listOf("تریپ", "DC", "500 rpm", "Jacking", "2Hz", "ترنینگ"),
      sampleModelAnswer =
        "اگر نشتی کم باشد تا حضور تعمیرات سیستم توسط اپراتور پایش می‌شود. اگر نشتی شدید باشد:\n" +
          "۱) بین هدر دیسشارژ پمپ‌های اصلی تا ولو دستی هدر مشترک: واحد تریپ شود، بلافاصله پمپ DC استارت و ولو ایزوله هدر مشترک بسته گردد، سپس پمپ‌های اصلی و کمکی ایزوله شوند.\n" +
          "۲) بعد از هدر مشترک یا در مسیر برگشت: واحد تریپ، پمپ DC استارت و پمپ‌های اصلی/کمکی ایزوله شوند.\n" +
          "در هر دو حالت حین کاهش دور، در 500 rpm پمپ Jacking استارت شود و در 2 Hz از بسته بودن ولو ترنینگ‌گیر از اتاق فرمان اطمینان حاصل گردد. با صفر شدن دور، شفت با برنینگ‌گیر چرخانده شود و تا زمان کاهش نیافتن بحرانی سطح تانک، پمپ DC و جکینگ در مدار بمانند؛ در غیر این صورت جکینگ تریپ و واحد Standstill می‌شود.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_10",
      scope = ExamScopes.ST_BYPASS,
      difficulty = ExamDifficulty.OPERATOR,
      kksOrCode = "SE-Q10 / TG / SEAL STEAM",
      question = "چرا در زمان خلأگیری، توربین بخار باید در وضعیت Turning Gear (T.G) باشد؟",
      rubricHint = "بخار آب‌بند (Seal Steam) داغ است و در صورت ساکن بودن شفت باعث گرم‌شدن غیرهمگن و خمش حرارتی روتور می‌شود.",
      keyConcepts = listOf("seal", "غیرهمگن", "شفت", "TG"),
      sampleModelAnswer =
        "به‌دلیل ورود بخار داغ به توربین از طریق سیستم آب‌بند (Seal Steam) حین خلأگیری، در صورت توقف شفت احتمال گرم‌شدن غیرهمگن و تاب‌برداشتن (خمش حرارتی) شفت وجود دارد؛ لذا لازم است توربین پیش از در مدار قرار گرفتن سیستم سیل در وضعیت چرخش آرام (TG) قرار گیرد.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_11",
      scope = ExamScopes.ST_BYPASS,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q11 / WINDAGE",
      question = "پدیده ویندیج (Windage) چیست و چه پیامدی دارد؟",
      rubricHint = "در اثر کمبود فلوی بخار و خلأ نامناسب، بخار در پره‌های انتهای LP می‌چرخد و سبب افزایش دما و ارتعاش پره ردیف آخر می‌شود.",
      keyConcepts = listOf("فلو", "خلا", "چرخش", "دما", "ویبره"),
      sampleModelAnswer =
        "در اثر عدم وجود فلوی کافی بخار و همچنین خلأ نامناسب کندانسور، بخار از ردیف آخر پره‌های توربین بخار تخلیه نمی‌شود و بین این پره‌ها می‌چرخد؛ پیامد آن افزایش شدید دما (داغ‌شدن پره‌های انتهایی LP) و افزایش ویبره ردیف آخر توربین است.",
      discipline = ExamDiscipline.MECHANICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_12",
      scope = ExamScopes.ST_BYPASS,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q12 / HP BYPASS ASA",
      question = "فلسفه وجود مد ASA در سیستم HP BYPASS چیست و چرا این مد در سیستم LP BYPASS وجود ندارد؟",
      rubricHint = "فشار و دمای بالای بخار HP نیازمند گرم‌کردن تدریجی خطوط و کاهش نوسان سطح درام و تنش حرارتی است؛ در LP فشار و دما پایین‌تر است.",
      keyConcepts = listOf("فشار", "دمای", "آرامی", "درام", "تنش"),
      sampleModelAnswer =
        "چون فشار و دمای بخار HP بالاست، وجود مد ASA (گام‌به‌گام/گرم‌کن خودکار) موجب می‌شود خطوط به آرامی گرم شوند و نوسانات سطح درام‌ها و تنش‌های مکانیکی و حرارتی کاهش یابد؛ در سیستم LP فشار و دما به‌مراتب پایین‌تر است و نیازی به مد ASA نیست.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_13",
      scope = ExamScopes.ST_BYPASS,
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "SE-Q13 / LP HOOD SPRAY",
      question = "دمای پره‌های انتهای LP توربین بخار به چه دلیل می‌تواند بالا برود و در این صورت رفتار حفاظت HOOD SPRAY و LP EXHAUST TEMP به چه صورت می‌باشد؟",
      rubricHint = "بهره‌برداری در بار کم/صفر با خلأ بالا یا کاهش فلوی بخار؛ Texh>90 یا Tincas>140 هشدار و شروع Hood Spray؛ 2oo3 از MAC10CT171A/B/C >= 110°C یا MAC10CT111A > 230°C تریپ.",
      keyConcepts = listOf("90", "140", "110", "230", "2oo3", "MAC10CT171", "MAC10CT111A"),
      sampleModelAnswer =
        "علل افزایش دمای پره‌های انتهای LP:\n" +
          "الف) بهره‌برداری با بار کم به‌خصوص بار صفر همراه با خلأ کندانسور بالا\n" +
          "ب) بالا رفتن دمای پره‌های LP به‌دلیل کاهش فلوی بخار.\n" +
          "رفتار حفاظتی:\n" +
          "• Texhaust > 90°C یا دمای LP inner casing > 140°C: صدور Warning و استارت Hood Spray.\n" +
          "• منطق 2oo3 سوئیچ‌های دمای خروجی (MAC10CT171A/B/C) ≥ 110°C یا دمای پوسته (MAC10CT111A) > 230°C: صدور Trip توربین بخار.",
      discipline = ExamDiscipline.INSTRUMENTATION,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_14",
      scope = ExamScopes.ST_SGC,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q14 / HP WET STEAM",
      question = "حفاظت HP WET STEAM توربین بخار به چه دلیل در نظر گرفته شده، مکانیزم عملکرد (لاجیک) آن چگونه است و تحت چه شرایطی منجر به تریپ می‌گردد؟",
      rubricHint = "در Cold Start بخار در برخورد با شفت سرد خنک می‌شود؛ Setpoint = Tsat متناظر فشار ورودی LP؛ ΔT<20°C آلارم؛ ΔT<10°C تریپ (۲۴۰-۲۷۰۰rpm پس از ۳۰۰s و >۲۷۰۰rpm پس از ۵s).",
      keyConcepts = listOf("اشباع", "20", "10", "300", "2700", "5 ثانیه"),
      sampleModelAnswer =
        "در استارت سرد (Cold) به‌علت سرد بودن شفت، با برخورد بخار دمای آن کاهش یافته و خطر مرطوب‌شدن بخار وجود دارد. لاجیک دمای اشباع متناظر با فشار بخار ورودی به LP (LP ADM STEAM TEMP) را به‌عنوان SET POINT می‌گیرد و با دمای خروجی HP مقایسه می‌کند:\n" +
          "• اگر اختلاف دما به زیر 20°C برسد: آلارم صادر می‌شود.\n" +
          "• اگر اختلاف دما به زیر 10°C برسد: در دور 240 تا 2700 rpm پس از 300 ثانیه، و در دور بالای 2700 rpm پس از 5 ثانیه توربین تریپ می‌کند.",
      discipline = ExamDiscipline.INSTRUMENTATION,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_15",
      scope = ExamScopes.ST_SGC,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q15 / SGC Z5 & X2",
      question = "معیار Z5 و X2 توربین بخار چیست و شرایط پاس شدن این معیارها کدام است؟",
      rubricHint = "Z5 مربوط به میزان سوپرهیت بخار LP پیش از ایزولاتور (> Tsat + 15°C) و X2 گام اولیه آماده شدن سیستم‌های کمکی/روانکاری و تایید استارت SGC توربین بخار است.",
      keyConcepts = listOf("Z5", "X2", "LP", "سوپرهیت", "SGC"),
      sampleModelAnswer =
        "معیار Z5 در لاجیک استارت توربین بخار مربوط به اطمینان از سوپرهیت بودن بخار LP (دمای بخار بالای دمای اشباع متناظر فشار به‌اندازه حاشیه ایمن، حدود +15°C) پیش از ورود به توربین است تا بخار مرطوب به پره‌ها آسیب نزند. معیار X2 نیز گام گذر در SGC پس از استقرار وضعیت روغن روانکاری، ترنینگ‌گیر، خلأ/آب‌بند اولیه و تایید شرایط پیش‌نیاز بازشدن مسیرهای تخلیه و آماده‌سازی استارت می‌باشد.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_16",
      scope = ExamScopes.ST_SGC,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q16 / SGC Z3 & X10",
      question = "معیار Z3 و X10 توربین بخار به چه دلیل تعریف شده و شرایط پاس شدن این معیارها چیست؟",
      rubricHint = "Z3 اطمینان از سوپرهیت بودن بخار HP (+30°C بالای Tsat) و X10 گذر مراحل همگام‌سازی/بارگیری ایمن پس از رسیدن به دور نامی و تایید شرایط حرارتی/مکانیکی است.",
      keyConcepts = listOf("Z3", "X10", "HP", "اشباع", "SGC"),
      sampleModelAnswer =
        "معیار Z3 برای محافظت توربین HP در برابر تنش حرارتی و رطوبت طراحی شده و بررسی می‌کند دمای بخار HP حداقل به‌اندازه حاشیه مجاز (حدود +30°C) بالاتر از دمای اشباع و منطبق با نیاز TSE باشد. معیار X10 نیز در گام‌های میانی تا انتهایی SGC توربین بخار، تکمیل آماده‌سازی درین‌ها، پایداری دور/فشار و تایید پیش‌شرط‌های لازم برای مرحله بعدی استارت یا بارگیری را کنترل می‌کند.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_17",
      scope = ExamScopes.HRSG_SAFETY,
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "SE-Q17 / HRSG-2 HARP",
      question = "در بازدید ۵۱۰۰۰ واحد گازی شماره ۲ آسیب‌دیدگی کدام یک از هارپ‌های بویلر ۲ مشخص گردید و دلیل آسیب‌دیدگی این هارپ‌ها چه بود؟",
      rubricHint = "آسیب‌دیدگی در هارپ‌های قسمت گرم/سوپرهیتر یا HP بویلر ۲ به‌دلیل تنش‌های حرارتی ناشی از تخلیه ناقص کندانس، نوسان دمای دود و کارکرد در شرایط گرم‌شدن نامتقارن.",
      keyConcepts = listOf("هارپ", "سوپرهیتر", "کندانس", "تنش", "۵۱۰۰۰"),
      sampleModelAnswer =
        "در بازدید ۵۱۰۰۰ ساعته واحد گازی ۲، تیوب‌های هارپ بخش سوپرهیتر فشارقوی (HP Superheater نزدیک ورودی گاز داغ بویلر ۲) دچار تغییر شکل و آسیب ناشی از تنش حرارتی بودند. علت اصلی آن ماندن یا تخلیه ناقص کندانس در دریپ لگ‌ها هنگام تغییر حالت‌ها و شوک حرارتی بین سطح سرد کندانس‌دار و جریان داغ اگزوز هنگام استارت و کار با دایورتر است.",
      discipline = ExamDiscipline.MECHANICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_18",
      scope = ExamScopes.IC_GOV,
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "SE-Q18 / MAX SYSTEM LOGIC",
      question = "در تریپ اخیر واحد بخار و بای‌پس از سیستم MAX، دلیل تریپ سیستم MAX چه بود و پس از بررسی گروه ابزاردقیق چه تغییری جهت جلوگیری از موارد مشابه در لاجیک سیستم MAX اعمال گردید؟",
      rubricHint = "حساسیت تک‌سنسور یا تاخیر/لاجیک فالت پمپ‌ها یا سنسور فشار/جریان در سیستم MAX و اصلاح لاجیک به رأی‌گیری/تایمر و جلوگیری از تریپ کاذب واحد بخار و بای‌پس.",
      keyConcepts = listOf("MAX", "لاجیک", "تایمر", "2oo3", "ابزار دقیق"),
      sampleModelAnswer =
        "تریپ ناخواسته واحد بخار و بای‌پس به‌دلیل صدور خطای لحظه‌ای/تک‌کاناله در مدار حفاظتی پمپ‌ها و ترنسمیترهای سیستم MAX بود که مستقیماً باعث از دست رفتن پرمسیو خنک‌کاری و تریپ می‌شد. پس از بررسی گروه ابزاردقیق، لاجیک سیستم MAX با اصلاح زمان فیلتر/تاخیر، تصحیح شرایط انتقال Standby و ایمن‌سازی رأی‌گیری سیگنال‌ها تغییر یافت و به‌عنوان مصوبه فرایندی در نیروگاه‌های مشابه نیز اعمال گردید.",
      discipline = ExamDiscipline.INSTRUMENTATION,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_19",
      scope = ExamScopes.ELEC_SWGR,
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "SE-Q19 / INVERTER #1 / BRA",
      question = "در صورت قطع کلید خروجی اینورتر شماره یک در واحدهای گازی، بخار و کامان، چه اتفاقی برای ورودی باس BRA می‌افتد؟",
      rubricHint = "نقش Static Bypass Switch / انتقال اتوماتیک روی بای‌پس AC یا اینورتر موازی؛ تفاوت تغذیه باس BRA در گازی، بخار و کامان.",
      keyConcepts = listOf("اینورتر", "BRA", "بای‌پس", "استاتیک سوئیچ", "AC"),
      sampleModelAnswer =
        "با قطع کلید خروجی اینورتر شماره ۱، استاتیک سوئیچ (Static Bypass Switch) به‌طور لحظه‌ای و بدون وقفه تغذیه باس ایمن BRA را به خط Bypass AC (تغذیه‌شده از باس ۴۰۰V) یا شاخه اینورتر موازی/رزرو منتقل می‌کند؛ بنابراین باس BRA در واحدهای گازی، بخار و کامان برق‌دار باقی می‌ماند ولی حالت Redundancy آن از دست رفته و آلارم تغییر منبع روی DCS ظاهر می‌شود (در صورت قطع هم‌زمان مسیر بای‌پس، باس BRA بی‌برق می‌شود).",
      discipline = ExamDiscipline.ELECTRICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_20",
      scope = ExamScopes.ELEC_GEN,
      difficulty = ExamDifficulty.OPERATOR,
      kksOrCode = "SE-Q20 / GEN PIT ISOLATION",
      question = "در صورت نیاز به بازدید از پیت ژنراتور واحد گازی چه تجهیزاتی نیاز به ایزولاسیون دارد و این تجهیزات از چه باسی تغذیه می‌شود؟",
      rubricHint = "جدول ۶ ردیفه شامل دو ولو انکلوژر رَک (12SGJ03AA001/004)، دو L.O.U مربوط به انکلوژر (12SGJ03LOU001/002) و دو فیدر هیتر و لول‌سوئیچ در 12MKA01 (-8.5/F و -1.2/F).",
      keyConcepts = listOf("12SGJ03AA001", "12SGJ03AA004", "LOU", "12MKA01-8.5", "12MKA01-1.2"),
      sampleModelAnswer =
        "جهت ورود ایمن به پیت ژنراتور، ۶ مورد زیر باید ایزوله شوند:\n" +
          "۱) 12SGJ03AA001: ISOLATING VALVE FOR GENERATOR ENCLOSURE RACK #1\n" +
          "۲) 12SGJ03AA004: ISOLATING VALVE FOR GENERATOR ENCLOSURE RACK #2\n" +
          "۳) 12SGJ03LOU001: L.O.U مربوط به Gen.Enclosure\n" +
          "۴) 12SGJ03LOU002: L.O.U مربوط به Gen.Enclosure\n" +
          "۵) 12MKA01-8.5/F: GENERATOR HEATERS\n" +
          "۶) 12MKA01-1.2/F: FEEDER INSTRUMENT (LEVEL SWITCH)\n" +
          "در کنار ایزولاسیون الکتریکی فوق، قطع و قفل تجهیزات آتش‌نشانی CO2/انکلوژر و هیترهای ۴۰۰ ولت ژنراتور (تغذیه‌شده از باس کمکی واحد) و تایید اکسیژن پیت نیز الزامی است.",
      discipline = ExamDiscipline.ELECTRICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_21",
      scope = ExamScopes.HRSG_SAFETY,
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "SE-Q21 / HP DESUPERHEATER",
      question = "دلیل باز و بسته شدن زیاد موتورایز و کنترل ولو آب اسپری دی‌سوپرهیتر HP بویلرها چه بود و جهت رفع این مشکل چه اقدامی انجام گرفت؟",
      rubricHint = "نوسان (Hunting) ناشی از مشکل مکانیکی/اصطکاک استم و پکینگ یا تنظیم PID و لقی اکچویتور؛ بررسی مکانیکی ولو، تعویض/تنظیم پکینگ و گریس‌کاری/تیون کنترلر.",
      keyConcepts = listOf("دی‌سوپرهیتر", "اسپری", "مکانیکی", "پکینگ", "نوسان"),
      sampleModelAnswer =
        "باز و بسته شدن مکرر (Hunting) کنترل ولو و موتورایز آب اسپری دی‌سوپرهیتر HP بویلر به دلیل سفتی/گیرپاج مکانیکی در پکینگ و استم ولو، فرسودگی تریم و ناهماهنگی لوپ کنترلی PID در دبی‌های کم بود که باعث می‌شد با تاخیر پاسخ دهد و پیوسته بین باز و بسته نوسان کند. جهت رفع مشکل، بازبینی مکانیکی و سرویس تریم/پکینگ کنترل ولو، تست کورس و بهینه‌سازی پارامترهای کنترلر و هماهنگی بازشدن موتورایز بالادست انجام گردید.",
      discipline = ExamDiscipline.MECHANICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_22",
      scope = ExamScopes.HRSG_SAFETY,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q22 / HP SAFETY VALVES",
      question = "در صورت افزایش بیش از حد فشار بخار HP بویلر کدام یک از SAFETY ها به ترتیب عمل می‌کنند؟",
      rubricHint = "ابتدا ولو ERV (Electromatic Relief Valve) پیش از رسیدن به فشار سیفتی مکانیکی باز می‌شود؛ سپس به‌ترتیب سیفتی‌های سوپرهیتر (کمترین ست‌پوینت) و پس از آن سیفتی‌های درام HP عمل می‌کنند.",
      keyConcepts = listOf("ERV", "سوپرهیتر", "درام", "ست‌پوینت", "HP"),
      sampleModelAnswer =
        "در افزایش بیش‌ازحد فشار HP بویلر:\n" +
          "۱) پیش از سیفتی‌های فنری، شیر کمکی کنترل‌شونده ERV روی هدر خروجی بخار باز می‌شود تا از عملکرد مکانیکی سیفتی‌ها جلوگیری کند.\n" +
          "۲) اگر فشار همچنان صعود کند، ابتدا سیفتی ولو نصب‌شده روی کلکتور خروجی سوپرهیتر HP (که ست‌پوینت فشار کمتری دارد تا جریان خنک‌کننده داخل تیوب‌های سوپرهیتر برقرار بماند) عمل می‌کند.\n" +
          "۳) در مرحله نهایی با بالا رفتن بیشتر فشار، سیفتی ولوهای روی درام HP به‌ترتیب بر اساس ست‌پوینت خود (پایین‌ترین تا بالاترین) باز می‌شوند.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_23",
      scope = ExamScopes.ST_ACC,
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "SE-Q23 / MAIN CONDENSATE O2",
      question = "دلیل افزایش اخیر اکسیژن خط MAIN CONDENSATE بخار قبل از CPP چه بود؟",
      rubricHint = "نفوذ هوا (Air In-leakage) از فلنج‌ها، گلندهای تحت خلأ، آب‌بند پمپ‌های CEP یا ولوهای مسیر خلأ ACC به داخل کندانسور و افزایش اکسیژن محلول پیش از دی‌ائراتور.",
      keyConcepts = listOf("نفوذ هوا", "خلأ", "CEP", "اکسیژن", "کندانس"),
      sampleModelAnswer =
        "افزایش اکسیژن محلول (DO) در خط Main Condensate پیش از واحد تصفیه CPP ناشی از نفوذ هوا (Air In-leakage) به بخش‌های تحت خلأ شامل منیفولدهای کندانسور هوایی ACC، گلند آب‌بند مکانیکی پمپ CEP در حال کار یا آب‌بند شیرهای مسیر خلأ و درین‌ها است که باعث حل شدن اکسیژن در کندانس پیش از رسیدن به دی‌ائراتور می‌شود.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_24",
      scope = ExamScopes.ST_SGC,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q24 / STEP 53 SHUTDOWN",
      question = "به چه دلیل در استپ ۵۳ از مراحل SHUT DOWN توربین بخار، بعد از بسته شدن کنترل ولو، استاپ ولو به مدت ۶۰ ثانیه باز می‌ماند؟",
      rubricHint = "اطمینان از نشست کامل کنترل ولو، عدم عبور بخار و نشتی به توربین و بررسی عدم افزایش دور/توان (برخلاف خطر Overspeed) قبل از ایزولاسیون کامل توسط استاپ ولو ESV.",
      keyConcepts = listOf("نشست", "کنترل ولو", "۶۰ ثانیه", "نشتی", "Overspeed"),
      sampleModelAnswer =
        "در استپ ۵۳ خاموش‌سازی عادی توربین بخار، پس از بسته‌شدن کامل کنترل ولوها (CV)، استاپ ولوها (ESV) به‌مدت ۶۰ ثانیه باز نگه داشته می‌شوند تا اپراتور و سیستم کنترل مطمئن شوند کنترل ولوها کاملاً آب‌بند (Tight Shut-off) شده‌اند، بخار از آن عبور نمی‌کند و توربین دچار افزایش دور یا تولید توان ناخواسته (Overspeed در لحظه بازشدن بریکر) نمی‌گردد.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_25",
      scope = ExamScopes.ST_ACC,
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "SE-Q25 / ACC FAN VIBRATION",
      question = "عملیاتی که جهت کاهش ویبره فن‌های ACC انجام گردید را بیان کنید.",
      rubricHint = "هم‌راستاسازی (Alignment) شفت کامپوزیت، چک گشتاور پیچ‌ها و کلمپ بلیدها، بالانس دینامیکی پره‌ها و تنظیم زاویه گام (Pitch Angle) یکنواخت پره‌ها و بازبینی یاتاقان گیربکس.",
      keyConcepts = listOf("الاینمنت", "بالانس", "زاویه پره", "گیربکس", "بلید"),
      sampleModelAnswer =
        "برای کاهش ویبره فن‌های ACC، مجموعه‌ای از اقدامات مکانیکی شامل چک لقی و یاتاقان‌های گیربکس و الکتروموتور، هم‌محوری (Alignment) دقیق کوپلینگ و شفت انتقال، همسان‌سازی زاویه گام (Blade Pitch) تمام پره‌ها، بازرسی ترک یا لق‌بودن کلمپ روتور و در نهایت بالانس استاتیک و دینامیک پروانه انجام گرفت.",
      discipline = ExamDiscipline.MECHANICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_26",
      scope = ExamScopes.ST_SGC,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q26 / ADMISSION MODE",
      question = "مد کنترلی Admission توربین بخار را توضیح داده و در چه زمانی فعال می‌گردد؟",
      rubricHint = "کنترل ورود اولیه بخار پس از رسیدن به دور سنکرون و بارگیری اولیه تا قبل از تحویل کامل فشار به کنترلر HP Pressure (در گذر از بار پایین به محدوده اسلایدینگ).",
      keyConcepts = listOf("Admission", "کنترل ولو", "بارگیری", "فشار", "سنکرون"),
      sampleModelAnswer =
        "مد Admission (پذیرش بخار) کنترل تدریجی بازشدن شیرهای کنترل LP/HP بر اساس ست‌پوینت ورودی و نرخ مجاز TSE پس از رسیدن به دور نامی ۳۰۰۰ rpm و اتصال به شبکه است تا در بارهای پایین و هنگام تثبیت مسیر بای‌پس، بخار تولیدی بویلر به‌تدریج به داخل توربین هدایت شود.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_27",
      scope = ExamScopes.ST_SGC,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q27 / HP PRESSURE MODES",
      question = "مدهای کنترلی HP Pressure توربین بخار را توضیح داده و در چه زمانی فعال می‌گردند؟",
      rubricHint = "دو مد Pressure Limit (محدودکننده حداقل فشار تا افت ناشی از بازشدن زیاد ولو کنترل رخ ندهد) و Initial Pressure Control (ثابت نگه‌داشتن فشار هدر با تغییر پله‌ای ولو کنترل در زمان کار یک بویلر یا فشار ثابت).",
      keyConcepts = listOf("Limit", "Initial", "فشار", "کنترل ولو", "درام"),
      sampleModelAnswer =
        "مدهای کنترلی HP Pressure شامل موارد زیر است:\n" +
          "۱) Limit Pressure Mode: در حالت‌های گذرا فعال می‌شود تا اگر فشار بخار زنده از آستانه حداقل پایین‌تر افتاد، از بازشدن بیشتر کنترل ولو جلوگیری و فشار دیگ را حفظ کند.\n" +
          "۲) Initial Pressure Mode (فشار اولیه ثابت): در زمان بالا بردن بار، تک‌بویلر بودن یا زمانی که فشار به حد نامی رسیده ولی هنوز در مد Sliding نیست فعال شده و با تنظیم پوزیشن کنترل ولو، فشار HP را روی ست‌پوینت ثابت نگه می‌دارد.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_28",
      scope = ExamScopes.ST_SGC,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q28 / NATURAL SLIDING",
      question = "مد کنترلی Natural Sliding Pressure توربین بخار را توضیح داده و در چه زمانی فعال می‌گردد؟",
      rubricHint = "باز شدن کامل کنترل ولوهای HP (کاهش تلفات خفگی Throttling) و کنترل توان تولیدی بر اساس فشار طبیعی بخار بویلرها پس از عبور از فاز فشار اولیه و استقرار بلوک در بار بالا.",
      keyConcepts = listOf("باز کامل", "Throttling", "فشار متغیر", "بویلر", "راندمان"),
      sampleModelAnswer =
        "در مد Natural Sliding Pressure (فشار لغزنده طبیعی)، شیرهای کنترل HP توربین بخار کاملاً باز (حدود ۹۵ تا ۱۰۰ درصد) می‌شوند تا تلفات افت فشار ناشی از خفگی (Throttling Loss) حذف گردد و فشار بخار به‌صورت طبیعی متناسب با نرخ تولید حرارت اگزوز توربین‌های گاز و بار بویلر تغییر کند. این مد پس از اتمام بارگیری اولیه و بسته‌شدن کامل بای‌پس‌های HP/LP در بارهای متوسط و بالا فعال می‌شود.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_29",
      scope = ExamScopes.GT_FUEL,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q29 / GAS -> FO",
      question = "مراحل چنج سوخت از گاز به گازوئیل و چک‌هایی که مهندس شیفت در این زمان باید انجام دهد را بیان کنید.",
      rubricHint = "بار مجاز زیر بار پایه (~۸۰-۱۲۰ MW)، پرمسیو پمپ Forwarding و MBN، هواگیری و فشار/دما < ۵۵°C، تعویض مد احتراق Premix به Diffusion، استارت پمپ اسکرو، پایش ترموکوپل اگزوز و افت بار بخار.",
      keyConcepts = listOf("Diffusion", "Forwarding", "MBN", "۵۵", "پایش اگزوز"),
      sampleModelAnswer =
        "مراحل و چک‌های مهندس شیفت در چنج سوخت گاز به گازوئیل:\n" +
          "۱) کاهش بار واحد به زیر Base Load مطابق بازه مجاز دستورالعمل و تغییر مد به Diffusion.\n" +
          "۲) اطمینان از در مدار بودن پمپ‌های Forwarding با فشار کافی، سلامت فیلترها، دمای مجاز (<55°C) و هواگیری مسیر پمپ MBN.\n" +
          "۳) شروع فرآیند FCO؛ بازشدن مدار برگشت و رفت گازوئیل و پرشدن رینگ برنرها.\n" +
          "۴) پایش لحظه‌ای ترموکوپل‌های اگزوز برای عدم ایجاد Spread دمایی، چک فشار خط گازوئیل، عدم نشتی از فلنج‌ها و هم‌زمانی کاهش تولید بخار HRSG.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_30",
      scope = ExamScopes.GT_FUEL,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q30 / FO -> GAS",
      question = "مراحل چنج سوخت از گازوئیل به گاز و چک‌هایی که مهندس شیفت در این زمان باید انجام دهد را بیان کنید.",
      rubricHint = "بررسی فشار و کیفیت ایستگاه گاز (>16.5-20 bar)، پرج و آماده‌سازی مسیر پایلوت و پریمیکس، انتقال سوخت به گاز روی بار کنترل‌شده، پرج فوری لاین‌های گازوئیل برای جلوگیری از کک‌شدن نازل و بررسی Spread.",
      keyConcepts = listOf("ایستگاه گاز", "Premix", "پرج", "کک", "Spread"),
      sampleModelAnswer =
        "مراحل و چک‌های مهندس شیفت در چنج سوخت گازوئیل به گاز:\n" +
          "۱) اطمینان از فشار نرمال اسکید گاز خارجی، سلامت دابلکس فیلترها و وضعیت شیرهای پایلوت/دیفیوژن.\n" +
          "۲) حفظ واحد در بازه بار مجاز چنج سوخت و اجرای فرمان تعویض به گاز.\n" +
          "۳) بلافاصله پس از انتقال به گاز، پایش اجرای کامل پرج خطوط گازوئیل (Water/Air Purge) جهت جلوگیری از کک‌گرفتگی نازل‌های مشعل.\n" +
          "۴) پایش پایداری شعله، ورود ایمن به مد Premix در بارهای بالاتر و کنترل اختلاف دمای ترموکوپل‌های اگزوز.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_31",
      scope = ExamScopes.GT_AIR,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q31 / GT GAS START",
      question = "مراحل استارت واحد گازی با سوخت گاز و چک‌هایی که مهندس شیفت در این زمان باید انجام دهد را بیان کنید.",
      rubricHint = "پیش‌نیازها (لوب اویل/جکینگ/TG/هیدرولیک ۱۶۰ بار/CCW/فشار گاز)، دستور SFC برای چرخش و پرج، جرقه‌زنی در دور ~700 rpm، شتاب‌گیری و بسته‌شدن Blow-Off در 2280 و 2940 rpm، رسیدن به FSNL 3000 rpm و سنکرون.",
      keyConcepts = listOf("SFC", "700", "2280", "2940", "FSNL", "سنکرون"),
      sampleModelAnswer =
        "چک‌های پیش‌استارت و مراحل راه‌اندازی با سوخت گاز:\n" +
          "۱) تایید سطح و دمای تانک لوب‌اویل (>۱۰°C)، تست Pre-Start پمپ DC، تایید هیدرولیک ۱۶۰ bar، CCW، هوای ابزاردقیق و فشار اسکید گاز.\n" +
          "۲) فرمان استارت، ورود SFC و رسیدن به دور پرج برای تخلیه کامل گازهای باقیمانده.\n" +
          "۳) جرقه‌زنی (Ignition) و تایید افزایش یکنواخت دمای اگزوز و رویت شعله.\n" +
          "۴) شتاب‌گیری: خروج جکینگ (~800 rpm)، خروج SFC، بسته‌شدن بلوآف طبقه ۱۰ (~2280 rpm) و طبقه ۵ (~2940 rpm).\n" +
          "۵) تثبیت در دور ۳۰۰۰ rpm (FSNL)، تحریک ژنراتور، برآورده‌شدن ۵ شرط سنکرون و اتصال کلید GCB.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_32",
      scope = ExamScopes.GT_FUEL,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q32 / GT FO START",
      question = "مراحل استارت واحد گازی با سوخت گازوئیل و چک‌هایی که مهندس شیفت در این زمان باید انجام دهد را بیان کنید.",
      rubricHint = "علاوه بر چک‌های استارت گاز، هواگیری کامل پمپ‌های Forwarding و اسکرو ۲۰۰kW (MBN)، دمای <55°C، چک اوریفیس و رینگ، پرکردن خط رفت/برگشت، جرقه‌زنی در شعله Diffusion، کنترل فشار برگشت AA032 و پرج نکردن ناصحیح.",
      keyConcepts = listOf("Forwarding", "MBN", "AA032", "هواگیری", "Diffusion"),
      sampleModelAnswer =
        "در استارت واحد گازی با گازوئیل، مهندس شیفت علاوه بر تمام پیش‌نیازهای استارت گازی (لوب‌اویل، ۱۶۰ bar، CCW، SFC و بلوآف) باید موارد اختصاصی زیر را چک کند:\n" +
          "۱) در مدار بودن پمپ‌های Forwarding، تایید دلتاپی استرینرها، دمای ایمن سوخت (<۵۵°C) و هواگیری مدار پمپ اسکرو MBN.\n" +
          "۲) کنترل شیر سه‌راهه سوخت، فشار رفت و وضعیت شیر کنترل برگشت (AA032) و نبود نشتی از شیلنگ‌ها و چمبرها.\n" +
          "۳) حین جرقه‌زنی، نظارت دقیق بر بالا رفتن همگن دمای تمام ترموکوپل‌های اگزوز و عدم گرفتگی نازل یا دود غیرعادی.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_33",
      scope = ExamScopes.HRSG_PURGE,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q33 / HRSG WARM START",
      question = "در چه شرایطی استارت بویلر Warm می‌باشد؟ مراحل استارت دستی شامل سطح درام‌ها، درصد دایورتر دمپر و چک‌هایی که مهندس شیفت قبل از استارت باید انجام دهد را بیان کنید.",
      rubricHint = "شرایط بویلر گرم بین Cold و Hot (سطح فشار/دمای درام HP میان‌بازه، معمولاً 10-40 bar یا >150-250°C؛ تنظیم سطوح درام حدود -400mm LP و -500/-700 HP، پرج ۵ دقیقه، بازشدن گام‌به‌گام دایورتر بر اساس گرادیان درام/TSE، چک سیل ایر و HPU).",
      keyConcepts = listOf("Warm", "سطح درام", "دایورتر", "سیل ایر", "گرادیان"),
      sampleModelAnswer =
        "استارت Warm زمانی است که بویلر از سرویس قبلی هنوز حرارت و فشار باقیمانده میانی دارد (نه سرد زیر ۱۰ bar/۱۵۰°C و نه کامل داغ در فشار اسمی).\n" +
          "چک‌های پیش‌استارت مهندس شیفت و مراحل دستی:\n" +
          "۱) تایید سطوح ایمن اولیه درام‌ها (D/A در حدود +650mm، LP حدود -400mm و HP زیر نرمال حدود -500 تا -700mm برای جبران Swell).\n" +
          "۲) اطمینان از سلامت سیستم HPU دایورتر، سیل ایر فن‌ها، گیوتین دمپر باز، هوای ابزاردقیق QFB10FP902 (>4.5 bar) و بسته بودن بلوآف/بای‌پس‌های ناصحیح.\n" +
          "۳) اجرای پرج ۵ دقیقه‌ای بویلر، بازکردن تدریجی دایورتر دمپر در درصدهای پایین (۱۰٪–۳۰٪) متناسب با گرادیان دمای درام HP و نیاز TSE، و کنترل پیوسته درین‌های سوپرهیتر.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_34",
      scope = ExamScopes.HRSG_PURGE,
      difficulty = ExamDifficulty.ENGINEERING,
      kksOrCode = "SE-Q34 / HRSG COLD START",
      question = "در چه شرایطی استارت بویلر Cold می‌باشد؟ مراحل استارت دستی شامل سطح درام‌ها، درصد دایورتر دمپر و چک‌هایی که مهندس شیفت قبل از استارت باید انجام دهد را بیان کنید.",
      rubricHint = "فشار درام <10 bar و دما ≤250°C؛ تنظیم دقیق LP=-400mm، HP=-700mm، D/A=+650mm؛ اجرای Cold Purge (8 تا 10 دقیقه در دود <150°C)؛ بازکردن پله‌ای دایورتر با کنترل گرادیان دما و درین‌های MAL/دریپ لگ و ونت درام تا فشار 2 bar.",
      keyConcepts = listOf("10 bar", "250", "LP=-400", "HP=-700", "Cold Purge", "دایورتر"),
      sampleModelAnswer =
        "استارت Cold زمانی است که فشار درام < 10 bar و دما ≤ 250°C باشد.\n" +
          "مراحل و چک‌های مهندس شیفت:\n" +
          "۱) پرکردن درام‌ها و تنظیم سطوح استارت: LP=-400mm، HP=-700mm و D/A=+650mm (جهت جلوگیری از سرریز ناشی از Swell).\n" +
          "۲) تایید در مدار بودن یک پمپ BFWP، سلامت HPU دایورتر دمپر، سیل ایر فن‌ها، ونت درام‌ها، دریپ لگ‌ها (باز در فشار پایین) و استارت‌آپ ولوها.\n" +
          "۳) اجرای پرج سرد (Cold Purge) به‌مدت ۸ تا ۱۰ دقیقه با دمای اگزوز < 150°C.\n" +
          "۴) بازکردن گام‌به‌گام دایورتر دمپر (حدود ۱۰–۱۵٪ اولیه) با پایش دقیق نرخ گرمایش درام (< مجاز حرارتی)، بستن ونت‌های درام در فشار ~2 bar، بسته‌شدن خودکار استارت‌آپ و دریپ لگ‌ها با صعود فشار، و برقراری بای‌پس HP/LP.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_35",
      scope = ExamScopes.GT_FUEL,
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "SE-Q35 / G11 (11) EXHAUST TC",
      question = "دلیل افزایش دمای تعدادی از ترموکوپل‌های خروجی اگزوز واحد یک گازی (G11) در هنگام گازوئیل‌سوز شدن واحد چیست؟",
      rubricHint = "گرفتگی جزئی یا عدم اتمیزاسیون یکنواخت تعدادی از نازل‌ها/لانس‌های گازوئیل در رینگ، عدم تقارن دبی بین مشعل‌ها (اختلاف فشار یا اوریفیس) یا رسوب کک در نازل سوخت مایع.",
      keyConcepts = listOf("نازل", "اتمیزاسیون", "گرفتگی", "کک", "مشعل"),
      sampleModelAnswer =
        "افزایش موضعی دمای تعدادی از ترموکوپل‌های اگزوز (Hot Spot / Spread) حین سوخت گازوئیل ناشی از گرفتگی جزئی یا کک‌زدگی تعدادی از نازل‌های سوخت مایع، خرابی یا سایش سرلانس و افت کیفیت اتمیزاسیون (پودرشدن) گازوئیل در چند مشعل خاص، یا ناهماهنگی دبی در رینگ توزیع بین دو سمت چمبر است.",
      discipline = ExamDiscipline.MECHANICAL,
      isShiftEngineer = true,
    ),
    desc(
      id = "desc_se_36",
      scope = ExamScopes.GT_AIR,
      difficulty = ExamDifficulty.TROUBLESHOOTING,
      kksOrCode = "SE-Q36 / G12 (12) OVERHAUL MW",
      question = "پس از بازدید اخیر واحد دو گازی (G12)، اختلاف فاحشی بین مگاوات تولیدی این واحد و واحد یک (G11) به وجود آمده است؛ این اختلاف حداکثر چه مقدار می‌باشد و به چه دلیلی رخ داده است؟",
      rubricHint = "بازه اختلاف حدود ۱۰ تا ۱۵+ مگاوات (بهبود راندمان واحد اورهال‌شده)؛ علت: تمیزکاری/تعویض پره‌های کمپرسور و داغی توربین، بازیابی کلیرانس آب‌بندها، کالیبراسیون IGV و نبود افت فشار فیلترها پس از تعمیرات اساسی.",
      keyConcepts = listOf("راندمان", "کلیرانس", "کمپرسور", "IGV", "فیلتر"),
      sampleModelAnswer =
        "پس از تعمیرات اساسی/بازدید واحد ۲ گازی، توان تولیدی آن بین حدود ۱۰ تا ۱۵ مگاوات (بسته به دمای محیط) از واحد ۱ بیشتر شده است؛ زیرا در بازدید واحد ۲، رسوبات کمپرسور ۱۶ طبقه شسته یا پره‌ها بازسازی شده، لقی نوک پره‌ها (Tip Clearance) و آب‌بندهای توربین اصلاح و به حالت استاندارد برگشته، مسیر احتراق/لانس‌ها تمیز و فیلترهای ورودی هوا و کالیبراسیون زاویه IGV بازتنظیم شده‌اند.",
      discipline = ExamDiscipline.OPERATIONS,
      isShiftEngineer = true,
    ),
  )
