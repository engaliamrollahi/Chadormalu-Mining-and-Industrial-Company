package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CompanyNewsRepository
import com.example.model.CompanyNewsResult
import com.example.model.NewsArticleItem
import com.example.model.NewsCategory
import com.example.model.NewsSourceMode
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.IronTerracotta
import kotlinx.coroutines.launch

@Composable
fun CompanyNewsScreen(
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var newsState by remember { mutableStateOf(CompanyNewsRepository.loadInitialCachedOrDefault(context)) }
  var isRefreshing by remember { mutableStateOf(false) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategoryName by rememberSaveable { mutableStateOf(NewsCategory.ALL.name) }

  val selectedCategory =
    remember(selectedCategoryName) {
      NewsCategory.entries.firstOrNull { it.name == selectedCategoryName } ?: NewsCategory.ALL
    }

  fun triggerOnlineRefresh(showToastOnFail: Boolean = false) {
    if (isRefreshing) return
    isRefreshing = true
    scope.launch {
      val result = CompanyNewsRepository.refreshOnline(context)
      newsState = result
      isRefreshing = false
      if (result.mode == NewsSourceMode.LIVE_ONLINE) {
        Toast.makeText(context, "اخبار و اطلاعیه‌ها به‌روزرسانی شد", Toast.LENGTH_SHORT).show()
      } else if (showToastOnFail) {
        Toast.makeText(context, result.statusMessageFa, Toast.LENGTH_SHORT).show()
      }
    }
  }

  // Attempt silent online refresh once on screen entry
  LaunchedEffect(Unit) {
    triggerOnlineRefresh(showToastOnFail = false)
  }

  val filteredArticles =
    remember(newsState.articles, selectedCategory, searchQuery) {
      val q = searchQuery.trim()
      newsState.articles.filter { item ->
        val catOk = selectedCategory == NewsCategory.ALL || item.resolvedCategory() == selectedCategory
        val qOk =
          q.isEmpty() ||
            item.titleFa.contains(q, ignoreCase = true) ||
            item.summaryFa.contains(q, ignoreCase = true) ||
            item.sourceNameFa.contains(q, ignoreCase = true)
        catOk && qOk
      }
    }

  fun openSafeSource(url: String) {
    if (!CompanyNewsRepository.isSafeExternalUrl(url)) return
    runCatching {
      context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.onFailure {
      Toast.makeText(context, "امکان باز کردن لینک در مرورگر وجود ندارد", Toast.LENGTH_SHORT).show()
    }
  }

  Box(
    modifier = modifier.fillMaxSize().testTag("company_news_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 920.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      BreadcrumbBar(items = listOf("خانه", "سامانه‌ها و اطلاع‌رسانی", "آخرین اخبار و اطلاعیه‌ها"))

      StaggeredEntrance(index = 0) {
        SectionCrownHeader(
          title = "آخرین اخبار و اطلاعیه‌های چادرملو",
          subtitle = "دریافت آنلاین فید رسمی و اطلاعیه‌های شرکت معدنی و صنعتی چادرملو همراه با کش آفلاین",
          icon = Icons.Rounded.Campaign,
          accentColor = ChadormaluAmber,
        )
      }

      // Status & Online Refresh Card
      StaggeredEntrance(index = 1) {
        NewsSyncStatusCard(
          state = newsState,
          isRefreshing = isRefreshing,
          onRefreshClick = { triggerOnlineRefresh(showToastOnFail = true) },
        )
      }

      // Search Input
      StaggeredEntrance(index = 2) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          label = { Text("جستجو در اخبار و اطلاعیه‌ها...") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("news_search_input"),
        )
      }

      // Category Filter Strip
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("news_category_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        NewsCategory.entries.forEach { cat ->
          val isSelected = cat == selectedCategory
          FilterChip(
            selected = isSelected,
            onClick = { selectedCategoryName = cat.name },
            label = { Text(cat.labelFa, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = ChadormaluAmber.copy(alpha = 0.2f),
                selectedLabelColor = ChadormaluAmber,
              ),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("news_cat_${cat.name.lowercase()}"),
          )
        }
      }

      if (filteredArticles.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.Newspaper, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(34.dp))
            Text(
              text = "خبری مطابق فیلتر یا جستجوی فعلی پیدا نشد.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        filteredArticles.forEachIndexed { idx, article ->
          StaggeredEntrance(index = (idx + 3).coerceAtMost(8)) {
            NewsArticleCard(
              article = article,
              onOpenSource = { openSafeSource(article.sourceUrl) },
            )
          }
        }
      }

      // Admin publish tip
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "منبع فید آنلاین: پوشه dlc/news/news_feed.json در مخزن گیت‌هاب پروژه (قابل به‌روزرسانی مستقیم توسط مدیر سامانه بدون نیاز به انتشار نسخه جدید).",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(12.dp),
        )
      }
    }
  }
}

@Composable
private fun NewsSyncStatusCard(
  state: CompanyNewsResult,
  isRefreshing: Boolean,
  onRefreshClick: () -> Unit,
) {
  val statusColor =
    when (state.mode) {
      NewsSourceMode.LIVE_ONLINE -> EmeraldEco
      NewsSourceMode.LOCAL_CACHE -> IndustrialCyan
      NewsSourceMode.DEFAULT_PUBLIC_INFO -> ChadormaluAmber
    }
  val statusIcon =
    when (state.mode) {
      NewsSourceMode.LIVE_ONLINE -> Icons.Rounded.CloudDone
      else -> Icons.Rounded.CloudOff
    }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = statusColor.copy(alpha = 0.12f),
    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth().testTag("news_sync_status_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(20.dp))
          Column {
            Text(
              text = state.mode.labelFa,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = statusColor,
            )
            Text(
              text = "به‌روزرسانی: ${state.updatedAtLabel}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Button(
          onClick = onRefreshClick,
          enabled = !isRefreshing,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("news_refresh_online_btn"),
        ) {
          if (isRefreshing) {
            CircularProgressIndicator(
              strokeWidth = 2.dp,
              color = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(16.dp),
            )
          } else {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          }
          Spacer(Modifier.width(6.dp))
          Text(if (isRefreshing) "در حال دریافت..." else "به‌روزرسانی", style = MaterialTheme.typography.labelMedium)
        }
      }
      Text(
        text = state.statusMessageFa,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      state.errorDetailFa?.let { detail ->
        Text(
          text = "علت عدم اتصال زنده: $detail",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun NewsArticleCard(
  article: NewsArticleItem,
  onOpenSource: () -> Unit,
) {
  val cat = article.resolvedCategory()
  val catColor: Color =
    when (cat) {
      NewsCategory.MINING -> IronTerracotta
      NewsCategory.STEEL -> IndustrialCyan
      NewsCategory.POWER -> EmeraldEco
      else -> ChadormaluAmber
    }
  val hasSafeUrl = CompanyNewsRepository.isSafeExternalUrl(article.sourceUrl)

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (article.isPinned) 1.5.dp else 1.dp,
        color = if (article.isPinned) catColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
      ),
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().testTag("news_card_${article.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          if (article.isPinned) {
            Icon(Icons.Rounded.PushPin, contentDescription = "اطلاعیه سنجاق‌شده", tint = catColor, modifier = Modifier.size(15.dp))
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = catColor.copy(alpha = 0.16f),
          ) {
            Text(
              text = cat.labelFa,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = catColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
        Text(
          text = article.publishedDateFa,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Text(
        text = article.titleFa,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = article.summaryFa,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "منبع: ${article.sourceNameFa}",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (hasSafeUrl) {
          OutlinedButton(
            onClick = onOpenSource,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("news_open_source_${article.id}"),
          ) {
            Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text("مشاهده منبع", style = MaterialTheme.typography.labelSmall)
          }
        }
      }
    }
  }
}
