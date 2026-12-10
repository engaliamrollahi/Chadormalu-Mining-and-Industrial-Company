package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.screens.DrawableBannerImage

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.style.TextOverflow
import com.example.data.IndGalleryRepository

data class ContextualStoryPhoto(
  @DrawableRes val imageRes: Int,
  val caption: String,
  val badge: String,
  val remoteUrl: String? = null,
)

@Composable
fun InlineStoryPhotoBanner(
  photo: ContextualStoryPhoto,
  accentColor: Color,
  modifier: Modifier = Modifier,
  liveUrlOverride: String? = null,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth().height(126.dp),
  ) {
    Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp))) {
      DrawableBannerImage(
        imageRes = photo.imageRes,
        contentDescription = photo.caption,
        contentScale = ContentScale.Crop,
        remoteUrl = liveUrlOverride ?: photo.remoteUrl,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(
                  Color.Black.copy(alpha = 0.08f),
                  Color.Black.copy(alpha = 0.25f),
                  Color.Black.copy(alpha = 0.80f),
                ),
              ),
            ),
      )
      Surface(
        shape = RoundedCornerShape(50),
        color = accentColor.copy(alpha = 0.88f),
        modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.PhotoCamera,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(12.dp),
          )
          Text(
            text = photo.badge,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
        }
      }
      Text(
        text = photo.caption,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = Color.White,
        modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 12.dp, vertical = 8.dp),
      )
    }
  }
}

@Composable
fun LiveGalleryUnitSectionStrip(
  unitId: String,
  accentColor: Color,
  @DrawableRes fallbackImageRes: Int,
  modifier: Modifier = Modifier,
) {
  val galleryState by IndGalleryRepository.state.collectAsState()
  val matchedPhotos =
    remember(unitId, galleryState.photos) {
      IndGalleryRepository.findPhotosForUnit(unitId, galleryState.photos)
    }
  if (matchedPhotos.isEmpty()) return

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "تصاویر همگام‌سازی‌شده از گالری ind.chadormalu.ir (${matchedPhotos.size})",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(matchedPhotos, key = { it.imageUrl }) { photo ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
            modifier = Modifier.width(210.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              DrawableBannerImage(
                imageRes = fallbackImageRes,
                contentDescription = photo.title,
                contentScale = ContentScale.Crop,
                remoteUrl = photo.imageUrl,
                modifier = Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(10.dp)),
              )
              Text(
                text = photo.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

fun unitOverviewStoryPhoto(
  unitId: String,
  @DrawableRes fallback: Int,
): ContextualStoryPhoto =
  when (unitId) {
    "combined_cycle" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
        caption = "توربین‌های گاز زیمنس V94.2 و مسیر احتراق نیروگاه ۴۹۲ مگاواتی سرو",
        badge = "سیکل برایتون",
      )
    "solar_omid" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_eq_solar_tracker_1796577653098,
        caption = "آرایه‌های ۲۸٬۶۸۴ پنلی و موتور ترکر تک‌محوره DEGER در سایت ۳۰ هکتاری امید",
        badge = "نیروگاه امید",
      )
    "solar_parto" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_solar_parto,
        caption = "نیروگاه فتوولتائیک ثابت پرتو چادرملو با طراحی بهینه اقلیم اردکان",
        badge = "سایت پرتو",
      )
    "solar_bahabad" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_solar_bahabad,
        caption = "مجموعه پنل‌های خورشیدی نیروگاه بهاباد در شرق استان یزد",
        badge = "سایت بهاباد",
      )
    "solar_khezrabad" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_solar_khezrabad,
        caption = "نیروگاه خورشیدی ۱۰۰ مگاواتی خضرآباد در مدار تولید انرژی پاک",
        badge = "۱۰۰ مگاوات خضرآباد",
      )
    "mining" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_eq_mining_mill_1796577613351,
        caption = "خط خردایش اولیه، سنگ‌شکن ژیراتوری و آسیاب‌های SAG/Ball مجتمع معدنی",
        badge = "تجهیزات معدن",
      )
    "pelletizing" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_eq_pellet_dri_1796577655034,
        caption = "دیسک‌های گندله‌سازی، کوره پخت و واحد احیای مستقیم مگامدول اردکان",
        badge = "گندله و DRI",
      )
    "steelmaking", "company_arfa" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_steel_plant,
        caption = "کوره قوس الکتریکی (EAF)، تصفیه ثانویه LF و ریخته‌گری مداوم بیلت",
        badge = "فولادسازی",
      )
    "company_ghadir" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_ghadir_dri,
        caption = "واحد تولید آهن اسفنجی غدیر ایرانیان با فرآیند میدرکس",
        badge = "غدیر ایرانیان",
      )
    "company_arfa_substation" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_arfa_substation,
        caption = "کلیدخانه ۲۳۰ کیلوولت و ترانسفورماتورهای قدرت پست ارفع",
        badge = "پست ۲۳۰kV",
      )
    else ->
      ContextualStoryPhoto(
        imageRes = fallback,
        caption = "نمای میدانی واحد عملیاتی مجتمع معدنی و صنعتی چادرملو",
        badge = "نمای واحد",
      )
  }

fun unitProcessStageDividerPhoto(
  unitId: String,
  afterStageIndex: Int,
  @DrawableRes fallback: Int,
): ContextualStoryPhoto? =
  when (unitId) {
    "combined_cycle" ->
      when (afterStageIndex) {
        1 ->
          ContextualStoryPhoto(
            imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
            caption = "گام ۱ تا ۳: جکینگ، ترنینگ‌گیر، جرقه‌زنی، Blow-Off و تنظیم IGV و Premix",
            badge = "توربین گاز",
          )
        3 ->
          ContextualStoryPhoto(
            imageRes = R.drawable.img_eq_steam_acc_1796577654268,
            caption = "گام ۴ و ۵: بویلرهای بازیاب HRSG، توربین بخار ۱۶۰ MW و کندانسور هوایی ACC",
            badge = "سیکل بخار و پست",
          )
        else -> null
      }
    "solar_omid" ->
      when (afterStageIndex) {
        1 ->
          ContextualStoryPhoto(
            imageRes = R.drawable.img_eq_accb_combiner_1796577654071,
            caption = "تجمیع استرینگ‌ها در ۵۰ تابلو کمباینر ACCB و مبدل‌های KACO 60TL3",
            badge = "مسیر DC به AC",
          )
        3 ->
          ContextualStoryPhoto(
            imageRes = R.drawable.img_eq_substation_tx_1796577611826,
            caption = "افزایش ولتاژ در پست‌های ۲۵۰۰kVA و تحویل توان به شبکه ۲۰kV",
            badge = "پست و اتصال شبکه",
          )
        else -> null
      }
    "mining" ->
      when (afterStageIndex) {
        1 ->
          ContextualStoryPhoto(
            imageRes = R.drawable.img_mining_complex,
            caption = "پله‌های استخراج، بارگیری و حمل به سنگ‌شکن ژیراتوری ساغند",
            badge = "استخراج معدن",
          )
        else -> null
      }
    "pelletizing" ->
      when (afterStageIndex) {
        1 ->
          ContextualStoryPhoto(
            imageRes = R.drawable.img_eq_pellet_dri_1796577655034,
            caption = "تبدیل کنسانتره به گندله پخته و احیای مستقیم آهن اسفنجی",
            badge = "زنجیره فرآیند",
          )
        else -> null
      }
    else ->
      if (afterStageIndex == 1) {
        ContextualStoryPhoto(
          imageRes = fallback,
          caption = "توالی مهندسی بهره‌برداری و کنترل فرآیند در مجتمع چادرملو",
          badge = "فرآیند تولید",
        )
      } else {
        null
      }
  }

fun unitOperationalNotePhoto(
  unitId: String,
  afterNoteIndex: Int,
  @DrawableRes fallback: Int,
): ContextualStoryPhoto? =
  when (unitId) {
    "combined_cycle" ->
      when (afterNoteIndex) {
        1 ->
          ContextualStoryPhoto(
            imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
            caption = "روغن‌کاری، خلأ تانک (-15 mbar)، جکینگ و Cool-Down ۲۴ ساعته روتور",
            badge = "نکات مکانیک و روغن",
          )
        3 ->
          ContextualStoryPhoto(
            imageRes = R.drawable.img_eq_steam_acc_1796577654268,
            caption = "سوخت گازوئیل خط برگشت، شستشوی کمپرسور، Humming و راندمان HRSG/ACC",
            badge = "نکات احتراق و بخار",
          )
        else -> null
      }
    "solar_omid" ->
      when (afterNoteIndex) {
        1 ->
          ContextualStoryPhoto(
            imageRes = R.drawable.img_eq_solar_inverter_1796577611695,
            caption = "سرویس دوره‌ای اینورترها، ایمنی آرک DC و پایش فیبر نوری RTU",
            badge = "ایمنی و سرویس",
          )
        3 ->
          ContextualStoryPhoto(
            imageRes = R.drawable.img_eq_solar_wash_1796577611245,
            caption = "شستشوی سولارواش، حسگرهای باد/برف و دستورالعمل طوفان",
            badge = "شستشو و هواشناسی",
          )
        else -> null
      }
    else ->
      if (afterNoteIndex == 1) {
        ContextualStoryPhoto(
          imageRes = fallback,
          caption = "رعایت دستورالعمل‌های ایمنی، نگهداری پیش‌گویانه و بهره‌برداری استاندارد",
          badge = "ایمنی بهره‌برداری",
        )
      } else {
        null
      }
  }

fun unitSubsystemStoryPhotos(
  unitId: String,
  tabTitle: String,
  @DrawableRes fallback: Int,
): Pair<ContextualStoryPhoto, ContextualStoryPhoto?> {
  val lower = tabTitle.lowercase()
  return when {
    lower.contains("کابل dc") || lower.contains("پنل") ->
      ContextualStoryPhoto(
        imageRes =
          when (unitId) {
            "solar_parto" -> R.drawable.img_solar_parto
            "solar_bahabad" -> R.drawable.img_solar_bahabad
            "solar_khezrabad" -> R.drawable.img_solar_khezrabad
            else -> R.drawable.img_solar_power_plant
          },
        caption = "آرایه پنل‌های مونوکریستال Half-Cell و مسیر کابل‌کشی دو جفت ۸تایی HIS Solar",
        badge = "آرایه PV و کابل DC",
      ) to
        ContextualStoryPhoto(
          imageRes = R.drawable.img_eq_solar_inverter_1796577611695,
          caption = "ورودی ۶۷۰–۱۱۰۰V DC استرینگ‌ها با فیوز فشنگی قطب مثبت به اینورترهای KACO 60.0TL3",
          badge = "ورودی اینورتر DC",
        )

    lower.contains("اینورتر") || lower.contains("کمباینر") || lower.contains("accb") ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_eq_solar_inverter_1796577611695,
        caption = "تبدیل ۶۷۰V DC به ۴۰۰V سه‌فاز در ۲۰۲ اینورتر KACO با راندمان ۹۸.۵٪",
        badge = "اینورتر قدرت",
      ) to
        ContextualStoryPhoto(
          imageRes = R.drawable.img_eq_accb_combiner_1796577654071,
          caption = "تجمیع ۴ اینورتر در هر کمباینرباکس ACCB با حفاظت MCCB و فیوز ۱۰A ترکر",
          badge = "تابلو ACCB",
        )

    lower.contains("ترکر") || lower.contains("ردیاب") || lower.contains("سنسور") ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_eq_solar_tracker_1796577653098,
        caption = "موتور و گیربکس تک‌محوره DEGER EKS1 با دامنه حرکت ۰ تا ۱۰۵ درجه و ایمنی ۵۵°",
        badge = "ترکر تک‌محوره",
      ) to
        ContextualStoryPhoto(
          imageRes = R.drawable.img_eq_weather_station_1796577653773,
          caption = "سنسور نور MLD، ایستگاه متئو Lufft و بادسنج D100 متصل به کمد IPC",
          badge = "حسگر و هواشناسی",
        )

    lower.contains("توربین گاز") || lower.contains("کمپرسور") || lower.contains("سوخت") ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
        caption = "توربین گاز زیمنس SGT5-2000E (V94.2)، سیستم روغن ۱۳٬۵۰۰L و اسکید سوخت دوگانه",
        badge = "توربین گاز V94.2",
      ) to
        ContextualStoryPhoto(
          imageRes = R.drawable.img_combined_cycle_plant,
          caption = "کمپرسور ۱۶ طبقه با Blow-Off، محفظه احتراق هیبرید Premix و خط اگزوز ۵۴۱°C",
          badge = "سیکل ترکیبی سرو",
        )

    lower.contains("بویلر") || lower.contains("بخار") || lower.contains("کندانسور") || lower.contains("acc") ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_eq_steam_acc_1796577654268,
        caption = "بویلر بازیاب دوفشاره HRSG، توربین بخار ۱۶۰ MW و سازه A-Frame کندانسور هوایی ACC",
        badge = "بخش بخار و ACC",
      ) to
        ContextualStoryPhoto(
          imageRes = R.drawable.img_eq_substation_tx_1796577611826,
          caption = "پمپ تغذیه BFWP ۶.۶kV و ترانسفورماتور قدرت GSU کلیدخانه ۴۰۰kV",
          badge = "تجهیزات جانبی و برق",
        )

    lower.contains("پست") || lower.contains("ترانس") || lower.contains("برق") ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_eq_substation_tx_1796577611826,
        caption = "پست فوق‌توزیع، ترانس‌های قدرت OLTC و رله‌های حفاظتی دیجیتال و بوخهلتز",
        badge = "پست فشار قوی",
      ) to
        ContextualStoryPhoto(
          imageRes = R.drawable.img_arfa_substation,
          caption = "کلیدخانه گازی SF6 و سامانه جبران توان راکتیو برای پایداری شبکه صنعتی",
          badge = "کلیدخانه و حفاظت",
        )

    unitId == "mining" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_eq_mining_mill_1796577613351,
        caption = "سنگ‌شکن ژیراتوری ۶۰×۸۹، آسیاب‌های SAG/Ball و سپراتورهای مغناطیسی معدن",
        badge = "خردایش و تغلیظ",
      ) to
        ContextualStoryPhoto(
          imageRes = R.drawable.img_mining_complex,
          caption = "استخراج پله‌ای معدن ساغند و بازچرخانی آب مدار بسته در تیکنرها",
          badge = "معدن روباز",
        )

    unitId == "pelletizing" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_eq_pellet_dri_1796577655034,
        caption = "دیسک گندله‌ساز ۳.۴ میلیون تنی و رآکتور مگامدول احیای مستقیم ۱.۵۵ میلیون تنی",
        badge = "گندله و DRI",
      ) to
        ContextualStoryPhoto(
          imageRes = R.drawable.img_ghadir_dri,
          caption = "تولید آهن اسفنجی با فلزشدگی ۹۲ تا ۹۶ درصد در فرآیند گازمحور MIDREX",
          badge = "احیای مستقیم",
        )

    unitId == "steelmaking" || unitId == "company_arfa" ->
      ContextualStoryPhoto(
        imageRes = R.drawable.img_steel_plant,
        caption = "کوره قوس الکتریکی UHP با شارژ پیوسته DRI و ریخته‌گری مداوم CCM",
        badge = "فولادسازی",
      ) to
        ContextualStoryPhoto(
          imageRes = R.drawable.img_arfa_steel,
          caption = "ترانس ۹۰–۱۵۰ MVA دارای تپ‌چنجر ۳۳ پله‌ای و سیستم غبارگیر پالس‌جت",
          badge = "ذوب و پالایش",
        )

    else ->
      ContextualStoryPhoto(
        imageRes = fallback,
        caption = "مشخصات مهندسی و پارامترهای بهره‌برداری $tabTitle",
        badge = tabTitle,
      ) to null
  }
}

