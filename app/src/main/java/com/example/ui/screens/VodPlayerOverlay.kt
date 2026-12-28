package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CinemaGlassFill = Color(0x9E262A34)
private val CinemaGlassBorder = Color(0x3DFFFFFF)
private val CinemaCrimsonSolid = Color(0xFFE11D38)
private val CinemaCrimsonGlow = Color(0x66FFFFFF)
private val CinemaTrackInactive = Color(0x4AFFFFFF)
private val CinemaTrackBuffered = Color(0x70FFFFFF)

@Composable
internal fun CinemaVodPlayerOverlay(
  title: String,
  subtitle: String?,
  isPlaying: Boolean,
  isFullscreen: Boolean,
  isTvDevice: Boolean,
  speedLabel: String,
  aspectLabel: String,
  qualityLabel: String,
  serverLabel: String,
  hasSubtitlesActive: Boolean,
  positionMs: Long,
  bufferedPositionMs: Long,
  durationMs: Long,
  playPauseFocusRequester: FocusRequester,
  onUserActivity: () -> Unit,
  onBack: () -> Unit,
  onOpenSpeed: () -> Unit,
  onCycleAspect: () -> Unit,
  onOpenQuality: () -> Unit,
  onOpenServers: () -> Unit,
  onOpenSubtitles: () -> Unit,
  onOpenSettings: () -> Unit,
  onRewind10: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onForward10: () -> Unit,
  onSeekTo: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val topBackFocus = remember { FocusRequester() }
  val topSpeedFocus = remember { FocusRequester() }
  val rewindFocus = remember { FocusRequester() }
  val forwardFocus = remember { FocusRequester() }
  val seekBarFocus = remember { FocusRequester() }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .focusGroup()
        .background(
          Brush.verticalGradient(
            colorStops =
              arrayOf(
                0.0f to Color.Black.copy(alpha = 0.72f),
                0.24f to Color.Black.copy(alpha = 0.16f),
                0.42f to Color.Transparent,
                0.68f to Color.Transparent,
                1.0f to Color.Black.copy(alpha = 0.84f),
              ),
          ),
        ),
  ) {
    // ── 1. Top Floating Bar ─────────────────────────────────────────────────
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .align(Alignment.TopCenter)
          .let { if (isFullscreen) it.displayCutoutPadding() else it }
          .padding(
            horizontal = if (isTvDevice) 32.dp else 14.dp,
            vertical = if (isTvDevice) 22.dp else 12.dp,
          ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(if (isTvDevice) 12.dp else 8.dp),
    ) {
      // Back circular button + Title
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isTvDevice) 14.dp else 10.dp),
        modifier = Modifier.weight(1f),
      ) {
        CinemaOverlayCircleButton(
          icon = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          onClick = {
            onUserActivity()
            onBack()
          },
          visualSize = if (isTvDevice) 42.dp else 38.dp,
          iconSize = if (isTvDevice) 22.dp else 20.dp,
          modifier =
            Modifier
              .focusRequester(topBackFocus)
              .focusProperties {
                down = playPauseFocusRequester
              }
              .testTag("vod_player_fullscreen_back"),
        )

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style =
              MaterialTheme.typography.titleMedium.copy(
                fontSize = if (isTvDevice) 19.sp else 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.1).sp,
              ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (!subtitle.isNullOrBlank()) {
            Text(
              text = subtitle,
              style =
                MaterialTheme.typography.labelSmall.copy(
                  fontSize = if (isTvDevice) 12.sp else 11.sp,
                  fontWeight = FontWeight.Medium,
                ),
              color = Color.White.copy(alpha = 0.78f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      // Right action pills: Speed • Aspect • Quality • Server • CC • Settings
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isTvDevice) 9.dp else 6.dp),
      ) {
        CinemaOverlayPillButton(
          label = speedLabel,
          isTvDevice = isTvDevice,
          onClick = {
            onUserActivity()
            onOpenSpeed()
          },
          modifier =
            Modifier
              .focusRequester(topSpeedFocus)
              .focusProperties {
                down = playPauseFocusRequester
              }
              .testTag("vod_player_speed_btn"),
        )
        CinemaOverlayPillButton(
          label = aspectLabel,
          isTvDevice = isTvDevice,
          onClick = {
            onUserActivity()
            onCycleAspect()
          },
          modifier =
            Modifier
              .focusProperties {
                down = playPauseFocusRequester
              }
              .testTag("vod_player_aspect_btn"),
        )
        CinemaOverlayPillButton(
          label = qualityLabel,
          isTvDevice = isTvDevice,
          onClick = {
            onUserActivity()
            onOpenQuality()
          },
          modifier =
            Modifier
              .focusProperties {
                down = playPauseFocusRequester
              }
              .testTag("vod_player_quality_btn"),
        )
        if (serverLabel.isNotBlank()) {
          CinemaOverlayPillButton(
            label = serverLabel,
            isTvDevice = isTvDevice,
            maxWidthDp = if (isTvDevice) 136.dp else 104.dp,
            onClick = {
              onUserActivity()
              onOpenServers()
            },
            modifier =
              Modifier
                .focusProperties {
                  down = playPauseFocusRequester
                }
                .testTag("vod_player_servers_btn"),
          )
        }
        CinemaOverlayCircleButton(
          icon = Icons.Filled.ClosedCaption,
          contentDescription = "Subtitles",
          isActiveHighlight = hasSubtitlesActive,
          onClick = {
            onUserActivity()
            onOpenSubtitles()
          },
          visualSize = if (isTvDevice) 40.dp else 36.dp,
          iconSize = if (isTvDevice) 20.dp else 18.dp,
          modifier =
            Modifier
              .focusProperties {
                down = playPauseFocusRequester
              }
              .testTag("vod_player_subtitles_btn"),
        )
        CinemaOverlayCircleButton(
          icon = Icons.Filled.Settings,
          contentDescription = "Player settings",
          onClick = {
            onUserActivity()
            onOpenSettings()
          },
          visualSize = if (isTvDevice) 40.dp else 36.dp,
          iconSize = if (isTvDevice) 20.dp else 18.dp,
          modifier =
            Modifier
              .focusProperties {
                down = playPauseFocusRequester
              }
              .testTag("vod_player_settings_btn"),
        )
      }
    }

    // ── 2. Center Controls (Rewind 10s • Play/Pause • Forward 10s) ──────────
    Row(
      modifier = Modifier.align(Alignment.Center),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(if (isTvDevice) 34.dp else 28.dp),
    ) {
      CinemaCenterCircleButton(
        icon = Icons.Filled.Replay10,
        contentDescription = "Rewind 10 seconds",
        visualSize = if (isTvDevice) 58.dp else 52.dp,
        iconSize = if (isTvDevice) 28.dp else 25.dp,
        onClick = {
          onUserActivity()
          onRewind10()
        },
        modifier =
          Modifier
            .focusRequester(rewindFocus)
            .focusProperties {
              up = topBackFocus
              down = seekBarFocus
              right = playPauseFocusRequester
            }
            .testTag("vod_player_rewind_10"),
      )

      CinemaCenterCircleButton(
        icon = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
        contentDescription = if (isPlaying) "Pause" else "Play",
        visualSize = if (isTvDevice) 76.dp else 66.dp,
        iconSize = if (isTvDevice) 38.dp else 34.dp,
        isPrimary = true,
        onClick = {
          onUserActivity()
          onTogglePlayPause()
        },
        modifier =
          Modifier
            .focusRequester(playPauseFocusRequester)
            .focusProperties {
              up = topSpeedFocus
              down = seekBarFocus
              left = rewindFocus
              right = forwardFocus
            }
            .testTag("vod_details_inline_play_pause"),
      )

      CinemaCenterCircleButton(
        icon = Icons.Filled.Forward10,
        contentDescription = "Forward 10 seconds",
        visualSize = if (isTvDevice) 58.dp else 52.dp,
        iconSize = if (isTvDevice) 28.dp else 25.dp,
        onClick = {
          onUserActivity()
          onForward10()
        },
        modifier =
          Modifier
            .focusRequester(forwardFocus)
            .focusProperties {
              up = topSpeedFocus
              down = seekBarFocus
              left = playPauseFocusRequester
            }
            .testTag("vod_player_forward_10"),
      )
    }

    // ── 3. Bottom Sleek Seekbar + Timestamps ────────────────────────────────
    CinemaSeekBarSection(
      positionMs = positionMs,
      bufferedPositionMs = bufferedPositionMs,
      durationMs = durationMs,
      isTvDevice = isTvDevice,
      seekBarFocusRequester = seekBarFocus,
      upFocusRequester = playPauseFocusRequester,
      onUserActivity = onUserActivity,
      onSeekTo = onSeekTo,
      onTogglePlayPause = onTogglePlayPause,
      modifier =
        Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
          .let { if (isFullscreen) it.displayCutoutPadding().navigationBarsPadding() else it }
          .padding(
            start = if (isTvDevice) 34.dp else 16.dp,
            end = if (isTvDevice) 34.dp else 16.dp,
            bottom = if (isTvDevice) 26.dp else 16.dp,
            top = 8.dp,
          ),
    )
  }
}

@Composable
private fun CinemaOverlayPillButton(
  label: String,
  isTvDevice: Boolean,
  onClick: () -> Unit,
  maxWidthDp: Dp = Dp.Unspecified,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (isFocused) 1.07f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "pillScale",
  )

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .onFocusChanged { isFocused = it.hasFocus }
        .clip(RoundedCornerShape(50.dp))
        .clickable(onClick = onClick),
  ) {
    Surface(
      shape = RoundedCornerShape(50.dp),
      color = if (isFocused) CinemaCrimsonSolid else CinemaGlassFill,
      border =
        BorderStroke(
          width = if (isFocused) 1.5.dp else 1.dp,
          color = if (isFocused) CinemaCrimsonGlow else CinemaGlassBorder,
        ),
      shadowElevation = if (isFocused) 8.dp else 0.dp,
      modifier = Modifier.height(if (isTvDevice) 38.dp else 34.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier
            .padding(horizontal = if (isTvDevice) 15.dp else 11.dp)
            .let { if (maxWidthDp != Dp.Unspecified) it.widthIn(max = maxWidthDp) else it },
      ) {
        Text(
          text = label,
          style =
            MaterialTheme.typography.labelLarge.copy(
              fontSize = if (isTvDevice) 13.sp else 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 0.2.sp,
            ),
          color = Color.White,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun CinemaOverlayCircleButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  visualSize: Dp,
  iconSize: Dp,
  isActiveHighlight: Boolean = false,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (isFocused) 1.09f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "circleScale",
  )

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(48.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .onFocusChanged { isFocused = it.hasFocus }
        .clip(CircleShape)
        .clickable(onClick = onClick),
  ) {
    Surface(
      shape = CircleShape,
      color =
        when {
          isFocused -> CinemaCrimsonSolid
          isActiveHighlight -> Color(0xBB3B4252)
          else -> CinemaGlassFill
        },
      border =
        BorderStroke(
          width = if (isFocused) 1.5.dp else 1.dp,
          color =
            when {
              isFocused -> CinemaCrimsonGlow
              isActiveHighlight -> Color.White.copy(alpha = 0.6f)
              else -> CinemaGlassBorder
            },
        ),
      shadowElevation = if (isFocused) 8.dp else 0.dp,
      modifier = Modifier.size(visualSize),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          tint = Color.White,
          modifier = Modifier.size(iconSize),
        )
      }
    }
  }
}

@Composable
private fun CinemaCenterCircleButton(
  icon: ImageVector,
  contentDescription: String,
  visualSize: Dp,
  iconSize: Dp,
  isPrimary: Boolean = false,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (isFocused) 1.1f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "centerBtnScale",
  )

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .onFocusChanged { isFocused = it.hasFocus }
        .clip(CircleShape)
        .clickable(onClick = onClick),
  ) {
    Surface(
      shape = CircleShape,
      color =
        when {
          isFocused -> CinemaCrimsonSolid
          isPrimary -> Color(0xA62D323E)
          else -> Color(0x94242833)
        },
      border =
        BorderStroke(
          width = if (isFocused) 2.dp else 1.dp,
          color = if (isFocused) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.28f),
        ),
      shadowElevation = if (isFocused) 14.dp else 4.dp,
      modifier = Modifier.size(visualSize),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          tint = Color.White,
          modifier = Modifier.size(iconSize),
        )
      }
    }
  }
}

@Composable
private fun CinemaSeekBarSection(
  positionMs: Long,
  bufferedPositionMs: Long,
  durationMs: Long,
  isTvDevice: Boolean,
  seekBarFocusRequester: FocusRequester,
  upFocusRequester: FocusRequester,
  onUserActivity: () -> Unit,
  onSeekTo: (Long) -> Unit,
  onTogglePlayPause: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  var isDragging by remember { mutableStateOf(false) }
  var dragFraction by remember { mutableFloatStateOf(0f) }

  val safeDuration = durationMs.coerceAtLeast(0L)
  val displayedPositionMs =
    if (isDragging && safeDuration > 0L) (dragFraction * safeDuration).toLong().coerceIn(0L, safeDuration)
    else positionMs.coerceIn(0L, if (safeDuration > 0L) safeDuration else Long.MAX_VALUE)
  val playedFraction =
    if (safeDuration > 0L) (displayedPositionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    else 0f
  val bufferedFraction =
    if (safeDuration > 0L) (bufferedPositionMs.toFloat() / safeDuration.toFloat()).coerceIn(playedFraction, 1f)
    else 0f

  val isActiveSeek = isFocused || isDragging

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(if (isTvDevice) 8.dp else 5.dp),
  ) {
    // Track bar (D-pad focusable + touch tap/drag)
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier
          .fillMaxWidth()
          .height(if (isTvDevice) 28.dp else 32.dp)
          .focusRequester(seekBarFocusRequester)
          .focusProperties {
            up = upFocusRequester
          }
          .onFocusChanged { isFocused = it.hasFocus }
          .onPreviewKeyEvent { keyEvent ->
            if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            val code = keyEvent.key.nativeKeyCode
            val stepMs =
              when {
                keyEvent.nativeKeyEvent.repeatCount >= 4 -> 60_000L
                keyEvent.nativeKeyEvent.repeatCount >= 1 -> 30_000L
                safeDuration >= 3_600_000L -> 20_000L
                else -> 15_000L
              }
            when (keyEvent.key) {
              Key.DirectionLeft -> {
                onUserActivity()
                if (safeDuration > 0L) {
                  val target = (positionMs - stepMs).coerceAtLeast(0L)
                  onSeekTo(target)
                }
                true
              }
              Key.DirectionRight -> {
                onUserActivity()
                if (safeDuration > 0L) {
                  val target = (positionMs + stepMs).coerceAtMost(safeDuration)
                  onSeekTo(target)
                }
                true
              }
              Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> {
                onUserActivity()
                onTogglePlayPause()
                true
              }
              else -> code == android.view.KeyEvent.KEYCODE_DPAD_DOWN
            }
          }
          .focusable()
          .pointerInput(safeDuration) {
            if (safeDuration > 0L) {
              detectTapGestures { offset ->
                onUserActivity()
                val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                onSeekTo((frac * safeDuration).toLong())
              }
            }
          }
          .pointerInput(safeDuration) {
            if (safeDuration > 0L) {
              detectHorizontalDragGestures(
                onDragStart = { offset ->
                  onUserActivity()
                  isDragging = true
                  dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                },
                onDragEnd = {
                  onSeekTo((dragFraction * safeDuration).toLong())
                  isDragging = false
                },
                onDragCancel = { isDragging = false },
                onHorizontalDrag = { change, _ ->
                  change.consume()
                  onUserActivity()
                  dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                },
              )
            }
          }
          .testTag("vod_player_seekbar"),
    ) {
      Canvas(modifier = Modifier.fillMaxWidth().height(20.dp)) {
        val trackHeight = (if (isActiveSeek) 8.dp else 5.5.dp).toPx()
        val trackTop = (size.height - trackHeight) / 2f
        val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

        // Inactive track
        drawRoundRect(
          color = CinemaTrackInactive,
          topLeft = Offset(0f, trackTop),
          size = Size(size.width, trackHeight),
          cornerRadius = corner,
        )

        // Buffered track
        if (bufferedFraction > 0f) {
          drawRoundRect(
            color = CinemaTrackBuffered,
            topLeft = Offset(0f, trackTop),
            size = Size(size.width * bufferedFraction, trackHeight),
            cornerRadius = corner,
          )
        }

        // Played crimson track
        val playedWidth = (size.width * playedFraction).coerceAtLeast(if (playedFraction > 0f) trackHeight else 0f)
        if (playedWidth > 0f) {
          drawRoundRect(
            color = CinemaCrimsonSolid,
            topLeft = Offset(0f, trackTop),
            size = Size(playedWidth, trackHeight),
            cornerRadius = corner,
          )
        }

        // Thumb circle when active or seeking
        val thumbX = (size.width * playedFraction).coerceIn(0f, size.width)
        val thumbY = size.height / 2f
        if (isActiveSeek) {
          drawCircle(
            color = CinemaCrimsonSolid.copy(alpha = 0.42f),
            radius = 12.dp.toPx(),
            center = Offset(thumbX, thumbY),
          )
          drawCircle(
            color = Color.White,
            radius = 7.dp.toPx(),
            center = Offset(thumbX, thumbY),
          )
        } else if (safeDuration > 0L) {
          drawCircle(
            color = CinemaCrimsonSolid,
            radius = 5.5.dp.toPx(),
            center = Offset(thumbX, thumbY),
          )
        }
      }
    }

    // Timestamps row underneath the track (current time turns crimson when focused/scrubbing)
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = formatPlaybackMs(displayedPositionMs),
        style =
          MaterialTheme.typography.labelLarge.copy(
            fontSize = if (isTvDevice) 14.sp else 12.sp,
            fontWeight = if (isActiveSeek) FontWeight.ExtraBold else FontWeight.SemiBold,
            fontFeatureSettings = "tnum",
          ),
        color = if (isActiveSeek) CinemaCrimsonSolid else Color.White.copy(alpha = 0.94f),
        maxLines = 1,
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = formatPlaybackMs(safeDuration),
        style =
          MaterialTheme.typography.labelLarge.copy(
            fontSize = if (isTvDevice) 14.sp else 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFeatureSettings = "tnum",
          ),
        color = Color.White.copy(alpha = 0.88f),
        maxLines = 1,
      )
    }
  }
}
