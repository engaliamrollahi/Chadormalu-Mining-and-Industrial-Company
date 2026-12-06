package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan

private data class ChadormaluSystemPortal(
  val id: String,
  val title: String,
  val domainLabel: String,
  val url: String,
  val description: String,
  val icon: ImageVector,
  val accentColor: Color,
)

private val chadormaluPortals =
  listOf(
    ChadormaluSystemPortal(
      id = "vachad",
      title = "ورزش چادرملو",
      domainLabel = "vachad.com",
      url = "https://vachad.com",
      description = "سامانه خدمات و برنامه‌های ورزشی شرکت معدنی و صنعتی چادرملو",
      icon = Icons.Rounded.FitnessCenter,
      accentColor = EmeraldEco,
    ),
    ChadormaluSystemPortal(
      id = "tachad",
      title = "تچاد",
      domainLabel = "tachad.app",
      url = "https://tachad.app",
      description = "سوپراپلیکیشن خدمات الکترونیک و رفاهی مجموعه چادرملو",
      icon = Icons.Rounded.Apps,
      accentColor = MapnaCyan,
    ),
    ChadormaluSystemPortal(
      id = "asan",
      title = "آسان خرید",
      domainLabel = "Asan.com",
      url = "https://asan.com",
      description = "درگاه خرید آسان و خدمات فروشگاهی درون‌برنامه‌ای",
      icon = Icons.Rounded.ShoppingBag,
      accentColor = ChadormaluAmber,
    ),
  )

@Composable
fun SystemsScreen(modifier: Modifier = Modifier) {
  var selectedPortalId by rememberSaveable { mutableStateOf<String?>(null) }
  val activePortal = remember(selectedPortalId) {
    chadormaluPortals.firstOrNull { it.id == selectedPortalId }
  }

  if (activePortal != null) {
    InAppPortalBrowser(
      portal = activePortal,
      onCloseBrowser = { selectedPortalId = null },
      modifier = modifier,
    )
  } else {
    SystemsPortalList(
      onSelectPortal = { portal -> selectedPortalId = portal.id },
      modifier = modifier,
    )
  }
}

@Composable
private fun SystemsPortalList(
  onSelectPortal: (ChadormaluSystemPortal) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize().testTag("systems_list_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 860.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = ChadormaluAmber.copy(alpha = 0.2f),
            modifier = Modifier.size(44.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = null,
                tint = ChadormaluAmber,
                modifier = Modifier.size(24.dp),
              )
            }
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "سامانه‌های یکپارچه چادرملو",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "هر سامانه مستقیماً درون همین صفحه باز می‌شود و از برنامه خارج نمی‌شوید.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      chadormaluPortals.forEach { portal ->
        Card(
          onClick = { onSelectPortal(portal) },
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.2.dp, portal.accentColor.copy(alpha = 0.45f)),
          elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
          modifier = Modifier.fillMaxWidth().testTag("system_portal_card_${portal.id}"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = portal.accentColor.copy(alpha = 0.16f),
                modifier = Modifier.size(52.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = portal.icon,
                    contentDescription = portal.title,
                    tint = portal.accentColor,
                    modifier = Modifier.size(28.dp),
                  )
                }
              }

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = portal.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = portal.accentColor.copy(alpha = 0.16f),
                  ) {
                    Text(
                      text = portal.domainLabel,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = portal.accentColor,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
                Text(
                  text = portal.description,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Button(
              onClick = { onSelectPortal(portal) },
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = portal.accentColor,
                  contentColor = if (portal.accentColor == ChadormaluAmber) Color(0xFF1A1203) else Color.White,
                ),
              modifier = Modifier.fillMaxWidth().height(46.dp),
            ) {
              Text(
                text = "ورود به ${portal.title}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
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
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun InAppPortalBrowser(
  portal: ChadormaluSystemPortal,
  onCloseBrowser: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var currentTitle by remember(portal.id) { mutableStateOf(portal.title) }
  var currentUrl by remember(portal.id) { mutableStateOf(portal.url) }
  var progress by remember { mutableIntStateOf(0) }
  var canGoBack by remember { mutableStateOf(false) }
  var canGoForward by remember { mutableStateOf(false) }
  var loadErrorMessage by remember { mutableStateOf<String?>(null) }

  BackHandler {
    val wv = webViewRef
    if (wv != null && wv.canGoBack()) {
      wv.goBack()
    } else {
      onCloseBrowser()
    }
  }

  DisposableEffect(portal.id) {
    onDispose {
      webViewRef?.stopLoading()
      webViewRef?.destroy()
      webViewRef = null
    }
  }

  Column(modifier = modifier.fillMaxSize().testTag("systems_inapp_browser")) {
    // Embedded Browser Controls Bar
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 3.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          IconButton(
            onClick = onCloseBrowser,
            modifier = Modifier.size(40.dp).testTag("browser_close_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "بازگشت به فهرست سامانه‌ها",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }

          Column(
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
          ) {
            Text(
              text = currentTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = currentUrl,
              style = MaterialTheme.typography.labelSmall,
              color = portal.accentColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          IconButton(
            onClick = {
              val wv = webViewRef
              if (wv != null && wv.canGoBack()) wv.goBack()
            },
            enabled = canGoBack,
            modifier = Modifier.size(38.dp).testTag("browser_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "صفحه قبل",
            )
          }

          IconButton(
            onClick = {
              val wv = webViewRef
              if (wv != null && wv.canGoForward()) wv.goForward()
            },
            enabled = canGoForward,
            modifier = Modifier.size(38.dp).testTag("browser_forward_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = "صفحه بعد",
            )
          }

          IconButton(
            onClick = {
              loadErrorMessage = null
              webViewRef?.reload()
            },
            modifier = Modifier.size(38.dp).testTag("browser_refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = "بارگذاری مجدد",
            )
          }
        }

        if (progress in 1..99) {
          LinearProgressIndicator(
            progress = { progress / 100f },
            color = portal.accentColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().height(3.dp),
          )
        }
      }
    }

    if (loadErrorMessage != null) {
      Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ErrorOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onErrorContainer,
            )
            Text(
              text = loadErrorMessage.orEmpty(),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
          Button(
            onClick = {
              loadErrorMessage = null
              webViewRef?.loadUrl(currentUrl)
            },
            shape = RoundedCornerShape(10.dp),
          ) {
            Text("تلاش مجدد", style = MaterialTheme.typography.labelMedium)
          }
        }
      }
    }

    AndroidView(
      factory = { context ->
        WebView(context).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          settings.javaScriptEnabled = true
          settings.domStorageEnabled = true
          settings.useWideViewPort = true
          settings.loadWithOverviewMode = true
          settings.setSupportZoom(true)
          settings.builtInZoomControls = true
          settings.displayZoomControls = false

          webViewClient =
            object : WebViewClient() {
              override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
              ): Boolean {
                val scheme = request?.url?.scheme?.lowercase()
                // Keep all http/https navigation inside this embedded WebView — never exit to Chrome
                return scheme != "http" && scheme != "https"
              }

              override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                if (!url.isNullOrBlank()) currentUrl = url
                loadErrorMessage = null
                canGoBack = view?.canGoBack() == true
                canGoForward = view?.canGoForward() == true
              }

              override fun onPageFinished(view: WebView?, url: String?) {
                if (!url.isNullOrBlank()) currentUrl = url
                canGoBack = view?.canGoBack() == true
                canGoForward = view?.canGoForward() == true
              }

              override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?,
              ) {
                if (request?.isForMainFrame == true) {
                  loadErrorMessage = "امکان بارگذاری صفحه وجود ندارد. اتصال اینترنت را بررسی کنید."
                }
              }
            }

          webChromeClient =
            object : WebChromeClient() {
              override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress = newProgress
              }

              override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) {
                  currentTitle = title
                }
              }
            }

          loadUrl(portal.url)
          webViewRef = this
        }
      },
      modifier = Modifier.weight(1f).fillMaxWidth(),
    )
  }
}
