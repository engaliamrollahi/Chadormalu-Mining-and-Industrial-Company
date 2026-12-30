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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.UserPreferencesState
import com.example.model.ChangelogRepository
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.IndustrialCyan

@Composable
fun ChangelogDetailScreen(
  groupIndex: Int,
  prefs: UserPreferencesState,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val isEn = prefs.language == AppLanguage.ENGLISH
  val group =
    remember(groupIndex) {
      ChangelogRepository.groupedTenByTen.firstOrNull { it.groupIndex == groupIndex }
        ?: ChangelogRepository.groupedTenByTen.first()
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.widthIn(max = 880.dp).fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      SectionCrownHeader(
        title = if (isEn) group.rangeTitleEn else group.rangeTitleFa,
        subtitle = group.shortSummaryFa,
        icon = Icons.Rounded.History,
        accentColor = ChadormaluAmber,
        badgeText = "${group.entries.size} نسخه",
      )

      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 18.dp),
      ) {
        items(group.entries, key = { it.versionNumber }) { entry ->
          Elevated3DBevelCard(accentColor = IndustrialCyan, contentPadding = PaddingValues(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color = ChadormaluAmber.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.5f)),
              ) {
                Text(
                  text = "نسخه ${entry.versionLabel}",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = ChadormaluAmber,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Text(
                text = "جلالی: ${entry.jalaliDate}  •  میلادی: ${entry.gregorianDate}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = if (isEn) entry.headlineEn else entry.headlineFa,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            entry.highlightsFa.forEach { bullet ->
              Text(
                text = "• $bullet",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}
