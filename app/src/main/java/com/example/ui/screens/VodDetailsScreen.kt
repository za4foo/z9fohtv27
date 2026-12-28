package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.data.VodEpisodeInfo
import com.example.data.VodMetadataService
import com.example.model.AppLanguage
import com.example.model.StreamServerOption
import com.example.model.UserSettingsState
import com.example.model.VodItem
import com.example.model.VodType
import com.example.model.VodWatchProgress
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.rememberIsTvDevice
import java.util.Locale
import kotlinx.coroutines.withTimeoutOrNull

private val DetailBackdropBase = Color(0xFF0A0B0F)
private val DetailGlassSurface = Color(0x731C202E)
private val DetailGenreBg = Color(0x4D1E2230)

@Composable
fun VodDetailsScreen(
  vod: VodItem,
  allVodItems: List<VodItem>,
  language: AppLanguage,
  userSettings: UserSettingsState = UserSettingsState(),
  watchProgressMap: Map<String, VodWatchProgress> = emptyMap(),
  isFavorite: Boolean,
  isInWatchlist: Boolean = false,
  isInPipMode: Boolean = false,
  onEnterPip: () -> Unit = {},
  sleepTimerRemainingSec: Int? = null,
  onSetSleepTimerMinutes: (Int) -> Unit = {},
  onBack: () -> Unit,
  onPlayVod: (VodItem) -> Unit = {},
  onOpenVodDetails: (VodItem) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onToggleWatchlist: (String) -> Unit = {},
  onSaveWatchProgress: (vodId: String, season: Int?, episode: Int?, episodeTitle: String, positionMs: Long, durationMs: Long) -> Unit = { _, _, _, _, _, _ -> },
  onShowFeedback: (String) -> Unit,
) {
  val context = LocalContext.current
  val isTv = rememberIsTvDevice()
  val isSeries = vod.mediaType == VodType.SERIES
  val displayTitle = remember(vod.id, language) { vod.localizedTitle(language) }

  var isPlayingFullscreen by remember(vod.id) { mutableStateOf(false) }
  var isPlayingTrailer by remember(vod.id) { mutableStateOf(false) }
  var selectedServerId by remember(vod.id) { mutableStateOf("primary") }
  var showResourcesDialog by remember(vod.id) { mutableStateOf(false) }

  val initialCached = remember(vod.id) { VodMetadataService.getCached(vod) }
  var details by remember(vod.id) { mutableStateOf(initialCached) }
  var isLoadingDetails by remember(vod.id) { mutableStateOf(initialCached == null) }

  BackHandler {
    when {
      isPlayingTrailer -> isPlayingTrailer = false
      isPlayingFullscreen -> isPlayingFullscreen = false
      else -> onBack()
    }
  }

  LaunchedEffect(vod.id) {
    if (details == null) {
      isLoadingDetails = true
      val fetched = withTimeoutOrNull(2_400L) { VodMetadataService.fetchDetails(vod) }
      if (fetched != null) {
        details = fetched
      }
      isLoadingDetails = false
    } else {
      isLoadingDetails = false
    }
  }

  val resolvedOverview = remember(vod, details) {
    vod.description.trim().ifBlank { details?.overview.orEmpty() }
  }
  val resolvedGenres = remember(vod, details) {
    val enrichedGenres = details?.genres.orEmpty()
    if (enrichedGenres.isNotEmpty()) enrichedGenres else VodMetadataService.parseGenres(vod.genre)
  }
  val resolvedYear = remember(vod, details) {
    vod.year.trim().ifBlank { details?.year.orEmpty() }
  }
  val resolvedRuntime = remember(vod, details) {
    vod.durationOrSeasons.trim().ifBlank { details?.runtimeLabel.orEmpty() }
  }
  val resolvedRating = remember(vod, details) {
    vod.rating.takeIf { it > 0.0 } ?: details?.rating ?: 0.0
  }
  val resolvedBackdrop = remember(vod, details) {
    vod.backdropUrl ?: details?.backdropUrl ?: vod.posterUrl
  }
  val resolvedPoster = remember(vod, details) {
    vod.posterUrl ?: vod.backdropUrl ?: details?.backdropUrl
  }
  val resolvedCast = details?.cast.orEmpty()
  val resolvedTagline = details?.tagline.orEmpty()
  val resolvedTrailerUrl = details?.trailerUrl?.takeIf { it.isNotBlank() }

  // Merge Admin-defined seasons & episodes (in backupServers) with metadata episodes
  val mergedEpisodes =
    remember(vod.id, vod.backupServers, vod.streamUrl, details, resolvedBackdrop) {
      if (!isSeries) return@remember emptyList()
      val adminEpisodes =
        vod.backupServers
          .filter { it.season != null && it.episode != null }
          .map { srv ->
            VodEpisodeInfo(
              season = srv.season ?: 1,
              episode = srv.episode ?: 1,
              title = srv.episodeTitle.ifBlank { srv.name.ifBlank { "Ep ${srv.episode}" } },
              duration = "",
              summary = "",
              imageUrl = srv.thumbnailUrl,
              streamUrl = srv.streamUrl,
            )
          }
      val apiEpisodes = details?.episodes.orEmpty()
      val mergedMap = linkedMapOf<Pair<Int, Int>, VodEpisodeInfo>()
      apiEpisodes.forEach { ep ->
        mergedMap[ep.season to ep.episode] = ep
      }
      adminEpisodes.forEach { adminEp ->
        val key = adminEp.season to adminEp.episode
        val existing = mergedMap[key]
        mergedMap[key] =
          if (existing != null) {
            existing.copy(
              title = adminEp.title.ifBlank { existing.title },
              imageUrl = adminEp.imageUrl ?: existing.imageUrl,
              streamUrl = adminEp.streamUrl,
            )
          } else {
            adminEp
          }
      }
      if (mergedMap.isEmpty() && vod.streamUrl.isNotBlank()) {
        val seasonHint =
          Regex("""(\d+)""")
            .find(vod.durationOrSeasons)
            ?.groupValues
            ?.getOrNull(1)
            ?.toIntOrNull()
            ?.coerceIn(1, 20) ?: 1
        for (s in 1..seasonHint) {
          mergedMap[s to 1] =
            VodEpisodeInfo(
              season = s,
              episode = 1,
              title = "Ep 1",
              imageUrl = resolvedBackdrop,
              streamUrl = vod.streamUrl,
            )
        }
      }
      mergedMap.values.sortedWith(compareBy<VodEpisodeInfo> { it.season }.thenBy { it.episode })
    }

  val availableSeasons =
    remember(mergedEpisodes, isSeries) {
      mergedEpisodes.map { it.season }.distinct().sorted().ifEmpty { if (isSeries) listOf(1) else emptyList() }
    }

  var selectedSeason by remember(vod.id) { mutableIntStateOf(availableSeasons.firstOrNull() ?: 1) }
  var selectedEpisodeNum by remember(vod.id) { mutableIntStateOf(1) }
  var appliedSavedEpisode by remember(vod.id) { mutableStateOf(false) }

  LaunchedEffect(availableSeasons, mergedEpisodes, watchProgressMap[vod.id]) {
    if (!appliedSavedEpisode && isSeries && mergedEpisodes.isNotEmpty()) {
      val savedRoot = watchProgressMap[vod.id]
      if (savedRoot?.season != null && savedRoot.episode != null) {
        val matchingEp =
          mergedEpisodes.firstOrNull {
            it.season == savedRoot.season && it.episode == savedRoot.episode
          }
        if (matchingEp != null) {
          selectedSeason = matchingEp.season
          selectedEpisodeNum = matchingEp.episode
          appliedSavedEpisode = true
          return@LaunchedEffect
        }
      }
    }
    if (availableSeasons.isNotEmpty() && selectedSeason !in availableSeasons) {
      selectedSeason = availableSeasons.first()
    }
  }

  val activeEpisode =
    remember(mergedEpisodes, selectedSeason, selectedEpisodeNum) {
      mergedEpisodes.firstOrNull { it.season == selectedSeason && it.episode == selectedEpisodeNum }
        ?: mergedEpisodes.firstOrNull { it.season == selectedSeason }
        ?: mergedEpisodes.firstOrNull()
    }

  val activeProgressKey =
    if (isSeries && activeEpisode != null) {
      VodWatchProgress.episodeStorageKey(vod.id, activeEpisode.season, activeEpisode.episode)
    } else {
      vod.id
    }
  val activeWatchProgress = watchProgressMap[activeProgressKey] ?: watchProgressMap[vod.id]
  val initialResumePositionMs =
    if (activeWatchProgress?.hasResumableProgress == true) activeWatchProgress.positionMs else 0L

  val activeStreamUrl =
    remember(vod.streamUrl, activeEpisode) {
      activeEpisode?.streamUrl?.takeIf { it.isNotBlank() } ?: vod.streamUrl
    }

  val nextEpisodeTarget =
    remember(mergedEpisodes, activeEpisode) {
      if (mergedEpisodes.isEmpty() || activeEpisode == null) return@remember null
      val idx =
        mergedEpisodes.indexOfFirst {
          it.season == activeEpisode.season && it.episode == activeEpisode.episode
        }
      if (idx in 0 until mergedEpisodes.lastIndex) mergedEpisodes[idx + 1] else null
    }

  val recommendedItems = remember(vod.id, resolvedGenres, allVodItems) {
    val targetGenres = resolvedGenres.map { it.lowercase() }.toSet()
    allVodItems
      .asSequence()
      .filter { it.id != vod.id && it.mediaType == vod.mediaType }
      .sortedWith(
        compareByDescending<VodItem> { candidate ->
          val g = candidate.genre.lowercase()
          targetGenres.count { token -> token.isNotBlank() && g.contains(token) }
        }.thenByDescending { it.rating },
      )
      .take(12)
      .toList()
  }

  val moreLikeThisItems = remember(vod.id, recommendedItems, allVodItems) {
    val recIds = recommendedItems.mapTo(HashSet()) { it.id }
    val sameTypeRemainder =
      allVodItems
        .asSequence()
        .filter { it.id != vod.id && it.id !in recIds && it.mediaType == vod.mediaType }
        .take(12)
        .toList()
    sameTypeRemainder.ifEmpty {
      allVodItems
        .asSequence()
        .filter { it.id != vod.id && it.id !in recIds }
        .take(12)
        .toList()
    }
  }

  val availableServers =
    remember(vod.id, activeStreamUrl, vod.backupServers, language) {
      val quality = vod.qualityBadge.ifBlank { "HD" }
      buildList {
        if (activeStreamUrl.isNotBlank()) {
          add(
            StreamServerOption(
              id = "primary",
              name =
                when (language) {
                  AppLanguage.ARABIC -> "السيرفر الرئيسي ($quality)"
                  AppLanguage.SORANI -> "سێرڤەری سەرەکی ($quality)"
                  AppLanguage.BADINI -> "سێرڤەرێ سەرەکی ($quality)"
                  AppLanguage.ENGLISH -> "Primary Server ($quality)"
                },
              streamUrl = activeStreamUrl,
            ),
          )
        }
        vod.backupServers
          .filter { it.season == null && it.streamUrl.isNotBlank() && it.streamUrl != activeStreamUrl }
          .forEach { add(it) }
      }
    }

  fun startPlaying(serverId: String = selectedServerId) {
    val chosenServer =
      availableServers.firstOrNull { it.id == serverId } ?: availableServers.firstOrNull()
    val urlToPlay = chosenServer?.streamUrl?.ifBlank { activeStreamUrl } ?: activeStreamUrl
    if (urlToPlay.isBlank()) {
      onShowFeedback(
        when (language) {
          AppLanguage.ARABIC -> "لا يوجد رابط متاح لهذا المحتوى"
          AppLanguage.SORANI -> "هیچ لینکێک بۆ ئەم ناوەڕۆکە نییە"
          AppLanguage.BADINI -> "چو لینک بۆ ڤی بەرهەمی نینن"
          AppLanguage.ENGLISH -> "No stream link available"
        },
      )
      return
    }
    if (chosenServer != null) {
      selectedServerId = chosenServer.id
    }
    isPlayingFullscreen = true
  }

  fun selectAndPlayEpisode(ep: VodEpisodeInfo) {
    selectedSeason = ep.season
    selectedEpisodeNum = ep.episode
    selectedServerId = "primary"
    if (!ep.streamUrl.isNullOrBlank() || vod.streamUrl.isNotBlank()) {
      isPlayingFullscreen = true
    }
  }

  fun openExternalStream() {
    val url = activeStreamUrl.trim()
    if (url.isBlank()) {
      onShowFeedback(
        when (language) {
          AppLanguage.ARABIC -> "لا يوجد رابط متاح لهذا المحتوى"
          AppLanguage.SORANI -> "هیچ لینکێک بۆ ئەم ناوەڕۆکە نییە"
          AppLanguage.BADINI -> "چو لینک بۆ ڤی بەرهەمی نینن"
          AppLanguage.ENGLISH -> "No stream link available"
        },
      )
      return
    }
    runCatching {
      val intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
    }.onFailure {
      onShowFeedback(
        when (language) {
          AppLanguage.ARABIC -> "تعذر فتح الرابط خارجياً"
          AppLanguage.SORANI -> "نەتوانرا لینکەکە لە دەرەوە بکرێتەوە"
          AppLanguage.BADINI -> "نەشیا لینک ژ دەرڤە بهێتە ڤەکرن"
          AppLanguage.ENGLISH -> "Could not open stream link externally"
        },
      )
    }
  }

  fun openTrailerPreview() {
    if (!resolvedTrailerUrl.isNullOrBlank()) {
      isPlayingTrailer = true
      return
    }
    val queryTitle = vod.title.ifBlank { displayTitle }
    val searchUrl = "https://www.youtube.com/results?search_query=${Uri.encode("$queryTitle official trailer")}"
    runCatching {
      val intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl)).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
    }.onFailure {
      onShowFeedback(
        when (language) {
          AppLanguage.ARABIC -> "لا يتوفر إعلان تشويقي حالياً"
          AppLanguage.SORANI -> "لە ئێستادا ترەیلەر بەردەست نییە"
          AppLanguage.BADINI -> "ل نها ترایلەر بەردەست نینە"
          AppLanguage.ENGLISH -> "Trailer preview unavailable"
        },
      )
    }
  }

  val watchFocusRequester = remember { FocusRequester() }
  LaunchedEffect(vod.id, isLoadingDetails, isPlayingFullscreen, isPlayingTrailer) {
    if (!isLoadingDetails && !isPlayingFullscreen && !isPlayingTrailer) {
      withFrameNanos {}
      withFrameNanos {}
      runCatching { watchFocusRequester.requestFocus() }
    }
  }

  val playerSubtitle =
    if (isSeries && activeEpisode != null) "S${activeEpisode.season} • E${activeEpisode.episode}"
    else null

  val nextEpisodeLabel =
    when (language) {
      AppLanguage.ENGLISH -> "Next Episode"
      AppLanguage.ARABIC -> "الحلقة التالية"
      AppLanguage.SORANI -> "ئەڵقەی داهاتوو"
      AppLanguage.BADINI -> "حەڵقا داهاتی"
    }

  val watchLabel =
    if (activeWatchProgress?.hasResumableProgress == true) {
      val timeStr = VodWatchProgress.formatDurationMs(activeWatchProgress.positionMs)
      if (isSeries && activeEpisode != null) {
        when (language) {
          AppLanguage.ENGLISH -> "Resume S${activeEpisode.season} E${activeEpisode.episode} • $timeStr"
          AppLanguage.ARABIC -> "استئناف S${activeEpisode.season} E${activeEpisode.episode} • $timeStr"
          else -> "بەردەوامبە S${activeEpisode.season} E${activeEpisode.episode} • $timeStr"
        }
      } else {
        when (language) {
          AppLanguage.ENGLISH -> "Resume • $timeStr"
          AppLanguage.ARABIC -> "استئناف • $timeStr"
          else -> "بەردەوامبە • $timeStr"
        }
      }
    } else if (isSeries && activeEpisode != null) {
      when (language) {
        AppLanguage.ENGLISH -> "Watch S${activeEpisode.season} E${activeEpisode.episode}"
        AppLanguage.ARABIC -> "مشاهدة S${activeEpisode.season} E${activeEpisode.episode}"
        AppLanguage.SORANI -> "سەیرکردن S${activeEpisode.season} E${activeEpisode.episode}"
        AppLanguage.BADINI -> "سەیرکرن S${activeEpisode.season} E${activeEpisode.episode}"
      }
    } else {
      when (language) {
        AppLanguage.ENGLISH -> "Watch Now"
        AppLanguage.ARABIC -> "مشاهدة الآن"
        AppLanguage.SORANI -> "سەیرکردن"
        AppLanguage.BADINI -> "سەیرکرن"
      }
    }

  val favoritesLabel =
    if (isFavorite) {
      when (language) {
        AppLanguage.ENGLISH -> "In Favorites"
        AppLanguage.ARABIC -> "في المفضلة"
        AppLanguage.SORANI -> "لە دڵخوازەکان"
        AppLanguage.BADINI -> "د دڵخوازان دا"
      }
    } else {
      when (language) {
        AppLanguage.ENGLISH -> "Add to Favorites"
        AppLanguage.ARABIC -> "أضف للمفضلة"
        AppLanguage.SORANI -> "زیادکردن بۆ دڵخواز"
        AppLanguage.BADINI -> "زێدەکرن بۆ دڵخوازان"
      }
    }

  val watchlistLabel =
    if (isInWatchlist) {
      when (language) {
        AppLanguage.ENGLISH -> "In Watchlist"
        AppLanguage.ARABIC -> "في قائمتي"
        AppLanguage.SORANI -> "لە لیستەكەمدا"
        AppLanguage.BADINI -> "د لیستا من دا"
      }
    } else {
      when (language) {
        AppLanguage.ENGLISH -> "Watchlist"
        AppLanguage.ARABIC -> "قائمتي"
        AppLanguage.SORANI -> "لیستەکەم"
        AppLanguage.BADINI -> "لیستا من"
      }
    }

  val trailerLabel =
    when (language) {
      AppLanguage.ENGLISH -> "Trailer"
      AppLanguage.ARABIC -> "إعلان"
      AppLanguage.SORANI -> "ترەیلەر"
      AppLanguage.BADINI -> "ترایلەر"
    }

  val resourcesLabel =
    when (language) {
      AppLanguage.ENGLISH -> "Servers"
      AppLanguage.ARABIC -> "المصادر"
      AppLanguage.SORANI -> "سێرڤەر"
      AppLanguage.BADINI -> "ژێدەر"
    }

  val castLabel =
    when (language) {
      AppLanguage.ENGLISH -> "Cast"
      AppLanguage.ARABIC -> "طاقم التمثيل"
      AppLanguage.SORANI -> "ئەکتەرەکان"
      AppLanguage.BADINI -> "ئەکتەر و کاست"
    }

  val fallbackOverview =
    remember(resolvedOverview, displayTitle, resolvedYear, resolvedGenres, vod, language) {
      resolvedOverview.ifBlank {
        val typeName = vod.mediaType.localizedLabel(language)
        val genreText = resolvedGenres.joinToString(" • ").ifBlank { vod.genre }
        val yearPart = if (resolvedYear.isNotBlank()) " ($resolvedYear)" else ""
        "$displayTitle$yearPart — $typeName" + if (genreText.isNotBlank()) " • $genreText" else ""
      }
    }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(DetailBackdropBase)
        .testTag("vod_details_screen"),
  ) {
    // 1. Full-Bleed Cinematic Backdrop Artwork
    if (!resolvedBackdrop.isNullOrBlank()) {
      val bgRequest =
        remember(resolvedBackdrop, context) {
          ImageRequest.Builder(context)
            .data(resolvedBackdrop)
            .size(1280, 720)
            .precision(Precision.INEXACT)
            .crossfade(true)
            .build()
        }
      AsyncImage(
        model = bgRequest,
        contentDescription = displayTitle,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }

    // Smooth dark atmospheric gradient scrims matching the cinematic reference layout
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.horizontalGradient(
              0.0f to Color(0xEC0A0B0F),
              0.38f to Color(0xCC0A0B0F),
              0.72f to Color(0x8A0A0B0F),
              1.0f to Color(0x660A0B0F),
            )
          ),
    )
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              0.0f to Color(0x880A0B0F),
              0.25f to Color(0x280A0B0F),
              0.62f to Color(0xCC0A0B0F),
              1.0f to DetailBackdropBase,
            )
          ),
    )

    // 2. Loading Arc Overlay while fetching rich details (00:02 of reference video)
    if (isLoadingDetails) {
      Box(
        modifier = Modifier.fillMaxSize().background(Color(0x990A0B0F)),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(
          color = ElectricCrimson,
          trackColor = Color.White.copy(alpha = 0.14f),
          strokeWidth = 3.5.dp,
          modifier = Modifier.size(56.dp).testTag("vod_details_loading_spinner"),
        )
      }
    } else {
      // 3. Unified Fullscreen Cinematic Movie / Series Details Layout
      BoxWithConstraints(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
      ) {
        val isWide = maxWidth >= 600.dp || isTv
        val sidePad = if (isWide) 32.dp else 16.dp

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(top = if (isWide) 18.dp else 12.dp, bottom = 36.dp),
          verticalArrangement = Arrangement.spacedBy(if (isWide) 22.dp else 18.dp),
        ) {
          // Top floating circular Back Arrow + Quality pill
          item(key = "details_top_controls") {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = sidePad),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              var backFocused by remember { mutableStateOf(false) }
              Surface(
                onClick = onBack,
                shape = CircleShape,
                color = if (backFocused) Color(0xAA252A3A) else Color(0x6612141E),
                border =
                  BorderStroke(
                    width = if (backFocused) 2.5.dp else 1.dp,
                    color = if (backFocused) Color.White else Color.White.copy(alpha = 0.25f),
                  ),
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .onFocusChanged { backFocused = it.isFocused }
                    .testTag("vod_details_back_btn"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }

              if (vod.qualityBadge.isNotBlank()) {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = ElectricCrimson.copy(alpha = 0.92f),
                ) {
                  Text(
                    text = vod.qualityBadge,
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontWeight = FontWeight.Bold,
                      fontSize = 11.sp,
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                  )
                }
              }
            }
          }

          // Hero Row: Poster on Left + Title, Meta, Genres, Overview & Pill Actions on Right
          item(key = "details_hero") {
            if (isWide) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = sidePad),
                horizontalArrangement = Arrangement.spacedBy(26.dp),
                verticalAlignment = Alignment.Top,
              ) {
                VodHeroPosterCard(
                  imageUrl = resolvedPoster,
                  title = displayTitle,
                  modifier = Modifier.width(172.dp).aspectRatio(0.67f),
                )

                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.headlineLarge.copy(
                      fontWeight = FontWeight.Black,
                      fontSize = 31.sp,
                      lineHeight = 36.sp,
                    ),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )

                  if (resolvedTagline.isNotBlank()) {
                    Text(
                      text = "\"$resolvedTagline\"",
                      style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                      color = Color.White.copy(alpha = 0.72f),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }

                  VodInlineMetaRow(
                    rating = resolvedRating,
                    year = resolvedYear,
                    isSeries = isSeries,
                    seasonsCount = availableSeasons.size,
                    episodesCount = mergedEpisodes.size,
                    runtimeLabel = resolvedRuntime,
                    language = language,
                  )

                  if (resolvedGenres.isNotEmpty()) {
                    VodGenrePillsRow(genres = resolvedGenres)
                  }

                  Text(
                    text = fallbackOverview,
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontSize = 14.5.sp,
                      lineHeight = 21.sp,
                    ),
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                  )

                  Spacer(modifier = Modifier.height(2.dp))

                  VodCinematicActionButtons(
                    watchLabel = watchLabel,
                    favoritesLabel = favoritesLabel,
                    watchlistLabel = watchlistLabel,
                    trailerLabel = trailerLabel,
                    resourcesLabel = resourcesLabel,
                    isFavorite = isFavorite,
                    isInWatchlist = isInWatchlist,
                    showResources = availableServers.size > 1,
                    resumeProgressFraction =
                      if (activeWatchProgress?.hasResumableProgress == true) activeWatchProgress.progressFraction else 0f,
                    watchFocusRequester = watchFocusRequester,
                    onWatchNow = { startPlaying() },
                    onToggleFavorite = { onToggleFavorite(vod.id) },
                    onToggleWatchlist = { onToggleWatchlist(vod.id) },
                    onWatchTrailer = ::openTrailerPreview,
                    onOpenResources = { showResourcesDialog = true },
                    onOpenExternal = ::openExternalStream,
                  )
                }
              }
            } else {
              Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = sidePad),
                verticalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(14.dp),
                  verticalAlignment = Alignment.Top,
                ) {
                  VodHeroPosterCard(
                    imageUrl = resolvedPoster,
                    title = displayTitle,
                    modifier = Modifier.width(110.dp).aspectRatio(0.67f),
                  )
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text(
                      text = displayTitle,
                      style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp,
                        lineHeight = 26.sp,
                      ),
                      color = Color.White,
                      maxLines = 3,
                      overflow = TextOverflow.Ellipsis,
                    )
                    VodInlineMetaRow(
                      rating = resolvedRating,
                      year = resolvedYear,
                      isSeries = isSeries,
                      seasonsCount = availableSeasons.size,
                      episodesCount = mergedEpisodes.size,
                      runtimeLabel = resolvedRuntime,
                      language = language,
                    )
                    if (resolvedGenres.isNotEmpty()) {
                      VodGenrePillsRow(genres = resolvedGenres)
                    }
                  }
                }

                Text(
                  text = fallbackOverview,
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                  ),
                  color = Color.White.copy(alpha = 0.88f),
                  maxLines = 5,
                  overflow = TextOverflow.Ellipsis,
                )

                VodCinematicActionButtons(
                  watchLabel = watchLabel,
                  favoritesLabel = favoritesLabel,
                  watchlistLabel = watchlistLabel,
                  trailerLabel = trailerLabel,
                  resourcesLabel = resourcesLabel,
                  isFavorite = isFavorite,
                  isInWatchlist = isInWatchlist,
                  showResources = availableServers.size > 1,
                  resumeProgressFraction =
                    if (activeWatchProgress?.hasResumableProgress == true) activeWatchProgress.progressFraction else 0f,
                  watchFocusRequester = watchFocusRequester,
                  onWatchNow = { startPlaying() },
                  onToggleFavorite = { onToggleFavorite(vod.id) },
                  onToggleWatchlist = { onToggleWatchlist(vod.id) },
                  onWatchTrailer = ::openTrailerPreview,
                  onOpenResources = { showResourcesDialog = true },
                  onOpenExternal = ::openExternalStream,
                )
              }
            }
          }

          // Cast Section directly below Hero (exact layout of 00:03–00:05 in reference video)
          if (resolvedCast.isNotEmpty()) {
            item(key = "details_cast") {
              VodCastSection(
                title = castLabel,
                cast = resolvedCast,
                horizontalPadding = sidePad,
                avatarSize = if (isWide) 80.dp else 66.dp,
                showAccentBar = false,
              )
            }
          }

          // Season selector + Episodes strip for Series
          if (isSeries && mergedEpisodes.isNotEmpty()) {
            item(key = "details_seasons_episodes") {
              Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                VodSeasonSelectorPill(
                  seasons = availableSeasons,
                  selectedSeason = selectedSeason,
                  language = language,
                  onSelectSeason = { season ->
                    selectedSeason = season
                    selectedEpisodeNum =
                      mergedEpisodes.firstOrNull { it.season == season }?.episode ?: 1
                  },
                  modifier = Modifier.padding(horizontal = sidePad),
                )
                VodEpisodesStrip(
                  vodId = vod.id,
                  episodes = mergedEpisodes,
                  selectedSeason = selectedSeason,
                  selectedEpisode = activeEpisode?.episode ?: 1,
                  fallbackBackdropUrl = resolvedBackdrop,
                  language = language,
                  watchProgressMap = watchProgressMap,
                  onSelectEpisode = ::selectAndPlayEpisode,
                )
              }
            }
          }

          if (recommendedItems.isNotEmpty()) {
            item(key = "details_recommended") {
              VodPosterCarouselSection(
                title =
                  when (language) {
                    AppLanguage.ENGLISH -> "Recommended"
                    AppLanguage.ARABIC -> "موصى به"
                    AppLanguage.SORANI -> "پێشنیارکراو"
                    AppLanguage.BADINI -> "پێشنیارکری"
                  },
                items = recommendedItems,
                language = language,
                sectionTag = "vod_details_recommended",
                onSelectVod = onOpenVodDetails,
              )
            }
          }

          if (moreLikeThisItems.isNotEmpty()) {
            item(key = "details_more_like_this") {
              VodPosterCarouselSection(
                title =
                  when (language) {
                    AppLanguage.ENGLISH -> "More Like This"
                    AppLanguage.ARABIC -> "المزيد مثل هذا"
                    AppLanguage.SORANI -> "هاوشێوەی ئەمە"
                    AppLanguage.BADINI -> "وەک ڤی بەرهەمی"
                  },
                items = moreLikeThisItems,
                language = language,
                sectionTag = "vod_details_more_like_this",
                onSelectVod = onOpenVodDetails,
              )
            }
          }
        }
      }
    }

    // 4. Fullscreen Video Playback Overlay
    if (isPlayingFullscreen) {
      Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        VodUnifiedPlayerSurface(
          vod = vod,
          activeTitle = displayTitle,
          subtitle = playerSubtitle,
          primaryStreamUrl = activeStreamUrl,
          selectedServerId = selectedServerId,
          onSelectServerId = { selectedServerId = it },
          availableServers = availableServers,
          backdropUrl = activeEpisode?.imageUrl ?: resolvedBackdrop,
          language = language,
          userSettings = userSettings,
          isPlayingActive = true,
          isFullscreen = true,
          isInPipMode = isInPipMode,
          onEnterPip = onEnterPip,
          sleepTimerRemainingSec = sleepTimerRemainingSec,
          onSetSleepTimerMinutes = onSetSleepTimerMinutes,
          onStartPlaying = { startPlaying() },
          onToggleFullscreen = { isPlayingFullscreen = false },
          onExitFullscreen = { isPlayingFullscreen = false },
          onNextEpisode = nextEpisodeTarget?.let { next -> { selectAndPlayEpisode(next) } },
          nextEpisodeLabel = nextEpisodeLabel,
          initialResumePositionMs = initialResumePositionMs,
          onSaveProgress = { posMs, durMs ->
            onSaveWatchProgress(
              vod.id,
              if (isSeries) activeEpisode?.season else null,
              if (isSeries) activeEpisode?.episode else null,
              activeEpisode?.title.orEmpty(),
              posMs,
              durMs,
            )
          },
          modifier = Modifier.fillMaxSize(),
        )
      }
    } else if (isPlayingTrailer && !resolvedTrailerUrl.isNullOrBlank()) {
      Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        VodUnifiedPlayerSurface(
          vod = vod,
          activeTitle = "$displayTitle — $trailerLabel",
          subtitle = trailerLabel,
          primaryStreamUrl = resolvedTrailerUrl,
          selectedServerId = "trailer",
          onSelectServerId = {},
          availableServers =
            listOf(
              StreamServerOption(
                id = "trailer",
                name = trailerLabel,
                streamUrl = resolvedTrailerUrl,
              ),
            ),
          backdropUrl = resolvedBackdrop,
          language = language,
          userSettings = userSettings,
          isPlayingActive = true,
          isFullscreen = true,
          isInPipMode = isInPipMode,
          onEnterPip = onEnterPip,
          sleepTimerRemainingSec = sleepTimerRemainingSec,
          onSetSleepTimerMinutes = onSetSleepTimerMinutes,
          onStartPlaying = { isPlayingTrailer = true },
          onToggleFullscreen = { isPlayingTrailer = false },
          onExitFullscreen = { isPlayingTrailer = false },
          onNextEpisode = null,
          nextEpisodeLabel = "",
          initialResumePositionMs = 0L,
          onSaveProgress = { _, _ -> },
          modifier = Modifier.fillMaxSize(),
        )
      }
    }
  }

  if (showResourcesDialog && !isInPipMode) {
    VodResourcesDialog(
      servers = availableServers,
      selectedServerId = selectedServerId,
      language = language,
      onSelectServer = { chosen ->
        showResourcesDialog = false
        startPlaying(chosen.id)
      },
      onDismiss = { showResourcesDialog = false },
    )
  }
}

@Composable
private fun VodHeroPosterCard(
  imageUrl: String?,
  title: String,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val shape = remember { RoundedCornerShape(14.dp) }
  Surface(
    shape = shape,
    color = Color(0xFF151722),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
    shadowElevation = 10.dp,
    modifier = modifier,
  ) {
    if (!imageUrl.isNullOrBlank()) {
      val req =
        remember(imageUrl, context) {
          ImageRequest.Builder(context)
            .data(imageUrl)
            .size(420, 630)
            .precision(Precision.INEXACT)
            .crossfade(true)
            .build()
        }
      AsyncImage(
        model = req,
        contentDescription = title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Filled.Theaters,
          contentDescription = title,
          tint = TextSecondary.copy(alpha = 0.5f),
          modifier = Modifier.size(42.dp),
        )
      }
    }
  }
}

@Composable
private fun VodInlineMetaRow(
  rating: Double,
  year: String,
  isSeries: Boolean,
  seasonsCount: Int,
  episodesCount: Int,
  runtimeLabel: String,
  language: AppLanguage,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.horizontalScroll(rememberScrollState()),
  ) {
    if (rating > 0.0) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Star,
          contentDescription = null,
          tint = AmberGold,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = String.format(Locale.US, "%.1f", rating),
          style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
          ),
          color = AmberGold,
        )
      }
    }
    if (year.isNotBlank()) {
      if (rating > 0.0) MetaDot()
      Text(
        text = year,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
        color = Color.White.copy(alpha = 0.85f),
      )
    }
    if (isSeries) {
      if (seasonsCount > 0) {
        MetaDot()
        Text(
          text =
            when (language) {
              AppLanguage.ARABIC -> "$seasonsCount مواسم"
              AppLanguage.SORANI, AppLanguage.BADINI -> "$seasonsCount وەرز"
              AppLanguage.ENGLISH -> "$seasonsCount Seasons"
            },
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
          color = Color.White.copy(alpha = 0.85f),
        )
      }
      if (episodesCount > 0) {
        MetaDot()
        Text(
          text =
            when (language) {
              AppLanguage.ARABIC -> "$episodesCount حلقات"
              AppLanguage.SORANI, AppLanguage.BADINI -> "$episodesCount حەڵقە"
              AppLanguage.ENGLISH -> "$episodesCount Episodes"
            },
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
          color = Color.White.copy(alpha = 0.85f),
        )
      }
    } else if (runtimeLabel.isNotBlank()) {
      if (rating > 0.0 || year.isNotBlank()) MetaDot()
      Text(
        text = runtimeLabel,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
        color = Color.White.copy(alpha = 0.85f),
      )
    }
  }
}

@Composable
private fun MetaDot() {
  Text(
    text = "•",
    style = MaterialTheme.typography.labelLarge,
    color = Color.White.copy(alpha = 0.5f),
  )
}

@Composable
private fun VodGenrePillsRow(genres: List<String>) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.horizontalScroll(rememberScrollState()),
  ) {
    genres.take(5).forEach { genre ->
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = DetailGenreBg,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
      ) {
        Text(
          text = genre,
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
          ),
          color = Color.White.copy(alpha = 0.94f),
          maxLines = 1,
          modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
        )
      }
    }
  }
}

@Composable
private fun VodCinematicActionButtons(
  watchLabel: String,
  favoritesLabel: String,
  watchlistLabel: String,
  trailerLabel: String,
  resourcesLabel: String,
  isFavorite: Boolean,
  isInWatchlist: Boolean,
  showResources: Boolean,
  resumeProgressFraction: Float = 0f,
  watchFocusRequester: FocusRequester,
  onWatchNow: () -> Unit,
  onToggleFavorite: () -> Unit,
  onToggleWatchlist: () -> Unit,
  onWatchTrailer: () -> Unit,
  onOpenResources: () -> Unit,
  onOpenExternal: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    var watchFocused by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Button(
        onClick = onWatchNow,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = if (watchFocused) ElectricCrimson else Color(0xFFF3F4F6),
            contentColor = if (watchFocused) Color.White else Color(0xFF0B0C10),
          ),
        shape = RoundedCornerShape(50.dp),
        border = if (watchFocused) BorderStroke(2.5.dp, Color.White) else null,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        modifier =
          Modifier
            .height(48.dp)
            .focusRequester(watchFocusRequester)
            .onFocusChanged { watchFocused = it.isFocused }
            .testTag("vod_details_watch_btn"),
      ) {
        Icon(
          imageVector = Icons.Filled.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = watchLabel,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          maxLines = 1,
        )
      }
      if (resumeProgressFraction > 0.02f) {
        Box(
          modifier =
            Modifier
              .width(136.dp)
              .height(3.5.dp)
              .clip(RoundedCornerShape(50.dp))
              .background(Color.White.copy(alpha = 0.22f))
              .align(Alignment.CenterHorizontally),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(resumeProgressFraction.coerceIn(0f, 1f))
                .height(3.5.dp)
                .background(ElectricCrimson),
          )
        }
      }
    }

    var watchlistFocused by remember { mutableStateOf(false) }
    Surface(
      onClick = onToggleWatchlist,
      shape = RoundedCornerShape(50.dp),
      color =
        when {
          watchlistFocused -> Color(0xAA252A3C)
          isInWatchlist -> AmberGold.copy(alpha = 0.22f)
          else -> DetailGlassSurface
        },
      border =
        BorderStroke(
          width = if (watchlistFocused) 2.5.dp else 1.dp,
          color =
            when {
              watchlistFocused -> Color.White
              isInWatchlist -> AmberGold
              else -> Color.White.copy(alpha = 0.28f)
            },
        ),
      modifier =
        Modifier
          .height(48.dp)
          .onFocusChanged { watchlistFocused = it.isFocused }
          .testTag("vod_details_watchlist_btn"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
      ) {
        Icon(
          imageVector = if (isInWatchlist) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
          contentDescription = watchlistLabel,
          tint = if (isInWatchlist) AmberGold else Color.White,
          modifier = Modifier.size(19.dp),
        )
        Text(
          text = watchlistLabel,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = Color.White,
          maxLines = 1,
        )
      }
    }

    var trailerFocused by remember { mutableStateOf(false) }
    Surface(
      onClick = onWatchTrailer,
      shape = RoundedCornerShape(50.dp),
      color = if (trailerFocused) Color(0xAA252A3C) else DetailGlassSurface,
      border =
        BorderStroke(
          width = if (trailerFocused) 2.5.dp else 1.dp,
          color = if (trailerFocused) Color.White else Color.White.copy(alpha = 0.28f),
        ),
      modifier =
        Modifier
          .height(48.dp)
          .onFocusChanged { trailerFocused = it.isFocused }
          .testTag("vod_details_trailer_btn"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Movie,
          contentDescription = trailerLabel,
          tint = Color.White,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = trailerLabel,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = Color.White,
          maxLines = 1,
        )
      }
    }

    var favFocused by remember { mutableStateOf(false) }
    Surface(
      onClick = onToggleFavorite,
      shape = RoundedCornerShape(50.dp),
      color =
        when {
          favFocused -> Color(0xAA252A3C)
          isFavorite -> ElectricCrimson.copy(alpha = 0.28f)
          else -> DetailGlassSurface
        },
      border =
        BorderStroke(
          width = if (favFocused) 2.5.dp else 1.dp,
          color =
            when {
              favFocused -> Color.White
              isFavorite -> ElectricCrimson
              else -> Color.White.copy(alpha = 0.28f)
            },
        ),
      modifier =
        Modifier
          .height(48.dp)
          .onFocusChanged { favFocused = it.isFocused }
          .testTag("vod_details_favorite_btn"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
          contentDescription = favoritesLabel,
          tint = if (isFavorite) ElectricCrimson else Color.White,
          modifier = Modifier.size(19.dp),
        )
        Text(
          text = favoritesLabel,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = Color.White,
          maxLines = 1,
        )
      }
    }

    if (showResources) {
      var resFocused by remember { mutableStateOf(false) }
      Surface(
        onClick = onOpenResources,
        shape = RoundedCornerShape(50.dp),
        color = if (resFocused) Color(0xAA252A3C) else DetailGlassSurface,
        border =
          BorderStroke(
            width = if (resFocused) 2.5.dp else 1.dp,
            color = if (resFocused) Color.White else Color.White.copy(alpha = 0.25f),
          ),
        modifier =
          Modifier
            .height(48.dp)
            .onFocusChanged { resFocused = it.isFocused }
            .testTag("vod_details_resources_btn"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.VideoLibrary,
            contentDescription = resourcesLabel,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = resourcesLabel,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            maxLines = 1,
          )
        }
      }
    }

    var dlFocused by remember { mutableStateOf(false) }
    Surface(
      onClick = onOpenExternal,
      shape = CircleShape,
      color = if (dlFocused) Color(0xAA252A3C) else DetailGlassSurface,
      border =
        BorderStroke(
          width = if (dlFocused) 2.5.dp else 1.dp,
          color = if (dlFocused) Color.White else Color.White.copy(alpha = 0.25f),
        ),
      modifier =
        Modifier
          .minimumInteractiveComponentSize()
          .size(48.dp)
          .onFocusChanged { dlFocused = it.isFocused }
          .testTag("vod_details_download_btn"),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Filled.Download,
          contentDescription = "Open stream externally",
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
private fun VodSeasonSelectorPill(
  seasons: List<Int>,
  selectedSeason: Int,
  language: AppLanguage,
  onSelectSeason: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }
  var focused by remember { mutableStateOf(false) }

  fun seasonLabel(s: Int): String =
    when (language) {
      AppLanguage.ARABIC -> "الموسم $s"
      AppLanguage.SORANI -> "وەرزی $s"
      AppLanguage.BADINI -> "وەرزێ $s"
      AppLanguage.ENGLISH -> "Season $s"
    }

  Box(modifier = modifier) {
    Surface(
      onClick = { if (seasons.isNotEmpty()) expanded = true },
      shape = RoundedCornerShape(50.dp),
      color = if (focused) Color(0xAA252A3C) else DetailGlassSurface,
      border =
        BorderStroke(
          width = if (focused) 2.5.dp else 1.dp,
          color = if (focused) Color.White else Color.White.copy(alpha = 0.28f),
        ),
      modifier =
        Modifier
          .height(48.dp)
          .onFocusChanged { focused = it.isFocused }
          .testTag("vod_details_season_dropdown"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.FolderCopy,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = seasonLabel(selectedSeason),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = Color.White,
        )
        Icon(
          imageVector = Icons.Filled.KeyboardArrowDown,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier.background(Color(0xFF171923)),
    ) {
      seasons.forEach { season ->
        DropdownMenuItem(
          text = {
            Text(
              text = seasonLabel(season),
              color = if (season == selectedSeason) ElectricCrimson else Color.White,
              fontWeight = if (season == selectedSeason) FontWeight.Bold else FontWeight.Medium,
            )
          },
          onClick = {
            expanded = false
            onSelectSeason(season)
          },
        )
      }
    }
  }
}
