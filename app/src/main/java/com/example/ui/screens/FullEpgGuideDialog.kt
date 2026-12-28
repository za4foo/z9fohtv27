package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.model.ChannelCategory
import com.example.model.CustomChannelPackage
import com.example.model.EpgScheduleResolver
import com.example.model.TvChannel
import com.example.model.TvProgram
import com.example.model.localizedLabel
import com.example.model.localizedTitle
import com.example.ui.components.ChannelEmblem
import com.example.ui.components.LivePulseDot
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonBroadcast
import com.example.ui.theme.CyanSport
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FullEpgGuideDialog(
  channels: List<TvChannel>,
  epgPrograms: List<TvProgram>,
  language: AppLanguage,
  builtInPackageOverrides: Map<ChannelCategory, CustomChannelPackage> = emptyMap(),
  activeChannelId: String? = null,
  isTvDevice: Boolean = false,
  onPlayChannel: (TvChannel) -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedCategory by remember { mutableStateOf(ChannelCategory.ALL) }
  var searchQuery by remember { mutableStateOf("") }
  var onlyScheduled by remember { mutableStateOf(false) }

  val programsByChannel =
    remember(epgPrograms) {
      epgPrograms
        .filter { !it.status.equals("inactive", ignoreCase = true) }
        .groupBy { it.channelId }
        .mapValues { (_, list) -> list.sortedBy { it.startTime } }
    }

  val guideCategories =
    remember(channels) {
      listOf(ChannelCategory.ALL) +
        channels.map { it.category }.distinct().filter { it != ChannelCategory.ALL && it != ChannelCategory.FAVORITES }
    }

  val filteredChannels =
    remember(channels, selectedCategory, searchQuery, onlyScheduled, programsByChannel) {
      val q = searchQuery.trim().lowercase()
      channels.filter { ch ->
        val catOk = selectedCategory == ChannelCategory.ALL || ch.category == selectedCategory
        val schedOk = !onlyScheduled || !programsByChannel[ch.id].isNullOrEmpty()
        val searchOk =
          q.isEmpty() ||
            ch.nameKu.lowercase().contains(q) ||
            ch.name.lowercase().contains(q) ||
            programsByChannel[ch.id].orEmpty().any { prog ->
              prog.titleKu.lowercase().contains(q) || prog.titleEn.lowercase().contains(q)
            }
        catOk && schedOk && searchOk
      }
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = ObsidianBackground,
      modifier = Modifier.fillMaxSize().testTag("full_epg_guide_dialog"),
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = if (isTvDevice) 24.dp else 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Header Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = CrimsonBroadcast.copy(alpha = 0.22f),
              border = BorderStroke(1.dp, CrimsonBright.copy(alpha = 0.55f)),
            ) {
              Box(modifier = Modifier.padding(10.dp)) {
                Icon(
                  imageVector = Icons.Filled.Schedule,
                  contentDescription = null,
                  tint = CrimsonBright,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Column {
              Text(
                text =
                  when (language) {
                    AppLanguage.ENGLISH -> "TV Schedule Guide • Full EPG"
                    AppLanguage.ARABIC -> "دليل البرامج التلفزيوني الكامل"
                    else -> "خشتەیا بەرنامەیێن کەناڵان • TV Guide"
                  },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text =
                  when (language) {
                    AppLanguage.ENGLISH -> "${filteredChannels.size} channels • ${epgPrograms.size} scheduled shows"
                    AppLanguage.ARABIC -> "${filteredChannels.size} قناة • ${epgPrograms.size} برنامج مجدول"
                    else -> "${filteredChannels.size} کەناڵ • ${epgPrograms.size} بەرنامە"
                  },
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
              )
            }
          }

          var closeFocused by remember { mutableStateOf(false) }
          IconButton(
            onClick = onDismiss,
            modifier =
              Modifier
                .onFocusChanged { closeFocused = it.isFocused }
                .then(if (closeFocused) Modifier.border(2.dp, Color.White, CircleShape) else Modifier)
                .testTag("epg_guide_close_btn"),
          ) {
            Icon(Icons.Filled.Close, contentDescription = "Close TV Guide", tint = Color.White)
          }
        }

        // Search + Scheduled Toggle Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = ObsidianSurfaceElevated,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.weight(1f).height(46.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Filled.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
              Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (searchQuery.isEmpty()) {
                  Text(
                    text =
                      when (language) {
                        AppLanguage.ENGLISH -> "Search channels or programs..."
                        AppLanguage.ARABIC -> "ابحث في القنوات أو البرامج..."
                        else -> "لێگەڕیانا کەناڵان یان بەرنامەیان..."
                      },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 1,
                  )
                }
                BasicTextField(
                  value = searchQuery,
                  onValueChange = { searchQuery = it },
                  singleLine = true,
                  textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                  cursorBrush = SolidColor(CyanSport),
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }

          var schedFocused by remember { mutableStateOf(false) }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (onlyScheduled) CyanSport.copy(alpha = 0.24f) else ObsidianSurfaceElevated,
            border = BorderStroke(if (schedFocused) 2.dp else 1.dp, if (schedFocused) Color.White else if (onlyScheduled) CyanSport else BorderSubtle),
            modifier =
              Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .onFocusChanged { schedFocused = it.isFocused }
                .clickable { onlyScheduled = !onlyScheduled },
          ) {
            Box(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text =
                  when (language) {
                    AppLanguage.ENGLISH -> "With EPG Only"
                    AppLanguage.ARABIC -> "بجدول فقط"
                    else -> "خشتە هەبن ب تنێ"
                  },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (onlyScheduled || schedFocused) Color.White else TextSecondary,
              )
            }
          }
        }

        // Category Filter Row
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
        ) {
          items(guideCategories, key = { "epg_cat_${it.name}" }) { cat ->
            val selected = cat == selectedCategory
            var catFocused by remember { mutableStateOf(false) }
            Surface(
              shape = RoundedCornerShape(50.dp),
              color =
                when {
                  catFocused -> CrimsonBright
                  selected -> CrimsonBroadcast.copy(alpha = 0.36f)
                  else -> ObsidianSurfaceElevated
                },
              border =
                BorderStroke(
                  width = if (catFocused) 2.dp else 1.dp,
                  color =
                    when {
                      catFocused -> Color.White
                      selected -> CrimsonBright
                      else -> BorderSubtle
                    },
                ),
              modifier =
                Modifier
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(50.dp))
                  .onFocusChanged { catFocused = it.isFocused }
                  .clickable { selectedCategory = cat },
            ) {
              Box(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = cat.localizedLabel(language, builtInPackageOverrides),
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = if (selected || catFocused) Color.White else TextSecondary,
                )
              }
            }
          }
        }

        // Timeline Channel Rows
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(bottom = 16.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(filteredChannels, key = { "epg_row_${it.id}" }) { ch ->
            val chPrograms = programsByChannel[ch.id].orEmpty()
            val resolvedNowNext = remember(ch.id, chPrograms) {
              EpgScheduleResolver.resolveForChannel(ch.id, chPrograms)
            }
            val isActive = ch.id == activeChannelId
            var rowFocused by remember { mutableStateOf(false) }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isActive) Color(0xFF1E131A) else ObsidianSurface,
              border =
                BorderStroke(
                  width = if (rowFocused) 2.dp else 1.dp,
                  color =
                    when {
                      rowFocused -> Color.White
                      isActive -> CrimsonBright
                      else -> BorderSubtle
                    },
                ),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .onFocusChanged { rowFocused = it.isFocused }
                  .clickable {
                    onPlayChannel(ch)
                    onDismiss()
                  },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                // Left Channel Column
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.width(if (isTvDevice) 200.dp else 138.dp),
                ) {
                  ChannelEmblem(channel = ch, sizeDp = 40)
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = ch.nameKu.ifBlank { ch.name },
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = TextPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                      LivePulseDot(color = EmeraldLive, sizeDp = 6)
                      Text(
                        text = ch.qualityBadge.ifBlank { "LIVE" },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                      )
                    }
                  }
                }

                // Horizontal EPG Timeline Slots
                Row(
                  modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  if (chPrograms.isEmpty()) {
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = ObsidianSurfaceElevated,
                      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                      modifier = Modifier.widthIn(min = 210.dp),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.PlayArrow,
                          contentDescription = null,
                          tint = CrimsonBright,
                          modifier = Modifier.size(16.dp),
                        )
                        Column {
                          Text(
                            text =
                              when (language) {
                                AppLanguage.ENGLISH -> "24/7 Live Broadcast"
                                AppLanguage.ARABIC -> "بث مباشر على مدار الساعة"
                                else -> "پەخشا ڕاستەوخۆ یا بەردەوام"
                              },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                          )
                          Text(
                            text = ch.tagline.ifBlank { ch.category.localizedLabel(language) },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                      }
                    }
                  } else {
                    chPrograms.forEach { prog ->
                      val isNow = resolvedNowNext.now?.id == prog.id || prog.isLive
                      Surface(
                        shape = RoundedCornerShape(10.dp),
                        color =
                          if (isNow) EmeraldLive.copy(alpha = 0.16f)
                          else ObsidianSurfaceElevated,
                        border =
                          BorderStroke(
                            1.dp,
                            if (isNow) EmeraldLive.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.1f),
                          ),
                        modifier = Modifier.widthIn(min = 185.dp, max = 260.dp),
                      ) {
                        Column(
                          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                          verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                          Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                          ) {
                            if (isNow) {
                              Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = EmeraldLive,
                              ) {
                                Text(
                                  text = "LIVE",
                                  style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                  ),
                                  color = Color.Black,
                                  modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                              }
                            }
                            Text(
                              text = "${prog.startTime} - ${prog.endTime}",
                              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                              color = if (isNow) EmeraldLive else CyanSport,
                            )
                          }
                          Text(
                            text = prog.localizedTitle(language),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                          if (prog.category.isNotBlank()) {
                            Text(
                              text = prog.category,
                              style = MaterialTheme.typography.labelSmall,
                              color = TextMuted,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis,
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
        }
      }
    }
  }
}
