package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnimationLevel
import com.example.data.GraphicsQuality
import com.example.data.UserPreferencesState
import com.example.model.HomeDeepRoute
import com.example.model.HomeExplorerNode
import com.example.model.HomeHierarchyCatalog
import com.example.ui.components.shimmerSheen
import com.example.ui.components.springPressScale
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalAppVisualConfig
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold
import com.example.ui.theme.adaptiveColor
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
  prefs: UserPreferencesState = UserPreferencesState(),
  hapticsEnabled: Boolean = prefs.hapticsEnabled,
  isGuestMode: Boolean = prefs.isGuestMode,
  onIndustrialClick: () -> Unit,
  onMiningClick: () -> Unit,
  onLiveWalkthroughClick: () -> Unit = {},
  onLibraryClick: () -> Unit = {},
  onSystemsClick: () -> Unit = {},
  onGuideClick: () -> Unit = {},
  onSettingsClick: () -> Unit = {},
  onAboutClick: () -> Unit = {},
  onSolarClick: () -> Unit = {},
  onCombinedCycleClick: () -> Unit = {},
  onPowerShowcaseClick: () -> Unit = {},
  onSteelmakingClick: () -> Unit = {},
  onPelletizingClick: () -> Unit = {},
  onAiStudioClick: () -> Unit = {},
  onProfileClick: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  var showWelcomeBanner by rememberSaveable { mutableStateOf(true) }
  var selectedPathRaw by rememberSaveable { mutableStateOf("") }
  val countdownFraction = remember { Animatable(1f) }

  val pathIds =
    remember(selectedPathRaw) {
      if (selectedPathRaw.isBlank()) emptyList() else selectedPathRaw.split("|").filter { it.isNotBlank() }
    }
  val resolvedPath = remember(pathIds) { HomeHierarchyCatalog.resolvePath(pathIds) }
  val activeNode = resolvedPath.lastOrNull()

  BackHandler(enabled = pathIds.isNotEmpty()) {
    selectedPathRaw = pathIds.dropLast(1).joinToString("|")
  }

  LaunchedEffect(Unit) {
    if (showWelcomeBanner) {
      countdownFraction.animateTo(
        targetValue = 0f,
        animationSpec = tween(durationMillis = 5200, easing = LinearEasing),
      )
      delay(80L)
      showWelcomeBanner = false
    }
  }

  fun triggerHaptic() {
    if (hapticsEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
  }

  fun openDeepRoute(route: HomeDeepRoute?) {
    when (route) {
      HomeDeepRoute.INDUSTRIAL -> onIndustrialClick()
      HomeDeepRoute.MINING -> onMiningClick()
      HomeDeepRoute.SOLAR_HUB -> onSolarClick()
      HomeDeepRoute.COMBINED_CYCLE -> onCombinedCycleClick()
      HomeDeepRoute.PELLETIZING -> onPelletizingClick()
      HomeDeepRoute.STEELMAKING -> onSteelmakingClick()
      null -> Unit
    }
  }

  // Strictly non-scrolling viewport with ONLY:
  // 1) Auto-hiding welcome banner (name + role(s))
  // 2) Full-screen sliding in-place Industry / Mining -> Sub-units -> Power -> Solar 4 sites -> Specs & Photos!
  BoxWithConstraints(
    modifier = modifier.fillMaxSize().testTag("home_screen"),
    contentAlignment = Alignment.Center,
  ) {
    val isWide = maxWidth >= 600.dp
    val gap = if (maxHeight < 600.dp) 8.dp else 10.dp

    Column(
      modifier =
        Modifier
          .widthIn(max = 920.dp)
          .fillMaxSize()
          .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(gap),
    ) {
      // Auto-hiding Welcome Banner (fades out after ~5 seconds)
      AnimatedVisibility(
        visible = showWelcomeBanner,
        enter = fadeIn(tween(250)) + expandVertically(tween(250)),
        exit = fadeOut(tween(520)) + shrinkVertically(tween(520)),
      ) {
        HomeWelcomeGreetingBanner(
          prefs = prefs,
          isGuestMode = isGuestMode,
          progress = countdownFraction.value,
          onClick = {
            triggerHaptic()
            onProfileClick()
          },
        )
      }

      // Breadcrumb + Back bar when drilled into Industry/Mining
      AnimatedVisibility(
        visible = activeNode != null,
        enter = fadeIn(tween(200)) + expandVertically(tween(200)),
        exit = fadeOut(tween(180)) + shrinkVertically(tween(180)),
      ) {
        HomeBreadcrumbBar(
          pathNodes = resolvedPath,
          onBack = {
            triggerHaptic()
            selectedPathRaw = pathIds.dropLast(1).joinToString("|")
          },
          onHome = {
            triggerHaptic()
            selectedPathRaw = ""
          },
          onJumpToDepth = { depth ->
            triggerHaptic()
            selectedPathRaw = pathIds.take(depth).joinToString("|")
          },
        )
      }

      // Sliding In-Place Content Area (fills 100% of remaining viewport height — ZERO empty space!)
      AnimatedContent(
        targetState = resolvedPath,
        transitionSpec = {
          val forward = targetState.size >= initialState.size
          val enter =
            slideInHorizontally(tween(280)) { if (forward) -it / 3 else it / 3 } + fadeIn(tween(240))
          val exit =
            slideOutHorizontally(tween(240)) { if (forward) it / 3 else -it / 3 } + fadeOut(tween(180))
          enter togetherWith exit
        },
        label = "home_sliding_drilldown",
        modifier = Modifier.fillMaxWidth().weight(1f),
      ) { currentPath ->
        val node = currentPath.lastOrNull()
        when {
          node == null -> {
            // Root: ONLY the 2 dramatic Industrial & Mining division cards filling 100% of the screen
            if (isWide) {
              Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(gap),
              ) {
                DivisionRootCard(
                  node = HomeHierarchyCatalog.industrialRootNode,
                  icon = Icons.Rounded.Factory,
                  testTag = "industrial_complex_card",
                  onClick = {
                    triggerHaptic()
                    selectedPathRaw = HomeHierarchyCatalog.industrialRootNode.id
                  },
                  modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                DivisionRootCard(
                  node = HomeHierarchyCatalog.miningRootNode,
                  icon = Icons.Rounded.Landscape,
                  testTag = "mining_complex_card",
                  onClick = {
                    triggerHaptic()
                    selectedPathRaw = HomeHierarchyCatalog.miningRootNode.id
                  },
                  modifier = Modifier.weight(1f).fillMaxHeight(),
                )
              }
            } else {
              Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(gap),
              ) {
                DivisionRootCard(
                  node = HomeHierarchyCatalog.industrialRootNode,
                  icon = Icons.Rounded.Factory,
                  testTag = "industrial_complex_card",
                  onClick = {
                    triggerHaptic()
                    selectedPathRaw = HomeHierarchyCatalog.industrialRootNode.id
                  },
                  modifier = Modifier.fillMaxWidth().weight(1f),
                )
                DivisionRootCard(
                  node = HomeHierarchyCatalog.miningRootNode,
                  icon = Icons.Rounded.Landscape,
                  testTag = "mining_complex_card",
                  onClick = {
                    triggerHaptic()
                    selectedPathRaw = HomeHierarchyCatalog.miningRootNode.id
                  },
                  modifier = Modifier.fillMaxWidth().weight(1f),
                )
              }
            }
          }

          node.isLeaf -> {
            // Leaf Details: public photos gallery + specs grid right inside Home (no new screen!)
            HomeNodeDetailView(
              node = node,
              onOpenFullPage =
                node.deepRoute?.let { route ->
                  {
                    triggerHaptic()
                    openDeepRoute(route)
                  }
                },
              modifier = Modifier.fillMaxSize(),
            )
          }

          else -> {
            // Intermediate Sub-Units: balanced full-height photo grid (2 cols, auto rows!)
            HomeChildrenPhotoGrid(
              children = node.children,
              gap = gap,
              onSelectChild = { child ->
                triggerHaptic()
                selectedPathRaw = (currentPath.map { it.id } + child.id).joinToString("|")
              },
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HomeWelcomeGreetingBanner(
  prefs: UserPreferencesState,
  isGuestMode: Boolean,
  progress: Float,
  onClick: () -> Unit,
) {
  val interaction = remember { MutableInteractionSource() }
  val titleInk = adaptiveColor(Color.White, Color(0xFF0F172A))
  val mutedInk = adaptiveColor(Color(0xFFCBD5E1), Color(0xFF334155))
  val bgStart = adaptiveColor(Color(0xFF0E233C), Color(0xFFFFFFFF))
  val bgEnd = adaptiveColor(Color(0xFF09172A), Color(0xFFEFF6FF))
  val borderTint = adaptiveColor(IndustrialCyan.copy(alpha = 0.48f), Color(0xFF0284C7).copy(alpha = 0.30f))

  val fullName =
    if (isGuestMode) "بازدید کننده سازمانی گرامی"
    else prefs.userName.ifBlank { "همکار گرامی" }
  val primaryRole = if (isGuestMode) "بازدید کننده سازمانی" else prefs.userRole.trim()
  val secondaryRole = if (isGuestMode) "" else prefs.userSecondaryRole.trim()

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = bgStart,
    border = BorderStroke(1.2.dp, borderTint),
    shadowElevation = 5.dp,
    modifier =
      Modifier
        .fillMaxWidth()
        .springPressScale(interaction)
        .clip(RoundedCornerShape(18.dp))
        .clickable(interactionSource = interaction, indication = null, onClick = onClick)
        .testTag("home_welcome_banner"),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Brush.horizontalGradient(listOf(bgStart, bgEnd))),
    ) {
      Canvas(modifier = Modifier.matchParentSize()) {
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(IndustrialCyan.copy(alpha = 0.22f), Color.Transparent),
              center = Offset(size.width * 0.1f, size.height * 0.5f),
              radius = size.width * 0.35f,
            ),
          center = Offset(size.width * 0.1f, size.height * 0.5f),
          radius = size.width * 0.35f,
        )
      }

      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = adaptiveColor(Color.White.copy(alpha = 0.08f), Color(0xFFE0F2FE)),
            border = BorderStroke(1.dp, adaptiveColor(Color.White.copy(alpha = 0.22f), Color(0xFF7DD3FC))),
            modifier = Modifier.size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(5.dp)) {
              Image(
                painter = painterResource(id = R.drawable.ic_chadormalu_emblem),
                contentDescription = "نشان چادرملو",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
              )
            }
          }

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Text(
                text = "خوش آمدید، $fullName",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = titleInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
              )
              if (!isGuestMode) {
                Icon(
                  imageVector = Icons.Rounded.Verified,
                  contentDescription = "پرسنل تاییدشده",
                  tint = EmeraldEco,
                  modifier = Modifier.size(15.dp),
                )
              }
            }
            if (primaryRole.isNotEmpty()) {
              Text(
                text = primaryRole,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = adaptiveColor(Color(0xFF7DD3FC), Color(0xFF0369A1)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            if (secondaryRole.isNotEmpty()) {
              Text(
                text = secondaryRole,
                style = MaterialTheme.typography.labelSmall,
                color = mutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(2.5.dp)
              .background(Color.White.copy(alpha = 0.10f)),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(Brush.horizontalGradient(listOf(IndustrialCyan, SolarSunGold, ChadormaluAmber))),
          )
        }
      }
    }
  }
}

@Composable
private fun HomeBreadcrumbBar(
  pathNodes: List<HomeExplorerNode>,
  onBack: () -> Unit,
  onHome: () -> Unit,
  onJumpToDepth: (Int) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = adaptiveColor(Color(0xFF0E2036), Color(0xFFF1F5F9)),
    border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().testTag("home_breadcrumb_bar"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Surface(
        onClick = onBack,
        shape = RoundedCornerShape(10.dp),
        color = IndustrialCyan.copy(alpha = 0.18f),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("home_slide_back_btn"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = IndustrialCyan, modifier = Modifier.size(16.dp))
          Text("بازگشت", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = adaptiveColor(Color.White, Color(0xFF0F172A)))
        }
      }

      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        pathNodes.forEachIndexed { idx, node ->
          val isLast = idx == pathNodes.lastIndex
          if (idx > 0) {
            Text("›", color = IndustrialCyan, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
          }
          Text(
            text = node.title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isLast) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (isLast) adaptiveColor(Color.White, Color(0xFF0F172A)) else adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier =
              Modifier
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(8.dp))
                .clickable(enabled = !isLast) { onJumpToDepth(idx + 1) }
                .padding(horizontal = 4.dp, vertical = 6.dp),
          )
        }
      }

      Surface(
        onClick = onHome,
        shape = CircleShape,
        color = adaptiveColor(Color.White.copy(alpha = 0.08f), Color.White),
        modifier = Modifier.minimumInteractiveComponentSize().size(36.dp).testTag("home_slide_root_btn"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.Home, contentDescription = "صفحه اصلی", tint = ChadormaluAmber, modifier = Modifier.size(18.dp))
        }
      }
    }
  }
}

@Composable
private fun DivisionRootCard(
  node: HomeExplorerNode,
  icon: ImageVector,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accentColor = Color(node.accentHex)
  val visual = LocalAppVisualConfig.current
  val is3d = visual.tiles3dEnabled && visual.graphicsQuality != GraphicsQuality.LOW
  val interactionSource = remember { MutableInteractionSource() }
  val borderColor = visual.resolvedCardBorder(accentColor)

  Card(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier =
      modifier
        .springPressScale(interactionSource)
        .shimmerSheen(is3d && visual.animationLevel == AnimationLevel.FULL && !visual.batterySaver)
        .testTag(testTag),
    shape = RoundedCornerShape(visual.cornerRadius),
    elevation = CardDefaults.cardElevation(defaultElevation = if (is3d && !visual.batterySaver) 8.dp else 4.dp),
    border = BorderStroke(if (is3d) 1.5.dp else 1.2.dp, borderColor),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .then(
            if (!is3d) Modifier
            else
              Modifier.drawBehind {
                drawLine(
                  color = visual.resolvedBottomLipColor(),
                  start = Offset(12.dp.toPx(), size.height - 2.5.dp.toPx()),
                  end = Offset(size.width - 12.dp.toPx(), size.height - 2.5.dp.toPx()),
                  strokeWidth = 4.5.dp.toPx(),
                )
              },
          ),
    ) {
      DrawableBannerImage(
        imageRes = node.heroImageRes,
        contentDescription = node.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize().background(
            Brush.verticalGradient(
              listOf(
                Color.Black.copy(alpha = 0.08f),
                Color.Black.copy(alpha = 0.25f),
                Color.Black.copy(alpha = 0.88f),
              ),
            ),
          ),
      )

      Surface(
        shape = RoundedCornerShape(50),
        color = accentColor.copy(alpha = 0.92f),
        modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(5.dp))
          Text(node.badge, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
        }
      }

      Column(
        modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = node.title,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
        )
        Text(
          text = node.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.90f),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "لمس برای نمایش کشویی زیرمجموعه‌ها",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.95f),
          )
          Surface(
            shape = CircleShape,
            color = accentColor.copy(alpha = 0.92f),
            modifier = Modifier.size(34.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "مشاهده زیرمجموعه‌ها", tint = Color.White, modifier = Modifier.size(18.dp))
            }
          }
        }
      }
    }
  }
}
