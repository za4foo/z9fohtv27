package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.model.AppSupportConstants
import com.example.model.AppThemeMode
import com.example.model.AppUpdateConfig
import com.example.model.MatchStatus
import com.example.model.MediaLanguageOption
import com.example.model.SubtitleStyleConfig
import com.example.model.resolvedTelegramUrl
import com.example.ui.TvUiState
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.NeonPurple
import com.example.util.SettingsSystemHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import com.example.ui.MainNavTab
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCrimson

@Composable
fun SettingsTab(
  uiState: TvUiState,
  bottomPadding: Dp,
  userDisplayName: String = "",
  userEmail: String = "",
  onSignInClick: () -> Unit = {},
  onSignOut: () -> Unit = {},
  onNavigateTab: (MainNavTab) -> Unit = {},
  onSetLanguage: (AppLanguage) -> Unit,
  onSetLiveEventNotifications: (Boolean) -> Unit,
  onEnableParentalControls: (String) -> Unit,
  onDisableParentalControls: (String) -> Boolean,
  onSetThemeMode: (AppThemeMode) -> Unit,
  onSetPreferredAudio: (String) -> Unit,
  onSetPreferredSubtitle: (String) -> Unit,
  onSetSubtitleStyle: (SubtitleStyleConfig) -> Unit,
  onSetMaxDownloads: (Int) -> Unit,
  onSetWifiOnly: (Boolean) -> Unit,
  onRefreshChannelList: () -> Unit,
  onClearAllData: () -> Unit,
  onShowFeedback: (String) -> Unit,
  onOpenUpdateDialog: (AppUpdateConfig) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val lang = uiState.language
  fun tr(en: String, ar: String, ku: String): String =
    when (lang) {
      AppLanguage.ENGLISH -> en
      AppLanguage.ARABIC -> ar
      AppLanguage.BADINI, AppLanguage.SORANI -> ku
    }
  val isDark = LocalIsDarkTheme.current
  val settings = uiState.userSettings

  var cacheSizeBytes by remember { mutableLongStateOf(0L) }
  LaunchedEffect(Unit) {
    cacheSizeBytes = withContext(Dispatchers.IO) { SettingsSystemHelper.computeAppCacheBytes(context) }
  }

  var showLanguageDialog by remember { mutableStateOf(false) }
  var showThemeDialog by remember { mutableStateOf(false) }
  var showAudioDialog by remember { mutableStateOf(false) }
  var showSubtitleDialog by remember { mutableStateOf(false) }
  var showSubtitleStyleDialog by remember { mutableStateOf(false) }
  var showMaxDownloadsDialog by remember { mutableStateOf(false) }
  var parentalPinMode by remember { mutableStateOf<ParentalPinMode?>(null) }
  var showClearAllDialog by remember { mutableStateOf(false) }

  fun triggerLiveAlertIfApplicable() {
    val liveMatches = uiState.todayMatchesPreview.filter { it.matchStatus == MatchStatus.LIVE }
    if (liveMatches.isNotEmpty()) {
      val first = liveMatches.first()
      SettingsSystemHelper.showLiveEventAlert(
        context = context,
        title = "LIVE: ${first.homeTeam} vs ${first.awayTeam}",
        body = "${first.leagueName} • ${first.channelLabel}",
      )
    } else {
      SettingsSystemHelper.showLiveEventAlert(
        context = context,
        title = "z9fohTV Live Alerts Active",
        body =
          tr(
            en = "You will receive alerts for live matches and featured events.",
            ar = "ستتلقى تنبيهات للمباريات المباشرة والأحداث المميزة.",
            ku = "ئاگاداریا یاریێن ڕاستەوخۆ و ڕویدانان دێ بۆ تە هێت.",
          ),
      )
    }
  }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        onSetLiveEventNotifications(true)
        triggerLiveAlertIfApplicable()
        onShowFeedback(
          tr(
            en = "Live event notifications enabled",
            ar = "تم تفعيل إشعارات الأحداث المباشرة",
            ku = "ئاگاداریا یاریێن ڕاستەوخۆ هاتە چالاککرن",
          )
        )
      } else {
        onSetLiveEventNotifications(false)
        onShowFeedback(
          tr(
            en = "Notification permission denied",
            ar = "تم رفض إذن الإشعارات",
            ku = "مۆڵەتا ئاگاداریێ نەهاتە دان",
          )
        )
      }
    }

  fun openExternalUrl(raw: String) {
    val clean = raw.trim()
    if (!clean.startsWith("http://", ignoreCase = true) && !clean.startsWith("https://", ignoreCase = true)) {
      return
    }
    runCatching {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    }.onFailure {
      onShowFeedback(
        tr(
          en = "No browser available to open link",
          ar = "لا يوجد متصفح متاح لفتح الرابط",
          ku = "پەنجەرەیێ گەڕانێ بەردەست نینە",
        )
      )
    }
  }

  val websiteUrl =
    remember(uiState.socialAccounts.whatsappOrWebsite) {
      val custom = uiState.socialAccounts.whatsappOrWebsite.trim()
      val isHttp =
        custom.startsWith("http://", ignoreCase = true) ||
          custom.startsWith("https://", ignoreCase = true)
      val isLegacyPreview = custom.contains("ais-pre-2cjmq6v6oayttp3puufr6v", ignoreCase = true)
      if (isHttp && !isLegacyPreview) {
        custom
      } else {
        AppSupportConstants.WEBSITE_URL
      }
    }
  val telegramUrl = remember(uiState.socialAccounts) { uiState.socialAccounts.resolvedTelegramUrl() }

  val cardBg = if (isDark) Color(0xFF131523) else MaterialTheme.colorScheme.surface
  val cardBorder = if (isDark) Color(0xFF222438) else MaterialTheme.colorScheme.outline
  val dividerColor = if (isDark) Color(0xFF1F2235) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)

  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
  ) {
    item {
      Text(
        text = tr("Profile & Settings", "الحساب والإعدادات", "پرۆفایل و ڕێکخستن"),
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
      )
    }

    // 0. Profile & Quick Access
    item {
      SettingsSectionCard(
        title = tr("Account & Quick Links", "الحساب والروابط السريعة", "هەژمار و بەشێن بلەز"),
        cardBg = cardBg,
        cardBorder = cardBorder,
      ) {
        if (userEmail.isNotBlank()) {
          SettingsValueRow(
            icon = Icons.Filled.Person,
            title = userDisplayName.ifBlank { userEmail },
            value = tr("Sign Out", "تسجيل الخروج", "دەرکەفتن"),
            valueColor = ElectricCrimson,
            trailingIcon = Icons.AutoMirrored.Filled.Logout,
            tag = "settings_account_signout",
            onClick = onSignOut,
          )
        } else {
          SettingsValueRow(
            icon = Icons.AutoMirrored.Filled.Login,
            title = tr("Sign In with Google", "تسجيل الدخول عبر Google", "چوونا ژوور ب Google"),
            value = null,
            trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            tag = "settings_account_signin",
            onClick = onSignInClick,
          )
        }
        HorizontalDivider(color = dividerColor, thickness = 1.dp)
        SettingsValueRow(
          icon = Icons.Filled.Favorite,
          title = tr("Favorites", "المفضلة", "دڵخواز"),
          value = "${uiState.favoriteChannels.size}",
          tag = "settings_open_favorites",
          onClick = { onNavigateTab(MainNavTab.FAVORITES) },
        )
        HorizontalDivider(color = dividerColor, thickness = 1.dp)
        SettingsValueRow(
          icon = Icons.Filled.Info,
          title = tr("About App", "حول التطبيق", "دەربارەیا بەرنامەی"),
          value = "v${BuildConfig.VERSION_NAME}",
          tag = "settings_open_about",
          onClick = { onNavigateTab(MainNavTab.ABOUT) },
        )
        if (uiState.isAdmin) {
          HorizontalDivider(color = dividerColor, thickness = 1.dp)
          SettingsValueRow(
            icon = Icons.Filled.AdminPanelSettings,
            title = tr("Admin Panel", "لوحة الإدارة", "پەنەلێ ڕێڤەبەری"),
            value = "VIP",
            valueColor = AmberGold,
            tag = "settings_open_admin",
            onClick = { onNavigateTab(MainNavTab.ADMIN) },
          )
        }
      }
    }

    // 0.5 Network Speed Test (HD / 4K Readiness Check)
    item(key = "settings_speed_test_widget") {
      NetworkSpeedTestWidget(
        language = uiState.language,
        cardBg = cardBg,
        cardBorder = cardBorder,
      )
    }

    // 1. General
    item {
      SettingsSectionCard(
        title = tr("General", "عام", "گشتی"),
        cardBg = cardBg,
        cardBorder = cardBorder,
      ) {
        SettingsSwitchRow(
          icon = Icons.Outlined.Notifications,
          title = tr("Live Event Notifications", "إشعارات الأحداث المباشرة", "ئاگاداریا یاریێن ڕاستەوخۆ"),
          checked = settings.liveEventNotifications,
          tag = "settings_live_notifications_switch",
          onCheckedChange = { enabled ->
            if (!enabled) {
              onSetLiveEventNotifications(false)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
              !SettingsSystemHelper.hasNotificationPermission(context)
            ) {
              notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
              onSetLiveEventNotifications(true)
              triggerLiveAlertIfApplicable()
            }
          },
        )
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)

        SettingsSwitchRow(
          icon = Icons.Outlined.ManageAccounts,
          title = tr("Parental Controls", "الرقابة الأبوية", "کۆنترۆڵا خێزانێ"),
          checked = settings.parentalControlsEnabled,
          tag = "settings_parental_controls_switch",
          onCheckedChange = { wantEnable ->
            parentalPinMode =
              if (wantEnable) ParentalPinMode.SET_PIN else ParentalPinMode.VERIFY_DISABLE
          },
        )
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)

        SettingsValueRow(
          icon = Icons.Outlined.Translate,
          title = tr("Select Language", "اختيار اللغة", "زمانێ بەرنامەی"),
          value = uiState.language.label,
          tag = "settings_select_language_row",
          onClick = { showLanguageDialog = true },
        )
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)

        SettingsValueRow(
          icon = Icons.Outlined.Brightness6,
          title = tr("Select Theme", "اختيار المظهر", "ڕووکارێ بەرنامەی"),
          value = settings.themeMode.localizedLabel(uiState.language),
          tag = "settings_select_theme_row",
          onClick = { showThemeDialog = true },
        )
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)

        SettingsValueRow(
          icon = Icons.Outlined.Refresh,
          title = tr("Check for Update", "التحقق من التحديثات", "پشکنینا نویکرنێ"),
          value = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
          tag = "settings_check_update_row",
          onClick = {
            val cfg = uiState.appUpdateConfig
            val hasUpdate =
              cfg.enabled &&
                cfg.downloadUrl.isNotBlank() &&
                cfg.latestVersionCode > BuildConfig.VERSION_CODE
            if (hasUpdate) {
              onOpenUpdateDialog(cfg)
            } else {
              onShowFeedback(
                tr(
                  en = "No update available. You have the latest version.",
                  ar = "لا يوجد تحديث متاح. لديك أحدث إصدار.",
                  ku = "چ نویکرن نینن. تە نووترین وەشان هەیە.",
                )
              )
            }
          },
        )
      }
    }

    // 2. VOD Settings
    item {
      SettingsSectionCard(
        title = tr("VOD Settings", "إعدادات الأفلام والمسلسلات", "ڕێکخستنا فلیمان"),
        cardBg = cardBg,
        cardBorder = cardBorder,
      ) {
        SettingsValueRow(
          icon = Icons.Outlined.Language,
          title = tr("Preferred Audio", "لغة الصوت المفضلة", "دەنگێ پەسەندکری"),
          value = settings.preferredAudioOption.label,
          tag = "settings_preferred_audio_row",
          onClick = { showAudioDialog = true },
        )
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)

        SettingsValueRow(
          icon = Icons.Outlined.ClosedCaption,
          title = tr("Preferred Subtitle", "لغة الترجمة المفضلة", "ژێرنڤیسێ پەسەندکری"),
          value = settings.preferredSubtitleOption.label,
          tag = "settings_preferred_subtitle_row",
          onClick = { showSubtitleDialog = true },
        )
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)

        SettingsValueRow(
          icon = Icons.Outlined.Subtitles,
          title = tr("Subtitle Styling", "تنسيق الترجمة", "ستایلێ ژێرنڤیسان"),
          value = null,
          tag = "settings_subtitle_styling_row",
          onClick = { showSubtitleStyleDialog = true },
        )
      }
    }

    // 3. Storage & Data
    item {
      SettingsSectionCard(
        title = tr("Storage & Data", "التخزين والبيانات", "کاش و داتا"),
        cardBg = cardBg,
        cardBorder = cardBorder,
      ) {
        SettingsValueRow(
          icon = Icons.Outlined.Sensors,
          title = tr("Refresh Channel List", "تحديث قائمة القنوات", "نویکرنا لیستا کەناڵان"),
          value = null,
          tag = "settings_refresh_channels_row",
          onClick = { onRefreshChannelList() },
        )
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)

        SettingsValueRow(
          icon = Icons.Outlined.DeleteSweep,
          title = tr("Clear Cache", "مسح ذاكرة التخزين المؤقت", "پاقژکرنا کاشێ"),
          value = SettingsSystemHelper.formatByteSize(cacheSizeBytes),
          tag = "settings_clear_cache_row",
          onClick = {
            scope.launch {
              cacheSizeBytes = SettingsSystemHelper.clearAppCache(context)
              onShowFeedback(
                tr("App cache cleared", "تم مسح ذاكرة التخزين المؤقت للتطبيق", "کاشێ بەرنامەی هاتە پاقژکرن")
              )
            }
          },
        )
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)

        SettingsValueRow(
          icon = Icons.Outlined.DeleteOutline,
          title = tr("Clear All Data", "مسح جميع البيانات", "ژێبرنا هەمی داتایان"),
          value = null,
          isDestructive = true,
          tag = "settings_clear_all_data_row",
          onClick = { showClearAllDialog = true },
        )
      }
    }

    // 4. Downloads
    item {
      SettingsSectionCard(
        title = tr("Downloads", "التنزيلات", "داگرتن"),
        cardBg = cardBg,
        cardBorder = cardBorder,
      ) {
        SettingsValueRow(
          icon = Icons.Outlined.Download,
          title = tr("Max Simultaneous Downloads", "الحد الأقصى للتنزيلات المتزامنة", "زۆرترین داگرتنا هەڤدەم"),
          value = "${settings.maxSimultaneousDownloads}",
          tag = "settings_max_downloads_row",
          onClick = { showMaxDownloadsDialog = true },
        )
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)

        SettingsSwitchRow(
          icon = Icons.Outlined.Wifi,
          title = tr("Download on Wi-Fi Only", "التنزيل عبر Wi-Fi فقط", "داگرتن ب تنێ ل سەر وایفایێ"),
          checked = settings.downloadOnWifiOnly,
          tag = "settings_wifi_only_switch",
          onCheckedChange = onSetWifiOnly,
        )
      }
    }

    // 5. Support & Community
    item {
      SettingsSectionCard(
        title = tr("Support & Community", "الدعم والمجتمع", "پشتەڤانی و جڤاک"),
        cardBg = cardBg,
        cardBorder = cardBorder,
      ) {
        SettingsValueRow(
          icon = Icons.Outlined.Public,
          title = tr("Website", "الموقع الإلكتروني", "ماڵپەڕ"),
          value = null,
          trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
          tag = "settings_website_row",
          onClick = { openExternalUrl(websiteUrl) },
        )
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)

        SettingsValueRow(
          icon = Icons.AutoMirrored.Filled.Send,
          title = tr("Telegram", "تيليجرام", "Telegram"),
          value = null,
          tag = "settings_telegram_row",
          onClick = { openExternalUrl(telegramUrl) },
        )
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)

        SettingsValueRow(
          icon = Icons.Outlined.PhoneAndroid,
          title = tr("Downloader code (Phone)", "رمز التحميل (الهاتف)", "کۆدێ داونلۆدەری (تەلەفۆن)"),
          value = AppSupportConstants.DOWNLOADER_CODE_PHONE,
          valueColor = Color(0xFF448AFF),
          trailingIcon = null,
          tag = "settings_downloader_code_phone_row",
          onClick = {
            SettingsSystemHelper.copyToClipboard(
              context = context,
              label = "Downloader code (Phone)",
              value = AppSupportConstants.DOWNLOADER_CODE_PHONE,
            )
            onShowFeedback(
              tr(
                en = "Phone code ${AppSupportConstants.DOWNLOADER_CODE_PHONE} copied",
                ar = "تم نسخ رمز الهاتف ${AppSupportConstants.DOWNLOADER_CODE_PHONE}",
                ku = "کۆدێ تەلەفۆنێ ${AppSupportConstants.DOWNLOADER_CODE_PHONE} هاتە کۆپیکرن",
              )
            )
          },
        )
        HorizontalDivider(color = dividerColor, thickness = 0.8.dp)

        SettingsValueRow(
          icon = Icons.Outlined.Tv,
          title = tr("Downloader code (TV)", "رمز التحميل (التلفاز)", "کۆدێ داونلۆدەری (تەلەڤزیۆن)"),
          value = AppSupportConstants.DOWNLOADER_CODE_TV,
          valueColor = Color(0xFF448AFF),
          trailingIcon = null,
          tag = "settings_downloader_code_tv_row",
          onClick = {
            SettingsSystemHelper.copyToClipboard(
              context = context,
              label = "Downloader code (TV)",
              value = AppSupportConstants.DOWNLOADER_CODE_TV,
            )
            onShowFeedback(
              tr(
                en = "TV code ${AppSupportConstants.DOWNLOADER_CODE_TV} copied",
                ar = "تم نسخ رمز التلفاز ${AppSupportConstants.DOWNLOADER_CODE_TV}",
                ku = "کۆدێ تەلەڤزیۆنێ ${AppSupportConstants.DOWNLOADER_CODE_TV} هاتە کۆپیکرن",
              )
            )
          },
        )
      }
    }
  }

  if (showLanguageDialog) {
    SelectLanguageDialog(
      currentLanguage = uiState.language,
      onSelect = onSetLanguage,
      onDismiss = { showLanguageDialog = false },
    )
  }

  if (showThemeDialog) {
    SelectThemeDialog(
      currentTheme = settings.themeMode,
      language = uiState.language,
      onSelect = onSetThemeMode,
      onDismiss = { showThemeDialog = false },
    )
  }

  if (showAudioDialog) {
    PreferredMediaLanguageDialog(
      title = tr("Preferred Audio", "لغة الصوت المفضلة", "دەنگێ پەسەندکری"),
      options = MediaLanguageOption.audioOptions,
      selectedCode = settings.preferredAudioCode,
      onSelect = { onSetPreferredAudio(it.code) },
      onDismiss = { showAudioDialog = false },
    )
  }

  if (showSubtitleDialog) {
    PreferredMediaLanguageDialog(
      title = tr("Preferred Subtitle", "لغة الترجمة المفضلة", "ژێرنڤیسێ پەسەندکری"),
      options = MediaLanguageOption.subtitleOptions,
      selectedCode = settings.preferredSubtitleCode,
      onSelect = { onSetPreferredSubtitle(it.code) },
      onDismiss = { showSubtitleDialog = false },
    )
  }

  if (showSubtitleStyleDialog) {
    AdvancedSubtitleSettingsDialog(
      initialStyle = settings.subtitleStyle,
      onSaveStyle = onSetSubtitleStyle,
      onDismiss = { showSubtitleStyleDialog = false },
    )
  }

  if (showMaxDownloadsDialog) {
    MaxDownloadsDialog(
      currentMax = settings.maxSimultaneousDownloads,
      language = uiState.language,
      onSelect = onSetMaxDownloads,
      onDismiss = { showMaxDownloadsDialog = false },
    )
  }

  val pinMode = parentalPinMode
  if (pinMode != null) {
    ParentalPinDialog(
      mode = pinMode,
      language = uiState.language,
      onConfirmPin = { entered ->
        if (pinMode == ParentalPinMode.SET_PIN) {
          onEnableParentalControls(entered)
          true
        } else {
          onDisableParentalControls(entered)
        }
      },
      onDismiss = { parentalPinMode = null },
    )
  }

  if (showClearAllDialog) {
    ClearAllDataDialog(
      language = uiState.language,
      onConfirm = {
        scope.launch {
          cacheSizeBytes = SettingsSystemHelper.clearAppCache(context)
        }
        onClearAllData()
      },
      onDismiss = { showClearAllDialog = false },
    )
  }
}

@Composable
private fun SettingsSectionCard(
  title: String,
  cardBg: Color,
  cardBorder: Color,
  content: @Composable ColumnScope.() -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = cardBg,
    border = BorderStroke(1.dp, cardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
        color = NeonPurple,
        modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 6.dp),
      )
      content()
      Spacer(modifier = Modifier.height(6.dp))
    }
  }
}

@Composable
private fun SettingsSwitchRow(
  icon: ImageVector,
  title: String,
  checked: Boolean,
  tag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  var focused by remember { mutableStateOf(false) }
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .heightIn(min = 54.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(if (focused) ElectricCrimson.copy(alpha = 0.16f) else Color.Transparent)
        .then(
          if (focused) Modifier.border(2.dp, Color.White, RoundedCornerShape(12.dp))
          else Modifier
        )
        .onFocusChanged { focused = it.isFocused }
        .clickable { onCheckedChange(!checked) }
        .padding(horizontal = 18.dp, vertical = 10.dp)
        .testTag(tag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.width(16.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    Spacer(modifier = Modifier.width(10.dp))
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = NeonPurple,
          uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
          uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    )
  }
}

@Composable
private fun SettingsValueRow(
  icon: ImageVector,
  title: String,
  value: String?,
  tag: String,
  isDestructive: Boolean = false,
  valueColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
  trailingIcon: ImageVector? = Icons.AutoMirrored.Filled.KeyboardArrowRight,
  onClick: () -> Unit,
) {
  val accentColor =
    if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
  val leadingColor =
    if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant

  var focused by remember { mutableStateOf(false) }
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .heightIn(min = 54.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(if (focused) ElectricCrimson.copy(alpha = 0.16f) else Color.Transparent)
        .then(
          if (focused) Modifier.border(2.dp, Color.White, RoundedCornerShape(12.dp))
          else Modifier
        )
        .onFocusChanged { focused = it.isFocused }
        .clickable { onClick() }
        .padding(horizontal = 18.dp, vertical = 12.dp)
        .testTag(tag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = leadingColor,
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.width(16.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
      color = accentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    if (!value.isNullOrBlank()) {
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = valueColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    if (trailingIcon != null) {
      Spacer(modifier = Modifier.width(8.dp))
      Icon(
        imageVector = trailingIcon,
        contentDescription = null,
        tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}
