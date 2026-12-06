package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CcppSlidePart
import com.example.model.CombinedCycleSlide
import com.example.model.CombinedCycleSlidesRepository
import com.example.ui.screens.DrawableBannerImage
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import kotlinx.coroutines.launch

@Composable
fun CombinedCycleSlidesSection(modifier: Modifier = Modifier) {
  val slides = CombinedCycleSlidesRepository.slides
  val pagerState = rememberPagerState(pageCount = { slides.size })
  val chipRowState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()

  val currentSlide = slides[pagerState.currentPage]

  LaunchedEffect(pagerState.currentPage) {
    chipRowState.animateScrollToItem(pagerState.currentPage)
  }

  Column(
    modifier = modifier.fillMaxWidth().testTag("ccpp_slides_section"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Deck Header & Part Selector
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MapnaCyan.copy(alpha = 0.35f)),
      tonalElevation = 1.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ViewCarousel,
              contentDescription = null,
              tint = MapnaCyan,
              modifier = Modifier.size(22.dp),
            )
            Column {
              Text(
                text = "اسلایدهای تخصصی بخش‌های نیروگاه سیکل ترکیبی",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "هر بخش در یک اسلاید مجزا (سویچ با کشیدن یا دکمه‌ها)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(50),
            color = ChadormaluAmber,
          ) {
            Text(
              text = "${pagerState.currentPage + 1} / ${slides.size}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF1A1203),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        // Part Filter Jump Row (Part 1, Part 2, Part 3)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          CcppSlidePart.entries.forEach { part ->
            val selected = currentSlide.part == part
            val targetIdx = slides.indexOfFirst { it.part == part }.coerceAtLeast(0)
            FilterChip(
              selected = selected,
              onClick = {
                coroutineScope.launch { pagerState.animateScrollToPage(targetIdx) }
              },
              label = {
                Text(
                  text = part.shortLabel,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
              },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ccpp_part_${part.name}"),
            )
          }
        }

        // Quick-Jump Numbered Slide Pills
        LazyRow(
          state = chipRowState,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          itemsIndexed(slides, key = { _, s -> s.id }) { index, slide ->
            val selected = index == pagerState.currentPage
            FilterChip(
              selected = selected,
              onClick = {
                coroutineScope.launch { pagerState.animateScrollToPage(index) }
              },
              label = {
                Text(
                  text = "${slide.slideNumber}. ${slide.title}",
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                )
              },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MapnaCyan,
                  selectedLabelColor = Color(0xFF041C24),
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("ccpp_slide_pill_${slide.slideNumber}"),
            )
          }
        }

        LinearProgressIndicator(
          progress = { (pagerState.currentPage + 1) / slides.size.toFloat() },
          color = MapnaCyan,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)),
        )
      }
    }

    // Main Swipeable Slide Deck
    HorizontalPager(
      state = pagerState,
      beyondViewportPageCount = 0,
      pageSpacing = 12.dp,
      modifier = Modifier.fillMaxWidth().testTag("ccpp_horizontal_pager"),
    ) { page ->
      CombinedCycleSlideCard(
        slide = slides[page],
        totalSlides = slides.size,
      )
    }

    // Previous / Next Slide Controls
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedButton(
        onClick = {
          if (pagerState.currentPage > 0) {
            coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
          }
        },
        enabled = pagerState.currentPage > 0,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ccpp_prev_slide"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("اسلاید قبلی", style = MaterialTheme.typography.labelLarge)
      }

      Button(
        onClick = {
          if (pagerState.currentPage < slides.lastIndex) {
            coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
          }
        },
        enabled = pagerState.currentPage < slides.lastIndex,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ccpp_next_slide"),
      ) {
        Text("اسلاید بعدی", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun CombinedCycleSlideCard(
  slide: CombinedCycleSlide,
  totalSlides: Int,
) {
  val context = LocalContext.current

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MapnaCyan.copy(alpha = 0.35f)),
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().testTag("ccpp_slide_card_${slide.slideNumber}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Slide Hero Image Banner
      Box(
        modifier = Modifier.fillMaxWidth().height(156.dp).clip(RoundedCornerShape(16.dp)),
      ) {
        DrawableBannerImage(
          imageRes = slide.imageRes,
          contentDescription = slide.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color.Black.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.78f)),
                ),
              ),
        )

        Surface(
          shape = RoundedCornerShape(50),
          color = MapnaCyan,
          modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
        ) {
          Text(
            text = "اسلاید ${slide.slideNumber} از $totalSlides",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF041C24),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }

        Surface(
          shape = RoundedCornerShape(50),
          color = Color.Black.copy(alpha = 0.68f),
          modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
        ) {
          Text(
            text = slide.part.label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }

        Column(
          modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = slide.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          Text(
            text = slide.englishTitle,
            style = MaterialTheme.typography.labelSmall,
            color = ChadormaluAmber,
          )
        }
      }

      Text(
        text = slide.subtitle,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
      )

      // Working Principle Block
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "اساس کار و مکانیسم عملکرد",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = slide.workingPrinciple,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Key Points
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "اجزا و نکات کلیدی",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        slide.keyPoints.forEachIndexed { idx, point ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Surface(
              shape = CircleShape,
              color = MapnaCyan.copy(alpha = 0.2f),
              modifier = Modifier.size(22.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "${idx + 1}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MapnaCyan,
                )
              }
            }
            Text(
              text = point,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Specs Table
      if (slide.specs.isNotEmpty()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            slide.specs.forEachIndexed { idx, spec ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = spec.label,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.weight(0.95f),
                )
                Column(
                  modifier = Modifier.weight(1.05f),
                  horizontalAlignment = Alignment.End,
                ) {
                  Text(
                    text = spec.value,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                  )
                  if (spec.unit.isNotBlank()) {
                    Text(
                      text = spec.unit,
                      style = MaterialTheme.typography.labelSmall,
                      color = EmeraldEco,
                      textAlign = TextAlign.End,
                    )
                  }
                }
              }
              if (idx != slide.specs.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
              }
            }
          }
        }
      }

      // Operator Tip
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = ChadormaluAmber.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(10.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.Engineering,
            contentDescription = null,
            tint = ChadormaluAmber,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "نکته بهره‌بردار: ${slide.operatorTip}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Source Link Button
      OutlinedButton(
        onClick = {
          val ok =
            runCatching {
              context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(slide.part.sourceUrl)))
            }.isSuccess
          if (!ok) {
            Toast.makeText(context, "مرورگر در دسترس نیست.", Toast.LENGTH_SHORT).show()
          }
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "مرجع علمی: ${slide.part.sourceUrl.removePrefix("https://")}",
          style = MaterialTheme.typography.labelMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
