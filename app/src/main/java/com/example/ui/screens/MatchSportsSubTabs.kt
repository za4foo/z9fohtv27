package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.data.SportsDataService
import com.example.model.AppLanguage
import com.example.model.FootballNewsItem
import com.example.model.HighlightClipItem
import com.example.model.HighlightLeagueSummary
import com.example.model.LeagueDirectoryItem
import com.example.model.StandingTeamRow
import com.example.model.VodItem
import com.example.model.VodType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private val CrimsonActiveBrush =
  Brush.horizontalGradient(listOf(Color(0xFFD5131E), Color(0xFFB30C15)))

@Composable
internal fun LanguageSegmentedPill(
  isArabic: Boolean,
  onSelectArabic: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = Color(0xFF111219),
    border = BorderStroke(1.dp, Color(0xFF202230)),
    modifier = modifier.height(48.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      listOf(true to "العربية", false to "English").forEach { (arabicOption, label) ->
        val selected = isArabic == arabicOption
        val pillModifier =
          if (selected) {
            Modifier.weight(1f)
              .fillMaxSize()
              .clip(RoundedCornerShape(10.dp))
              .background(CrimsonActiveBrush)
              .clickable { onSelectArabic(arabicOption) }
          } else {
            Modifier.weight(1f)
              .fillMaxSize()
              .clip(RoundedCornerShape(10.dp))
              .clickable { onSelectArabic(arabicOption) }
          }
        Box(
          modifier = pillModifier,
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = label,
            style =
              MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp,
              ),
            color = if (selected) Color.White else TextSecondary,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
internal fun StandingsSubTab(
  language: AppLanguage,
  bottomPadding: Dp,
  isWideScreen: Boolean,
  resumeSyncTick: Int = 0,
) {
  val leagues = remember { SportsDataService.STANDINGS_LEAGUES }
  var selectedLeague by remember { mutableStateOf<LeagueDirectoryItem?>(null) }
  var standingsRows by remember { mutableStateOf<List<StandingTeamRow>>(emptyList()) }
  var isLoading by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }
  var refreshTrigger by remember { mutableIntStateOf(0) }
  var handledManualTrigger by remember { mutableIntStateOf(0) }
  var autoTick by remember { mutableIntStateOf(0) }

  BackHandler(enabled = selectedLeague != null) {
    selectedLeague = null
  }

  LaunchedEffect(selectedLeague) {
    if (selectedLeague == null) return@LaunchedEffect
    while (isActive) {
      delay(3 * 60_000L)
      autoTick++
    }
  }

  LaunchedEffect(selectedLeague, refreshTrigger, resumeSyncTick, autoTick) {
    val league = selectedLeague ?: return@LaunchedEffect
    val isManualRefresh = refreshTrigger != handledManualTrigger
    handledManualTrigger = refreshTrigger
    if (standingsRows.isEmpty() || isManualRefresh) {
      isLoading = true
    }
    errorText = null
    val result = SportsDataService.fetchStandings(league, forceRefresh = isManualRefresh)
    result
      .onSuccess { rows ->
        standingsRows = rows
        if (rows.isEmpty()) {
          errorText =
            if (language == AppLanguage.ENGLISH) "No standings data available."
            else "زانیارییەکانی ڕیزبەندی بەردەست نین."
        }
      }
      .onFailure {
        if (standingsRows.isEmpty()) {
          errorText =
            if (language == AppLanguage.ENGLISH) "Could not load standings."
            else "بارکرنا ڕیزبەندێ سەرنەکەفت."
        }
      }
    isLoading = false
  }

  val activeLeague = selectedLeague
  if (activeLeague == null) {
    LazyVerticalGrid(
      columns = if (isWideScreen) GridCells.Adaptive(116.dp) else GridCells.Fixed(3),
      contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = bottomPadding),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize().background(MidnightBg).testTag("standings_leagues_grid"),
    ) {
      items(leagues, key = { it.code }) { league ->
        val isIraq = league.code == "iraq.1"
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFF12131A),
          border =
            BorderStroke(
              width = if (isIraq) 1.5.dp else 1.dp,
              color = if (isIraq) ElectricCrimson.copy(alpha = 0.75f) else Color(0xFF202230),
            ),
          modifier =
            Modifier.fillMaxWidth()
              .height(122.dp)
              .clip(RoundedCornerShape(16.dp))
              .clickable {
                standingsRows = emptyList()
                selectedLeague = league
              }
              .testTag("standings_league_${league.code}"),
        ) {
          Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            if (isIraq) {
              Surface(
                shape = RoundedCornerShape(50.dp),
                color = ElectricCrimson,
                modifier = Modifier.align(Alignment.TopEnd),
              ) {
                Text(
                  text = "IRAQ",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Black),
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            Column(
              modifier = Modifier.fillMaxSize(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Box(
                modifier =
                  Modifier.size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0x18FFFFFF)),
                contentAlignment = Alignment.Center,
              ) {
                LeagueBadgeImage(url = league.logoUrl, description = league.displayName, size = 38.dp)
              }
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text =
                  if (language == AppLanguage.BADINI || language == AppLanguage.SORANI) {
                    league.displayNameKu
                  } else {
                    league.displayName
                  },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  } else {
    Column(modifier = Modifier.fillMaxSize().background(MidnightBg)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          IconButton(
            onClick = { selectedLeague = null },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("standings_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = Color.White,
            )
          }
          LeagueBadgeImage(url = activeLeague.logoUrl, description = activeLeague.displayName, size = 26.dp)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text =
              if (language == AppLanguage.BADINI || language == AppLanguage.SORANI) {
                activeLeague.displayNameKu
              } else {
                activeLeague.displayName
              },
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        IconButton(
          onClick = { refreshTrigger++ },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = TextSecondary)
        }
      }

      if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = ElectricCrimson)
        }
      } else if (errorText != null && standingsRows.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = ElectricCrimson, modifier = Modifier.size(38.dp))
            Text(errorText.orEmpty(), color = TextSecondary, textAlign = TextAlign.Center)
            Button(
              onClick = { refreshTrigger++ },
              colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
            ) {
              Text("Retry", color = Color.White)
            }
          }
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = bottomPadding),
          verticalArrangement = Arrangement.spacedBy(4.dp),
          modifier = Modifier.fillMaxSize().testTag("standings_table_list"),
        ) {
          item {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFF191A24),
              modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("#", modifier = Modifier.width(24.dp), style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontWeight = FontWeight.Bold)
                Text(
                  if (language == AppLanguage.ARABIC) "الفريق" else "Team",
                  modifier = Modifier.weight(1f),
                  style = MaterialTheme.typography.labelSmall,
                  color = TextSecondary,
                  fontWeight = FontWeight.Bold,
                )
                Text("P", modifier = Modifier.width(24.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("W", modifier = Modifier.width(24.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("D", modifier = Modifier.width(24.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("L", modifier = Modifier.width(24.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("+/-", modifier = Modifier.width(30.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("PTS", modifier = Modifier.width(34.dp), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
              }
            }
          }

          items(standingsRows, key = { "${it.rank}_${it.teamName}" }) { row ->
            val rankColor =
              when (row.rank) {
                1 -> AmberGold
                in 2..4 -> EmeraldLive
                else -> TextSecondary
              }
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (row.rank % 2 == 1) Color(0xFF11121A) else Color(0xFF0D0E14),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = row.rank.toString(),
                  modifier = Modifier.width(24.dp),
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = rankColor,
                )
                Row(
                  modifier = Modifier.weight(1f),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                    modifier = Modifier.size(22.dp).clip(CircleShape).background(Color(0x18FFFFFF)),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (!row.logoUrl.isNullOrBlank()) {
                      LeagueBadgeImage(url = row.logoUrl, description = row.teamName, size = 18.dp)
                    } else {
                      Text(row.teamName.take(2).uppercase(), fontSize = 9.sp, color = Color.White)
                    }
                  }
                  Text(
                    text = row.teamName,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Text(row.played.toString(), modifier = Modifier.width(24.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(row.won.toString(), modifier = Modifier.width(24.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(row.drawn.toString(), modifier = Modifier.width(24.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(row.lost.toString(), modifier = Modifier.width(24.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(
                  text = if (row.goalDiff > 0) "+${row.goalDiff}" else row.goalDiff.toString(),
                  modifier = Modifier.width(30.dp),
                  textAlign = TextAlign.Center,
                  style = MaterialTheme.typography.bodySmall,
                  color = if (row.goalDiff > 0) EmeraldLive else TextSecondary,
                )
                Text(
                  text = row.points.toString(),
                  modifier = Modifier.width(34.dp),
                  textAlign = TextAlign.End,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Black),
                  color = Color.White,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun NewsSubTab(
  language: AppLanguage,
  bottomPadding: Dp,
  resumeSyncTick: Int = 0,
) {
  val context = LocalContext.current
  var isArabic by remember(language) { mutableStateOf(language != AppLanguage.ENGLISH) }
  var newsItems by remember { mutableStateOf<List<FootballNewsItem>>(emptyList()) }
  var isLoading by remember { mutableStateOf(true) }
  var refreshTrigger by remember { mutableIntStateOf(0) }
  var handledManualTrigger by remember { mutableIntStateOf(0) }
  var autoTick by remember { mutableIntStateOf(0) }
  var selectedArticle by remember { mutableStateOf<FootballNewsItem?>(null) }

  LaunchedEffect(isArabic) {
    while (isActive) {
      delay(5 * 60_000L)
      autoTick++
    }
  }

  LaunchedEffect(isArabic, refreshTrigger, resumeSyncTick, autoTick) {
    val isManualRefresh = refreshTrigger != handledManualTrigger
    handledManualTrigger = refreshTrigger
    if (newsItems.isEmpty() || isManualRefresh) {
      isLoading = true
    }
    SportsDataService.fetchNews(isArabic = isArabic, forceRefresh = isManualRefresh)
      .onSuccess { newsItems = it }
    isLoading = false
  }

  Column(modifier = Modifier.fillMaxSize().background(MidnightBg).testTag("events_news_tab")) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      LanguageSegmentedPill(
        isArabic = isArabic,
        onSelectArabic = { isArabic = it },
        modifier = Modifier.weight(1f),
      )
      IconButton(
        onClick = { refreshTrigger++ },
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = "Refresh news", tint = TextSecondary)
      }
    }

    if (isLoading && newsItems.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = ElectricCrimson)
      }
    } else if (newsItems.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Icon(Icons.Filled.Newspaper, contentDescription = null, tint = ElectricCrimson, modifier = Modifier.size(38.dp))
          Text(
            text = if (isArabic) "لا توجد أخبار متاحة حالياً" else "No news articles available right now.",
            color = TextSecondary,
          )
          Button(
            onClick = { refreshTrigger++ },
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
          ) {
            Text(if (isArabic) "إعادة المحاولة" else "Retry", color = Color.White)
          }
        }
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(newsItems, key = { it.id }) { item ->
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF12131A),
            border = BorderStroke(1.dp, Color(0xFF1F212E)),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { selectedArticle = item }
                .testTag("news_card_${item.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier.size(width = 100.dp, height = 78.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1C1D28)),
                contentAlignment = Alignment.Center,
              ) {
                if (!item.imageUrl.isNullOrBlank()) {
                  val request =
                    remember(item.imageUrl, context) {
                      ImageRequest.Builder(context)
                        .data(item.imageUrl)
                        .size(280, 220)
                        .precision(Precision.INEXACT)
                        .crossfade(false)
                        .build()
                    }
                  AsyncImage(
                    model = request,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                } else {
                  Icon(Icons.Filled.Newspaper, contentDescription = null, tint = TextMuted)
                }
              }

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.Top,
                ) {
                  Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                  )
                  Box(
                    modifier = Modifier.padding(top = 4.dp).size(7.dp).clip(CircleShape).background(ElectricCrimson)
                  )
                }
                if (item.summary.isNotBlank()) {
                  Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                if (item.dateText.isNotBlank()) {
                  Text(
                    text = item.dateText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = TextMuted,
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  selectedArticle?.let { article ->
    AlertDialog(
      onDismissRequest = { selectedArticle = null },
      containerColor = Color(0xFF14151F),
      title = {
        Text(
          text = article.title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = Color.White,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          if (!article.imageUrl.isNullOrBlank()) {
            AsyncImage(
              model = article.imageUrl,
              contentDescription = article.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp)),
            )
          }
          if (article.summary.isNotBlank()) {
            Text(
              text = article.summary,
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
          if (article.dateText.isNotBlank()) {
            Text(
              text = article.dateText,
              style = MaterialTheme.typography.labelSmall,
              color = TextMuted,
            )
          }
        }
      },
      confirmButton = {
        if (article.articleUrl.startsWith("http")) {
          Button(
            onClick = {
              runCatching {
                context.startActivity(
                  Intent(Intent.ACTION_VIEW, Uri.parse(article.articleUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
              }
              selectedArticle = null
            },
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
          ) {
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isArabic) "قراءة الخبر الكامل" else "Read Full Article", color = Color.White)
          }
        }
      },
      dismissButton = {
        TextButton(onClick = { selectedArticle = null }) {
          Text(if (isArabic) "إغلاق" else "Close", color = TextSecondary)
        }
      },
    )
  }
}

@Composable
internal fun HighlightsSubTab(
  language: AppLanguage,
  bottomPadding: Dp,
  isWideScreen: Boolean,
  resumeSyncTick: Int = 0,
  onPlayVod: (VodItem) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var isArabic by remember(language) { mutableStateOf(language != AppLanguage.ENGLISH) }
  var highlightLeagues by remember { mutableStateOf<List<HighlightLeagueSummary>>(emptyList()) }
  var selectedLeague by remember { mutableStateOf<HighlightLeagueSummary?>(null) }
  var isLoading by remember { mutableStateOf(true) }
  var resolvingClipId by remember { mutableStateOf<String?>(null) }
  var refreshTrigger by remember { mutableIntStateOf(0) }
  var handledManualTrigger by remember { mutableIntStateOf(0) }
  var autoTick by remember { mutableIntStateOf(0) }

  BackHandler(enabled = selectedLeague != null) {
    selectedLeague = null
  }

  LaunchedEffect(isArabic) {
    while (isActive) {
      delay(10 * 60_000L)
      autoTick++
    }
  }

  LaunchedEffect(isArabic, refreshTrigger, resumeSyncTick, autoTick) {
    val isManualRefresh = refreshTrigger != handledManualTrigger
    handledManualTrigger = refreshTrigger
    if (highlightLeagues.isEmpty() || isManualRefresh) {
      isLoading = true
    }
    SportsDataService.fetchHighlightLeagues(isArabic = isArabic, forceRefresh = isManualRefresh)
      .onSuccess { leagues ->
        highlightLeagues = leagues
        selectedLeague?.let { current ->
          selectedLeague = leagues.firstOrNull { it.code == current.code }
        }
      }
    isLoading = false
  }

  val activeLeague = selectedLeague
  if (activeLeague == null) {
    Column(modifier = Modifier.fillMaxSize().background(MidnightBg).testTag("events_highlights_tab")) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text =
            when {
              language == AppLanguage.BADINI || language == AppLanguage.SORANI -> "خول و پاڵەوانێتییەکان"
              isArabic -> "الدوريات والبطولات"
              else -> "Leagues & Competitions"
            },
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
        )
        IconButton(
          onClick = { refreshTrigger++ },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = "Refresh highlights", tint = TextSecondary)
        }
      }

      LanguageSegmentedPill(
        isArabic = isArabic,
        onSelectArabic = { isArabic = it },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      )

      Spacer(modifier = Modifier.height(10.dp))

      if (isLoading && highlightLeagues.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = ElectricCrimson)
        }
      } else if (highlightLeagues.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = ElectricCrimson, modifier = Modifier.size(38.dp))
            Text(
              text = if (isArabic) "لا توجد ملخصات متاحة حالياً" else "No highlights available right now.",
              color = TextSecondary,
            )
            Button(
              onClick = { refreshTrigger++ },
              colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
            ) {
              Text(if (isArabic) "إعادة المحاولة" else "Retry", color = Color.White)
            }
          }
        }
      } else {
        LazyVerticalGrid(
          columns = if (isWideScreen) GridCells.Adaptive(170.dp) else GridCells.Fixed(2),
          contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = bottomPadding),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(highlightLeagues, key = { it.code }) { league ->
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = Color(0xFF12131A),
              border = BorderStroke(1.dp, Color(0xFF202230)),
              modifier =
                Modifier.fillMaxWidth()
                  .height(146.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .clickable { selectedLeague = league }
                  .testTag("highlight_league_${league.code}"),
            ) {
              Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                Surface(
                  shape = RoundedCornerShape(50.dp),
                  color = Color(0xFFC5121B),
                  modifier = Modifier.align(Alignment.TopStart),
                ) {
                  Text(
                    text = "${league.count} highlights",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }

                Column(
                  modifier = Modifier.fillMaxSize().padding(top = 18.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center,
                ) {
                  Box(
                    modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0x18FFFFFF)),
                    contentAlignment = Alignment.Center,
                  ) {
                    LeagueBadgeImage(url = league.logoUrl, description = league.displayName, size = 42.dp)
                  }
                  Spacer(modifier = Modifier.height(8.dp))
                  Text(
                    text = league.displayName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    }
  } else {
    Column(modifier = Modifier.fillMaxSize().background(MidnightBg)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { selectedLeague = null },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("highlights_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        LeagueBadgeImage(url = activeLeague.logoUrl, description = activeLeague.displayName, size = 26.dp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = activeLeague.displayName,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      LazyColumn(
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(activeLeague.clips, key = { it.id }) { clip ->
          HighlightVideoCard(
            clip = clip,
            isResolving = resolvingClipId == clip.id,
            onClick = {
              if (resolvingClipId != null) return@HighlightVideoCard
              scope.launch {
                resolvingClipId = clip.id
                val mp4Url = SportsDataService.resolveHighlightMp4Url(clip.clipApiId)
                resolvingClipId = null
                if (!mp4Url.isNullOrBlank()) {
                  onPlayVod(
                    VodItem(
                      id = clip.id,
                      title = clip.title,
                      titleKu = clip.title,
                      mediaType = VodType.MOVIE,
                      genre = activeLeague.displayName,
                      streamUrl = mp4Url,
                      posterUrl = clip.thumbnailUrl,
                      backdropUrl = clip.thumbnailUrl,
                      description = clip.summary,
                      qualityBadge = "HD",
                    )
                  )
                } else if (clip.webUrl.startsWith("http")) {
                  runCatching {
                    context.startActivity(
                      Intent(Intent.ACTION_VIEW, Uri.parse(clip.webUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                  }
                } else {
                  Toast.makeText(context, "Video unavailable", Toast.LENGTH_SHORT).show()
                }
              }
            },
          )
        }
      }
    }
  }
}

@Composable
private fun HighlightVideoCard(
  clip: HighlightClipItem,
  isResolving: Boolean,
  onClick: () -> Unit,
) {
  val context = LocalContext.current
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = Color(0xFF12131A),
    border = BorderStroke(1.dp, Color(0xFF202230)),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag("highlight_clip_${clip.id}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier.fillMaxWidth().height(178.dp).background(Color(0xFF191A26)),
        contentAlignment = Alignment.Center,
      ) {
        if (!clip.thumbnailUrl.isNullOrBlank()) {
          val request =
            remember(clip.thumbnailUrl, context) {
              ImageRequest.Builder(context)
                .data(clip.thumbnailUrl)
                .size(640, 360)
                .precision(Precision.INEXACT)
                .crossfade(false)
                .build()
            }
          AsyncImage(
            model = request,
            contentDescription = clip.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(listOf(Color(0x22000000), Color(0x88000000)))
              )
        )
        Surface(
          shape = CircleShape,
          color = Color(0xCC000000),
          border = BorderStroke(1.5.dp, ElectricCrimson),
          modifier = Modifier.size(54.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            if (isResolving) {
              CircularProgressIndicator(
                color = ElectricCrimson,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(24.dp),
              )
            } else {
              Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Play highlight",
                tint = Color.White,
                modifier = Modifier.size(30.dp),
              )
            }
          }
        }
        if (clip.dateText.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(50.dp),
            color = Color(0xAA000000),
            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
          ) {
            Text(
              text = clip.dateText,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = Color.White,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = clip.title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (clip.summary.isNotBlank()) {
          Text(
            text = clip.summary,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
internal fun LeagueBadgeImage(
  url: String?,
  description: String?,
  size: Dp,
) {
  val context = LocalContext.current
  if (!url.isNullOrBlank()) {
    val request =
      remember(url, context) {
        ImageRequest.Builder(context)
          .data(url)
          .size(112, 112)
          .precision(Precision.INEXACT)
          .crossfade(false)
          .build()
      }
    AsyncImage(
      model = request,
      contentDescription = description,
      contentScale = ContentScale.Fit,
      modifier = Modifier.size(size),
    )
  } else {
    Icon(
      imageVector = Icons.Filled.EmojiEvents,
      contentDescription = description,
      tint = ElectricCrimson,
      modifier = Modifier.size(size),
    )
  }
}
