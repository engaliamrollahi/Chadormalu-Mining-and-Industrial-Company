package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

enum class ArticleSourceCategory(
  val titleFa: String,
  val shortLabel: String,
  val accentColor: Color,
  val sourceUrl: String,
) {
  ALL(
    titleFa = "همه مقالات",
    shortLabel = "همه",
    accentColor = IndustrialCyan,
    sourceUrl = "",
  ),
  KORDIZADE_CM(
    titleFa = "پایش وضعیت، روغن و V94.2 (kordizade.com)",
    shortLabel = "پایش و نیروگاه",
    accentColor = EmeraldEco,
    sourceUrl = "https://kordizade.com/articles/",
  ),
  IRAN_STEELMAKING(
    titleFa = "روش‌های تولید فولاد در ایران (ahanmadan.com)",
    shortLabel = "فولاد ایران",
    accentColor = IronTerracotta,
    sourceUrl = "https://ahanmadan.com/blog/%D8%B1%D9%88%D8%B4-%D9%87%D8%A7%DB%8C-%D8%AA%D9%88%D9%84%DB%8C%D8%AF-%D9%81%D9%88%D9%84%D8%A7%D8%AF-%D8%AF%D8%B1-%D8%A7%DB%8C%D8%B1%D8%A7%D9%86/",
  ),
  PERED_DRI(
    titleFa = "فناوری بومی احیای مستقیم PERED",
    shortLabel = "فناوری PERED",
    accentColor = ChadormaluAmber,
    sourceUrl = "https://static2.tinn.ir/servev2/LIdB2U7p8csJ/hhF3zQUm1m4,/Pered.pdf",
  ),
}

data class TechnicalArticle(
  val id: String,
  val title: String,
  val category: ArticleSourceCategory,
  val sourceName: String,
  val sourceUrl: String,
  val readTimeBadge: String,
  val summary: String,
  val keyHighlights: List<String>,
  val sections: List<Pair<String, String>>,
  val relatedUnitIds: Set<String>,
  val relatedDisciplines: Set<TrainingDiscipline>,
)

object TechnicalArticlesRepository {

  val articles: List<TechnicalArticle> =
    listOf(
      TechnicalArticle(
        id = "art_kord_oil_cm_roi",
        title = "پایش وضعیت روغن توربین: سرمایه‌گذاری هوشمند یا هدررفت سرمایه؟",
        category = ArticleSourceCategory.KORDIZADE_CM,
        sourceName = "پژوهش‌های مهندسی پایش وضعیت (kordizade.com)",
        sourceUrl = ArticleSourceCategory.KORDIZADE_CM.sourceUrl,
        readTimeBadge = "مقاله ۱ • ۴ دقیقه",
        summary = "تحلیل بازگشت سرمایه (ROI) آزمایش‌های دوره‌ای روغن توربین، جلوگیری از تریپ‌های برنامه‌ریزی‌نشده و کاهش چشمگیر هزینه‌های تعمیرات اساسی بیرینگ‌ها و سروو ولوها.",
        keyHighlights =
          listOf(
            "تشخیص زودهنگام سایش یاتاقان‌ها پیش از وقوع آسیب فاجعه‌بار روتور",
            "کاهش مصرف روغن تازه و بهینه‌سازی زمان تعویض فیلترهای سیستم لوب‌اویل",
            "افزایش قابلیت اطمینان (Reliability) نیروگاه‌های گازی و بخار در پیک بار تابستان",
          ),
        sections =
          listOf(
            "چرا پایش وضعیت روغن هزینه نیست؟" to
              "در بسیاری از مجتمع‌های صنعتی، هزینه تست‌های آزمایشگاهی روغن (از جمله آنالیز طیف‌سنجی فلزات سایش، شمارش ذرات، تست ویسکوزیته، RPVOT و بررسی آب) در مقایسه با هزینه تنها یک ساعت توقف اضطراری توربین گاز V94.2 بسیار ناچیز است. پایش وضعیت منظم، تصویر دقیقی از سلامت شیمیایی روغن و وضعیت مکانیکی سیستم‌های گردان ارائه می‌دهد.",
            "شاخص‌های کلیدی تصمیم‌گیری" to
              "مقایسه روند تغییرات شاخص‌های RPVOT (عمر باقیمانده آنتی‌اکسیدان)، MPC (پتانسیل تشکیل وارنیش)، عدد اسیدی (TAN) و ذرات آهن/مس امکان زمان‌بندی دقیق تعمیرات پیش‌گویانه (PdM) را پیش از گیرکردن سروو ولوهای فرمان فراهم می‌کند.",
          ),
        relatedUnitIds = setOf("combined_cycle", "mining", "solar"),
        relatedDisciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.MECHANICAL),
      ),
      TechnicalArticle(
        id = "art_kord_varnish_insolubles",
        title = "ذرات نامحلول (Insolubles) و پدیده وارنیش (Varnish) در روغن توربین",
        category = ArticleSourceCategory.KORDIZADE_CM,
        sourceName = "پژوهش‌های مهندسی پایش وضعیت (kordizade.com)",
        sourceUrl = ArticleSourceCategory.KORDIZADE_CM.sourceUrl,
        readTimeBadge = "مقاله ۲ • ۵ دقیقه",
        summary = "شناخت کامل چرخه اکسیداسیون روغن، تشکیل لاک و وارنیش روی شیرهای سروو و خنک‌کننده‌ها و روش‌های حذف الکترواستاتیک (BCA) و شستشوی شیمیایی.",
        keyHighlights =
          listOf(
            "وارنیش حاصل پلیمریزاسیون محصولات اکسیداسیون روغن در نقاط سرد و پرفشار است",
            "فیلترهای مکانیکی معمولی قادر به جداسازی وارنیش محلول در دمای کارکرد نیستند",
            "فناوری تجمع بار متعادل (BCA / فیلتراسیون الکترواستاتیک) ذرات زیر میکرونی را جذب می‌کند",
          ),
        sections =
          listOf(
            "مکانیزم شکل‌گیری وارنیش" to
              "روغن توربین در تماس با حرارت بالا، هوا، رطوبت و کاتالیزورهای فلزی (مس و آهن) دچار اکسیداسیون می‌شود. محصولات قطبی اکسیداسیون تا زمانی که روغن گرم است به‌صورت محلول باقی می‌مانند، اما با افت دما در سروو ولوهای هیدرولیک فرمان یا مبدل‌های حرارتی ته‌نشین شده و لایه چسبناک وارنیش می‌سازند.",
            "علائم میدانی و راهکار کنترل" to
              "تاخیر در باز شدن IGV، نوسان فشار هیدرولیک تریپ، افزایش دمای یاتاقان و چسبندگی پمپ‌ها از نشانه‌های هشداردهنده وارنیش هستند. مطابق استاندارد ASTM D6224 پایش تست MPC و بهره‌گیری از یونیت‌های فیلتراسیون کیدنی‌لوپ الکترواستاتیک (BCA) بهترین روش پیشگیری است.",
          ),
        relatedUnitIds = setOf("combined_cycle", "steelmaking"),
        relatedDisciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.MECHANICAL, TrainingDiscipline.OPERATIONS),
      ),
      TechnicalArticle(
        id = "art_kord_esd_oil",
        title = "پدیده تخلیه الکترواستاتیکی (ESD) در سیستم‌های روغن و فیلترها",
        category = ArticleSourceCategory.KORDIZADE_CM,
        sourceName = "پژوهش‌های مهندسی پایش وضعیت (kordizade.com)",
        sourceUrl = ArticleSourceCategory.KORDIZADE_CM.sourceUrl,
        readTimeBadge = "مقاله ۳ • ۴ دقیقه",
        summary = "بررسی علل تجمع بار الکتریکی ناشی از عبور روغن با سرعت بالا از منافذ ریز المنت‌های فیلتر، جرقه الکتریکی داخلی و آسیب به مدیا و افزودنی‌های روغن.",
        keyHighlights =
          listOf(
            "روغن‌های پایه مدرن گروه II و III رسانایی الکتریکی بسیار پایینی دارند و مستعد تجمع بار هستند",
            "جرقه ESD باعث سوختگی موضعی مدیای فایبرگلاس فیلتر و تولید ذرات کربنی سیاه می‌شود",
            "ارتینگ مطمئن پوسته فیلتر و استفاده از المنت‌های رسانا (Anti-Static) راهکار کلیدی است",
          ),
        sections =
          listOf(
            "چگونه جرقه داخل سیستم روغن رخ می‌دهد؟" to
              "عبور سیال هیدروکربنی غیررسانا با سرعت زیاد از مدیاهای ظریف فیلتراسیون (مثلاً ۳ یا ۵ میکرون) بر اثر اصطکاک الکتریکی، بارهای ساکن مگاولتی تولید می‌کند. اگر پوسته فیلتر، اتصالات فلنجی یا خود مدیا به‌درستی به زمین متصل نباشد، اختلاف پتانسیل ایجادشده به‌صورت قوس الکتریکی تخلیه می‌شود.",
            "پیامدها و اقدامات پیشگیرانه" to
              "ESD علاوه بر پاره کردن لایه فیلتر و کاهش بتای جداسازی ذرات، رادیکال‌های آزاد تولید کرده و نرخ تخریب روغن و تولید وارنیش را به‌شدت تسریع می‌کند. اندازه‌گیری رسانایی روغن و استفاده از المنت‌های ضدالکتریسیته ساکن استاندارد راهکار ایمن این پدیده است.",
          ),
        relatedUnitIds = setOf("combined_cycle", "mining"),
        relatedDisciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.MECHANICAL, TrainingDiscipline.ELECTRICAL),
      ),
      TechnicalArticle(
        id = "art_kord_iso4406",
        title = "استاندارد تمیزی روغن ISO 4406، شمارش ذرات و منشأ ذرات کاتالیستی",
        category = ArticleSourceCategory.KORDIZADE_CM,
        sourceName = "پژوهش‌های مهندسی پایش وضعیت (kordizade.com)",
        sourceUrl = ArticleSourceCategory.KORDIZADE_CM.sourceUrl,
        readTimeBadge = "مقاله ۴ • ۴ دقیقه",
        summary = "تفسیر دقیق کد سه‌رقمی تمیزی روغن ISO 4406 (ذرات بزرگ‌تر از ۴، ۶ و ۱۴ میکرون)، اصول صحیح نمونه‌گیری از خط فعال و کنترل فلزات کاتالیستی.",
        keyHighlights =
          listOf(
            "کد سه‌رقمی مثلاً 16/14/11 بیانگر تعداد ذرات ≥4μm، ≥6μm و ≥14μm در هر میلی‌لیتر است",
            "افزایش هر ۱ واحد در کد ISO به معنای دو برابر شدن تعداد ذرات آلاینده در روغن است",
            "روغن نو در بشکه لزوماً تمیز نیست و باید پیش از تزریق به مخزن فیلتر شود",
          ),
        sections =
          listOf(
            "تفسیر کد تمیزی و اهمیت نمونه‌گیری" to
              "نمونه‌گیری از کف مخزن یا شیر تخلیه راکد نتیجه کاذب نشان می‌دهد؛ نمونه روغن توربین باید همیشه از مسیر در گردش (Active Line) بالادست فیلتر و با شستشوی قبلی بطری استاندارد گرفته شود تا کدهای ISO 4406 قابل اتکا باشند.",
            "اثر مخرب ذرات کاتالیستی و کف‌کنندگی" to
              "ذرات ریز مس و آهن نقش کاتالیزور اکسیداسیون را ایفا کرده و باعث کف‌کردن (Foaming) و افت فشار پمپ‌های اصلی و اضطراری لوب‌اویل می‌شوند. پایش هم‌زمان ذرات >4μm و >14μm بهترین معیار سلامت فیلتراسیون است.",
          ),
        relatedUnitIds = setOf("combined_cycle", "mining", "steelmaking"),
        relatedDisciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.MECHANICAL),
      ),
      TechnicalArticle(
        id = "art_kord_viscosity_isovg",
        title = "ویسکوزیته روغن توربین (ISO VG) و تحلیل تغییرات سینماتیکی و دینامیکی",
        category = ArticleSourceCategory.KORDIZADE_CM,
        sourceName = "پژوهش‌های مهندسی پایش وضعیت (kordizade.com)",
        sourceUrl = ArticleSourceCategory.KORDIZADE_CM.sourceUrl,
        readTimeBadge = "مقاله ۵ • ۳ دقیقه",
        summary = "اهمیت گرانروی استاندارد (ISO VG 32 و 46) در تشکیل فیلم هیدرودینامیکی یاتاقان‌های ژورنال و تراست، و تشخیص علل افت یا افزایش ویسکوزیته.",
        keyHighlights =
          listOf(
            "ویسکوزیته مهم‌ترین خاصیت فیزیکی روانکار برای تحمل بار روتور توربین است",
            "کاهش بیش از ۵ تا ۱۰٪ ویسکوزیته خطر تماس فلز با فلز در یاتاقان‌ها را ایجاد می‌کند",
            "افزایش ویسکوزیته اغلب نشانه اکسیداسیون شدید، تجمع وارنیش یا اختلاط روغن اشتباه است",
          ),
        sections =
          listOf(
            "تفاوت ویسکوزیته سینماتیکی (cSt) و دینامیکی (cP)" to
              "در آزمایشگاه‌های نیروگاهی، گرانروی سینماتیکی روغن معمولاً در دو دمای استاندارد ۴۰°C و ۱۰۰°C بر حسب سانتی‌استوک (cSt) اندازه‌گیری می‌شود تا شاخص ویسکوزیته (VI) و پایداری برشی آن مشخص گردد.",
            "تحلیل انحراف ویسکوزیته در بهره‌برداری" to
              "افت ناگهانی گرانروی می‌تواند ناشی از اختلاط سوخت/حلال یا شکست پلیمرهای بهبوددهنده باشد، در حالی که افزایش پیوسته آن همراه با رشد TAN نشان‌دهنده پیری حرارتی و اکسیداسیون روغن در دماهای بالای بیرینگ‌های توربین گاز است.",
          ),
        relatedUnitIds = setOf("combined_cycle", "mining"),
        relatedDisciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.MECHANICAL, TrainingDiscipline.OPERATIONS),
      ),
      TechnicalArticle(
        id = "art_kord_oil_filter_itp",
        title = "نکات کلیدی تنظیم قرارداد خرید فیلتر روغن، ISO 2943 و تست‌های ITP",
        category = ArticleSourceCategory.KORDIZADE_CM,
        sourceName = "پژوهش‌های مهندسی پایش وضعیت (kordizade.com)",
        sourceUrl = ArticleSourceCategory.KORDIZADE_CM.sourceUrl,
        readTimeBadge = "مقاله ۶ • ۵ دقیقه",
        summary = "الزامات فنی تدوین شرح کار خرید المنت فیلترهای بومی و وارداتی، تست نقطه حباب، استحکام فروپاشی تفاضلی (Collapse) و بررسی دریچه تنفس هوا.",
        keyHighlights =
          listOf(
            "ذکر نسبت جداسازی دقیق (βx ≥ 200 یا ۱۰۰۰) به‌جای عدد میکرون اسمی بدون استاندارد",
            "الزام آزمون‌های استاندارد ISO 2942 (یکپارچگی ساخت) و ISO 2941 (مقاومت فروپاشی)",
            "بازرسی دوره‌ای Air Breather و فیلتر تنفس مخزن روغن برای جلوگیری از ورود گردوغبار و رطوبت",
          ),
        sections =
          listOf(
            "اشتباهات رایج در مهندسی معکوس و خرید فیلتر" to
              "اکتفا به ابعاد ظاهری در سفارش ساخت فیلتر باعث تغییر افت فشار اولیه (ΔP) و عدم تحمل اختلاف فشار بالا هنگام استارت سرد روغن می‌شود. لازم است پیش از خرید، دفترچه فنی (ITP) شامل گواهی تست مدیا، نوع چسب مقاوم حرارتی و نوع آب‌بند Viton مشخص شود.",
            "نقش تنفس‌گیر مخزن (Air Breather)" to
              "حتی بهترین فیلترهای خط اصلی نیز در صورت مسدود شدن یا اشباع رطوبت‌گیر تنفس مخزن مخزن اصلی لوب‌اویل نمی‌توانند مانع ورود ذرات سیلیس کویر و رطوبت به داخل تانک روغن شوند.",
          ),
        relatedUnitIds = setOf("combined_cycle", "mining", "steelmaking"),
        relatedDisciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.MECHANICAL),
      ),
      TechnicalArticle(
        id = "art_kord_v942_air_intake",
        title = "فیلتراسیون هوای ورودی توربین گازی V94.2 و جلوگیری از فرسایش و FOD",
        category = ArticleSourceCategory.KORDIZADE_CM,
        sourceName = "پژوهش‌های مهندسی پایش وضعیت (kordizade.com)",
        sourceUrl = ArticleSourceCategory.KORDIZADE_CM.sourceUrl,
        readTimeBadge = "مقاله ۷ • ۴ دقیقه",
        summary = "حفاظت از پره‌های کمپرسور محوری SGT5-2000E در مناطق کویری در برابر سایش ذرات شن (Erosion)، رسوب‌گذاری (Fouling) و آسیب اشیاء خارجی (FOD).",
        keyHighlights =
          listOf(
            "هر واحد V94.2 بیش از ۵۰۰ کیلوگرم بر ثانیه هوا می‌مکد و کوچک‌ترین نشتی فیلتر فاجعه‌بار است",
            "پایش اختلاف فشار مرحله‌ای فیلترها و سلامت واشرهای آب‌بند قاب‌ها در بازرسی‌های روزانه",
            "انتخاب مدیای چندمرحله‌ای مناسب طوفان‌های گردوغبار مناطق بیابانی یزد و اردکان",
          ),
        sections =
          listOf(
            "چالش محیط‌های کویری برای کمپرسور توربین گاز" to
              "ورود ذرات ریز سیلیس از فیلترها باعث رسوب روی پره‌های ردیف اول کمپرسور (افت توان و راندمان و افزایش مصرف ویژه سوخت) و در صورت درشت‌تر بودن ذرات، سبب سایش لبه حمله پره‌ها و خطر سرج کمپرسور می‌شود.",
            "نکات بهره‌برداری و جلوگیری از FOD" to
              "بازرسی دقیق فنرهای نگهدارنده، پیچ‌های محفظه فیلترها، توری حفاظتی ورودی (Trash Screen) و رعایت نظم کارگاهی داخل فیلترهاوس پس از هر شستشو یا تعویض فیلتر برای پیشگیری قطعی از آسیب جسم خارجی (FOD) حیاتی است.",
          ),
        relatedUnitIds = setOf("combined_cycle"),
        relatedDisciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.MECHANICAL),
      ),
      TechnicalArticle(
        id = "art_kord_vibration_iso10816",
        title = "مبانی ارتعاشات ماشین‌آلات دوار، پدیده رزونانس و استاندارد ISO 10816",
        category = ArticleSourceCategory.KORDIZADE_CM,
        sourceName = "پژوهش‌های مهندسی پایش وضعیت (kordizade.com)",
        sourceUrl = ArticleSourceCategory.KORDIZADE_CM.sourceUrl,
        readTimeBadge = "مقاله ۸ • ۵ دقیقه",
        summary = "درک فرکانس‌های طبیعی، اجتناب از سرعت بحرانی در توربین‌ها، پمپ‌های BFWP و فن‌ها، و پایش زون‌های ایمنی A/B/C/D استاندارد ISO 10816 / 20816.",
        keyHighlights =
          listOf(
            "تفاوت سرعت بحرانی اول و دوم روتور در حین Run-Up و Coast-Down توربین",
            "جداسازی عیب نابالانسی (1X)، ناهم‌محوری (2X)، لقی مکانیکی و خرابی بیرینگ در طیف FFT",
            "پایش پیوسته جابجایی شفت با سنسورهای Eddy Current روی رک VM600",
          ),
        sections =
          listOf(
            "مفهوم رزونانس و اهمیت عبور سریع از سرعت‌های بحرانی" to
              "هر شفت و سازه دوار دارای فرکانس طبیعی مشخصی است. هنگامی که سرعت دورانی ماشین به فرکانس طبیعی سازه نزدیک شود، دامنه ارتعاش به شدت تشدید (Resonance) می‌شود. در سیستم کنترل توربین SGT5-2000E محدودیت ماندگاری روی سرعت‌های بحرانی اعمال می‌شود تا خستگی شفت رخ ندهد.",
            "کاربرد عملی استاندارد ISO 10816 / ISO 20816" to
              "پایش سرعت ارتعاش (mm/s RMS) در یاتاقان پمپ‌های آب تغذیه (BFWP)، فن‌های ACC و موتورهای سنگ‌شکن معدن امکان تشخیص زودهنگام زون احتیاط (C) و اقدام اصلاحی پیش از رسیدن به سطح تریپ اضطراری (D) را فراهم می‌کند.",
          ),
        relatedUnitIds = setOf("combined_cycle", "mining", "pelletizing"),
        relatedDisciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.MECHANICAL, TrainingDiscipline.INSTRUMENTATION),
      ),
      TechnicalArticle(
        id = "art_kord_v942_burners",
        title = "نکات تخصصی بازدیدهای دوره‌ای برنرهای هیبرید توربین گازی V94.2",
        category = ArticleSourceCategory.KORDIZADE_CM,
        sourceName = "پژوهش‌های مهندسی پایش وضعیت (kordizade.com)",
        sourceUrl = ArticleSourceCategory.KORDIZADE_CM.sourceUrl,
        readTimeBadge = "مقاله ۹ • ۵ دقیقه",
        summary = "چک‌لیست مهندسی بازرسی مسیر گاز داغ، کاشی‌های سرامیکی محفظه احتراق (Heat Shields)، برنرها، اسویرلرها و پیشگیری از Humming احتراق.",
        keyHighlights =
          listOf(
            "کنترل ترک‌خوردگی، جابجایی و لقی کاشی‌های سرامیکی دو محفظه احتراق سیلو-تایپ",
            "بازرسی نازل‌های سوخت گاز و گازوئیل و تنظیم دقیق زاویه چرخش‌دهنده‌ها (Swirlers)",
            "بررسی اثر تغییرات کیفیت سوخت و دمای شعله بر لرزش محفظه احتراق (Combustion Humming)",
          ),
        sections =
          listOf(
            "اجزای حساس مسیر احتراق در V94.2" to
              "توربین گازی V94.2 دارای دو محفظه احتراق عمودی در طرفین با ۸ برنر هیبرید در هر محفظه است. در بازدیدهای دوره‌ای (CI / HGPI)، تمیزی نازل‌های پایلوت و پری‌میکس، سلامت لوله‌های شعله (Flame Tube) و اتصال دقیق پیستون‌رینگ‌های کاشی سرامیکی باید موشکافانه کنترل شود.",
            "تأثیر بر دماهای اگزوز و یکنواختی احتراق" to
              "کوچک‌ترین گرفتگی یا فرسایش در یکی از برنرها باعث اختلاف دمای اگزوز (OTC Spread) بین ترموکوپل‌های خروجی توربین و تحمیل تنش حرارتی نامتقارن روی پره‌های ردیف اول توربین می‌شود.",
          ),
        relatedUnitIds = setOf("combined_cycle"),
        relatedDisciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.MECHANICAL),
      ),
      TechnicalArticle(
        id = "art_ahanmadan_routes_overview",
        title = "روش‌های تولید فولاد در ایران: مقایسه زنجیره کوره بلند و احیای مستقیم",
        category = ArticleSourceCategory.IRAN_STEELMAKING,
        sourceName = "پایگاه تخصصی آهن‌معدن (ahanmadan.com)",
        sourceUrl = ArticleSourceCategory.IRAN_STEELMAKING.sourceUrl,
        readTimeBadge = "مقاله ۱۰ • ۶ دقیقه",
        summary = "تحلیل جامع دو مسیر اصلی تولید فولاد خام در ایران شامل روش کوره بلند (BF-BOF) و روش احیای مستقیم + کوره قوس الکتریکی (DRI-EAF) و جایگاه استراتژیک چادرملو.",
        keyHighlights =
          listOf(
            "بیش از ۸۵ تا ۹۰ درصد فولاد ایران از مسیر احیای مستقیم (آهن اسفنجی) و کوره قوس الکتریکی تولید می‌شود",
            "روش کوره بلند نیازمند زغال‌سنگ کک‌شو و سنگ‌آهن دانه‌بندی/سینتر بوده و مصرف انرژی و آلایندگی بالاتری دارد",
            "زنجیره معدن ← کنسانتره ← گندله ← آهن اسفنجی ← شمش در مجتمع اردکان چادرملو الگوی پیشرو کشور است",
          ),
        sections =
          listOf(
            "مسیر اول: کوره بلند و کنورتور اکسیژنی (BF-BOF)" to
              "در این روش سنتی که پیشگام آن ذوب‌آهن اصفهان است، سنگ‌آهن و گندله به همراه کک متالورژی و سنگ‌آهک وارد کوره بلند می‌شوند تا چدن مذاب تولید شود و سپس در کنورتور دمیده شده با اکسیژن به فولاد تبدیل می‌گردد. محدودیت ذخایر زغال‌سنگ کک‌شو و انتشار بالاتر CO₂ گسترش این روش را در ایران محدود کرده است.",
            "مسیر دوم: احیای مستقیم (DRI) و کوره قوس الکتریکی (EAF)" to
              "به دلیل دسترسی مناسب ایران به منابع گاز طبیعی، فناوری احیای مستقیم با گاز (مانند مگامدول MIDREX و فناوری بومی PERED) جایگاه غالب تولید فولاد کشور را در اختیار دارد. در این مسیر گندله سنگ‌آهن در حالت جامد با گاز احیاکننده H₂ و CO به آهن اسفنجی با عیار آهن بالا تبدیل شده و سپس در کوره قوس الکتریکی (EAF) ذوب و در LF و CCM به شمش بیلت و بلوم تبدیل می‌شود.",
          ),
        relatedUnitIds = setOf("steelmaking", "pelletizing", "mining", "company_ghadir", "company_arfa"),
        relatedDisciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.MECHANICAL),
      ),
      TechnicalArticle(
        id = "art_ahanmadan_eaf_induction_chain",
        title = "کوره قوس الکتریکی (EAF)، کوره القایی و شاخص‌های اقتصادی زنجیره فولاد ایران",
        category = ArticleSourceCategory.IRAN_STEELMAKING,
        sourceName = "پایگاه تخصصی آهن‌معدن (ahanmadan.com)",
        sourceUrl = ArticleSourceCategory.IRAN_STEELMAKING.sourceUrl,
        readTimeBadge = "مقاله ۱۱ • ۴ دقیقه",
        summary = "نقش آهن اسفنجی، قراضه و انرژی برق در کوره‌های EAF و القایی، مزیت‌های زیست‌محیطی DRI-EAF و ارزش افزوده تکمیل زنجیره در کارخانه‌های داخلی.",
        keyHighlights =
          listOf(
            "انعطاف‌پذیری بالا در ترکیب شارژ آهن اسفنجی (تا ۱۰۰٪ در مگاپلنت‌های ایران) و قراضه",
            "کاهش حدود ۴۰ تا ۵۰ درصدی آلایندگی کربنی در مقایسه با روش کوره بلند زغال‌سنگ‌سوز",
            "اهمیت حیاتی پایداری شبکه برق و نیروگاه‌های اختصاصی (مانند نیروگاه سرو و خورشیدی) برای EAF",
          ),
        sections =
          listOf(
            "فرآیند ذوب در کوره قوس الکتریکی و پالایش LF" to
              "در فولادسازی‌های مدرن ایران مانند مجتمع اردکان چادرملو و فولاد ارفع، شارژ پیوسته آهن اسفنجی داغ یا سرد در کوره EAF با قوس الکترودهای گرافیتی ذوب می‌شود و سپس مذاب در کوره پاتیلی (LF) با تزریق آرگون و فروآلیاژها به آنالیز دقیق شیمیایی و دمایی جهت ریخته‌گری مداوم (CCM) می‌رسد.",
            "آینده صنعت فولاد و برق اختصاصی" to
              "از آنجا که کوره قوس الکتریکی مصرف‌کننده عمده انرژی الکتریکی است، احداث نیروگاه‌های سیکل ترکیبی و خورشیدی در جوار مجتمع‌های فولادی (همچون الگوی خودتامینی انرژی در کچاد) کلید استمرار تولید بدون محدودیت شبکه در فصل اوج مصرف است.",
          ),
        relatedUnitIds = setOf("steelmaking", "company_arfa", "company_arfa_substation", "company_sarmad"),
        relatedDisciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.ELECTRICAL, TrainingDiscipline.OPERATIONS),
      ),
      TechnicalArticle(
        id = "art_pered_dri_tech",
        title = "فناوری بومی احیای مستقیم «پِرِد» (PERED): مهندسی ایرانی، ثبت بین‌المللی و صرفه‌جویی انرژی",
        category = ArticleSourceCategory.PERED_DRI,
        sourceName = "گزارش تخصصی فناوری بومی PERED (static2.tinn.ir / Pered.pdf)",
        sourceUrl = ArticleSourceCategory.PERED_DRI.sourceUrl,
        readTimeBadge = "مقاله ۱۲ • ۶ دقیقه",
        summary = "معرفی کامل تکنولوژی بومی PERED (Persian Reduction) ثبت‌شده در آلمان و ایران، نوآوری داکت‌های دوقلوی تزریق گاز، صرفه‌جویی ۱۰ تا ۲۰٪ آب و انرژی و پروژه‌های صنعتی.",
        keyHighlights =
          listOf(
            "توسعه‌یافته توسط مهندسان ایرانی (MME) و ثبت اختراع بین‌المللی در آلمان و ایران (۱۳۸۶/۲۰۰۷)",
            "تزریق گاز احیاکننده از دو داکت مجزا برای همگنی کامل جریان گاز و حذف نقاط مرده کوره",
            "لوله تغذیه مرکزی گندله و حذف کلاسترشکن‌های اضافی با ۱۰ تا ۲۰٪ مصرف کمتر آب، برق و گاز",
            "دستیابی سریع‌تر به متالیزاسیون بالای ۹۵٪ با کنترل دقیق کربن در محصولات DRI / HBI / HDRI",
          ),
        sections =
          listOf(
            "نوآوری‌های فنی فناوری PERED نسبت به روش‌های کلاسیک" to
              "در کوره شفت احیای مستقیم PERED، به‌جای یک مسیر منفرد، گاز احیاکننده از دو داکت مجزا و به‌صورت کاملاً متقارن وارد بستر گندله می‌شود که باعث توزیع یکنواخت دما و واکنش شیمیایی در کل مقطع کوره و افزایش راندمان تبدیل Fe₂O₃ به آهن اسفنجی با متالیزاسیون بیش از ۹۵ درصد می‌گردد. همچنین طراحی جدید تغذیه مرکزی گندله، احتمال چسبندگی کلوخه (Clustering) را به حداقل می‌رساند.",
            "صرفه‌جویی منابع و پروژه‌های اجرایی داخل و خارج کشور" to
              "بهینه‌سازی حلقه ریفرمینگ، ریکاوری حرارتی و چرخش گاز در فرآیند PERED موجب کاهش ۱۰ تا ۲۰ درصدی مصرف آب، برق و گاز طبیعی در هر تن آهن اسفنجی شده است. این فناوری بومی با موفقیت در پروژه‌های بزرگ فولادی ایران از جمله فولاد شادگان، میانه، غدیر نی‌ریز، بافت، توسعه فولاد خوزستان و همچنین در پروژه بین‌المللی تای‌یوان چین به بهره‌برداری رسیده است.",
          ),
        relatedUnitIds = setOf("pelletizing", "steelmaking", "company_ghadir", "company_arfa"),
        relatedDisciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.MECHANICAL),
      ),
    )

  fun filterArticles(
    category: ArticleSourceCategory = ArticleSourceCategory.ALL,
    query: String = "",
  ): List<TechnicalArticle> {
    val q = query.trim().lowercase()
    return articles.filter { art ->
      val catMatch = category == ArticleSourceCategory.ALL || art.category == category
      val textMatch =
        q.isEmpty() ||
          art.title.lowercase().contains(q) ||
          art.summary.lowercase().contains(q) ||
          art.sourceName.lowercase().contains(q) ||
          art.sections.any { it.first.lowercase().contains(q) || it.second.lowercase().contains(q) }
      catMatch && textMatch
    }
  }

  fun forUnit(unitId: String): List<TechnicalArticle> {
    val exact = articles.filter { unitId in it.relatedUnitIds }
    return exact.ifEmpty { articles }
  }

  fun forDiscipline(discipline: TrainingDiscipline): List<TechnicalArticle> {
    if (discipline == TrainingDiscipline.COMPLETE) return articles
    return articles.filter { discipline in it.relatedDisciplines }.ifEmpty { articles }
  }
}
