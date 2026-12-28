package com.example.ui.screens

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.R
import com.example.model.AppIconPresets
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.ChannelCategory
import com.example.model.ChannelCategoryOrder
import com.example.model.DynamicAppIcon
import com.example.model.TvChannel
import com.example.model.localizedLabel
import com.example.player.ExoPlayerSupport
import com.example.player.StreamAudioTrackInfo
import com.example.player.StreamQualityTier
import com.example.player.StreamVideoTrackInfo
import com.example.ui.TvUiState
import com.example.ui.components.LivePulseDot
import kotlinx.coroutines.delay
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanSport
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class SidebarBrowseMode {
  BY_CATEGORY,
  BY_PROVIDER,
}

private enum class ProviderFilter(
  val label: String,
  val sampleChannelId: String?,
  val fallbackIcon: ImageVector,
) {
  ALL("All Channels", null, Icons.Filled.Podcasts),
  FAVORITES("Favorites", null, Icons.Filled.Favorite),
  KURDISH("Kurdish", "kurdistan_24", Icons.Filled.LiveTv),
  TURKISH("تورکی", "trt_1", Icons.Filled.Tv),
  UHD_4K("4K UHD", "uhd_4k_cinema", Icons.Filled.Tv),
  OSN("OSN", "osn_movies_premiere", Icons.Filled.Movie),
  BEIN_SPORTS("beIN Sports", "bein_sports_1", Icons.Filled.SportsSoccer),
  ALWAN("Alwan", "alwan_sport", Icons.Filled.SportsSoccer),
  SOLO_SPORT("Solo Sport", null, Icons.Filled.SportsSoccer),
  KURD_SPORT("Kurd Sport", null, Icons.Filled.SportsSoccer),
  KURD_MOVIES("Kurd Movies", null, Icons.Filled.Movie),
  DAZN("DAZN", "dazn_1", Icons.Filled.SportsSoccer),
  BEIN_ENTERTAINMENT("beIN Ent...", "bein_entertainment", Icons.Filled.Movie),
  MBC("MBC", "mbc_iraq", Icons.Filled.Tv),
  STARZ_PLAY("Starz Play", "starz_play", Icons.Filled.Movie),
  AL_KASS("Al Kass", "alkass_1", Icons.Filled.SportsSoccer),
  SSC("SSC Sports", "ssc_sports_1", Icons.Filled.SportsSoccer),
  QURAN("قورئان", null, Icons.AutoMirrored.Filled.MenuBook),
  KIDS("زارۆکان", "zarok_tv", Icons.Filled.Tv),
  MOVIE("Movie", null, Icons.Filled.Movie),
}

private enum class LiveSubFilter(val label: String) {
  ALL("All"),
  SPORTS("Sports"),
  NEWS("News"),
  CHILDREN("Children"),
  ENTERTAINMENT("Entertainment"),
  QURAN("Quran"),
  HD("FHD / 4K"),
}

@Composable
fun LiveTvSplitScreen(
  uiState: TvUiState,
  strings: AppStrings,
  bottomPadding: Dp,
  onSelectCategory: (ChannelCategory) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onPlayChannelFullscreen: (TvChannel) -> Unit,
  onToggleFavorite: (String) -> Unit,
) {
  var browseMode by remember { mutableStateOf(SidebarBrowseMode.BY_CATEGORY) }
  var selectedProvider by remember { mutableStateOf(ProviderFilter.ALL) }
  var selectedSubFilter by remember { mutableStateOf(LiveSubFilter.ALL) }
  var previewChannel by remember { mutableStateOf<TvChannel?>(null) }

  // Reset sub-filter cleanly when switching sidebar categories/providers
  val activeCategory = uiState.selectedCategory

  val categoryLogoSamples =
    remember(uiState.allChannels) {
      mapOf(
        ChannelCategory.KURDISH to uiState.allChannels.firstOrNull { it.id == "rudaw_tv" }?.logoUrl,
        ChannelCategory.LOCAL to uiState.allChannels.firstOrNull { it.id == "avar_tv" }?.logoUrl,
        ChannelCategory.SPORTS to uiState.allChannels.firstOrNull { it.id == "bein_sports_1" }?.logoUrl,
        ChannelCategory.BEIN_SPORTS to uiState.allChannels.firstOrNull { it.id == "bein_sports_1" }?.logoUrl,
        ChannelCategory.ALWAN_SPORT to uiState.allChannels.firstOrNull { it.id == "alwan_sport" }?.logoUrl,
        ChannelCategory.SOLO_SPORT to uiState.soloSportChannels.firstOrNull { !it.logoUrl.isNullOrBlank() }?.logoUrl,
        ChannelCategory.KURD_SPORT to uiState.kurdSportChannels.firstOrNull { !it.logoUrl.isNullOrBlank() }?.logoUrl,
        ChannelCategory.KURD_MOVIES to uiState.kurdMoviesChannels.firstOrNull { !it.logoUrl.isNullOrBlank() }?.logoUrl,
        ChannelCategory.BEIN_ENTERTAINMENT to uiState.allChannels.firstOrNull { it.id == "bein_entertainment" }?.logoUrl,
        ChannelCategory.MBC to uiState.allChannels.firstOrNull { it.id == "mbc_iraq" }?.logoUrl,
        ChannelCategory.MOVIE to uiState.movieChannels.firstOrNull { !it.logoUrl.isNullOrBlank() }?.logoUrl,
        ChannelCategory.QURAN to uiState.quranChannels.firstOrNull { !it.logoUrl.isNullOrBlank() }?.logoUrl,
        ChannelCategory.KIDS to uiState.kidsChannels.firstOrNull { !it.logoUrl.isNullOrBlank() }?.logoUrl,
        ChannelCategory.TURKISH to uiState.turkishChannels.firstOrNull { !it.logoUrl.isNullOrBlank() }?.logoUrl,
        ChannelCategory.UHD_4K to uiState.uhd4kChannels.firstOrNull { !it.logoUrl.isNullOrBlank() }?.logoUrl,
        ChannelCategory.OSN to uiState.osnChannels.firstOrNull { !it.logoUrl.isNullOrBlank() }?.logoUrl,
        ChannelCategory.INTERNATIONAL to uiState.allChannels.firstOrNull { it.id == "al_jazeera_en" }?.logoUrl,
      )
    }

  val sidebarCategories =
    remember(uiState.appHomeConfig.categoryOrderCsv, uiState.builtInPackageOverrides) {
      listOf(ChannelCategory.ALL, ChannelCategory.FAVORITES) +
        ChannelCategoryOrder.resolveVisible(
          uiState.appHomeConfig.categoryOrderCsv,
          uiState.builtInPackageOverrides,
        )
    }

  val displayedChannels =
    remember(
      uiState.allChannels,
      uiState.favoriteIds,
      uiState.searchQuery,
      browseMode,
      activeCategory,
      selectedProvider,
      selectedSubFilter,
    ) {
      val base =
        when (browseMode) {
          SidebarBrowseMode.BY_CATEGORY ->
            when (activeCategory) {
              ChannelCategory.ALL -> uiState.allChannels
              ChannelCategory.FAVORITES -> uiState.allChannels.filter { uiState.favoriteIds.contains(it.id) }
              else -> uiState.allChannels.filter { it.belongsToPackage(activeCategory.builtInPackageId()) }
            }
          SidebarBrowseMode.BY_PROVIDER ->
            when (selectedProvider) {
              ProviderFilter.ALL -> uiState.allChannels
              ProviderFilter.FAVORITES -> uiState.allChannels.filter { uiState.favoriteIds.contains(it.id) }
              ProviderFilter.BEIN_SPORTS ->
                uiState.allChannels.filter {
                  it.category == ChannelCategory.BEIN_SPORTS ||
                    it.id.contains("bein_sport", ignoreCase = true) ||
                    it.name.contains("bein sport", ignoreCase = true)
                }
              ProviderFilter.ALWAN ->
                uiState.allChannels.filter {
                  it.category == ChannelCategory.ALWAN_SPORT ||
                    it.id.contains("alwan", ignoreCase = true) ||
                    it.name.contains("alwan", ignoreCase = true)
                }
              ProviderFilter.SOLO_SPORT ->
                uiState.allChannels.filter {
                  it.category == ChannelCategory.SOLO_SPORT ||
                    it.id.contains("solo_sport", ignoreCase = true) ||
                    it.name.contains("solo sport", ignoreCase = true)
                }
              ProviderFilter.KURD_SPORT ->
                uiState.allChannels.filter {
                  it.category == ChannelCategory.KURD_SPORT ||
                    it.name.contains("kurd sport", ignoreCase = true)
                }
              ProviderFilter.KURD_MOVIES ->
                uiState.allChannels.filter {
                  it.category == ChannelCategory.KURD_MOVIES ||
                    it.name.contains("kurd movie", ignoreCase = true)
                }
              ProviderFilter.DAZN ->
                uiState.allChannels.filter {
                  it.id.contains("dazn", ignoreCase = true) || it.name.contains("dazn", ignoreCase = true)
                }
              ProviderFilter.BEIN_ENTERTAINMENT ->
                uiState.allChannels.filter { it.category == ChannelCategory.BEIN_ENTERTAINMENT }
              ProviderFilter.MBC ->
                uiState.allChannels.filter {
                  it.category == ChannelCategory.MBC || it.name.contains("mbc", ignoreCase = true)
                }
              ProviderFilter.STARZ_PLAY ->
                uiState.allChannels.filter {
                  it.id.contains("starz", ignoreCase = true) || it.name.contains("starz", ignoreCase = true)
                }
              ProviderFilter.AL_KASS ->
                uiState.allChannels.filter {
                  it.id.contains("alkass", ignoreCase = true) || it.name.contains("alkass", ignoreCase = true)
                }
              ProviderFilter.SSC ->
                uiState.allChannels.filter {
                  it.id.contains("ssc", ignoreCase = true) || it.name.contains("ssc", ignoreCase = true)
                }
              ProviderFilter.KURDISH -> uiState.allChannels.filter { it.category == ChannelCategory.KURDISH }
              ProviderFilter.QURAN -> uiState.allChannels.filter { it.category == ChannelCategory.QURAN }
              ProviderFilter.KIDS -> uiState.allChannels.filter { it.category == ChannelCategory.KIDS }
              ProviderFilter.TURKISH -> uiState.allChannels.filter { it.category == ChannelCategory.TURKISH }
              ProviderFilter.UHD_4K -> uiState.allChannels.filter { it.category == ChannelCategory.UHD_4K }
              ProviderFilter.OSN -> uiState.allChannels.filter { it.category == ChannelCategory.OSN }
              ProviderFilter.MOVIE -> uiState.allChannels.filter { it.category == ChannelCategory.MOVIE }
            }
        }

      val subFiltered =
        when (selectedSubFilter) {
          LiveSubFilter.ALL -> base
          LiveSubFilter.SPORTS ->
            base.filter {
              it.category == ChannelCategory.SPORTS ||
                it.category == ChannelCategory.BEIN_SPORTS ||
                it.category == ChannelCategory.ALWAN_SPORT ||
                it.category == ChannelCategory.SOLO_SPORT ||
                it.category == ChannelCategory.KURD_SPORT ||
                it.tagline.contains("sport", ignoreCase = true) ||
                it.name.contains("sport", ignoreCase = true)
            }
          LiveSubFilter.NEWS ->
            base.filter {
              it.tagline.contains("news", ignoreCase = true) ||
                it.tagline.contains("هەواڵ", ignoreCase = true) ||
                it.name.contains("news", ignoreCase = true) ||
                it.name.contains("jazeera", ignoreCase = true) ||
                it.name.contains("rudaw", ignoreCase = true) ||
                it.name.contains("kurdistan 24", ignoreCase = true)
            }
          LiveSubFilter.CHILDREN ->
            base.filter {
              it.category == ChannelCategory.KIDS ||
                it.tagline.contains("kids", ignoreCase = true) ||
                it.tagline.contains("زارۆک", ignoreCase = true)
            }
          LiveSubFilter.ENTERTAINMENT ->
            base.filter {
              it.category == ChannelCategory.BEIN_ENTERTAINMENT ||
                it.category == ChannelCategory.MBC ||
                it.category == ChannelCategory.MOVIE ||
                it.tagline.contains("entertainment", ignoreCase = true) ||
                it.tagline.contains("drama", ignoreCase = true) ||
                it.tagline.contains("family", ignoreCase = true)
            }
          LiveSubFilter.QURAN ->
            base.filter {
              it.category == ChannelCategory.QURAN ||
                it.name.contains("quran", ignoreCase = true) ||
                it.tagline.contains("ئایینی", ignoreCase = true)
            }
          LiveSubFilter.HD ->
            base.filter {
              it.qualityBadge.contains("FHD", ignoreCase = true) ||
                it.qualityBadge.contains("4K", ignoreCase = true)
            }
        }

      val q = uiState.searchQuery.trim().lowercase()
      if (q.isEmpty()) subFiltered
      else {
        subFiltered.filter {
          it.name.lowercase().contains(q) ||
            it.nameKu.lowercase().contains(q) ||
            it.tagline.lowercase().contains(q)
        }
      }
    }

  Column(modifier = Modifier.fillMaxSize().background(MidnightBg)) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .background(Color(0xFF08090F)),
    ) {
        // Rounded Pill Search Bar
        OutlinedTextField(
          value = uiState.searchQuery,
          onValueChange = onSearchQueryChange,
          placeholder = {
            Text(
              text = strings.searchHint,
              color = TextMuted,
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              tint = TextSecondary,
              modifier = Modifier.size(19.dp),
            )
          },
          trailingIcon = {
            if (uiState.searchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchQueryChange("") }) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = "Clear",
                  tint = TextSecondary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(50.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = Color(0xFF10121E),
              unfocusedContainerColor = Color(0xFF10121E),
              focusedBorderColor = NeonPurple,
              unfocusedBorderColor = Color(0xFF23253B),
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
              cursorColor = NeonPurple,
            ),
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 10.dp)
              .testTag("channel_search_input"),
        )

        HorizontalDivider(thickness = 1.dp, color = Color(0xFF161826))

        if (displayedChannels.isEmpty()) {
          Box(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = bottomPadding),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(20.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.LiveTv,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(40.dp),
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = strings.emptySearch,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
              )
            }
          }
        } else {
          LazyColumn(
            contentPadding = PaddingValues(top = 6.dp, bottom = bottomPadding),
            modifier = Modifier.weight(1f).fillMaxWidth(),
          ) {
            items(items = displayedChannels, key = { it.id }, contentType = { "split_channel" }) { channel ->
              val isPreviewing = previewChannel?.id == channel.id
              val isFavorite = uiState.favoriteIds.contains(channel.id)
              SplitChannelRow(
                channel = channel,
                isPlaying = isPreviewing,
                isFavorite = isFavorite,
                onClick = {
                  onPlayChannelFullscreen(channel)
                },
                onToggleFavorite = { onToggleFavorite(channel.id) },
              )
            }
          }
        }
      }
  }
}

@Composable
private fun SidebarModeTab(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clickable { onClick() }
        .padding(horizontal = 4.dp),
  ) {
    Text(
      text = label,
      style =
        MaterialTheme.typography.labelMedium.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          fontSize = 12.sp,
          lineHeight = 14.sp,
        ),
      color = if (selected) Color(0xFFFF525C) else TextSecondary,
      textAlign = TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(vertical = 6.dp),
    )
    Box(
      modifier =
        Modifier
          .fillMaxWidth(0.75f)
          .height(2.5.dp)
          .clip(CircleShape)
          .background(if (selected) NeonPurple else Color.Transparent)
    )
  }
}

@Composable
private fun SidebarPackageItem(
  label: String,
  logoUrl: String?,
  fallbackIcon: ImageVector,
  customIconSpec: String = "",
  selected: Boolean,
  isFavorites: Boolean,
  onClick: () -> Unit,
  testTagName: String,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (selected) NeonPurple else Color.Transparent,
    modifier =
      Modifier
        .fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable { onClick() }
        .testTag(testTagName),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (!logoUrl.isNullOrBlank()) {
        val context = LocalContext.current
        var loadFailed by remember(logoUrl) { mutableStateOf(false) }
        if (loadFailed) {
          Box(
            modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(0xFF1F2235)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = fallbackIcon,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
          }
        } else {
          Surface(
            shape = CircleShape,
            color = Color.White,
            modifier = Modifier.size(30.dp),
          ) {
            val request =
              remember(logoUrl, context) {
                ImageRequest.Builder(context)
                  .data(logoUrl)
                  .size(100, 100)
                  .precision(Precision.INEXACT)
                  .crossfade(false)
                  .build()
              }
            AsyncImage(
              model = request,
              contentDescription = null,
              contentScale = ContentScale.Fit,
              onError = { loadFailed = true },
              modifier = Modifier.fillMaxSize().padding(3.dp),
            )
          }
        }
      } else {
        Box(
          modifier = Modifier.size(30.dp),
          contentAlignment = Alignment.Center,
        ) {
          val iconTint =
            when {
              selected -> Color.White
              isFavorites -> Color(0xFFF3F4F6)
              else -> Color(0xFFD0D4E6)
            }
          DynamicAppIcon(
            spec = customIconSpec,
            defaultIcon = fallbackIcon,
            contentDescription = null,
            tint = iconTint,
            size = 21.dp,
          )
        }
      }

      Text(
        text = label,
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.5.sp,
          ),
        color = if (selected) Color.White else Color(0xFFD0D4E6),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun SplitChannelRow(
  channel: TvChannel,
  isPlaying: Boolean,
  isFavorite: Boolean,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(64.dp)
        .background(if (isPlaying) NeonPurple.copy(alpha = 0.14f) else Color.Transparent)
        .clickable { onClick() }
        .padding(start = 10.dp, end = 4.dp)
        .testTag("channel_card_${channel.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Crisp 44dp rounded-square logo badge matching screenshot
    val hasRemoteLogo = !channel.logoUrl.isNullOrBlank()
    val useBundled4kLogo = !hasRemoteLogo && channel.category == ChannelCategory.UHD_4K
    val useBundledOsnLogo = !hasRemoteLogo && channel.category == ChannelCategory.OSN
    Surface(
      shape = RoundedCornerShape(10.dp),
      color =
        when {
          hasRemoteLogo -> Color.White
          useBundled4kLogo -> Color(0xFF0A0B10)
          useBundledOsnLogo -> Color(0xFF09090E)
          else -> Color(0xFF17192A)
        },
      border =
        BorderStroke(
          width = if (isPlaying) 1.5.dp else 1.dp,
          color = if (isPlaying) NeonPurple else Color(0xFF23253B),
        ),
      modifier = Modifier.size(44.dp),
    ) {
      when {
        hasRemoteLogo -> {
          val context = LocalContext.current
          var loadFailed by remember(channel.logoUrl) { mutableStateOf(false) }
          if (loadFailed) {
            FallbackChannelInitial(channel = channel)
          } else {
            val request =
              remember(channel.logoUrl, context) {
                ImageRequest.Builder(context)
                  .data(channel.logoUrl)
                  .size(140, 140)
                  .precision(Precision.INEXACT)
                  .crossfade(false)
                  .build()
              }
            AsyncImage(
              model = request,
              contentDescription = channel.name,
              contentScale = ContentScale.Fit,
              onError = { loadFailed = true },
              modifier = Modifier.fillMaxSize().padding(3.dp),
            )
          }
        }
        useBundled4kLogo -> {
          Image(
            painter = painterResource(id = R.drawable.logo_4k_uhd),
            contentDescription = channel.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
        useBundledOsnLogo -> {
          Image(
            painter = painterResource(id = R.drawable.logo_osn),
            contentDescription = channel.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
        else -> {
          FallbackChannelInitial(channel = channel)
        }
      }
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = channel.nameKu.ifBlank { channel.name },
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontWeight = if (isPlaying) FontWeight.Bold else FontWeight.Medium,
            fontSize = 15.sp,
          ),
        color = if (isPlaying) Color(0xFFFF6B73) else TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (isPlaying) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          LivePulseDot(color = EmeraldLive, sizeDp = 6)
          Text(
            text = "${channel.qualityBadge} • Tap again for Fullscreen",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
            color = EmeraldLive,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    IconButton(
      onClick = onToggleFavorite,
      modifier = Modifier.testTag("guide_fav_${channel.id}"),
    ) {
      Icon(
        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
        contentDescription = "Favorite ${channel.name}",
        tint = if (isFavorite) NeonPurple else Color(0xFF3E425B),
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun FallbackChannelInitial(channel: TvChannel) {
  val accent = Color(channel.accentColorHex)
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(
          Brush.linearGradient(
            listOf(accent.copy(alpha = 0.85f), accent.copy(alpha = 0.35f))
          )
        ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = channel.name.take(2).uppercase(),
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
      color = Color.White,
    )
  }
}

@OptIn(UnstableApi::class)
@Composable
private fun InlineLivePreviewBox(
  previewChannel: TvChannel?,
  isFullscreenActive: Boolean,
  onPreviousChannel: () -> Unit,
  onNextChannel: () -> Unit,
  onOpenFullscreen: (TvChannel) -> Unit,
  onClosePreview: () -> Unit,
) {
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .heightIn(max = 260.dp)
        .background(Color.Black),
    contentAlignment = Alignment.Center,
  ) {
    if (previewChannel == null || isFullscreenActive) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.PlayArrow,
          contentDescription = null,
          tint = Color(0xFF8A8FA6),
          modifier = Modifier.size(34.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Select a channel to start watching",
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
          color = Color(0xFF8A8FA6),
        )
      }
      return@Box
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isBuffering by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var errorDetails by remember { mutableStateOf<String?>(null) }
    var isMuted by remember { mutableStateOf(false) }
    var showOverlay by remember { mutableStateOf(true) }
    var reloadKey by remember { mutableIntStateOf(0) }
    var autoRetryCount by remember { mutableIntStateOf(0) }
    var forceHlsMime by remember { mutableStateOf(false) }
    var forceTsMime by remember { mutableStateOf(false) }
    var useM3u8Fallback by remember { mutableStateOf(false) }
    var preferSoftwareAudio by remember { mutableStateOf(true) }
    var audioFallbackTriedForUrl by remember { mutableStateOf(false) }
    var preferSoftwareVideo by remember {
      mutableStateOf(ExoPlayerSupport.prefersSoftwareVideo(previewChannel.streamUrl))
    }
    var videoFallbackTriedForUrl by remember { mutableStateOf(false) }
    var pendingDecoderSwitchDelay by remember { mutableStateOf(false) }
    var lastErrorWasRateLimit by remember { mutableStateOf(false) }
    var hasRenderedFirstFrame by remember { mutableStateOf(false) }
    var videoHeightPx by remember { mutableIntStateOf(0) }
    var selectedQualityTier by remember { mutableStateOf(StreamQualityTier.FHD_1080) }
    var resolutionLabel by remember { mutableStateOf<String?>(null) }
    var videoTracks by remember { mutableStateOf<List<StreamVideoTrackInfo>>(emptyList()) }
    var audioTracks by remember { mutableStateOf<List<StreamAudioTrackInfo>>(emptyList()) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var showAudioDialog by remember { mutableStateOf(false) }
    var preparedPreviewKey by remember { mutableStateOf("") }

    val currentPreviewChannel by rememberUpdatedState(previewChannel)
    val currentIsMuted by rememberUpdatedState(isMuted)

    val exoPlayer = remember(context.applicationContext, preferSoftwareAudio, preferSoftwareVideo) {
      ExoPlayerSupport.buildStreamingExoPlayer(
        context = context.applicationContext,
        preferSoftwareAudio = preferSoftwareAudio,
        preferSoftwareVideo = preferSoftwareVideo,
      )
    }

    DisposableEffect(exoPlayer) {
      val listener =
        object : Player.Listener {
          override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
              Player.STATE_BUFFERING -> {
                isBuffering = true
                hasError = false
              }
              Player.STATE_READY -> {
                isBuffering = false
                hasError = false
                autoRetryCount = 0
                exoPlayer.volume = if (currentIsMuted) 0f else 1f
              }
              Player.STATE_ENDED -> isBuffering = false
              Player.STATE_IDLE -> Unit
            }
          }

          override fun onRenderedFirstFrame() {
            hasRenderedFirstFrame = true
          }

          override fun onVideoSizeChanged(videoSize: VideoSize) {
            if (videoSize.height > 0) {
              videoHeightPx = videoSize.height
              resolutionLabel = "${videoSize.height}p"
            }
          }

          override fun onTracksChanged(tracks: Tracks) {
            ExoPlayerSupport.ensurePlayableAudioTrackSelected(exoPlayer, tracks)
            exoPlayer.volume = if (currentIsMuted) 0f else 1f
            videoTracks = ExoPlayerSupport.extractVideoTrackInfos(tracks)
            audioTracks = ExoPlayerSupport.extractAudioTrackInfos(tracks)
            if (!videoFallbackTriedForUrl && !preferSoftwareVideo && ExoPlayerSupport.hasUnplayableVideoTrack(tracks)) {
              ExoPlayerSupport.markSoftwareVideoPreferred(currentPreviewChannel.streamUrl)
              videoFallbackTriedForUrl = true
              pendingDecoderSwitchDelay = true
              preferSoftwareVideo = true
            }
          }

          override fun onPlayerError(error: PlaybackException) {
            val streamUrlNow = currentPreviewChannel.streamUrl
            if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
              runCatching {
                exoPlayer.seekToDefaultPosition()
                exoPlayer.prepare()
              }
              return
            }
            if (ExoPlayerSupport.isNonRetryableHttpError(error)) {
              lastErrorWasRateLimit = ExoPlayerSupport.isRateLimitedError(error)
              if (lastErrorWasRateLimit) {
                ExoPlayerSupport.resetHttpConnectionPool()
              }
              isBuffering = false
              hasError = true
              errorDetails = ExoPlayerSupport.describePlaybackError(error)
              return
            }
            if (ExoPlayerSupport.isVideoDecoderError(error) && !videoFallbackTriedForUrl) {
              if (!preferSoftwareVideo) {
                ExoPlayerSupport.markSoftwareVideoPreferred(streamUrlNow)
              }
              videoFallbackTriedForUrl = true
              pendingDecoderSwitchDelay = true
              preferSoftwareVideo = !preferSoftwareVideo
              return
            }
            if (ExoPlayerSupport.isAudioError(error) && !audioFallbackTriedForUrl) {
              audioFallbackTriedForUrl = true
              pendingDecoderSwitchDelay = true
              preferSoftwareAudio = !preferSoftwareAudio
              return
            }
            val isCurrentTs = forceTsMime || (!forceHlsMime && ExoPlayerSupport.isMpegTsStreamUrl(streamUrlNow))
            if (ExoPlayerSupport.isUnrecognizedFormatError(error)) {
              if (!isCurrentTs && !forceTsMime) {
                forceTsMime = true
                forceHlsMime = false
                reloadKey++
                return
              }
              if (!forceHlsMime && !useM3u8Fallback) {
                if (ExoPlayerSupport.rewriteTsToM3u8(streamUrlNow) != null) {
                  useM3u8Fallback = true
                }
                forceTsMime = false
                forceHlsMime = true
                reloadKey++
                return
              }
            }
            if (ExoPlayerSupport.isConnectionResetOrNetworkError(error)) {
              ExoPlayerSupport.resetHttpConnectionPool()
            }
            if (isCurrentTs && !useM3u8Fallback && ExoPlayerSupport.rewriteTsToM3u8(streamUrlNow) != null) {
              useM3u8Fallback = true
              forceTsMime = false
              forceHlsMime = true
              reloadKey++
              return
            }
            if (autoRetryCount < 1) {
              autoRetryCount++
              reloadKey++
              return
            }
            isBuffering = false
            hasError = true
            errorDetails = ExoPlayerSupport.describePlaybackError(error)
          }
        }
      exoPlayer.addListener(listener)
      onDispose {
        exoPlayer.removeListener(listener)
        ExoPlayerSupport.recordStreamClosed(currentPreviewChannel.streamUrl)
        ExoPlayerSupport.safeRelease(exoPlayer)
        ExoPlayerSupport.resetHttpConnectionPool()
      }
    }

    DisposableEffect(lifecycleOwner, exoPlayer) {
      val observer = LifecycleEventObserver { _, event ->
        when (event) {
          Lifecycle.Event.ON_PAUSE -> runCatching { exoPlayer.pause() }
          Lifecycle.Event.ON_RESUME -> {
            exoPlayer.volume = if (isMuted) 0f else 1f
            if (!hasError) runCatching { exoPlayer.play() }
          }
          else -> Unit
        }
      }
      lifecycleOwner.lifecycle.addObserver(observer)
      onDispose {
        lifecycleOwner.lifecycle.removeObserver(observer)
      }
    }

    LaunchedEffect(isBuffering, hasError, hasRenderedFirstFrame, videoHeightPx, previewChannel.id, previewChannel.streamUrl, preferSoftwareVideo) {
      if (
        !isBuffering &&
        !hasError &&
        !hasRenderedFirstFrame &&
        videoHeightPx == 0 &&
        !videoFallbackTriedForUrl &&
        !preferSoftwareVideo
      ) {
        delay(2_200L)
        if (!hasRenderedFirstFrame && videoHeightPx == 0 && !hasError && !videoFallbackTriedForUrl && !preferSoftwareVideo) {
          ExoPlayerSupport.markSoftwareVideoPreferred(currentPreviewChannel.streamUrl)
          videoFallbackTriedForUrl = true
          pendingDecoderSwitchDelay = true
          preferSoftwareVideo = true
        }
      }
    }

    LaunchedEffect(exoPlayer, previewChannel.id, previewChannel.streamUrl, reloadKey) {
      val previewKey = "${previewChannel.id}|${previewChannel.streamUrl}"
      if (preparedPreviewKey != previewKey) {
        if (preparedPreviewKey.isNotBlank()) {
          ExoPlayerSupport.recordStreamClosed(preparedPreviewKey.substringAfter('|', ""))
        }
        preparedPreviewKey = previewKey
        autoRetryCount = 0
        audioFallbackTriedForUrl = false
        videoFallbackTriedForUrl = false
        lastErrorWasRateLimit = false
        hasRenderedFirstFrame = false
        videoHeightPx = 0
        val shouldPreferSwVideo = ExoPlayerSupport.prefersSoftwareVideo(previewChannel.streamUrl)
        if (preferSoftwareVideo != shouldPreferSwVideo) {
          pendingDecoderSwitchDelay = true
          preferSoftwareVideo = shouldPreferSwVideo
          return@LaunchedEffect
        }
        forceHlsMime = false
        forceTsMime = false
        useM3u8Fallback = false
        resolutionLabel = null
        val cooldownMs = ExoPlayerSupport.remainingHostCooldownMs(previewChannel.streamUrl)
        if (cooldownMs > 0L) {
          ExoPlayerSupport.resetHttpConnectionPool()
          delay(cooldownMs)
        }
      } else if (pendingDecoderSwitchDelay) {
        pendingDecoderSwitchDelay = false
        ExoPlayerSupport.cancelAllAndResetHttpConnections()
        delay(1_600L)
      } else if (reloadKey > 0) {
        ExoPlayerSupport.cancelAllAndResetHttpConnections()
        delay(if (lastErrorWasRateLimit) 2_500L else 450L)
        lastErrorWasRateLimit = false
      }
      hasRenderedFirstFrame = false
      videoHeightPx = 0
      isBuffering = true
      hasError = false
      errorDetails = null
      val effectiveUrl =
        if (useM3u8Fallback) {
          ExoPlayerSupport.rewriteTsToM3u8(previewChannel.streamUrl) ?: previewChannel.streamUrl
        } else {
          previewChannel.streamUrl
        }
      runCatching {
        ExoPlayerSupport.resetAudioTrackSelection(exoPlayer)
        exoPlayer.volume = if (isMuted) 0f else 1f
        exoPlayer.stop()
        exoPlayer.setMediaItem(
          ExoPlayerSupport.buildStreamMediaItem(
            url = effectiveUrl,
            forceHlsMime = forceHlsMime,
            forceTsMime = forceTsMime,
          ),
          true,
        )
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
      }.onFailure {
        isBuffering = false
        hasError = true
      }
    }

    LaunchedEffect(selectedQualityTier, exoPlayer) {
      runCatching { ExoPlayerSupport.applyVideoQualityTier(exoPlayer, selectedQualityTier) }
    }

    LaunchedEffect(isMuted) {
      exoPlayer.volume = if (isMuted) 0f else 1f
    }

    AndroidView(
      factory = { ctx ->
        PlayerView(ctx).apply {
          useController = false
          resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
          player = exoPlayer
          layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
          )
        }
      },
      update = { pv ->
        pv.player = exoPlayer
      },
      modifier =
        Modifier
          .fillMaxSize()
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
          ) {
            showOverlay = !showOverlay
          },
    )

    if (isBuffering && !hasError) {
      CircularProgressIndicator(
        color = NeonPurple,
        strokeWidth = 3.dp,
        modifier = Modifier.size(34.dp),
      )
    }

    if (hasError) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.background(Color.Black.copy(alpha = 0.7f)).padding(16.dp),
      ) {
        Text(
          text = errorDetails ?: "Stream unavailable",
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
          textAlign = TextAlign.Center,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Surface(
          shape = RoundedCornerShape(50.dp),
          color = NeonPurple,
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(50.dp))
              .clickable {
                ExoPlayerSupport.cancelAllAndResetHttpConnections()
                autoRetryCount = 0
                forceHlsMime = false
                forceTsMime = false
                useM3u8Fallback = false
                reloadKey++
              },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Text("Retry", style = MaterialTheme.typography.labelMedium, color = Color.White)
          }
        }
      }
    }

    if (showOverlay) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(
                  Color.Black.copy(alpha = 0.62f),
                  Color.Transparent,
                  Color.Black.copy(alpha = 0.68f),
                )
              )
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
      ) {
        // Top bar: Live channel title, quality badge & close preview
        Row(
          modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f),
          ) {
            LivePulseDot(color = EmeraldLive, sizeDp = 7)
            Text(
              text = previewChannel.nameKu.ifBlank { previewChannel.name },
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            Surface(
              shape = RoundedCornerShape(50.dp),
              color = Color(0xCC181B2C),
              border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.7f)),
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(50.dp))
                  .clickable { showQualityDialog = true }
                  .testTag("preview_quality_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.HighQuality,
                  contentDescription = "Quality",
                  tint = AmberGold,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = resolutionLabel ?: selectedQualityTier.shortTag,
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
            }
          }

          IconButton(onClick = onClosePreview) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = "Stop preview",
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        // Bottom-left quick channel prev/next
        Row(
          modifier = Modifier.align(Alignment.BottomStart),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onPreviousChannel,
            modifier = Modifier.testTag("preview_prev_channel_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.SkipPrevious,
              contentDescription = "Previous channel",
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
          IconButton(
            onClick = onNextChannel,
            modifier = Modifier.testTag("preview_next_channel_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.SkipNext,
              contentDescription = "Next channel",
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
        }

        // Bottom-right controls: Mute + Quality + Fullscreen
        Row(
          modifier = Modifier.align(Alignment.BottomEnd),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          IconButton(onClick = { isMuted = !isMuted }) {
            Icon(
              imageVector =
                if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
              contentDescription = "Mute",
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
          IconButton(
            onClick = { showQualityDialog = true },
            modifier = Modifier.testTag("preview_bottom_quality_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.HighQuality,
              contentDescription = "Quality selector",
              tint = AmberGold,
              modifier = Modifier.size(22.dp),
            )
          }
          IconButton(
            onClick = { onOpenFullscreen(previewChannel) },
            modifier = Modifier.testTag("preview_fullscreen_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Fullscreen,
              contentDescription = "Fullscreen",
              tint = Color.White,
              modifier = Modifier.size(24.dp),
            )
          }
        }
      }
    }

    if (showQualityDialog) {
      StreamQualityDialog(
        title = previewChannel.nameKu.ifBlank { previewChannel.name },
        selectedTier = selectedQualityTier,
        resolutionLabel = resolutionLabel,
        fallbackQuality = previewChannel.qualityBadge,
        isVodMode = false,
        videoTracks = videoTracks,
        audioTracks = audioTracks,
        onSelectTier = { tier -> selectedQualityTier = tier },
        onOpenAudioTracks = { showAudioDialog = true },
        onReloadStream = { reloadKey++ },
        onDismiss = { showQualityDialog = false },
      )
    }

    if (showAudioDialog) {
      AudioTracksDialog(
        audioTracks = audioTracks,
        onSelectTrack = { track -> ExoPlayerSupport.selectAudioTrack(exoPlayer, track) },
        onResetAuto = { ExoPlayerSupport.resetAudioTrackSelection(exoPlayer) },
        preferSoftwareAudio = preferSoftwareAudio,
        onToggleDecoderMode = { useSw ->
          audioFallbackTriedForUrl = false
          preferSoftwareAudio = useSw
        },
        onDismiss = { showAudioDialog = false },
      )
    }
  }
}
