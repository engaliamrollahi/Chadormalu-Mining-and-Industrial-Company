package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.PanoramaHorizontal
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.EquipmentCatalog
import com.example.model.TrainingTreeNode
import com.example.model.TrainingTreeRepository
import com.example.ui.components.GuestLockedSectionGate
import com.example.ui.components.MiniSquareMenuTile
import com.example.ui.components.SubSectionBackBar
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.AppViewModel

private enum class LibraryToolTab(val title: String, val testTag: String) {
  VIEW_3D("نمای سه بعدی کامل (۱۳ سایت)", "library_tab_view3d"),
  BLUEPRINTS_3D("نقشه‌های سه‌بعدی CAD (۱۲ نقشه)", "library_tab_cad3d"),
  EXAM("آزمون و ارزشیابی تخصصی", "library_tab_exam"),
  SEARCH("جستجوی تجهیزات، بارکدخوان و بارکدساز", "library_tab_search"),
  AI_CHAT("دستیار هوش مصنوعی", "library_tab_ai"),
}

@Composable
fun LibraryScreen(
  aiViewModel: AiAssistantViewModel,
  appViewModel: AppViewModel? = null,
  prefs: com.example.data.UserPreferencesState = com.example.data.UserPreferencesState(),
  isGuestLocked: Boolean = false,
  initialNationalCode: String = "",
  initialPhoneNumber: String = "",
  onUnlockAsPersonnel: (nationalCode: String, phoneNumber: String) -> Unit = { _, _ -> },
  onGoToHome: () -> Unit = {},
  onOpenProductionStats: () -> Unit = {},
  onOpenVirtualTour: () -> Unit = {},
  onOpenCompanyNews: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  if (isGuestLocked) {
    GuestLockedSectionGate(
      sectionTitle = "پورتال",
      testTagPrefix = "library",
      initialNationalCode = initialNationalCode,
      initialPhoneNumber = initialPhoneNumber,
      onUnlockAsPersonnel = onUnlockAsPersonnel,
      onGoToHome = onGoToHome,
      modifier = modifier,
    )
    return
  }

  var activeToolName by rememberSaveable { mutableStateOf<String?>(null) }
  val activeTool =
    activeToolName?.let { name -> LibraryToolTab.entries.firstOrNull { it.name == name } }

  var searchSubModeName by rememberSaveable { mutableStateOf(SearchSubMode.CATALOG.name) }
  val searchSubMode =
    SearchSubMode.entries.firstOrNull { it.name == searchSubModeName } ?: SearchSubMode.CATALOG

  var generatorCode by rememberSaveable { mutableStateOf(EquipmentCatalog.items.first().code) }
  var generatorLabel by rememberSaveable { mutableStateOf(EquipmentCatalog.items.first().name) }
  var pendingAiPrompt by rememberSaveable { mutableStateOf<String?>(null) }
  var treePathJoined by rememberSaveable { mutableStateOf("") }
  val treePathIds =
    remember(treePathJoined) {
      if (treePathJoined.isEmpty()) emptyList() else treePathJoined.split("|")
    }

  val resolvedTreePath = resolveTreeNodesByIds(treePathIds)

  BackHandler(enabled = activeTool != null || treePathIds.isNotEmpty()) {
    when {
      activeTool != null -> activeToolName = null
      treePathIds.isNotEmpty() -> treePathJoined = treePathIds.dropLast(1).joinToString("|")
    }
  }

  Box(
    modifier = modifier.fillMaxSize().testTag("library_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    AnimatedContent(
      targetState = activeTool,
      transitionSpec = { fadeIn(tween(120)) togetherWith fadeOut(tween(80)) },
      label = "library_tool_transition",
      modifier = Modifier.widthIn(max = 920.dp).fillMaxSize(),
    ) { currentTool ->
      if (currentTool == null) {
        Column(
          modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (resolvedTreePath.isNotEmpty()) {
            val currentNode = resolvedTreePath.last()
            SubSectionBackBar(
              title = currentNode.title,
              backLabel =
                if (resolvedTreePath.size > 1) "بازگشت به ${resolvedTreePath[resolvedTreePath.lastIndex - 1].title}"
                else "بازگشت به شاخه‌های اصلی درختواره",
              onBackClick = {
                if (treePathIds.isNotEmpty()) treePathJoined = treePathIds.dropLast(1).joinToString("|")
              },
              testTag = "library_tree_back",
            )
          }

          // Equipment Tree directly on the first page of Library with square quick-tool tiles scrolling at top
          TrainingTreeBrowserPane(
            path = resolvedTreePath,
            topHeader = {
              LibraryQuickToolsSquareGrid(
                onOpenView3d = { activeToolName = LibraryToolTab.VIEW_3D.name },
                onOpenBlueprints3d = { activeToolName = LibraryToolTab.BLUEPRINTS_3D.name },
                onOpenVirtualTour = onOpenVirtualTour,
                onOpenProductionStats = onOpenProductionStats,
                onOpenExam = { activeToolName = LibraryToolTab.EXAM.name },
                onOpenSearch = {
                  searchSubModeName = SearchSubMode.CATALOG.name
                  activeToolName = LibraryToolTab.SEARCH.name
                },
                onOpenNews = onOpenCompanyNews,
                onOpenAi = { activeToolName = LibraryToolTab.AI_CHAT.name },
              )
            },
            onSelectNode = { node -> treePathJoined = (treePathIds + node.id).joinToString("|") },
            onJumpToPathIndex = { idx ->
              treePathJoined =
                if (idx < 0) ""
                else treePathIds.take(idx + 1).joinToString("|")
            },
            onGenerateBarcode = { code, label ->
              generatorCode = code
              generatorLabel = label
              searchSubModeName = SearchSubMode.GENERATOR.name
              activeToolName = LibraryToolTab.SEARCH.name
            },
            onAskAi = { node, detail ->
              pendingAiPrompt =
                "درباره تجهیز «${node.title}» با کد چادرملو ${detail.chadormaluCode} و کد زیمنس ${detail.siemensKksCode} توضیح فنی، عملکرد و نکات نگهداری آن را شرح بده."
              activeToolName = LibraryToolTab.AI_CHAT.name
            },
            modifier = Modifier.weight(1f),
          )
        }
      } else {
        Column(
          modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SubSectionBackBar(
            title = currentTool.title,
            backLabel = "بازگشت به درختواره تجهیزات",
            onBackClick = { activeToolName = null },
            testTag = "library_back_to_tree",
          )

          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (currentTool) {
              LibraryToolTab.VIEW_3D -> SiteView3dPane()

              LibraryToolTab.BLUEPRINTS_3D -> Cad3dBlueprintsGalleryPane()

              LibraryToolTab.EXAM ->
                ExamScreen(
                  appViewModel = appViewModel,
                  onAskAi = { prompt ->
                    pendingAiPrompt = prompt
                    activeToolName = LibraryToolTab.AI_CHAT.name
                  },
                )

              LibraryToolTab.SEARCH ->
                EquipmentSearchPane(
                  activeMode = searchSubMode,
                  onModeChange = { searchSubModeName = it.name },
                  generatorCode = generatorCode,
                  onGeneratorCodeChange = { generatorCode = it },
                  generatorLabel = generatorLabel,
                  onGeneratorLabelChange = { generatorLabel = it },
                  onOpenInTrainingTree = { item ->
                    val foundPath = TrainingTreeRepository.findPathByCode(item.code)
                    treePathJoined = foundPath?.joinToString("|") { it.id }.orEmpty()
                    activeToolName = null
                  },
                  onAskAiAboutEquipment = { item ->
                    pendingAiPrompt =
                      "مشخصات فنی، عملکرد و نکات نگهداری تجهیز ${item.name} با کد چادرملو ${item.code} و کد زیمنس ${item.siemensKksCode} در ${item.location} را توضیح بده."
                    activeToolName = LibraryToolTab.AI_CHAT.name
                  },
                  onAskAiAboutRawCode = { rawCode, matchedItem ->
                    pendingAiPrompt =
                      if (matchedItem != null) {
                        "تجهیز ${matchedItem.name} (کد چادرملو ${matchedItem.code} / KKS ${matchedItem.siemensKksCode}) اسکن شد. کاربرد و نکات بازرسی فنی آن چیست؟"
                      } else {
                        "کد بارکد $rawCode مربوط به چه نوع تجهیز یا استانداردی در صنایع معدنی، نیروگاهی یا KKS زیمنس می‌تواند باشد؟"
                      }
                    activeToolName = LibraryToolTab.AI_CHAT.name
                  },
                )

              LibraryToolTab.AI_CHAT ->
                AiAssistantScreen(
                  viewModel = aiViewModel,
                  prefs = prefs,
                  pendingPrompt = pendingAiPrompt,
                  onConsumePendingPrompt = { pendingAiPrompt = null },
                )
            }
          }
        }
      }
    }
  }
}

private fun resolveTreeNodesByIds(ids: List<String>): List<TrainingTreeNode> {
  if (ids.isEmpty()) return emptyList()
  val resolved = mutableListOf<TrainingTreeNode>()
  var candidates = TrainingTreeRepository.roots
  for (id in ids) {
    val node = candidates.firstOrNull { it.id == id } ?: break
    resolved.add(node)
    candidates = node.children
  }
  return resolved
}

@Composable
private fun LibraryQuickToolsSquareGrid(
  onOpenView3d: () -> Unit,
  onOpenBlueprints3d: () -> Unit,
  onOpenVirtualTour: () -> Unit,
  onOpenProductionStats: () -> Unit,
  onOpenExam: () -> Unit,
  onOpenSearch: () -> Unit,
  onOpenNews: () -> Unit,
  onOpenAi: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth().testTag("library_quick_tools_grid"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      MiniSquareMenuTile(
        title = "نمای سه بعدی",
        icon = Icons.Rounded.Public,
        accentColor = androidx.compose.ui.graphics.Color(0xFF0EA5E9),
        testTag = LibraryToolTab.VIEW_3D.testTag,
        onClick = onOpenView3d,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      MiniSquareMenuTile(
        title = "نقشه‌های سه‌بعدی",
        icon = Icons.Rounded.ViewInAr,
        accentColor = androidx.compose.ui.graphics.Color(0xFF10B981),
        testTag = LibraryToolTab.BLUEPRINTS_3D.testTag,
        onClick = onOpenBlueprints3d,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      MiniSquareMenuTile(
        title = "تور مجازی پانوراما",
        icon = Icons.Rounded.PanoramaHorizontal,
        accentColor = androidx.compose.ui.graphics.Color(0xFFF59E0B),
        testTag = "library_tab_virtual_tour",
        onClick = onOpenVirtualTour,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      MiniSquareMenuTile(
        title = "نمودار آمار تولید",
        icon = Icons.Rounded.Assessment,
        accentColor = androidx.compose.ui.graphics.Color(0xFF14B8A6),
        testTag = "library_tab_production_stats",
        onClick = onOpenProductionStats,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      MiniSquareMenuTile(
        title = "آزمون تخصصی",
        icon = Icons.Rounded.Quiz,
        accentColor = androidx.compose.ui.graphics.Color(0xFFF43F5E),
        testTag = LibraryToolTab.EXAM.testTag,
        onClick = onOpenExam,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      MiniSquareMenuTile(
        title = "جستجو و بارکد",
        icon = Icons.Rounded.QrCodeScanner,
        accentColor = androidx.compose.ui.graphics.Color(0xFF3B82F6),
        testTag = LibraryToolTab.SEARCH.testTag,
        onClick = onOpenSearch,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      MiniSquareMenuTile(
        title = "اخبار و اطلاعیه‌ها",
        icon = Icons.Rounded.Campaign,
        accentColor = androidx.compose.ui.graphics.Color(0xFFEA580C),
        testTag = "library_tab_company_news",
        onClick = onOpenNews,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
      MiniSquareMenuTile(
        title = "دستیار هوش مصنوعی",
        icon = Icons.Rounded.AutoAwesome,
        accentColor = androidx.compose.ui.graphics.Color(0xFFA855F7),
        testTag = LibraryToolTab.AI_CHAT.testTag,
        onClick = onOpenAi,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      )
    }
  }
}
