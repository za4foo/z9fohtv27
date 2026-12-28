package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AdminVodAutoFillResult
import com.example.data.AppContentRepository
import com.example.data.ChannelCatalog
import com.example.data.ChannelRepository
import com.example.data.CustomPackageRepository
import com.example.data.M3uParsedChannel
import com.example.data.M3uPlaylistParser
import com.example.data.MatchRepository
import com.example.data.TvPreferencesRepository
import com.example.data.VodMetadataService
import com.example.data.VodRepository
import com.example.model.AppHomeConfig
import com.example.model.AppIconsConfig
import com.example.model.AppLanguage
import com.example.model.AppNotificationConfig
import com.example.model.AppStrings
import com.example.model.AppThemeMode
import com.example.model.AppUpdateConfig
import com.example.model.ChannelCategory
import com.example.model.ChannelCategoryOrder
import com.example.model.CustomChannelPackage
import com.example.model.DefaultMatchCatalog
import com.example.model.DefaultPromoCatalog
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
import com.example.model.UserSettingsState
import com.example.model.VodFilter
import com.example.model.VodItem
import com.example.model.VodType
import com.example.model.VodWatchProgress
import com.example.util.TvDeviceUtils
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.Buffer

enum class StreamHealth {
  UNKNOWN,
  CHECKING,
  ONLINE,
  OFFLINE,
}

enum class MainNavTab(val labelKu: String) {
  HOME("سەرەکی"),
  MOVIES("فلم"),
  TV_SHOWS("بەرنامەیێن تیڤی"),
  GUIDE("کەناڵ"),
  MATCHES("یاری"),
  FAVORITES("دڵخواز"),
  ABOUT("دەربارە"),
  SETTINGS("ڕێکخستن"),
  ADMIN("ڕێڤەبەر");

  fun localizedLabel(lang: AppLanguage): String {
    val strings = AppStrings.get(lang)
    return when (this) {
      HOME -> strings.home
      MOVIES -> strings.movies
      TV_SHOWS -> strings.tvShows
      GUIDE -> strings.guide
      MATCHES -> strings.matches
      FAVORITES -> strings.favorites
      ABOUT -> strings.about
      SETTINGS ->
        when (lang) {
          AppLanguage.ENGLISH -> "Settings"
          AppLanguage.ARABIC -> "الإعدادات"
          AppLanguage.SORANI -> "ڕێکخستنەکان"
          AppLanguage.BADINI -> "ڕێکخستن"
        }
      ADMIN -> strings.admin
    }
  }
}

sealed interface CloudChannelsState {
  data object Loading : CloudChannelsState
  data class Success(val channels: List<TvChannel>) : CloudChannelsState
  data class Error(val message: String) : CloudChannelsState
}

sealed interface CloudVodState {
  data object Loading : CloudVodState
  data class Success(val items: List<VodItem>) : CloudVodState
  data class Error(val message: String) : CloudVodState
}

data class TvUiState(
  val isAdmin: Boolean = false,
  val language: AppLanguage = AppLanguage.BADINI,
  val activeTab: MainNavTab = MainNavTab.HOME,
  val selectedCategory: ChannelCategory = ChannelCategory.ALL,
  val selectedCustomPackageId: String? = null,
  val customPackages: List<CustomChannelPackage> = emptyList(),
  val adminAllCustomPackages: List<CustomChannelPackage> = emptyList(),
  val builtInPackageOverrides: Map<ChannelCategory, CustomChannelPackage> = emptyMap(),
  val adminEditableBuiltInPackages: List<CustomChannelPackage> = emptyList(),
  val adminBuiltInPackageOverrideIds: Set<String> = emptySet(),
  val searchQuery: String = "",
  val allChannels: List<TvChannel> = emptyList(),
  val filteredChannels: List<TvChannel> = emptyList(),
  val kurdishChannels: List<TvChannel> = emptyList(),
  val localChannels: List<TvChannel> = emptyList(),
  val internationalChannels: List<TvChannel> = emptyList(),
  val sportsChannels: List<TvChannel> = emptyList(),
  val beinSportsChannels: List<TvChannel> = emptyList(),
  val alwanSportChannels: List<TvChannel> = emptyList(),
  val soloSportChannels: List<TvChannel> = emptyList(),
  val kurdSportChannels: List<TvChannel> = emptyList(),
  val kurdMoviesChannels: List<TvChannel> = emptyList(),
  val beinEntertainmentChannels: List<TvChannel> = emptyList(),
  val mbcChannels: List<TvChannel> = emptyList(),
  val movieChannels: List<TvChannel> = emptyList(),
  val quranChannels: List<TvChannel> = emptyList(),
  val kidsChannels: List<TvChannel> = emptyList(),
  val turkishChannels: List<TvChannel> = emptyList(),
  val uhd4kChannels: List<TvChannel> = emptyList(),
  val osnChannels: List<TvChannel> = emptyList(),
  val favoriteChannels: List<TvChannel> = emptyList(),
  val favoriteIds: Set<String> = emptySet(),
  val recentChannels: List<TvChannel> = emptyList(),
  val adminCloudChannels: List<TvChannel> = emptyList(),
  val adminAllChannels: List<TvChannel> = emptyList(),
  val adminCloudChannelIds: Set<String> = emptySet(),
  val cloudState: CloudChannelsState = CloudChannelsState.Loading,
  val vodFilter: VodFilter = VodFilter.ALL,
  val vodSearchQuery: String = "",
  val vodItems: List<VodItem> = emptyList(),
  val filteredVodItems: List<VodItem> = emptyList(),
  val adminCloudVodItems: List<VodItem> = emptyList(),
  val vodState: CloudVodState = CloudVodState.Loading,
  val promoSlides: List<PromoSlide> = DefaultPromoCatalog.slides,
  val adminAllSlides: List<PromoSlide> = DefaultPromoCatalog.slides,
  val adminCloudSlideIds: Set<String> = emptySet(),
  val appHomeConfig: AppHomeConfig = AppHomeConfig(),
  val appUpdateConfig: AppUpdateConfig = AppUpdateConfig(),
  val appNotificationConfig: AppNotificationConfig = AppNotificationConfig(),
  val lastSeenNotificationId: String? = null,
  val dismissedUpdateVersionCode: Int = 0,
  val showTelegramJoinPrompt: Boolean = false,
  val socialAccounts: SocialAccountsConfig = SocialAccountsConfig(),
  val appIcons: AppIconsConfig = AppIconsConfig(),
  val selectedMatchDay: MatchDateDay = MatchDateDay.TODAY,
  val selectedMatchFilter: MatchFilter = MatchFilter.ALL,
  val todayMatchesPreview: List<MatchFixture> = emptyList(),
  val filteredMatches: List<MatchFixture> = emptyList(),
  val adminAllMatches: List<MatchFixture> = emptyList(),
  val isLoadingMatches: Boolean = false,
  val matchesError: String? = null,
  val activeChannel: TvChannel? = null,
  val activeVod: VodItem? = null,
  val selectedVodDetails: VodItem? = null,
  val lastWatchedChannel: TvChannel? = null,
  val isFullscreen: Boolean = false,
  val healthMap: Map<String, StreamHealth> = emptyMap(),
  val isCheckingAll: Boolean = false,
  val isMutatingAdmin: Boolean = false,
  val feedbackMessage: String? = null,
  val userSettings: UserSettingsState = UserSettingsState(),
  val isParentalUnlocked: Boolean = false,
  val hasCustomChannelOrder: Boolean = false,
  val vodWatchProgress: Map<String, VodWatchProgress> = emptyMap(),
  val vodWatchlistIds: Set<String> = emptySet(),
  val sleepTimerRemainingSec: Int? = null,
  val epgPrograms: List<TvProgram> = emptyList(),
  val adminAllEpgPrograms: List<TvProgram> = emptyList(),
)

class TvViewModel(
  private val channelRepository: ChannelRepository,
  private val customPackageRepository: CustomPackageRepository,
  private val vodRepository: VodRepository,
  private val appContentRepository: AppContentRepository,
  private val matchRepository: MatchRepository,
  private val preferencesRepository: TvPreferencesRepository,
  private val currentUserId: String,
  private val isAdmin: Boolean,
  private val isTvMode: Boolean = false,
) : ViewModel() {

  private val okHttpClient by lazy(LazyThreadSafetyMode.NONE) {
    OkHttpClient.Builder()
      .connectTimeout(5, TimeUnit.SECONDS)
      .readTimeout(5, TimeUnit.SECONDS)
      .followRedirects(true)
      .build()
  }

  private val defaultChannels = ChannelCatalog.defaultChannels
  private val defaultChannelsById by lazy(LazyThreadSafetyMode.NONE) {
    defaultChannels.associateBy { it.id }
  }
  private val defaultChannelsByCategory by lazy(LazyThreadSafetyMode.NONE) {
    defaultChannels.groupBy { it.category }
  }

  private val activeTab = MutableStateFlow(MainNavTab.HOME)
  private val selectedCategory = MutableStateFlow(ChannelCategory.ALL)
  private val selectedCustomPackageId = MutableStateFlow<String?>(null)
  private val searchQuery = MutableStateFlow("")
  private val activeChannel = MutableStateFlow<TvChannel?>(null)
  private val vodFilter = MutableStateFlow(VodFilter.ALL)
  private val vodSearchQuery = MutableStateFlow("")
  private val activeVod = MutableStateFlow<VodItem?>(null)
  private val vodDetailsStack = MutableStateFlow<List<VodItem>>(emptyList())
  private val isFullscreen = MutableStateFlow(false)
  private val healthMap = MutableStateFlow<Map<String, StreamHealth>>(emptyMap())
  private val isCheckingAll = MutableStateFlow(false)
  private val isMutatingAdmin = MutableStateFlow(false)
  private val feedbackMessage = MutableStateFlow<String?>(null)
  private val showTelegramJoinPromptState = MutableStateFlow(false)
  private val isParentalUnlockedState = MutableStateFlow(false)
  private val sleepTimerRemainingSecState = MutableStateFlow<Int?>(null)
  private var sleepTimerJob: kotlinx.coroutines.Job? = null

  private val selectedMatchDay = MutableStateFlow(MatchDateDay.TODAY)
  private val selectedMatchFilter = MutableStateFlow(MatchFilter.ALL)
  private val publicMatchesByDay = MutableStateFlow<Map<MatchDateDay, List<MatchFixture>>>(emptyMap())
  private val isLoadingMatches = MutableStateFlow(false)
  private val matchesError = MutableStateFlow<String?>(null)
  private val isAppForeground = MutableStateFlow(true)
  private var lastKnownTodayDateKey = MatchRepository.formatIsoDateKey(0)
  private val lastMatchFetchMs = mutableMapOf<MatchDateDay, Long>()
  private val inFlightMatchDays = mutableSetOf<MatchDateDay>()

  init {
    if (isTvMode) {
      // Let TV UI render and settle immediately before firing background sports requests.
      viewModelScope.launch {
        delay(1_200L)
        if (publicMatchesByDay.value[MatchDateDay.TODAY].isNullOrEmpty() && !isLoadingMatches.value) {
          refreshMatchesInternal(MatchDateDay.TODAY, silent = false)
        }
      }
      hasHandledTelegramPromptInSession = true
    } else {
      // Defer background sports fetch & promo dialog slightly so first frames paint instantaneously.
      viewModelScope.launch {
        delay(900L)
        if (publicMatchesByDay.value[MatchDateDay.TODAY].isNullOrEmpty() && !isLoadingMatches.value) {
          refreshMatchesInternal(MatchDateDay.TODAY, silent = false)
        }
      }
      if (!hasHandledTelegramPromptInSession) {
        viewModelScope.launch {
          delay(650L)
          val hiddenPermanently =
            runCatching { preferencesRepository.hideTelegramJoinPrompt.first() }.getOrDefault(false)
          if (!hiddenPermanently && !hasHandledTelegramPromptInSession) {
            showTelegramJoinPromptState.value = true
          }
          hasHandledTelegramPromptInSession = true
        }
      }
    }

    // Automatic live-score & schedule background sync while app is in foreground.
    viewModelScope.launch {
      combine(isAppForeground, activeTab) { foreground, tab -> foreground to tab }
        .collectLatest { (foreground, tab) ->
          if (!foreground) return@collectLatest
          when (tab) {
            MainNavTab.MATCHES -> {
              autoRefreshMatchesIfStale(staleThresholdMs = 20_000L)
              while (isActive) {
                val activeDay = selectedMatchDay.value
                val intervalMs = if (hasLiveOrImminentMatches(activeDay)) 30_000L else 45_000L
                delay(intervalMs)
                refreshMatchesInternal(selectedMatchDay.value, silent = true)
              }
            }
            MainNavTab.HOME -> {
              delay(if (isTvMode) 120_000L else 60_000L)
              while (isActive) {
                refreshMatchesInternal(MatchDateDay.TODAY, silent = true)
                delay(if (isTvMode) 120_000L else 90_000L)
              }
            }
            else -> {
              while (isActive) {
                delay(180_000L)
                handleDateRolloverIfNeeded()
                if (publicMatchesByDay.value[MatchDateDay.TODAY].isNullOrEmpty()) {
                  refreshMatchesInternal(MatchDateDay.TODAY, silent = true)
                }
              }
            }
          }
        }
    }
  }

  private val cloudChannelsState: StateFlow<CloudChannelsState> =
    channelRepository
      .observeChannels(isAdmin = isAdmin)
      .map<List<TvChannel>, CloudChannelsState> { CloudChannelsState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        emit(CloudChannelsState.Error(rootError.localizedMessage ?: "Failed to load channels"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CloudChannelsState.Loading,
      )

  private val cloudVodState: StateFlow<CloudVodState> =
    vodRepository
      .observeVodItems(isAdmin = isAdmin)
      .map<List<VodItem>, CloudVodState> { CloudVodState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        emit(CloudVodState.Error(rootError.localizedMessage ?: "Failed to load movies & series"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CloudVodState.Loading,
      )

  private val cloudSlidesFlow: StateFlow<List<PromoSlide>> =
    appContentRepository
      .observeSlides(isAdmin = isAdmin)
      .catch { emit(emptyList()) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList(),
      )

  private val appHomeConfigFlow: StateFlow<AppHomeConfig> =
    appContentRepository
      .observeAppHomeConfig()
      .catch { emit(AppHomeConfig()) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AppHomeConfig(),
      )

  private val appUpdateConfigFlow: StateFlow<AppUpdateConfig> =
    appContentRepository
      .observeAppUpdateConfig()
      .catch { emit(AppUpdateConfig()) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AppUpdateConfig(),
      )

  private val appNotificationConfigFlow: StateFlow<AppNotificationConfig> =
    appContentRepository
      .observeAppNotificationConfig()
      .catch { emit(AppNotificationConfig()) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AppNotificationConfig(),
      )

  private val socialAccountsConfigFlow: StateFlow<SocialAccountsConfig> =
    appContentRepository
      .observeSocialAccountsConfig()
      .catch { emit(SocialAccountsConfig()) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SocialAccountsConfig(),
      )

  private val appIconsConfigFlow: StateFlow<AppIconsConfig> =
    appContentRepository
      .observeAppIconsConfig()
      .catch { emit(AppIconsConfig()) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AppIconsConfig(),
      )

  private val adminMatchesFlow: StateFlow<List<MatchFixture>> =
    matchRepository
      .observeAdminMatches(isAdmin = isAdmin)
      .catch { emit(emptyList()) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList(),
      )

  private val customPackagesFlow: StateFlow<List<CustomChannelPackage>> =
    customPackageRepository
      .observePackages(isAdmin = isAdmin)
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        if (isAdmin) {
          feedbackMessage.value =
            firestoreError?.localizedMessage ?: error.localizedMessage ?: "کێشە د خویندنا پاکێجان دا"
        }
        emit(emptyList())
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList(),
      )

  private val cloudEpgFlow: StateFlow<List<TvProgram>> =
    appContentRepository
      .observeEpgPrograms(isAdmin = isAdmin)
      .catch { emit(emptyList()) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList(),
      )

  private val favoriteIdsFlow: Flow<Set<String>> =
    channelRepository
      .observeFavoriteIds(currentUserId)
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        emit(emptySet())
      }

  private data class LocalControlsState(
    val tab: MainNavTab,
    val category: ChannelCategory,
    val customPackageId: String?,
    val query: String,
    val active: TvChannel?,
    val fullscreen: Boolean,
    val mutatingAdmin: Boolean,
    val feedback: String?,
  )

  private data class ResolvedChannelsSlice(
    val cloudState: CloudChannelsState,
    val combinedChannels: List<TvChannel>,
    val channelsById: Map<String, TvChannel>,
    val byCategory: Map<ChannelCategory, List<TvChannel>>,
    val adminCloudChannels: List<TvChannel>,
    val adminAllChannels: List<TvChannel>,
    val adminCloudChannelIds: Set<String>,
    val hasCustomChannelOrder: Boolean = false,
  )

  private data class ResolvedSlidesSlice(
    val effectiveSlides: List<PromoSlide>,
    val adminAllSlides: List<PromoSlide>,
    val adminCloudSlideIds: Set<String>,
  )

  private data class ResolvedVodSlice(
    val filter: VodFilter,
    val query: String,
    val active: VodItem?,
    val detailsTarget: VodItem?,
    val state: CloudVodState,
    val publishedVod: List<VodItem>,
    val filteredVod: List<VodItem>,
    val adminCloudVodItems: List<VodItem>,
  )

  private val resolvedChannelsFlow: StateFlow<ResolvedChannelsSlice> =
    combine(
      cloudChannelsState,
      preferencesRepository.customChannelOrderIds,
    ) { cloudState, customOrderIds ->
      val cloudList =
        when (cloudState) {
          is CloudChannelsState.Success -> cloudState.channels
          else -> emptyList()
        }
      val defaultChannelIds = ChannelCatalog.defaultChannels.mapTo(HashSet()) { it.id }
      val cloudChannelMap = cloudList.associateBy { it.id }
      val extraPublishedCloudChannels =
        cloudList.filter { it.id !in defaultChannelIds && it.status == "published" }
      val resolvedDefaultChannels =
        ChannelCatalog.defaultChannels.mapNotNull { def ->
          val override = cloudChannelMap[def.id]
          when {
            override == null -> def
            override.status == "published" -> override
            else -> null
          }
        }
      val baseChannels = extraPublishedCloudChannels + resolvedDefaultChannels
      val combinedChannels =
        com.example.model.ChannelListOrderHelper.applyOrder(baseChannels, customOrderIds)
      val channelsById = combinedChannels.associateBy { it.id }
      val byCategory =
        ChannelCategoryOrder.defaultOrder.associateWith { cat ->
          val pkgId = cat.builtInPackageId()
          combinedChannels.filter { ch -> ch.category == cat || ch.customPackageId == pkgId }
        }
      val adminAllChannels =
        if (isAdmin) {
          cloudList.filter { it.id !in defaultChannelIds } +
            ChannelCatalog.defaultChannels.map { def -> cloudChannelMap[def.id] ?: def }
        } else {
          emptyList()
        }
      val adminCloudIds = if (isAdmin) cloudList.mapTo(HashSet()) { it.id } else emptySet()
      ResolvedChannelsSlice(
        cloudState = cloudState,
        combinedChannels = combinedChannels,
        channelsById = channelsById,
        byCategory = byCategory,
        adminCloudChannels = if (isAdmin) cloudList else emptyList(),
        adminAllChannels = adminAllChannels,
        adminCloudChannelIds = adminCloudIds,
        hasCustomChannelOrder = customOrderIds.isNotEmpty(),
      )
    }
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue =
          ResolvedChannelsSlice(
            cloudState = CloudChannelsState.Loading,
            combinedChannels = defaultChannels,
            channelsById = defaultChannelsById,
            byCategory = defaultChannelsByCategory,
            adminCloudChannels = emptyList(),
            adminAllChannels = if (isAdmin) defaultChannels else emptyList(),
            adminCloudChannelIds = emptySet(),
            hasCustomChannelOrder = false,
          ),
      )

  private val resolvedSlidesFlow: StateFlow<ResolvedSlidesSlice> =
    cloudSlidesFlow
      .map { slides ->
        val defaultSlideIds = DefaultPromoCatalog.slides.mapTo(HashSet()) { it.id }
        val cloudSlideMap = slides.associateBy { it.id }
        val extraPublishedSlides =
          slides.filter { it.id !in defaultSlideIds && it.status == "published" }
        val resolvedDefaultSlides =
          DefaultPromoCatalog.slides.mapNotNull { def ->
            val override = cloudSlideMap[def.id]
            when {
              override == null -> def
              override.status == "published" -> override
              else -> null
            }
          }
        val effectiveSlides = (extraPublishedSlides + resolvedDefaultSlides).sortedBy { it.sortOrder }
        val adminAllSlides =
          if (isAdmin) {
            (slides.filter { it.id !in defaultSlideIds } +
              DefaultPromoCatalog.slides.map { def -> cloudSlideMap[def.id] ?: def })
              .sortedBy { it.sortOrder }
          } else {
            emptyList()
          }
        val adminCloudSlideIds = if (isAdmin) slides.mapTo(HashSet()) { it.id } else emptySet()
        ResolvedSlidesSlice(
          effectiveSlides = effectiveSlides,
          adminAllSlides = adminAllSlides,
          adminCloudSlideIds = adminCloudSlideIds,
        )
      }
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue =
          ResolvedSlidesSlice(
            effectiveSlides = DefaultPromoCatalog.slides,
            adminAllSlides = if (isAdmin) DefaultPromoCatalog.slides else emptyList(),
            adminCloudSlideIds = emptySet(),
          ),
      )

  private val controlsFlow =
    combine(
      activeTab,
      selectedCategory,
      selectedCustomPackageId,
      searchQuery,
      activeChannel,
      isFullscreen,
      isMutatingAdmin,
      feedbackMessage,
    ) { values ->
      LocalControlsState(
        tab = values[0] as MainNavTab,
        category = values[1] as ChannelCategory,
        customPackageId = values[2] as String?,
        query = values[3] as String,
        active = values[4] as TvChannel?,
        fullscreen = values[5] as Boolean,
        mutatingAdmin = values[6] as Boolean,
        feedback = values[7] as String?,
      )
    }

  private val baseVodFlow =
    cloudVodState
      .map { vodState ->
        val allCloudVod =
          when (vodState) {
            is CloudVodState.Success -> vodState.items
            else -> emptyList()
          }
        val publishedCloudVod = allCloudVod.filter { it.status == "published" }
        Triple(vodState, publishedCloudVod, if (isAdmin) allCloudVod else emptyList())
      }
      .flowOn(Dispatchers.Default)

  private val vodSliceFlow =
    combine(vodFilter, vodSearchQuery, activeVod, vodDetailsStack, baseVodFlow) { filter, query, active, detailsStack, (state, publishedVod, adminCloudVod) ->
      val vq = query.trim().lowercase()
      val filteredVod =
        if (filter == VodFilter.ALL && vq.isEmpty()) {
          publishedVod
        } else {
          publishedVod.filter { item ->
            val matchesType =
              when (filter) {
                VodFilter.ALL -> true
                VodFilter.MOVIES -> item.mediaType == VodType.MOVIE
                VodFilter.SERIES -> item.mediaType == VodType.SERIES
              }
            val matchesQuery =
              if (vq.isEmpty()) true
              else
                item.title.lowercase().contains(vq) ||
                  item.titleKu.lowercase().contains(vq) ||
                  item.genre.lowercase().contains(vq) ||
                  item.description.lowercase().contains(vq)
            matchesType && matchesQuery
          }
        }
      ResolvedVodSlice(
        filter = filter,
        query = query,
        active = active,
        detailsTarget = detailsStack.lastOrNull(),
        state = state,
        publishedVod = publishedVod,
        filteredVod = filteredVod,
        adminCloudVodItems = adminCloudVod,
      )
    }
      .flowOn(Dispatchers.Default)

  private val lastSeenNotificationIdFlow: StateFlow<String?> =
    preferencesRepository.lastSeenNotificationId
      .map<String, String?> { it }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = null,
      )

  private data class ExtraAppSlice(
    val showTgPrompt: Boolean,
    val settings: UserSettingsState,
    val unlocked: Boolean,
    val epgPrograms: List<TvProgram>,
    val vodWatchProgress: Map<String, VodWatchProgress>,
    val vodWatchlistIds: Set<String>,
    val sleepTimerRemainingSec: Int?,
  )

  private val localVodAndTimerFlow: Flow<Triple<Map<String, VodWatchProgress>, Set<String>, Int?>> =
    combine(
      preferencesRepository.vodWatchProgressMap,
      preferencesRepository.vodWatchlistIds,
      sleepTimerRemainingSecState,
    ) { watchProgress, watchlistIds, sleepSec ->
      Triple(watchProgress, watchlistIds, sleepSec)
    }

  private val appContentSliceFlow =
    combine(
      combine(resolvedSlidesFlow, appHomeConfigFlow, appUpdateConfigFlow, appNotificationConfigFlow) { slides, config, updateCfg, notifCfg ->
        arrayOf(slides, config, updateCfg, notifCfg)
      },
      combine(
        socialAccountsConfigFlow,
        appIconsConfigFlow,
        preferencesRepository.dismissedUpdateVersionCode,
        lastSeenNotificationIdFlow,
      ) { socialCfg, iconsCfg, dismissedCode, lastSeenNotifId ->
        arrayOf(socialCfg, iconsCfg, dismissedCode, lastSeenNotifId)
      },
      combine(
        showTelegramJoinPromptState,
        preferencesRepository.userSettings,
        isParentalUnlockedState,
        cloudEpgFlow,
        localVodAndTimerFlow,
      ) { showTgPrompt, settings, unlocked, epg, vodAndTimer ->
        ExtraAppSlice(
          showTgPrompt = showTgPrompt,
          settings = settings,
          unlocked = unlocked,
          epgPrograms = epg,
          vodWatchProgress = vodAndTimer.first,
          vodWatchlistIds = vodAndTimer.second,
          sleepTimerRemainingSec = vodAndTimer.third,
        )
      },
    ) { firstArr, secondArr, extra ->
      @Suppress("UNCHECKED_CAST")
      AppContentSliceState(
        slides = firstArr[0] as ResolvedSlidesSlice,
        homeConfig = firstArr[1] as AppHomeConfig,
        updateConfig = firstArr[2] as AppUpdateConfig,
        notificationConfig = firstArr[3] as AppNotificationConfig,
        socialAccounts = secondArr[0] as SocialAccountsConfig,
        appIcons = secondArr[1] as AppIconsConfig,
        dismissedUpdateVersionCode = secondArr[2] as Int,
        lastSeenNotificationId = secondArr[3] as String?,
        showTelegramJoinPrompt = extra.showTgPrompt,
        userSettings = extra.settings,
        isParentalUnlocked = extra.unlocked,
        epgPrograms = extra.epgPrograms,
        vodWatchProgress = extra.vodWatchProgress,
        vodWatchlistIds = extra.vodWatchlistIds,
        sleepTimerRemainingSec = extra.sleepTimerRemainingSec,
      )
    }

  private val matchesSliceFlow =
    combine(
      selectedMatchDay,
      selectedMatchFilter,
      publicMatchesByDay,
      adminMatchesFlow,
      isLoadingMatches,
      matchesError,
    ) { values ->
      @Suppress("UNCHECKED_CAST")
      MatchesSliceState(
        day = values[0] as MatchDateDay,
        filter = values[1] as MatchFilter,
        publicByDay = values[2] as Map<MatchDateDay, List<MatchFixture>>,
        adminMatches = values[3] as List<MatchFixture>,
        isLoading = values[4] as Boolean,
        error = values[5] as String?,
      )
    }

  private data class AppContentSliceState(
    val slides: ResolvedSlidesSlice,
    val homeConfig: AppHomeConfig,
    val updateConfig: AppUpdateConfig,
    val notificationConfig: AppNotificationConfig,
    val lastSeenNotificationId: String?,
    val socialAccounts: SocialAccountsConfig,
    val appIcons: AppIconsConfig,
    val dismissedUpdateVersionCode: Int,
    val showTelegramJoinPrompt: Boolean,
    val userSettings: UserSettingsState,
    val isParentalUnlocked: Boolean,
    val epgPrograms: List<TvProgram>,
    val vodWatchProgress: Map<String, VodWatchProgress>,
    val vodWatchlistIds: Set<String>,
    val sleepTimerRemainingSec: Int?,
  )

  private data class MatchesSliceState(
    val day: MatchDateDay,
    val filter: MatchFilter,
    val publicByDay: Map<MatchDateDay, List<MatchFixture>>,
    val adminMatches: List<MatchFixture>,
    val isLoading: Boolean,
    val error: String?,
  )

  val uiState: StateFlow<TvUiState> =
    combine(
      combine(controlsFlow, favoriteIdsFlow, preferencesRepository.recentChannelIds) { c, f, r ->
        Triple(c, f, r)
      },
      combine(resolvedChannelsFlow, preferencesRepository.lastWatchedChannelId, preferencesRepository.appLanguage) { ch, lw, lang ->
        Triple(ch, lw, lang)
      },
      combine(healthMap, isCheckingAll, vodSliceFlow, appContentSliceFlow, combine(matchesSliceFlow, customPackagesFlow) { ms, pkgs -> ms to pkgs }) { hm, ca, vs, ac, msPkgs ->
        Triple(Pair(hm, ca), Pair(vs, ac), msPkgs)
      },
    ) { t1, t2, t3 ->
      val controls = t1.first
      val favIds = t1.second
      val recentIds = t1.third
      val channelsSlice = t2.first
      val lastWatchedId = t2.second
      val currentLang = t2.third
      val currentHealth = t3.first.first
      val checkingAll = t3.first.second
      val vodSlice = t3.second.first
      val appContent = t3.second.second
      val matchesSlice = t3.third.first
      val rawPackages = t3.third.second
      val rawCustomOnly =
        rawPackages.filter { ChannelCategoryOrder.builtInCategoryFromPackageId(it.id) == null }
      val publishedCustomPackages = rawCustomOnly.filter { it.status == "published" }
      val builtInOverrideDocs =
        rawPackages.filter { ChannelCategoryOrder.builtInCategoryFromPackageId(it.id) != null }
      val builtInOverridesMap =
        builtInOverrideDocs
          .mapNotNull { pkg ->
            ChannelCategoryOrder.builtInCategoryFromPackageId(pkg.id)?.let { cat -> cat to pkg }
          }
          .toMap()
      val adminBuiltInPackages =
        if (isAdmin) {
          ChannelCategoryOrder.buildBuiltInPackages(
            orderCsv = appContent.homeConfig.categoryOrderCsv,
            overridesByCategory = builtInOverridesMap,
          )
        } else {
          emptyList()
        }
      val adminBuiltInOverrideIds =
        if (isAdmin) builtInOverrideDocs.mapTo(HashSet()) { it.id } else emptySet()
      val activeCustomPkgId =
        controls.customPackageId?.takeIf { id -> publishedCustomPackages.any { it.id == id } }

      val combinedChannels = channelsSlice.combinedChannels
      val channelsById = channelsSlice.channelsById
      val byCat = channelsSlice.byCategory

      val q = controls.query.trim().lowercase()
      val baseForFilter =
        if (activeCustomPkgId != null) {
          combinedChannels.filter { it.customPackageId == activeCustomPkgId }
        } else {
          when (controls.category) {
            ChannelCategory.ALL -> combinedChannels
            ChannelCategory.FAVORITES -> combinedChannels.filter { favIds.contains(it.id) }
            else -> byCat[controls.category].orEmpty()
          }
        }
      val filtered =
        if (q.isEmpty()) baseForFilter
        else {
          baseForFilter.filter { ch ->
            ch.name.lowercase().contains(q) ||
              ch.nameKu.lowercase().contains(q) ||
              ch.tagline.lowercase().contains(q)
          }
        }

      val lastWatched =
        (if (!lastWatchedId.isNullOrBlank()) channelsById[lastWatchedId] else null)
          ?: channelsById["rudaw_tv"]

      val recentList = recentIds.mapNotNull { channelsById[it] }
      val favoriteChannelsList =
        if (favIds.isEmpty()) emptyList()
        else combinedChannels.filter { favIds.contains(it.id) }

      val publishedAdminMatches = matchesSlice.adminMatches.filter { it.publishStatus == "published" }
      val todayDateKey = MatchRepository.formatIsoDateKey(MatchDateDay.TODAY.dayOffset)
      val selectedDateKey = MatchRepository.formatIsoDateKey(matchesSlice.day.dayOffset)

      val defaultFixtures = DefaultMatchCatalog.fixtures
      val todayAdmin = publishedAdminMatches.filter { it.dateKey == todayDateKey }
      val todayPublic = matchesSlice.publicByDay[MatchDateDay.TODAY].orEmpty().ifEmpty { defaultFixtures }
      val todayCombined = (todayAdmin + todayPublic).distinctBy { it.id }.take(8)

      val dayAdmin = publishedAdminMatches.filter { it.dateKey == selectedDateKey }
      val dayPublic = matchesSlice.publicByDay[matchesSlice.day].orEmpty().ifEmpty {
        if (matchesSlice.day == MatchDateDay.TODAY) defaultFixtures else emptyList()
      }
      val dayCombined =
        (dayAdmin + dayPublic).distinctBy { it.id }.ifEmpty {
          if (matchesSlice.day == MatchDateDay.TODAY) defaultFixtures else emptyList()
        }
      val filteredMatches =
        when (matchesSlice.filter) {
          MatchFilter.ALL -> dayCombined
          MatchFilter.LIVE -> dayCombined.filter { it.matchStatus == MatchStatus.LIVE }
          MatchFilter.UPCOMING -> dayCombined.filter { it.matchStatus == MatchStatus.UPCOMING }
          MatchFilter.FINISHED -> dayCombined.filter { it.matchStatus == MatchStatus.FINISHED }
        }

      TvUiState(
        isAdmin = isAdmin,
        language = currentLang,
        activeTab = controls.tab,
        selectedCategory = controls.category,
        selectedCustomPackageId = activeCustomPkgId,
        customPackages = publishedCustomPackages,
        adminAllCustomPackages = if (isAdmin) rawCustomOnly else emptyList(),
        builtInPackageOverrides = builtInOverridesMap,
        adminEditableBuiltInPackages = adminBuiltInPackages,
        adminBuiltInPackageOverrideIds = adminBuiltInOverrideIds,
        searchQuery = controls.query,
        allChannels = combinedChannels,
        filteredChannels = filtered,
        kurdishChannels = byCat[ChannelCategory.KURDISH].orEmpty(),
        localChannels = byCat[ChannelCategory.LOCAL].orEmpty(),
        internationalChannels = byCat[ChannelCategory.INTERNATIONAL].orEmpty(),
        sportsChannels = byCat[ChannelCategory.SPORTS].orEmpty(),
        beinSportsChannels = byCat[ChannelCategory.BEIN_SPORTS].orEmpty(),
        alwanSportChannels = byCat[ChannelCategory.ALWAN_SPORT].orEmpty(),
        soloSportChannels = byCat[ChannelCategory.SOLO_SPORT].orEmpty(),
        kurdSportChannels = byCat[ChannelCategory.KURD_SPORT].orEmpty(),
        kurdMoviesChannels = byCat[ChannelCategory.KURD_MOVIES].orEmpty(),
        beinEntertainmentChannels = byCat[ChannelCategory.BEIN_ENTERTAINMENT].orEmpty(),
        mbcChannels = byCat[ChannelCategory.MBC].orEmpty(),
        movieChannels = byCat[ChannelCategory.MOVIE].orEmpty(),
        quranChannels = byCat[ChannelCategory.QURAN].orEmpty(),
        kidsChannels = byCat[ChannelCategory.KIDS].orEmpty(),
        turkishChannels = byCat[ChannelCategory.TURKISH].orEmpty(),
        uhd4kChannels = byCat[ChannelCategory.UHD_4K].orEmpty(),
        osnChannels = byCat[ChannelCategory.OSN].orEmpty(),
        favoriteChannels = favoriteChannelsList,
        favoriteIds = favIds,
        recentChannels = recentList,
        adminCloudChannels = channelsSlice.adminCloudChannels,
        adminAllChannels = channelsSlice.adminAllChannels,
        adminCloudChannelIds = channelsSlice.adminCloudChannelIds,
        cloudState = channelsSlice.cloudState,
        vodFilter = vodSlice.filter,
        vodSearchQuery = vodSlice.query,
        vodItems = vodSlice.publishedVod,
        filteredVodItems = vodSlice.filteredVod,
        adminCloudVodItems = vodSlice.adminCloudVodItems,
        vodState = vodSlice.state,
        promoSlides = appContent.slides.effectiveSlides,
        adminAllSlides = appContent.slides.adminAllSlides,
        adminCloudSlideIds = appContent.slides.adminCloudSlideIds,
        appHomeConfig = appContent.homeConfig,
        appUpdateConfig = appContent.updateConfig,
        appNotificationConfig = appContent.notificationConfig,
        lastSeenNotificationId = appContent.lastSeenNotificationId,
        dismissedUpdateVersionCode = appContent.dismissedUpdateVersionCode,
        showTelegramJoinPrompt = appContent.showTelegramJoinPrompt,
        socialAccounts = appContent.socialAccounts,
        appIcons = appContent.appIcons,
        selectedMatchDay = matchesSlice.day,
        selectedMatchFilter = matchesSlice.filter,
        todayMatchesPreview = todayCombined,
        filteredMatches = filteredMatches,
        adminAllMatches = if (isAdmin) matchesSlice.adminMatches else emptyList(),
        isLoadingMatches = matchesSlice.isLoading,
        matchesError = matchesSlice.error,
        activeChannel = controls.active,
        activeVod = vodSlice.active,
        selectedVodDetails = vodSlice.detailsTarget,
        lastWatchedChannel = lastWatched,
        isFullscreen = controls.fullscreen,
        healthMap = currentHealth,
        isCheckingAll = checkingAll,
        isMutatingAdmin = controls.mutatingAdmin,
        feedbackMessage = controls.feedback,
        userSettings = appContent.userSettings,
        isParentalUnlocked = appContent.isParentalUnlocked,
        hasCustomChannelOrder = channelsSlice.hasCustomChannelOrder,
        vodWatchProgress = appContent.vodWatchProgress,
        vodWatchlistIds = appContent.vodWatchlistIds,
        sleepTimerRemainingSec = appContent.sleepTimerRemainingSec,
        epgPrograms = appContent.epgPrograms.filter { it.status == "published" },
        adminAllEpgPrograms = if (isAdmin) appContent.epgPrograms else emptyList(),
      )
    }
    .flowOn(Dispatchers.Default)
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000L),
      initialValue =
        TvUiState(
          isAdmin = isAdmin,
          allChannels = defaultChannels,
          filteredChannels = defaultChannels,
          kurdishChannels = defaultChannelsByCategory[ChannelCategory.KURDISH].orEmpty(),
          localChannels = defaultChannelsByCategory[ChannelCategory.LOCAL].orEmpty(),
          internationalChannels = defaultChannelsByCategory[ChannelCategory.INTERNATIONAL].orEmpty(),
          sportsChannels = defaultChannelsByCategory[ChannelCategory.SPORTS].orEmpty(),
          beinSportsChannels = defaultChannelsByCategory[ChannelCategory.BEIN_SPORTS].orEmpty(),
          alwanSportChannels = defaultChannelsByCategory[ChannelCategory.ALWAN_SPORT].orEmpty(),
          soloSportChannels = defaultChannelsByCategory[ChannelCategory.SOLO_SPORT].orEmpty(),
          kurdSportChannels = defaultChannelsByCategory[ChannelCategory.KURD_SPORT].orEmpty(),
          kurdMoviesChannels = defaultChannelsByCategory[ChannelCategory.KURD_MOVIES].orEmpty(),
          beinEntertainmentChannels = defaultChannelsByCategory[ChannelCategory.BEIN_ENTERTAINMENT].orEmpty(),
          mbcChannels = defaultChannelsByCategory[ChannelCategory.MBC].orEmpty(),
          movieChannels = defaultChannelsByCategory[ChannelCategory.MOVIE].orEmpty(),
          quranChannels = defaultChannelsByCategory[ChannelCategory.QURAN].orEmpty(),
          kidsChannels = defaultChannelsByCategory[ChannelCategory.KIDS].orEmpty(),
          turkishChannels = defaultChannelsByCategory[ChannelCategory.TURKISH].orEmpty(),
          uhd4kChannels = defaultChannelsByCategory[ChannelCategory.UHD_4K].orEmpty(),
          osnChannels = defaultChannelsByCategory[ChannelCategory.OSN].orEmpty(),
          adminAllChannels = if (isAdmin) defaultChannels else emptyList(),
          adminEditableBuiltInPackages =
            if (isAdmin) ChannelCategoryOrder.buildBuiltInPackages("", emptyMap()) else emptyList(),
          promoSlides = DefaultPromoCatalog.slides,
          adminAllSlides = if (isAdmin) DefaultPromoCatalog.slides else emptyList(),
          todayMatchesPreview = DefaultMatchCatalog.fixtures.take(8),
          filteredMatches = DefaultMatchCatalog.fixtures,
          lastWatchedChannel = defaultChannelsById["rudaw_tv"],
        ),
    )

  fun setLanguage(lang: AppLanguage) {
    viewModelScope.launch {
      preferencesRepository.setLanguage(lang)
    }
  }

  fun setLiveEventNotifications(enabled: Boolean) {
    viewModelScope.launch {
      preferencesRepository.setLiveEventNotifications(enabled)
    }
  }

  fun enableParentalControls(pin: String) {
    if (pin.length != 4) return
    viewModelScope.launch {
      preferencesRepository.enableParentalControls(pin)
      isParentalUnlockedState.value = false
      feedbackMessage.value =
        when (uiState.value.language) {
          AppLanguage.ENGLISH -> "Parental Controls enabled"
          AppLanguage.ARABIC -> "تم تفعيل الرقابة الأبوية"
          else -> "کۆنترۆڵا خێزانێ هاتە چالاککرن"
        }
    }
  }

  fun verifyAndDisableParentalControls(pin: String): Boolean {
    val saved = uiState.value.userSettings.parentalPin
    if (saved.isNotEmpty() && saved != pin) {
      feedbackMessage.value =
        when (uiState.value.language) {
          AppLanguage.ENGLISH -> "Incorrect PIN code"
          AppLanguage.ARABIC -> "رمز PIN غير صحيح"
          else -> "کۆدێ نهێنی خەلەتە"
        }
      return false
    }
    viewModelScope.launch {
      preferencesRepository.disableParentalControls()
      isParentalUnlockedState.value = false
      feedbackMessage.value =
        when (uiState.value.language) {
          AppLanguage.ENGLISH -> "Parental Controls disabled"
          AppLanguage.ARABIC -> "تم إيقاف الرقابة الأبوية"
          else -> "کۆنترۆڵا خێزانێ هاتە گرتن"
        }
    }
    return true
  }

  fun verifyAndUnlockParentalSession(pin: String): Boolean {
    val saved = uiState.value.userSettings.parentalPin
    if (saved.isNotEmpty() && saved != pin) {
      feedbackMessage.value =
        when (uiState.value.language) {
          AppLanguage.ENGLISH -> "Incorrect PIN code"
          AppLanguage.ARABIC -> "رمز PIN غير صحيح"
          else -> "کۆدێ نهێنی خەلەتە"
        }
      return false
    }
    isParentalUnlockedState.value = true
    return true
  }

  fun setThemeMode(mode: AppThemeMode) {
    viewModelScope.launch {
      preferencesRepository.setThemeMode(mode)
    }
  }

  fun setPreferredAudioCode(code: String) {
    viewModelScope.launch {
      preferencesRepository.setPreferredAudioCode(code)
    }
  }

  fun setPreferredSubtitleCode(code: String) {
    viewModelScope.launch {
      preferencesRepository.setPreferredSubtitleCode(code)
    }
  }

  fun setSubtitleStyle(style: SubtitleStyleConfig) {
    viewModelScope.launch {
      preferencesRepository.setSubtitleStyle(style)
    }
  }

  fun setMaxSimultaneousDownloads(count: Int) {
    viewModelScope.launch {
      preferencesRepository.setMaxSimultaneousDownloads(count)
    }
  }

  fun setDownloadOnWifiOnly(wifiOnly: Boolean) {
    viewModelScope.launch {
      preferencesRepository.setDownloadOnWifiOnly(wifiOnly)
    }
  }

  fun refreshAllData() {
    com.example.player.ExoPlayerSupport.resetHttpConnectionPool()
    refreshMatches(selectedMatchDay.value)
    feedbackMessage.value =
      when (uiState.value.language) {
        AppLanguage.ENGLISH -> "Channel list & schedule refreshed"
        AppLanguage.ARABIC -> "تم تحديث قائمة القنوات والمباريات"
        else -> "لیستا کەناڵان و یاریان هاتە نویکرن"
      }
  }

  fun clearAllUserData() {
    viewModelScope.launch {
      preferencesRepository.clearAllUserData()
      isParentalUnlockedState.value = false
      feedbackMessage.value =
        when (uiState.value.language) {
          AppLanguage.ENGLISH -> "All local app data cleared"
          AppLanguage.ARABIC -> "تم مسح جميع بيانات التطبيق المحلية"
          else -> "هەمی داتایێن بەرنامەی هاتنە ژێبرن"
        }
    }
  }

  fun showFeedbackMessage(message: String) {
    feedbackMessage.value = message
  }

  fun selectTab(tab: MainNavTab) {
    activeTab.value = tab
    vodDetailsStack.value = emptyList()
    if (tab == MainNavTab.MATCHES) {
      autoRefreshMatchesIfStale(staleThresholdMs = 20_000L)
    } else if (tab == MainNavTab.GUIDE) {
      if (!isTvMode && activeChannel.value == null) {
        val channels = uiState.value.allChannels.ifEmpty { ChannelCatalog.defaultChannels }
        val target =
          uiState.value.recentChannels.firstOrNull()
            ?: channels.firstOrNull { it.id == "kurdistan_24" }
            ?: channels.firstOrNull()
        if (target != null) {
          playChannel(target)
        }
      }
    }
  }

  fun openGuideWithCategory(category: ChannelCategory) {
    selectedCustomPackageId.value = null
    selectedCategory.value = category
    activeTab.value = MainNavTab.GUIDE
    if (!isTvMode) {
      val channels = uiState.value.allChannels.ifEmpty { ChannelCatalog.defaultChannels }
      val target =
        channels.firstOrNull { it.category == category }
          ?: uiState.value.recentChannels.firstOrNull()
          ?: channels.firstOrNull { it.id == "kurdistan_24" }
          ?: channels.firstOrNull()
      if (target != null) {
        playChannel(target)
      }
    }
  }

  fun openGuideWithCustomPackage(packageId: String) {
    selectedCustomPackageId.value = packageId
    selectedCategory.value = ChannelCategory.ALL
    activeTab.value = MainNavTab.GUIDE
    if (!isTvMode) {
      val channels = uiState.value.allChannels.ifEmpty { ChannelCatalog.defaultChannels }
      val target =
        channels.firstOrNull { it.customPackageId == packageId }
          ?: uiState.value.recentChannels.firstOrNull()
          ?: channels.firstOrNull()
      if (target != null) {
        playChannel(target)
      }
    }
  }

  fun selectCategory(category: ChannelCategory) {
    selectedCustomPackageId.value = null
    selectedCategory.value = category
  }

  fun selectCustomPackage(packageId: String?) {
    selectedCustomPackageId.value = packageId
    if (packageId != null) {
      selectedCategory.value = ChannelCategory.ALL
    }
  }

  fun onSearchQueryChange(query: String) {
    searchQuery.value = query
  }

  fun selectVodFilter(filter: VodFilter) {
    vodFilter.value = filter
  }

  fun onVodSearchQueryChange(query: String) {
    vodSearchQuery.value = query
  }

  fun clearFeedback() {
    feedbackMessage.value = null
  }

  fun toggleFavorite(channelId: String) {
    val currentlyFavorite = uiState.value.favoriteIds.contains(channelId)
    viewModelScope.launch {
      channelRepository.toggleFavorite(channelId = channelId, currentlyFavorite = currentlyFavorite)
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "نەهاتە پاشەکەوتکرن"
        }
    }
  }

  fun moveChannelOrder(channelId: String, targetChannelId: String) {
    val currentIds = uiState.value.allChannels.map { it.id }
    val updatedIds =
      com.example.model.ChannelListOrderHelper.moveChannelToTarget(
        currentIds = currentIds,
        channelId = channelId,
        targetChannelId = targetChannelId,
      )
    if (updatedIds == currentIds) return
    viewModelScope.launch {
      preferencesRepository.saveCustomChannelOrder(updatedIds)
    }
  }

  fun resetChannelOrder() {
    viewModelScope.launch {
      preferencesRepository.clearCustomChannelOrder()
      feedbackMessage.value =
        when (uiState.value.language) {
          AppLanguage.ENGLISH -> "Channel order reset to default"
          AppLanguage.ARABIC -> "تمت استعادة الترتيب الافتراضي للقنوات"
          AppLanguage.SORANI -> "ڕیزبەندی کەناڵەکان گەڕێندرایەوە بۆ بنەڕەت"
          AppLanguage.BADINI -> "ڕێزبەندا کەناڵان ڤەگەڕیا سەر بنەڕەتی"
        }
    }
  }

  fun playChannel(channel: TvChannel) {
    activeVod.value = null
    activeChannel.value = channel
    if (isTvMode) {
      isFullscreen.value = true
    }
    viewModelScope.launch {
      preferencesRepository.setLastWatched(channel.id)
      preferencesRepository.addRecentChannel(channel.id)
    }
  }

  fun openVodDetails(vod: VodItem) {
    val stack = vodDetailsStack.value
    if (stack.lastOrNull()?.id != vod.id) {
      vodDetailsStack.value = (stack.filterNot { it.id == vod.id } + vod).takeLast(10)
    }
  }

  fun closeVodDetailsStep() {
    val stack = vodDetailsStack.value
    if (stack.isNotEmpty()) {
      vodDetailsStack.value = stack.dropLast(1)
    }
  }

  fun clearVodDetails() {
    vodDetailsStack.value = emptyList()
  }

  fun playVod(vod: VodItem) {
    activeChannel.value = null
    activeVod.value = vod
    isFullscreen.value = true
  }

  fun closePlayer() {
    isFullscreen.value = false
    activeChannel.value = null
    activeVod.value = null
  }

  fun toggleFullscreen() {
    isFullscreen.value = !isFullscreen.value
  }

  fun setFullscreen(fullscreen: Boolean) {
    isFullscreen.value = fullscreen
  }

  fun playNextChannel() {
    val current = activeChannel.value ?: return
    val list = uiState.value.filteredChannels.ifEmpty { uiState.value.allChannels }
    if (list.isEmpty()) return
    val index = list.indexOfFirst { it.id == current.id }
    val next = if (index == -1) list.first() else list[(index + 1) % list.size]
    playChannel(next)
  }

  fun playPreviousChannel() {
    val current = activeChannel.value ?: return
    val list = uiState.value.filteredChannels.ifEmpty { uiState.value.allChannels }
    if (list.isEmpty()) return
    val index = list.indexOfFirst { it.id == current.id }
    val prev =
      if (index <= 0) list.last() else list[(index - 1 + list.size) % list.size]
    playChannel(prev)
  }

  fun playNextVod() {
    val current = activeVod.value ?: return
    val list = uiState.value.filteredVodItems.ifEmpty { uiState.value.vodItems }
    if (list.isEmpty()) return
    val index = list.indexOfFirst { it.id == current.id }
    val next = if (index == -1) list.first() else list[(index + 1) % list.size]
    playVod(next)
  }

  fun playPreviousVod() {
    val current = activeVod.value ?: return
    val list = uiState.value.filteredVodItems.ifEmpty { uiState.value.vodItems }
    if (list.isEmpty()) return
    val index = list.indexOfFirst { it.id == current.id }
    val prev = if (index <= 0) list.last() else list[(index - 1 + list.size) % list.size]
    playVod(prev)
  }

  fun saveAdminChannel(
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
    backupServers: List<StreamServerOption> = emptyList(),
    customPackageId: String? = null,
  ) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    val knownChannelExists =
      editingChannelId?.let { id -> id in uiState.value.adminCloudChannelIds }
    viewModelScope.launch {
      try {
        val result =
          channelRepository.upsertChannel(
            channelId = editingChannelId,
            name = name,
            nameKu = nameKu,
            category = category,
            streamUrl = streamUrl,
            logoUrl = logoUrl,
            qualityBadge = qualityBadge,
            tagline = tagline,
            accentColorHex = accentColorHex,
            status = status,
            backupServers = backupServers,
            customPackageId = customPackageId,
            knownExists = knownChannelExists,
          )
        result
          .onSuccess {
            feedbackMessage.value =
              if (editingChannelId.isNullOrBlank()) "کەناڵ ب سەرکەفتی هاتە زێدەکرن"
              else "گوهۆڕین هاتنە پاشەکەوتکرن"
          }
          .onFailure { error ->
            feedbackMessage.value = error.localizedMessage ?: "کێشەیەک هەبوو د پاشەکەوتکرنێ دا"
          }
      } finally {
        isMutatingAdmin.value = false
      }
    }
  }

  fun saveAdminCustomPackage(
    editingPackageId: String?,
    nameKu: String,
    nameEn: String,
    logoUrl: String?,
    accentColorHex: Long,
    sortOrder: Int,
    status: String,
  ) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    val knownPackageExists =
      editingPackageId?.takeIf { it.isNotBlank() }?.let { id ->
        if (ChannelCategoryOrder.builtInCategoryFromPackageId(id) != null) {
          id in uiState.value.adminBuiltInPackageOverrideIds
        } else {
          uiState.value.adminAllCustomPackages.any { it.id == id }
        }
      }
    viewModelScope.launch {
      try {
        val result =
          customPackageRepository.savePackage(
            editingPackageId = editingPackageId,
            nameKu = nameKu,
            nameEn = nameEn,
            logoUrl = logoUrl,
            accentColorHex = accentColorHex,
            sortOrder = sortOrder,
            status = status,
            knownExists = knownPackageExists,
          )
        result
          .onSuccess {
            feedbackMessage.value =
              if (editingPackageId.isNullOrBlank()) "پاکێج ب سەرکەفتی هاتە زێدەکرن"
              else "پاکێج ب سەرکەفتی هاتە نووکرن"
          }
          .onFailure { error ->
            feedbackMessage.value = error.localizedMessage ?: "پاشەکەوتکرنا پاکێجی نەسەرکەفت"
          }
      } finally {
        isMutatingAdmin.value = false
      }
    }
  }

  fun toggleAdminCustomPackageStatus(pkg: CustomChannelPackage) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    val knownPackageExists =
      if (ChannelCategoryOrder.builtInCategoryFromPackageId(pkg.id) != null) {
        pkg.id in uiState.value.adminBuiltInPackageOverrideIds
      } else {
        uiState.value.adminAllCustomPackages.any { it.id == pkg.id }
      }
    viewModelScope.launch {
      try {
        val result = customPackageRepository.toggleStatus(pkg, knownExists = knownPackageExists)
        result
          .onSuccess {
            feedbackMessage.value =
              if (pkg.status == "published") "پاکێج هاتە ڤەشارتن" else "پاکێج هاتە بەلاڤکرن"
          }
          .onFailure { error ->
            feedbackMessage.value = error.localizedMessage ?: "گوهۆڕینا باری نەسەرکەفت"
          }
      } finally {
        isMutatingAdmin.value = false
      }
    }
  }

  fun deleteAdminCustomPackage(packageId: String) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    val isBuiltInReset = ChannelCategoryOrder.builtInCategoryFromPackageId(packageId) != null
    viewModelScope.launch {
      try {
        val result = customPackageRepository.deletePackage(packageId)
        result
          .onSuccess {
            if (selectedCustomPackageId.value == packageId) {
              selectedCustomPackageId.value = null
            }
            feedbackMessage.value =
              if (isBuiltInReset) "پاکێج هاتە زڤڕاندن بۆ بارێ بنەڕەت" else "پاکێج هاتە ژێبرن"
          }
          .onFailure { error ->
            feedbackMessage.value = error.localizedMessage ?: "ژێبرنا پاکێجی نەسەرکەفت"
          }
      } finally {
        isMutatingAdmin.value = false
      }
    }
  }

  fun assignChannelToCustomPackage(channel: TvChannel, customPackageId: String?) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    val knownChannelExists = channel.id in uiState.value.adminCloudChannelIds
    viewModelScope.launch {
      try {
        val result =
          channelRepository.setChannelCustomPackage(
            channel = channel,
            customPackageId = customPackageId,
            knownExists = knownChannelExists,
          )
        result
          .onSuccess {
            feedbackMessage.value =
              if (customPackageId.isNullOrBlank()) "کەناڵ ژ پاکێجی هاتە دەرێخستن"
              else "کەناڵ بۆ پاکێجی هاتە زێدەکرن"
          }
          .onFailure { error ->
            feedbackMessage.value = error.localizedMessage ?: "نووکرنا پاکێجی نەسەرکەفت"
          }
      } finally {
        isMutatingAdmin.value = false
      }
    }
  }

  fun assignChannelToPackage(channel: TvChannel, packageId: String, assign: Boolean) {
    val builtInCat = ChannelCategoryOrder.builtInCategoryFromPackageId(packageId)
    if (builtInCat == null) {
      assignChannelToCustomPackage(channel, if (assign) packageId else null)
      return
    }
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    val knownChannelExists = channel.id in uiState.value.adminCloudChannelIds
    viewModelScope.launch {
      try {
        val result =
          if (assign) {
            if (channel.category == builtInCat) {
              Result.success(Unit)
            } else {
              channelRepository.setChannelCustomPackage(
                channel = channel,
                customPackageId = packageId,
                knownExists = knownChannelExists,
              )
            }
          } else {
            if (channel.category == builtInCat) {
              val fallbackCategory =
                if (builtInCat == ChannelCategory.INTERNATIONAL) ChannelCategory.KURDISH
                else ChannelCategory.INTERNATIONAL
              channelRepository.setChannelCategory(
                channel = channel,
                category = fallbackCategory,
                clearCustomPackageId = channel.customPackageId == packageId,
                knownExists = knownChannelExists,
              )
            } else if (channel.customPackageId == packageId) {
              channelRepository.setChannelCustomPackage(
                channel = channel,
                customPackageId = null,
                knownExists = knownChannelExists,
              )
            } else {
              Result.success(Unit)
            }
          }
        result
          .onSuccess {
            feedbackMessage.value =
              if (assign) "کەناڵ بۆ پاکێجی هاتە زێدەکرن" else "کەناڵ ژ پاکێجی هاتە دەرێخستن"
          }
          .onFailure { error ->
            feedbackMessage.value = error.localizedMessage ?: "نووکرنا پاکێجی نەسەرکەفت"
          }
      } finally {
        isMutatingAdmin.value = false
      }
    }
  }

  fun toggleAdminChannelStatus(channel: TvChannel) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    val knownChannelExists = channel.id in uiState.value.adminCloudChannelIds
    viewModelScope.launch {
      try {
        val result = channelRepository.toggleChannelStatus(channel, knownExists = knownChannelExists)
        result
          .onSuccess {
            feedbackMessage.value =
              if (channel.status == "published") "کەناڵ هاتە ڤەشارتن" else "کەناڵ هاتە بەلاڤکرن"
          }
          .onFailure { error ->
            feedbackMessage.value = error.localizedMessage ?: "گوهۆڕینا باری نەسەرکەفت"
          }
      } finally {
        isMutatingAdmin.value = false
      }
    }
  }

  fun deleteAdminChannel(channelId: String) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    val isBuiltIn = ChannelCatalog.defaultChannels.any { it.id == channelId }
    viewModelScope.launch {
      if (!isBuiltIn && activeChannel.value?.id == channelId) {
        closePlayer()
      }
      val result = channelRepository.deleteChannel(channelId)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value =
            if (isBuiltIn) "کەناڵ بۆ بارێ بنەڕەت زڤڕی" else "کەناڵ ب سەرکەفتی هاتە ژێبرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "ژێبرن نەسەرکەفت"
        }
    }
  }

  fun saveAdminVodItem(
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
    backupServers: List<StreamServerOption> = emptyList(),
  ) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result =
        if (editingVodId.isNullOrBlank()) {
          vodRepository
            .addVodItem(
              title = title,
              titleKu = titleKu,
              mediaType = mediaType,
              genre = genre,
              streamUrl = streamUrl,
              posterUrl = posterUrl,
              year = year,
              durationOrSeasons = durationOrSeasons,
              description = description,
              qualityBadge = qualityBadge,
              accentColorHex = accentColorHex,
              status = status,
              backupServers = backupServers,
            )
            .map { Unit }
        } else {
          vodRepository.updateVodItem(
            vodId = editingVodId,
            title = title,
            titleKu = titleKu,
            mediaType = mediaType,
            genre = genre,
            streamUrl = streamUrl,
            posterUrl = posterUrl,
            year = year,
            durationOrSeasons = durationOrSeasons,
            description = description,
            qualityBadge = qualityBadge,
            accentColorHex = accentColorHex,
            status = status,
            backupServers = backupServers,
          )
        }
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value =
            if (editingVodId.isNullOrBlank()) "فلم یان زنجیرە ب سەرکەفتی هاتە زێدەکرن"
            else "گوهۆڕین هاتنە پاشەکەوتکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "کێشەیەک هەبوو د پاشەکەوتکرنێ دا"
        }
    }
  }

  fun toggleAdminVodStatus(vod: VodItem) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result = vodRepository.toggleVodStatus(vod.id, vod.status)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value =
            if (vod.status == "published") "هاتە ڤەشارتن" else "هاتە بەلاڤکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "گوهۆڕینا باری نەسەرکەفت"
        }
    }
  }

  fun deleteAdminVodItem(vodId: String) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      if (activeVod.value?.id == vodId) {
        closePlayer()
      }
      val result = vodRepository.deleteVodItem(vodId)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value = "ب سەرکەفتی هاتە ژێبرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "ژێبرن نەسەرکەفت"
        }
    }
  }

  fun saveAdminSlide(
    editingSlideId: String?,
    titleKu: String,
    subtitleKu: String,
    imageUrl: String,
    categoryTag: String,
    targetChannelId: String,
    sortOrder: Int,
    status: String,
  ) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result =
        appContentRepository.saveSlide(
          editingSlideId = editingSlideId,
          titleKu = titleKu,
          subtitleKu = subtitleKu,
          imageUrl = imageUrl,
          categoryTag = categoryTag,
          targetChannelId = targetChannelId,
          sortOrder = sortOrder,
          status = status,
        )
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value =
            if (editingSlideId.isNullOrBlank()) "سلاید هاتە زێدەکرن" else "سلاید هاتە نووکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "پاشەکەوتکرنا سلایدی نەسەرکەفت"
        }
    }
  }

  fun toggleAdminSlideStatus(slide: PromoSlide) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result = appContentRepository.toggleSlideStatus(slide)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value =
            if (slide.status == "published") "سلاید هاتە ڤەشارتن" else "سلاید هاتە بەلاڤکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "گوهۆڕینا باری نەسەرکەفت"
        }
    }
  }

  fun deleteAdminSlide(slideId: String) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    val isBuiltIn = DefaultPromoCatalog.slides.any { it.id == slideId }
    viewModelScope.launch {
      val result = appContentRepository.deleteSlide(slideId)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value =
            if (isBuiltIn) "سلاید بۆ بارێ بنەڕەت زڤڕی" else "سلاید هاتە ژێبرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "ژێبرن نەسەرکەفت"
        }
    }
  }

  fun saveAdminHomeConfig(config: AppHomeConfig) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result = appContentRepository.saveAppHomeConfig(config)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value = "ڕێکخستنێن بەرنامەی ب سەرکەفتی هاتنە پاشەکەوتکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "پاشەکەوتکرن نەسەرکەفت"
        }
    }
  }

  fun dismissAppUpdate(versionCode: Int) {
    viewModelScope.launch {
      preferencesRepository.setDismissedUpdateVersionCode(versionCode)
    }
  }

  fun dismissTelegramJoinPrompt(dontShowAgain: Boolean) {
    hasHandledTelegramPromptInSession = true
    showTelegramJoinPromptState.value = false
    if (dontShowAgain) {
      viewModelScope.launch {
        preferencesRepository.setHideTelegramJoinPrompt(true)
      }
    }
  }

  fun saveAdminAppUpdateConfig(config: AppUpdateConfig) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val optionalConfig = config.copy(forceUpdate = false)
      val result = appContentRepository.saveAppUpdateConfig(optionalConfig)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value =
            if (optionalConfig.enabled) "ئاگاداریا نویکرنا ئارەزوومەندانە بۆ هەمی بکارهێنەران هاتە فرێکرن"
            else "نویکرنا بەرنامەی هاتە ڕاوەستاندن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "ناردنا نویکرنێ نەسەرکەفت"
        }
    }
  }

  fun sendAdminBroadcastNotification(title: String, message: String) {
    if (!isAdmin || isMutatingAdmin.value) return
    val cleanTitle = title.trim().ifBlank { "ئاگاداریا زافو تیڤی • z9fohTV" }.take(120)
    val cleanMessage = message.trim().take(600)
    if (cleanMessage.isEmpty()) {
      feedbackMessage.value = "تکایە دەقێ ئاگاداریێ بنڤیسە"
      return
    }
    val newId = "notif_${System.currentTimeMillis()}"
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result =
        appContentRepository.saveAppNotificationConfig(
          AppNotificationConfig(
            enabled = true,
            notificationId = newId,
            titleKu = cleanTitle,
            messageKu = cleanMessage,
          )
        )
      isMutatingAdmin.value = false
      result
        .onSuccess {
          preferencesRepository.setLastSeenNotificationId(newId)
          feedbackMessage.value = "ئاگاداری ب سەرکەفتی بۆ هەمی بکارهێنەران هاتە فرێکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "فرێکرنا ئاگاداریێ نەسەرکەفت"
        }
    }
  }

  fun clearAdminBroadcastNotification() {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result =
        appContentRepository.saveAppNotificationConfig(
          AppNotificationConfig(
            enabled = false,
            notificationId = "",
            titleKu = "",
            messageKu = "",
          )
        )
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value = "ئاگاداری هاتە ڕاوەستاندن و پاککرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "پاککرنا ئاگاداریێ نەسەرکەفت"
        }
    }
  }

  fun markBroadcastNotificationSeen(notificationId: String) {
    if (notificationId.isBlank()) return
    viewModelScope.launch {
      preferencesRepository.setLastSeenNotificationId(notificationId)
    }
  }

  fun onAppLifecycleChanged(resumed: Boolean) {
    isAppForeground.value = resumed
    if (resumed) {
      handleDateRolloverIfNeeded()
      val activeDay = selectedMatchDay.value
      val staleThreshold = if (activeTab.value == MainNavTab.MATCHES) 20_000L else 60_000L
      val lastFetch = lastMatchFetchMs[activeDay] ?: 0L
      if (!publicMatchesByDay.value.containsKey(activeDay) || (System.currentTimeMillis() - lastFetch) > staleThreshold) {
        refreshMatchesInternal(activeDay, silent = publicMatchesByDay.value.containsKey(activeDay))
      }
    }
  }

  private fun handleDateRolloverIfNeeded() {
    val currentTodayKey = MatchRepository.formatIsoDateKey(0)
    if (currentTodayKey != lastKnownTodayDateKey) {
      lastKnownTodayDateKey = currentTodayKey
      publicMatchesByDay.value = emptyMap()
      lastMatchFetchMs.clear()
    }
  }

  private fun hasLiveOrImminentMatches(day: MatchDateDay): Boolean {
    val fixtures = publicMatchesByDay.value[day].orEmpty()
    if (fixtures.isEmpty()) return day == MatchDateDay.TODAY
    val now = System.currentTimeMillis()
    return fixtures.any { match ->
      match.matchStatus == MatchStatus.LIVE ||
        (match.matchStatus == MatchStatus.UPCOMING &&
          match.startEpochMillis > 0L &&
          kotlin.math.abs(match.startEpochMillis - now) <= 2 * 60 * 60_000L)
    }
  }

  fun autoRefreshMatchesIfStale(staleThresholdMs: Long = 30_000L) {
    handleDateRolloverIfNeeded()
    val day = selectedMatchDay.value
    val lastFetch = lastMatchFetchMs[day] ?: 0L
    val cachedExists = !publicMatchesByDay.value[day].isNullOrEmpty()
    if (!cachedExists || (System.currentTimeMillis() - lastFetch) > staleThresholdMs) {
      refreshMatchesInternal(day, silent = cachedExists)
    }
  }

  fun selectMatchDay(day: MatchDateDay) {
    handleDateRolloverIfNeeded()
    selectedMatchDay.value = day
    val cachedExists = publicMatchesByDay.value.containsKey(day)
    val lastFetch = lastMatchFetchMs[day] ?: 0L
    if (!cachedExists || (System.currentTimeMillis() - lastFetch) > 45_000L) {
      refreshMatchesInternal(day, silent = cachedExists)
    }
  }

  fun selectMatchFilter(filter: MatchFilter) {
    selectedMatchFilter.value = filter
  }

  fun refreshMatches(day: MatchDateDay = selectedMatchDay.value) {
    refreshMatchesInternal(day, silent = false)
  }

  private fun refreshMatchesInternal(day: MatchDateDay, silent: Boolean) {
    handleDateRolloverIfNeeded()
    if (inFlightMatchDays.contains(day)) return
    inFlightMatchDays.add(day)

    val hasCached = !publicMatchesByDay.value[day].isNullOrEmpty()
    if (!silent || !hasCached) {
      isLoadingMatches.value = true
      matchesError.value = null
    }

    viewModelScope.launch {
      try {
        val result = matchRepository.fetchPublicMatches(day.dayOffset)
        result
          .onSuccess { list ->
            lastMatchFetchMs[day] = System.currentTimeMillis()
            publicMatchesByDay.update { it + (day to list) }
            matchesError.value = null
          }
          .onFailure { error ->
            if (publicMatchesByDay.value[day].isNullOrEmpty() && !silent) {
              matchesError.value = error.localizedMessage ?: "نەهاتنە بارکرن"
            }
          }
      } finally {
        inFlightMatchDays.remove(day)
        if (inFlightMatchDays.isEmpty()) {
          isLoadingMatches.value = false
        }
      }
    }
  }

  fun playMatchBroadcast(match: MatchFixture) {
    val state = uiState.value
    val target =
      state.allChannels.firstOrNull { it.id == match.targetChannelId }
        ?: state.sportsChannels.firstOrNull()
        ?: state.allChannels.firstOrNull()
    if (target != null) {
      playChannel(target)
    } else {
      feedbackMessage.value = "کەناڵێ یاریێ بەردەست نینە"
    }
  }

  fun saveAdminMatch(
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
  ) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result =
        matchRepository.saveMatch(
          editingMatchId = editingMatchId,
          homeTeam = homeTeam,
          awayTeam = awayTeam,
          homeLogoUrl = homeLogoUrl,
          awayLogoUrl = awayLogoUrl,
          homeScore = homeScore,
          awayScore = awayScore,
          leagueName = leagueName,
          matchTimeText = matchTimeText,
          dateKey = dateKey,
          matchStatus = matchStatus,
          targetChannelId = targetChannelId,
          channelLabel = channelLabel,
          status = status,
          accentColorHex = accentColorHex,
        )
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value =
            if (editingMatchId.isNullOrBlank()) "یاری ب سەرکەفتی هاتە زێدەکرن"
            else "یاری ب سەرکەفتی هاتە نووکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "پاشەکەوتکرنا یاریێ نەسەرکەفت"
        }
    }
  }

  fun toggleAdminMatchStatus(match: MatchFixture) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result = matchRepository.toggleMatchPublishStatus(match)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value =
            if (match.publishStatus == "published") "یاری هاتە ڤەشارتن" else "یاری هاتە بەلاڤکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "گوهۆڕینا باری نەسەرکەفت"
        }
    }
  }

  fun deleteAdminMatch(matchId: String) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result = matchRepository.deleteMatch(matchId)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value = "یاری هاتە ژێبرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "ژێبرنا یاریێ نەسەرکەفت"
        }
    }
  }

  fun saveAdminSocialAccountsConfig(config: SocialAccountsConfig) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result = appContentRepository.saveSocialAccountsConfig(config)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value = "هەژمارێن سۆشیال میدیا ب سەرکەفتی هاتنە پاشەکەوتکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "پاشەکەوتکرنا هەژماران نەسەرکەفت"
        }
    }
  }

  fun saveAdminAppIconsConfig(config: AppIconsConfig) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result = appContentRepository.saveAppIconsConfig(config)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value = "هەمی ئایکۆن ب سەرکەفتی هاتنە پاشەکەوتکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "پاشەکەوتکرنا ئایکۆنان نەسەرکەفت"
        }
    }
  }

  fun saveVodWatchProgress(
    vodId: String,
    season: Int?,
    episode: Int?,
    episodeTitle: String,
    positionMs: Long,
    durationMs: Long,
  ) {
    if (vodId.isBlank() || durationMs <= 15_000L) return
    val progress =
      VodWatchProgress(
        storageKey = VodWatchProgress.episodeStorageKey(vodId, season, episode),
        vodId = vodId,
        season = season,
        episode = episode,
        episodeTitle = episodeTitle,
        positionMs = positionMs.coerceAtLeast(0L),
        durationMs = durationMs.coerceAtLeast(1L),
        updatedAtMs = System.currentTimeMillis(),
      )
    viewModelScope.launch {
      preferencesRepository.saveVodWatchProgress(progress)
    }
  }

  fun clearVodWatchProgress(vodId: String) {
    if (vodId.isBlank()) return
    viewModelScope.launch {
      preferencesRepository.clearVodWatchProgress(vodId)
    }
  }

  fun toggleVodWatchlist(vodId: String) {
    if (vodId.isBlank()) return
    viewModelScope.launch {
      preferencesRepository.toggleVodWatchlist(vodId)
    }
  }

  fun setSleepTimerMinutes(minutes: Int) {
    sleepTimerJob?.cancel()
    sleepTimerJob = null
    if (minutes <= 0) {
      sleepTimerRemainingSecState.value = null
      feedbackMessage.value = "کاتی خەو هاتە هەڵوەشاندن"
      return
    }
    var remainingSec = minutes * 60
    sleepTimerRemainingSecState.value = remainingSec
    feedbackMessage.value = "کاتی خەو بۆ $minutes خولەک هاتە چالاککرن"
    sleepTimerJob =
      viewModelScope.launch {
        while (remainingSec > 0) {
          delay(1_000L)
          remainingSec--
          sleepTimerRemainingSecState.value = remainingSec
        }
        sleepTimerRemainingSecState.value = null
        activeChannel.value = null
        activeVod.value = null
        isFullscreen.value = false
        feedbackMessage.value = "کاتی خەو تەمام بوو • پەخش هاتە ڕاگرتن"
      }
  }

  suspend fun autoFillVodMetadata(title: String, mediaType: VodType): AdminVodAutoFillResult? =
    VodMetadataService.autoFillAdminMetadata(title, mediaType)

  fun saveAdminEpgProgram(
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
  ) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result =
        appContentRepository.saveEpgProgram(
          editingProgramId = editingProgramId,
          channelId = channelId,
          titleKu = titleKu,
          titleEn = titleEn,
          startTime = startTime,
          endTime = endTime,
          category = category,
          liveNow = liveNow,
          descriptionKu = descriptionKu,
          descriptionEn = descriptionEn,
          status = status,
        )
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value =
            if (editingProgramId.isNullOrBlank()) "بەرنامە ب سەرکەفتی هاتە زێدەکرن"
            else "بەرنامە ب سەرکەفتی هاتە نووکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "پاشەکەوتکرنا بەرنامەی نەسەرکەفت"
        }
    }
  }

  fun toggleAdminEpgStatus(program: TvProgram) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result = appContentRepository.toggleEpgStatus(program)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value =
            if (program.status == "published") "بەرنامە هاتە ڤەشارتن" else "بەرنامە هاتە بەلاڤکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "گوهۆڕینا باری نەسەرکەفت"
        }
    }
  }

  fun deleteAdminEpgProgram(programId: String) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result = appContentRepository.deleteEpgProgram(programId)
      isMutatingAdmin.value = false
      result
        .onSuccess {
          feedbackMessage.value = "بەرنامە هاتە ژێبرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "ژێبرنا بەرنامەی نەسەرکەفت"
        }
    }
  }

  suspend fun fetchM3uPreviewFromUrl(url: String): Result<List<M3uParsedChannel>> =
    M3uPlaylistParser.fetchFromUrl(okHttpClient, url)

  fun importAdminM3uChannels(
    entries: List<M3uParsedChannel>,
    category: ChannelCategory,
    customPackageId: String?,
  ) {
    if (!isAdmin || isMutatingAdmin.value) return
    isMutatingAdmin.value = true
    viewModelScope.launch {
      val result =
        channelRepository.batchAddChannels(
          entries = entries,
          category = category,
          customPackageId = customPackageId,
        )
      isMutatingAdmin.value = false
      result
        .onSuccess { count ->
          feedbackMessage.value = "$count کەناڵ ب سەرکەفتی هاتنە زێدەکرن"
        }
        .onFailure { error ->
          feedbackMessage.value = error.localizedMessage ?: "ئینانا M3U نەسەرکەفت"
        }
    }
  }

  fun checkStreamsHealth() {
    if (isCheckingAll.value) return
    val channels =
      if (isAdmin && uiState.value.adminAllChannels.isNotEmpty()) {
        uiState.value.adminAllChannels
      } else {
        uiState.value.allChannels
      }
    if (channels.isEmpty()) return
    isCheckingAll.value = true
    viewModelScope.launch {
      try {
        healthMap.update { current ->
          current + channels.associate { it.id to StreamHealth.CHECKING }
        }
        val semaphore = Semaphore(6)
        coroutineScope {
          channels.map { channel ->
            launch(Dispatchers.IO) {
              val ok = semaphore.withPermit { pingHlsStream(channel.streamUrl) }
              healthMap.update { map ->
                map + (channel.id to if (ok) StreamHealth.ONLINE else StreamHealth.OFFLINE)
              }
            }
          }.joinAll()
        }
        val latest = healthMap.value
        val onlineCount = channels.count { latest[it.id] == StreamHealth.ONLINE }
        val offlineCount = channels.count { latest[it.id] == StreamHealth.OFFLINE }
        feedbackMessage.value =
          "پشکنین تەمام بوو • کاردکەت: $onlineCount • خەرابە: $offlineCount"
      } finally {
        isCheckingAll.value = false
      }
    }
  }

  private fun pingHlsStream(url: String): Boolean {
    return runCatching {
      val req =
        Request.Builder()
          .url(url)
          .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
          .header("Range", "bytes=0-65535")
          .get()
          .build()
      okHttpClient.newCall(req).execute().use { resp ->
        if (!resp.isSuccessful) return@use false
        val body = resp.body ?: return@use false
        val source = body.source()
        val buffer = Buffer()
        var totalRead = 0L
        val maxPrefixBytes = 64L * 1024L
        while (totalRead < maxPrefixBytes) {
          val read = source.read(buffer, maxPrefixBytes - totalRead)
          if (read == -1L) break
          totalRead += read
        }
        if (totalRead <= 0L) return@use false

        val prefix = buffer.readUtf8()
        val contentType = resp.header("Content-Type").orEmpty().lowercase()
        val isHlsManifest =
          prefix.contains("#EXTM3U") ||
            url.substringBefore('?').endsWith(".m3u8", ignoreCase = true) ||
            contentType.contains("mpegurl")

        if (!isHlsManifest) {
          return@use true
        }
        if (!prefix.contains("#EXTM3U")) return@use false

        val firstRef =
          prefix.lineSequence().map { it.trim() }.firstOrNull { it.isNotEmpty() && !it.startsWith("#") }
            ?: return@use false
        val resolvedUrl = resp.request.url.resolve(firstRef)?.toString() ?: return@use true
        val childReq =
          Request.Builder()
            .url(resolvedUrl)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
            .header("Range", "bytes=0-1023")
            .head()
            .build()
        okHttpClient.newCall(childReq).execute().use { childResp ->
          if (childResp.isSuccessful) return@use true
          if (childResp.code == 405 || childResp.code == 501) {
            val fallbackGet =
              Request.Builder()
                .url(resolvedUrl)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
                .header("Range", "bytes=0-1023")
                .get()
                .build()
            okHttpClient.newCall(fallbackGet).execute().use { getResp -> getResp.isSuccessful }
          } else {
            false
          }
        }
      }
    }.getOrDefault(false)
  }

  companion object {
    @Volatile private var hasHandledTelegramPromptInSession: Boolean = false

    fun factory(
      context: Context,
      currentUserId: String,
      isAdmin: Boolean,
    ): ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val appContext = context.applicationContext
        val db = FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
        TvViewModel(
          channelRepository = ChannelRepository(db),
          customPackageRepository = CustomPackageRepository(db),
          vodRepository = VodRepository(db),
          appContentRepository = AppContentRepository(db),
          matchRepository = MatchRepository(db),
          preferencesRepository = TvPreferencesRepository(appContext),
          currentUserId = currentUserId,
          isAdmin = isAdmin,
          isTvMode = TvDeviceUtils.isTvDevice(appContext),
        )
      }
    }
  }
}
