package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StreamServerOption
import com.example.player.StreamAudioTrackInfo
import com.example.player.StreamQualityTier
import com.example.player.StreamVideoTrackInfo
import kotlinx.coroutines.delay

enum class PlayerSettingsPage {
  ROOT,
  SERVER,
  QUALITY,
  AUDIO,
}

private val GlassCardSurface = Color(0xD6263038)
private val GlassCardBorder = Color(0x38FFFFFF)
private val GlassTileUnfocused = Color(0x3A586772)
private val GlassTileBorder = Color(0x42FFFFFF)
private val GlassRowUnfocused = Color(0x304A5861)
private val GlassCrimsonActive = Color(0xFFE11D38)
private val GlassCrimsonSubtle = Color(0x7AB0122A)

@Composable
internal fun PlayerSettingsGlassCard(
  activePage: PlayerSettingsPage,
  onNavigatePage: (PlayerSettingsPage) -> Unit,
  onDismiss: () -> Unit,
  onUserActivity: () -> Unit,
  isTvDevice: Boolean,
  servers: List<StreamServerOption>,
  selectedServerId: String,
  onSelectServer: (StreamServerOption) -> Unit,
  qualityLabel: String,
  selectedQualityTier: StreamQualityTier,
  videoTracks: List<StreamVideoTrackInfo>,
  onSelectQualityTier: (StreamQualityTier) -> Unit,
  audioTracks: List<StreamAudioTrackInfo>,
  preferSoftwareAudio: Boolean,
  onSelectAudioTrack: (StreamAudioTrackInfo) -> Unit,
  onResetAutoAudio: () -> Unit,
  onToggleSoftwareAudio: (Boolean) -> Unit,
  hdrEnabled: Boolean,
  onToggleHdr: () -> Unit,
  // Optional compact utilities for phone / quick actions (kept hidden on TV root to match video exactly)
  isPlaying: Boolean? = null,
  onTogglePlayPause: (() -> Unit)? = null,
  onCycleAspect: (() -> Unit)? = null,
  aspectLabel: String? = null,
  isFullscreen: Boolean? = null,
  onToggleFullscreen: (() -> Unit)? = null,
  onOpenChannelList: (() -> Unit)? = null,
  onLockScreen: (() -> Unit)? = null,
  preferSoftwareVideo: Boolean? = null,
  onToggleSoftwareVideo: (() -> Unit)? = null,
  sleepTimerRemainingSec: Int? = null,
  onOpenSleepTimer: (() -> Unit)? = null,
  isMultiView: Boolean = false,
  onToggleMultiView: (() -> Unit)? = null,
  onEnterPip: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val firstTileFocus = remember { FocusRequester() }
  val firstRowFocus = remember { FocusRequester() }
  val backBtnFocus = remember { FocusRequester() }

  LaunchedEffect(activePage) {
    delay(60L)
    if (activePage == PlayerSettingsPage.ROOT) {
      runCatching { firstTileFocus.requestFocus() }
    } else {
      val focusedRow = runCatching { firstRowFocus.requestFocus() }.isSuccess
      if (!focusedRow) runCatching { backBtnFocus.requestFocus() }
    }
  }

  BoxWithConstraints(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .fillMaxSize()
        .onPreviewKeyEvent { event ->
          if (event.type == KeyEventType.KeyDown) {
            onUserActivity()
            if (event.key == Key.Back) {
              if (activePage != PlayerSettingsPage.ROOT) {
                onNavigatePage(PlayerSettingsPage.ROOT)
              } else {
                onDismiss()
              }
              return@onPreviewKeyEvent true
            }
          }
          false
        }
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        )
        .testTag("player_settings_glass_backdrop"),
  ) {
    val isCompactHeight = maxHeight < 290.dp
    Surface(
      shape = RoundedCornerShape(if (isTvDevice) 24.dp else 18.dp),
      color = GlassCardSurface,
      border = BorderStroke(1.dp, GlassCardBorder),
      shadowElevation = 24.dp,
      modifier =
        Modifier
          .padding(
            horizontal = if (isTvDevice) 32.dp else if (isCompactHeight) 10.dp else 16.dp,
            vertical = if (isCompactHeight) 6.dp else 16.dp,
          )
          .widthIn(min = if (isTvDevice) 470.dp else 280.dp, max = if (isTvDevice) 580.dp else 440.dp)
          .fillMaxWidth()
          .focusGroup()
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { onUserActivity() },
          )
          .testTag("player_settings_glass_card"),
    ) {
      AnimatedContent(
        targetState = activePage,
        transitionSpec = {
          fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(120))
        },
        label = "playerSettingsPage",
      ) { page ->
        when (page) {
          PlayerSettingsPage.ROOT -> {
            Column(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .padding(
                    horizontal = if (isTvDevice) 24.dp else if (isCompactHeight) 10.dp else 16.dp,
                    vertical = if (isTvDevice) 20.dp else if (isCompactHeight) 10.dp else 16.dp,
                  ),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(if (isTvDevice) 18.dp else if (isCompactHeight) 8.dp else 14.dp),
            ) {
              // Header: crimson sliders icon + white "Settings"
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Tune,
                  contentDescription = null,
                  tint = GlassCrimsonActive,
                  modifier = Modifier.size(if (isTvDevice) 20.dp else 16.dp),
                )
                Text(
                  text = "Settings",
                  style =
                    MaterialTheme.typography.titleMedium.copy(
                      fontSize = if (isTvDevice) 18.sp else if (isCompactHeight) 14.sp else 16.sp,
                      fontWeight = FontWeight.Bold,
                    ),
                  color = Color.White,
                )
              }

              // Exact 4-tile horizontal row: Server • Quality • Audio Source • HDR
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (isTvDevice) 14.dp else if (isCompactHeight) 6.dp else 9.dp),
              ) {
                SettingsGlassTile(
                  label = "Server",
                  icon = Icons.Filled.Dns,
                  isTvDevice = isTvDevice,
                  isCompactHeight = isCompactHeight,
                  onClick = {
                    onUserActivity()
                    onNavigatePage(PlayerSettingsPage.SERVER)
                  },
                  modifier =
                    Modifier
                      .weight(1f)
                      .focusRequester(firstTileFocus)
                      .testTag("settings_tile_server"),
                )
                SettingsGlassTile(
                  label = "Quality",
                  icon = Icons.Filled.Hd,
                  isTvDevice = isTvDevice,
                  isCompactHeight = isCompactHeight,
                  onClick = {
                    onUserActivity()
                    onNavigatePage(PlayerSettingsPage.QUALITY)
                  },
                  modifier =
                    Modifier
                      .weight(1f)
                      .testTag("settings_tile_quality"),
                )
                SettingsGlassTile(
                  label = "Audio Source",
                  icon = Icons.Filled.GraphicEq,
                  isTvDevice = isTvDevice,
                  isCompactHeight = isCompactHeight,
                  onClick = {
                    onUserActivity()
                    onNavigatePage(PlayerSettingsPage.AUDIO)
                  },
                  modifier =
                    Modifier
                      .weight(1f)
                      .testTag("settings_tile_audio"),
                )
                SettingsGlassTile(
                  label = if (hdrEnabled) "HDR ON" else "HDR",
                  icon = Icons.Filled.AutoAwesome,
                  isActiveHighlight = hdrEnabled,
                  isTvDevice = isTvDevice,
                  isCompactHeight = isCompactHeight,
                  onClick = {
                    onUserActivity()
                    onToggleHdr()
                  },
                  modifier =
                    Modifier
                      .weight(1f)
                      .testTag("settings_tile_hdr"),
                )
              }

              // Phone-only subtle utility row so phone users still have play/channels/aspect/fullscreen/lock
              // without leaving any permanent overlay on screen during video playback.
              if (!isTvDevice && (onTogglePlayPause != null || onOpenChannelList != null || onCycleAspect != null || onToggleFullscreen != null || onLockScreen != null)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  if (onTogglePlayPause != null && isPlaying != null) {
                    SettingsMiniUtilityPill(
                      icon = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                      label = if (isPlaying) "Pause" else "Play",
                      onClick = {
                        onUserActivity()
                        onTogglePlayPause()
                      },
                    )
                  }
                  if (onOpenChannelList != null) {
                    SettingsMiniUtilityPill(
                      icon = Icons.Filled.LiveTv,
                      label = "Channels",
                      onClick = {
                        onDismiss()
                        onOpenChannelList()
                      },
                    )
                  }
                  if (onCycleAspect != null) {
                    SettingsMiniUtilityPill(
                      icon = Icons.Filled.AspectRatio,
                      label = aspectLabel ?: "FIT",
                      onClick = {
                        onUserActivity()
                        onCycleAspect()
                      },
                    )
                  }
                  if (onToggleFullscreen != null && isFullscreen != null) {
                    SettingsMiniUtilityPill(
                      icon = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                      label = if (isFullscreen) "Exit" else "Full",
                      onClick = {
                        onDismiss()
                        onToggleFullscreen()
                      },
                    )
                  }
                  if (onLockScreen != null) {
                    SettingsMiniUtilityPill(
                      icon = Icons.Filled.Lock,
                      label = "Lock",
                      onClick = {
                        onDismiss()
                        onLockScreen()
                      },
                    )
                  }
                }
              }

              if (onOpenSleepTimer != null || onToggleMultiView != null || onEnterPip != null) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  if (onToggleMultiView != null) {
                    SettingsMiniUtilityPill(
                      icon = Icons.Filled.ViewColumn,
                      label = if (isMultiView) "1 شاشە" else "2 شاشە • Split",
                      onClick = {
                        onDismiss()
                        onToggleMultiView()
                      },
                    )
                  }
                  if (onOpenSleepTimer != null) {
                    SettingsMiniUtilityPill(
                      icon = Icons.Filled.Bedtime,
                      label =
                        if (sleepTimerRemainingSec != null && sleepTimerRemainingSec > 0) {
                          formatSleepTimerCountdown(sleepTimerRemainingSec)
                        } else {
                          "Sleep"
                        },
                      onClick = {
                        onDismiss()
                        onOpenSleepTimer()
                      },
                    )
                  }
                  if (onEnterPip != null) {
                    SettingsMiniUtilityPill(
                      icon = Icons.Filled.PictureInPictureAlt,
                      label = "PiP",
                      onClick = {
                        onDismiss()
                        onEnterPip()
                      },
                    )
                  }
                }
              }
            }
          }

          PlayerSettingsPage.SERVER -> {
            SettingsSubPanelContainer(
              title = "Server",
              icon = Icons.Filled.Dns,
              isTvDevice = isTvDevice,
              backBtnFocus = backBtnFocus,
              onBack = {
                onUserActivity()
                onNavigatePage(PlayerSettingsPage.ROOT)
              },
            ) {
              if (servers.isEmpty()) {
                SettingsEmptySubRow("چ سێرڤەرێن دی نینن")
              } else {
                servers.forEachIndexed { index, srv ->
                  val isSelected = srv.id == selectedServerId
                  val badge = "S${index + 1}"
                  SettingsSubPanelRow(
                    badge = badge,
                    title = srv.name.ifBlank { "Server ${index + 1}" },
                    subtitle =
                      when {
                        srv.episodeTitle.isNotBlank() -> srv.episodeTitle
                        srv.isCustom -> "Custom Server"
                        else -> "Stream Server"
                      },
                    isSelected = isSelected,
                    isTvDevice = isTvDevice,
                    onClick = {
                      onUserActivity()
                      onSelectServer(srv)
                      onDismiss()
                    },
                    modifier =
                      Modifier
                        .let { if (index == 0) it.focusRequester(firstRowFocus) else it }
                        .focusProperties {
                          if (index == 0) up = backBtnFocus
                        }
                        .testTag("settings_server_row_$index"),
                  )
                }
              }
            }
          }

          PlayerSettingsPage.QUALITY -> {
            SettingsSubPanelContainer(
              title = "Quality",
              icon = Icons.Filled.Hd,
              isTvDevice = isTvDevice,
              backBtnFocus = backBtnFocus,
              onBack = {
                onUserActivity()
                onNavigatePage(PlayerSettingsPage.ROOT)
              },
            ) {
              val sortedTracks = remember(videoTracks) { videoTracks.distinctBy { "${it.height}_${it.bitrateBps}" } }
              if (sortedTracks.isNotEmpty()) {
                sortedTracks.forEachIndexed { index, track ->
                  val badge =
                    when {
                      track.height >= 2160 -> "4K"
                      track.height >= 1080 -> "FHD"
                      track.height >= 720 -> "HD"
                      else -> "SD"
                    }
                  val bitrateText =
                    when {
                      track.bitrateBps >= 1_000_000 ->
                        String.format("%.1f Mbps", track.bitrateBps / 1_000_000.0)
                      track.bitrateBps >= 1_000 -> "${track.bitrateBps / 1_000} kbps"
                      else -> "Adaptive Stream"
                    }
                  val matchingTier =
                    when {
                      track.height >= 1080 -> StreamQualityTier.FHD_1080
                      track.height >= 720 -> StreamQualityTier.HD_720
                      else -> StreamQualityTier.SD_480
                    }
                  SettingsSubPanelRow(
                    badge = badge,
                    title = if (track.height > 0) "${track.height}p" else qualityLabel,
                    subtitle = bitrateText,
                    isSelected = track.isSelected || (sortedTracks.none { it.isSelected } && index == 0),
                    isTvDevice = isTvDevice,
                    onClick = {
                      onUserActivity()
                      onSelectQualityTier(matchingTier)
                      onDismiss()
                    },
                    modifier =
                      Modifier
                        .let { if (index == 0) it.focusRequester(firstRowFocus) else it }
                        .focusProperties {
                          if (index == 0) up = backBtnFocus
                        }
                        .testTag("settings_quality_row_$index"),
                  )
                }
              } else {
                val tiers =
                  listOf(
                    Triple(StreamQualityTier.FHD_1080, "FHD", "1080p • Full HD"),
                    Triple(StreamQualityTier.HD_720, "HD", "720p • High Definition"),
                    Triple(StreamQualityTier.SD_480, "SD", "480p • Data Saver"),
                  )
                tiers.forEachIndexed { index, (tier, badge, desc) ->
                  val label =
                    if (index == 0 && qualityLabel.isNotBlank() && qualityLabel != "HD") qualityLabel
                    else tier.name.substringAfter("_") + "p"
                  SettingsSubPanelRow(
                    badge = badge,
                    title = label,
                    subtitle = desc,
                    isSelected = selectedQualityTier == tier,
                    isTvDevice = isTvDevice,
                    onClick = {
                      onUserActivity()
                      onSelectQualityTier(tier)
                      onDismiss()
                    },
                    modifier =
                      Modifier
                        .let { if (index == 0) it.focusRequester(firstRowFocus) else it }
                        .focusProperties {
                          if (index == 0) up = backBtnFocus
                        }
                        .testTag("settings_quality_tier_$index"),
                  )
                }
              }
            }
          }

          PlayerSettingsPage.AUDIO -> {
            SettingsSubPanelContainer(
              title = "Audio Source",
              icon = Icons.Filled.GraphicEq,
              isTvDevice = isTvDevice,
              backBtnFocus = backBtnFocus,
              onBack = {
                onUserActivity()
                onNavigatePage(PlayerSettingsPage.ROOT)
              },
            ) {
              var rowIndex = 0
              SettingsSubPanelRow(
                badge = "AU",
                title = "Auto / Default",
                subtitle = "Automatic audio selection",
                isSelected = audioTracks.none { it.isSelected },
                isTvDevice = isTvDevice,
                onClick = {
                  onUserActivity()
                  onResetAutoAudio()
                  onDismiss()
                },
                modifier =
                  Modifier
                    .focusRequester(firstRowFocus)
                    .focusProperties { up = backBtnFocus }
                    .testTag("settings_audio_auto"),
              )
              rowIndex++

              audioTracks.forEachIndexed { i, track ->
                SettingsSubPanelRow(
                  badge = "A${i + 1}",
                  title = track.label,
                  subtitle = track.languageCode?.uppercase()?.let { "Language: $it" } ?: "Audio Track",
                  isSelected = track.isSelected,
                  isTvDevice = isTvDevice,
                  onClick = {
                    onUserActivity()
                    onSelectAudioTrack(track)
                    onDismiss()
                  },
                  modifier = Modifier.testTag("settings_audio_track_$i"),
                )
                rowIndex++
              }

              SettingsSubPanelRow(
                badge = if (preferSoftwareAudio) "FF" else "HW",
                title = if (preferSoftwareAudio) "FFmpeg Audio (SW)" else "Hardware Audio (HW)",
                subtitle = "Tap to switch audio decoder",
                isSelected = true,
                isTvDevice = isTvDevice,
                onClick = {
                  onUserActivity()
                  onToggleSoftwareAudio(!preferSoftwareAudio)
                },
                modifier = Modifier.testTag("settings_audio_decoder"),
              )

              if (isTvDevice && onToggleSoftwareVideo != null && preferSoftwareVideo != null) {
                SettingsSubPanelRow(
                  badge = if (preferSoftwareVideo) "SW" else "HW",
                  title = if (preferSoftwareVideo) "Video Decoder: SW" else "Video Decoder: HW",
                  subtitle = "Switch hardware / software video",
                  isSelected = preferSoftwareVideo,
                  isTvDevice = isTvDevice,
                  onClick = {
                    onUserActivity()
                    onToggleSoftwareVideo()
                  },
                  modifier = Modifier.testTag("settings_video_decoder"),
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
private fun SettingsGlassTile(
  label: String,
  icon: ImageVector,
  isTvDevice: Boolean,
  isCompactHeight: Boolean = false,
  onClick: () -> Unit,
  isActiveHighlight: Boolean = false,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (isFocused) 1.06f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "settingsTileScale",
  )

  Surface(
    shape = RoundedCornerShape(if (isTvDevice) 16.dp else 13.dp),
    color =
      when {
        isFocused -> GlassCrimsonActive
        isActiveHighlight -> GlassCrimsonSubtle
        else -> GlassTileUnfocused
      },
    border =
      BorderStroke(
        width = if (isFocused) 1.8.dp else 1.dp,
        color =
          when {
            isFocused -> Color.White.copy(alpha = 0.9f)
            isActiveHighlight -> GlassCrimsonActive
            else -> GlassTileBorder
          },
      ),
    shadowElevation = if (isFocused) 10.dp else 0.dp,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .height(if (isTvDevice) 102.dp else if (isCompactHeight) 64.dp else 84.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .onFocusChanged { isFocused = it.hasFocus }
        .clip(RoundedCornerShape(if (isTvDevice) 16.dp else 13.dp))
        .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = if (isCompactHeight) 6.dp else 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(if (isTvDevice) 8.dp else if (isCompactHeight) 4.dp else 6.dp, Alignment.CenterVertically),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = Color.White,
        modifier = Modifier.size(if (isTvDevice) 30.dp else if (isCompactHeight) 20.dp else 24.dp),
      )
      Text(
        text = label,
        style =
          MaterialTheme.typography.labelLarge.copy(
            fontSize = if (isTvDevice) 13.sp else if (isCompactHeight) 10.sp else 11.sp,
            fontWeight = FontWeight.Bold,
          ),
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun SettingsSubPanelContainer(
  title: String,
  icon: ImageVector,
  isTvDevice: Boolean,
  backBtnFocus: FocusRequester,
  onBack: () -> Unit,
  content: @Composable () -> Unit,
) {
  var backFocused by remember { mutableStateOf(false) }

  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .padding(
          horizontal = if (isTvDevice) 22.dp else 16.dp,
          vertical = if (isTvDevice) 18.dp else 14.dp,
        ),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Header row: crimson circle icon + title on left, BACK ↩ button on right
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier
              .size(if (isTvDevice) 34.dp else 30.dp)
              .clip(CircleShape)
              .background(GlassCrimsonActive),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(if (isTvDevice) 18.dp else 16.dp),
          )
        }
        Text(
          text = title,
          style =
            MaterialTheme.typography.titleMedium.copy(
              fontSize = if (isTvDevice) 17.sp else 15.sp,
              fontWeight = FontWeight.Bold,
            ),
          color = Color.White,
        )
      }

      Surface(
        shape = RoundedCornerShape(50.dp),
        color = if (backFocused) GlassCrimsonActive else Color.Transparent,
        border = if (backFocused) BorderStroke(1.5.dp, Color.White) else null,
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .focusRequester(backBtnFocus)
            .onFocusChanged { backFocused = it.hasFocus }
            .clip(RoundedCornerShape(50.dp))
            .clickable(onClick = onBack)
            .testTag("settings_subpanel_back"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Text(
            text = "BACK",
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
              ),
            color = if (backFocused) Color.White else Color.White.copy(alpha = 0.78f),
          )
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardReturn,
            contentDescription = "Back",
            tint = if (backFocused) Color.White else Color.White.copy(alpha = 0.78f),
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }

    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .heightIn(max = if (isTvDevice) 260.dp else 240.dp)
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      content()
    }
  }
}

@Composable
private fun SettingsSubPanelRow(
  badge: String,
  title: String,
  subtitle: String,
  isSelected: Boolean,
  isTvDevice: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (isFocused) GlassCrimsonActive else GlassRowUnfocused,
    border =
      BorderStroke(
        width = if (isFocused) 1.8.dp else 1.dp,
        color =
          when {
            isFocused -> Color.White.copy(alpha = 0.92f)
            isSelected -> Color.White.copy(alpha = 0.45f)
            else -> Color.White.copy(alpha = 0.18f)
          },
      ),
    modifier =
      modifier
        .fillMaxWidth()
        .height(if (isTvDevice) 58.dp else 54.dp)
        .onFocusChanged { isFocused = it.hasFocus }
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color.White.copy(alpha = if (isFocused) 0.18f else 0.12f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = if (isFocused) 0.45f else 0.25f)),
          modifier = Modifier.size(if (isTvDevice) 34.dp else 32.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = badge,
              style =
                MaterialTheme.typography.labelSmall.copy(
                  fontSize = 11.sp,
                  fontWeight = FontWeight.ExtraBold,
                ),
              color = Color.White,
              maxLines = 1,
            )
          }
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style =
              MaterialTheme.typography.bodyLarge.copy(
                fontSize = if (isTvDevice) 15.sp else 14.sp,
                fontWeight = FontWeight.Bold,
              ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = subtitle,
            style =
              MaterialTheme.typography.labelSmall.copy(
                fontSize = if (isTvDevice) 11.sp else 10.sp,
              ),
            color = Color.White.copy(alpha = if (isFocused) 0.9f else 0.68f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      if (isSelected) {
        Spacer(modifier = Modifier.width(8.dp))
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier
              .size(22.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = if (isFocused) 0.28f else 0.2f)),
        ) {
          Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = "Selected",
            tint = Color.White,
            modifier = Modifier.size(14.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SettingsEmptySubRow(message: String) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
  ) {
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = Color.White.copy(alpha = 0.72f),
    )
  }
}

@Composable
private fun SettingsMiniUtilityPill(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(50.dp),
    color = Color(0x454E5C66),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(50.dp))
        .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(15.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
        color = Color.White,
        maxLines = 1,
      )
    }
  }
}
