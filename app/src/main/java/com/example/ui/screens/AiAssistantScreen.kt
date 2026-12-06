package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.AiResponseState
import com.example.viewmodel.ChatMessage

private val suggestedPrompts =
  listOf(
    "تفاوت مد احتراق Premix و Diffusion، نقش IGV و شستشوی کمپرسور Offline/Online در توربین گاز چیست؟",
    "وظیفه سیستم جکینگ، ترنینگ‌گیر (Cool-Down ۲۴ ساعته) و پایش لرزش TSI چیست؟",
    "تفاوت نیروگاه خورشیدی متصل به شبکه و مستقل از شبکه و اثر دما بر پنل چیست؟",
    "مشخصات نیروگاه سیکل ترکیبی سرو، کندانسور هوایی ACC و سیستم CCW چیست؟",
    "زنجیره تولید گندله‌سازی تا فولادسازی و کوره قوس EAF اردکان را توضیح بده",
    "اصطلاحات Turning Gear، Lockout، Trip و SCADA در نیروگاه چه معنایی دارند؟",
  )

@Composable
fun AiAssistantScreen(
  viewModel: AiAssistantViewModel,
  pendingPrompt: String?,
  onConsumePendingPrompt: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val messages by viewModel.messages.collectAsStateWithLifecycle()
  val responseState by viewModel.responseState.collectAsStateWithLifecycle()
  var inputText by rememberSaveable { mutableStateOf("") }
  val listState = rememberLazyListState()

  LaunchedEffect(pendingPrompt) {
    if (!pendingPrompt.isNullOrBlank()) {
      viewModel.sendMessage(pendingPrompt)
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
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 920.dp).fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Header status bar
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Column {
              Text(
                text = "دستیار هوشمند چادرملو",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "پاسخگویی تخصصی درباره واحدها و تجهیزات",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          if (messages.isNotEmpty()) {
            TextButton(
              onClick = { viewModel.clearChat() },
              enabled = !isBusy,
              modifier = Modifier.testTag("clear_ai_chat_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteSweep,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("گفتگوی جدید", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }

      // Messages or welcome prompts
      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (messages.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(22.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
              tonalElevation = 1.dp,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = "سؤال مهندسی یا فنی خود را بپرسید",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "می‌توانید درباره مجتمع معدنی، گندله‌سازی، احیا مستقیم، فولادسازی، نیروگاه سرو یا کد تجهیزات کتابخانه سؤال بپرسید.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                suggestedPrompts.forEachIndexed { index, prompt ->
                  AssistChip(
                    onClick = { viewModel.sendMessage(prompt) },
                    label = {
                      Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodySmall,
                      )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("ai_quick_prompt_$index"),
                  )
                }
              }
            }
          }
        }

        items(messages, key = { it.id }) { msg ->
          ChatBubble(message = msg)
        }

        if (responseState is AiResponseState.Streaming) {
          item(key = "streaming_reply") {
            val streamText = (responseState as AiResponseState.Streaming).text
            ChatBubble(
              message = ChatMessage(id = "streaming", isUser = false, text = streamText),
            )
          }
        } else if (responseState is AiResponseState.Loading) {
          item(key = "loading_reply") {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.padding(end = 48.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                )
                Text(
                  text = "در حال تحلیل و نگارش پاسخ...",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        if (responseState is AiResponseState.Error) {
          item(key = "error_banner") {
            val errorMsg = (responseState as AiResponseState.Error).message
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.errorContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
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
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                  )
                  Text(
                    text = errorMsg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                  )
                }
                val lastUserMsg = messages.lastOrNull { it.isUser }?.text
                if (!lastUserMsg.isNullOrBlank()) {
                  OutlinedButton(
                    onClick = { viewModel.sendMessage(lastUserMsg) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("ai_retry_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Refresh,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تلاش مجدد", style = MaterialTheme.typography.labelMedium)
                  }
                }
              }
            }
          }
        }
      }

      // Prompt Composer
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = inputText,
          onValueChange = { inputText = it },
          placeholder = { Text("پرسش خود را بنویسید...") },
          maxLines = 4,
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
        )
        FilledIconButton(
          onClick = {
            val toSend = inputText.trim()
            if (toSend.isNotEmpty()) {
              inputText = ""
              viewModel.sendMessage(toSend)
            }
          },
          enabled = inputText.isNotBlank() && !isBusy,
          colors =
            IconButtonDefaults.filledIconButtonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.size(52.dp).testTag("ai_send_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = "ارسال پیام به دستیار هوش مصنوعی",
          )
        }
      }
    }
  }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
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
        if (message.isUser) {
          MaterialTheme.colorScheme.primaryContainer
        } else {
          MaterialTheme.colorScheme.surface
        },
      border =
        if (message.isUser) {
          null
        } else {
          BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        },
      tonalElevation = if (message.isUser) 0.dp else 2.dp,
      modifier = Modifier.widthIn(max = 620.dp),
    ) {
      Text(
        text = message.text,
        style = MaterialTheme.typography.bodyMedium,
        color =
          if (message.isUser) {
            MaterialTheme.colorScheme.onPrimaryContainer
          } else {
            MaterialTheme.colorScheme.onSurface
          },
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      )
    }
  }
}
