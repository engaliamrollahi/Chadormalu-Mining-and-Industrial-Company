package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SiteView3dCategory
import com.example.model.SiteView3dEntry
import com.example.model.SiteView3dRepository
import com.example.ui.components.SiteView3dAerialRenderViewer
import com.example.ui.components.SiteView3dInteractiveOrbitView
import com.example.ui.components.SiteView3dLiveSatelliteView
import com.example.ui.components.SubSectionBackBar
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import java.util.Locale

private enum class View3dMode(val labelFa: String, val testTag: String) {
  SATELLITE_LIVE("ماهواره زنده", "view3d_mode_satellite"),
  AERIAL_RENDER("رندر ۳بعدی (۸×)", "view3d_mode_aerial"),
  ORBIT_3D("مدار ۳بعدی زنده", "view3d_mode_earth"),
}

@Composable
fun SiteView3dPane(
  modifier: Modifier = Modifier,
) {
  var selectedSiteId by rememberSaveable { mutableStateOf<String?>(null) }
  var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
  val selectedSite = selectedSiteId?.let { SiteView3dRepository.findById(it) }

  BackHandler(enabled = selectedSite != null) {
    selectedSiteId = null
  }

  if (selectedSite == null) {
    SiteView3dGallery(
      selectedCategoryName = selectedCategoryName,
      onSelectCategory = { selectedCategoryName = it },
      onSelectSite = { selectedSiteId = it.id },
      modifier = modifier,
    )
  } else {
    SiteView3dDetail(
      site = selectedSite,
      onBack = { selectedSiteId = null },
      modifier = modifier,
    )
  }
}

@Composable
private fun SiteView3dGallery(
  selectedCategoryName: String?,
  onSelectCategory: (String?) -> Unit,
  onSelectSite: (SiteView3dEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeCategory =
    selectedCategoryName?.let { name -> SiteView3dCategory.entries.firstOrNull { it.name == name } }
  val filteredSites =
    remember(activeCategory) {
      if (activeCategory == null) SiteView3dRepository.allSites
      else SiteView3dRepository.allSites.filter { it.category == activeCategory }
    }

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).testTag("view3d_gallery"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0xFF0E2238),
      border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.4f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = IndustrialCyan.copy(alpha = 0.18f),
          modifier = Modifier.size(44.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Public, contentDescription = null, tint = IndustrialCyan, modifier = Modifier.size(24.dp))
          }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "نمای سه‌بعدی کامل مجتمع‌های چادرملو (۱۳ سایت)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          Text(
            text = "ماهواره زنده گوگل‌مپ (z=21)، مدار ۳بعدی با شیب و چرخش ۳۶۰° و رندر هوایی سه‌بعدی با زوم ۸×",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFCBD5E1),
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val allCount = SiteView3dRepository.allSites.size
      CategoryFilterPill(
        label = "همه ($allCount)",
        selected = activeCategory == null,
        accent = IndustrialCyan,
        testTag = "view3d_filter_all",
        onClick = { onSelectCategory(null) },
      )
      SiteView3dCategory.entries.forEach { cat ->
        val count = SiteView3dRepository.allSites.count { it.category == cat }
        CategoryFilterPill(
          label = "${cat.shortTitleFa} ($count)",
          selected = activeCategory == cat,
          accent = cat.accentColor,
          testTag = "view3d_filter_${cat.name}",
          onClick = { onSelectCategory(cat.name) },
        )
      }
    }

    filteredSites.chunked(2).forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rowItems.forEach { site ->
          SiteView3dGridCard(
            site = site,
            onClick = { onSelectSite(site) },
            modifier = Modifier.weight(1f),
          )
        }
        if (rowItems.size == 1) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
  }
}

@Composable
private fun CategoryFilterPill(
  label: String,
  selected: Boolean,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(50),
    color = if (selected) accent.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border = BorderStroke(1.dp, if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
    modifier = Modifier.minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
    )
  }
}

@Composable
private fun SiteView3dGridCard(
  site: SiteView3dEntry,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = Color(0xFF0E2034),
    border = BorderStroke(1.dp, site.accentColor.copy(alpha = 0.38f)),
    shadowElevation = 3.dp,
    modifier = modifier.testTag("view3d_card_${site.id}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier.fillMaxWidth().aspectRatio(1.45f).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
      ) {
        Image(
          painter = painterResource(id = site.aerialRenderRes),
          contentDescription = site.titleFa,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color.Transparent, Color(0xCC0A1626)),
                  startY = 80f,
                ),
              ),
        )
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = site.accentColor.copy(alpha = 0.9f),
          modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
        ) {
          Text(
            text = site.badgeText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF09131F),
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
        if (site.isExactSatelliteRender) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF065F46).copy(alpha = 0.92f),
            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(10.dp))
              Text("دقیق", style = MaterialTheme.typography.labelSmall, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
        Row(
          modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 7.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Icon(Icons.Rounded.ZoomIn, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(12.dp))
          Text(
            text = "۳D • زوم بالا",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFE0F2FE),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = site.titleFa,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            String.format(
              Locale.US,
              "%.4f°N, %.4f°E",
              site.mapPin.latitude,
              site.mapPin.longitude,
            ),
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF93C5FD),
          fontSize = 10.sp,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun SiteView3dDetail(
  site: SiteView3dEntry,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var activeModeName by rememberSaveable(site.id) { mutableStateOf(View3dMode.SATELLITE_LIVE.name) }
  val activeMode = View3dMode.entries.firstOrNull { it.name == activeModeName } ?: View3dMode.SATELLITE_LIVE

  var tileMode by rememberSaveable(site.id) { mutableStateOf("google_hybrid") }
  var tilt3d by rememberSaveable(site.id) { mutableStateOf(false) }
  var selectedHotspot by rememberSaveable(site.id) { mutableIntStateOf(site.hotspots.firstOrNull()?.number ?: 1) }

  val coordsText =
    remember(site.id) {
      String.format(Locale.US, "%.6f, %.6f", site.mapPin.latitude, site.mapPin.longitude)
    }

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).testTag("view3d_detail"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    SubSectionBackBar(
      title = site.titleFa,
      backLabel = "بازگشت به فهرست نمای سه‌بعدی",
      onBackClick = onBack,
      testTag = "view3d_back_to_gallery",
    )

    // Header + GPS Card
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color(0xFF0E2034),
      border = BorderStroke(1.dp, site.accentColor.copy(alpha = 0.42f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = site.accentColor, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(site.subtitleFa, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
          Text(
            text = "مختصات GPS: $coordsText • ${site.mapPin.addressFa}",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF7DD3FC),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        IconButton(
          onClick = {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cb?.setPrimaryClip(ClipData.newPlainText("GPS", coordsText))
            Toast.makeText(context, "مختصات کپی شد: $coordsText", Toast.LENGTH_SHORT).show()
          },
          modifier = Modifier.testTag("view3d_copy_coords_btn"),
        ) {
          Icon(Icons.Rounded.ContentCopy, contentDescription = "کپی مختصات", tint = Color(0xFFCBD5E1), modifier = Modifier.size(18.dp))
        }
      }
    }

    // 3-Mode Switcher
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      View3dMode.entries.forEach { mode ->
        val selected = mode == activeMode
        val icon =
          when (mode) {
            View3dMode.SATELLITE_LIVE -> Icons.Rounded.SatelliteAlt
            View3dMode.AERIAL_RENDER -> Icons.Rounded.ViewInAr
            View3dMode.ORBIT_3D -> Icons.Rounded.Public
          }
        Surface(
          onClick = { activeModeName = mode.name },
          shape = RoundedCornerShape(12.dp),
          color = if (selected) site.accentColor.copy(alpha = 0.25f) else Color(0xFF10243A),
          border = BorderStroke(1.2.dp, if (selected) site.accentColor else Color(0xFF284664)),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag(mode.testTag),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(icon, contentDescription = null, tint = if (selected) site.accentColor else Color(0xFF94A3B8), modifier = Modifier.size(17.dp))
            Text(
              text = mode.labelFa,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              color = if (selected) Color.White else Color(0xFFCBD5E1),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              fontSize = 10.sp,
            )
          }
        }
      }
    }

    when (activeMode) {
      View3dMode.SATELLITE_LIVE -> {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          listOf(
            "google_hybrid" to "ترکیبی گوگل",
            "google_sat" to "ماهواره گوگل",
            "esri" to "Esri پشتیبان",
          ).forEach { (id, label) ->
            val active = tileMode == id
            Surface(
              onClick = { tileMode = id },
              shape = RoundedCornerShape(10.dp),
              color = if (active) IndustrialCyan.copy(alpha = 0.24f) else Color(0xFF11263D),
              border = BorderStroke(1.dp, if (active) IndustrialCyan else Color(0xFF284664)),
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Rounded.Layers, contentDescription = null, tint = if (active) IndustrialCyan else Color(0xFF94A3B8), modifier = Modifier.size(14.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
              }
            }
          }
          Surface(
            onClick = { tilt3d = !tilt3d },
            shape = RoundedCornerShape(10.dp),
            color = if (tilt3d) ChadormaluAmber.copy(alpha = 0.26f) else Color(0xFF11263D),
            border = BorderStroke(1.dp, if (tilt3d) ChadormaluAmber else Color(0xFF284664)),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("view3d_tilt_toggle"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Rounded.ViewInAr, contentDescription = null, tint = if (tilt3d) ChadormaluAmber else Color(0xFF94A3B8), modifier = Modifier.size(14.dp))
              Text("زاویه مایل ۳بعدی", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = if (tilt3d) FontWeight.Bold else FontWeight.Normal)
            }
          }
        }

        SiteView3dLiveSatelliteView(
          site = site,
          tileMode = tileMode,
          tilt3d = tilt3d,
          onToggleTilt3d = { tilt3d = !tilt3d },
          modifier = Modifier.height(340.dp),
        )

        // Honest note about center marker accuracy
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFF10243A),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(15.dp))
            Text(
              text = "نقطه نارنجی مرکز ثبت‌شده سایت است؛ برای جلوگیری از خطای مکان‌یابی روی تجهیزات، نشانگرهای تخمینی حذف شده‌اند.",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFCBD5E1),
            )
          }
        }
      }

      View3dMode.AERIAL_RENDER -> {
        SiteView3dAerialRenderViewer(
          site = site,
          selectedHotspotNumber = selectedHotspot,
          onSelectHotspot = { selectedHotspot = it },
        )
      }

      View3dMode.ORBIT_3D -> {
        SiteView3dInteractiveOrbitView(site = site)
      }
    }

    // External Launch Buttons (Short clean labels — zero truncation!)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Button(
        onClick = { openExternalUrl(context, site.googleEarth3dUrl, "Google Earth") },
        colors = ButtonDefaults.buttonColors(containerColor = IndustrialCyan, contentColor = Color(0xFF071522)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("view3d_open_earth_btn"),
      ) {
        Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(5.dp))
        Text("Google Earth", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
      }
      OutlinedButton(
        onClick = { openExternalUrl(context, site.googleMapsSatelliteUrl, "Google Maps") },
        border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("view3d_open_maps_btn"),
      ) {
        Icon(Icons.Rounded.Map, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(5.dp))
        Text("Google Maps", color = EmeraldEco, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
        Spacer(Modifier.width(3.dp))
        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(13.dp))
      }
    }

    // Honest Landmarks / Technical Zones List
    Text(
      text =
        if (site.isExactSatelliteRender && activeMode == View3dMode.AERIAL_RENDER)
          "نشانه‌های واقعی روی رندر سه‌بعدی (${site.hotspots.size})"
        else "بخش‌های اصلی سایت (${site.hotspots.size})",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      color = Color.White,
      modifier = Modifier.padding(top = 4.dp),
    )

    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
      site.hotspots.forEach { h ->
        val isSelected = site.isExactSatelliteRender && activeMode == View3dMode.AERIAL_RENDER && h.number == selectedHotspot
        Surface(
          onClick = {
            selectedHotspot = h.number
            if (site.isExactSatelliteRender && activeMode != View3dMode.AERIAL_RENDER) {
              activeModeName = View3dMode.AERIAL_RENDER.name
            }
          },
          shape = RoundedCornerShape(14.dp),
          color = if (isSelected) site.accentColor.copy(alpha = 0.18f) else Color(0xFF0E2034),
          border = BorderStroke(1.dp, if (isSelected) site.accentColor else Color(0xFF233D58)),
          modifier = Modifier.fillMaxWidth().testTag("view3d_hotspot_${h.number}"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.size(28.dp)
                  .clip(CircleShape)
                  .background(if (isSelected) site.accentColor else Color(0xFF1A3450))
                  .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape),
            ) {
              Text(
                text = h.number.toString(),
                color = if (isSelected) Color(0xFF09131F) else Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(h.labelFa, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
              Text(h.detail, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))
  }
}

private fun openExternalUrl(context: Context, url: String, appLabel: String) {
  try {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
  } catch (_: Exception) {
    Toast.makeText(context, "برنامه $appLabel یا مرورگر در دسترس نیست", Toast.LENGTH_SHORT).show()
  }
}
