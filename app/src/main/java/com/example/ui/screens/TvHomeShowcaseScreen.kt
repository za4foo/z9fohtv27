package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.ChannelCategory
import com.example.model.ChannelCategoryOrder
import com.example.model.TvChannel
import com.example.model.VodItem
import com.example.model.VodType
import com.example.model.localizedLabel
import com.example.ui.CloudVodState
import com.example.ui.TvUiState
import com.example.ui.components.CategoryPackageLogoBadge
import com.example.ui.components.ChannelEmblem
import com.example.ui.components.LivePulseDot
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlinx.coroutines.delay

private sealed interface TvHeroTarget {
  val title: String
  val description: String
  val imageUrl: String?
  val badge: String
  val metaLine: String
  val rating: Double

  data class VodTarget(
    val vod: VodItem,
    override val title: String,
    override val description: String,
    override val imageUrl: String?,
    override val badge: String,
    override val metaLine: String,
    override val rating: Double,
  ) : TvHeroTarget

  data class ChannelTarget(
    val channel: TvChannel,
    override val title: String,
    override val description: String,
    override val imageUrl: String?,
    override val badge: String,
    override val metaLine: String,
    override val rating: Double = 0.0,
  ) : TvHeroTarget
}

@Composable
fun TvHomeShowcaseScreen(
  uiState: TvUiState,
  strings: AppStrings,
  bottomPadding: Dp,
  isTabActive: Boolean,
  onPlayChannel: (TvChannel) -> Unit,
  onOpenCategory: (ChannelCategory) -> Unit,
  onOpenCustomPackage: (String) -> Unit = {},
  onOpenMoviesTab: () -> Unit,
  onOpenTvShowsTab: () -> Unit,
  onOpenVodDetails: (VodItem) -> Unit,
  onRefresh: () -> Unit,
  entryFocusRequester: FocusRequester? = null,
  onMoveFocusLeftToSidebar: (() -> Boolean)? = null,
) {
  val context = LocalContext.current
  val language = uiState.language

  val featuredMovies =
    remember(uiState.vodItems) {
      uiState.vodItems.filter { it.mediaType == VodType.MOVIE }.take(14)
    }
  val featuredSeries =
    remember(uiState.vodItems) {
      uiState.vodItems.filter { it.mediaType == VodType.SERIES }.take(14)
    }
  val trendingVod =
    remember(uiState.vodItems) {
      uiState.vodItems.sortedByDescending { it.rating }.take(14)
    }
  val progressByVodId =
    remember(uiState.vodWatchProgress) {
      uiState.vodWatchProgress.values
        .filter { it.hasResumableProgress }
        .groupBy { it.vodId }
        .mapValues { (_, list) ->
          (list.maxByOrNull { it.updatedAtMs }?.progressFraction ?: 0f).coerceIn(0f, 1f)
        }
    }
  val continueWatchingVod =
    remember(uiState.vodItems, uiState.vodWatchProgress) {
      val vodById = uiState.vodItems.associateBy { it.id }
      uiState.vodWatchProgress.values
        .filter { it.hasResumableProgress }
        .sortedByDescending { it.updatedAtMs }
        .mapNotNull { prog -> vodById[prog.vodId] }
        .distinctBy { it.id }
        .take(14)
    }
  val watchlistVod =
    remember(uiState.vodItems, uiState.vodWatchlistIds) {
      if (uiState.vodWatchlistIds.isEmpty()) emptyList()
      else uiState.vodItems.filter { it.id in uiState.vodWatchlistIds }
    }
  val liveChannels =
    remember(uiState.recentChannels, uiState.allChannels) {
      (uiState.recentChannels + uiState.allChannels)
        .distinctBy { it.id }
        .take(18)
    }
  val orderedPackages =
    remember(uiState.appHomeConfig.categoryOrderCsv, uiState.builtInPackageOverrides) {
      listOf(ChannelCategory.ALL) +
        ChannelCategoryOrder.resolveVisible(
          uiState.appHomeConfig.categoryOrderCsv,
          uiState.builtInPackageOverrides,
        )
    }

  val heroSlides =
    remember(featuredMovies, featuredSeries, liveChannels, uiState.promoSlides, language) {
      buildList<TvHeroTarget> {
        // Prioritize highest-rated VOD posters/backdrops for cinematic look matching reference video
        (featuredMovies.sortedByDescending { it.rating }.take(4) + featuredSeries.take(2)).forEach { vod ->
          add(
            TvHeroTarget.VodTarget(
              vod = vod,
              title = vod.localizedTitle(language),
              description = vod.description.ifBlank { vod.genre },
              imageUrl = vod.backdropUrl ?: vod.posterUrl,
              badge = vod.qualityBadge.ifBlank { "HD" },
              metaLine = listOfNotNull(
                vod.year.takeIf { it.isNotBlank() },
                vod.mediaType.localizedLabel(language),
                vod.genre.takeIf { it.isNotBlank() }?.substringBefore(",")?.trim(),
              ).joinToString(" • "),
              rating = vod.rating,
            )
          )
        }
        if (isEmpty()) {
          // Fallback to promo slides mapped to live channels
          uiState.promoSlides.take(4).forEach { slide ->
            val targetChannel =
              uiState.allChannels.firstOrNull { it.id == slide.targetChannelId }
                ?: liveChannels.firstOrNull()
            if (targetChannel != null) {
              add(
                TvHeroTarget.ChannelTarget(
                  channel = targetChannel,
                  title = slide.titleKu.ifBlank { if (language == AppLanguage.ENGLISH) targetChannel.name else targetChannel.nameKu.ifBlank { targetChannel.name } },
                  description = slide.subtitleKu.ifBlank { targetChannel.tagline },
                  imageUrl = slide.imageUrl.ifBlank { targetChannel.logoUrl },
                  badge = targetChannel.qualityBadge.ifBlank { "LIVE" },
                  metaLine = targetChannel.category.localizedLabel(language, uiState.builtInPackageOverrides),
                )
              )
            }
          }
        }
        if (isEmpty()) {
          liveChannels.take(3).forEach { ch ->
            add(
              TvHeroTarget.ChannelTarget(
                channel = ch,
                title = if (language == AppLanguage.ENGLISH) ch.name else ch.nameKu.ifBlank { ch.name },
                description = ch.tagline,
                imageUrl = ch.logoUrl,
                badge = ch.qualityBadge.ifBlank { "LIVE" },
                metaLine = ch.category.localizedLabel(language, uiState.builtInPackageOverrides),
              )
            )
          }
        }
      }
    }

  var activeHeroIdx by remember(heroSlides.size) { mutableIntStateOf(0) }
  LaunchedEffect(heroSlides.size, isTabActive) {
    if (!isTabActive || heroSlides.size <= 1) return@LaunchedEffect
    while (true) {
      delay(7_000L)
      activeHeroIdx = (activeHeroIdx + 1) % heroSlides.size
    }
  }
  val currentHero = heroSlides.getOrNull(activeHeroIdx.coerceIn(0, (heroSlides.size - 1).coerceAtLeast(0)))

  val showDetailsLabel =
    when (language) {
      AppLanguage.ENGLISH -> "Show Details"
      AppLanguage.ARABIC -> "عرض التفاصيل"
      AppLanguage.SORANI -> "وردەکاری"
      AppLanguage.BADINI -> "دەستپێکرن"
    }
  val liveTvLabel =
    when (language) {
      AppLanguage.ENGLISH -> "Live TV"
      AppLanguage.ARABIC -> "بث مباشر"
      else -> "کەناڵێن زیندی"
    }
  val packagesTitle =
    when (language) {
      AppLanguage.ENGLISH -> "Packages"
      AppLanguage.ARABIC -> "الباقات"
      else -> "پاکێج"
    }
  val trendingTitle =
    when (language) {
      AppLanguage.ENGLISH -> "Trending Today"
      AppLanguage.ARABIC -> "الأكثر مشاهدة اليوم"
      AppLanguage.SORANI -> "پڕبینەرترینی ئەمڕۆ"
      AppLanguage.BADINI -> "فلمێن بەرنییاس"
    }
  val latestMoviesTitle =
    when (language) {
      AppLanguage.ENGLISH -> "Featured Movies"
      AppLanguage.ARABIC -> "أفلام مميزة"
      AppLanguage.SORANI -> "فیلمە نوێیەکان"
      AppLanguage.BADINI -> "فلمێن نوو"
    }
  val seriesTitle =
    when (language) {
      AppLanguage.ENGLISH -> "TV Shows & Series"
      AppLanguage.ARABIC -> "المسلسلات والبرامج"
      AppLanguage.SORANI -> "زنجیرە و بەرنامەکان"
      AppLanguage.BADINI -> "زنجیرە و دراما"
    }
  val continueWatchingTitle =
    when (language) {
      AppLanguage.ENGLISH -> "Continue Watching"
      AppLanguage.ARABIC -> "متابعة المشاهدة"
      AppLanguage.SORANI -> "بەردەوامبە لە سەیرکردن"
      AppLanguage.BADINI -> "بەردەوامبە د سەیرکرنێ دا"
    }
  val watchlistTitle =
    when (language) {
      AppLanguage.ENGLISH -> "My Watchlist"
      AppLanguage.ARABIC -> "قائمتي"
      AppLanguage.SORANI -> "لیستەکەم"
      AppLanguage.BADINI -> "لیستا من"
    }

  LazyColumn(
    modifier =
      Modifier
        .fillMaxSize()
        .background(MidnightBg)
        .testTag("tv_home_showcase_screen"),
    contentPadding = PaddingValues(bottom = bottomPadding + 16.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // 1. Full-Bleed Cinematic Hero Banner
    if (currentHero != null) {
      item(key = "tv_hero_banner") {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(310.dp)
              .background(Color(0xFF0E1016))
              .testTag("tv_home_hero_banner"),
        ) {
          val imgUrl = currentHero.imageUrl
          if (!imgUrl.isNullOrBlank()) {
            val req =
              remember(imgUrl, context) {
                ImageRequest.Builder(context)
                  .data(imgUrl)
                  .size(1280, 720)
                  .precision(Precision.INEXACT)
                  .crossfade(true)
                  .build()
              }
            AsyncImage(
              model = req,
              contentDescription = currentHero.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }

          // Smooth dark gradients from left & bottom for ultra-crisp text legibility
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    0.0f to Color(0xEE0A0B0F),
                    0.42f to Color(0xB80A0B0F),
                    0.75f to Color(0x330A0B0F),
                    1.0f to Color(0x110A0B0F),
                  )
                ),
          )
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    0.0f to Color(0x330A0B0F),
                    0.55f to Color.Transparent,
                    1.0f to MidnightBg,
                  )
                ),
          )

          Column(
            modifier =
              Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.64f)
                .padding(start = 28.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (currentHero.rating > 0.0) {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = AmberGold.copy(alpha = 0.2f),
                  border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Star,
                      contentDescription = null,
                      tint = AmberGold,
                      modifier = Modifier.size(13.dp),
                    )
                    Text(
                      text = String.format(Locale.US, "%.1f", currentHero.rating),
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = Color.White,
                    )
                  }
                }
              }
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0x9912141E),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
              ) {
                Text(
                  text = currentHero.badge,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
              if (currentHero.metaLine.isNotBlank()) {
                Text(
                  text = currentHero.metaLine,
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.White.copy(alpha = 0.8f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Text(
              text = currentHero.title,
              style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Black,
                fontSize = 30.sp,
                lineHeight = 36.sp,
              ),
              color = Color.White,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )

            if (currentHero.description.isNotBlank()) {
              Text(
                text = currentHero.description,
                style = MaterialTheme.typography.bodyMedium.copy(
                  fontSize = 13.5.sp,
                  lineHeight = 19.sp,
                ),
                color = Color.White.copy(alpha = 0.82f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              var primaryFocused by remember { mutableStateOf(false) }
              Button(
                onClick = {
                  when (currentHero) {
                    is TvHeroTarget.VodTarget -> onOpenVodDetails(currentHero.vod)
                    is TvHeroTarget.ChannelTarget -> onPlayChannel(currentHero.channel)
                  }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
                shape = RoundedCornerShape(50.dp),
                border = if (primaryFocused) BorderStroke(2.5.dp, Color.White) else null,
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                modifier =
                  Modifier
                    .height(48.dp)
                    .then(if (entryFocusRequester != null) Modifier.focusRequester(entryFocusRequester) else Modifier)
                    .onFocusChanged { primaryFocused = it.isFocused }
                    .onPreviewKeyEvent { event ->
                      if (event.type == KeyEventType.KeyDown && event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                        onMoveFocusLeftToSidebar?.invoke() == true
                      } else false
                    }
                    .testTag("tv_hero_primary_btn"),
              ) {
                Icon(
                  imageVector = Icons.Filled.PlayArrow,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text =
                    if (currentHero is TvHeroTarget.ChannelTarget) strings.watchNow
                    else showDetailsLabel,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }

              var liveFocused by remember { mutableStateOf(false) }
              OutlinedButton(
                onClick = { onOpenCategory(ChannelCategory.ALL) },
                shape = RoundedCornerShape(50.dp),
                border =
                  BorderStroke(
                    width = if (liveFocused) 2.dp else 1.dp,
                    color = if (liveFocused) Color.White else Color.White.copy(alpha = 0.35f),
                  ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                modifier =
                  Modifier
                    .height(48.dp)
                    .background(Color(0x660E1016), RoundedCornerShape(50.dp))
                    .onFocusChanged { liveFocused = it.isFocused }
                    .testTag("tv_hero_live_tv_btn"),
              ) {
                Icon(
                  imageVector = Icons.Filled.LiveTv,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = liveTvLabel,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                  color = Color.White,
                )
              }
            }
          }

          // Hero Pagination Dots
          if (heroSlides.size > 1) {
            Row(
              modifier = Modifier.align(Alignment.BottomEnd).padding(end = 28.dp, bottom = 26.dp),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              heroSlides.forEachIndexed { idx, _ ->
                val isDotActive = idx == activeHeroIdx
                Box(
                  modifier =
                    Modifier
                      .minimumInteractiveComponentSize()
                      .height(6.dp)
                      .width(if (isDotActive) 22.dp else 7.dp)
                      .clip(RoundedCornerShape(50.dp))
                      .background(if (isDotActive) ElectricCrimson else Color.White.copy(alpha = 0.38f))
                      .clickable { activeHeroIdx = idx },
                )
              }
            }
          }
        }
      }
    }

    // 2. Quick-Access Circular/Pill Package Logos Row (uses live admin-editable logos)
    item(key = "tv_quick_packages") {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = packagesTitle,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
          color = TextPrimary,
          modifier = Modifier.padding(horizontal = 24.dp),
        )
        LazyRow(
          contentPadding = PaddingValues(horizontal = 24.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          itemsIndexed(items = orderedPackages, key = { _, it -> it.name }) { idx, category ->
            var focused by remember { mutableStateOf(false) }
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
              modifier =
                Modifier
                  .width(78.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .then(
                    if (currentHero == null && idx == 0 && entryFocusRequester != null) {
                      Modifier.focusRequester(entryFocusRequester)
                    } else Modifier
                  )
                  .onFocusChanged { focused = it.isFocused }
                  .onPreviewKeyEvent { event ->
                    if (idx == 0 && event.type == KeyEventType.KeyDown && event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                      onMoveFocusLeftToSidebar?.invoke() == true
                    } else false
                  }
                  .clickable { onOpenCategory(category) }
                  .padding(vertical = 4.dp)
                  .testTag("tv_home_pkg_${category.name.lowercase()}"),
            ) {
              Box(
                modifier =
                  Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(if (focused) Color(0xFF23181E) else Color(0xFF14161F))
                    .border(
                      width = if (focused) 2.5.dp else 1.dp,
                      color = if (focused) Color.White else Color.White.copy(alpha = 0.14f),
                      shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
              ) {
                CategoryPackageLogoBadge(
                  category = category,
                  allChannels = uiState.allChannels,
                  iconsConfig = uiState.appIcons,
                  builtInPackageOverrides = uiState.builtInPackageOverrides,
                  width = 40.dp,
                  height = 40.dp,
                  circleShape = true,
                )
              }
              Text(
                text = category.localizedLabel(language, uiState.builtInPackageOverrides),
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 11.sp,
                  fontWeight = if (focused) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (focused) Color.White else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
              )
            }
          }
          itemsIndexed(items = uiState.customPackages, key = { _, pkg -> "tv_custom_pkg_${pkg.id}" }) { _, pkg ->
            var focused by remember { mutableStateOf(false) }
            val pkgAccent = Color(pkg.accentColorHex)
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
              modifier =
                Modifier
                  .width(78.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .onFocusChanged { focused = it.isFocused }
                  .clickable { onOpenCustomPackage(pkg.id) }
                  .padding(vertical = 4.dp)
                  .testTag("tv_home_custom_pkg_${pkg.id}"),
            ) {
              Box(
                modifier =
                  Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(if (focused) pkgAccent.copy(alpha = 0.35f) else pkgAccent.copy(alpha = 0.18f))
                    .border(
                      width = if (focused) 2.5.dp else 1.dp,
                      color = if (focused) Color.White else pkgAccent.copy(alpha = 0.65f),
                      shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
              ) {
                if (!pkg.logoUrl.isNullOrBlank()) {
                  AsyncImage(
                    model = pkg.logoUrl,
                    contentDescription = pkg.localizedName(language),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                  )
                } else {
                  Text(
                    text = pkg.nameEn.trim().ifBlank { pkg.nameKu }.take(2).uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                  )
                }
              }
              Text(
                text = pkg.localizedName(language),
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 11.sp,
                  fontWeight = if (focused) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (focused) Color.White else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      }
    }

    // 3. Trending / Featured VOD Loading / Error / Rows
    if (uiState.vodItems.isEmpty() && uiState.vodState is CloudVodState.Loading) {
      item(key = "tv_vod_loading") {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          CircularProgressIndicator(
            color = ElectricCrimson,
            strokeWidth = 2.5.dp,
            modifier = Modifier.size(22.dp),
          )
          Text(
            text =
              when (language) {
                AppLanguage.ENGLISH -> "Loading movies & series..."
                AppLanguage.ARABIC -> "جارٍ تحميل الأفلام والمسلسلات..."
                else -> "بارکرنا فلم و زنجیران..."
              },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }
    } else if (uiState.vodItems.isEmpty() && uiState.vodState is CloudVodState.Error) {
      item(key = "tv_vod_error") {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0xFF14161F),
          border = BorderStroke(1.dp, ElectricCrimson.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text =
                when (language) {
                  AppLanguage.ENGLISH -> "Couldn't load movies & series right now."
                  AppLanguage.ARABIC -> "تعذر تحميل الأفلام والمسلسلات حالياً."
                  else -> "بارکرنا فلمان سەرنەکەفت."
                },
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary,
              modifier = Modifier.weight(1f),
            )
            OutlinedButton(
              onClick = onRefresh,
              border = BorderStroke(1.dp, ElectricCrimson),
              modifier = Modifier.height(48.dp).testTag("tv_home_vod_retry_btn"),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text =
                  when (language) {
                    AppLanguage.ENGLISH -> "Retry"
                    AppLanguage.ARABIC -> "إعادة المحاولة"
                    else -> "دووبارە"
                  },
                color = Color.White,
              )
            }
          }
        }
      }
    }

    // 3.5 Continue Watching Poster Row (device-local resume progress)
    if (continueWatchingVod.isNotEmpty()) {
      item(key = "tv_home_continue_watching") {
        TvVodPosterRow(
          title = continueWatchingTitle,
          seeAllLabel = strings.seeAll,
          items = continueWatchingVod,
          language = language,
          progressByVodId = progressByVodId,
          onSelectVod = onOpenVodDetails,
          onSeeAll = onOpenMoviesTab,
          onMoveFocusLeftToSidebar = onMoveFocusLeftToSidebar,
          sectionTag = "tv_home_continue_watching_row",
        )
      }
    }

    // 3.6 My Watchlist Poster Row (device-local saved watchlist)
    if (watchlistVod.isNotEmpty()) {
      item(key = "tv_home_watchlist") {
        TvVodPosterRow(
          title = watchlistTitle,
          seeAllLabel = strings.seeAll,
          items = watchlistVod,
          language = language,
          progressByVodId = progressByVodId,
          onSelectVod = onOpenVodDetails,
          onSeeAll = onOpenMoviesTab,
          onMoveFocusLeftToSidebar = onMoveFocusLeftToSidebar,
          sectionTag = "tv_home_watchlist_row",
        )
      }
    }

    // 4. Trending Today Poster Row
    if (trendingVod.isNotEmpty()) {
      item(key = "tv_home_trending") {
        TvVodPosterRow(
          title = trendingTitle,
          seeAllLabel = strings.seeAll,
          items = trendingVod,
          language = language,
          progressByVodId = progressByVodId,
          onSelectVod = onOpenVodDetails,
          onSeeAll = onOpenMoviesTab,
          onMoveFocusLeftToSidebar = onMoveFocusLeftToSidebar,
          sectionTag = "tv_home_trending_row",
        )
      }
    }

    // 5. Latest Movies Poster Row
    if (featuredMovies.isNotEmpty()) {
      item(key = "tv_home_movies") {
        TvVodPosterRow(
          title = latestMoviesTitle,
          seeAllLabel = strings.seeAll,
          items = featuredMovies,
          language = language,
          progressByVodId = progressByVodId,
          onSelectVod = onOpenVodDetails,
          onSeeAll = onOpenMoviesTab,
          onMoveFocusLeftToSidebar = onMoveFocusLeftToSidebar,
          sectionTag = "tv_home_movies_row",
        )
      }
    }

    // 6. TV Series Poster Row
    if (featuredSeries.isNotEmpty()) {
      item(key = "tv_home_series") {
        TvVodPosterRow(
          title = seriesTitle,
          seeAllLabel = strings.seeAll,
          items = featuredSeries,
          language = language,
          progressByVodId = progressByVodId,
          onSelectVod = onOpenVodDetails,
          onSeeAll = onOpenTvShowsTab,
          onMoveFocusLeftToSidebar = onMoveFocusLeftToSidebar,
          sectionTag = "tv_home_series_row",
        )
      }
    }

    // 7. Live TV Channels Row
    if (liveChannels.isNotEmpty()) {
      item(key = "tv_home_live_channels") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          TvSectionHeaderRow(
            title = liveTvLabel,
            showLiveDot = true,
            seeAllLabel = strings.seeAll,
            onSeeAll = { onOpenCategory(ChannelCategory.ALL) },
          )
          LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            itemsIndexed(items = liveChannels, key = { _, it -> it.id }) { idx, channel ->
              var focused by remember { mutableStateOf(false) }
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (focused) Color(0xFF21171D) else Color(0xFF13151E),
                border =
                  BorderStroke(
                    width = if (focused) 2.5.dp else 1.dp,
                    color = if (focused) Color.White else Color.White.copy(alpha = 0.08f),
                  ),
                modifier =
                  Modifier
                    .width(156.dp)
                    .height(106.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .onFocusChanged { focused = it.isFocused }
                    .onPreviewKeyEvent { event ->
                      if (idx == 0 && event.type == KeyEventType.KeyDown && event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                        onMoveFocusLeftToSidebar?.invoke() == true
                      } else false
                    }
                    .clickable { onPlayChannel(channel) }
                    .testTag("tv_home_channel_${channel.id}"),
              ) {
                Column(
                  modifier = Modifier.fillMaxSize().padding(10.dp),
                  verticalArrangement = Arrangement.SpaceBetween,
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center,
                  ) {
                    ChannelEmblem(
                      channel = channel,
                      sizeDp = 48,
                    )
                    Surface(
                      shape = RoundedCornerShape(50.dp),
                      color = EmeraldLive.copy(alpha = 0.2f),
                      modifier = Modifier.align(Alignment.TopEnd),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        LivePulseDot(color = EmeraldLive, sizeDp = 5)
                        Text(
                          text = "LIVE",
                          style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                          ),
                          color = EmeraldLive,
                        )
                      }
                    }
                  }
                  Text(
                    text = if (language == AppLanguage.ENGLISH) channel.name else channel.nameKu.ifBlank { channel.name },
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = if (focused) FontWeight.Bold else FontWeight.SemiBold,
                      fontSize = 12.sp,
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TvSectionHeaderRow(
  title: String,
  seeAllLabel: String,
  onSeeAll: () -> Unit,
  showLiveDot: Boolean = false,
) {
  var seeAllFocused by remember { mutableStateOf(false) }
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (showLiveDot) {
        LivePulseDot(color = EmeraldLive, sizeDp = 7)
      } else {
        Box(
          modifier =
            Modifier
              .width(3.5.dp)
              .height(17.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(ElectricCrimson),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 17.5.sp,
        ),
        color = TextPrimary,
      )
    }

    Surface(
      onClick = onSeeAll,
      shape = RoundedCornerShape(50.dp),
      color = if (seeAllFocused) ElectricCrimson else Color.Transparent,
      border = if (seeAllFocused) BorderStroke(1.5.dp, Color.White) else null,
      modifier =
        Modifier
          .minimumInteractiveComponentSize()
          .heightIn(min = 40.dp)
          .onFocusChanged { seeAllFocused = it.isFocused },
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = seeAllLabel,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = if (seeAllFocused) Color.White else ElectricCrimson,
        )
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = null,
          tint = if (seeAllFocused) Color.White else ElectricCrimson,
          modifier = Modifier.size(17.dp),
        )
      }
    }
  }
}

@Composable
private fun TvVodPosterRow(
  title: String,
  seeAllLabel: String,
  items: List<VodItem>,
  language: AppLanguage,
  progressByVodId: Map<String, Float> = emptyMap(),
  onSelectVod: (VodItem) -> Unit,
  onSeeAll: () -> Unit,
  onMoveFocusLeftToSidebar: (() -> Boolean)? = null,
  sectionTag: String,
) {
  val context = LocalContext.current
  val cardShape = remember { RoundedCornerShape(10.dp) }
  Column(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier.testTag(sectionTag),
  ) {
    TvSectionHeaderRow(
      title = title,
      seeAllLabel = seeAllLabel,
      onSeeAll = onSeeAll,
    )
    LazyRow(
      contentPadding = PaddingValues(horizontal = 24.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      itemsIndexed(items = items, key = { _, it -> it.id }, contentType = { _, _ -> "tv_vod_poster" }) { idx, vod ->
        var focused by remember { mutableStateOf(false) }
        val titleText = remember(vod.id, language) { vod.localizedTitle(language) }
        val posterUrl = vod.posterUrl ?: vod.backdropUrl
        Column(
          modifier =
            Modifier
              .width(136.dp)
              .clip(cardShape)
              .background(if (focused) Color(0xFF21171D) else Color(0xFF13151E))
              .border(
                width = if (focused) 2.5.dp else 1.dp,
                color = if (focused) Color.White else Color.White.copy(alpha = 0.08f),
                shape = cardShape,
              )
              .onFocusChanged { focused = it.isFocused }
              .onPreviewKeyEvent { event ->
                if (idx == 0 && event.type == KeyEventType.KeyDown && event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                  onMoveFocusLeftToSidebar?.invoke() == true
                } else false
              }
              .clickable { onSelectVod(vod) }
              .testTag("tv_home_vod_${vod.id}"),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .aspectRatio(0.67f)
                .background(Color(0xFF171923)),
          ) {
            if (!posterUrl.isNullOrBlank()) {
              val req =
                remember(posterUrl, context) {
                  ImageRequest.Builder(context)
                    .data(posterUrl)
                    .size(260, 390)
                    .precision(Precision.INEXACT)
                    .crossfade(false)
                    .build()
                }
              AsyncImage(
                model = req,
                contentDescription = titleText,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            } else {
              Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.Theaters,
                  contentDescription = titleText,
                  tint = TextSecondary.copy(alpha = 0.45f),
                  modifier = Modifier.size(30.dp),
                )
              }
            }

            if (vod.qualityBadge.isNotBlank()) {
              Box(
                modifier =
                  Modifier
                    .align(Alignment.TopStart)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(ElectricCrimson.copy(alpha = 0.9f))
                    .padding(horizontal = 5.dp, vertical = 2.dp),
              ) {
                Text(
                  text = vod.qualityBadge,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                  ),
                  color = Color.White,
                )
              }
            }

            if (vod.rating > 0.0) {
              Row(
                modifier =
                  Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xCC0A0B0F))
                    .padding(horizontal = 5.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Star,
                  contentDescription = null,
                  tint = AmberGold,
                  modifier = Modifier.size(10.dp),
                )
                Text(
                  text = String.format(Locale.US, "%.1f", vod.rating),
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                  ),
                  color = Color.White,
                )
              }
            }

            val cardProgress = progressByVodId[vod.id] ?: 0f
            if (cardProgress > 0.02f) {
              Box(
                modifier =
                  Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .background(Color.White.copy(alpha = 0.24f)),
              ) {
                Box(
                  modifier =
                    Modifier
                      .fillMaxWidth(cardProgress.coerceIn(0f, 1f))
                      .height(3.5.dp)
                      .background(ElectricCrimson),
                )
              }
            }
          }

          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = titleText,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
              ),
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (vod.year.isNotBlank()) {
              Text(
                text = vod.year,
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
}
