package com.example.model

enum class KksCategory(val titleFa: String, val badge: String) {
  ALL("همه بخش‌ها", "کامل"),
  CHADORMLU_BLOCKS("بلوک‌های ۱ و ۲ سرو چادرملو", "G11/G12/S1 • G21/G22/S2"),
  GAS_TURBINE_NIYAM("فصل ۱: توربین گاز (طرح نیام)", "۱۴ صفحه کامل"),
  STEAM_TURBINE("فصل ۱: توربین بخار (KKS)", "۴ صفحه کامل"),
  DCS_SIGNALS("سیگنال‌های DCS زیمنس", "XG01–XG54"),
}

data class KksTableRow(
  val code: String,
  val col1: String,
  val col2: String = "",
  val col3: String = "",
)

data class KksDiagramItem(
  val segment: String,
  val label: String,
)

data class KksExampleBreakdown(
  val fullCode: String,
  val title: String,
  val parts: List<KksDiagramItem>,
)

data class KksTrainingSection(
  val id: String,
  val sectionNumber: String,
  val title: String,
  val subtitle: String,
  val category: KksCategory,
  val paragraphs: List<String> = emptyList(),
  val formulaLine: String? = null,
  val diagrams: List<List<KksDiagramItem>> = emptyList(),
  val bulletNotes: List<String> = emptyList(),
  val tablesTitle: String? = null,
  val tableHeaders: List<String> = emptyList(),
  val tableRows: List<KksTableRow> = emptyList(),
  val secondaryTableTitle: String? = null,
  val secondaryTableHeaders: List<String> = emptyList(),
  val secondaryTableRows: List<KksTableRow> = emptyList(),
  val examples: List<KksExampleBreakdown> = emptyList(),
  val schemeNodes: List<Pair<String, String>> = emptyList(),
)

data class ChadormaluUnitKksRule(
  val blockName: String,
  val unitCode: String,
  val kksPrefix: String,
  val description: String,
  val sampleTags: List<String>,
)

internal fun chadormaluBlockArchitecture(): List<ChadormaluUnitKksRule> =
  listOf(
    ChadormaluUnitKksRule(
      blockName = "مشترکات نیروگاه (Common)",
      unitCode = "Common",
      kksPrefix = "00",
      description = "تجهیزات مشترک کل سایت بین بلوک ۱ و بلوک ۲، مخازن سوخت EGA/EGB/EGC، دیزل مشترک و پست ۲۳۰ کیلوولت ارفع",
      sampleTags = listOf("00EGA10AP001", "00EGB10BB001", "00BCT10GT001", "00LBJ01"),
    ),
    ChadormaluUnitKksRule(
      blockName = "بلوک ۱ • واحد گازی ۱",
      unitCode = "G11 (+ HRSG 11)",
      kksPrefix = "11",
      description = "توربین گاز G11، ژنراتور MK و بویلر بازیاب HRSG 11 در بلوک ۱ نیروگاه سیکل ترکیبی سرو چادرملو",
      sampleTags = listOf("11MBA10AM001", "11MBV22AP001", "11MPR10AP001", "11HAD10BB001"),
    ),
    ChadormaluUnitKksRule(
      blockName = "بلوک ۱ • واحد گازی ۲",
      unitCode = "G12 (+ HRSG 12)",
      kksPrefix = "12",
      description = "توربین گاز G12، ژنراتور MK و بویلر بازیاب HRSG 12 در بلوک ۱ نیروگاه سیکل ترکیبی سرو چادرملو",
      sampleTags = listOf("12MBA10AM001", "12MBV41AA001", "12MPR10AP001", "12HAD10BB001"),
    ),
    ChadormaluUnitKksRule(
      blockName = "بلوک ۱ • واحد بخار ۱",
      unitCode = "S1",
      kksPrefix = "10",
      description = "توربین بخار S1 (۱۶۰ مگاوات)، کندانسور هوایی ACC و سیستم‌های کمکی بلوک ۱ با پیش‌شماره استاندارد 10",
      sampleTags = listOf("10MAC10AM001", "10MAD11CT014A", "10MAG10AN001", "10LCB11AP001"),
    ),
    ChadormaluUnitKksRule(
      blockName = "بلوک ۲ • واحد گازی ۱",
      unitCode = "G21 (+ HRSG 21)",
      kksPrefix = "21",
      description = "توربین گاز G21، ژنراتور MK و بویلر بازیاب HRSG 21 در بلوک ۲ نیروگاه سیکل ترکیبی سرو چادرملو",
      sampleTags = listOf("21MBA10AM001", "21MBV22AP001", "21MPR10AP001", "21HAD10BB001"),
    ),
    ChadormaluUnitKksRule(
      blockName = "بلوک ۲ • واحد گازی ۲",
      unitCode = "G22 (+ HRSG 22)",
      kksPrefix = "22",
      description = "توربین گاز G22، ژنراتور MK و بویلر بازیاب HRSG 22 در بلوک ۲ نیروگاه سیکل ترکیبی سرو چادرملو",
      sampleTags = listOf("22MBA10AM001", "22MBV41AA001", "22MPR10AP001", "22HAD10BB001"),
    ),
    ChadormaluUnitKksRule(
      blockName = "بلوک ۲ • واحد بخار ۲",
      unitCode = "S2",
      kksPrefix = "20",
      description = "توربین بخار S2، کندانسور هوایی ACC و تجهیزات واحد بخار بلوک ۲ با پیش‌شماره استاندارد 20",
      sampleTags = listOf("20MAC10AM001", "20MAD11CT014A", "20MAG10AN001", "20LCB11AP001"),
    ),
  )
