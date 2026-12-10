package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LevelEconomyHelper
import com.example.data.UserPreferencesState
import com.example.ui.theme.ChadormaluAmber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

/**
 * Single-row 4-item Top HUD bar: Coins (+), Hearts (+), 10-bar Coffee + Orange Energy Drink, Level XP.
 */
@Composable
fun TopEconomyHudBar(
  prefs: UserPreferencesState,
  onOpenCoinsModal: () -> Unit,
  onOpenHeartsModal: () -> Unit,
  onOpenCoffeeModal: () -> Unit,
  onOpenLevelProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val level = LevelEconomyHelper.levelForXp(prefs.totalXp)
  val xpInLvl = LevelEconomyHelper.xpProgressInLevel(prefs.totalXp)
  val xpCap = LevelEconomyHelper.XP_PER_LEVEL
  val xpRatio = (xpInLvl.toFloat() / xpCap.toFloat()).coerceIn(0f, 1f)

  Row(
    modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp).testTag("top_economy_hud_bar"),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // 1. Gold Coins +
    HudPillButton(
      bgColor = Color(0xFF281F0B),
      borderColor = Color(0xFFF59E0B).copy(alpha = 0.72f),
      onClick = onOpenCoinsModal,
      testTag = "hud_coins_button",
      modifier = Modifier.weight(0.95f),
    ) {
      Icon(Icons.Rounded.MonetizationOn, contentDescription = "سکه طلا", tint = Color(0xFFFBBF24), modifier = Modifier.size(15.dp))
      Text("${prefs.coins}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
      HudPlusDot(Color(0xFFFBBF24))
    }

    // 2. Red Hearts +
    HudPillButton(
      bgColor = Color(0xFF33111B),
      borderColor = Color(0xFFFB7185).copy(alpha = 0.72f),
      onClick = onOpenHeartsModal,
      testTag = "hud_hearts_button",
      modifier = Modifier.weight(0.80f),
    ) {
      Icon(Icons.Rounded.Favorite, contentDescription = "قلب", tint = Color(0xFFF43F5E), modifier = Modifier.size(15.dp))
      Text("${prefs.hearts}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
      HudPlusDot(Color(0xFFF43F5E))
    }

    // 3. 10-Slot Coffee Energy (+ Orange Energy Drink overlay)
    HudPillButton(
      bgColor = Color(0xFF1F160E),
      borderColor =
        if (prefs.energyDrinkExtra > 0) Color(0xFFF97316) else Color(0xFFD97706).copy(alpha = 0.65f),
      onClick = onOpenCoffeeModal,
      testTag = "hud_coffee_button",
      modifier = Modifier.weight(1.25f),
    ) {
      Icon(Icons.Rounded.LocalCafe, contentDescription = "انرژی قهوه", tint = if (prefs.energyDrinkExtra > 0) Color(0xFFFB923C) else Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
      Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
        repeat(10) { idx ->
          val active = idx < prefs.coffeeEnergy
          val drinkBoost = idx < prefs.energyDrinkExtra
          Box(
            modifier =
              Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                  when {
                    drinkBoost -> Color(0xFFF97316)
                    active -> Color(0xFFFBBF24)
                    else -> Color.White.copy(alpha = 0.14f)
                  },
                ),
          )
        }
      }
      Text(
        text = if (prefs.energyDrinkExtra > 0) "+${prefs.energyDrinkExtra}" else "${prefs.coffeeEnergy}",
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = if (prefs.energyDrinkExtra > 0) Color(0xFFFB923C) else Color(0xFFFDE68A),
      )
    }

    // 4. Level & XP progress bar
    HudPillButton(
      bgColor = Color(0xFF102A4C),
      borderColor = Color(0xFF38BDF8).copy(alpha = 0.72f),
      onClick = onOpenLevelProfile,
      testTag = "hud_level_xp_button",
      modifier = Modifier.weight(1.25f),
    ) {
      Surface(shape = CircleShape, color = Color(0xFF0284C7)) {
        Text("Lv$level", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "$xpInLvl/$xpCap",
          fontSize = 9.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFFBAE6FD),
          maxLines = 1,
          overflow = TextOverflow.Clip,
        )
        LinearProgressIndicator(
          progress = { xpRatio },
          color = Color(0xFF38BDF8),
          trackColor = Color.White.copy(alpha = 0.15f),
          modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
        )
      }
    }
  }
}

@Composable
private fun HudPillButton(
  bgColor: Color,
  borderColor: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
  content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = bgColor,
    border = BorderStroke(1.dp, borderColor),
    shadowElevation = 3.dp,
    modifier = modifier.height(34.dp).testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      content = content,
    )
  }
}

@Composable
private fun HudPlusDot(color: Color) {
  Surface(shape = CircleShape, color = color, modifier = Modifier.size(14.dp)) {
    Box(contentAlignment = Alignment.Center) {
      Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF0F172A), modifier = Modifier.size(11.dp))
    }
  }
}

/** Daily Coin Packs modal with midnight countdown + compliant local support preview reward (no Ad SDK). */
@Composable
fun DailyCoinPacksModal(
  prefs: UserPreferencesState,
  onClaimTier: (String, Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
  val claimedToday = if (prefs.dailyClaimedCoinDay == todayKey) prefs.dailyClaimedCoinTiers else emptySet()
  var remainingCountdown by remember { mutableStateOf("00:00:00") }
  var supportVideoSeconds by remember { mutableIntStateOf(-1) }

  LaunchedEffect(Unit) {
    while (true) {
      val now = Calendar.getInstance()
      val midnight =
        Calendar.getInstance().apply {
          add(Calendar.DAY_OF_YEAR, 1)
          set(Calendar.HOUR_OF_DAY, 0)
          set(Calendar.MINUTE, 0)
          set(Calendar.SECOND, 0)
        }
      val diffSec = ((midnight.timeInMillis - now.timeInMillis) / 1000L).coerceAtLeast(0L)
      val hh = diffSec / 3600
      val mm = (diffSec % 3600) / 60
      val ss = diffSec % 60
      remainingCountdown = String.format(Locale.US, "%02d:%02d:%02d", hh, mm, ss)
      delay(1_000L)
    }
  }

  LaunchedEffect(supportVideoSeconds) {
    if (supportVideoSeconds > 0) {
      delay(1_000L)
      supportVideoSeconds -= 1
    } else if (supportVideoSeconds == 0) {
      supportVideoSeconds = -1
      onClaimTier("support_video", 35)
    }
  }

  val packs =
    listOf(
      Triple("bronze", "بسته برنزی مهندسی", 15 to Color(0xFFD97706)),
      Triple("silver", "بسته نقره‌ای پربازده", 50 to Color(0xFF38BDF8)),
      Triple("gold", "بسته طلایی چادرملو", 100 to Color(0xFFFBBF24)),
    )

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF102A4C),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFE0ECFF),
    title = {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("بسته‌های روزانه سکه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Surface(shape = CircleShape, color = ChadormaluAmber.copy(alpha = 0.22f)) {
          Text("${prefs.coins} 🪙", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
        }
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("بازنشانی خودکار نیمه‌شب تا: $remainingCountdown", style = MaterialTheme.typography.labelMedium, color = Color(0xFF7DD3FC), fontWeight = FontWeight.Bold)

        packs.forEach { (key, title, rewardPair) ->
          val claimed = key in claimedToday
          Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF143563), border = BorderStroke(1.dp, rewardPair.second.copy(alpha = 0.55f)), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
              if (claimed) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
                  Text("دریافت شد", style = MaterialTheme.typography.labelSmall, color = Color(0xFF34D399))
                }
              } else {
                Button(
                  onClick = { onClaimTier(key, rewardPair.first) },
                  colors = ButtonDefaults.buttonColors(containerColor = rewardPair.second, contentColor = Color(0xFF0F172A)),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("modal_claim_$key"),
                ) {
                  Text("+${rewardPair.first}", fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }

        // Compliant support preview reward (no third-party Ad SDK)
        val supportClaimed = "support_video" in claimedToday
        Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF0E3A36), border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.6f)), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f)) {
                Text("پیش‌نمایش حمایتی (+۳۵ سکه)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text("پخش کلیپ معرفی نیروگاه خورشیدی بدون SDK تبلیغاتی", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA7F3D0))
              }
              if (supportClaimed) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF34D399))
              } else {
                Button(
                  onClick = { if (supportVideoSeconds < 0) supportVideoSeconds = 3 },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("modal_support_preview_btn"),
                ) {
                  Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text(if (supportVideoSeconds > 0) "${supportVideoSeconds}ث" else "تماشا")
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("بستن", color = Color(0xFF7DD3FC), fontWeight = FontWeight.Bold) }
    },
  )
}

@Composable
fun HeartsStoreModal(
  prefs: UserPreferencesState,
  onBuyHearts: (count: Int, cost: Int) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF281020),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFFCE7F3),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFF43F5E))
        Text("فروشگاه قلب (${prefs.hearts} ❤️)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("قلب برای خطای مجدد در آزمون‌های سخت و پشتیبانی مربی استفاده می‌شود.", style = MaterialTheme.typography.bodySmall)
        HeartBundleCard("+۵ قلب", "۴۰ سکه", enabled = prefs.coins >= 40) { onBuyHearts(5, 40) }
        HeartBundleCard("+۱۵ قلب ویژه", "۱۰۰ سکه", enabled = prefs.coins >= 100) { onBuyHearts(15, 100) }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("بستن", color = Color(0xFFF9A8D4), fontWeight = FontWeight.Bold) }
    },
  )
}

@Composable
private fun HeartBundleCard(title: String, costLabel: String, enabled: Boolean, onClick: () -> Unit) {
  Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF3E1832), border = BorderStroke(1.dp, Color(0xFFFB7185).copy(alpha = 0.55f)), modifier = Modifier.fillMaxWidth()) {
    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
      Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E), contentColor = Color.White),
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text(costLabel, fontWeight = FontWeight.Bold)
      }
    }
  }
}

/** 3-condition Coffee Energy & +15 Orange Energy Drink modal. */
@Composable
fun CoffeeAndEnergyModal(
  prefs: UserPreferencesState,
  onBuyCoffee: () -> Unit,
  onBuyEnergyDrink: () -> Unit,
  onDismiss: () -> Unit,
) {
  var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      nowMs = System.currentTimeMillis()
      delay(1_000L)
    }
  }
  val waitMin = LevelEconomyHelper.nextRecoveryMinutes(prefs.dailyCoffeeRecoveryCount)
  val nextAtMs = prefs.lastCoffeeRecoveryMs + waitMin * 60_000L
  val remainSec = if (prefs.coffeeEnergy >= 10 || prefs.lastCoffeeRecoveryMs <= 0L) 0L else ((nextAtMs - nowMs) / 1000L).coerceAtLeast(0L)

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF1F160E),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFFEF3C7),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.Coffee, contentDescription = null, tint = Color(0xFFFBBF24))
        Text("انرژی قهوه و نوشابه انرژی‌زا", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text =
            "۱) وضعیت فعلی: ${prefs.coffeeEnergy}/۱۰ فنجان قهوه + ${prefs.energyDrinkExtra}/۱۵ انرژی نارنجی.\n" +
              "۲) بازیابی افزایشی خودکار: ۱، ۳، ۵ ... تا ۱۹ دقیقه" +
              (if (remainSec > 0) " (واحد بعدی تا ${remainSec / 60} دقیقه و ${remainSec % 60} ثانیه)" else " (کامل)") +
              "\n۳) هدیه لول‌آپ: در هر ارتقای سطح، قهوه به‌طور خودکار ۱۰/۱۰ پر می‌شود!",
          style = MaterialTheme.typography.bodySmall,
        )

        OutlinedButton(
          onClick = onBuyCoffee,
          enabled = prefs.coins >= 10 && prefs.coffeeEnergy < 10,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.7f)),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("buy_coffee_bar_btn"),
        ) {
          Icon(Icons.Rounded.LocalCafe, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("خرید +۱ فنجان قهوه (۱۰ سکه)", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Button(
          onClick = onBuyEnergyDrink,
          enabled = prefs.coins >= 100 && prefs.energyDrinkExtra < 15,
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316), contentColor = Color.White),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("buy_energy_drink_btn"),
        ) {
          Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("نوشابه انرژی‌زا +۱۵ خط نارنجی (۱۰۰ سکه)", fontWeight = FontWeight.Bold)
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("بستن", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold) }
    },
  )
}
