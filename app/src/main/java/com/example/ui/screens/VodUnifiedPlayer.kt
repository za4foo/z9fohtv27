package com.example.ui.screens

import android.content.pm.ActivityInfo
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.TrafficStats
import android.os.Process
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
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
import com.example.model.AppLanguage
import com.example.model.StreamServerOption
import com.example.model.UserSettingsState
import com.example.model.VodItem
import com.example.model.VodWatchProgress
import com.example.player.ExoPlayerSupport
import com.example.player.StreamAudioTrackInfo
import com.example.player.StreamQualityTier
import com.example.player.StreamSubtitleTrackInfo
import com.example.player.StreamVideoTrackInfo
import com.example.ui.components.StreamServersDialog
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonBroadcast
import com.example.ui.theme.CyanSport
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.rememberIsTvDevice
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
internal fun VodUnifiedPlayerSurface(
  vod: VodItem,
  activeTitle: String,
  subtitle: String?,
  primaryStreamUrl: String,
  selectedServerId: String,
  onSelectServerId: (String) -> Unit,
  availableServers: List<StreamServerOption>,
  backdropUrl: String?,
  language: AppLanguage,
  userSettings: UserSettingsState,
  isPlayingActive: Boolean,
  isFullscreen: Boolean,
  onStartPlaying: () -> Unit,
  onToggleFullscreen: () -> Unit,
  onExitFullscreen: () -> Unit,
  onNextEpisode: (() -> Unit)? = null,
  nextEpisodeLabel: String = "",
  initialResumePositionMs: Long = 0L,
  onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit = { _, _ -> },
  isInPipMode: Boolean = false,
  onEnterPip: () -> Unit = {},
  sleepTimerRemainingSec: Int? = null,
  onSetSleepTimerMinutes: (Int) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val view = LocalView.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val activity = remember(context) { context.findActivity() }
  val isTvDevice = rememberIsTvDevice()
  val currentOnSaveProgress by rememberUpdatedState(onSaveProgress)
  val currentInitialResumeMs by rememberUpdatedState(initialResumePositionMs)
  val currentIsInPipMode by rememberUpdatedState(isInPipMode)

  val selectedServer =
    availableServers.firstOrNull { it.id == selectedServerId } ?: availableServers.firstOrNull()
  val activeStreamUrl =
    selectedServer?.streamUrl?.takeIf { it.isNotBlank() } ?: primaryStreamUrl.ifBlank { vod.streamUrl }
  val hasStream = activeStreamUrl.isNotBlank()
  val currentAvailableServers by rememberUpdatedState(availableServers)
  val currentSelectedServerId by rememberUpdatedState(selectedServer?.id ?: "primary")
  val currentStreamUrl by rememberUpdatedState(activeStreamUrl)

  DisposableEffect(isFullscreen, activity) {
    val window = activity?.window
    if (isFullscreen) {
      window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      if (activity != null && window != null) {
        val controller = WindowCompat.getInsetsController(window, view)
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        controller.systemBarsBehavior =
          WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
      }
    } else if (activity != null && window != null) {
      window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
      WindowCompat.getInsetsController(window, view)
        .show(WindowInsetsCompat.Type.systemBars())
    }
    onDispose {
      if (isFullscreen) {
        window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (activity != null && window != null) {
          activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
          WindowCompat.getInsetsController(window, view)
            .show(WindowInsetsCompat.Type.systemBars())
        }
      }
    }
  }

  if (!isPlayingActive || !hasStream) {
    Box(
      modifier = modifier.background(Color(0xFF0A0B10)),
    ) {
      if (!backdropUrl.isNullOrBlank()) {
        val request =
          remember(backdropUrl, context) {
            ImageRequest.Builder(context)
              .data(backdropUrl)
              .size(800, 450)
              .precision(Precision.INEXACT)
              .crossfade(false)
              .build()
          }
        AsyncImage(
          model = request,
          contentDescription = activeTitle,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        Box(
          modifier = Modifier.fillMaxSize().background(Color(0xFF14151E)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Theaters,
            contentDescription = activeTitle,
            tint = TextSecondary.copy(alpha = 0.4f),
            modifier = Modifier.size(48.dp),
          )
        }
      }

      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color(0x33000000), Color(0x44000000), Color(0xCC0B0B0F)),
              ),
            ),
      )

      if (hasStream) {
        Surface(
          onClick = onStartPlaying,
          shape = CircleShape,
          color = PlayerCrimsonBright.copy(alpha = 0.92f),
          border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f)),
          modifier = Modifier.align(Alignment.Center).size(58.dp).testTag("vod_details_preview_play"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.PlayArrow,
              contentDescription = "Play",
              tint = Color.White,
              modifier = Modifier.size(32.dp),
            )
          }
        }
      }

      Row(
        modifier =
          Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = Color(0x99000000),
          border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.16f)),
        ) {
          Text(
            text = vod.qualityBadge.ifBlank { "HD" },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        if (hasStream) {
          PlayerGlassCircleButton(
            onClick = {
              onStartPlaying()
              if (!isFullscreen) onToggleFullscreen()
            },
            contentDescription = "Fullscreen",
            icon = Icons.Filled.Fullscreen,
            iconSizeDp = 22,
            modifier = Modifier.testTag("vod_details_fullscreen_btn"),
          )
        }
      }

      if (onNextEpisode != null) {
        Surface(
          onClick = onNextEpisode,
          shape = RoundedCornerShape(8.dp),
          color = Color(0xAA101218),
          border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.2f)),
          modifier =
            Modifier
              .align(Alignment.TopEnd)
              .padding(10.dp)
              .testTag("vod_details_next_episode_btn"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = nextEpisodeLabel.ifBlank { "Next Episode" },
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = Color.White,
            )
            Icon(
              imageVector = Icons.Filled.SkipNext,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
    return
  }

  // Active playback state inside Design 1 (both inline 16:9 & seamless fullscreen)
  var isPlaying by remember(vod.id) { mutableStateOf(true) }
  var isBuffering by remember(vod.id) { mutableStateOf(true) }
  var showSlowBufferingActions by remember(vod.id) { mutableStateOf(false) }
  var hasError by remember(vod.id) { mutableStateOf(false) }
  var errorDetails by remember(vod.id) { mutableStateOf<String?>(null) }
  var resizeMode by remember(vod.id) { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
  var showControls by remember(vod.id) { mutableStateOf(!isTvDevice) }
  var settingsPage by remember { mutableStateOf(PlayerSettingsPage.ROOT) }
  var settingsActivityTick by remember { mutableIntStateOf(0) }
  var controlsActivityTick by remember(vod.id) { mutableIntStateOf(0) }
  var reloadTrigger by remember(vod.id) { mutableIntStateOf(0) }
  var autoRetryCount by remember(vod.id) { mutableIntStateOf(0) }
  var forceHlsMime by remember(vod.id) { mutableStateOf(false) }
  var forceTsMime by remember(vod.id) { mutableStateOf(false) }
  var useM3u8Fallback by remember(vod.id) { mutableStateOf(false) }
  var preferSoftwareAudio by remember(vod.id) { mutableStateOf(true) }
  var audioFallbackTriedForUrl by remember(vod.id) { mutableStateOf(false) }
  var preferSoftwareVideo by remember(vod.id) {
    mutableStateOf(ExoPlayerSupport.prefersSoftwareVideo(activeStreamUrl))
  }
  var videoFallbackTriedForUrl by remember(vod.id) { mutableStateOf(false) }
  var pendingDecoderSwitchDelay by remember(vod.id) { mutableStateOf(false) }
  var lastErrorWasRateLimit by remember(vod.id) { mutableStateOf(false) }
  var hasRenderedFirstFrame by remember(vod.id) { mutableStateOf(false) }
  var videoHeightPx by remember(vod.id) { mutableIntStateOf(0) }
  var resolutionLabel by remember(vod.id) { mutableStateOf<String?>(null) }
  var selectedQualityTier by remember(vod.id) { mutableStateOf(StreamQualityTier.FHD_1080) }
  var videoTracks by remember(vod.id) { mutableStateOf<List<StreamVideoTrackInfo>>(emptyList()) }
  var audioTracks by remember(vod.id) { mutableStateOf<List<StreamAudioTrackInfo>>(emptyList()) }
  var subtitleTracks by remember(vod.id) { mutableStateOf<List<StreamSubtitleTrackInfo>>(emptyList()) }
  var triedServerIds by remember(vod.id) { mutableStateOf<Set<String>>(emptySet()) }
  var showAspectDialog by remember { mutableStateOf(false) }
  var showQualityDialog by remember { mutableStateOf(false) }
  var showServersDialog by remember { mutableStateOf(false) }
  var showSpeedDialog by remember { mutableStateOf(false) }
  var showAudioDialog by remember { mutableStateOf(false) }
  var showSubtitlesDialog by remember { mutableStateOf(false) }
  var showSettingsDialog by remember { mutableStateOf(false) }
  var showSleepTimerDialog by remember { mutableStateOf(false) }
  var isScreenLocked by remember { mutableStateOf(false) }
  var showLockHint by remember { mutableStateOf(false) }
  var playbackSpeed by remember(vod.id) { mutableFloatStateOf(1.0f) }
  var hdrEnabled by remember(vod.id) { mutableStateOf(false) }
  var positionMs by remember(vod.id) { mutableLongStateOf(0L) }
  var bufferedPositionMs by remember(vod.id) { mutableLongStateOf(0L) }
  var durationMs by remember(vod.id) { mutableLongStateOf(0L) }
  var liveSpeedBps by remember { mutableLongStateOf(-1L) }
  var resumePositionMs by remember(vod.id) { mutableLongStateOf(0L) }
  var preparedStreamUrl by remember(vod.id) { mutableStateOf("") }
  var hasAppliedInitialResume by remember(vod.id, activeStreamUrl) { mutableStateOf(false) }
  var playbackEnded by remember(vod.id, activeStreamUrl) { mutableStateOf(false) }
  var countdownDismissed by remember(vod.id, activeStreamUrl) { mutableStateOf(false) }
  var showResumeBanner by remember(vod.id, activeStreamUrl) { mutableStateOf(false) }
  var resumeBannerLabel by remember(vod.id, activeStreamUrl) { mutableStateOf("") }

  val playPauseFocusRequester = remember { FocusRequester() }
  val nextEpisodeFocusRequester = remember { FocusRequester() }

  val hdrColorFilter = remember {
    val saturation = ColorMatrix().apply { setSaturation(1.34f) }
    val c = 1.15f
    val t = (1f - c) * 128f + 4f
    val contrastAndWarmth =
      ColorMatrix(
        floatArrayOf(
          c * 1.03f, 0f, 0f, 0f, t,
          0f, c * 1.02f, 0f, 0f, t,
          0f, 0f, c * 0.98f, 0f, t,
          0f, 0f, 0f, 1f, 0f,
        ),
      )
    saturation.postConcat(contrastAndWarmth)
    ColorMatrixColorFilter(saturation)
  }
  val hdrPaint = remember(hdrColorFilter) {
    Paint(Paint.ANTI_ALIAS_FLAG).apply { colorFilter = hdrColorFilter }
  }

  val exoPlayer = remember(context.applicationContext, vod.id, preferSoftwareAudio, preferSoftwareVideo) {
    ExoPlayerSupport.buildStreamingExoPlayer(
      context = context.applicationContext,
      preferSoftwareAudio = preferSoftwareAudio,
      preferSoftwareVideo = preferSoftwareVideo,
      isVod = true,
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
              playbackEnded = false
              if (!hasAppliedInitialResume) {
                hasAppliedInitialResume = true
                val dur = runCatching { exoPlayer.duration }.getOrDefault(0L)
                val targetResume = currentInitialResumeMs
                if (targetResume >= 10_000L && (dur <= 0L || targetResume < (dur * 0.94).toLong())) {
                  runCatching { exoPlayer.seekTo(targetResume) }
                  positionMs = targetResume
                  resumeBannerLabel = VodWatchProgress.formatDurationMs(targetResume)
                  showResumeBanner = true
                }
              }
            }
            Player.STATE_ENDED -> {
              isBuffering = false
              playbackEnded = true
              val pos = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(positionMs)
              val dur = runCatching { exoPlayer.duration.takeIf { it > 0L } ?: durationMs }.getOrDefault(durationMs)
              if (dur > 15_000L) {
                currentOnSaveProgress(pos.coerceAtLeast(dur), dur)
              }
            }
            Player.STATE_IDLE -> Unit
          }
        }

        override fun onIsPlayingChanged(playing: Boolean) {
          isPlaying = playing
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
          videoTracks = ExoPlayerSupport.extractVideoTrackInfos(tracks)
          audioTracks = ExoPlayerSupport.extractAudioTrackInfos(tracks)
          subtitleTracks = ExoPlayerSupport.extractSubtitleTrackInfos(tracks)
          if (!videoFallbackTriedForUrl && !preferSoftwareVideo && ExoPlayerSupport.hasUnplayableVideoTrack(tracks)) {
            ExoPlayerSupport.markSoftwareVideoPreferred(currentStreamUrl)
            videoFallbackTriedForUrl = true
            pendingDecoderSwitchDelay = true
            preferSoftwareVideo = true
          }
        }

        override fun onPlayerError(error: PlaybackException) {
          val streamUrlNow = currentStreamUrl
          resumePositionMs = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(0L)
          fun trySwitchToNextBackupServer(): Boolean {
            val failedId = currentSelectedServerId
            triedServerIds = triedServerIds + failedId
            val nextServer =
              currentAvailableServers.firstOrNull { candidate ->
                candidate.id !in triedServerIds &&
                  candidate.streamUrl.isNotBlank() &&
                  candidate.streamUrl != streamUrlNow
              }
            if (nextServer != null) {
              onSelectServerId(nextServer.id)
              lastErrorWasRateLimit = false
              Toast.makeText(
                context,
                "سێرڤەر خۆکار هاتە گۆڕین: ${nextServer.name}",
                Toast.LENGTH_SHORT,
              ).show()
              return true
            }
            return false
          }
          if (ExoPlayerSupport.isNonRetryableHttpError(error)) {
            if (trySwitchToNextBackupServer()) return
            lastErrorWasRateLimit = ExoPlayerSupport.isRateLimitedError(error)
            if (lastErrorWasRateLimit) ExoPlayerSupport.resetHttpConnectionPool()
            isBuffering = false
            hasError = true
            errorDetails = ExoPlayerSupport.describePlaybackError(error)
            return
          }
          if (ExoPlayerSupport.isVideoDecoderError(error) && !videoFallbackTriedForUrl) {
            if (!preferSoftwareVideo) ExoPlayerSupport.markSoftwareVideoPreferred(streamUrlNow)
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
          if (ExoPlayerSupport.isUnrecognizedFormatError(error)) {
            if (!forceHlsMime) {
              forceHlsMime = true
              forceTsMime = false
              reloadTrigger++
              return
            }
            if (!forceTsMime) {
              forceTsMime = true
              forceHlsMime = false
              reloadTrigger++
              return
            }
          }
          if (ExoPlayerSupport.isConnectionResetOrNetworkError(error)) {
            ExoPlayerSupport.resetHttpConnectionPool()
          }
          if (!ExoPlayerSupport.isNonRetryableHttpError(error) && autoRetryCount < 2) {
            autoRetryCount++
            reloadTrigger++
            return
          }
          if (trySwitchToNextBackupServer()) return
          isBuffering = false
          hasError = true
          errorDetails = ExoPlayerSupport.describePlaybackError(error)
        }
      }
    exoPlayer.addListener(listener)
    onDispose {
      val finalPos = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(positionMs)
      val finalDur = runCatching { exoPlayer.duration.takeIf { it > 0L } ?: durationMs }.getOrDefault(durationMs)
      if (finalDur > 15_000L && finalPos >= 5_000L) {
        currentOnSaveProgress(finalPos, finalDur)
      }
      exoPlayer.removeListener(listener)
      ExoPlayerSupport.recordStreamClosed(currentStreamUrl)
      ExoPlayerSupport.safeRelease(exoPlayer)
      ExoPlayerSupport.resetHttpConnectionPool()
    }
  }

  DisposableEffect(lifecycleOwner, exoPlayer) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_PAUSE -> {
          if (!currentIsInPipMode && activity?.isInPictureInPictureMode != true) {
            runCatching { exoPlayer.pause() }
          }
        }
        Lifecycle.Event.ON_STOP -> {
          runCatching { exoPlayer.pause() }
        }
        Lifecycle.Event.ON_RESUME -> if (!hasError) runCatching { exoPlayer.play() }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(isBuffering, hasError, activeStreamUrl, reloadTrigger) {
    if (isBuffering && !hasError) {
      showSlowBufferingActions = false
      delay(10_000L)
      if (isBuffering && !hasError) showSlowBufferingActions = true
    } else {
      showSlowBufferingActions = false
    }
  }

  LaunchedEffect(isPlaying, isBuffering, hasError, hasRenderedFirstFrame, videoHeightPx, activeStreamUrl, preferSoftwareVideo) {
    if (
      isPlaying &&
      !isBuffering &&
      !hasError &&
      !hasRenderedFirstFrame &&
      videoHeightPx == 0 &&
      !videoFallbackTriedForUrl &&
      !preferSoftwareVideo
    ) {
      delay(2_200L)
      if (!hasRenderedFirstFrame && videoHeightPx == 0 && !hasError && !videoFallbackTriedForUrl && !preferSoftwareVideo) {
        ExoPlayerSupport.markSoftwareVideoPreferred(currentStreamUrl)
        videoFallbackTriedForUrl = true
        pendingDecoderSwitchDelay = true
        preferSoftwareVideo = true
      }
    }
  }

  LaunchedEffect(exoPlayer, activeStreamUrl, reloadTrigger) {
    val isNewUrl = preparedStreamUrl != activeStreamUrl
    if (isNewUrl) {
      val previousUrl = preparedStreamUrl
      if (previousUrl.isNotBlank()) ExoPlayerSupport.recordStreamClosed(previousUrl)
      preparedStreamUrl = activeStreamUrl
      autoRetryCount = 0
      audioFallbackTriedForUrl = false
      videoFallbackTriedForUrl = false
      lastErrorWasRateLimit = false
      hasRenderedFirstFrame = false
      videoHeightPx = 0
      val shouldPreferSwVideo = ExoPlayerSupport.prefersSoftwareVideo(activeStreamUrl)
      if (preferSoftwareVideo != shouldPreferSwVideo) {
        pendingDecoderSwitchDelay = true
        preferSoftwareVideo = shouldPreferSwVideo
        return@LaunchedEffect
      }
      forceHlsMime = false
      forceTsMime = false
      useM3u8Fallback = false
      positionMs = 0L
      durationMs = 0L
      resumePositionMs = 0L
      val cooldownMs = ExoPlayerSupport.remainingHostCooldownMs(activeStreamUrl)
      if (cooldownMs > 0L) {
        ExoPlayerSupport.resetHttpConnectionPool()
        delay(cooldownMs)
      }
    } else if (pendingDecoderSwitchDelay) {
      pendingDecoderSwitchDelay = false
      ExoPlayerSupport.cancelAllAndResetHttpConnections()
      delay(1_200L)
    } else if (reloadTrigger > 0) {
      ExoPlayerSupport.cancelAllAndResetHttpConnections()
      delay(if (lastErrorWasRateLimit) 2_500L else (autoRetryCount.coerceAtLeast(1) * 300L).coerceAtMost(900L))
      lastErrorWasRateLimit = false
    }
    hasRenderedFirstFrame = false
    videoHeightPx = 0
    isBuffering = true
    showSlowBufferingActions = false
    hasError = false
    errorDetails = null
    resolutionLabel = null
    val effectiveUrl =
      if (useM3u8Fallback) ExoPlayerSupport.rewriteTsToM3u8(activeStreamUrl) ?: activeStreamUrl
      else activeStreamUrl
    val mediaItem =
      ExoPlayerSupport.buildStreamMediaItem(
        url = effectiveUrl,
        forceHlsMime = forceHlsMime,
        forceTsMime = forceTsMime,
      )
    val startPos = resumePositionMs
    runCatching {
      ExoPlayerSupport.resetAudioTrackSelection(exoPlayer)
      if (startPos > 0L) exoPlayer.setMediaItem(mediaItem, startPos)
      else exoPlayer.setMediaItem(mediaItem, true)
      exoPlayer.prepare()
      exoPlayer.playWhenReady = true
    }.onFailure { err ->
      isBuffering = false
      hasError = true
      errorDetails = err.localizedMessage ?: "Playback error"
    }
  }

  LaunchedEffect(exoPlayer, isPlaying, activeStreamUrl) {
    var lastSavedPosMs = -1L
    while (true) {
      val pos = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(0L)
      val buf = runCatching { exoPlayer.bufferedPosition.coerceAtLeast(0L) }.getOrDefault(0L)
      val dur = runCatching { exoPlayer.duration.takeIf { it > 0L } ?: 0L }.getOrDefault(0L)
      positionMs = pos
      bufferedPositionMs = buf
      durationMs = dur
      if (dur > 15_000L && pos >= 5_000L && (lastSavedPosMs < 0L || kotlin.math.abs(pos - lastSavedPosMs) >= 5_000L)) {
        lastSavedPosMs = pos
        currentOnSaveProgress(pos, dur)
      }
      delay(400L)
    }
  }

  LaunchedEffect(showResumeBanner) {
    if (showResumeBanner) {
      delay(3_500L)
      showResumeBanner = false
    }
  }

  LaunchedEffect(isBuffering) {
    if (!isBuffering) {
      liveSpeedBps = -1L
      return@LaunchedEffect
    }
    val uid = Process.myUid()
    var prevBytes = runCatching { TrafficStats.getUidRxBytes(uid) }.getOrDefault(TrafficStats.UNSUPPORTED.toLong())
    var prevTime = System.currentTimeMillis()
    liveSpeedBps = if (prevBytes >= 0L) 0L else -1L
    while (isBuffering) {
      delay(500)
      val nowBytes = runCatching { TrafficStats.getUidRxBytes(uid) }.getOrDefault(TrafficStats.UNSUPPORTED.toLong())
      val nowTime = System.currentTimeMillis()
      val dt = (nowTime - prevTime).coerceAtLeast(1L)
      liveSpeedBps =
        if (prevBytes >= 0L && nowBytes >= prevBytes) ((nowBytes - prevBytes) * 1000L) / dt
        else -1L
      prevBytes = nowBytes
      prevTime = nowTime
    }
  }

  LaunchedEffect(selectedQualityTier, exoPlayer) {
    runCatching { ExoPlayerSupport.applyVideoQualityTier(exoPlayer, selectedQualityTier) }
  }

  LaunchedEffect(exoPlayer, userSettings.preferredAudioCode, userSettings.preferredSubtitleCode) {
    runCatching {
      ExoPlayerSupport.applyMediaPreferences(
        player = exoPlayer,
        preferredAudioCode = userSettings.preferredAudioCode,
        preferredSubtitleCode = userSettings.preferredSubtitleCode,
      )
    }
  }

  LaunchedEffect(playbackSpeed, exoPlayer) {
    runCatching { exoPlayer.setPlaybackSpeed(playbackSpeed) }
  }

  LaunchedEffect(showLockHint) {
    if (showLockHint) {
      delay(3_000L)
      showLockHint = false
    }
  }

  val anyDialogOpen =
    showAspectDialog ||
      showQualityDialog ||
      showServersDialog ||
      showSpeedDialog ||
      showAudioDialog ||
      showSubtitlesDialog ||
      showSettingsDialog ||
      showSleepTimerDialog

  LaunchedEffect(showControls, controlsActivityTick, isPlaying, hasError, anyDialogOpen, isScreenLocked, isTvDevice) {
    if (showControls && isPlaying && !hasError && !anyDialogOpen && !isScreenLocked) {
      delay(if (isTvDevice) 7_000L else 5_000L)
      showControls = false
    }
  }

  LaunchedEffect(showSettingsDialog, settingsActivityTick, hasError, isScreenLocked, isTvDevice) {
    if (showSettingsDialog && !hasError && !isScreenLocked) {
      delay(if (isTvDevice) 10_000L else 8_000L)
      showSettingsDialog = false
      settingsPage = PlayerSettingsPage.ROOT
    }
  }

  BackHandler(enabled = showSettingsDialog) {
    if (settingsPage != PlayerSettingsPage.ROOT) {
      settingsPage = PlayerSettingsPage.ROOT
      settingsActivityTick++
    } else {
      showSettingsDialog = false
    }
  }

  LaunchedEffect(showControls, hasError, isScreenLocked, isTvDevice, anyDialogOpen) {
    if (showControls && !hasError && !isScreenLocked && isTvDevice && !anyDialogOpen) {
      delay(60L)
      runCatching { playPauseFocusRequester.requestFocus() }
    }
  }

  Box(
    modifier =
      modifier
        .background(Color.Black)
        .onPreviewKeyEvent { keyEvent ->
          if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
          if (isScreenLocked) {
            showLockHint = true
            return@onPreviewKeyEvent false
          }
          if (hasError || anyDialogOpen) return@onPreviewKeyEvent false
          if (!showControls) {
            when (keyEvent.key) {
              Key.DirectionCenter, Key.Enter, Key.NumPadEnter,
              Key.DirectionUp, Key.DirectionDown -> {
                showControls = true
                controlsActivityTick++
                true
              }
              Key.DirectionLeft -> {
                showControls = true
                controlsActivityTick++
                if (durationMs > 0L) {
                  val target = (positionMs - 10_000L).coerceAtLeast(0L)
                  positionMs = target
                  exoPlayer.seekTo(target)
                }
                true
              }
              Key.DirectionRight -> {
                showControls = true
                controlsActivityTick++
                if (durationMs > 0L) {
                  val target = (positionMs + 10_000L).coerceAtMost(durationMs)
                  positionMs = target
                  exoPlayer.seekTo(target)
                }
                true
              }
              Key.MediaPlayPause -> {
                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                showControls = true
                controlsActivityTick++
                true
              }
              else -> false
            }
          } else {
            when (keyEvent.key) {
              Key.MediaPlayPause -> {
                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                controlsActivityTick++
                true
              }
              Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight,
              Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> {
                controlsActivityTick++
                false
              }
              else -> false
            }
          }
        }
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
        ) {
          if (isScreenLocked) {
            showLockHint = !showLockHint
          } else {
            controlsActivityTick++
            showControls = !showControls
          }
        }
        .testTag("vod_unified_player_surface"),
  ) {
    val useTextureView = !isTvDevice || hdrEnabled
    key(useTextureView) {
      AndroidView(
        factory = { ctx ->
          val playerView =
            if (useTextureView) {
              LayoutInflater.from(ctx).inflate(R.layout.player_view_texture, null, false) as PlayerView
            } else {
              PlayerView(ctx).apply { useController = false }
            }
          playerView.apply {
            useController = false
            layoutParams =
              FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
              )
            player = exoPlayer
            if (useTextureView) {
              applyHdrEffectToPlayerView(this, hdrEnabled, hdrColorFilter, hdrPaint)
            }
          }
        },
        update = { playerView ->
          playerView.player = exoPlayer
          playerView.resizeMode = resizeMode
          ExoPlayerSupport.applySubtitleStyling(playerView.subtitleView, userSettings.subtitleStyle)
          if (showControls && !hasError && !isScreenLocked) {
            playerView.subtitleView?.setBottomPaddingFraction(
              (if (isTvDevice) 0.16f else 0.18f),
            )
          }
          if (useTextureView) {
            applyHdrEffectToPlayerView(playerView, hdrEnabled, hdrColorFilter, hdrPaint)
          }
        },
        onRelease = { playerView -> playerView.player = null },
        modifier = Modifier.fillMaxSize(),
      )
    }

    if (isBuffering && !hasError) {
      Column(
        modifier = Modifier.align(Alignment.Center).padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CircularProgressIndicator(
          color = Color.White,
          trackColor = Color.White.copy(alpha = 0.14f),
          strokeWidth = 2.6.dp,
          modifier = Modifier.size(34.dp),
        )
        Text(
          text =
            if (liveSpeedBps >= 0L) formatNetworkSpeed(liveSpeedBps)
            else stringResource(id = R.string.buffering),
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium, fontSize = 12.sp),
          color = Color.White.copy(alpha = 0.88f),
        )
        if (showSlowBufferingActions) {
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = {
                ExoPlayerSupport.cancelAllAndResetHttpConnections()
                triedServerIds = emptySet()
                autoRetryCount = 0
                forceHlsMime = false
                forceTsMime = false
                useM3u8Fallback = false
                reloadTrigger++
              },
              colors = ButtonDefaults.buttonColors(containerColor = CrimsonBroadcast),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(id = R.string.retry), maxLines = 1, softWrap = false)
            }
            Button(
              onClick = { openExternalStreamPlayer(context, activeStreamUrl) },
              colors = ButtonDefaults.buttonColors(containerColor = CyanSport.copy(alpha = 0.85f)),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("VLC", maxLines = 1, softWrap = false)
            }
          }
        }
      }
    }

    if (hasError) {
      Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.86f)),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.WarningAmber,
            contentDescription = null,
            tint = GoldAccent,
            modifier = Modifier.size(26.dp),
          )
          Text(
            text = stringResource(id = R.string.stream_error),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            textAlign = TextAlign.Center,
          )
          errorDetails?.takeIf { it.isNotBlank() }?.let { code ->
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color.White.copy(alpha = 0.08f),
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            ) {
              Text(
                text = code,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = {
                ExoPlayerSupport.cancelAllAndResetHttpConnections()
                triedServerIds = emptySet()
                autoRetryCount = 0
                forceHlsMime = false
                forceTsMime = false
                useM3u8Fallback = false
                reloadTrigger++
              },
              colors = ButtonDefaults.buttonColors(containerColor = CrimsonBroadcast),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text(stringResource(id = R.string.retry), style = MaterialTheme.typography.labelMedium)
            }
            Button(
              onClick = { openExternalStreamPlayer(context, activeStreamUrl) },
              colors = ButtonDefaults.buttonColors(containerColor = CyanSport.copy(alpha = 0.85f)),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text("VLC", style = MaterialTheme.typography.labelMedium)
            }
            if (availableServers.size > 1) {
              Button(
                onClick = { showServersDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianSurfaceElevated),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 48.dp),
              ) {
                Icon(Icons.Filled.Dns, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Servers", style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }
    }

    AnimatedVisibility(
      visible = isScreenLocked && showLockHint && !isInPipMode,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(50.dp),
        color = Color(0xE010121E),
        border = BorderStroke(1.5.dp, CyanSport.copy(alpha = 0.7f)),
        shadowElevation = 8.dp,
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50.dp))
            .clickable {
              isScreenLocked = false
              showLockHint = false
              showControls = true
            },
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Filled.LockOpen, contentDescription = "Unlock", tint = CyanSport, modifier = Modifier.size(20.dp))
          Text(
            text = "شاشە قوفلکرییە • ڤەکرن (Unlock)",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
          )
        }
      }
    }

    if (sleepTimerRemainingSec != null && sleepTimerRemainingSec > 0 && !isInPipMode && !hasError) {
      Surface(
        shape = RoundedCornerShape(50.dp),
        color = Color(0xCC12141F),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.75f)),
        modifier =
          Modifier
            .align(Alignment.TopEnd)
            .padding(top = if (isFullscreen) 14.dp else 8.dp, end = 14.dp)
            .clickable { showSleepTimerDialog = true },
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(Icons.Filled.Bedtime, contentDescription = "Sleep Timer", tint = GoldAccent, modifier = Modifier.size(14.dp))
          Text(
            text = formatSleepTimerCountdown(sleepTimerRemainingSec),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
          )
        }
      }
    }

    AnimatedVisibility(
      visible = showControls && !hasError && !isScreenLocked && !isInPipMode,
      enter = fadeIn(animationSpec = tween(180)),
      exit = fadeOut(animationSpec = tween(180)),
      modifier = Modifier.fillMaxSize(),
    ) {
      val aspectPillLabel =
        when (resizeMode) {
          AspectRatioFrameLayout.RESIZE_MODE_FILL -> "FILL"
          AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> "ZOOM"
          else -> "FIT"
        }
      val qualityPillLabel =
        resolutionLabel?.takeIf { it.isNotBlank() }
          ?: vod.qualityBadge.takeIf { it.isNotBlank() }
          ?: "HD"
      val serverPillLabel =
        selectedServer?.name?.trim()?.takeIf { it.isNotBlank() }
          ?: if (availableServers.size > 1) "Server 1" else ""
      val speedPillLabel =
        if (playbackSpeed == 1.0f || playbackSpeed == 2.0f) "${playbackSpeed.toInt()}.0x"
        else "${playbackSpeed}x"

      CinemaVodPlayerOverlay(
        title = activeTitle,
        subtitle = subtitle,
        isPlaying = isPlaying,
        isFullscreen = isFullscreen,
        isTvDevice = isTvDevice,
        speedLabel = speedPillLabel,
        aspectLabel = aspectPillLabel,
        qualityLabel = qualityPillLabel,
        serverLabel = serverPillLabel,
        hasSubtitlesActive = subtitleTracks.any { it.isSelected },
        positionMs = positionMs,
        bufferedPositionMs = bufferedPositionMs,
        durationMs = durationMs,
        playPauseFocusRequester = playPauseFocusRequester,
        onUserActivity = {
          controlsActivityTick++
          showControls = true
        },
        onBack = {
          if (isFullscreen) onExitFullscreen() else onToggleFullscreen()
        },
        onOpenSpeed = { showSpeedDialog = true },
        onCycleAspect = {
          resizeMode =
            when (resizeMode) {
              AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_FILL
              AspectRatioFrameLayout.RESIZE_MODE_FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
              else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
            }
        },
        onOpenQuality = { showQualityDialog = true },
        onOpenServers = { showServersDialog = true },
        onOpenSubtitles = { showSubtitlesDialog = true },
        onOpenSettings = {
          showControls = false
          settingsPage = PlayerSettingsPage.ROOT
          settingsActivityTick++
          showSettingsDialog = true
        },
        onRewind10 = {
          if (durationMs > 0L) {
            val target = (positionMs - 10_000L).coerceAtLeast(0L)
            positionMs = target
            exoPlayer.seekTo(target)
          } else {
            runCatching { exoPlayer.seekBack() }
          }
        },
        onTogglePlayPause = {
          if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
        },
        onForward10 = {
          if (durationMs > 0L) {
            val target = (positionMs + 10_000L).coerceAtMost(durationMs)
            positionMs = target
            exoPlayer.seekTo(target)
          } else {
            runCatching { exoPlayer.seekForward() }
          }
        },
        onSeekTo = { target ->
          positionMs = target
          exoPlayer.seekTo(target)
        },
      )
    }

    // Frosted glass Settings popup (TV only; Phone uses classic PlayerQuickSettingsDialog below)
    AnimatedVisibility(
      visible = isTvDevice && showSettingsDialog && !hasError && !isScreenLocked && !isInPipMode,
      enter = fadeIn(animationSpec = tween(180)),
      exit = fadeOut(animationSpec = tween(150)),
      modifier = Modifier.fillMaxSize(),
    ) {
      val aspectShortLabel =
        when (resizeMode) {
          AspectRatioFrameLayout.RESIZE_MODE_FILL -> "FILL"
          AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> "ZOOM"
          else -> "FIT"
        }
      PlayerSettingsGlassCard(
        activePage = settingsPage,
        onNavigatePage = {
          settingsActivityTick++
          settingsPage = it
        },
        onDismiss = {
          showSettingsDialog = false
          settingsPage = PlayerSettingsPage.ROOT
        },
        onUserActivity = { settingsActivityTick++ },
        isTvDevice = isTvDevice,
        servers = availableServers,
        selectedServerId = selectedServer?.id ?: "primary",
        onSelectServer = { chosen ->
          triedServerIds = emptySet()
          onSelectServerId(chosen.id)
        },
        qualityLabel =
          resolutionLabel?.takeIf { it.isNotBlank() }
            ?: vod.qualityBadge.takeIf { it.isNotBlank() }
            ?: "HD",
        selectedQualityTier = selectedQualityTier,
        videoTracks = videoTracks,
        onSelectQualityTier = { tier -> selectedQualityTier = tier },
        audioTracks = audioTracks,
        preferSoftwareAudio = preferSoftwareAudio,
        onSelectAudioTrack = { track -> ExoPlayerSupport.selectAudioTrack(exoPlayer, track) },
        onResetAutoAudio = { ExoPlayerSupport.resetAudioTrackSelection(exoPlayer) },
        onToggleSoftwareAudio = { useSw ->
          audioFallbackTriedForUrl = false
          preferSoftwareAudio = useSw
        },
        hdrEnabled = hdrEnabled,
        onToggleHdr = { hdrEnabled = !hdrEnabled },
        isPlaying = isPlaying,
        onTogglePlayPause = {
          if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
        },
        onCycleAspect = {
          resizeMode =
            when (resizeMode) {
              AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_FILL
              AspectRatioFrameLayout.RESIZE_MODE_FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
              else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
            }
        },
        aspectLabel = aspectShortLabel,
        isFullscreen = isFullscreen,
        onToggleFullscreen = onToggleFullscreen,
        onLockScreen =
          if (isFullscreen && !isTvDevice) {
            {
              isScreenLocked = true
              showControls = false
              showSettingsDialog = false
              showLockHint = true
            }
          } else null,
        preferSoftwareVideo = preferSoftwareVideo,
        onToggleSoftwareVideo = {
          val nextSw = !preferSoftwareVideo
          if (nextSw) ExoPlayerSupport.markSoftwareVideoPreferred(activeStreamUrl)
          else ExoPlayerSupport.clearSoftwareVideoPreferred(activeStreamUrl)
          pendingDecoderSwitchDelay = true
          preferSoftwareVideo = nextSw
        },
        sleepTimerRemainingSec = sleepTimerRemainingSec,
        onOpenSleepTimer = {
          showSettingsDialog = false
          showSleepTimerDialog = true
        },
        onEnterPip = onEnterPip,
      )
    }

    androidx.compose.animation.AnimatedVisibility(
      visible = showResumeBanner && resumeBannerLabel.isNotBlank() && !hasError && !isInPipMode,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(50.dp),
        color = Color(0xE610121E),
        border = BorderStroke(1.2.dp, CrimsonBroadcast.copy(alpha = 0.8f)),
        shadowElevation = 8.dp,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = CrimsonBroadcast,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text =
              when (language) {
                AppLanguage.ENGLISH -> "Resumed from $resumeBannerLabel"
                AppLanguage.ARABIC -> "استئناف من $resumeBannerLabel"
                else -> "بەردەوامبوون ژ $resumeBannerLabel"
              },
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
          )
        }
      }
    }

    val shouldShowNextCountdown =
      onNextEpisode != null &&
        !hasError &&
        !countdownDismissed &&
        (playbackEnded || (durationMs > 60_000L && positionMs >= durationMs - 10_000L && isPlaying))

    var countdownSeconds by
      remember(vod.id, activeStreamUrl, shouldShowNextCountdown) { mutableIntStateOf(6) }

    LaunchedEffect(shouldShowNextCountdown, vod.id, activeStreamUrl) {
      if (shouldShowNextCountdown) {
        runCatching { nextEpisodeFocusRequester.requestFocus() }
        for (sec in 6 downTo 1) {
          countdownSeconds = sec
          delay(1_000L)
        }
        if (!countdownDismissed) {
          onNextEpisode?.invoke()
        }
      }
    }

    androidx.compose.animation.AnimatedVisibility(
      visible = shouldShowNextCountdown && !isInPipMode,
      enter = fadeIn(animationSpec = tween(220)),
      exit = fadeOut(animationSpec = tween(180)),
      modifier =
        Modifier
          .align(Alignment.BottomEnd)
          .padding(
            end = 20.dp,
            bottom = if (showControls && !isScreenLocked) 98.dp else 22.dp,
          ),
    ) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xEC12141F),
        border = BorderStroke(1.4.dp, CrimsonBroadcast.copy(alpha = 0.85f)),
        shadowElevation = 12.dp,
        modifier = Modifier.width(300.dp).testTag("vod_next_episode_countdown"),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = nextEpisodeLabel.ifBlank { "Next Episode" },
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Surface(
              shape = CircleShape,
              color = CrimsonBroadcast.copy(alpha = 0.22f),
              border = BorderStroke(1.dp, CrimsonBroadcast),
            ) {
              Text(
                text = "${countdownSeconds}s",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = { onNextEpisode?.invoke() },
              colors = ButtonDefaults.buttonColors(containerColor = CrimsonBroadcast),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier =
                Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .focusRequester(nextEpisodeFocusRequester)
                  .testTag("vod_next_countdown_play_now"),
            ) {
              Icon(Icons.Filled.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text =
                  when (language) {
                    AppLanguage.ENGLISH -> "Play Now"
                    AppLanguage.ARABIC -> "تشغيل الآن"
                    else -> "نها ببینە"
                  },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
              )
            }
            Button(
              onClick = { countdownDismissed = true },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = ObsidianSurfaceElevated,
                  contentColor = TextPrimary,
                ),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier =
                Modifier
                  .heightIn(min = 48.dp)
                  .testTag("vod_next_countdown_cancel"),
            ) {
              Text(
                text =
                  when (language) {
                    AppLanguage.ENGLISH -> "Cancel"
                    AppLanguage.ARABIC -> "إلغاء"
                    else -> "پاشگەزبوون"
                  },
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }

  if (showAspectDialog) {
    AspectRatioDialog(
      resizeMode = resizeMode,
      onSelectMode = { resizeMode = it },
      onDismiss = { showAspectDialog = false },
    )
  }

  if (showQualityDialog) {
    StreamQualityDialog(
      title = activeTitle,
      selectedTier = selectedQualityTier,
      resolutionLabel = resolutionLabel,
      fallbackQuality = vod.qualityBadge.ifBlank { "HD" },
      isVodMode = true,
      videoTracks = videoTracks,
      audioTracks = audioTracks,
      onSelectTier = { tier -> selectedQualityTier = tier },
      onOpenAudioTracks = { showAudioDialog = true },
      onReloadStream = { reloadTrigger++ },
      onDismiss = { showQualityDialog = false },
    )
  }

  if (showServersDialog) {
    StreamServersDialog(
      language = language,
      servers = availableServers,
      selectedServerId = selectedServer?.id ?: "primary",
      onSelectServer = { chosen ->
        triedServerIds = emptySet()
        onSelectServerId(chosen.id)
        showServersDialog = false
      },
      onDismiss = { showServersDialog = false },
    )
  }

  if (showSpeedDialog) {
    PlaybackSpeedDialog(
      currentSpeed = playbackSpeed,
      onSelectSpeed = { spd -> playbackSpeed = spd },
      onDismiss = { showSpeedDialog = false },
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

  if (showSubtitlesDialog) {
    SubtitlesTracksDialog(
      subtitleTracks = subtitleTracks,
      onSelectTrack = { track -> ExoPlayerSupport.selectSubtitleTrack(exoPlayer, track) },
      onDisableSubtitles = { ExoPlayerSupport.disableSubtitleTracks(exoPlayer) },
      onResetAuto = { ExoPlayerSupport.resetSubtitleTrackSelection(exoPlayer) },
      onOpenAudioTracks = { showAudioDialog = true },
      onDismiss = { showSubtitlesDialog = false },
    )
  }

  if (showSettingsDialog && !isTvDevice && !isInPipMode) {
    PlayerQuickSettingsDialog(
      hdrEnabled = hdrEnabled,
      isTvDevice = false,
      preferSoftwareVideo = preferSoftwareVideo,
      nextEpisodeLabel = nextEpisodeLabel,
      sleepTimerRemainingSec = sleepTimerRemainingSec,
      onOpenAudioTracks = { showAudioDialog = true },
      onOpenAspectRatio = { showAspectDialog = true },
      onToggleHdr = { hdrEnabled = !hdrEnabled },
      onToggleDecoder = {
        val nextSw = !preferSoftwareVideo
        if (nextSw) ExoPlayerSupport.markSoftwareVideoPreferred(activeStreamUrl)
        else ExoPlayerSupport.clearSoftwareVideoPreferred(activeStreamUrl)
        pendingDecoderSwitchDelay = true
        preferSoftwareVideo = nextSw
      },
      onNextEpisode = onNextEpisode,
      onOpenSleepTimer = { showSleepTimerDialog = true },
      onEnterPip = onEnterPip,
      onLockScreen =
        if (isFullscreen) {
          {
            isScreenLocked = true
            showControls = false
            showSettingsDialog = false
            showLockHint = true
          }
        } else {
          null
        },
      onOpenExternalVlc = { openExternalStreamPlayer(context, activeStreamUrl) },
      onReloadStream = { reloadTrigger++ },
      onDismiss = { showSettingsDialog = false },
    )
  }

  if (showSleepTimerDialog && !isInPipMode) {
    SleepTimerDialog(
      remainingSec = sleepTimerRemainingSec,
      onSelectMinutes = onSetSleepTimerMinutes,
      onDismiss = { showSleepTimerDialog = false },
    )
  }
}
