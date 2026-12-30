package com.example.util

import com.example.data.UserGender

data class VerifiedPersonnelRecord(
  val nationalCode: String,
  val phoneNumber: String,
  val fullName: String,
  val role: String,
  val department: String,
  val sector: String = "صنعتی",
  val secondarySector: String = "",
  val secondaryRole: String = "",
  val secondaryDepartment: String = "",
  val gender: UserGender = PersianNameGenderDetector.inferGender(fullName),
)

data class PersonnelLoginValidationResult(
  val isValid: Boolean,
  val normalizedNationalCode: String = "",
  val normalizedPhoneNumber: String = "",
  val nationalCodeError: String? = null,
  val phoneNumberError: String? = null,
  val notPersonnelMessage: String? = null,
  val canReportError: Boolean = false,
  val matchedPersonnel: VerifiedPersonnelRecord? = null,
)

object LoginValidationUtil {

  private val verifiedDirectory: List<VerifiedPersonnelRecord> =
    listOf(
      VerifiedPersonnelRecord(
        nationalCode = "4440101992",
        phoneNumber = "09135283922",
        fullName = "مهندس علی امراللهی",
        sector = "صنعتی",
        role = "مدیر نیروگاه خورشیدی",
        department = "نیروگاه - خورشیدی",
        secondarySector = "صنعتی",
        secondaryRole = "توسعه‌دهنده و برنامه‌نویس سوپر اپلیکیشن چادرملو",
        secondaryDepartment = "دفتر مرکزی / ستادی صنعتی",
      ),
    )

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

  fun findVerifiedPersonnel(
    rawNationalCode: String,
    rawPhoneNumber: String,
  ): VerifiedPersonnelRecord? {
    val nat = normalizeDigits(rawNationalCode)
    val phone = normalizeDigits(rawPhoneNumber)
    return verifiedDirectory.firstOrNull {
      it.nationalCode == nat && it.phoneNumber == phone
    }
  }

  fun validatePersonnelCredentials(
    rawNationalCode: String,
    rawPhoneNumber: String,
  ): PersonnelLoginValidationResult {
    val nat = normalizeDigits(rawNationalCode)
    val phone = normalizeDigits(rawPhoneNumber)

    if (nat.isEmpty() && phone.isEmpty()) {
      return PersonnelLoginValidationResult(
        isValid = false,
        normalizedNationalCode = nat,
        normalizedPhoneNumber = phone,
        nationalCodeError = "کد ملی را وارد کنید.",
        phoneNumberError = "شماره همراه را وارد کنید.",
      )
    }

    val exactMatch =
      verifiedDirectory.firstOrNull { it.nationalCode == nat && it.phoneNumber == phone }
    if (exactMatch != null) {
      return PersonnelLoginValidationResult(
        isValid = true,
        normalizedNationalCode = nat,
        normalizedPhoneNumber = phone,
        matchedPersonnel = exactMatch,
      )
    }

    val natMatched = verifiedDirectory.any { it.nationalCode == nat }
    val phoneMatched = verifiedDirectory.any { it.phoneNumber == phone }

    return when {
      natMatched && !phoneMatched ->
        PersonnelLoginValidationResult(
          isValid = false,
          normalizedNationalCode = nat,
          normalizedPhoneNumber = phone,
          phoneNumberError = "شماره همراه اشتباه است.",
        )

      !natMatched && phoneMatched ->
        PersonnelLoginValidationResult(
          isValid = false,
          normalizedNationalCode = nat,
          normalizedPhoneNumber = phone,
          nationalCodeError = "کد ملی اشتباه است.",
        )

      else ->
        PersonnelLoginValidationResult(
          isValid = false,
          normalizedNationalCode = nat,
          normalizedPhoneNumber = phone,
          notPersonnelMessage = "شما جز پرسنل نمی باشید",
          canReportError = true,
        )
    }
  }

  fun buildDeveloperErrorReport(
    nationalCode: String,
    phoneNumber: String,
    description: String,
    versionName: String,
  ): String {
    val nat = normalizeDigits(nationalCode).ifBlank { "(وارد نشده)" }
    val phone = normalizeDigits(phoneNumber).ifBlank { "(وارد نشده)" }
    val desc = description.trim().ifBlank { "عدم تطابق اطلاعات پرسنلی هنگام ورود" }
    return buildString {
      appendLine("گزارش خطای ورود پرسنل - سوپر اپلیکیشن چادرملو (نسخه $versionName)")
      appendLine("کد ملی وارد شده: $nat")
      appendLine("شماره همراه وارد شده: $phone")
      append("توضیحات کاربر: $desc")
    }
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
