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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.Toast
import com.example.model.ChadormaluSystemPortal
import com.example.ui.theme.ChadormaluAmber
import com.example.util.AutofillHelper

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppPortalBrowser(
  portal: ChadormaluSystemPortal,
  onCloseBrowser: () -> Unit,
  modifier: Modifier = Modifier,
  preferHttpForPortals: Boolean = false,
  onSetPreferHttpForPortals: (Boolean) -> Unit = {},
  personnelNationalCode: String = "",
  personnelPhoneNumber: String = "",
) {
  val context = LocalContext.current
  val startUrl =
    remember(portal.id, preferHttpForPortals) {
      if (preferHttpForPortals) {
        portal.fallbackUrls.firstOrNull { it.startsWith("http://") }
          ?: portal.url.replaceFirst("https://", "http://", ignoreCase = true)
      } else {
        portal.url
      }
    }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var currentTitle by remember(portal.id) { mutableStateOf(portal.title) }
  var currentUrl by remember(portal.id, startUrl) { mutableStateOf(startUrl) }
  var progress by remember { mutableIntStateOf(0) }
  var canGoBack by remember { mutableStateOf(false) }
  var canGoForward by remember { mutableStateOf(false) }
  var fallbackAttemptIndex by remember(portal.id) { mutableIntStateOf(0) }
  var triedAutoHttpOnSsl by remember(portal.id) { mutableStateOf(false) }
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
            modifier = Modifier.minimumInteractiveComponentSize().testTag("browser_close_button"),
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
              val canDirectFill =
                wv != null &&
                  personnelPhoneNumber.isNotBlank() &&
                  personnelNationalCode.isNotBlank() &&
                  AutofillHelper.isTrustedChadormaluPortalUrl(currentUrl)
              if (canDirectFill) {
                val js = AutofillHelper.buildAutoFillPortalJs(personnelPhoneNumber, personnelNationalCode)
                wv.evaluateJavascript(js) { res ->
                  val clean = res?.trim('"').orEmpty()
                  if (clean.startsWith("FILLED_")) {
                    Toast.makeText(context, "شماره همراه و کد ملی به‌صورت خودکار وارد شد", Toast.LENGTH_SHORT).show()
                  } else {
                    AutofillHelper.requestAutofillOnWebView(context, wv)
                  }
                }
              } else {
                AutofillHelper.requestAutofillOnWebView(context, wv)
              }
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("browser_autofill_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Key,
              contentDescription = "تکمیل خودکار شماره همراه و کد ملی",
              tint = ChadormaluAmber,
            )
          }

          IconButton(
            onClick = {
              val wv = webViewRef
              if (wv != null && wv.canGoBack()) wv.goBack()
            },
            enabled = canGoBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("browser_back_button"),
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
            modifier = Modifier.minimumInteractiveComponentSize().testTag("browser_forward_button"),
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
            modifier = Modifier.minimumInteractiveComponentSize().testTag("browser_refresh_button"),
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
                triedAutoHttpOnSsl = false
                webViewRef?.loadUrl(startUrl)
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
                  return false
                }
                if (scheme == "tel" || scheme == "mailto") {
                  runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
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
                // Auto-fill phone number & national code on trusted Chadormalu/welfare/insurance portals
                if (
                  view != null &&
                  personnelPhoneNumber.isNotBlank() &&
                  personnelNationalCode.isNotBlank() &&
                  AutofillHelper.isTrustedChadormaluPortalUrl(url)
                ) {
                  val js = AutofillHelper.buildAutoFillPortalJs(personnelPhoneNumber, personnelNationalCode)
                  val runFill = {
                    view.evaluateJavascript(js, null)
                  }
                  runFill()
                  view.postDelayed({ runFill() }, 700L)
                  view.postDelayed({ runFill() }, 1800L)
                }
              }

              override fun onReceivedSslError(
                view: WebView?,
                handler: SslErrorHandler?,
                error: SslError?,
              ) {
                val failingUrl = error?.url.orEmpty()
                val failingHost = runCatching { android.net.Uri.parse(failingUrl).host.orEmpty().lowercase() }.getOrDefault("")
                val activeHost = runCatching { android.net.Uri.parse(currentUrl).host.orEmpty().lowercase() }.getOrDefault("")
                val isSameOrRelatedHost =
                  failingHost.isEmpty() ||
                    activeHost.isEmpty() ||
                    failingHost == activeHost ||
                    failingHost.endsWith(".$activeHost") ||
                    activeHost.endsWith(".$failingHost")

                // Silently reject SSL errors from unrelated third-party widgets/trackers so user isn't blocked
                if (!isSameOrRelatedHost) {
                  handler?.cancel()
                  return
                }

                if (preferHttpForPortals && !triedAutoHttpOnSsl) {
                  val httpAlt =
                    portal.fallbackUrls.firstOrNull { it.startsWith("http://") }
                      ?: failingUrl.replaceFirst("https://", "http://", ignoreCase = true)
                  if (httpAlt.startsWith("http://")) {
                    triedAutoHttpOnSsl = true
                    handler?.cancel()
                    currentUrl = httpAlt
                    view?.loadUrl(httpAlt)
                    return
                  }
                }

                pendingSslHandler = handler
                pendingSslUrl = failingUrl.ifBlank { currentUrl }
              }

              override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?,
              ) {
                if (request?.isForMainFrame != true) return
                if (error?.errorCode == ERROR_UNKNOWN) return

                val orderedFallbacks =
                  if (preferHttpForPortals) {
                    portal.fallbackUrls.filter { it.startsWith("http://") } +
                      portal.fallbackUrls.filterNot { it.startsWith("http://") }
                  } else {
                    portal.fallbackUrls
                  }
                val nextFallback = orderedFallbacks.getOrNull(fallbackAttemptIndex)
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

          loadUrl(startUrl)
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
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            "گواهی امنیتی نشانی ${pendingSslUrl.orEmpty()} توسط سیستم به‌طور خودکار تأیید نشد. می‌توانید ادامه دهید یا از تنظیمات نسخه بدون HTTPS (HTTP) را فعال کنید.",
          )
          TextButton(
            onClick = {
              onSetPreferHttpForPortals(true)
              pendingSslHandler?.cancel()
              pendingSslHandler = null
              val httpAlt =
                portal.fallbackUrls.firstOrNull { it.startsWith("http://") }
                  ?: portal.url.replaceFirst("https://", "http://", ignoreCase = true)
              currentUrl = httpAlt
              webViewRef?.loadUrl(httpAlt)
            },
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("ssl_save_http_mode_btn"),
          ) {
            Text("فعال‌سازی دائمی نسخه بدون HTTPS (HTTP) در تنظیمات")
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            pendingSslHandler?.proceed()
            pendingSslHandler = null
          },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("ssl_continue_button"),
        ) {
          Text("ادامه به سامانه (پیش‌فرض)")
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            pendingSslHandler?.cancel()
            pendingSslHandler = null
            val httpAlt =
              portal.fallbackUrls.firstOrNull { it.startsWith("http://") }
                ?: portal.url.replaceFirst("https://", "http://", ignoreCase = true)
            currentUrl = httpAlt
            webViewRef?.loadUrl(httpAlt)
          },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("ssl_try_http_button"),
        ) {
          Text("نسخه بدون HTTPS")
        }
      },
    )
  }
}
