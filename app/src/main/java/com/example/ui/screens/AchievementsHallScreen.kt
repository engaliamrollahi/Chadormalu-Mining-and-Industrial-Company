package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.UserPreferencesState
import com.example.model.AvatarAndAchievementCatalog
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco

@Composable
fun AchievementsHallScreen(
  prefs: UserPreferencesState,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val isEn = prefs.language == AppLanguage.ENGLISH
  val all = AvatarAndAchievementCatalog.achievements100
  val categories = remember { listOf("همه") + all.map { it.categoryFa }.distinct() }
  var selectedCategory by rememberSaveable { mutableStateOf("همه") }

  val filtered =
    remember(selectedCategory) {
      if (selectedCategory == "همه") all else all.filter { it.categoryFa == selectedCategory }
    }
  val unlockedCount = all.count { it.id in prefs.unlockedAchievements }

  Box(modifier = modifier.fillMaxSize().testTag("achievements_hall_screen"), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.widthIn(max = 880.dp).fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      SectionCrownHeader(
        title = if (isEn) "100 Achievements Hall" else "تالار افتخارات و ۱۰۰ دستاورد",
        subtitle = if (isEn) "Collect honor badges across every division" else "کسب نشان‌های افتخار در معدن، نیروگاه و هوش مصنوعی",
        icon = Icons.Rounded.EmojiEvents,
        accentColor = ChadormaluAmber,
        badgeText = "$unlockedCount / ${all.size}",
      )

      Elevated3DBevelCard(accentColor = ChadormaluAmber, contentPadding = PaddingValues(12.dp)) {
        val ratio = unlockedCount.toFloat() / all.size.coerceAtLeast(1)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(if (isEn) "Overall Completion" else "پیشرفت کل دستاوردها", style = MaterialTheme.typography.labelLarge)
          Text("${(ratio * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = ChadormaluAmber, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
          progress = { ratio },
          color = ChadormaluAmber,
          modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
        )
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(categories) { cat ->
          FilterChip(
            selected = selectedCategory == cat,
            onClick = { selectedCategory = cat },
            label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
          )
        }
      }

      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
      ) {
        items(filtered, key = { it.id }) { item ->
          val unlocked = item.id in prefs.unlockedAchievements
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (unlocked) EmeraldEco.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, if (unlocked) EmeraldEco.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (unlocked) EmeraldEco else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(26.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (isEn) item.titleEn else item.titleFa,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = item.descFa,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Surface(
                shape = RoundedCornerShape(50),
                color = if (unlocked) EmeraldEco.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
              ) {
                Text(
                  text = if (unlocked) (if (isEn) "Unlocked" else "تکمیل‌شده") else (if (isEn) "Locked" else "در انتظار"),
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (unlocked) EmeraldEco else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}
