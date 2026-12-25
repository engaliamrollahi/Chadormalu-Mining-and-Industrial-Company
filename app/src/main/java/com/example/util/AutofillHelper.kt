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

  private val TRUSTED_CHADORMALU_HOSTS =
    listOf(
      "vachad.com",
      "vachad.ir",
      "tachad.app",
      "tachad.ir",
      "tachadkala.ir",
      "asan.com",
      "chadormalu.ir",
      "chadormalu.com",
      "mic.co.ir",
      "alborzinsurance.ir",
      "ealborzins.ir",
    )

  /**
   * Returns true only for HTTP/HTTPS URLs hosted on official Chadormalu, welfare, or insurance domains
   * using exact host or subdomain boundary matching.
   */
  fun isTrustedChadormaluPortalUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val scheme = url.substringBefore("://", "").lowercase()
    if (scheme != "http" && scheme != "https") return false
    val afterScheme = url.substringAfter("://", "")
    val hostPort = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
    val host = hostPort.substringBefore(':').lowercase().trim()
    if (host.isEmpty()) return false
    return TRUSTED_CHADORMALU_HOSTS.any { allowed ->
      host == allowed || host.endsWith(".$allowed")
    }
  }

  /**
   * Saves the user's phone number (username) and national code (password) to the system
   * CredentialManager / Google Password Manager and commits Android Autofill context.
   * Safe no-op if cancelled, unsupported, or declined by the user.
   */
  suspend fun saveCredentialsToGooglePasswordManager(
    context: Context,
    phoneNumber: String,
    nationalCode: String,
  ) {
    val cleanPhone = LoginValidationUtil.normalizeDigits(phoneNumber)
    val cleanNat = LoginValidationUtil.normalizeDigits(nationalCode)
    commitAutofill(context)
    if (cleanPhone.isBlank() || cleanNat.isBlank()) return
    val activity = context as? android.app.Activity ?: return
    runCatching {
      val cm = androidx.credentials.CredentialManager.create(activity)
      val req =
        androidx.credentials.CreatePasswordRequest(
          id = cleanPhone,
          password = cleanNat,
        )
      cm.createCredential(activity, req)
    }
  }

  /**
   * Builds a safe, JSON-escaped JavaScript snippet that fills mobile phone and national code fields
   * on Chadormalu portals (such as vachad.com and tachad.app) and dispatches framework input events.
   * Never auto-submits the form.
   */
  private fun escapeJsString(value: String): String {
    val sb = StringBuilder(value.length + 2)
    sb.append('"')
    for (ch in value) {
      when (ch) {
        '\\' -> sb.append("\\\\")
        '"' -> sb.append("\\\"")
        '\n' -> sb.append("\\n")
        '\r' -> sb.append("\\r")
        '\t' -> sb.append("\\t")
        '\b' -> sb.append("\\b")
        '\u000C' -> sb.append("\\f")
        '<' -> sb.append("\\u003C")
        '>' -> sb.append("\\u003E")
        else ->
          if (ch.code < 0x20 || ch == '\u2028' || ch == '\u2029') {
            sb.append(String.format(java.util.Locale.US, "\\u%04X", ch.code))
          } else {
            sb.append(ch)
          }
      }
    }
    sb.append('"')
    return sb.toString()
  }

  fun buildAutoFillPortalJs(
    phoneNumber: String,
    nationalCode: String,
  ): String {
    val safePhone = escapeJsString(LoginValidationUtil.normalizeDigits(phoneNumber))
    val safeNat = escapeJsString(LoginValidationUtil.normalizeDigits(nationalCode))
    return """
      (function(){
        var phone = $safePhone;
        var nat = $safeNat;
        if (!phone && !nat) return 'EMPTY_CREDS';
        function setNativeValue(el, val){
          if (!el || !val) return false;
          var cur = (el.value || '').trim();
          if (cur === val) return true;
          var proto = Object.getPrototypeOf(el);
          var desc = Object.getOwnPropertyDescriptor(proto, 'value')
            || Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value');
          if (desc && desc.set) { desc.set.call(el, val); } else { el.value = val; }
          el.dispatchEvent(new Event('input', { bubbles: true }));
          el.dispatchEvent(new Event('change', { bubbles: true }));
          el.dispatchEvent(new Event('blur', { bubbles: true }));
          return true;
        }
        function labelTextFor(el){
          var parts = [
            el.getAttribute('name') || '',
            el.getAttribute('id') || '',
            el.getAttribute('placeholder') || '',
            el.getAttribute('aria-label') || '',
            el.getAttribute('autocomplete') || ''
          ];
          if (el.id) {
            var lbl = document.querySelector('label[for="' + el.id.replace(/"/g, '') + '"]');
            if (lbl) parts.push(lbl.textContent || '');
          }
          var parent = el.parentElement;
          for (var i = 0; i < 3 && parent; i++) {
            var txt = (parent.textContent || '');
            if (txt.length < 60) parts.push(txt);
            parent = parent.parentElement;
          }
          return parts.join(' ').toLowerCase();
        }
        var inputs = Array.prototype.slice.call(document.querySelectorAll('input')).filter(function(el){
          var t = (el.getAttribute('type') || 'text').toLowerCase();
          if (t === 'hidden' || t === 'submit' || t === 'button' || t === 'checkbox' || t === 'radio' || t === 'file') return false;
          var style = window.getComputedStyle(el);
          return style.display !== 'none' && style.visibility !== 'hidden' && !el.disabled && !el.readOnly;
        });
        var phoneEl = null;
        var natEl = null;
        inputs.forEach(function(el){
          var meta = labelTextFor(el);
          var t = (el.getAttribute('type') || 'text').toLowerCase();
          if (!phoneEl && (t === 'tel' || /mobile|phone|cell|موبایل|همراه|تلفن/.test(meta))) {
            phoneEl = el;
          } else if (!natEl && (/national|melli|meli|ncode|codemelli|کد\s*ملی|کدملی|شماره\s*ملی/.test(meta))) {
            natEl = el;
          }
        });
        if (!natEl && inputs.length === 2 && phoneEl) {
          natEl = inputs.filter(function(el){ return el !== phoneEl; })[0];
        } else if (!phoneEl && !natEl && inputs.length === 2) {
          phoneEl = inputs[0];
          natEl = inputs[1];
        }
        var filled = 0;
        if (phoneEl && setNativeValue(phoneEl, phone)) filled++;
        if (natEl && setNativeValue(natEl, nat)) filled++;
        return filled > 0 ? ('FILLED_' + filled) : 'NO_FIELDS';
      })();
    """.trimIndent()
  }
}
