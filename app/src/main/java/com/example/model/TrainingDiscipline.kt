package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

enum class TrainingDiscipline(
  val title: String,
  val shortTitle: String,
  val subtitle: String,
  val badgeText: String,
  val accentColor: Color,
  val imageRes: Int,
  val testTag: String,
) {
  COMPLETE(
    title = "آموزش کامل",
    shortTitle = "آموزش کامل",
    subtitle = "تمامی ۲۰ دوره PDF تمام‌متن، درختواره کامل CH/KKS، برنامه بدو استخدام، واژه‌نامه و دیتاشیت",
    badgeText = "۲۰ دوره + جامع",
    accentColor = IndustrialCyan,
    imageRes = R.drawable.img_combined_cycle_plant,
    testTag = "training_track_complete",
  ),
  OPERATIONS(
    title = "آموزش بهره‌برداری",
    shortTitle = "بهره‌برداری",
    subtitle = "جزوه کامل توربین گاز V94.2، توربین بخار، بویلر HRSG، پمپ BFWP، ACC، بای‌پس و خورشیدی",
    badgeText = "گاز و بخار + BOP",
    accentColor = EmeraldEco,
    imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
    testTag = "training_track_operations",
  ),
  ELECTRICAL(
    title = "آموزش الکتریک",
    shortTitle = "الکتریک",
    subtitle = "نقشه تک‌خطی SLD، ماشین‌های الکتریکی، باس‌های MV/LV، باتری‌خانه DC، تحریک و رله حفاظت",
    badgeText = "MV/LV • AVR • SLD",
    accentColor = ChadormaluAmber,
    imageRes = R.drawable.img_eq_substation_tx_1796577611826,
    testTag = "training_track_electrical",
  ),
  MECHANICAL(
    title = "آموزش مکانیک",
    shortTitle = "مکانیک",
    subtitle = "شیرها، فلنج و گسکت، پمپ/فن/کمپرسور، مدیریت دارایی CMMS/PM/RCM، دمونتاژ V94.2 و پایش وضعیت",
    badgeText = "تجهیزات دوار و CBM",
    accentColor = IronTerracotta,
    imageRes = R.drawable.img_eq_solar_wash_1796577611245,
    testTag = "training_track_mechanical",
  ),
  INSTRUMENTATION(
    title = "آموزش ابزار دقیق",
    shortTitle = "ابزار دقیق",
    subtitle = "P&ID ISA S5.1، تجهیز فیلد و کالیبراسیون، سیستم کنترل MAPCS، گاورنر STC/TSE و VM600",
    badgeText = "P&ID • MAPCS • TSE",
    accentColor = SolarSunGold,
    imageRes = R.drawable.img_arfa_substation,
    testTag = "training_track_instrumentation",
  ),
}

data class OnboardingSyllabusModule(
  val id: String,
  val moduleNumber: Int,
  val weekLabel: String,
  val title: String,
  val hours: Int,
  val days: Int,
  val isSpecialized: Boolean,
  val topics: List<String>,
  val disciplines: Set<TrainingDiscipline>,
  val relatedCourseId: String? = null,
)

object OnboardingSyllabusRepository {
  val modules: List<OnboardingSyllabusModule> =
    listOf(
      OnboardingSyllabusModule(
        id = "onb_01_socialization",
        moduleNumber = 1,
        weekLabel = "پیش از شروع دوره‌های تخصصی",
        title = "جامعه‌پذیری و آشنایی با سازمان",
        hours = 8,
        days = 1,
        isSpecialized = false,
        topics = listOf("معرفی شرکت، سند استراتژی، اهداف سازمان، فرهنگ سازمانی و انضباط ایمنی"),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS),
        relatedCourseId = "pdf_onboarding_syllabus",
      ),
      OnboardingSyllabusModule(
        id = "onb_02_gt_intro",
        moduleNumber = 2,
        weekLabel = "هفته اول",
        title = "آشنایی با توربین گاز V94.2 و تجهیزات جانبی",
        hours = 40,
        days = 5,
        isSpecialized = false,
        topics = listOf("ساختار KKS", "نقشه‌خوانی P&ID", "مبانی GTG و Auxiliary System", "ترمودینامیک توربین گاز"),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.MECHANICAL),
        relatedCourseId = "pdf_v94_2_ccpp",
      ),
      OnboardingSyllabusModule(
        id = "onb_03_sld",
        moduleNumber = 3,
        weekLabel = "هفته دوم",
        title = "آشنایی کلی با برق نیروگاه در سطح نقشه تک‌خطی S.L.D",
        hours = 8,
        days = 1,
        isSpecialized = false,
        topics = listOf("توضیحات کامل سیستم برق مصرف داخلی، ترانس‌ها، شینه‌های MV/LV و DC بر اساس نقشه SLD"),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.ELECTRICAL, TrainingDiscipline.OPERATIONS),
        relatedCourseId = "pdf_sld_common_gt_st",
      ),
      OnboardingSyllabusModule(
        id = "onb_04_elc_machines",
        moduleNumber = 4,
        weekLabel = "هفته دوم",
        title = "ماشین‌های الکتریکی",
        hours = 16,
        days = 2,
        isSpecialized = false,
        topics = listOf("مفاهیم پایه و عمومی ژنراتور", "الکتروموتورهای AC و DC", "ترانسفورماتورهای قدرت و توزیع"),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.ELECTRICAL),
        relatedCourseId = "pdf_drive_ccpp_notebook",
      ),
      OnboardingSyllabusModule(
        id = "onb_05_ic_base",
        moduleNumber = 5,
        weekLabel = "هفته دوم",
        title = "کنترل و ابزار دقیق (۱۶ ساعت مبانی + ۸ ساعت گاورنر و حفاظت)",
        hours = 24,
        days = 3,
        isSpecialized = false,
        topics = listOf(
          "مفاهیم پایه و عمومی پروسس، کنترل و ابزار دقیق در واحدهای صنعتی (۱۶ ساعت)",
          "گاورنر و حفاظت نیروگاه گازی V94.2 و منطق 2oo3 (۸ ساعت)",
        ),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.INSTRUMENTATION),
        relatedCourseId = "pdf_pid_isa_symbols",
      ),
      OnboardingSyllabusModule(
        id = "onb_06_valves_flanges",
        moduleNumber = 6,
        weekLabel = "هفته سوم",
        title = "آشنایی با شیرها، فلنج‌ها و گسکت",
        hours = 8,
        days = 1,
        isSpecialized = false,
        topics = listOf("مفاهیم پایه و عمومی انواع ولوها (Gate/Globe/Check/Butterfly/Control)، فلنج‌ها، گسکت‌ها و اصول عملکرد آن‌ها"),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.MECHANICAL),
        relatedCourseId = "pdf_pid_isa_symbols",
      ),
      OnboardingSyllabusModule(
        id = "onb_07_bop_pid",
        moduleNumber = 7,
        weekLabel = "هفته سوم",
        title = "آشنایی با سیستم‌های یوتیلیتی‌های مشترک نیروگاه با استفاده از P&ID",
        hours = 16,
        days = 2,
        isSpecialized = false,
        topics = listOf("توضیحات جامع مطابق با کلیات مدارک BOP (Balance of Plant): آب دمین، هوای فشرده، خنک‌کاری و سوخت"),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.INSTRUMENTATION),
        relatedCourseId = "pdf_pid_isa_symbols",
      ),
      OnboardingSyllabusModule(
        id = "onb_08_pumps_fans_comp",
        moduleNumber = 8,
        weekLabel = "هفته سوم",
        title = "پمپ، فن و کمپرسور",
        hours = 8,
        days = 1,
        isSpecialized = false,
        topics = listOf("مفاهیم عمومی و پایه پمپ‌ها (از جمله BFWP/CEP)، فن‌های خنک‌کننده و کمپرسورها و منحنی عملکرد آن‌ها"),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.MECHANICAL, TrainingDiscipline.OPERATIONS),
        relatedCourseId = "pdf_bfwp_pump",
      ),
      OnboardingSyllabusModule(
        id = "onb_09_fuel_combustion",
        moduleNumber = 9,
        weekLabel = "هفته سوم",
        title = "سوخت و احتراق",
        hours = 8,
        days = 1,
        isSpecialized = false,
        topics = listOf("آشنایی با مباحث سوخت گاز و گازوئیل و اصول احتراق جهت استفاده در مشعل‌ها و برنرهای هیبرید"),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.MECHANICAL),
        relatedCourseId = "pdf_drive_gas_book",
      ),
      OnboardingSyllabusModule(
        id = "onb_10_gt_operation",
        moduleNumber = 10,
        weekLabel = "هفته چهارم",
        title = "بهره‌برداری نیروگاه گازی V94.2",
        hours = 40,
        days = 5,
        isSpecialized = false,
        topics = listOf(
          "مطابق مدرک OPERATION توربین گاز، ژنراتور و سیستم‌های جانبی آن‌ها",
          "مدهای کنترلی توربین و OTC و محدودیت‌های کنترلی",
          "آماده‌سازی واحد برای راه‌اندازی از اتاق فرمان (CCR)",
          "کنترل واحد در حین بهره‌برداری و تغییر سوخت",
        ),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS),
        relatedCourseId = "pdf_v94_2_ccpp",
      ),
      OnboardingSyllabusModule(
        id = "onb_11_asset_mgmt",
        moduleNumber = 11,
        weekLabel = "هفته پنجم",
        title = "آشنایی با مدیریت دارایی‌های فیزیکی و نگهداری و تعمیرات",
        hours = 32,
        days = 4,
        isSpecialized = false,
        topics = listOf(
          "مدل نگهداری و تعمیرات سازمان",
          "تهیه برنامه‌های PM و CM",
          "نرم‌افزار CMMS — فرایند دستورکار و سایر فرایندهای تعمیراتی",
          "روش‌های نوین RBI - PMO - RCM",
          "شاخص‌های مدل نت سازمان",
        ),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.MECHANICAL),
        relatedCourseId = "pdf_onboarding_syllabus",
      ),
      OnboardingSyllabusModule(
        id = "onb_12_spec_ic",
        moduleNumber = 12,
        weekLabel = "هفته ششم (تخصصی ابزاردقیق)",
        title = "دوره تخصصی کنترل و ابزار دقیق (تئوری و عملی + راه‌اندازی)",
        hours = 40,
        days = 5,
        isSpecialized = true,
        topics = listOf(
          "پودمان ۱ (۸ ساعت): آشنایی با تجهیزات ابزاردقیق (تجهیزات فیلد: سنسورها، ترنسمیترها، پوزیشنرها و اکچویتورها)",
          "پودمان ۲ (۸ ساعت): اصول کالیبراسیون تجهیزات ابزاردقیق",
          "پودمان ۳ (۱۶ ساعت): راه‌اندازی سیستم کنترل MAPCS",
          "پودمان ۴ (۸ ساعت): راه‌اندازی گاورنر و پروتکشن و تست‌های مربوطه",
        ),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.INSTRUMENTATION),
        relatedCourseId = "pdf_st_stc_controller",
      ),
      OnboardingSyllabusModule(
        id = "onb_13_spec_elc",
        moduleNumber = 13,
        weekLabel = "هفته هفتم (تخصصی برق)",
        title = "دوره تخصصی پرسنل واحد برق (تئوری و عملی + راه‌اندازی)",
        hours = 48,
        days = 6,
        isSpecialized = true,
        topics = listOf(
          "پودمان ۱ (۸ ساعت): آشنایی با راه‌اندازی سیستم‌های الکتریک: کلیدهای MV و LV، باتری، باتری‌شارژر و اینورتر، موتورهای الکتریک",
          "پودمان ۲ (۱۶ ساعت): سیستم تحریک و راه‌انداز (AVR / SEE / SFC)",
          "پودمان ۳ (۸ ساعت): ژنراتور و تست‌های مربوطه، ترانس‌های قدرت و تست‌های مربوطه",
          "پودمان ۴ (۱۶ ساعت): تخصصی رله و حفاظت",
        ),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.ELECTRICAL),
        relatedCourseId = "pdf_sld_common_gt_st",
      ),
      OnboardingSyllabusModule(
        id = "onb_14_spec_mech",
        moduleNumber = 14,
        weekLabel = "هفته هشتم (تخصصی مکانیک)",
        title = "دوره تخصصی پرسنل واحد مکانیک (تئوری و عملی + راه‌اندازی)",
        hours = 48,
        days = 6,
        isSpecialized = true,
        topics = listOf(
          "پودمان ۱ (۱۶ ساعت): راه‌اندازی توربین گاز و سیستم‌های جانبی (پروسه راه‌اندازی و تست‌های مربوطه)",
          "پودمان ۲ (۸ ساعت): آموزش انجام بازدیدهای دوره‌ای توربین گاز (HGPI / CI / MI)",
          "پودمان ۳ (۸ ساعت): مروری بر اجزای داخلی توربین گاز (دمونتاژ + مونتاژ)",
          "پودمان ۴ (۸ ساعت + تکمیلی): مهارت‌های چهارگانه پایش وضعیت (اصول روانکاری، آنالیز روغن، ارتعاشات و CBM)",
        ),
        disciplines = setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.MECHANICAL),
        relatedCourseId = "pdf_v94_2_ccpp",
      ),
    )

  fun forDiscipline(discipline: TrainingDiscipline): List<OnboardingSyllabusModule> =
    if (discipline == TrainingDiscipline.COMPLETE) modules
    else modules.filter { discipline in it.disciplines }
}

fun buildOnboardingSyllabusCourse(): PdfTrainingCourse =
  PdfTrainingCourse(
    id = "pdf_onboarding_syllabus",
    title = "دوره ۲۰: سرفصل‌های دوره آموزشی بدو استخدام نیروگاه چادرملو (هفته ۰ تا ۸)",
    sourceDocumentTitle = "برنامه جامع آموزش بدو استخدام و تخصصی واحدهای بهره‌برداری، ابزاردقیق، برق و مکانیک",
    pageCountBadge = "۶ بخش جامع • ۳۱۲ ساعت آموزشی",
    authorsOrOrigin = "واحد آموزش و توسعه سرمایه انسانی نیروگاه چادرملو",
    overview = "نقشه راه کامل آموزش‌های عمومی و تخصصی نیروگاه چادرملو از جامعه‌پذیری و آشنایی با V94.2، SLD، ماشین‌های الکتریکی، شیرها، BOP، پمپ و کمپرسور، بهره‌برداری و مدیریت دارایی (CMMS/RCM) تا دوره‌های تخصصی عملی کنترل MAPCS، برق و مکانیک.",
    accentColor = IndustrialCyan,
    imageRes = R.drawable.img_combined_cycle_plant,
    lessons =
      listOf(
        PdfLessonSection(
          id = "onb_l1",
          title = "فصل ۱: نقشه راه کلی زمان‌بندی (هفته ۰ تا هفته ۸ — ۳۱۲ ساعت)",
          summary = "۱۴ عنوان درسی از جامعه‌پذیری (۸ ساعت) تا دوره‌های تخصصی ابزاردقیق (۴۰h)، برق (۴۸h) و مکانیک (۴۸h).",
          keyPoints =
            listOf(
              "پیش‌از شروع: جامعه‌پذیری (۸h) | هفته ۱: آشنایی V94.2 (۴۰h) | هفته ۲: SLD (۸h)، ماشین‌های الکتریکی (۱۶h)، کنترل و ابزاردقیق (۲۴h).",
              "هفته ۳: شیر/فلنج/گسکت (۸h)، یوتیلیتی BOP با P&ID (۱۶h)، پمپ/فن/کمپرسور (۸h)، سوخت و احتراق (۸h).",
              "هفته ۴: بهره‌برداری V94.2 (۴۰h) | هفته ۵: مدیریت دارایی فیزیکی (۳۲h) | هفته‌های ۶، ۷ و ۸: تخصصی ابزاردقیق (۴۰h)، برق (۴۸h) و مکانیک (۴۸h).",
            ),
          relatedEquipmentCode = "CH-IND-CCPP-TRB-SYS-SGT5",
        ),
        PdfLessonSection(
          id = "onb_l2",
          title = "فصل ۲: مبانی پایه — جامعه‌پذیری، V94.2، SLD، ماشین‌های الکتریکی و شیرها",
          summary = "پوشش سرفصل‌های KKS، P&ID، ترمودینامیک توربین گاز، نقشه تک‌خطی SLD، ژنراتور/ترانس و گاورنر.",
          keyPoints =
            listOf(
              "آشنایی با V94.2 شامل نام‌گذاری KKS، نقشه‌خوانی P&ID، سیستم‌های جانبی GTG و چرخه ترمودینامیک توربین گاز است.",
              "در بخش برق و ابزاردقیق پایه، کلیات توزیع بر اساس SLD، مبانی ژنراتور/موتور/ترانس، اصول کنترل و گاورنر و حفاظت V94.2 آموزش داده می‌شود.",
            ),
          relatedEquipmentCode = "CH-IND-CCPP-ELC-SLD-COM",
        ),
        PdfLessonSection(
          id = "onb_l3",
          title = "فصل ۳: یوتیلیتی BOP، پمپ/فن/کمپرسور، بهره‌برداری V94.2 و مدیریت دارایی‌ها (CMMS/RCM)",
          summary = "مدارک BOP، مبانی احتراق مشعل، عملیات اتاق فرمان و نظام نگهداری CMMS، PM/CM و RBI/PMO/RCM.",
          keyPoints =
            listOf(
              "بخش بهره‌برداری توربین گاز مطابق مدرک OPERATION، کنترل واحد در اتاق فرمان، مدهای کنترلی و محدودیت‌های OTC اجرا می‌شود.",
              "بخش مدیریت دارایی (۳۲ ساعت): طراحی برنامه‌های PM و CM، فرایند دستورکار در نرم‌افزار CMMS، روش‌های RBI/PMO/RCM و شاخص‌های نت.",
            ),
          relatedEquipmentCode = "CH-IND-CCPP-BLR-FWP-HYO",
        ),
        PdfLessonSection(
          id = "onb_l4",
          title = "فصل ۴: سرفصل تخصصی ابزار دقیق و کنترل — هفته ششم (۴۰ ساعت تئوری و عملی)",
          summary = "تجهیزات فیلد، اصول کالیبراسیون، راه‌اندازی سیستم کنترل MAPCS و تست‌های گاورنر و پروتکشن.",
          keyPoints =
            listOf(
              "تمرکز عملی روی ترنسمیترها، پوزیشنرها، کالیبراسیون دقیق فیلد و راه‌اندازی کامل کنترلر و HMI در سامانه MAPCS.",
              "اجرای تست‌های راه‌اندازی گاورنر و سیستم‌های حفاظتی (پروتکشن) در واحد گازی و سیکل ترکیبی.",
            ),
          relatedEquipmentCode = "CH-IND-CCPP-TRB-TSI-VM600",
        ),
        PdfLessonSection(
          id = "onb_l5",
          title = "فصل ۵: سرفصل تخصصی واحد برق — هفته هفتم (۴۸ ساعت تئوری و عملی)",
          summary = "کلیدهای MV/LV، باتری/شارژر/اینورتر، سیستم تحریک و راه‌انداز، تست ژنراتور/ترانس و رله و حفاظت.",
          keyPoints =
            listOf(
              "راه‌اندازی بریکرهای فشار متوسط ۶.۶kV و فشار ضعیف ۴۰۰V، سیستم‌های DC/UPS و الکتروموتورهای نیروگاهی.",
              "راه‌اندازی و تست سیستم تحریک (AVR) و استاتیک استارتر (SFC)، تست‌های تخصصی ژنراتور و ترانس قدرت و تنظیم رله‌های حفاظتی.",
            ),
          relatedEquipmentCode = "CH-IND-CCPP-ELC-GSU-SWY",
        ),
        PdfLessonSection(
          id = "onb_l6",
          title = "فصل ۶: سرفصل تخصصی واحد مکانیک — هفته هشتم (۴۸ ساعت تئوری و عملی)",
          summary = "تست‌های راه‌اندازی توربین گاز، بازدیدهای دوره‌ای، دمونتاژ/مونتاژ اجزای داخلی و ۴ مهارت پایش وضعیت.",
          keyPoints =
            listOf(
              "پروسه مکانیکی راه‌اندازی و تست‌های توربین گاز و سیستم‌های کمکی به همراه رویه بازدیدهای دوره‌ای (CI/HGPI/MI).",
              "بازبینی دمونتاژ و مونتاژ اجزای داخلی توربین گاز و مهارت‌های چهارگانه پایش وضعیت (اصول روانکاری و آنالیز روغن و ارتعاشات).",
            ),
          relatedEquipmentCode = "CH-IND-CCPP-TRB-LUB-PMPDC",
        ),
      ),
  )

fun PdfTrainingCourse.disciplines(): Set<TrainingDiscipline> =
  when (id) {
    "pdf_v94_2_ccpp" ->
      setOf(
        TrainingDiscipline.COMPLETE,
        TrainingDiscipline.OPERATIONS,
        TrainingDiscipline.MECHANICAL,
        TrainingDiscipline.INSTRUMENTATION,
      )
    "pdf_omid_solar_om" ->
      setOf(
        TrainingDiscipline.COMPLETE,
        TrainingDiscipline.OPERATIONS,
        TrainingDiscipline.ELECTRICAL,
        TrainingDiscipline.INSTRUMENTATION,
      )
    "pdf_solar_wash" ->
      setOf(
        TrainingDiscipline.COMPLETE,
        TrainingDiscipline.OPERATIONS,
        TrainingDiscipline.MECHANICAL,
        TrainingDiscipline.INSTRUMENTATION,
      )
    "pdf_solar_theory" ->
      setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.ELECTRICAL, TrainingDiscipline.OPERATIONS)
    "pdf_powerplant_glossary" ->
      TrainingDiscipline.entries.toSet()
    "pdf_sld_common_gt_st" ->
      setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.ELECTRICAL, TrainingDiscipline.OPERATIONS)
    "pdf_pid_isa_symbols" ->
      setOf(
        TrainingDiscipline.COMPLETE,
        TrainingDiscipline.INSTRUMENTATION,
        TrainingDiscipline.OPERATIONS,
        TrainingDiscipline.MECHANICAL,
      )
    "pdf_acc_condenser",
    "pdf_hp_lp_bypass",
    "pdf_maw_seal_steam",
    "pdf_mal_drains",
    "pdf_hrsg_startup",
    "pdf_bfwp_pump" ->
      setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.MECHANICAL)
    "pdf_st_startup_prot" ->
      setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.INSTRUMENTATION)
    "pdf_st_tse_stress",
    "pdf_st_stc_controller" ->
      setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.INSTRUMENTATION, TrainingDiscipline.OPERATIONS)
    "pdf_drive_ccpp_notebook" ->
      TrainingDiscipline.entries.toSet()
    "pdf_drive_gas_book" ->
      setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.MECHANICAL)
    "pdf_drive_steam_book" ->
      setOf(TrainingDiscipline.COMPLETE, TrainingDiscipline.OPERATIONS, TrainingDiscipline.MECHANICAL)
    "pdf_onboarding_syllabus" ->
      TrainingDiscipline.entries.toSet()
    else -> setOf(TrainingDiscipline.COMPLETE)
  }

fun TrainingPdfCoursesRepository.coursesForDiscipline(discipline: TrainingDiscipline): List<PdfTrainingCourse> {
  if (discipline == TrainingDiscipline.COMPLETE) return courses
  val filtered = courses.filter { discipline in it.disciplines() }
  val preferredOrder: List<String> =
    when (discipline) {
      TrainingDiscipline.OPERATIONS ->
        listOf(
          "pdf_v94_2_ccpp",
          "pdf_drive_gas_book",
          "pdf_drive_steam_book",
          "pdf_drive_ccpp_notebook",
          "pdf_hrsg_startup",
          "pdf_st_startup_prot",
          "pdf_acc_condenser",
          "pdf_hp_lp_bypass",
          "pdf_maw_seal_steam",
          "pdf_mal_drains",
          "pdf_bfwp_pump",
          "pdf_omid_solar_om",
          "pdf_solar_wash",
          "pdf_onboarding_syllabus",
        )
      TrainingDiscipline.ELECTRICAL ->
        listOf(
          "pdf_sld_common_gt_st",
          "pdf_drive_ccpp_notebook",
          "pdf_omid_solar_om",
          "pdf_solar_theory",
          "pdf_onboarding_syllabus",
          "pdf_powerplant_glossary",
        )
      TrainingDiscipline.MECHANICAL ->
        listOf(
          "pdf_v94_2_ccpp",
          "pdf_bfwp_pump",
          "pdf_acc_condenser",
          "pdf_maw_seal_steam",
          "pdf_mal_drains",
          "pdf_hp_lp_bypass",
          "pdf_solar_wash",
          "pdf_drive_gas_book",
          "pdf_drive_steam_book",
          "pdf_hrsg_startup",
          "pdf_pid_isa_symbols",
          "pdf_onboarding_syllabus",
        )
      TrainingDiscipline.INSTRUMENTATION ->
        listOf(
          "pdf_pid_isa_symbols",
          "pdf_st_stc_controller",
          "pdf_st_tse_stress",
          "pdf_drive_ccpp_notebook",
          "pdf_st_startup_prot",
          "pdf_v94_2_ccpp",
          "pdf_omid_solar_om",
          "pdf_solar_wash",
          "pdf_onboarding_syllabus",
        )
      TrainingDiscipline.COMPLETE -> emptyList()
    }
  val orderMap = preferredOrder.withIndex().associate { it.value to it.index }
  return filtered.sortedBy { orderMap[it.id] ?: Int.MAX_VALUE }
}
