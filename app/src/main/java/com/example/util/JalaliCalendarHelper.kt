package com.example.util

import java.util.Calendar
import java.util.Locale

data class JalaliDate(
  val year: Int,
  val month: Int,
  val day: Int,
) {
  fun formatted(): String = String.format(Locale.US, "%04d/%02d/%02d", year, month, day)
}

object JalaliCalendarHelper {
  val monthNamesFa =
    listOf(
      "فروردین",
      "اردیبهشت",
      "خرداد",
      "تیر",
      "مرداد",
      "شهریور",
      "مهر",
      "آبان",
      "آذر",
      "دی",
      "بهمن",
      "اسفند",
    )

  fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
    val gDm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days =
      355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gDm[gm - 1]
    var jy = -1595 + (33 * (days / 12053))
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
      jy += (days - 1) / 365
      days = (days - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (days < 186) {
      jm = 1 + (days / 31)
      jd = 1 + (days % 31)
    } else {
      jm = 7 + ((days - 186) / 30)
      jd = 1 + ((days - 186) % 30)
    }
    return JalaliDate(jy, jm, jd)
  }

  fun todayJalali(): JalaliDate {
    val cal = Calendar.getInstance()
    return gregorianToJalali(
      cal.get(Calendar.YEAR),
      cal.get(Calendar.MONTH) + 1,
      cal.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun maxDaysInJalaliMonth(year: Int, month: Int): Int =
    when {
      month <= 6 -> 31
      month <= 11 -> 30
      else -> if (isJalaliLeapYear(year)) 30 else 29
    }

  fun isJalaliLeapYear(jy: Int): Boolean {
    val rem = ((jy + 38) * 682) % 2816
    return rem < 682
  }

  fun computeAgeFromJalali(birthYear: Int, birthMonth: Int, birthDay: Int): Int {
    val today = todayJalali()
    if (birthYear !in 1300..today.year) return 0
    var age = today.year - birthYear
    if (today.month < birthMonth || (today.month == birthMonth && today.day < birthDay)) {
      age--
    }
    return age.coerceIn(0, 120)
  }

  fun parseJalali(raw: String): JalaliDate? {
    val parts = raw.trim().split("/", "-")
    if (parts.size != 3) return null
    val y = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    val d = parts[2].toIntOrNull() ?: return null
    if (y !in 1300..1450 || m !in 1..12 || d !in 1..31) return null
    return JalaliDate(y, m, d)
  }
}
