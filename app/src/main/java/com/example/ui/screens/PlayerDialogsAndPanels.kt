package com.example.ui.screens

import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import com.example.player.StreamAudioTrackInfo
import com.example.player.StreamQualityTier
import com.example.player.StreamSubtitleTrackInfo
import com.example.player.StreamVideoTrackInfo
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonBroadcast
import com.example.ui.theme.CyanSport
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FocusablePlayerIconButton(
  onClick: () -> Unit,
  contentDescription: String,
  icon: ImageVector,
  tint: Color = TextPrimary,
  iconSizeDp: Int = 24,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }

  Surface(
    shape = CircleShape,
    color = if (isFocused) NeonPurple.copy(alpha = 0.6f) else Color.Transparent,
    border = if (isFocused) BorderStroke(2.5.dp, CyanSport) else null,
    modifier = modifier.onFocusChanged { isFocused = it.hasFocus },
  ) {
    IconButton(onClick = onClick) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (isFocused) Color.White else tint,
        modifier = Modifier.size(iconSizeDp.dp),
      )
    }
  }
}

@Composable
fun FocusablePlayerPillButton(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
  containerColor: Color = Color(0xCC161828),
  borderColor: Color = NeonPurple.copy(alpha = 0.7f),
  contentColor: Color = TextPrimary,
  iconTint: Color = CyanSport,
  contentDescription: String = label,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(50.dp),
    color = if (isFocused) NeonPurple else containerColor,
    border =
      BorderStroke(
        width = if (isFocused) 2.5.dp else 1.dp,
        color = if (isFocused) CyanSport else borderColor,
      ),
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .height(40.dp)
        .clip(RoundedCornerShape(50.dp))
        .onFocusChanged { isFocused = it.hasFocus }
        .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (isFocused) Color.White else iconTint,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
        color = if (isFocused) Color.White else contentColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun StreamQualityDialog(
  title: String,
  selectedTier: StreamQualityTier,
  resolutionLabel: String?,
  fallbackQuality: String,
  isVodMode: Boolean,
  videoTracks: List<StreamVideoTrackInfo>,
  audioTracks: List<StreamAudioTrackInfo>,
  onSelectTier: (StreamQualityTier) -> Unit,
  onOpenAudioTracks: () -> Unit,
  onReloadStream: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.HighQuality,
          contentDescription = null,
          tint = GoldAccent,
          modifier = Modifier.size(24.dp),
        )
        Text(
          text = "کوالیتییا پەخشێ • Quality",
          style = MaterialTheme.typography.titleLarge,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        // Current live stream quality summary card
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = ObsidianSurfaceElevated,
          border = BorderStroke(1.dp, BorderSubtle),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "کوالیتییا نوکە:",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
              )
              Text(
                text = "${selectedTier.shortTag} (${resolutionLabel ?: fallbackQuality})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = AmberGold,
              )
            }
            if (videoTracks.isNotEmpty()) {
              Text(
                text = "تراکێن بەردەست: ${videoTracks.joinToString(" • ") { "${it.height}p" }}",
                style = MaterialTheme.typography.bodySmall,
                color = CyanSport,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            } else {
              Text(
                text = if (isVodMode) "Adaptive VOD Stream" else "HLS Adaptive Live Stream (.m3u8)",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
              )
            }
          }
        }

        // Quick Lower / Higher step buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QualityStepButton(
            label = "کەمکرن (-)",
            icon = Icons.Filled.Remove,
            enabled = selectedTier != StreamQualityTier.LOW_360,
            onClick = { onSelectTier(selectedTier.steppedLower()) },
            modifier = Modifier.weight(1f).testTag("quality_lower_button"),
          )
          QualityStepButton(
            label = "زێدەکرن (+)",
            icon = Icons.Filled.Add,
            enabled = selectedTier != StreamQualityTier.FHD_1080,
            onClick = { onSelectTier(selectedTier.steppedHigher()) },
            modifier = Modifier.weight(1f).testTag("quality_higher_button"),
          )
        }

        HorizontalDivider(color = BorderSubtle)

        // All quality tiers
        StreamQualityTier.entries.forEach { tier ->
          val isSelected = tier == selectedTier
          var isFocused by remember { mutableStateOf(false) }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color =
              when {
                isSelected -> NeonPurple.copy(alpha = 0.25f)
                isFocused -> ObsidianSurfaceElevated
                else -> Color(0xFF121422)
              },
            border =
              BorderStroke(
                width = if (isFocused || isSelected) 1.5.dp else 1.dp,
                color =
                  when {
                    isFocused -> CyanSport
                    isSelected -> NeonPurple
                    else -> BorderSubtle
                  },
              ),
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .onFocusChanged { isFocused = it.isFocused }
                .focusable()
                .clickable {
                  onSelectTier(tier)
                  onDismiss()
                }
                .testTag("quality_tier_${tier.name.lowercase()}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = tier.labelKu,
                  style =
                    MaterialTheme.typography.titleSmall.copy(
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    ),
                  color = if (isSelected) TextPrimary else TextSecondary,
                )
                Text(
                  text = tier.labelEn,
                  style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                  color = TextMuted,
                )
              }
              if (isSelected) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = "Selected",
                  tint = EmeraldLive,
                  modifier = Modifier.size(20.dp),
                )
              } else {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = Color(0x22FFFFFF),
                ) {
                  Text(
                    text = tier.shortTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }
          }
        }

        if (audioTracks.size > 1) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = ObsidianSurfaceElevated,
            border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.45f)),
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  onDismiss()
                  onOpenAudioTracks()
                },
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Filled.Audiotrack, contentDescription = null, tint = CyanSport, modifier = Modifier.size(18.dp))
              Text(
                text = "گوهۆڕینا دەنگی (${audioTracks.size} تراک)",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
              )
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onReloadStream()
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = CrimsonBroadcast),
        modifier = Modifier.height(48.dp),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("نووکرن • Reload")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("گرتن", color = TextSecondary)
      }
    },
  )
}

@Composable
private fun QualityStepButton(
  label: String,
  icon: ImageVector,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (!enabled) Color(0xFF10111A) else if (isFocused) NeonPurple else ObsidianSurfaceElevated,
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color = if (!enabled) BorderSubtle.copy(alpha = 0.4f) else if (isFocused) CyanSport else NeonPurple.copy(alpha = 0.55f),
      ),
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .height(44.dp)
        .clip(RoundedCornerShape(12.dp))
        .onFocusChanged { isFocused = it.isFocused }
        .focusable(enabled = enabled)
        .clickable(enabled = enabled, onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (enabled) TextPrimary else TextMuted,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = if (enabled) TextPrimary else TextMuted,
      )
    }
  }
}

@OptIn(UnstableApi::class)
@Composable
fun AspectRatioDialog(
  resizeMode: Int,
  onSelectMode: (Int) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.AspectRatio, contentDescription = null, tint = CyanSport, modifier = Modifier.size(22.dp))
        Text(
          text = "شێوازێ شاشێ • Aspect Ratio",
          style = MaterialTheme.typography.titleLarge,
        )
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val options =
          listOf(
            Triple("ڕێکخستنی سەرەکی • Fit (16:9)", AspectRatioFrameLayout.RESIZE_MODE_FIT, resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT),
            Triple("نزیککرنەوە • Zoom", AspectRatioFrameLayout.RESIZE_MODE_ZOOM, resizeMode == AspectRatioFrameLayout.RESIZE_MODE_ZOOM),
            Triple("تژی کرنا شاشێ • Fill", AspectRatioFrameLayout.RESIZE_MODE_FILL, resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FILL),
          )
        options.forEach { (label, mode, selected) ->
          var isFocused by remember { mutableStateOf(false) }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (selected) CrimsonBroadcast else ObsidianSurfaceElevated,
            border =
              BorderStroke(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) CyanSport else if (selected) CrimsonBright else BorderSubtle,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .onFocusChanged { isFocused = it.isFocused }
                .focusable()
                .clickable {
                  onSelectMode(mode)
                  onDismiss()
                },
          ) {
            Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
              Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                color = if (selected) TextPrimary else TextSecondary,
              )
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("گرتن", color = CrimsonBright)
      }
    },
  )
}

@Composable
fun PlaybackSpeedDialog(
  currentSpeed: Float,
  onSelectSpeed: (Float) -> Unit,
  onDismiss: () -> Unit,
) {
  val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.Speed, contentDescription = null, tint = CyanSport, modifier = Modifier.size(22.dp))
        Text("لەزاتییا ڤیدیۆیێ • Speed", style = MaterialTheme.typography.titleLarge)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        speeds.forEach { spd ->
          val isSelected = kotlin.math.abs(currentSpeed - spd) < 0.05f
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isSelected) NeonPurple.copy(alpha = 0.28f) else ObsidianSurfaceElevated,
            border = BorderStroke(1.dp, if (isSelected) NeonPurple else BorderSubtle),
            modifier =
              Modifier.fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  onSelectSpeed(spd)
                  onDismiss()
                },
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = if (spd == 1.0f) "1.0x (ئاسایی)" else "${spd}x",
                style = MaterialTheme.typography.titleSmall,
                color = if (isSelected) TextPrimary else TextSecondary,
              )
              if (isSelected) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = EmeraldLive, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("گرتن", color = CrimsonBright)
      }
    },
  )
}

@Composable
fun AudioTracksDialog(
  audioTracks: List<StreamAudioTrackInfo>,
  onSelectTrack: (StreamAudioTrackInfo) -> Unit,
  onResetAuto: () -> Unit,
  preferSoftwareAudio: Boolean = true,
  onToggleDecoderMode: ((Boolean) -> Unit)? = null,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.Audiotrack, contentDescription = null, tint = CyanSport, modifier = Modifier.size(22.dp))
        Text("دەنگ و زمان • Audio Track", style = MaterialTheme.typography.titleLarge)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (onToggleDecoderMode != null) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              true to "FFmpeg • گشتی",
              false to "Hardware",
            ).forEach { (isSw, label) ->
              val selected = preferSoftwareAudio == isSw
              var chipFocused by remember { mutableStateOf(false) }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color =
                  when {
                    chipFocused -> NeonPurple.copy(alpha = 0.55f)
                    selected -> CyanSport.copy(alpha = 0.24f)
                    else -> ObsidianSurfaceElevated
                  },
                border =
                  BorderStroke(
                    width = if (chipFocused) 2.dp else 1.dp,
                    color =
                      when {
                        chipFocused -> CyanSport
                        selected -> CyanSport
                        else -> BorderSubtle
                      },
                  ),
                modifier =
                  Modifier.weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .onFocusChanged { chipFocused = it.hasFocus }
                    .clickable {
                      if (!selected) {
                        onToggleDecoderMode(isSw)
                      }
                      onDismiss()
                    },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (chipFocused || selected) TextPrimary else TextSecondary,
                  )
                }
              }
            }
          }
        }
        var autoFocused by remember { mutableStateOf(false) }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (autoFocused) NeonPurple.copy(alpha = 0.45f) else ObsidianSurfaceElevated,
          border = BorderStroke(if (autoFocused) 2.dp else 1.dp, if (autoFocused) CyanSport else BorderSubtle),
          modifier =
            Modifier.fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .onFocusChanged { autoFocused = it.hasFocus }
              .clickable {
                onResetAuto()
                onDismiss()
              },
        ) {
          Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.CenterStart) {
            Text("خۆکار • Auto Audio", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
          }
        }
        audioTracks.forEach { track ->
          var trackFocused by remember { mutableStateOf(false) }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color =
              when {
                trackFocused -> NeonPurple.copy(alpha = 0.55f)
                track.isSelected -> NeonPurple.copy(alpha = 0.28f)
                else -> ObsidianSurfaceElevated
              },
            border =
              BorderStroke(
                width = if (trackFocused) 2.dp else 1.dp,
                color =
                  when {
                    trackFocused -> CyanSport
                    track.isSelected -> NeonPurple
                    else -> BorderSubtle
                  },
              ),
            modifier =
              Modifier.fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .onFocusChanged { trackFocused = it.hasFocus }
                .clickable {
                  onSelectTrack(track)
                  onDismiss()
                },
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = track.label,
                style = MaterialTheme.typography.titleSmall,
                color = if (trackFocused || track.isSelected) TextPrimary else TextSecondary,
              )
              if (track.isSelected) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Active", tint = EmeraldLive, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("گرتن", color = CrimsonBright)
      }
    },
  )
}

@Composable
fun SubtitlesTracksDialog(
  subtitleTracks: List<StreamSubtitleTrackInfo>,
  onSelectTrack: (StreamSubtitleTrackInfo) -> Unit,
  onDisableSubtitles: () -> Unit,
  onResetAuto: () -> Unit,
  onOpenAudioTracks: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.ClosedCaption, contentDescription = null, tint = CyanSport, modifier = Modifier.size(22.dp))
        Text("ژێرنڤیس • Subtitles", style = MaterialTheme.typography.titleLarge)
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        var offFocused by remember { mutableStateOf(false) }
        val anySelected = subtitleTracks.any { it.isSelected }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color =
            when {
              offFocused -> CrimsonBroadcast.copy(alpha = 0.85f)
              !anySelected -> CrimsonBroadcast.copy(alpha = 0.35f)
              else -> ObsidianSurfaceElevated
            },
          border =
            BorderStroke(
              width = if (offFocused) 2.dp else 1.dp,
              color = if (offFocused) Color.White else if (!anySelected) CrimsonBright else BorderSubtle,
            ),
          modifier =
            Modifier.fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .onFocusChanged { offFocused = it.hasFocus }
              .clickable {
                onDisableSubtitles()
                onDismiss()
              },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "گرتن • Off",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )
            if (!anySelected) {
              Icon(Icons.Filled.CheckCircle, contentDescription = "Off", tint = EmeraldLive, modifier = Modifier.size(18.dp))
            }
          }
        }

        var autoFocused by remember { mutableStateOf(false) }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (autoFocused) CrimsonBroadcast.copy(alpha = 0.85f) else ObsidianSurfaceElevated,
          border = BorderStroke(if (autoFocused) 2.dp else 1.dp, if (autoFocused) Color.White else BorderSubtle),
          modifier =
            Modifier.fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .onFocusChanged { autoFocused = it.hasFocus }
              .clickable {
                onResetAuto()
                onDismiss()
              },
        ) {
          Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), contentAlignment = Alignment.CenterStart) {
            Text(
              text = "خۆکار • Auto",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )
          }
        }

        if (subtitleTracks.isEmpty()) {
          Text(
            text = "چ ژێرنڤیسێن ناڤ ڤیدیۆیێ نەهاتنە دیتن",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            modifier = Modifier.padding(vertical = 6.dp),
          )
        } else {
          subtitleTracks.forEach { track ->
            var trackFocused by remember { mutableStateOf(false) }
            Surface(
              shape = RoundedCornerShape(12.dp),
              color =
                when {
                  trackFocused -> CrimsonBroadcast.copy(alpha = 0.9f)
                  track.isSelected -> NeonPurple.copy(alpha = 0.28f)
                  else -> ObsidianSurfaceElevated
                },
              border =
                BorderStroke(
                  width = if (trackFocused) 2.dp else 1.dp,
                  color =
                    when {
                      trackFocused -> Color.White
                      track.isSelected -> NeonPurple
                      else -> BorderSubtle
                    },
                ),
              modifier =
                Modifier.fillMaxWidth()
                  .height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .onFocusChanged { trackFocused = it.hasFocus }
                  .clickable {
                    onSelectTrack(track)
                    onDismiss()
                  },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = track.label,
                  style = MaterialTheme.typography.titleSmall,
                  color = if (trackFocused || track.isSelected) TextPrimary else TextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (track.isSelected) {
                  Icon(Icons.Filled.CheckCircle, contentDescription = "Active", tint = EmeraldLive, modifier = Modifier.size(18.dp))
                }
              }
            }
          }
        }

        HorizontalDivider(color = BorderSubtle.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 2.dp))

        var audioBtnFocused by remember { mutableStateOf(false) }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (audioBtnFocused) CyanSport.copy(alpha = 0.35f) else ObsidianSurfaceElevated,
          border = BorderStroke(if (audioBtnFocused) 2.dp else 1.dp, if (audioBtnFocused) Color.White else CyanSport.copy(alpha = 0.45f)),
          modifier =
            Modifier.fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .onFocusChanged { audioBtnFocused = it.hasFocus }
              .clickable {
                onDismiss()
                onOpenAudioTracks()
              },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Filled.Audiotrack, contentDescription = null, tint = CyanSport, modifier = Modifier.size(18.dp))
            Text(
              text = "دەنگ و زمان • Audio Tracks",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("گرتن", color = CrimsonBright)
      }
    },
  )
}

@Composable
fun PlayerQuickSettingsDialog(
  hdrEnabled: Boolean,
  isTvDevice: Boolean,
  preferSoftwareVideo: Boolean,
  nextEpisodeLabel: String?,
  sleepTimerRemainingSec: Int? = null,
  onOpenSleepTimer: (() -> Unit)? = null,
  onEnterPip: (() -> Unit)? = null,
  onOpenAudioTracks: () -> Unit,
  onOpenAspectRatio: () -> Unit,
  onToggleHdr: () -> Unit,
  onToggleDecoder: () -> Unit,
  onNextEpisode: (() -> Unit)?,
  onLockScreen: (() -> Unit)?,
  onOpenExternalVlc: () -> Unit,
  onReloadStream: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.Tune, contentDescription = null, tint = CrimsonBright, modifier = Modifier.size(22.dp))
        Text("ڕێکخستنێن پلەیەرێ • Player Settings", style = MaterialTheme.typography.titleLarge)
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PlayerSettingsActionRow(
          label = "دەنگ و زمان • Audio Tracks",
          icon = Icons.Filled.Audiotrack,
          onClick = {
            onDismiss()
            onOpenAudioTracks()
          },
        )
        PlayerSettingsActionRow(
          label = "شێوازێ شاشێ • Aspect Ratio",
          icon = Icons.Filled.AspectRatio,
          onClick = {
            onDismiss()
            onOpenAspectRatio()
          },
        )
        PlayerSettingsActionRow(
          label = if (hdrEnabled) "HDR: کارایە (ON)" else "HDR: گرتیە (OFF)",
          icon = Icons.Filled.AutoAwesome,
          isHighlighted = hdrEnabled,
          onClick = {
            onToggleHdr()
            onDismiss()
          },
        )
        if (isTvDevice) {
          PlayerSettingsActionRow(
            label = if (preferSoftwareVideo) "Decoder: SW (FFmpeg)" else "Decoder: HW (Hardware)",
            icon = Icons.Filled.Memory,
            isHighlighted = preferSoftwareVideo,
            onClick = {
              onToggleDecoder()
              onDismiss()
            },
          )
        }
        if (onNextEpisode != null) {
          PlayerSettingsActionRow(
            label = nextEpisodeLabel?.takeIf { it.isNotBlank() } ?: "ئەلقەیا دووڤدا • Next Episode",
            icon = Icons.Filled.SkipNext,
            isHighlighted = true,
            onClick = {
              onDismiss()
              onNextEpisode()
            },
          )
        }
        if (onOpenSleepTimer != null) {
          PlayerSettingsActionRow(
            label =
              if (sleepTimerRemainingSec != null && sleepTimerRemainingSec > 0) {
                "کاتی خەو • ${formatSleepTimerCountdown(sleepTimerRemainingSec)}"
              } else {
                "کاتی خەو • Sleep Timer"
              },
            icon = Icons.Filled.Bedtime,
            isHighlighted = sleepTimerRemainingSec != null && sleepTimerRemainingSec > 0,
            onClick = {
              onDismiss()
              onOpenSleepTimer()
            },
          )
        }
        if (onEnterPip != null) {
          PlayerSettingsActionRow(
            label = "شاشە بچووک • Picture-in-Picture",
            icon = Icons.Filled.PictureInPictureAlt,
            onClick = {
              onDismiss()
              onEnterPip()
            },
          )
        }
        if (onLockScreen != null) {
          PlayerSettingsActionRow(
            label = "قوفلکرنا شاشێ • Lock Screen",
            icon = Icons.Filled.Lock,
            onClick = {
              onDismiss()
              onLockScreen()
            },
          )
        }
        PlayerSettingsActionRow(
          label = "دوبارە بارکرن • Reload",
          icon = Icons.Filled.Refresh,
          onClick = {
            onReloadStream()
            onDismiss()
          },
        )
        PlayerSettingsActionRow(
          label = "ڤەکرن د VLC دا • Open External",
          icon = Icons.Filled.OpenInNew,
          onClick = {
            onDismiss()
            onOpenExternalVlc()
          },
        )
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("گرتن", color = CrimsonBright)
      }
    },
  )
}

@Composable
private fun PlayerSettingsActionRow(
  label: String,
  icon: ImageVector,
  isHighlighted: Boolean = false,
  onClick: () -> Unit,
) {
  var isFocused by remember { mutableStateOf(false) }
  Surface(
    shape = RoundedCornerShape(12.dp),
    color =
      when {
        isFocused -> CrimsonBroadcast
        isHighlighted -> CrimsonBroadcast.copy(alpha = 0.28f)
        else -> ObsidianSurfaceElevated
      },
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color =
          when {
            isFocused -> Color.White
            isHighlighted -> CrimsonBright
            else -> BorderSubtle
          },
      ),
    modifier =
      Modifier.fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(12.dp))
        .onFocusChanged { isFocused = it.hasFocus }
        .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(icon, contentDescription = null, tint = if (isFocused || isHighlighted) Color.White else CyanSport, modifier = Modifier.size(18.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.titleSmall,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (isHighlighted && !isFocused) {
        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(18.dp))
      }
    }
  }
}

internal fun formatSleepTimerCountdown(seconds: Int): String {
  val safe = seconds.coerceAtLeast(0)
  val h = safe / 3600
  val m = (safe % 3600) / 60
  val s = safe % 60
  return if (h > 0) String.format("%d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
}

@Composable
fun SleepTimerDialog(
  remainingSec: Int?,
  onSelectMinutes: (Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val options = remember { listOf(0, 15, 30, 45, 60, 90) }
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.Bedtime, contentDescription = null, tint = AmberGold, modifier = Modifier.size(22.dp))
        Column {
          Text("کاتی خەو • Sleep Timer", style = MaterialTheme.typography.titleLarge)
          if (remainingSec != null && remainingSec > 0) {
            Text(
              text = "ماوە: ${formatSleepTimerCountdown(remainingSec)}",
              style = MaterialTheme.typography.labelMedium,
              color = EmeraldLive,
            )
          }
        }
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { mins ->
          val isOff = mins == 0
          val isHighlighted =
            if (isOff) remainingSec == null || remainingSec <= 0
            else remainingSec != null && remainingSec in ((mins - 14).coerceAtLeast(1) * 60)..(mins * 60)
          val label =
            if (isOff) "گرتی • Off"
            else "$mins خولەک • $mins min"
          PlayerSettingsActionRow(
            label = label,
            icon = Icons.Filled.Bedtime,
            isHighlighted = isHighlighted,
            onClick = {
              onSelectMinutes(mins)
              onDismiss()
            },
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("گرتن", color = CrimsonBright)
      }
    },
  )
}

