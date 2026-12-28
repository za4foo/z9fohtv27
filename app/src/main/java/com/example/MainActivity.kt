package com.example

import android.app.PictureInPictureParams
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.auth.AdminPolicy
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOut
import com.example.model.AppThemeMode
import com.example.ui.MainNavTab
import com.example.ui.TvViewModel
import com.example.ui.screens.ChannelBrowserScreen
import com.example.ui.screens.LivePlayerScreen
import com.example.ui.screens.VodDetailsScreen
import com.example.ui.theme.Z9fohTvTheme
import com.example.util.rememberIsTvDevice
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
  private var lastAppliedDarkBars: Boolean = true
  private var canEnterPip: Boolean = false
  private val isInPipModeState = mutableStateOf(false)

  private fun triggerEnterPip(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    if (!packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) return false
    return runCatching {
      val params = PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9)).build()
      enterPictureInPictureMode(params)
    }.getOrDefault(false)
  }

  override fun onUserLeaveHint() {
    super.onUserLeaveHint()
    if (canEnterPip && !isInPipModeState.value) {
      triggerEnterPip()
    }
  }

  @Deprecated("Deprecated in Java")
  override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean) {
    super.onPictureInPictureModeChanged(isInPictureInPictureMode)
    isInPipModeState.value = isInPictureInPictureMode
  }

  override fun onPictureInPictureModeChanged(
    isInPictureInPictureMode: Boolean,
    newConfig: Configuration,
  ) {
    super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
    isInPipModeState.value = isInPictureInPictureMode
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      val isInPipMode by isInPipModeState
      Z9fohTvRoot(
        isInPipMode = isInPipMode,
        onCanEnterPipChanged = { canEnterPip = it },
        onEnterPip = { triggerEnterPip() },
        onApplySystemBars = { isDarkBars ->
          if (isDarkBars != lastAppliedDarkBars) {
            lastAppliedDarkBars = isDarkBars
            enableEdgeToEdge(
              statusBarStyle =
                if (isDarkBars) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
              navigationBarStyle =
                if (isDarkBars) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            )
          }
        },
        onExitApp = { finish() },
      )
    }
  }
}

@Composable
private fun Z9fohTvRoot(
  isInPipMode: Boolean = false,
  onCanEnterPipChanged: (Boolean) -> Unit = {},
  onEnterPip: () -> Unit = {},
  onApplySystemBars: (Boolean) -> Unit = {},
  onExitApp: () -> Unit = {},
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManagerLazy = remember(context) {
    lazy(LazyThreadSafetyMode.NONE) { CredentialManager.create(context) }
  }

  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  val user = currentUser
  val uid = user?.uid ?: "guest_user"
  val isAdmin = AdminPolicy.isVerifiedAdmin(user)
  val userEmail = user?.email.orEmpty()
  val userDisplayName = user?.displayName.orEmpty()

  key(uid, isAdmin) {
    val viewModel: TvViewModel =
      viewModel(
        key = "$uid:$isAdmin",
        factory = TvViewModel.factory(context = context, currentUserId = uid, isAdmin = isAdmin),
      )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val activeChannel = uiState.activeChannel
    val activeVod = uiState.activeVod
    val isPlaying = activeChannel != null || activeVod != null
    LaunchedEffect(isPlaying, uiState.selectedVodDetails) {
      onCanEnterPipChanged(isPlaying || uiState.selectedVodDetails != null)
    }
    val systemDark = isSystemInDarkTheme()
    val effectiveThemeMode = if (isPlaying) AppThemeMode.DARK else uiState.userSettings.themeMode
    val isDarkBars =
      when (effectiveThemeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
      }

    DisposableEffect(isDarkBars) {
      onApplySystemBars(isDarkBars)
      onDispose {}
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
      val observer =
        LifecycleEventObserver { _, event ->
          when (event) {
            Lifecycle.Event.ON_RESUME -> viewModel.onAppLifecycleChanged(true)
            Lifecycle.Event.ON_PAUSE -> viewModel.onAppLifecycleChanged(false)
            else -> Unit
          }
        }
      lifecycleOwner.lifecycle.addObserver(observer)
      onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isTvDevice = rememberIsTvDevice()
    Z9fohTvTheme(themeMode = effectiveThemeMode) {
      Box(modifier = Modifier.fillMaxSize()) {
        if (isPlaying) {
        LivePlayerScreen(
          channel = activeChannel,
          vodItem = activeVod,
          language = uiState.language,
          initialCategory = uiState.selectedCategory,
          initialCustomPackageId = uiState.selectedCustomPackageId,
          customPackages = uiState.customPackages,
          builtInPackageOverrides = uiState.builtInPackageOverrides,
          allChannels = uiState.allChannels,
          vodList = uiState.vodItems,
          epgPrograms = uiState.epgPrograms,
          favoriteIds = uiState.favoriteIds,
          iconsConfig = uiState.appIcons,
          categoryOrderCsv = uiState.appHomeConfig.categoryOrderCsv,
          isFullscreen = uiState.isFullscreen,
          onToggleFullscreen = viewModel::toggleFullscreen,
          onSetFullscreen = viewModel::setFullscreen,
          isInPipMode = isInPipMode,
          onEnterPip = onEnterPip,
          sleepTimerRemainingSec = uiState.sleepTimerRemainingSec,
          onSetSleepTimerMinutes = viewModel::setSleepTimerMinutes,
          onBack = {
            val wasVodPlayback = activeVod != null
            viewModel.closePlayer()
            if (!wasVodPlayback && !isTvDevice && uiState.activeTab == MainNavTab.GUIDE) {
              viewModel.selectTab(MainNavTab.HOME)
            }
          },
          onSelectChannel = viewModel::playChannel,
          onSelectVod = viewModel::playVod,
          onToggleFavorite = viewModel::toggleFavorite,
          onNextChannel = viewModel::playNextChannel,
          onPreviousChannel = viewModel::playPreviousChannel,
          onNextVod = viewModel::playNextVod,
          onPreviousVod = viewModel::playPreviousVod,
          userSettings = uiState.userSettings,
          hasCustomChannelOrder = uiState.hasCustomChannelOrder,
          onMoveChannelOrder = viewModel::moveChannelOrder,
          onResetChannelOrder = viewModel::resetChannelOrder,
          matches = uiState.filteredMatches,
          onWatchMatch = viewModel::playMatchBroadcast,
          onRefreshChannels = viewModel::refreshAllData,
          onRefreshMatches = viewModel::refreshMatches,
          onSelectBottomTab = { tab ->
            if (tab != MainNavTab.GUIDE) {
              viewModel.closePlayer()
              viewModel.selectTab(tab)
            }
          },
        )
      } else {
        val vodDetails = uiState.selectedVodDetails
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .focusProperties { canFocus = vodDetails == null },
        ) {
          ChannelBrowserScreen(
            uiState = uiState,
            userDisplayName = userDisplayName,
            userEmail = userEmail,
            onSetLanguage = viewModel::setLanguage,
            onSelectTab = viewModel::selectTab,
            onOpenGuideCategory = viewModel::openGuideWithCategory,
            onOpenGuideCustomPackage = viewModel::openGuideWithCustomPackage,
            onSelectCategory = viewModel::selectCategory,
            onSelectCustomPackage = viewModel::selectCustomPackage,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onPlayChannel = viewModel::playChannel,
            onToggleFavorite = viewModel::toggleFavorite,
            onSelectVodFilter = viewModel::selectVodFilter,
            onVodSearchQueryChange = viewModel::onVodSearchQueryChange,
            onOpenVodDetails = viewModel::openVodDetails,
            onPlayVod = viewModel::playVod,
          onSaveAdminChannel = viewModel::saveAdminChannel,
          onToggleAdminChannelStatus = viewModel::toggleAdminChannelStatus,
          onDeleteAdminChannel = viewModel::deleteAdminChannel,
          onSaveAdminCustomPackage = viewModel::saveAdminCustomPackage,
          onToggleAdminCustomPackageStatus = viewModel::toggleAdminCustomPackageStatus,
          onDeleteAdminCustomPackage = viewModel::deleteAdminCustomPackage,
          onAssignChannelToPackage = viewModel::assignChannelToPackage,
          onSaveAdminVod = viewModel::saveAdminVodItem,
          onToggleAdminVodStatus = viewModel::toggleAdminVodStatus,
          onDeleteAdminVod = viewModel::deleteAdminVodItem,
          onSaveAdminSlide = viewModel::saveAdminSlide,
          onToggleAdminSlideStatus = viewModel::toggleAdminSlideStatus,
          onDeleteAdminSlide = viewModel::deleteAdminSlide,
          onSaveAdminHomeConfig = viewModel::saveAdminHomeConfig,
          onSaveAdminAppUpdateConfig = viewModel::saveAdminAppUpdateConfig,
          onSendBroadcastNotification = viewModel::sendAdminBroadcastNotification,
          onClearBroadcastNotification = viewModel::clearAdminBroadcastNotification,
          onMarkNotificationSeen = viewModel::markBroadcastNotificationSeen,
          onDismissAppUpdate = viewModel::dismissAppUpdate,
          onDismissTelegramPrompt = viewModel::dismissTelegramJoinPrompt,
          onSaveAdminSocialAccountsConfig = viewModel::saveAdminSocialAccountsConfig,
          onSaveAdminAppIconsConfig = viewModel::saveAdminAppIconsConfig,
          onSelectMatchDay = viewModel::selectMatchDay,
          onSelectMatchFilter = viewModel::selectMatchFilter,
          onRefreshMatches = viewModel::refreshMatches,
          onWatchMatch = viewModel::playMatchBroadcast,
          onSaveAdminMatch = viewModel::saveAdminMatch,
          onToggleAdminMatchStatus = viewModel::toggleAdminMatchStatus,
          onDeleteAdminMatch = viewModel::deleteAdminMatch,
          onCheckHealth = viewModel::checkStreamsHealth,
          onFetchM3uUrl = viewModel::fetchM3uPreviewFromUrl,
          onImportM3uChannels = viewModel::importAdminM3uChannels,
          onSaveAdminEpgProgram = viewModel::saveAdminEpgProgram,
          onToggleAdminEpgStatus = viewModel::toggleAdminEpgStatus,
          onDeleteAdminEpgProgram = viewModel::deleteAdminEpgProgram,
          onAutoFillVodMetadata = viewModel::autoFillVodMetadata,
          onToggleVodWatchlist = viewModel::toggleVodWatchlist,
          onClearFeedback = viewModel::clearFeedback,
          onSetLiveEventNotifications = viewModel::setLiveEventNotifications,
          onEnableParentalControls = viewModel::enableParentalControls,
          onDisableParentalControls = viewModel::verifyAndDisableParentalControls,
          onVerifyUnlockParental = viewModel::verifyAndUnlockParentalSession,
          onSetThemeMode = viewModel::setThemeMode,
          onSetPreferredAudioCode = viewModel::setPreferredAudioCode,
          onSetPreferredSubtitleCode = viewModel::setPreferredSubtitleCode,
          onSetSubtitleStyle = viewModel::setSubtitleStyle,
          onSetMaxSimultaneousDownloads = viewModel::setMaxSimultaneousDownloads,
          onSetDownloadOnWifiOnly = viewModel::setDownloadOnWifiOnly,
          onRefreshAllData = viewModel::refreshAllData,
          onClearAllUserData = viewModel::clearAllUserData,
          onShowFeedback = viewModel::showFeedbackMessage,
          onSignInClick = {
            onGoogleSignInClicked(
              context = context,
              credentialManager = credentialManagerLazy.value,
              onAuthSuccess = { currentUser = Firebase.auth.currentUser },
              onAuthError = { msg ->
                Log.e("Auth", msg)
                viewModel.showFeedbackMessage(msg)
              },
              scope = scope,
            )
          },
          onSignOut = {
            signOut(
              credentialManager = credentialManagerLazy.value,
              scope = scope,
              onSignOutComplete = { currentUser = null },
            )
          },
          onExitApp = onExitApp,
        )
        }
        if (vodDetails != null) {
          VodDetailsScreen(
            vod = vodDetails,
            allVodItems = uiState.vodItems,
            language = uiState.language,
            userSettings = uiState.userSettings,
            watchProgressMap = uiState.vodWatchProgress,
            isFavorite = uiState.favoriteIds.contains(vodDetails.id),
            isInWatchlist = uiState.vodWatchlistIds.contains(vodDetails.id),
            isInPipMode = isInPipMode,
            onEnterPip = onEnterPip,
            sleepTimerRemainingSec = uiState.sleepTimerRemainingSec,
            onSetSleepTimerMinutes = viewModel::setSleepTimerMinutes,
            onBack = viewModel::closeVodDetailsStep,
            onPlayVod = viewModel::playVod,
            onOpenVodDetails = viewModel::openVodDetails,
            onToggleFavorite = viewModel::toggleFavorite,
            onToggleWatchlist = viewModel::toggleVodWatchlist,
            onSaveWatchProgress = viewModel::saveVodWatchProgress,
            onShowFeedback = viewModel::showFeedbackMessage,
          )
        }
      }
    }
    }
  }
}
