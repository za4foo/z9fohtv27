package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.M3uParsedChannel
import com.example.data.M3uPlaylistParser
import com.example.model.ChannelCategory
import com.example.model.CustomChannelPackage
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanSport
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
internal fun AdminM3uImportDialog(
  customPackages: List<CustomChannelPackage>,
  existingChannelUrls: Set<String>,
  isMutating: Boolean,
  onFetchM3uUrl: suspend (String) -> Result<List<M3uParsedChannel>>,
  onImport: (selected: List<M3uParsedChannel>, category: ChannelCategory, customPackageId: String?) -> Unit,
  onDismiss: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  var useUrlMode by remember { mutableStateOf(true) }
  var m3uUrlInput by remember { mutableStateOf("") }
  var rawM3uInput by remember { mutableStateOf("") }
  var isLoadingUrl by remember { mutableStateOf(false) }
  var parseStatusMessage by remember { mutableStateOf<String?>(null) }
  var isErrorStatus by remember { mutableStateOf(false) }

  var parsedChannels by remember { mutableStateOf<List<M3uParsedChannel>>(emptyList()) }
  var selectedIndices by remember { mutableStateOf<Set<Int>>(emptySet()) }

  val assignableCategories = remember {
    ChannelCategory.entries.filter {
      it != ChannelCategory.ALL && it != ChannelCategory.FAVORITES
    }
  }
  var selectedCategory by remember { mutableStateOf(ChannelCategory.KURDISH) }
  var selectedCustomPackageId by remember { mutableStateOf<String?>(null) }

  fun normalizeUrlKey(url: String): String = url.trim().trimEnd('/').lowercase()

  fun applyParsedResults(results: List<M3uParsedChannel>) {
    parsedChannels = results
    if (results.isEmpty()) {
      selectedIndices = emptySet()
      isErrorStatus = true
      parseStatusMessage = "چ کەناڵێن دروست د ناڤ فایلێ M3U دا نەهاتنە دیتن."
    } else {
      val nonDuplicateIndices =
        results.mapIndexedNotNull { index, entry ->
          if (normalizeUrlKey(entry.streamUrl) in existingChannelUrls) null else index
        }.toSet()
      selectedIndices = nonDuplicateIndices
      val dupCount = results.size - nonDuplicateIndices.size
      isErrorStatus = false
      parseStatusMessage =
        if (dupCount > 0) {
          "${results.size} کەناڵ هاتنە دیتن ($dupCount بەرێ هەنە)."
        } else {
          "${results.size} کەناڵ ب سەرکەفتی هاتنە خواندن."
        }
    }
  }

  val selectedEntries =
    remember(parsedChannels, selectedIndices) {
      parsedChannels.filterIndexed { index, _ -> index in selectedIndices }
    }

  AlertDialog(
    onDismissRequest = { if (!isLoadingUrl && !isMutating) onDismiss() },
    containerColor = MidnightSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextPrimary,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.PlaylistAdd,
          contentDescription = null,
          tint = CyanSport,
        )
        Text(
          text = "ئینانا M3U • Bulk Import",
          style = MaterialTheme.typography.titleLarge,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (useUrlMode) ElectricCrimson else MidnightCard,
            border = BorderStroke(1.dp, if (useUrlMode) ElectricCrimson else GlassStroke),
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { useUrlMode = true },
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = "لینک • M3U URL",
                style = MaterialTheme.typography.labelMedium,
                color = if (useUrlMode) TextPrimary else TextSecondary,
              )
            }
          }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (!useUrlMode) ElectricCrimson else MidnightCard,
            border = BorderStroke(1.dp, if (!useUrlMode) ElectricCrimson else GlassStroke),
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { useUrlMode = false },
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = "دەق • Paste M3U",
                style = MaterialTheme.typography.labelMedium,
                color = if (!useUrlMode) TextPrimary else TextSecondary,
              )
            }
          }
        }

        if (useUrlMode) {
          OutlinedTextField(
            value = m3uUrlInput,
            onValueChange = { m3uUrlInput = it },
            label = { Text("لینکێ M3U / M3U8") },
            placeholder = { Text("https://example.com/playlist.m3u", color = TextMuted) },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_m3u_url_input"),
          )
          Button(
            onClick = {
              if (isLoadingUrl) return@Button
              isLoadingUrl = true
              parseStatusMessage = null
              scope.launch {
                val res = onFetchM3uUrl(m3uUrlInput.trim())
                isLoadingUrl = false
                res
                  .onSuccess { list -> applyParsedResults(list) }
                  .onFailure { err ->
                    isErrorStatus = true
                    parseStatusMessage = err.localizedMessage ?: "بارکرنا لینکی سەرنەکەفت"
                  }
              }
            },
            enabled = m3uUrlInput.trim().startsWith("http", ignoreCase = true) && !isLoadingUrl,
            colors = ButtonDefaults.buttonColors(containerColor = CyanSport),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_m3u_load_url_button"),
          ) {
            if (isLoadingUrl) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MidnightSurface,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("باردبیت...", color = MidnightSurface, fontWeight = FontWeight.Bold)
            } else {
              Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = MidnightSurface)
              Spacer(modifier = Modifier.width(8.dp))
              Text("بارکرنا لینکی • Load URL", color = MidnightSurface, fontWeight = FontWeight.Bold)
            }
          }
        } else {
          OutlinedTextField(
            value = rawM3uInput,
            onValueChange = { rawM3uInput = it },
            label = { Text("دەقێ #EXTM3U ل ڤێرێ دانێ") },
            placeholder = { Text("#EXTM3U\n#EXTINF:-1,Kurdistan24\nhttps://...", color = TextMuted) },
            minLines = 4,
            maxLines = 6,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_m3u_raw_input"),
          )
          OutlinedButton(
            onClick = { applyParsedResults(M3uPlaylistParser.parse(rawM3uInput)) },
            enabled = rawM3uInput.isNotBlank(),
            border = BorderStroke(1.dp, CyanSport),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_m3u_parse_text_button"),
          ) {
            Text("شیکارکرنا دەقی • Parse M3U", color = CyanSport, fontWeight = FontWeight.SemiBold)
          }
        }

        if (!parseStatusMessage.isNullOrBlank()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = (if (isErrorStatus) ElectricCrimson else EmeraldLive).copy(alpha = 0.14f),
            border = BorderStroke(1.dp, (if (isErrorStatus) ElectricCrimson else EmeraldLive).copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = parseStatusMessage.orEmpty(),
              style = MaterialTheme.typography.bodySmall,
              color = if (isErrorStatus) ElectricCrimson else EmeraldLive,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            )
          }
        }

        Text(
          text = "کەتیگۆری بۆ کەناڵێن نوو • Target Category",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          itemsIndexed(assignableCategories) { _, cat ->
            val selected = selectedCategory == cat
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) ElectricCrimson else MidnightCard,
              border = BorderStroke(1.dp, if (selected) ElectricCrimson else GlassStroke),
              modifier =
                Modifier.height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { selectedCategory = cat },
            ) {
              Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                Text(
                  text = cat.labelKu,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (selected) TextPrimary else TextSecondary,
                )
              }
            }
          }
        }

        if (customPackages.isNotEmpty()) {
          Text(
            text = "پاکێجێ تایبەت (ئاختیاری) • Custom Package",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
              val selected = selectedCustomPackageId == null
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) CyanSport.copy(alpha = 0.22f) else MidnightCard,
                border = BorderStroke(1.dp, if (selected) CyanSport else GlassStroke),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { selectedCustomPackageId = null },
              ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                  Text(
                    text = "بێ پاکێج • None",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) CyanSport else TextSecondary,
                  )
                }
              }
            }
            itemsIndexed(customPackages) { _, pkg ->
              val selected = selectedCustomPackageId == pkg.id
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) CyanSport.copy(alpha = 0.22f) else MidnightCard,
                border = BorderStroke(1.dp, if (selected) CyanSport else GlassStroke),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { selectedCustomPackageId = pkg.id },
              ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                  Text(
                    text = pkg.nameKu,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) CyanSport else TextSecondary,
                  )
                }
              }
            }
          }
        }

        if (parsedChannels.isNotEmpty()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${selectedEntries.size} / ${parsedChannels.size} هەڵبژێردرایە",
              style = MaterialTheme.typography.labelMedium,
              color = TextPrimary,
            )
            TextButton(
              onClick = {
                selectedIndices =
                  if (selectedIndices.size == parsedChannels.size) {
                    emptySet()
                  } else {
                    parsedChannels.indices.toSet()
                  }
              },
              modifier = Modifier.height(48.dp),
            ) {
              Text(
                text = if (selectedIndices.size == parsedChannels.size) "لابردنا هەمیان" else "هەڵبژارتنا هەمیان",
                color = CyanSport,
              )
            }
          }

          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            itemsIndexed(parsedChannels) { index, item ->
              val isSelected = index in selectedIndices
              val isDuplicate = normalizeUrlKey(item.streamUrl) in existingChannelUrls
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MidnightCardElevated,
                border = BorderStroke(1.dp, if (isSelected) CyanSport.copy(alpha = 0.6f) else GlassStroke),
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                      selectedIndices =
                        if (isSelected) selectedIndices - index else selectedIndices + index
                    },
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Checkbox(
                    checked = isSelected,
                    onCheckedChange = { checked ->
                      selectedIndices = if (checked) selectedIndices + index else selectedIndices - index
                    },
                    colors =
                      CheckboxDefaults.colors(
                        checkedColor = CyanSport,
                        uncheckedColor = TextSecondary,
                        checkmarkColor = MidnightSurface,
                      ),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Text(
                        text = item.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                      )
                      Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MidnightCard,
                      ) {
                        Text(
                          text = item.qualityBadge,
                          style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                          color = CyanSport,
                          modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                      }
                      if (isDuplicate) {
                        Surface(
                          shape = RoundedCornerShape(6.dp),
                          color = AmberGold.copy(alpha = 0.18f),
                        ) {
                          Text(
                            text = "هەیە",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = AmberGold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                          )
                        }
                      }
                    }
                    Text(
                      text = item.streamUrl,
                      style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                      color = TextMuted,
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
    },
    confirmButton = {
      Button(
        onClick = {
          onImport(selectedEntries, selectedCategory, selectedCustomPackageId)
          onDismiss()
        },
        enabled = selectedEntries.isNotEmpty() && !isMutating && !isLoadingUrl,
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
        modifier = Modifier.height(48.dp).testTag("admin_m3u_confirm_import_button"),
      ) {
        Text("ئینانا ${selectedEntries.size} کەناڵان", color = TextPrimary)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        enabled = !isLoadingUrl && !isMutating,
        modifier = Modifier.height(48.dp),
      ) {
        Text("هەڵوەشاندن", color = TextSecondary)
      }
    },
  )
}
