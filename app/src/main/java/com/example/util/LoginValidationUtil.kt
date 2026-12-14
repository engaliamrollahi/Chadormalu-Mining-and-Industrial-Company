package com.example.util

data class PersonnelLoginValidationResult(
  val isValid: Boolean,
  val normalizedNationalCode: String = "",
  val normalizedPhoneNumber: String = "",
  val nationalCodeError: String? = null,
  val phoneNumberError: String? = null,
)

object LoginValidationUtil {

  fun normalizeDigits(raw: String): String {
    val sb = StringBuilder(raw.length)
    for (ch in raw.trim()) {
      when (ch) {
        in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
        in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
        in '0'..'9' -> sb.append(ch)
        else -> Unit
      }
    }
    return sb.toString()
  }

  fun validatePersonnelCredentials(
    rawNationalCode: String,
    rawPhoneNumber: String,
  ): PersonnelLoginValidationResult {
    val nat = normalizeDigits(rawNationalCode)
    val phone = normalizeDigits(rawPhoneNumber)

    val natError =
      when {
        nat.isEmpty() -> "کد ملی پرسنل را وارد کنید."
        nat.length != 10 -> "کد ملی باید دقیقاً ۱۰ رقم باشد."
        nat.all { it == nat.first() } -> "کد ملی نمی‌تواند از ارقام تکراری تشکیل شده باشد."
        else -> null
      }

    val phoneError =
      when {
        phone.isEmpty() -> "شماره همراه را وارد کنید."
        phone.length != 11 || !phone.startsWith("09") ->
          "شماره همراه باید ۱۱ رقم و با ۰۹ شروع شود (مثلاً ۰۹۱۳xxxxxxx)."
        else -> null
      }

    return PersonnelLoginValidationResult(
      isValid = natError == null && phoneError == null,
      normalizedNationalCode = nat,
      normalizedPhoneNumber = phone,
      nationalCodeError = natError,
      phoneNumberError = phoneError,
    )
  }

  fun maskNationalCode(raw: String): String {
    val norm = normalizeDigits(raw)
    if (norm.length < 6) return norm
    return "${norm.take(3)}••••${norm.takeLast(3)}"
  }

  fun maskPhoneNumber(raw: String): String {
    val norm = normalizeDigits(raw)
    if (norm.length < 7) return norm
    return "${norm.take(4)}•••${norm.takeLast(4)}"
  }
}
