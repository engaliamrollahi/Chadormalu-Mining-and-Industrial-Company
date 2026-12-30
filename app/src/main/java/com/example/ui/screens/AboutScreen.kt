package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/**
 * صفحه «درباره توسعه دهنده» — متمرکز بر معرفی علی امراللهی، راه‌های ارتباطی و حمایت مالی.
 * سایر بخش‌ها (قوانین، سوالات متداول، تشکر ویژه، درباره شرکت، منابع، ویژگی‌ها،
 * دسترسی‌ها و حریم خصوصی، دستگاه‌های متصل و مرکز آپدیت) به منوی سه‌خطی منتقل شده‌اند.
 */
@Composable
fun AboutScreen(
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

  Box(
    modifier = modifier.fillMaxSize().testTag("about_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 880.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      AboutHeroDeveloperCard(
        onOpenUrl = { url -> openAboutUrl(context, url) },
        onCopyText = { label, value -> copyAboutText(context, label, value) },
      )

      AboutDeveloperFooter()
    }
  }
}

private fun openAboutUrl(context: Context, url: String) {
  runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private fun copyAboutText(context: Context, label: String, value: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
  Toast.makeText(context, "کپی شد: $value", Toast.LENGTH_SHORT).show()
}
