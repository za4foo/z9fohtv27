package com.example.ui.screens

import android.net.TrafficStats
import android.os.Process
import android.view.KeyEvent
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.model.AppLanguage
import com.example.model.ChannelCategory
import com.example.model.ChannelCategoryOrder
import com.example.model.EpgScheduleResolver
import com.example.model.TvChannel
import com.example.model.localizedLabel
import com.example.model.localizedTitle
import com.example.player.ExoPlayerSupport
import com.example.ui.TvUiState
import com.example.ui.components.CategoryPackageLogoBadge
import com.example.ui.components.ChannelEmblem
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val TvSplitBg = Color(0xFF0A0B0F)
private val TvSplitSearchBg = Color(0xFF151720)
private val TvSplitCardBg = Color(0xFF13151E)
private val TvSplitCrimson = Color(0xFFE50914)
private val TvSplitCrimsonSelected = Color(0xFFB5161F)

@OptIn(UnstableApi::class)
@Composable
fun TvChannelsSplitScreen(
  uiState: TvUiState,
  onSelectCategory: (ChannelCategory) -> Unit,
  onSelectCustomPackage: (String?) -> Unit = {},
  onPlayFullscreen: (TvChannel) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onRefreshChannels: () -> Unit,
  entryFocusRequester: FocusRequester? = null,
  onMoveFocusLeftToSidebar: (() -> Boolean)? = null,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val coroutineScope = rememberCoroutineScope()
  val language = uiState.language

  var packageSearch by remember { mutableStateOf("") }
  var channelSearch by remember { mutableStateOf("") }
  var onlyFavoritesFilter by remember { mutableStateOf(false) }
  var showFullEpgGuide by remember { mutableStateOf(false) }

  var previewChannel by remember { mutableStateOf<TvChannel?>(null) }

  // Keep local selected category synced with viewModel state
  val activeCategory = uiState.selectedCategory
  val activeCustomPkgId = uiState.selectedCustomPackageId

  val orderedCategories =
    remember(uiState.appHomeConfig.categoryOrderCsv, uiState.builtInPackageOverrides) {
      listOf(ChannelCategory.ALL) +
        ChannelCategoryOrder.resolveVisible(
          uiState.appHomeConfig.categoryOrderCsv,
          uiState.builtInPackageOverrides,
        ) +
        listOf(ChannelCategory.FAVORITES)
    }

  val filteredPackages =
    remember(orderedCategories, packageSearch, language, uiState.builtInPackageOverrides) {
      val q = packageSearch.trim().lowercase()
      if (q.isEmpty()) orderedCategories
      else {
        orderedCategories.filter {
          it.localizedLabel(language, uiState.builtInPackageOverrides).lowercase().contains(q) ||
            it.name.lowercase().contains(q)
        }
      }
    }

  val filteredCustomPackages =
    remember(uiState.customPackages, packageSearch, language) {
      val q = packageSearch.trim().lowercase()
      if (q.isEmpty()) uiState.customPackages
      else {
        uiState.customPackages.filter {
          it.nameKu.lowercase().contains(q) ||
            it.nameEn.lowercase().contains(q) ||
            it.localizedName(language).lowercase().contains(q)
        }
      }
    }

  // Pre-group channels once so rapid D-pad scrolling across Packages is O(1) instant.
  val channelsByCategory =
    remember(uiState.allChannels, uiState.favoriteIds) {
      buildMap {
        put(ChannelCategory.ALL, uiState.allChannels)
        put(
          ChannelCategory.FAVORITES,
          uiState.allChannels.filter { uiState.favoriteIds.contains(it.id) },
        )
        ChannelCategoryOrder.defaultOrder.forEach { cat ->
          val pkgId = cat.builtInPackageId()
          put(cat, uiState.allChannels.filter { it.belongsToPackage(pkgId) })
        }
      }
    }

  val filteredChannels =
    remember(
      channelsByCategory,
      uiState.allChannels,
      activeCategory,
      activeCustomPkgId,
      channelSearch,
      onlyFavoritesFilter,
      uiState.favoriteIds,
    ) {
      val base =
        if (activeCustomPkgId != null) {
          uiState.allChannels.filter { it.customPackageId == activeCustomPkgId }
        } else {
          channelsByCategory[activeCategory].orEmpty()
        }
      val favFiltered =
        if (onlyFavoritesFilter) base.filter { uiState.favoriteIds.contains(it.id) } else base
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

  val packageListState = rememberLazyListState()
  val channelListState = rememberLazyListState()

  val packageFocusMap = remember { mutableMapOf<ChannelCategory, FocusRequester>() }
  fun packageRequester(cat: ChannelCategory): FocusRequester =
    packageFocusMap.getOrPut(cat) { FocusRequester() }

  val customPackageFocusMap = remember { mutableMapOf<String, FocusRequester>() }
  fun customPackageRequester(id: String): FocusRequester =
    customPackageFocusMap.getOrPut(id) { FocusRequester() }

  val packageSearchFocusRequester = remember { FocusRequester() }
  val channelSearchFocusRequester = remember { FocusRequester() }
  val favToggleFocusRequester = remember { FocusRequester() }
  val epgGuideFocusRequester = remember { FocusRequester() }
  val refreshFocusRequester = remember { FocusRequester() }
  val firstChannelFocusRequester = remember { FocusRequester() }
  val activeChannelFocusRequester = remember { FocusRequester() }
  val previewBoxFocusRequester = remember { FocusRequester() }
  val previewFavFocusRequester = remember { FocusRequester() }

  var lastFocusedPackageIndex by remember { mutableIntStateOf(0) }
  var packagesHasFocus by remember { mutableStateOf(false) }
  var pendingFocusedPackage by remember { mutableStateOf<ChannelCategory?>(null) }
  var pendingFocusedCustomPackageId by remember { mutableStateOf<String?>(null) }
  var pendingEnterChannels by remember { mutableStateOf(false) }

  fun focusPackages(): Boolean {
    if (activeCustomPkgId != null) {
      val targetPkg = filteredCustomPackages.firstOrNull { it.id == activeCustomPkgId }
      if (targetPkg != null && runCatching { customPackageRequester(targetPkg.id).requestFocus() }.isSuccess) {
        return true
      }
    }
    val targetCat =
      filteredPackages.firstOrNull { it == activeCategory }
        ?: filteredPackages.getOrNull(lastFocusedPackageIndex)
        ?: filteredPackages.firstOrNull()
    if (targetCat == null) {
      val firstCustom = filteredCustomPackages.firstOrNull()
      if (firstCustom != null) {
        return runCatching { customPackageRequester(firstCustom.id).requestFocus() }.isSuccess
      }
      return runCatching { packageSearchFocusRequester.requestFocus() }.isSuccess
    }
    if (runCatching { packageRequester(targetCat).requestFocus() }.isSuccess) {
      return true
    }
    val targetIdx = filteredPackages.indexOf(targetCat).coerceAtLeast(0)
    coroutineScope.launch {
      runCatching { packageListState.scrollToItem((targetIdx - 1).coerceAtLeast(0)) }
      withFrameNanos {}
      withFrameNanos {}
      if (!runCatching { packageRequester(targetCat).requestFocus() }.isSuccess) {
        runCatching { packageSearchFocusRequester.requestFocus() }
      }
    }
    return true
  }

  fun focusChannels(): Boolean {
    if (filteredChannels.isEmpty()) {
      return runCatching { favToggleFocusRequester.requestFocus() }.isSuccess ||
        runCatching { channelSearchFocusRequester.requestFocus() }.isSuccess
    }
    if (runCatching { activeChannelFocusRequester.requestFocus() }.isSuccess) return true
    if (runCatching { firstChannelFocusRequester.requestFocus() }.isSuccess) return true
    coroutineScope.launch {
      runCatching { channelListState.scrollToItem(0) }
      withFrameNanos {}
      withFrameNanos {}
      if (!runCatching { firstChannelFocusRequester.requestFocus() }.isSuccess) {
        runCatching { favToggleFocusRequester.requestFocus() }
      }
    }
    return true
  }

  // Smooth 100ms debounce so holding UP/DOWN through Packages stays locked at 60fps
  LaunchedEffect(pendingFocusedPackage) {
    val target = pendingFocusedPackage ?: return@LaunchedEffect
    if (target == activeCategory && activeCustomPkgId == null) return@LaunchedEffect
    delay(100L)
    onSelectCategory(target)
  }

  LaunchedEffect(pendingFocusedCustomPackageId) {
    val targetId = pendingFocusedCustomPackageId ?: return@LaunchedEffect
    if (targetId == activeCustomPkgId) return@LaunchedEffect
    delay(100L)
    onSelectCustomPackage(targetId)
  }

  // Safely hand focus into the channel list once a newly selected category has composed
  LaunchedEffect(pendingEnterChannels, activeCategory, activeCustomPkgId, filteredChannels.size) {
    if (!pendingEnterChannels) return@LaunchedEffect
    withFrameNanos {}
    withFrameNanos {}
    if (filteredChannels.isNotEmpty()) {
      runCatching { channelListState.scrollToItem(0) }
      withFrameNanos {}
      val moved =
        runCatching { activeChannelFocusRequester.requestFocus() }.isSuccess ||
          runCatching { firstChannelFocusRequester.requestFocus() }.isSuccess
      if (!moved) {
        runCatching { favToggleFocusRequester.requestFocus() }
      }
    } else {
      runCatching { favToggleFocusRequester.requestFocus() }
    }
    pendingEnterChannels = false
  }

  val selectedPkgIndex = filteredPackages.indexOf(activeCategory).coerceAtLeast(0)
  LaunchedEffect(selectedPkgIndex) {
    runCatching { channelListState.scrollToItem(0) }
    if (!packagesHasFocus && filteredPackages.isNotEmpty()) {
      runCatching { packageListState.scrollToItem((selectedPkgIndex - 2).coerceAtLeast(0)) }
    }
  }

  // Request initial focus onto active package when Channels screen opens
  LaunchedEffect(Unit) {
    if (filteredPackages.isNotEmpty()) {
      runCatching { packageListState.scrollToItem((selectedPkgIndex - 2).coerceAtLeast(0)) }
    }
    withFrameNanos {}
    withFrameNanos {}
    val target = filteredPackages.getOrNull(selectedPkgIndex)
    if (target != null) {
      runCatching { packageRequester(target).requestFocus() }
    }
  }

  val previewId = previewChannel?.id
  val initialPreviewTargetId =
    remember(filteredChannels, previewId) {
      filteredChannels.firstOrNull { it.id == previewId }?.id ?: filteredChannels.firstOrNull()?.id
    }

  // Embedded live preview ExoPlayer — only instantiated once user picks a channel to preview,
  // and cleanly released immediately upon leaving this screen or entering Fullscreen!
  var previewBuffering by remember { mutableStateOf(false) }
  var previewError by remember { mutableStateOf(false) }
  var previewSpeedBps by remember { mutableLongStateOf(-1L) }
  var previewResolution by remember { mutableStateOf<String?>(null) }
  var previewReloadTick by remember { mutableIntStateOf(0) }
  var previewBoxFocused by remember { mutableStateOf(false) }

  val activePreviewUrl = previewChannel?.streamUrl.orEmpty()
  val currentPreviewUrlState by rememberUpdatedState(activePreviewUrl)

  val previewPlayer =
    remember(previewChannel != null) {
      if (previewChannel != null) {
        ExoPlayerSupport.buildStreamingExoPlayer(
          context = context.applicationContext,
          preferSoftwareAudio = true,
          preferSoftwareVideo = ExoPlayerSupport.prefersSoftwareVideo(activePreviewUrl),
          isVod = false,
        )
      } else {
        null
      }
    }

  DisposableEffect(previewPlayer) {
    if (previewPlayer == null) {
      onDispose {}
    } else {
      val listener =
        object : Player.Listener {
          override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
              Player.STATE_BUFFERING -> {
                previewBuffering = true
                previewError = false
              }
              Player.STATE_READY -> {
                previewBuffering = false
                previewError = false
              }
              Player.STATE_ENDED, Player.STATE_IDLE -> {
                previewBuffering = false
              }
            }
          }

          override fun onVideoSizeChanged(videoSize: VideoSize) {
            if (videoSize.height > 0) {
              previewResolution = "${videoSize.height}p"
            }
          }

          override fun onPlayerError(error: PlaybackException) {
            previewBuffering = false
            previewError = true
          }
        }
      previewPlayer.addListener(listener)
      onDispose {
        previewPlayer.removeListener(listener)
        if (currentPreviewUrlState.isNotBlank()) {
          ExoPlayerSupport.recordStreamClosed(currentPreviewUrlState)
        }
        ExoPlayerSupport.safeRelease(previewPlayer)
      }
    }
  }

  DisposableEffect(lifecycleOwner, previewPlayer) {
    if (previewPlayer == null) {
      onDispose {}
    } else {
      val obs = LifecycleEventObserver { _, event ->
        when (event) {
          Lifecycle.Event.ON_PAUSE -> runCatching { previewPlayer.pause() }
          Lifecycle.Event.ON_RESUME -> if (!previewError) runCatching { previewPlayer.play() }
          else -> Unit
        }
      }
      lifecycleOwner.lifecycle.addObserver(obs)
      onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }
  }

  LaunchedEffect(previewPlayer, activePreviewUrl, previewReloadTick) {
    val player = previewPlayer ?: return@LaunchedEffect
    if (activePreviewUrl.isBlank()) return@LaunchedEffect
    previewBuffering = true
    previewError = false
    previewResolution = null
    val mediaItem =
      ExoPlayerSupport.buildStreamMediaItem(
        url = activePreviewUrl,
        forceHlsMime = false,
        forceTsMime = false,
      )
    runCatching {
      player.setMediaItem(mediaItem, true)
      player.prepare()
      player.playWhenReady = true
    }.onFailure {
      previewBuffering = false
      previewError = true
    }
  }

  LaunchedEffect(previewBuffering, previewChannel?.id) {
    if (!previewBuffering || previewChannel == null) {
      previewSpeedBps = -1L
      return@LaunchedEffect
    }
    val uid = Process.myUid()
    var prevBytes = runCatching { TrafficStats.getUidRxBytes(uid) }.getOrDefault(-1L)
    var prevTime = System.currentTimeMillis()
    previewSpeedBps = if (prevBytes >= 0L) 0L else -1L
    while (previewBuffering) {
      delay(500)
      val nowBytes = runCatching { TrafficStats.getUidRxBytes(uid) }.getOrDefault(-1L)
      val nowTime = System.currentTimeMillis()
      val dt = (nowTime - prevTime).coerceAtLeast(1L)
      previewSpeedBps =
        if (prevBytes >= 0L && nowBytes >= prevBytes) ((nowBytes - prevBytes) * 1000L) / dt
        else -1L
      prevBytes = nowBytes
      prevTime = nowTime
    }
  }

  // Live Clock & Date for Right Preview Panel (matches reference video 15:35 / 25/12/2026)
  var timeLabel by remember { mutableStateOf("") }
  var dateLabel by remember { mutableStateOf("") }
  LaunchedEffect(Unit) {
    val timeFmt = SimpleDateFormat("HH:mm", Locale.US)
    val dateFmt = SimpleDateFormat("dd/MM/yyyy", Locale.US)
    while (true) {
      val now = Date()
      timeLabel = timeFmt.format(now)
      dateLabel = dateFmt.format(now)
      delay(15_000L)
    }
  }

  val packagesTitle =
    when (language) {
      AppLanguage.ENGLISH -> "Packages"
      AppLanguage.ARABIC -> "الباقات"
      AppLanguage.BADINI, AppLanguage.SORANI -> "باکێج"
    }
  val channelsTitle =
    when (language) {
      AppLanguage.ENGLISH -> "Channels"
      AppLanguage.ARABIC -> "القنوات"
      AppLanguage.BADINI, AppLanguage.SORANI -> "کەناڵ"
    }
  val searchHint =
    when (language) {
      AppLanguage.ENGLISH -> "Search"
      AppLanguage.ARABIC -> "بحث..."
      AppLanguage.BADINI, AppLanguage.SORANI -> "لێگەڕیان..."
    }
  val searchChannelsHint =
    when (language) {
      AppLanguage.ENGLISH -> "Search Channels..."
      AppLanguage.ARABIC -> "بحث القنوات..."
      AppLanguage.BADINI, AppLanguage.SORANI -> "لێگەڕیانا کەناڵ..."
    }
  val favoritesOnlyText =
    when (language) {
      AppLanguage.ENGLISH -> "Favorites Only"
      AppLanguage.ARABIC -> "المفضلة فقط"
      AppLanguage.BADINI, AppLanguage.SORANI -> "دڵخواز ب تنێ"
    }
  val selectChannelPrompt =
    when (language) {
      AppLanguage.ENGLISH -> "Select a channel"
      AppLanguage.ARABIC -> "اختر قناة"
      AppLanguage.BADINI, AppLanguage.SORANI -> "کەناڵەکی هەلبژێرە"
    }
  val chooseChannelLabel =
    when (language) {
      AppLanguage.ENGLISH -> "Choose a channel"
      AppLanguage.ARABIC -> "اختر قناة للمشاهدة"
      AppLanguage.BADINI, AppLanguage.SORANI -> "کەناڵەکی هەلبژێرە"
    }
  val okFullScreenHint =
    when (language) {
      AppLanguage.ENGLISH -> "OK → Full screen"
      AppLanguage.ARABIC -> "OK ← ملء الشاشة"
      AppLanguage.BADINI, AppLanguage.SORANI -> "OK ← شاشا تەمام"
    }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Row(
      modifier =
        Modifier.fillMaxSize()
          .background(TvSplitBg)
          .testTag("tv_channels_split_screen"),
    ) {
      // ═══════════════════════ PANE 1: PACKAGES ═══════════════════════
      Column(
        modifier =
          Modifier.weight(0.245f)
            .fillMaxHeight()
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
            contentDescription = packagesTitle,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = packagesTitle,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        // TV-safe Packages Search Box (never traps D-pad cursor)
        TvSafeSearchField(
          value = packageSearch,
          onValueChange = { packageSearch = it },
          placeholder = searchHint,
          focusRequester = packageSearchFocusRequester,
          testTag = "tv_packages_search",
          onMoveLeft = { onMoveFocusLeftToSidebar?.invoke() == true },
          onMoveRight = { runCatching { channelSearchFocusRequester.requestFocus() }.isSuccess },
          onMoveDown = {
            val first = filteredPackages.firstOrNull()
            if (first != null) {
              runCatching { packageRequester(first).requestFocus() }.isSuccess
            } else {
              false
            }
          },
          onMoveUp = { true },
        )

        LazyColumn(
          state = packageListState,
          verticalArrangement = Arrangement.spacedBy(4.dp),
          contentPadding = PaddingValues(bottom = 12.dp),
          modifier =
            Modifier.fillMaxSize()
              .onFocusChanged { packagesHasFocus = it.hasFocus }
              .focusGroup(),
        ) {
          itemsIndexed(
            items = filteredPackages,
            key = { _, cat -> cat.name },
            contentType = { _, _ -> "tv_split_package" },
          ) { idx, cat ->
            val selected = activeCustomPkgId == null && cat == activeCategory
            var itemFocused by remember { mutableStateOf(false) }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color =
                when {
                  itemFocused -> TvSplitCrimson
                  selected -> TvSplitCrimsonSelected
                  else -> Color.Transparent
                },
              border =
                if (itemFocused) BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f))
                else null,
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .heightIn(min = 44.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .focusRequester(packageRequester(cat))
                  .then(
                    if (selected && entryFocusRequester != null) {
                      Modifier.focusRequester(entryFocusRequester)
                    } else {
                      Modifier
                    }
                  )
                  .onFocusChanged { state ->
                    itemFocused = state.isFocused
                    if (state.isFocused) {
                      lastFocusedPackageIndex = idx
                      pendingFocusedCustomPackageId = null
                      pendingFocusedPackage = cat
                    }
                  }
                  .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                      when (event.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                          onMoveFocusLeftToSidebar?.invoke() == true
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                          pendingFocusedPackage = null
                          pendingFocusedCustomPackageId = null
                          if (activeCategory != cat || activeCustomPkgId != null) {
                            onSelectCategory(cat)
                            pendingEnterChannels = true
                            true
                          } else {
                            focusChannels()
                          }
                        }
                        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                          pendingFocusedPackage = null
                          pendingFocusedCustomPackageId = null
                          if (activeCategory != cat || activeCustomPkgId != null) {
                            onSelectCategory(cat)
                          }
                          pendingEnterChannels = true
                          true
                        }
                        else -> false
                      }
                    } else false
                  }
                  .clickable {
                    pendingFocusedPackage = null
                    pendingFocusedCustomPackageId = null
                    onSelectCategory(cat)
                    pendingEnterChannels = true
                  }
                  .testTag("tv_split_package_${cat.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
              ) {
                if (itemFocused || selected) {
                  Box(
                    modifier =
                      Modifier.width(3.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = if (itemFocused) 0.95f else 0.7f)),
                  )
                }
                CategoryPackageLogoBadge(
                  category = cat,
                  allChannels = uiState.allChannels,
                  iconsConfig = uiState.appIcons,
                  builtInPackageOverrides = uiState.builtInPackageOverrides,
                  width = 24.dp,
                  height = 24.dp,
                  circleShape = true,
                )
                Text(
                  text = cat.localizedLabel(language, uiState.builtInPackageOverrides),
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (itemFocused || selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                  ),
                  color = if (itemFocused || selected) Color.White else Color.White.copy(alpha = 0.88f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          itemsIndexed(
            items = filteredCustomPackages,
            key = { _, pkg -> "tv_custom_pkg_${pkg.id}" },
            contentType = { _, _ -> "tv_split_custom_package" },
          ) { _, pkg ->
            val selected = activeCustomPkgId == pkg.id
            var itemFocused by remember { mutableStateOf(false) }
            val pkgAccent = Color(pkg.accentColorHex)

            Surface(
              shape = RoundedCornerShape(10.dp),
              color =
                when {
                  itemFocused -> TvSplitCrimson
                  selected -> TvSplitCrimsonSelected
                  else -> Color.Transparent
                },
              border =
                if (itemFocused) BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f))
                else null,
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .heightIn(min = 44.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .focusRequester(customPackageRequester(pkg.id))
                  .then(
                    if (selected && entryFocusRequester != null) {
                      Modifier.focusRequester(entryFocusRequester)
                    } else {
                      Modifier
                    }
                  )
                  .onFocusChanged { state ->
                    itemFocused = state.isFocused
                    if (state.isFocused) {
                      pendingFocusedPackage = null
                      pendingFocusedCustomPackageId = pkg.id
                    }
                  }
                  .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                      when (event.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                          onMoveFocusLeftToSidebar?.invoke() == true
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                          pendingFocusedPackage = null
                          pendingFocusedCustomPackageId = null
                          if (activeCustomPkgId != pkg.id) {
                            onSelectCustomPackage(pkg.id)
                            pendingEnterChannels = true
                            true
                          } else {
                            focusChannels()
                          }
                        }
                        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                          pendingFocusedPackage = null
                          pendingFocusedCustomPackageId = null
                          if (activeCustomPkgId != pkg.id) {
                            onSelectCustomPackage(pkg.id)
                          }
                          pendingEnterChannels = true
                          true
                        }
                        else -> false
                      }
                    } else false
                  }
                  .clickable {
                    pendingFocusedPackage = null
                    pendingFocusedCustomPackageId = null
                    onSelectCustomPackage(pkg.id)
                    pendingEnterChannels = true
                  }
                  .testTag("tv_split_custom_pkg_${pkg.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
              ) {
                if (itemFocused || selected) {
                  Box(
                    modifier =
                      Modifier.width(3.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = if (itemFocused) 0.95f else 0.7f)),
                  )
                }
                Box(
                  modifier =
                    Modifier.size(24.dp)
                      .clip(CircleShape)
                      .background(pkgAccent.copy(alpha = 0.28f))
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
                    fontWeight = if (itemFocused || selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                  ),
                  color = if (itemFocused || selected) Color.White else Color.White.copy(alpha = 0.88f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      VerticalDivider(
        thickness = 1.dp,
        color = Color.White.copy(alpha = 0.08f),
        modifier = Modifier.fillMaxHeight(),
      )

      // ═══════════════════════ PANE 2: CHANNELS ═══════════════════════
      Column(
        modifier =
          Modifier.weight(0.345f)
            .fillMaxHeight()
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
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
              contentDescription = channelsTitle,
              tint = Color.White.copy(alpha = 0.9f),
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = channelsTitle,
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
              ),
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            var epgGuideFocused by remember { mutableStateOf(false) }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (epgGuideFocused) TvSplitCrimson else Color(0xFF1A1D28),
              border = BorderStroke(if (epgGuideFocused) 2.dp else 1.dp, if (epgGuideFocused) Color.White else Color.White.copy(alpha = 0.2f)),
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .heightIn(min = 36.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .focusRequester(epgGuideFocusRequester)
                  .onFocusChanged { epgGuideFocused = it.isFocused }
                  .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                      when (event.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_DPAD_LEFT -> focusPackages()
                        KeyEvent.KEYCODE_DPAD_DOWN ->
                          runCatching { channelSearchFocusRequester.requestFocus() }.isSuccess
                        KeyEvent.KEYCODE_DPAD_RIGHT ->
                          runCatching { refreshFocusRequester.requestFocus() }.isSuccess
                        else -> false
                      }
                    } else false
                  }
                  .clickable { showFullEpgGuide = true }
                  .testTag("tv_split_full_epg_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Schedule,
                  contentDescription = "EPG Schedule Guide",
                  tint = Color.White,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = "EPG",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
            }

            var refreshFocused by remember { mutableStateOf(false) }
            IconButton(
              onClick = onRefreshChannels,
              modifier =
                Modifier
                  .focusRequester(refreshFocusRequester)
                  .onFocusChanged { refreshFocused = it.isFocused }
                  .then(
                    if (refreshFocused) Modifier.border(2.dp, Color.White, CircleShape)
                    else Modifier
                  )
                  .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                      when (event.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_DPAD_LEFT ->
                          runCatching { epgGuideFocusRequester.requestFocus() }.isSuccess
                        KeyEvent.KEYCODE_DPAD_DOWN ->
                          runCatching { channelSearchFocusRequester.requestFocus() }.isSuccess
                        KeyEvent.KEYCODE_DPAD_RIGHT ->
                          runCatching { previewBoxFocusRequester.requestFocus() }.isSuccess
                        else -> false
                      }
                    } else false
                  }
                  .testTag("tv_split_refresh_channels"),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = "Refresh channels",
                tint = if (refreshFocused) Color.White else Color.White.copy(alpha = 0.78f),
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        // TV-safe Channels Search Box (never traps D-pad cursor)
        TvSafeSearchField(
          value = channelSearch,
          onValueChange = { channelSearch = it },
          placeholder = searchChannelsHint,
          focusRequester = channelSearchFocusRequester,
          testTag = "tv_channels_search",
          onMoveLeft = { runCatching { packageSearchFocusRequester.requestFocus() }.isSuccess || focusPackages() },
          onMoveRight = { runCatching { previewBoxFocusRequester.requestFocus() }.isSuccess },
          onMoveUp = { runCatching { refreshFocusRequester.requestFocus() }.isSuccess },
          onMoveDown = { runCatching { favToggleFocusRequester.requestFocus() }.isSuccess },
        )

        // Favorites Only Toggle Row (matches video)
        var favToggleFocused by remember { mutableStateOf(false) }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color =
            when {
              favToggleFocused -> TvSplitCrimson.copy(alpha = 0.9f)
              onlyFavoritesFilter -> Color(0x28E50914)
              else -> Color.Transparent
            },
          border =
            if (favToggleFocused) BorderStroke(1.dp, Color.White.copy(alpha = 0.75f))
            else if (onlyFavoritesFilter) BorderStroke(1.dp, TvSplitCrimson.copy(alpha = 0.6f))
            else null,
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .heightIn(min = 38.dp)
              .clip(RoundedCornerShape(10.dp))
              .focusRequester(favToggleFocusRequester)
              .onFocusChanged { favToggleFocused = it.isFocused }
              .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                  when (event.nativeKeyEvent.keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> focusPackages()
                    KeyEvent.KEYCODE_DPAD_RIGHT ->
                      runCatching { previewBoxFocusRequester.requestFocus() }.isSuccess
                    KeyEvent.KEYCODE_DPAD_UP ->
                      runCatching { channelSearchFocusRequester.requestFocus() }.isSuccess
                    KeyEvent.KEYCODE_DPAD_DOWN ->
                      if (filteredChannels.isNotEmpty()) focusChannels() else true
                    else -> false
                  }
                } else false
              }
              .clickable { onlyFavoritesFilter = !onlyFavoritesFilter }
              .testTag("tv_split_favorites_only"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector =
                if (onlyFavoritesFilter) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = favoritesOnlyText,
              tint =
                if (onlyFavoritesFilter || favToggleFocused) Color.White
                else Color.White.copy(alpha = 0.72f),
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = favoritesOnlyText,
              style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
              ),
              color = if (onlyFavoritesFilter || favToggleFocused) Color.White else Color.White.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (filteredChannels.isEmpty()) {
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
            state = channelListState,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
            modifier = Modifier.fillMaxSize().focusGroup(),
          ) {
            itemsIndexed(
              items = filteredChannels,
              key = { _, ch -> ch.id },
              contentType = { _, _ -> "tv_split_channel" },
            ) { index, ch ->
              val isPreviewing = previewChannel?.id == ch.id
              val isFav = uiState.favoriteIds.contains(ch.id)
              var chFocused by remember { mutableStateOf(false) }

              val focusMod =
                when {
                  ch.id == initialPreviewTargetId && index == 0 ->
                    Modifier.focusRequester(activeChannelFocusRequester).focusRequester(firstChannelFocusRequester)
                  ch.id == initialPreviewTargetId ->
                    Modifier.focusRequester(activeChannelFocusRequester)
                  index == 0 ->
                    Modifier.focusRequester(firstChannelFocusRequester)
                  else -> Modifier
                }

              Surface(
                shape = RoundedCornerShape(10.dp),
                color =
                  when {
                    chFocused -> TvSplitCrimson
                    isPreviewing -> Color(0xFF281216)
                    else -> Color.Transparent
                  },
                border =
                  when {
                    chFocused -> BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f))
                    isPreviewing -> BorderStroke(1.dp, TvSplitCrimson.copy(alpha = 0.65f))
                    else -> null
                  },
                modifier =
                  focusMod
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .onFocusChanged { chFocused = it.isFocused }
                    .onPreviewKeyEvent { event ->
                      if (event.type == KeyEventType.KeyDown) {
                        when (event.nativeKeyEvent.keyCode) {
                          KeyEvent.KEYCODE_DPAD_LEFT -> focusPackages()
                          KeyEvent.KEYCODE_DPAD_RIGHT ->
                            runCatching { previewBoxFocusRequester.requestFocus() }.isSuccess
                          KeyEvent.KEYCODE_DPAD_UP ->
                            if (index == 0) {
                              runCatching { favToggleFocusRequester.requestFocus() }.isSuccess
                            } else {
                              false
                            }
                          KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                            if (previewChannel?.id == ch.id) {
                              onPlayFullscreen(ch)
                            } else {
                              previewChannel = ch
                            }
                            true
                          }
                          else -> false
                        }
                      } else false
                    }
                    .clickable {
                      if (previewChannel?.id == ch.id) {
                        onPlayFullscreen(ch)
                      } else {
                        previewChannel = ch
                      }
                    }
                    .testTag("tv_split_channel_${ch.id}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                  ChannelEmblem(
                    channel = ch,
                    sizeDp = 26,
                    circular = true,
                  )
                  if (isPreviewing) {
                    Icon(
                      imageVector = Icons.Filled.PlayArrow,
                      contentDescription = "Playing preview",
                      tint = if (chFocused) Color.White else TvSplitCrimson,
                      modifier = Modifier.size(15.dp),
                    )
                  }
                  Text(
                    text = ch.nameKu.ifBlank { ch.name },
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontWeight = if (chFocused || isPreviewing) FontWeight.Bold else FontWeight.Medium,
                      fontSize = 13.sp,
                    ),
                    color = if (chFocused || isPreviewing) Color.White else Color.White.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  if (isFav) {
                    Icon(
                      imageVector = Icons.Filled.Favorite,
                      contentDescription = "Favorite",
                      tint = if (chFocused) Color.White else TvSplitCrimson,
                      modifier = Modifier.size(13.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }

      VerticalDivider(
        thickness = 1.dp,
        color = Color.White.copy(alpha = 0.08f),
        modifier = Modifier.fillMaxHeight(),
      )

      // ═══════════════════════ PANE 3: CLOCK + LIVE PREVIEW + CHANNEL CARD ═══════════════════════
      Column(
        modifier =
          Modifier.weight(0.41f)
            .fillMaxHeight()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Top Right Clock & Date
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.End,
        ) {
          Text(
            text = timeLabel,
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 22.sp,
            ),
            color = Color.White,
          )
          Text(
            text = dateLabel,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            color = TextSecondary,
          )
        }

        // Center 16:9 Live Preview Video Card
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .aspectRatio(16f / 9f)
              .clip(RoundedCornerShape(14.dp))
              .background(TvSplitCardBg)
              .border(
                width = if (previewBoxFocused || previewChannel != null) 2.dp else 1.dp,
                color =
                  when {
                    previewBoxFocused -> Color.White
                    previewChannel != null -> TvSplitCrimson
                    else -> Color.White.copy(alpha = 0.12f)
                  },
                shape = RoundedCornerShape(14.dp),
              )
              .focusRequester(previewBoxFocusRequester)
              .onFocusChanged { previewBoxFocused = it.isFocused }
              .focusable()
              .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                  when (event.nativeKeyEvent.keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> focusChannels()
                    KeyEvent.KEYCODE_DPAD_DOWN ->
                      if (previewChannel != null) {
                        runCatching { previewFavFocusRequester.requestFocus() }.isSuccess
                      } else {
                        true
                      }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> true
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                      previewChannel?.let(onPlayFullscreen)
                      previewChannel != null
                    }
                    else -> false
                  }
                } else false
              }
              .clickable(enabled = previewChannel != null) {
                previewChannel?.let(onPlayFullscreen)
              }
              .testTag("tv_split_preview_box"),
          contentAlignment = Alignment.Center,
        ) {
          val activePreview = previewChannel
          if (activePreview == null || previewPlayer == null) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Tv,
                contentDescription = selectChannelPrompt,
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(34.dp),
              )
              Text(
                text = selectChannelPrompt,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White.copy(alpha = 0.8f),
              )
            }
          } else {
            AndroidView(
              factory = { ctx ->
                PlayerView(ctx).apply {
                  useController = false
                  resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                  layoutParams =
                    FrameLayout.LayoutParams(
                      ViewGroup.LayoutParams.MATCH_PARENT,
                      ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                  player = previewPlayer
                }
              },
              update = { playerView ->
                playerView.player = previewPlayer
              },
              onRelease = { playerView ->
                playerView.player = null
              },
              modifier = Modifier.fillMaxSize(),
            )

            if (previewBuffering && !previewError) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                CircularProgressIndicator(
                  color = Color.White,
                  trackColor = Color.White.copy(alpha = 0.16f),
                  strokeWidth = 2.4.dp,
                  modifier = Modifier.size(28.dp),
                )
                if (previewSpeedBps >= 0L) {
                  val speedLabel =
                    when {
                      previewSpeedBps >= 1_048_576L ->
                        String.format(Locale.US, "%.2f MB/s", previewSpeedBps / 1_048_576.0)
                      previewSpeedBps >= 1_024L -> "${previewSpeedBps / 1_024L} KB/s"
                      else -> "$previewSpeedBps B/s"
                    }
                  Text(
                    text = speedLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f),
                  )
                }
              }
            } else if (previewError) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xCC000000),
                border = BorderStroke(1.dp, TvSplitCrimson),
                modifier = Modifier.clickable { previewReloadTick++ },
              ) {
                Text(
                  text = "دووبارە تاقی بکە",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
              }
            }

            // Bottom centered "OK -> Full screen" pill matching reference video (00:30)
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color(0xBA0C0D12),
              border = BorderStroke(1.dp, Color.White.copy(alpha = if (previewBoxFocused) 0.7f else 0.2f)),
              modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Fullscreen,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = okFullScreenHint,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                  ),
                  color = Color.White,
                )
              }
            }
          }
        }

        // Bottom Selected Channel Info Card (matches 00:29-00:31)
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = TvSplitCardBg,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          val activePreview = previewChannel
          if (activePreview == null) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF1F2230),
                modifier = Modifier.size(34.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Filled.Tv,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
              Text(
                text = chooseChannelLabel,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White.copy(alpha = 0.85f),
              )
            }
          } else {
            val isFav = uiState.favoriteIds.contains(activePreview.id)
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
              ) {
                ChannelEmblem(
                  channel = activePreview,
                  sizeDp = 36,
                  circular = true,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = activePreview.nameKu.ifBlank { activePreview.name },
                    style = MaterialTheme.typography.titleSmall.copy(
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.5.sp,
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Surface(
                      shape = RoundedCornerShape(4.dp),
                      color = TvSplitCrimson,
                    ) {
                      Text(
                        text = previewResolution ?: activePreview.qualityBadge.ifBlank { "HD" },
                        style = MaterialTheme.typography.labelSmall.copy(
                          fontWeight = FontWeight.Bold,
                          fontSize = 10.sp,
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                    Text(
                      text = activePreview.category.localizedLabel(language, uiState.builtInPackageOverrides),
                      style = MaterialTheme.typography.labelSmall,
                      color = TextSecondary,
                      maxLines = 1,
                    )
                  }
                  val nowAndNext =
                    remember(activePreview.id, uiState.epgPrograms) {
                      EpgScheduleResolver.resolveForChannel(activePreview.id, uiState.epgPrograms)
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
                  val epgSummary =
                    buildString {
                      nowAndNext.now?.let { prog ->
                        append("$nowLabel: ${prog.localizedTitle(language)} (${prog.startTime})")
                      }
                      nowAndNext.next?.let { prog ->
                        if (isNotEmpty()) append("  •  ")
                        append("$nextLabel: ${prog.localizedTitle(language)} (${prog.startTime})")
                      }
                    }
                  if (epgSummary.isNotBlank()) {
                    Text(
                      text = epgSummary,
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                      color = Color.White.copy(alpha = 0.78f),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.testTag("tv_split_epg_now_next"),
                    )
                  }
                }
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = "Live TV",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = TextSecondary,
                )
                var previewFavFocused by remember { mutableStateOf(false) }
                IconButton(
                  onClick = { onToggleFavorite(activePreview.id) },
                  modifier =
                    Modifier
                      .focusRequester(previewFavFocusRequester)
                      .onFocusChanged { previewFavFocused = it.isFocused }
                      .then(
                        if (previewFavFocused) Modifier.border(2.dp, Color.White, CircleShape)
                        else Modifier
                      )
                      .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                          when (event.nativeKeyEvent.keyCode) {
                            KeyEvent.KEYCODE_DPAD_UP ->
                              runCatching { previewBoxFocusRequester.requestFocus() }.isSuccess
                            KeyEvent.KEYCODE_DPAD_LEFT -> focusChannels()
                            else -> false
                          }
                        } else false
                      }
                      .testTag("tv_split_preview_favorite"),
                ) {
                  Icon(
                    imageVector =
                      if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Toggle favorite",
                    tint =
                      when {
                        previewFavFocused -> Color.White
                        isFav -> TvSplitCrimson
                        else -> Color.White.copy(alpha = 0.72f)
                      },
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

  if (showFullEpgGuide) {
    FullEpgGuideDialog(
      channels = uiState.allChannels,
      epgPrograms = uiState.epgPrograms,
      language = language,
      builtInPackageOverrides = uiState.builtInPackageOverrides,
      activeChannelId = previewChannel?.id ?: uiState.activeChannel?.id,
      isTvDevice = true,
      onPlayChannel = { ch ->
        previewChannel = ch
        onPlayFullscreen(ch)
      },
      onDismiss = { showFullEpgGuide = false },
    )
  }
}

@Composable
private fun TvSafeSearchField(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  focusRequester: FocusRequester,
  testTag: String,
  onMoveLeft: () -> Boolean,
  onMoveRight: () -> Boolean,
  onMoveDown: () -> Boolean,
  onMoveUp: () -> Boolean,
) {
  val keyboardController = LocalSoftwareKeyboardController.current
  val inputFocusRequester = remember { FocusRequester() }
  val scope = rememberCoroutineScope()
  var outerFocused by remember { mutableStateOf(false) }
  var isEditing by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (outerFocused || isEditing) Color(0xFF1D1F2B) else TvSplitSearchBg,
    border =
      BorderStroke(
        width = if (outerFocused || isEditing) 2.dp else 1.dp,
        color =
          when {
            isEditing -> TvSplitCrimson
            outerFocused -> Color.White
            else -> Color.White.copy(alpha = 0.08f)
          },
      ),
    modifier =
      Modifier
        .fillMaxWidth()
        .height(40.dp)
        .clip(RoundedCornerShape(10.dp))
        .focusRequester(focusRequester)
        .onFocusChanged { state ->
          outerFocused = state.isFocused
          if (!state.hasFocus && isEditing) {
            isEditing = false
          }
        }
        .onPreviewKeyEvent { event ->
          if (event.type == KeyEventType.KeyDown) {
            if (!isEditing) {
              when (event.nativeKeyEvent.keyCode) {
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                  isEditing = true
                  scope.launch {
                    withFrameNanos {}
                    runCatching { inputFocusRequester.requestFocus() }
                    keyboardController?.show()
                  }
                  true
                }
                KeyEvent.KEYCODE_DPAD_LEFT -> onMoveLeft()
                KeyEvent.KEYCODE_DPAD_RIGHT -> onMoveRight()
                KeyEvent.KEYCODE_DPAD_DOWN -> onMoveDown()
                KeyEvent.KEYCODE_DPAD_UP -> onMoveUp()
                else -> false
              }
            } else {
              when (event.nativeKeyEvent.keyCode) {
                KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_ESCAPE -> {
                  isEditing = false
                  keyboardController?.hide()
                  runCatching { focusRequester.requestFocus() }
                  true
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                  isEditing = false
                  keyboardController?.hide()
                  if (!onMoveDown()) {
                    runCatching { focusRequester.requestFocus() }
                  }
                  true
                }
                KeyEvent.KEYCODE_DPAD_UP -> {
                  isEditing = false
                  keyboardController?.hide()
                  if (!onMoveUp()) {
                    runCatching { focusRequester.requestFocus() }
                  }
                  true
                }
                KeyEvent.KEYCODE_ENTER -> {
                  isEditing = false
                  keyboardController?.hide()
                  runCatching { focusRequester.requestFocus() }
                  true
                }
                else -> false
              }
            }
          } else false
        }
        .clickable {
          isEditing = true
          scope.launch {
            withFrameNanos {}
            runCatching { inputFocusRequester.requestFocus() }
            keyboardController?.show()
          }
        },
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Search,
        contentDescription = null,
        tint = if (outerFocused || isEditing) Color.White else TextMuted,
        modifier = Modifier.size(16.dp),
      )
      Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
        if (value.isEmpty()) {
          Text(
            text = placeholder,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        BasicTextField(
          value = value,
          onValueChange = onValueChange,
          singleLine = true,
          textStyle = MaterialTheme.typography.bodySmall.copy(color = Color.White, fontSize = 13.sp),
          cursorBrush = SolidColor(TvSplitCrimson),
          modifier =
            Modifier
              .fillMaxWidth()
              .focusRequester(inputFocusRequester)
              .focusProperties { canFocus = isEditing }
              .testTag(testTag),
        )
      }
      if (value.isNotEmpty()) {
        var clearFocused by remember { mutableStateOf(false) }
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = "Clear search",
          tint = if (clearFocused) Color.White else TextSecondary,
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .size(16.dp)
              .onFocusChanged { clearFocused = it.isFocused }
              .clickable { onValueChange("") },
        )
      }
    }
  }
}
