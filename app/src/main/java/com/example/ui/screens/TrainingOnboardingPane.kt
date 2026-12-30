package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OnboardingSyllabusModule
import com.example.model.OnboardingSyllabusRepository
import com.example.model.TrainingDiscipline
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan

@Composable
internal fun TrainingOnboardingPane(
  discipline: TrainingDiscipline,
  onOpenRelatedPdfCourse: (courseId: String) -> Unit,
  onAskAiModule: (OnboardingSyllabusModule) -> Unit,
) {
  val modules =
    remember(discipline) {
      OnboardingSyllabusRepository.forDiscipline(discipline)
    }
  val totalHours = remember(modules) { modules.sumOf { it.hours } }

  LazyColumn(
    modifier = Modifier.fillMaxSize().navigationBarsPadding(),
    contentPadding = PaddingValues(bottom = 20.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "onboarding_header") {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = discipline.accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, discipline.accentColor.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.School,
              contentDescription = null,
              tint = discipline.accentColor,
              modifier = Modifier.size(22.dp),
            )
            Text(
              text = "سرفصل‌های آموزش بدو استخدام — ${discipline.title}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            text = "${modules.size} پودمان آموزشی • جمع ساعات دوره: $totalHours ساعت (مطابق برنامه رسمی نیروگاه چادرملو بدون ذکر اسامی مدرسین)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    items(modules, key = { it.id }) { mod ->
      OnboardingModuleCard(
        module = mod,
        onOpenRelatedPdfCourse = onOpenRelatedPdfCourse,
        onAskAiModule = onAskAiModule,
      )
    }
  }
}

@Composable
private fun OnboardingModuleCard(
  module: OnboardingSyllabusModule,
  onOpenRelatedPdfCourse: (String) -> Unit,
  onAskAiModule: (OnboardingSyllabusModule) -> Unit,
) {
  val accent = if (module.isSpecialized) ChadormaluAmber else IndustrialCyan
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.1.dp, accent.copy(alpha = 0.38f)),
    tonalElevation = 1.dp,
    modifier = Modifier.fillMaxWidth().testTag("onboarding_mod_${module.id}"),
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
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(9.dp),
            color = accent.copy(alpha = 0.16f),
            modifier = Modifier.size(30.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = module.moduleNumber.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
              )
            }
          }
          Surface(shape = RoundedCornerShape(8.dp), color = accent.copy(alpha = 0.13f)) {
            Text(
              text = module.weekLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = accent,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
        Surface(shape = RoundedCornerShape(50), color = EmeraldEco.copy(alpha = 0.14f)) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(13.dp))
            Text(
              text = "${module.hours} ساعت (${module.days} روز)",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = EmeraldEco,
            )
          }
        }
      }

      Text(
        text = module.title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

      Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        module.topics.forEach { topic ->
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = accent,
              modifier = Modifier.padding(top = 3.dp).size(14.dp),
            )
            Text(
              text = topic,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
              lineHeight = 20.sp,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (module.relatedCourseId != null) {
          Button(
            onClick = { onOpenRelatedPdfCourse(module.relatedCourseId) },
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text("متن کامل PDF مرتبط", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
          }
        }
        OutlinedButton(
          onClick = { onAskAiModule(module) },
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(Modifier.width(5.dp))
          Text("توضیح با AI", style = MaterialTheme.typography.labelSmall)
        }
      }
    }
  }
}
