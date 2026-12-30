package com.example.ai

import android.content.Context
import com.example.data.AppLanguage
import com.example.data.UserGender
import com.example.data.UserPreferencesState

/**
 * Converts Google/English display names & engineering titles into natural Persian speech
 * and triggers Cloud AI TTS welcome greetings.
 */
object SmartGreetingHelper {

  private val titleReplacements =
    listOf(
      Regex("\\bEng\\.?\\b", RegexOption.IGNORE_CASE) to "مهندس",
      Regex("\\bDr\\.?\\b", RegexOption.IGNORE_CASE) to "دکتر",
      Regex("\\bProf\\.?\\b", RegexOption.IGNORE_CASE) to "پروفسور",
      Regex("\\bDev\\.?\\b", RegexOption.IGNORE_CASE) to "توسعه‌دهنده",
      Regex("\\bMr\\.?\\b", RegexOption.IGNORE_CASE) to "آقای",
      Regex("\\bMrs\\.?\\b", RegexOption.IGNORE_CASE) to "خانم",
      Regex("\\bMs\\.?\\b", RegexOption.IGNORE_CASE) to "خانم",
    )

  private val exactNameDictionary =
    mapOf(
      "ali" to "علی",
      "amrollahi" to "امراللهی",
      "amrollah" to "امرالله",
      "mohammad" to "محمد",
      "reza" to "رضا",
      "hossein" to "حسین",
      "hassan" to "حسن",
      "mehdi" to "مهدی",
      "amir" to "امیر",
      "sara" to "سارا",
      "zahra" to "زهرا",
      "maryam" to "مریم",
      "fatemeh" to "فاطمه",
      "narges" to "نرگس",
      "mina" to "مینا",
      "alireza" to "علیرضا",
      "mohsen" to "محسن",
      "saeed" to "سعید",
      "javad" to "جواد",
      "omid" to "امید",
      "arian" to "آرین",
      "pouya" to "پویا",
      "parsa" to "پارسا",
      "kian" to "کیان",
      "sina" to "سینا",
      "behrad" to "بهراد",
      "chadormalu" to "چادرملو",
      "admin" to "مدیر سیستم",
      "guest" to "کاربر مهمان",
    )

  fun toNaturalPersianName(rawName: String): String {
    val clean = rawName.trim()
    if (clean.isEmpty()) return "کاربر عزیز"

    // Already mostly Persian/Arabic script
    if (clean.any { it in '\u0600'..'\u06FF' }) {
      return clean
    }

    var working = clean
    titleReplacements.forEach { (regex, fa) ->
      working = working.replace(regex, " $fa ")
    }

    // Split CamelCase (e.g. EngAliAmr -> Eng Ali Amr) and underscores/dots
    working =
      working
        .replace(Regex("([a-z])([A-Z])"), "$1 $2")
        .replace(Regex("[._-]+"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

    val tokens = working.split(" ").filter { it.isNotBlank() }
    val converted =
      tokens.map { token ->
        if (token.any { it in '\u0600'..'\u06FF' }) {
          token
        } else {
          val lower = token.lowercase()
          exactNameDictionary[lower] ?: transliterateFinglish(lower)
        }
      }
    return converted.joinToString(" ").trim().ifEmpty { clean }
  }

  private fun transliterateFinglish(word: String): String {
    if (word.isEmpty()) return ""
    var i = 0
    val sb = StringBuilder()
    while (i < word.length) {
      val rem = word.substring(i)
      when {
        rem.startsWith("sh") -> { sb.append('ش'); i += 2 }
        rem.startsWith("ch") -> { sb.append('چ'); i += 2 }
        rem.startsWith("kh") -> { sb.append('خ'); i += 2 }
        rem.startsWith("gh") -> { sb.append('ق'); i += 2 }
        rem.startsWith("zh") -> { sb.append('ژ'); i += 2 }
        rem.startsWith("aa") -> { sb.append(if (i == 0) 'آ' else 'ا'); i += 2 }
        rem.startsWith("oo") || rem.startsWith("ou") -> { sb.append('و'); i += 2 }
        rem.startsWith("ee") || rem.startsWith("ey") -> { sb.append('ی'); i += 2 }
        else -> {
          val ch = word[i]
          val mapped =
            when (ch) {
              'a' -> if (i == 0) "ا" else if (i == word.lastIndex) "ا" else ""
              'b' -> "ب"
              'c' -> "ک"
              'd' -> "د"
              'e' -> if (i == 0) "ا" else if (i == word.lastIndex) "ه" else ""
              'f' -> "ف"
              'g' -> "گ"
              'h' -> "ه"
              'i' -> if (i == 0) "ای" else "ی"
              'j' -> "ج"
              'k' -> "ک"
              'l' -> "ل"
              'm' -> "م"
              'n' -> "ن"
              'o' -> if (i == 0) "ا" else "و"
              'p' -> "پ"
              'q' -> "ق"
              'r' -> "ر"
              's' -> "س"
              't' -> "ت"
              'u' -> "و"
              'v' -> "و"
              'w' -> "و"
              'x' -> "کس"
              'y' -> "ی"
              'z' -> "ز"
              else -> ch.toString()
            }
          sb.append(mapped)
          i++
        }
      }
    }
    return sb.toString().ifEmpty { word }
  }

  fun buildGreetingScript(prefs: UserPreferencesState): String {
    val displayName =
      if (prefs.isGuestMode) {
        if (prefs.language == AppLanguage.ENGLISH) "Guest" else "کاربر مهمان"
      } else if (prefs.language == AppLanguage.ENGLISH) {
        prefs.userName.ifBlank { "Friend" }
      } else {
        toNaturalPersianName(prefs.userName)
      }

    val primaryRole = if (prefs.isGuestMode) "" else prefs.userRole.trim()
    val secondaryRole = if (prefs.isGuestMode) "" else prefs.userSecondaryRole.trim()
    val rolePhraseFa =
      when {
        primaryRole.isNotEmpty() && secondaryRole.isNotEmpty() -> "$primaryRole و $secondaryRole"
        primaryRole.isNotEmpty() -> primaryRole
        secondaryRole.isNotEmpty() -> secondaryRole
        else -> ""
      }
    val roleClauseFa = if (rolePhraseFa.isNotEmpty()) "، $rolePhraseFa" else ""
    val roleClauseEn = if (rolePhraseFa.isNotEmpty()) ", $rolePhraseFa" else ""

    return when (prefs.language) {
      AppLanguage.ENGLISH -> "Welcome $displayName$roleClauseEn."
      AppLanguage.PERSIAN_FORMAL -> "خوش آمدید $displayName$roleClauseFa."
      AppLanguage.PERSIAN_CASUAL -> "سلام $displayName$roleClauseFa، خوش اومدید."
    }
  }

  fun speakGreeting(context: Context, prefs: UserPreferencesState) {
    if (!prefs.voiceGreetingEnabled) return
    val script = buildGreetingScript(prefs)
    CloudTtsEngine.speak(context, script, prefs)
  }
}
