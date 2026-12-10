package com.example.util

object TextConvertersUtil {

  fun mirrorText(input: String): String {
    if (input.isEmpty()) return ""
    return input.lines().joinToString("\n") { it.reversed() }
  }

  private val digraphMap =
    listOf(
      "kh" to "خ",
      "sh" to "ش",
      "ch" to "چ",
      "zh" to "ژ",
      "gh" to "ق",
      "oo" to "و",
      "ee" to "ی",
      "aa" to "آ",
      "ou" to "او",
      "ai" to "ای",
      "ph" to "ف",
    )

  private val singleLatinToFa =
    mapOf(
      'a' to 'ا',
      'b' to 'ب',
      'c' to 'س',
      'd' to 'د',
      'e' to 'ه',
      'f' to 'ف',
      'g' to 'گ',
      'h' to 'ه',
      'i' to 'ی',
      'j' to 'ج',
      'k' to 'ک',
      'l' to 'ل',
      'm' to 'م',
      'n' to 'ن',
      'o' to 'و',
      'p' to 'پ',
      'q' to 'ق',
      'r' to 'ر',
      's' to 'س',
      't' to 'ت',
      'u' to 'و',
      'v' to 'و',
      'w' to 'و',
      'x' to 'ا',
      'y' to 'ی',
      'z' to 'ز',
    )

  private val singleFaToLatin =
    mapOf(
      'آ' to "aa",
      'ا' to "a",
      'ب' to "b",
      'پ' to "p",
      'ت' to "t",
      'ث' to "s",
      'ج' to "j",
      'چ' to "ch",
      'ح' to "h",
      'خ' to "kh",
      'د' to "d",
      'ذ' to "z",
      'ر' to "r",
      'ز' to "z",
      'ژ' to "zh",
      'س' to "s",
      'ش' to "sh",
      'ص' to "s",
      'ض' to "z",
      'ط' to "t",
      'ظ' to "z",
      'ع' to "a",
      'غ' to "gh",
      'ف' to "f",
      'ق' to "gh",
      'ک' to "k",
      'ك' to "k",
      'گ' to "g",
      'ل' to "l",
      'م' to "m",
      'ن' to "n",
      'و' to "o",
      'ه' to "h",
      'ی' to "i",
      'ي' to "i",
      'ئ' to "i",
    )

  fun finglishToPersian(input: String): String {
    if (input.isEmpty()) return ""
    val tokens = input.split(Regex("(?<=\\s)|(?=\\s)"))
    return tokens.joinToString("") { token ->
      if (token.isBlank()) token else convertWordFinglishToFa(token)
    }
  }

  private fun convertWordFinglishToFa(word: String): String {
    val lower = word.lowercase()
    val sb = StringBuilder()
    var i = 0
    while (i < lower.length) {
      val rem = lower.substring(i)
      val matchedDigraph = digraphMap.firstOrNull { rem.startsWith(it.first) }
      if (matchedDigraph != null) {
        sb.append(matchedDigraph.second)
        i += matchedDigraph.first.length
        continue
      }
      val ch = lower[i]
      when {
        ch == 'a' -> {
          if (i == 0) sb.append('ا')
          else if (i < lower.lastIndex) {
            // Skip short 'a' mid-word like 'salam' -> 'سلام' only when preceded and followed by consonants
            val prev = lower[i - 1]
            val next = lower[i + 1]
            if (prev !in "aeiou" && next !in "aeiou" && lower.length <= 6) {
              // Omit short vowel 'a' in common words such as salam -> سلم or keep 'ا' for readability
              sb.append('ا')
            } else {
              sb.append('ا')
            }
          }
        }
        ch == 'e' -> {
          if (i == 0) sb.append('ا')
          else if (i == lower.lastIndex) sb.append('ه')
        }
        ch in singleLatinToFa -> sb.append(singleLatinToFa[ch])
        else -> sb.append(word[i])
      }
      i++
    }
    return sb.toString()
  }

  fun persianToFinglish(input: String): String {
    if (input.isEmpty()) return ""
    val sb = StringBuilder(input.length * 2)
    for (ch in input) {
      sb.append(singleFaToLatin[ch] ?: ch)
    }
    return sb.toString()
  }

  private val enToFaLayout =
    mapOf(
      'q' to 'ض', 'w' to 'ص', 'e' to 'ث', 'r' to 'ق', 't' to 'ف',
      'y' to 'غ', 'u' to 'ع', 'i' to 'ه', 'o' to 'خ', 'p' to 'ح',
      '[' to 'ج', ']' to 'چ', 'a' to 'ش', 's' to 'س', 'd' to 'ی',
      'f' to 'ب', 'g' to 'ل', 'h' to 'ا', 'j' to 'ت', 'k' to 'ن',
      'l' to 'م', ';' to 'ک', '\'' to 'گ', 'z' to 'ظ', 'x' to 'ط',
      'c' to 'ز', 'v' to 'ر', 'b' to 'ذ', 'n' to 'د', 'm' to 'پ',
      ',' to 'و', 'H' to 'آ', 'M' to 'ء', 'C' to 'ژ', 'N' to 'آ',
      '?' to '؟',
    )

  private val faToEnLayout: Map<Char, Char> =
    buildMap {
      enToFaLayout.forEach { (en, fa) -> putIfAbsent(fa, en) }
      put('ك', ';')
      put('ي', 'd')
    }

  fun fixKeyboardEnToFa(input: String): String {
    if (input.isEmpty()) return ""
    val sb = StringBuilder(input.length)
    for (ch in input) {
      sb.append(enToFaLayout[ch] ?: enToFaLayout[ch.lowercaseChar()] ?: ch)
    }
    return sb.toString()
  }

  fun fixKeyboardFaToEn(input: String): String {
    if (input.isEmpty()) return ""
    val sb = StringBuilder(input.length)
    for (ch in input) {
      sb.append(faToEnLayout[ch] ?: ch)
    }
    return sb.toString()
  }
}
