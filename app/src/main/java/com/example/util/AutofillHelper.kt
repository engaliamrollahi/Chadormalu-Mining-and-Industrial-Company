package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.View
import android.view.autofill.AutofillManager
import android.widget.Toast

data class AutofillProviderStatus(
  val isSupported: Boolean,
  val isEnabled: Boolean,
  val providerLabel: String,
)

object AutofillHelper {

  fun getStatus(context: Context): AutofillProviderStatus {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
      return AutofillProviderStatus(
        isSupported = false,
        isEnabled = false,
        providerLabel = "نیازمند اندروید ۸ یا بالاتر",
      )
    }

    val manager = context.getSystemService(AutofillManager::class.java)
    if (manager == null || !manager.isAutofillSupported) {
      return AutofillProviderStatus(
        isSupported = false,
        isEnabled = false,
        providerLabel = "پشتیبانی نشده در دستگاه",
      )
    }

    val enabled = manager.isEnabled
    val servicePackage =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        manager.autofillServiceComponentName?.packageName.orEmpty().lowercase()
      } else {
        ""
      }

    val label =
      when {
        !enabled -> "غیرفعال (برای فعال‌سازی لمس کنید)"
        "samsung" in servicePackage || "spass" in servicePackage -> "Samsung Pass فعال است"
        "google" in servicePackage || "gms" in servicePackage -> "Google Password Manager فعال است"
        else -> "سرویس اتوفیل سیستم فعال است"
      }

    return AutofillProviderStatus(
      isSupported = true,
      isEnabled = enabled,
      providerLabel = label,
    )
  }

  fun configureViewForAutofill(view: View) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      view.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_YES
    }
    view.isFocusable = true
    view.isFocusableInTouchMode = true
  }

  fun requestAutofillOnWebView(context: Context, view: View?) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
      Toast.makeText(
        context,
        "تکمیل خودکار رمز عبور از اندروید ۸ به بالا پشتیبانی می‌شود.",
        Toast.LENGTH_SHORT,
      ).show()
      return
    }

    val manager = context.getSystemService(AutofillManager::class.java)
    if (manager == null || !manager.isAutofillSupported) {
      Toast.makeText(context, "سرویس اتوفیل در این دستگاه فعال نیست.", Toast.LENGTH_SHORT).show()
      return
    }

    if (!manager.isEnabled) {
      Toast.makeText(
        context,
        "ابتدا Google یا Samsung Pass را در تنظیمات اتوفیل انتخاب کنید.",
        Toast.LENGTH_LONG,
      ).show()
      openSystemAutofillSettings(context)
      return
    }

    if (view != null) {
      configureViewForAutofill(view)
      view.requestFocus()
      runCatching {
        manager.requestAutofill(view)
      }.onFailure {
        Toast.makeText(
          context,
          "ابتدا کادر نام کاربری یا رمز عبور داخل صفحه را لمس کنید.",
          Toast.LENGTH_SHORT,
        ).show()
      }
    }
  }

  fun commitAutofill(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      runCatching {
        context.getSystemService(AutofillManager::class.java)?.commit()
      }
    }
  }

  fun openSystemAutofillSettings(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val intent =
      Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE).apply {
        data = Uri.parse("package:${context.packageName}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    runCatching {
      context.startActivity(intent)
    }.onFailure {
      runCatching {
        context.startActivity(
          Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
      }
    }
  }
}
