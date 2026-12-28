package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.AdminVodAutoFillResult
import com.example.data.ChannelCatalog
import com.example.data.ChannelFirestorePayloads
import com.example.data.M3uParsedChannel
import com.example.data.VodFirestorePayloads
import kotlinx.coroutines.launch
import com.example.model.AppHomeConfig
import com.example.model.AppIconsConfig
import com.example.model.AppLanguage
import com.example.model.AppNotificationConfig
import com.example.model.AppUpdateConfig
import com.example.model.ChannelCategory
import com.example.model.ChannelCategoryOrder
import com.example.model.CustomChannelPackage
import com.example.model.localizedLabel
import com.example.model.DefaultPromoCatalog
import com.example.model.MatchFixture
import com.example.model.MatchStatus
import com.example.model.PromoSlide
import com.example.model.SocialAccountsConfig
import com.example.model.StreamServerOption
import com.example.model.TvChannel
import com.example.model.TvProgram
import com.example.model.VodItem
import com.example.model.VodType
import com.example.model.localizedLabel
import com.example.model.normalizeHttpUrlInput
import com.example.model.toResolvedList
import com.example.ui.CloudChannelsState
import com.example.ui.CloudVodState
import com.example.ui.StreamHealth
import com.example.ui.TvUiState
import com.example.ui.components.ChannelEmblem
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanSport
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class AdminSection(val labelKu: String, val icon: ImageVector) {
  CHANNELS("کەناڵ", Icons.Filled.LiveTv),
  PACKAGES("پاکێج", Icons.Filled.Layers),
  VOD("فلم", Icons.Filled.Movie),
  TV_SHOWS("بەرنامەیێن تیڤی", Icons.Filled.Tv),
  MATCHES("یاری", Icons.Filled.SportsSoccer),
  EPG("خشتە", Icons.Filled.Schedule),
  SLIDES("سلایدەر", Icons.Filled.ViewCarousel),
  ICONS("ئایکۆن", Icons.Filled.Palette),
  SOCIAL_ACCOUNTS("ئەکاونت", Icons.Filled.AlternateEmail),
  NOTIFICATIONS("ئاگاداری", Icons.Filled.NotificationsActive),
  UPDATE_APP("نویکرن", Icons.Filled.SystemUpdate),
  SETTINGS("ڕێکخستن", Icons.Filled.Settings),
}

private enum class AdminChannelFilter(val labelKu: String) {
  ALL("هەمی"),
  MODIFIED_OR_CUSTOM("نوو و دەستکاریکری"),
  BUILT_IN("بنەڕەت"),
  HEALTH_ONLINE("کاردکەت"),
  HEALTH_OFFLINE("خەرابە"),
  TURKISH("تورکی"),
  UHD_4K("4K UHD"),
  OSN("OSN"),
  BEIN_SPORTS("beIN Sports"),
  ALWAN_SPORT("Alwan Sport"),
  SOLO_SPORT("Solo Sport"),
  KURD_SPORT("Kurd Sport"),
  KURD_MOVIES("Kurd Movies"),
  BEIN_ENTERTAINMENT("beIN Entertainment"),
  MBC("MBC"),
  MOVIE("Movie"),
  QURAN("قورئان"),
  KIDS("زارۆکان"),
}

@Composable
fun AdminPanelScreen(
  uiState: TvUiState,
  adminEmail: String,
  bottomPadding: Dp,
  onPlayChannel: (TvChannel) -> Unit,
  onSaveChannel: (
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
  onToggleStatus: (TvChannel) -> Unit,
  onDeleteChannel: (String) -> Unit,
  onSaveCustomPackage: (
    editingPackageId: String?,
    nameKu: String,
    nameEn: String,
    logoUrl: String?,
    accentColorHex: Long,
    sortOrder: Int,
    status: String,
  ) -> Unit,
  onToggleCustomPackageStatus: (CustomChannelPackage) -> Unit,
  onDeleteCustomPackage: (String) -> Unit,
  onAssignChannelToPackage: (TvChannel, String, Boolean) -> Unit,
  onPlayVod: (VodItem) -> Unit,
  onSaveVodItem: (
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
  onToggleVodStatus: (VodItem) -> Unit,
  onDeleteVodItem: (String) -> Unit,
  onSaveSlide: (
    editingSlideId: String?,
    titleKu: String,
    subtitleKu: String,
    imageUrl: String,
    categoryTag: String,
    targetChannelId: String,
    sortOrder: Int,
    status: String,
  ) -> Unit,
  onToggleSlideStatus: (PromoSlide) -> Unit,
  onDeleteSlide: (String) -> Unit,
  onSaveHomeConfig: (AppHomeConfig) -> Unit,
  onSaveAppUpdateConfig: (AppUpdateConfig) -> Unit,
  onPreviewAppUpdate: (AppUpdateConfig) -> Unit,
  onSendBroadcastNotification: (title: String, message: String) -> Unit,
  onClearBroadcastNotification: () -> Unit,
  onPreviewBroadcastNotification: (AppNotificationConfig) -> Unit,
  onSaveSocialAccountsConfig: (SocialAccountsConfig) -> Unit,
  onSaveAppIconsConfig: (AppIconsConfig) -> Unit,
  onSaveMatch: (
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
  onToggleMatchStatus: (MatchFixture) -> Unit,
  onDeleteMatch: (String) -> Unit,
  onCheckHealth: () -> Unit = {},
  onFetchM3uUrl: suspend (String) -> Result<List<M3uParsedChannel>> = {
    Result.failure(UnsupportedOperationException())
  },
  onImportM3uChannels: (List<M3uParsedChannel>, ChannelCategory, String?) -> Unit = { _, _, _ -> },
  onSaveEpgProgram: (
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
  onToggleEpgStatus: (TvProgram) -> Unit = {},
  onDeleteEpgProgram: (String) -> Unit = {},
  onAutoFillVodMetadata: suspend (String, VodType) -> AdminVodAutoFillResult? = { _, _ -> null },
) {
  // Defense-in-depth guard: never render Admin UI for non-admins
  if (!uiState.isAdmin) return

  var activeSection by remember { mutableStateOf(AdminSection.CHANNELS) }
  var channelFilter by remember { mutableStateOf(AdminChannelFilter.ALL) }
  var adminSearchQuery by remember { mutableStateOf("") }

  var showChannelEditor by remember { mutableStateOf(false) }
  var editingChannel by remember { mutableStateOf<TvChannel?>(null) }
  var channelPendingDelete by remember { mutableStateOf<TvChannel?>(null) }
  var showM3uImportDialog by remember { mutableStateOf(false) }

  var showEpgEditor by remember { mutableStateOf(false) }
  var editingEpg by remember { mutableStateOf<TvProgram?>(null) }
  var epgPendingDelete by remember { mutableStateOf<TvProgram?>(null) }
  var selectedEpgChannelId by remember { mutableStateOf<String?>(null) }

  var showVodEditor by remember { mutableStateOf(false) }
  var editingVod by remember { mutableStateOf<VodItem?>(null) }
  var defaultVodTypeForNew by remember { mutableStateOf(VodType.MOVIE) }
  var vodPendingDelete by remember { mutableStateOf<VodItem?>(null) }

  var showSlideEditor by remember { mutableStateOf(false) }
  var editingSlide by remember { mutableStateOf<PromoSlide?>(null) }
  var slidePendingDelete by remember { mutableStateOf<PromoSlide?>(null) }

  var showMatchEditor by remember { mutableStateOf(false) }
  var editingMatch by remember { mutableStateOf<MatchFixture?>(null) }
  var matchPendingDelete by remember { mutableStateOf<MatchFixture?>(null) }

  var showPackageEditor by remember { mutableStateOf(false) }
  var editingPackage by remember { mutableStateOf<CustomChannelPackage?>(null) }
  var packagePendingDelete by remember { mutableStateOf<CustomChannelPackage?>(null) }
  var managingChannelsPackageId by remember { mutableStateOf<String?>(null) }

  val allEditableChannels = uiState.adminAllChannels
  val builtInChannelIds = remember { ChannelCatalog.defaultChannels.mapTo(HashSet()) { it.id } }
  val cloudChannelIds = uiState.adminCloudChannelIds
  val adminCustomPackages = uiState.adminAllCustomPackages
  val adminBuiltInPackages = uiState.adminEditableBuiltInPackages
  val builtInOverrideIds = uiState.adminBuiltInPackageOverrideIds
  val allEditablePackages =
    remember(adminCustomPackages, adminBuiltInPackages) {
      adminCustomPackages + adminBuiltInPackages
    }
  val cloudVodItems = uiState.adminCloudVodItems
  val allSlides = uiState.adminAllSlides
  val cloudSlideIds = uiState.adminCloudSlideIds
  val adminMatches = uiState.adminAllMatches
  val adminEpgPrograms = uiState.adminAllEpgPrograms
  val existingChannelUrls =
    remember(allEditableChannels) {
      allEditableChannels.map { it.streamUrl.trim().trimEnd('/').lowercase() }.toSet()
    }
  val channelNameById =
    remember(allEditableChannels) {
      allEditableChannels.associate { it.id to it.nameKu }
    }

  val packageChannelCounts =
    remember(allEditableChannels, allEditablePackages) {
      allEditablePackages.associate { pkg ->
        pkg.id to allEditableChannels.count { ch -> ch.belongsToPackage(pkg.id) }
      }
    }
  val filteredCustomPackages =
    remember(adminCustomPackages, adminSearchQuery) {
      val q = adminSearchQuery.trim().lowercase()
      if (q.isEmpty()) adminCustomPackages
      else adminCustomPackages.filter {
        it.nameKu.lowercase().contains(q) || it.nameEn.lowercase().contains(q)
      }
    }
  val filteredBuiltInPackages =
    remember(adminBuiltInPackages, adminSearchQuery) {
      val q = adminSearchQuery.trim().lowercase()
      if (q.isEmpty()) adminBuiltInPackages
      else adminBuiltInPackages.filter {
        it.nameKu.lowercase().contains(q) || it.nameEn.lowercase().contains(q)
      }
    }

  val filteredAdminChannels =
    remember(allEditableChannels, channelFilter, adminSearchQuery, cloudChannelIds, builtInChannelIds, uiState.healthMap) {
      val q = adminSearchQuery.trim().lowercase()
      allEditableChannels.filter { ch ->
        val matchesFilter =
          when (channelFilter) {
            AdminChannelFilter.ALL -> true
            AdminChannelFilter.MODIFIED_OR_CUSTOM -> ch.id in cloudChannelIds || ch.id !in builtInChannelIds
            AdminChannelFilter.BUILT_IN -> ch.id in builtInChannelIds
            AdminChannelFilter.HEALTH_ONLINE -> uiState.healthMap[ch.id] == StreamHealth.ONLINE
            AdminChannelFilter.HEALTH_OFFLINE -> uiState.healthMap[ch.id] == StreamHealth.OFFLINE
            AdminChannelFilter.BEIN_SPORTS -> ch.category == ChannelCategory.BEIN_SPORTS
            AdminChannelFilter.ALWAN_SPORT -> ch.category == ChannelCategory.ALWAN_SPORT
            AdminChannelFilter.SOLO_SPORT -> ch.category == ChannelCategory.SOLO_SPORT
            AdminChannelFilter.KURD_SPORT -> ch.category == ChannelCategory.KURD_SPORT
            AdminChannelFilter.KURD_MOVIES -> ch.category == ChannelCategory.KURD_MOVIES
            AdminChannelFilter.BEIN_ENTERTAINMENT -> ch.category == ChannelCategory.BEIN_ENTERTAINMENT
            AdminChannelFilter.MBC -> ch.category == ChannelCategory.MBC
            AdminChannelFilter.MOVIE -> ch.category == ChannelCategory.MOVIE
            AdminChannelFilter.QURAN -> ch.category == ChannelCategory.QURAN
            AdminChannelFilter.KIDS -> ch.category == ChannelCategory.KIDS
            AdminChannelFilter.TURKISH -> ch.category == ChannelCategory.TURKISH
            AdminChannelFilter.UHD_4K -> ch.category == ChannelCategory.UHD_4K
            AdminChannelFilter.OSN -> ch.category == ChannelCategory.OSN
          }
        val matchesQuery =
          q.isEmpty() ||
            ch.name.lowercase().contains(q) ||
            ch.nameKu.lowercase().contains(q)
        matchesFilter && matchesQuery
      }
    }

  val filteredAdminEpgPrograms =
    remember(adminEpgPrograms, selectedEpgChannelId, adminSearchQuery) {
      val q = adminSearchQuery.trim().lowercase()
      adminEpgPrograms.filter { program ->
        val matchesCh = selectedEpgChannelId == null || program.channelId == selectedEpgChannelId
        val matchesQuery =
          q.isEmpty() ||
            program.titleKu.lowercase().contains(q) ||
            program.titleEn.lowercase().contains(q) ||
            program.category.lowercase().contains(q)
        matchesCh && matchesQuery
      }
    }

  val movieVodItems = remember(cloudVodItems) { cloudVodItems.filter { it.mediaType == VodType.MOVIE } }
  val tvShowVodItems = remember(cloudVodItems) { cloudVodItems.filter { it.mediaType == VodType.SERIES } }

  val filteredAdminMovies =
    remember(movieVodItems, adminSearchQuery) {
      val q = adminSearchQuery.trim().lowercase()
      if (q.isEmpty()) movieVodItems
      else movieVodItems.filter {
        it.title.lowercase().contains(q) || it.titleKu.lowercase().contains(q) || it.genre.lowercase().contains(q)
      }
    }

  val filteredAdminTvShows =
    remember(tvShowVodItems, adminSearchQuery) {
      val q = adminSearchQuery.trim().lowercase()
      if (q.isEmpty()) tvShowVodItems
      else tvShowVodItems.filter {
        it.title.lowercase().contains(q) || it.titleKu.lowercase().contains(q) || it.genre.lowercase().contains(q)
      }
    }

  val socialCount = remember(uiState.socialAccounts) { uiState.socialAccounts.toResolvedList().size }

  val totalCount =
    when (activeSection) {
      AdminSection.CHANNELS -> allEditableChannels.size
      AdminSection.PACKAGES -> allEditablePackages.size
      AdminSection.VOD -> movieVodItems.size
      AdminSection.TV_SHOWS -> tvShowVodItems.size
      AdminSection.MATCHES -> adminMatches.size
      AdminSection.EPG -> adminEpgPrograms.size
      AdminSection.SLIDES -> allSlides.size
      AdminSection.ICONS ->
        com.example.model.AppIconSlot.entries.count { it != com.example.model.AppIconSlot.NAV_LIBRARY }
      AdminSection.SOCIAL_ACCOUNTS -> 8
      AdminSection.NOTIFICATIONS -> 1
      AdminSection.UPDATE_APP -> 1
      AdminSection.SETTINGS -> 8
    }
  val publishedCount =
    when (activeSection) {
      AdminSection.CHANNELS -> allEditableChannels.count { it.status == "published" }
      AdminSection.PACKAGES -> allEditablePackages.count { it.status == "published" }
      AdminSection.VOD -> movieVodItems.count { it.status == "published" }
      AdminSection.TV_SHOWS -> tvShowVodItems.count { it.status == "published" }
      AdminSection.MATCHES -> adminMatches.count { it.publishStatus == "published" }
      AdminSection.EPG -> adminEpgPrograms.count { it.status == "published" }
      AdminSection.SLIDES -> allSlides.count { it.status == "published" }
      AdminSection.ICONS -> uiState.appIcons.customizedCount()
      AdminSection.SOCIAL_ACCOUNTS -> socialCount
      AdminSection.NOTIFICATIONS -> if (uiState.appNotificationConfig.enabled) 1 else 0
      AdminSection.UPDATE_APP -> if (uiState.appUpdateConfig.enabled) 1 else 0
      AdminSection.SETTINGS ->
        listOf(
          uiState.appHomeConfig.showFeaturedSlides,
          uiState.appHomeConfig.showSpotlight,
          uiState.appHomeConfig.showCategoryBento,
          uiState.appHomeConfig.showMoviesSection,
          uiState.appHomeConfig.showKurdishSection,
          uiState.appHomeConfig.showInternationalSection,
          uiState.appHomeConfig.showSportsSection,
          uiState.appHomeConfig.showLocalSection,
        ).count { it }
    }
  val hiddenCount = (totalCount - publishedCount).coerceAtLeast(0)

  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier.fillMaxSize().testTag("admin_panel_screen"),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MidnightCard,
        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .background(
                Brush.linearGradient(
                  colors = listOf(Color(0xFF33230C), MidnightCard, Color(0xFF1A1026))
                )
              )
              .padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = AmberGold.copy(alpha = 0.18f),
              modifier = Modifier.size(42.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.AdminPanelSettings,
                  contentDescription = "Admin Panel",
                  tint = AmberGold,
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "پانێلێ ڕێڤەبەری • Admin Panel",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
              )
              Text(
                text = "دەستکاریا هەمی بەشان • v${BuildConfig.VERSION_NAME} ($adminEmail)",
                style = MaterialTheme.typography.bodyMedium,
                color = AmberGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          // 5-section selector
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(AdminSection.entries) { section ->
              val selected = activeSection == section
              val badgeCount =
                when (section) {
                  AdminSection.CHANNELS -> "${allEditableChannels.size}"
                  AdminSection.PACKAGES -> "${allEditablePackages.size}"
                  AdminSection.VOD -> "${movieVodItems.size}"
                  AdminSection.TV_SHOWS -> "${tvShowVodItems.size}"
                  AdminSection.MATCHES -> "${adminMatches.size}"
                  AdminSection.EPG -> "${adminEpgPrograms.size}"
                  AdminSection.SLIDES -> "${allSlides.size}"
                  AdminSection.ICONS -> uiState.appIcons.customizedCount().takeIf { it > 0 }?.toString()
                  AdminSection.SOCIAL_ACCOUNTS -> if (socialCount > 0) "$socialCount" else null
                  AdminSection.NOTIFICATIONS -> if (uiState.appNotificationConfig.enabled) "چالاک" else null
                  AdminSection.UPDATE_APP -> if (uiState.appUpdateConfig.enabled) "v${uiState.appUpdateConfig.latestVersionName}" else null
                  AdminSection.SETTINGS -> null
                }
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (selected) ElectricCrimson else MidnightSurface,
                border = BorderStroke(1.dp, if (selected) ElectricCrimson else GlassStroke),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                      activeSection = section
                      adminSearchQuery = ""
                    }
                    .testTag("admin_mode_${section.name.lowercase()}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = section.icon,
                    contentDescription = section.labelKu,
                    tint = if (selected) TextPrimary else TextSecondary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = if (badgeCount != null) "${section.labelKu} ($badgeCount)" else section.labelKu,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) TextPrimary else TextSecondary,
                    maxLines = 1,
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AdminStatChip(
              label = "کۆم",
              value = "$totalCount",
              accent = CyanSport,
              modifier = Modifier.weight(1f),
            )
            AdminStatChip(
              label = "دیار / بەلاڤکری",
              value = "$publishedCount",
              accent = EmeraldLive,
              modifier = Modifier.weight(1f),
            )
            AdminStatChip(
              label = "ڤەشارتی",
              value = "$hiddenCount",
              accent = AmberGold,
              modifier = Modifier.weight(1f),
            )
          }

          val onlineStreams =
            remember(allEditableChannels, uiState.healthMap) {
              allEditableChannels.count { uiState.healthMap[it.id] == StreamHealth.ONLINE }
            }
          val offlineStreams =
            remember(allEditableChannels, uiState.healthMap) {
              allEditableChannels.count { uiState.healthMap[it.id] == StreamHealth.OFFLINE }
            }
          val uncheckedStreams = (allEditableChannels.size - onlineStreams - offlineStreams).coerceAtLeast(0)
          val epgCoveredChannels =
            remember(adminEpgPrograms) {
              adminEpgPrograms.map { it.channelId }.distinct().size
            }
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MidnightSurface,
            border = BorderStroke(1.dp, GlassStroke),
            modifier = Modifier.fillMaxWidth().testTag("admin_catalog_analytics_card"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "ئانالیتیکسا کەتەلۆگێ • Catalog Analytics",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = TextPrimary,
                )
                Text(
                  text = "${allEditableChannels.size} كەناڵ • ${movieVodItems.size} فلم • ${tvShowVodItems.size} زنجیرە",
                  style = MaterialTheme.typography.labelSmall,
                  color = CyanSport,
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "سەرهێڵ: $onlineStreams",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = EmeraldLive,
                )
                Text(
                  text = "خەراب: $offlineStreams",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = ElectricCrimson,
                )
                Text(
                  text = "نەپشکنینی: $uncheckedStreams",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextSecondary,
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                  text = "EPG: $epgCoveredChannels/${allEditableChannels.size}",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = AmberGold,
                )
              }
              val totalCh = allEditableChannels.size.coerceAtLeast(1)
              Row(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MidnightCardElevated),
              ) {
                if (onlineStreams > 0) {
                  Box(
                    modifier =
                      Modifier
                        .weight(onlineStreams.toFloat() / totalCh)
                        .height(6.dp)
                        .background(EmeraldLive),
                  )
                }
                if (offlineStreams > 0) {
                  Box(
                    modifier =
                      Modifier
                        .weight(offlineStreams.toFloat() / totalCh)
                        .height(6.dp)
                        .background(ElectricCrimson),
                  )
                }
                if (uncheckedStreams > 0) {
                  Box(
                    modifier =
                      Modifier
                        .weight(uncheckedStreams.toFloat() / totalCh)
                        .height(6.dp)
                        .background(Color.White.copy(alpha = 0.16f)),
                  )
                }
              }
            }
          }

          when (activeSection) {
            AdminSection.CHANNELS -> {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                  onClick = {
                    editingChannel = null
                    showChannelEditor = true
                  },
                  enabled = !uiState.isMutatingAdmin,
                  shape = RoundedCornerShape(16.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
                  modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_channel_button"),
                ) {
                  if (uiState.isMutatingAdmin) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(20.dp),
                      strokeWidth = 2.dp,
                      color = TextPrimary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                  } else {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = TextPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                  }
                  Text(
                    text = "زیادکرنا کەناڵێ نوو بۆ هەمی بکارهێنەران",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                    color = TextPrimary,
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedButton(
                    onClick = onCheckHealth,
                    enabled = !uiState.isCheckingAll && allEditableChannels.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.65f)),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("admin_check_streams_button"),
                  ) {
                    if (uiState.isCheckingAll) {
                      CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = EmeraldLive,
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "پشکنین...",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldLive,
                        maxLines = 1,
                      )
                    } else {
                      Icon(
                        imageVector = Icons.Filled.NetworkCheck,
                        contentDescription = null,
                        tint = EmeraldLive,
                        modifier = Modifier.size(18.dp),
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "پشکنینا کەناڵان",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldLive,
                        maxLines = 1,
                      )
                    }
                  }
                  OutlinedButton(
                    onClick = { showM3uImportDialog = true },
                    enabled = !uiState.isMutatingAdmin,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.65f)),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("admin_open_m3u_import_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.PlaylistAdd,
                      contentDescription = null,
                      tint = CyanSport,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "ئینانا M3U",
                      style = MaterialTheme.typography.labelMedium,
                      color = CyanSport,
                      maxLines = 1,
                    )
                  }
                }
              }
            }
            AdminSection.PACKAGES -> {
              Button(
                onClick = {
                  editingPackage = null
                  showPackageEditor = true
                },
                enabled = !uiState.isMutatingAdmin,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_package_button"),
              ) {
                if (uiState.isMutatingAdmin) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = TextPrimary,
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                } else {
                  Icon(Icons.Filled.Add, contentDescription = null, tint = TextPrimary)
                  Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                  text = "زیادکرنا پاکێجێ نوو بۆ بەرنامەی",
                  style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                  color = TextPrimary,
                )
              }
            }
            AdminSection.VOD -> {
              Button(
                onClick = {
                  editingVod = null
                  defaultVodTypeForNew = VodType.MOVIE
                  showVodEditor = true
                },
                enabled = !uiState.isMutatingAdmin,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_vod_button"),
              ) {
                if (uiState.isMutatingAdmin) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = TextPrimary,
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                } else {
                  Icon(Icons.Filled.Add, contentDescription = null, tint = TextPrimary)
                  Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                  text = "زیادکرنا فلمێ نوو",
                  style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                  color = TextPrimary,
                )
              }
            }
            AdminSection.TV_SHOWS -> {
              Button(
                onClick = {
                  editingVod = null
                  defaultVodTypeForNew = VodType.SERIES
                  showVodEditor = true
                },
                enabled = !uiState.isMutatingAdmin,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_tv_show_button"),
              ) {
                if (uiState.isMutatingAdmin) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = TextPrimary,
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                } else {
                  Icon(Icons.Filled.Add, contentDescription = null, tint = TextPrimary)
                  Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                  text = "زیادکرنا بەرنامەیێ تەلەفزیۆنی یێ نوو",
                  style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                  color = TextPrimary,
                )
              }
            }
            AdminSection.MATCHES -> {
              Button(
                onClick = {
                  editingMatch = null
                  showMatchEditor = true
                },
                enabled = !uiState.isMutatingAdmin,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_match_button"),
              ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = TextPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "زیادکرنا یاریا نوو بۆ جەدوەلی",
                  style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                  color = TextPrimary,
                )
              }
            }
            AdminSection.EPG -> {
              Button(
                onClick = {
                  editingEpg = null
                  if (selectedEpgChannelId == null) {
                    selectedEpgChannelId = allEditableChannels.firstOrNull()?.id
                  }
                  showEpgEditor = true
                },
                enabled = !uiState.isMutatingAdmin && allEditableChannels.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_epg_button"),
              ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = TextPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "زیادکرنا بەرنامەیێ نوو بۆ خشتەی (EPG)",
                  style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                  color = TextPrimary,
                )
              }
            }
            AdminSection.SLIDES -> {
              Button(
                onClick = {
                  editingSlide = null
                  showSlideEditor = true
                },
                enabled = !uiState.isMutatingAdmin,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_slide_button"),
              ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = TextPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "زیادکرنا سلایدێ نوو بۆ سەرەکی",
                  style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                  color = TextPrimary,
                )
              }
            }
            AdminSection.ICONS, AdminSection.SOCIAL_ACCOUNTS, AdminSection.NOTIFICATIONS, AdminSection.UPDATE_APP, AdminSection.SETTINGS -> Unit
          }
        }
      }
    }

    when (activeSection) {
      AdminSection.CHANNELS -> {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = adminSearchQuery,
              onValueChange = { adminSearchQuery = it },
              placeholder = { Text("لێگەریان د ناڤ کەناڵان دا...", color = TextMuted) },
              leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricCrimson) },
              trailingIcon = {
                if (adminSearchQuery.isNotEmpty()) {
                  IconButton(onClick = { adminSearchQuery = "" }) {
                    Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextSecondary)
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              colors = adminFieldColors(),
              modifier = Modifier.fillMaxWidth().testTag("admin_channel_search"),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(AdminChannelFilter.entries) { filter ->
                val selected = channelFilter == filter
                Surface(
                  shape = RoundedCornerShape(50.dp),
                  color = if (selected) ElectricCrimson else MidnightCard,
                  border = BorderStroke(1.dp, if (selected) ElectricCrimson else GlassStroke),
                  modifier =
                    Modifier.height(48.dp)
                      .clip(RoundedCornerShape(50.dp))
                      .clickable { channelFilter = filter },
                ) {
                  Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                    val filterLabel =
                      when (filter) {
                        AdminChannelFilter.TURKISH -> ChannelCategory.TURKISH.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        AdminChannelFilter.UHD_4K -> ChannelCategory.UHD_4K.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        AdminChannelFilter.OSN -> ChannelCategory.OSN.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        AdminChannelFilter.BEIN_SPORTS -> ChannelCategory.BEIN_SPORTS.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        AdminChannelFilter.ALWAN_SPORT -> ChannelCategory.ALWAN_SPORT.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        AdminChannelFilter.SOLO_SPORT -> ChannelCategory.SOLO_SPORT.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        AdminChannelFilter.KURD_SPORT -> ChannelCategory.KURD_SPORT.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        AdminChannelFilter.KURD_MOVIES -> ChannelCategory.KURD_MOVIES.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        AdminChannelFilter.BEIN_ENTERTAINMENT -> ChannelCategory.BEIN_ENTERTAINMENT.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        AdminChannelFilter.MBC -> ChannelCategory.MBC.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        AdminChannelFilter.MOVIE -> ChannelCategory.MOVIE.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        AdminChannelFilter.QURAN -> ChannelCategory.QURAN.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        AdminChannelFilter.KIDS -> ChannelCategory.KIDS.localizedLabel(AppLanguage.BADINI, uiState.builtInPackageOverrides)
                        else -> filter.labelKu
                      }
                    Text(
                      text = filterLabel,
                      style = MaterialTheme.typography.labelMedium,
                      color = if (selected) TextPrimary else TextSecondary,
                    )
                  }
                }
              }
            }
          }
        }

        if (uiState.healthMap.isNotEmpty()) {
          item {
            val onlineTotal = allEditableChannels.count { uiState.healthMap[it.id] == StreamHealth.ONLINE }
            val offlineTotal = allEditableChannels.count { uiState.healthMap[it.id] == StreamHealth.OFFLINE }
            val checkingTotal = allEditableChannels.count { uiState.healthMap[it.id] == StreamHealth.CHECKING }
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MidnightCard,
              border = BorderStroke(1.dp, GlassStroke),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "کاردکەت: $onlineTotal",
                  style = MaterialTheme.typography.labelLarge,
                  color = EmeraldLive,
                )
                Text(
                  text = "خەرابە: $offlineTotal",
                  style = MaterialTheme.typography.labelLarge,
                  color = ElectricCrimson,
                )
                if (checkingTotal > 0) {
                  Text(
                    text = "پشکنین: $checkingTotal",
                    style = MaterialTheme.typography.labelMedium,
                    color = AmberGold,
                  )
                }
              }
            }
          }
        }

        val cloudState = uiState.cloudState
        if (cloudState is CloudChannelsState.Error) {
          item { AdminErrorCard(cloudState.message) }
        }

        if (filteredAdminChannels.isEmpty()) {
          item {
            AdminEmptyCard(
              icon = Icons.Filled.LiveTv,
              title = "چ کەناڵ نەهاتنە دیتن",
              subtitle = "پشکنینا لێگەریانێ یان فلتەرێ بکە یان کەناڵەکێ نوو زێدە بکە.",
            )
          }
        } else {
          items(items = filteredAdminChannels, key = { it.id }) { channel ->
            val isBuiltIn = channel.id in builtInChannelIds
            val isInCloud = channel.id in cloudChannelIds
            AdminChannelRowCard(
              channel = channel,
              isBuiltIn = isBuiltIn,
              isInCloud = isInCloud,
              builtInPackageOverrides = uiState.builtInPackageOverrides,
              isMutating = uiState.isMutatingAdmin,
              healthStatus = uiState.healthMap[channel.id] ?: StreamHealth.UNKNOWN,
              onPlay = { onPlayChannel(channel) },
              onEdit = {
                editingChannel = channel
                showChannelEditor = true
              },
              onToggleStatus = { onToggleStatus(channel) },
              onRequestDelete = { channelPendingDelete = channel },
            )
          }
        }
      }

      AdminSection.PACKAGES -> {
        item {
          OutlinedTextField(
            value = adminSearchQuery,
            onValueChange = { adminSearchQuery = it },
            placeholder = { Text("لێگەریان د ناڤ هەمی پاکێجان دا...", color = TextMuted) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricCrimson) },
            trailingIcon = {
              if (adminSearchQuery.isNotEmpty()) {
                IconButton(onClick = { adminSearchQuery = "" }) {
                  Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextSecondary)
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_package_search"),
          )
        }

        if (filteredCustomPackages.isNotEmpty()) {
          item {
            Text(
              text = "پاکێجێن تایبەت (زێدەکری) • ${filteredCustomPackages.size}",
              style = MaterialTheme.typography.titleMedium,
              color = CyanSport,
              modifier = Modifier.padding(horizontal = 4.dp),
            )
          }
          items(items = filteredCustomPackages, key = { it.id }) { pkg ->
            AdminCustomPackageRowCard(
              pkg = pkg,
              channelCount = packageChannelCounts[pkg.id] ?: 0,
              isMutating = uiState.isMutatingAdmin,
              isBuiltIn = false,
              hasBuiltInOverride = false,
              onManageChannels = { managingChannelsPackageId = pkg.id },
              onToggleStatus = { onToggleCustomPackageStatus(pkg) },
              onEdit = {
                editingPackage = pkg
                showPackageEditor = true
              },
              onRequestDelete = { packagePendingDelete = pkg },
            )
          }
        }

        item {
          Text(
            text = "پاکێجێن بنەڕەت یێن بەرنامەی (هەمی دکارن بهێنە دەستکاریکرن) • ${filteredBuiltInPackages.size}",
            style = MaterialTheme.typography.titleMedium,
            color = AmberGold,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
          )
        }

        if (filteredBuiltInPackages.isEmpty() && filteredCustomPackages.isEmpty()) {
          item {
            AdminEmptyCard(
              icon = Icons.Filled.Layers,
              title = "چ پاکێج ب ڤێ لێگەریانێ نەهاتنە دیتن",
              subtitle = "ناڤەکێ دی بنڤیسە یان پاکێجەکێ نوو زێدە بکە.",
            )
          }
        } else {
          items(items = filteredBuiltInPackages, key = { it.id }) { pkg ->
            AdminCustomPackageRowCard(
              pkg = pkg,
              channelCount = packageChannelCounts[pkg.id] ?: 0,
              isMutating = uiState.isMutatingAdmin,
              isBuiltIn = true,
              hasBuiltInOverride = pkg.id in builtInOverrideIds,
              onManageChannels = { managingChannelsPackageId = pkg.id },
              onToggleStatus = { onToggleCustomPackageStatus(pkg) },
              onEdit = {
                editingPackage = pkg
                showPackageEditor = true
              },
              onRequestDelete = { packagePendingDelete = pkg },
            )
          }
        }
      }

      AdminSection.VOD, AdminSection.TV_SHOWS -> {
        val isTvShowsAdmin = activeSection == AdminSection.TV_SHOWS
        val activeList = if (isTvShowsAdmin) filteredAdminTvShows else filteredAdminMovies
        item {
          OutlinedTextField(
            value = adminSearchQuery,
            onValueChange = { adminSearchQuery = it },
            placeholder = {
              Text(
                if (isTvShowsAdmin) "لێگەریان د ناڤ بەرنامەیێن تەلەفزیۆنی دا..." else "لێگەریان د ناڤ فلمان دا...",
                color = TextMuted,
              )
            },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricCrimson) },
            trailingIcon = {
              if (adminSearchQuery.isNotEmpty()) {
                IconButton(onClick = { adminSearchQuery = "" }) {
                  Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextSecondary)
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_vod_search"),
          )
        }
        when (val vodState = uiState.vodState) {
          is CloudVodState.Loading -> {
            item {
              Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                contentAlignment = Alignment.Center,
              ) {
                CircularProgressIndicator(color = ElectricCrimson)
              }
            }
          }
          is CloudVodState.Error -> {
            item { AdminErrorCard(vodState.message) }
          }
          is CloudVodState.Success -> {
            if (activeList.isEmpty()) {
              item {
                AdminEmptyCard(
                  icon = if (isTvShowsAdmin) Icons.Filled.Tv else Icons.Filled.Theaters,
                  title =
                    if (isTvShowsAdmin) "هێشتا تە چ بەرنامەیێن تەلەفزیۆنی زێدە نەکرینە"
                    else "هێشتا تە چ فلم زێدە نەکرینە",
                  subtitle =
                    if (isTvShowsAdmin) {
                      "کلیک لسەر دوگمەیا سەری بکە دا بەرنامەیەکێ تەلەفزیۆنی یان زنجیرەیەکێ ب لینکێ MP4 یان HLS زێدە بکەی."
                    } else {
                      "کلیک لسەر دوگمەیا سەری بکە دا فلمەکێ نوو ب لینکێ MP4 یان HLS زێدە بکەی."
                    },
                )
              }
            } else {
              items(items = activeList, key = { it.id }) { vod ->
                AdminVodRowCard(
                  item = vod,
                  language = uiState.language,
                  isMutating = uiState.isMutatingAdmin,
                  onPlay = { onPlayVod(vod) },
                  onEdit = {
                    editingVod = vod
                    defaultVodTypeForNew = vod.mediaType
                    showVodEditor = true
                  },
                  onToggleStatus = { onToggleVodStatus(vod) },
                  onRequestDelete = { vodPendingDelete = vod },
                )
              }
            }
          }
        }
      }

      AdminSection.MATCHES -> {
        if (adminMatches.isEmpty()) {
          item {
            AdminEmptyCard(
              icon = Icons.Filled.SportsSoccer,
              title = "هێشتا تە چ یاری زێدە نەکرینە",
              subtitle = "یاریێن خولێن جیهانی ب شێوەیەکێ ئۆتۆماتیک دهێنە دەرخستن، یان تۆ دشێی یاریا خۆ ل ڤێرێ زێدە بکەی.",
            )
          }
        } else {
          items(items = adminMatches, key = { it.id }) { match ->
            AdminMatchRowCard(
              match = match,
              language = uiState.language,
              isMutating = uiState.isMutatingAdmin,
              onEdit = {
                editingMatch = match
                showMatchEditor = true
              },
              onToggleStatus = { onToggleMatchStatus(match) },
              onRequestDelete = { matchPendingDelete = match },
            )
          }
        }
      }

      AdminSection.EPG -> {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = adminSearchQuery,
              onValueChange = { adminSearchQuery = it },
              placeholder = { Text("لێگەریان د ناڤ خشتەیێ بەرنامان دا...", color = TextMuted) },
              leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricCrimson) },
              trailingIcon = {
                if (adminSearchQuery.isNotEmpty()) {
                  IconButton(onClick = { adminSearchQuery = "" }) {
                    Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextSecondary)
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              colors = adminFieldColors(),
              modifier = Modifier.fillMaxWidth().testTag("admin_epg_search"),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              item {
                val selected = selectedEpgChannelId == null
                Surface(
                  shape = RoundedCornerShape(50.dp),
                  color = if (selected) ElectricCrimson else MidnightCard,
                  border = BorderStroke(1.dp, if (selected) ElectricCrimson else GlassStroke),
                  modifier =
                    Modifier.height(48.dp)
                      .clip(RoundedCornerShape(50.dp))
                      .clickable { selectedEpgChannelId = null },
                ) {
                  Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                    Text(
                      text = "هەمی کەناڵ",
                      style = MaterialTheme.typography.labelMedium,
                      color = if (selected) TextPrimary else TextSecondary,
                    )
                  }
                }
              }
              items(items = allEditableChannels, key = { "epg_filter_${it.id}" }) { ch ->
                val selected = selectedEpgChannelId == ch.id
                Surface(
                  shape = RoundedCornerShape(50.dp),
                  color = if (selected) ElectricCrimson else MidnightCard,
                  border = BorderStroke(1.dp, if (selected) ElectricCrimson else GlassStroke),
                  modifier =
                    Modifier.height(48.dp)
                      .clip(RoundedCornerShape(50.dp))
                      .clickable { selectedEpgChannelId = ch.id },
                ) {
                  Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                    Text(
                      text = ch.nameKu,
                      style = MaterialTheme.typography.labelMedium,
                      color = if (selected) TextPrimary else TextSecondary,
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          }
        }

        if (filteredAdminEpgPrograms.isEmpty()) {
          item {
            AdminEmptyCard(
              icon = Icons.Filled.Schedule,
              title = "چ بەرنامە د خشتەی دا نینن",
              subtitle = "دوگمەیا «زیادکرنا بەرنامەیێ نوو» کلیک بکە دا خشتەیێ پەخشێ کەناڵان دروست بکەی.",
            )
          }
        } else {
          items(items = filteredAdminEpgPrograms, key = { it.id }) { program ->
            AdminEpgRowCard(
              program = program,
              channelName = channelNameById[program.channelId] ?: program.channelId,
              isMutating = uiState.isMutatingAdmin,
              onEdit = {
                editingEpg = program
                showEpgEditor = true
              },
              onToggleStatus = { onToggleEpgStatus(program) },
              onRequestDelete = { epgPendingDelete = program },
            )
          }
        }
      }

      AdminSection.SLIDES -> {
        items(items = allSlides, key = { it.id }) { slide ->
          val targetChannelName =
            allEditableChannels.firstOrNull { it.id == slide.targetChannelId }?.nameKu
              ?: slide.targetChannelId
          AdminSlideRowCard(
            slide = slide,
            isInCloud = slide.id in cloudSlideIds,
            isMutating = uiState.isMutatingAdmin,
            targetChannelName = targetChannelName,
            onEdit = {
              editingSlide = slide
              showSlideEditor = true
            },
            onToggleStatus = { onToggleSlideStatus(slide) },
            onRequestDeleteOrReset = { slidePendingDelete = slide },
          )
        }
      }

      AdminSection.ICONS -> {
        item {
          AdminIconsEditorSection(
            currentConfig = uiState.appIcons,
            allChannels = allEditableChannels,
            builtInPackageOverrides = uiState.builtInPackageOverrides,
            isMutating = uiState.isMutatingAdmin,
            onSaveIconsConfig = onSaveAppIconsConfig,
            onUpdateChannelLogo = { ch, newLogoUrl ->
              onSaveChannel(
                ch.id,
                ch.name,
                ch.nameKu,
                ch.category,
                ch.streamUrl,
                newLogoUrl,
                ch.qualityBadge,
                ch.tagline,
                ch.accentColorHex,
                ch.status,
                ch.backupServers,
                ch.customPackageId,
              )
            },
          )
        }
      }

      AdminSection.SOCIAL_ACCOUNTS -> {
        item {
          AdminSocialAccountsCard(
            currentConfig = uiState.socialAccounts,
            isMutating = uiState.isMutatingAdmin,
            onSaveSocialConfig = onSaveSocialAccountsConfig,
          )
        }
      }

      AdminSection.NOTIFICATIONS -> {
        item {
          AdminBroadcastNotificationCard(
            currentConfig = uiState.appNotificationConfig,
            isMutating = uiState.isMutatingAdmin,
            onSendNotification = onSendBroadcastNotification,
            onClearNotification = onClearBroadcastNotification,
            onPreviewNotification = onPreviewBroadcastNotification,
          )
        }
      }

      AdminSection.UPDATE_APP -> {
        item {
          AdminAppUpdateCard(
            currentConfig = uiState.appUpdateConfig,
            isMutating = uiState.isMutatingAdmin,
            onSaveUpdateConfig = onSaveAppUpdateConfig,
            onPreviewUpdate = onPreviewAppUpdate,
          )
        }
      }

      AdminSection.SETTINGS -> {
        item {
          AdminAppSettingsCard(
            currentConfig = uiState.appHomeConfig,
            allChannels = uiState.allChannels,
            iconsConfig = uiState.appIcons,
            builtInPackageOverrides = uiState.builtInPackageOverrides,
            isMutating = uiState.isMutatingAdmin,
            onSaveConfig = onSaveHomeConfig,
            onEditBuiltInPackage = { pkg ->
              editingPackage = pkg
              showPackageEditor = true
            },
          )
        }
      }
    }
  }

  if (showChannelEditor) {
    AdminChannelEditorDialog(
      initialChannel = editingChannel,
      customPackages = adminCustomPackages,
      builtInPackageOverrides = uiState.builtInPackageOverrides,
      onDismiss = { showChannelEditor = false },
      onSave = { name, nameKu, category, streamUrl, logoUrl, qualityBadge, tagline, accentHex, status, backupServers, customPkgId ->
        onSaveChannel(
          editingChannel?.id,
          name,
          nameKu,
          category,
          streamUrl,
          logoUrl,
          qualityBadge,
          tagline,
          accentHex,
          status,
          backupServers,
          customPkgId,
        )
        showChannelEditor = false
      },
    )
  }

  if (showPackageEditor) {
    AdminPackageEditorDialog(
      initialPackage = editingPackage,
      defaultSortOrder = (allEditablePackages.maxOfOrNull { it.sortOrder } ?: 0) + 10,
      onDismiss = { showPackageEditor = false },
      onSave = { nameKu, nameEn, logoUrl, accentHex, sortOrder, status ->
        onSaveCustomPackage(
          editingPackage?.id,
          nameKu,
          nameEn,
          logoUrl,
          accentHex,
          sortOrder,
          status,
        )
        showPackageEditor = false
      },
    )
  }

  val managingPkg =
    managingChannelsPackageId?.let { id -> allEditablePackages.firstOrNull { it.id == id } }
  if (managingPkg != null) {
    ManagePackageChannelsDialog(
      pkg = managingPkg,
      allChannels = allEditableChannels,
      builtInPackageOverrides = uiState.builtInPackageOverrides,
      isMutating = uiState.isMutatingAdmin,
      onToggleChannelAssignment = { ch, assign ->
        onAssignChannelToPackage(ch, managingPkg.id, assign)
      },
      onDismiss = { managingChannelsPackageId = null },
    )
  }

  val deletePackageTarget = packagePendingDelete
  if (deletePackageTarget != null) {
    val isBuiltInPkg = ChannelCategoryOrder.builtInCategoryFromPackageId(deletePackageTarget.id) != null
    AlertDialog(
      onDismissRequest = { packagePendingDelete = null },
      containerColor = MidnightSurface,
      titleContentColor = TextPrimary,
      textContentColor = TextSecondary,
      title = {
        Text(
          text = if (isBuiltInPkg) "زڤڕاندن بۆ بارێ بنەڕەت؟" else "ژێبرنا پاکێجی؟",
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Text(
          text =
            if (isBuiltInPkg) {
              "ئەرێ تە دڤێت گوهۆڕینێن لسەر پاکێجێ \"${deletePackageTarget.nameKu}\" پاشڤە ببەی و بزڤڕینیە بارێ بنەڕەت؟"
            } else {
              "ئەرێ تە دڤێت پاکێجێ \"${deletePackageTarget.nameKu}\" ب ئێکجاری ژێ ببەی؟ کەناڵێن د ناڤ دا ناچن."
            },
          style = MaterialTheme.typography.bodyLarge,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteCustomPackage(deletePackageTarget.id)
            packagePendingDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = if (isBuiltInPkg) AmberGold else ElectricCrimson),
          modifier = Modifier.height(48.dp),
        ) {
          Text(
            text = if (isBuiltInPkg) "بەلێ، بزڤڕینە" else "بەلێ، ژێ ببە",
            color = if (isBuiltInPkg) MidnightBg else TextPrimary,
          )
        }
      },
      dismissButton = {
        TextButton(
          onClick = { packagePendingDelete = null },
          modifier = Modifier.height(48.dp),
        ) {
          Text("نەخێر", color = TextSecondary)
        }
      },
    )
  }

  if (showVodEditor) {
    AdminVodEditorDialog(
      initialVod = editingVod,
      defaultMediaType = defaultVodTypeForNew,
      onAutoFillMetadata = onAutoFillVodMetadata,
      onDismiss = { showVodEditor = false },
      onSave = { title, titleKu, mediaType, genre, streamUrl, posterUrl, year, durationOrSeasons, description, qualityBadge, accentHex, status, backupServers ->
        onSaveVodItem(
          editingVod?.id,
          title,
          titleKu,
          mediaType,
          genre,
          streamUrl,
          posterUrl,
          year,
          durationOrSeasons,
          description,
          qualityBadge,
          accentHex,
          status,
          backupServers,
        )
        showVodEditor = false
      },
    )
  }

  if (showSlideEditor) {
    AdminSlideEditorDialog(
      initialSlide = editingSlide,
      channels = allEditableChannels,
      onDismiss = { showSlideEditor = false },
      onSave = { titleKu, subtitleKu, imageUrl, categoryTag, targetChannelId, sortOrder, status ->
        onSaveSlide(
          editingSlide?.id,
          titleKu,
          subtitleKu,
          imageUrl,
          categoryTag,
          targetChannelId,
          sortOrder,
          status,
        )
        showSlideEditor = false
      },
    )
  }

  val deleteChannelTarget = channelPendingDelete
  if (deleteChannelTarget != null) {
    val isBuiltInReset = deleteChannelTarget.id in builtInChannelIds
    AlertDialog(
      onDismissRequest = { channelPendingDelete = null },
      containerColor = MidnightSurface,
      titleContentColor = TextPrimary,
      textContentColor = TextSecondary,
      title = {
        Text(
          text = if (isBuiltInReset) "زڤڕاندن بۆ بارێ بنەڕەت؟" else "ژێبرنا کەناڵی؟",
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Text(
          text =
            if (isBuiltInReset) {
              "ئەرێ تە دڤێت گوهۆڕینێن لسەر \"${deleteChannelTarget.nameKu}\" پاشڤە ببەی و بزڤڕینیە بارێ بنەڕەت؟"
            } else {
              "ئەرێ تە دڤێت کەناڵێ \"${deleteChannelTarget.nameKu}\" ب ئێکجاری ژێ ببەی؟"
            },
          style = MaterialTheme.typography.bodyLarge,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteChannel(deleteChannelTarget.id)
            channelPendingDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = if (isBuiltInReset) AmberGold else ElectricCrimson),
          modifier = Modifier.height(48.dp),
        ) {
          Text(
            text = if (isBuiltInReset) "بەلێ، بزڤڕینە" else "بەلێ، ژێ ببە",
            color = if (isBuiltInReset) MidnightBg else TextPrimary,
          )
        }
      },
      dismissButton = {
        TextButton(
          onClick = { channelPendingDelete = null },
          modifier = Modifier.height(48.dp),
        ) {
          Text("نەخێر", color = TextSecondary)
        }
      },
    )
  }

  val deleteVodTarget = vodPendingDelete
  if (deleteVodTarget != null) {
    AlertDialog(
      onDismissRequest = { vodPendingDelete = null },
      containerColor = MidnightSurface,
      titleContentColor = TextPrimary,
      textContentColor = TextSecondary,
      title = { Text(text = "ژێبرنا فلم یان زنجیرێ؟", style = MaterialTheme.typography.titleLarge) },
      text = {
        Text(
          text = "ئەرێ تە دڤێت \"${deleteVodTarget.titleKu}\" ب ئێکجاری ژێ ببەی؟",
          style = MaterialTheme.typography.bodyLarge,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteVodItem(deleteVodTarget.id)
            vodPendingDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
          modifier = Modifier.height(48.dp),
        ) {
          Text("بەلێ، ژێ ببە", color = TextPrimary)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { vodPendingDelete = null },
          modifier = Modifier.height(48.dp),
        ) {
          Text("نەخێر", color = TextSecondary)
        }
      },
    )
  }

  val deleteSlideTarget = slidePendingDelete
  if (deleteSlideTarget != null) {
    val isBuiltInSlide = DefaultPromoCatalog.slides.any { it.id == deleteSlideTarget.id }
    AlertDialog(
      onDismissRequest = { slidePendingDelete = null },
      containerColor = MidnightSurface,
      titleContentColor = TextPrimary,
      textContentColor = TextSecondary,
      title = {
        Text(
          text = if (isBuiltInSlide) "زڤڕاندن بۆ بنەڕەت؟" else "ژێبرنا سلایدی؟",
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Text(
          text =
            if (isBuiltInSlide) {
              "ئەرێ تە دڤێت سلایدێ \"${deleteSlideTarget.titleKu}\" بزڤڕینیە بارێ بنەڕەت؟"
            } else {
              "ئەرێ تە دڤێت سلایدێ \"${deleteSlideTarget.titleKu}\" ژێ ببەی؟"
            },
          style = MaterialTheme.typography.bodyLarge,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteSlide(deleteSlideTarget.id)
            slidePendingDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = if (isBuiltInSlide) AmberGold else ElectricCrimson),
          modifier = Modifier.height(48.dp),
        ) {
          Text(
            text = if (isBuiltInSlide) "بەلێ، بزڤڕینە" else "بەلێ، ژێ ببە",
            color = if (isBuiltInSlide) MidnightBg else TextPrimary,
          )
        }
      },
      dismissButton = {
        TextButton(
          onClick = { slidePendingDelete = null },
          modifier = Modifier.height(48.dp),
        ) {
          Text("نەخێر", color = TextSecondary)
        }
      },
    )
  }

  if (showMatchEditor) {
    AdminMatchEditorDialog(
      initialMatch = editingMatch,
      channels = allEditableChannels,
      onDismiss = { showMatchEditor = false },
      onSave = { homeTeam, awayTeam, homeLogoUrl, awayLogoUrl, homeScore, awayScore, leagueName, matchTimeText, dateKey, matchStatus, targetChannelId, channelLabel, status, accentColorHex ->
        onSaveMatch(
          editingMatch?.id,
          homeTeam,
          awayTeam,
          homeLogoUrl,
          awayLogoUrl,
          homeScore,
          awayScore,
          leagueName,
          matchTimeText,
          dateKey,
          matchStatus,
          targetChannelId,
          channelLabel,
          status,
          accentColorHex,
        )
        showMatchEditor = false
      },
    )
  }

  val deleteMatchTarget = matchPendingDelete
  if (deleteMatchTarget != null) {
    AlertDialog(
      onDismissRequest = { matchPendingDelete = null },
      containerColor = MidnightSurface,
      titleContentColor = TextPrimary,
      textContentColor = TextSecondary,
      title = { Text(text = "ژێبرنا یاریێ؟", style = MaterialTheme.typography.titleLarge) },
      text = {
        Text(
          text = "ئەرێ تە دڤێت یاریا \"${deleteMatchTarget.homeTeam} vs ${deleteMatchTarget.awayTeam}\" ژێ ببەی؟",
          style = MaterialTheme.typography.bodyLarge,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteMatch(deleteMatchTarget.id)
            matchPendingDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
          modifier = Modifier.height(48.dp),
        ) {
          Text("بەلێ، ژێ ببە", color = TextPrimary)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { matchPendingDelete = null },
          modifier = Modifier.height(48.dp),
        ) {
          Text("نەخێر", color = TextSecondary)
        }
      },
    )
  }

  if (showM3uImportDialog) {
    AdminM3uImportDialog(
      customPackages = adminCustomPackages,
      existingChannelUrls = existingChannelUrls,
      isMutating = uiState.isMutatingAdmin,
      onFetchM3uUrl = onFetchM3uUrl,
      onImport = { entries, category, customPkgId ->
        onImportM3uChannels(entries, category, customPkgId)
      },
      onDismiss = { showM3uImportDialog = false },
    )
  }

  if (showEpgEditor) {
    val targetChannelId =
      editingEpg?.channelId ?: selectedEpgChannelId ?: allEditableChannels.firstOrNull()?.id.orEmpty()
    val targetChannelName = channelNameById[targetChannelId] ?: targetChannelId
    if (targetChannelId.isNotBlank()) {
      AdminEpgEditorDialog(
        channelName = targetChannelName,
        initialProgram = editingEpg,
        onDismiss = { showEpgEditor = false },
        onSave = { titleKu, titleEn, startTime, endTime, category, liveNow, descriptionKu, descriptionEn, status ->
          onSaveEpgProgram(
            editingEpg?.id,
            targetChannelId,
            titleKu,
            titleEn,
            startTime,
            endTime,
            category,
            liveNow,
            descriptionKu,
            descriptionEn,
            status,
          )
          showEpgEditor = false
        },
      )
    }
  }

  val deleteEpgTarget = epgPendingDelete
  if (deleteEpgTarget != null) {
    AlertDialog(
      onDismissRequest = { epgPendingDelete = null },
      containerColor = MidnightSurface,
      titleContentColor = TextPrimary,
      textContentColor = TextSecondary,
      title = { Text(text = "ژێبرنا بەرنامەیێ خشتەی؟", style = MaterialTheme.typography.titleLarge) },
      text = {
        Text(
          text = "ئەرێ تە دڤێت بەرنامەیێ \"${deleteEpgTarget.titleKu}\" ب ئێکجاری ژێ ببەی؟",
          style = MaterialTheme.typography.bodyLarge,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteEpgProgram(deleteEpgTarget.id)
            epgPendingDelete = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
          modifier = Modifier.height(48.dp),
        ) {
          Text("بەلێ، ژێ ببە", color = TextPrimary)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { epgPendingDelete = null },
          modifier = Modifier.height(48.dp),
        ) {
          Text("نەخێر", color = TextSecondary)
        }
      },
    )
  }
}

@Composable
private fun AdminErrorCard(message: String) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = ElectricCrimson.copy(alpha = 0.14f),
    border = BorderStroke(1.dp, ElectricCrimson.copy(alpha = 0.5f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = TextPrimary,
      modifier = Modifier.padding(16.dp),
    )
  }
}

@Composable
private fun AdminEmptyCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, GlassStroke),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = TextMuted,
        modifier = Modifier.size(44.dp),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
    }
  }
}

@Composable
private fun AdminStatChip(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MidnightSurface,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = accent,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
      )
    }
  }
}

@Composable
private fun AdminChannelRowCard(
  channel: TvChannel,
  isBuiltIn: Boolean,
  isInCloud: Boolean,
  builtInPackageOverrides: Map<ChannelCategory, CustomChannelPackage> = emptyMap(),
  isMutating: Boolean,
  healthStatus: StreamHealth = StreamHealth.UNKNOWN,
  onPlay: () -> Unit,
  onEdit: () -> Unit,
  onToggleStatus: () -> Unit,
  onRequestDelete: () -> Unit,
) {
  val isPublished = channel.status == "published"
  val statusColor = if (isPublished) EmeraldLive else AmberGold

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().testTag("admin_channel_row_${channel.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ChannelEmblem(channel = channel, sizeDp = 50)

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = channel.nameKu,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${channel.name} • ${channel.category.localizedLabel(AppLanguage.BADINI, builtInPackageOverrides)} • ${channel.qualityBadge}",
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              when {
                !isBuiltIn -> "نوو • Custom"
                isInCloud -> "دەستکاریکری • Modified"
                else -> "بنەڕەت • Built-in"
              },
            style = MaterialTheme.typography.labelSmall,
            color = CyanSport,
          )
        }

        Column(
          horizontalAlignment = Alignment.End,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = statusColor.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
          ) {
            Text(
              text = if (isPublished) "بەلاڤکری" else "ڤەشارتی",
              style = MaterialTheme.typography.labelSmall,
              color = statusColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          if (healthStatus != StreamHealth.UNKNOWN) {
            val (healthLabel, healthColor) =
              when (healthStatus) {
                StreamHealth.ONLINE -> "کاردکەت" to EmeraldLive
                StreamHealth.OFFLINE -> "خەرابە" to ElectricCrimson
                StreamHealth.CHECKING -> "پشکنین..." to AmberGold
                StreamHealth.UNKNOWN -> "" to TextMuted
              }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = healthColor.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, healthColor.copy(alpha = 0.45f)),
            ) {
              Text(
                text = healthLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = healthColor,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = channel.streamUrl,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
          color = TextMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (channel.backupServers.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = ElectricCrimson.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, ElectricCrimson.copy(alpha = 0.45f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Dns,
                contentDescription = null,
                tint = ElectricCrimson,
                modifier = Modifier.size(11.dp),
              )
              Text(
                text = "+${channel.backupServers.size} سێرڤەر",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextPrimary,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = onPlay,
            modifier = Modifier.testTag("admin_play_${channel.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.PlayArrow,
              contentDescription = "Test ${channel.name}",
              tint = EmeraldLive,
            )
          }
          IconButton(
            onClick = onToggleStatus,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_toggle_${channel.id}"),
          ) {
            Icon(
              imageVector = if (isPublished) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
              contentDescription = "Toggle visibility ${channel.name}",
              tint = statusColor,
            )
          }
          IconButton(
            onClick = onEdit,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_edit_${channel.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = "Edit ${channel.name}",
              tint = TextPrimary,
            )
          }
        }

        if (!isBuiltIn || isInCloud) {
          IconButton(
            onClick = onRequestDelete,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_delete_${channel.id}"),
          ) {
            Icon(
              imageVector = if (isBuiltIn) Icons.Filled.Restore else Icons.Filled.DeleteOutline,
              contentDescription = if (isBuiltIn) "Reset ${channel.name}" else "Delete ${channel.name}",
              tint = if (isBuiltIn) AmberGold else ElectricCrimson,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AdminVodRowCard(
  item: VodItem,
  language: com.example.model.AppLanguage,
  isMutating: Boolean,
  onPlay: () -> Unit,
  onEdit: () -> Unit,
  onToggleStatus: () -> Unit,
  onRequestDelete: () -> Unit,
) {
  val isPublished = item.status == "published"
  val statusColor = if (isPublished) EmeraldLive else AmberGold
  val accent = Color(item.accentColorHex)

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().testTag("admin_vod_row_${item.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = accent.copy(alpha = 0.2f),
          modifier = Modifier.size(width = 48.dp, height = 62.dp),
        ) {
          VodPosterArtwork(item = item, accent = accent, modifier = Modifier.fillMaxSize())
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = item.titleKu,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              "${item.mediaType.localizedLabel(language)} • ${item.year} • ${item.qualityBadge}",
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (item.genre.isNotBlank()) {
            Text(
              text = listOfNotNull(item.genre, item.durationOrSeasons.takeIf { it.isNotBlank() }).joinToString(" • "),
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
              color = CyanSport,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = statusColor.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
        ) {
          Text(
            text = if (isPublished) "بەلاڤکری" else "ڤەشارتی",
            style = MaterialTheme.typography.labelSmall,
            color = statusColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = item.streamUrl,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
          color = TextMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (item.backupServers.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = ElectricCrimson.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, ElectricCrimson.copy(alpha = 0.45f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Dns,
                contentDescription = null,
                tint = ElectricCrimson,
                modifier = Modifier.size(11.dp),
              )
              Text(
                text = "+${item.backupServers.size} سێرڤەر",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextPrimary,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = onPlay,
            modifier = Modifier.testTag("admin_vod_play_${item.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.PlayArrow,
              contentDescription = "Watch ${item.title}",
              tint = EmeraldLive,
            )
          }
          IconButton(
            onClick = onToggleStatus,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_vod_toggle_${item.id}"),
          ) {
            Icon(
              imageVector = if (isPublished) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
              contentDescription = "Toggle visibility ${item.title}",
              tint = statusColor,
            )
          }
          IconButton(
            onClick = onEdit,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_vod_edit_${item.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = "Edit ${item.title}",
              tint = TextPrimary,
            )
          }
        }

        IconButton(
          onClick = onRequestDelete,
          enabled = !isMutating,
          modifier = Modifier.testTag("admin_vod_delete_${item.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = "Delete ${item.title}",
            tint = ElectricCrimson,
          )
        }
      }
    }
  }
}

@Composable
private fun AdminChannelEditorDialog(
  initialChannel: TvChannel?,
  customPackages: List<CustomChannelPackage> = emptyList(),
  builtInPackageOverrides: Map<ChannelCategory, CustomChannelPackage> = emptyMap(),
  onDismiss: () -> Unit,
  onSave: (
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
) {
  var name by remember { mutableStateOf(initialChannel?.name ?: "") }
  var nameKu by remember { mutableStateOf(initialChannel?.nameKu ?: "") }
  var category by remember {
    mutableStateOf(
      initialChannel?.category?.let { ChannelFirestorePayloads.normalizeCategory(it) }
        ?: ChannelCategory.KURDISH
    )
  }
  var selectedCustomPackageId by remember { mutableStateOf(initialChannel?.customPackageId) }
  var streamUrl by remember { mutableStateOf(initialChannel?.streamUrl ?: "") }
  var logoUrl by remember { mutableStateOf(initialChannel?.logoUrl ?: "") }
  var qualityBadge by remember { mutableStateOf(initialChannel?.qualityBadge ?: "FHD") }
  var tagline by remember { mutableStateOf(initialChannel?.tagline ?: "") }
  var accentColorHex by remember { mutableLongStateOf(initialChannel?.accentColorHex ?: 0xFFFF2E4CL) }
  var status by remember { mutableStateOf(initialChannel?.status ?: "published") }
  var backupServers by remember { mutableStateOf(initialChannel?.backupServers.orEmpty()) }
  var newServerName by remember { mutableStateOf("") }
  var newServerUrl by remember { mutableStateOf("") }
  var newServerUrlError by remember { mutableStateOf<String?>(null) }

  val trimmedName = name.trim()
  val trimmedUrl = normalizeHttpUrlInput(streamUrl)
  val trimmedLogo = normalizeHttpUrlInput(logoUrl)
  val isNameValid = trimmedName.length in 1..80
  val isUrlValid = ChannelFirestorePayloads.isValidHttpUrl(trimmedUrl)
  val isLogoValid = trimmedLogo.isEmpty() || ChannelFirestorePayloads.isValidHttpUrl(trimmedLogo)
  val isFormValid = isNameValid && isUrlValid && isLogoValid

  val accentPalette =
    listOf(
      0xFFFF2E4CL,
      0xFF10B981L,
      0xFF06B6D4L,
      0xFFFFBE3DL,
      0xFF6366F1L,
      0xFFEC4899L,
    )
  val qualities = listOf("FHD", "HD", "4K", "LIVE")

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextPrimary,
    title = {
      Text(
        text = if (initialChannel == null) "زیادکرنا کەناڵێ نوو" else "دەستکاریکرنا کەناڵی",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { if (it.length <= 80) name = it },
          label = { Text("ناڤ ب ئینگلیزی (مثال: Duhok TV)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_input_name"),
        )

        OutlinedTextField(
          value = nameKu,
          onValueChange = { if (it.length <= 80) nameKu = it },
          label = { Text("ناڤ ب کوردی (مثال: دهۆک تیڤی)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_input_name_ku"),
        )

        OutlinedTextField(
          value = streamUrl,
          onValueChange = { if (it.length <= 1000) streamUrl = it },
          label = { Text("لینکێ پەخشێ یێ سەرەکی S1 (.m3u8 / https://...)") },
          singleLine = true,
          isError = trimmedUrl.isNotEmpty() && !isUrlValid,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_input_stream_url"),
        )

        // Backup Servers Manager (S2, S3, S4...) synced to all users via Firestore
        BackupServersEditorCard(
          title = "سێرڤەرێن دی یێن کەناڵی (${backupServers.size})",
          backupServers = backupServers,
          newServerName = newServerName,
          onNewServerNameChange = { newServerName = it },
          newServerUrl = newServerUrl,
          onNewServerUrlChange = {
            newServerUrl = it
            newServerUrlError = null
          },
          newServerUrlError = newServerUrlError,
          onAddServer = {
            val cleanUrl = normalizeHttpUrlInput(newServerUrl)
            if (!ChannelFirestorePayloads.isValidHttpUrl(cleanUrl)) {
              newServerUrlError = "تکایە لینکەکێ دروست بنڤیسە (http:// یان https://)"
              return@BackupServersEditorCard
            }
            val cleanName = newServerName.trim().ifBlank { "Server ${backupServers.size + 2}" }
            val newItem =
              StreamServerOption(
                id = "srv_adm_${System.currentTimeMillis()}_${backupServers.size}",
                name = cleanName,
                streamUrl = cleanUrl,
                isCustom = false,
              )
            backupServers = backupServers + newItem
            newServerName = ""
            newServerUrl = ""
            newServerUrlError = null
          },
          onRemoveServer = { id -> backupServers = backupServers.filterNot { it.id == id } },
          tagPrefix = "admin",
        )

        OutlinedTextField(
          value = logoUrl,
          onValueChange = { if (it.length <= 1000) logoUrl = it },
          label = { Text("لینکێ لۆگۆی (نەپێدڤی یە - https://...)") },
          singleLine = true,
          isError = trimmedLogo.isNotEmpty() && !isLogoValid,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_input_logo_url"),
        )

        OutlinedTextField(
          value = tagline,
          onValueChange = { if (it.length <= 120) tagline = it },
          label = { Text("وەسفا کورت (مثال: هەواڵ و خێزانی)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_input_tagline"),
        )

        Text(
          text = "پۆل • Category",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          val categoryRows =
            listOf(
              listOf(ChannelCategory.KURDISH, ChannelCategory.LOCAL),
              listOf(ChannelCategory.INTERNATIONAL, ChannelCategory.SPORTS),
              listOf(ChannelCategory.BEIN_SPORTS, ChannelCategory.ALWAN_SPORT),
              listOf(ChannelCategory.KURD_SPORT, ChannelCategory.KURD_MOVIES),
              listOf(ChannelCategory.BEIN_ENTERTAINMENT, ChannelCategory.MBC),
              listOf(ChannelCategory.MOVIE, ChannelCategory.QURAN),
              listOf(ChannelCategory.KIDS, ChannelCategory.TURKISH),
              listOf(ChannelCategory.UHD_4K, ChannelCategory.OSN),
              listOf(ChannelCategory.SOLO_SPORT),
            )
          categoryRows.forEach { rowCats ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              rowCats.forEach { cat ->
                val selected = cat == category
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (selected) DeepCrimson else MidnightCardElevated,
                  border = BorderStroke(1.dp, if (selected) ElectricCrimson else GlassStroke),
                  modifier =
                    Modifier.weight(1f)
                      .height(48.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .clickable { category = cat }
                      .testTag("admin_category_${cat.name.lowercase()}"),
                ) {
                  Box(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = cat.localizedLabel(AppLanguage.BADINI, builtInPackageOverrides),
                      style = MaterialTheme.typography.labelMedium,
                      color = TextPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
              if (rowCats.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }

        if (customPackages.isNotEmpty()) {
          Text(
            text = "پاکێجێ تایبەت • Custom Package (نەپێدڤی یە)",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
              val isNone = selectedCustomPackageId.isNullOrBlank()
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isNone) IndigoAccent else MidnightCardElevated,
                border = BorderStroke(1.dp, if (isNone) IndigoAccent else GlassStroke),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { selectedCustomPackageId = null },
              ) {
                Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                  Text(
                    text = "بێ پاکێجێ تایبەت",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                  )
                }
              }
            }
            items(items = customPackages, key = { it.id }) { pkg ->
              val isSelected = selectedCustomPackageId == pkg.id
              val pkgColor = Color(pkg.accentColorHex)
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) pkgColor.copy(alpha = 0.28f) else MidnightCardElevated,
                border = BorderStroke(1.dp, if (isSelected) pkgColor else GlassStroke),
                modifier =
                  Modifier.height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { selectedCustomPackageId = pkg.id },
              ) {
                Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                  Text(
                    text = pkg.nameKu,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        Text(
          text = "کوالیتی • Quality",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          qualities.forEach { q ->
            val selected = qualityBadge == q
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) IndigoAccent else MidnightCardElevated,
              border = BorderStroke(1.dp, if (selected) IndigoAccent else GlassStroke),
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { qualityBadge = q },
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = q,
                  style = MaterialTheme.typography.labelMedium,
                  color = TextPrimary,
                )
              }
            }
          }
        }

        AccentColorRow(
          palette = accentPalette,
          selectedHex = accentColorHex,
          onSelect = { accentColorHex = it },
        )

        StatusSelectorRow(
          status = status,
          onSelectStatus = { status = it },
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            trimmedName,
            nameKu.trim().ifEmpty { trimmedName },
            category,
            trimmedUrl,
            trimmedLogo.ifEmpty { null },
            qualityBadge,
            tagline.trim().ifEmpty { "${category.labelKu} • Live" },
            accentColorHex,
            status,
            backupServers,
            selectedCustomPackageId,
          )
        },
        enabled = isFormValid,
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
        modifier = Modifier.height(48.dp).testTag("admin_save_channel_button"),
      ) {
        Text("پاشەکەوتکرن", color = TextPrimary)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp),
      ) {
        Text("هەڵوەشاندن", color = TextSecondary)
      }
    },
  )
}

@Composable
private fun AdminVodEditorDialog(
  initialVod: VodItem?,
  defaultMediaType: VodType = VodType.MOVIE,
  onAutoFillMetadata: suspend (String, VodType) -> AdminVodAutoFillResult? = { _, _ -> null },
  onDismiss: () -> Unit,
  onSave: (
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
) {
  val scope = rememberCoroutineScope()
  var isAutoFilling by remember { mutableStateOf(false) }
  var autoFillMessage by remember { mutableStateOf<String?>(null) }

  var title by remember { mutableStateOf(initialVod?.title ?: "") }
  var titleKu by remember { mutableStateOf(initialVod?.titleKu ?: "") }
  var mediaType by remember { mutableStateOf(initialVod?.mediaType ?: defaultMediaType) }
  var genre by remember { mutableStateOf(initialVod?.genre ?: "") }
  var streamUrl by remember { mutableStateOf(initialVod?.streamUrl ?: "") }
  var posterUrl by remember { mutableStateOf(initialVod?.posterUrl ?: "") }
  var year by remember { mutableStateOf(initialVod?.year ?: "2025") }
  var durationOrSeasons by remember { mutableStateOf(initialVod?.durationOrSeasons ?: "") }
  var description by remember { mutableStateOf(initialVod?.description ?: "") }
  var qualityBadge by remember { mutableStateOf(initialVod?.qualityBadge ?: "FHD") }
  var accentColorHex by remember { mutableLongStateOf(initialVod?.accentColorHex ?: 0xFFE11D48L) }
  var status by remember { mutableStateOf(initialVod?.status ?: "published") }
  var regularServers by remember {
    mutableStateOf(
      initialVod?.backupServers?.filter { it.season == null || it.episode == null }.orEmpty(),
    )
  }
  var seasonEpisodes by remember {
    mutableStateOf(
      initialVod?.backupServers?.filter { it.season != null && it.episode != null }.orEmpty(),
    )
  }
  var newServerName by remember { mutableStateOf("") }
  var newServerUrl by remember { mutableStateOf("") }
  var newServerUrlError by remember { mutableStateOf<String?>(null) }

  val trimmedTitle = title.trim()
  val trimmedUrl = normalizeHttpUrlInput(streamUrl)
  val effectiveStreamUrl =
    trimmedUrl.ifEmpty {
      if (mediaType == VodType.SERIES) seasonEpisodes.firstOrNull()?.streamUrl.orEmpty() else ""
    }
  val trimmedPoster = normalizeHttpUrlInput(posterUrl)
  val isTitleValid = trimmedTitle.length in 1..100
  val isUrlValid = VodFirestorePayloads.isValidHttpUrl(effectiveStreamUrl)
  val isPosterValid = trimmedPoster.isEmpty() || VodFirestorePayloads.isValidHttpUrl(trimmedPoster)
  val isFormValid = isTitleValid && isUrlValid && isPosterValid

  val accentPalette =
    listOf(
      0xFFE11D48L,
      0xFF06B6D4L,
      0xFFFFBE3DL,
      0xFF10B981L,
      0xFF6366F1L,
      0xFFEC4899L,
    )
  val qualities = listOf("FHD", "4K", "HD", "WEB")

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextPrimary,
    title = {
      Text(
        text =
          if (initialVod == null) {
            if (mediaType == VodType.SERIES) "زیادکرنا بەرنامەیێ تەلەفزیۆنی" else "زیادکرنا فلمێ نوو"
          } else {
            if (mediaType == VodType.SERIES) "دەستکاریکرنا بەرنامەیێ تەلەفزیۆنی" else "دەستکاریکرنا فلمی"
          },
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "جۆر • Type",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(
            VodType.MOVIE to "فلم • Movie",
            VodType.SERIES to "بەرنامەیێ تیڤی • TV Show",
          ).forEach { (type, label) ->
            val selected = mediaType == type
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (selected) DeepCrimson else MidnightCardElevated,
              border = BorderStroke(1.dp, if (selected) ElectricCrimson else GlassStroke),
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { mediaType = type }
                  .testTag("admin_vod_type_${type.name.lowercase()}"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = TextPrimary,
                )
              }
            }
          }
        }

        OutlinedTextField(
          value = title,
          onValueChange = { if (it.length <= 100) title = it },
          label = { Text("ناڤ ب ئینگلیزی (مثال: The Batman)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_vod_input_title"),
        )

        OutlinedButton(
          onClick = {
            if (trimmedTitle.isEmpty() || isAutoFilling) return@OutlinedButton
            isAutoFilling = true
            autoFillMessage = null
            scope.launch {
              val res = runCatching { onAutoFillMetadata(trimmedTitle, mediaType) }.getOrNull()
              isAutoFilling = false
              if (res == null) {
                autoFillMessage = "چو زانیاری نەهاتنە دیتن"
              } else {
                if (!res.posterUrl.isNullOrBlank()) posterUrl = res.posterUrl
                if (res.genre.isNotBlank()) genre = res.genre
                if (res.year.isNotBlank()) year = res.year
                if (res.durationOrSeasons.isNotBlank()) durationOrSeasons = res.durationOrSeasons
                if (res.description.isNotBlank()) description = res.description.take(300)
                if (mediaType == VodType.SERIES && res.episodes.isNotEmpty() && seasonEpisodes.isNotEmpty()) {
                  val epMap = res.episodes.associateBy { it.season to it.episode }
                  seasonEpisodes =
                    seasonEpisodes.map { srv ->
                      val matched = epMap[srv.season to srv.episode]
                      if (matched != null) {
                        srv.copy(
                          episodeTitle = srv.episodeTitle.ifBlank { matched.title },
                          thumbnailUrl = srv.thumbnailUrl ?: matched.imageUrl,
                        )
                      } else srv
                    }
                }
                autoFillMessage =
                  if (res.episodes.isNotEmpty()) "زانیاری پڕبوون (${res.episodes.size} حەڵقە)"
                  else "زانیاری ب سەرکەفتیانە پڕبوون"
              }
            }
          },
          enabled = trimmedTitle.isNotEmpty() && !isAutoFilling,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.7f)),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_vod_autofill_btn"),
        ) {
          if (isAutoFilling) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
              color = AmberGold,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("لێگەڕیان...", color = AmberGold, style = MaterialTheme.typography.labelLarge)
          } else {
            Icon(
              imageVector = Icons.Filled.AutoAwesome,
              contentDescription = null,
              tint = AmberGold,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "پڕکرنا ئۆتۆماتیک • Auto-Fill Info",
              color = TextPrimary,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            )
          }
        }
        autoFillMessage?.let { msg ->
          Text(
            text = msg,
            style = MaterialTheme.typography.labelSmall,
            color = CyanSport,
          )
        }

        OutlinedTextField(
          value = titleKu,
          onValueChange = { if (it.length <= 100) titleKu = it },
          label = { Text("ناڤ ب کوردی (مثال: باتمان)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_vod_input_title_ku"),
        )

        OutlinedTextField(
          value = streamUrl,
          onValueChange = { if (it.length <= 1000) streamUrl = it },
          label = { Text("لینکێ ڤیدیۆیێ یێ سەرەکی S1 (.mp4 / .m3u8 / https://...)") },
          singleLine = true,
          isError = trimmedUrl.isNotEmpty() && !isUrlValid,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_vod_input_stream_url"),
        )

        if (mediaType == VodType.SERIES) {
          AdminSeriesSeasonsEditorCard(
            seasonEpisodes = seasonEpisodes,
            onAddEpisode = { newEp ->
              seasonEpisodes =
                (seasonEpisodes.filterNot {
                  it.season == newEp.season && it.episode == newEp.episode
                } + newEp).sortedWith(compareBy<StreamServerOption> { it.season ?: 0 }.thenBy { it.episode ?: 0 })
            },
            onRemoveEpisode = { id ->
              seasonEpisodes = seasonEpisodes.filterNot { it.id == id }
            },
          )
        }

        // Backup Servers Manager (S2, S3, S4...) synced to all users via Firestore
        BackupServersEditorCard(
          title = "سێرڤەرێن دی (${regularServers.size})",
          backupServers = regularServers,
          newServerName = newServerName,
          onNewServerNameChange = { newServerName = it },
          newServerUrl = newServerUrl,
          onNewServerUrlChange = {
            newServerUrl = it
            newServerUrlError = null
          },
          newServerUrlError = newServerUrlError,
          onAddServer = {
            val cleanUrl = normalizeHttpUrlInput(newServerUrl)
            if (!VodFirestorePayloads.isValidHttpUrl(cleanUrl)) {
              newServerUrlError = "تکایە لینکەکێ دروست بنڤیسە (http:// یان https://)"
              return@BackupServersEditorCard
            }
            val cleanName = newServerName.trim().ifBlank { "Server ${regularServers.size + 2}" }
            val newItem =
              StreamServerOption(
                id = "srv_vod_${System.currentTimeMillis()}_${regularServers.size}",
                name = cleanName,
                streamUrl = cleanUrl,
                isCustom = false,
              )
            regularServers = regularServers + newItem
            newServerName = ""
            newServerUrl = ""
            newServerUrlError = null
          },
          onRemoveServer = { id -> regularServers = regularServers.filterNot { it.id == id } },
          tagPrefix = "admin_vod",
        )

        OutlinedTextField(
          value = posterUrl,
          onValueChange = { if (it.length <= 1000) posterUrl = it },
          label = { Text("لینکێ وێنە/پۆستەرێ (نەپێدڤی یە - https://...)") },
          singleLine = true,
          isError = trimmedPoster.isNotEmpty() && !isPosterValid,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_vod_input_poster_url"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = genre,
            onValueChange = { if (it.length <= 60) genre = it },
            label = { Text("پۆل (ئەکشن، دراما)") },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.weight(1.4f).testTag("admin_vod_input_genre"),
          )
          OutlinedTextField(
            value = year,
            onValueChange = { if (it.length <= 16) year = it },
            label = { Text("ساڵ (2025)") },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.weight(1f).testTag("admin_vod_input_year"),
          )
        }

        OutlinedTextField(
          value = durationOrSeasons,
          onValueChange = { if (it.length <= 50) durationOrSeasons = it },
          label = { Text("دەم یان وەرز (مثال: 2h 10m یان Season 1)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_vod_input_duration"),
        )

        OutlinedTextField(
          value = description,
          onValueChange = { if (it.length <= 300) description = it },
          label = { Text("چیرۆک یان وەسفا کورت") },
          maxLines = 3,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_vod_input_desc"),
        )

        Text(
          text = "کوالیتی • Quality",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          qualities.forEach { q ->
            val selected = qualityBadge == q
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) IndigoAccent else MidnightCardElevated,
              border = BorderStroke(1.dp, if (selected) IndigoAccent else GlassStroke),
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { qualityBadge = q },
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = q,
                  style = MaterialTheme.typography.labelMedium,
                  color = TextPrimary,
                )
              }
            }
          }
        }

        AccentColorRow(
          palette = accentPalette,
          selectedHex = accentColorHex,
          onSelect = { accentColorHex = it },
        )

        StatusSelectorRow(
          status = status,
          onSelectStatus = { status = it },
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val combinedServers = regularServers + seasonEpisodes
          val autoDuration =
            durationOrSeasons.trim().ifEmpty {
              if (mediaType == VodType.SERIES && seasonEpisodes.isNotEmpty()) {
                val sCount = seasonEpisodes.mapNotNull { it.season }.distinct().size
                if (sCount == 1) "1 Season" else "$sCount Seasons"
              } else {
                ""
              }
            }
          onSave(
            trimmedTitle,
            titleKu.trim().ifEmpty { trimmedTitle },
            mediaType,
            genre.trim().ifEmpty { if (mediaType == VodType.MOVIE) "فلم" else "زنجیرە" },
            effectiveStreamUrl,
            trimmedPoster.ifEmpty { null },
            year.trim().ifEmpty { "2025" },
            autoDuration,
            description.trim(),
            qualityBadge,
            accentColorHex,
            status,
            combinedServers,
          )
        },
        enabled = isFormValid,
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
        modifier = Modifier.height(48.dp).testTag("admin_save_vod_button"),
      ) {
        Text("پاشەکەوتکرن", color = TextPrimary)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp),
      ) {
        Text("هەڵوەشاندن", color = TextSecondary)
      }
    },
  )
}

@Composable
private fun BackupServersEditorCard(
  title: String,
  backupServers: List<StreamServerOption>,
  newServerName: String,
  onNewServerNameChange: (String) -> Unit,
  newServerUrl: String,
  onNewServerUrlChange: (String) -> Unit,
  newServerUrlError: String?,
  onAddServer: () -> Unit,
  onRemoveServer: (String) -> Unit,
  tagPrefix: String,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MidnightCardElevated,
    border = BorderStroke(1.dp, ElectricCrimson.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Dns,
          contentDescription = null,
          tint = ElectricCrimson,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
        )
      }

      backupServers.forEachIndexed { idx, srv ->
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MidnightSurface,
          border = BorderStroke(1.dp, GlassStroke),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = ElectricCrimson,
              modifier = Modifier.size(28.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "S${idx + 2}",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                  color = Color.White,
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = srv.name,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = srv.streamUrl,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(
              onClick = { onRemoveServer(srv.id) },
              modifier = Modifier.testTag("${tagPrefix}_remove_server_${idx + 2}"),
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "Remove server",
                tint = ElectricCrimson,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      OutlinedTextField(
        value = newServerName,
        onValueChange = { if (it.length <= 60) onNewServerNameChange(it) },
        label = { Text("ناڤێ سێرڤەری (بۆ نموونە: Server HD)") },
        singleLine = true,
        colors = adminFieldColors(),
        modifier = Modifier.fillMaxWidth().testTag("${tagPrefix}_input_server_name"),
      )
      OutlinedTextField(
        value = newServerUrl,
        onValueChange = { if (it.length <= 1000) onNewServerUrlChange(it) },
        label = { Text("لینکێ سێرڤەرێ نوو (https://...)") },
        singleLine = true,
        isError = newServerUrlError != null,
        supportingText = newServerUrlError?.let { msg -> { Text(msg, color = ElectricCrimson, fontSize = 11.sp) } },
        colors = adminFieldColors(),
        modifier = Modifier.fillMaxWidth().testTag("${tagPrefix}_input_server_url"),
      )
      OutlinedButton(
        onClick = onAddServer,
        border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("${tagPrefix}_add_server_button"),
      ) {
        Icon(imageVector = Icons.Filled.Add, contentDescription = null, tint = CyanSport, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("زێدەکرنا سێرڤەری", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@Composable
private fun AccentColorRow(
  palette: List<Long>,
  selectedHex: Long,
  onSelect: (Long) -> Unit,
) {
  Text(
    text = "ڕەنگێ کارتێ",
    style = MaterialTheme.typography.labelMedium,
    color = TextSecondary,
  )
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    palette.forEach { hex ->
      val selected = selectedHex == hex
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable { onSelect(hex) },
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.size(34.dp)
              .clip(CircleShape)
              .background(Color(hex))
              .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) TextPrimary else GlassStroke,
                shape = CircleShape,
              ),
          contentAlignment = Alignment.Center,
        ) {
          if (selected) {
            Icon(
              imageVector = Icons.Filled.Check,
              contentDescription = null,
              tint = MidnightBg,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun StatusSelectorRow(
  status: String,
  onSelectStatus: (String) -> Unit,
) {
  Text(
    text = "بارێ دیارکرنێ",
    style = MaterialTheme.typography.labelMedium,
    color = TextSecondary,
  )
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    val isPub = status == "published"
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = if (isPub) EmeraldLive.copy(alpha = 0.2f) else MidnightCardElevated,
      border = BorderStroke(1.dp, if (isPub) EmeraldLive else GlassStroke),
      modifier =
        Modifier.weight(1f)
          .height(48.dp)
          .clip(RoundedCornerShape(12.dp))
          .clickable { onSelectStatus("published") },
    ) {
      Box(contentAlignment = Alignment.Center) {
        Text(
          text = "بەلاڤکری",
          style = MaterialTheme.typography.labelMedium,
          color = if (isPub) EmeraldLive else TextSecondary,
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(12.dp),
      color = if (!isPub) AmberGold.copy(alpha = 0.2f) else MidnightCardElevated,
      border = BorderStroke(1.dp, if (!isPub) AmberGold else GlassStroke),
      modifier =
        Modifier.weight(1f)
          .height(48.dp)
          .clip(RoundedCornerShape(12.dp))
          .clickable { onSelectStatus("hidden") },
    ) {
      Box(contentAlignment = Alignment.Center) {
        Text(
          text = "ڤەشارتی",
          style = MaterialTheme.typography.labelMedium,
          color = if (!isPub) AmberGold else TextSecondary,
        )
      }
    }
  }
}

@Composable
internal fun adminFieldColors() =
  OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricCrimson,
    unfocusedBorderColor = GlassStroke,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = TextSecondary,
    unfocusedLabelColor = TextMuted,
  )
