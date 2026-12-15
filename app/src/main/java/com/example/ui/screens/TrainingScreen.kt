package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GlossaryTerm
import com.example.model.OnboardingSyllabusRepository
import com.example.model.TechnicalArticlesRepository
import com.example.model.TrainingDiscipline
import com.example.model.TrainingPdfCoursesRepository
import com.example.model.TrainingTreeNode
import com.example.model.TrainingTreeRepository
import com.example.model.TreeEquipmentDetail
import com.example.model.coursesForDiscipline
import com.example.ui.components.SubSectionBackBar
import com.example.ui.components.TechnicalArticlesSection
import com.example.ui.components.UnitSubSectionTileModel
import com.example.ui.components.UnitSubSectionTilesGrid
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan

private enum class TrainingSubSection(val title: String, val testTag: String) {
  KKS("آموزش KKS (متن کامل استاندارد)", "training_tile_kks"),
  PDF_COURSES("دوره‌های تمام‌متن PDF", "training_tile_pdfs"),
  ARTICLES("مقالات و پژوهش‌های تخصصی", "training_tile_articles"),
  ONBOARDING("سرفصل‌های آموزشی بدو استخدام", "training_tile_onboarding"),
  TREE("درختواره کاشی تجهیزات (CH & KKS)", "training_tile_tree"),
  GLOSSARY("واژه‌نامه طبقه‌بندی‌شده نیروگاهی", "training_tile_glossary"),
  DATASHEETS("دیتاشیت فنی سازندگان", "training_tile_datasheets"),
}

@Composable
fun TrainingScreen(
  initialEquipmentCodeToOpen: String? = null,
  onConsumeInitialEquipmentCode: () -> Unit = {},
  onGenerateBarcode: (code: String, label: String) -> Unit,
  onAskAi: (prompt: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var activeDisciplineName by rememberSaveable { mutableStateOf<String?>(null) }
  val activeDiscipline =
    activeDisciplineName?.let { n -> TrainingDiscipline.entries.firstOrNull { it.name == n } }

  var activeSectionName by rememberSaveable { mutableStateOf<String?>(null) }
  val activeSection =
    activeSectionName?.let { name -> TrainingSubSection.entries.firstOrNull { it.name == name } }

  var showTopArticles by rememberSaveable { mutableStateOf(false) }
  var showTopKks by rememberSaveable { mutableStateOf(false) }
  var pendingCourseIdToOpen by rememberSaveable { mutableStateOf<String?>(null) }
  val treePath = remember { mutableStateListOf<TrainingTreeNode>() }

  LaunchedEffect(initialEquipmentCodeToOpen) {
    val targetCode = initialEquipmentCodeToOpen?.trim()
    if (!targetCode.isNullOrEmpty()) {
      showTopArticles = false
      showTopKks = false
      activeDisciplineName = TrainingDiscipline.COMPLETE.name
      val resolved = TrainingTreeRepository.findPathByCode(targetCode)
      if (!resolved.isNullOrEmpty()) {
        activeSectionName = TrainingSubSection.TREE.name
        treePath.clear()
        treePath.addAll(resolved)
      } else {
        activeSectionName = TrainingSubSection.DATASHEETS.name
      }
      onConsumeInitialEquipmentCode()
    }
  }

  BackHandler(enabled = showTopArticles || showTopKks || activeSection != null || activeDiscipline != null) {
    when {
      showTopArticles -> showTopArticles = false
      showTopKks -> showTopKks = false
      activeSection == TrainingSubSection.TREE && treePath.isNotEmpty() ->
        treePath.removeAt(treePath.lastIndex)
      activeSection != null -> activeSectionName = null
      else -> activeDisciplineName = null
    }
  }

  val disciplineTiles =
    remember {
      TrainingDiscipline.entries.map { disc ->
        val courseCount = TrainingPdfCoursesRepository.coursesForDiscipline(disc).size
        val moduleCount = OnboardingSyllabusRepository.forDiscipline(disc).size
        val icon =
          when (disc) {
            TrainingDiscipline.COMPLETE -> Icons.Rounded.School
            TrainingDiscipline.OPERATIONS -> Icons.Rounded.Engineering
            TrainingDiscipline.ELECTRICAL -> Icons.Rounded.ElectricBolt
            TrainingDiscipline.MECHANICAL -> Icons.Rounded.Build
            TrainingDiscipline.INSTRUMENTATION -> Icons.Rounded.Tune
          }
        UnitSubSectionTileModel(
          key = disc.name,
          title = disc.title,
          subtitle = disc.subtitle,
          summary = "$courseCount دوره تمام‌متن PDF و کتاب مرجع • $moduleCount سرفصل رسمی آموزشی بدو استخدام",
          badgeText = disc.badgeText,
          imageRes = disc.imageRes,
          icon = icon,
          accentColor = disc.accentColor,
          testTag = disc.testTag,
        )
      }
    }

  if (showTopKks) {
    Column(
      modifier = modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      SubSectionBackBar(
        title = "آموزش استاندارد KKS نیروگاه",
        backLabel = "بازگشت به ۵ شاخه آموزش",
        onBackClick = { showTopKks = false },
        testTag = "training_kks_back_btn",
      )
      Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        KksTrainingPane(onAskAi = onAskAi)
      }
    }
    return
  }

  if (showTopArticles) {
    Column(
      modifier =
        modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      SubSectionBackBar(
        title = "مقالات تخصصی آموزش",
        backLabel = "بازگشت به ۵ شاخه آموزش",
        onBackClick = { showTopArticles = false },
        testTag = "training_articles_back_btn",
      )
      TechnicalArticlesSection(
        articles = TechnicalArticlesRepository.articles,
        onAskAiAboutArticle = { art ->
          onAskAi("درباره مقاله تخصصی «${art.title}» (${art.sourceName})، تحلیل کاربردی و نکات مهندسی آن در چادرملو را توضیح بده.")
        },
      )
    }
    return
  }

  if (activeDiscipline == null) {
    Column(
      modifier =
        modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
        border = BorderStroke(1.dp, MapnaCyan.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.School,
            contentDescription = null,
            tint = MapnaCyan,
            modifier = Modifier.size(28.dp),
          )
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "آکادمی تخصصی آموزش چادرملو (۵ شاخه تفکیک‌شده)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "انتخاب شاخه تخصصی: آموزش کامل، بهره‌برداری، الکتریک، مکانیک و ابزار دقیق با متن کامل PDF بدون خلاصه‌نویسی",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Surface(
        onClick = { showTopKks = true },
        shape = RoundedCornerShape(18.dp),
        color = ChadormaluAmber.copy(alpha = 0.14f),
        border = BorderStroke(1.2.dp, ChadormaluAmber.copy(alpha = 0.48f)),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("training_open_kks_banner"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.Tag, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(26.dp))
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "آموزش استاندارد KKS (کدگذاری کامل نیروگاه سرو چادرملو)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "بلوک ۱ (G11=11, G12=12, S1=10) و بلوک ۲ (G21=21, G22=22, S2=20) • متن کامل توربین گاز و بخار",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Surface(
        onClick = { showTopArticles = true },
        shape = RoundedCornerShape(18.dp),
        color = EmeraldEco.copy(alpha = 0.14f),
        border = BorderStroke(1.2.dp, EmeraldEco.copy(alpha = 0.48f)),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("training_open_articles_banner"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.Article, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(26.dp))
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "مقالات و پژوهش‌های تخصصی (${TechnicalArticlesRepository.articles.size} مقاله کامل)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "پایش وضعیت و روغن توربین (kordizade.com)، تولید فولاد در ایران (ahanmadan.com) و فناوری بومی PERED",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      UnitSubSectionTilesGrid(
        unitTitle = "سیستم آموزش تخصصی",
        tiles = disciplineTiles,
        headerTitle = "رشته‌ها و شاخه‌های آموزشی",
        headerSubtitle = "ابتدا مسیر تخصصی خود را انتخاب کنید تا سرفصل‌ها و فایل‌های PDF تمام‌متن مرتبط باز شوند",
        onSelectTile = { tile ->
          activeDisciplineName = tile.key
          activeSectionName = null
        },
      )
    }
    return
  }

  // Inside selected Discipline Track
  val discCourses = remember(activeDiscipline) { TrainingPdfCoursesRepository.coursesForDiscipline(activeDiscipline) }
  val discModules = remember(activeDiscipline) { OnboardingSyllabusRepository.forDiscipline(activeDiscipline) }
  val discHours = remember(discModules) { discModules.sumOf { it.hours } }

  if (activeSection == null) {
    val sectionTiles =
      remember(activeDiscipline, discCourses.size, discModules.size) {
        listOf(
          UnitSubSectionTileModel(
            key = TrainingSubSection.KKS.name,
            title = "آموزش KKS (کدگذاری تجهیزات نیروگاه)",
            subtitle = "بلوک ۱ (G11=11, G12=12, S1=10) و بلوک ۲ (G21=21, G22=22, S2=20)",
            summary = "متن کامل جزوه KKS توربین گاز (۱۴ ص) و بخار (۴ ص)، تمام جداول و قواعد طرح نیام بدون حذف یک کلمه",
            badgeText = "آموزش KKS",
            imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
            icon = Icons.Rounded.Tag,
            accentColor = ChadormaluAmber,
            testTag = TrainingSubSection.KKS.testTag,
          ),
          UnitSubSectionTileModel(
            key = TrainingSubSection.PDF_COURSES.name,
            title = "جزوه‌ها و دوره‌های PDF (${activeDiscipline.shortTitle})",
            subtitle = "${discCourses.size} دوره تمام‌متن بدون خلاصه و حذف کلمه • جستجوی کامل صفحات PDF",
            summary =
              if (activeDiscipline == TrainingDiscipline.OPERATIONS) {
                "شامل متن کامل ۱۷۱ صفحه جزوه بهره‌برداری توربین گاز V94.2، بخار، HRSG، ACC، BFWP و خورشیدی"
              } else {
                "مطالعه خط‌به‌خط متن کامل PDFهای مرتبط با ${activeDiscipline.title} به همراه جداول مشخصات و AI"
              },
            badgeText = "${discCourses.size} PDF تمام‌متن",
            imageRes = activeDiscipline.imageRes,
            icon = Icons.Rounded.PictureAsPdf,
            accentColor = activeDiscipline.accentColor,
            testTag = TrainingSubSection.PDF_COURSES.testTag,
          ),
          UnitSubSectionTileModel(
            key = TrainingSubSection.ARTICLES.name,
            title = "مقالات تخصصی مهندسی (${TechnicalArticlesRepository.forDiscipline(activeDiscipline).size} مقاله)",
            subtitle = "پایش وضعیت و روغن توربین (kordizade)، فولاد ایران (ahanmadan) و فناوری PERED",
            summary = "مطالعه کامل مقالات علمی پایش روغن، وارنیش، ESD، ISO 4406، ارتعاشات، زنجیره فولاد ایران و احیای مستقیم PERED",
            badgeText = "۱۲ مرجع مقاله",
            imageRes = R.drawable.img_steel_plant,
            icon = Icons.Rounded.Article,
            accentColor = EmeraldEco,
            testTag = TrainingSubSection.ARTICLES.testTag,
          ),
          UnitSubSectionTileModel(
            key = TrainingSubSection.ONBOARDING.name,
            title = "سرفصل‌های آموزشی بدو استخدام",
            subtitle = "${discModules.size} پودمان رسمی (${discHours} ساعت آموزش تئوری و عملی)",
            summary = "برنامه هفته ۰ تا ۸ شامل مبانی، KKS، P&ID، SLD، MAPCS، تجهیزات برق/مکانیک و پایش وضعیت",
            badgeText = "$discHours ساعت دوره",
            imageRes = R.drawable.img_combined_cycle_plant,
            icon = Icons.Rounded.School,
            accentColor = ChadormaluAmber,
            testTag = TrainingSubSection.ONBOARDING.testTag,
          ),
          UnitSubSectionTileModel(
            key = TrainingSubSection.TREE.name,
            title = "درختواره کاشی تجهیزات (CH & KKS)",
            subtitle = "ساختار درختی صنعت/معدن تا جزئی‌ترین تجهیز با نقشه‌های فنی",
            summary = "مرور سلسله‌مراتبی نیروگاه گازی، بخار، خورشیدی، فولاد و تغلیظ با کد چادرملو و KKS زیمنس",
            badgeText = "نمودار درختی",
            imageRes = R.drawable.img_solar_power_plant,
            icon = Icons.Rounded.AccountTree,
            accentColor = MapnaCyan,
            testTag = TrainingSubSection.TREE.testTag,
          ),
          UnitSubSectionTileModel(
            key = TrainingSubSection.GLOSSARY.name,
            title = "واژه‌نامه طبقه‌بندی‌شده (۱۳۵ اصطلاح)",
            subtitle = "واژگان عملیاتی مپنا، برق، ابزاردقیق، مکانیک و خورشیدی با تلفظ IPA",
            summary = "جستجوی سریع بین ۱۳۵ اصطلاح نیروگاهی و صنعتی به همراه مثال عملی هوش مصنوعی",
            badgeText = "۱۳۵ اصطلاح",
            imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
            icon = Icons.Rounded.MenuBook,
            accentColor = EmeraldEco,
            testTag = TrainingSubSection.GLOSSARY.testTag,
          ),
          UnitSubSectionTileModel(
            key = TrainingSubSection.DATASHEETS.name,
            title = "دیتاشیت فنی سازندگان",
            subtitle = "Siemens V94.2 • Meggitt VM600 • KACO • DEGER • Hyosung",
            summary = "مشخصات فنی پلاک تجهیزات و استانداردهای کالیبراسیون و حفاظت",
            badgeText = "دیتاشیت فنی",
            imageRes = R.drawable.img_eq_solar_inverter_1796577611695,
            icon = Icons.Rounded.Description,
            accentColor = IronTerracotta,
            testTag = TrainingSubSection.DATASHEETS.testTag,
          ),
        )
      }

    Column(
      modifier =
        modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      SubSectionBackBar(
        title = activeDiscipline.title,
        backLabel = "بازگشت به ۵ شاخه آموزش",
        onBackClick = { activeDisciplineName = null },
        testTag = "training_back_to_disciplines",
      )

      // Quick featured PDF CTA inside Operations or any specific track
      val featuredCourse = discCourses.firstOrNull()
      if (featuredCourse != null) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = activeDiscipline.accentColor.copy(alpha = 0.13f),
          border = BorderStroke(1.2.dp, activeDiscipline.accentColor.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "مرجع محوری ${activeDiscipline.title}: ${featuredCourse.title}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "${featuredCourse.pageCountBadge} — مطالعه متن کامل و بدون خلاصه تمام صفحات PDF",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
              onClick = {
                pendingCourseIdToOpen = featuredCourse.id
                activeSectionName = TrainingSubSection.PDF_COURSES.name
              },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = activeDiscipline.accentColor),
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("training_featured_pdf_btn"),
            ) {
              Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("مطالعه متن کامل PDF محوری این بخش", fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      UnitSubSectionTilesGrid(
        unitTitle = activeDiscipline.title,
        tiles = sectionTiles,
        headerTitle = "منابع ${activeDiscipline.title}",
        headerSubtitle = "دوره‌های PDF تمام‌متن، سرفصل‌های دوره بدو استخدام، درختواره یا واژه‌نامه را انتخاب کنید",
        onSelectTile = { tile -> activeSectionName = tile.key },
      )
    }
    return
  }

  // Inside active section of selected discipline
  Column(
    modifier = modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    val backLabel =
      if (activeSection == TrainingSubSection.TREE && treePath.isNotEmpty()) {
        if (treePath.size == 1) "بازگشت به ریشه درختواره (صنعت / معدن)"
        else "بازگشت به ${treePath[treePath.lastIndex - 1].title}"
      } else {
        "بازگشت به ${activeDiscipline.title}"
      }

    SubSectionBackBar(
      title =
        if (activeSection == TrainingSubSection.TREE && treePath.isNotEmpty()) {
          treePath.last().title
        } else {
          "${activeSection.title} — ${activeDiscipline.shortTitle}"
        },
      backLabel = backLabel,
      onBackClick = {
        if (activeSection == TrainingSubSection.TREE && treePath.isNotEmpty()) {
          treePath.removeAt(treePath.lastIndex)
        } else {
          activeSectionName = null
        }
      },
      testTag = "training_back_button",
    )

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      when (activeSection) {
        TrainingSubSection.KKS ->
          KksTrainingPane(onAskAi = onAskAi)

        TrainingSubSection.PDF_COURSES ->
          PdfCoursesPane(
            discipline = activeDiscipline,
            initialCourseIdToOpen = pendingCourseIdToOpen,
            onConsumeInitialCourseId = { pendingCourseIdToOpen = null },
            onOpenEquipmentInTree = { eqCode ->
              val foundPath = TrainingTreeRepository.findPathByCode(eqCode)
              if (!foundPath.isNullOrEmpty()) {
                treePath.clear()
                treePath.addAll(foundPath)
                activeSectionName = TrainingSubSection.TREE.name
              }
            },
            onAskAiCourseLesson = { course, lesson ->
              onAskAi(
                "در درس «${lesson.title}» از دوره «${course.title}»، نکات کلیدی بهره‌برداری و حدود ایمنی را با مثال عملی شرح بده.",
              )
            },
          )

        TrainingSubSection.ARTICLES ->
          Column(
            modifier =
              Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
          ) {
            TechnicalArticlesSection(
              articles = TechnicalArticlesRepository.forDiscipline(activeDiscipline),
              onAskAiAboutArticle = { art ->
                onAskAi("درباره مقاله تخصصی «${art.title}» (${art.sourceName})، تحلیل کاربردی و نکات مهندسی آن در چادرملو را توضیح بده.")
              },
            )
          }

        TrainingSubSection.ONBOARDING ->
          TrainingOnboardingPane(
            discipline = activeDiscipline,
            onOpenRelatedPdfCourse = { courseId ->
              pendingCourseIdToOpen = courseId
              activeSectionName = TrainingSubSection.PDF_COURSES.name
            },
            onAskAiModule = { mod ->
              onAskAi(
                "سرفصل آموزشی «${mod.title}» (${mod.weekLabel}) در نیروگاه سیکل ترکیبی چادرملو شامل چه مباحث فنی و نکات عملیاتی است؟\n${mod.topics.joinToString("\n")}",
              )
            },
          )

        TrainingSubSection.TREE ->
          TrainingTreeBrowserPane(
            path = treePath,
            onSelectNode = { node -> treePath.add(node) },
            onJumpToPathIndex = { targetIdx ->
              while (treePath.size > targetIdx + 1) {
                treePath.removeAt(treePath.lastIndex)
              }
            },
            onGenerateBarcode = onGenerateBarcode,
            onAskAi = { node, detail ->
              onAskAi(
                "درباره تجهیز «${node.title}» با کد چادرملو ${detail.chadormaluCode} و کد زیمنس ${detail.siemensKksCode}، نحوه کار، شرایط تریپ و نکات بهره‌برداری عملی توضیح بده.",
              )
            },
          )

        TrainingSubSection.GLOSSARY ->
          PowerPlantGlossaryPane(
            onAskAiAboutTerm = { term: GlossaryTerm ->
              onAskAi(
                "اصطلاح نیروگاهی «${term.persianTerm}» (${term.englishTerm}) به چه معناست و در نیروگاه چادرملو چه کاربرد عملی دارد؟",
              )
            },
          )

        TrainingSubSection.DATASHEETS ->
          EquipmentDatasheetPane()
      }
    }
  }
}

@Composable
private fun TrainingTreeBrowserPane(
  path: List<TrainingTreeNode>,
  onSelectNode: (TrainingTreeNode) -> Unit,
  onJumpToPathIndex: (Int) -> Unit,
  onGenerateBarcode: (code: String, label: String) -> Unit,
  onAskAi: (TrainingTreeNode, TreeEquipmentDetail) -> Unit,
) {
  val scrollState = rememberScrollState()
  LaunchedEffect(path.size, path.lastOrNull()?.id) {
    scrollState.scrollTo(0)
  }

  val currentNode = path.lastOrNull()
  val childNodes = currentNode?.children ?: TrainingTreeRepository.roots

  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(scrollState)
        .navigationBarsPadding(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (path.isNotEmpty()) {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          onClick = { onJumpToPathIndex(-1) },
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text(
            text = "چادرملو (CH)",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
        path.forEachIndexed { idx, node ->
          Text("←", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          val isLast = idx == path.lastIndex
          Surface(
            onClick = { if (!isLast) onJumpToPathIndex(idx) },
            shape = RoundedCornerShape(10.dp),
            color =
              if (isLast) node.accentColor.copy(alpha = 0.2f)
              else MaterialTheme.colorScheme.surfaceVariant,
            border = if (isLast) BorderStroke(1.dp, node.accentColor) else null,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text(
              text = node.codeSegment,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (isLast) node.accentColor else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
      }
    }

    val leafDetail = currentNode?.detail
    if (leafDetail != null) {
      TrainingEquipmentDetailPane(
        node = currentNode,
        detail = leafDetail,
        onGenerateBarcode = onGenerateBarcode,
        onAskAiAboutNode = onAskAi,
      )
    } else {
      val tileModels =
        remember(childNodes) {
          childNodes.map { node ->
            UnitSubSectionTileModel(
              key = node.id,
              title = node.title,
              subtitle = node.subtitle,
              summary = node.summary,
              badgeText = node.badgeText,
              imageRes = node.imageRes,
              icon =
                if (node.detail != null) Icons.Rounded.PrecisionManufacturing
                else Icons.Rounded.AccountTree,
              accentColor = node.accentColor,
              testTag = "tree_tile_${node.id}",
            )
          }
        }

      UnitSubSectionTilesGrid(
        unitTitle = currentNode?.title ?: "درختواره تجهیزات چادرملو",
        tiles = tileModels,
        headerTitle =
          currentNode?.title
            ?: "انتخاب شاخه اصلی (صنعت IND / معدن MIN)",
        headerSubtitle =
          currentNode?.subtitle
            ?: "مثال مسیر کامل: صنعت ← سیکل ترکیبی ← توربین ← لوب اویل ← پمپ DC (کد CH + زیمنس KKS)",
        onSelectTile = { tile ->
          childNodes.firstOrNull { it.id == tile.key }?.let(onSelectNode)
        },
      )
    }
  }
}
