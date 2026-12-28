package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.RenderEffect
import android.net.TrafficStats
import android.net.Uri
import android.os.Build
import android.os.Process
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.TextureView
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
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
import com.example.model.AppIconsConfig
import com.example.model.AppLanguage
import com.example.model.ChannelCategory
import com.example.model.ChannelCategoryOrder
import com.example.model.CustomChannelPackage
import com.example.model.EpgScheduleResolver
import com.example.model.MatchFixture
import com.example.model.MatchStatus
import com.example.model.StreamServerOption
import com.example.model.TvChannel
import com.example.model.TvProgram
import com.example.model.UserSettingsState
import com.example.model.VodItem
import com.example.model.localizedLabel
import com.example.model.localizedTitle
import com.example.player.ExoPlayerSupport
import com.example.player.StreamAudioTrackInfo
import com.example.player.StreamQualityTier
import com.example.player.StreamVideoTrackInfo
import com.example.ui.MainNavTab
import com.example.ui.components.CategoryPackageLogoBadge
import com.example.ui.components.ChannelEmblem
import com.example.ui.components.LivePulseDot
import com.example.ui.components.ModernIptvBottomDock
import com.example.ui.components.StreamServersDialog
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonBroadcast
import com.example.ui.theme.CyanSport
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.rememberIsTvDevice
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun LivePlayerScreen(
  channel: TvChannel?,
  vodItem: VodItem? = null,
  language: AppLanguage = AppLanguage.BADINI,
  initialCategory: ChannelCategory = ChannelCategory.ALL,
  initialCustomPackageId: String? = null,
  customPackages: List<CustomChannelPackage> = emptyList(),
  builtInPackageOverrides: Map<ChannelCategory, CustomChannelPackage> = emptyMap(),
  allChannels: List<TvChannel>,
  vodList: List<VodItem> = emptyList(),
  favoriteIds: Set<String>,
  iconsConfig: AppIconsConfig = AppIconsConfig(),
  categoryOrderCsv: String = "",
  isFullscreen: Boolean,
  onToggleFullscreen: () -> Unit,
  onSetFullscreen: (Boolean) -> Unit,
  onBack: () -> Unit,
  onSelectChannel: (TvChannel) -> Unit,
  onSelectVod: (VodItem) -> Unit = {},
  onToggleFavorite: (String) -> Unit,
  onNextChannel: () -> Unit,
  onPreviousChannel: () -> Unit,
  onNextVod: () -> Unit = {},
  onPreviousVod: () -> Unit = {},
  userSettings: UserSettingsState = UserSettingsState(),
  hasCustomChannelOrder: Boolean = false,
  onMoveChannelOrder: (String, String) -> Unit = { _, _ -> },
  onResetChannelOrder: () -> Unit = {},
  matches: List<MatchFixture> = emptyList(),
  onWatchMatch: (MatchFixture) -> Unit = {},
  onRefreshChannels: () -> Unit = {},
  onRefreshMatches: () -> Unit = {},
  onSelectBottomTab: (MainNavTab) -> Unit = {},
  epgPrograms: List<TvProgram> = emptyList(),
  isInPipMode: Boolean = false,
  onEnterPip: () -> Unit = {},
  sleepTimerRemainingSec: Int? = null,
  onSetSleepTimerMinutes: (Int) -> Unit = {},
) {
  val activeMediaId = vodItem?.id ?: channel?.id.orEmpty()
  val primaryStreamUrl = vodItem?.streamUrl ?: channel?.streamUrl.orEmpty()
  val isVodMode = vodItem != null
  if (primaryStreamUrl.isBlank()) return

  val activeQuality = vodItem?.qualityBadge ?: channel?.qualityBadge ?: "FHD"
  val availableServers =
    remember(
      activeMediaId,
      primaryStreamUrl,
      activeQuality,
      channel?.backupServers,
      vodItem?.backupServers,
    ) {
      val primary =
        StreamServerOption(
          id = "primary",
          name = "Server ${activeQuality.ifBlank { "HD" }}",
          streamUrl = primaryStreamUrl,
          isCustom = false,
        )
      val adminServers =
        (if (isVodMode) vodItem?.backupServers else channel?.backupServers)
          .orEmpty()
          .map { it.copy(isCustom = false) }
      listOf(primary) + adminServers
    }
  var selectedServerId by remember(activeMediaId) { mutableStateOf("primary") }
  var triedServerIds by remember(activeMediaId) { mutableStateOf<Set<String>>(emptySet()) }
  val selectedServer =
    availableServers.firstOrNull { it.id == selectedServerId } ?: availableServers.first()
  val activeStreamUrl = selectedServer.streamUrl
  val currentAvailableServers by rememberUpdatedState(availableServers)
  val currentSelectedServerId by rememberUpdatedState(selectedServer.id)

  val activeTitle =
    when {
      vodItem != null -> vodItem.localizedTitle(language)
      channel != null -> channel.nameKu
      else -> ""
    }
  val context = LocalContext.current
  val view = LocalView.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val activity = remember(context) { context.findActivity() }
  val isTvDevice = rememberIsTvDevice()

  var isPlaying by remember { mutableStateOf(true) }
  var isBuffering by remember { mutableStateOf(true) }
  var showSlowBufferingActions by remember { mutableStateOf(false) }
  var hasError by remember { mutableStateOf(false) }
  var errorDetails by remember { mutableStateOf<String?>(null) }
  var isMuted by remember { mutableStateOf(false) }
  var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
  var showControls by remember { mutableStateOf(!isTvDevice || isVodMode) }
  var showSettingsPopup by remember { mutableStateOf(false) }
  var settingsPage by remember { mutableStateOf(PlayerSettingsPage.ROOT) }
  var settingsActivityTick by remember { mutableIntStateOf(0) }
  var reloadTrigger by remember { mutableIntStateOf(0) }
  var autoRetryCount by remember { mutableIntStateOf(0) }
  var forceHlsMime by remember { mutableStateOf(false) }
  var forceTsMime by remember { mutableStateOf(false) }
  var useM3u8Fallback by remember { mutableStateOf(false) }
  var preferSoftwareAudio by remember { mutableStateOf(true) }
  var audioFallbackTriedForUrl by remember { mutableStateOf(false) }
  var preferSoftwareVideo by remember {
    mutableStateOf(ExoPlayerSupport.prefersSoftwareVideo(activeStreamUrl))
  }
  var videoFallbackTriedForUrl by remember { mutableStateOf(false) }
  var pendingDecoderSwitchDelay by remember { mutableStateOf(false) }
  var lastErrorWasRateLimit by remember { mutableStateOf(false) }
  var hasRenderedFirstFrame by remember { mutableStateOf(false) }
  var videoHeightPx by remember { mutableIntStateOf(0) }
  var resolutionLabel by remember { mutableStateOf<String?>(null) }
  var selectedQualityTier by remember { mutableStateOf(StreamQualityTier.FHD_1080) }
  var videoTracks by remember { mutableStateOf<List<StreamVideoTrackInfo>>(emptyList()) }
  var audioTracks by remember { mutableStateOf<List<StreamAudioTrackInfo>>(emptyList()) }
  var switcherCategory by remember { mutableStateOf(initialCategory) }
  var showAspectDialog by remember { mutableStateOf(false) }
  var showQualityDialog by remember { mutableStateOf(false) }
  var showServersDialog by remember { mutableStateOf(false) }
  var showSpeedDialog by remember { mutableStateOf(false) }
  var showAudioDialog by remember { mutableStateOf(false) }
  var showSleepTimerDialog by remember { mutableStateOf(false) }
  var showFullEpgGuide by remember { mutableStateOf(false) }
  var isMultiViewEnabled by remember { mutableStateOf(false) }
  var secondaryMultiViewChannel by remember { mutableStateOf<TvChannel?>(null) }
  var multiViewActiveAudioSlot by remember { mutableIntStateOf(0) }
  var showSecondaryChannelPicker by remember { mutableStateOf(false) }
  var isScreenLocked by remember { mutableStateOf(false) }
  var showLockHint by remember { mutableStateOf(false) }
  var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
  var hdrEnabled by remember { mutableStateOf(false) }
  var positionMs by remember { mutableLongStateOf(0L) }
  var durationMs by remember { mutableLongStateOf(0L) }
  var liveBufferedMs by remember { mutableLongStateOf(0L) }
  var liveSpeedBps by remember { mutableLongStateOf(-1L) }
  var resumePositionMs by remember { mutableLongStateOf(0L) }
  var preparedStreamUrl by remember { mutableStateOf("") }

  val currentStreamUrl by rememberUpdatedState(activeStreamUrl)
  val currentIsMuted by rememberUpdatedState(isMuted)
  val currentIsVodMode by rememberUpdatedState(isVodMode)
  val currentIsInPipMode by rememberUpdatedState(isInPipMode)
  val currentMultiViewPrimaryAudioActive by rememberUpdatedState(
    !isVodMode && isMultiViewEnabled && multiViewActiveAudioSlot != 0
  )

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
        )
      )
    saturation.postConcat(contrastAndWarmth)
    ColorMatrixColorFilter(saturation)
  }
  val hdrPaint = remember(hdrColorFilter) {
    Paint(Paint.ANTI_ALIAS_FLAG).apply { colorFilter = hdrColorFilter }
  }

  var showChannelDrawer by remember { mutableStateOf(false) }
  var drawerSelectedCategory by remember { mutableStateOf(initialCategory) }
  var drawerCustomPackageId by remember { mutableStateOf(initialCustomPackageId) }
  var switcherCustomPackageId by remember { mutableStateOf(initialCustomPackageId) }
  LaunchedEffect(initialCategory, initialCustomPackageId) {
    switcherCategory = initialCategory
    drawerSelectedCategory = initialCategory
    switcherCustomPackageId = initialCustomPackageId
    drawerCustomPackageId = initialCustomPackageId
  }
  val drawerCategories =
    remember(categoryOrderCsv, builtInPackageOverrides) {
      listOf(ChannelCategory.ALL) +
        ChannelCategoryOrder.resolveVisible(categoryOrderCsv, builtInPackageOverrides) +
        listOf(ChannelCategory.FAVORITES)
    }

  fun stepDrawerCategory(delta: Int) {
    drawerCustomPackageId = null
    val curIdx = drawerCategories.indexOf(drawerSelectedCategory).coerceAtLeast(0)
    val nextIdx = (curIdx + delta + drawerCategories.size) % drawerCategories.size
    drawerSelectedCategory = drawerCategories[nextIdx]
  }

  var osdVisible by remember { mutableStateOf(false) }
  var osdChannelNumber by remember { mutableStateOf<Int?>(null) }
  var controlsActivityTick by remember { mutableIntStateOf(0) }
  var overlayHasFocus by remember { mutableStateOf(false) }
  val dpadFocusRequester = remember { FocusRequester() }
  val playPauseFocusRequester = remember { FocusRequester() }
  val qualityFocusRequester = remember { FocusRequester() }
  val serversFocusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) {
    runCatching { dpadFocusRequester.requestFocus() }
  }

  LaunchedEffect(channel?.id) {
    if (channel != null) {
      val idx = allChannels.indexOfFirst { it.id == channel.id }
      osdChannelNumber = if (idx >= 0) idx + 1 else null
      osdVisible = true
      delay(if (isTvDevice) 3400L else 2600L)
      osdVisible = false
    }
  }

  BackHandler {
    when {
      isScreenLocked -> showLockHint = true
      showSecondaryChannelPicker -> showSecondaryChannelPicker = false
      showSleepTimerDialog -> showSleepTimerDialog = false
      showSettingsPopup -> {
        if (settingsPage != PlayerSettingsPage.ROOT) {
          settingsPage = PlayerSettingsPage.ROOT
          settingsActivityTick++
        } else {
          showSettingsPopup = false
        }
      }
      showChannelDrawer -> showChannelDrawer = false
      isMultiViewEnabled -> isMultiViewEnabled = false
      isFullscreen && !isTvDevice && !isVodMode -> onSetFullscreen(false)
      else -> onBack()
    }
  }

  DisposableEffect(isFullscreen, activity) {
    val window = activity?.window
    window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    if (activity != null && window != null) {
      val controller = WindowCompat.getInsetsController(window, view)
      if (isFullscreen) {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        controller.systemBarsBehavior =
          WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
      } else {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        controller.show(WindowInsetsCompat.Type.systemBars())
      }
    }
    onDispose {
      window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      if (activity != null && window != null) {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        WindowCompat.getInsetsController(window, view)
          .show(WindowInsetsCompat.Type.systemBars())
      }
    }
  }

  val exoPlayer = remember(context.applicationContext, preferSoftwareAudio, preferSoftwareVideo, isVodMode) {
    ExoPlayerSupport.buildStreamingExoPlayer(
      context = context.applicationContext,
      preferSoftwareAudio = preferSoftwareAudio,
      preferSoftwareVideo = preferSoftwareVideo,
      isVod = isVodMode,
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
              exoPlayer.volume = if (currentIsMuted || currentMultiViewPrimaryAudioActive) 0f else 1f
            }
            Player.STATE_ENDED -> {
              isBuffering = false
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
          exoPlayer.volume = if (currentIsMuted || currentMultiViewPrimaryAudioActive) 0f else 1f
          videoTracks = ExoPlayerSupport.extractVideoTrackInfos(tracks)
          audioTracks = ExoPlayerSupport.extractAudioTrackInfos(tracks)
          if (!videoFallbackTriedForUrl && !preferSoftwareVideo && ExoPlayerSupport.hasUnplayableVideoTrack(tracks)) {
            ExoPlayerSupport.markSoftwareVideoPreferred(currentStreamUrl)
            videoFallbackTriedForUrl = true
            pendingDecoderSwitchDelay = true
            preferSoftwareVideo = true
          }
        }

        override fun onPlayerError(error: PlaybackException) {
          val streamUrlNow = currentStreamUrl
          val vodModeNow = currentIsVodMode
          if (vodModeNow) {
            resumePositionMs = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(0L)
          }
          if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
            runCatching {
              exoPlayer.seekToDefaultPosition()
              exoPlayer.prepare()
            }
            return
          }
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
              selectedServerId = nextServer.id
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
            if (trySwitchToNextBackupServer()) {
              return
            }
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
            if (vodModeNow) {
              // Movies/VOD are most often HLS disguised without .m3u8 before raw MPEG-TS.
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
            } else {
              if (!isCurrentTs && !forceTsMime) {
                forceTsMime = true
                forceHlsMime = false
                reloadTrigger++
                return
              }
              if (!forceHlsMime && !useM3u8Fallback) {
                val alt = ExoPlayerSupport.rewriteTsToM3u8(streamUrlNow)
                if (alt != null) {
                  useM3u8Fallback = true
                }
                forceTsMime = false
                forceHlsMime = true
                reloadTrigger++
                return
              }
            }
          }
          if (ExoPlayerSupport.isConnectionResetOrNetworkError(error)) {
            ExoPlayerSupport.resetHttpConnectionPool()
          }
          if (isCurrentTs && !useM3u8Fallback) {
            val alt = ExoPlayerSupport.rewriteTsToM3u8(streamUrlNow)
            if (alt != null) {
              useM3u8Fallback = true
              forceTsMime = false
              forceHlsMime = true
              reloadTrigger++
              return
            }
          }
          if (!ExoPlayerSupport.isNonRetryableHttpError(error) && autoRetryCount < 2) {
            autoRetryCount++
            reloadTrigger++
            return
          }
          if (trySwitchToNextBackupServer()) {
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
        Lifecycle.Event.ON_RESUME -> {
          exoPlayer.volume = if (currentIsMuted || currentMultiViewPrimaryAudioActive) 0f else 1f
          if (!hasError) runCatching { exoPlayer.play() }
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(exoPlayer, isMuted, isMultiViewEnabled, multiViewActiveAudioSlot, isVodMode, isInPipMode) {
    exoPlayer.volume =
      if (isMuted || (!isVodMode && isMultiViewEnabled && !isInPipMode && multiViewActiveAudioSlot != 0)) 0f
      else 1f
  }

  LaunchedEffect(isMultiViewEnabled, channel?.id, allChannels) {
    if (isMultiViewEnabled && !isVodMode) {
      val currentSec = secondaryMultiViewChannel
      if (currentSec == null || allChannels.none { it.id == currentSec.id }) {
        secondaryMultiViewChannel =
          allChannels.firstOrNull { it.id != channel?.id && it.streamUrl.isNotBlank() }
            ?: allChannels.firstOrNull { it.streamUrl.isNotBlank() }
      }
    }
  }

  LaunchedEffect(isBuffering, hasError, activeStreamUrl, reloadTrigger) {
    if (isBuffering && !hasError) {
      showSlowBufferingActions = false
      delay(10_000L)
      if (isBuffering && !hasError) {
        showSlowBufferingActions = true
      }
    } else {
      showSlowBufferingActions = false
    }
  }

  // Audio-only watchdog: if hardware MediaCodec claims support (e.g. HEVC Main@L5.1 yuvj420p on beIN Sports)
  // yet renders zero video frames while audio plays, automatically switch to FFmpeg software video decoder.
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
      if (previousUrl.isNotBlank()) {
        ExoPlayerSupport.recordStreamClosed(previousUrl)
      }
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
      val cooldownMs = if (isVodMode) ExoPlayerSupport.remainingHostCooldownMs(activeStreamUrl) else 0L
      if (cooldownMs > 0L) {
        ExoPlayerSupport.resetHttpConnectionPool()
        delay(cooldownMs)
      }
    } else if (pendingDecoderSwitchDelay) {
      pendingDecoderSwitchDelay = false
      ExoPlayerSupport.cancelAllAndResetHttpConnections()
      delay(1_600L)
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
      if (useM3u8Fallback) {
        ExoPlayerSupport.rewriteTsToM3u8(activeStreamUrl) ?: activeStreamUrl
      } else {
        activeStreamUrl
      }
    val mediaItem =
      ExoPlayerSupport.buildStreamMediaItem(
        url = effectiveUrl,
        forceHlsMime = forceHlsMime,
        forceTsMime = forceTsMime,
      )
    val startPos = if (isVodMode) resumePositionMs else 0L
    runCatching {
      ExoPlayerSupport.resetAudioTrackSelection(exoPlayer)
      exoPlayer.volume =
        if (isMuted || (!isVodMode && isMultiViewEnabled && !isInPipMode && multiViewActiveAudioSlot != 0)) 0f
        else 1f
      if (startPos > 0L) {
        exoPlayer.setMediaItem(mediaItem, startPos)
      } else {
        exoPlayer.setMediaItem(mediaItem, true)
      }
      exoPlayer.prepare()
      exoPlayer.playWhenReady = true
    }.onFailure { err ->
      isBuffering = false
      hasError = true
      errorDetails = err.localizedMessage ?: "Playback error"
    }
  }

  LaunchedEffect(isVodMode, isPlaying, showControls, activeStreamUrl) {
    if (!isVodMode && !showControls) return@LaunchedEffect
    while (true) {
      positionMs = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(0L)
      durationMs = runCatching { exoPlayer.duration.takeIf { it > 0L } ?: 0L }.getOrDefault(0L)
      liveBufferedMs = runCatching { exoPlayer.bufferedPosition.coerceAtLeast(0L) }.getOrDefault(0L)
      delay(500)
    }
  }

  LaunchedEffect(isBuffering, osdVisible, isTvDevice) {
    val shouldSampleSpeed = isBuffering || (osdVisible && isTvDevice)
    if (!shouldSampleSpeed) {
      liveSpeedBps = -1L
      return@LaunchedEffect
    }
    val uid = Process.myUid()
    var prevBytes = runCatching { TrafficStats.getUidRxBytes(uid) }.getOrDefault(TrafficStats.UNSUPPORTED.toLong())
    var prevTime = System.currentTimeMillis()
    liveSpeedBps = if (prevBytes >= 0L) 0L else -1L
    while (true) {
      delay(500)
      val nowBytes = runCatching { TrafficStats.getUidRxBytes(uid) }.getOrDefault(TrafficStats.UNSUPPORTED.toLong())
      val nowTime = System.currentTimeMillis()
      val dt = (nowTime - prevTime).coerceAtLeast(1L)
      if (prevBytes >= 0L && nowBytes >= prevBytes) {
        liveSpeedBps = ((nowBytes - prevBytes) * 1000L) / dt
      } else {
        liveSpeedBps = -1L
      }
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

  LaunchedEffect(playbackSpeed, isVodMode, exoPlayer) {
    runCatching { exoPlayer.setPlaybackSpeed(if (isVodMode) playbackSpeed else 1.0f) }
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
      showSettingsPopup ||
      showSleepTimerDialog ||
      showSecondaryChannelPicker

  LaunchedEffect(showChannelDrawer) {
    if (showChannelDrawer) {
      showControls = false
      showSettingsPopup = false
      settingsPage = PlayerSettingsPage.ROOT
    } else if (!showControls && !anyDialogOpen) {
      delay(30)
      runCatching { dpadFocusRequester.requestFocus() }
    }
  }

  LaunchedEffect(showControls, hasError, isScreenLocked, anyDialogOpen, showChannelDrawer) {
    if (showControls && !hasError && !isScreenLocked && !anyDialogOpen && !showChannelDrawer) {
      delay(40)
      runCatching { playPauseFocusRequester.requestFocus() }
    } else if (!showControls && !anyDialogOpen && !showChannelDrawer) {
      delay(30)
      runCatching { dpadFocusRequester.requestFocus() }
    }
  }

  LaunchedEffect(showSettingsPopup, settingsActivityTick, hasError, showChannelDrawer, isScreenLocked, isTvDevice) {
    if (showSettingsPopup && !hasError && !showChannelDrawer && !isScreenLocked) {
      delay(if (isTvDevice) 10_000L else 8_000L)
      showSettingsPopup = false
      settingsPage = PlayerSettingsPage.ROOT
    }
  }

  LaunchedEffect(
    showControls,
    controlsActivityTick,
    isPlaying,
    hasError,
    anyDialogOpen,
    showChannelDrawer,
    isScreenLocked,
    isTvDevice,
  ) {
    if (showControls && isPlaying && !hasError && !anyDialogOpen && !showChannelDrawer && !isScreenLocked) {
      delay(if (isTvDevice) 10_000L else 5_000L)
      showControls = false
    }
  }

  val videoModifier =
    if (isFullscreen) {
      Modifier.fillMaxSize()
    } else {
      Modifier.fillMaxWidth().aspectRatio(16f / 9f)
    }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(ObsidianBackground)
        .let { if (!isFullscreen) it.statusBarsPadding() else it }
        .focusRequester(dpadFocusRequester)
        .focusable()
        .onPreviewKeyEvent { event ->
          val keyCode = event.nativeKeyEvent.keyCode
          // When TV channel drawer is open, Volume Up/Down switch categories sideways
          // (consume both KeyDown and KeyUp so the system TV volume bar does not appear)
          if (showChannelDrawer && !isVodMode && !isScreenLocked &&
            (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)
          ) {
            if (event.type == KeyEventType.KeyDown) {
              if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
                stepDrawerCategory(1)
              } else {
                stepDrawerCategory(-1)
              }
            }
            return@onPreviewKeyEvent true
          }
          if (event.type == KeyEventType.KeyDown) {
            if (isScreenLocked) {
              showLockHint = true
              return@onPreviewKeyEvent true
            }
            val isDpadNavKey =
              keyCode == KeyEvent.KEYCODE_DPAD_UP ||
                keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
                keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
                keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
                keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
                keyCode == KeyEvent.KEYCODE_ENTER
            if (showControls && !showChannelDrawer && !anyDialogOpen && isDpadNavKey) {
              controlsActivityTick++
              if (!overlayHasFocus && keyCode != KeyEvent.KEYCODE_DPAD_CENTER && keyCode != KeyEvent.KEYCODE_ENTER) {
                runCatching { playPauseFocusRequester.requestFocus() }
                return@onPreviewKeyEvent true
              }
            }
            when (keyCode) {
              KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_CHANNEL_UP -> {
                if (!showChannelDrawer && !showControls && !anyDialogOpen && !isVodMode) {
                  onPreviousChannel()
                  true
                } else if (keyCode == KeyEvent.KEYCODE_CHANNEL_UP && !isVodMode) {
                  onPreviousChannel()
                  true
                } else false
              }
              KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                if (!showChannelDrawer && !showControls && !anyDialogOpen && !isVodMode) {
                  onNextChannel()
                  true
                } else if (keyCode == KeyEvent.KEYCODE_CHANNEL_DOWN && !isVodMode) {
                  onNextChannel()
                  true
                } else false
              }
              KeyEvent.KEYCODE_DPAD_LEFT -> {
                if (isMultiViewEnabled && !isVodMode && !showChannelDrawer && !showControls && !anyDialogOpen) {
                  multiViewActiveAudioSlot = 0
                  true
                } else if (!showChannelDrawer && !showControls && !anyDialogOpen && !isVodMode) {
                  showControls = false
                  showChannelDrawer = true
                  true
                } else false
              }
              KeyEvent.KEYCODE_DPAD_RIGHT -> {
                if (isMultiViewEnabled && !isVodMode && !showChannelDrawer && !showControls && !anyDialogOpen) {
                  multiViewActiveAudioSlot = 1
                  true
                } else if (!showChannelDrawer && !showControls && !anyDialogOpen && !isVodMode) {
                  showControls = false
                  showChannelDrawer = true
                  true
                } else false
              }
              KeyEvent.KEYCODE_MENU -> {
                if (!isVodMode) {
                  showSettingsPopup = false
                  showChannelDrawer = !showChannelDrawer
                  true
                } else {
                  showSettingsPopup = !showSettingsPopup
                  settingsPage = PlayerSettingsPage.ROOT
                  settingsActivityTick++
                  true
                }
              }
              KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                if (!showChannelDrawer && !showControls && !anyDialogOpen) {
                  showControls = false
                  settingsPage = PlayerSettingsPage.ROOT
                  settingsActivityTick++
                  showSettingsPopup = true
                  true
                } else false
              }
              KeyEvent.KEYCODE_BACK -> {
                when {
                  showSettingsPopup -> {
                    if (settingsPage != PlayerSettingsPage.ROOT) {
                      settingsPage = PlayerSettingsPage.ROOT
                      settingsActivityTick++
                    } else {
                      showSettingsPopup = false
                    }
                    true
                  }
                  showChannelDrawer -> {
                    showChannelDrawer = false
                    true
                  }
                  showControls -> {
                    showControls = false
                    true
                  }
                  else -> false
                }
              }
              else -> false
            }
          } else false
        }
        .let { if (!isFullscreen) it.statusBarsPadding().navigationBarsPadding() else it }
  ) {
    // ────────── VIDEO PLAYER SURFACE (Single or Split Multi-View) ──────────
    Box(
      modifier =
        (if (isInPipMode) Modifier.fillMaxSize() else videoModifier)
          .background(Color.Black)
          .focusProperties { canFocus = !showChannelDrawer && !showControls && !showSettingsPopup }
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
          ) {
            if (isScreenLocked) {
              showLockHint = !showLockHint
            } else if (isTvDevice) {
              if (showControls) {
                showControls = false
              } else {
                settingsPage = PlayerSettingsPage.ROOT
                settingsActivityTick++
                showSettingsPopup = !showSettingsPopup
              }
            } else {
              showControls = !showControls
            }
          }
          .testTag("player_video_surface")
    ) {
      val splitActive = !isVodMode && isMultiViewEnabled && !isInPipMode && secondaryMultiViewChannel != null
      val useTextureView = !isTvDevice || hdrEnabled || splitActive
      val primaryPaneContent: @Composable (Modifier) -> Unit = { paneMod ->
        Box(modifier = paneMod) {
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
                if (useTextureView) {
                  applyHdrEffectToPlayerView(playerView, hdrEnabled, hdrColorFilter, hdrPaint)
                }
              },
              onRelease = { playerView ->
                playerView.player = null
              },
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      }

      if (splitActive && secondaryMultiViewChannel != null) {
        val secondaryChannel = secondaryMultiViewChannel!!
        BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Color.Black)) {
          val sideBySide = maxWidth >= 560.dp
          val pane1ActiveAudio = multiViewActiveAudioSlot == 0
          val pane1BaseModifier =
            Modifier.fillMaxSize()
              .border(
                width = if (pane1ActiveAudio) 2.5.dp else 1.dp,
                color = if (pane1ActiveAudio) CyanSport else Color.White.copy(alpha = 0.2f),
              )
              .clickable {
                multiViewActiveAudioSlot = 0
              }
          val pane2BaseModifier =
            Modifier.fillMaxSize()
              .border(
                width = if (!pane1ActiveAudio) 2.5.dp else 1.dp,
                color = if (!pane1ActiveAudio) CyanSport else Color.White.copy(alpha = 0.2f),
              )

          if (sideBySide) {
            Row(
              modifier = Modifier.fillMaxSize(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Box(modifier = Modifier.weight(1f).then(pane1BaseModifier)) {
                primaryPaneContent(Modifier.fillMaxSize())
                MultiViewPaneOverlayBadge(
                  channelName = channel?.nameKu?.ifBlank { channel.name } ?: activeTitle,
                  isAudioActive = pane1ActiveAudio && !isMuted,
                  modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                )
              }
              SplitSecondaryChannelPane(
                channel = secondaryChannel,
                isAudioActive = !pane1ActiveAudio && !isMuted,
                resizeMode = resizeMode,
                onActivateAudio = { multiViewActiveAudioSlot = 1 },
                onPickChannel = { showSecondaryChannelPicker = true },
                onCloseMultiView = { isMultiViewEnabled = false },
                modifier = Modifier.weight(1f).then(pane2BaseModifier),
              )
            }
          } else {
            Column(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Box(modifier = Modifier.weight(1f).then(pane1BaseModifier)) {
                primaryPaneContent(Modifier.fillMaxSize())
                MultiViewPaneOverlayBadge(
                  channelName = channel?.nameKu?.ifBlank { channel.name } ?: activeTitle,
                  isAudioActive = pane1ActiveAudio && !isMuted,
                  modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                )
              }
              SplitSecondaryChannelPane(
                channel = secondaryChannel,
                isAudioActive = !pane1ActiveAudio && !isMuted,
                resizeMode = resizeMode,
                onActivateAudio = { multiViewActiveAudioSlot = 1 },
                onPickChannel = { showSecondaryChannelPicker = true },
                onCloseMultiView = { isMultiViewEnabled = false },
                modifier = Modifier.weight(1f).then(pane2BaseModifier),
              )
            }
          }
        }
      } else {
        primaryPaneContent(Modifier.fillMaxSize())
      }

      if (isBuffering && !hasError) {
        Column(
          modifier = Modifier.align(Alignment.Center).padding(horizontal = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          CircularProgressIndicator(
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.14f),
            strokeWidth = 2.6.dp,
            modifier = Modifier.size(38.dp),
          )
          Text(
            text =
              if (liveSpeedBps >= 0L) formatNetworkSpeed(liveSpeedBps)
              else stringResource(id = R.string.buffering),
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Medium,
              fontSize = 12.5.sp,
            ),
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
                modifier = Modifier.heightIn(min = 48.dp).testTag("player_buffering_retry_button"),
              ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(id = R.string.retry), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
              }
              Button(
                onClick = { openExternalStreamPlayer(context, activeStreamUrl) },
                colors = ButtonDefaults.buttonColors(containerColor = CyanSport.copy(alpha = 0.85f)),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("player_buffering_external_button"),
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
              modifier = Modifier.size(28.dp),
            )
            Text(
              text = stringResource(id = R.string.stream_error),
              style = MaterialTheme.typography.titleMedium,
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
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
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
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("player_retry_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = stringResource(id = R.string.retry),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Button(
                  onClick = { openExternalStreamPlayer(context, activeStreamUrl) },
                  colors = ButtonDefaults.buttonColors(containerColor = CyanSport.copy(alpha = 0.85f)),
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("player_error_external_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "VLC",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    softWrap = false,
                  )
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                  onClick = { showServersDialog = true },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914)),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("player_error_servers_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Dns,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = "Servers",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    softWrap = false,
                  )
                }
                Button(
                  onClick = { if (isVodMode) onNextVod() else onNextChannel() },
                  colors = ButtonDefaults.buttonColors(containerColor = ObsidianSurfaceElevated),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                  modifier = Modifier.heightIn(min = 48.dp).testTag("player_error_next_button"),
                ) {
                  Text(
                    text = if (isVodMode) "دواتر" else "کەناڵا دی",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    softWrap = false,
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                }
                if (!isVodMode) {
                  Button(
                    onClick = {
                      showControls = false
                      showChannelDrawer = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple.copy(alpha = 0.85f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("player_error_channels_button"),
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "کەناڵ",
                      style = MaterialTheme.typography.labelMedium,
                      maxLines = 1,
                      softWrap = false,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Lock screen floating unlock pill
      androidx.compose.animation.AnimatedVisibility(
        visible = isScreenLocked && showLockHint,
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
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(50.dp))
              .clickable {
                isScreenLocked = false
                showLockHint = false
                showControls = true
              }
              .testTag("player_unlock_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.LockOpen, contentDescription = "Unlock screen", tint = CyanSport, modifier = Modifier.size(20.dp))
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

      // Sleek frosted dark-glass & crimson player controls overlay (matches reference video)
      androidx.compose.animation.AnimatedVisibility(
        visible = showControls && !hasError && !isScreenLocked && !isInPipMode,
        enter = fadeIn(animationSpec = tween(180)),
        exit = fadeOut(animationSpec = tween(180)),
        modifier = Modifier.fillMaxSize(),
      ) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .onFocusChanged { overlayHasFocus = it.hasFocus }
              .focusGroup()
              .background(
                Brush.verticalGradient(
                  colorStops =
                    arrayOf(
                      0.0f to Color.Black.copy(alpha = 0.56f),
                      0.28f to Color.Transparent,
                      0.58f to Color.Transparent,
                      1.0f to Color.Black.copy(alpha = 0.84f),
                    )
                )
              )
        ) {
          // ── TOP BAR: Frosted Menu/Back circles on Start, HDR + (TV HW/SW) + Fullscreen/PiP on End ──
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .align(Alignment.TopCenter)
                .let { if (isFullscreen) it.displayCutoutPadding() else it }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .focusProperties {
                  down = playPauseFocusRequester
                }
                .focusGroup(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (!isVodMode) {
                PlayerGlassCircleButton(
                  onClick = {
                    val nextOpen = !showChannelDrawer
                    if (nextOpen) showControls = false
                    showChannelDrawer = nextOpen
                  },
                  contentDescription = "Packages & Channels",
                  icon = Icons.Filled.Menu,
                  isActive = showChannelDrawer,
                  modifier = Modifier.testTag("player_quick_drawer_button"),
                )
              }
              PlayerGlassCircleButton(
                onClick = {
                  if (isFullscreen && !isTvDevice && !isVodMode) onSetFullscreen(false) else onBack()
                },
                contentDescription = "Back",
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                iconSizeDp = 20,
                modifier = Modifier.testTag("player_back_button"),
              )
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (isTvDevice) {
                PlayerGlassPillButton(
                  label = if (preferSoftwareVideo) "SW" else "HW",
                  icon = Icons.Filled.Memory,
                  isCrimsonActive = preferSoftwareVideo,
                  contentDescription =
                    if (preferSoftwareVideo) "Switch to Hardware video decoder"
                    else "Switch to Software video decoder",
                  onClick = {
                    val nextSw = !preferSoftwareVideo
                    if (nextSw) {
                      ExoPlayerSupport.markSoftwareVideoPreferred(activeStreamUrl)
                    } else {
                      ExoPlayerSupport.clearSoftwareVideoPreferred(activeStreamUrl)
                    }
                    pendingDecoderSwitchDelay = true
                    preferSoftwareVideo = nextSw
                  },
                  modifier = Modifier.testTag("player_decoder_toggle_button"),
                )
              }
              PlayerGlassPillButton(
                label = if (hdrEnabled) "HDR ON" else "HDR",
                icon = Icons.Filled.AutoAwesome,
                isCrimsonActive = hdrEnabled,
                contentDescription =
                  if (hdrEnabled) "Disable HDR color enhancement"
                  else "Enable HDR color enhancement",
                onClick = { hdrEnabled = !hdrEnabled },
                modifier = Modifier.testTag("player_hdr_toggle_button"),
              )
              if (!isVodMode) {
                PlayerGlassCircleButton(
                  onClick = {
                    if (isMultiViewEnabled) {
                      isMultiViewEnabled = false
                    } else {
                      if (secondaryMultiViewChannel == null) {
                        secondaryMultiViewChannel =
                          allChannels.firstOrNull { it.id != channel?.id && it.streamUrl.isNotBlank() }
                            ?: allChannels.firstOrNull { it.streamUrl.isNotBlank() }
                      }
                      isMultiViewEnabled = true
                      showControls = false
                    }
                  },
                  contentDescription = "Split multi-view",
                  icon = Icons.Filled.ViewColumn,
                  isActive = isMultiViewEnabled,
                  iconSizeDp = 20,
                  modifier = Modifier.testTag("player_multiview_toggle_button"),
                )
              }
              PlayerGlassCircleButton(
                onClick = { showSleepTimerDialog = true },
                contentDescription = "Sleep timer",
                icon = Icons.Filled.Bedtime,
                isActive = sleepTimerRemainingSec != null && sleepTimerRemainingSec > 0,
                iconTint = if (sleepTimerRemainingSec != null && sleepTimerRemainingSec > 0) GoldAccent else Color.White,
                iconSizeDp = 19,
                modifier = Modifier.testTag("player_sleep_timer_button"),
              )
              PlayerGlassCircleButton(
                onClick = { showQualityDialog = true },
                contentDescription = "Stream quality options",
                icon = Icons.Filled.HighQuality,
                iconTint = if (selectedQualityTier == StreamQualityTier.FHD_1080) Color.White else GoldAccent,
                modifier =
                  Modifier.focusRequester(qualityFocusRequester)
                    .testTag("player_quality_options_button"),
              )
              PlayerGlassCircleButton(
                onClick = onEnterPip,
                contentDescription = "Picture-in-Picture",
                icon = Icons.Filled.PictureInPictureAlt,
                iconSizeDp = 20,
                modifier = Modifier.testTag("player_pip_toggle_button"),
              )
            }
          }

          // ── BOTTOM AREA: LIVE Crimson Timeline + Centered Floating Glass Pill Dock ──
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .align(Alignment.BottomCenter)
                .let { if (isFullscreen) it.displayCutoutPadding().navigationBarsPadding() else it }
                .padding(horizontal = 16.dp, vertical = if (isFullscreen) 12.dp else 8.dp)
                .focusProperties {
                  up = qualityFocusRequester
                }
                .focusGroup(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            // Row 1: Crimson LIVE pill + timestamp + thin red progress bar + duration/quality
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              if (!isVodMode) {
                Surface(
                  shape = RoundedCornerShape(50.dp),
                  color = Color(0x8814161B),
                  border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                  ) {
                    Box(
                      modifier =
                        Modifier.size(6.dp)
                          .clip(CircleShape)
                          .background(PlayerCrimsonBright)
                    )
                    Text(
                      text = "LIVE",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.6.sp,
                      ),
                      color = Color.White,
                      maxLines = 1,
                    )
                  }
                }
              }

              Text(
                text = formatPlaybackMs(positionMs),
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Medium,
                ),
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
              )

              if (isVodMode && durationMs > 0L) {
                Slider(
                  value = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
                  onValueChange = { frac ->
                    controlsActivityTick++
                    showControls = true
                    val target = (frac * durationMs).toLong()
                    positionMs = target
                    exoPlayer.seekTo(target)
                  },
                  colors = SliderDefaults.colors(
                    thumbColor = PlayerCrimsonBright,
                    activeTrackColor = PlayerCrimsonBright,
                    inactiveTrackColor = Color.White.copy(alpha = 0.65f),
                  ),
                  modifier = Modifier.weight(1f).height(24.dp),
                )
              } else {
                val liveTotal =
                  durationMs.takeIf { it > 0L }
                    ?: liveBufferedMs.coerceAtLeast(positionMs + 15_000L).coerceAtLeast(50_000L)
                val progressFraction = (positionMs.toFloat() / liveTotal.toFloat()).coerceIn(0.08f, 0.96f)
                Canvas(
                  modifier = Modifier.weight(1f).height(18.dp),
                ) {
                  val trackHeight = 3.dp.toPx()
                  val centerY = size.height / 2f
                  val trackY = centerY - trackHeight / 2f
                  drawRoundRect(
                    color = Color.White.copy(alpha = 0.85f),
                    topLeft = Offset(0f, trackY),
                    size = Size(size.width, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
                  )
                  val activeWidth = (size.width * progressFraction).coerceIn(0f, size.width)
                  drawRoundRect(
                    color = PlayerCrimsonBright,
                    topLeft = Offset(0f, trackY),
                    size = Size(activeWidth, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
                  )
                  // Subtle outer glow + crisp red thumb matching reference video
                  drawCircle(
                    color = PlayerCrimsonBright.copy(alpha = 0.32f),
                    radius = 9.dp.toPx(),
                    center = Offset(activeWidth, centerY),
                  )
                  drawCircle(
                    color = PlayerCrimsonBright,
                    radius = 5.5.dp.toPx(),
                    center = Offset(activeWidth, centerY),
                  )
                }
              }

              Text(
                text =
                  if (durationMs > 0L) formatPlaybackMs(durationMs)
                  else formatPlaybackMs(liveBufferedMs.coerceAtLeast(positionMs + 15_000L)),
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Medium,
                ),
                color = Color.White.copy(alpha = 0.82f),
                maxLines = 1,
              )
            }

            // Row 2: Centered Floating Glass Pill Control Dock (matches reference video)
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              // Optional flanking button on phone (Lock) or VOD (Speed)
              if (isVodMode) {
                PlayerGlassPillButton(
                  label = "${playbackSpeed}x",
                  icon = Icons.Filled.Speed,
                  isCrimsonActive = playbackSpeed != 1.0f,
                  contentDescription = "Playback speed",
                  onClick = { showSpeedDialog = true },
                  modifier = Modifier.padding(end = 8.dp).testTag("player_speed_button"),
                )
              }

              Surface(
                shape = RoundedCornerShape(42.dp),
                color = Color(0x9E191B20),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                shadowElevation = 10.dp,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  // 1. Servers (solid crimson circle when active / dialog open)
                  PlayerDockIconButton(
                    onClick = { showServersDialog = true },
                    contentDescription = "Servers",
                    icon = Icons.Filled.Dns,
                    isCrimsonFilled = showServersDialog || selectedServer.id != "primary",
                    iconSizeDp = 21,
                    modifier =
                      Modifier.focusRequester(serversFocusRequester)
                        .testTag("player_servers_button"),
                  )

                  // 2. Audio Track / EQ
                  PlayerDockIconButton(
                    onClick = { showAudioDialog = true },
                    contentDescription = "Audio track",
                    icon = Icons.Filled.GraphicEq,
                    iconSizeDp = 22,
                    modifier = Modifier.testTag("player_audio_track_button"),
                  )

                  // 3. Play / Pause (elevated frosted center circle)
                  PlayerDockIconButton(
                    onClick = {
                      controlsActivityTick++
                      showControls = true
                      if (exoPlayer.isPlaying) {
                        exoPlayer.pause()
                      } else {
                        exoPlayer.play()
                      }
                    },
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    icon = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    isCenterPrimary = true,
                    iconSizeDp = 26,
                    modifier =
                      Modifier.focusRequester(playPauseFocusRequester)
                        .testTag("player_play_pause_button"),
                  )

                  // 4. Fullscreen toggle (crimson-accented circle just like frame 00:00)
                  PlayerDockIconButton(
                    onClick = onToggleFullscreen,
                    contentDescription = "Fullscreen toggle",
                    icon =
                      if (isFullscreen) Icons.Filled.FullscreenExit
                      else Icons.Filled.Fullscreen,
                    isCrimsonFilled = isFullscreen,
                    iconSizeDp = 23,
                    modifier = Modifier.testTag("player_fullscreen_button"),
                  )

                  // 5. Aspect Ratio / Zoom
                  PlayerDockIconButton(
                    onClick = { showAspectDialog = true },
                    contentDescription = "Aspect ratio options",
                    icon =
                      if (resizeMode == AspectRatioFrameLayout.RESIZE_MODE_ZOOM) Icons.Filled.CloseFullscreen
                      else Icons.Filled.OpenInFull,
                    isCrimsonRing = resizeMode != AspectRatioFrameLayout.RESIZE_MODE_FIT,
                    iconSizeDp = 20,
                    modifier = Modifier.testTag("player_aspect_button"),
                  )
                }
              }

              // Phone-only lock button kept discreetly beside dock (hidden on TV per user request)
              if (!isTvDevice) {
                PlayerGlassCircleButton(
                  onClick = {
                    isScreenLocked = true
                    showControls = false
                    showLockHint = true
                  },
                  contentDescription = "Lock screen",
                  icon = Icons.Filled.Lock,
                  iconSizeDp = 19,
                  modifier = Modifier.padding(start = 8.dp).testTag("player_lock_button"),
                )
              }
            }
          }
        }
      }

      // ────────── FROSTED GLASS SETTINGS POPUP (TV ONLY — OPENS ON OK) ──────────
      androidx.compose.animation.AnimatedVisibility(
        visible = isTvDevice && showSettingsPopup && !hasError && !isScreenLocked && !showChannelDrawer && !isInPipMode,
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
            showSettingsPopup = false
            settingsPage = PlayerSettingsPage.ROOT
          },
          onUserActivity = { settingsActivityTick++ },
          isTvDevice = isTvDevice,
          servers = availableServers,
          selectedServerId = selectedServer.id,
          onSelectServer = { chosen ->
            triedServerIds = emptySet()
            selectedServerId = chosen.id
          },
          qualityLabel = resolutionLabel?.takeIf { it.isNotBlank() } ?: activeQuality.ifBlank { "HD" },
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
          onOpenChannelList = if (!isVodMode) ({ showChannelDrawer = true }) else null,
          onLockScreen =
            if (!isTvDevice) {
              {
                isScreenLocked = true
                showControls = false
                showSettingsPopup = false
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
            showSettingsPopup = false
            showSleepTimerDialog = true
          },
          isMultiView = !isVodMode && isMultiViewEnabled,
          onToggleMultiView =
            if (!isVodMode) {
              {
                if (isMultiViewEnabled) {
                  isMultiViewEnabled = false
                } else {
                  if (secondaryMultiViewChannel == null) {
                    secondaryMultiViewChannel =
                      allChannels.firstOrNull { it.id != channel?.id && it.streamUrl.isNotBlank() }
                        ?: allChannels.firstOrNull { it.streamUrl.isNotBlank() }
                  }
                  isMultiViewEnabled = true
                }
                showSettingsPopup = false
              }
            } else null,
          onEnterPip = onEnterPip,
        )
      }

      // ────────── OSD FLOATING BANNER (BOTTOM WIDE CARD ON TV, TOP-START ON PHONE) ──────────
      ChannelOsdBanner(
        channel = channel,
        channelNumber = osdChannelNumber,
        resolutionLabel = resolutionLabel,
        liveSpeedBps = liveSpeedBps,
        language = language,
        allChannels = allChannels,
        iconsConfig = iconsConfig,
        builtInPackageOverrides = builtInPackageOverrides,
        epgPrograms = epgPrograms,
        isTvFullscreen = isTvDevice && isFullscreen,
        visible = osdVisible && channel != null && !showControls && !showChannelDrawer && !showSettingsPopup && !isInPipMode,
        modifier =
          if (isTvDevice && isFullscreen) {
            Modifier.align(Alignment.BottomCenter)
              .fillMaxWidth()
              .padding(horizontal = 24.dp, vertical = 20.dp)
          } else {
            Modifier.align(Alignment.TopStart)
              .padding(start = 16.dp, top = if (isFullscreen) 16.dp else 10.dp)
          },
      )

      // ────────── PRE-WARMED TWO-COLUMN PACKAGES | CHANNELS OVERLAY ──────────
      // Anchored over the left edge fading smoothly into the live video (matching reference video).
      if (!isVodMode && !isInPipMode) {
        val drawerOpen = showChannelDrawer
        Box(
          modifier =
            Modifier.fillMaxSize()
              .graphicsLayer {
                alpha = if (drawerOpen) 1f else 0f
                translationX = if (drawerOpen) 0f else -size.width - 128f
              }
              .focusProperties { canFocus = drawerOpen },
        ) {
          // Clicking the translucent right video area closes the channel list
          if (drawerOpen) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { showChannelDrawer = false },
                  )
            )
          }
          Box(
            modifier =
              Modifier.align(Alignment.CenterStart)
                .fillMaxHeight()
                .let { if (isFullscreen) it.displayCutoutPadding().navigationBarsPadding() else it }
          ) {
            TransparentChannelZapperDrawer(
              isOpen = drawerOpen,
              channels = allChannels,
              currentChannelId = channel?.id,
              categories = drawerCategories,
              selectedCategory = drawerSelectedCategory,
              customPackages = customPackages,
              builtInPackageOverrides = builtInPackageOverrides,
              selectedCustomPackageId = drawerCustomPackageId,
              onSelectCategory = {
                drawerCustomPackageId = null
                drawerSelectedCategory = it
              },
              onSelectCustomPackage = { drawerCustomPackageId = it },
              onStepCategory = { stepDrawerCategory(it) },
              language = language,
              favoriteIds = favoriteIds,
              iconsConfig = iconsConfig,
              hasCustomChannelOrder = hasCustomChannelOrder,
              onMoveChannelOrder = onMoveChannelOrder,
              onResetChannelOrder = onResetChannelOrder,
              onSelectChannel = { target ->
                onSelectChannel(target)
              },
              onClose = { showChannelDrawer = false },
            )
          }
        }
      }
    }

    // ────────── PORTRAIT LIVE CHANNEL & EVENT ZAPPER BELOW PLAYER ──────────
    if (!isFullscreen && !isInPipMode && channel != null) {
        var portraitSubTab by remember { mutableIntStateOf(0) } // 0 = Channels, 1 = Events
        var packageSearch by remember { mutableStateOf("") }
        var channelSearch by remember { mutableStateOf("") }
        var onlyFavoritesFilter by remember { mutableStateOf(false) }
        val portraitPackageListState = rememberLazyListState()
        val portraitChannelListState = rememberLazyListState()
        val portraitScope = rememberCoroutineScope()

        val portraitChannelsByCategory =
          remember(allChannels, favoriteIds) {
            buildMap {
              put(ChannelCategory.ALL, allChannels)
              put(ChannelCategory.FAVORITES, allChannels.filter { favoriteIds.contains(it.id) })
              ChannelCategoryOrder.defaultOrder.forEach { cat ->
                val pkgId = cat.builtInPackageId()
                put(cat, allChannels.filter { it.belongsToPackage(pkgId) })
              }
            }
          }

        val filteredPackages =
          remember(drawerCategories, packageSearch, language, builtInPackageOverrides) {
            val q = packageSearch.trim().lowercase()
            if (q.isEmpty()) drawerCategories
            else {
              drawerCategories.filter {
                it.localizedLabel(language, builtInPackageOverrides).lowercase().contains(q) ||
                  it.name.lowercase().contains(q)
              }
            }
          }

        val filteredCustomPackages =
          remember(customPackages, packageSearch, language) {
            val q = packageSearch.trim().lowercase()
            if (q.isEmpty()) customPackages
            else {
              customPackages.filter {
                it.nameKu.lowercase().contains(q) ||
                  it.nameEn.lowercase().contains(q) ||
                  it.localizedName(language).lowercase().contains(q)
              }
            }
          }

        val portraitChannelList =
          remember(
            portraitChannelsByCategory,
            allChannels,
            switcherCategory,
            switcherCustomPackageId,
            channelSearch,
            onlyFavoritesFilter,
            favoriteIds,
          ) {
            val baseList =
              if (switcherCustomPackageId != null) {
                allChannels.filter { it.customPackageId == switcherCustomPackageId }
              } else {
                portraitChannelsByCategory[switcherCategory].orEmpty()
              }
            val favFiltered =
              if (onlyFavoritesFilter) baseList.filter { favoriteIds.contains(it.id) } else baseList
            val q = channelSearch.trim().lowercase()
            if (q.isEmpty()) favFiltered
            else {
              favFiltered.filter {
                it.name.lowercase().contains(q) ||
                  it.nameKu.lowercase().contains(q) ||
                  it.tagline.lowercase().contains(q)
              }
            }
          }

        Column(
          modifier =
            Modifier.weight(1f)
              .fillMaxWidth()
              .background(Color(0xFF090A0E)),
        ) {
          // Top Segmented Switcher: Channels | Events
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF14151D),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(3.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              val channelsTabLabel =
                when (language) {
                  AppLanguage.ENGLISH -> "Channels"
                  AppLanguage.ARABIC -> "القنوات"
                  AppLanguage.BADINI, AppLanguage.SORANI -> "کەناڵ"
                }
              val eventsTabLabel =
                when (language) {
                  AppLanguage.ENGLISH -> "Events"
                  AppLanguage.ARABIC -> "المباريات"
                  AppLanguage.BADINI, AppLanguage.SORANI -> "یاری"
                }

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (portraitSubTab == 0) Color(0xFFC5121B) else Color.Transparent,
                modifier =
                  Modifier.weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { portraitSubTab = 0 }
                    .testTag("portrait_tab_channels"),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                  modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.LiveTv,
                    contentDescription = channelsTabLabel,
                    tint = if (portraitSubTab == 0) Color.White else TextSecondary,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = channelsTabLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                      fontWeight = if (portraitSubTab == 0) FontWeight.Bold else FontWeight.Medium,
                      fontSize = 14.sp,
                    ),
                    color = if (portraitSubTab == 0) Color.White else TextSecondary,
                    maxLines = 1,
                  )
                }
              }

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (portraitSubTab == 1) Color(0xFFC5121B) else Color.Transparent,
                modifier =
                  Modifier.weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { portraitSubTab = 1 }
                    .testTag("portrait_tab_events"),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                  modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.SportsSoccer,
                    contentDescription = eventsTabLabel,
                    tint = if (portraitSubTab == 1) Color.White else TextSecondary,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = eventsTabLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                      fontWeight = if (portraitSubTab == 1) FontWeight.Bold else FontWeight.Medium,
                      fontSize = 14.sp,
                    ),
                    color = if (portraitSubTab == 1) Color.White else TextSecondary,
                    maxLines = 1,
                  )
                }
              }

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF1D2130),
                border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.45f)),
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showFullEpgGuide = true }
                    .testTag("portrait_tab_epg_guide"),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                  modifier = Modifier.padding(horizontal = 10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = "EPG Guide",
                    tint = CyanSport,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "EPG",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                  )
                }
              }
            }
          }

          if (portraitSubTab == 0) {
            // Forced LTR split layout matching reference video: Packages (left) | Channels (right)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Row(
                modifier = Modifier.fillMaxSize(),
              ) {
                // ────────── LEFT COLUMN: PACKAGES ──────────
                Column(
                  modifier =
                    Modifier.weight(0.42f)
                      .fillMaxHeight()
                      .padding(horizontal = 6.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  val packagesHeader =
                    when (language) {
                      AppLanguage.ENGLISH -> "Packages"
                      AppLanguage.ARABIC -> "الباقات"
                      AppLanguage.BADINI, AppLanguage.SORANI -> "باکێج"
                    }
                  val packSearchHint =
                    when (language) {
                      AppLanguage.ENGLISH -> "Search Pack..."
                      AppLanguage.ARABIC -> "بحث الباقات..."
                      AppLanguage.BADINI, AppLanguage.SORANI -> "لێگەڕیان..."
                    }

                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = packagesHeader,
                      style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                      ),
                      color = Color.White,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }

                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF14161E),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                    modifier = Modifier.fillMaxWidth().height(40.dp).padding(horizontal = 2.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp),
                      )
                      Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (packageSearch.isEmpty()) {
                          Text(
                            text = packSearchHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                        BasicTextField(
                          value = packageSearch,
                          onValueChange = { packageSearch = it },
                          singleLine = true,
                          textStyle = MaterialTheme.typography.bodySmall.copy(color = Color.White, fontSize = 13.sp),
                          cursorBrush = SolidColor(PlayerCrimsonBright),
                          modifier = Modifier.fillMaxWidth().testTag("portrait_package_search"),
                        )
                      }
                      if (packageSearch.isNotEmpty()) {
                        Icon(
                          imageVector = Icons.Filled.Close,
                          contentDescription = "Clear",
                          tint = TextSecondary,
                          modifier =
                            Modifier.minimumInteractiveComponentSize()
                              .size(16.dp)
                              .clickable { packageSearch = "" },
                        )
                      }
                    }
                  }

                  LazyColumn(
                    state = portraitPackageListState,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    modifier = Modifier.fillMaxSize(),
                  ) {
                    items(filteredPackages, key = { it.name }) { cat ->
                      val selected = switcherCustomPackageId == null && cat == switcherCategory
                      val catCount = portraitChannelsByCategory[cat]?.size ?: 0
                      Row(
                        modifier =
                          Modifier.fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color(0x28E50914) else Color.Transparent)
                            .clickable {
                              switcherCustomPackageId = null
                              switcherCategory = cat
                              portraitScope.launch { portraitChannelListState.scrollToItem(0) }
                            }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("portrait_package_${cat.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Box(
                          modifier =
                            Modifier.width(3.dp)
                              .height(22.dp)
                              .clip(RoundedCornerShape(2.dp))
                              .background(if (selected) PlayerCrimsonBright else Color.Transparent),
                        )
                        CategoryPackageLogoBadge(
                          category = cat,
                          allChannels = allChannels,
                          iconsConfig = iconsConfig,
                          builtInPackageOverrides = builtInPackageOverrides,
                          width = 24.dp,
                          height = 24.dp,
                          circleShape = true,
                        )
                        Text(
                          text = cat.localizedLabel(language, builtInPackageOverrides),
                          style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                          ),
                          color = if (selected) PlayerCrimsonBright else Color.White.copy(alpha = 0.9f),
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                          modifier = Modifier.weight(1f),
                        )
                        if (cat == ChannelCategory.FAVORITES && catCount > 0) {
                          Surface(
                            shape = CircleShape,
                            color = PlayerCrimsonBright,
                          ) {
                            Text(
                              text = catCount.toString(),
                              style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                              ),
                              color = Color.White,
                              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                          }
                        }
                      }
                    }

                    items(filteredCustomPackages, key = { "portrait_custom_pkg_${it.id}" }) { pkg ->
                      val selected = switcherCustomPackageId == pkg.id
                      val pkgAccent = Color(pkg.accentColorHex)
                      Row(
                        modifier =
                          Modifier.fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color(0x28E50914) else Color.Transparent)
                            .clickable {
                              switcherCustomPackageId = pkg.id
                              portraitScope.launch { portraitChannelListState.scrollToItem(0) }
                            }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("portrait_custom_pkg_${pkg.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Box(
                          modifier =
                            Modifier.width(3.dp)
                              .height(22.dp)
                              .clip(RoundedCornerShape(2.dp))
                              .background(if (selected) PlayerCrimsonBright else Color.Transparent),
                        )
                        Box(
                          modifier =
                            Modifier.size(24.dp)
                              .clip(CircleShape)
                              .background(pkgAccent.copy(alpha = 0.25f))
                              .border(1.dp, pkgAccent.copy(alpha = 0.7f), CircleShape),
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
                              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                              color = Color.White,
                              maxLines = 1,
                            )
                          }
                        }
                        Text(
                          text = pkg.localizedName(language),
                          style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                          ),
                          color = if (selected) PlayerCrimsonBright else Color.White.copy(alpha = 0.9f),
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                          modifier = Modifier.weight(1f),
                        )
                      }
                    }
                  }
                }

                VerticalDivider(
                  thickness = 1.dp,
                  color = Color.White.copy(alpha = 0.08f),
                  modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp),
                )

                // ────────── RIGHT COLUMN: CHANNELS ──────────
                Column(
                  modifier =
                    Modifier.weight(0.58f)
                      .fillMaxHeight()
                      .padding(horizontal = 6.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  val channelsHeader =
                    when (language) {
                      AppLanguage.ENGLISH -> "Channels"
                      AppLanguage.ARABIC -> "القنوات"
                      AppLanguage.BADINI, AppLanguage.SORANI -> "کەناڵ"
                    }
                  val chanSearchHint =
                    when (language) {
                      AppLanguage.ENGLISH -> "Search Channel..."
                      AppLanguage.ARABIC -> "بحث القنوات..."
                      AppLanguage.BADINI, AppLanguage.SORANI -> "لێگەڕیانا کەناڵ..."
                    }

                  Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      modifier = Modifier.weight(1f),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.LiveTv,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                      )
                      Text(
                        text = channelsHeader,
                        style = MaterialTheme.typography.titleSmall.copy(
                          fontWeight = FontWeight.Bold,
                          fontSize = 15.sp,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }

                    IconButton(
                      onClick = {
                        onRefreshChannels()
                        reloadTrigger++
                      },
                      modifier = Modifier.testTag("portrait_channels_refresh"),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh channels",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }

                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = Color(0xFF14161E),
                      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                      modifier = Modifier.weight(1f).height(40.dp),
                    ) {
                      Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.Search,
                          contentDescription = null,
                          tint = TextMuted,
                          modifier = Modifier.size(16.dp),
                        )
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                          if (channelSearch.isEmpty()) {
                            Text(
                              text = chanSearchHint,
                              style = MaterialTheme.typography.bodySmall,
                              color = TextMuted,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis,
                            )
                          }
                          BasicTextField(
                            value = channelSearch,
                            onValueChange = { channelSearch = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = Color.White, fontSize = 13.sp),
                            cursorBrush = SolidColor(PlayerCrimsonBright),
                            modifier = Modifier.fillMaxWidth().testTag("portrait_channel_search"),
                          )
                        }
                        if (channelSearch.isNotEmpty()) {
                          Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear",
                            tint = TextSecondary,
                            modifier =
                              Modifier.minimumInteractiveComponentSize()
                                .size(16.dp)
                                .clickable { channelSearch = "" },
                          )
                        }
                      }
                    }

                    Box(
                      contentAlignment = Alignment.Center,
                      modifier =
                        Modifier.minimumInteractiveComponentSize()
                          .clip(RoundedCornerShape(10.dp))
                          .clickable { onlyFavoritesFilter = !onlyFavoritesFilter }
                          .testTag("portrait_favorites_filter"),
                    ) {
                      Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (onlyFavoritesFilter) Color(0x33E50914) else Color(0xFF14161E),
                        border =
                          BorderStroke(
                            1.dp,
                            if (onlyFavoritesFilter) PlayerCrimsonBright else Color.White.copy(alpha = 0.08f),
                          ),
                        modifier = Modifier.size(40.dp),
                      ) {
                        Box(contentAlignment = Alignment.Center) {
                          Icon(
                            imageVector =
                              if (onlyFavoritesFilter) Icons.Filled.Favorite
                              else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorites filter",
                            tint = if (onlyFavoritesFilter) PlayerCrimsonBright else Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(18.dp),
                          )
                        }
                      }
                    }
                  }

                  if (portraitChannelList.isEmpty()) {
                    Box(
                      modifier = Modifier.fillMaxSize().padding(16.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text =
                          when (language) {
                            AppLanguage.ENGLISH -> "No channels found"
                            AppLanguage.ARABIC -> "لا توجد قنوات"
                            AppLanguage.BADINI, AppLanguage.SORANI -> "چ کەناڵ نەهاتنە دیتن"
                          },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                      )
                    }
                  } else {
                    LazyColumn(
                      state = portraitChannelListState,
                      verticalArrangement = Arrangement.spacedBy(4.dp),
                      contentPadding = PaddingValues(bottom = 12.dp),
                      modifier = Modifier.fillMaxSize(),
                    ) {
                      items(
                        items = portraitChannelList,
                        key = { it.id },
                        contentType = { "zapper_channel" },
                      ) { item ->
                        val isCurrent = item.id == channel.id
                        val isFavorite = favoriteIds.contains(item.id)
                        Row(
                          modifier =
                            Modifier.fillMaxWidth()
                              .heightIn(min = 50.dp)
                              .clip(RoundedCornerShape(10.dp))
                              .background(if (isCurrent) Color(0x28E50914) else Color.Transparent)
                              .clickable { onSelectChannel(item) }
                              .padding(start = 6.dp, end = 2.dp, top = 6.dp, bottom = 6.dp)
                              .testTag("zapper_item_${item.id}"),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                          if (isCurrent) {
                            Icon(
                              imageVector = Icons.Filled.PlayArrow,
                              contentDescription = "Playing",
                              tint = PlayerCrimsonBright,
                              modifier = Modifier.size(14.dp),
                            )
                          }
                          ChannelEmblem(channel = item, sizeDp = 28)
                          Text(
                            text = item.nameKu.ifBlank { item.name },
                            style = MaterialTheme.typography.bodyMedium.copy(
                              fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                              fontSize = 13.5.sp,
                            ),
                            color = if (isCurrent) PlayerCrimsonBright else Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                          )
                          IconButton(
                            onClick = { onToggleFavorite(item.id) },
                            modifier = Modifier.testTag("zapper_fav_${item.id}"),
                          ) {
                            Icon(
                              imageVector =
                                if (isFavorite) Icons.Filled.Favorite
                                else Icons.Outlined.FavoriteBorder,
                              contentDescription = "Favorite ${item.name}",
                              tint =
                                if (isFavorite) PlayerCrimsonBright
                                else Color.White.copy(alpha = 0.55f),
                              modifier = Modifier.size(18.dp),
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          } else {
            // ────────── INLINE EVENTS / MATCHES TAB ──────────
            val eventsTitle =
              when (language) {
                AppLanguage.ENGLISH -> "Live & Upcoming Events"
                AppLanguage.ARABIC -> "المباريات المباشرة"
                AppLanguage.BADINI, AppLanguage.SORANI -> "یاریێن ئەڤرۆ"
              }
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.EmojiEvents,
                  contentDescription = null,
                  tint = PlayerCrimsonBright,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = eventsTitle,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
              IconButton(
                onClick = onRefreshMatches,
                modifier = Modifier.testTag("portrait_events_refresh"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Refresh,
                  contentDescription = "Refresh matches",
                  tint = Color.White.copy(alpha = 0.85f),
                  modifier = Modifier.size(20.dp),
                )
              }
            }

            if (matches.isEmpty()) {
              Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center,
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.SportsSoccer,
                    contentDescription = null,
                    tint = PlayerCrimsonBright,
                    modifier = Modifier.size(36.dp),
                  )
                  Text(
                    text =
                      when (language) {
                        AppLanguage.ENGLISH -> "No scheduled events right now"
                        AppLanguage.ARABIC -> "لا توجد مباريات حالياً"
                        AppLanguage.BADINI, AppLanguage.SORANI -> "د نها دا چ یاری نینن"
                      },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            } else {
              LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize(),
              ) {
                items(items = matches, key = { it.id }, contentType = { "portrait_event" }) { match ->
                  val isLive = match.matchStatus == MatchStatus.LIVE
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF14151D),
                    border =
                      BorderStroke(
                        1.dp,
                        if (isLive) PlayerCrimsonBright.copy(alpha = 0.65f)
                        else Color.White.copy(alpha = 0.08f),
                      ),
                    modifier =
                      Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onWatchMatch(match) }
                        .testTag("portrait_event_${match.id}"),
                  ) {
                    Column(
                      modifier = Modifier.fillMaxWidth().padding(12.dp),
                      verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        Text(
                          text = match.leagueName.uppercase(),
                          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                          color = Color(0xFFFF8A90),
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                          modifier = Modifier.weight(1f),
                        )
                        if (isLive) {
                          Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                          ) {
                            LivePulseDot(color = EmeraldLive, sizeDp = 6)
                            Text(
                              text = "LIVE",
                              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                              color = EmeraldLive,
                            )
                          }
                        } else {
                          Text(
                            text = match.matchTimeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                          )
                        }
                      }

                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        PortraitMatchTeamBadge(
                          name = match.homeTeam,
                          logoUrl = match.homeLogoUrl,
                          modifier = Modifier.weight(1f),
                        )
                        Text(
                          text =
                            if (match.homeScore != null && match.awayScore != null) {
                              "${match.homeScore} - ${match.awayScore}"
                            } else {
                              "VS"
                            },
                          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                          color = Color.White,
                          modifier = Modifier.padding(horizontal = 8.dp),
                        )
                        PortraitMatchTeamBadge(
                          name = match.awayTeam,
                          logoUrl = match.awayLogoUrl,
                          modifier = Modifier.weight(1f),
                        )
                      }

                      if (match.channelLabel.isNotBlank()) {
                        Row(
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                          Icon(
                            imageVector = Icons.Filled.LiveTv,
                            contentDescription = null,
                            tint = PlayerCrimsonBright,
                            modifier = Modifier.size(14.dp),
                          )
                          Text(
                            text = match.channelLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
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

        if (!isTvDevice) {
          ModernIptvBottomDock(
            activeTab = MainNavTab.GUIDE,
            appIcons = iconsConfig,
            language = language,
            activeColor = PlayerCrimsonBright,
            onSelectTab = onSelectBottomTab,
          )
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
      fallbackQuality = activeQuality,
      isVodMode = isVodMode,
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
      selectedServerId = selectedServer.id,
      onSelectServer = { chosen ->
        triedServerIds = emptySet()
        selectedServerId = chosen.id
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

  if (showAudioDialog && !isInPipMode) {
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

  if (showSleepTimerDialog && !isInPipMode) {
    SleepTimerDialog(
      remainingSec = sleepTimerRemainingSec,
      onSelectMinutes = onSetSleepTimerMinutes,
      onDismiss = { showSleepTimerDialog = false },
    )
  }

  if (showSecondaryChannelPicker && !isInPipMode) {
    SplitChannelPickerDialog(
      channels = allChannels,
      selectedChannelId = secondaryMultiViewChannel?.id,
      language = language,
      onSelect = { chosen ->
        secondaryMultiViewChannel = chosen
        multiViewActiveAudioSlot = 1
        showSecondaryChannelPicker = false
      },
      onDismiss = { showSecondaryChannelPicker = false },
    )
  }

  if (showFullEpgGuide && !isInPipMode) {
    FullEpgGuideDialog(
      channels = allChannels,
      epgPrograms = epgPrograms,
      language = language,
      builtInPackageOverrides = builtInPackageOverrides,
      activeChannelId = channel?.id,
      isTvDevice = isTvDevice,
      onPlayChannel = { chosen -> onSelectChannel(chosen) },
      onDismiss = { showFullEpgGuide = false },
    )
  }
}

@Composable
private fun MultiViewPaneOverlayBadge(
  channelName: String,
  isAudioActive: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = Color(0xB80E1018),
    border = BorderStroke(1.dp, if (isAudioActive) CyanSport else Color.White.copy(alpha = 0.22f)),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector =
          if (isAudioActive) Icons.AutoMirrored.Filled.VolumeUp
          else Icons.AutoMirrored.Filled.VolumeOff,
        contentDescription = null,
        tint = if (isAudioActive) CyanSport else TextMuted,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = channelName,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.widthIn(max = 150.dp),
      )
    }
  }
}

@OptIn(UnstableApi::class)
@Composable
private fun SplitSecondaryChannelPane(
  channel: TvChannel,
  isAudioActive: Boolean,
  resizeMode: Int,
  onActivateAudio: () -> Unit,
  onPickChannel: () -> Unit,
  onCloseMultiView: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val currentAudioActive by rememberUpdatedState(isAudioActive)
  val secondaryPlayer = remember(context.applicationContext) {
    ExoPlayerSupport.buildStreamingExoPlayer(
      context = context.applicationContext,
      preferSoftwareAudio = true,
      preferSoftwareVideo = false,
      isVod = false,
    )
  }
  var secBuffering by remember(channel.id) { mutableStateOf(true) }

  DisposableEffect(secondaryPlayer) {
    val listener = object : Player.Listener {
      override fun onPlaybackStateChanged(playbackState: Int) {
        secBuffering = playbackState == Player.STATE_BUFFERING
        if (playbackState == Player.STATE_READY) {
          secondaryPlayer.volume = if (currentAudioActive) 1f else 0f
        }
      }
    }
    secondaryPlayer.addListener(listener)
    onDispose {
      secondaryPlayer.removeListener(listener)
      ExoPlayerSupport.safeRelease(secondaryPlayer)
    }
  }

  LaunchedEffect(secondaryPlayer, isAudioActive) {
    secondaryPlayer.volume = if (isAudioActive) 1f else 0f
  }

  LaunchedEffect(secondaryPlayer, channel.streamUrl) {
    secBuffering = true
    runCatching {
      val mediaItem = ExoPlayerSupport.buildStreamMediaItem(url = channel.streamUrl)
      secondaryPlayer.setMediaItem(mediaItem, true)
      secondaryPlayer.volume = if (currentAudioActive) 1f else 0f
      secondaryPlayer.prepare()
      secondaryPlayer.playWhenReady = true
    }
  }

  Box(
    modifier = modifier.background(Color.Black).clickable(onClick = onActivateAudio),
  ) {
    AndroidView(
      factory = { ctx ->
        (LayoutInflater.from(ctx).inflate(R.layout.player_view_texture, null, false) as PlayerView).apply {
          useController = false
          layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
          )
          player = secondaryPlayer
        }
      },
      update = { pv ->
        pv.player = secondaryPlayer
        pv.resizeMode = resizeMode
      },
      onRelease = { pv -> pv.player = null },
      modifier = Modifier.fillMaxSize(),
    )

    if (secBuffering) {
      CircularProgressIndicator(
        color = CyanSport,
        strokeWidth = 2.4.dp,
        modifier = Modifier.size(30.dp).align(Alignment.Center),
      )
    }

    MultiViewPaneOverlayBadge(
      channelName = channel.nameKu.ifBlank { channel.name },
      isAudioActive = isAudioActive,
      modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
    )

    Row(
      modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      PlayerGlassCircleButton(
        onClick = onPickChannel,
        contentDescription = "Change secondary channel",
        icon = Icons.Filled.SwapHoriz,
        iconSizeDp = 18,
      )
      PlayerGlassCircleButton(
        onClick = onCloseMultiView,
        contentDescription = "Close split view",
        icon = Icons.Filled.Close,
        iconSizeDp = 18,
      )
    }
  }
}

@Composable
private fun SplitChannelPickerDialog(
  channels: List<TvChannel>,
  selectedChannelId: String?,
  language: AppLanguage,
  onSelect: (TvChannel) -> Unit,
  onDismiss: () -> Unit,
) {
  var query by remember { mutableStateOf("") }
  val filtered = remember(channels, query) {
    val q = query.trim().lowercase()
    if (q.isEmpty()) channels.filter { it.streamUrl.isNotBlank() }
    else {
      channels.filter {
        it.streamUrl.isNotBlank() &&
          (it.nameKu.lowercase().contains(q) || it.name.lowercase().contains(q))
      }
    }
  }
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ObsidianSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.ViewColumn, contentDescription = null, tint = CyanSport, modifier = Modifier.size(22.dp))
        Text(
          text =
            when (language) {
              AppLanguage.ENGLISH -> "Pick Second Channel"
              AppLanguage.ARABIC -> "اختر القناة الثانية"
              else -> "کەناڵێ دوویێ هەلبژێرە"
            },
          style = MaterialTheme.typography.titleLarge,
        )
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = ObsidianSurfaceElevated,
          border = BorderStroke(1.dp, BorderSubtle),
          modifier = Modifier.fillMaxWidth().height(44.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
              if (query.isEmpty()) {
                Text("لێگەڕیان...", style = MaterialTheme.typography.bodySmall, color = TextMuted)
              }
              BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                cursorBrush = SolidColor(CyanSport),
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }
        LazyColumn(
          modifier = Modifier.heightIn(max = 320.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(filtered, key = { "split_pick_${it.id}" }) { ch ->
            val selected = ch.id == selectedChannelId
            var focused by remember { mutableStateOf(false) }
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) CrimsonBroadcast.copy(alpha = 0.35f) else ObsidianSurfaceElevated,
              border = BorderStroke(if (focused) 2.dp else 1.dp, if (focused) Color.White else if (selected) CrimsonBright else BorderSubtle),
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .onFocusChanged { focused = it.hasFocus }
                  .clickable { onSelect(ch) },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                ChannelEmblem(channel = ch, sizeDp = 30)
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = ch.nameKu.ifBlank { ch.name },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = ch.qualityBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                  )
                }
                if (selected) {
                  Icon(Icons.Filled.Check, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(18.dp))
                }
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

internal fun formatPlaybackMs(ms: Long): String {
  val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
  val hours = totalSeconds / 3600L
  val minutes = (totalSeconds % 3600L) / 60L
  val seconds = totalSeconds % 60L
  return if (hours > 0L) {
    "%d:%02d:%02d".format(hours, minutes, seconds)
  } else {
    "%02d:%02d".format(minutes, seconds)
  }
}

internal fun formatNetworkSpeed(bytesPerSec: Long): String =
  when {
    bytesPerSec >= 1_048_576L -> "%.1f MB/s".format(bytesPerSec / 1_048_576f)
    bytesPerSec >= 1_024L -> "%d KB/s".format(bytesPerSec / 1_024L)
    else -> "${bytesPerSec.coerceAtLeast(0L)} B/s"
  }

// Reference-video dark-glass + crimson player palette tokens
internal val PlayerCrimsonBright = Color(0xFFE50914)
private val PlayerCrimsonPill = Color(0xC25E161E)
private val PlayerCrimsonPillFocused = Color(0xDE881F29)
private val PlayerGlassFill = Color(0x881A1C22)
private val PlayerGlassBorder = Color(0x38FFFFFF)

@Composable
internal fun PlayerGlassCircleButton(
  onClick: () -> Unit,
  contentDescription: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  isActive: Boolean = false,
  iconTint: Color = Color.White,
  iconSizeDp: Int = 22,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(48.dp)
        .onFocusChanged { isFocused = it.hasFocus }
        .clip(CircleShape)
        .clickable(onClick = onClick),
  ) {
    Surface(
      shape = CircleShape,
      color =
        when {
          isActive -> PlayerCrimsonBright
          isFocused -> Color(0xCC2A2D36)
          else -> PlayerGlassFill
        },
      border =
        BorderStroke(
          width = if (isFocused) 2.dp else 1.dp,
          color =
            when {
              isFocused -> Color.White
              isActive -> PlayerCrimsonBright.copy(alpha = 0.9f)
              else -> PlayerGlassBorder
            },
        ),
      modifier = Modifier.size(42.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          tint = iconTint,
          modifier = Modifier.size(iconSizeDp.dp),
        )
      }
    }
  }
}

@Composable
internal fun PlayerGlassPillButton(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  isCrimsonActive: Boolean = false,
  contentDescription: String = label,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(50.dp),
    color =
      when {
        isCrimsonActive -> Color(0xD6B0121C)
        isFocused -> Color(0xCC2A2D36)
        else -> PlayerGlassFill
      },
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color =
          when {
            isFocused -> Color.White
            isCrimsonActive -> PlayerCrimsonBright
            else -> PlayerGlassBorder
          },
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
      modifier = Modifier.padding(horizontal = 13.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = Color.White,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          letterSpacing = 0.4.sp,
        ),
        color = Color.White,
        maxLines = 1,
      )
    }
  }
}

@Composable
internal fun PlayerDockIconButton(
  onClick: () -> Unit,
  contentDescription: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  isCenterPrimary: Boolean = false,
  isCrimsonFilled: Boolean = false,
  isCrimsonRing: Boolean = false,
  iconSizeDp: Int = 22,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val visualSize = if (isCenterPrimary) 44.dp else 40.dp

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(48.dp)
        .onFocusChanged { isFocused = it.hasFocus }
        .clip(CircleShape)
        .clickable(onClick = onClick),
  ) {
    Surface(
      shape = CircleShape,
      color =
        when {
          isCrimsonFilled -> PlayerCrimsonBright.copy(alpha = 0.88f)
          isCenterPrimary -> Color.White.copy(alpha = if (isFocused) 0.28f else 0.16f)
          isFocused -> Color.White.copy(alpha = 0.22f)
          else -> Color.Transparent
        },
      border =
        when {
          isFocused -> BorderStroke(2.dp, Color.White)
          isCrimsonFilled -> BorderStroke(1.5.dp, Color(0xFFFF525C))
          isCrimsonRing -> BorderStroke(1.5.dp, PlayerCrimsonBright)
          isCenterPrimary -> BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
          else -> null
        },
      modifier = Modifier.size(visualSize),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          tint = Color.White,
          modifier = Modifier.size(iconSizeDp.dp),
        )
      }
    }
  }
}

@Composable
private fun NowPlayingInfoCard(
  channel: TvChannel,
  resolutionLabel: String?,
) {
  val accent = Color(channel.accentColorHex)
  Surface(
    color = ObsidianSurface,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.horizontalGradient(
              colors = listOf(accent.copy(alpha = 0.16f), ObsidianSurface)
            )
          )
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        ChannelEmblem(channel = channel, sizeDp = 48)
        Column {
          Text(
            text = channel.nameKu,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${channel.name} • ${channel.tagline}",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = CrimsonBroadcast.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, CrimsonBroadcast.copy(alpha = 0.45f)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          LivePulseDot(color = CrimsonBright)
          Text(
            text = resolutionLabel ?: channel.qualityBadge,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun ChannelOsdBanner(
  channel: TvChannel?,
  channelNumber: Int?,
  resolutionLabel: String?,
  liveSpeedBps: Long,
  language: AppLanguage,
  allChannels: List<TvChannel> = emptyList(),
  iconsConfig: AppIconsConfig = AppIconsConfig(),
  builtInPackageOverrides: Map<ChannelCategory, CustomChannelPackage> = emptyMap(),
  epgPrograms: List<TvProgram> = emptyList(),
  isTvFullscreen: Boolean,
  visible: Boolean,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = visible && channel != null,
    enter = fadeIn() + slideInVertically { if (isTvFullscreen) it else -it },
    exit = fadeOut() + slideOutVertically { if (isTvFullscreen) it else -it },
    modifier = modifier,
  ) {
    if (channel != null) {
      val nowAndNext =
        remember(channel.id, epgPrograms, visible) {
          EpgScheduleResolver.resolveForChannel(channel.id, epgPrograms)
        }
      val nowLabel =
        when (language) {
          AppLanguage.ENGLISH -> "Now"
          AppLanguage.ARABIC -> "الآن"
          else -> "نها"
        }
      val nextLabel =
        when (language) {
          AppLanguage.ENGLISH -> "Next"
          AppLanguage.ARABIC -> "التالي"
          else -> "دویڤدا"
        }
      if (isTvFullscreen) {
        var nowTimeStr by remember { mutableStateOf("") }
        LaunchedEffect(visible) {
          val timeFmt = SimpleDateFormat("HH:mm", Locale.US)
          while (true) {
            nowTimeStr = timeFmt.format(Date())
            delay(15_000L)
          }
        }
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = Color(0xDC0B0F17),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
          shadowElevation = 14.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              ChannelEmblem(channel = channel, sizeDp = 44)
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  if (channelNumber != null) {
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = Color(0xFFE50914),
                    ) {
                      Text(
                        text = "%03d".format(channelNumber),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                      )
                    }
                  }
                  Text(
                    text = channel.nameKu,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.10f),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(5.dp),
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                      CategoryPackageLogoBadge(
                        category = channel.category,
                        allChannels = allChannels,
                        iconsConfig = iconsConfig,
                        builtInPackageOverrides = builtInPackageOverrides,
                        width = 16.dp,
                        height = 16.dp,
                        circleShape = true,
                      )
                      Text(
                        text = channel.category.localizedLabel(language, builtInPackageOverrides),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.90f),
                        maxLines = 1,
                      )
                    }
                  }
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.12f),
                  ) {
                    Text(
                      text = resolutionLabel ?: channel.qualityBadge,
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                      color = Color.White,
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                  }
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.09f),
                  ) {
                    Text(
                      text = channel.qualityBadge,
                      style = MaterialTheme.typography.labelSmall,
                      color = TextSecondary,
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                  }
                  if (liveSpeedBps >= 0L) {
                    Text(
                      text = formatNetworkSpeed(liveSpeedBps),
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                      color = Color.White.copy(alpha = 0.88f),
                      maxLines = 1,
                    )
                  }
                }
              }

              Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = Color(0xFFB91C1C),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  ) {
                    LivePulseDot(color = Color.White, sizeDp = 6)
                    Text(
                      text = "LIVE",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = Color.White,
                    )
                  }
                }
                if (nowTimeStr.isNotEmpty()) {
                  Text(
                    text = nowTimeStr,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color.White.copy(alpha = 0.85f),
                  )
                }
              }
            }

            Box(
              modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.09f)),
            )

            if (nowAndNext.now != null || nowAndNext.next != null) {
              Row(
                modifier = Modifier.fillMaxWidth().testTag("tv_osd_epg_now_next"),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                nowAndNext.now?.let { prog ->
                  Text(
                    text = "$nowLabel: ${prog.localizedTitle(language)} (${prog.startTime}-${prog.endTime})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                }
                nowAndNext.next?.let { prog ->
                  Text(
                    text = "$nextLabel: ${prog.localizedTitle(language)} (${prog.startTime})",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(0.85f),
                  )
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = resolutionLabel ?: channel.qualityBadge,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
              )
              Text(
                text = "← Show channels   |   ↑↓ Switch channel   |   OK Controls",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
              )
            }
          }
        }
      } else {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xE60B0F19),
          border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.55f)),
          shadowElevation = 10.dp,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (channelNumber != null) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = CrimsonBroadcast,
              ) {
                Text(
                  text = "%02d".format(channelNumber),
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = TextPrimary,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
              }
            }
            ChannelEmblem(channel = channel, sizeDp = 28)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = channel.nameKu,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                LivePulseDot(color = EmeraldLive, sizeDp = 6)
                Text(
                  text = "${channel.qualityBadge} • ${channel.name}",
                  style = MaterialTheme.typography.labelSmall,
                  color = CyanSport,
                )
              }
              nowAndNext.now?.let { prog ->
                Text(
                  text = "$nowLabel: ${prog.localizedTitle(language)} (${prog.startTime})" +
                    (nowAndNext.next?.let { n -> " • $nextLabel: ${n.localizedTitle(language)}" } ?: ""),
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                  color = TextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.testTag("phone_osd_epg_now_next"),
                )
              }
            }
          }
        }
      }
    }
  }
}

@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TransparentChannelZapperDrawer(
  isOpen: Boolean,
  channels: List<TvChannel>,
  currentChannelId: String?,
  categories: List<ChannelCategory>,
  selectedCategory: ChannelCategory,
  customPackages: List<CustomChannelPackage> = emptyList(),
  builtInPackageOverrides: Map<ChannelCategory, CustomChannelPackage> = emptyMap(),
  selectedCustomPackageId: String? = null,
  onSelectCategory: (ChannelCategory) -> Unit,
  onSelectCustomPackage: (String?) -> Unit = {},
  onStepCategory: (Int) -> Unit,
  language: AppLanguage,
  favoriteIds: Set<String>,
  iconsConfig: AppIconsConfig = AppIconsConfig(),
  hasCustomChannelOrder: Boolean = false,
  onMoveChannelOrder: (String, String) -> Unit = { _, _ -> },
  onResetChannelOrder: () -> Unit = {},
  onSelectChannel: (TvChannel) -> Unit,
  onClose: () -> Unit,
) {
  var drawerSearch by remember { mutableStateOf("") }
  var showSearchField by remember { mutableStateOf(false) }
  var isReorderMode by remember { mutableStateOf(false) }
  val categoryListState = rememberLazyListState()
  val channelListState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()
  val categoryFocusRequesters = remember(categories) { List(categories.size) { FocusRequester() } }
  val activeRowFocusRequester = remember { FocusRequester() }
  val firstRowFocusRequester = remember { FocusRequester() }
  val searchFocusRequester = remember { FocusRequester() }
  var searchIsFocused by remember { mutableStateOf(false) }
  var lastFocusedCategoryIndex by remember { mutableIntStateOf(-1) }
  var packagesColumnHasFocus by remember { mutableStateOf(false) }
  var pendingFocusedCategory by remember { mutableStateOf<ChannelCategory?>(null) }

  // Pre-group channels once so rapid package switching on Android TV is O(1) instant.
  val channelsByCategory =
    remember(channels, favoriteIds) {
      buildMap {
        put(ChannelCategory.ALL, channels)
        put(ChannelCategory.FAVORITES, channels.filter { favoriteIds.contains(it.id) })
        ChannelCategoryOrder.defaultOrder.forEach { cat ->
          val pkgId = cat.builtInPackageId()
          put(cat, channels.filter { it.belongsToPackage(pkgId) })
        }
      }
    }

  val filteredChannels =
    remember(channelsByCategory, channels, selectedCategory, selectedCustomPackageId, drawerSearch) {
      val catFiltered =
        if (selectedCustomPackageId != null) {
          channels.filter { it.customPackageId == selectedCustomPackageId }
        } else {
          channelsByCategory[selectedCategory].orEmpty()
        }
      val q = drawerSearch.trim().lowercase()
      if (q.isEmpty()) catFiltered
      else {
        catFiltered.filter {
          it.name.lowercase().contains(q) ||
            it.nameKu.lowercase().contains(q) ||
            it.tagline.lowercase().contains(q)
        }
      }
    }

  val selectedCategoryIndex = categories.indexOf(selectedCategory).coerceAtLeast(0)

  val initialTargetIndex =
    remember(filteredChannels, currentChannelId) {
      val idx = filteredChannels.indexOfFirst { it.id == currentChannelId }
      if (idx >= 0) idx else 0
    }
  val initialTargetChannelId = filteredChannels.getOrNull(initialTargetIndex)?.id

  LaunchedEffect(isOpen) {
    if (!isOpen) {
      isReorderMode = false
      showSearchField = false
      pendingFocusedCategory = null
      packagesColumnHasFocus = false
      return@LaunchedEffect
    }
    pendingFocusedCategory = null
    if (categories.isNotEmpty()) {
      runCatching { categoryListState.scrollToItem(selectedCategoryIndex) }
    }
    if (filteredChannels.isNotEmpty()) {
      runCatching { channelListState.scrollToItem(initialTargetIndex) }
    }
    withFrameNanos {}
    val requested =
      runCatching {
        activeRowFocusRequester.requestFocus()
        true
      }.getOrDefault(false)
    if (!requested) {
      runCatching { firstRowFocusRequester.requestFocus() }
        .onFailure {
          runCatching { categoryFocusRequesters.getOrNull(selectedCategoryIndex)?.requestFocus() }
        }
    }
  }

  LaunchedEffect(pendingFocusedCategory, isOpen) {
    val target = pendingFocusedCategory ?: return@LaunchedEffect
    if (!isOpen || target == selectedCategory) return@LaunchedEffect
    delay(120L)
    onSelectCategory(target)
  }

  LaunchedEffect(selectedCategoryIndex) {
    if (isOpen) {
      runCatching { channelListState.scrollToItem(0) }
      if (!packagesColumnHasFocus) {
        runCatching { categoryListState.scrollToItem((selectedCategoryIndex - 2).coerceAtLeast(0)) }
      }
    }
  }

  val packagesLabel =
    when (language) {
      AppLanguage.ENGLISH -> "Packages"
      AppLanguage.ARABIC -> "الباقات"
      AppLanguage.SORANI, AppLanguage.BADINI -> "باکێج"
    }
  val channelsLabel =
    when (language) {
      AppLanguage.ENGLISH -> "Channels"
      AppLanguage.ARABIC -> "القنوات"
      AppLanguage.SORANI, AppLanguage.BADINI -> "کەناڵ"
    }

  // Force LTR two-column layout matching reference video: Packages on left, Channels on right,
  // fading seamlessly to transparent over the live video!
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Box(
      modifier =
        Modifier.fillMaxHeight()
          .widthIn(min = 390.dp, max = 560.dp)
          .background(
            Brush.horizontalGradient(
              colorStops =
                arrayOf(
                  0.0f to Color(0xF005070B),
                  0.62f to Color(0xCC05070B),
                  0.84f to Color(0x7005070B),
                  1.0f to Color.Transparent,
                )
            )
          )
          .focusGroup()
          .testTag("player_zapper_drawer"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .padding(start = 16.dp, end = 44.dp, top = 14.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Optional collapsible search field so the default overlay stays pure cinema like the video
        if (showSearchField) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xCC12141B),
            border = BorderStroke(1.dp, if (searchIsFocused) PlayerCrimsonBright else Color.White.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth().height(38.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = if (searchIsFocused) PlayerCrimsonBright else Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp),
              )
              Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (drawerSearch.isEmpty()) {
                  Text(
                    text =
                      when (language) {
                        AppLanguage.ARABIC -> "بحث..."
                        AppLanguage.ENGLISH -> "Search channels..."
                        AppLanguage.BADINI, AppLanguage.SORANI -> "لێگەڕیان..."
                      },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.45f),
                    maxLines = 1,
                  )
                }
                BasicTextField(
                  value = drawerSearch,
                  onValueChange = {
                    drawerSearch = it
                    coroutineScope.launch { channelListState.scrollToItem(0) }
                  },
                  singleLine = true,
                  textStyle = MaterialTheme.typography.bodySmall.copy(color = Color.White, fontSize = 13.sp),
                  cursorBrush = SolidColor(PlayerCrimsonBright),
                  modifier =
                    Modifier.fillMaxWidth()
                      .focusRequester(searchFocusRequester)
                      .onFocusChanged { searchIsFocused = it.isFocused || it.hasFocus }
                      .testTag("player_zapper_search"),
                )
              }
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close search",
                tint = Color.White.copy(alpha = 0.8f),
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(18.dp)
                    .clickable {
                      drawerSearch = ""
                      showSearchField = false
                    },
              )
            }
          }
        }

        // Two clean floating columns: Packages (left) | Channels (right)
        Row(
          modifier = Modifier.fillMaxSize(),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // ── LEFT COLUMN: PACKAGES ──
          Column(
            modifier = Modifier.weight(0.44f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = packagesLabel,
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 0.2.sp,
              ),
              color = Color.White,
              maxLines = 1,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )

            LazyColumn(
              state = categoryListState,
              verticalArrangement = Arrangement.spacedBy(4.dp),
              contentPadding = PaddingValues(bottom = 12.dp),
              modifier =
                Modifier.fillMaxSize()
                  .onFocusChanged { packagesColumnHasFocus = it.hasFocus }
                  .focusGroup(),
            ) {
              itemsIndexed(
                items = categories,
                key = { _, cat -> cat.name },
                contentType = { _, _ -> "drawer_package" },
              ) { catIndex, cat ->
                val selected = selectedCustomPackageId == null && cat == selectedCategory
                var itemFocused by remember { mutableStateOf(false) }

                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color =
                    when {
                      itemFocused -> PlayerCrimsonPillFocused
                      selected -> PlayerCrimsonPill
                      else -> Color.Transparent
                    },
                  border =
                    if (itemFocused) BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f))
                    else null,
                  modifier =
                    Modifier.fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(12.dp))
                      .focusRequester(categoryFocusRequesters[catIndex])
                      .onFocusChanged { state ->
                        itemFocused = state.isFocused
                        if (state.isFocused) {
                          lastFocusedCategoryIndex = catIndex
                          pendingFocusedCategory = cat
                        }
                      }
                      .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                          when (event.nativeKeyEvent.keyCode) {
                            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                              pendingFocusedCategory = null
                              if (selectedCategory != cat) {
                                onSelectCategory(cat)
                              }
                              if (filteredChannels.isNotEmpty() || channelsByCategory[cat].orEmpty().isNotEmpty()) {
                                coroutineScope.launch {
                                  withFrameNanos {}
                                  runCatching { activeRowFocusRequester.requestFocus() }
                                    .onFailure { runCatching { firstRowFocusRequester.requestFocus() } }
                                }
                              }
                              true
                            }
                            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                              pendingFocusedCategory = null
                              if (selectedCategory != cat) {
                                onSelectCategory(cat)
                              }
                              if (filteredChannels.isNotEmpty() || channelsByCategory[cat].orEmpty().isNotEmpty()) {
                                coroutineScope.launch {
                                  withFrameNanos {}
                                  runCatching { firstRowFocusRequester.requestFocus() }
                                }
                              }
                              true
                            }
                            else -> false
                          }
                        } else false
                      }
                      .clickable {
                        pendingFocusedCategory = null
                        onSelectCategory(cat)
                        coroutineScope.launch { channelListState.scrollToItem(0) }
                      }
                      .testTag("drawer_package_${cat.name.lowercase()}"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    CategoryPackageLogoBadge(
                      category = cat,
                      allChannels = channels,
                      iconsConfig = iconsConfig,
                      builtInPackageOverrides = builtInPackageOverrides,
                      width = 24.dp,
                      height = 18.dp,
                      cornerRadius = 4.dp,
                    )
                    Text(
                      text = cat.localizedLabel(language, builtInPackageOverrides),
                      style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (selected || itemFocused) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                      ),
                      color = if (selected || itemFocused) Color.White else Color.White.copy(alpha = 0.88f),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }

              itemsIndexed(
                items = customPackages,
                key = { _, pkg -> "drawer_custom_pkg_${pkg.id}" },
                contentType = { _, _ -> "drawer_custom_package" },
              ) { _, pkg ->
                val selected = selectedCustomPackageId == pkg.id
                var itemFocused by remember { mutableStateOf(false) }
                val pkgAccent = Color(pkg.accentColorHex)

                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color =
                    when {
                      itemFocused -> PlayerCrimsonPillFocused
                      selected -> PlayerCrimsonPill
                      else -> Color.Transparent
                    },
                  border =
                    if (itemFocused) BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f))
                    else null,
                  modifier =
                    Modifier.fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(12.dp))
                      .onFocusChanged { state ->
                        itemFocused = state.isFocused
                        if (state.isFocused) {
                          pendingFocusedCategory = null
                        }
                      }
                      .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                          when (event.nativeKeyEvent.keyCode) {
                            KeyEvent.KEYCODE_DPAD_RIGHT,
                            KeyEvent.KEYCODE_DPAD_CENTER,
                            KeyEvent.KEYCODE_ENTER -> {
                              pendingFocusedCategory = null
                              onSelectCustomPackage(pkg.id)
                              coroutineScope.launch {
                                channelListState.scrollToItem(0)
                                withFrameNanos {}
                                runCatching { firstRowFocusRequester.requestFocus() }
                              }
                              true
                            }
                            else -> false
                          }
                        } else false
                      }
                      .clickable {
                        pendingFocusedCategory = null
                        onSelectCustomPackage(pkg.id)
                        coroutineScope.launch { channelListState.scrollToItem(0) }
                      }
                      .testTag("drawer_custom_pkg_${pkg.id}"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Box(
                      modifier =
                        Modifier.size(24.dp)
                          .clip(CircleShape)
                          .background(pkgAccent.copy(alpha = 0.25f))
                          .border(1.dp, pkgAccent.copy(alpha = 0.7f), CircleShape),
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
                          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                          color = Color.White,
                          maxLines = 1,
                        )
                      }
                    }
                    Text(
                      text = pkg.localizedName(language),
                      style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (selected || itemFocused) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                      ),
                      color = if (selected || itemFocused) Color.White else Color.White.copy(alpha = 0.88f),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }

          // ── RIGHT COLUMN: CHANNELS ──
          Column(
            modifier = Modifier.weight(0.56f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = channelsLabel,
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  letterSpacing = 0.2.sp,
                ),
                color = Color.White,
                maxLines = 1,
              )

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                IconButton(
                  onClick = {
                    showSearchField = !showSearchField
                    if (showSearchField) {
                      coroutineScope.launch {
                        withFrameNanos {}
                        runCatching { searchFocusRequester.requestFocus() }
                      }
                    }
                  },
                  modifier = Modifier.testTag("drawer_search_toggle"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search channels",
                    tint = if (showSearchField) PlayerCrimsonBright else Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(18.dp),
                  )
                }
                IconButton(
                  onClick = {
                    if (!isReorderMode && drawerSearch.isNotEmpty()) drawerSearch = ""
                    isReorderMode = !isReorderMode
                  },
                  modifier = Modifier.testTag("drawer_reorder_toggle"),
                ) {
                  Icon(
                    imageVector = if (isReorderMode) Icons.Filled.Check else Icons.Filled.SwapVert,
                    contentDescription =
                      if (isReorderMode) reorderDoneLabel(language)
                      else reorderChannelsLabel(language),
                    tint = if (isReorderMode) PlayerCrimsonBright else Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(18.dp),
                  )
                }
                IconButton(
                  onClick = onClose,
                  modifier = Modifier.testTag("player_zapper_close_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close drawer",
                    tint = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }

            if (isReorderMode && hasCustomChannelOrder) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0x44FFFFFF),
                modifier =
                  Modifier.padding(start = 8.dp)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                      onResetChannelOrder()
                      isReorderMode = false
                    }
                    .testTag("drawer_reorder_reset"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.RestartAlt,
                    contentDescription = resetOrderLabel(language),
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = resetOrderLabel(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                  )
                }
              }
            }

            if (filteredChannels.isEmpty()) {
              Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "چ کەناڵ نەهاتنە دیتن",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color.White.copy(alpha = 0.65f),
                )
              }
            } else {
              LazyColumn(
                state = channelListState,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
                modifier = Modifier.fillMaxSize().focusGroup(),
              ) {
                itemsIndexed(
                  filteredChannels,
                  key = { _, ch -> ch.id },
                  contentType = { _, _ -> "drawer_channel" },
                ) { index, item ->
                  val isCurrent = item.id == currentChannelId
                  val rowFocusModifier =
                    Modifier.let { base ->
                      when {
                        item.id == initialTargetChannelId && index == 0 ->
                          base.focusRequester(activeRowFocusRequester).focusRequester(firstRowFocusRequester)
                        item.id == initialTargetChannelId ->
                          base.focusRequester(activeRowFocusRequester)
                        index == 0 ->
                          base.focusRequester(firstRowFocusRequester)
                        else -> base
                      }
                    }
                  ZapperChannelRowItem(
                    index = index + 1,
                    channel = item,
                    isCurrent = isCurrent,
                    language = language,
                    isReorderMode = isReorderMode,
                    canMoveUp = index > 0,
                    canMoveDown = index < filteredChannels.lastIndex,
                    onMoveUp = {
                      if (index > 0) onMoveChannelOrder(item.id, filteredChannels[index - 1].id)
                    },
                    onMoveDown = {
                      if (index < filteredChannels.lastIndex) {
                        onMoveChannelOrder(item.id, filteredChannels[index + 1].id)
                      }
                    },
                    onFocusPackagesColumn = {
                      val targetCatIdx =
                        if (lastFocusedCategoryIndex in categories.indices) lastFocusedCategoryIndex
                        else selectedCategoryIndex
                      runCatching { categoryFocusRequesters.getOrNull(targetCatIdx)?.requestFocus() }
                    },
                    onClick = { onSelectChannel(item) },
                    modifier = rowFocusModifier,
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
private fun ZapperChannelRowItem(
  index: Int,
  channel: TvChannel,
  isCurrent: Boolean,
  language: AppLanguage,
  isReorderMode: Boolean = false,
  canMoveUp: Boolean = false,
  canMoveDown: Boolean = false,
  onMoveUp: () -> Unit = {},
  onMoveDown: () -> Unit = {},
  onFocusPackagesColumn: () -> Unit = {},
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color =
      when {
        isFocused -> PlayerCrimsonPillFocused
        isCurrent -> PlayerCrimsonPill
        else -> Color.Transparent
      },
    border =
      if (isFocused) BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f))
      else null,
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .onFocusChanged { isFocused = it.isFocused }
        .onPreviewKeyEvent { event ->
          if (event.type == KeyEventType.KeyDown) {
            when (event.nativeKeyEvent.keyCode) {
              KeyEvent.KEYCODE_DPAD_LEFT -> {
                if (!isReorderMode) {
                  onFocusPackagesColumn()
                  true
                } else false
              }
              KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                onClick()
                true
              }
              else -> false
            }
          } else false
        }
        .minimumInteractiveComponentSize()
        .clickable(onClick = onClick)
        .testTag("zapper_row_${channel.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f),
      ) {
        if (isCurrent) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = "Now playing",
            tint = PlayerCrimsonBright,
            modifier = Modifier.size(14.dp),
          )
        }
        ChannelEmblem(
          channel = channel,
          sizeDp = 26,
        )
        Text(
          text = channel.nameKu.ifBlank { channel.name },
          style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = if (isCurrent || isFocused) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = 14.sp,
          ),
          color = if (isCurrent || isFocused) Color.White else Color.White.copy(alpha = 0.92f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (isReorderMode) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onMoveUp,
            enabled = canMoveUp,
            modifier = Modifier.testTag("drawer_move_up_${channel.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.KeyboardArrowUp,
              contentDescription = moveUpLabel(language),
              tint = if (canMoveUp) Color.White else Color.White.copy(alpha = 0.28f),
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onMoveDown,
            enabled = canMoveDown,
            modifier = Modifier.testTag("drawer_move_down_${channel.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.KeyboardArrowDown,
              contentDescription = moveDownLabel(language),
              tint = if (canMoveDown) Color.White else Color.White.copy(alpha = 0.28f),
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

private fun reorderChannelsLabel(language: AppLanguage): String =
  when (language) {
    AppLanguage.ENGLISH -> "Reorder"
    AppLanguage.ARABIC -> "ترتيب القنوات"
    AppLanguage.SORANI -> "گۆڕینی شوێن"
    AppLanguage.BADINI -> "گوهۆڕینا جهی"
  }

private fun reorderDoneLabel(language: AppLanguage): String =
  when (language) {
    AppLanguage.ENGLISH -> "Done"
    AppLanguage.ARABIC -> "تم"
    AppLanguage.SORANI -> "تەواو"
    AppLanguage.BADINI -> "تەمام"
  }

private fun resetOrderLabel(language: AppLanguage): String =
  when (language) {
    AppLanguage.ENGLISH -> "Reset"
    AppLanguage.ARABIC -> "الافتراضي"
    AppLanguage.SORANI -> "بنەڕەت"
    AppLanguage.BADINI -> "بنەڕەت"
  }

private fun moveUpLabel(language: AppLanguage): String =
  when (language) {
    AppLanguage.ENGLISH -> "Move up"
    AppLanguage.ARABIC -> "نقل للأعلى"
    AppLanguage.SORANI -> "بۆ سەرەوە"
    AppLanguage.BADINI -> "بۆ سەری"
  }

private fun moveDownLabel(language: AppLanguage): String =
  when (language) {
    AppLanguage.ENGLISH -> "Move down"
    AppLanguage.ARABIC -> "نقل للأسفل"
    AppLanguage.SORANI -> "بۆ خوارەوە"
    AppLanguage.BADINI -> "بۆ خوارێ"
  }

internal tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }

@OptIn(UnstableApi::class)
internal fun applyHdrEffectToPlayerView(
  playerView: PlayerView,
  enabled: Boolean,
  colorFilter: ColorMatrixColorFilter,
  paint: Paint,
) {
  val surface = playerView.videoSurfaceView ?: return
  runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      if (surface is TextureView) {
        surface.setLayerPaint(null)
      }
      surface.setRenderEffect(
        if (enabled) RenderEffect.createColorFilterEffect(colorFilter) else null
      )
    } else if (surface is TextureView) {
      surface.setLayerPaint(if (enabled) paint else null)
    }
    surface.invalidate()
  }
}

internal fun openExternalStreamPlayer(
  context: Context,
  streamUrl: String,
) {
  val cleanUrl = ExoPlayerSupport.normalizePlayableUrl(streamUrl)
  if (!cleanUrl.startsWith("http://", ignoreCase = true) && !cleanUrl.startsWith("https://", ignoreCase = true)) {
    Toast.makeText(context, context.getString(R.string.external_player_not_found), Toast.LENGTH_LONG).show()
    return
  }
  val videoIntent =
    Intent(Intent.ACTION_VIEW).apply {
      setDataAndType(Uri.parse(cleanUrl), "video/*")
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
  runCatching { context.startActivity(videoIntent) }
    .onFailure {
      runCatching {
        context.startActivity(
          Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
      }.onFailure {
        Toast.makeText(
          context,
          context.getString(R.string.external_player_not_found),
          Toast.LENGTH_LONG,
        ).show()
      }
    }
}

@Composable
private fun PortraitMatchTeamBadge(
  name: String,
  logoUrl: String?,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = modifier,
  ) {
    Box(
      modifier =
        Modifier.size(34.dp)
          .clip(CircleShape)
          .background(Color.White)
          .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      if (!logoUrl.isNullOrBlank()) {
        val context = LocalContext.current
        val request =
          remember(logoUrl, context) {
            ImageRequest.Builder(context)
              .data(logoUrl)
              .size(96, 96)
              .precision(Precision.INEXACT)
              .crossfade(false)
              .build()
          }
        AsyncImage(
          model = request,
          contentDescription = name,
          contentScale = ContentScale.Fit,
          modifier = Modifier.size(26.dp),
        )
      } else {
        Text(
          text = name.take(2).uppercase(),
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = Color.Black,
        )
      }
    }
    Text(
      text = name,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
      color = TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
  }
}


