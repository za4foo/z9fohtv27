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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.data.VodCastMember
import com.example.data.VodEpisodeInfo
import com.example.model.AppLanguage
import com.example.model.StreamServerOption
import com.example.model.VodItem
import com.example.model.VodWatchProgress
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
internal fun VodSectionHeader(
  title: String,
  horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
  showAccentBar: Boolean = true,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(horizontal = horizontalPadding),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    if (showAccentBar) {
      Box(
        modifier =
          Modifier
            .width(3.5.dp)
            .height(18.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(ElectricCrimson),
      )
    }
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
      ),
      color = TextPrimary,
    )
  }
}

@Composable
internal fun VodCastSection(
  title: String,
  cast: List<VodCastMember>,
  horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
  avatarSize: androidx.compose.ui.unit.Dp = 68.dp,
  showAccentBar: Boolean = true,
) {
  if (cast.isEmpty()) return
  val context = LocalContext.current
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    VodSectionHeader(
      title = title,
      horizontalPadding = horizontalPadding,
      showAccentBar = showAccentBar,
    )
    LazyRow(
      contentPadding = PaddingValues(horizontal = horizontalPadding),
      horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      items(items = cast, key = { "${it.name}:${it.character}" }, contentType = { "cast_item" }) { member ->
        var focused by remember { mutableStateOf(false) }
        Column(
          modifier =
            Modifier
              .width(avatarSize + 18.dp)
              .clip(RoundedCornerShape(12.dp))
              .onFocusChanged { focused = it.isFocused }
              .clickable { }
              .padding(vertical = 4.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(Color(0xFF1A1C26))
                .border(
                  width = if (focused) 2.5.dp else 1.dp,
                  color = if (focused) Color.White else Color.White.copy(alpha = 0.22f),
                  shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
          ) {
            if (!member.photoUrl.isNullOrBlank()) {
              val req =
                remember(member.photoUrl, context) {
                  ImageRequest.Builder(context)
                    .data(member.photoUrl)
                    .size(200, 200)
                    .precision(Precision.INEXACT)
                    .crossfade(false)
                    .build()
                }
              AsyncImage(
                model = req,
                contentDescription = member.name,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
              )
            } else {
              Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = member.name,
                tint = TextSecondary,
                modifier = Modifier.size(avatarSize * 0.42f),
              )
            }
          }
          Text(
            text = member.name,
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
            ),
            color = if (focused) Color.White else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
          if (member.character.isNotBlank()) {
            Text(
              text = member.character,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
              color = TextSecondary,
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

@Composable
internal fun VodEpisodesStrip(
  vodId: String,
  episodes: List<VodEpisodeInfo>,
  selectedSeason: Int,
  selectedEpisode: Int,
  fallbackBackdropUrl: String?,
  language: AppLanguage,
  watchProgressMap: Map<String, VodWatchProgress> = emptyMap(),
  onSelectEpisode: (VodEpisodeInfo) -> Unit,
) {
  if (episodes.isEmpty()) return
  val context = LocalContext.current
  val cardShape = remember { RoundedCornerShape(12.dp) }
  val seasonEpisodes =
    remember(episodes, selectedSeason) {
      episodes.filter { it.season == selectedSeason }.sortedBy { it.episode }
    }
  if (seasonEpisodes.isEmpty()) return

  LazyRow(
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier.testTag("vod_details_episodes_row"),
  ) {
    items(
      items = seasonEpisodes,
      key = { "${it.season}_${it.episode}" },
      contentType = { "episode_thumb_card" },
    ) { ep ->
      val isSelected = ep.season == selectedSeason && ep.episode == selectedEpisode
      var isFocused by remember { mutableStateOf(false) }
      val thumbUrl = ep.imageUrl ?: fallbackBackdropUrl
      val hasCustomTitle =
        ep.title.isNotBlank() &&
          !ep.title.equals("Ep ${ep.episode}", ignoreCase = true) &&
          !ep.title.equals("Episode ${ep.episode}", ignoreCase = true)

      Box(
        modifier =
          Modifier
            .width(164.dp)
            .height(102.dp)
            .clip(cardShape)
            .background(Color(0xFF14151E))
            .border(
              width = if (isFocused) 2.2.dp else if (isSelected) 1.8.dp else 1.dp,
              color =
                when {
                  isFocused -> Color.White
                  isSelected -> ElectricCrimson
                  else -> Color.White.copy(alpha = 0.14f)
                },
              shape = cardShape,
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable { onSelectEpisode(ep) }
            .testTag("vod_episode_card_${ep.season}_${ep.episode}"),
      ) {
        if (!thumbUrl.isNullOrBlank()) {
          val req =
            remember(thumbUrl, context) {
              ImageRequest.Builder(context)
                .data(thumbUrl)
                .size(320, 200)
                .precision(Precision.INEXACT)
                .crossfade(false)
                .build()
            }
          AsyncImage(
            model = req,
            contentDescription = "Ep ${ep.episode}",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.Theaters,
              contentDescription = null,
              tint = TextSecondary.copy(alpha = 0.4f),
              modifier = Modifier.size(28.dp),
            )
          }
        }

        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color(0x22000000), Color(0x44000000), Color(0xDE0B0B0F)),
                ),
              ),
        )

        if (isSelected) {
          Surface(
            shape = CircleShape,
            color = Color(0xBB000000),
            modifier = Modifier.align(Alignment.TopEnd).padding(7.dp).size(24.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.GraphicEq,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }

        Column(
          modifier =
            Modifier
              .align(Alignment.BottomStart)
              .fillMaxWidth()
              .padding(horizontal = 9.dp, vertical = 7.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = ElectricCrimson,
              modifier = Modifier.size(18.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.PlayArrow,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(12.dp),
                )
              }
            }
            Text(
              text =
                when (language) {
                  AppLanguage.ARABIC -> "ح ${ep.episode}"
                  AppLanguage.SORANI, AppLanguage.BADINI -> "حەڵقە ${ep.episode}"
                  AppLanguage.ENGLISH -> "Ep ${ep.episode}"
                },
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
              ),
              color = Color.White,
            )
          }
          if (hasCustomTitle) {
            Text(
              text = ep.title,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
              color = Color.White.copy(alpha = 0.78f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        val epKey = VodWatchProgress.episodeStorageKey(vodId, ep.season, ep.episode)
        val epProgress = watchProgressMap[epKey]
        if (epProgress != null && epProgress.progressFraction > 0.02f) {
          Box(
            modifier =
              Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(3.5.dp)
                .background(Color.White.copy(alpha = 0.22f)),
          ) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth(epProgress.progressFraction)
                  .height(3.5.dp)
                  .background(ElectricCrimson),
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun VodPosterCarouselSection(
  title: String,
  items: List<VodItem>,
  language: AppLanguage,
  sectionTag: String,
  onSelectVod: (VodItem) -> Unit,
) {
  if (items.isEmpty()) return
  val context = LocalContext.current
  val cardShape = remember { RoundedCornerShape(12.dp) }
  val badgeShape = remember { RoundedCornerShape(6.dp) }

  Column(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier.testTag(sectionTag),
  ) {
    VodSectionHeader(title = title)
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(items = items, key = { it.id }, contentType = { "detail_related_card" }) { vod ->
        var focused by remember { mutableStateOf(false) }
        val posterUrl = vod.posterUrl ?: vod.backdropUrl
        val vodTitle = remember(vod.id, language) { vod.localizedTitle(language) }
        val ratingLabel = remember(vod.rating) { String.format(Locale.US, "%.1f", vod.rating) }

        Column(
          modifier =
            Modifier
              .width(126.dp)
              .clip(cardShape)
              .background(Color(0xFF12131A))
              .border(
                width = if (focused) 2.dp else 0.75.dp,
                color = if (focused) Color.White else Color.White.copy(alpha = 0.08f),
                shape = cardShape,
              )
              .onFocusChanged { focused = it.isFocused }
              .clickable { onSelectVod(vod) }
              .testTag("${sectionTag}_item_${vod.id}"),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .background(Color(0xFF171822)),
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
                contentDescription = vodTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            } else {
              Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.Theaters,
                  contentDescription = vodTitle,
                  tint = TextSecondary.copy(alpha = 0.4f),
                  modifier = Modifier.size(28.dp),
                )
              }
            }
            Row(
              modifier =
                Modifier
                  .align(Alignment.TopEnd)
                  .padding(5.dp)
                  .clip(badgeShape)
                  .background(Color(0xCC0C0D12))
                  .padding(horizontal = 5.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = AmberGold,
                modifier = Modifier.size(10.dp),
              )
              Text(
                text = ratingLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.sp,
                ),
                color = Color.White,
              )
            }
          }
          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = vodTitle,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 14.sp,
              ),
              color = TextPrimary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun VodResourcesDialog(
  servers: List<StreamServerOption>,
  selectedServerId: String,
  language: AppLanguage,
  onSelectServer: (StreamServerOption) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF14151E),
    title = {
      Text(
        text =
          when (language) {
            AppLanguage.ARABIC -> "السيرفرات والمصادر"
            AppLanguage.SORANI -> "سێرڤەر و سەرچاوەکان"
            AppLanguage.BADINI -> "سێرڤەر و ژێدەر"
            AppLanguage.ENGLISH -> "Resources & Servers"
          },
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = Color.White,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (servers.isEmpty()) {
          Text(
            text =
              when (language) {
                AppLanguage.ARABIC -> "لا توجد سيرفرات متاحة حالياً لهذا المحتوى."
                AppLanguage.SORANI -> "لە ئێستادا هیچ سێرڤەرێک بۆ ئەم بەرهەمە بەردەست نییە."
                AppLanguage.BADINI -> "نوکە چو سێرڤەر بۆ ڤی بەرهەمی بەردەست نینن."
                AppLanguage.ENGLISH -> "No playable servers are currently available."
              },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
        servers.forEachIndexed { idx, server ->
          val isSelected = server.id == selectedServerId
          Surface(
            onClick = { onSelectServer(server) },
            shape = RoundedCornerShape(10.dp),
            color = if (isSelected) Color(0x28E50914) else Color(0xFF1C1E28),
            border =
              BorderStroke(
                1.dp,
                if (isSelected) ElectricCrimson else Color.White.copy(alpha = 0.08f),
              ),
            modifier = Modifier.fillMaxWidth().testTag("vod_resource_option_$idx"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = server.name.ifBlank { "Server ${idx + 1}" },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Icon(
                imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = if (isSelected) ElectricCrimson else Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(
          text =
            when (language) {
              AppLanguage.ENGLISH -> "Close"
              AppLanguage.ARABIC -> "إغلاق"
              else -> "گرتن"
            },
          color = ElectricCrimson,
          fontWeight = FontWeight.Bold,
        )
      }
    },
  )
}
