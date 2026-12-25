package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.GOOGLE_AI_ALL_MODELS
import com.example.ai.GoogleAiAccountEntitlement
import com.example.ai.GoogleAiModelSpec
import com.example.ai.GoogleAiSubscriptionHelper
import com.example.ai.GoogleAiSubscriptionTier
import com.example.data.FirebaseSyncRepository
import kotlinx.coroutines.launch

private fun tierBadgeColors(tier: GoogleAiSubscriptionTier): Triple<Color, Color, Color> =
  when (tier) {
    GoogleAiSubscriptionTier.FREE -> Triple(Color(0xFF064E3B), Color(0xFF10B981), Color(0xFF6EE7B7))
    GoogleAiSubscriptionTier.PLUS -> Triple(Color(0xFF103774), Color(0xFF38BDF8), Color(0xFF7DD3FC))
    GoogleAiSubscriptionTier.PRO -> Triple(Color(0xFF3B1F68), Color(0xFFA78BFA), Color(0xFFDDD6FE))
    GoogleAiSubscriptionTier.ULTRA -> Triple(Color(0xFF452408), Color(0xFFF59E0B), Color(0xFFFDE68A))
  }

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GoogleAiModelsAndSubscriptionSection(
  selectedModelId: String,
  isEn: Boolean,
  onSelectModel: (String) -> Unit,
) {
  val context = LocalContext.current
  val activity = context as? Activity
  val scope = rememberCoroutineScope()

  var checking by remember { mutableStateOf(false) }
  var authBusy by remember { mutableStateOf(false) }
  var entitlement by remember {
    mutableStateOf(
      GoogleAiAccountEntitlement(
        isSignedIn = FirebaseSyncRepository.currentUser() != null,
        email = FirebaseSyncRepository.currentUser()?.email.orEmpty(),
        displayName = FirebaseSyncRepository.currentUser()?.displayName.orEmpty(),
        verifiedTier = GoogleAiSubscriptionTier.FREE,
        sourceNoteFa = "در حال بررسی وضعیت حساب گوگل...",
        checkedAtMillis = 0L,
      ),
    )
  }
  var lockedPromptModel by remember { mutableStateOf<GoogleAiModelSpec?>(null) }

  fun refreshEntitlement() {
    if (checking) return
    checking = true
    scope.launch {
      entitlement = GoogleAiSubscriptionHelper.checkSignedInEntitlement(context)
      checking = false
    }
  }

  LaunchedEffect(Unit) {
    refreshEntitlement()
  }

  fun openPlansUrl() {
    runCatching {
      context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GoogleAiSubscriptionHelper.GOOGLE_AI_PLANS_URL)))
    }
  }

  fun triggerGoogleSignIn() {
    if (activity == null || authBusy) return
    authBusy = true
    scope.launch {
      val res = FirebaseSyncRepository.signInWithGoogle(activity)
      authBusy = false
      res.onSuccess {
        refreshEntitlement()
        Toast.makeText(context, "حساب گوگل متصل شد • در حال بررسی اشتراک...", Toast.LENGTH_SHORT).show()
      }.onFailure { e ->
        Toast.makeText(context, e.localizedMessage ?: "ورود با حساب گوگل انجام نشد", Toast.LENGTH_SHORT).show()
      }
    }
  }

  // 1. Google Account Subscription Verification Card
  val (tierBg, tierBorder, tierText) = tierBadgeColors(entitlement.verifiedTier)
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, tierBorder.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth().testTag("google_ai_subscription_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = if (entitlement.isSignedIn) Icons.Rounded.Verified else Icons.Rounded.AccountCircle,
            contentDescription = null,
            tint = tierText,
            modifier = Modifier.size(22.dp),
          )
          Column {
            Text(
              text =
                if (entitlement.isSignedIn) entitlement.displayName.ifBlank { "حساب گوگل متصل" }
                else if (isEn) "Google Account & AI Plan Check" else "بررسی اشتراک هوش مصنوعی گوگل",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = SettingsStudioColors.TitleText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (entitlement.isSignedIn && entitlement.email.isNotBlank()) {
              Text(
                text = entitlement.email,
                style = MaterialTheme.typography.labelSmall,
                color = SettingsStudioColors.CyanAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = tierBg,
          border = BorderStroke(1.dp, tierBorder),
        ) {
          Text(
            text = entitlement.verifiedTier.shortPaidBadgeFa,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = tierText,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = entitlement.sourceNoteFa,
        style = MaterialTheme.typography.labelSmall,
        color = SettingsStudioColors.BodyText,
      )

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!entitlement.isSignedIn) {
          Button(
            onClick = ::triggerGoogleSignIn,
            enabled = !authBusy && activity != null,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E5D8B), contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ai_google_sign_in_btn"),
          ) {
            if (authBusy) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
            } else {
              Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(17.dp))
              Spacer(Modifier.width(6.dp))
              Text("ورود با گوگل و بررسی اشتراک", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
          }
        } else {
          OutlinedButton(
            onClick = ::refreshEntitlement,
            enabled = !checking,
            border = BorderStroke(1.dp, tierBorder.copy(alpha = 0.65f)),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ai_recheck_subscription_btn"),
          ) {
            if (checking) {
              CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp, color = tierText)
            } else {
              Icon(Icons.Rounded.Refresh, contentDescription = null, tint = tierText, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(5.dp))
              Text("بررسی مجدد", style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.TitleText)
            }
          }
          IconButton(
            onClick = {
              scope.launch {
                FirebaseSyncRepository.signOut(context)
                refreshEntitlement()
                Toast.makeText(context, "از حساب گوگل خارج شدید", Toast.LENGTH_SHORT).show()
              }
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("ai_google_sign_out_btn"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "خروج از حساب گوگل", tint = Color(0xFFFCA5A5), modifier = Modifier.size(20.dp))
          }
        }

        OutlinedButton(
          onClick = ::openPlansUrl,
          border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("ai_open_google_plans_btn"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = SettingsStudioColors.CyanAccent, modifier = Modifier.size(15.dp))
          Spacer(Modifier.width(4.dp))
          Text("طرح‌های گوگل", style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.CyanAccent)
        }
      }
    }
  }

  // 2. All Google Gemini Models grouped by Free / Plus / Pro / Ultra
  StudioSubLabel(
    icon = Icons.Rounded.AutoAwesome,
    text = if (isEn) "All Google Gemini Models (${GOOGLE_AI_ALL_MODELS.size}):" else "همه مدل‌های هوش مصنوعی گوگل جمنای (${GOOGLE_AI_ALL_MODELS.size} مدل):",
  )

  GoogleAiSubscriptionTier.entries.forEach { tierGroup ->
    val modelsInTier = GOOGLE_AI_ALL_MODELS.filter { it.tier == tierGroup }
    if (modelsInTier.isNotEmpty()) {
      val (gBg, gBorder, gText) = tierBadgeColors(tierGroup)
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = gBg.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, gBorder.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (tierGroup == GoogleAiSubscriptionTier.FREE) "رایگان • فعال برای همه کاربران" else "${tierGroup.shortPaidBadgeFa} (${tierGroup.labelFa})",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = gText,
          )
          Text(
            text = tierGroup.priceHintFa.substringBefore(" •"),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFE2E8F0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        modelsInTier.forEach { model ->
          val unlocked = GoogleAiSubscriptionHelper.isModelUnlocked(model, entitlement.verifiedTier)
          val selected = selectedModelId == model.id
          Surface(
            onClick = {
              if (!model.supportsChat) {
                Toast.makeText(
                  context,
                  "${model.titleFa} یک مدل تخصصی «${model.capability.labelFa}» است.",
                  Toast.LENGTH_SHORT,
                ).show()
              }
              if (unlocked) {
                if (model.supportsChat) {
                  onSelectModel(model.id)
                } else {
                  lockedPromptModel = model
                }
              } else {
                lockedPromptModel = model
              }
            },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) SettingsStudioColors.SelectedBlueBg else SettingsStudioColors.CardBg,
            border = BorderStroke(1.dp, if (selected) SettingsStudioColors.CyanAccent else if (unlocked) SettingsStudioColors.SubBorder else gBorder.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("ai_model_${model.id}"),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  modifier = Modifier.weight(1f),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  if (selected) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SettingsStudioColors.CyanAccent, modifier = Modifier.size(17.dp))
                  } else if (!unlocked) {
                    Icon(Icons.Rounded.Lock, contentDescription = "نیازمند اشتراک", tint = gText, modifier = Modifier.size(16.dp))
                  }
                  Text(
                    text = model.titleFa,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = SettingsStudioColors.TitleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Surface(
                  shape = RoundedCornerShape(50),
                  color = gBg,
                  border = BorderStroke(1.dp, gBorder),
                ) {
                  Text(
                    text = model.tier.shortPaidBadgeFa,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = gText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  )
                }
              }

              FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(shape = RoundedCornerShape(6.dp), color = SettingsStudioColors.SubCardBg) {
                  Text(
                    text = model.id,
                    style = MaterialTheme.typography.labelSmall,
                    color = SettingsStudioColors.CyanAccent,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
                Surface(shape = RoundedCornerShape(6.dp), color = SettingsStudioColors.SubCardBg) {
                  Text(
                    text = model.capability.labelFa,
                    style = MaterialTheme.typography.labelSmall,
                    color = SettingsStudioColors.BodyText,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }

              Text(
                text = model.descFa,
                style = MaterialTheme.typography.labelSmall,
                color = SettingsStudioColors.MutedText,
              )
            }
          }
        }
      }
    }
  }

  // 3. Other Active Google AI Engines built into the app
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
    modifier = Modifier.fillMaxWidth().testTag("other_google_ai_engines_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "سایر موتورهای فعال هوش مصنوعی گوگل در برنامه:",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = SettingsStudioColors.CyanAccent,
      )
      GoogleAiSubscriptionHelper.otherActiveGoogleAiEngines.forEach { (engine, desc) ->
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
          Text("• $engine", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = SettingsStudioColors.TitleText)
          Text(desc, style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.MutedText, modifier = Modifier.padding(start = 10.dp))
        }
      }
    }
  }

  lockedPromptModel?.let { modalModel ->
    val isSpecializedFree = !modalModel.tier.requiresPaidPlan && !modalModel.supportsChat
    AlertDialog(
      onDismissRequest = { lockedPromptModel = null },
      containerColor = SettingsStudioColors.CardBg,
      titleContentColor = SettingsStudioColors.TitleText,
      textContentColor = SettingsStudioColors.BodyText,
      title = {
        Text(
          text = if (isSpecializedFree) modalModel.titleFa else "${modalModel.titleFa} (${modalModel.tier.shortPaidBadgeFa})",
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Text(
          text =
            if (isSpecializedFree) {
              "این مدل تخصصی «${modalModel.capability.labelFa}» به‌صورت داخلی در بخش گوینده صوتی برنامه فعال است و برای چت متنی از مدل‌های چت (مثل جمنای ۴ هیدروژن) استفاده می‌شود."
            } else {
              "این مدل در سطح «${modalModel.tier.shortPaidBadgeFa} — ${modalModel.tier.labelFa}» (${modalModel.tier.priceHintFa}) قرار دارد.\n\n" +
                "وضعیت فعلی حساب شما: ${entitlement.verifiedTier.shortPaidBadgeFa}.\n" +
                if (!entitlement.isSignedIn) {
                  "برای بررسی مجوز اشتراک روی سرور، ابتدا وارد حساب گوگل خود شوید."
                } else {
                  "روی حساب فعلی (${entitlement.email}) مجوز پولی ثبت نشده است. به‌دلیل محدودیت API گوگل، اپلیکیشن‌های جانبی نمی‌توانند اشتراک شخصی Google One را مستقیم بخوانند؛ همچنین مدل‌های تصویرساز (Nano Banana) نیازمند فعال بودن طرح پولی Blaze روی پروژه Firebase هستند."
                }
            },
        )
      },
      confirmButton = {
        if (!isSpecializedFree) {
          Button(
            onClick = {
              lockedPromptModel = null
              if (!entitlement.isSignedIn) triggerGoogleSignIn() else openPlansUrl()
            },
          ) {
            Text(if (!entitlement.isSignedIn) "ورود با گوگل" else "مشاهده طرح‌های گوگل")
          }
        } else {
          TextButton(onClick = { lockedPromptModel = null }) {
            Text("متوجه شدم", color = Color(0xFF38BDF8))
          }
        }
      },
      dismissButton = {
        if (!isSpecializedFree) {
          TextButton(onClick = { lockedPromptModel = null }) {
            Text("بستن", color = Color(0xFF93C5FD))
          }
        }
      },
    )
  }
}
