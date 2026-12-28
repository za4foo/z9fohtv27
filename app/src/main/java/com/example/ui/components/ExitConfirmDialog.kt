package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import kotlinx.coroutines.delay

private val ExitCardSurface = Color(0xFF262A2D)
private val ExitCardBorder = Color(0xFF343A3F)
private val ExitTitleColor = Color(0xFFF3F5F7)
private val ExitBodyColor = Color(0xFFD7DCE0)
private val ExitNoCyan = Color(0xFF00C2E0)
private val ExitYesRed = Color(0xFFE55353)

private data class ExitDialogCopy(
  val title: String,
  val message: String,
  val noLabel: String,
  val yesLabel: String,
  val isRtl: Boolean,
)

private fun exitDialogCopyFor(language: AppLanguage): ExitDialogCopy =
  when (language) {
    AppLanguage.BADINI ->
      ExitDialogCopy(
        title = "دەرچوون",
        message = "ئایا تە دڤێت ژ ئەپڵیکەیشنێ دەربکەڤی؟",
        noLabel = "نەخێر",
        yesLabel = "بەلێ",
        isRtl = true,
      )
    AppLanguage.SORANI ->
      ExitDialogCopy(
        title = "دەرچوون",
        message = "ئایا دەتەوێت لە ئەپڵیکەیشنەکە بچیتە دەرەوە؟",
        noLabel = "نەخێر",
        yesLabel = "بەڵێ",
        isRtl = true,
      )
    AppLanguage.ARABIC ->
      ExitDialogCopy(
        title = "خروج",
        message = "هل تريد الخروج من التطبيق؟",
        noLabel = "لا",
        yesLabel = "نعم",
        isRtl = true,
      )
    AppLanguage.ENGLISH ->
      ExitDialogCopy(
        title = "Exit",
        message = "Do you want to exit the application?",
        noLabel = "No",
        yesLabel = "Yes",
        isRtl = false,
      )
  }

@Composable
fun ExitConfirmationDialog(
  language: AppLanguage,
  onConfirmExit: () -> Unit,
  onDismiss: () -> Unit,
) {
  val copy = remember(language) { exitDialogCopyFor(language) }
  val noFocusRequester = remember { FocusRequester() }
  var noFocused by remember { mutableStateOf(false) }
  var yesFocused by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    delay(80)
    runCatching { noFocusRequester.requestFocus() }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties =
      DialogProperties(
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
        usePlatformDefaultWidth = false,
      ),
  ) {
    CompositionLocalProvider(
      LocalLayoutDirection provides if (copy.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
      Surface(
        shape = RoundedCornerShape(28.dp),
        color = ExitCardSurface,
        border = BorderStroke(1.dp, ExitCardBorder),
        tonalElevation = 8.dp,
        shadowElevation = 20.dp,
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .widthIn(max = 420.dp)
            .testTag("exit_confirm_dialog"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(start = 28.dp, end = 28.dp, top = 28.dp, bottom = 22.dp),
          horizontalAlignment = Alignment.Start,
        ) {
          Text(
            text = copy.title,
            style =
              MaterialTheme.typography.headlineSmall.copy(
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 34.sp,
              ),
            color = ExitTitleColor,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth(),
          )

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = copy.message,
            style =
              MaterialTheme.typography.bodyLarge.copy(
                fontSize = 17.5.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = 28.sp,
              ),
            color = ExitBodyColor,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth(),
          )

          Spacer(modifier = Modifier.height(28.dp))

          // In RTL, Arrangement.End places actions on the visual left:
          // [بەڵێ (red)]  [نەخێر (cyan)] — matching the reference dialog layout.
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier
                  .heightIn(min = 48.dp)
                  .widthIn(min = 68.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (noFocused) ExitNoCyan.copy(alpha = 0.16f) else Color.Transparent)
                  .focusRequester(noFocusRequester)
                  .onFocusChanged { noFocused = it.isFocused }
                  .clickable(role = Role.Button, onClick = onDismiss)
                  .padding(horizontal = 16.dp, vertical = 10.dp)
                  .testTag("exit_dialog_no_button"),
            ) {
              Text(
                text = copy.noLabel,
                style =
                  MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                  ),
                color = ExitNoCyan,
                maxLines = 1,
              )
            }

            Spacer(modifier = Modifier.width(28.dp))

            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier
                  .heightIn(min = 48.dp)
                  .widthIn(min = 68.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (yesFocused) ExitYesRed.copy(alpha = 0.18f) else Color.Transparent)
                  .onFocusChanged { yesFocused = it.isFocused }
                  .clickable(role = Role.Button, onClick = onConfirmExit)
                  .padding(horizontal = 16.dp, vertical = 10.dp)
                  .testTag("exit_dialog_yes_button"),
            ) {
              Text(
                text = copy.yesLabel,
                style =
                  MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                  ),
                color = ExitYesRed,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}
