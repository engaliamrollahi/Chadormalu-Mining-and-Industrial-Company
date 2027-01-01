package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.util.AppShareExporter
import com.example.util.PlayInAppUpdateController
import com.example.util.PlayUpdatePhase
import com.google.android.play.core.install.model.AppUpdateType

@Composable
fun rememberPlayUpdateLauncher(
  controller: PlayInAppUpdateController,
): ActivityResultLauncher<IntentSenderRequest> =
  rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartIntentSenderForResult(),
  ) { result ->
    controller.handleActivityResult(result.resultCode)
  }

/**
 * Observes Activity ON_RESUME to handle stalled immediate updates and completed flexible updates,
 * performs a silent Play Store check once at startup, and shows a compact banner when a
 * differential update is available, downloading, or ready to install.
 */
@Composable
fun PlayInAppUpdateHost(
  controller: PlayInAppUpdateController,
  modifier: Modifier = Modifier,
) {
  val lifecycleOwner = LocalLifecycleOwner.current
  val updateLauncher = rememberPlayUpdateLauncher(controller)
  val updateState by controller.state.collectAsStateWithLifecycle()
  var dismissedForSession by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(controller) {
    controller.checkForUpdates(userInitiated = false)
  }

  DisposableEffect(lifecycleOwner, controller, updateLauncher) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        controller.onResumeCheck(updateLauncher)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      controller.release()
    }
  }

  val showBanner =
    when (updateState.phase) {
      PlayUpdatePhase.UPDATE_AVAILABLE -> !dismissedForSession
      PlayUpdatePhase.DOWNLOADING,
      PlayUpdatePhase.DOWNLOADED,
      PlayUpdatePhase.INSTALLING -> true
      else -> false
    }

  AnimatedVisibility(
    visible = showBanner,
    enter = fadeIn() + slideInVertically { it / 2 },
    exit = fadeOut() + slideOutVertically { it / 2 },
    modifier = modifier,
  ) {
    val borderColor =
      when (updateState.phase) {
        PlayUpdatePhase.DOWNLOADED -> Color(0xFF10B981)
        PlayUpdatePhase.DOWNLOADING, PlayUpdatePhase.INSTALLING -> Color(0xFF38BDF8)
        else -> Color(0xFFF59E0B)
      }

    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0xFF0E2136).copy(alpha = 0.97f),
      border = BorderStroke(1.2.dp, borderColor.copy(alpha = 0.72f)),
      shadowElevation = 8.dp,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp).testTag("play_update_floating_banner"),
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(shape = CircleShape, color = borderColor.copy(alpha = 0.2f), modifier = Modifier.size(36.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector =
                  when (updateState.phase) {
                    PlayUpdatePhase.DOWNLOADED -> Icons.Rounded.InstallMobile
                    PlayUpdatePhase.DOWNLOADING -> Icons.Rounded.CloudDownload
                    else -> Icons.Rounded.SystemUpdate
                  },
                contentDescription = null,
                tint = borderColor,
                modifier = Modifier.size(19.dp),
              )
            }
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text =
                when (updateState.phase) {
                  PlayUpdatePhase.DOWNLOADED -> "پچ نسخه جدید آماده نصب است"
                  PlayUpdatePhase.DOWNLOADING -> "دریافت پچ کم‌حجم گوگل‌پلی"
                  PlayUpdatePhase.INSTALLING -> "در حال نصب بروزرسانی..."
                  else -> "آپدیت کم‌حجم گوگل‌پلی موجود است"
                },
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
            Text(
              text = updateState.statusMessageFa,
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFCBD5E1),
            )
          }
          if (updateState.phase == PlayUpdatePhase.UPDATE_AVAILABLE) {
            IconButton(
              onClick = { dismissedForSession = true },
              modifier = Modifier.size(34.dp),
            ) {
              Icon(Icons.Rounded.Close, contentDescription = "بستن اعلان آپدیت", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
            }
          }
        }

        if (updateState.phase == PlayUpdatePhase.DOWNLOADING) {
          if (updateState.totalBytesToDownload > 0L) {
            LinearProgressIndicator(
              progress = { updateState.progressFraction },
              color = Color(0xFF38BDF8),
              trackColor = Color(0xFF1D3550),
              modifier = Modifier.fillMaxWidth().height(5.dp),
            )
          } else {
            LinearProgressIndicator(
              color = Color(0xFF38BDF8),
              trackColor = Color(0xFF1D3550),
              modifier = Modifier.fillMaxWidth().height(5.dp),
            )
          }
        }

        when (updateState.phase) {
          PlayUpdatePhase.UPDATE_AVAILABLE -> {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              if (updateState.flexibleAllowed) {
                Button(
                  onClick = { controller.startUpdate(AppUpdateType.FLEXIBLE, updateLauncher) },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E7490), contentColor = Color.White),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                ) {
                  val sizeTag = updateState.patchSizeLabelFa?.let { " ($it)" } ?: ""
                  Text("دانلود در پس‌زمینه$sizeTag", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
              }
              if (updateState.immediateAllowed) {
                OutlinedButton(
                  onClick = { controller.startUpdate(AppUpdateType.IMMEDIATE, updateLauncher) },
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.7f)),
                  modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                ) {
                  Text("آپدیت فوری", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24))
                }
              }
            }
          }
          PlayUpdatePhase.DOWNLOADED -> {
            Button(
              onClick = { controller.completeFlexibleUpdate() },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669), contentColor = Color.White),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Rounded.InstallMobile, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("نصب پچ و راه‌اندازی مجدد", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
          }
          else -> Unit
        }
      }
    }
  }
}

@Composable
fun PlayDeltaUpdateCard(
  controller: PlayInAppUpdateController,
  modifier: Modifier = Modifier,
  embedded: Boolean = false,
) {
  val context = LocalContext.current
  val updateLauncher = rememberPlayUpdateLauncher(controller)
  val state by controller.state.collectAsStateWithLifecycle()
  val pkgDiag = remember { AppShareExporter.inspectInstalledPackage(context) }
  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val subInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)

  val innerContent: @Composable () -> Unit = {
    Column(
      modifier = if (embedded) Modifier.fillMaxWidth() else Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
          Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(21.dp))
          Text(
            text = "آپدیت کم‌حجم و تفاضلی گوگل‌پلی",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = titleInk,
          )
        }
        Surface(shape = RoundedCornerShape(50), color = Color(0xFF12415E)) {
          Text(
            text = "AAB + R8",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF7DD3FC),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }
      }

      // Architecture & Delta Info Pills
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        DeltaStatusPill(label = "تفکیک ABI / DPI", active = true, modifier = Modifier.weight(1f))
        DeltaStatusPill(label = "فشرده‌سازی R8", active = true, modifier = Modifier.weight(1f))
        DeltaStatusPill(label = "پچ تفاضلی Play", active = true, modifier = Modifier.weight(1f))
      }

      Text(
        text = "بسته نصب‌شده فعلی: کد ${BuildConfig.VERSION_CODE} • ${pkgDiag.summaryFa}",
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFF94A3B8),
      )

      Text(
        text = state.statusMessageFa,
        style = MaterialTheme.typography.bodySmall,
        color =
          when (state.phase) {
            PlayUpdatePhase.DOWNLOADED, PlayUpdatePhase.UP_TO_DATE -> Color(0xFF6EE7B7)
            PlayUpdatePhase.UPDATE_AVAILABLE -> Color(0xFFFDE68A)
            PlayUpdatePhase.ERROR -> Color(0xFFFCA5A5)
            else -> Color(0xFFBAE6FD)
          },
      )

      if (state.phase == PlayUpdatePhase.DOWNLOADING) {
        if (state.totalBytesToDownload > 0L) {
          LinearProgressIndicator(
            progress = { state.progressFraction },
            color = Color(0xFF38BDF8),
            trackColor = Color(0xFF1D3550),
            modifier = Modifier.fillMaxWidth().height(5.dp),
          )
        } else {
          LinearProgressIndicator(
            color = Color(0xFF38BDF8),
            trackColor = Color(0xFF1D3550),
            modifier = Modifier.fillMaxWidth().height(5.dp),
          )
        }
      }

      when (state.phase) {
        PlayUpdatePhase.UPDATE_AVAILABLE -> {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.flexibleAllowed) {
              Button(
                onClick = { controller.startUpdate(AppUpdateType.FLEXIBLE, updateLauncher) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7), contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 10.dp, horizontal = 8.dp),
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                val sizeLabel = state.patchSizeLabelFa?.let { " ($it)" } ?: ""
                Text("آپدیت انعطاف‌پذیر$sizeLabel", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
              }
            }
            if (state.immediateAllowed) {
              OutlinedButton(
                onClick = { controller.startUpdate(AppUpdateType.IMMEDIATE, updateLauncher) },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.65f)),
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("آپدیت فوری", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24))
              }
            }
          }
        }
        PlayUpdatePhase.DOWNLOADED -> {
          Button(
            onClick = { controller.completeFlexibleUpdate() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669), contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(vertical = 10.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Rounded.InstallMobile, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("نصب پچ دانلودشده و راه‌اندازی مجدد", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
          }
        }
        else -> {
          Button(
            onClick = { controller.checkForUpdates(userInitiated = true) },
            enabled = state.phase != PlayUpdatePhase.CHECKING && state.phase != PlayUpdatePhase.DOWNLOADING,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E7490), contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(vertical = 10.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("play_in_app_update_check_btn"),
          ) {
            if (state.phase == PlayUpdatePhase.CHECKING) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
            } else {
              Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("بررسی آپدیت کم‌حجم در گوگل‌پلی", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }

  if (embedded) {
    Box(modifier = modifier.fillMaxWidth().testTag("play_delta_update_card")) {
      innerContent()
    }
  } else {
    Surface(
      shape = RoundedCornerShape(visual.cornerRadius),
      color = cardBg,
      border = BorderStroke(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.58f)),
      modifier = modifier.fillMaxWidth().testTag("play_delta_update_card"),
    ) {
      innerContent()
    }
  }
}

@Composable
private fun DeltaStatusPill(
  label: String,
  active: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (active) Color(0xFF0B3B3E) else Color(0xFF1A293B),
    border = BorderStroke(1.dp, (if (active) Color(0xFF14B8A6) else Color(0xFF475569)).copy(alpha = 0.5f)),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.CheckCircle,
        contentDescription = null,
        tint = Color(0xFF2DD4BF),
        modifier = Modifier.size(12.dp),
      )
      Spacer(Modifier.width(3.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFFCCFBF1),
        maxLines = 1,
      )
    }
  }
}
