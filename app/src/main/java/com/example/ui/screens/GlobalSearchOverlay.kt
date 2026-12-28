package com.example.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.TvChannel
import com.example.model.localizedLabel
import com.example.model.VodItem
import com.example.model.VodType
import com.example.ui.components.ChannelEmblem
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanSport
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class GlobalSearchScope {
  ALL,
  CHANNELS,
  MOVIES,
}

@Composable
fun GlobalSearchOverlay(
  query: String,
  scope: GlobalSearchScope,
  language: AppLanguage,
  allChannels: List<TvChannel>,
  recentChannels: List<TvChannel>,
  vodItems: List<VodItem>,
  favoriteIds: Set<String>,
  onQueryChange: (String) -> Unit,
  onScopeChange: (GlobalSearchScope) -> Unit,
  onPlayChannel: (TvChannel) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onPlayVod: (VodItem) -> Unit,
  onClose: () -> Unit,
) {
  val isDark = LocalIsDarkTheme.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val searchFocusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) {
    runCatching { searchFocusRequester.requestFocus() }
  }

  val resolvedVod = vodItems
  var debouncedQuery by remember { mutableStateOf(query) }
  LaunchedEffect(query) {
    if (query.isBlank()) {
      debouncedQuery = ""
    } else {
      kotlinx.coroutines.delay(110L)
      debouncedQuery = query
    }
  }
  val trimmed = debouncedQuery.trim()
  val qLower = trimmed.lowercase()

  val matchedChannels =
    remember(allChannels, recentChannels, qLower) {
      if (qLower.isEmpty()) {
        (recentChannels + allChannels).distinctBy { it.id }.take(10)
      } else {
        allChannels.filter { ch ->
          ch.name.lowercase().contains(qLower) ||
            ch.nameKu.lowercase().contains(qLower) ||
            ch.tagline.lowercase().contains(qLower) ||
            ch.category.labelKu.lowercase().contains(qLower) ||
            ch.category.labelEn.lowercase().contains(qLower)
        }
      }
    }

  val matchedVod =
    remember(resolvedVod, qLower, language) {
      if (qLower.isEmpty()) {
        resolvedVod.take(10)
      } else {
        resolvedVod.filter { vod ->
          vod.title.lowercase().contains(qLower) ||
            vod.titleKu.lowercase().contains(qLower) ||
            vod.genre.lowercase().contains(qLower) ||
            vod.year.lowercase().contains(qLower) ||
            vod.mediaType.localizedLabel(language).lowercase().contains(qLower)
        }
      }
    }

  val shownChannels =
    if (scope == GlobalSearchScope.MOVIES) emptyList() else matchedChannels
  val shownVod =
    if (scope == GlobalSearchScope.CHANNELS) emptyList() else matchedVod

  val placeholderText =
    when (language) {
      AppLanguage.BADINI -> "ناڤێ کەناڵی یان فلمان بنڤیسە..."
      AppLanguage.SORANI -> "ناوی کەناڵ یان فیلم بنووسە..."
      AppLanguage.ARABIC -> "ابحث عن قناة أو فيلم أو مسلسل..."
      AppLanguage.ENGLISH -> "Search channels, movies or series..."
    }
  val titleChannelsSection =
    when (language) {
      AppLanguage.BADINI -> if (qLower.isEmpty()) "کەناڵێن هەلبژارتی" else "کەناڵێن پەخشێ ڕاستەوخۆ (${matchedChannels.size})"
      AppLanguage.SORANI -> if (qLower.isEmpty()) "کەناڵە هەڵبژێردراوەکان" else "کەناڵەکان (${matchedChannels.size})"
      AppLanguage.ARABIC -> if (qLower.isEmpty()) "قنوات مقترحة" else "القنوات المباشرة (${matchedChannels.size})"
      AppLanguage.ENGLISH -> if (qLower.isEmpty()) "Suggested Live Channels" else "Live TV Channels (${matchedChannels.size})"
    }
  val titleVodSection =
    when (language) {
      AppLanguage.BADINI -> if (qLower.isEmpty()) "فلم و زنجیرە" else "فلم و زنجیرە (${matchedVod.size})"
      AppLanguage.SORANI -> if (qLower.isEmpty()) "فیلم و زنجیرە" else "فیلم و زنجیرە (${matchedVod.size})"
      AppLanguage.ARABIC -> if (qLower.isEmpty()) "الأفلام والمسلسلات" else "الأفلام والمسلسلات (${matchedVod.size})"
      AppLanguage.ENGLISH -> if (qLower.isEmpty()) "Popular Movies & Series" else "Movies & Series (${matchedVod.size})"
    }

  val bgBrush =
    if (isDark) {
      Brush.verticalGradient(listOf(Color(0xFF140D22), MidnightBg, MidnightBg))
    } else {
      Brush.verticalGradient(
        listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background)
      )
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(bgBrush)
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding()
        .testTag("global_search_overlay"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 860.dp)
          .align(Alignment.TopCenter),
    ) {
      // Top Search Header Bar
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(
          onClick = {
            keyboardController?.hide()
            onClose()
          },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("global_search_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(24.dp),
          )
        }

        OutlinedTextField(
          value = query,
          onValueChange = onQueryChange,
          placeholder = {
            Text(
              text = placeholderText,
              style = MaterialTheme.typography.bodyMedium,
              color = TextMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              tint = CyanSport,
              modifier = Modifier.size(22.dp),
            )
          },
          trailingIcon = {
            if (query.isNotEmpty()) {
              IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("global_search_clear_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = "Clear search",
                  tint = TextSecondary,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
          keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
          shape = RoundedCornerShape(16.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MidnightCard,
              unfocusedContainerColor = MidnightSurface,
              focusedBorderColor = CyanSport,
              unfocusedBorderColor = NeonPurple.copy(alpha = 0.55f),
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
              cursorColor = CyanSport,
            ),
          modifier =
            Modifier.weight(1f)
              .focusRequester(searchFocusRequester)
              .testTag("global_search_input"),
        )
      }

      // Filter Scope Chips (All / Channels / Movies & Series)
      val scopeTabs =
        remember(language, matchedChannels.size, matchedVod.size, qLower) {
          val chSuffix = if (qLower.isNotEmpty()) " (${matchedChannels.size})" else ""
          val vodSuffix = if (qLower.isNotEmpty()) " (${matchedVod.size})" else ""
          val allSuffix = if (qLower.isNotEmpty()) " (${matchedChannels.size + matchedVod.size})" else ""
          listOf(
            GlobalSearchScope.ALL to (
              when (language) {
                AppLanguage.BADINI -> "هەمی$allSuffix"
                AppLanguage.SORANI -> "هەموو$allSuffix"
                AppLanguage.ARABIC -> "الكل$allSuffix"
                AppLanguage.ENGLISH -> "All$allSuffix"
              }
            ),
            GlobalSearchScope.CHANNELS to (
              when (language) {
                AppLanguage.BADINI -> "کەناڵ$chSuffix"
                AppLanguage.SORANI -> "کەناڵەکان$chSuffix"
                AppLanguage.ARABIC -> "القنوات$chSuffix"
                AppLanguage.ENGLISH -> "Live TV$chSuffix"
              }
            ),
            GlobalSearchScope.MOVIES to (
              when (language) {
                AppLanguage.BADINI -> "فلم و زنجیرە$vodSuffix"
                AppLanguage.SORANI -> "فیلم و زنجیرە$vodSuffix"
                AppLanguage.ARABIC -> "الأفلام$vodSuffix"
                AppLanguage.ENGLISH -> "Movies$vodSuffix"
              }
            ),
          )
        }

      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(items = scopeTabs, key = { it.first.name }, contentType = { "search_scope_chip" }) { (tabScope, label) ->
          val selected = scope == tabScope
          var focused by remember { mutableStateOf(false) }
          Surface(
            shape = RoundedCornerShape(50.dp),
            color =
              when {
                focused -> NeonPurple
                selected -> NeonPurple.copy(alpha = 0.92f)
                else -> MidnightCard
              },
            border =
              BorderStroke(
                width = if (focused) 2.dp else 1.dp,
                color =
                  when {
                    focused -> CyanSport
                    selected -> NeonPurple
                    else -> GlassStroke
                  },
              ),
            modifier =
              Modifier.height(48.dp)
                .clip(RoundedCornerShape(50.dp))
                .onFocusChanged { focused = it.isFocused }
                .clickable { onScopeChange(tabScope) }
                .testTag("global_search_scope_${tabScope.name.lowercase()}"),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 16.dp),
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                  fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected || focused) Color.White else TextSecondary,
                maxLines = 1,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Results List
      if (shownChannels.isEmpty() && shownVod.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize().padding(28.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.SearchOff,
              contentDescription = null,
              tint = CyanSport.copy(alpha = 0.75f),
              modifier = Modifier.size(54.dp),
            )
            Text(
              text =
                when (language) {
                  AppLanguage.BADINI -> "چ کەناڵ یان فلم ب ناڤێ \"$trimmed\" نەهاتنە دیتن"
                  AppLanguage.SORANI -> "هیچ کەناڵ یان فیلمێک بە ناوی \"$trimmed\" نەدۆزرایەوە"
                  AppLanguage.ARABIC -> "لم يتم العثور على قنوات أو أفلام باسم \"$trimmed\""
                  AppLanguage.ENGLISH -> "No channels or movies found for \"$trimmed\""
                },
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              textAlign = TextAlign.Center,
            )
            Text(
              text =
                when (language) {
                  AppLanguage.BADINI -> "ناڤەکێ دی یان پیتەکا کورتتر تاقی بکە"
                  AppLanguage.SORANI -> "ناوێکی تر یان کورتتر تاقی بکەرەوە"
                  AppLanguage.ARABIC -> "جرّب اسماً آخر أو كلمة بحث أقصر"
                  AppLanguage.ENGLISH -> "Try another channel, movie, or genre keyword"
                },
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
              textAlign = TextAlign.Center,
            )
          }
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          if (shownChannels.isNotEmpty()) {
            item(key = "search_channels_header", contentType = "search_header") {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.LiveTv,
                  contentDescription = null,
                  tint = EmeraldLive,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = titleChannelsSection,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onBackground,
                )
              }
            }

            items(
              items = shownChannels,
              key = { "ch_${it.id}" },
              contentType = { "search_channel_row" },
            ) { channel ->
              SearchChannelResultRow(
                channel = channel,
                language = language,
                isFavorite = favoriteIds.contains(channel.id),
                onPlay = {
                  keyboardController?.hide()
                  onPlayChannel(channel)
                },
                onToggleFavorite = { onToggleFavorite(channel.id) },
              )
            }
          }

          if (shownVod.isNotEmpty()) {
            item(key = "search_vod_header", contentType = "search_header") {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = if (shownChannels.isNotEmpty()) 10.dp else 4.dp, bottom = 2.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Movie,
                  contentDescription = null,
                  tint = NeonPurple,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = titleVodSection,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onBackground,
                )
              }
            }

            items(
              items = shownVod,
              key = { "vod_${it.id}" },
              contentType = { "search_vod_row" },
            ) { vod ->
              SearchVodResultRow(
                item = vod,
                language = language,
                onPlay = {
                  keyboardController?.hide()
                  onPlayVod(vod)
                },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SearchChannelResultRow(
  channel: TvChannel,
  language: AppLanguage,
  isFavorite: Boolean,
  onPlay: () -> Unit,
  onToggleFavorite: () -> Unit,
) {
  var isFocused by remember { mutableStateOf(false) }
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isFocused) Color(0xFF1A253A) else MidnightCard,
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color = if (isFocused) CyanSport else GlassStroke,
      ),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .onFocusChanged { isFocused = it.isFocused }
        .clickable(onClick = onPlay)
        .testTag("search_channel_${channel.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      ChannelEmblem(channel = channel, sizeDp = 48, circular = true)

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = channel.nameKu.ifBlank { channel.name },
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = channel.category.localizedLabel(language),
            style = MaterialTheme.typography.labelSmall,
            color = CyanSport,
            maxLines = 1,
          )
          Text(
            text = "• ${channel.qualityBadge}",
            style = MaterialTheme.typography.labelSmall,
            color = if (channel.qualityBadge.contains("4K") || channel.qualityBadge == "FHD") AmberGold else TextSecondary,
            maxLines = 1,
          )
        }
      }

      IconButton(
        onClick = onToggleFavorite,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
          contentDescription = "Favorite ${channel.name}",
          tint = if (isFavorite) ElectricCrimson else TextSecondary,
          modifier = Modifier.size(20.dp),
        )
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = NeonPurple.copy(alpha = 0.22f),
      ) {
        Icon(
          imageVector = Icons.Filled.PlayArrow,
          contentDescription = "Play ${channel.name}",
          tint = Color.White,
          modifier = Modifier.padding(8.dp).size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun SearchVodResultRow(
  item: VodItem,
  language: AppLanguage,
  onPlay: () -> Unit,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = Color(item.accentColorHex)

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isFocused) Color(0xFF1A253A) else MidnightCard,
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color = if (isFocused) CyanSport else GlassStroke,
      ),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .onFocusChanged { isFocused = it.isFocused }
        .clickable(onClick = onPlay)
        .testTag("search_vod_${item.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.2f),
        modifier = Modifier.size(width = 50.dp, height = 68.dp),
      ) {
        VodPosterArtwork(item = item, accent = accent, modifier = Modifier.fillMaxSize())
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = item.localizedTitle(language),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (item.mediaType == VodType.SERIES) CyanSport.copy(alpha = 0.16f) else NeonPurple.copy(alpha = 0.18f),
          ) {
            Text(
              text = item.mediaType.localizedLabel(language),
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = if (item.mediaType == VodType.SERIES) CyanSport else Color(0xFFD0BCFF),
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
          if (item.year.isNotBlank()) {
            Text(
              text = item.year,
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          }
          if (item.rating > 0.0) {
            Icon(
              imageVector = Icons.Filled.Star,
              contentDescription = null,
              tint = AmberGold,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = item.rating.toInt().toString(),
              style = MaterialTheme.typography.labelSmall,
              color = AmberGold,
            )
          }
        }
        if (item.genre.isNotBlank()) {
          Text(
            text = item.genre,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = ElectricCrimson.copy(alpha = 0.85f),
      ) {
        Icon(
          imageVector = Icons.Filled.PlayArrow,
          contentDescription = "Watch ${item.title}",
          tint = Color.White,
          modifier = Modifier.padding(8.dp).size(18.dp),
        )
      }
    }
  }
}
