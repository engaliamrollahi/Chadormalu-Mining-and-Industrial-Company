package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan

enum class SystemPortalCategory(
  val title: String,
  val subtitle: String,
  val summary: String,
  val badgeText: String,
  @DrawableRes val imageRes: Int,
  val icon: ImageVector,
  val accentColor: Color,
  val testTag: String,
) {
  WELFARE(
    title = "سامانه‌های رفاهی",
    subtitle = "ورزش چادرملو، تچاد، آسان خرید و بیمه",
    summary = "خدمات ورزشی، تعاونی مصرف کارکنان، خرید اقساطی، سفرکارت و سامانه‌های بیمه معلم و البرز",
    badgeText = "۴ بخش رفاهی",
    imageRes = R.drawable.img_system_tachad,
    icon = Icons.Rounded.ShoppingBag,
    accentColor = ChadormaluAmber,
    testTag = "systems_category_welfare",
  ),
  ORGANIZATIONAL(
    title = "سامانه‌های سازمانی",
    subtitle = "پورتال مجتمع صنعتی (ind.chadormalu.ir) و گالری تصاویر",
    summary = "درگاه رسمی مجتمع صنعتی چادرملو، گالری تصاویر بخش‌ها و پرتال شرکت معدنی و صنعتی چادرملو",
    badgeText = "۳ سامانه سازمانی + گالری",
    imageRes = R.drawable.img_steel_plant,
    icon = Icons.Rounded.Business,
    accentColor = MapnaCyan,
    testTag = "systems_category_organizational",
  ),
}

enum class InsuranceCompany(
  val title: String,
  val subtitle: String,
  val summary: String,
  val badgeText: String,
  @DrawableRes val imageRes: Int,
  val icon: ImageVector,
  val accentColor: Color,
  val testTag: String,
) {
  MOALLEM(
    title = "بیمه معلم",
    subtitle = "صفحه اصلی (mic.co.ir) و پورتال مراکز درمانی",
    summary = "دسترسی سریع به وب‌سایت رسمی بیمه معلم و نقشه پورتال مراکز درمانی طرف قرارداد",
    badgeText = "۲ بخش (اصلی + پورتال)",
    imageRes = R.drawable.img_system_vachad,
    icon = Icons.Rounded.LocalHospital,
    accentColor = MapnaCyan,
    testTag = "insurance_company_moallem",
  ),
  ALBORZ(
    title = "بیمه البرز",
    subtitle = "صفحه اصلی (alborzinsurance.ir) و پورتال درمان‌افزار",
    summary = "دسترسی به صفحه رسمی بیمه البرز و پورتال خدمات درمانی سیناد (درمان‌افزار مشتریان)",
    badgeText = "۲ بخش (اصلی + پورتال)",
    imageRes = R.drawable.img_system_asan,
    icon = Icons.Rounded.HealthAndSafety,
    accentColor = EmeraldEco,
    testTag = "insurance_company_alborz",
  ),
}

data class ChadormaluSystemPortal(
  val id: String,
  val category: SystemPortalCategory,
  val title: String,
  val subtitle: String,
  val domainLabel: String,
  val url: String,
  val fallbackUrls: List<String>,
  val description: String,
  @DrawableRes val imageRes: Int,
  val icon: ImageVector,
  val accentColor: Color,
  val insuranceCompany: InsuranceCompany? = null,
)

object ChadormaluSystemsRepository {
  val welfarePortals: List<ChadormaluSystemPortal> =
    listOf(
      ChadormaluSystemPortal(
        id = "vachad",
        category = SystemPortalCategory.WELFARE,
        title = "ورزش چادرملو",
        subtitle = "باشگاه فرهنگی ورزشی و خدمات رفاهی اردکان",
        domainLabel = "vachad.com",
        url = "https://vachad.com",
        fallbackUrls =
          listOf(
            "https://www.vachad.com",
            "http://vachad.com",
            "https://vachad.ir",
            "http://vachad.ir",
          ),
        description = "سامانه رسمی ورزش چادرملو برای ثبت‌نام کلاس‌ها، اماکن ورزشی و خدمات رفاهی پرسنل",
        imageRes = R.drawable.img_system_vachad,
        icon = Icons.Rounded.FitnessCenter,
        accentColor = Color(0xFF1D4ED8),
      ),
      ChadormaluSystemPortal(
        id = "tachad",
        category = SystemPortalCategory.WELFARE,
        title = "تچاد",
        subtitle = "سوپراپلیکیشن تعاونی مصرف و خدمات الکترونیک",
        domainLabel = "tachad.app",
        url = "https://tachad.app",
        fallbackUrls =
          listOf(
            "https://www.tachad.app",
            "https://tachad.ir",
            "https://tachadkala.ir",
            "http://tachad.app",
          ),
        description = "سوپراپلیکیشن تچاد (تعاونی مصرف کارکنان چادرملو) برای خرید اقساطی، سفرکارت و پرونده رفاهی",
        imageRes = R.drawable.img_system_tachad,
        icon = Icons.Rounded.Apps,
        accentColor = MapnaCyan,
      ),
      ChadormaluSystemPortal(
        id = "asan",
        category = SystemPortalCategory.WELFARE,
        title = "آسان خرید",
        subtitle = "درگاه خرید آسان، اقساطی و خدمات فروشگاهی",
        domainLabel = "Asan.com",
        url = "https://asan.com",
        fallbackUrls = listOf("https://www.asan.com", "https://tachadkala.ir", "http://asan.com"),
        description = "درگاه خرید آسان و خدمات فروشگاهی درون‌برنامه‌ای ویژه کارکنان و خانواده چادرملو",
        imageRes = R.drawable.img_system_asan,
        icon = Icons.Rounded.ShoppingBag,
        accentColor = ChadormaluAmber,
      ),
    )

  val moallemInsurancePortals: List<ChadormaluSystemPortal> =
    listOf(
      ChadormaluSystemPortal(
        id = "insurance_moallem_home",
        category = SystemPortalCategory.WELFARE,
        insuranceCompany = InsuranceCompany.MOALLEM,
        title = "صفحه اصلی بیمه معلم",
        subtitle = "وب‌سایت رسمی شرکت بیمه معلم",
        domainLabel = "mic.co.ir",
        url = "https://mic.co.ir",
        fallbackUrls = listOf("https://www.mic.co.ir", "http://mic.co.ir", "http://www.mic.co.ir"),
        description = "صفحه اصلی بیمه معلم برای مشاهده اخبار، بیمه‌نامه‌ها، استعلام و راهنمای خدمات بیمه‌ای",
        imageRes = R.drawable.img_system_vachad,
        icon = Icons.Rounded.Public,
        accentColor = MapnaCyan,
      ),
      ChadormaluSystemPortal(
        id = "insurance_moallem_portal",
        category = SystemPortalCategory.WELFARE,
        insuranceCompany = InsuranceCompany.MOALLEM,
        title = "پورتال بیمه معلم",
        subtitle = "نقشه و پورتال مراکز درمانی طرف قرارداد",
        domainLabel = "my.mic.co.ir",
        url = "https://my.mic.co.ir/map/medical-centers",
        fallbackUrls =
          listOf(
            "http://my.mic.co.ir/map/medical-centers",
            "https://my.mic.co.ir",
            "https://mic.co.ir",
          ),
        description = "پورتال تخصصی بیمه معلم برای جستجو و مشاهده مراکز درمانی طرف قرارداد روی نقشه",
        imageRes = R.drawable.img_system_tachad,
        icon = Icons.Rounded.MedicalServices,
        accentColor = Color(0xFF0284C7),
      ),
    )

  val alborzInsurancePortals: List<ChadormaluSystemPortal> =
    listOf(
      ChadormaluSystemPortal(
        id = "insurance_alborz_home",
        category = SystemPortalCategory.WELFARE,
        insuranceCompany = InsuranceCompany.ALBORZ,
        title = "صفحه اصلی بیمه البرز",
        subtitle = "وب‌سایت رسمی شرکت بیمه البرز",
        domainLabel = "alborzinsurance.ir",
        url = "https://alborzinsurance.ir",
        fallbackUrls =
          listOf(
            "https://www.alborzinsurance.ir",
            "http://alborzinsurance.ir",
            "http://www.alborzinsurance.ir",
          ),
        description = "صفحه اصلی بیمه البرز برای اطلاع‌رسانی خدمات بیمه‌ای، شعب و طرح‌های درمان تکمیلی",
        imageRes = R.drawable.img_system_asan,
        icon = Icons.Rounded.Public,
        accentColor = EmeraldEco,
      ),
      ChadormaluSystemPortal(
        id = "insurance_alborz_portal",
        category = SystemPortalCategory.WELFARE,
        insuranceCompany = InsuranceCompany.ALBORZ,
        title = "پورتال بیمه البرز",
        subtitle = "پورتال درمان‌افزار مشتریان سیناد البرز",
        domainLabel = "sinad.ealborzins.ir",
        url = "https://sinad.ealborzins.ir/darmanafzar.customer/index.html?v=1",
        fallbackUrls =
          listOf(
            "http://sinad.ealborzins.ir/darmanafzar.customer/index.html?v=1",
            "https://sinad.ealborzins.ir",
            "https://alborzinsurance.ir",
          ),
        description = "ورود به پورتال درمان‌افزار سیناد بیمه البرز برای پیگیری هزینه‌های درمان و معرفی‌نامه",
        imageRes = R.drawable.img_system_tachad,
        icon = Icons.Rounded.LocalHospital,
        accentColor = Color(0xFF16A34A),
      ),
    )

  val organizationalPortals: List<ChadormaluSystemPortal> =
    listOf(
      ChadormaluSystemPortal(
        id = "ind_portal",
        category = SystemPortalCategory.ORGANIZATIONAL,
        title = "پورتال مجتمع صنعتی چادرملو",
        subtitle = "پورتال سازمانی و اطلاع‌رسانی مجتمع صنعتی اردکان",
        domainLabel = "ind.chadormalu.ir",
        url = "https://ind.chadormalu.ir",
        fallbackUrls =
          listOf(
            "http://ind.chadormalu.ir",
            "https://www.ind.chadormalu.ir",
            "http://www.ind.chadormalu.ir",
            "https://chadormalu.ir",
          ),
        description = "درگاه سازمانی مجتمع صنعتی چادرملو برای دسترسی به اطلاعیه‌ها، واحدهای مجتمع و خدمات پرسنلی",
        imageRes = R.drawable.img_steel_plant,
        icon = Icons.Rounded.Business,
        accentColor = MapnaCyan,
      ),
      ChadormaluSystemPortal(
        id = "ind_gallery",
        category = SystemPortalCategory.ORGANIZATIONAL,
        title = "گالری تصاویر مجتمع صنعتی",
        subtitle = "گالری رسمی تصاویر بخش‌های مختلف مجتمع چادرملو",
        domainLabel = "ind.chadormalu.ir/gallery",
        url = "https://ind.chadormalu.ir/gallery",
        fallbackUrls =
          listOf(
            "http://ind.chadormalu.ir/gallery",
            "https://www.ind.chadormalu.ir/gallery",
            "https://ind.chadormalu.ir",
          ),
        description = "مشاهده صفحه رسمی گالری تصاویر مجتمع صنعتی چادرملو در مرورگر امن درون‌برنامه‌ای",
        imageRes = R.drawable.img_combined_cycle_plant,
        icon = Icons.Rounded.PhotoLibrary,
        accentColor = EmeraldEco,
      ),
      ChadormaluSystemPortal(
        id = "chadormalu_portal",
        category = SystemPortalCategory.ORGANIZATIONAL,
        title = "پورتال رسمی شرکت چادرملو (کچاد)",
        subtitle = "وب‌سایت رسمی شرکت معدنی و صنعتی چادرملو",
        domainLabel = "chadormalu.ir",
        url = "https://chadormalu.ir",
        fallbackUrls =
          listOf(
            "http://chadormalu.ir",
            "https://www.chadormalu.ir",
            "https://chadormalu.com",
            "https://ind.chadormalu.ir",
          ),
        description = "پورتال جامع شرکت معدنی و صنعتی چادرملو برای اخبار مجتمع، پروژه‌ها، سهامداران و واحدهای تابعه",
        imageRes = R.drawable.img_mining_complex,
        icon = Icons.Rounded.Factory,
        accentColor = Color(0xFF0EA5E9),
      ),
    )

  val allPortals: List<ChadormaluSystemPortal> =
    welfarePortals + moallemInsurancePortals + alborzInsurancePortals + organizationalPortals

  fun portalsForCategory(category: SystemPortalCategory): List<ChadormaluSystemPortal> =
    when (category) {
      SystemPortalCategory.WELFARE -> welfarePortals
      SystemPortalCategory.ORGANIZATIONAL -> organizationalPortals
    }

  fun portalsForInsurance(company: InsuranceCompany): List<ChadormaluSystemPortal> =
    when (company) {
      InsuranceCompany.MOALLEM -> moallemInsurancePortals
      InsuranceCompany.ALBORZ -> alborzInsurancePortals
    }

  fun findPortalById(id: String?): ChadormaluSystemPortal? =
    id?.let { target -> allPortals.firstOrNull { it.id == target } }
}
