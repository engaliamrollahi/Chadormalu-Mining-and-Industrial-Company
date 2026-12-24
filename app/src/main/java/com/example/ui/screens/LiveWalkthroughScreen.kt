package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.LiveWalkthroughRepository
import com.example.model.WalkthroughDayPhase
import com.example.model.WalkthroughPoi
import com.example.model.WalkthroughWorldSpec
import com.example.ui.components.LiveWalkthroughCanvas
import com.example.ui.components.LiveWalkthroughSatelliteMode
import com.example.ui.components.MiniSquareMenuTile
import com.example.ui.components.VirtualWalkJoystick
import com.example.ui.components.WalkthroughActionButtonsCluster
import com.example.ui.components.WalkthroughCameraControlsColumn
import com.example.ui.components.WalkthroughDustParticle
import com.example.ui.components.WalkthroughEntityState
import com.example.ui.components.WalkthroughMinimapRadar
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private enum class WalkthroughMode(val titleFa: String) {
  OPEN_WORLD_3D("دنیای ۳بعدی باز"),
  LIVE_SATELLITE("ماهواره زنده گوگل"),
}

@Composable
fun LiveWalkthroughScreen(
  modifier: Modifier = Modifier,
) {
  var selectedWorldId by rememberSaveable { mutableStateOf(LiveWalkthroughRepository.allWorlds.first().id) }
  var modeName by rememberSaveable { mutableStateOf(WalkthroughMode.OPEN_WORLD_3D.name) }
  val activeMode = WalkthroughMode.entries.firstOrNull { it.name == modeName } ?: WalkthroughMode.OPEN_WORLD_3D
  val world = remember(selectedWorldId) { LiveWalkthroughRepository.findById(selectedWorldId) }

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp).testTag("live_walkthrough_screen"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Compact 4-world selector row (equal-height square mini tiles, zero clipping)
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max).testTag("walkthrough_world_selector"),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      LiveWalkthroughRepository.allWorlds.forEach { w ->
        val icon =
          when (w.id) {
            "walk_solar_omid" -> Icons.Rounded.WbSunny
            "walk_mining_chadormalu" -> Icons.Rounded.Landscape
            "walk_steel_ardakan" -> Icons.Rounded.Factory
            else -> Icons.Rounded.ViewInAr
          }
        MiniSquareMenuTile(
          title = w.shortTitleFa,
          icon = icon,
          accentColor = w.accentColor,
          selected = w.id == world.id,
          testTag = "walkthrough_world_${w.id}",
          onClick = { selectedWorldId = w.id },
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
    }

    // Mode toggle strip
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      WalkthroughMode.entries.forEach { mode ->
        val selected = mode == activeMode
        Surface(
          onClick = { modeName = mode.name },
          shape = RoundedCornerShape(14.dp),
          color = if (selected) world.accentColor.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
          border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) world.accentColor else Color(0xFF334155)),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("walkthrough_mode_${mode.name}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
          ) {
            Icon(
              imageVector = if (mode == WalkthroughMode.OPEN_WORLD_3D) Icons.Rounded.DirectionsWalk else Icons.Rounded.Public,
              contentDescription = null,
              tint = if (selected) world.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = mode.titleFa,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    // Main interactive viewport fills remaining screen space!
    Surface(
      shape = RoundedCornerShape(20.dp),
      border = BorderStroke(1.5.dp, world.accentColor.copy(alpha = 0.55f)),
      color = Color(0xFF061322),
      modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(20.dp)),
    ) {
      when (activeMode) {
        WalkthroughMode.OPEN_WORLD_3D -> OpenWorld3dViewport(world = world)
        WalkthroughMode.LIVE_SATELLITE -> LiveWalkthroughSatelliteMode(world = world, modifier = Modifier.padding(6.dp))
      }
    }
  }
}

@Composable
private fun OpenWorld3dViewport(world: WalkthroughWorldSpec) {
  val context = LocalContext.current
  var playerX by remember(world.id) { mutableFloatStateOf(world.spawnX) }
  var playerY by remember(world.id) { mutableFloatStateOf(world.spawnY) }
  var playerHeading by remember(world.id) { mutableFloatStateOf(-0.65f) }
  var vehicleX by remember(world.id) { mutableFloatStateOf(world.vehicleSpawnX) }
  var vehicleY by remember(world.id) { mutableFloatStateOf(world.vehicleSpawnY) }
  var vehicleHeading by remember(world.id) { mutableFloatStateOf(-0.55f) }
  var inVehicle by remember(world.id) { mutableStateOf(false) }

  var camX by remember(world.id) { mutableFloatStateOf(world.spawnX) }
  var camY by remember(world.id) { mutableFloatStateOf(world.spawnY) }
  var cameraYawDeg by remember(world.id) { mutableFloatStateOf(0f) }
  var zoom by remember(world.id) { mutableFloatStateOf(1.18f) }

  var walkCycle by remember(world.id) { mutableFloatStateOf(0f) }
  var pulseTime by remember(world.id) { mutableFloatStateOf(0f) }
  var joyVec by remember(world.id) { mutableStateOf(Offset.Zero) }
  var isSprinting by remember(world.id) { mutableStateOf(false) }
  var isMoving by remember(world.id) { mutableStateOf(false) }
  var dayPhase by remember { mutableStateOf(WalkthroughDayPhase.DAY) }
  var showAerialOverlay by remember(world.id) { mutableStateOf(world.hasExactAerialMatch) }
  var dust by remember(world.id) { mutableStateOf<List<WalkthroughDustParticle>>(emptyList()) }
  var dustTimer by remember(world.id) { mutableFloatStateOf(0f) }

  var inspectedPoi by remember(world.id) { mutableStateOf<WalkthroughPoi?>(null) }
  var showFastTravel by remember(world.id) { mutableStateOf(false) }

  // 60 FPS game loop (smooth, deterministic delta-clamped motion + collision sliding)
  LaunchedEffect(world.id) {
    var prev = 0L
    while (true) {
      withFrameNanos { now ->
        if (prev == 0L) prev = now
        val dt = ((now - prev) / 1_000_000_000f).coerceIn(0f, 0.05f)
        prev = now
        pulseTime += dt

        val mag = hypot(joyVec.x, joyVec.y)
        if (mag > 0.12f) {
          isMoving = true
          // Convert screen joystick vector into camera-rotated world vector
          val yawRad = Math.toRadians((-cameraYawDeg).toDouble())
          val cosY = cos(yawRad).toFloat()
          val sinY = sin(yawRad).toFloat()
          val wxDir = joyVec.x * cosY - joyVec.y * sinY
          val wyDir = joyVec.x * sinY + joyVec.y * cosY
          val clampedMag = mag.coerceAtMost(1f)
          val baseSpeed = if (inVehicle) 148f else 74f
          val boost = if (isSprinting) (if (inVehicle) 1.55f else 1.6f) else 1f
          val speed = baseSpeed * boost * clampedMag

          val radius = if (inVehicle) 14f else 7.5f
          val curX = if (inVehicle) vehicleX else playerX
          val curY = if (inVehicle) vehicleY else playerY
          val resolved = LiveWalkthroughRepository.resolveCollision(world, curX + wxDir * speed * dt, curY + wyDir * speed * dt, radius)
          val heading = atan2(wyDir, wxDir)

          if (inVehicle) {
            vehicleX = resolved.x
            vehicleY = resolved.y
            vehicleHeading = heading
            playerX = resolved.x
            playerY = resolved.y
            playerHeading = heading
          } else {
            playerX = resolved.x
            playerY = resolved.y
            playerHeading = heading
          }
          walkCycle += dt * (if (isSprinting) 1.85f else 1.15f) * clampedMag

          // Dust puff trail
          dustTimer += dt
          if (dustTimer > (if (inVehicle) 0.05f else 0.12f) && (inVehicle || isSprinting)) {
            dustTimer = 0f
            val updated =
              dust.map { it.copy(life = it.life - dt * 1.4f, size = it.size + dt * 5f) }.filter { it.life > 0f } +
                WalkthroughDustParticle(resolved.x, resolved.y, life = 0.85f, size = if (inVehicle) 6f else 3.5f)
            dust = updated.takeLast(18)
          }
        } else {
          isMoving = false
        }

        if (dust.isNotEmpty() && !isMoving) {
          dust = dust.map { it.copy(life = it.life - dt * 1.5f, size = it.size + dt * 4f) }.filter { it.life > 0f }
        }

        // Smooth spring follow camera
        val targetX = if (inVehicle) vehicleX else playerX
        val targetY = if (inVehicle) vehicleY else playerY
        val lerp = (dt * 7.5f).coerceIn(0f, 1f)
        camX += (targetX - camX) * lerp
        camY += (targetY - camY) * lerp
      }
    }
  }

  val nearPoi = remember(world.id, playerX, playerY) { LiveWalkthroughRepository.nearestPoi(world, playerX, playerY) }
  val nearVehicle = hypot(playerX - vehicleX, playerY - vehicleY) < 42f
  val (lat, lng) = LiveWalkthroughRepository.worldToLatLng(world, playerX, playerY)

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .pointerInput(world.id) {
          detectTransformGestures { _, pan, gestureZoom, rotation ->
            if (gestureZoom != 1f) {
              zoom = (zoom * gestureZoom).coerceIn(0.65f, 2.25f)
            }
            if (rotation != 0f) {
              cameraYawDeg = (cameraYawDeg + rotation) % 360f
            } else if (hypot(pan.x, pan.y) > 3f && hypot(joyVec.x, joyVec.y) < 0.08f) {
              // Gentle horizontal drag rotates orbit around the engineer!
              cameraYawDeg = (cameraYawDeg + pan.x * 0.22f) % 360f
            }
          }
        },
  ) {
    LiveWalkthroughCanvas(
      world = world,
      state =
        WalkthroughEntityState(
          playerX = playerX,
          playerY = playerY,
          playerHeadingRad = playerHeading,
          walkCycle = walkCycle,
          isMoving = isMoving,
          isSprinting = isSprinting,
          inVehicle = inVehicle,
          vehicleX = vehicleX,
          vehicleY = vehicleY,
          vehicleHeadingRad = vehicleHeading,
          cameraX = camX,
          cameraY = camY,
          cameraYawDeg = cameraYawDeg,
          zoom = zoom,
          pulseTime = pulseTime,
          dayPhase = dayPhase,
          showAerialOverlay = showAerialOverlay,
          activePoiId = nearPoi?.id,
          dust = dust,
        ),
    )

    // HUD pinned in LTR so joystick is always bottom-left and action cluster bottom-right
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        // Top-left: Telemetry pill + active POI proximity card
        Column(
          modifier = Modifier.align(Alignment.TopStart),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xCC061322),
            border = BorderStroke(1.dp, world.accentColor.copy(alpha = 0.55f)),
          ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(
                  if (inVehicle) Icons.Rounded.DirectionsCar else Icons.Rounded.DirectionsWalk,
                  contentDescription = null,
                  tint = world.accentColor,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = if (inVehicle) world.vehicleNameFa else "پیاده‌روی مهندس • ${dayPhase.titleFa}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
              }
              Text(
                text = String.format(Locale.US, "%.5f°N  %.5f°E", lat, lng),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF93C5FD),
              )
            }
          }

          AnimatedVisibility(visible = nearPoi != null, enter = fadeIn(), exit = fadeOut()) {
            nearPoi?.let { poi ->
              Surface(
                onClick = { inspectedPoi = poi },
                shape = RoundedCornerShape(14.dp),
                color = Color(0xE00C2338),
                border = BorderStroke(1.2.dp, poi.accentColor),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_poi_banner"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = poi.accentColor, modifier = Modifier.size(16.dp))
                  Column {
                    Text(poi.titleFa, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("لمس برای مشخصات • ${poi.kksCode}", style = MaterialTheme.typography.labelSmall, color = poi.accentColor, maxLines = 1)
                  }
                }
              }
            }
          }
        }

        // Top-right: GTA-style rotating circular radar minimap
        WalkthroughMinimapRadar(
          world = world,
          playerX = playerX,
          playerY = playerY,
          playerHeadingRad = playerHeading,
          vehicleX = vehicleX,
          vehicleY = vehicleY,
          cameraYawDeg = cameraYawDeg,
          activePoiId = nearPoi?.id,
          modifier = Modifier.align(Alignment.TopEnd),
        )

        // Left vertical camera/lighting rail
        WalkthroughCameraControlsColumn(
          dayPhase = dayPhase,
          aerialOverlayEnabled = showAerialOverlay,
          onCycleDayPhase = {
            val all = WalkthroughDayPhase.entries
            dayPhase = all[(all.indexOf(dayPhase) + 1) % all.size]
          },
          onToggleAerialOverlay = { showAerialOverlay = !showAerialOverlay },
          onRotateLeft = { cameraYawDeg = (cameraYawDeg - 22.5f) % 360f },
          onRotateRight = { cameraYawDeg = (cameraYawDeg + 22.5f) % 360f },
          onZoomIn = { zoom = (zoom + 0.2f).coerceAtMost(2.25f) },
          onZoomOut = { zoom = (zoom - 0.2f).coerceAtLeast(0.65f) },
          modifier = Modifier.align(Alignment.CenterStart),
        )

        // Bottom-left: Analog Joystick
        VirtualWalkJoystick(
          onVectorChanged = { joyVec = it },
          modifier = Modifier.align(Alignment.BottomStart),
        )

        // Bottom-right: Sprint / Enter Vehicle / Inspect / Fast Travel cluster
        WalkthroughActionButtonsCluster(
          isSprinting = isSprinting,
          nearVehicle = nearVehicle,
          inVehicle = inVehicle,
          nearPoiTitle = nearPoi?.titleFa,
          onToggleSprint = { isSprinting = !isSprinting },
          onToggleVehicle = {
            if (inVehicle) {
              inVehicle = false
              val exit = LiveWalkthroughRepository.resolveCollision(world, vehicleX + 20f, vehicleY + 12f, 7.5f)
              playerX = exit.x
              playerY = exit.y
            } else if (nearVehicle) {
              inVehicle = true
            }
          },
          onInspectPoi = { inspectedPoi = nearPoi },
          onOpenFastTravel = { showFastTravel = true },
          modifier = Modifier.align(Alignment.BottomEnd),
        )
      }
    }
  }

  // POI Engineering Detail Dialog
  inspectedPoi?.let { poi ->
    AlertDialog(
      onDismissRequest = { inspectedPoi = null },
      containerColor = Color(0xFF0C2036),
      titleContentColor = Color.White,
      textContentColor = Color(0xFFE2E8F0),
      title = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = poi.accentColor)
          Column {
            Text(poi.titleFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("${poi.categoryFa} • ${poi.kksCode}", style = MaterialTheme.typography.labelSmall, color = poi.accentColor)
          }
        }
      },
      text = {
        Column(modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(poi.summaryFa, style = MaterialTheme.typography.bodySmall)
          HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
          poi.specs.forEach { (k, v) ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(k, style = MaterialTheme.typography.labelMedium, color = Color(0xFF94A3B8))
              Text(v, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
            }
          }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = ChadormaluAmber.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.5f)),
          ) {
            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.Security, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(18.dp))
              Text(poi.safetyTipFa, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFEF3C7))
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val (pLat, pLng) = LiveWalkthroughRepository.worldToLatLng(world, poi.x, poi.y)
            val url = String.format(Locale.US, "https://www.google.com/maps/@%.6f,%.6f,19z/data=!3m1!1e3", pLat, pLng)
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
          },
          colors = ButtonDefaults.buttonColors(containerColor = MapnaCyan),
        ) {
          Text("نمایش در Google Maps")
        }
      },
      dismissButton = {
        TextButton(onClick = { inspectedPoi = null }) { Text("بستن", color = Color(0xFF93C5FD)) }
      },
    )
  }

  // Fast Travel Teleport Dialog
  if (showFastTravel) {
    AlertDialog(
      onDismissRequest = { showFastTravel = false },
      containerColor = Color(0xFF0C2036),
      titleContentColor = Color.White,
      title = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.NearMe, contentDescription = null, tint = MapnaCyan)
          Text("پرش سریع در ${world.shortTitleFa}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
      },
      text = {
        Column(modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          world.pois.forEach { poi ->
            val dist = LiveWalkthroughRepository.distanceMeters(playerX, playerY, poi.x, poi.y)
            Surface(
              onClick = {
                val safe = LiveWalkthroughRepository.resolveCollision(world, poi.x, poi.y, 14f)
                playerX = safe.x
                playerY = safe.y
                if (inVehicle) {
                  vehicleX = safe.x
                  vehicleY = safe.y
                }
                camX = safe.x
                camY = safe.y
                showFastTravel = false
              },
              shape = RoundedCornerShape(14.dp),
              color = Color(0xFF132C47),
              border = BorderStroke(1.dp, poi.accentColor.copy(alpha = 0.55f)),
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(poi.titleFa, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                  Text("${poi.categoryFa} • ${poi.kksCode}", style = MaterialTheme.typography.labelSmall, color = poi.accentColor)
                }
                Text("$dist m", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EmeraldEco)
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showFastTravel = false }) { Text("بستن", color = Color(0xFF93C5FD)) }
      },
    )
  }
}
