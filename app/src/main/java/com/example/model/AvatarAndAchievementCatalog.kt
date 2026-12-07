package com.example.model

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Face3
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.data.AvatarCategory
import com.example.data.UserPreferencesState
import java.io.File

enum class HeroGenre(val titleFa: String, val titleEn: String) {
  ACTION("اکشن و نبرد", "Action"),
  STRATEGY("استراتژی و تاکتیک", "Strategy"),
  ADVENTURE("ماجراجویی و کاوش", "Adventure"),
}

data class GameHeroAvatar(
  val id: String,
  val nameFa: String,
  val nameEn: String,
  val franchise: String,
  val genre: HeroGenre,
  val primaryHex: Long,
  val secondaryHex: Long,
  val monogram: String,
)

data class Modern3DAvatar(
  val id: String,
  val labelFa: String,
  val labelEn: String,
  val isFemale: Boolean,
  val primaryHex: Long,
  val secondaryHex: Long,
)

data class AchievementItem(
  val id: String,
  val titleFa: String,
  val titleEn: String,
  val descFa: String,
  val categoryFa: String,
  val rewardCoins: Int,
)

object AvatarAndAchievementCatalog {

  val modern3DAvatars: List<Modern3DAvatar> =
    listOf(
      Modern3DAvatar("mod_m1", "مهندس آریان", "Eng. Arian", false, 0xFF0D9488, 0xFF38BDF8),
      Modern3DAvatar("mod_m2", "متخصص نیروگاه", "Plant Lead", false, 0xFF2563EB, 0xFFE5A93B),
      Modern3DAvatar("mod_m3", "اپراتور کنترل", "Control Pro", false, 0xFF7C3AED, 0xFFEC4899),
      Modern3DAvatar("mod_m4", "مهندس معدن", "Mining Pro", false, 0xFFD97706, 0xFF78350F),
      Modern3DAvatar("mod_m5", "بازرس HSE", "Safety Lead", false, 0xFF059669, 0xFF10B981),
      Modern3DAvatar("mod_m6", "تحلیلگر داده AI", "AI Analyst", false, 0xFF0284C7, 0xFF22D3EE),
      Modern3DAvatar("mod_f1", "مهندس سارا", "Eng. Sara", true, 0xFFE11D48, 0xFFF59E0B),
      Modern3DAvatar("mod_f2", "مدیر انرژی خورشیدی", "Solar Lead", true, 0xFF0D9488, 0xFFFBBF24),
      Modern3DAvatar("mod_f3", "مهندس فرآیند", "Process Eng", true, 0xFF8B5CF6, 0xFFA78BFA),
      Modern3DAvatar("mod_f4", "ناظر کیفیت آزمایشگاه", "QC Lead", true, 0xFF0284C7, 0xFFF97316),
      Modern3DAvatar("mod_f5", "مشاور هوش مصنوعی", "AI Coach", true, 0xFFBE123C, 0xFFFB7185),
      Modern3DAvatar("mod_f6", "راهنمای فنی", "Tech Guide", true, 0xFF10B981, 0xFF34D399),
    )

  // Exactly 93 Famous Game Heroes (31 Action + 31 Strategy + 31 Adventure = 93 Heroes)
  val gameHeroes93: List<GameHeroAvatar> by lazy {
    val action =
      listOf(
        Triple("کرائتوس", "Kratos", "God of War"),
        Triple("مستر چیف", "Master Chief", "Halo"),
        Triple("لئون کندی", "Leon S. Kennedy", "Resident Evil"),
        Triple("دانته", "Dante", "Devil May Cry"),
        Triple("ریدِن", "Raiden", "Metal Gear"),
        Triple("سالید اسنیک", "Solid Snake", "Metal Gear Solid"),
        Triple("سفیر سکیرو", "Wolf / Sekiro", "Sekiro"),
        Triple("اسکورپیون", "Scorpion", "Mortal Kombat"),
        Triple("ساب-زیرو", "Sub-Zero", "Mortal Kombat"),
        Triple("ریو", "Ryu", "Street Fighter"),
        Triple("چون-لی", "Chun-Li", "Street Fighter"),
        Triple("دوم اسلیر", "Doom Slayer", "DOOM"),
        Triple("کاپیتان پرایس", "Captain Price", "Call of Duty"),
        Triple("گوست", "Simon Ghost", "Call of Duty"),
        Triple("گوردون فریمن", "Gordon Freeman", "Half-Life"),
        Triple("بایونتا", "Bayonetta", "Bayonetta"),
        Triple("جین کازاما", "Jin Kazama", "Tekken"),
        Triple("سم فیشر", "Sam Fisher", "Splinter Cell"),
        Triple("مکس پین", "Max Payne", "Max Payne"),
        Triple("آرتور مورگان", "Arthur Morgan", "Red Dead"),
        Triple("جان مارستون", "John Marston", "Red Dead"),
        Triple("وی", "V", "Cyberpunk 2077"),
        Triple("آدام جنسن", "Adam Jensen", "Deus Ex"),
        Triple("جیلی والنتاین", "Jill Valentine", "Resident Evil"),
        Triple("کلر ردفیلد", "Claire Redfield", "Resident Evil"),
        Triple("مگامن X", "Mega Man X", "Mega Man"),
        Triple("رایو هایابوسا", "Ryu Hayabusa", "Ninja Gaiden"),
        Triple("مارکوس فنیکس", "Marcus Fenix", "Gears of War"),
        Triple("ورجیل", "Vergil", "Devil May Cry"),
        Triple("جک کوپر", "Jack Cooper", "Titanfall 2"),
        Triple("شپرد", "Commander Shepard", "Mass Effect"),
      ).mapIndexed { i, (fa, en, game) ->
        GameHeroAvatar(
          id = "hero_act_%02d".format(i + 1),
          nameFa = fa,
          nameEn = en,
          franchise = game,
          genre = HeroGenre.ACTION,
          primaryHex = listOf(0xFFDC2626, 0xFFB91C1C, 0xFFEA580C, 0xFF0F766E, 0xFF4F46E5)[i % 5],
          secondaryHex = listOf(0xFFF59E0B, 0xFF38BDF8, 0xFFFB7185, 0xFFFACC15, 0xFF22D3EE)[i % 5],
          monogram = en.split(" ").take(2).joinToString("") { it.first().uppercase() },
        )
      }

    val strategy =
      listOf(
        Triple("آرتاس", "Arthas Menethil", "Warcraft III"),
        Triple("سارا کریگان", "Sarah Kerrigan", "StarCraft II"),
        Triple("جیم رینور", "Jim Raynor", "StarCraft"),
        Triple("آرتانیس", "Artanis", "StarCraft II"),
        Triple("ترال", "Thrall", "Warcraft"),
        Triple("جاینا پرودمور", "Jaina Proudmoore", "Warcraft"),
        Triple("ایلیدان استورم‌ریج", "Illidan", "Warcraft"),
        Triple("سیلواناس", "Sylvanas", "Warcraft"),
        Triple("اینوکر", "Invoker", "Dota 2"),
        Triple("جاگرنات", "Juggernaut", "Dota 2"),
        Triple("آنتی‌میج", "Anti-Mage", "Dota 2"),
        Triple("یاسوئو", "Yasuo", "League of Legends"),
        Triple("جینکس", "Jinx", "League of Legends"),
        Triple("آری", "Ahri", "League of Legends"),
        Triple("لوکس", "Lux", "League of Legends"),
        Triple("گاندی متمدن", "Leader Gandhi", "Civilization"),
        Triple("کوروش کبیر", "Cyrus the Great", "Civilization VI"),
        Triple("ناپلئون بناپارت", "Napoleon", "Total War"),
        Triple("صلاح‌الدین", "Saladin", "Stronghold"),
        Triple("ریچارد شیردل", "King Richard", "Stronghold"),
        Triple("آرکان", "Arkhan the Black", "Warhammer"),
        Triple("فرمانده XCOM", "XCOM Commander", "XCOM 2"),
        Triple("کاپیتان تایتوس", "Titus", "Warhammer 40K"),
        Triple("شوالیه سولر", "Sun Knight", "Age of Wonders"),
        Triple("ژان دارک", "Joan of Arc", "Age of Empires"),
        Triple("آلپ‌ارسلان", "Sultan", "Age of Empires"),
        Triple("تیورلند", "Tyrande", "Warcraft"),
        Triple("زد سایه", "Zed", "League of Legends"),
        Triple("دریون", "Darius", "League of Legends"),
        Triple("کماندار الورن", "Sylvan Ranger", "Heroes Might & Magic"),
        Triple("مارشال وینتر", "Marshal Winter", "Frostpunk"),
      ).mapIndexed { i, (fa, en, game) ->
        GameHeroAvatar(
          id = "hero_str_%02d".format(i + 1),
          nameFa = fa,
          nameEn = en,
          franchise = game,
          genre = HeroGenre.STRATEGY,
          primaryHex = listOf(0xFF1D4ED8, 0xFF6D28D9, 0xFF0E7490, 0xFF047857, 0xFFB45309)[i % 5],
          secondaryHex = listOf(0xFF60A5FA, 0xFFC084FC, 0xFF2DD4BF, 0xFFFDE047, 0xFFFB923C)[i % 5],
          monogram = en.split(" ").take(2).joinToString("") { it.first().uppercase() },
        )
      }

    val adventure =
      listOf(
        Triple("گرالت ریویا", "Geralt of Rivia", "The Witcher 3"),
        Triple("سیری", "Ciri", "The Witcher 3"),
        Triple("ینفر", "Yennefer", "The Witcher 3"),
        Triple("لارا کرافت", "Lara Croft", "Tomb Raider"),
        Triple("نیتن دریک", "Nathan Drake", "Uncharted"),
        Triple("آلوی", "Aloy", "Horizon Zero Dawn"),
        Triple("لینک", "Link", "Zelda: BOTW"),
        Triple("شاهزاده زلدا", "Princess Zelda", "The Legend of Zelda"),
        Triple("شاهزاده پارس", "Prince of Persia", "Prince of Persia"),
        Triple("اتزیو آودیتوره", "Ezio Auditore", "Assassin's Creed"),
        Triple("الطائر", "Altair", "Assassin's Creed"),
        Triple("باسیم", "Basim", "Assassin's Creed"),
        Triple("ادوارد کنوی", "Edward Kenway", "Black Flag"),
        Triple("جوئل میلر", "Joel Miller", "The Last of Us"),
        Triple("الی", "Ellie", "The Last of Us"),
        Triple("هالو نایت", "The Knight", "Hollow Knight"),
        Triple("هورنت", "Hornet", "Silksong"),
        Triple("سورا", "Sora", "Kingdom Hearts"),
        Triple("کلود استرایف", "Cloud Strife", "Final Fantasy VII"),
        Triple("تیفا لاکهارت", "Tifa Lockhart", "Final Fantasy VII"),
        Triple("ملنا", "Melina", "Elden Ring"),
        Triple("استیو ماینکرفت", "Steve", "Minecraft"),
        Triple("سوپر ماریو", "Mario", "Super Mario"),
        Triple("سونیک", "Sonic", "Sonic Frontiers"),
        Triple("تارنیشد", "Tarnished", "Elden Ring"),
        Triple("آستاریون", "Astarion", "Baldur's Gate 3"),
        Triple("شادوهارت", "Shadowheart", "Baldur's Gate 3"),
        Triple("چل", "Chell", "Portal 2"),
        Triple("کال کستیس", "Cal Kestis", "Jedi Survivor"),
        Triple("جین ساکای", "Jin Sakai", "Ghost of Tsushima"),
        Triple("کاساندرا", "Kassandra", "AC Odyssey"),
      ).mapIndexed { i, (fa, en, game) ->
        GameHeroAvatar(
          id = "hero_adv_%02d".format(i + 1),
          nameFa = fa,
          nameEn = en,
          franchise = game,
          genre = HeroGenre.ADVENTURE,
          primaryHex = listOf(0xFF0D9488, 0xFF0284C7, 0xFF059669, 0xFF9333EA, 0xFFE11D48)[i % 5],
          secondaryHex = listOf(0xFFFBBF24, 0xFF38BDF8, 0xFFA7F3D0, 0xFFF472B6, 0xFFFCA5A5)[i % 5],
          monogram = en.split(" ").take(2).joinToString("") { it.first().uppercase() },
        )
      }

    action + strategy + adventure // 31 + 31 + 31 = 93
  }

  // 100 Achievements Catalog
  val achievements100: List<AchievementItem> by lazy {
    val specific =
      listOf(
        AchievementItem("ach_001", "اولین گام در چادرملو", "First Steps", "نخستین ورود به اپلیکیشن هوشمند چادرملو", "شروع", 20),
        AchievementItem("ach_002", "کاوشگر کنجکاو", "Curious Explorer", "شروع استفاده از سامانه جامع واحدها", "شروع", 20),
        AchievementItem("ach_003", "ثبت حساب کاربری", "Verified Member", "ثبت حساب کاربری محلی یا سازمانی", "هویت", 30),
        AchievementItem("ach_004", "همگام‌سازی گوگل", "Google Cloud Sync", "اتصال حساب گوگل برای ذخیره ابری", "هویت", 40),
        AchievementItem("ach_005", "تغییر چهره سه‌بعدی", "Avatar Stylist", "انتخاب آواتار قهرمان یا تصویر اختصاصی", "هویت", 15),
        AchievementItem("ach_006", "تنظیم تقویم جلالی", "Jalali Profile", "ثبت تاریخ تولد شمسی در پروفایل", "پروفایل", 20),
        AchievementItem("ach_007", "مهندس خوش‌ذوق", "Theme Artist", "شخصی‌سازی پالت رنگی برنامه", "طراحی", 15),
        AchievementItem("ach_008", "سه‌زبانه حرفه‌ای", "Polyglot", "تغییر زبان و تست رابط سه‌زبانه", "زبان", 20),
        AchievementItem("ach_009", "خوش‌آمدگویی صوتی", "Voice Welcome", "پخش پیام خوش‌آمدگویی هوشمند AI TTS", "صدا", 15),
        AchievementItem("ach_010", "بازدید نخستین واحد", "First Plant Tour", "مشاهده یکی از واحدهای معدنی یا صنعتی", "واحدها", 25),
        AchievementItem("ach_011", "بازدید سه‌گانه صنعت", "Industrial Trio", "بررسی ۳ واحد مختلف مجتمع چادرملو", "واحدها", 35),
        AchievementItem("ach_012", "متصل به Play Games", "Play Games Link", "بررسی و اتصال وضعیت Play Games", "اکانت", 30),
        AchievementItem("ach_013", "استاد کتابخانه", "Library Explorer", "باز کردن دیتاشیت و کاتالوگ تجهیزات", "کتابخانه", 25),
        AchievementItem("ach_014", "کاوشگر کامل زنجیره", "Full Chain Master", "بررسی همه ۵ واحد اصلی معدن تا فولاد و نیروگاه", "واحدها", 60),
        AchievementItem("ach_015", "نشان‌گذار هوشمند", "Bookmark Pro", "افزودن اولین واحد به فهرست نشان‌شده‌ها", "پروفایل", 15),
        AchievementItem("ach_016", "کاربر خورشیدی امید", "Solar Specialist", "مطالعه کامل پنل‌ها و اینورترهای KACO", "خورشیدی", 25),
        AchievementItem("ach_017", "متخصص سولارواش", "Solar Wash Pro", "مطالعه دستورالعمل شستشوی ربات ۶ جکه", "خورشیدی", 25),
        AchievementItem("ach_018", "مهندس ترکر DEGER", "Tracker Expert", "بررسی MLD و سنسور باد D100", "خورشیدی", 25),
        AchievementItem("ach_019", "قهرمان سیکل ترکیبی", "Sarv CCPP Pro", "مطالعه توربین SGT5-2000E و HRSG", "سیکل ترکیبی", 30),
        AchievementItem("ach_020", "نخستین پرسش AI", "First AI Chat", "طرح اولین پرسش مهندسی از هوش مصنوعی", "هوش مصنوعی", 25),
        AchievementItem("ach_021", "گفتگوی عمیق فنی", "AI Power User", "۵ پرسش موفق با دستیار هوشمند", "هوش مصنوعی", 40),
        AchievementItem("ach_022", "تست گوینده ابری", "Cloud Voice Tester", "پخش آزمایشی صدای Cloud AI TTS", "صدا", 20),
        AchievementItem("ach_023", "طرفدار موسیقی کاری", "Audio Relaxer", "پخش یکی از ۲۰ قطعه موسیقی داخلی", "موسیقی", 15),
        AchievementItem("ach_024", "مهندس بارکدخوان", "Barcode Scanner", "بررسی ابزار اسکنر و ساخت برچسب QR", "کتابخانه", 25),
        AchievementItem("ach_025", "استاد واژه‌نامه", "Glossary Scholar", "مطالعه ۷۵ اصطلاح تخصصی نیروگاهی", "کتابخانه", 25),
      )

    val generated =
      (26..100).map { num ->
        val id = "ach_%03d".format(num)
        val cat =
          when (num % 7) {
            0 -> "معدن و فرآوری"
            1 -> "نیروگاه خورشیدی"
            2 -> "سیکل ترکیبی سرو"
            3 -> "فولادسازی و احیا"
            4 -> "هوش مصنوعی و TTS"
            5 -> "ایمنی و HSE"
            else -> "نشان افتخار"
          }
        AchievementItem(
          id = id,
          titleFa = "نشان مهندسی شماره $num",
          titleEn = "Engineering Honor #$num",
          descFa = "تکمیل مأموریت و پیشرفت تخصصی در بخش $cat (سطح ${(num / 10) + 1})",
          categoryFa = cat,
          rewardCoins = 10 + (num % 4) * 5,
        )
      }
    specific + generated // 25 + 75 = 100
  }

  fun findHeroById(id: String): GameHeroAvatar? = gameHeroes93.firstOrNull { it.id == id }
  fun findModernById(id: String): Modern3DAvatar? = modern3DAvatars.firstOrNull { it.id == id }
}

@Composable
fun AvatarPortraitBadge(
  prefs: UserPreferencesState,
  size: Dp = 68.dp,
  modifier: Modifier = Modifier,
) {
  val customFile = prefs.customAvatarPath.takeIf { it.isNotBlank() }?.let { File(it) }
  val hero = AvatarAndAchievementCatalog.findHeroById(prefs.avatarId)
  val modern = AvatarAndAchievementCatalog.findModernById(prefs.avatarId)

  val (c1, c2) =
    when {
      prefs.avatarCategory == AvatarCategory.HERO_3D && hero != null ->
        Color(hero.primaryHex) to Color(hero.secondaryHex)
      prefs.avatarCategory == AvatarCategory.MODERN_3D && modern != null ->
        Color(modern.primaryHex) to Color(modern.secondaryHex)
      else -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.secondary
    }

  Surface(
    shape = CircleShape,
    border = BorderStroke(2.5.dp, c2),
    shadowElevation = 6.dp,
    modifier = modifier.size(size),
  ) {
    if (prefs.avatarCategory == AvatarCategory.CUSTOM_PHOTO && customFile?.exists() == true) {
      Image(
        painter = rememberAsyncImagePainter(model = customFile),
        contentDescription = prefs.userName,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().clip(CircleShape),
      )
    } else {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(c1, c1.copy(alpha = 0.72f), c2.copy(alpha = 0.85f)))),
        contentAlignment = Alignment.Center,
      ) {
        // Subtle 3D rim ring
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .padding(3.dp)
              .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
        )
        if (prefs.avatarCategory == AvatarCategory.HERO_3D && hero != null) {
          val icon =
            when (hero.genre) {
              HeroGenre.ACTION -> Icons.Rounded.LocalFireDepartment
              HeroGenre.STRATEGY -> Icons.Rounded.Shield
              HeroGenre.ADVENTURE -> Icons.Rounded.Explore
            }
          Icon(
            imageVector = icon,
            contentDescription = hero.nameFa,
            tint = Color.White.copy(alpha = 0.25f),
            modifier = Modifier.size(size * 0.72f),
          )
          Text(
            text = hero.monogram,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.32f).sp,
          )
        } else if (prefs.avatarCategory == AvatarCategory.MODERN_3D && modern != null) {
          Icon(
            imageVector = if (modern.isFemale) Icons.Rounded.Face3 else Icons.Rounded.Face,
            contentDescription = modern.labelFa,
            tint = Color.White,
            modifier = Modifier.size(size * 0.56f),
          )
        } else {
          Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = prefs.userName,
            tint = Color.White,
            modifier = Modifier.size(size * 0.54f),
          )
        }
      }
    }
  }
}
