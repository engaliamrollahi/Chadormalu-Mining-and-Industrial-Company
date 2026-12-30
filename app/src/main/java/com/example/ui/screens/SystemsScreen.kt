package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChadormaluSystemPortal
import com.example.model.ChadormaluSystemsRepository
import com.example.model.InsuranceCompany
import com.example.model.SystemPortalCategory
import com.example.ui.components.GuestLockedSectionGate
import com.example.ui.components.PulsingBeacon
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.SubSectionBackBar
import com.example.ui.components.UnitSubSectionTileModel
import com.example.ui.components.UnitSubSectionTilesGrid
import com.example.ui.components.animatedAuroraGlow
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.util.AutofillHelper

private const val KEY_INSURANCE_ENTRY = "welfare_insurance_entry"

private enum class SystemsSubView {
  CATEGORIES,
  PORTALS,
  INSURANCE_COMPANIES,
  INSURANCE_PORTALS,
  BROWSER,
}

@Composable
fun SystemsScreen(
  preferHttpForPortals: Boolean = false,
  onSetPreferHttpForPortals: (Boolean) -> Unit = {},
  isGuestLocked: Boolean = false,
  initialNationalCode: String = "",
  initialPhoneNumber: String = "",
  onUnlockAsPersonnel: (nationalCode: String, phoneNumber: String) -> Unit = { _, _ -> },
  onGoToHome: () -> Unit = {},
  onOpenCompanyNews: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  if (isGuestLocked) {
    GuestLockedSectionGate(
      sectionTitle = "سامانه‌ها",
      testTagPrefix = "systems",
      initialNationalCode = initialNationalCode,
      initialPhoneNumber = initialPhoneNumber,
      onUnlockAsPersonnel = onUnlockAsPersonnel,
      onGoToHome = onGoToHome,
      modifier = modifier,
    )
    return
  }

  var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
  var showInsuranceSection by rememberSaveable { mutableStateOf(false) }
  var selectedInsuranceName by rememberSaveable { mutableStateOf<String?>(null) }
  var selectedPortalId by rememberSaveable { mutableStateOf<String?>(null) }

  val selectedCategory =
    remember(selectedCategoryName) {
      selectedCategoryName?.let { name -> SystemPortalCategory.entries.firstOrNull { it.name == name } }
    }
  val selectedInsurance =
    remember(selectedInsuranceName) {
      selectedInsuranceName?.let { name -> InsuranceCompany.entries.firstOrNull { it.name == name } }
    }
  val activePortal = remember(selectedPortalId) { ChadormaluSystemsRepository.findPortalById(selectedPortalId) }

  val currentView =
    when {
      activePortal != null -> SystemsSubView.BROWSER
      selectedInsurance != null -> SystemsSubView.INSURANCE_PORTALS
      showInsuranceSection -> SystemsSubView.INSURANCE_COMPANIES
      selectedCategory != null -> SystemsSubView.PORTALS
      else -> SystemsSubView.CATEGORIES
    }

  BackHandler(enabled = currentView != SystemsSubView.CATEGORIES) {
    when (currentView) {
      SystemsSubView.BROWSER -> selectedPortalId = null
      SystemsSubView.INSURANCE_PORTALS -> selectedInsuranceName = null
      SystemsSubView.INSURANCE_COMPANIES -> showInsuranceSection = false
      SystemsSubView.PORTALS -> selectedCategoryName = null
      SystemsSubView.CATEGORIES -> Unit
    }
  }

  AnimatedContent(
    targetState = currentView,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "systems_screen_transition",
  ) { view ->
    when (view) {
      SystemsSubView.BROWSER -> {
        val portal = activePortal ?: return@AnimatedContent
        InAppPortalBrowser(
          portal = portal,
          preferHttpForPortals = preferHttpForPortals,
          onSetPreferHttpForPortals = onSetPreferHttpForPortals,
          personnelNationalCode = initialNationalCode,
          personnelPhoneNumber = initialPhoneNumber,
          onCloseBrowser = { selectedPortalId = null },
          modifier = modifier,
        )
      }

      SystemsSubView.INSURANCE_PORTALS -> {
        val company = selectedInsurance ?: InsuranceCompany.MOALLEM
        InsuranceCompanyPortalsList(
          company = company,
          onBack = { selectedInsuranceName = null },
          onSelectPortal = { selectedPortalId = it.id },
          modifier = modifier,
        )
      }

      SystemsSubView.INSURANCE_COMPANIES -> {
        InsuranceCompaniesList(
          onBack = { showInsuranceSection = false },
          onSelectCompany = { selectedInsuranceName = it.name },
          modifier = modifier,
        )
      }

      SystemsSubView.PORTALS -> {
        val category = selectedCategory ?: SystemPortalCategory.WELFARE
        SystemsCategoryPortalsList(
          category = category,
          onBack = { selectedCategoryName = null },
          onSelectPortal = { selectedPortalId = it.id },
          onOpenInsurance = { showInsuranceSection = true },
          modifier = modifier,
        )
      }

      SystemsSubView.CATEGORIES -> {
        SystemsCategoryHub(
          onSelectCategory = { selectedCategoryName = it.name },
          onOpenCompanyNews = onOpenCompanyNews,
          modifier = modifier,
        )
      }
    }
  }
}

@Composable
private fun SystemsCategoryHub(
  onSelectCategory: (SystemPortalCategory) -> Unit,
  onOpenCompanyNews: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  val is3d = visual.tiles3dEnabled && visual.graphicsQuality != com.example.data.GraphicsQuality.LOW
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val newsBorder = visual.resolvedCardBorder(ChadormaluAmber)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val mutedInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)

  val categoryTiles =
    remember {
      SystemPortalCategory.entries.map { category ->
        UnitSubSectionTileModel(
          key = category.name,
          title = category.title,
          subtitle = category.subtitle,
          summary = category.summary,
          badgeText = category.badgeText,
          imageRes = category.imageRes,
          icon = category.icon,
          accentColor = category.accentColor,
          testTag = category.testTag,
        )
      }
    }

  Box(
    modifier = modifier.fillMaxSize().testTag("systems_list_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 900.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      StaggeredEntrance(index = 0) {
        Surface(
          shape = RoundedCornerShape(visual.cornerRadius),
          color = cardBg,
          border = BorderStroke(if (is3d) 1.2.dp else 1.dp, newsBorder),
          shadowElevation = if (is3d && !visual.batterySaver) 4.dp else 1.5.dp,
          modifier =
            Modifier
              .fillMaxWidth()
              .clickable(onClick = onOpenCompanyNews)
              .testTag("systems_open_company_news_card"),
        ) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .background(
                  androidx.compose.ui.graphics.Brush.horizontalGradient(
                    listOf(
                      ChadormaluAmber.copy(alpha = if (visual.isDarkTheme) 0.14f else 0.08f),
                      androidx.compose.ui.graphics.Color.Transparent,
                    ),
                  ),
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = androidx.compose.ui.graphics.Color.Transparent,
              shadowElevation = 3.dp,
              modifier = Modifier.size(46.dp),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier
                    .fillMaxSize()
                    .background(
                      androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(androidx.compose.ui.graphics.Color(0xFFF59E0B), androidx.compose.ui.graphics.Color(0xFFEA580C)),
                      ),
                    ),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Campaign,
                  contentDescription = null,
                  tint = androidx.compose.ui.graphics.Color.White,
                  modifier = Modifier.size(23.dp),
                )
              }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "آخرین اخبار و اطلاعیه‌های چادرملو",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = titleInk,
              )
              Text(
                text = "دریافت آنلاین اطلاعیه‌های شرکت و لینک‌های رسمی کدال و بورس",
                style = MaterialTheme.typography.bodySmall,
                color = mutedInk,
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
              contentDescription = "مشاهده اخبار",
              tint = ChadormaluAmber,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }

      StaggeredEntrance(index = 1) {
        UnitSubSectionTilesGrid(
          unitTitle = "سامانه‌ها",
          tiles = categoryTiles,
          showHeader = false,
          onSelectTile = { tile ->
            SystemPortalCategory.entries.firstOrNull { it.name == tile.key }?.let(onSelectCategory)
          },
        )
      }
    }
  }
}

@Composable
private fun SystemsCategoryPortalsList(
  category: SystemPortalCategory,
  onBack: () -> Unit,
  onSelectPortal: (ChadormaluSystemPortal) -> Unit,
  onOpenInsurance: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val portals = remember(category) { ChadormaluSystemsRepository.portalsForCategory(category) }
  val portalTiles =
    remember(category) {
      buildList {
        portals.forEach { portal ->
          add(
            UnitSubSectionTileModel(
              key = portal.id,
              title = portal.title,
              subtitle = portal.subtitle,
              summary = portal.description,
              badgeText = portal.domainLabel,
              imageRes = portal.imageRes,
              icon = portal.icon,
              accentColor = portal.accentColor,
              testTag = "system_portal_card_${portal.id}",
            ),
          )
        }
        if (category == SystemPortalCategory.WELFARE) {
          add(
            UnitSubSectionTileModel(
              key = KEY_INSURANCE_ENTRY,
              title = "بیمه",
              subtitle = "بیمه معلم و بیمه البرز (صفحه اصلی و پورتال)",
              summary = "دسترسی یکپارچه به سامانه‌های درمانی بیمه معلم و بیمه البرز ویژه همکاران و خانواده چادرملو",
              badgeText = "معلم و البرز",
              imageRes = R.drawable.img_system_tachad,
              icon = Icons.Rounded.HealthAndSafety,
              accentColor = EmeraldEco,
              testTag = "system_portal_card_insurance",
            ),
          )
        }
      }
    }

  Box(
    modifier = modifier.fillMaxSize().testTag("systems_category_portals_${category.name.lowercase()}"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 900.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      SubSectionBackBar(
        title = category.title,
        backLabel = "بازگشت به دو بخش رفاهی و سازمانی",
        onBackClick = onBack,
        testTag = "systems_back_to_categories",
      )

      UnitSubSectionTilesGrid(
        unitTitle = category.title,
        tiles = portalTiles,
        headerTitle = category.title,
        headerSubtitle = category.subtitle,
        onSelectTile = { tile ->
          if (tile.key == KEY_INSURANCE_ENTRY) {
            onOpenInsurance()
          } else {
            portals.firstOrNull { it.id == tile.key }?.let(onSelectPortal)
          }
        },
      )
    }
  }
}

@Composable
private fun InsuranceCompaniesList(
  onBack: () -> Unit,
  onSelectCompany: (InsuranceCompany) -> Unit,
  modifier: Modifier = Modifier,
) {
  val companyTiles =
    remember {
      InsuranceCompany.entries.map { company ->
        UnitSubSectionTileModel(
          key = company.name,
          title = company.title,
          subtitle = company.subtitle,
          summary = company.summary,
          badgeText = company.badgeText,
          imageRes = company.imageRes,
          icon = company.icon,
          accentColor = company.accentColor,
          testTag = company.testTag,
        )
      }
    }

  Box(
    modifier = modifier.fillMaxSize().testTag("systems_insurance_companies"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 900.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      SubSectionBackBar(
        title = "بیمه (بخش رفاهی)",
        backLabel = "بازگشت به سامانه‌های رفاهی",
        onBackClick = onBack,
        testTag = "insurance_back_to_welfare",
      )

      UnitSubSectionTilesGrid(
        unitTitle = "بیمه",
        tiles = companyTiles,
        headerTitle = "بخش‌های بیمه چادرملو",
        headerSubtitle = "بیمه معلم یا بیمه البرز را برای مشاهده صفحه اصلی و پورتال انتخاب کنید",
        onSelectTile = { tile ->
          InsuranceCompany.entries.firstOrNull { it.name == tile.key }?.let(onSelectCompany)
        },
      )
    }
  }
}

@Composable
private fun InsuranceCompanyPortalsList(
  company: InsuranceCompany,
  onBack: () -> Unit,
  onSelectPortal: (ChadormaluSystemPortal) -> Unit,
  modifier: Modifier = Modifier,
) {
  val portals = remember(company) { ChadormaluSystemsRepository.portalsForInsurance(company) }
  val portalTiles =
    remember(company) {
      portals.map { portal ->
        UnitSubSectionTileModel(
          key = portal.id,
          title = portal.title,
          subtitle = portal.subtitle,
          summary = portal.description,
          badgeText = portal.domainLabel,
          imageRes = portal.imageRes,
          icon = portal.icon,
          accentColor = portal.accentColor,
          testTag = "system_portal_card_${portal.id}",
        )
      }
    }

  Box(
    modifier = modifier.fillMaxSize().testTag("systems_insurance_portals_${company.name.lowercase()}"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 900.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      SubSectionBackBar(
        title = company.title,
        backLabel = "بازگشت به بخش بیمه (معلم و البرز)",
        onBackClick = onBack,
        testTag = "insurance_back_to_companies",
      )

      UnitSubSectionTilesGrid(
        unitTitle = company.title,
        tiles = portalTiles,
        headerTitle = company.title,
        headerSubtitle = company.subtitle,
        onSelectTile = { tile ->
          portals.firstOrNull { it.id == tile.key }?.let(onSelectPortal)
        },
      )
    }
  }
}
