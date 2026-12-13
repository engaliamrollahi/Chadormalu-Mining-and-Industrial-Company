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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PdfContentSection
import com.example.model.PdfFullContentRepository
import com.example.model.PdfLessonSection
import com.example.model.PdfLibraryAssetLoader
import com.example.model.PdfLibraryDocument
import com.example.model.PdfLibraryPage
import com.example.model.PdfTrainingCourse
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco

private enum class PdfReaderTab(val testTag: String) {
  VERBATIM_CHAPTER("pdf_reader_tab_chapter"),
  VERBATIM_FULL_PDF("pdf_reader_tab_full_pdf"),
  STRUCTURED_SPECS("pdf_reader_tab_specs"),
}

@Composable
internal fun PdfLessonFullReaderView(
  course: PdfTrainingCourse,
  lesson: PdfLessonSection,
  onClose: () -> Unit,
  onSelectLesson: (PdfLessonSection) -> Unit,
  onOpenEquipmentInTree: (String) -> Unit,
  onAskAiCourseLesson: (PdfTrainingCourse, PdfLessonSection) -> Unit,
) {
  BackHandler(onBack = onClose)

  val context = LocalContext.current
  val hasVerbatim = remember(course.id) { PdfLibraryAssetLoader.hasVerbatimAsset(course.id) }
  val pdfDocState =
    produceState<PdfLibraryDocument?>(initialValue = null, course.id) {
      value = PdfLibraryAssetLoader.loadCourse(context, course.id)
    }
  val pdfDoc = pdfDocState.value

  var activeTabName by
    rememberSaveable(course.id) {
      mutableStateOf(
        if (hasVerbatim) PdfReaderTab.VERBATIM_CHAPTER.name else PdfReaderTab.STRUCTURED_SPECS.name,
      )
    }
  val activeTab = PdfReaderTab.entries.firstOrNull { it.name == activeTabName } ?: PdfReaderTab.VERBATIM_CHAPTER
  var pdfSearchQuery by rememberSaveable(course.id) { mutableStateOf("") }

  val listState = rememberLazyListState()
  LaunchedEffect(lesson.id, activeTabName) {
    listState.scrollToItem(0)
  }

  val document =
    remember(course.id, lesson.id) {
      PdfFullContentRepository.getDocument(course = course, lesson = lesson)
    }
  val lessonPages =
    remember(pdfDoc, lesson.id) {
      if (pdfDoc == null) emptyList() else PdfLibraryAssetLoader.lessonPages(pdfDoc, lesson.id)
    }
  val fullFilteredPages =
    remember(pdfDoc, pdfSearchQuery) {
      val pages = pdfDoc?.pages.orEmpty()
      val q = pdfSearchQuery.trim()
      if (q.isEmpty()) pages else pages.filter { it.text.contains(q, ignoreCase = true) || it.page.toString() == q }
    }

  val lessonIndex =
    remember(course.id, lesson.id) {
      course.lessons.indexOfFirst { it.id == lesson.id }.coerceAtLeast(0)
    }
  val prevLesson = course.lessons.getOrNull(lessonIndex - 1)
  val nextLesson = course.lessons.getOrNull(lessonIndex + 1)

  LazyColumn(
    state = listState,
    modifier = Modifier.fillMaxSize().navigationBarsPadding(),
    contentPadding = PaddingValues(bottom = 18.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "nav_bar") {
      ReaderTopNavBar(
        course = course,
        lessonIndex = lessonIndex,
        onClose = onClose,
      )
    }

    item(key = "hero_header") {
      val pageLabel =
        pdfDoc?.let { PdfLibraryAssetLoader.lessonPageLabel(it, lesson.id) } ?: document.pageRefBadge
      ReaderHeroHeader(course = course, lesson = lesson, pageLabel = pageLabel)
    }

    if (hasVerbatim) {
      item(key = "reader_mode_tabs") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = activeTab == PdfReaderTab.VERBATIM_CHAPTER,
              onClick = { activeTabName = PdfReaderTab.VERBATIM_CHAPTER.name },
              label = {
                val countLabel = if (lessonPages.isNotEmpty()) " (${toPersianNum(lessonPages.size)} صفحه)" else ""
                Text("متن کامل فصل$countLabel")
              },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = course.accentColor,
                  selectedLabelColor = Color.White,
                ),
              modifier = Modifier.testTag(PdfReaderTab.VERBATIM_CHAPTER.testTag),
            )
            FilterChip(
              selected = activeTab == PdfReaderTab.VERBATIM_FULL_PDF,
              onClick = { activeTabName = PdfReaderTab.VERBATIM_FULL_PDF.name },
              label = {
                val totalLabel = pdfDoc?.let { " (${toPersianNum(it.totalPages)} صفحه)" } ?: ""
                Text("کل PDF بدون حذف$totalLabel")
              },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = course.accentColor,
                  selectedLabelColor = Color.White,
                ),
              modifier = Modifier.testTag(PdfReaderTab.VERBATIM_FULL_PDF.testTag),
            )
            FilterChip(
              selected = activeTab == PdfReaderTab.STRUCTURED_SPECS,
              onClick = { activeTabName = PdfReaderTab.STRUCTURED_SPECS.name },
              label = { Text("جدول‌بندی و نکات کلیدی") },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = EmeraldEco,
                  selectedLabelColor = Color.White,
                ),
              modifier = Modifier.testTag(PdfReaderTab.STRUCTURED_SPECS.testTag),
            )
          }

          if (activeTab == PdfReaderTab.VERBATIM_FULL_PDF) {
            OutlinedTextField(
              value = pdfSearchQuery,
              onValueChange = { pdfSearchQuery = it },
              placeholder = { Text("جستجوی کلمه، کد KKS یا شماره صفحه در کل PDF...") },
              leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
              trailingIcon = {
                if (pdfSearchQuery.isNotEmpty()) {
                  IconButton(onClick = { pdfSearchQuery = "" }) {
                    Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("pdf_full_search_input"),
            )
          }
        }
      }
    }

    if (activeTab == PdfReaderTab.VERBATIM_CHAPTER || activeTab == PdfReaderTab.VERBATIM_FULL_PDF) {
      if (pdfDoc == null) {
        item(key = "loading_pdf") {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(20.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
              Spacer(Modifier.width(10.dp))
              Text("در حال بارگذاری متن کامل صفحات PDF...", style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      } else {
        val pagesToShow =
          if (activeTab == PdfReaderTab.VERBATIM_FULL_PDF) fullFilteredPages else lessonPages
        if (pagesToShow.isEmpty()) {
          item(key = "empty_pdf_search") {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "صفحه‌ای مطابق عبارت جستجو در این فایل PDF یافت نشد.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(18.dp),
              )
            }
          }
        } else {
          items(
            items = pagesToShow,
            key = { page -> "${activeTab.name}_${page.page}" },
          ) { page ->
            VerbatimPdfPageCard(
              page = page,
              totalPages = pdfDoc.totalPages,
              accentColor = course.accentColor,
            )
          }
        }
      }
    } else {
      if (document.objectives.isNotEmpty()) {
        item(key = "objectives") {
          ReaderObjectivesCard(objectives = document.objectives)
        }
      }
      itemsIndexed(
        items = document.sections,
        key = { idx, _ -> "sec_$idx" },
      ) { secIdx, section ->
        StructuredSectionCard(
          index = secIdx + 1,
          section = section,
          accentColor = course.accentColor,
        )
      }
      if (document.fieldNotes.isNotEmpty()) {
        item(key = "field_notes") {
          ReaderFieldNotesCard(notes = document.fieldNotes)
        }
      }
    }

    item(key = "footer_actions") {
      ReaderFooterActions(
        course = course,
        lesson = lesson,
        prevLesson = prevLesson,
        nextLesson = nextLesson,
        onOpenEquipmentInTree = onOpenEquipmentInTree,
        onAskAiCourseLesson = onAskAiCourseLesson,
        onSelectLesson = onSelectLesson,
        onClose = onClose,
      )
    }
  }
}

@Composable
private fun VerbatimPdfPageCard(
  page: PdfLibraryPage,
  totalPages: Int,
  accentColor: Color,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
    tonalElevation = 1.dp,
    modifier = Modifier.fillMaxWidth().testTag("pdf_verbatim_page_${page.page}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.PictureAsPdf,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "صفحه ${toPersianNum(page.page)} از ${toPersianNum(totalPages)}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = accentColor,
          )
        }
        Surface(shape = RoundedCornerShape(8.dp), color = accentColor.copy(alpha = 0.12f)) {
          Text(
            text = "متن کامل PDF",
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
      SelectionContainer {
        Text(
          text = page.text.ifBlank { "صفحه ${page.page} در فایل اصلی شامل نمودار یا تصویر فنی است." },
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
          lineHeight = 24.sp,
        )
      }
    }
  }
}

@Composable
private fun ReaderTopNavBar(
  course: PdfTrainingCourse,
  lessonIndex: Int,
  onClose: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = course.accentColor.copy(alpha = 0.12f),
    border = BorderStroke(1.dp, course.accentColor.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      OutlinedButton(
        onClick = onClose,
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        border = BorderStroke(1.dp, course.accentColor.copy(alpha = 0.5f)),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("pdf_reader_back"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = "بازگشت به سرفصل‌ها",
          tint = course.accentColor,
          modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
          text = "فهرست فصل‌ها",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = course.accentColor,
        )
      }
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
      ) {
        Text(
          text = "فصل ${toPersianNum(lessonIndex + 1)} از ${toPersianNum(course.lessons.size)}",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun ReaderHeroHeader(
  course: PdfTrainingCourse,
  lesson: PdfLessonSection,
  pageLabel: String,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.2.dp, course.accentColor.copy(alpha = 0.48f)),
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(shape = RoundedCornerShape(8.dp), color = course.accentColor.copy(alpha = 0.16f)) {
        Text(
          text = pageLabel,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = course.accentColor,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
      Text(
        text = lesson.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = course.title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
      Text(
        text = lesson.summary,
        style = MaterialTheme.typography.bodyMedium,
        color = course.accentColor,
        fontWeight = FontWeight.Medium,
        lineHeight = 22.sp,
      )
    }
  }
}

@Composable
private fun ReaderObjectivesCard(objectives: List<String>) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = EmeraldEco.copy(alpha = 0.08f),
    border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(18.dp))
        Text(
          text = "اهداف آموزشی این فصل",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = EmeraldEco,
        )
      }
      objectives.forEach { obj ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
          Icon(
            Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = EmeraldEco,
            modifier = Modifier.padding(top = 2.dp).size(15.dp),
          )
          Text(text = obj, style = MaterialTheme.typography.bodySmall, lineHeight = 20.sp)
        }
      }
    }
  }
}

@Composable
private fun StructuredSectionCard(
  index: Int,
  section: PdfContentSection,
  accentColor: Color,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
    tonalElevation = 1.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(15.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(shape = CircleShape, color = accentColor.copy(alpha = 0.18f), modifier = Modifier.size(26.dp)) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = toPersianNum(index),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.ExtraBold,
              color = accentColor,
            )
          }
        }
        Text(
          text = section.heading,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.weight(1f),
        )
      }
      section.paragraphs.forEach { paragraph ->
        Text(
          text = paragraph,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
          lineHeight = 24.sp,
        )
      }
      section.specs.forEach { spec ->
        Surface(
          shape = RoundedCornerShape(13.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Surface(shape = RoundedCornerShape(8.dp), color = accentColor.copy(alpha = 0.15f)) {
              Text(
                text = spec.param,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Text(text = spec.value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            if (spec.note.isNotBlank()) {
              Text(text = spec.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }
      section.steps.forEachIndexed { stepIdx, stepText ->
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Surface(shape = RoundedCornerShape(7.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)) {
              Text(
                text = toPersianNum(stepIdx + 1),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
            Text(text = stepText, style = MaterialTheme.typography.bodySmall, lineHeight = 21.sp, modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
private fun ReaderFieldNotesCard(notes: List<String>) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = ChadormaluAmber.copy(alpha = 0.1f),
    border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(18.dp))
        Text("نکات طلایی بهره‌برداری و آزمون", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ChadormaluAmber)
      }
      notes.forEach { note ->
        Text(text = "• $note", style = MaterialTheme.typography.bodySmall, lineHeight = 20.sp)
      }
    }
  }
}

@Composable
private fun ReaderFooterActions(
  course: PdfTrainingCourse,
  lesson: PdfLessonSection,
  prevLesson: PdfLessonSection?,
  nextLesson: PdfLessonSection?,
  onOpenEquipmentInTree: (String) -> Unit,
  onAskAiCourseLesson: (PdfTrainingCourse, PdfLessonSection) -> Unit,
  onSelectLesson: (PdfLessonSection) -> Unit,
  onClose: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      if (lesson.relatedEquipmentCode != null) {
        FilledTonalButton(
          onClick = { onOpenEquipmentInTree(lesson.relatedEquipmentCode) },
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("pdf_reader_tree_btn"),
        ) {
          Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(Modifier.width(5.dp))
          Text("تجهیز در درختواره", style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
      }
      Button(
        onClick = { onAskAiCourseLesson(course, lesson) },
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("pdf_reader_ai_btn"),
      ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(5.dp))
        Text("پرسش از هوش مصنوعی", style = MaterialTheme.typography.labelMedium, maxLines = 1)
      }
    }

    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      if (prevLesson != null) {
        OutlinedButton(
          onClick = { onSelectLesson(prevLesson) },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("pdf_reader_prev"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("فصل قبلی", style = MaterialTheme.typography.labelMedium)
        }
      } else {
        Spacer(Modifier.weight(1f))
      }

      if (nextLesson != null) {
        Button(
          onClick = { onSelectLesson(nextLesson) },
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = course.accentColor),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("pdf_reader_next"),
        ) {
          Text("فصل بعدی", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
          Spacer(Modifier.width(4.dp))
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
        }
      } else {
        OutlinedButton(
          onClick = onClose,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) {
          Text("پایان دوره / بازگشت", style = MaterialTheme.typography.labelMedium)
        }
      }
    }
  }
}

private fun toPersianNum(value: Int): String {
  val fa = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
  return value.toString().map { ch -> if (ch in '0'..'9') fa[ch - '0'] else ch }.joinToString("")
}
