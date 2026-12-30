package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArticleSourceCategory
import com.example.model.TechnicalArticle
import com.example.model.TechnicalArticlesRepository
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan

@Composable
fun TechnicalArticlesSection(
  articles: List<TechnicalArticle> = TechnicalArticlesRepository.articles,
  headerTitle: String = "مقالات و پژوهش‌های تخصصی",
  headerSubtitle: String = "مرجع مقالات پایش وضعیت و روغن توربین، روش‌های تولید فولاد ایران و فناوری بومی PERED",
  showFiltersAndSearch: Boolean = true,
  onAskAiAboutArticle: ((TechnicalArticle) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var selectedCategoryName by rememberSaveable { mutableStateOf(ArticleSourceCategory.ALL.name) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var openArticleId by rememberSaveable { mutableStateOf<String?>(null) }

  val selectedCategory =
    ArticleSourceCategory.entries.firstOrNull { it.name == selectedCategoryName } ?: ArticleSourceCategory.ALL

  val filteredArticles =
    remember(articles, selectedCategory, searchQuery) {
      val q = searchQuery.trim().lowercase()
      articles.filter { art ->
        val catOk = selectedCategory == ArticleSourceCategory.ALL || art.category == selectedCategory
        val qOk =
          q.isEmpty() ||
            art.title.lowercase().contains(q) ||
            art.summary.lowercase().contains(q) ||
            art.sourceName.lowercase().contains(q) ||
            art.sections.any { it.first.lowercase().contains(q) || it.second.lowercase().contains(q) }
        catOk && qOk
      }
    }

  val activeArticle = openArticleId?.let { id -> TechnicalArticlesRepository.articles.firstOrNull { it.id == id } }

  if (activeArticle != null) {
    ArticleReaderDialog(
      article = activeArticle,
      onOpenSourceUrl = { url ->
        runCatching {
          context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
      },
      onAskAi = onAskAiAboutArticle?.let { cb ->
        {
          openArticleId = null
          cb(activeArticle)
        }
      },
      onDismiss = { openArticleId = null },
    )
  }

  Column(
    modifier = modifier.fillMaxWidth().testTag("technical_articles_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    SectionCrownHeader(
      title = headerTitle,
      subtitle = headerSubtitle,
      icon = Icons.Rounded.Article,
      accentColor = IndustrialCyan,
      badgeText = "${filteredArticles.size} مقاله",
    )

    if (showFiltersAndSearch) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("جستجو در عنوان یا متن مقالات (مثلاً وارنیش، PERED، فولاد)...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon =
          if (searchQuery.isNotEmpty()) {
            {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
              }
            }
          } else null,
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("articles_search_input"),
      )

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(ArticleSourceCategory.entries) { cat ->
          val selected = selectedCategory == cat
          FilterChip(
            selected = selected,
            onClick = { selectedCategoryName = cat.name },
            label = { Text(cat.shortLabel, maxLines = 1) },
            modifier = Modifier.testTag("article_filter_${cat.name}"),
          )
        }
      }
    }

    if (filteredArticles.isEmpty()) {
      Elevated3DBevelCard(accentColor = MaterialTheme.colorScheme.outline) {
        Text(
          text = "مقاله‌ای مطابق جستجوی شما پیدا نشد.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      filteredArticles.forEach { article ->
        ArticleSummaryCard(
          article = article,
          onClick = { openArticleId = article.id },
        )
      }
    }
  }
}

@Composable
private fun ArticleSummaryCard(
  article: TechnicalArticle,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, article.category.accentColor.copy(alpha = 0.42f)),
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("article_card_${article.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = article.category.accentColor.copy(alpha = 0.16f),
        ) {
          Text(
            text = article.category.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = article.category.accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Text(
          text = article.readTimeBadge,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Text(
        text = article.title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Text(
        text = article.summary,
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = article.sourceName,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = "مطالعه مقاله ←",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = article.category.accentColor,
        )
      }
    }
  }
}

@Composable
private fun ArticleReaderDialog(
  article: TechnicalArticle,
  onOpenSourceUrl: (String) -> Unit,
  onAskAi: (() -> Unit)?,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF0E2036),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFE2E8F0),
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = article.category.accentColor.copy(alpha = 0.22f),
        ) {
          Text(
            text = "${article.category.shortLabel} • ${article.readTimeBadge}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = article.category.accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Text(
          text = article.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.heightIn(max = 430.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = article.summary,
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
          color = Color(0xFFCBD5E1),
        )

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF132C47),
          border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "نکات کلیدی مهندسی:",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = EmeraldEco,
            )
            article.keyHighlights.forEach { pt ->
              Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(15.dp).padding(top = 2.dp))
                Text(pt, style = MaterialTheme.typography.bodySmall, color = Color.White)
              }
            }
          }
        }

        article.sections.forEach { (heading, body) ->
          HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = heading,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = ChadormaluAmber,
            )
            Text(
              text = body,
              style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
              color = Color(0xFFE2E8F0),
            )
          }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { onOpenSourceUrl(article.sourceUrl) },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp), tint = IndustrialCyan)
            Spacer(Modifier.width(5.dp))
            Text("مشاهده منبع وب", style = MaterialTheme.typography.labelSmall, color = Color.White)
          }
          if (onAskAi != null) {
            Button(
              onClick = onAskAi,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(5.dp))
              Text("تحلیل بیشتر با AI", style = MaterialTheme.typography.labelSmall)
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("article_dialog_close")) {
        Text("بستن", color = IndustrialCyan, fontWeight = FontWeight.Bold)
      }
    },
  )
}
