package com.example.model

import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.IndustrialCyan

internal fun buildElectricalAndPidPdfCourses(): List<PdfTrainingCourse> =
  listOf(
    PdfTrainingCourse(
      id = "pdf_sld_common_gt_st",
      title = "دوره ۶: نقشه‌های تک‌خطی برق (Key SLD Common، G11/12 و بلوک بخار 2GTG/1STG)",
      sourceDocumentTitle = "نقشه‌های Key SLD Common، GT 11-12/21-22 و Steam Key SLD (ساختار عمومی بلوک بخار)",
      pageCountBadge = "۳ نقشه مرجع SLD • ۴ درس",
      authorsOrOrigin = "مستندات مهندسی برق نیروگاه سیکل ترکیبی (کدگذاری ۶.۶kV، ۴۰۰V و ۲۲۰/۲۴V DC)",
      overview = "تحلیل جامع توزیع برق مصرف داخلی Common، شینه‌های ۶.۶kV و ۴۰۰V توربین‌های گاز G11/G12 (11/12) و G21/G22 (21/22)، بویلرهای HRSG، واحد بخار S1/S2 (10/20) و کندانسور هوایی ACC.",
      accentColor = IndustrialCyan,
      imageRes = R.drawable.img_eq_substation_tx_1796577611826,
      lessons =
        listOf(
          PdfLessonSection(
            id = "sld_1",
            title = "درس ۱: تابلوهای فشار متوسط (۶.۶kV) و فشار ضعیف عمومی سایت (Common Switchgear)",
            summary = "توزیع شینه‌های 00BCC/00BCD در ساختمان UCA تا تابلوهای LV شماره ۱ تا ۳.",
            keyPoints =
              listOf(
                "تابلوی فشار متوسط عمومی ۶.۶kV شامل شینه‌های 00BCC و 00BCD مستقر در ساختمان UCA بوده و تغذیه ترانس‌های مصرف عمومی را برعهده دارد.",
                "تابلوهای فشار ضعیف عادی شامل Common LV Switchboard No.1 (00BHA / 00BHB)، No.2 (00BHC / 00BHD) و No.3 (00BHE) هستند.",
                "تابلوهای اختصاصی محوطه شامل 00BHG (ساختمان توربین گاز T-H)، 00BJJ (هوای فشرده)، 00EGA/C/D (ایستگاه تخلیه و پمپاژ سوخت)، 00GBB (تصفیه‌خانه WTP MCC)، 00LBJ01/02 (بویلرهای کمکی ۱ و ۲) و 00UGV00GP101 (تصفیه فاضلاب STP) می‌باشند.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-ELC-SLD-COM",
          ),
          PdfLessonSection(
            id = "sld_2",
            title = "درس ۲: شبکه اضطراری عمومی، Static Switch (UPS) و باتری‌خانه‌های ۲۲۰V / ۲۴V DC",
            summary = "تابلوهای 00BMA–D، کلید استاتیک 00BRA و رکتیفایرهای دوبل ۱۰۰٪ 00BUB/C و 00BUD/E.",
            keyPoints =
              listOf(
                "بخش اضطراری عمومی شامل Station Emergency LV Switchboards (00BMA / 00BMB) و تابلوهای 00BMC / 00BMD است.",
                "شینه 00BRA با کلید استاتیک (Static Switch) تغذیه بدون وقفه مصرف‌کننده‌های حساس ابزاردقیق و سرورها را تضمین می‌کند.",
                "سیستم ۲۲۰ ولت DC عمومی دارای دو بانک باتری و شارژر ۲×۱۰۰٪ با کد 00BUB و 00BUC و سیستم ۲۴ ولت DC شامل تابلوهای 00BUD و 00BUE است.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-ELC-SLD-COM",
          ),
          PdfLessonSection(
            id = "sld_3",
            title = "درس ۳: نقشه تک‌خطی مصرف داخلی واحدهای گازی (G11/12 و G21/22)",
            summary = "ساختمان E-Container، ترانس‌های کمکی ۱۱/۱۲BAC01 و شینه‌های ۱۱/۱۲BJA و DC (بلوک ۲: ۲۱/۲۲).",
            keyPoints =
              listOf(
                "هر توربین گاز دارای تابلوی فشار متوسط ۶.۶kV اختصاصی 11BBE و 12BBE (در بلوک ۲: 21BBE و 22BBE) مستقر در E-Container و تجهیزات ۱۱/۱۲BAC01 و ۱۱/۱۲BBT11 است.",
                "بویلرهای HRSG 11 و HRSG 12 توسط تابلوهای فشار ضعیف 11BJA/11BJB و 12BJA/12BJB به همراه فیدرهای موتوروالوها (MOV) تغذیه می‌شوند.",
                "مصرف ۲۲۰V DC هر واحد گازی با دو باتری و شارژر A/B تحت کدهای 11BUB–11BUE (واحد ۱۱) و 12BUB–12BUE (واحد ۱۲) حفاظت می‌گردد (بلوک ۲: 21/22BUB–E).",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-ELC-SLD-BLK",
          ),
          PdfLessonSection(
            id = "sld_4",
            title = "درس ۴: نقشه تک‌خطی بلوک بخار 2GTG/1STG و کندانسور هوایی ACC",
            summary = "معماری عمومی بلوک بخار: تابلوهای 10BBE01/02، 10BFA–F، 10BJA–E و 10BMA/B.",
            keyPoints =
              listOf(
                "واحد بخار STG دارای دو باس ۶.۶kV اصلی 10BBE01 و 10BBE02 جهت تغذیه پمپ‌های سنگین BFWP و CEP است.",
                "تابلوهای LV اصلی بخار شامل 10BFA / 10BFB و ۴ تابلوی تغذیه فن‌های ACC شامل 10BFC / 10BFD و 10BFE / 10BFF است.",
                "تابلوهای کمکی 10BJA (واحد بخار)، 10BJC / 10BJD (خنک‌کاری اصلی و کمکی)، 10BJE (پولیشینگ کندانس CPP)، 10BMA / 10BMB (اضطراری STG)، 10BRA (UPS بخار) و باتری‌های 10BUB–10BUG (از جمله 10BUD برای ACC و 10BUE برای خنک‌کن کمکی) ساختار تغذیه را تکمیل می‌کنند.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-ELC-SLD-BLK",
          ),
        ),
    ),
    PdfTrainingCourse(
      id = "pdf_pid_isa_symbols",
      title = "دوره ۷: نقشه‌خوانی مهندسی P&ID و استاندارد بین‌المللی ANSI/ISA-5.1",
      sourceDocumentTitle = "جزوه جامع نقشه‌خوانی صنعتی P&ID و استاندارد کدگذاری ابزاردقیق ISA S5.1",
      pageCountBadge = "۱۲ صفحه • ۵ درس کلیدی",
      authorsOrOrigin = "آموزش تخصصی نقشه‌خوانی پایپینگ و ابزاردقیق نیروگاهی",
      overview = "شناخت انواع نقشه‌های فرآیندی از BFD تا P&ID، نحوه قرائت دایره‌های ابزاردقیق، جدول کامل ۲۶ حرفی ISA S5.1، نماد شیرها، خطوط و ساختار استاندارد کد تجهیزات.",
      accentColor = ChadormaluAmber,
      imageRes = R.drawable.img_combined_cycle_plant,
      lessons =
        listOf(
          PdfLessonSection(
            id = "pid_1",
            title = "درس ۱: سلسله‌مراتب مدارک مهندسی (BFD، FD، PFD و P&ID)",
            summary = "کاربرد هر نقشه از طراحی مفهومی تا مطالعات ایمنی HAZOP و بهره‌برداری میدانی.",
            keyPoints =
              listOf(
                "BFD (Block Flow Diagram): ساده‌ترین نمای بلوکی ورودی و خروجی واحدها بدون جزئیات لوله یا کنترل.",
                "PFD (Process Flow Diagram): نمایش تجهیزات اصلی، جریان سیال، فشار، دما و دبی طراحی و لوپ‌های کنترلی کلان.",
                "P&ID (Piping & Instrumentation Diagram): نقشه مرجع بهره‌برداری شامل سایز و کلاس تمام لوله‌ها، شیرها، تمام حلقه‌های ابزاردقیق و مبنای تحلیل خطر HAZOP / HAZID.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-TRB-SYS-SGT5",
          ),
          PdfLessonSection(
            id = "pid_2",
            title = "درس ۲: هندسه دایره‌ها و نمادهای محل نصب ابزاردقیق در P&ID",
            summary = "تفکیک تجهیز میدانی، روی تابلوی اتاق کنترل، پشت تابلو و PLC/DCS.",
            keyPoints =
              listOf(
                "دایره ساده بدون خط: تجهیز نصب‌شده در فیلد (Local / Field Mounted).",
                "دایره با یک خط افقی ممتد وسط: ابزار نصب‌شده روی تابلوی اصلی اتاق کنترل در دسترس اپراتور.",
                "دایره با خط افقی نقطه‌چین: تجهیز نصب‌شده در پشت تابلو (Behind Panel) و غیرقابل دسترسی مستقیم اپراتور.",
                "مربع دربردارنده دایره: نمایش نشانگر یا کنترلر منطقی پیاده‌سازی‌شده در DCS/PLC؛ لوزی برای سیستم حفاظت ایمنی (SIS/ESD).",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-TRB-TSI-VM600",
          ),
          PdfLessonSection(
            id = "pid_3",
            title = "درس ۳: جدول کامل حروف استاندارد ISA S5.1 (حروف اول و حروف بعدی A تا Z)",
            summary = "قواعد خواندن تگ‌هایی مثل PT، LCV، PDT، TSHH، XY و ZV در چند ثانیه.",
            keyPoints =
              listOf(
                "حروف اول متغیر فرآیند: A آنالیز، C هدایت‌الکتریکی، D دانسیته، E ولتاژ، F دبی، H دستی، I جریان، J توان، L سطح، P فشار، S سرعت/فرکانس، T دما، V ویسکوزیته/لرزش، W وزن، Z موقعیت.",
                "حروف بعدی عملکردی: A آلارم، C کنترلر، E المنت حسگر، G گیج چشمی، I نشانگر، R ثبات، S سوئیچ/ایمنی، T ترنسمیتر، V شیر، Y رله/محاسبه‌گر.",
                "اصلاح‌کننده‌ها: D تفاضلی (مثلاً PDT)، F نسبتی، HH/LL بسیار بالا/پایین، I اینترلاک، Q انتگرال‌گیر و X محور/محاسبه ویژه.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-TRB-TSI-VM600",
          ),
          PdfLessonSection(
            id = "pid_4",
            title = "درس ۴: علائم شیرها، عملگرها، اریفیس، ونتوری و مبدل‌های استاندارد P&ID",
            summary = "شناسایی Gate، Globe، Ball، Butterfly، Check Valve، اکچویتور پنوماتیک/موتوری و کد لوله.",
            keyPoints =
              listOf(
                "کد خط پایپینگ استاندارد: BRnnn-fl-diam-cl-f (نوع شاخه، شماره ردیف، کد سیال، قطر اسمی، کلاس فشار و نوع عایق‌بندی؛ مانند CWS آب خنک‌کن رفت، CWR برگشت، DR تخلیه).",
                "اکچویتور دیافراگمی (نیم‌دایره بالا) پنوماتیک، علامت M داخل دایره عملگر برقی (MOV) و نشان پیستون عملگر هیدرولیک.",
                "نام‌گذاری تجهیزات در نقشه‌های استاندارد نیروگاهی طبق قالب XY-MBA10 AAD02 برای شناسایی دقیق سیستم، زیرسیستم، کلاس و شماره تجهیز.",
              ),
            relatedEquipmentCode = "CH-IND-CCPP-STM-BPP-HPLP",
          ),
        ),
    ),
  )
