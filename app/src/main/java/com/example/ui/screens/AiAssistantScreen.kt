package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Token
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.height
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.AiTokenQuotaManager
import com.example.ai.AiTokenQuotaState
import com.example.ai.CloudTtsEngine
import com.example.ai.GoogleAiSubscriptionHelper
import com.example.ai.RoleAiPromptSuggestion
import com.example.ai.RoleBasedAiPrompts
import com.example.data.GraphicsQuality
import com.example.data.UserPreferencesState
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.LocalAppVisualConfig
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.AiResponseState
import com.example.viewmodel.ChatMessage
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
  viewModel: AiAssistantViewModel,
  prefs: UserPreferencesState = UserPreferencesState(),
  pendingPrompt: String?,
  onConsumePendingPrompt: () -> Unit,
  onQueryConsumed: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val visual = LocalAppVisualConfig.current
  val messages by viewModel.messages.collectAsStateWithLifecycle()
  val responseState by viewModel.responseState.collectAsStateWithLifecycle()
  val quotaState by viewModel.tokenQuotaState.collectAsStateWithLifecycle()
  val isSpeaking by CloudTtsEngine.isSpeaking.collectAsStateWithLifecycle()
  var inputText by rememberSaveable { mutableStateOf("") }
  val listState = rememberLazyListState()
  var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(Unit) {
    while (true) {
      nowMs = System.currentTimeMillis()
      AiTokenQuotaManager.resetIfDue(nowMs)
      delay(1_000L)
    }
  }

  val personalized =
    remember(
      prefs.isGuestMode,
      prefs.userName,
      prefs.userRole,
      prefs.userDepartment,
      prefs.userSecondaryRole,
      prefs.userSecondaryDepartment,
    ) {
      RoleBasedAiPrompts.buildForUser(prefs)
    }

  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val cardBorder = visual.resolvedCardBorder(visual.primaryAccent)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val mutedInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val actionTint = visual.resolvedActionColor(visual.primaryAccent)
  val is3d = visual.tiles3dEnabled && visual.graphicsQuality != GraphicsQuality.LOW

  LaunchedEffect(pendingPrompt) {
    if (!pendingPrompt.isNullOrBlank()) {
      viewModel.sendMessage(pendingPrompt, prefs, onQueryConsumed)
      onConsumePendingPrompt()
    }
  }

  LaunchedEffect(messages.size, responseState) {
    val targetIndex = messages.size
    if (targetIndex > 0) {
      listState.animateScrollToItem(targetIndex - 1)
    }
  }

  val isBusy =
    responseState is AiResponseState.Loading || responseState is AiResponseState.Streaming

  Box(
    modifier = modifier.fillMaxSize().testTag("ai_assistant_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 920.dp)
          .fillMaxSize()
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Vibrant Settings-Aware AI Studio Header Card
      Surface(
        shape = RoundedCornerShape(visual.cornerRadius),
        color = cardBg,
        border = BorderStroke(if (is3d) 1.3.dp else 1.dp, cardBorder),
        shadowElevation = if (is3d && !visual.batterySaver) 5.dp else 1.5.dp,
        modifier = Modifier.fillMaxWidth().animateContentSize(),
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .background(
                Brush.horizontalGradient(
                  listOf(
                    Color(0xFF7C3AED).copy(alpha = if (visual.isDarkTheme) 0.22f else 0.10f),
                    Color(0xFF0EA5E9).copy(alpha = if (visual.isDarkTheme) 0.14f else 0.06f),
                    Color.Transparent,
                  ),
                ),
              )
              .then(
                if (!is3d) Modifier
                else
                  Modifier.drawBehind {
                    drawLine(
                      color = visual.resolvedBottomLipColor(),
                      start = Offset(14.dp.toPx(), size.height - 2.dp.toPx()),
                      end = Offset(size.width - 14.dp.toPx(), size.height - 2.dp.toPx()),
                      strokeWidth = 3.dp.toPx(),
                    )
                  },
              ),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color.Transparent,
              shadowElevation = 4.dp,
              modifier = Modifier.size(44.dp),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier
                    .fillMaxSize()
                    .background(
                      Brush.linearGradient(
                        listOf(Color(0xFFA855F7), Color(0xFF0EA5E9)),
                      ),
                    ),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(23.dp),
                )
              }
            }

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "استودیوی هوش مصنوعی چادرملو",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = titleInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              val activeSpec = GoogleAiSubscriptionHelper.findModel(prefs.geminiModel)
              Text(
                text = "${activeSpec.titleFa} • ${prefs.aiPersona.titleFa}",
                style = MaterialTheme.typography.labelSmall,
                color = mutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              if (isSpeaking) {
                IconButton(
                  onClick = { viewModel.stopSpeaking() },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    Icons.Rounded.Stop,
                    contentDescription = "توقف پخش صوتی",
                    tint = MaterialTheme.colorScheme.error,
                  )
                }
              }
              if (messages.isNotEmpty()) {
                TextButton(
                  onClick = { viewModel.clearChat() },
                  enabled = !isBusy,
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_ai_chat_button"),
                ) {
                  Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("جدید", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }

      AiTokenQuotaBanner(
        quotaState = quotaState,
        nowMs = nowMs,
      )

      // Conversation area or personalized role-based launcher
      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (messages.isEmpty()) {
          // Personalized Greeting & Active Role Badge Card
          item(key = "ai_role_hero") {
            Surface(
              shape = RoundedCornerShape(visual.cornerRadius),
              color = cardBg,
              border = BorderStroke(1.2.dp, cardBorder),
              shadowElevation = if (is3d && !visual.batterySaver) 4.dp else 1.dp,
              modifier = Modifier.fillMaxWidth().testTag("ai_personalized_hero_card"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Surface(
                    shape = CircleShape,
                    color = (if (personalized.isVisitor) ChadormaluAmber else EmeraldEco).copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, if (personalized.isVisitor) ChadormaluAmber else EmeraldEco),
                    modifier = Modifier.size(38.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector =
                          if (personalized.isVisitor) Icons.Rounded.PersonOutline
                          else Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = if (personalized.isVisitor) ChadormaluAmber else EmeraldEco,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = personalized.greetingTitle,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.ExtraBold,
                      color = titleInk,
                    )
                    Text(
                      text = personalized.greetingSubtitle,
                      style = MaterialTheme.typography.bodySmall,
                      color = mutedInk,
                    )
                  }
                }

                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  personalized.activeRoleBadges.forEachIndexed { idx, badge ->
                    val pillColor =
                      when {
                        personalized.isVisitor -> ChadormaluAmber
                        idx == 0 -> IndustrialCyan
                        else -> Color(0xFFA855F7)
                      }
                    Surface(
                      shape = RoundedCornerShape(50),
                      color = pillColor.copy(alpha = if (visual.isDarkTheme) 0.18f else 0.12f),
                      border = BorderStroke(1.dp, pillColor.copy(alpha = 0.55f)),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.Badge,
                          contentDescription = null,
                          tint = pillColor,
                          modifier = Modifier.size(14.dp),
                        )
                        Text(
                          text = badge,
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.Bold,
                          color = titleInk,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          // Section Label
          item(key = "ai_suggestions_label") {
            Text(
              text = "پرسش‌های پیشنهادی هوشمند برای شما",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = actionTint,
              modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
          }

          // Vibrant Interactive Suggestion Cards
          items(personalized.suggestions, key = { it.id }) { suggestion ->
            val index = personalized.suggestions.indexOf(suggestion)
            RolePromptSuggestionCard(
              suggestion = suggestion,
              testTag = "ai_quick_prompt_$index",
              onClick = { viewModel.sendMessage(suggestion.prompt, prefs, onQueryConsumed) },
            )
          }
        }

        items(messages, key = { it.id }) { msg ->
          ChatBubble(
            message = msg,
            onReadAloud = { viewModel.readAloud(msg.text, prefs) },
          )
        }

        if (responseState is AiResponseState.Streaming) {
          item(key = "streaming_reply") {
            val streamText = (responseState as AiResponseState.Streaming).text
            ChatBubble(
              message = ChatMessage(id = "streaming", isUser = false, text = streamText),
              onReadAloud = null,
            )
          }
        } else if (responseState is AiResponseState.Loading) {
          item(key = "loading_reply") {
            Surface(
              shape = RoundedCornerShape(visual.cornerRadius),
              color = cardBg,
              border = BorderStroke(1.dp, cardBorder),
              modifier = Modifier.padding(end = 40.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = Color(0xFFA855F7),
                )
                Text(
                  text = "در حال تحلیل مهندسی و نگارش پاسخ...",
                  style = MaterialTheme.typography.bodySmall,
                  color = mutedInk,
                )
              }
            }
          }
        }

        if (responseState is AiResponseState.Error) {
          item(key = "error_banner") {
            val errorMsg = (responseState as AiResponseState.Error).message
            Surface(
              shape = RoundedCornerShape(visual.cornerRadius),
              color = MaterialTheme.colorScheme.errorContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
              modifier = Modifier.fillMaxWidth().testTag("ai_error_banner"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                  )
                  Text(
                    errorMsg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                  )
                }
                val lastUserMsg = messages.lastOrNull { it.isUser }?.text
                if (!lastUserMsg.isNullOrBlank()) {
                  OutlinedButton(
                    onClick = { viewModel.sendMessage(lastUserMsg, prefs, onQueryConsumed) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("ai_retry_button"),
                  ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تلاش مجدد", style = MaterialTheme.typography.labelMedium)
                  }
                }
              }
            }
          }
        }
      }

      // Elevated Modern Prompt Composer
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.2.dp, cardBorder),
        shadowElevation = if (is3d && !visual.batterySaver) 4.dp else 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            placeholder = { Text("پرسش تخصصی یا عمومی خود را بنویسید...", color = mutedInk) },
            maxLines = 4,
            shape = RoundedCornerShape(16.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFA855F7),
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = titleInk,
                unfocusedTextColor = titleInk,
                cursorColor = Color(0xFFA855F7),
              ),
            modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
          )
          FilledIconButton(
            onClick = {
              val toSend = inputText.trim()
              if (toSend.isNotEmpty()) {
                inputText = ""
                viewModel.sendMessage(toSend, prefs, onQueryConsumed)
              }
            },
            enabled = inputText.isNotBlank() && !isBusy,
            colors =
              IconButtonDefaults.filledIconButtonColors(
                containerColor = Color(0xFF7C3AED),
                contentColor = Color.White,
              ),
            modifier = Modifier.size(48.dp).testTag("ai_send_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "ارسال پیام به دستیار هوش مصنوعی")
          }
        }
      }
    }
  }
}

@Composable
private fun RolePromptSuggestionCard(
  suggestion: RoleAiPromptSuggestion,
  testTag: String,
  onClick: () -> Unit,
) {
  val visual = LocalAppVisualConfig.current
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val borderColor = visual.resolvedCardBorder(suggestion.accentColor)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val mutedInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val is3d = visual.tiles3dEnabled && visual.graphicsQuality != GraphicsQuality.LOW
  val gradEnd = lerp(suggestion.accentColor, Color.Black, 0.2f)

  Surface(
    shape = RoundedCornerShape(visual.cornerRadius),
    color = cardBg,
    border = BorderStroke(if (is3d) 1.2.dp else 1.dp, borderColor),
    shadowElevation = if (is3d && !visual.batterySaver) 3.dp else 1.dp,
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(visual.cornerRadius))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .then(
            if (!is3d) Modifier
            else
              Modifier.drawBehind {
                drawLine(
                  color = visual.resolvedBottomLipColor(),
                  start = Offset(12.dp.toPx(), size.height - 2.dp.toPx()),
                  end = Offset(size.width - 12.dp.toPx(), size.height - 2.dp.toPx()),
                  strokeWidth = 2.5.dp.toPx(),
                )
              },
          )
          .padding(horizontal = 12.dp, vertical = 11.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(13.dp),
        color = Color.Transparent,
        shadowElevation = 3.dp,
        modifier = Modifier.size(42.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier
              .fillMaxSize()
              .background(Brush.linearGradient(listOf(suggestion.accentColor, gradEnd))),
        ) {
          Icon(
            imageVector = suggestion.icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = suggestion.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = titleInk,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = suggestion.roleTag,
          style = MaterialTheme.typography.labelSmall,
          color = mutedInk,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
        contentDescription = "ارسال پرسش",
        tint = suggestion.accentColor,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun ChatBubble(
  message: ChatMessage,
  onReadAloud: (() -> Unit)?,
) {
  val visual = LocalAppVisualConfig.current
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val borderColor = visual.resolvedCardBorder(visual.primaryAccent)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val mutedInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (message.isUser) Arrangement.Start else Arrangement.End,
  ) {
    Surface(
      shape =
        RoundedCornerShape(
          topStart = 18.dp,
          topEnd = 18.dp,
          bottomStart = if (message.isUser) 4.dp else 18.dp,
          bottomEnd = if (message.isUser) 18.dp else 4.dp,
        ),
      color =
        if (message.isUser) Color(0xFF7C3AED).copy(alpha = if (visual.isDarkTheme) 0.34f else 0.16f)
        else cardBg,
      border =
        BorderStroke(
          1.dp,
          if (message.isUser) Color(0xFFA855F7).copy(alpha = 0.55f) else borderColor,
        ),
      tonalElevation = if (message.isUser) 0.dp else 2.dp,
      modifier = Modifier.widthIn(max = 640.dp),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = message.text,
          style = MaterialTheme.typography.bodyMedium,
          color = titleInk,
        )
        if (!message.isUser && onReadAloud != null) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (message.providerLabel.isNotBlank()) {
              Text(
                text = message.providerLabel,
                style = MaterialTheme.typography.labelSmall,
                color = mutedInk,
              )
            } else {
              Spacer(Modifier.width(1.dp))
            }
            IconButton(
              onClick = onReadAloud,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("ai_read_aloud_${message.id}"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "خواندن صوتی پاسخ با Cloud AI TTS",
                tint = IndustrialCyan,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AiTokenQuotaBanner(
  quotaState: AiTokenQuotaState,
  nowMs: Long,
) {
  val visual = LocalAppVisualConfig.current
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val borderColor = visual.resolvedCardBorder(IndustrialCyan)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val mutedInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val is3d = visual.tiles3dEnabled && visual.graphicsQuality != GraphicsQuality.LOW
  val ratio = quotaState.remainingFraction
  val barColor =
    when {
      ratio > 0.45f -> EmeraldEco
      ratio > 0.15f -> ChadormaluAmber
      else -> Color(0xFFEF4444)
    }
  val countdown = AiTokenQuotaManager.formatCountdown(quotaState.nextResetAtMs, nowMs)

  Surface(
    shape = RoundedCornerShape(visual.cornerRadius),
    color = cardBg,
    border = BorderStroke(if (is3d) 1.2.dp else 1.dp, borderColor),
    shadowElevation = if (is3d && !visual.batterySaver) 3.dp else 1.dp,
    modifier = Modifier.fillMaxWidth().testTag("ai_token_quota_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Token,
            contentDescription = null,
            tint = barColor,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "توکن باقی‌مانده: ${AiTokenQuotaManager.formatNumber(quotaState.remainingTokens)} از ${AiTokenQuotaManager.formatNumber(quotaState.dailyLimit)}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = titleInk,
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = IndustrialCyan.copy(alpha = if (visual.isDarkTheme) 0.18f else 0.12f),
          border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Schedule,
              contentDescription = null,
              tint = IndustrialCyan,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = countdown,
              style = MaterialTheme.typography.labelSmall,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = titleInk,
            )
          }
        }
      }

      LinearProgressIndicator(
        progress = { ratio },
        color = barColor,
        trackColor = if (visual.isDarkTheme) Color.White.copy(alpha = 0.12f) else Color(0xFFE2E8F0),
        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "زمان شارژ مجدد: $countdown (هر شب ساعت ۰۰:۰۰)",
          style = MaterialTheme.typography.labelSmall,
          color = mutedInk,
        )
        Text(
          text =
            if (quotaState.requestCountToday > 0) {
              "مصرف امروز: ${AiTokenQuotaManager.formatNumber(quotaState.usedTokens)} (${quotaState.requestCountToday} پیام)"
            } else {
              "سهمیه مصرف روزانه آماده"
            },
          style = MaterialTheme.typography.labelSmall,
          color = mutedInk,
        )
      }
    }
  }
}
