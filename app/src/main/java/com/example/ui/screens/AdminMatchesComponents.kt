package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MatchFirestorePayloads
import com.example.data.MatchRepository
import com.example.model.AppLanguage
import com.example.model.MatchDateDay
import com.example.model.MatchFixture
import com.example.model.MatchStatus
import com.example.model.TvChannel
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

@Composable
internal fun AdminMatchRowCard(
  match: MatchFixture,
  language: AppLanguage,
  isMutating: Boolean,
  onEdit: () -> Unit,
  onToggleStatus: () -> Unit,
  onRequestDelete: () -> Unit,
) {
  val isPublished = match.publishStatus == "published"
  val statusColor = if (isPublished) EmeraldLive else AmberGold
  val matchStatusColor =
    when (match.matchStatus) {
      MatchStatus.LIVE -> EmeraldLive
      MatchStatus.UPCOMING -> AmberGold
      MatchStatus.FINISHED -> TextSecondary
    }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().testTag("admin_match_row_${match.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "${match.leagueName} • ${match.dateKey}",
          style = MaterialTheme.typography.labelSmall,
          color = CyanSport,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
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

      val scoreText =
        if (match.homeScore != null && match.awayScore != null) {
          "${match.homeScore} - ${match.awayScore}"
        } else {
          "VS"
        }

      Text(
        text = "${match.homeTeam}  $scoreText  ${match.awayTeam}",
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${match.matchStatus.localizedLabel(language)} (${match.matchTimeText}) • ${match.channelLabel}",
          style = MaterialTheme.typography.bodySmall,
          color = matchStatusColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = onToggleStatus,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_match_toggle_${match.id}"),
          ) {
            Icon(
              imageVector = if (isPublished) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
              contentDescription = "Toggle match status",
              tint = statusColor,
            )
          }
          IconButton(
            onClick = onEdit,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_match_edit_${match.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = "Edit match",
              tint = TextPrimary,
            )
          }
          IconButton(
            onClick = onRequestDelete,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_match_delete_${match.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = "Delete match",
              tint = ElectricCrimson,
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun AdminMatchEditorDialog(
  initialMatch: MatchFixture?,
  channels: List<TvChannel>,
  onDismiss: () -> Unit,
  onSave: (
    homeTeam: String,
    awayTeam: String,
    homeLogoUrl: String?,
    awayLogoUrl: String?,
    homeScore: Int?,
    awayScore: Int?,
    leagueName: String,
    matchTimeText: String,
    dateKey: String,
    matchStatus: MatchStatus,
    targetChannelId: String,
    channelLabel: String,
    status: String,
    accentColorHex: Long,
  ) -> Unit,
) {
  val todayKey = remember { MatchRepository.formatIsoDateKey(MatchDateDay.TODAY.dayOffset) }
  val tomorrowKey = remember { MatchRepository.formatIsoDateKey(MatchDateDay.TOMORROW.dayOffset) }
  val yesterdayKey = remember { MatchRepository.formatIsoDateKey(MatchDateDay.YESTERDAY.dayOffset) }

  var homeTeam by remember { mutableStateOf(initialMatch?.homeTeam ?: "") }
  var awayTeam by remember { mutableStateOf(initialMatch?.awayTeam ?: "") }
  var homeLogoUrl by remember { mutableStateOf(initialMatch?.homeLogoUrl ?: "") }
  var awayLogoUrl by remember { mutableStateOf(initialMatch?.awayLogoUrl ?: "") }
  var homeScoreText by remember { mutableStateOf(initialMatch?.homeScore?.toString() ?: "") }
  var awayScoreText by remember { mutableStateOf(initialMatch?.awayScore?.toString() ?: "") }
  var leagueName by remember { mutableStateOf(initialMatch?.leagueName ?: "خولا ئەستێرێن عێراقێ") }
  var matchTimeText by remember { mutableStateOf(initialMatch?.matchTimeText ?: "20:00") }
  var dateKey by remember { mutableStateOf(initialMatch?.dateKey ?: todayKey) }
  var matchStatus by remember { mutableStateOf(initialMatch?.matchStatus ?: MatchStatus.UPCOMING) }
  var targetChannelId by remember {
    mutableStateOf(
      initialMatch?.targetChannelId
        ?: channels.firstOrNull { it.id == "duhok_sport" }?.id
        ?: channels.firstOrNull()?.id
        ?: "bein_sports_1"
    )
  }
  var status by remember { mutableStateOf(initialMatch?.publishStatus ?: "published") }
  var accentColorHex by remember { mutableLongStateOf(initialMatch?.accentColorHex ?: 0xFF10B981L) }

  val sportsPicks =
    remember(channels) {
      val beinSports = channels.filter { it.category == com.example.model.ChannelCategory.BEIN_SPORTS }
      val alwanSports = channels.filter { it.category == com.example.model.ChannelCategory.ALWAN_SPORT }
      val soloSports = channels.filter { it.category == com.example.model.ChannelCategory.SOLO_SPORT }
      val kurdSports = channels.filter { it.category == com.example.model.ChannelCategory.KURD_SPORT }
      val sports = channels.filter { it.category == com.example.model.ChannelCategory.SPORTS }
      (beinSports + alwanSports + soloSports + kurdSports + sports + channels).distinctBy { it.id }.take(36)
    }

  val selectedChannel = sportsPicks.firstOrNull { it.id == targetChannelId }
  val channelLabel = selectedChannel?.name ?: initialMatch?.channelLabel ?: "beIN Sports 1"

  val trimmedHome = homeTeam.trim()
  val trimmedAway = awayTeam.trim()
  val trimmedLeague = leagueName.trim()
  val trimmedTime = matchTimeText.trim()
  val trimmedDate = dateKey.trim()
  val trimmedHomeLogo = com.example.model.normalizeHttpUrlInput(homeLogoUrl)
  val trimmedAwayLogo = com.example.model.normalizeHttpUrlInput(awayLogoUrl)

  val isFormValid =
    trimmedHome.length in 1..80 &&
      trimmedAway.length in 1..80 &&
      trimmedLeague.length in 1..80 &&
      trimmedTime.length in 1..32 &&
      MatchFirestorePayloads.isValidDateKey(trimmedDate) &&
      MatchFirestorePayloads.isValidId(targetChannelId) &&
      (trimmedHomeLogo.isEmpty() || MatchFirestorePayloads.isValidHttpUrl(trimmedHomeLogo)) &&
      (trimmedAwayLogo.isEmpty() || MatchFirestorePayloads.isValidHttpUrl(trimmedAwayLogo))

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextPrimary,
    title = {
      Text(
        text = if (initialMatch == null) "زێدەکرنا یاریا نوو" else "دەستکاریکرنا یاریێ",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = homeTeam,
          onValueChange = { if (it.length <= 80) homeTeam = it },
          label = { Text("تیمێ ئێکێ (Home Team) *") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_match_home_input"),
        )
        OutlinedTextField(
          value = awayTeam,
          onValueChange = { if (it.length <= 80) awayTeam = it },
          label = { Text("تیمێ دووێ (Away Team) *") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_match_away_input"),
        )
        OutlinedTextField(
          value = leagueName,
          onValueChange = { if (it.length <= 80) leagueName = it },
          label = { Text("ناڤێ خولێ یان قارەمانیێ *") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_match_league_input"),
        )

        // Quick date chips + custom date
        Text("ڕۆژا یاریێ (YYYY-MM-DD)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf(
            yesterdayKey to "دووهی",
            todayKey to "ئەڤرۆ",
            tomorrowKey to "سوباهی",
          ).forEach { (key, label) ->
            val selected = dateKey == key
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) ElectricCrimson else MidnightCardElevated,
              border = BorderStroke(1.dp, if (selected) ElectricCrimson else GlassStroke),
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { dateKey = key },
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
              }
            }
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = dateKey,
            onValueChange = { if (it.length <= 10) dateKey = it },
            label = { Text("ڕێکەفت") },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.weight(1.2f),
          )
          OutlinedTextField(
            value = matchTimeText,
            onValueChange = { if (it.length <= 32) matchTimeText = it },
            label = { Text("دەمژمێر / دەقە") },
            placeholder = { Text("20:00 یان 65'", color = TextMuted) },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.weight(1f).testTag("admin_match_time_input"),
          )
        }

        Text("بارێ یاریێ", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          MatchStatus.entries.forEach { st ->
            val selected = matchStatus == st
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) EmeraldLive.copy(alpha = 0.25f) else MidnightCardElevated,
              border = BorderStroke(1.dp, if (selected) EmeraldLive else GlassStroke),
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { matchStatus = st },
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = st.labelBadini,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (selected) EmeraldLive else TextSecondary,
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = homeScoreText,
            onValueChange = { input -> homeScoreText = input.filter { it.isDigit() }.take(2) },
            label = { Text("گۆلێن ١ (ئارەزوومەند)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = adminFieldColors(),
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = awayScoreText,
            onValueChange = { input -> awayScoreText = input.filter { it.isDigit() }.take(2) },
            label = { Text("گۆلێن ٢ (ئارەزوومەند)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = adminFieldColors(),
            modifier = Modifier.weight(1f),
          )
        }

        Text("کەناڵێ پەخشکرنا یاریێ", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(items = sportsPicks, key = { it.id }) { ch ->
            val selected = targetChannelId == ch.id
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) ElectricCrimson else MidnightCardElevated,
              border = BorderStroke(1.dp, if (selected) ElectricCrimson else GlassStroke),
              modifier =
                Modifier.height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { targetChannelId = ch.id },
            ) {
              Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                Text(
                  text = ch.nameKu,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (selected) TextPrimary else TextSecondary,
                )
              }
            }
          }
        }

        OutlinedTextField(
          value = homeLogoUrl,
          onValueChange = { homeLogoUrl = it },
          label = { Text("لینکێ لۆگۆیێ تیمێ ١ (ئارەزوومەند)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = awayLogoUrl,
          onValueChange = { awayLogoUrl = it },
          label = { Text("لینکێ لۆگۆیێ تیمێ ٢ (ئارەزوومەند)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth(),
        )

        StatusSelectorRow(status = status, onSelectStatus = { status = it })
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            trimmedHome,
            trimmedAway,
            trimmedHomeLogo.ifEmpty { null },
            trimmedAwayLogo.ifEmpty { null },
            homeScoreText.toIntOrNull()?.coerceIn(0, 99),
            awayScoreText.toIntOrNull()?.coerceIn(0, 99),
            trimmedLeague,
            trimmedTime,
            trimmedDate,
            matchStatus,
            targetChannelId,
            channelLabel,
            status,
            accentColorHex,
          )
        },
        enabled = isFormValid,
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
        modifier = Modifier.height(48.dp).testTag("admin_save_match_confirm"),
      ) {
        Text("پاشەکەوتکرن", color = TextPrimary, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
        Text("پاشگەزبوون", color = TextSecondary)
      }
    },
  )
}
