package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.model.AppNotificationConfig
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanSport
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassFill
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TealBadgeBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun AdminBroadcastNotificationCard(
  currentConfig: AppNotificationConfig,
  isMutating: Boolean,
  onSendNotification: (title: String, message: String) -> Unit,
  onClearNotification: () -> Unit,
  onPreviewNotification: (AppNotificationConfig) -> Unit,
) {
  val defaultTitle = "ئاگاداریا زافو تیڤی"
  var title by remember { mutableStateOf(currentConfig.titleKu.ifBlank { defaultTitle }) }
  var message by remember { mutableStateOf(currentConfig.messageKu) }

  LaunchedEffect(currentConfig) {
    if (currentConfig.titleKu.isNotBlank()) {
      title = currentConfig.titleKu
    }
    if (currentConfig.messageKu.isNotBlank() || !currentConfig.enabled) {
      message = currentConfig.messageKu
    }
  }

  val cleanTitle = title.trim().ifBlank { defaultTitle }.take(120)
  val cleanMessage = message.trim().take(600)
  val canSend = !isMutating && cleanMessage.isNotEmpty()

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightCard,
      border =
        BorderStroke(
          width = 1.dp,
          color = if (currentConfig.enabled) EmeraldLive.copy(alpha = 0.55f) else AmberGold.copy(alpha = 0.45f),
        ),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = AmberGold)
            Text(
              text = "بەشێ ئاگاداریان • Notification",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }

          Surface(
            shape = RoundedCornerShape(50.dp),
            color = if (currentConfig.enabled) TealBadgeBg else GlassFill,
            border =
              BorderStroke(
                1.dp,
                if (currentConfig.enabled) EmeraldLive.copy(alpha = 0.5f) else GlassStroke,
              ),
          ) {
            Text(
              text = if (currentConfig.enabled) "چالاکە" else "ڕاوەستیایە",
              style = MaterialTheme.typography.labelSmall,
              color = if (currentConfig.enabled) EmeraldLive else TextSecondary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        Text(
          text =
            "تشتەکێ بنڤیسە دەربارەی بەرنامەی و بۆ هەمی خەلکی فرێکە. دەمێ فرێدکەی دێ وەک ئاگاداری (Notification) و پەنجەرە لسەر شاشەیا هەمی بکارهێنەران دەرکەڤیت.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )

        if (currentConfig.enabled && currentConfig.messageKu.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MidnightCardElevated,
            border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "ئاگاداریا نها ل سەر کارێ:",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldLive,
              )
              Text(
                text = currentConfig.titleKu.ifBlank { defaultTitle },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
              )
              Text(
                text = currentConfig.messageKu,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
          }
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightCard,
      border = BorderStroke(1.dp, GlassStroke),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = { if (it.length <= 120) title = it },
          label = { Text("سەردێرێ ئاگاداریێ (Title)") },
          placeholder = { Text(defaultTitle, color = TextMuted) },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_notification_title"),
        )

        OutlinedTextField(
          value = message,
          onValueChange = { if (it.length <= 600) message = it },
          label = { Text("دەقێ ئاگاداریێ دەربارەی بەرنامەی (Message)") },
          placeholder = {
            Text(
              "بۆ نموونە: کەناڵێن نوو یێن وەرزشی و فلم هاتنە زێدەکرن، یان نویکرنا گرنگ بەردەستە...",
              color = TextMuted,
              fontSize = 13.sp,
            )
          },
          minLines = 4,
          maxLines = 8,
          supportingText = {
            Text(
              text = "${message.length}/600",
              style = MaterialTheme.typography.labelSmall,
              color = TextMuted,
            )
          },
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_notification_message"),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = {
          onPreviewNotification(
            AppNotificationConfig(
              enabled = true,
              notificationId = "preview",
              titleKu = cleanTitle,
              messageKu = cleanMessage.ifBlank { "نموونەیا ئاگاداریا زافو تیڤی بۆ بکارهێنەران." },
            )
          )
        },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyanSport),
        modifier = Modifier.weight(1f).height(50.dp).testTag("admin_notification_preview_btn"),
      ) {
        Icon(Icons.Filled.Preview, contentDescription = null, tint = CyanSport, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("پێشدیتن", color = CyanSport, maxLines = 1)
      }

      OutlinedButton(
        onClick = {
          message = ""
          onClearNotification()
        },
        enabled = !isMutating && (currentConfig.enabled || message.isNotBlank()),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, TextSecondary.copy(alpha = 0.5f)),
        modifier = Modifier.weight(1f).height(50.dp).testTag("admin_notification_clear_btn"),
      ) {
        Icon(
          Icons.Filled.DeleteOutline,
          contentDescription = null,
          tint = TextSecondary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text("ڤەشارتن", color = TextSecondary, maxLines = 1)
      }
    }

    Button(
      onClick = { onSendNotification(cleanTitle, cleanMessage) },
      enabled = canSend,
      shape = RoundedCornerShape(16.dp),
      colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
      modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_notification_send_btn"),
    ) {
      Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = TextPrimary)
      Spacer(Modifier.width(8.dp))
      Text(
        text = "فرێکرنا ئاگاداریێ بۆ هەمی خەلکی",
        color = TextPrimary,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
internal fun AdminBroadcastNotificationDialog(
  notificationConfig: AppNotificationConfig,
  language: AppLanguage,
  isPreview: Boolean = false,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    properties =
      DialogProperties(
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
      ),
    containerColor = MidnightSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    icon = {
      Box(
        modifier =
          Modifier.size(56.dp)
            .clip(CircleShape)
            .background(AmberGold.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Campaign,
          contentDescription = "Notification",
          tint = AmberGold,
          modifier = Modifier.size(30.dp),
        )
      }
    },
    title = {
      Text(
        text = notificationConfig.titleKu.ifBlank { "ئاگاداریا زافو تیڤی" },
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
    },
    text = {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MidnightCardElevated,
        border = BorderStroke(1.dp, GlassStroke),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = notificationConfig.messageKu,
          style = MaterialTheme.typography.bodyLarge,
          color = TextPrimary,
          modifier = Modifier.padding(14.dp),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("broadcast_notification_ok_btn"),
      ) {
        Text(
          text =
            if (isPreview) {
              when (language) {
                AppLanguage.ENGLISH -> "Close Preview"
                AppLanguage.ARABIC -> "إغلاق المعاينة"
                else -> "گرتنا پێشدیتنێ"
              }
            } else {
              when (language) {
                AppLanguage.ENGLISH -> "OK, Got It"
                AppLanguage.ARABIC -> "حسناً، فهمت"
                else -> "باشە • تێگەهشتم"
              }
            },
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
        )
      }
    },
  )
}
