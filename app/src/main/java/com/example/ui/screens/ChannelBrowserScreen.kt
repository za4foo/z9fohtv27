package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import android.view.KeyEvent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil.Coil
import coil.request.ImageRequest
import coil.size.Precision
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.delay
import com.example.BuildConfig
import com.example.R
import coil.compose.AsyncImage
import com.example.data.AdminVodAutoFillResult
import com.example.data.M3uParsedChannel
import com.example.model.AppHomeConfig
import com.example.model.AppIconsConfig
import com.example.model.AppLanguage
import com.example.model.AppNotificationConfig
import com.example.model.AppStrings
import com.example.model.AppThemeMode
import com.example.model.AppUpdateConfig
import com.example.model.DynamicAppIcon
import com.example.model.DynamicBrandLogo
import com.example.model.ChannelCategory
import com.example.model.ChannelCategoryOrder
import com.example.model.CustomChannelPackage
import com.example.model.MatchDateDay
import com.example.model.MatchFilter
import com.example.model.MatchFixture
import com.example.model.MatchStatus
import com.example.model.PromoSlide
import com.example.model.SocialAccountsConfig
import com.example.model.StreamServerOption
import com.example.model.SubtitleStyleConfig
import com.example.model.TvChannel
import com.example.model.TvProgram
import com.example.model.VodFilter
import com.example.model.VodItem
import com.example.model.VodType
import com.example.model.localizedLabel
import com.example.model.resolvedTelegramUrl
import com.example.ui.MainNavTab
import com.example.ui.TvUiState
import com.example.ui.components.CategoryPackageLogoBadge
import com.example.ui.components.ChannelEmblem
import com.example.ui.components.CircularChannelCard
import com.example.ui.components.ExitConfirmationDialog
import com.example.ui.components.HeroCinematicBanner
import com.example.ui.components.LiveEqualizerBars
import com.example.ui.components.LivePulseDot
import com.example.ui.components.ModernIptvBottomDock
import com.example.ui.components.ModernIptvSideDrawer
import com.example.ui.components.ModernIptvTopBar
import com.example.ui.components.MoviesPackageLogoBadge
import com.example.ui.components.NavDockIcons
import com.example.ui.components.SpotlightChannelPager
import com.example.ui.components.TelegramCommunityJoinDialog
import com.example.ui.components.TrendingVodCard
import com.example.ui.components.TvGuideListRow
import com.example.ui.components.TvScreenPreviewTile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanSport
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.DockActivePill
import com.example.ui.theme.DockGlassBg
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassFill
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TealBadgeBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.SettingsSystemHelper
import com.example.util.rememberIsLowRamOrTvDevice
import com.example.util.rememberIsTvDevice

@Composable
fun ChannelBrowserScreen(
  uiState: TvUiState,
  userDisplayName: String,
  userEmail: String,
  onSetLanguage: (AppLanguage) -> Unit,
  onSelectTab: (MainNavTab) -> Unit,
  onOpenGuideCategory: (ChannelCategory) -> Unit,
  onOpenGuideCustomPackage: (String) -> Unit = {},
  onSelectCategory: (ChannelCategory) -> Unit,
  onSelectCustomPackage: (String?) -> Unit = {},
  onSearchQueryChange: (String) -> Unit,
  onPlayChannel: (TvChannel) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onSelectVodFilter: (VodFilter) -> Unit,
  onVodSearchQueryChange: (String) -> Unit,
  onOpenVodDetails: (VodItem) -> Unit = {},
  onPlayVod: (VodItem) -> Unit,
  onSaveAdminChannel: (
    editingChannelId: String?,
    name: String,
    nameKu: String,
    category: ChannelCategory,
    streamUrl: String,
    logoUrl: String?,
    qualityBadge: String,
    tagline: String,
    accentColorHex: Long,
    status: String,
    backupServers: List<StreamServerOption>,
    customPackageId: String?,
  ) -> Unit,
  onToggleAdminChannelStatus: (TvChannel) -> Unit,
  onDeleteAdminChannel: (String) -> Unit,
  onSaveAdminCustomPackage: (
    editingPackageId: String?,
    nameKu: String,
    nameEn: String,
    logoUrl: String?,
    accentColorHex: Long,
    sortOrder: Int,
    status: String,
  ) -> Unit = { _, _, _, _, _, _, _ -> },
  onToggleAdminCustomPackageStatus: (CustomChannelPackage) -> Unit = {},
  onDeleteAdminCustomPackage: (String) -> Unit = {},
  onAssignChannelToPackage: (TvChannel, String, Boolean) -> Unit = { _, _, _ -> },
  onSaveAdminVod: (
    editingVodId: String?,
    title: String,
    titleKu: String,
    mediaType: VodType,
    genre: String,
    streamUrl: String,
    posterUrl: String?,
    year: String,
    durationOrSeasons: String,
    description: String,
    qualityBadge: String,
    accentColorHex: Long,
    status: String,
    backupServers: List<StreamServerOption>,
  ) -> Unit,
  onToggleAdminVodStatus: (VodItem) -> Unit,
  onDeleteAdminVod: (String) -> Unit,
  onSaveAdminSlide: (
    editingSlideId: String?,
    titleKu: String,
    subtitleKu: String,
    imageUrl: String,
    categoryTag: String,
    targetChannelId: String,
    sortOrder: Int,
    status: String,
  ) -> Unit,
  onToggleAdminSlideStatus: (PromoSlide) -> Unit,
  onDeleteAdminSlide: (String) -> Unit,
  onSaveAdminHomeConfig: (AppHomeConfig) -> Unit,
  onSaveAdminAppUpdateConfig: (AppUpdateConfig) -> Unit,
  onSendBroadcastNotification: (String, String) -> Unit = { _, _ -> },
  onClearBroadcastNotification: () -> Unit = {},
  onMarkNotificationSeen: (String) -> Unit = {},
  onDismissAppUpdate: (Int) -> Unit,
  onDismissTelegramPrompt: (Boolean) -> Unit,
  onSaveAdminSocialAccountsConfig: (SocialAccountsConfig) -> Unit,
  onSaveAdminAppIconsConfig: (AppIconsConfig) -> Unit,
  onSelectMatchDay: (MatchDateDay) -> Unit,
  onSelectMatchFilter: (MatchFilter) -> Unit,
  onRefreshMatches: () -> Unit,
  onWatchMatch: (MatchFixture) -> Unit,
  onSaveAdminMatch: (
    editingMatchId: String?,
    homeTeam: String,
    awayTeam: String,
    homeLogoUrl: String?,
    awayLogoUrl: String?,
    homeScore: Int?,
    awayScore: Int?,
    leagueName: String,
    matchTimeText: String,
    dateKey: String,
    matchStatus: MatchStatus,
    targetChannelId: String,
    channelLabel: String,
    status: String,
    accentColorHex: Long,
  ) -> Unit,
  onToggleAdminMatchStatus: (MatchFixture) -> Unit,
  onDeleteAdminMatch: (String) -> Unit,
  onCheckHealth: () -> Unit,
  onFetchM3uUrl: suspend (String) -> Result<List<M3uParsedChannel>> = {
    Result.failure(UnsupportedOperationException())
  },
  onImportM3uChannels: (List<M3uParsedChannel>, ChannelCategory, String?) -> Unit = { _, _, _ -> },
  onSaveAdminEpgProgram: (
    editingProgramId: String?,
    channelId: String,
    titleKu: String,
    titleEn: String,
    startTime: String,
    endTime: String,
    category: String,
    liveNow: Boolean,
    descriptionKu: String,
    descriptionEn: String,
    status: String,
  ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
  onToggleAdminEpgStatus: (TvProgram) -> Unit = {},
  onDeleteAdminEpgProgram: (String) -> Unit = {},
  onAutoFillVodMetadata: suspend (String, VodType) -> AdminVodAutoFillResult? = { _, _ -> null },
  onToggleVodWatchlist: (String) -> Unit = {},
  onClearFeedback: () -> Unit,
  onSetLiveEventNotifications: (Boolean) -> Unit = {},
  onEnableParentalControls: (String) -> Unit = {},
  onDisableParentalControls: (String) -> Boolean = { true },
  onVerifyUnlockParental: (String) -> Boolean = { true },
  onSetThemeMode: (AppThemeMode) -> Unit = {},
  onSetPreferredAudioCode: (String) -> Unit = {},
  onSetPreferredSubtitleCode: (String) -> Unit = {},
  onSetSubtitleStyle: (SubtitleStyleConfig) -> Unit = {},
  onSetMaxSimultaneousDownloads: (Int) -> Unit = {},
  onSetDownloadOnWifiOnly: (Boolean) -> Unit = {},
  onRefreshAllData: () -> Unit = {},
  onClearAllUserData: () -> Unit = {},
  onShowFeedback: (String) -> Unit = {},
  onSignInClick: () -> Unit,
  onSignOut: () -> Unit,
  onExitApp: () -> Unit = {},
) {
  var isGlobalSearchOpen by remember { mutableStateOf(false) }
  var globalSearchQuery by remember { mutableStateOf("") }
  var globalSearchScope by remember { mutableStateOf(GlobalSearchScope.ALL) }
  var isSideDrawerOpen by remember { mutableStateOf(false) }
  var showExitConfirmDialog by remember { mutableStateOf(false) }

  BackHandler(enabled = uiState.selectedVodDetails == null && !isGlobalSearchOpen && !isSideDrawerOpen && uiState.activeTab == MainNavTab.HOME && !showExitConfirmDialog) {
    showExitConfirmDialog = true
  }
  BackHandler(enabled = uiState.selectedVodDetails == null && uiState.activeTab != MainNavTab.HOME && !isGlobalSearchOpen && !isSideDrawerOpen) {
    onSelectTab(MainNavTab.HOME)
  }
  BackHandler(enabled = uiState.selectedVodDetails == null && isGlobalSearchOpen) {
    isGlobalSearchOpen = false
  }
  BackHandler(enabled = uiState.selectedVodDetails == null && isSideDrawerOpen) {
    isSideDrawerOpen = false
  }

  val context = LocalContext.current
  val isDark = LocalIsDarkTheme.current
  val strings = remember(uiState.language) { AppStrings.get(uiState.language) }

  val visibleTabs =
    remember(uiState.isAdmin) {
      if (uiState.isAdmin) MainNavTab.entries
      else MainNavTab.entries.filter { it != MainNavTab.ADMIN }
    }

  val snackbarHostState = remember { SnackbarHostState() }
  var previewUpdateConfig by remember { mutableStateOf<AppUpdateConfig?>(null) }
  var previewNotificationConfig by remember { mutableStateOf<AppNotificationConfig?>(null) }
  var firedSystemNotificationIds by remember { mutableStateOf(emptySet<String>()) }
  var pendingLockedVod by remember { mutableStateOf<VodItem?>(null) }
  var pendingLockedOpenDetails by remember { mutableStateOf(false) }

  fun requestOpenVodDetails(vod: VodItem) {
    if (uiState.userSettings.parentalControlsEnabled && !uiState.isParentalUnlocked) {
      pendingLockedOpenDetails = true
      pendingLockedVod = vod
    } else {
      onOpenVodDetails(vod)
    }
  }

  fun requestPlayVod(vod: VodItem) {
    if (uiState.userSettings.parentalControlsEnabled && !uiState.isParentalUnlocked) {
      pendingLockedOpenDetails = false
      pendingLockedVod = vod
    } else {
      onPlayVod(vod)
    }
  }

  fun openExternalUrl(url: String) {
    val cleanUrl = url.trim()
    if (!cleanUrl.startsWith("https://", ignoreCase = true) && !cleanUrl.startsWith("http://", ignoreCase = true)) {
      return
    }
    runCatching {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    }
  }

  fun openUpdateDownloadUrl(url: String) {
    if (uiState.userSettings.downloadOnWifiOnly && !SettingsSystemHelper.isWifiConnected(context)) {
      onShowFeedback(
        when (uiState.language) {
          AppLanguage.ENGLISH -> "Download on Wi-Fi Only is enabled. Connect to Wi-Fi to download."
          AppLanguage.ARABIC -> "التنزيل عبر Wi-Fi فقط مفعّل. يرجى الاتصال بشبكة Wi-Fi للتنزيل."
          else -> "داگرتن ب تنێ ل سەر وایفایێ چالاکە. گرێدانا وایفایێ بکە."
        }
      )
      return
    }
    openExternalUrl(url)
  }

  LaunchedEffect(uiState.feedbackMessage) {
    val msg = uiState.feedbackMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      onClearFeedback()
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.navigationBarsPadding().padding(bottom = 80.dp),
      )
    },
  ) { innerPadding ->
    val rootModifier =
      Modifier.fillMaxSize().background(if (isDark) MidnightBg else MaterialTheme.colorScheme.background)
    BoxWithConstraints(
      modifier = rootModifier.padding(innerPadding)
    ) {
      val isTvDevice = rememberIsTvDevice()
      val isWideScreen = maxWidth >= 700.dp || isTvDevice
      val tvSidebarFocusRequester = remember { FocusRequester() }
      val tvContentFocusRequester = remember { FocusRequester() }

      val moveFocusToSidebar: () -> Boolean = remember(tvSidebarFocusRequester) {
        { runCatching { tvSidebarFocusRequester.requestFocus() }.isSuccess }
      }
      val moveFocusToContent: () -> Boolean = remember(tvContentFocusRequester) {
        { runCatching { tvContentFocusRequester.requestFocus() }.isSuccess }
      }

      Row(modifier = Modifier.fillMaxSize()) {
        if (isTvDevice) {
          TvSidebarShell(
            activeTab = uiState.activeTab,
            isSearchOpen = isGlobalSearchOpen,
            isAdmin = uiState.isAdmin,
            language = uiState.language,
            appIcons = uiState.appIcons,
            activeItemFocusRequester = tvSidebarFocusRequester,
            onSelectTab = { tab ->
              isGlobalSearchOpen = false
              onSelectTab(tab)
            },
            onOpenSearch = {
              isSideDrawerOpen = false
              isGlobalSearchOpen = true
            },
            onMoveFocusRightToContent = moveFocusToContent,
          )
        } else if (isWideScreen) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            header = {
              Spacer(modifier = Modifier.height(10.dp))
              DynamicBrandLogo(
                logoUrl = uiState.appIcons.appLogoUrl,
                modifier = Modifier.size(44.dp),
              )
              Spacer(modifier = Modifier.height(6.dp))
            },
            modifier = Modifier.fillMaxHeight().statusBarsPadding(),
          ) {
            Spacer(modifier = Modifier.height(8.dp))
            visibleTabs.forEach { tab ->
              val selected = uiState.activeTab == tab
              val tabLabel = tab.localizedLabel(uiState.language)
              var railFocused by remember { mutableStateOf(false) }
              NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                  val customSpec = tabCustomIconSpec(uiState.appIcons, tab)
                  if (customSpec.isNotBlank()) {
                    DynamicAppIcon(
                      spec = customSpec,
                      defaultIcon = tabIcon(tab, selected),
                      contentDescription = tabLabel,
                      tint =
                        when {
                          selected || railFocused -> MaterialTheme.colorScheme.onSurface
                          else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                      size = 24.dp,
                    )
                  } else {
                    Icon(
                      imageVector = tabIcon(tab, selected),
                      contentDescription = tabLabel,
                    )
                  }
                },
                label = {
                  Text(
                    text = tabLabel,
                    style = MaterialTheme.typography.labelMedium,
                  )
                },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onSurface,
                    selectedTextColor = if (tab == MainNavTab.ADMIN) AmberGold else MaterialTheme.colorScheme.primary,
                    indicatorColor =
                      if (railFocused) CyanSport.copy(alpha = 0.35f)
                      else MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor =
                      if (railFocused) CyanSport else MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor =
                      if (railFocused) CyanSport else MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                modifier =
                  Modifier
                    .padding(vertical = 2.dp, horizontal = 4.dp)
                    .then(
                      if (railFocused) {
                        Modifier.border(
                          width = 2.dp,
                          color = CyanSport,
                          shape = RoundedCornerShape(14.dp),
                        )
                      } else {
                        Modifier
                      }
                    )
                    .onFocusChanged { railFocused = it.hasFocus },
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            if (!isTvDevice) {
              ModernIptvTopBar(
                activeTab = uiState.activeTab,
                appIcons = uiState.appIcons,
                language = uiState.language,
                onMenuClick = { isSideDrawerOpen = true },
                onSearchClick = {
                  isSideDrawerOpen = false
                  isGlobalSearchOpen = true
                },
                onSettingsClick = { onSelectTab(MainNavTab.SETTINGS) },
                onDownloadClick = {
                  if (uiState.appUpdateConfig.downloadUrl.isNotBlank()) {
                    openUpdateDownloadUrl(uiState.appUpdateConfig.downloadUrl)
                  } else {
                    onSelectTab(MainNavTab.SETTINGS)
                  }
                },
              )
            }

            val bottomPad = if (isWideScreen) 24.dp else 108.dp
            val isLowRamOrTv = rememberIsLowRamOrTvDevice()
            val warmTabs = remember {
              listOf(MainNavTab.HOME, MainNavTab.MOVIES, MainNavTab.TV_SHOWS)
            }
            var mountedWarmTabs by remember {
              mutableStateOf(
                if (uiState.activeTab in warmTabs) {
                  setOf(uiState.activeTab)
                } else {
                  emptySet()
                },
              )
            }
            LaunchedEffect(uiState.activeTab) {
              if (uiState.activeTab in warmTabs && uiState.activeTab !in mountedWarmTabs) {
                mountedWarmTabs = mountedWarmTabs + uiState.activeTab
              }
            }
            LaunchedEffect(isLowRamOrTv) {
              if (!isLowRamOrTv) {
                delay(1_800L)
                for (tab in warmTabs) {
                  if (tab !in mountedWarmTabs) {
                    mountedWarmTabs = mountedWarmTabs + tab
                    delay(900L)
                  }
                }
              }
            }

            val tabsToCompose = remember(mountedWarmTabs, uiState.activeTab) {
              buildList {
                for (tab in warmTabs) {
                  if (tab in mountedWarmTabs || tab == uiState.activeTab) {
                    add(tab)
                  }
                }
                if (uiState.activeTab !in warmTabs) {
                  add(uiState.activeTab)
                }
              }
            }

            Layout(
              modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds(),
              content = {
                for (tab in tabsToCompose) {
                  val isTabActive = tab == uiState.activeTab
                  key(tab) {
                    Box(
                      modifier =
                        Modifier
                          .layoutId(tab)
                          .fillMaxSize()
                          .focusProperties { canFocus = isTabActive },
                    ) {
                      when (tab) {
                        MainNavTab.HOME ->
                          if (isTvDevice) {
                            TvHomeShowcaseScreen(
                              uiState = uiState,
                              strings = strings,
                              bottomPadding = bottomPad,
                              isTabActive = isTabActive,
                              onPlayChannel = onPlayChannel,
                              onOpenCategory = onOpenGuideCategory,
                              onOpenCustomPackage = onOpenGuideCustomPackage,
                              onOpenMoviesTab = { onSelectTab(MainNavTab.MOVIES) },
                              onOpenTvShowsTab = { onSelectTab(MainNavTab.TV_SHOWS) },
                              onOpenVodDetails = ::requestOpenVodDetails,
                              onRefresh = onRefreshAllData,
                              entryFocusRequester = if (isTabActive) tvContentFocusRequester else null,
                              onMoveFocusLeftToSidebar = moveFocusToSidebar,
                            )
                          } else {
                            HomeShowcaseTab(
                              uiState = uiState,
                              strings = strings,
                              bottomPadding = bottomPad,
                              isTabActive = isTabActive,
                              onPlayChannel = onPlayChannel,
                              onToggleFavorite = onToggleFavorite,
                              onOpenCategory = onOpenGuideCategory,
                              onOpenCustomPackage = onOpenGuideCustomPackage,
                              onOpenMoviesTab = { onSelectTab(MainNavTab.MOVIES) },
                              onOpenTvShowsTab = { onSelectTab(MainNavTab.TV_SHOWS) },
                              onPlayVod = ::requestOpenVodDetails,
                              onOpenExternalUrl = ::openExternalUrl,
                              onRefresh = onRefreshAllData,
                            )
                          }
                        MainNavTab.GUIDE ->
                          if (isTvDevice) {
                            TvChannelsSplitScreen(
                              uiState = uiState,
                              onSelectCategory = onSelectCategory,
                              onSelectCustomPackage = onSelectCustomPackage,
                              onPlayFullscreen = onPlayChannel,
                              onToggleFavorite = onToggleFavorite,
                              onRefreshChannels = onRefreshAllData,
                              entryFocusRequester = if (isTabActive) tvContentFocusRequester else null,
                              onMoveFocusLeftToSidebar = moveFocusToSidebar,
                            )
                          } else {
                            ChannelGuideTab(
                              uiState = uiState,
                              strings = strings,
                              bottomPadding = bottomPad,
                              onSelectCategory = onSelectCategory,
                              onSearchQueryChange = onSearchQueryChange,
                              onPlayChannel = onPlayChannel,
                              onToggleFavorite = onToggleFavorite,
                            )
                          }
                        MainNavTab.MOVIES ->
                          MoviesSeriesTab(
                            uiState = uiState,
                            bottomPadding = bottomPad,
                            onSelectFilter = onSelectVodFilter,
                            onSearchQueryChange = onVodSearchQueryChange,
                            onPlayVod = ::requestOpenVodDetails,
                            onOpenAdminPanel = { onSelectTab(MainNavTab.ADMIN) },
                            onRefresh = onRefreshAllData,
                            mode = VodCatalogMode.MOVIES,
                            entryFocusRequester = if (isTvDevice && isTabActive) tvContentFocusRequester else null,
                            onMoveFocusLeftToSidebar = if (isTvDevice) moveFocusToSidebar else null,
                          )
                        MainNavTab.TV_SHOWS ->
                          MoviesSeriesTab(
                            uiState = uiState,
                            bottomPadding = bottomPad,
                            onSelectFilter = onSelectVodFilter,
                            onSearchQueryChange = onVodSearchQueryChange,
                            onPlayVod = ::requestOpenVodDetails,
                            onOpenAdminPanel = { onSelectTab(MainNavTab.ADMIN) },
                            onRefresh = onRefreshAllData,
                            mode = VodCatalogMode.TV_SHOWS,
                            entryFocusRequester = if (isTvDevice && isTabActive) tvContentFocusRequester else null,
                            onMoveFocusLeftToSidebar = if (isTvDevice) moveFocusToSidebar else null,
                          )
                        MainNavTab.MATCHES ->
                          MatchScheduleTab(
                            uiState = uiState,
                            strings = strings,
                            bottomPadding = bottomPad,
                            onSelectDay = onSelectMatchDay,
                            onSelectFilter = onSelectMatchFilter,
                            onRefresh = onRefreshMatches,
                            onWatchMatch = onWatchMatch,
                            onPlayVod = ::requestPlayVod,
                            onOpenAdminMatches = { onSelectTab(MainNavTab.ADMIN) },
                            entryFocusRequester = if (isTvDevice && isTabActive) tvContentFocusRequester else null,
                            onMoveFocusLeftToSidebar = if (isTvDevice) moveFocusToSidebar else null,
                          )
                        MainNavTab.FAVORITES ->
                          FavoritesHubTab(
                            uiState = uiState,
                            strings = strings,
                            bottomPadding = bottomPad,
                            onPlayChannel = onPlayChannel,
                            onToggleFavorite = onToggleFavorite,
                            onBrowseChannels = { onSelectTab(MainNavTab.GUIDE) },
                            entryFocusRequester = if (isTvDevice && isTabActive) tvContentFocusRequester else null,
                            onMoveFocusLeftToSidebar = if (isTvDevice) moveFocusToSidebar else null,
                          )
                        MainNavTab.ABOUT ->
                          AboutTab(
                            uiState = uiState,
                            strings = strings,
                            bottomPadding = bottomPad,
                            onOpenUpdateDownload = { url -> openUpdateDownloadUrl(url) },
                          )
                        MainNavTab.SETTINGS ->
                          SettingsTab(
                            uiState = uiState,
                            bottomPadding = bottomPad,
                            userDisplayName = userDisplayName,
                            userEmail = userEmail,
                            onSignInClick = onSignInClick,
                            onSignOut = onSignOut,
                            onNavigateTab = onSelectTab,
                            onSetLanguage = onSetLanguage,
                            onSetLiveEventNotifications = onSetLiveEventNotifications,
                            onEnableParentalControls = onEnableParentalControls,
                            onDisableParentalControls = onDisableParentalControls,
                            onSetThemeMode = onSetThemeMode,
                            onSetPreferredAudio = onSetPreferredAudioCode,
                            onSetPreferredSubtitle = onSetPreferredSubtitleCode,
                            onSetSubtitleStyle = onSetSubtitleStyle,
                            onSetMaxDownloads = onSetMaxSimultaneousDownloads,
                            onSetWifiOnly = onSetDownloadOnWifiOnly,
                            onRefreshChannelList = onRefreshAllData,
                            onClearAllData = onClearAllUserData,
                            onShowFeedback = onShowFeedback,
                            onOpenUpdateDialog = { cfg -> previewUpdateConfig = cfg },
                          )
                        MainNavTab.ADMIN ->
                          if (uiState.isAdmin) {
                            AdminPanelScreen(
                              uiState = uiState,
                              adminEmail = userEmail,
                              bottomPadding = bottomPad,
                              onPlayChannel = onPlayChannel,
                              onSaveChannel = onSaveAdminChannel,
                              onToggleStatus = onToggleAdminChannelStatus,
                              onDeleteChannel = onDeleteAdminChannel,
                              onSaveCustomPackage = onSaveAdminCustomPackage,
                              onToggleCustomPackageStatus = onToggleAdminCustomPackageStatus,
                              onDeleteCustomPackage = onDeleteAdminCustomPackage,
                              onAssignChannelToPackage = onAssignChannelToPackage,
                              onPlayVod = ::requestPlayVod,
                              onSaveVodItem = onSaveAdminVod,
                              onToggleVodStatus = onToggleAdminVodStatus,
                              onDeleteVodItem = onDeleteAdminVod,
                              onSaveSlide = onSaveAdminSlide,
                              onToggleSlideStatus = onToggleAdminSlideStatus,
                              onDeleteSlide = onDeleteAdminSlide,
                              onSaveHomeConfig = onSaveAdminHomeConfig,
                              onSaveAppUpdateConfig = onSaveAdminAppUpdateConfig,
                              onPreviewAppUpdate = { draft -> previewUpdateConfig = draft },
                              onSendBroadcastNotification = onSendBroadcastNotification,
                              onClearBroadcastNotification = onClearBroadcastNotification,
                              onPreviewBroadcastNotification = { draft -> previewNotificationConfig = draft },
                              onSaveSocialAccountsConfig = onSaveAdminSocialAccountsConfig,
                              onSaveAppIconsConfig = onSaveAdminAppIconsConfig,
                              onSaveMatch = onSaveAdminMatch,
                              onToggleMatchStatus = onToggleAdminMatchStatus,
                              onDeleteMatch = onDeleteAdminMatch,
                              onCheckHealth = onCheckHealth,
                              onFetchM3uUrl = onFetchM3uUrl,
                              onImportM3uChannels = onImportM3uChannels,
                              onSaveEpgProgram = onSaveAdminEpgProgram,
                              onToggleEpgStatus = onToggleAdminEpgStatus,
                              onDeleteEpgProgram = onDeleteAdminEpgProgram,
                              onAutoFillVodMetadata = onAutoFillVodMetadata,
                            )
                          } else {
                            HomeShowcaseTab(
                              uiState = uiState,
                              strings = strings,
                              bottomPadding = bottomPad,
                              isTabActive = isTabActive,
                              onPlayChannel = onPlayChannel,
                              onToggleFavorite = onToggleFavorite,
                              onOpenCategory = onOpenGuideCategory,
                              onOpenCustomPackage = onOpenGuideCustomPackage,
                              onOpenMoviesTab = { onSelectTab(MainNavTab.MOVIES) },
                              onOpenTvShowsTab = { onSelectTab(MainNavTab.TV_SHOWS) },
                              onPlayVod = ::requestOpenVodDetails,
                              onOpenExternalUrl = ::openExternalUrl,
                              onRefresh = onRefreshAllData,
                            )
                          }
                      }
                    }
                  }
                }
              },
            ) { measurables, constraints ->
              val activeMeasurable = measurables.firstOrNull { it.layoutId == uiState.activeTab }
              val placeable = activeMeasurable?.measure(constraints)
              layout(constraints.maxWidth, constraints.maxHeight) {
                placeable?.placeRelative(0, 0)
              }
            }
          }

          if (!isWideScreen) {
            ModernIptvBottomDock(
              activeTab = uiState.activeTab,
              appIcons = uiState.appIcons,
              language = uiState.language,
              onSelectTab = onSelectTab,
              modifier = Modifier.align(Alignment.BottomCenter),
            )
          }

          ModernIptvSideDrawer(
            isOpen = isSideDrawerOpen,
            onClose = { isSideDrawerOpen = false },
            userDisplayName = userDisplayName,
            userEmail = userEmail,
            isAdmin = uiState.isAdmin,
            currentLanguage = uiState.language,
            socialAccounts = uiState.socialAccounts,
            appIcons = uiState.appIcons,
            onSelectLanguage = onSetLanguage,
            onNavigateTab = { tab ->
              onSelectTab(tab)
              isSideDrawerOpen = false
            },
            onOpenUpdateDownload = { url -> openUpdateDownloadUrl(url) },
            onSignInClick = onSignInClick,
            onSignOut = onSignOut,
          )
        }
      }

      AnimatedVisibility(
        visible = isGlobalSearchOpen,
        enter = fadeIn(tween(110)),
        exit = fadeOut(tween(90)),
        modifier = Modifier.fillMaxSize(),
      ) {
        GlobalSearchOverlay(
          query = globalSearchQuery,
          scope = globalSearchScope,
          language = uiState.language,
          allChannels = uiState.allChannels,
          recentChannels = uiState.recentChannels,
          vodItems = uiState.vodItems,
          favoriteIds = uiState.favoriteIds,
          onQueryChange = { globalSearchQuery = it },
          onScopeChange = { globalSearchScope = it },
          onPlayChannel = { ch ->
            isGlobalSearchOpen = false
            onPlayChannel(ch)
          },
          onToggleFavorite = onToggleFavorite,
          onPlayVod = { vod ->
            isGlobalSearchOpen = false
            requestOpenVodDetails(vod)
          },
          onClose = { isGlobalSearchOpen = false },
        )
      }
    }
  }

  val updateConfig = uiState.appUpdateConfig
  val hasNewerVersion =
    updateConfig.enabled &&
      updateConfig.downloadUrl.isNotBlank() &&
      updateConfig.latestVersionCode > BuildConfig.VERSION_CODE
  val shouldShowLiveUpdateDialog =
    hasNewerVersion &&
      !(uiState.isAdmin && uiState.activeTab == MainNavTab.ADMIN) &&
      uiState.dismissedUpdateVersionCode < updateConfig.latestVersionCode

  val activeNotif = uiState.appNotificationConfig
  val lastSeenNotifId = uiState.lastSeenNotificationId
  val hasUnseenNotification =
    lastSeenNotifId != null &&
      activeNotif.enabled &&
      activeNotif.notificationId.isNotBlank() &&
      activeNotif.messageKu.isNotBlank() &&
      activeNotif.notificationId != lastSeenNotifId

  LaunchedEffect(hasUnseenNotification, activeNotif.notificationId, uiState.activeTab) {
    if (hasUnseenNotification &&
      activeNotif.notificationId !in firedSystemNotificationIds &&
      !(uiState.isAdmin && uiState.activeTab == MainNavTab.ADMIN)
    ) {
      firedSystemNotificationIds = firedSystemNotificationIds + activeNotif.notificationId
      SettingsSystemHelper.showAdminBroadcastNotification(
        context = context,
        notificationId = activeNotif.notificationId,
        title = activeNotif.titleKu,
        body = activeNotif.messageKu,
      )
    }
  }

  if (previewNotificationConfig != null) {
    val previewNotif = previewNotificationConfig!!
    AdminBroadcastNotificationDialog(
      notificationConfig = previewNotif,
      language = uiState.language,
      isPreview = true,
      onDismiss = { previewNotificationConfig = null },
    )
  } else if (previewUpdateConfig != null) {
    val preview = previewUpdateConfig!!
    AppUpdatePromptDialog(
      updateConfig = preview,
      currentVersionName = BuildConfig.VERSION_NAME,
      currentVersionCode = BuildConfig.VERSION_CODE,
      isPreview = true,
      onOpenDownload = { url -> openUpdateDownloadUrl(url) },
      onDismiss = { previewUpdateConfig = null },
    )
  } else if (shouldShowLiveUpdateDialog) {
    AppUpdatePromptDialog(
      updateConfig = updateConfig,
      currentVersionName = BuildConfig.VERSION_NAME,
      currentVersionCode = BuildConfig.VERSION_CODE,
      isPreview = false,
      onOpenDownload = { url -> openUpdateDownloadUrl(url) },
      onDismiss = { onDismissAppUpdate(updateConfig.latestVersionCode) },
    )
  } else if (
    hasUnseenNotification &&
      !(uiState.isAdmin && uiState.activeTab == MainNavTab.ADMIN)
  ) {
    AdminBroadcastNotificationDialog(
      notificationConfig = activeNotif,
      language = uiState.language,
      isPreview = false,
      onDismiss = { onMarkNotificationSeen(activeNotif.notificationId) },
    )
  } else if (
    uiState.showTelegramJoinPrompt &&
      !(uiState.isAdmin && uiState.activeTab == MainNavTab.ADMIN)
  ) {
    val telegramUrl = remember(uiState.socialAccounts) { uiState.socialAccounts.resolvedTelegramUrl() }
    TelegramCommunityJoinDialog(
      language = uiState.language,
      onJoinTelegram = { dontShowAgain ->
        onDismissTelegramPrompt(dontShowAgain)
        openExternalUrl(telegramUrl)
      },
      onDismiss = { dontShowAgain ->
        onDismissTelegramPrompt(dontShowAgain)
      },
    )
  }

  val lockedVod = pendingLockedVod
  if (lockedVod != null) {
    ParentalPinDialog(
      mode = ParentalPinMode.VERIFY_UNLOCK,
      language = uiState.language,
      onConfirmPin = { enteredPin ->
        val ok = onVerifyUnlockParental(enteredPin)
        if (ok) {
          if (pendingLockedOpenDetails) {
            onOpenVodDetails(lockedVod)
          } else {
            onPlayVod(lockedVod)
          }
          pendingLockedVod = null
        }
        ok
      },
      onDismiss = { pendingLockedVod = null },
    )
  }

  if (showExitConfirmDialog) {
    ExitConfirmationDialog(
      language = uiState.language,
      onConfirmExit = {
        showExitConfirmDialog = false
        onExitApp()
      },
      onDismiss = { showExitConfirmDialog = false },
    )
  }
}




private enum class HomeCategoryChip {
  ALL,
  KURDISH,
  LOCAL,
  INTERNATIONAL,
  SPORTS,
  BEIN_SPORTS,
  ALWAN_SPORT,
  SOLO_SPORT,
  KURD_SPORT,
  KURD_MOVIES,
  BEIN_ENTERTAINMENT,
  MBC,
  MOVIE,
  QURAN,
  KIDS,
  TURKISH,
  UHD_4K,
  OSN,
  MOVIES,
}

private val telegramUrlInTextRegex =
  Regex("""https?://(?:t\.me|telegram\.me)/[^\s]+""", RegexOption.IGNORE_CASE)

private fun resolveSlideTelegramUrl(
  slide: com.example.model.PromoSlide,
  defaultTelegramUrl: String,
): String? {
  val explicitUrl =
    telegramUrlInTextRegex.find(slide.subtitleKu)?.value?.trim()
      ?: telegramUrlInTextRegex.find(slide.categoryTag)?.value?.trim()
  if (!explicitUrl.isNullOrBlank()) return explicitUrl

  if (
    slide.targetChannelId.equals("telegram_channel", ignoreCase = true) ||
      slide.targetChannelId.equals("telegram", ignoreCase = true)
  ) {
    return defaultTelegramUrl
  }

  val combined = "${slide.titleKu} ${slide.subtitleKu} ${slide.categoryTag}".lowercase()
  val isTelegramSlide =
    combined.contains("telegram") ||
      combined.contains("تەلەگرام") ||
      combined.contains("تلگرام") ||
      combined.contains("ته لگرام")
  return if (isTelegramSlide) defaultTelegramUrl else null
}

@Composable
private fun HomeShowcaseTab(
  uiState: TvUiState,
  strings: AppStrings,
  bottomPadding: Dp,
  isTabActive: Boolean = true,
  onPlayChannel: (TvChannel) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onOpenCategory: (ChannelCategory) -> Unit,
  onOpenCustomPackage: (String) -> Unit = {},
  onOpenMoviesTab: () -> Unit,
  onOpenTvShowsTab: () -> Unit = onOpenMoviesTab,
  onPlayVod: (VodItem) -> Unit,
  onOpenExternalUrl: (String) -> Unit,
  onRefresh: () -> Unit = {},
) {
  var selectedChip by remember { mutableStateOf(HomeCategoryChip.ALL) }
  val context = LocalContext.current
  val isLowRamOrTv = rememberIsLowRamOrTvDevice()

  val channelsById =
    remember(uiState.allChannels) {
      uiState.allChannels.associateBy { it.id }
    }

  val spotlightChannels =
    remember(channelsById, uiState.allChannels, uiState.lastWatchedChannel) {
      val featuredIds = listOf("kurdistan_24", "duhok_sport", "rudaw_tv", "bein_entertainment", "mbc_iraq", "bein_sports_1")
      val picks = featuredIds.mapNotNull { channelsById[it] }
      val last = uiState.lastWatchedChannel
      if (last != null && picks.none { it.id == last.id }) {
        listOf(last) + picks.take(5)
      } else {
        picks.ifEmpty { uiState.allChannels.take(8) }
      }
    }

  val liveTvStripChannels =
    remember(uiState.recentChannels, spotlightChannels, uiState.allChannels) {
      (uiState.recentChannels + spotlightChannels + uiState.allChannels)
        .distinctBy { it.id }
        .take(12)
    }

  val config = uiState.appHomeConfig
  val moviesTitle = config.moviesSectionTitle.ifBlank { strings.moviesShowcaseTitle }

  val trendingVod = remember(uiState.vodItems) {
    uiState.vodItems
  }
  val progressByVodId =
    remember(uiState.vodWatchProgress) {
      uiState.vodWatchProgress.values
        .filter { it.hasResumableProgress }
        .groupBy { it.vodId }
        .mapValues { (_, list) ->
          (list.maxByOrNull { it.updatedAtMs }?.progressFraction ?: 0f).coerceIn(0f, 1f)
        }
    }
  val continueWatchingVod =
    remember(uiState.vodItems, uiState.vodWatchProgress) {
      val vodById = uiState.vodItems.associateBy { it.id }
      uiState.vodWatchProgress.values
        .filter { it.hasResumableProgress }
        .sortedByDescending { it.updatedAtMs }
        .mapNotNull { prog -> vodById[prog.vodId] }
        .distinctBy { it.id }
        .take(12)
    }
  val watchlistVod =
    remember(uiState.vodItems, uiState.vodWatchlistIds) {
      if (uiState.vodWatchlistIds.isEmpty()) emptyList()
      else uiState.vodItems.filter { it.id in uiState.vodWatchlistIds }
    }
  val vodMovies = remember(trendingVod) {
    trendingVod.filter { it.mediaType == VodType.MOVIE }.take(15)
  }
  val vodSeries = remember(trendingVod) {
    trendingVod.filter { it.mediaType == VodType.SERIES }.take(15)
  }
  val vodAction = remember(trendingVod) {
    trendingVod.filter {
      it.genre.contains("action", ignoreCase = true) ||
        it.genre.contains("sci-fi", ignoreCase = true) ||
        it.genre.contains("thriller", ignoreCase = true) ||
        it.genre.contains("adventure", ignoreCase = true)
    }.take(15)
  }
  val vodComedyDrama = remember(trendingVod) {
    trendingVod.filter {
      it.genre.contains("comedy", ignoreCase = true) ||
        it.genre.contains("drama", ignoreCase = true) ||
        it.genre.contains("animation", ignoreCase = true) ||
        it.genre.contains("fantasy", ignoreCase = true) ||
        it.genre.contains("family", ignoreCase = true)
    }.take(15)
  }
  val matchedVodBySlideId =
    remember(uiState.promoSlides, trendingVod) {
      uiState.promoSlides.associate { slide ->
        slide.id to
          trendingVod.firstOrNull {
            it.title.contains(slide.titleKu, ignoreCase = true) ||
              slide.titleKu.contains(it.title, ignoreCase = true)
          }
      }
    }

  // Prefetch top banners, channel logos, Movies & TV Shows posters AFTER launch frames settle
  LaunchedEffect(uiState.promoSlides, vodMovies, vodSeries, liveTvStripChannels, isLowRamOrTv) {
    delay(if (isLowRamOrTv) 1_600L else 1_100L)
    val loader = Coil.imageLoader(context)
    val slideLimit = if (isLowRamOrTv) 2 else 4
    val slideW = if (isLowRamOrTv) 640 else 880
    val slideH = if (isLowRamOrTv) 360 else 480
    uiState.promoSlides.take(slideLimit).forEach { slide ->
      if (slide.imageUrl.isNotBlank()) {
        loader.enqueue(
          ImageRequest.Builder(context)
            .data(slide.imageUrl)
            .size(slideW, slideH)
            .precision(Precision.INEXACT)
            .build()
        )
      }
    }
    delay(20L)
    liveTvStripChannels.take(if (isLowRamOrTv) 6 else 10).forEach { ch ->
      val url = ch.logoUrl
      if (!url.isNullOrBlank()) {
        loader.enqueue(
          ImageRequest.Builder(context)
            .data(url)
            .size(104, 104)
            .precision(Precision.INEXACT)
            .build()
        )
      }
    }
    delay(20L)
    val vodPrefetchLimit = if (isLowRamOrTv) 6 else 12
    (vodMovies.take(vodPrefetchLimit) + vodSeries.take(vodPrefetchLimit)).forEach { vod ->
      val url = vod.posterUrl ?: vod.backdropUrl
      if (!url.isNullOrBlank()) {
        loader.enqueue(
          ImageRequest.Builder(context)
            .data(url)
            .size(if (isLowRamOrTv) 220 else 280, if (isLowRamOrTv) 320 else 420)
            .precision(Precision.INEXACT)
            .build()
        )
      }
    }
  }

  LazyColumn(
    contentPadding = PaddingValues(top = 6.dp, bottom = bottomPadding),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
  ) {
    if (config.announcementText.isNotBlank()) {
      item(key = "home_announcement", contentType = "announcement") {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0xFF1E0B0E),
          border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.55f)),
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 14.dp)
              .testTag("home_announcement_banner"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Campaign,
              contentDescription = "Announcement",
              tint = AmberGold,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = config.announcementText,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = TextPrimary,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    if (config.showFeaturedSlides && uiState.promoSlides.isNotEmpty()) {
      item(key = "home_featured_slides", contentType = "hero_pager") {
        val slides = uiState.promoSlides
        val defaultTelegramUrl =
          remember(uiState.socialAccounts) { uiState.socialAccounts.resolvedTelegramUrl() }
        var isHeroFocused by remember { mutableStateOf(false) }

        @Composable
        fun RenderSlideBanner(slide: PromoSlide, activeIndex: Int, modifier: Modifier = Modifier) {
          val targetChannel = channelsById[slide.targetChannelId]
          val matchedVod = matchedVodBySlideId[slide.id]
          val slideTelegramUrl =
            remember(slide, defaultTelegramUrl) { resolveSlideTelegramUrl(slide, defaultTelegramUrl) }
          val isFav = targetChannel != null && uiState.favoriteIds.contains(targetChannel.id)
          HeroCinematicBanner(
            title = slide.titleKu,
            subtitle = slide.categoryTag,
            backdropUrl = slide.imageUrl.ifBlank { matchedVod?.backdropUrl },
            posterUrl = matchedVod?.posterUrl ?: slide.imageUrl,
            rating = matchedVod?.rating ?: 8.0,
            year = matchedVod?.year ?: "2026",
            isFavorite = isFav,
            pageCount = slides.size,
            currentPage = activeIndex,
            showDots = false,
            onPlayClick = {
              if (slideTelegramUrl != null) {
                onOpenExternalUrl(slideTelegramUrl)
              } else if (targetChannel != null) {
                onPlayChannel(targetChannel)
              } else if (matchedVod != null) {
                onPlayVod(matchedVod)
              } else {
                uiState.allChannels.firstOrNull()?.let(onPlayChannel)
              }
            },
            onFavoriteClick = {
              if (slideTelegramUrl != null) {
                onOpenExternalUrl(slideTelegramUrl)
              } else if (targetChannel != null) {
                onToggleFavorite(targetChannel.id)
              } else {
                onOpenMoviesTab()
              }
            },
            modifier = modifier,
          )
        }

        Column(
          modifier =
            Modifier.fillMaxWidth()
              .onFocusChanged { isHeroFocused = it.hasFocus },
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val activeDotIndex: Int
          if (isLowRamOrTv) {
            // Single rock-solid hero card on Android TV: eliminates HorizontalPager + D-pad
            // focus tug-of-war, overlapping slides, and GPU flicker when remote moves onto slider.
            var tvSlideIndex by remember(slides.size) { mutableIntStateOf(0) }
            val safeIndex = tvSlideIndex.coerceIn(0, slides.lastIndex)
            activeDotIndex = safeIndex
            LaunchedEffect(slides.size, isHeroFocused, isTabActive) {
              if (isTabActive && slides.size > 1 && !isHeroFocused) {
                while (true) {
                  delay(5_500L)
                  if (!isHeroFocused && slides.size > 1) {
                    tvSlideIndex = (tvSlideIndex + 1) % slides.size
                  }
                }
              }
            }
            RenderSlideBanner(
              slide = slides[safeIndex],
              activeIndex = safeIndex,
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            )
          } else {
            val pagerState = rememberPagerState(pageCount = { slides.size })
            activeDotIndex = pagerState.currentPage
            LaunchedEffect(pagerState, slides.size, isHeroFocused, isTabActive) {
              if (isTabActive && slides.size > 1 && !isHeroFocused) {
                while (true) {
                  delay(3_800L)
                  if (!pagerState.isScrollInProgress && !isHeroFocused && slides.size > 1) {
                    val nextPage = (pagerState.currentPage + 1) % slides.size
                    runCatching {
                      pagerState.animateScrollToPage(
                        page = nextPage,
                        animationSpec = tween(durationMillis = 320),
                      )
                    }
                  }
                }
              }
            }
            HorizontalPager(
              state = pagerState,
              key = { index -> slides.getOrNull(index)?.id ?: index },
              beyondViewportPageCount = 1,
              contentPadding = PaddingValues(horizontal = 14.dp),
              pageSpacing = 12.dp,
              modifier = Modifier.fillMaxWidth().clipToBounds(),
            ) { page ->
              RenderSlideBanner(
                slide = slides[page],
                activeIndex = pagerState.currentPage,
              )
            }
          }

          if (slides.size > 1) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              repeat(slides.size) { idx ->
                val active = idx == activeDotIndex
                Box(
                  modifier =
                    Modifier
                      .padding(horizontal = 3.dp)
                      .height(5.dp)
                      .width(if (active) 16.dp else 5.dp)
                      .clip(RoundedCornerShape(50))
                      .background(if (active) Color.White else Color(0x55FFFFFF))
                )
              }
            }
          }
        }
      }
    }

    // Quick-Access Circular Package Logos Row matching the modern dark style
    item(key = "home_category_pills", contentType = "category_pills") {
      val chipItems =
        remember(uiState.language, moviesTitle, config.categoryOrderCsv, uiState.builtInPackageOverrides) {
          val categoryChipMap =
            mapOf(
              ChannelCategory.KURDISH to HomeCategoryChip.KURDISH,
              ChannelCategory.LOCAL to HomeCategoryChip.LOCAL,
              ChannelCategory.TURKISH to HomeCategoryChip.TURKISH,
              ChannelCategory.UHD_4K to HomeCategoryChip.UHD_4K,
              ChannelCategory.OSN to HomeCategoryChip.OSN,
              ChannelCategory.INTERNATIONAL to HomeCategoryChip.INTERNATIONAL,
              ChannelCategory.SPORTS to HomeCategoryChip.SPORTS,
              ChannelCategory.BEIN_SPORTS to HomeCategoryChip.BEIN_SPORTS,
              ChannelCategory.ALWAN_SPORT to HomeCategoryChip.ALWAN_SPORT,
              ChannelCategory.SOLO_SPORT to HomeCategoryChip.SOLO_SPORT,
              ChannelCategory.KURD_SPORT to HomeCategoryChip.KURD_SPORT,
              ChannelCategory.KURD_MOVIES to HomeCategoryChip.KURD_MOVIES,
              ChannelCategory.BEIN_ENTERTAINMENT to HomeCategoryChip.BEIN_ENTERTAINMENT,
              ChannelCategory.MBC to HomeCategoryChip.MBC,
              ChannelCategory.MOVIE to HomeCategoryChip.MOVIE,
              ChannelCategory.QURAN to HomeCategoryChip.QURAN,
              ChannelCategory.KIDS to HomeCategoryChip.KIDS,
            )
          val ordered =
            ChannelCategoryOrder.resolveVisible(
              orderCsv = config.categoryOrderCsv,
              overridesByCategory = uiState.builtInPackageOverrides,
            ).mapNotNull { cat ->
              categoryChipMap[cat]?.let { chip ->
                chip to cat.localizedLabel(uiState.language, uiState.builtInPackageOverrides)
              }
            }
          listOf(HomeCategoryChip.ALL to strings.allFilter) +
            ordered +
            listOf(HomeCategoryChip.MOVIES to moviesTitle)
        }
      LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(items = chipItems, key = { it.first.name }, contentType = { "home_chip" }) { (chip, label) ->
          val selected = selectedChip == chip
          var chipFocused by remember { mutableStateOf(false) }
          val mappedCategory =
            when (chip) {
              HomeCategoryChip.ALL -> ChannelCategory.ALL
              HomeCategoryChip.KURDISH -> ChannelCategory.KURDISH
              HomeCategoryChip.LOCAL -> ChannelCategory.LOCAL
              HomeCategoryChip.TURKISH -> ChannelCategory.TURKISH
              HomeCategoryChip.UHD_4K -> ChannelCategory.UHD_4K
              HomeCategoryChip.OSN -> ChannelCategory.OSN
              HomeCategoryChip.INTERNATIONAL -> ChannelCategory.INTERNATIONAL
              HomeCategoryChip.SPORTS -> ChannelCategory.SPORTS
              HomeCategoryChip.BEIN_SPORTS -> ChannelCategory.BEIN_SPORTS
              HomeCategoryChip.ALWAN_SPORT -> ChannelCategory.ALWAN_SPORT
              HomeCategoryChip.SOLO_SPORT -> ChannelCategory.SOLO_SPORT
              HomeCategoryChip.KURD_SPORT -> ChannelCategory.KURD_SPORT
              HomeCategoryChip.KURD_MOVIES -> ChannelCategory.KURD_MOVIES
              HomeCategoryChip.BEIN_ENTERTAINMENT -> ChannelCategory.BEIN_ENTERTAINMENT
              HomeCategoryChip.MBC -> ChannelCategory.MBC
              HomeCategoryChip.MOVIE -> ChannelCategory.MOVIE
              HomeCategoryChip.QURAN -> ChannelCategory.QURAN
              HomeCategoryChip.KIDS -> ChannelCategory.KIDS
              HomeCategoryChip.MOVIES -> null
            }
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier =
              Modifier
                .width(70.dp)
                .clip(RoundedCornerShape(14.dp))
                .onFocusChanged { chipFocused = it.isFocused }
                .clickable {
                  when (chip) {
                    HomeCategoryChip.ALL -> selectedChip = chip
                    HomeCategoryChip.MOVIES -> onOpenMoviesTab()
                    HomeCategoryChip.KURDISH -> onOpenCategory(ChannelCategory.KURDISH)
                    HomeCategoryChip.LOCAL -> onOpenCategory(ChannelCategory.LOCAL)
                    HomeCategoryChip.INTERNATIONAL -> onOpenCategory(ChannelCategory.INTERNATIONAL)
                    HomeCategoryChip.SPORTS -> onOpenCategory(ChannelCategory.SPORTS)
                    HomeCategoryChip.BEIN_SPORTS -> onOpenCategory(ChannelCategory.BEIN_SPORTS)
                    HomeCategoryChip.ALWAN_SPORT -> onOpenCategory(ChannelCategory.ALWAN_SPORT)
                    HomeCategoryChip.SOLO_SPORT -> onOpenCategory(ChannelCategory.SOLO_SPORT)
                    HomeCategoryChip.KURD_SPORT -> onOpenCategory(ChannelCategory.KURD_SPORT)
                    HomeCategoryChip.KURD_MOVIES -> onOpenCategory(ChannelCategory.KURD_MOVIES)
                    HomeCategoryChip.BEIN_ENTERTAINMENT -> onOpenCategory(ChannelCategory.BEIN_ENTERTAINMENT)
                    HomeCategoryChip.MBC -> onOpenCategory(ChannelCategory.MBC)
                    HomeCategoryChip.MOVIE -> onOpenCategory(ChannelCategory.MOVIE)
                    HomeCategoryChip.QURAN -> onOpenCategory(ChannelCategory.QURAN)
                    HomeCategoryChip.KIDS -> onOpenCategory(ChannelCategory.KIDS)
                    HomeCategoryChip.TURKISH -> onOpenCategory(ChannelCategory.TURKISH)
                    HomeCategoryChip.UHD_4K -> onOpenCategory(ChannelCategory.UHD_4K)
                    HomeCategoryChip.OSN -> onOpenCategory(ChannelCategory.OSN)
                  }
                }
                .padding(vertical = 2.dp)
                .testTag("home_chip_${chip.name.lowercase()}"),
          ) {
            Box(
              modifier =
                Modifier
                  .size(56.dp)
                  .clip(CircleShape)
                  .background(if (selected) ElectricCrimson.copy(alpha = 0.2f) else Color(0xFF13151E))
                  .border(
                    width = if (chipFocused || selected) 2.dp else 1.dp,
                    color =
                      when {
                        chipFocused -> Color.White
                        selected -> ElectricCrimson
                        else -> Color(0xFF232634)
                      },
                    shape = CircleShape,
                  ),
              contentAlignment = Alignment.Center,
            ) {
              if (mappedCategory != null) {
                CategoryPackageLogoBadge(
                  category = mappedCategory,
                  allChannels = uiState.allChannels,
                  iconsConfig = uiState.appIcons,
                  builtInPackageOverrides = uiState.builtInPackageOverrides,
                  width = 38.dp,
                  height = 38.dp,
                  circleShape = true,
                )
              } else {
                MoviesPackageLogoBadge(
                  width = 36.dp,
                  height = 36.dp,
                  cornerRadius = 18.dp,
                )
              }
            }
            Text(
              text = label,
              style =
                MaterialTheme.typography.labelSmall.copy(
                  fontSize = 10.5.sp,
                  fontWeight = if (selected || chipFocused) FontWeight.Bold else FontWeight.Medium,
                ),
              color = if (selected || chipFocused) Color.White else TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
          }
        }
        items(items = uiState.customPackages, key = { "custom_pkg_${it.id}" }) { pkg ->
          var pkgFocused by remember { mutableStateOf(false) }
          val pkgAccent = Color(pkg.accentColorHex)
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier =
              Modifier
                .width(70.dp)
                .clip(RoundedCornerShape(14.dp))
                .onFocusChanged { pkgFocused = it.isFocused }
                .clickable { onOpenCustomPackage(pkg.id) }
                .padding(vertical = 2.dp)
                .testTag("home_custom_pkg_${pkg.id}"),
          ) {
            Box(
              modifier =
                Modifier
                  .size(56.dp)
                  .clip(CircleShape)
                  .background(pkgAccent.copy(alpha = 0.22f))
                  .border(
                    width = if (pkgFocused) 2.dp else 1.dp,
                    color = if (pkgFocused) Color.White else pkgAccent.copy(alpha = 0.65f),
                    shape = CircleShape,
                  ),
              contentAlignment = Alignment.Center,
            ) {
              if (!pkg.logoUrl.isNullOrBlank()) {
                AsyncImage(
                  model = pkg.logoUrl,
                  contentDescription = pkg.localizedName(uiState.language),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
              } else {
                Text(
                  text = pkg.nameEn.trim().ifBlank { pkg.nameKu }.take(2).uppercase(),
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                  maxLines = 1,
                )
              }
            }
            Text(
              text = pkg.localizedName(uiState.language),
              style =
                MaterialTheme.typography.labelSmall.copy(
                  fontSize = 10.5.sp,
                  fontWeight = if (pkgFocused) FontWeight.Bold else FontWeight.Medium,
                ),
              color = if (pkgFocused) Color.White else TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }

    // Section 1: Live TV Horizontal Circular Cards
    item(key = "home_live_tv_strip", contentType = "live_tv_strip") {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            LivePulseDot(color = EmeraldLive, sizeDp = 7)
            Text(
              text = "Live TV • ${strings.recentlyWatched}",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
              color = TextPrimary,
            )
          }
          TextButton(
            onClick = { onOpenCategory(ChannelCategory.ALL) },
            modifier = Modifier.height(48.dp),
          ) {
            Text(
              text = strings.seeAll,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = NeonPurple,
            )
          }
        }

        LazyRow(
          contentPadding = PaddingValues(horizontal = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(items = liveTvStripChannels, key = { it.id }, contentType = { "circular_channel" }) { channel ->
            CircularChannelCard(
              channel = channel,
              onClick = { onPlayChannel(channel) },
            )
          }
        }
      }
    }

    // VOD Loading / Error recovery on Phone Home
    if (config.showMoviesSection && trendingVod.isEmpty()) {
      val vodState = uiState.vodState
      if (vodState is com.example.ui.CloudVodState.Loading) {
        item(key = "home_vod_loading") {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CircularProgressIndicator(
              color = ElectricCrimson,
              strokeWidth = 2.5.dp,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text =
                when (uiState.language) {
                  AppLanguage.ENGLISH -> "Loading movies & series..."
                  AppLanguage.ARABIC -> "جارٍ تحميل الأفلام والمسلسلات..."
                  else -> "بارکرنا فلم و زنجیران..."
                },
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
        }
      } else if (vodState is com.example.ui.CloudVodState.Error) {
        item(key = "home_vod_error") {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF13151E),
            border = BorderStroke(1.dp, ElectricCrimson.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text =
                  when (uiState.language) {
                    AppLanguage.ENGLISH -> "Could not load movies"
                    AppLanguage.ARABIC -> "تعذر تحميل الأفلام"
                    else -> "بارکرنا فلمان سەرنەکەفت"
                  },
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
              )
              TextButton(
                onClick = onRefresh,
                modifier = Modifier.height(48.dp),
              ) {
                Text(
                  text =
                    when (uiState.language) {
                      AppLanguage.ENGLISH -> "Retry"
                      AppLanguage.ARABIC -> "إعادة"
                      else -> "دووبارە"
                    },
                  color = ElectricCrimson,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }
    }

    // Section 1.5: Continue Watching Horizontal Strip (device-local resume progress)
    if (config.showMoviesSection && continueWatchingVod.isNotEmpty()) {
      item(key = "home_continue_watching_strip", contentType = "vod_strip") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .width(3.5.dp)
                    .height(17.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ElectricCrimson),
              )
              Text(
                text =
                  when (uiState.language) {
                    AppLanguage.ENGLISH -> "Continue Watching"
                    AppLanguage.ARABIC -> "متابعة المشاهدة"
                    AppLanguage.SORANI -> "بەردەوامبە لە سەیرکردن"
                    AppLanguage.BADINI -> "بەردەوامبە د سەیرکرنێ دا"
                  },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
                color = TextPrimary,
              )
            }
          }

          LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.testTag("home_continue_watching_row"),
          ) {
            items(items = continueWatchingVod, key = { "cw_${it.id}" }, contentType = { "vod_card" }) { vod ->
              TrendingVodCard(
                item = vod,
                onClick = { onPlayVod(vod) },
                progressFraction = progressByVodId[vod.id],
                modifier = Modifier.width(132.dp),
              )
            }
          }
        }
      }
    }

    // Section 1.6: My Watchlist Horizontal Strip (device-local watchlist)
    if (config.showMoviesSection && watchlistVod.isNotEmpty()) {
      item(key = "home_watchlist_strip", contentType = "vod_strip") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .width(3.5.dp)
                  .height(17.dp)
                  .clip(RoundedCornerShape(2.dp))
                  .background(AmberGold),
            )
            Text(
              text =
                when (uiState.language) {
                  AppLanguage.ENGLISH -> "My Watchlist"
                  AppLanguage.ARABIC -> "قائمتي"
                  AppLanguage.SORANI -> "لیستەکەم"
                  AppLanguage.BADINI -> "لیستا من"
                },
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
              color = TextPrimary,
            )
          }

          LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.testTag("home_watchlist_row"),
          ) {
            items(items = watchlistVod, key = { "wl_${it.id}" }, contentType = { "vod_card" }) { vod ->
              TrendingVodCard(
                item = vod,
                onClick = { onPlayVod(vod) },
                progressFraction = progressByVodId[vod.id],
                modifier = Modifier.width(132.dp),
              )
            }
          }
        }
      }
    }

    // Section 2: Trending VOD Horizontal Strip
    if (config.showMoviesSection && trendingVod.isNotEmpty()) {
      item(key = "home_trending_vod_strip", contentType = "vod_strip") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .width(3.5.dp)
                    .height(17.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ElectricCrimson),
              )
              Text(
                text = moviesTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
                color = TextPrimary,
              )
            }
            TextButton(
              onClick = onOpenMoviesTab,
              modifier = Modifier.height(48.dp),
            ) {
              Text(
                text = strings.seeAll,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = NeonPurple,
              )
            }
          }

          LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(items = trendingVod.take(10), key = { it.id }, contentType = { "vod_card" }) { vod ->
              TrendingVodCard(
                item = vod,
                onClick = { onPlayVod(vod) },
                progressFraction = progressByVodId[vod.id],
                modifier = Modifier.width(132.dp),
              )
            }
          }
        }
      }
    }

    if (config.showMoviesSection && vodMovies.isNotEmpty()) {
      item(key = "home_vod_movies", contentType = "vod_showcase") {
        VodShowcaseSection(
          title =
            when (uiState.language) {
              AppLanguage.ENGLISH -> "Latest Movies"
              AppLanguage.ARABIC -> "أحدث الأفلام"
              AppLanguage.SORANI -> "نوێترین فیلمەکان"
              AppLanguage.BADINI -> "فلمێن نوو"
            },
          subtitle =
            when (uiState.language) {
              AppLanguage.ENGLISH -> "Top cinema picks & new releases"
              AppLanguage.ARABIC -> "أفضل اختيارات السينما وأحدث الإصدارات"
              AppLanguage.SORANI -> "باشترین فیلمە سینەمایی و نوێیەکان"
              AppLanguage.BADINI -> "باشترین فلمێن نوو و سینەمایی"
            },
          seeAllLabel = strings.seeAll,
          items = vodMovies,
          progressByVodId = progressByVodId,
          onPlayVod = onPlayVod,
          onSeeAll = onOpenMoviesTab,
          sectionTag = "home_vod_movies_section",
        )
      }
    }

    if (config.showMoviesSection && vodSeries.isNotEmpty()) {
      item(key = "home_vod_series", contentType = "vod_showcase") {
        VodShowcaseSection(
          title =
            when (uiState.language) {
              AppLanguage.ENGLISH -> "Series & Shows"
              AppLanguage.ARABIC -> "المسلسلات والعروض"
              AppLanguage.SORANI -> "زنجیرەکان"
              AppLanguage.BADINI -> "زنجیرە و دراما"
            },
          subtitle =
            when (uiState.language) {
              AppLanguage.ENGLISH -> "Trending international & drama series"
              AppLanguage.ARABIC -> "أشهر المسلسلات العالمية والدرامية"
              AppLanguage.SORANI -> "باشترین زنجیرە جیهانی و دراماکان"
              AppLanguage.BADINI -> "باشترین زنجیرێن جیهانی و دراما"
            },
          seeAllLabel = strings.seeAll,
          items = vodSeries,
          progressByVodId = progressByVodId,
          onPlayVod = onPlayVod,
          onSeeAll = onOpenTvShowsTab,
          sectionTag = "home_vod_series_section",
        )
      }
    }

    if (config.showMoviesSection && vodAction.isNotEmpty()) {
      item(key = "home_vod_action", contentType = "vod_showcase") {
        VodShowcaseSection(
          title =
            when (uiState.language) {
              AppLanguage.ENGLISH -> "Action & Sci-Fi"
              AppLanguage.ARABIC -> "أكشن وخيال علمي"
              AppLanguage.SORANI -> "ئەکشن و سەرکێشی"
              AppLanguage.BADINI -> "ئەکشەن و خەیاڵی"
            },
          subtitle =
            when (uiState.language) {
              AppLanguage.ENGLISH -> "High-octane action, thrillers & adventures"
              AppLanguage.ARABIC -> "أفلام الأكشن والإثارة والمغامرات"
              AppLanguage.SORANI -> "فیلمە پڕ حەماسەت و ئەکشنەکان"
              AppLanguage.BADINI -> "فلمێن پڕ ژ حەماسەت و ئەکشەنێ"
            },
          seeAllLabel = strings.seeAll,
          items = vodAction,
          progressByVodId = progressByVodId,
          onPlayVod = onPlayVod,
          onSeeAll = onOpenMoviesTab,
          sectionTag = "home_vod_action_section",
        )
      }
    }

    if (config.showMoviesSection && vodComedyDrama.isNotEmpty()) {
      item(key = "home_vod_comedy", contentType = "vod_showcase") {
        VodShowcaseSection(
          title =
            when (uiState.language) {
              AppLanguage.ENGLISH -> "Comedy, Drama & Family"
              AppLanguage.ARABIC -> "كوميديا ودراما وعائلي"
              AppLanguage.SORANI -> "کۆمیدی، دراما و خێزانی"
              AppLanguage.BADINI -> "کۆمیدی، دراما و خێزانی"
            },
          subtitle =
            when (uiState.language) {
              AppLanguage.ENGLISH -> "Comedy hits, animation & family favorites"
              AppLanguage.ARABIC -> "أفلام الكوميديا والأنمي والعائلة"
              AppLanguage.SORANI -> "فیلم و زنجیرە کۆمیدی و خێزانییەکان"
              AppLanguage.BADINI -> "فلم و زنجیرێن کۆمیدی و خێزانی"
            },
          seeAllLabel = strings.seeAll,
          items = vodComedyDrama,
          progressByVodId = progressByVodId,
          onPlayVod = onPlayVod,
          onSeeAll = onOpenMoviesTab,
          sectionTag = "home_vod_comedy_section",
        )
      }
    }
  }
}

@Composable
private fun VodShowcaseSection(
  title: String,
  subtitle: String,
  seeAllLabel: String,
  items: List<VodItem>,
  progressByVodId: Map<String, Float> = emptyMap(),
  onPlayVod: (VodItem) -> Unit,
  onSeeAll: () -> Unit,
  sectionTag: String,
) {
  Column(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier.testTag(sectionTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier =
            Modifier
              .width(3.5.dp)
              .height(26.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(ElectricCrimson),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
            color = TextPrimary,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      TextButton(
        onClick = onSeeAll,
        modifier = Modifier.height(48.dp),
      ) {
        Text(
          text = seeAllLabel,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = NeonPurple,
        )
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = null,
          tint = NeonPurple,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    LazyRow(
      contentPadding = PaddingValues(horizontal = 14.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(items = items, key = { it.id }, contentType = { "vod_card" }) { vod ->
        TrendingVodCard(
          item = vod,
          onClick = { onPlayVod(vod) },
          progressFraction = progressByVodId[vod.id],
          modifier = Modifier.width(132.dp),
        )
      }
    }
  }
}

@Composable
private fun ChannelGuideTab(
  uiState: TvUiState,
  strings: AppStrings,
  bottomPadding: Dp,
  onSelectCategory: (ChannelCategory) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onPlayChannel: (TvChannel) -> Unit,
  onToggleFavorite: (String) -> Unit,
) {
  LaunchedEffect(Unit) {
    val target =
      uiState.activeChannel
        ?: uiState.recentChannels.firstOrNull()
        ?: uiState.allChannels.firstOrNull { it.id == "kurdistan_24" }
        ?: uiState.allChannels.firstOrNull()
    if (target != null) {
      onPlayChannel(target)
    }
  }

  Box(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.Center,
  ) {
    CircularProgressIndicator(
      color = NeonPurple,
      strokeWidth = 3.dp,
      modifier = Modifier.size(36.dp),
    )
  }
}

@Composable
private fun FavoritesHubTab(
  uiState: TvUiState,
  strings: AppStrings,
  bottomPadding: Dp,
  onPlayChannel: (TvChannel) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onBrowseChannels: () -> Unit,
  entryFocusRequester: FocusRequester? = null,
  onMoveFocusLeftToSidebar: (() -> Boolean)? = null,
) {
  Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0D0E12))) {
    if (uiState.favoriteChannels.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp).padding(bottom = bottomPadding),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = Color(0xFF13151E),
          border = BorderStroke(1.dp, Color(0xFF232634)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .size(72.dp)
                  .clip(CircleShape)
                  .background(ElectricCrimson.copy(alpha = 0.14f))
                  .border(1.dp, ElectricCrimson.copy(alpha = 0.35f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.FavoriteBorder,
                contentDescription = null,
                tint = ElectricCrimson,
                modifier = Modifier.size(34.dp),
              )
            }
            Text(
              text = strings.emptyFavorites,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = TextPrimary,
            )
            var browseFocused by remember { mutableStateOf(false) }
            Surface(
              shape = RoundedCornerShape(50.dp),
              color = ElectricCrimson,
              border = if (browseFocused) BorderStroke(2.5.dp, Color.White) else null,
              modifier =
                Modifier
                  .height(48.dp)
                  .then(if (entryFocusRequester != null) Modifier.focusRequester(entryFocusRequester) else Modifier)
                  .clip(RoundedCornerShape(50.dp))
                  .onFocusChanged { browseFocused = it.isFocused }
                  .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                      onMoveFocusLeftToSidebar?.invoke() == true
                    } else false
                  }
                  .clickable(onClick = onBrowseChannels)
                  .testTag("favorites_browse_channels_button"),
            ) {
              Box(
                modifier = Modifier.padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = strings.browseChannels,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
            }
          }
        }
      }
    } else {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier
                .width(4.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(ElectricCrimson),
          )
          Text(
            text = strings.favorites,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
        Surface(
          shape = RoundedCornerShape(50.dp),
          color = ElectricCrimson.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, ElectricCrimson.copy(alpha = 0.4f)),
        ) {
          Text(
            text = uiState.favoriteChannels.size.toString(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
        }
      }
      LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        itemsIndexed(uiState.favoriteChannels, key = { _, ch -> ch.id }) { idx, channel ->
          TvGuideListRow(
            indexNumber = idx + 1,
            channel = channel,
            isFavorite = true,
            isPlaying = uiState.activeChannel?.id == channel.id,
            health = uiState.healthMap[channel.id] ?: com.example.ui.StreamHealth.UNKNOWN,
            onClick = { onPlayChannel(channel) },
            onToggleFavorite = { onToggleFavorite(channel.id) },
            onRemoveCustom = null,
            modifier =
              Modifier
                .then(
                  if (idx == 0 && entryFocusRequester != null) {
                    Modifier.focusRequester(entryFocusRequester)
                  } else Modifier
                )
                .onPreviewKeyEvent { event ->
                  if (event.type == KeyEventType.KeyDown && event.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                    onMoveFocusLeftToSidebar?.invoke() == true
                  } else false
                },
          )
        }
      }
    }
  }
}



private fun tabCustomIconSpec(icons: AppIconsConfig, tab: MainNavTab): String =
  when (tab) {
    MainNavTab.HOME -> icons.navHome
    MainNavTab.MOVIES -> icons.navMovies
    MainNavTab.TV_SHOWS -> icons.navLibrary
    MainNavTab.GUIDE -> icons.navLiveTv
    MainNavTab.MATCHES -> icons.navEvents
    MainNavTab.FAVORITES -> icons.navFavorites
    MainNavTab.ABOUT -> icons.navAbout
    MainNavTab.SETTINGS -> icons.topSettings
    MainNavTab.ADMIN -> icons.navAdmin
  }

private fun tabIcon(tab: MainNavTab, selected: Boolean): ImageVector =
  when (tab) {
    MainNavTab.HOME -> NavDockIcons.HomeHouse
    MainNavTab.MOVIES -> Icons.Filled.Movie
    MainNavTab.TV_SHOWS -> NavDockIcons.FilmReel
    MainNavTab.GUIDE -> NavDockIcons.RetroLiveTv
    MainNavTab.MATCHES -> NavDockIcons.EventStarCalendar
    MainNavTab.FAVORITES -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
    MainNavTab.ABOUT -> if (selected) Icons.Filled.Info else Icons.Outlined.Info
    MainNavTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
    MainNavTab.ADMIN ->
      if (selected) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
  }



