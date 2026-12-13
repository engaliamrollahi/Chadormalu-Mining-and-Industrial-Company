package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PdfCourseCategory
import com.example.model.PdfLessonSection
import com.example.model.PdfTrainingCourse
import com.example.model.TrainingDiscipline
import com.example.model.TrainingPdfCoursesRepository
import com.example.model.courseCategory
import com.example.model.coursesForDiscipline

@Composable
internal fun PdfCoursesPane(
  discipline: TrainingDiscipline = TrainingDiscipline.COMPLETE,
  initialCourseIdToOpen: String? = null,
  onConsumeInitialCourseId: () -> Unit = {},
  onOpenEquipmentInTree: (String) -> Unit,
  onAskAiCourseLesson: (PdfTrainingCourse, PdfLessonSection) -> Unit,
) {
  var expandedCourseId by rememberSaveable(discipline.name) { mutableStateOf<String?>(null) }
  var activeReaderCourseId by rememberSaveable { mutableStateOf<String?>(null) }
  var activeReaderLessonId by rememberSaveable { mutableStateOf<String?>(null) }
  var selectedCategory by rememberSaveable(discipline.name) { mutableStateOf(PdfCourseCategory.ALL) }
  var searchQuery by rememberSaveable(discipline.name) { mutableStateOf("") }

  LaunchedEffect(initialCourseIdToOpen) {
    val target = initialCourseIdToOpen?.trim()
    if (!target.isNullOrEmpty()) {
      expandedCourseId = target
      selectedCategory = PdfCourseCategory.ALL
      val targetCourse = TrainingPdfCoursesRepository.courses.firstOrNull { it.id == target }
      if (targetCourse != null && targetCourse.lessons.isNotEmpty()) {
        activeReaderCourseId = targetCourse.id
        activeReaderLessonId = targetCourse.lessons.first().id
      }
      onConsumeInitialCourseId()
    }
  }

  val baseCourses =
    remember(discipline) {
      TrainingPdfCoursesRepository.coursesForDiscipline(discipline)
    }

  LaunchedEffect(discipline, baseCourses) {
    if (expandedCourseId == null && discipline != TrainingDiscipline.COMPLETE && baseCourses.isNotEmpty()) {
      expandedCourseId = baseCourses.first().id
    }
  }

  val activeReaderCourse =
    remember(activeReaderCourseId) {
      activeReaderCourseId?.let { cId ->
        TrainingPdfCoursesRepository.courses.firstOrNull { it.id == cId }
      }
    }
  val activeReaderLesson =
    remember(activeReaderCourse, activeReaderLessonId) {
      activeReaderCourse?.lessons?.firstOrNull { it.id == activeReaderLessonId }
    }

  if (activeReaderCourse != null && activeReaderLesson != null) {
    PdfLessonFullReaderView(
      course = activeReaderCourse,
      lesson = activeReaderLesson,
      onClose = { activeReaderLessonId = null },
      onSelectLesson = { nextOrPrev -> activeReaderLessonId = nextOrPrev.id },
      onOpenEquipmentInTree = onOpenEquipmentInTree,
      onAskAiCourseLesson = onAskAiCourseLesson,
    )
    return
  }

  val availableCategories =
    remember(baseCourses, discipline) {
      if (discipline == TrainingDiscipline.COMPLETE) PdfCourseCategory.entries
      else {
        val present = baseCourses.map { it.courseCategory() }.toSet()
        listOf(PdfCourseCategory.ALL) + PdfCourseCategory.entries.filter { it != PdfCourseCategory.ALL && it in present }
      }
    }

  val filteredCourses =
    remember(baseCourses, selectedCategory, searchQuery) {
      val q = searchQuery.trim()
      baseCourses.filter { course ->
        val matchCategory =
          selectedCategory == PdfCourseCategory.ALL || course.courseCategory() == selectedCategory
        val matchQuery =
          q.isEmpty() ||
            course.title.contains(q, ignoreCase = true) ||
            course.overview.contains(q, ignoreCase = true) ||
            course.lessons.any {
              it.title.contains(q, ignoreCase = true) ||
                it.summary.contains(q, ignoreCase = true) ||
                it.keyPoints.any { pt -> pt.contains(q, ignoreCase = true) }
            }
        matchCategory && matchQuery
      }
    }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = {
        Text("جستجو در ${baseCourses.size} دوره ${discipline.shortTitle} (V94.2، MAPCS، TSE، HRSG، KKS)...")
      },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن جستجو")
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().testTag("pdf_courses_search_input"),
    )

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      availableCategories.forEach { cat ->
        val labelText =
          if (cat == PdfCourseCategory.ALL && discipline != TrainingDiscipline.COMPLETE) {
            "همه (${baseCourses.size} دوره)"
          } else {
            cat.label
          }
        FilterChip(
          selected = selectedCategory == cat,
          onClick = { selectedCategory = cat },
          label = { Text(labelText, style = MaterialTheme.typography.labelMedium) },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.testTag("pdf_filter_${cat.name}"),
        )
      }
    }

    if (filteredCourses.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(32.dp))
          Text("دوره‌ای با این فیلتر یا عبارت پیدا نشد.", style = MaterialTheme.typography.titleSmall)
        }
      }
    }

    filteredCourses.forEach { course ->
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
                val openLessonReader = {
                  activeReaderCourseId = course.id
                  activeReaderLessonId = lesson.id
                }
                Surface(
                  onClick = openLessonReader,
                  shape = RoundedCornerShape(16.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                  border = BorderStroke(1.dp, course.accentColor.copy(alpha = 0.28f)),
                  modifier = Modifier.fillMaxWidth().testTag("pdf_lesson_card_${lesson.id}"),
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
                    lesson.keyPoints.take(2).forEach { pt ->
                      Text(
                        text = "• $pt",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Button(
                      onClick = openLessonReader,
                      shape = RoundedCornerShape(11.dp),
                      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                      colors = ButtonDefaults.buttonColors(containerColor = course.accentColor),
                      modifier =
                        Modifier.fillMaxWidth()
                          .padding(top = 4.dp)
                          .minimumInteractiveComponentSize()
                          .testTag("pdf_lesson_open_${lesson.id}"),
                    ) {
                      Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(6.dp))
                      Text(
                        text = "مطالعه متن کامل PDF و جدول‌بندی فصل",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                    Row(
                      modifier = Modifier.fillMaxWidth(),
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
