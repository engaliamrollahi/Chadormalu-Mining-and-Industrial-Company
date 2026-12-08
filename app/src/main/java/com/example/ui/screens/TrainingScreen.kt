package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.model.PdfTrainingCourse
import com.example.model.TrainingPdfCoursesRepository
import com.example.model.TrainingTreeNode
import com.example.model.TrainingTreeRepository
import com.example.model.TreeEquipmentDetail
import com.example.ui.components.SubSectionBackBar
import com.example.ui.components.UnitSubSectionTileModel
import com.example.ui.components.UnitSubSectionTilesGrid
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan

private enum class TrainingSubSection(val title: String, val testTag: String) {
  TREE("درختواره کاشی تجهیزات", "training_tile_tree"),
  PDF_COURSES("دوره‌های آموزشی PDF چادرملو", "training_tile_pdfs"),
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
  var activeSectionName by rememberSaveable { mutableStateOf<String?>(null) }
  val activeSection =
    activeSectionName?.let { name -> TrainingSubSection.entries.firstOrNull { it.name == name } }
  val treePath = remember { mutableStateListOf<TrainingTreeNode>() }

  LaunchedEffect(initialEquipmentCodeToOpen) {
    val targetCode = initialEquipmentCodeToOpen?.trim()
    if (!targetCode.isNullOrEmpty()) {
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

  BackHandler(enabled = activeSection != null) {
    if (activeSection == TrainingSubSection.TREE && treePath.isNotEmpty()) {
      treePath.removeAt(treePath.lastIndex)
    } else {
      activeSectionName = null
    }
  }

  val trainingTiles =
    remember {
      listOf(
        UnitSubSectionTileModel(
          key = TrainingSubSection.TREE.name,
          title = "درختواره کاشی تجهیزات (CH & KKS)",
          subtitle = "صنعت / معدن ← سیکل ترکیبی، خورشیدی ← لوب اویل ← پمپ DC و...",
          summary = "مرور درختی کاشی‌به‌کاشی تمام تجهیزات تا سطح جز با معرفی، دیتاشیت، بهره‌برداری، نقشه‌های P&ID، الکتریک و ابزاردقیق",
          badgeText = "نمودار درختی",
          imageRes = R.drawable.img_combined_cycle_plant,
          icon = Icons.Rounded.AccountTree,
          accentColor = MapnaCyan,
          testTag = TrainingSubSection.TREE.testTag,
        ),
        UnitSubSectionTileModel(
          key = TrainingSubSection.PDF_COURSES.name,
          title = "دوره‌های ۵ کتابچه PDF",
          subtitle = "جزوه ۱۷۱ص V94.2 • ۴۵ص خورشیدی امید • ۲۰ص سولارواش • ۸ص تئوری • مپنا",
          summary = "تقسیم‌بندی کامل و فصلی تمام فایل‌های آموزشی ارسالی همراه با نکات کلیدی، حدود تریپ و پیوند مستقیم به تجهیز",
          badgeText = "۵ کتابچه کامل",
          imageRes = R.drawable.img_solar_power_plant,
          icon = Icons.Rounded.PictureAsPdf,
          accentColor = ChadormaluAmber,
          testTag = TrainingSubSection.PDF_COURSES.testTag,
        ),
        UnitSubSectionTileModel(
          key = TrainingSubSection.GLOSSARY.name,
          title = "واژه‌نامه طبقه‌بندی‌شده (۹۸ اصطلاح)",
          subtitle = "تفکیک سیکل ترکیبی، خورشیدی، بویلر/بخار، مکانیک/سوخت، برق و HSE",
          summary = "۶۳ اصطلاح غیرفنی مپنا به همراه واژگان تخصصی V94.2، سولار و معدن با تلفظ IPA و توضیح هوش مصنوعی",
          badgeText = "۹۸ اصطلاح",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          icon = Icons.Rounded.MenuBook,
          accentColor = EmeraldEco,
          testTag = TrainingSubSection.GLOSSARY.testTag,
        ),
        UnitSubSectionTileModel(
          key = TrainingSubSection.DATASHEETS.name,
          title = "دیتاشیت فنی سازندگان",
          subtitle = "Siemens V94.2 • Meggitt VM600 • KACO • DEGER • Iran Transfo",
          summary = "مشخصات فنی استانداردهای سازنده با کد دوگانه CH-* و زیمنس KKS، کپی سریع و منبع آنلاین",
          badgeText = "دیتاشیت فنی",
          imageRes = R.drawable.img_eq_solar_inverter_1796577611695,
          icon = Icons.Rounded.Description,
          accentColor = IronTerracotta,
          testTag = TrainingSubSection.DATASHEETS.testTag,
        ),
      )
    }

  if (activeSection == null) {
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
              text = "آکادمی آموزش و درختواره تجهیزات چادرملو",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "آموزش جامع بر اساس ۵ فایل PDF (V94.2، سولار امید، سولارواش، تئوری PV و واژه‌نامه) + کد دوگانه و نقشه‌های P&ID",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      UnitSubSectionTilesGrid(
        unitTitle = "آموزش جامع",
        tiles = trainingTiles,
        headerTitle = "بخش‌های آموزشی",
        headerSubtitle = "برای ورود به نمودار درختی کاشی‌ها، دوره‌های PDF یا واژه‌نامه، کاشی مربوطه را انتخاب کنید",
        onSelectTile = { tile -> activeSectionName = tile.key },
      )
    }
  } else {
    Column(
      modifier = modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      val backLabel =
        if (activeSection == TrainingSubSection.TREE && treePath.isNotEmpty()) {
          if (treePath.size == 1) "بازگشت به ریشه درختواره (صنعت / معدن)"
          else "بازگشت به ${treePath[treePath.lastIndex - 1].title}"
        } else {
          "بازگشت به بخش‌های آموزش"
        }

      SubSectionBackBar(
        title =
          if (activeSection == TrainingSubSection.TREE && treePath.isNotEmpty()) {
            treePath.last().title
          } else {
            activeSection.title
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

          TrainingSubSection.PDF_COURSES ->
            PdfCoursesPane(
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
    // Interactive Hierarchical Breadcrumb Strip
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

@Composable
private fun PdfCoursesPane(
  onOpenEquipmentInTree: (String) -> Unit,
  onAskAiCourseLesson: (PdfTrainingCourse, com.example.model.PdfLessonSection) -> Unit,
) {
  var expandedCourseId by rememberSaveable { mutableStateOf<String?>(TrainingPdfCoursesRepository.courses.first().id) }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    TrainingPdfCoursesRepository.courses.forEach { course ->
      val expanded = expandedCourseId == course.id
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border =
          BorderStroke(
            1.2.dp,
            if (expanded) course.accentColor.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
          ),
        tonalElevation = if (expanded) 3.dp else 1.dp,
        modifier = Modifier.fillMaxWidth().testTag("pdf_course_${course.id}"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().clickable {
              expandedCourseId = if (expanded) null else course.id
            },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = course.accentColor.copy(alpha = 0.16f),
              modifier = Modifier.size(40.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.PictureAsPdf,
                  contentDescription = null,
                  tint = course.accentColor,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = course.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${course.pageCountBadge}  •  ${course.authorsOrOrigin}",
                style = MaterialTheme.typography.labelSmall,
                color = course.accentColor,
              )
            }
            IconButton(
              onClick = { expandedCourseId = if (expanded) null else course.id },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector =
                  if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "بستن سرفصل‌ها" else "بازکردن سرفصل‌ها",
              )
            }
          }

          Text(
            text = course.overview,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
              course.lessons.forEach { lesson ->
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(
                      text = lesson.title,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = lesson.summary,
                      style = MaterialTheme.typography.labelMedium,
                      color = course.accentColor,
                    )
                    lesson.keyPoints.forEach { pt ->
                      Text(
                        text = "• $pt",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      if (lesson.relatedEquipmentCode != null) {
                        FilledTonalButton(
                          onClick = { onOpenEquipmentInTree(lesson.relatedEquipmentCode) },
                          shape = RoundedCornerShape(10.dp),
                          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                        ) {
                          Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(15.dp))
                          Spacer(Modifier.width(4.dp))
                          Text("تجهیز در درختواره", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                      }
                      Button(
                        onClick = { onAskAiCourseLesson(course, lesson) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                      ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("توضیح با AI", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
