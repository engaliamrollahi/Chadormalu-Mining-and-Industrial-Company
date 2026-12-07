package com.example.ui.theme

import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppFontChoice
import java.io.File

val VazirmatnFontFamily =
  FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold),
  )

val LalezarFontFamily =
  FontFamily(
    Font(R.font.lalezar, FontWeight.Normal),
    Font(R.font.lalezar, FontWeight.Bold),
  )

val ReadexProFontFamily =
  FontFamily(
    Font(R.font.readex_pro, FontWeight.Normal),
    Font(R.font.readex_pro, FontWeight.SemiBold),
    Font(R.font.readex_pro, FontWeight.Bold),
  )

val RubikFontFamily =
  FontFamily(
    Font(R.font.rubik, FontWeight.Normal),
    Font(R.font.rubik, FontWeight.SemiBold),
    Font(R.font.rubik, FontWeight.Bold),
  )

val NotoNaskhFontFamily =
  FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic, FontWeight.Bold),
  )

val AmiriFontFamily =
  FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold),
  )

fun resolveFontFamily(choice: AppFontChoice, customFontPath: String): FontFamily =
  when (choice) {
    AppFontChoice.VAZIRMATN -> VazirmatnFontFamily
    AppFontChoice.LALEZAR -> LalezarFontFamily
    AppFontChoice.READEX_PRO -> ReadexProFontFamily
    AppFontChoice.RUBIK -> RubikFontFamily
    AppFontChoice.NOTO_NASKH -> NotoNaskhFontFamily
    AppFontChoice.AMIRI -> AmiriFontFamily
    AppFontChoice.SYSTEM -> FontFamily.Default
    AppFontChoice.CUSTOM_FILE -> {
      val file = customFontPath.takeIf { it.isNotBlank() }?.let(::File)
      if (file != null && file.exists() && file.canRead()) {
        runCatching { FontFamily(Typeface.createFromFile(file)) }.getOrDefault(VazirmatnFontFamily)
      } else {
        VazirmatnFontFamily
      }
    }
  }

fun buildAppTypography(family: FontFamily): Typography =
  Typography(
    displaySmall =
      TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 38.sp,
      ),
    headlineMedium =
      TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 32.sp,
      ),
    headlineSmall =
      TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 28.sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
      ),
    titleSmall =
      TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 24.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 22.sp,
      ),
    bodySmall =
      TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
      ),
    labelLarge =
      TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
      ),
    labelSmall =
      TextStyle(
        fontFamily = family,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
      ),
  )

val ChadormaluTypography = buildAppTypography(VazirmatnFontFamily)
