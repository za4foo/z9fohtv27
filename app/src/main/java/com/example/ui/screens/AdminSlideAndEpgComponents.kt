package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.data.PromoSlidePayloads
import com.example.model.DefaultPromoCatalog
import com.example.model.PromoSlide
import com.example.model.TvChannel
import com.example.model.TvProgram
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanSport
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassFill
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun AdminSlideRowCard(
  slide: PromoSlide,
  isInCloud: Boolean,
  isMutating: Boolean,
  targetChannelName: String,
  onEdit: () -> Unit,
  onToggleStatus: () -> Unit,
  onRequestDeleteOrReset: () -> Unit,
) {
  val isBuiltIn = remember(slide.id) { DefaultPromoCatalog.slides.any { it.id == slide.id } }
  val isPublished = slide.status == "published"
  val statusColor = if (isPublished) EmeraldLive else AmberGold

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().testTag("admin_slide_row_${slide.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MidnightSurface,
          modifier = Modifier.size(width = 78.dp, height = 52.dp),
        ) {
          val context = LocalContext.current
          val request =
            remember(slide.imageUrl, context) {
              ImageRequest.Builder(context)
                .data(slide.imageUrl)
                .size(240, 160)
                .precision(Precision.INEXACT)
                .crossfade(false)
                .build()
            }
          AsyncImage(
            model = request,
            contentDescription = slide.titleKu,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = slide.titleKu,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${slide.categoryTag} • ڕیز ${slide.sortOrder} • $targetChannelName",
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              when {
                !isBuiltIn -> "نوو • Custom"
                isInCloud -> "دەستکاریکری • Modified"
                else -> "بنەڕەت • Built-in"
              },
            style = MaterialTheme.typography.labelSmall,
            color = CyanSport,
          )
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = statusColor.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
        ) {
          Text(
            text = if (isPublished) "بەلاڤکری" else "ڤەشارتی",
            style = MaterialTheme.typography.labelSmall,
            color = statusColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = onToggleStatus,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_slide_toggle_${slide.id}"),
          ) {
            Icon(
              imageVector = if (isPublished) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
              contentDescription = "Toggle visibility ${slide.titleKu}",
              tint = statusColor,
            )
          }
          IconButton(
            onClick = onEdit,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_slide_edit_${slide.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = "Edit ${slide.titleKu}",
              tint = TextPrimary,
            )
          }
        }

        if (!isBuiltIn || isInCloud) {
          IconButton(
            onClick = onRequestDeleteOrReset,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_slide_delete_${slide.id}"),
          ) {
            Icon(
              imageVector = if (isBuiltIn) Icons.Filled.Restore else Icons.Filled.DeleteOutline,
              contentDescription = if (isBuiltIn) "Reset ${slide.titleKu}" else "Delete ${slide.titleKu}",
              tint = if (isBuiltIn) AmberGold else ElectricCrimson,
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun AdminSlideEditorDialog(
  initialSlide: PromoSlide?,
  channels: List<TvChannel>,
  onDismiss: () -> Unit,
  onSave: (
    titleKu: String,
    subtitleKu: String,
    imageUrl: String,
    categoryTag: String,
    targetChannelId: String,
    sortOrder: Int,
    status: String,
  ) -> Unit,
) {
  var titleKu by remember { mutableStateOf(initialSlide?.titleKu ?: "") }
  var subtitleKu by remember { mutableStateOf(initialSlide?.subtitleKu ?: "") }
  var imageUrl by remember {
    mutableStateOf(
      initialSlide?.imageUrl
        ?: "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?q=80&w=1000&auto=format&fit=crop"
    )
  }
  var categoryTag by remember { mutableStateOf(initialSlide?.categoryTag ?: "تایبەت • Featured") }
  var targetChannelId by remember {
    mutableStateOf(initialSlide?.targetChannelId ?: channels.firstOrNull()?.id.orEmpty())
  }
  var sortOrder by remember { mutableIntStateOf(initialSlide?.sortOrder ?: 0) }
  var sortOrderText by remember { mutableStateOf((initialSlide?.sortOrder ?: 0).toString()) }
  var status by remember { mutableStateOf(initialSlide?.status ?: "published") }

  val trimmedTitle = titleKu.trim()
  val trimmedImage = com.example.model.normalizeHttpUrlInput(imageUrl)
  val isTitleValid = trimmedTitle.length in 1..120
  val isImageValid = PromoSlidePayloads.isValidHttpUrl(trimmedImage)
  val isTargetValid = PromoSlidePayloads.isValidId(targetChannelId.trim())
  val isFormValid = isTitleValid && isImageValid && isTargetValid

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextPrimary,
    title = {
      Text(
        text = if (initialSlide == null) "زیادکرنا سلایدێ نوو" else "دەستکاریکرنا سلایدی",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = titleKu,
          onValueChange = { if (it.length <= 120) titleKu = it },
          label = { Text("ناڤنیشانێ سلایدی") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_slide_input_title"),
        )

        OutlinedTextField(
          value = subtitleKu,
          onValueChange = { if (it.length <= 200) subtitleKu = it },
          label = { Text("وەسفا کورت یان لینکێ تەلەگرامێ (https://t.me/...)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_slide_input_subtitle"),
        )

        OutlinedTextField(
          value = imageUrl,
          onValueChange = { if (it.length <= 1000) imageUrl = it },
          label = { Text("لینکێ وێنەی (https://...)") },
          singleLine = true,
          isError = trimmedImage.isNotEmpty() && !isImageValid,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_slide_input_image"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = categoryTag,
            onValueChange = { if (it.length <= 60) categoryTag = it },
            label = { Text("نیشانە / تاگ") },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.weight(1.7f).testTag("admin_slide_input_tag"),
          )
          OutlinedTextField(
            value = sortOrderText,
            onValueChange = { raw ->
              val digits = raw.filter { it.isDigit() }.take(4)
              sortOrderText = digits
              sortOrder = (digits.toIntOrNull() ?: 0).coerceIn(0, 1000)
            },
            label = { Text("ڕیز") },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.weight(0.8f).testTag("admin_slide_input_order"),
          )
        }

        Text(
          text = "کەناڵێ پەیوەست یان تەلەگرام (ل سەر کلیکا PLAY ڤەبیت)",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
        ) {
          item(key = "telegram_channel") {
            val selected = targetChannelId == "telegram_channel"
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (selected) CyanSport.copy(alpha = 0.28f) else MidnightCardElevated,
              border = BorderStroke(1.dp, if (selected) CyanSport else CyanSport.copy(alpha = 0.45f)),
              modifier =
                Modifier.height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { targetChannelId = "telegram_channel" }
                  .testTag("admin_slide_target_telegram"),
            ) {
              Box(
                modifier = Modifier.padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "تەلەگرام • Telegram",
                  style = MaterialTheme.typography.labelMedium,
                  color = TextPrimary,
                  maxLines = 1,
                )
              }
            }
          }
          items(items = channels, key = { it.id }) { ch ->
            val selected = targetChannelId == ch.id
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (selected) DeepCrimson else MidnightCardElevated,
              border = BorderStroke(1.dp, if (selected) ElectricCrimson else GlassStroke),
              modifier =
                Modifier.height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { targetChannelId = ch.id },
            ) {
              Box(
                modifier = Modifier.padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = ch.nameKu,
                  style = MaterialTheme.typography.labelMedium,
                  color = TextPrimary,
                  maxLines = 1,
                )
              }
            }
          }
        }

        StatusSelectorRow(
          status = status,
          onSelectStatus = { status = it },
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            trimmedTitle,
            subtitleKu.trim(),
            trimmedImage,
            categoryTag.trim().ifEmpty { "تایبەت • Featured" },
            targetChannelId.trim(),
            sortOrder,
            status,
          )
        },
        enabled = isFormValid,
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
        modifier = Modifier.height(48.dp).testTag("admin_save_slide_button"),
      ) {
        Text("پاشەکەوتکرن", color = TextPrimary)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp),
      ) {
        Text("هەڵوەشاندن", color = TextSecondary)
      }
    },
  )
}

@Composable
internal fun AdminEpgRowCard(
  program: TvProgram,
  channelName: String = "",
  isMutating: Boolean,
  onEdit: () -> Unit,
  onToggleStatus: () -> Unit,
  onRequestDelete: () -> Unit,
) {
  val isPublished = program.status == "published"
  val statusColor = if (isPublished) EmeraldLive else AmberGold

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().testTag("admin_epg_row_${program.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(shape = RoundedCornerShape(8.dp), color = GlassFill) {
            Text(
              text = "${program.startTime} - ${program.endTime}",
              style = MaterialTheme.typography.labelSmall,
              color = if (program.isLive) EmeraldLive else TextPrimary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          if (channelName.isNotBlank()) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = CyanSport.copy(alpha = 0.16f),
            ) {
              Text(
                text = channelName,
                style = MaterialTheme.typography.labelSmall,
                color = CyanSport,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
              )
            }
          }
          if (program.isLive) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = EmeraldLive.copy(alpha = 0.2f),
            ) {
              Text(
                text = "LIVE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = EmeraldLive,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = statusColor.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
        ) {
          Text(
            text = if (isPublished) "بەلاڤکری" else "ڤەشارتی",
            style = MaterialTheme.typography.labelSmall,
            color = statusColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = program.titleKu,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (program.descriptionKu.isNotBlank()) {
        Text(
          text = program.descriptionKu,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
          color = TextSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = onToggleStatus,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_epg_toggle_${program.id}"),
          ) {
            Icon(
              imageVector = if (isPublished) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
              contentDescription = "Toggle visibility ${program.titleKu}",
              tint = statusColor,
            )
          }
          IconButton(
            onClick = onEdit,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_epg_edit_${program.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = "Edit ${program.titleKu}",
              tint = TextPrimary,
            )
          }
        }

        IconButton(
          onClick = onRequestDelete,
          enabled = !isMutating,
          modifier = Modifier.testTag("admin_epg_delete_${program.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = "Delete ${program.titleKu}",
            tint = ElectricCrimson,
          )
        }
      }
    }
  }
}

@Composable
internal fun AdminEpgEditorDialog(
  channelName: String,
  initialProgram: TvProgram?,
  onDismiss: () -> Unit,
  onSave: (
    titleKu: String,
    titleEn: String,
    startTime: String,
    endTime: String,
    category: String,
    liveNow: Boolean,
    descriptionKu: String,
    descriptionEn: String,
    status: String,
  ) -> Unit,
) {
  var titleKu by remember { mutableStateOf(initialProgram?.titleKu ?: "") }
  var titleEn by remember { mutableStateOf(initialProgram?.titleEn ?: "") }
  var startTime by remember { mutableStateOf(initialProgram?.startTime ?: "18:00") }
  var endTime by remember { mutableStateOf(initialProgram?.endTime ?: "20:00") }
  var category by remember { mutableStateOf(initialProgram?.category ?: "هەواڵ • News") }
  var liveNow by remember { mutableStateOf(initialProgram?.isLive ?: false) }
  var descriptionKu by remember { mutableStateOf(initialProgram?.descriptionKu ?: "") }
  var descriptionEn by remember { mutableStateOf(initialProgram?.descriptionEn ?: "") }
  var status by remember { mutableStateOf(initialProgram?.status ?: "published") }

  val isFormValid =
    titleKu.trim().length in 1..120 &&
      startTime.trim().length in 1..16 &&
      endTime.trim().length in 1..16 &&
      category.trim().length in 1..60

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextPrimary,
    title = {
      Column {
        Text(
          text = if (initialProgram == null) "زێدەکرنا بەرنامەی" else "دەستکاریکرنا بەرنامەی",
          style = MaterialTheme.typography.titleLarge,
        )
        Text(
          text = channelName,
          style = MaterialTheme.typography.bodyMedium,
          color = CyanSport,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = titleKu,
          onValueChange = { if (it.length <= 120) titleKu = it },
          label = { Text("ناڤێ بەرنامەی ب کوردی") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_epg_input_title_ku"),
        )

        OutlinedTextField(
          value = titleEn,
          onValueChange = { if (it.length <= 120) titleEn = it },
          label = { Text("ناڤ ب ئینگلیزی (نەپێدڤی یە)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_epg_input_title_en"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = startTime,
            onValueChange = { if (it.length <= 16) startTime = it },
            label = { Text("دەستپێک (18:00)") },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.weight(1f).testTag("admin_epg_input_start"),
          )
          OutlinedTextField(
            value = endTime,
            onValueChange = { if (it.length <= 16) endTime = it },
            label = { Text("دووماهیک (20:00)") },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.weight(1f).testTag("admin_epg_input_end"),
          )
        }

        OutlinedTextField(
          value = category,
          onValueChange = { if (it.length <= 60) category = it },
          label = { Text("جۆر (هەواڵ، وەرزش، دراما)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_epg_input_category"),
        )

        OutlinedTextField(
          value = descriptionKu,
          onValueChange = { if (it.length <= 300) descriptionKu = it },
          label = { Text("وەسفا بەرنامەی ب کوردی") },
          maxLines = 3,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_epg_input_desc_ku"),
        )

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MidnightCardElevated,
          border = BorderStroke(1.dp, if (liveNow) EmeraldLive else GlassStroke),
          modifier = Modifier.fillMaxWidth().height(54.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "نها پەخش دبیت • Live Now",
              style = MaterialTheme.typography.labelMedium,
              color = if (liveNow) EmeraldLive else TextPrimary,
            )
            Switch(
              checked = liveNow,
              onCheckedChange = { liveNow = it },
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = MidnightSurface,
                  checkedTrackColor = EmeraldLive,
                ),
            )
          }
        }

        StatusSelectorRow(
          status = status,
          onSelectStatus = { status = it },
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            titleKu.trim(),
            titleEn.trim().ifEmpty { titleKu.trim() },
            startTime.trim(),
            endTime.trim(),
            category.trim().ifEmpty { "گشتی • General" },
            liveNow,
            descriptionKu.trim(),
            descriptionEn.trim().ifEmpty { descriptionKu.trim() },
            status,
          )
        },
        enabled = isFormValid,
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
        modifier = Modifier.height(48.dp).testTag("admin_save_epg_button"),
      ) {
        Text("پاشەکەوتکرن", color = TextPrimary)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp),
      ) {
        Text("هەڵوەشاندن", color = TextSecondary)
      }
    },
  )
}
