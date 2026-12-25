package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ChadormaluAmber

@Composable
fun AppTopBar(
  title: String,
  subtitle: String?,
  showBackButton: Boolean,
  onBackClick: () -> Unit,
  isBookmarked: Boolean?,
  onToggleBookmark: (() -> Unit)?,
  showAboutAccentBadge: Boolean,
  isDarkTheme: Boolean = true,
  versionName: String? = null,
  onSearchClick: (() -> Unit)? = null,
  onToggleTheme: (() -> Unit)? = null,
  onMenuClick: (() -> Unit)? = null,
  hudContent: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().testTag("app_top_bar"),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
    tonalElevation = 2.dp,
    shadowElevation = 4.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (showBackButton) {
            IconButton(
              onClick = onBackClick,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("top_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.back_button_desc),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          } else {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color.White,
              border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.65f)),
              modifier = Modifier.padding(start = 4.dp, end = 8.dp).size(38.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.ic_chadormalu_emblem),
                contentDescription = "نشان چادرملو",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(3.dp),
              )
            }
          }

          AnimatedContent(
            targetState = title to subtitle,
            transitionSpec = {
              (fadeIn() + slideInVertically { -it / 4 }) togetherWith
                (fadeOut() + slideOutVertically { it / 4 })
            },
            label = "top_bar_title_anim",
            modifier = Modifier.weight(1f).padding(end = 2.dp),
          ) { (animTitle, animSubtitle) ->
            Column {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = animTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false),
                )
                if (!showBackButton && !versionName.isNullOrBlank()) {
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                  ) {
                    Text(
                      text = "v$versionName",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                  }
                }
              }
              if (!animSubtitle.isNullOrBlank()) {
                Text(
                  text = animSubtitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
          if (showAboutAccentBadge) {
            Surface(
              shape = CircleShape,
              color = ChadormaluAmber,
              modifier = Modifier.padding(horizontal = 2.dp).size(30.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.Info,
                  contentDescription = "درباره برنامه و سازنده",
                  tint = Color(0xFF1A1203),
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }

          if (isBookmarked != null && onToggleBookmark != null) {
            val bookmarkScale by
              animateFloatAsState(
                targetValue = if (isBookmarked) 1.18f else 1f,
                animationSpec =
                  spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                  ),
                label = "bookmark_scale",
              )
            IconButton(
              onClick = onToggleBookmark,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("bookmark_button"),
            ) {
              Icon(
                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription =
                  stringResource(
                    if (isBookmarked) R.string.bookmark_remove_desc else R.string.bookmark_add_desc,
                  ),
                tint = if (isBookmarked) ChadormaluAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier =
                  Modifier.graphicsLayer {
                    scaleX = bookmarkScale
                    scaleY = bookmarkScale
                  },
              )
            }
          }

          if (onSearchClick != null) {
            IconButton(
              onClick = onSearchClick,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("top_bar_search_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "جستجو",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp),
              )
            }
          }

          if (onToggleTheme != null) {
            IconButton(
              onClick = onToggleTheme,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("top_bar_theme_button"),
            ) {
              Icon(
                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = if (isDarkTheme) "تغییر به تم روشن" else "تغییر به تم تاریک",
                tint = if (isDarkTheme) ChadormaluAmber else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
              )
            }
          }

          if (onMenuClick != null) {
            IconButton(
              onClick = onMenuClick,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("top_bar_menu_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Menu,
                contentDescription = "منوی برنامه",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp),
              )
            }
          }
        }
      }

      if (hudContent != null) {
        hudContent()
      }
    }
  }
}
