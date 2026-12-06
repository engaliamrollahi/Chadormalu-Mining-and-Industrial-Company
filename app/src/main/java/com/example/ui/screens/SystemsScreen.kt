package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.http.SslError
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.components.PulsingBeacon
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.animatedAuroraGlow
import com.example.ui.components.springPressScale
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.util.AutofillHelper

private data class ChadormaluSystemPortal(
  val id: String,
  val title: String,
  val domainLabel: String,
  val url: String,
  val fallbackUrls: List<String>,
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
      fallbackUrls =
        listOf(
          "https://www.vachad.com",
          "http://vachad.com",
          "https://vachad.ir",
          "http://vachad.ir",
        ),
      description = "سامانه ورزش، ثبت‌نام کلاس‌ها و خدمات رفاهی شرکت معدنی و صنعتی چادرملو",
      icon = Icons.Rounded.FitnessCenter,
      accentColor = EmeraldEco,
    ),
    ChadormaluSystemPortal(
      id = "tachad",
      title = "تچاد",
      domainLabel = "tachad.app",
      url = "https://tachad.app",
      fallbackUrls = listOf("https://www.tachad.app", "http://tachad.app"),
      description = "سوپراپلیکیشن خدمات الکترونیک و رفاهی مجموعه چادرملو",
      icon = Icons.Rounded.Apps,
      accentColor = MapnaCyan,
    ),
    ChadormaluSystemPortal(
      id = "asan",
      title = "آسان خرید",
      domainLabel = "Asan.com",
      url = "https://asan.com",
      fallbackUrls = listOf("https://www.asan.com", "http://asan.com"),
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

  AnimatedContent(
    targetState = activePortal,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "systems_screen_transition",
  ) { portal ->
    if (portal != null) {
      InAppPortalBrowser(
        portal = portal,
        onCloseBrowser = { selectedPortalId = null },
        modifier = modifier,
      )
    } else {
      SystemsPortalList(
        onSelectPortal = { selected -> selectedPortalId = selected.id },
        modifier = modifier,
      )
    }
  }
}

@Composable
private fun SystemsPortalList(
  onSelectPortal: (ChadormaluSystemPortal) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val autofillStatus = remember { AutofillHelper.getStatus(context) }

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
      StaggeredEntrance(index = 0) {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
          modifier =
            Modifier.fillMaxWidth()
              .animatedAuroraGlow(MapnaCyan, ChadormaluAmber),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            PulsingBeacon {
              Surface(
                shape = CircleShape,
                color = ChadormaluAmber.copy(alpha = 0.22f),
                modifier = Modifier.size(46.dp),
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
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = "سامانه‌های یکپارچه چادرملو",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "بازشدن درون‌برنامه‌ای همراه با پشتیبانی اتوفیل گذرواژه گوگل و سامسونگ (${autofillStatus.providerLabel})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      chadormaluPortals.forEachIndexed { index, portal ->
        val interactionSource = remember { MutableInteractionSource() }
        StaggeredEntrance(index = index + 1) {
          Card(
            onClick = { onSelectPortal(portal) },
            interactionSource = interactionSource,
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.2.dp, portal.accentColor.copy(alpha = 0.45f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier =
              Modifier.fillMaxWidth()
                .springPressScale(interactionSource)
                .testTag("system_portal_card_${portal.id}"),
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
                  modifier = Modifier.size(54.dp),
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
                modifier = Modifier.fillMaxWidth().height(48.dp),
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
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun InAppPortalBrowser(
  portal: ChadormaluSystemPortal,
  onCloseBrowser: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var currentTitle by remember(portal.id) { mutableStateOf(portal.title) }
  var currentUrl by remember(portal.id) { mutableStateOf(portal.url) }
  var progress by remember { mutableIntStateOf(0) }
  var canGoBack by remember { mutableStateOf(false) }
  var canGoForward by remember { mutableStateOf(false) }
  var fallbackAttemptIndex by remember(portal.id) { mutableIntStateOf(0) }
  var loadErrorMessage by remember(portal.id) { mutableStateOf<String?>(null) }
  var pendingSslHandler by remember { mutableStateOf<SslErrorHandler?>(null) }
  var pendingSslUrl by remember { mutableStateOf<String?>(null) }

  BackHandler {
    val wv = webViewRef
    if (wv != null && wv.canGoBack()) {
      wv.goBack()
    } else {
      AutofillHelper.commitAutofill(context)
      onCloseBrowser()
    }
  }

  DisposableEffect(portal.id) {
    onDispose {
      AutofillHelper.commitAutofill(context)
      pendingSslHandler?.cancel()
      pendingSslHandler = null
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
            onClick = {
              AutofillHelper.commitAutofill(context)
              onCloseBrowser()
            },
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
              AutofillHelper.requestAutofillOnWebView(context, webViewRef)
            },
            modifier = Modifier.size(38.dp).testTag("browser_autofill_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Key,
              contentDescription = "تکمیل خودکار رمز گوگل و سامسونگ",
              tint = ChadormaluAmber,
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
              fallbackAttemptIndex = 0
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

        AnimatedVisibility(
          visible = progress in 1..99,
          enter = fadeIn() + expandVertically(),
          exit = fadeOut() + shrinkVertically(),
        ) {
          LinearProgressIndicator(
            progress = { progress / 100f },
            color = portal.accentColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().height(3.dp),
          )
        }
      }
    }

    AnimatedVisibility(
      visible = loadErrorMessage != null,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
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
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = {
                loadErrorMessage = null
                fallbackAttemptIndex = 0
                webViewRef?.loadUrl(portal.url)
              },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f),
            ) {
              Text("تلاش مجدد", style = MaterialTheme.typography.labelMedium)
            }
            if (portal.fallbackUrls.isNotEmpty()) {
              OutlinedButton(
                onClick = {
                  val nextIdx = fallbackAttemptIndex % portal.fallbackUrls.size
                  val altUrl = portal.fallbackUrls[nextIdx]
                  fallbackAttemptIndex++
                  loadErrorMessage = null
                  currentUrl = altUrl
                  webViewRef?.loadUrl(altUrl)
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                Text("نشانی جایگزین", style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }
    }

    AndroidView(
      factory = { ctx ->
        WebView(ctx).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          AutofillHelper.configureViewForAutofill(this)

          val defaultUa = WebSettings.getDefaultUserAgent(ctx)
          settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            allowContentAccess = true
            loadsImagesAutomatically = true
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(false)
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            cacheMode = WebSettings.LOAD_DEFAULT
            userAgentString = defaultUa.replace("; wv", "")
          }

          val cookieManager = CookieManager.getInstance()
          cookieManager.setAcceptCookie(true)
          cookieManager.setAcceptThirdPartyCookies(this, true)

          webViewClient =
            object : WebViewClient() {
              override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
              ): Boolean {
                val uri = request?.url ?: return false
                val scheme = uri.scheme?.lowercase()
                if (scheme == "http" || scheme == "https") {
                  // Keep all web navigation inside this embedded WebView
                  return false
                }
                if (scheme == "tel" || scheme == "mailto") {
                  runCatching {
                    ctx.startActivity(Intent(Intent.ACTION_VIEW, uri))
                  }
                }
                return true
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
                CookieManager.getInstance().flush()
              }

              override fun onReceivedSslError(
                view: WebView?,
                handler: SslErrorHandler?,
                error: SslError?,
              ) {
                val failingUrl = error?.url.orEmpty()
                val nextAlt = portal.fallbackUrls.getOrNull(fallbackAttemptIndex)
                if (nextAlt != null && nextAlt.startsWith("http://")) {
                  handler?.cancel()
                  fallbackAttemptIndex++
                  currentUrl = nextAlt
                  view?.loadUrl(nextAlt)
                } else {
                  pendingSslHandler = handler
                  pendingSslUrl = failingUrl.ifBlank { currentUrl }
                }
              }

              override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?,
              ) {
                if (request?.isForMainFrame != true) return
                // Ignore transient unknown/aborted errors triggered by redirects
                if (error?.errorCode == ERROR_UNKNOWN) return

                val nextFallback = portal.fallbackUrls.getOrNull(fallbackAttemptIndex)
                if (nextFallback != null) {
                  fallbackAttemptIndex++
                  currentUrl = nextFallback
                  view?.post { view.loadUrl(nextFallback) }
                } else {
                  val detail = error?.description?.toString().orEmpty()
                  loadErrorMessage =
                    if (detail.isNotBlank()) {
                      "امکان بارگذاری صفحه وجود ندارد ($detail). اتصال اینترنت یا فیلترشکن را بررسی و تلاش مجدد بزنید."
                    } else {
                      "امکان بارگذاری صفحه وجود ندارد. اتصال اینترنت را بررسی کنید."
                    }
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

  if (pendingSslHandler != null) {
    AlertDialog(
      onDismissRequest = {
        pendingSslHandler?.cancel()
        pendingSslHandler = null
      },
      icon = {
        Icon(
          imageVector = Icons.Rounded.Security,
          contentDescription = null,
          tint = ChadormaluAmber,
        )
      },
      title = { Text("تأیید گواهی امنیتی سامانه") },
      text = {
        Text(
          "گواهی امنیتی نشانی ${pendingSslUrl.orEmpty()} توسط سیستم به‌طور خودکار تأیید نشد. می‌توانید با مسئولیت خود ادامه دهید یا نسخه جایگزین را امتحان کنید.",
        )
      },
      confirmButton = {
        Button(
          onClick = {
            pendingSslHandler?.proceed()
            pendingSslHandler = null
          },
        ) {
          Text("ادامه به سامانه")
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            pendingSslHandler?.cancel()
            pendingSslHandler = null
            val httpAlt = portal.fallbackUrls.firstOrNull { it.startsWith("http://") }
            if (httpAlt != null) {
              currentUrl = httpAlt
              webViewRef?.loadUrl(httpAlt)
            }
          },
        ) {
          Text("انصراف / نسخه HTTP")
        }
      },
    )
  }
}
