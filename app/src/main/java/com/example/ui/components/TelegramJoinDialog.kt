package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage

private val TelegramCardSurface = Color(0xFF141625)
private val TelegramCardBorder = Color(0xFF242840)
private val TelegramBlue = Color(0xFF29A9EB)
private val TelegramBlueFold = Color(0xFF1B86C4)
private val TelegramBodyColor = Color(0xFFDCE0F2)
private val TelegramMutedColor = Color(0xFF939AB5)
private val TelegramLaterBg = Color(0xFF191C2E)
private val TelegramLaterBorder = Color(0xFF282C44)

private data class TelegramDialogCopy(
  val title: String,
  val body: String,
  val dontShowAgain: String,
  val joinCta: String,
  val laterCta: String,
)

private fun telegramDialogCopyFor(language: AppLanguage): TelegramDialogCopy =
  when (language) {
    AppLanguage.BADINI ->
      TelegramDialogCopy(
        title = "بەشداری کەنالێ مە ببە",
        body = "بۆ زانینا نوترین پێشهاتان، کەناڵێن نوو، و تایبەتمەندییێن جیاواز، بەشداری کەنالێ مە یێ تلگرامی ببە!",
        dontShowAgain = "جارەکا دی نیشان نەدە",
        joinCta = "Join Telegram",
        laterCta = "پاشتر • Maybe Later",
      )
    AppLanguage.SORANI ->
      TelegramDialogCopy(
        title = "بەشداری کەناڵەکەمان ببە",
        body = "بۆ ئاگاداربوون لە نوێترین گۆڕانکاری، کەناڵە نوێکان و تایبەتمەندییەکان، جۆینی کەناڵی تێلێگراممان ببە!",
        dontShowAgain = "جارێکی تر پیشانی مەدە",
        joinCta = "Join Telegram",
        laterCta = "دواتر • Maybe Later",
      )
    AppLanguage.ARABIC ->
      TelegramDialogCopy(
        title = "انضم إلى قناتنا",
        body = "للاطلاع على آخر التحديثات والقنوات الجديدة والميزات الحصرية، انضم إلى قناتنا على تيليجرام!",
        dontShowAgain = "عدم الإظهار مجدداً",
        joinCta = "انضم إلى تيليجرام",
        laterCta = "لاحقاً",
      )
    AppLanguage.ENGLISH ->
      TelegramDialogCopy(
        title = "Join Our Community",
        body = "Stay connected with the latest updates, new channels, and exclusive features. Join our Telegram channel for instant news and support!",
        dontShowAgain = "Don't Show Again",
        joinCta = "Join Telegram",
        laterCta = "Maybe Later",
      )
  }

@Composable
fun TelegramCommunityJoinDialog(
  language: AppLanguage,
  onJoinTelegram: (dontShowAgain: Boolean) -> Unit,
  onDismiss: (dontShowAgain: Boolean) -> Unit,
) {
  var dontShowAgain by remember { mutableStateOf(false) }
  val copy = remember(language) { telegramDialogCopyFor(language) }

  Dialog(
    onDismissRequest = { onDismiss(dontShowAgain) },
    properties =
      DialogProperties(
        usePlatformDefaultWidth = false,
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
      ),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = TelegramCardSurface,
      border = BorderStroke(1.dp, TelegramCardBorder),
      tonalElevation = 8.dp,
      shadowElevation = 20.dp,
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 24.dp)
          .widthIn(max = 380.dp)
          .testTag("telegram_join_dialog"),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 26.dp),
      ) {
        TelegramPaperPlaneIcon(modifier = Modifier.size(58.dp))

        Spacer(Modifier.height(16.dp))

        Text(
          text = copy.title,
          style =
            MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 22.sp,
            ),
          color = TelegramBlue,
          textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(12.dp))

        Text(
          text = copy.body,
          style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp, fontSize = 14.5.sp),
          color = TelegramBodyColor,
          textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(16.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable(role = Role.Checkbox) { dontShowAgain = !dontShowAgain }
              .padding(horizontal = 10.dp)
              .testTag("telegram_dont_show_row"),
        ) {
          Checkbox(
            checked = dontShowAgain,
            onCheckedChange = null,
            colors =
              CheckboxDefaults.colors(
                checkedColor = TelegramBlue,
                uncheckedColor = TelegramBlue,
                checkmarkColor = Color.White,
              ),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = copy.dontShowAgain,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
            color = TelegramMutedColor,
          )
        }

        Spacer(Modifier.height(16.dp))

        Button(
          onClick = { onJoinTelegram(dontShowAgain) },
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = TelegramBlue,
              contentColor = Color.White,
            ),
          modifier =
            Modifier.fillMaxWidth()
              .height(50.dp)
              .testTag("telegram_join_button"),
        ) {
          Text(
            text = copy.joinCta,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp),
            color = Color.White,
          )
        }

        Spacer(Modifier.height(10.dp))

        OutlinedButton(
          onClick = { onDismiss(dontShowAgain) },
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, TelegramLaterBorder),
          colors =
            ButtonDefaults.outlinedButtonColors(
              containerColor = TelegramLaterBg,
              contentColor = TelegramMutedColor,
            ),
          modifier =
            Modifier.fillMaxWidth()
              .height(48.dp)
              .testTag("telegram_later_button"),
        ) {
          Text(
            text = copy.laterCta,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium, fontSize = 14.5.sp),
            color = TelegramMutedColor,
          )
        }
      }
    }
  }
}

@Composable
private fun TelegramPaperPlaneIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    val outerWing =
      Path().apply {
        moveTo(w * 0.94f, h * 0.14f)
        lineTo(w * 0.06f, h * 0.48f)
        lineTo(w * 0.34f, h * 0.59f)
        lineTo(w * 0.78f, h * 0.29f)
        lineTo(w * 0.44f, h * 0.65f)
        lineTo(w * 0.74f, h * 0.87f)
        close()
      }
    drawPath(path = outerWing, color = TelegramBlue)

    val foldWing =
      Path().apply {
        moveTo(w * 0.34f, h * 0.59f)
        lineTo(w * 0.41f, h * 0.84f)
        lineTo(w * 0.54f, h * 0.72f)
        lineTo(w * 0.44f, h * 0.65f)
        lineTo(w * 0.78f, h * 0.29f)
        close()
      }
    drawPath(path = foldWing, color = TelegramBlueFold)
  }
}
