package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PdfFullContentRepository
import com.example.model.PdfLessonSection
import com.example.model.PdfTrainingCourse
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco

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

  val scrollState = rememberScrollState()
  LaunchedEffect(lesson.id) {
    scrollState.scrollTo(0)
  }

  val document =
    remember(course.id, lesson.id) {
      PdfFullContentRepository.getDocument(course = course, lesson = lesson)
    }

  val lessonIndex =
    remember(course.id, lesson.id) {
      course.lessons.indexOfFirst { it.id == lesson.id }.coerceAtLeast(0)
    }
  val prevLesson = course.lessons.getOrNull(lessonIndex - 1)
  val nextLesson = course.lessons.getOrNull(lessonIndex + 1)

  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(scrollState)
        .navigationBarsPadding(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Chapter navigation bar (returns to course list)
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

    // Chapter hero header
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
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = course.accentColor.copy(alpha = 0.16f),
          ) {
            Text(
              text = document.pageRefBadge,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = course.accentColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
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

    // Learning Objectives
    if (document.objectives.isNotEmpty()) {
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
            Icon(
              imageVector = Icons.Rounded.MenuBook,
              contentDescription = null,
              tint = EmeraldEco,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "اهداف آموزشی این فصل",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = EmeraldEco,
            )
          }
          document.objectives.forEach { obj ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = EmeraldEco,
                modifier = Modifier.padding(top = 2.dp).size(15.dp),
              )
              Text(
                text = obj,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp,
              )
            }
          }
        }
      }
    }

    // Full Organized Content Sections
    document.sections.forEachIndexed { secIdx, section ->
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
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = course.accentColor.copy(alpha = 0.18f),
              modifier = Modifier.size(26.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = toPersianNum(secIdx + 1),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color = course.accentColor,
                )
              }
            }
            Text(
              text = section.heading,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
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

          if (section.specs.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = course.accentColor.copy(alpha = 0.15f),
                    ) {
                      Text(
                        text = spec.param,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = course.accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                    Text(
                      text = spec.value,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                      lineHeight = 22.sp,
                    )
                    if (spec.note.isNotBlank()) {
                      Text(
                        text = spec.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 19.sp,
                      )
                    }
                  }
                }
              }
            }
          }

          if (section.steps.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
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
                    Surface(
                      shape = RoundedCornerShape(7.dp),
                      color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                      modifier = Modifier.padding(top = 2.dp),
                    ) {
                      Text(
                        text = toPersianNum(stepIdx + 1),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                    Text(
                      text = stepText,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      lineHeight = 21.sp,
                      modifier = Modifier.weight(1f),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // Golden Field Notes
    if (document.fieldNotes.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = ChadormaluAmber.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Lightbulb,
              contentDescription = null,
              tint = ChadormaluAmber,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "نکات طلایی بهره‌برداری و آزمون",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = ChadormaluAmber,
            )
          }
          document.fieldNotes.forEach { note ->
            Text(
              text = "• $note",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              lineHeight = 20.sp,
            )
          }
        }
      }
    }

    // Quick Actions (Tree + AI)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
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

    // Previous / Next Chapter Controls
    Row(
      modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (prevLesson != null) {
        OutlinedButton(
          onClick = { onSelectLesson(prevLesson) },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("pdf_reader_prev"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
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
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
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
