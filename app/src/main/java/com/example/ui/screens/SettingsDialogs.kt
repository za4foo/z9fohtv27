package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import com.example.model.MediaLanguageOption
import com.example.model.SubtitleEdgeType
import com.example.model.SubtitleFontFamily
import com.example.model.SubtitleStyleConfig
import com.example.ui.theme.CyanSport
import com.example.ui.theme.NeonPurple

enum class ParentalPinMode {
  SET_PIN,
  VERIFY_DISABLE,
  VERIFY_UNLOCK,
}

@Composable
fun SelectLanguageDialog(
  currentLanguage: AppLanguage,
  onSelect: (AppLanguage) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Text(
        text =
          when (currentLanguage) {
            AppLanguage.ENGLISH -> "Select Language"
            AppLanguage.ARABIC -> "اختر اللغة"
            else -> "زمانێ بەرنامەی هەلبژێرە"
          },
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AppLanguage.entries.forEach { lang ->
          val selected = lang == currentLanguage
          DialogRadioRow(
            label = lang.label,
            selected = selected,
            tag = "lang_option_${lang.code}",
            onClick = {
              onSelect(lang)
              onDismiss()
            },
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
        Text(
          text =
            when (currentLanguage) {
              AppLanguage.ENGLISH -> "Close"
              AppLanguage.ARABIC -> "إغلاق"
              else -> "داخستن"
            },
          color = MaterialTheme.colorScheme.primary,
        )
      }
    },
  )
}

@Composable
fun SelectThemeDialog(
  currentTheme: AppThemeMode,
  language: AppLanguage,
  onSelect: (AppThemeMode) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Text(
        text =
          when (language) {
            AppLanguage.ENGLISH -> "Select Theme"
            AppLanguage.ARABIC -> "اختر المظهر"
            else -> "ڕووکارێ بەرنامەی"
          },
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AppThemeMode.entries.forEach { mode ->
          DialogRadioRow(
            label = mode.localizedLabel(language),
            selected = mode == currentTheme,
            tag = "theme_option_${mode.code}",
            onClick = {
              onSelect(mode)
              onDismiss()
            },
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
        Text(
          text =
            when (language) {
              AppLanguage.ENGLISH -> "Close"
              AppLanguage.ARABIC -> "إغلاق"
              else -> "داخستن"
            },
          color = MaterialTheme.colorScheme.primary,
        )
      }
    },
  )
}

@Composable
fun PreferredMediaLanguageDialog(
  title: String,
  options: List<MediaLanguageOption>,
  selectedCode: String,
  onSelect: (MediaLanguageOption) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp),
    ) {
      Column(modifier = Modifier.padding(vertical = 18.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp),
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
          items(items = options, key = { it.code }) { option ->
            DialogRadioRow(
              label = option.label,
              selected = option.code.equals(selectedCode, ignoreCase = true),
              tag = "media_lang_${option.code}",
              onClick = {
                onSelect(option)
                onDismiss()
              },
              modifier = Modifier.padding(horizontal = 10.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun MaxDownloadsDialog(
  currentMax: Int,
  language: AppLanguage,
  onSelect: (Int) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Text(
        text =
          when (language) {
            AppLanguage.ENGLISH -> "Max Simultaneous Downloads"
            AppLanguage.ARABIC -> "الحد الأقصى للتنزيلات المتزامنة"
            else -> "زۆرترین داگرتنا هەڤدەم"
          },
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        (1..4).forEach { count ->
          DialogRadioRow(
            label = "$count",
            selected = count == currentMax,
            tag = "max_downloads_$count",
            onClick = {
              onSelect(count)
              onDismiss()
            },
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
        Text(
          text =
            when (language) {
              AppLanguage.ENGLISH -> "Close"
              AppLanguage.ARABIC -> "إغلاق"
              else -> "داخستن"
            },
          color = MaterialTheme.colorScheme.primary,
        )
      }
    },
  )
}

@Composable
fun ParentalPinDialog(
  mode: ParentalPinMode,
  language: AppLanguage,
  onConfirmPin: (String) -> Boolean,
  onDismiss: () -> Unit,
) {
  var pin by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  val title =
    when (mode) {
      ParentalPinMode.SET_PIN ->
        when (language) {
          AppLanguage.ENGLISH -> "Enable Parental Controls"
          AppLanguage.ARABIC -> "تفعيل الرقابة الأبوية"
          else -> "چالاککرنا کۆنترۆڵا خێزانێ"
        }
      ParentalPinMode.VERIFY_DISABLE ->
        when (language) {
          AppLanguage.ENGLISH -> "Disable Parental Controls"
          AppLanguage.ARABIC -> "إيقاف الرقابة الأبوية"
          else -> "گرتنا کۆنترۆڵا خێزانێ"
        }
      ParentalPinMode.VERIFY_UNLOCK ->
        when (language) {
          AppLanguage.ENGLISH -> "Parental Lock"
          AppLanguage.ARABIC -> "قفل الرقابة الأبوية"
          else -> "قوفلا کۆنترۆڵا خێزانێ"
        }
    }

  val subtitle =
    when (mode) {
      ParentalPinMode.SET_PIN ->
        when (language) {
          AppLanguage.ENGLISH -> "Choose a 4-digit PIN code to protect VOD playback."
          AppLanguage.ARABIC -> "اختر رمز PIN مكوّناً من 4 أرقام لحماية تشغيل الأفلام والمسلسلات."
          else -> "کۆدەکێ ٤ ژمارەیی هەلبژێرە بۆ پاراستنا فلیمان."
        }
      ParentalPinMode.VERIFY_DISABLE ->
        when (language) {
          AppLanguage.ENGLISH -> "Enter your 4-digit PIN code to turn off Parental Controls."
          AppLanguage.ARABIC -> "أدخل رمز PIN المكوّن من 4 أرقام لإيقاف الرقابة الأبوية."
          else -> "کۆدێ خۆ یێ ٤ ژمارەیی بنڤیسە دا کۆنترۆڵا خێزانێ بگری."
        }
      ParentalPinMode.VERIFY_UNLOCK ->
        when (language) {
          AppLanguage.ENGLISH -> "Enter your 4-digit PIN to watch this content."
          AppLanguage.ARABIC -> "أدخل رمز PIN المكوّن من 4 أرقام لمشاهدة هذا المحتوى."
          else -> "کۆدێ ٤ ژمارەیی بنڤیسە دا ڤی ناڤەڕۆکی ببینی."
        }
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = pin,
          onValueChange = { raw ->
            val digits = raw.filter { it.isDigit() }.take(4)
            pin = digits
            errorText = null
          },
          label = {
            Text(
              when (language) {
                AppLanguage.ARABIC -> "رمز PIN (4 أرقام)"
                else -> "4-Digit PIN"
              }
            )
          },
          singleLine = true,
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          isError = errorText != null,
          modifier = Modifier.fillMaxWidth().testTag("parental_pin_input"),
        )
        if (!errorText.isNullOrBlank()) {
          Text(
            text = errorText!!,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (pin.length != 4) {
            errorText =
              when (language) {
                AppLanguage.ENGLISH -> "Please enter 4 digits"
                AppLanguage.ARABIC -> "يرجى إدخال 4 أرقام"
                else -> "هیڤیدارین ٤ ژماران بنڤیسە"
              }
          } else {
            val ok = onConfirmPin(pin)
            if (ok) {
              onDismiss()
            } else {
              errorText =
                when (language) {
                  AppLanguage.ENGLISH -> "Incorrect PIN code"
                  AppLanguage.ARABIC -> "رمز PIN غير صحيح"
                  else -> "کۆدێ نهێنی خەلەتە"
                }
            }
          }
        },
        modifier = Modifier.height(48.dp).testTag("parental_pin_confirm_button"),
      ) {
        Text(
          when (language) {
            AppLanguage.ENGLISH -> "Confirm"
            AppLanguage.ARABIC -> "تأكيد"
            else -> "تەمام"
          }
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
        Text(
          when (language) {
            AppLanguage.ENGLISH -> "Cancel"
            AppLanguage.ARABIC -> "إلغاء"
            else -> "پاشگەزبوون"
          }
        )
      }
    },
  )
}

@Composable
fun ClearAllDataDialog(
  language: AppLanguage,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    icon = {
      Icon(
        imageVector = Icons.Filled.WarningAmber,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(32.dp),
      )
    },
    title = {
      Text(
        text =
          when (language) {
            AppLanguage.ENGLISH -> "Clear All Data?"
            AppLanguage.ARABIC -> "مسح جميع البيانات؟"
            else -> "ژێبرنا هەمی داتایان؟"
          },
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
    },
    text = {
      Text(
        text =
          when (language) {
            AppLanguage.ENGLISH ->
              "This will reset all app preferences, subtitle styles, theme, and cached files back to defaults."
            AppLanguage.ARABIC ->
              "سيؤدي هذا إلى إعادة ضبط جميع تفضيلات التطبيق وأنماط الترجمة والمظهر والملفات المؤقتة إلى الإعدادات الافتراضية."
            else ->
              "هەمی ڕێکخستنێن بەرنامەی، ستایلێ ژێرنڤیسان، ڕووکار و فایڵێن کاش دێ هێنە ژێبرن."
          },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    },
    confirmButton = {
      Button(
        onClick = {
          onConfirm()
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.height(48.dp).testTag("confirm_clear_all_data_button"),
      ) {
        Text(
          text =
            when (language) {
              AppLanguage.ENGLISH -> "Clear All Data"
              AppLanguage.ARABIC -> "مسح الكل"
              else -> "ژێبرن"
            },
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
        Text(
          when (language) {
            AppLanguage.ENGLISH -> "Cancel"
            AppLanguage.ARABIC -> "إلغاء"
            else -> "پاشگەزبوون"
          }
        )
      }
    },
  )
}

@Composable
fun AdvancedSubtitleSettingsDialog(
  initialStyle: SubtitleStyleConfig,
  onSaveStyle: (SubtitleStyleConfig) -> Unit,
  onDismiss: () -> Unit,
) {
  var fontFamily by remember(initialStyle) { mutableStateOf(initialStyle.fontFamily) }
  var textSize by remember(initialStyle) { mutableFloatStateOf(initialStyle.textSizePercent.toFloat()) }
  var textColorHex by remember(initialStyle) { mutableLongStateOf(initialStyle.textColorHex) }
  var textOpacity by remember(initialStyle) { mutableFloatStateOf(initialStyle.textOpacityPercent.toFloat()) }
  var edgeType by remember(initialStyle) { mutableStateOf(initialStyle.edgeType) }
  var backgroundOpacity by remember(initialStyle) { mutableFloatStateOf(initialStyle.backgroundOpacityPercent.toFloat()) }
  var verticalPosition by remember(initialStyle) { mutableFloatStateOf(initialStyle.verticalPositionPercent.toFloat()) }

  val currentDraft =
    SubtitleStyleConfig(
      fontFamily = fontFamily,
      textSizePercent = textSize.toInt(),
      textColorHex = textColorHex,
      textOpacityPercent = textOpacity.toInt(),
      edgeType = edgeType,
      backgroundOpacityPercent = backgroundOpacity.toInt(),
      verticalPositionPercent = verticalPosition.toInt(),
    )

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth().heightIn(max = 640.dp),
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = "Advanced Subtitle Settings",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = Color(0xFF9D7BFF),
        )

        // Live preview cinema strip
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(68.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Color(0xFF0A0B12))
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
              .padding(horizontal = 10.dp),
          contentAlignment = Alignment.BottomCenter,
        ) {
          val previewFont =
            when (fontFamily) {
              SubtitleFontFamily.DEFAULT -> FontFamily.Default
              SubtitleFontFamily.SANS -> FontFamily.SansSerif
              SubtitleFontFamily.SERIF -> FontFamily.Serif
              SubtitleFontFamily.MONO -> FontFamily.Monospace
            }
          val previewShadow =
            when (edgeType) {
              SubtitleEdgeType.NONE -> null
              SubtitleEdgeType.OUTLINE -> Shadow(color = Color.Black, blurRadius = 4f)
              SubtitleEdgeType.SHADOW -> Shadow(color = Color.Black, blurRadius = 10f)
            }
          val bottomOffset = (6 + (verticalPosition * 0.75f)).dp
          Box(
            modifier =
              Modifier
                .padding(bottom = bottomOffset)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = backgroundOpacity / 100f))
                .padding(horizontal = 8.dp, vertical = 3.dp),
          ) {
            Text(
              text = "z9fohTV Subtitle Preview • نموونا ژێرنڤیسان",
              fontFamily = previewFont,
              fontSize = (13f * (textSize / 100f)).coerceIn(9f, 22f).sp,
              color = Color(textColorHex).copy(alpha = textOpacity / 100f),
              style = MaterialTheme.typography.bodyMedium.copy(shadow = previewShadow),
              textAlign = TextAlign.Center,
              maxLines = 1,
            )
          }
        }

        // FONT FAMILY
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "FONT FAMILY",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SubtitleFontFamily.entries.forEach { family ->
              val selected = fontFamily == family
              SubtitleOptionPill(
                label = family.label,
                selected = selected,
                tag = "subtitle_font_${family.code}",
                onClick = { fontFamily = family },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        // TEXT SIZE
        SubtitleSliderBlock(
          label = "TEXT SIZE",
          valueText = "${textSize.toInt()}%",
          value = textSize,
          valueRange = 50f..200f,
          steps = 14,
          onValueChange = { textSize = it },
        )

        // TEXT COLOR
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "TEXT COLOR",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            SubtitleStyleConfig.PRESET_COLORS.forEachIndexed { idx, hex ->
              val selected = textColorHex == hex
              Box(
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(hex))
                    .border(
                      width = if (selected) 3.dp else 1.5.dp,
                      color = if (selected) CyanSport else MaterialTheme.colorScheme.outline,
                      shape = CircleShape,
                    )
                    .clickable { textColorHex = hex }
                    .testTag("subtitle_color_$idx"),
                contentAlignment = Alignment.Center,
              ) {
                if (selected) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Selected Color",
                    tint = if (hex == 0xFFFFFFFFL || hex == 0xFFEAB308L) Color.Black else Color.White,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }

        // TEXT OPACITY
        SubtitleSliderBlock(
          label = "TEXT OPACITY",
          valueText = "${textOpacity.toInt()}%",
          value = textOpacity,
          valueRange = 25f..100f,
          steps = 14,
          onValueChange = { textOpacity = it },
        )

        // EDGE TYPE
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "EDGE TYPE",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SubtitleEdgeType.entries.forEach { edge ->
              val selected = edgeType == edge
              SubtitleOptionPill(
                label = edge.label,
                selected = selected,
                tag = "subtitle_edge_${edge.code}",
                onClick = { edgeType = edge },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        // BACKGROUND OPACITY
        SubtitleSliderBlock(
          label = "BACKGROUND OPACITY",
          valueText = "${backgroundOpacity.toInt()}%",
          value = backgroundOpacity,
          valueRange = 0f..100f,
          steps = 19,
          onValueChange = { backgroundOpacity = it },
        )

        // VERTICAL POSITION
        SubtitleSliderBlock(
          label = "VERTICAL POSITION",
          valueText = "${verticalPosition.toInt()}%",
          value = verticalPosition,
          valueRange = 0f..30f,
          steps = 29,
          onValueChange = { verticalPosition = it },
        )

        // Footer Actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text("Cancel")
          }
          Button(
            onClick = {
              onSaveStyle(currentDraft)
              onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("subtitle_save_button"),
          ) {
            Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
private fun DialogRadioRow(
  label: String,
  selected: Boolean,
  tag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .heightIn(min = 50.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable { onClick() }
        .padding(horizontal = 10.dp, vertical = 4.dp)
        .testTag(tag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    RadioButton(
      selected = selected,
      onClick = null,
      colors =
        RadioButtonDefaults.colors(
          selectedColor = Color(0xFF26A69A),
          unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun SubtitleOptionPill(
  label: String,
  selected: Boolean,
  tag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (selected) NeonPurple else MaterialTheme.colorScheme.surfaceVariant,
    border =
      BorderStroke(
        width = 1.dp,
        color = if (selected) Color(0xFF9D7BFF) else MaterialTheme.colorScheme.outline,
      ),
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .height(44.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable { onClick() }
        .testTag(tag),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        ),
        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun SubtitleSliderBlock(
  label: String,
  valueText: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  steps: Int,
  onValueChange: (Float) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = valueText,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = Color(0xFF448AFF),
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = valueRange,
      steps = steps,
      colors =
        SliderDefaults.colors(
          thumbColor = NeonPurple,
          activeTrackColor = NeonPurple,
          inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    )
  }
}
