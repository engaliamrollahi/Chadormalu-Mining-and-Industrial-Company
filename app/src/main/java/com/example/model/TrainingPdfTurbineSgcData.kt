package com.example.model

import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan

internal fun buildTurbineSgcPdfCourses(): List<PdfTrainingCourse> =
  listOf(
    PdfTrainingCourse(
      id = "pdf_st_startup_prot",
      title = "دوره ۱۴: استارت‌آپ توربین بخار (SGC 01–35)، مجوز Release، ۴ حفاظت اصلی و Hood Spray (۹۱ صفحه)",
      sourceDocumentTitle = "جزوه SGC Turbine Release (۱۰ص) + برنامه استارت توربین بخار، حفاظت‌ها و LP Hood Spray (۸۱ص)",
      pageCountBadge = "۹۱ صفحه • ۶ درس جامع",
      authorsOrOrigin = "مهندس رضا علیمردانی (پاییز ۱۴۰۴) — استاندارد مپنا / زیمنس زواره و چادرملو",
      overview = "پوشش خط‌به‌خط تمام ۱۳ شرط مجوز SGC Release، مراحل ۱ تا ۳۵ راه‌اندازی توربین بخار در سیستم‌های AMAY/AMAA/AMKC، چهار حفاظت سخت‌افزاری اصلی و کنترل کامل ۹ نازل LP Hood Spray.",
      accentColor = MapnaCyan,
      imageRes = R.drawable.img_eq_steam_acc_1796577654268,
      lessons =
        listOf(
          PdfLessonSection(
            id = "st1_1",
            title = "درس ۱: ۱۳ شرط اصلی مجوز استارت توربین بخار (SGC Turbine Release)",
            summary = "بررسی وضعیت Admission، موقعیت Start-Up Device، عدم تریپ، TSE، ATT و تحریک/سنکرون.",
            keyPoints =
              listOf(
                "۱) ست‌پوینت Admission = 0% (یا S/UP >62% و ESVها باز)، ۲) شیرهای ESV باز یا Startup Device <35%، ۳) عدم تریپ حفاظت (یا S/UP = 0%)، ۴) وضعیت Load Adm SLC = ON و ۵) کنترل تنش TSE در مد NOT OFF.",
                "۶) نبود خطای کنترلر STC، ۷) تغذیه تمام مدارات حفاظت OK، ۸) تست خودکار ATT غیرفعال، ۹) سیستم تحریک Excitation بلاک نشده باشد.",
                "۱۰ و ۱۱) سنکرون خودکار در حال کار یا بلاک نباشد، و ۱۲ و ۱۳) کلیدهای فشارقوی Q01 و Q03 در وضعیت SELECT نشده باشند تا سنکرون بدون تداخل انجام شود.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-SGC",
          ),
          PdfLessonSection(
            id = "st1_2",
            title = "درس ۲: آماده‌سازی بویلر قبل از ESV و گام‌های SGC Steps 01 تا 15",
            summary = "باز بودن ALCM90AA051، گرم‌کردن ۱/۲LBA30AA053، چک روغن و باز شدن ESV در Step 15.",
            keyPoints =
              listOf(
                "قاعده حیاتی پیش‌استارت: شیر درین گرم‌کاری HP یعنی ALCM90AA051 و شیرهای ایزوله بویلر (1/2LBA30AA053) از زمان استارت بویلر باز هستند تا خطوط قبل ESV گرم شوند و دمای بخار ورودی با اختلاف ~۴۰°C زیر حد حفاظت آماده باشد.",
                "گام‌های ۰۱ تا ۱۱: تایید AUX OK، بررسی اتوماتیک SLC شیرهای ESV و CV (ATT)، قراردادن رگولاتور HP روی Limit Pressure، روشن‌کردن درین (10MAL10EE001)، بازکردن درین بین ESV/CV، چک پمپ‌های روغن 10MAV20EC001 (امکان استارت گرم در ۱۲۰–۷۱۰rpm) و خشک‌کن هوای ژنراتور 10MKA05EE001 و تایید X1، Z1 و ΔT < ±30K بدنه.",
                "گام‌های ۱۳ تا ۱۵: تایید گرم‌کاری HP (T_SH > Tsat+30°C به مدت ۶۰s روی 10LBA10EU002) و LP (>Tsat+15°C)، بازکردن درین پیش از ESV (MAL09/10)، رساندن Admission Setpoint >98% و راندن Start-Up Device به >۶۲٪ برای ریست تریپ‌ها و باز شدن کامل ESVها.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-SGC",
          ),
          PdfLessonSection(
            id = "st1_3",
            title = "درس ۳: شتاب‌گیری تا ۱۷۱۷ rpm، گرم‌کاری، سنکرون و بارگیری (Steps 18 تا 35)",
            summary = "چک X4/X5/Z3، رهاسازی خلوص بخار، دمای روغن >۳۷°C، سنکرون در ۵۰.۲۰Hz و مد Initial.",
            keyPoints =
              listOf(
                "گام‌های ۱۸ تا ۲۲: تایید دبی HP بویلر پیشرو >۱۳ kg/s (یا شفت <۴۰۰°C) و بویلر دوم >۸ kg/s؛ تایید X4/X5/Z3، حاشیه دما >۳۰K، دمای >۳۶۰°C، روغن >۳۷°C و رهاسازی Steam Purity توسط اپراتور؛ شتاب‌گیری تا سکوی گرم‌کاری ۱۷۱۷ rpm (۲۸.۶۳ Hz) در Step 21.",
                "گام‌های ۲۳ تا ۳۰: دریافت تایید اپراتور (Rel Nom Speed) و چک X7 و خلأ <0.4 bar abs؛ عبور سریع از باند بحرانی تا ۳۰۱۲ rpm (۵۰.۲۰ Hz)، بستن درین‌های MAL09–12 در Step 26، چک X8/X10A و خلأ <0.25 bar و دمای هوای سرد ژنراتور <45°C، فعال‌کردن AVR و Excitation ON.",
                "گام‌های ۳۱ تا ۳۵: صدور فرمان سنکرون خودکار (Step 31 و انتقال فوری کنترل به Admission برای جلوگیری از توان معکوس)، رساندن Startup Device به ۱۰۰٪ (Step 32)، بسته‌شدن تدریجی بای‌پس تا ۰٪ در جریان >17.4 kg/s و فشار >25 bar، و سوئیچ مد کنترل فشار از Limit به Initial (Step 34).",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-SGC",
          ),
          PdfLessonSection(
            id = "st1_4",
            title = "درس ۴: ۴ حفاظت سخت‌افزاری کلیدی توربین بخار",
            summary = "حفاظت دمای MST، بخار مرطوب اگزوز HP، دمای بالای اگزوز LP (۱۱۰°C) و فشار معکوس کندانسور.",
            keyPoints =
              listOf(
                "۱) MST Temp High (LBA20EZ110): مقایسه ۳ ترموکوپل LBA30CT107–109 با منحنی پوسته داخلی MAA50CT111–113 (آلارم ۵۲۸°C و تریپ ۵۴۰°C در دمای پوسته ≥۲۷۵°C، کاهش به ۴۱۰°C در پوسته ≤۱۰۰°C).",
                "۲) حفاظت بخار مرطوب اگزوز HP (MAA50EZ130): در سرعت >360 rpm و دمای شفت >150°C، اگر ۲ از ۳ اختلاف دمای اگزوز HP و Tsat فشار میانی LP کمتر از ۱۰°C شود (یا هر ۳ سنسور فالت باشند) واحد تریپ می‌شود.",
                "۳) دمای بالای اگزوز LP (AMAC10EZ210): پایش ۳ ترموکوپل MAC10CT171–173 برای پیشگیری از برخورد پره‌ها؛ در ۲ از ۳ ≥ ۱۱۰°C (یا ۳/۳ فالت) بعد از ۱ ثانیه تریپ صادر می‌شود.",
                "۴) فشار معکوس/خلأ کندانسور (MAG10EZ110): مقایسه فشار داکت با منحنی لغزنده ۰.۲۵ تا ۰.۵۰ bar abs؛ در ۲ از ۳ ≥ ۰.۵ bar تریپ فوری و در عبور از منحنی بحرانی به مدت ۵ دقیقه (جمعاً حداکثر ۳۰۰ دقیقه) تریپ می‌دهد.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-SGC",
          ),
          PdfLessonSection(
            id = "st1_5",
            title = "درس ۵: سیستم خنک‌کن اگزوز توربین فشار پایین (LP Hood Spray — ۹ نازل)",
            summary = "مقابله با گرمایش Windage با نازل‌های ۳، ۶ و ۹ تایی MAC01AA001/002 از دبی CEP.",
            keyPoints =
              listOf(
                "در بارهای کم یا بی‌باری، چرخش پره‌های بلند انتهایی LP باعث اصطکاک آیرودینامیکی با بخار (پدیده Windage) و بالارفتن دما می‌شود؛ آب اسپری از خروجی پمپ‌های CEP تامین می‌گردد (نکته عملیاتی: اگر Seal Steam دستی باز شده، حتماً SGC آن را در مد B/P روشن کنید تا Hood Spray فعال بماند).",
                "سه پله پاشش: شیر AA001 سه نازل، شیر AA002 شش نازل و هر دو با هم ۹ نازل؛ فعال‌سازی طبق فشار کندانسور (<100 / 100-200 / >200 mbar) و دمای پره راهنما T_Le-0 (>۱۴۰°C و >۱۸۰°C) یا دمای هود (>۹۰°C).",
                "اینترلاک‌های توقف اجباری Hood Spray: عبور از باند سرعت بحرانی ۴ تا ۴۷.۵ Hz (۲۴۰ تا ۲٬۸۵۰ rpm)، بار ژنراتور بالای ۳۲ MW (~۲۰٪ بار نامی)، یا سرد شدن همزمان (T_Le-0 < 100°C و T_Hood < 60°C). در دور ۹ تا ۲۴۰ rpm هنگام کار B/P پیوسته و بدون B/P به مدت ۳۰ دقیقه پاشش ادامه می‌یابد.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-SGC",
          ),
        ),
    ),
    PdfTrainingCourse(
      id = "pdf_st_tse_stress",
      title = "دوره ۱۵: سامانه کنترل تنش حرارتی توربین بخار — TSE / WIN_TS (۳۰ صفحه)",
      sourceDocumentTitle = "جزوه کنترل تنش حرارتی توربین بخار TSE / TSC (رضا علیمردانی، تابستان ۱۴۰۲)",
      pageCountBadge = "۳۰ صفحه • ۴ درس تخصصی",
      authorsOrOrigin = "مهندس رضا علیمردانی — واحد بهره‌برداری نیروگاه سیکل ترکیبی",
      overview = "تحلیل فیزیک تنش حرارتی σ = -E·α·ΔT، شبیه‌ساز ۳ مرحله‌ای شفت HP در WIN_TS، حاشیه‌های DDTu/DDTl، بلوک تاثیرگذاری WTF و تمام معیارهای دمایی X1–X10 و سوپرهیت Z1–Z5.",
      accentColor = EmeraldEco,
      imageRes = R.drawable.img_eq_steam_acc_1796577654268,
      lessons =
        listOf(
          PdfLessonSection(
            id = "tse_1",
            title = "درس ۱: فیزیک تنش حرارتی، ترموکوپل دوعمقی و شبیه‌سازی شفت HP",
            summary = "رابطه تنش با ΔT، سنجش ۵۰٪ و ۱۰۰٪ در ESV/CV و مدل سه‌مرحله‌ای شفت MAY01EP001.",
            keyPoints =
              listOf(
                "مطابق قانون هوک در دیواره مقید، اختلاف دمای ΔT بین سطح داخلی و دمای میانگین دیواره سبب تنش σ = -E · α_t · ΔT می‌شود (مثلاً ΔT=100K منجر به تنش ~۲۴۰ N/mm² در مرز تسلیم می‌گردد).",
                "سه نقطه پایش در WIN_TS: شیر قطع سریع HP ESV1 (MAY01EP151 با دمای ۵۰٪ و ۱۰۰٪)، شیر کنترل HP CV1 (EP152 با ۵۰٪ و ۱۰۰٪) و شفت توربین فشار قوی (EP154 با یک ترموکوپل ۱۰۰٪ روی پوسته داخلی).",
                "شبیه‌سازی دمای میانگین شفت (TmHPS): با ۳ مرحله مدار معادل RC با ضرایب ۰.۶۹، ۰.۱۳ و ۰.۱۷ و محاسبه ضریب رسانایی گرمایی وابسته به دما (A = a1 + a2·Tm + a3·Tm²) انجام می‌گیرد.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-TSE",
          ),
          PdfLessonSection(
            id = "tse_2",
            title = "درس ۲: محاسبه حاشیه دما (ddT) و اثرگذاری WTF روی گرادیان دور و بار",
            summary = "تفاوت DDTu و DDTl، حداقل دمای استارت شفت ۲۰°C و محدودسازی شیب ±۶۰۰ rpm/m و ±۱۰٪/m.",
            keyPoints =
              listOf(
                "حاشیه دمایی برابر است با اختلاف دمای مجاز و واقعی (ddT = dT_permissible - dT_actual) در دو جهت گرمایش (DDTu) و سرمایش (DDTl)؛ حداقل دمای مجاز شفت جهت استارت ۲۰°C است.",
                "کمترین حاشیه بین سه قطعه (ddT_min = MIN(ESV, CV, Shaft)) به بلوک WTF ارسال می‌شود.",
                "در پنجره +۳۰K تا -۳۰K: گرادیان سرعت تا ±۶۰۰ rpm/min (OFBN/UFBN) و گرادیان Admission تا ±۱۰٪/min (OFBO/UFBO) تعدیل می‌شوند؛ اگر در کنترل سرعت ddT منفی شود، کنترلر حتی ست‌پوینت دور را عقب می‌کشد.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-TSE",
          ),
          PdfLessonSection(
            id = "tse_3",
            title = "درس ۳: محاسبه دمای بهینه بخار HP (MAY01EP181) و اتصال به دی‌سوپرهیتر بویلر",
            summary = "فیدبک 10CJA00DT110 به LAE10DT001 در محدوده ۳۸۵/۴۲۰°C تا ۵۶۰°C با شیب تا ۱۰ K/min.",
            keyPoints =
              listOf(
                "بلوک MAY01EP181 دمای بهینه بخار زنده را بر اساس (Tm_HPS + DT_perm_u + 45K + f1) محاسبه و به کنترلر دی‌سوپرهیتر بویلر (LAE10DT001) ارسال می‌کند.",
                "این ست‌پوینت بین حداقل دمای مجاز توربین (۳۸۵°C پیش از دور نامی و ۴۲۰°C در ۳۰۰۰ rpm) و حداکثر ۵۶۰°C با نرخ تغییر -۲ تا +۱۰ K/min متناسب با حاشیه ۱۰ تا ۳۰K کنترل می‌شود.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-TSE",
          ),
          PdfLessonSection(
            id = "tse_4",
            title = "درس ۴: جدول کامل معیارهای دمایی X (X1–X10) و معیارهای سوپرهیت Z (Z1–Z5)",
            summary = "شروط دقیق بازشدن ESV (X1, X2)، بازشدن CV (X4, X5)، گذار ۳۰۰۰rpm (X7) و سنکرون (X8, X10).",
            keyPoints =
              listOf(
                "X1 و X2 (پیش از بازشدن ESV در Step 11): معیار X1 تضمین می‌کند بخار به اندازه کافی گرم‌تر از دمای ۵۰٪ شیر CV باشد و X2 مانع میعان بخار روی بدنه سرد CV می‌شود (Tsat < TmCV + X2).",
                "X4 و X5 (پیش از بازشدن CV): معیار X4 دمای پس از ESVها را بالای Tsat+X4 چک می‌کند و X5 گرم‌تر بودن بخار از دمای شیار شفت (TM GROOVE HPS) را تایید می‌نماید.",
                "X7 (Step 23 در ۱۷۲۰rpm پیش از ۳۰۰۰rpm) و X8/X10 (پیش از سنکرون و حین بارگیری): رابطه دمای شفت و بیشینه دمای پیش از ESV/خروجی سوپرهیتر را کنترل می‌کنند.",
                "معیارهای سوپرهیت Z: شرط Z1 پیش از شیر ایزوله بویلر HP (> Tsat + 30°C)، شرط Z3 پس از ایزولاتور HP (> Tsat + 30°C) و شرط Z5 پس از ایزولاتور LP (> Tsat + 15°C).",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-TSE",
          ),
        ),
    ),
    PdfTrainingCourse(
      id = "pdf_st_stc_controller",
      title = "دوره ۱۶: کنترلر دیجیتال توربین بخار STC و Start-Up Device (۳۹ صفحه)",
      sourceDocumentTitle = "جزوه تخصصی کنترلر توربین بخار Steam Turbine Controller (رضا علیمردانی، پاییز ۱۴۰۴)",
      pageCountBadge = "۳۹ صفحه • ۴ درس فنی",
      authorsOrOrigin = "مهندس رضا علیمردانی — واحد بهره‌برداری نیروگاه سیکل ترکیبی",
      overview = "معماری کنترلر دوکاناله افزونه FM458 (RED1/RED2)، نمودار آستانه‌های صعودی و نزولی Start-Up Device، نواحی سرعت بحرانی GSP1/GSP2 و تعامل مدهای Admission و Limit/Initial با بای‌پس.",
      accentColor = IronTerracotta,
      imageRes = R.drawable.img_combined_cycle_plant,
      lessons =
        listOf(
          PdfLessonSection(
            id = "stc_1",
            title = "درس ۱: معماری افزونه دوکاناله FM458 و اکچویتورهای الکتروهیدرولیک EHA",
            summary = "تعویض بدون وقفه بین RED 1 Master و RED 2 Hot Stand-by + مین‌گیت شیرهای HP/LP.",
            keyPoints =
              listOf(
                "کنترلر دیجیتال STC روی دو ماژول سخت‌افزاری موازی FM458 (RED 1 مستر و RED 2 رزرو گرم) اجرا می‌شود؛ در بروز خطا کنترل بدون پرش به RED 2 منتقل و پس از ۱ ساعت مجدداً بازگشت خودکار به Master آزمایش می‌گردد.",
                "خروجی نهایی از یک گیت حداقل‌گیر (MIN-Gate) بین کنترلر دور، Admission و فشار عبور کرده و با سقف مکانیکی Position Limit (۱۰۵٪) فرمان مستقیم به جک‌های EHA شیرهای HP CV1/2 و LP CV1 می‌دهد.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-STC",
          ),
          PdfLessonSection(
            id = "stc_2",
            title = "درس ۲: پله‌های کامل Start-Up Device (MYA01DG020) — صعودی و نزولی",
            summary = "از ریست تریپ در ۱۲.۵٪ تا بازشدن ESV در ۴۲.۵٪، ناحیه خطی ۶۲–۱۰۰٪ و توقف نزولی در ۷.۵٪.",
            keyPoints =
              listOf(
                "آستانه‌های بالارفتن: ۰٪ مجاز برای Reset -> >۱۲.۵٪ ریست تریپ توربین -> >۲۲.۵٪ ریست سلنوئید تریپ ESV (AA013/014) -> >۳۲.۵٪ ریست سلنوئید CV -> >۴۲.۵٪ تحریک پایلوت و باز شدن ESV (AA011 OFF) -> >۶۲٪ آزادشدن محدودکننده بالا (۶۲٪=۰٪ کنترل تا ۱۰۰٪=۱۰۰٪) -> >۹۹٪ پایان محدودیت.",
                "آستانه‌های پایین‌آمدن: <۳۷.۵٪ فرمان بستن ESV -> <۳۵٪ تایید بسته شدن ESV -> <۲۷.۵٪ تریپ CVها -> <۱۷.۵٪ تریپ ESVها -> <۷.۵٪ تریپ کامل توربین.",
                "فرمان Rise از SGC (گام‌های ۰۹، ۱۵، ۳۲) صادر می‌شود و در دمای بسیار بالای روغن (>۷۰/۸۵°C) به‌صورت خودکار پایین می‌آید.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-STC",
          ),
          PdfLessonSection(
            id = "stc_3",
            title = "درس ۳: نواحی سرعت بحرانی GSP1 / GSP2 و حفاظت‌های کنترلر سرعت",
            summary = "ممنوعیت توقف در ۷۱۰–۱۶۹۸ rpm و ۱۷۵۷–۲۸۵۰ rpm، سکوی ۱۷۲۰ rpm و خطای شتاب <۱۰۰ rpm/m.",
            keyPoints =
              listOf(
                "نواحی غیرمجاز تشدید روتور و پره (Critical Speed Ranges): باند اول GSP1 از ۱۱.۸۳ تا ۲۸.۳۰ Hz (۷۱۰–۱٬۶۹۸ rpm) و باند دوم GSP2 از ۲۹.۲۸ تا ۴۷.۵۰ Hz (۱٬۷۵۷–۲٬۸۵۰ rpm).",
                "دور گرم‌کاری توربین دقیقاً در پنجره امن بین این دو باند روی ۲۸.۶۳ Hz (۱٬۷۲۰ rpm) قرار دارد.",
                "خطاهای شتاب/دور: ۱) شتاب < ۱۰۰ rpm/min (بدون فالت TSE) سبب صدور SPEED ACCL < MIN و پایین‌آمدن Start-Up Device می‌شود، ۲) اختلاف |NSV - NT| > ۳۰ rpm ست‌پوینت را فریز می‌کند، ۳) خطای سخت/نرم‌افزار کنترلر فرمان توقف خودکار SGC ST STOP را فعال می‌نماید.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-STC",
          ),
          PdfLessonSection(
            id = "stc_4",
            title = "درس ۴: تعامل Admission Control، Limit Pressure و Initial / Sliding Pressure با بای‌پس",
            summary = "پرش ضدتوان‌معکوس Step 31، بایاس ۳- بار Limit Mode و حاشیه ۷+ بار بای‌پس در Initial Mode.",
            keyPoints =
              listOf(
                "کنترل Admission بلافاصله در لحظه بسته شدن بریکر ژنراتور (Step 31) فعال می‌شود و با شیب ۱۰٪/min (و تعدیل از TSE) شیرهای کنترل را باز می‌کند تا از تریپ توان معکوس (Reverse Power) جلوگیری نماید.",
                "در مد Limit Pressure (حین استارت و کار همزمان با بای‌پس USP): ست‌پوینت فشار توربین ۳ بار پایین‌تر از فشار واقعی خط HP قرار می‌گیرد؛ در نتیجه کنترل فشار دست بای‌پس است و توربین تنها در افت شدید فشار از بسته شدن جلوگیری می‌کند.",
                "با بسته شدن کامل بای‌پس به ۰٪ (Step 34)، مد کنترل به Initial Pressure تغییر کرده و ست‌پوینت بای‌پس +۷ بار بالاتر از فشار خط قفل می‌شود تا محکم بسته بماند؛ تا بار ~۷۰٪ (۱۰۵٪ شیر) فشار ثابت و بالاتر از آن با فشار لغزنده (Sliding Pressure) کار می‌کند.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-TRB-STC",
          ),
        ),
    ),
  )
