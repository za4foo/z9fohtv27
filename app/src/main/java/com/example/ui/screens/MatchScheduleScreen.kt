package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.view.KeyEvent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.MatchDateDay
import com.example.model.MatchFilter
import com.example.model.MatchFixture
import com.example.model.MatchStatus
import com.example.model.VodItem
import com.example.ui.TvUiState
import com.example.ui.components.LivePulseDot
import com.example.ui.theme.CyanSport
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class EventsSectionTab(
  val icon: ImageVector,
  val labelEn: String,
  val labelAr: String,
  val labelKu: String,
) {
  TODAY_MATCHES(Icons.Filled.SportsSoccer, "Today's Matches", "مباريات اليوم", "یارییێن ئەڤرۆ"),
  STANDINGS(Icons.Filled.EmojiEvents, "Standings", "الترتيب", "ڕیزبەند"),
  NEWS(Icons.Filled.Newspaper, "News", "الأخبار", "نووچە"),
  HIGHLIGHTS(Icons.Filled.Movie, "Highlights", "الملخصات", "کورتە"),
}

private val DayActiveCrimsonBrush =
  Brush.horizontalGradient(listOf(Color(0xFFD5131E), Color(0xFFB30C15)))

@Composable
fun MatchScheduleTab(
  uiState: TvUiState,
  strings: AppStrings,
  bottomPadding: Dp,
  onSelectDay: (MatchDateDay) -> Unit,
  onSelectFilter: (MatchFilter) -> Unit,
  onRefresh: () -> Unit,
  onWatchMatch: (MatchFixture) -> Unit,
  onOpenAdminMatches: () -> Unit,
  onPlayVod: (VodItem) -> Unit = {},
  entryFocusRequester: FocusRequester? = null,
  onMoveFocusLeftToSidebar: (() -> Boolean)? = null,
) {
  var activeEventsTab by remember { mutableStateOf(EventsSectionTab.TODAY_MATCHES) }
  var resumeSyncTick by remember { mutableIntStateOf(0) }
  val lifecycleOwner = LocalLifecycleOwner.current

  DisposableEffect(lifecycleOwner) {
    val observer =
      LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_RESUME) {
          resumeSyncTick++
        }
      }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize().background(MidnightBg).testTag("matches_tab_screen"),
  ) {
    val isWideScreen = maxWidth >= 680.dp

    Column(modifier = Modifier.fillMaxSize()) {
      // 4 Underlined Top Tabs: Today's Matches | Standings | News | Highlights
      Surface(color = Color(0xFF0A0B11)) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            EventsSectionTab.entries.forEach { tab ->
              val selected = activeEventsTab == tab
              var subtabFocused by remember { mutableStateOf(false) }
              val label =
                when (uiState.language) {
                  AppLanguage.ENGLISH -> tab.labelEn
                  AppLanguage.ARABIC -> tab.labelAr
                  AppLanguage.BADINI, AppLanguage.SORANI -> tab.labelKu
                }
              Column(
                modifier =
                  Modifier.weight(1f)
                    .minimumInteractiveComponentSize()
                    .then(
                      if (tab == EventsSectionTab.TODAY_MATCHES && entryFocusRequester != null) {
                        Modifier.focusRequester(entryFocusRequester)
                      } else Modifier
                    )
                    .clip(RoundedCornerShape(8.dp))
                    .then(
                      if (subtabFocused) Modifier.border(2.dp, Color.White, RoundedCornerShape(8.dp))
                      else Modifier
                    )
                    .onFocusChanged { subtabFocused = it.isFocused }
                    .onPreviewKeyEvent { event ->
                      if (
                        tab == EventsSectionTab.TODAY_MATCHES &&
                          event.type == KeyEventType.KeyDown &&
                          event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                      ) {
                        onMoveFocusLeftToSidebar?.invoke() == true
                      } else false
                    }
                    .clickable { activeEventsTab = tab }
                    .padding(top = 10.dp)
                    .testTag("events_subtab_${tab.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(
                  imageVector = tab.icon,
                  contentDescription = label,
                  tint = if (selected || subtabFocused) ElectricCrimson else TextSecondary,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = label,
                  style =
                    MaterialTheme.typography.labelSmall.copy(
                      fontWeight = if (selected || subtabFocused) FontWeight.Bold else FontWeight.Medium,
                      fontSize = 11.5.sp,
                    ),
                  color = if (selected || subtabFocused) Color.White else TextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(horizontal = 4.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(2.5.dp)
                      .background(if (selected) ElectricCrimson else Color.Transparent)
                )
              }
            }
          }
          HorizontalDivider(color = Color(0xFF1D1F2B), thickness = 1.dp)
        }
      }

      when (activeEventsTab) {
        EventsSectionTab.TODAY_MATCHES ->
          TodayMatchesSection(
            uiState = uiState,
            strings = strings,
            bottomPadding = bottomPadding,
            onSelectDay = onSelectDay,
            onSelectFilter = onSelectFilter,
            onRefresh = onRefresh,
            onWatchMatch = onWatchMatch,
            onOpenAdminMatches = onOpenAdminMatches,
            onMoveFocusLeftToSidebar = onMoveFocusLeftToSidebar,
          )
        EventsSectionTab.STANDINGS ->
          StandingsSubTab(
            language = uiState.language,
            bottomPadding = bottomPadding,
            isWideScreen = isWideScreen,
            resumeSyncTick = resumeSyncTick,
          )
        EventsSectionTab.NEWS ->
          NewsSubTab(
            language = uiState.language,
            bottomPadding = bottomPadding,
            resumeSyncTick = resumeSyncTick,
          )
        EventsSectionTab.HIGHLIGHTS ->
          HighlightsSubTab(
            language = uiState.language,
            bottomPadding = bottomPadding,
            isWideScreen = isWideScreen,
            resumeSyncTick = resumeSyncTick,
            onPlayVod = onPlayVod,
          )
      }
    }
  }
}

@Composable
private fun TodayMatchesSection(
  uiState: TvUiState,
  strings: AppStrings,
  bottomPadding: Dp,
  onSelectDay: (MatchDateDay) -> Unit,
  onSelectFilter: (MatchFilter) -> Unit,
  onRefresh: () -> Unit,
  onWatchMatch: (MatchFixture) -> Unit,
  onOpenAdminMatches: () -> Unit,
  onMoveFocusLeftToSidebar: (() -> Boolean)? = null,
) {
  val isTvDevice = com.example.util.rememberIsTvDevice()
  val groupedMatches =
    remember(uiState.filteredMatches) {
      uiState.filteredMatches.groupBy { it.leagueName }
    }

  LazyColumn(
    contentPadding =
      PaddingValues(
        start = if (isTvDevice) 20.dp else 12.dp,
        end = if (isTvDevice) 20.dp else 12.dp,
        top = if (isTvDevice) 14.dp else 10.dp,
        bottom = bottomPadding,
      ),
    verticalArrangement = Arrangement.spacedBy(if (isTvDevice) 12.dp else 10.dp),
    modifier = Modifier.fillMaxSize().background(MidnightBg),
  ) {
    if (isTvDevice) {
      item(key = "tv_events_header") {
        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier
                .width(4.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(ElectricCrimson),
          )
          Text(
            text = strings.matches,
            style = MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.Black,
              fontSize = 23.sp,
            ),
            color = Color.White,
          )
        }
      }
    }
    // 1. Yesterday | Today | Tomorrow | Day After (+2) Crimson Segmented Bar
    item {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF111219),
        border = BorderStroke(1.dp, Color(0xFF202230)),
        modifier = Modifier.fillMaxWidth().height(54.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxSize().padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          MatchDateDay.entries.forEach { day ->
            val selected = uiState.selectedMatchDay == day
            var dayFocused by remember { mutableStateOf(false) }
            val dateText =
              remember(day, uiState.todayMatchesPreview.firstOrNull()?.dateKey) {
                day.shortDateLabel()
              }
            val baseModifier =
              Modifier.weight(1f)
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .then(
                  if (selected) Modifier.background(DayActiveCrimsonBrush)
                  else if (dayFocused) Modifier.background(Color(0xFF1E212E))
                  else Modifier
                )
                .then(
                  if (dayFocused) Modifier.border(2.dp, Color.White, RoundedCornerShape(10.dp))
                  else Modifier
                )
                .onFocusChanged { dayFocused = it.isFocused }
                .onPreviewKeyEvent { event ->
                  if (
                    isTvDevice &&
                      day == MatchDateDay.entries.first() &&
                      event.type == KeyEventType.KeyDown &&
                      event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                  ) {
                    onMoveFocusLeftToSidebar?.invoke() == true
                  } else false
                }
                .clickable { onSelectDay(day) }
                .testTag("match_day_${day.name.lowercase()}")
            Box(modifier = baseModifier, contentAlignment = Alignment.Center) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Text(
                  text = day.localizedLabel(uiState.language),
                  style =
                    MaterialTheme.typography.labelLarge.copy(
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                      fontSize = 11.5.sp,
                    ),
                  color = if (selected) Color.White else TextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = dateText,
                  style =
                    MaterialTheme.typography.labelSmall.copy(
                      fontSize = 9.5.sp,
                      fontWeight = FontWeight.Medium,
                    ),
                  color = if (selected) Color.White.copy(alpha = 0.85f) else TextSecondary.copy(alpha = 0.7f),
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }

    // 2. Status Filter Pills + Refresh Icon
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        LazyRow(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(MatchFilter.entries, key = { it.name }) { filter ->
            val selected = uiState.selectedMatchFilter == filter
            var filterFocused by remember { mutableStateOf(false) }
            Surface(
              shape = RoundedCornerShape(50.dp),
              color =
                when {
                  selected -> ElectricCrimson.copy(alpha = 0.28f)
                  filterFocused -> Color(0xFF1E212E)
                  else -> Color(0xFF12131A)
                },
              border =
                BorderStroke(
                  width = if (filterFocused) 2.dp else 1.dp,
                  color =
                    when {
                      filterFocused -> Color.White
                      selected -> ElectricCrimson
                      else -> Color(0xFF202230)
                    },
                ),
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(38.dp)
                  .clip(RoundedCornerShape(50.dp))
                  .onFocusChanged { filterFocused = it.isFocused }
                  .onPreviewKeyEvent { event ->
                    if (
                      isTvDevice &&
                        filter == MatchFilter.entries.first() &&
                        event.type == KeyEventType.KeyDown &&
                        event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                    ) {
                      onMoveFocusLeftToSidebar?.invoke() == true
                    } else false
                  }
                  .clickable { onSelectFilter(filter) }
                  .testTag("match_filter_${filter.name.lowercase()}"),
            ) {
              Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                Text(
                  text = filter.localizedLabel(uiState.language),
                  style =
                    MaterialTheme.typography.labelSmall.copy(
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                  color = if (selected) Color.White else TextSecondary,
                  maxLines = 1,
                )
              }
            }
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(50.dp),
            color = EmeraldLive.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.45f)),
            modifier = Modifier.testTag("matches_auto_sync_badge"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              LivePulseDot(color = EmeraldLive, sizeDp = 6)
              Text(
                text =
                  when (uiState.language) {
                    AppLanguage.ENGLISH -> "AUTO"
                    AppLanguage.ARABIC -> "تلقائي"
                    AppLanguage.BADINI -> "خۆکار"
                    AppLanguage.SORANI -> "خۆکار"
                  },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = EmeraldLive,
                maxLines = 1,
              )
            }
          }
          var refreshFocused by remember { mutableStateOf(false) }
          IconButton(
            onClick = onRefresh,
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .onFocusChanged { refreshFocused = it.isFocused }
                .then(
                  if (refreshFocused) Modifier.border(2.dp, Color.White, CircleShape)
                  else Modifier
                )
                .testTag("matches_refresh_button"),
          ) {
            Icon(
              Icons.Filled.Refresh,
              contentDescription = strings.refreshMatches,
              tint = if (refreshFocused) Color.White else TextSecondary,
            )
          }
        }
      }
    }

    // 3. Loading / Error / Empty State
    if (groupedMatches.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = Color(0xFF12131A),
          border = BorderStroke(1.dp, Color(0xFF202230)),
          modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (uiState.isLoadingMatches) {
              CircularProgressIndicator(
                color = ElectricCrimson,
                strokeWidth = 3.dp,
                modifier = Modifier.size(34.dp),
              )
              Text(
                text =
                  when (uiState.language) {
                    AppLanguage.ENGLISH -> "Loading matches..."
                    AppLanguage.ARABIC -> "جارٍ تحميل المباريات..."
                    AppLanguage.BADINI -> "بارکرنا یاریان..."
                    AppLanguage.SORANI -> "بارکردنی یارییەکان..."
                  },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
              )
            } else {
              Icon(
                imageVector = Icons.Filled.SportsSoccer,
                contentDescription = null,
                tint = ElectricCrimson,
                modifier = Modifier.size(40.dp),
              )
              Text(
                text = uiState.matchesError ?: strings.emptyMatches,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                textAlign = TextAlign.Center,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                var retryFocused by remember { mutableStateOf(false) }
                OutlinedButton(
                  onClick = onRefresh,
                  border = BorderStroke(if (retryFocused) 2.dp else 1.dp, if (retryFocused) Color.White else CyanSport.copy(alpha = 0.7f)),
                  shape = RoundedCornerShape(12.dp),
                  modifier =
                    Modifier
                      .height(48.dp)
                      .onFocusChanged { retryFocused = it.isFocused }
                      .testTag("matches_empty_retry_button"),
                ) {
                  Icon(Icons.Filled.Refresh, contentDescription = null, tint = if (retryFocused) Color.White else CyanSport, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(strings.refreshMatches, color = TextPrimary)
                }
                if (uiState.isAdmin) {
                  var adminFocused by remember { mutableStateOf(false) }
                  Button(
                    onClick = onOpenAdminMatches,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
                    border = if (adminFocused) BorderStroke(2.dp, Color.White) else null,
                    shape = RoundedCornerShape(12.dp),
                    modifier =
                      Modifier
                        .height(48.dp)
                        .onFocusChanged { adminFocused = it.isFocused }
                        .testTag("matches_empty_admin_button"),
                  ) {
                    Text(strings.admin, color = Color.White, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      }
    }

    // 4. League-Grouped Match Cards
    groupedMatches.forEach { (leagueName, matchesInLeague) ->
      val firstLogo = matchesInLeague.firstOrNull { !it.leagueLogoUrl.isNullOrBlank() }?.leagueLogoUrl
      val isIraqLeague =
        matchesInLeague.any { it.leagueCode == "iraq.1" } ||
          leagueName.contains("Iraq", ignoreCase = true)

      item(key = "league_header_$leagueName") {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            Box(
              modifier = Modifier.size(26.dp).clip(CircleShape).background(Color(0x18FFFFFF)),
              contentAlignment = Alignment.Center,
            ) {
              LeagueBadgeImage(url = firstLogo, description = leagueName, size = 20.dp)
            }
            Text(
              text =
                if (isIraqLeague && (uiState.language == AppLanguage.BADINI || uiState.language == AppLanguage.SORANI)) {
                  "خولا عێراقێ • $leagueName"
                } else {
                  leagueName
                },
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.5.sp),
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Surface(
            shape = RoundedCornerShape(50.dp),
            color = if (isIraqLeague) ElectricCrimson.copy(alpha = 0.2f) else Color(0xFF1A1B24),
          ) {
            Text(
              text = matchesInLeague.size.toString(),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (isIraqLeague) Color(0xFFFF7A82) else TextSecondary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
      }

      if (isTvDevice) {
        val rows = matchesInLeague.chunked(2)
        items(items = rows, key = { row -> row.joinToString("_") { it.id } }, contentType = { "match_row_tv" }) { row ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            row.forEach { match ->
              Box(modifier = Modifier.weight(1f)) {
                ReferenceMatchCard(
                  match = match,
                  language = uiState.language,
                  strings = strings,
                  onClick = { onWatchMatch(match) },
                )
              }
            }
            if (row.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      } else {
        items(items = matchesInLeague, key = { it.id }, contentType = { "match_card" }) { match ->
          ReferenceMatchCard(
            match = match,
            language = uiState.language,
            strings = strings,
            onClick = { onWatchMatch(match) },
          )
        }
      }
    }
  }
}

@Composable
private fun ReferenceMatchCard(
  match: MatchFixture,
  language: AppLanguage,
  strings: AppStrings,
  onClick: () -> Unit,
) {
  val isLive = match.matchStatus == MatchStatus.LIVE
  val isEnded = match.matchStatus == MatchStatus.FINISHED
  val statusLabel = match.matchStatus.cardBadgeLabel(language)

  var cardFocused by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (cardFocused) Color(0xFF1D171C) else Color(0xFF12131A),
    border =
      BorderStroke(
        width = if (cardFocused) 2.5.dp else if (isLive) 1.3.dp else 1.dp,
        color =
          when {
            cardFocused -> Color.White
            isLive -> ElectricCrimson.copy(alpha = 0.8f)
            else -> Color(0xFF1F212E)
          },
      ),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .onFocusChanged { cardFocused = it.isFocused }
        .clickable(onClick = onClick)
        .testTag("match_card_${match.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top Status Pill centered + Crimson Dot on top-end
      Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
          shape = RoundedCornerShape(50.dp),
          color =
            when {
              isLive -> ElectricCrimson.copy(alpha = 0.2f)
              isEnded -> Color(0xFF1B1D27)
              else -> Color(0xFF1B1D27)
            },
          modifier = Modifier.align(Alignment.Center),
        ) {
          Text(
            text = statusLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
            color = if (isLive) Color(0xFFFF7A82) else TextSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
        }

        Box(
          modifier =
            Modifier.align(Alignment.CenterEnd)
              .size(8.dp)
              .clip(CircleShape)
              .background(if (isLive) EmeraldLive else ElectricCrimson)
        )
      }

      // Center Row: Home Team | Time or Score + KSA/GMT | Away Team
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        TeamColumn(
          name = match.homeTeam,
          logoUrl = match.homeLogoUrl,
          modifier = Modifier.weight(1f),
        )

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(horizontal = 8.dp),
        ) {
          val mainCenterText =
            if (match.homeScore != null && match.awayScore != null) {
              "${match.homeScore} - ${match.awayScore}"
            } else {
              match.matchTimeText
            }
          Text(
            text = mainCenterText,
            style =
              MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
              ),
            color = if (isLive) EmeraldLive else TextPrimary,
          )
          val subLine =
            when {
              isLive -> match.matchTimeText
              match.matchTimeSubText.isNotBlank() -> match.matchTimeSubText
              else -> ""
            }
          if (subLine.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = subLine,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = if (isLive) EmeraldLive else TextSecondary,
              maxLines = 1,
            )
          }
        }

        TeamColumn(
          name = match.awayTeam,
          logoUrl = match.awayLogoUrl,
          modifier = Modifier.weight(1f),
        )
      }

      HorizontalDivider(color = Color(0xFF1D1F2A), thickness = 1.dp)

      // Bottom Row: Channel on left + Commentator on right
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
            imageVector = Icons.Filled.Tv,
            contentDescription = null,
            tint = ElectricCrimson,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = match.channelLabel.ifBlank { strings.liveBadge },
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, fontSize = 12.sp),
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (match.commentator.isNotBlank()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Mic,
              contentDescription = null,
              tint = TextSecondary,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = match.commentator,
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
              color = TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TeamColumn(
  name: String,
  logoUrl: String?,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier,
  ) {
    Box(
      modifier =
        Modifier.size(44.dp)
          .clip(CircleShape)
          .background(Color(0x18FFFFFF))
          .border(1.dp, Color(0x28FFFFFF), CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      if (!logoUrl.isNullOrBlank()) {
        val request =
          remember(logoUrl, context) {
            ImageRequest.Builder(context)
              .data(logoUrl)
              .size(112, 112)
              .precision(Precision.INEXACT)
              .crossfade(false)
              .build()
          }
        AsyncImage(
          model = request,
          contentDescription = name,
          contentScale = ContentScale.Fit,
          modifier = Modifier.size(34.dp),
        )
      } else {
        Text(
          text = name.take(2).uppercase(),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = Color.White,
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = name,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
      color = TextPrimary,
      textAlign = TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
