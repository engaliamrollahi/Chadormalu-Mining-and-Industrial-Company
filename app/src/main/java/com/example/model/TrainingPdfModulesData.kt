package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

data class PdfLessonSection(
  val id: String,
  val title: String,
  val summary: String,
  val keyPoints: List<String>,
  val relatedEquipmentCode: String? = null,
)

data class PdfTrainingCourse(
  val id: String,
  val title: String,
  val sourceDocumentTitle: String,
  val pageCountBadge: String,
  val authorsOrOrigin: String,
  val overview: String,
  val accentColor: Color,
  val imageRes: Int,
  val lessons: List<PdfLessonSection>,
)

object TrainingPdfCoursesRepository {

  val courses: List<PdfTrainingCourse> =
    listOf(
      PdfTrainingCourse(
        id = "pdf_v94_2_ccpp",
        title = "دوره ۱: توربین گاز زیمنس SGT5-2000E (V94.2) و نیروگاه سرو",
        sourceDocumentTitle = "جزوه تخصصی بهره‌برداری عمومی و تخصصی توربین گاز V94.2 (PDF 171 صفحه)",
        pageCountBadge = "۱۷۱ صفحه • ۲۲ درس",
        authorsOrOrigin = "واحد بهره‌برداری و آموزش نیروگاه سیکل ترکیبی (چادرملو)",
        overview = "پوشش جامع اصول ترمودینامیک، ساختار مکانیکی، سیستم‌های کمکی لوب‌اویل، هیدرولیک، سوخت، هوا، آب و تمام رویه‌های بهره‌برداری SGC و تریپ‌ها.",
        accentColor = IndustrialCyan,
        imageRes = R.drawable.img_combined_cycle_plant,
        lessons =
          listOf(
            PdfLessonSection(
              id = "v94_l1",
              title = "فصل ۱: تاریخچه، مشخصات کلی ISO و سیکل ترکیبی سرو",
              summary = "ظرفیت ۱۶۶ MW هر واحد گازی، ۱۷۳ MW حداکثر مکانیکی، اگزوز ۵۴۱°C و راندمان ۵۲.۵٪.",
              keyPoints =
                listOf(
                  "نیروگاه سرو دارای ۲ بلوک 2×2×1 است: بلوک ۱ (G11/G12 با کد 11/12 و بخار S1 با کد 10) و بلوک ۲ (G21/G22 با کد 21/22 و بخار S2 با کد 20).",
                  "سرعت دوران روتور ۳۰۰۰ rpm برای تولید فرکانس ۵۰Hz در ژنراتور ۲۰kV با راندمان ساده ۳۴.۷٪ و ترکیبی ۵۲.۵٪.",
                  "کدگذاری بین‌المللی زیمنس KKS پایه اصلی نام‌گذاری تجهیزات در تمام نقشه‌های P&ID، SLD و تابلوهای CCR است.",
                ),
              relatedEquipmentCode = "CH-IND-CCPP-TRB-SYS-SGT5",
            ),
            PdfLessonSection(
              id = "v94_l2",
              title = "فصل ۲: کمپرسور محوری ۱۶ طبقه، پره‌های IGV و ضدسرج Blow-Off",
              summary = "نسبت فشار ۱۲:۱، زاویه IGV از ۱۰۲° تا ۱۴۲° و بسته‌شدن شیرهای طبقه ۱۰ در ۲۲۸۰ و طبقه ۵ در ۲۹۴۰ دور.",
              keyPoints =
                listOf(
                  "کمپرسور دارای ۱۶ طبقه متحرک و ثابت بوده و هوا با دبی بیش از ۵۱۰ kg/s را فشرده می‌کند.",
                  "زاویه IGV در هنگام استارت ۱۲۸° است و با بالا رفتن بار تا ۱۴۲° باز می‌شود؛ در بارهای جزئی روی ۱۰۲° برای حفظ دمای بخار HRSG می‌ایستد.",
                  "دو جفت شیر Blow-Off در طبقات ۵ و ۱۰ هوا را در سرعت‌های پایین جهت جلوگیری از سرج کمپرسور تخلیه می‌کنند.",
                ),
              relatedEquipmentCode = "CH-IND-CCPP-TRB-AIR-BLW",
            ),
            PdfLessonSection(
              id = "v94_l3",
              title = "فصل ۳: خانه فیلتر هوای ورودی، پالس‌جت و Anti-Icing",
              summary = "۱۲۰۰ فیلتر کارتریجی، ۳۲ سایلنسر، ضربه ۰.۰۲s در ΔP=80 mmH₂O و درب انفجاری ۱۸۰۰ Pa.",
              keyPoints =
                listOf(
                  "در شرایط ریزگرد اردکان، سیستم پالس‌جت خودکار در اختلاف فشار ۸۰ میلی‌متر آب با هوای فشرده کارتریج‌ها را تمیز می‌کند.",
                  "درب‌های اطمینان انفجاری روی داکت در خلأ ۱۸۰۰ پاسکال به صورت مکانیکی باز شده تا از فروپاشی بدنه مکش جلوگیری شود.",
                  "سامانه ضدیخ‌زدگی هوای گرم خروجی کمپرسور را در سرمای زمستان مرطوب به دهانه فیلتر تزریق می‌نماید.",
                ),
              relatedEquipmentCode = "CH-IND-CCPP-TRB-AIR-PLS",
            ),
            PdfLessonSection(
              id = "v94_l4",
              title = "فصل ۴: محفظه احتراق سیلویی چپ/راست و ۸ برنر هیبرید",
              summary = "سوئیچ Diffusion به Premix در حدود ۲۰ MW و کنترل نوسان احتراق (Humming < 1.4%).",
              keyPoints =
                listOf(
                  "توربین V94.2 دارای دو محفظه احتراق عمودی چپ و راست مجهز به کاشی‌های سرامیکی نسوز است (هر کدام با ۸ برنر و پایلوت).",
                  "احتراق با مد پایدار Diffusion آغاز می‌شود و پس از ~۲۰ مگاوات به مد پیش‌آمیخته Premix برای کاهش NOx انتقال می‌یابد.",
                  "سنسور CP104 نوسانات احتراق (Humming) را زیر ۱.۴٪ کنترل می‌کند تا به سرامیک‌ها و پره‌های ردیف ۱ توربین ضربه نزند.",
                ),
              relatedEquipmentCode = "CH-IND-CCPP-TRB-TSI-VM600",
            ),
            PdfLessonSection(
              id = "v94_l5",
              title = "فصل ۵: سیستم لوب‌اویل ۱۳٬۵۰۰L، پمپ DC، جکینگ و ترنینگ‌گیر",
              summary = "تانک حداقل ۱۰°C، سطح >۵۴۰ یا <۲۹۰mm، پمپ DC 1.5bar و قانون ۲۴h و ۱ به ۲ ترنینگ‌گیر.",
              keyPoints =
                listOf(
                  "مجموعه کامل شامل دو پمپ ۱۰۰٪ AC (11MBV21AP001/002)، پمپ اضطراری ۲۲۰V DC (11MBV22AP001)، پمپ جکینگ توربین (11MBV31) و جکینگ ژنراتور (11MKV11).",
                  "فشار جکینگ ۲۶۰ بار در راه‌اندازی و ۱۵۰ بار پیوسته زیر ~۸۰۰ rpm برای جلوگیری از سایش خشک روتور است.",
                  "قانون ۲۴ ساعته خنک‌کاری پس از خاموشی و قاعده ۱ ساعت ترنینگ به ازای هر ۲ ساعت توقف Standstill الزامی است.",
                ),
              relatedEquipmentCode = "CH-IND-CCPP-TRB-LUB-PMPDC",
            ),
            PdfLessonSection(
              id = "v94_l6",
              title = "فصل ۶: هیدرولیک ۱۶۰ bar (11MBX)، CCW بسته (11MPR) و جرقه پروپان (11MBQ)",
              summary = "مدار Trip Oil زیر ۰.۳s، مدار آب دمین ۳–۴ بار با استارت پله‌ای فن و تبخیرکننده پروپان ۷۰°C.",
              keyPoints =
                listOf(
                  "فشار ۱۶۰ bar روغن HLP 32 شیرهای قطع سریع سوخت ESV را باز نگه می‌دارد و در فرمان تریپ فوراً تخلیه می‌شود.",
                  "سیستم آب خنک‌کن بسته (CCW) با فشار ۳–۴ بار و سرج تانک تحت فشار، گرمای روغن و ژنراتور را از طریق فن‌کولر دفع می‌کند.",
                  "گاز پروپان پس از گرمایش تا ۷۰°C در تبخیرکننده، همراه با ترانس جرقه ۵–۱۰kV شعله پایلوت را در هر دو محفظه ایجاد می‌کند.",
                ),
              relatedEquipmentCode = "CH-IND-CCPP-TRB-HYD-SKD",
            ),
            PdfLessonSection(
              id = "v94_l7",
              title = "فصل ۷: اسکید سوخت گاز ۱۴–۲۵ bar، پمپ ۲۰۰kW گازوئیل و انتقال سوخت",
              summary = "Run Back خودکار <۱۶.۵ bar، تریپ گازوئیل در دما >۵۵°C یا فشار <۱.۵ bar و تغییر سوخت FCO.",
              keyPoints =
                listOf(
                  "آزمون نشتی شیرهای ESV پیش از استارت و پرج کامل محفظه پیش از بازشدن گاز اجباری است.",
                  "پمپ اسکرو ۲۰۰ kW گازوئیل (MBN) تغذیه نازل‌ها را با کنترل خط برگشت تامین و در نیاز اضطراری FCO آنلاین انجام می‌شود.",
                ),
              relatedEquipmentCode = "CH-IND-CCPP-TRB-GAS-SKD",
            ),
            PdfLessonSection(
              id = "v94_l8",
              title = "فصل ۸: حفاظت VM600، تریپ‌های First Trip، مصرف داخلی و بویلر/ACC",
              summary = "لرزش مطلق ۱۴.۷mm/s، نسبی ۹۰µm، OTC، باس‌های BKA/BBA/BME/BUB و ۱۸ بخش بخار.",
              keyPoints =
                listOf(
                  "پراب‌های CA202 و TQ402، KeyPhasor و سنسورهای شعله UV/IR روی رک VM600 عامل خطای اول (First Trip) را ثبت می‌کنند.",
                  "تغذیه مصرف داخلی با باس ۶.۶kV، ۴۰۰V اضطراری (BME)، دیزل‌ژنراتور و باتری‌خانه ۲۲۰V DC (11/12BUB گازی، 10BUB بخار و 00BUB مشترک) طراحی شده است.",
                  "چرخه بخار شامل بویلر دوفشاره HRSG، توربین ۱۶۰ MW، کندانسور هواخنک ACC و مصرف آب < ۵٪ برج تر است.",
                ),
              relatedEquipmentCode = "CH-IND-CCPP-ELC-GSU-SWY",
            ),
          ),
      ),
      PdfTrainingCourse(
        id = "pdf_omid_solar_om",
        title = "دوره ۲: نگهداری و بهره‌برداری نیروگاه خورشیدی امید (۴۵ صفحه + ۱۲ SOP)",
        sourceDocumentTitle = "کتابچه نگهداری و بهره‌برداری تجهیزات نیروگاه خورشیدی امید چادرملو (نسخه ۱)",
        pageCountBadge = "۴۵ صفحه • ۱۲ دستورالعمل SOP",
        authorsOrOrigin = "واحد بهره‌برداری و تعمیرات نیروگاه خورشیدی امید چادرملو",
        overview = "مرجع عملیاتی کامل ۲۸٬۶۸۴ پنل، ۲۰۲ اینورتر KACO، ۵۰ کمباینر ACCB، ۴۰۳ موتور DEGER و تمام ۱۲ رویه گام‌به‌گام عیب‌یابی میدانی.",
        accentColor = SolarSunGold,
        imageRes = R.drawable.img_solar_power_plant,
        lessons =
          listOf(
            PdfLessonSection(
              id = "sol_om_1",
              title = "فصل ۱: شناسنامه فنی تجهیزات سایت ۳۰ هکتاری امید چادرملو",
              summary = "۲۸٬۶۸۴ پنل در ۲۰۲ لاین و ۵ بلوک، ۵ ترانس ۲۵۰۰kVA، ۵۰ ACCB و ۲۳۴ کیلومتر کابل DC.",
              keyPoints =
                listOf(
                  "روت ۱: لاین ۱–۷۶ | روت ۳: لاین ۷۷–۱۳۲ | روت ۲: لاین ۱۳۳–۲۰۲ (جمعاً ۲۰۲ لاین دومیزی ۷۲ پنلی).",
                  "تمام ۵۰ ACCB دارای ۴ کلید فعال اینورتر + ۱ کلید Spare هستند (به‌جز ACCB-137 و ACCB-202 که کلید زاپاس ندارند).",
                  "۲۰۴ تابلوی EK-S1، ۲۰۴ حسگر نور MLD، ۴۰۳ زاویه‌سنج، ۳ حسگر باد/برف D100، ۱۰ دیتالاگر و ۱ ایستگاه Lufft نصب شده است.",
                ),
              relatedEquipmentCode = "CH-IND-SOLAR-ACCB-ZGP-BOX",
            ),
            PdfLessonSection(
              id = "sol_om_2",
              title = "فصل ۲: رویه‌های عیب‌یابی ترکرها (SOP 5-1-1 تا 5-1-5 و 5-1-7 تا 5-1-9)",
              summary = "اختلاف >۲۰° (۱۱–۱۳ ابری)، قفل ۵۵°، قطع ۱–۵ دقیقه USB آبی IPC، اتصال پایه ۷ و ۸ EK-S1 و کلمپ‌گیری.",
              keyPoints =
                listOf(
                  "در اختلاف >۲۰°: بین ساعت ۱۱–۱۳ ابری ریست نکنید؛ در حالت آفتابی مینیاتوری ۱۰A ACCB را ۱–۵ دقیقه قطع و وصل کرده و یا پایه‌های ۷ و ۸ برد EK-S1 را کوتاه کنید.",
                  "در اختلال اتاق فرمان (5-1-3): کمد LV پست ۴ و ۵ -> خروج کابل USB آبی ماژول IPC به مدت ۱ تا ۵ دقیقه پیش از ریست IPC.",
                  "در قفل باد ۵۵° ماندگار (5-1-2) کلید روت ۲ و ۳ و رفرنس باد (BL3-R21 و BL5-R31) ریست می‌شوند؛ لغزش کلمپ فقط در زاویه ۰° یا ۱۰۵° تنظیم می‌گردد.",
                ),
              relatedEquipmentCode = "CH-IND-SOLAR-TRK-SEN-MLD",
            ),
            PdfLessonSection(
              id = "sol_om_3",
              title = "فصل ۳: ایمنی آرک DC (5-1-6) و مانور ایزولاسیون پست ۲۵۰۰kVA (5-1-10)",
              summary = "فیوز فشنگی فقط از قطب + محافظت می‌کند؛ ترتیب دژنکتور و دو قفل ارت بالا/پایین در پست ۷ سلولی.",
              keyPoints =
                listOf(
                  "ایمنی آرک DC: ابتدا ACCB قطع -> کلید روتاری اینورتر به راست -> قفل T درب -> بررسی فیوز فشنگی و عایق‌کاری ایمن قطب منفی (-).",
                  "بی‌ترانس‌کردن پست ۲۵۰۰kVA: قطع دژنکتور و بردن کلید -> قفل ارت بالا -> قفل و بستن ارت پایین با رویت چشمی تیغه‌ها.",
                  "در برق‌دار کردن مجدد (Reverse): شارژ فنر MV/LV، بررسی UPS ۲۲۰V و فرمان Close Command کلید LV چک شود؛ قبل هر وصل بوخهلتز کنترل گردد.",
                ),
              relatedEquipmentCode = "CH-IND-SOLAR-SUB-CMP-2500",
            ),
            PdfLessonSection(
              id = "sol_om_4",
              title = "فصل ۴: شرایط طوفان بارانی، برف (5-1-7/8) و اختلال مانیتورینگ اینورتر (5-1-4)",
              summary = "برنامه زوایای ۶–۱۲ (۳۰°)، ۱۲–۲۱ (۹۰°)، >۲۱ (۰°)، ۰° در برف و چک سوکت RJ45 و سوییچ فیبر.",
              keyPoints =
                listOf(
                  "برف: تنظیم زاویه روی ۰° (یا دستور ایمنی برف‌روبی)؛ طوفان باران: ۶ تا ۱۲ صبح ۳۰°، ۱۲ تا ۲۱ شب ۹۰° و بالای ۲۱ صفر درجه.",
                  "اختلال مانیتورینگ KACO: قفل T درب باز شده و سوکت شبکه داخلی + سوییچ فیبر LV پست کمپکت و تابلو RTU چک می‌شود.",
                ),
              relatedEquipmentCode = "CH-IND-SOLAR-MET-LFT-IPC",
            ),
          ),
      ),
      PdfTrainingCourse(
        id = "pdf_solar_wash",
        title = "دوره ۳: نگهداری و بهره‌برداری دستگاه سولارواش سی‌پی‌جی پارس (۲۰ صفحه)",
        sourceDocumentTitle = "کتابچه راهنمای نگهداری و بهره‌برداری سولارواش نیروگاه خورشیدی (نسخه ۱)",
        pageCountBadge = "۲۰ صفحه • PM و ایمنی",
        authorsOrOrigin = "واحد نگهداری و تعمیرات نیروگاه خورشیدی امید چادرملو",
        overview = "معرفی سازنده سی‌پی‌جی پارس روی تراکتور تبریز ۴۷۵، جزئیات ۶ جک، ریموت ۹ ردیفه، ۱۱ گام استارت/بستن و چک‌لیست PM روزانه تا ۶ماهه.",
        accentColor = EmeraldEco,
        imageRes = R.drawable.img_eq_solar_wash_1796577611245,
        lessons =
          listOf(
            PdfLessonSection(
              id = "sw_1",
              title = "فصل ۱: شناخت ربات ۶ جکه، PLC زیمنس، سنسور آلتراسونیک و ریموت",
              summary = "عملکرد جک ۱ تا ۶، ریموت ۹ ردیفه (Emergency تا Jack 6) و نقش شیر ۵ راهه.",
              keyPoints =
                listOf(
                  "جک ۱: چرخش اصلی دکل ۰–۱۸۰° (حالت کار ۹۰°) | جک ۲: ارتفاع بوم اصلی ۹۰–۱۵۰° | جک ۳: بازوی افقی ۰–۱۷۰°.",
                  "جک ۴: تنظیم ارتفاع عمودی برس و قفل حرکت | جک ۵: زاویه برس ±۶۰° هماهنگ با پنل | جک ۶: باز/بسته‌شدن کاور برس.",
                  "شستشو با کنترل سیماتیک PLC، نمایشگر لمسی HMI، ۲ حسگر آلتراسونیک فاصله و میکروسوییچ‌های ایمنی انجام می‌شود.",
                ),
              relatedEquipmentCode = "CH-IND-SOLAR-OPM-SW-WASH",
            ),
            PdfLessonSection(
              id = "sw_2",
              title = "فصل ۲: محدودیت‌های فصلی، حرارتی، باد و دستورالعمل ۱۱ مرحله‌ای",
              summary = "آب پرمیت ΔT≤۱۰°C، تابستان شب ۳۵° / زمستان ۷۵° و ۳۵°، ممنوعیت جاده خاکی و باد >۱۰ m/s.",
              keyPoints =
                listOf(
                  "در تابستان شستشو فقط در شب (زاویه ۳۵°) و در زمستان صبح ۷۵° و عصر ۳۵° (پشت به آفتاب) با اختلاف دمای آب و پنل حداکثر ۱۰°C انجام می‌شود.",
                  "در باد بالای ۱۰ متر بر ثانیه و پس از بارندگی (تا خشک‌شدن کامل جاده خاکی و رفع خطر فرورفتن لاستیک تراکتور) عملیات شستشو متوقف است.",
                  "در سرمای زمستان ۱۵–۳۰ دقیقه زمان گرم‌شدن روغن هیدرولیک طبیعی است؛ در شکستگی جک فوراً کار متوقف و مجوز سامانه پارسه اخذ می‌گردد.",
                ),
              relatedEquipmentCode = "CH-IND-SOLAR-OPM-SW-WASH",
            ),
            PdfLessonSection(
              id = "sw_3",
              title = "فصل ۳: برنامه PM دوره‌ای (روزانه، هفتگی، ماهانه و ۶ ماهه)",
              summary = "گریس‌کاری جک‌ها، زنجیر، فیلتر روغن هیدرولیک، آب باتری تراکتور و ۲ عدد باتری AA ریموت.",
              keyPoints =
                listOf(
                  "روزانه/قبل حرکت: چک سطح روغن موتور و هیدرولیک تراکتور، آب رادیاتور، باد لاستیک، قفل جک ۴ و نبود نشتی شلنگ‌ها.",
                  "هفتگی و ۱۲ساعته: گریس‌کاری تمام پین‌های ۶ جک، زنجیر کشویی و پمپ هیدرولیک پشت؛ تمیزکردن موی برس از شن کویری.",
                  "ماهانه و ۶ماهه: تعویض فیلترها/روغن هیدرولیک و موتور، بررسی میکروسوییچ‌ها و تعویض دوره‌ای دو باتری قلمی AA سری داخل ریموت بی‌سیم.",
                ),
              relatedEquipmentCode = "CH-IND-SOLAR-OPM-SW-WASH",
            ),
          ),
      ),
      PdfTrainingCourse(
        id = "pdf_solar_theory",
        title = "دوره ۴: فیزیک فتوولتائیک و نیروگاه‌های حرارتی خورشیدی (جزوه ۸ صفحه‌ای)",
        sourceDocumentTitle = "جزوه تئوری سیستم‌های انرژی خورشیدی و منحنی مشخصه I-V (PDF 8 صفحه)",
        pageCountBadge = "۸ صفحه • تئوری طراحی",
        authorsOrOrigin = "مباحث اصول انرژی‌های تجدیدپذیر و طراحی آرایه‌های فتوولتائیک",
        overview = "مبانی علمی تابش خورشیدی، ساختار نیمه‌هادی P-N، تحلیل منحنی I-V، محاسبه راندمان و آشنایی با نیروگاه‌های حرارتی CSP.",
        accentColor = ChadormaluAmber,
        imageRes = R.drawable.img_solar_parto,
        lessons =
          listOf(
            PdfLessonSection(
              id = "th_1",
              title = "فصل ۱: پتانسیل تابش خورشیدی، اثر فتوولتائیک و نیمه‌هادی‌ها",
              summary = "ساختار سیلیکون نوع N و P، باند ممنوعه انرژی و تلفات دمایی سلول‌ها.",
              keyPoints =
                listOf(
                  "فوتون‌های نور خورشید با برخورد به پیوند P-N الکترون‌های آزاد را به لایه هدایت منتقل کرده و اختلاف پتانسیل الکتریکی ایجاد می‌کنند.",
                  "با افزایش دمای سلول (اقلیم گرم اردکان)، ولتاژ مدار باز (Voc) افت کرده و توان خروجی با ضریب دمایی منفی (~ -0.34%/°C) کاهش می‌یابد.",
                ),
              relatedEquipmentCode = "CH-IND-SOLAR-PV-MOD-TRN",
            ),
            PdfLessonSection(
              id = "th_2",
              title = "فصل ۲: تحلیل منحنی I-V، پارامترهای Voc / Isc / FF و طراحی استرینگ",
              summary = "نقطه توان بیشینه (MPP)، ضریب پرشدگی (Fill Factor) و نقش دیود بای‌پس.",
              keyPoints =
                listOf(
                  "ضریب پرشدگی برابر است با نسبت (Vmp × Imp) بر (Voc × Isc) که کیفیت واقعی سلول را نشان می‌دهد.",
                  "اتصال سری ولتاژ را جمع می‌زند و باید حداکثر ولتاژ سرد زمستانی استرینگ از سقف تحمل ورودی اینورتر (۱۱۰۰V در KACO) کمتر باشد.",
                  "دیود بای‌پس در سایه‌اندازی جزئی جریان را از مسیر معیوب منحرف کرده و مانع سوختن سلول (Hot-Spot) می‌شود.",
                ),
              relatedEquipmentCode = "CH-IND-SOLAR-INV-KAC-60TL",
            ),
            PdfLessonSection(
              id = "th_3",
              title = "فصل ۳: مقایسه نیروگاه‌های فتوولتائیک (PV) با متمرکزکننده حرارتی (CSP)",
              summary = "کلکتورهای سهموی (Parabolic Trough)، برج گیرنده مرکزی و ذخیره‌سازی حرارتی نمک مذاب.",
              keyPoints =
                listOf(
                  "نیروگاه‌های PV (همچون امید، پرتو، بهاباد و خضرآباد چادرملو) مستقیماً فوتون را بدون قطعات دوار بخار به برق تبدیل می‌کنند و نصب و مقیاس‌پذیری سریعی دارند.",
                  "در سیستم‌های متمرکز حرارتی (CSP)، آینه‌های سهموی یا هلیوستات‌ها نور را متمرکز کرده و سیال ناقل گرما را برای تولید بخار و راه‌اندازی توربین بخار گرم می‌کنند.",
                ),
              relatedEquipmentCode = "CH-IND-SOLAR-TRK-DEG-EKS1",
            ),
          ),
      ),
      PdfTrainingCourse(
        id = "pdf_powerplant_glossary",
        title = "دوره ۵: مرجع واژگان فنی و غیرفنی نیروگاهی و صنعتی (IEC / KKS)",
        sourceDocumentTitle = "اصطلاحات عمومی نیروگاهی (vgbe.energy / KKS) + واژگان تخصصی V94.2 و خورشیدی (جمع ۹۸)",
        pageCountBadge = "۴ صفحه + مکمل • ۹۸ اصطلاح",
        authorsOrOrigin = "مراجع بین‌المللی KKS / RDS-PP و منابع عمومی مهندسی نیروگاه",
        overview = "تمام ۶۳ اصطلاح استاندارد نیروگاهی (از 3000 RPM و ACC تا Work Permit و Standstill) همراه با اصطلاحات اختصاصی V94.2، سولار و معدن، آماده جستجو با تلفظ IPA.",
        accentColor = IronTerracotta,
        imageRes = R.drawable.img_arfa_substation,
        lessons =
          listOf(
            PdfLessonSection(
              id = "gl_1",
              title = "خلاصه سرفصل‌ها و دسترسی مستقیم به واژه‌نامه طبقه‌بندی‌شده",
              summary = "تفکیک ۹۸ اصطلاح در ۶ شاخه: سیکل ترکیبی، خورشیدی، بویلر/بخار، مکانیک/سوخت، برق/ابزاردقیق و معدن/HSE.",
              keyPoints =
                listOf(
                  "شامل تمام ۶۳ واژه عمومی نیروگاهی نظیر CCR، LCC، Rack In/Out، Isolating، LOTO، Turning Gear، ECA و EPC.",
                  "افزوده‌شدن ۲۲ واژه عملیاتی V94.2 و تجهیزات خورشیدی: IGV، OTC، Humming، Premix، Blow-Off، First Trip، 2oo3، MLD، EK-S1 7-8 و ۵-راهه سولارواش.",
                  "از تب «واژه‌نامه طبقه‌بندی‌شده» در همین بخش آموزش می‌توانید تمام اصطلاحات را بر حسب تخصص فیلتر کرده یا از AI مثال عملی بخواهید.",
                ),
              relatedEquipmentCode = "CH-IND-CCPP-TRB-SYS-SGT5",
            ),
          ),
      ),
    ) +
      buildElectricalAndPidPdfCourses() +
      buildSteamAuxPdfCourses() +
      buildHrsgAndFwpPdfCourses() +
      buildTurbineSgcPdfCourses() +
      listOf(
        buildDriveCcppNotebookCourse(),
        buildDriveGasTurbineBookCourse(),
        buildDriveSteamTurbineBookCourse(),
        buildOnboardingSyllabusCourse(),
      )
}

enum class PdfCourseCategory(val label: String) {
  ALL("همه (۲۰ دوره)"),
  ONBOARDING("سرفصل بدو استخدام"),
  STEAM_CONTROL("توربین بخار، TSE و STC"),
  HRSG_FWP("بویلر HRSG و BFWP"),
  ACC_BYPASS_AUX("ACC، بای‌پس، MAW و MAL"),
  ELC_PID("نقشه SLD و P&ID"),
  GT_SOLAR("توربین گاز و خورشیدی"),
}

fun PdfTrainingCourse.courseCategory(): PdfCourseCategory =
  when (id) {
    "pdf_onboarding_syllabus" -> PdfCourseCategory.ONBOARDING
    "pdf_st_startup_prot",
    "pdf_st_tse_stress",
    "pdf_st_stc_controller",
    "pdf_drive_steam_book" -> PdfCourseCategory.STEAM_CONTROL
    "pdf_hrsg_startup",
    "pdf_bfwp_pump" -> PdfCourseCategory.HRSG_FWP
    "pdf_acc_condenser",
    "pdf_hp_lp_bypass",
    "pdf_maw_seal_steam",
    "pdf_mal_drains" -> PdfCourseCategory.ACC_BYPASS_AUX
    "pdf_sld_common_gt_st",
    "pdf_pid_isa_symbols" -> PdfCourseCategory.ELC_PID
    else -> PdfCourseCategory.GT_SOLAR
  }

