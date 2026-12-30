package com.example.model

import android.content.Context
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class PdfLibraryPage(
  val page: Int,
  val text: String,
)

data class PdfLibraryDocument(
  val courseId: String,
  val title: String,
  val totalPages: Int,
  val pages: List<PdfLibraryPage>,
)

object PdfLibraryAssetLoader {
  private val cache = ConcurrentHashMap<String, PdfLibraryDocument>()

  fun hasVerbatimAsset(courseId: String): Boolean = courseId in SUPPORTED_COURSE_IDS

  suspend fun loadCourse(
    context: Context,
    courseId: String,
  ): PdfLibraryDocument? {
    cache[courseId]?.let { return it }
    if (!hasVerbatimAsset(courseId)) return null
    return withContext(Dispatchers.IO) {
      cache[courseId]?.let { return@withContext it }
      try {
        val raw =
          context.assets.open("pdf_library/$courseId.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
          }
        val json = JSONObject(raw)
        val title = json.optString("title", "")
        val totalPages = json.optInt("totalPages", 0)
        val arr = json.optJSONArray("pages")
        val pages =
          buildList {
            if (arr != null) {
              for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                add(
                  PdfLibraryPage(
                    page = item.optInt("page", i + 1),
                    text = item.optString("text", ""),
                  ),
                )
              }
            }
          }
        val doc =
          PdfLibraryDocument(
            courseId = json.optString("courseId", courseId),
            title = title,
            totalPages = if (totalPages > 0) totalPages else pages.size,
            pages = pages,
          )
        cache[courseId] = doc
        doc
      } catch (_: Exception) {
        null
      }
    }
  }

  fun lessonPages(
    doc: PdfLibraryDocument,
    lessonId: String,
  ): List<PdfLibraryPage> {
    val ranges = lessonPageRanges(doc.courseId, lessonId) ?: return doc.pages
    val selectedNumbers = ranges.flatMap { it.toList() }.toSet()
    val filtered = doc.pages.filter { it.page in selectedNumbers }
    return if (filtered.isNotEmpty()) filtered else doc.pages
  }

  fun lessonPageLabel(
    doc: PdfLibraryDocument,
    lessonId: String,
  ): String {
    val ranges = lessonPageRanges(doc.courseId, lessonId)
    if (ranges.isNullOrEmpty()) return "صفحات ۱ تا ${doc.totalPages}"
    val parts =
      ranges.map { r ->
        if (r.first == r.last) "${r.first}" else "${r.first}–${r.last}"
      }
    return "صفحات ${parts.joinToString("، ")} از ${doc.totalPages}"
  }

  private fun lessonPageRanges(
    courseId: String,
    lessonId: String,
  ): List<IntRange>? =
    when (courseId) {
      "pdf_v94_2_ccpp" ->
        when (lessonId) {
          "v94_l1" -> listOf(1..11)
          "v94_l2" -> listOf(12..14, 60..61)
          "v94_l3" -> listOf(36..49)
          "v94_l4" -> listOf(15..16, 105..114)
          "v94_l5" -> listOf(17..29, 115..117)
          "v94_l6" -> listOf(30..31, 62..67)
          "v94_l7" -> listOf(32..35, 50..59, 118..126)
          "v94_l8" -> listOf(68..104, 127..171)
          else -> null
        }
      "pdf_omid_solar_om" ->
        when (lessonId) {
          "sol_om_1" -> listOf(1..11)
          "sol_om_2" -> listOf(12..25)
          "sol_om_3" -> listOf(26..38)
          "sol_om_4" -> listOf(39..47)
          else -> null
        }
      "pdf_solar_wash" ->
        when (lessonId) {
          "sw_1" -> listOf(1..8)
          "sw_2" -> listOf(9..16)
          "sw_3" -> listOf(17..22)
          else -> null
        }
      "pdf_solar_theory" ->
        when (lessonId) {
          "th_1" -> listOf(1..4)
          "th_2" -> listOf(5..7)
          "th_3" -> listOf(1..3, 8..8)
          else -> null
        }
      "pdf_powerplant_glossary" -> listOf(1..4)
      "pdf_sld_common_gt_st" ->
        when (lessonId) {
          "sld_1" -> listOf(1..1)
          "sld_2" -> listOf(1..1, 4..4)
          "sld_3" -> listOf(2..2)
          "sld_4" -> listOf(3..4)
          else -> null
        }
      "pdf_pid_isa_symbols" ->
        when (lessonId) {
          "pid_1" -> listOf(1..3)
          "pid_2" -> listOf(4..5)
          "pid_3" -> listOf(6..7)
          "pid_4" -> listOf(8..12)
          else -> null
        }
      "pdf_acc_condenser" ->
        when (lessonId) {
          "acc_1" -> listOf(1..19)
          "acc_2" -> listOf(20..24)
          "acc_3" -> listOf(25..27)
          "acc_4" -> listOf(28..35)
          "acc_5" -> listOf(36..70)
          "acc_6" -> listOf(71..79)
          else -> null
        }
      "pdf_hp_lp_bypass" ->
        when (lessonId) {
          "bp_1" -> listOf(1..12)
          "bp_2" -> listOf(13..22)
          "bp_3" -> listOf(23..30)
          "bp_4" -> listOf(31..34)
          else -> null
        }
      "pdf_maw_seal_steam" ->
        when (lessonId) {
          "maw_1" -> listOf(1..12)
          "maw_2" -> listOf(13..18)
          "maw_3" -> listOf(19..26)
          else -> null
        }
      "pdf_mal_drains" ->
        when (lessonId) {
          "mal_1" -> listOf(1..6)
          "mal_2" -> listOf(7..15)
          "mal_3" -> listOf(16..25)
          else -> null
        }
      "pdf_hrsg_startup" ->
        when (lessonId) {
          "hrsg_1" -> listOf(1..13)
          "hrsg_2" -> listOf(14..21)
          "hrsg_3" -> listOf(22..29)
          "hrsg_4" -> listOf(30..63)
          "hrsg_5" -> listOf(64..75)
          else -> null
        }
      "pdf_bfwp_pump" ->
        when (lessonId) {
          "fwp_1" -> listOf(1..8)
          "fwp_2" -> listOf(9..14, 18..18)
          "fwp_3" -> listOf(15..17, 19..20)
          else -> null
        }
      "pdf_st_startup_prot" ->
        when (lessonId) {
          "st1_1" -> listOf(1..10)
          "st1_2" -> listOf(11..35)
          "st1_3" -> listOf(36..62)
          "st1_4" -> listOf(63..74)
          "st1_5" -> listOf(75..91)
          else -> null
        }
      "pdf_st_tse_stress" ->
        when (lessonId) {
          "tse_1" -> listOf(1..10)
          "tse_2" -> listOf(11..16)
          "tse_3" -> listOf(17..21)
          "tse_4" -> listOf(22..30)
          else -> null
        }
      "pdf_st_stc_controller" ->
        when (lessonId) {
          "stc_1" -> listOf(1..12)
          "stc_2" -> listOf(13..20)
          "stc_3" -> listOf(21..24)
          "stc_4" -> listOf(25..39)
          else -> null
        }
      "pdf_onboarding_syllabus" ->
        when (lessonId) {
          "onb_l1" -> listOf(1..1)
          "onb_l2" -> listOf(2..2)
          "onb_l3" -> listOf(3..3)
          "onb_l4" -> listOf(4..4)
          "onb_l5" -> listOf(5..5)
          "onb_l6" -> listOf(6..6)
          else -> null
        }
      else -> null
    }

  private val SUPPORTED_COURSE_IDS =
    setOf(
      "pdf_v94_2_ccpp",
      "pdf_omid_solar_om",
      "pdf_solar_wash",
      "pdf_solar_theory",
      "pdf_powerplant_glossary",
      "pdf_sld_common_gt_st",
      "pdf_pid_isa_symbols",
      "pdf_acc_condenser",
      "pdf_hp_lp_bypass",
      "pdf_maw_seal_steam",
      "pdf_mal_drains",
      "pdf_hrsg_startup",
      "pdf_bfwp_pump",
      "pdf_st_startup_prot",
      "pdf_st_tse_stress",
      "pdf_st_stc_controller",
      "pdf_onboarding_syllabus",
    )
}
