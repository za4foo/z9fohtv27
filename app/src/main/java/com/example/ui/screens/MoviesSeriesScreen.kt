package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.view.KeyEvent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import coil.Coil
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.model.AppLanguage
import com.example.model.VodFilter
import com.example.model.VodItem
import com.example.model.VodType
import com.example.ui.CloudVodState
import com.example.ui.TvUiState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.rememberIsTvDevice
import java.util.Locale
import kotlinx.coroutines.flow.distinctUntilChanged

private val MoviesCrimsonFill = Color(0xFFC5121B)
private val MoviesCrimsonBorder = Color(0xFFE50914)
private val MoviesCardBg = Color(0xFF13151E)
private val MoviesChipBg = Color(0xFF13151E)

enum class VodCatalogMode {
  MOVIES,
  TV_SHOWS,
}

private enum class MoviesPrimaryTab(
  val labelEn: String,
  val labelBadini: String,
  val labelSorani: String,
  val labelAr: String,
  val tvLabelEn: String,
  val tvLabelBadini: String,
  val tvLabelSorani: String,
  val tvLabelAr: String,
) {
  POPULAR(
    labelEn = "Popular",
    labelBadini = "بەناوبانگ",
    labelSorani = "بەناوبانگ",
    labelAr = "الأكثر شعبية",
    tvLabelEn = "Popular",
    tvLabelBadini = "بەناوبانگ",
    tvLabelSorani = "بەناوبانگ",
    tvLabelAr = "الأكثر شعبية",
  ),
  TOP_RATED(
    labelEn = "Top Rated",
    labelBadini = "باشترین",
    labelSorani = "بەرزترین پلە",
    labelAr = "الأعلى تقييماً",
    tvLabelEn = "Top Rated",
    tvLabelBadini = "باشترین",
    tvLabelSorani = "بەرزترین پلە",
    tvLabelAr = "الأعلى تقييماً",
  ),
  UPCOMING(
    labelEn = "Upcoming",
    labelBadini = "داهاتی",
    labelSorani = "داهاتوو",
    labelAr = "قريباً",
    tvLabelEn = "Airing Today",
    tvLabelBadini = "ئەڤرۆ دهێنە پەخشکرن",
    tvLabelSorani = "ئەمڕۆ پەخش دەکرێت",
    tvLabelAr = "يعرض اليوم",
  ),
  NOW_PLAYING(
    labelEn = "Now Playing",
    labelBadini = "نها بەردەست",
    labelSorani = "ئێستا بەردەست",
    labelAr = "يعرض الآن",
    tvLabelEn = "On The Air",
    tvLabelBadini = "ل سەر هەوای",
    tvLabelSorani = "لەسەر هەوا",
    tvLabelAr = "على الهواء",
  );

  fun localizedLabel(language: AppLanguage, mode: VodCatalogMode = VodCatalogMode.MOVIES): String =
    if (mode == VodCatalogMode.TV_SHOWS) {
      when (language) {
        AppLanguage.ENGLISH -> tvLabelEn
        AppLanguage.BADINI -> tvLabelBadini
        AppLanguage.SORANI -> tvLabelSorani
        AppLanguage.ARABIC -> tvLabelAr
      }
    } else {
      when (language) {
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.BADINI -> labelBadini
        AppLanguage.SORANI -> labelSorani
        AppLanguage.ARABIC -> labelAr
      }
    }
}

private enum class MediaTypeTab(
  val labelEn: String,
  val labelBadini: String,
  val labelSorani: String,
  val labelAr: String,
) {
  ALL("All", "هەمی", "هەموو", "الكل"),
  MOVIES("Movies", "فلم", "فیلمەکان", "أفلام"),
  SERIES("Series", "زنجیرە", "زنجیرەکان", "مسلسلات"),
  ANIME("Anime", "ئەنیمێ", "ئەنیمێ", "أنمي"),
  SHORTS("Shorts", "کورتەفلم", "کورتەفیلم", "أفلام قصيرة");

  fun localizedLabel(language: AppLanguage): String =
    when (language) {
      AppLanguage.ENGLISH -> labelEn
      AppLanguage.BADINI -> labelBadini
      AppLanguage.SORANI -> labelSorani
      AppLanguage.ARABIC -> labelAr
    }
}

internal fun isAnimeVodItem(item: VodItem): Boolean {
  val g = item.genre.lowercase()
  return g.contains("animation") ||
    g.contains("anime") ||
    g.contains("ئەنیمێ") ||
    g.contains("ئەنیمەیشن") ||
    g.contains("کارتۆن")
}

private val shortMinutesRegex = Regex("""(\d+)\s*(m|min|خولەک|خ|دەق)""", RegexOption.IGNORE_CASE)

internal fun isShortVodItem(item: VodItem): Boolean {
  val g = item.genre.lowercase()
  if (g.contains("short") || g.contains("کورت")) return true
  val dur = item.durationOrSeasons.trim()
  if (dur.isEmpty()) return false
  val lowerDur = dur.lowercase()
  if (
    lowerDur.contains("h") ||
      lowerDur.contains("season") ||
      lowerDur.contains("وەر") ||
      lowerDur.contains("سێزن") ||
      lowerDur.contains("سە")
  ) {
    return false
  }
  val match = shortMinutesRegex.find(dur) ?: return false
  val minutes = match.groupValues[1].toIntOrNull() ?: return false
  return minutes in 1..45
}

internal fun matchesVodGenre(item: VodItem, genreKey: String): Boolean {
  if (genreKey == "All") return true
  val g = item.genre.lowercase()
  return when (genreKey) {
    "Kurdish" ->
      g.contains("kurdish") ||
        g.contains("badini") ||
        g.contains("sorani") ||
        g.contains("کوردی") ||
        g.contains("بادینی") ||
        g.contains("سۆرانی")
    "Action" -> g.contains("action") || g.contains("ئەکشن")
    "Adventure" -> g.contains("adventure") || g.contains("سەرکێشی")
    "Action & Adventure" ->
      g.contains("action") || g.contains("adventure") || g.contains("ئەکشن") || g.contains("سەرکێشی")
    "Animation" -> isAnimeVodItem(item)
    "Comedy" -> g.contains("comedy") || g.contains("کۆمیدی")
    "Crime" -> g.contains("crime") || g.contains("تاوان")
    "Documentary" -> g.contains("documentary") || g.contains("بەڵگەنامە") || g.contains("وثائقي")
    "Drama" -> g.contains("drama") || g.contains("دراما")
    "Family" -> g.contains("family") || g.contains("خێزانی") || g.contains("عائلي")
    "Kids" -> g.contains("kids") || g.contains("زارۆک") || g.contains("أطفال")
    "Mystery" -> g.contains("mystery") || g.contains("نهێنی") || g.contains("غموض")
    "Reality" -> g.contains("reality") || g.contains("واقیع") || g.contains("بەرنام") || g.contains("تلفزيوني")
    "Sci-Fi" -> g.contains("sci-fi") || g.contains("scifi") || g.contains("science") || g.contains("زانستی")
    "Sci-Fi & Fantasy" ->
      g.contains("sci-fi") || g.contains("scifi") || g.contains("fantasy") || g.contains("science") || g.contains("زانستی")
    "Horror" -> g.contains("horror") || g.contains("ترس") || g.contains("رعب")
    "Thriller" -> g.contains("thriller") || g.contains("هەژێنەر") || g.contains("إثارة")
    else -> g.contains(genreKey.lowercase())
  }
}

@Composable
fun MoviesSeriesTab(
  uiState: TvUiState,
  bottomPadding: Dp,
  onSelectFilter: (VodFilter) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onPlayVod: (VodItem) -> Unit,
  onOpenAdminPanel: () -> Unit,
  onRefresh: () -> Unit = {},
  mode: VodCatalogMode = VodCatalogMode.MOVIES,
  entryFocusRequester: FocusRequester? = null,
  onMoveFocusLeftToSidebar: (() -> Boolean)? = null,
) {
  var selectedPrimaryTab by remember(mode) { mutableStateOf(MoviesPrimaryTab.POPULAR) }
  var selectedMediaType by
    remember(mode) {
      mutableStateOf(if (mode == VodCatalogMode.TV_SHOWS) MediaTypeTab.SERIES else MediaTypeTab.MOVIES)
    }
  var selectedGenre by remember(mode) { mutableStateOf("All") }
  var onlyWatchlist by remember(mode) { mutableStateOf(false) }
  var showFilterDialog by remember { mutableStateOf(false) }

  val genres =
    remember(mode) {
      if (mode == VodCatalogMode.TV_SHOWS) {
        listOf(
          "All",
          "Action & Adventure",
          "Animation",
          "Comedy",
          "Crime",
          "Documentary",
          "Drama",
          "Family",
          "Kids",
          "Mystery",
          "Reality",
          "Sci-Fi & Fantasy",
          "Kurdish",
        )
      } else {
        listOf(
          "All",
          "Action",
          "Adventure",
          "Kurdish",
          "Drama",
          "Comedy",
          "Animation",
          "Sci-Fi",
          "Crime",
          "Horror",
          "Thriller",
        )
      }
    }

  val allItems =
    remember(uiState.vodItems, mode) {
      if (mode == VodCatalogMode.TV_SHOWS) {
        uiState.vodItems.filter { it.mediaType == VodType.SERIES }
      } else {
        uiState.vodItems
      }
    }

  val mediaFiltered =
    remember(
      allItems,
      selectedPrimaryTab,
      selectedMediaType,
      selectedGenre,
      onlyWatchlist,
      uiState.vodWatchlistIds,
      uiState.vodSearchQuery,
    ) {
      val baseByType =
        when (selectedMediaType) {
          MediaTypeTab.ALL -> allItems
          MediaTypeTab.MOVIES -> allItems.filter { it.mediaType == VodType.MOVIE }
          MediaTypeTab.SERIES -> allItems.filter { it.mediaType == VodType.SERIES }
          MediaTypeTab.ANIME -> allItems.filter { isAnimeVodItem(it) }
          MediaTypeTab.SHORTS -> allItems.filter { isShortVodItem(it) }
        }
      val base =
        if (onlyWatchlist) baseByType.filter { it.id in uiState.vodWatchlistIds }
        else baseByType

      val genreFiltered = base.filter { matchesVodGenre(it, selectedGenre) }

      val sorted =
        when (selectedPrimaryTab) {
          MoviesPrimaryTab.POPULAR -> genreFiltered
          MoviesPrimaryTab.TOP_RATED -> genreFiltered.sortedByDescending { it.rating }
          MoviesPrimaryTab.UPCOMING ->
            genreFiltered.sortedByDescending { it.year.toIntOrNull() ?: 0 }
          MoviesPrimaryTab.NOW_PLAYING -> genreFiltered.asReversed()
        }

      val q = uiState.vodSearchQuery.trim().lowercase()
      if (q.isEmpty()) sorted
      else sorted.filter {
        it.title.lowercase().contains(q) ||
          it.titleKu.lowercase().contains(q) ||
          it.genre.lowercase().contains(q)
      }
    }

  val isTvDevice = rememberIsTvDevice()
  val gridContext = LocalContext.current
  val gridState = rememberLazyGridState()
  val posterReqWidth = if (isTvDevice) 220 else 280
  val posterReqHeight = if (isTvDevice) 320 else 420
  val posterCardShape = remember { RoundedCornerShape(12.dp) }
  val ratingBadgeShape = remember { RoundedCornerShape(6.dp) }

  LaunchedEffect(mode) {
    runCatching { gridState.scrollToItem(0) }
  }

  // Prefetch upcoming poster images ahead of scroll position so scrolling is instant
  LaunchedEffect(gridState, mediaFiltered, posterReqWidth, posterReqHeight) {
    val loader = Coil.imageLoader(gridContext)
    snapshotFlow { gridState.firstVisibleItemIndex }
      .distinctUntilChanged()
      .collect { firstIdx ->
        val start = firstIdx.coerceAtLeast(0)
        val end = (start + 21).coerceAtMost(mediaFiltered.size)
        for (i in start until end) {
          val url = mediaFiltered[i].posterUrl ?: mediaFiltered[i].backdropUrl
          if (!url.isNullOrBlank()) {
            loader.enqueue(
              ImageRequest.Builder(gridContext)
                .data(url)
                .size(posterReqWidth, posterReqHeight)
                .precision(Precision.INEXACT)
                .build()
            )
          }
        }
      }
  }

  val sectionTitle =
    if (mode == VodCatalogMode.TV_SHOWS) {
      when (uiState.language) {
        AppLanguage.ENGLISH -> "TV Shows"
        AppLanguage.ARABIC -> "المسلسلات"
        AppLanguage.SORANI -> "زنجیرەکان"
        AppLanguage.BADINI -> "زنجیرە"
      }
    } else {
      when (uiState.language) {
        AppLanguage.ENGLISH -> "Movies"
        AppLanguage.ARABIC -> "الأفلام"
        AppLanguage.SORANI -> "فیلمەکان"
        AppLanguage.BADINI -> "فلم"
      }
    }

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(MidnightBg)) {
    val tvColumns =
      when {
        !isTvDevice -> 3
        maxWidth >= 900.dp -> 6
        maxWidth >= 680.dp -> 5
        else -> 4
      }

    LazyVerticalGrid(
      state = gridState,
      columns = GridCells.Fixed(tvColumns),
      contentPadding =
        PaddingValues(
          start = if (isTvDevice) 20.dp else 10.dp,
          end = if (isTvDevice) 20.dp else 10.dp,
          top = if (isTvDevice) 14.dp else 2.dp,
          bottom = bottomPadding,
        ),
      horizontalArrangement = Arrangement.spacedBy(if (isTvDevice) 14.dp else 8.dp),
      verticalArrangement = Arrangement.spacedBy(if (isTvDevice) 14.dp else 10.dp),
      modifier = Modifier.fillMaxSize().background(MidnightBg).testTag("movies_series_screen"),
    ) {
      // 1. Top Primary Header (TV sleek pill tabs vs Mobile underlined tabs)
      item(key = "movies_primary_tabs", contentType = "movies_header", span = { GridItemSpan(maxLineSpan) }) {
        if (isTvDevice) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .width(4.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MoviesCrimsonBorder),
              )
              Text(
                text = sectionTitle,
                style = MaterialTheme.typography.headlineSmall.copy(
                  fontWeight = FontWeight.Black,
                  fontSize = 23.sp,
                ),
                color = Color.White,
              )
            }

            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              MoviesPrimaryTab.entries.forEach { tab ->
                val selected = selectedPrimaryTab == tab
                var tabFocused by remember { mutableStateOf(false) }
                Surface(
                  shape = RoundedCornerShape(50.dp),
                  color =
                    when {
                      selected -> MoviesCrimsonFill
                      tabFocused -> Color(0xFF232533)
                      else -> MoviesChipBg
                    },
                  border =
                    BorderStroke(
                      width = if (tabFocused) 2.dp else 1.dp,
                      color =
                        when {
                          tabFocused -> Color.White
                          selected -> MoviesCrimsonBorder
                          else -> Color.White.copy(alpha = 0.1f)
                        },
                    ),
                  modifier =
                    Modifier
                      .minimumInteractiveComponentSize()
                      .height(38.dp)
                      .then(
                        if (tab == MoviesPrimaryTab.POPULAR && entryFocusRequester != null) {
                          Modifier.focusRequester(entryFocusRequester)
                        } else {
                          Modifier
                        }
                      )
                      .clip(RoundedCornerShape(50.dp))
                      .onFocusChanged { tabFocused = it.isFocused }
                      .onPreviewKeyEvent { event ->
                        if (
                          tab == MoviesPrimaryTab.POPULAR &&
                            event.type == KeyEventType.KeyDown &&
                            event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                        ) {
                          onMoveFocusLeftToSidebar?.invoke() == true
                        } else {
                          false
                        }
                      }
                      .clickable { selectedPrimaryTab = tab }
                      .testTag("movies_tab_${tab.name.lowercase()}"),
                ) {
                  Box(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = tab.localizedLabel(uiState.language, mode),
                      style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected || tabFocused) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.5.sp,
                      ),
                      color = if (selected || tabFocused) Color.White else TextSecondary,
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          }
        } else {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState())
                  .padding(horizontal = 6.dp),
              horizontalArrangement = Arrangement.spacedBy(24.dp),
              verticalAlignment = Alignment.Bottom,
            ) {
              MoviesPrimaryTab.entries.forEach { tab ->
                val selected = selectedPrimaryTab == tab
                var tabFocused by remember { mutableStateOf(false) }
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier =
                    Modifier
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(8.dp))
                      .onFocusChanged { tabFocused = it.isFocused }
                      .clickable { selectedPrimaryTab = tab }
                      .padding(horizontal = 4.dp, vertical = 6.dp)
                      .testTag("movies_tab_${tab.name.lowercase()}"),
                ) {
                  Text(
                    text = tab.localizedLabel(uiState.language, mode),
                    style = MaterialTheme.typography.titleSmall.copy(
                      fontWeight = if (selected || tabFocused) FontWeight.Bold else FontWeight.Medium,
                      fontSize = 14.5.sp,
                    ),
                    color = if (selected || tabFocused) Color.White else TextSecondary,
                    maxLines = 1,
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  Box(
                    modifier =
                      Modifier
                        .width(58.dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (selected) MoviesCrimsonBorder else Color.Transparent),
                  )
                }
              }
            }
            HorizontalDivider(
              thickness = 1.dp,
              color = Color.White.copy(alpha = 0.08f),
            )
          }
        }
      }

    // 2. Filter Button + Genre Pills: [Filter] [All] [Action] [Adventure] ...
    item(key = "movies_genre_row", contentType = "movies_filters", span = { GridItemSpan(maxLineSpan) }) {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        item(key = "filter_chip") {
          val hasTypeFilter = selectedMediaType != MediaTypeTab.ALL
          val filterText =
            when (uiState.language) {
              AppLanguage.ENGLISH -> "Filter"
              AppLanguage.ARABIC -> "تصفية"
              else -> "فلتەر"
            }
          var filterFocused by remember { mutableStateOf(false) }
          Surface(
            shape = RoundedCornerShape(50.dp),
            color = if (hasTypeFilter) Color(0x28E50914) else MoviesChipBg,
            border =
              BorderStroke(
                width = if (filterFocused) 1.5.dp else 1.dp,
                color =
                  when {
                    filterFocused -> Color.White
                    hasTypeFilter -> MoviesCrimsonBorder
                    else -> Color(0xFF232634)
                  },
              ),
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .height(38.dp)
                .clip(RoundedCornerShape(50.dp))
                .onFocusChanged { filterFocused = it.isFocused }
                .onPreviewKeyEvent { event ->
                  if (
                    isTvDevice &&
                      event.type == KeyEventType.KeyDown &&
                      event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                  ) {
                    onMoveFocusLeftToSidebar?.invoke() == true
                  } else {
                    false
                  }
                }
                .clickable { showFilterDialog = true }
                .testTag("movies_filter_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Tune,
                contentDescription = filterText,
                tint = if (hasTypeFilter) MoviesCrimsonBorder else Color.White,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text =
                  if (hasTypeFilter) "$filterText: ${selectedMediaType.localizedLabel(uiState.language)}"
                  else filterText,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.5.sp,
                ),
                color = if (hasTypeFilter) MoviesCrimsonBorder else Color.White,
                maxLines = 1,
              )
            }
          }
        }

        item(key = "watchlist_chip") {
          var watchlistFocused by remember { mutableStateOf(false) }
          val watchlistText =
            when (uiState.language) {
              AppLanguage.ENGLISH -> "Watchlist"
              AppLanguage.ARABIC -> "قائمتي"
              AppLanguage.SORANI -> "لیستەکەم"
              AppLanguage.BADINI -> "لیستا من"
            }
          Surface(
            shape = RoundedCornerShape(50.dp),
            color = if (onlyWatchlist) AmberGold.copy(alpha = 0.22f) else MoviesChipBg,
            border =
              BorderStroke(
                width = if (watchlistFocused) 1.5.dp else 1.dp,
                color =
                  when {
                    watchlistFocused -> Color.White
                    onlyWatchlist -> AmberGold
                    else -> Color(0xFF232634)
                  },
              ),
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .height(38.dp)
                .clip(RoundedCornerShape(50.dp))
                .onFocusChanged { watchlistFocused = it.isFocused }
                .clickable { onlyWatchlist = !onlyWatchlist }
                .testTag("movies_watchlist_filter_chip"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = if (onlyWatchlist) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                contentDescription = watchlistText,
                tint = if (onlyWatchlist) AmberGold else Color.White,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = watchlistText,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 12.5.sp,
                ),
                color = if (onlyWatchlist) AmberGold else Color.White,
                maxLines = 1,
              )
            }
          }
        }

        items(genres, key = { it }, contentType = { "genre_chip" }) { genre ->
          val selected = selectedGenre == genre
          var chipFocused by remember { mutableStateOf(false) }
          val genreLabel =
            when (genre) {
              "All" ->
                when (uiState.language) {
                  AppLanguage.BADINI -> "هەمی"
                  AppLanguage.SORANI -> "هەموو"
                  AppLanguage.ARABIC -> "الكل"
                  AppLanguage.ENGLISH -> "All"
                }
              "Kurdish" ->
                when (uiState.language) {
                  AppLanguage.BADINI -> "کوردی"
                  AppLanguage.SORANI -> "کوردی"
                  AppLanguage.ARABIC -> "كردي"
                  AppLanguage.ENGLISH -> "Kurdish"
                }
              "Action" ->
                when (uiState.language) {
                  AppLanguage.ENGLISH -> "Action"
                  AppLanguage.ARABIC -> "أكشن"
                  else -> "ئەکشن"
                }
              "Adventure" ->
                when (uiState.language) {
                  AppLanguage.ENGLISH -> "Adventure"
                  AppLanguage.ARABIC -> "مغامرة"
                  else -> "سەرکێشی"
                }
              "Animation" ->
                when (uiState.language) {
                  AppLanguage.ENGLISH -> "Animation"
                  AppLanguage.ARABIC -> "أنمي"
                  else -> "ئەنیمێ"
                }
              "Comedy" ->
                when (uiState.language) {
                  AppLanguage.ENGLISH -> "Comedy"
                  AppLanguage.ARABIC -> "كوميديا"
                  else -> "کۆمیدی"
                }
              "Drama" ->
                when (uiState.language) {
                  AppLanguage.ENGLISH -> "Drama"
                  AppLanguage.ARABIC -> "دراما"
                  else -> "دراما"
                }
              "Sci-Fi" ->
                when (uiState.language) {
                  AppLanguage.ENGLISH -> "Sci-Fi"
                  AppLanguage.ARABIC -> "خيال علمي"
                  else -> "زانستی"
                }
              "Crime" ->
                when (uiState.language) {
                  AppLanguage.ENGLISH -> "Crime"
                  AppLanguage.ARABIC -> "جريمة"
                  else -> "تاوان"
                }
              "Horror" ->
                when (uiState.language) {
                  AppLanguage.ENGLISH -> "Horror"
                  AppLanguage.ARABIC -> "رعب"
                  else -> "ترسناک"
                }
              "Thriller" ->
                when (uiState.language) {
                  AppLanguage.ENGLISH -> "Thriller"
                  AppLanguage.ARABIC -> "إثارة"
                  else -> "هەژێنەر"
                }
              else -> genre
            }
          Surface(
            shape = RoundedCornerShape(50.dp),
            color = if (selected) MoviesCrimsonFill else MoviesChipBg,
            border =
              BorderStroke(
                width = if (chipFocused) 2.dp else 1.dp,
                color =
                  when {
                    chipFocused -> Color.White
                    selected -> MoviesCrimsonBorder
                    else -> Color(0xFF232634)
                  },
              ),
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .height(38.dp)
                .clip(RoundedCornerShape(50.dp))
                .onFocusChanged { chipFocused = it.isFocused }
                .clickable { selectedGenre = genre }
                .testTag("genre_chip_${genre.lowercase()}"),
          ) {
            Box(
              modifier = Modifier.padding(horizontal = 16.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = genreLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = if (selected || chipFocused) FontWeight.Bold else FontWeight.Medium,
                  fontSize = 12.5.sp,
                ),
                color = if (selected || chipFocused) Color.White else TextSecondary,
                maxLines = 1,
              )
            }
          }
        }
      }
    }

    // 3. Loading / Error / Empty State or 3-Column Poster Grid
    if (mediaFiltered.isEmpty()) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        val vodState = uiState.vodState
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MoviesCardBg,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
          modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (vodState is CloudVodState.Loading && allItems.isEmpty()) {
              CircularProgressIndicator(
                color = NeonPurple,
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text =
                  when (uiState.language) {
                    AppLanguage.BADINI -> "ل سەر بارکرنا فلم و زنجیرانە..."
                    AppLanguage.SORANI -> "چاوەڕوانی بارکردنی فیلم و زنجیرەکان بە..."
                    AppLanguage.ARABIC -> "جارٍ تحميل الأفلام والمسلسلات..."
                    AppLanguage.ENGLISH -> "Loading movies & series..."
                  },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
              )
            } else if (vodState is CloudVodState.Error && allItems.isEmpty()) {
              Icon(
                imageVector = Icons.Filled.Theaters,
                contentDescription = null,
                tint = ElectricCrimson,
                modifier = Modifier.size(44.dp),
              )
              Text(
                text =
                  when (uiState.language) {
                    AppLanguage.BADINI -> "بارکرنا فلمان سەرنەکەفت"
                    AppLanguage.SORANI -> "بارکردنی فیلمەکان سەرکەوتوو نەبوو"
                    AppLanguage.ARABIC -> "تعذر تحميل الأفلام"
                    AppLanguage.ENGLISH -> "Could not load movies"
                  },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                textAlign = TextAlign.Center,
              )
              Text(
                text = vodState.message,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
              )
              var retryFocused by remember { mutableStateOf(false) }
              Button(
                onClick = onRefresh,
                colors = ButtonDefaults.buttonColors(containerColor = MoviesCrimsonFill),
                border = if (retryFocused) BorderStroke(2.dp, Color.White) else null,
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier
                    .height(48.dp)
                    .onFocusChanged { retryFocused = it.isFocused }
                    .onPreviewKeyEvent { event ->
                      if (
                        isTvDevice &&
                          event.type == KeyEventType.KeyDown &&
                          event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                      ) {
                        onMoveFocusLeftToSidebar?.invoke() == true
                      } else {
                        false
                      }
                    }
                    .testTag("movies_retry_button"),
              ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text =
                    when (uiState.language) {
                      AppLanguage.ENGLISH -> "Retry"
                      AppLanguage.ARABIC -> "إعادة المحاولة"
                      else -> "دووبارە"
                    },
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
              }
            } else if (allItems.isNotEmpty()) {
              Icon(
                imageVector = Icons.Filled.Theaters,
                contentDescription = null,
                tint = NeonPurple,
                modifier = Modifier.size(44.dp),
              )
              Text(
                text =
                  when (uiState.language) {
                    AppLanguage.BADINI -> "چ فلم ل دووڤ ڤێ فلتەرێ نەهاتنە دیتن"
                    AppLanguage.SORANI -> "هیچ فیلمێک بەم فلتەرە نەدۆزرایەوە"
                    AppLanguage.ARABIC -> "لا توجد نتائج مطابقة لهذا التصنيف"
                    AppLanguage.ENGLISH -> "No items match this filter"
                  },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                textAlign = TextAlign.Center,
              )
              var resetFocused by remember { mutableStateOf(false) }
              Button(
                onClick = {
                  selectedMediaType = MediaTypeTab.ALL
                  selectedGenre = "All"
                  onSelectFilter(VodFilter.ALL)
                  onSearchQueryChange("")
                },
                colors = ButtonDefaults.buttonColors(containerColor = MoviesCrimsonFill),
                border = if (resetFocused) BorderStroke(2.dp, Color.White) else null,
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier
                    .height(48.dp)
                    .onFocusChanged { resetFocused = it.isFocused }
                    .onPreviewKeyEvent { event ->
                      if (
                        isTvDevice &&
                          event.type == KeyEventType.KeyDown &&
                          event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                      ) {
                        onMoveFocusLeftToSidebar?.invoke() == true
                      } else {
                        false
                      }
                    }
                    .testTag("movies_reset_filter_button"),
              ) {
                Text(
                  text =
                    when (uiState.language) {
                      AppLanguage.BADINI -> "پاقژکرنا فلتەران"
                      AppLanguage.SORANI -> "سڕینەوەی فلتەرەکان"
                      AppLanguage.ARABIC -> "إعادة ضبط التصنيف"
                      AppLanguage.ENGLISH -> "Reset Filters"
                    },
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
              }
            } else {
              Icon(
                imageVector = Icons.Filled.Theaters,
                contentDescription = null,
                tint = NeonPurple,
                modifier = Modifier.size(44.dp),
              )
              Text(
                text =
                  if (mode == VodCatalogMode.TV_SHOWS) {
                    when (uiState.language) {
                      AppLanguage.BADINI -> "هێشتا چ بەرنامەیێن تەلەفزیۆنی نەهاتینە زێدەکرن"
                      AppLanguage.SORANI -> "هێشتا هیچ بەرنامەیەکی تەلەڤزیۆنی زیاد نەکراوە"
                      AppLanguage.ARABIC -> "لم تتم إضافة برامج تلفزيونية بعد"
                      AppLanguage.ENGLISH -> "No TV shows added yet"
                    }
                  } else {
                    when (uiState.language) {
                      AppLanguage.BADINI -> "هێشتا چ فلم نەهاتینە زێدەکرن"
                      AppLanguage.SORANI -> "هێشتا هیچ فیلمێک زیاد نەکراوە"
                      AppLanguage.ARABIC -> "لم تتم إضافة أفلام بعد"
                      AppLanguage.ENGLISH -> "No movies added yet"
                    }
                  },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                textAlign = TextAlign.Center,
              )
              Text(
                text =
                  if (mode == VodCatalogMode.TV_SHOWS) {
                    when (uiState.language) {
                      AppLanguage.BADINI -> "دشێی ژ Admin Panel بەرنامەیێن تەلەفزیۆنی زێدە بکەی."
                      AppLanguage.SORANI -> "دەتوانیت لە Admin Panel بەرنامە تەلەڤزیۆنییەکان زیاد بکەیت."
                      AppLanguage.ARABIC -> "يمكنك إضافة البرامج التلفزيونية والمسلسلات من لوحة الإدارة."
                      AppLanguage.ENGLISH -> "You can add TV shows and series from the Admin Panel."
                    }
                  } else {
                    when (uiState.language) {
                      AppLanguage.BADINI -> "دشێی ژ Admin Panel ب خۆ فلم و زنجیرێن خۆ زێدە بکەی."
                      AppLanguage.SORANI -> "دەتوانیت لە Admin Panel خۆت فیلم و زنجیرەکانت زیاد بکەیت."
                      AppLanguage.ARABIC -> "يمكنك إضافة أفلامك ومسلسلاتك بنفسك من لوحة الإدارة."
                      AppLanguage.ENGLISH -> "You can add your own movies and series from the Admin Panel."
                    }
                  },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
              )
              if (uiState.isAdmin) {
                Spacer(modifier = Modifier.height(4.dp))
                var addAdminFocused by remember { mutableStateOf(false) }
                Button(
                  onClick = onOpenAdminPanel,
                  colors = ButtonDefaults.buttonColors(containerColor = MoviesCrimsonFill),
                  border = if (addAdminFocused) BorderStroke(2.dp, Color.White) else null,
                  shape = RoundedCornerShape(12.dp),
                  modifier =
                    Modifier
                      .height(48.dp)
                      .onFocusChanged { addAdminFocused = it.isFocused }
                      .testTag("movies_empty_add_admin_button"),
                ) {
                  Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text =
                      if (mode == VodCatalogMode.TV_SHOWS) {
                        when (uiState.language) {
                          AppLanguage.BADINI -> "زێدەکرنا بەرنامەیێ تیڤی"
                          AppLanguage.SORANI -> "زیادکردنی بەرنامەی تیڤی"
                          AppLanguage.ARABIC -> "إضافة برنامج تلفزيوني"
                          AppLanguage.ENGLISH -> "Add TV Show"
                        }
                      } else {
                        when (uiState.language) {
                          AppLanguage.BADINI -> "زێدەکرنا فلمی"
                          AppLanguage.SORANI -> "زیادکردنی فیلم"
                          AppLanguage.ARABIC -> "إضافة فيلم"
                          AppLanguage.ENGLISH -> "Add Movie"
                        }
                      },
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                  )
                }
              }
            }
          }
        }
      }
    }

    itemsIndexed(items = mediaFiltered, key = { _, it -> it.id }, contentType = { _, _ -> "vod_poster" }) { index, item ->
      var cardFocused by remember { mutableStateOf(false) }
      val titleText = remember(item.id, uiState.language) { item.localizedTitle(uiState.language) }
      val ratingText = remember(item.rating) { String.format(Locale.US, "%.1f", item.rating) }
      val posterData = item.posterUrl ?: item.backdropUrl

      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(posterCardShape)
            .background(if (cardFocused) Color(0xFF1E171B) else MoviesCardBg)
            .border(
              width = if (cardFocused) 2.5.dp else 0.75.dp,
              color = if (cardFocused) Color.White else Color(0x14FFFFFF),
              shape = posterCardShape,
            )
            .onFocusChanged { cardFocused = it.isFocused }
            .onPreviewKeyEvent { event ->
              if (
                isTvDevice &&
                  index % tvColumns == 0 &&
                  event.type == KeyEventType.KeyDown &&
                  event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT
              ) {
                onMoveFocusLeftToSidebar?.invoke() == true
              } else {
                false
              }
            }
            .clickable { onPlayVod(item) }
            .testTag("vod_card_${item.id}"),
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .aspectRatio(0.68f)
              .background(Color(0xFF15161E)),
        ) {
          if (!posterData.isNullOrBlank()) {
            val request =
              remember(posterData, gridContext, posterReqWidth, posterReqHeight) {
                ImageRequest.Builder(gridContext)
                  .data(posterData)
                  .size(posterReqWidth, posterReqHeight)
                  .precision(Precision.INEXACT)
                  .crossfade(false)
                  .build()
              }
            AsyncImage(
              model = request,
              contentDescription = titleText,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Theaters,
                contentDescription = titleText,
                tint = TextSecondary.copy(alpha = 0.45f),
                modifier = Modifier.size(28.dp),
              )
            }
          }

          if (item.qualityBadge.isNotBlank()) {
            Box(
              modifier =
                Modifier
                  .align(Alignment.TopStart)
                  .padding(5.dp)
                  .clip(RoundedCornerShape(5.dp))
                  .background(MoviesCrimsonFill.copy(alpha = 0.94f))
                  .padding(horizontal = 5.dp, vertical = 2.dp),
            ) {
              Text(
                text = item.qualityBadge,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 9.sp,
                ),
                color = Color.White,
              )
            }
          }

          // Clean top-right ★ Rating Badge (lightweight Box instead of nested Surface)
          Row(
            modifier =
              Modifier
                .align(Alignment.TopEnd)
                .padding(5.dp)
                .clip(ratingBadgeShape)
                .background(Color(0xCC0C0D12))
                .padding(horizontal = 5.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Star,
              contentDescription = null,
              tint = AmberGold,
              modifier = Modifier.size(11.dp),
            )
            Text(
              text = ratingText,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
              ),
              color = Color.White,
            )
          }
        }

        // Clean title footer matching reference layout
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .heightIn(min = 42.dp)
              .padding(horizontal = 6.dp, vertical = 6.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = titleText,
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.SemiBold,
              fontSize = 11.5.sp,
              lineHeight = 14.sp,
            ),
            color = Color.White.copy(alpha = 0.94f),
            textAlign = TextAlign.Center,
            maxLines = if (isTvDevice) 1 else 2,
            overflow = TextOverflow.Ellipsis,
          )
          if (item.year.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = item.year,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = TextSecondary,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
  }

  if (showFilterDialog) {
    AlertDialog(
      onDismissRequest = { showFilterDialog = false },
      containerColor = Color(0xFF14151D),
      title = {
        Text(
          text =
            when (uiState.language) {
              AppLanguage.ENGLISH -> "Filter Content Type"
              AppLanguage.ARABIC -> "تصفية المحتوى"
              else -> "فلتەرکرنا جۆرێ فلمان"
            },
          color = Color.White,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
      },
      text = {
        val selectedDialogFocusRequester = remember { FocusRequester() }
        LaunchedEffect(showFilterDialog) {
          if (showFilterDialog) {
            runCatching { selectedDialogFocusRequester.requestFocus() }
          }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          MediaTypeTab.entries.forEach { tab ->
            val selected = selectedMediaType == tab
            var rowFocused by remember { mutableStateOf(false) }
            Surface(
              shape = RoundedCornerShape(10.dp),
              color =
                when {
                  rowFocused -> Color(0xFF28171C)
                  selected -> Color(0x28E50914)
                  else -> Color(0xFF1C1E28)
                },
              border =
                BorderStroke(
                  width = if (rowFocused) 2.dp else 1.dp,
                  color =
                    when {
                      rowFocused -> Color.White
                      selected -> MoviesCrimsonBorder
                      else -> Color.White.copy(alpha = 0.08f)
                    },
                ),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .then(if (selected) Modifier.focusRequester(selectedDialogFocusRequester) else Modifier)
                  .clip(RoundedCornerShape(10.dp))
                  .onFocusChanged { rowFocused = it.isFocused }
                  .clickable {
                    selectedMediaType = tab
                    when (tab) {
                      MediaTypeTab.MOVIES -> onSelectFilter(VodFilter.MOVIES)
                      MediaTypeTab.SERIES -> onSelectFilter(VodFilter.SERIES)
                      else -> onSelectFilter(VodFilter.ALL)
                    }
                    showFilterDialog = false
                  }
                  .testTag("media_type_${tab.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = tab.localizedLabel(uiState.language),
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  ),
                  color = if (selected) MoviesCrimsonBorder else Color.White,
                )
                if (selected) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MoviesCrimsonBorder,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(
          onClick = { showFilterDialog = false },
        ) {
          Text(
            text =
              when (uiState.language) {
                AppLanguage.ENGLISH -> "Close"
                AppLanguage.ARABIC -> "إغلاق"
                else -> "گرتن"
              },
            color = MoviesCrimsonBorder,
            fontWeight = FontWeight.Bold,
          )
        }
      },
    )
  }
}

@Composable
fun VodPosterArtwork(
  item: VodItem,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  val imageUrl = item.posterUrl ?: item.backdropUrl
  if (!imageUrl.isNullOrBlank()) {
    val context = LocalContext.current
    val request =
      remember(imageUrl, context) {
        ImageRequest.Builder(context)
          .data(imageUrl)
          .size(180, 240)
          .precision(Precision.INEXACT)
          .crossfade(false)
          .build()
      }
    AsyncImage(
      model = request,
      contentDescription = item.title,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  } else {
    Box(
      modifier =
        modifier.background(
          Brush.verticalGradient(
            colors = listOf(accent.copy(alpha = 0.35f), MidnightCard)
          )
        ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.Theaters,
        contentDescription = item.title,
        tint = accent,
        modifier = Modifier.size(24.dp),
      )
    }
  }
}
