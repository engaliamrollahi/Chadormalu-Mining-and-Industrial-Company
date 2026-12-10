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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Info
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
import androidx.compose.ui.platform.testTag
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
            .padding(horizontal = 12.dp, vertical = 8.dp),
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
            Spacer(modifier = Modifier.width(2.dp))
          }

          AnimatedContent(
            targetState = title to subtitle,
            transitionSpec = {
              (fadeIn() + slideInVertically { -it / 4 }) togetherWith
                (fadeOut() + slideOutVertically { it / 4 })
            },
            label = "top_bar_title_anim",
            modifier = Modifier.padding(end = 4.dp),
          ) { (animTitle, animSubtitle) ->
            Column {
              Text(
                text = animTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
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
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (showAboutAccentBadge) {
            Surface(
              shape = CircleShape,
              color = ChadormaluAmber,
              modifier = Modifier.size(34.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.Info,
                  contentDescription = "درباره برنامه و سازنده",
                  tint = Color(0xFF1A1203),
                  modifier = Modifier.size(20.dp),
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
        }
      }

      if (hudContent != null) {
        hudContent()
      }
    }
  }
}
