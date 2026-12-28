package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VodFirestorePayloads
import com.example.model.StreamServerOption
import com.example.model.normalizeHttpUrlInput
import com.example.ui.theme.CyanSport
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun AdminSeriesSeasonsEditorCard(
  seasonEpisodes: List<StreamServerOption>,
  onAddEpisode: (StreamServerOption) -> Unit,
  onRemoveEpisode: (String) -> Unit,
) {
  val existingSeasons =
    remember(seasonEpisodes) {
      seasonEpisodes.mapNotNull { it.season }.distinct().sorted().ifEmpty { listOf(1) }
    }
  var extraMaxSeason by remember { mutableIntStateOf(existingSeasons.maxOrNull() ?: 1) }
  val allSeasons =
    remember(existingSeasons, extraMaxSeason) {
      ((existingSeasons + (1..extraMaxSeason))).distinct().sorted()
    }
  var selectedSeason by remember { mutableIntStateOf(allSeasons.firstOrNull() ?: 1) }

  val episodesInSelectedSeason =
    remember(seasonEpisodes, selectedSeason) {
      seasonEpisodes
        .filter { it.season == selectedSeason }
        .sortedBy { it.episode ?: Int.MAX_VALUE }
    }
  val suggestedEpNum =
    remember(episodesInSelectedSeason) {
      ((episodesInSelectedSeason.maxOfOrNull { it.episode ?: 0 } ?: 0) + 1).toString()
    }

  var epNumberText by remember(selectedSeason, suggestedEpNum) { mutableStateOf(suggestedEpNum) }
  var epTitle by remember { mutableStateOf("") }
  var epStreamUrl by remember { mutableStateOf("") }
  var epUrlError by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(existingSeasons) {
    val maxExisting = existingSeasons.maxOrNull() ?: 1
    if (maxExisting > extraMaxSeason) {
      extraMaxSeason = maxExisting
    }
  }

  val fieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedBorderColor = CyanSport,
      unfocusedBorderColor = GlassStroke,
      focusedTextColor = TextPrimary,
      unfocusedTextColor = TextPrimary,
      focusedLabelColor = CyanSport,
      unfocusedLabelColor = TextSecondary,
      cursorColor = CyanSport,
    )

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MidnightCardElevated,
    border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth().testTag("admin_series_seasons_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.FolderCopy,
            contentDescription = null,
            tint = CyanSport,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "سیزن و حەڵقە (${existingSeasons.size} سیزن • ${seasonEpisodes.size} حەڵقە)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
          )
        }
      }

      // Season chips + "+ New Season" button
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        allSeasons.forEach { seasonNum ->
          val active = seasonNum == selectedSeason
          val count = seasonEpisodes.count { it.season == seasonNum }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (active) DeepCrimson else MidnightCard,
            border = BorderStroke(1.dp, if (active) ElectricCrimson else GlassStroke),
            modifier =
              Modifier
                .height(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { selectedSeason = seasonNum }
                .testTag("admin_season_chip_$seasonNum"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "S$seasonNum" + if (count > 0) " ($count)" else "",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = CyanSport.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.6f)),
          modifier =
            Modifier
              .height(40.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable {
                val nextSeason = (allSeasons.maxOrNull() ?: 1) + 1
                extraMaxSeason = nextSeason
                selectedSeason = nextSeason
              }
              .testTag("admin_add_season_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = null,
              tint = CyanSport,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "سیزنێ نوو",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = CyanSport,
            )
          }
        }
      }

      // Existing episodes in selected season
      if (episodesInSelectedSeason.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          episodesInSelectedSeason.forEach { ep ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MidnightCard,
              border = BorderStroke(1.dp, GlassStroke),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "S${ep.season} • E${ep.episode}  ${ep.episodeTitle.ifBlank { ep.name }}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = ep.streamUrl,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                IconButton(
                  onClick = { onRemoveEpisode(ep.id) },
                  modifier = Modifier.testTag("admin_remove_episode_${ep.season}_${ep.episode}"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete episode",
                    tint = ElectricCrimson,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Add episode inputs for selectedSeason
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = epNumberText,
          onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) epNumberText = it },
          label = { Text("ژمارە (Ep)") },
          singleLine = true,
          colors = fieldColors,
          modifier = Modifier.weight(0.32f).testTag("admin_episode_number_input"),
        )
        OutlinedTextField(
          value = epTitle,
          onValueChange = { if (it.length <= 60) epTitle = it },
          label = { Text("ناڤێ حەڵقێ (نەپێدڤی)") },
          singleLine = true,
          colors = fieldColors,
          modifier = Modifier.weight(0.68f).testTag("admin_episode_title_input"),
        )
      }

      OutlinedTextField(
        value = epStreamUrl,
        onValueChange = {
          if (it.length <= 1000) epStreamUrl = it
          epUrlError = null
        },
        label = { Text("لینکێ S$selectedSeason • E${epNumberText.ifBlank { "1" }} (.mp4 / .m3u8)") },
        singleLine = true,
        isError = epUrlError != null,
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth().testTag("admin_episode_url_input"),
      )

      if (epUrlError != null) {
        Text(
          text = epUrlError.orEmpty(),
          style = MaterialTheme.typography.labelSmall,
          color = ElectricCrimson,
        )
      }

      Button(
        onClick = {
          val cleanUrl = normalizeHttpUrlInput(epStreamUrl)
          if (!VodFirestorePayloads.isValidHttpUrl(cleanUrl)) {
            epUrlError = "تکایە لینکەکێ دروست بنڤیسە (http:// یان https://)"
            return@Button
          }
          val epNum = epNumberText.toIntOrNull()?.coerceAtLeast(1) ?: 1
          val cleanTitle = epTitle.trim().ifBlank { "Ep $epNum" }
          val option =
            StreamServerOption(
              id = "ep_s${selectedSeason}_e${epNum}_${System.currentTimeMillis()}",
              name = "S${selectedSeason} E${epNum}",
              streamUrl = cleanUrl,
              isCustom = false,
              season = selectedSeason,
              episode = epNum,
              episodeTitle = cleanTitle,
            )
          onAddEpisode(option)
          epTitle = ""
          epStreamUrl = ""
          epUrlError = null
        },
        colors = ButtonDefaults.buttonColors(containerColor = DeepCrimson),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_episode_button"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "زیادکرنا حەڵقێ بۆ سیزن $selectedSeason",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
        )
      }
    }
  }
}
