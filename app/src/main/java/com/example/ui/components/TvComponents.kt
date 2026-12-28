package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.R
import com.example.model.AppIconPresets
import com.example.model.AppIconsConfig
import com.example.model.ChannelCategory
import com.example.model.CustomChannelPackage
import com.example.model.TvChannel
import com.example.ui.StreamHealth
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassFill
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TealBadgeBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.rememberIsLowRamOrTvDevice

@Composable
fun ChannelEmblem(
  channel: TvChannel,
  sizeDp: Int,
  modifier: Modifier = Modifier,
  circular: Boolean = false,
) {
  val accent = Color(channel.accentColorHex)
  val initials =
    remember(channel.name) {
      channel.name
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "TV" }
    }
  val shape = if (circular) CircleShape else RoundedCornerShape(14.dp)
  val isLowRamOrTv = rememberIsLowRamOrTvDevice()
  val decodeSize = if (sizeDp <= 48) 96 else 144

  Box(
    modifier =
      modifier
        .size(sizeDp.dp)
        .then(
          if (circular && !isLowRamOrTv) {
            Modifier.shadow(
              elevation = 10.dp,
              shape = CircleShape,
              ambientColor = accent,
              spotColor = accent,
            )
          } else {
            Modifier
          }
        )
        .clip(shape)
        .background(
          Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.22f), MidnightCardElevated)
          )
        )
        .border(if (circular) 2.dp else 1.dp, accent.copy(alpha = if (circular) 0.85f else 0.45f), shape),
    contentAlignment = Alignment.Center,
  ) {
    if (!channel.logoUrl.isNullOrBlank()) {
      val context = LocalContext.current
      var loadFailed by remember(channel.logoUrl) { mutableStateOf(false) }
      if (loadFailed) {
        MonogramBadge(initials = initials, accent = accent)
      } else {
        val request =
          remember(channel.logoUrl, context, decodeSize) {
            ImageRequest.Builder(context)
              .data(channel.logoUrl)
              .size(decodeSize, decodeSize)
              .precision(Precision.INEXACT)
              .crossfade(false)
              .build()
          }
        AsyncImage(
          model = request,
          contentDescription = channel.name,
          contentScale = ContentScale.Fit,
          onError = { loadFailed = true },
          modifier = Modifier.fillMaxSize().padding(if (circular) 9.dp else 6.dp),
        )
      }
    } else if (channel.category == ChannelCategory.UHD_4K) {
      Image(
        painter = painterResource(id = R.drawable.logo_4k_uhd),
        contentDescription = channel.name,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else if (channel.category == ChannelCategory.OSN) {
      Image(
        painter = painterResource(id = R.drawable.logo_osn),
        contentDescription = channel.name,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      MonogramBadge(initials = initials, accent = accent)
    }
  }
}

@Composable
private fun MonogramBadge(initials: String, accent: Color) {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.linearGradient(
            colors = listOf(accent.copy(alpha = 0.38f), accent.copy(alpha = 0.12f))
          )
        ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initials,
      fontFamily = OutfitFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 15.sp,
      color = TextPrimary,
    )
  }
}

private data class CategoryBadgeVisual(
  val logoUrl: String?,
  val fallbackIcon: ImageVector,
  val gradientColors: List<Color>,
)

@Composable
fun CategoryPackageLogoBadge(
  category: ChannelCategory,
  allChannels: List<TvChannel> = emptyList(),
  iconsConfig: AppIconsConfig = AppIconsConfig(),
  builtInPackageOverrides: Map<ChannelCategory, CustomChannelPackage> = emptyMap(),
  width: Dp = 26.dp,
  height: Dp = 18.dp,
  cornerRadius: Dp = 4.dp,
  circleShape: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val customSpec = remember(iconsConfig, category) { iconsConfig.categorySpecFor(category).trim() }
  val packageLogoOverride =
    remember(builtInPackageOverrides, category) {
      builtInPackageOverrides[category]?.logoUrl?.trim()?.takeIf { it.isNotEmpty() }
    }
  val shape = if (circleShape) CircleShape else RoundedCornerShape(cornerRadius)
  val visual =
    remember(category, allChannels.size) {
      fun pickLogo(preferredId: String, fallbackUrl: String? = null): String? {
        return allChannels.firstOrNull { it.id == preferredId && !it.logoUrl.isNullOrBlank() }?.logoUrl
          ?: allChannels.firstOrNull { it.category == category && !it.logoUrl.isNullOrBlank() }?.logoUrl
          ?: fallbackUrl
      }
      when (category) {
        ChannelCategory.ALL ->
          CategoryBadgeVisual(
            logoUrl = null,
            fallbackIcon = Icons.Filled.Podcasts,
            gradientColors = listOf(Color(0xFFE50914), Color(0xFF990F17)),
          )
        ChannelCategory.FAVORITES ->
          CategoryBadgeVisual(
            logoUrl = null,
            fallbackIcon = Icons.Filled.Favorite,
            gradientColors = listOf(Color(0xFFE11D48), Color(0xFF9F1239)),
          )
        ChannelCategory.KURDISH ->
          CategoryBadgeVisual(
            logoUrl = pickLogo("rudaw_tv", "https://i.imgur.com/Zo3IWOn.png"),
            fallbackIcon = Icons.Filled.LiveTv,
            gradientColors = listOf(Color(0xFF10B981), Color(0xFF047857)),
          )
        ChannelCategory.LOCAL ->
          CategoryBadgeVisual(
            logoUrl = pickLogo("avar_tv", "https://i.imgur.com/JazFBkW.jpeg"),
            fallbackIcon = Icons.Filled.Tv,
            gradientColors = listOf(Color(0xFF06B6D4), Color(0xFF0E7490)),
          )
        ChannelCategory.TURKISH ->
          CategoryBadgeVisual(
            logoUrl = pickLogo("trt_1", "https://i.imgur.com/OSTOQNw.png"),
            fallbackIcon = Icons.Filled.Tv,
            gradientColors = listOf(Color(0xFFEF4444), Color(0xFFB91C1C)),
          )
        ChannelCategory.UHD_4K ->
          CategoryBadgeVisual(
            logoUrl = null,
            fallbackIcon = Icons.Filled.Tv,
            gradientColors = listOf(Color(0xFFF59E0B), Color(0xFF92400E)),
          )
        ChannelCategory.OSN ->
          CategoryBadgeVisual(
            logoUrl = null,
            fallbackIcon = Icons.Filled.Movie,
            gradientColors = listOf(Color(0xFFE11D8C), Color(0xFF831843)),
          )
        ChannelCategory.SPORTS ->
          CategoryBadgeVisual(
            logoUrl = pickLogo("bein_sports_1", "https://i.imgur.com/Vtk2cGI.png"),
            fallbackIcon = Icons.Filled.SportsSoccer,
            gradientColors = listOf(Color(0xFFE50914), Color(0xFF7F1D1D)),
          )
        ChannelCategory.BEIN_SPORTS ->
          CategoryBadgeVisual(
            logoUrl = pickLogo("bein_sports_1", "https://i.imgur.com/Vtk2cGI.png"),
            fallbackIcon = Icons.Filled.SportsSoccer,
            gradientColors = listOf(Color(0xFFDC2626), Color(0xFF7F1D1D)),
          )
        ChannelCategory.ALWAN_SPORT ->
          CategoryBadgeVisual(
            logoUrl = allChannels.firstOrNull { it.id == "alwan_sport" && !it.logoUrl.isNullOrBlank() }?.logoUrl,
            fallbackIcon = Icons.Filled.SportsSoccer,
            gradientColors = listOf(Color(0xFF10B981), Color(0xFF065F46)),
          )
        ChannelCategory.SOLO_SPORT ->
          CategoryBadgeVisual(
            logoUrl = allChannels.firstOrNull { it.category == ChannelCategory.SOLO_SPORT && !it.logoUrl.isNullOrBlank() }?.logoUrl,
            fallbackIcon = Icons.Filled.SportsSoccer,
            gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFDC2626)),
          )
        ChannelCategory.KURD_SPORT ->
          CategoryBadgeVisual(
            logoUrl = allChannels.firstOrNull { it.category == ChannelCategory.KURD_SPORT && !it.logoUrl.isNullOrBlank() }?.logoUrl,
            fallbackIcon = Icons.Filled.SportsSoccer,
            gradientColors = listOf(Color(0xFF059669), Color(0xFFDC2626)),
          )
        ChannelCategory.KURD_MOVIES ->
          CategoryBadgeVisual(
            logoUrl = allChannels.firstOrNull { it.category == ChannelCategory.KURD_MOVIES && !it.logoUrl.isNullOrBlank() }?.logoUrl,
            fallbackIcon = Icons.Filled.Movie,
            gradientColors = listOf(Color(0xFFE11D48), Color(0xFF4C1D95)),
          )
        ChannelCategory.BEIN_ENTERTAINMENT ->
          CategoryBadgeVisual(
            logoUrl = pickLogo("bein_entertainment", "https://i.imgur.com/F3XRwkt.png"),
            fallbackIcon = Icons.Filled.Movie,
            gradientColors = listOf(Color(0xFF8B5CF6), Color(0xFF5B21B6)),
          )
        ChannelCategory.MBC ->
          CategoryBadgeVisual(
            logoUrl = pickLogo("mbc_iraq", "https://i.imgur.com/D0LxiPE.png"),
            fallbackIcon = Icons.Filled.Tv,
            gradientColors = listOf(Color(0xFFD946EF), Color(0xFF86198F)),
          )
        ChannelCategory.MOVIE ->
          CategoryBadgeVisual(
            logoUrl = allChannels.firstOrNull { it.category == ChannelCategory.MOVIE && !it.logoUrl.isNullOrBlank() }?.logoUrl,
            fallbackIcon = Icons.Filled.Theaters,
            gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFB45309)),
          )
        ChannelCategory.QURAN ->
          CategoryBadgeVisual(
            logoUrl = allChannels.firstOrNull { it.category == ChannelCategory.QURAN && !it.logoUrl.isNullOrBlank() }?.logoUrl,
            fallbackIcon = Icons.AutoMirrored.Filled.MenuBook,
            gradientColors = listOf(Color(0xFF10B981), Color(0xFF065F46)),
          )
        ChannelCategory.KIDS ->
          CategoryBadgeVisual(
            logoUrl = pickLogo("zarok_tv", "https://i.imgur.com/o0eevnb.png"),
            fallbackIcon = Icons.Filled.ChildCare,
            gradientColors = listOf(Color(0xFFFBBF24), Color(0xFFD97706)),
          )
        ChannelCategory.INTERNATIONAL ->
          CategoryBadgeVisual(
            logoUrl = pickLogo("al_jazeera_en", "https://i.imgur.com/K1Lg5sY.png"),
            fallbackIcon = Icons.Filled.Public,
            gradientColors = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)),
          )
      }
    }

  val iconModifier = Modifier.size((height.value * 0.72f).coerceIn(12f, 18f).dp)
  val customVector = AppIconPresets.resolveIcon(customSpec)
  val imageUrlToShow =
    when {
      packageLogoOverride != null -> packageLogoOverride
      AppIconPresets.isImageUrl(customSpec) -> customSpec
      customVector != null -> null
      category == ChannelCategory.UHD_4K || category == ChannelCategory.OSN || category == ChannelCategory.ALL -> null
      else -> visual.logoUrl
    }

  @Composable
  fun GradientIconContent(vector: ImageVector = visual.fallbackIcon) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Brush.linearGradient(visual.gradientColors)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = vector,
        contentDescription = null,
        tint = Color.White,
        modifier = iconModifier,
      )
    }
  }

  Surface(
    shape = shape,
    color =
      when {
        imageUrlToShow != null && category == ChannelCategory.KURDISH && packageLogoOverride == null && !AppIconPresets.isImageUrl(customSpec) ->
          Color(0xFF141827)
        imageUrlToShow != null -> Color.White
        category == ChannelCategory.UHD_4K -> Color(0xFF0A0B10)
        category == ChannelCategory.OSN -> Color(0xFF09090E)
        category == ChannelCategory.ALL -> Color(0xFF121426)
        else -> Color(0xFF181A2C)
      },
    border =
      BorderStroke(
        width = 0.75.dp,
        color =
          when (category) {
            ChannelCategory.UHD_4K -> Color(0xFFF59E0B).copy(alpha = 0.75f)
            ChannelCategory.OSN -> Color(0xFFE11D8C).copy(alpha = 0.75f)
            else -> Color.White.copy(alpha = 0.22f)
          },
      ),
    modifier = modifier.size(width = width, height = height).clip(shape),
  ) {
    when {
      imageUrlToShow != null -> {
        val context = LocalContext.current
        var loadFailed by remember(imageUrlToShow) { mutableStateOf(false) }
        if (loadFailed) {
          GradientIconContent()
        } else {
          val request =
            remember(imageUrlToShow, context) {
              ImageRequest.Builder(context)
                .data(imageUrlToShow)
                .size(80, 80)
                .precision(Precision.INEXACT)
                .crossfade(false)
                .build()
            }
          AsyncImage(
            model = request,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            onError = { loadFailed = true },
            modifier = Modifier.fillMaxSize().padding(if (circleShape) 3.dp else 2.dp),
          )
        }
      }
      customVector != null -> {
        GradientIconContent(vector = customVector)
      }
      category == ChannelCategory.UHD_4K -> {
        Image(
          painter = painterResource(id = R.drawable.logo_4k_uhd),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      category == ChannelCategory.OSN -> {
        Image(
          painter = painterResource(id = R.drawable.logo_osn),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      category == ChannelCategory.ALL -> {
        Image(
          painter = painterResource(id = R.drawable.z9foh_logo),
          contentDescription = null,
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize().padding(2.dp),
        )
      }
      else -> {
        GradientIconContent()
      }
    }
  }
}

@Composable
fun MoviesPackageLogoBadge(
  width: Dp = 26.dp,
  height: Dp = 18.dp,
  cornerRadius: Dp = 4.dp,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(cornerRadius)
  Surface(
    shape = shape,
    color = Color(0xFF181A2C),
    border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.22f)),
    modifier = modifier.size(width = width, height = height).clip(shape),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Brush.linearGradient(listOf(Color(0xFFE50914), Color(0xFF990F17)))),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.Movie,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size((height.value * 0.72f).coerceIn(12f, 18f).dp),
      )
    }
  }
}

@Composable
fun LivePulseDot(color: Color, sizeDp: Int = 7) {
  if (rememberIsLowRamOrTvDevice()) {
    Box(
      modifier =
        Modifier.size(sizeDp.dp)
          .clip(CircleShape)
          .background(color)
    )
    return
  }
  val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
  val alpha by
    infiniteTransition.animateFloat(
      initialValue = 1f,
      targetValue = 0.3f,
      animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
      label = "pulse_alpha",
    )
  Box(
    modifier =
      Modifier.size(sizeDp.dp)
        .alpha(alpha)
        .clip(CircleShape)
        .background(color)
  )
}

@Composable
fun LiveEqualizerBars(color: Color = ElectricCrimson) {
  if (rememberIsLowRamOrTvDevice()) {
    Row(
      verticalAlignment = Alignment.Bottom,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      modifier = Modifier.height(14.dp),
    ) {
      Box(Modifier.width(2.5.dp).height(8.dp).clip(RoundedCornerShape(2.dp)).background(color))
      Box(Modifier.width(2.5.dp).height(13.dp).clip(RoundedCornerShape(2.dp)).background(color))
      Box(Modifier.width(2.5.dp).height(6.dp).clip(RoundedCornerShape(2.dp)).background(color))
    }
    return
  }
  val transition = rememberInfiniteTransition(label = "eq")
  val h1 by transition.animateFloat(4f, 13f, infiniteRepeatable(tween(420), RepeatMode.Reverse), "b1")
  val h2 by transition.animateFloat(12f, 5f, infiniteRepeatable(tween(520), RepeatMode.Reverse), "b2")
  val h3 by transition.animateFloat(6f, 14f, infiniteRepeatable(tween(380), RepeatMode.Reverse), "b3")

  Row(
    verticalAlignment = Alignment.Bottom,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
    modifier = Modifier.height(14.dp),
  ) {
    Box(Modifier.width(2.5.dp).height(h1.dp).clip(RoundedCornerShape(2.dp)).background(color))
    Box(Modifier.width(2.5.dp).height(h2.dp).clip(RoundedCornerShape(2.dp)).background(color))
    Box(Modifier.width(2.5.dp).height(h3.dp).clip(RoundedCornerShape(2.dp)).background(color))
  }
}

@Composable
fun SpotlightChannelPager(
  channels: List<TvChannel>,
  favoriteIds: Set<String>,
  onPlayChannel: (TvChannel) -> Unit,
  onToggleFavorite: (String) -> Unit,
) {
  if (channels.isEmpty()) return
  val isLowRamOrTv = rememberIsLowRamOrTvDevice()
  val pagerState = rememberPagerState(pageCount = { channels.size })

  LaunchedEffect(pagerState, channels.size, isLowRamOrTv) {
    if (channels.size > 1) {
      while (true) {
        delay(4500L)
        if (!pagerState.isScrollInProgress && channels.size > 1) {
          val nextPage = (pagerState.currentPage + 1) % channels.size
          runCatching {
            pagerState.animateScrollToPage(
              page = nextPage,
              animationSpec = tween(durationMillis = if (isLowRamOrTv) 320 else 550),
            )
          }
        }
      }
    }
  }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    HorizontalPager(
      state = pagerState,
      beyondViewportPageCount = 1,
      contentPadding = PaddingValues(horizontal = 16.dp),
      pageSpacing = 12.dp,
      modifier = Modifier.fillMaxWidth(),
    ) { page ->
      val channel = channels[page]
      val accent = Color(channel.accentColorHex)
      val isFav = favoriteIds.contains(channel.id)

      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MidnightCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.48f)),
        modifier =
          Modifier.fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable { onPlayChannel(channel) }
            .testTag("spotlight_card_${channel.id}"),
      ) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.linearGradient(
                  colors =
                    listOf(
                      accent.copy(alpha = 0.28f),
                      MidnightCard,
                      Color(0xFF0A0E19),
                    )
                )
              )
              .padding(16.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(50.dp),
              color = Color.Black.copy(alpha = 0.45f),
              border = BorderStroke(1.dp, ElectricCrimson.copy(alpha = 0.55f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                LiveEqualizerBars(color = ElectricCrimson)
                Text(
                  text = "${stringResource(id = R.string.live_badge)} • ${channel.qualityBadge}",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextPrimary,
                )
              }
            }

            IconButton(
              onClick = { onToggleFavorite(channel.id) },
              modifier = Modifier.testTag("spotlight_fav_${channel.id}"),
            ) {
              Icon(
                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Favorite ${channel.name}",
                tint = if (isFav) ElectricCrimson else TextPrimary,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              ChannelEmblem(channel = channel, sizeDp = 60, circular = true)
              Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = channel.nameKu,
                  style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${channel.name} • ${channel.category.labelKu}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
              onClick = { onPlayChannel(channel) },
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
              modifier = Modifier.height(48.dp).testTag("spotlight_watch_${channel.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Play ${channel.name}",
                tint = TextPrimary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "پەخش",
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
              )
            }
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      repeat(channels.size) { index ->
        val active = pagerState.currentPage == index
        Box(
          modifier =
            Modifier.padding(horizontal = 3.dp)
              .height(6.dp)
              .width(if (active) 20.dp else 6.dp)
              .clip(CircleShape)
              .background(if (active) ElectricCrimson else GlassStroke)
        )
      }
    }
  }
}

@Composable
fun TvScreenPreviewTile(
  channel: TvChannel,
  isFavorite: Boolean,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accent = Color(channel.accentColorHex)

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, GlassStroke),
    modifier =
      modifier
        .width(126.dp)
        .clip(RoundedCornerShape(18.dp))
        .clickable { onClick() }
        .testTag("preview_tile_${channel.id}"),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(MidnightCardElevated.copy(alpha = 0.7f), MidnightCard)
            )
          )
    ) {
      // Top-left Quality Badge
      Surface(
        shape = RoundedCornerShape(7.dp),
        color = if (channel.qualityBadge == "FHD") TealBadgeBg else GlassFill,
        border = BorderStroke(1.dp, if (channel.qualityBadge == "FHD") EmeraldLive.copy(alpha = 0.35f) else GlassStroke),
        modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 8.dp),
      ) {
        Text(
          text = channel.qualityBadge,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
          color = if (channel.qualityBadge == "FHD") EmeraldLive else TextSecondary,
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
      }

      // Top-right Favorite Heart (keeps 48.dp touch target)
      Box(
        modifier =
          Modifier.align(Alignment.TopEnd)
            .minimumInteractiveComponentSize()
            .clickable { onToggleFavorite() }
            .padding(8.dp),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
          contentDescription = "Favorite ${channel.name}",
          tint = if (isFavorite) ElectricCrimson else TextSecondary,
          modifier = Modifier.size(18.dp),
        )
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 10.dp, start = 8.dp, end = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ChannelEmblem(
          channel = channel,
          sizeDp = 54,
          circular = true,
        )

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
          Text(
            text = channel.nameKu,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
          Text(
            text = channel.name,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
        }

        // Signature Glowing Wave Line
        GlowingChannelWave(
          color = accent,
          modifier = Modifier.fillMaxWidth().height(12.dp).padding(horizontal = 10.dp),
        )
      }
    }
  }
}

@Composable
fun GlowingChannelWave(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val midY = h * 0.55f
    val path =
      Path().apply {
        moveTo(0f, midY)
        cubicTo(
          w * 0.22f,
          midY + h * 0.28f,
          w * 0.34f,
          midY - h * 0.45f,
          w * 0.50f,
          midY - h * 0.35f,
        )
        cubicTo(
          w * 0.66f,
          midY - h * 0.25f,
          w * 0.78f,
          midY + h * 0.35f,
          w,
          midY,
        )
      }
    // Outer soft glow
    drawPath(
      path = path,
      brush =
        Brush.horizontalGradient(
          colors = listOf(Color.Transparent, color.copy(alpha = 0.35f), Color.Transparent)
        ),
      style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
    )
    // Crisp core wave
    drawPath(
      path = path,
      brush =
        Brush.horizontalGradient(
          colors = listOf(color.copy(alpha = 0.1f), color, color.copy(alpha = 0.1f))
        ),
      style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
    )
    // Subtle center highlight dot
    drawCircle(
      color = color.copy(alpha = 0.85f),
      radius = 2.dp.toPx(),
      center = Offset(w * 0.5f, midY - h * 0.32f),
    )
  }
}

@Composable
fun CompactChannelGridCard(
  indexNumber: Int,
  channel: TvChannel,
  isFavorite: Boolean,
  isPlaying: Boolean,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accent = Color(channel.accentColorHex)

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = if (isPlaying) MidnightCardElevated else MidnightCard,
    border =
      BorderStroke(
        width = if (isPlaying) 1.5.dp else 1.dp,
        color = if (isPlaying) ElectricCrimson else GlassStroke,
      ),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable { onClick() }
        .testTag("home_grid_card_${channel.id}"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.horizontalGradient(
              colors = listOf(accent.copy(alpha = 0.10f), Color.Transparent)
            )
          )
          .padding(horizontal = 10.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = indexNumber.toString().padStart(2, '0'),
          fontFamily = OutfitFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = if (isFavorite || isPlaying) ElectricCrimson else TextMuted,
        )

        ChannelEmblem(channel = channel, sizeDp = 36, circular = false)

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
          Text(
            text = channel.nameKu,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.5.sp),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = channel.name,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable { onToggleFavorite() }
              .padding(6.dp)
              .testTag("home_grid_fav_${channel.id}"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = "Favorite ${channel.name}",
            tint = if (isFavorite) ElectricCrimson else TextSecondary,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (channel.qualityBadge == "FHD") TealBadgeBg else GlassFill,
          ) {
            Text(
              text = channel.qualityBadge,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = if (channel.qualityBadge == "FHD") EmeraldLive else TextSecondary,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }

          LivePulseDot(color = ElectricCrimson, sizeDp = 5)

          Text(
            text = channel.category.labelKu,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Normal),
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Icon(
          imageVector = Icons.Filled.PlayArrow,
          contentDescription = "Play ${channel.name}",
          tint = TextSecondary,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
fun TvGuideListRow(
  indexNumber: Int,
  channel: TvChannel,
  isFavorite: Boolean,
  isPlaying: Boolean,
  health: StreamHealth,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onRemoveCustom: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val accent = Color(channel.accentColorHex)
  var rowFocused by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color =
      when {
        rowFocused -> Color(0xFF23171D)
        isPlaying -> MidnightCardElevated
        else -> MidnightCard
      },
    border =
      BorderStroke(
        width = if (rowFocused) 2.5.dp else if (isPlaying) 1.5.dp else 1.dp,
        color =
          when {
            rowFocused -> Color.White
            isPlaying -> ElectricCrimson
            else -> GlassStroke
          },
      ),
    modifier =
      modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .onFocusChanged { rowFocused = it.isFocused }
        .clickable { onClick() }
        .testTag("guide_row_${channel.id}"),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.horizontalGradient(
              colors = listOf(accent.copy(alpha = 0.14f), Color.Transparent)
            )
          )
          .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = indexNumber.toString().padStart(2, '0'),
          fontFamily = OutfitFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = if (isPlaying) ElectricCrimson else TextMuted,
          modifier = Modifier.width(24.dp),
        )

        ChannelEmblem(channel = channel, sizeDp = 46, circular = true)

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = channel.nameKu,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            when (health) {
              StreamHealth.ONLINE -> LivePulseDot(color = EmeraldLive, sizeDp = 6)
              StreamHealth.OFFLINE ->
                Box(Modifier.size(6.dp).clip(CircleShape).background(TextMuted))
              StreamHealth.CHECKING ->
                CircularProgressIndicator(modifier = Modifier.size(9.dp), strokeWidth = 1.5.dp, color = AmberGold)
              StreamHealth.UNKNOWN -> LivePulseDot(color = ElectricCrimson, sizeDp = 6)
            }
            Text(
              text = "${channel.name} • ${channel.qualityBadge}",
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
              color = TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        if (onRemoveCustom != null) {
          IconButton(onClick = onRemoveCustom) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = "Delete ${channel.name}",
              tint = TextMuted,
              modifier = Modifier.size(19.dp),
            )
          }
        }
        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier.testTag("fav_button_${channel.id}"),
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = "Favorite ${channel.name}",
            tint = if (isFavorite) ElectricCrimson else TextSecondary,
            modifier = Modifier.size(20.dp),
          )
        }
        Surface(
          shape = CircleShape,
          color = if (isPlaying) ElectricCrimson else GlassFill,
          modifier = Modifier.size(36.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.PlayArrow,
              contentDescription = "Play ${channel.name}",
              tint = TextPrimary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}
