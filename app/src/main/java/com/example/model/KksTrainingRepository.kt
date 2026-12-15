package com.example.model

object KksTrainingRepository {
  val chadormaluUnits: List<ChadormaluUnitKksRule> by lazy { chadormaluBlockArchitecture() }

  val sections: List<KksTrainingSection> by lazy {
    buildGasTurbineKksSections() + buildSteamTurbineKksSections()
  }

  fun filterSections(category: KksCategory, query: String): List<KksTrainingSection> {
    val q = query.trim().lowercase()
    return sections.filter { sec ->
      val catOk = category == KksCategory.ALL || sec.category == category
      if (!catOk) return@filter false
      if (q.isEmpty()) return@filter true
      sec.title.lowercase().contains(q) ||
        sec.subtitle.lowercase().contains(q) ||
        (sec.formulaLine?.lowercase()?.contains(q) == true) ||
        sec.paragraphs.any { it.lowercase().contains(q) } ||
        sec.bulletNotes.any { it.lowercase().contains(q) } ||
        sec.tableRows.any {
          it.code.lowercase().contains(q) ||
            it.col1.lowercase().contains(q) ||
            it.col2.lowercase().contains(q) ||
            it.col3.lowercase().contains(q)
        } ||
        sec.secondaryTableRows.any {
          it.code.lowercase().contains(q) ||
            it.col1.lowercase().contains(q) ||
            it.col2.lowercase().contains(q)
        } ||
        sec.examples.any { ex ->
          ex.fullCode.lowercase().contains(q) ||
            ex.title.lowercase().contains(q) ||
            ex.parts.any { it.segment.lowercase().contains(q) || it.label.lowercase().contains(q) }
        } ||
        sec.schemeNodes.any { (k, v) ->
          k.lowercase().contains(q) || v.lowercase().contains(q)
        }
    }
  }
}
