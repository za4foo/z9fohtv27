package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.BuildConfig
import com.example.R
import com.example.model.AppIconsConfig
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.ChannelCategory
import com.example.model.DynamicAppIcon
import com.example.model.DynamicBrandLogo
import com.example.model.PromoSlide
import com.example.model.SocialAccountsConfig
import com.example.model.TvChannel
import com.example.model.VodItem
import com.example.model.toResolvedList
import com.example.ui.MainNavTab
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanSport
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Modern IPTV Top App Bar (OzTV Style)
 * Present across all screens: Hamburger Menu, Gradient App Title/Section, Search, Settings, Downloads.
 */
@Composable
fun ModernIptvTopBar(
  activeTab: MainNavTab,
  appIcons: AppIconsConfig = AppIconsConfig(),
  language: AppLanguage = AppLanguage.BADINI,
  onMenuClick: () -> Unit,
  onSearchClick: () -> Unit,
  onSettingsClick: () -> Unit,
  onDownloadClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val barBg = if (LocalIsDarkTheme.current) Color(0xFF0D0E12) else MaterialTheme.colorScheme.background
  val barContent = MaterialTheme.colorScheme.onBackground
  val hairlineColor = if (LocalIsDarkTheme.current) Color(0xFF1E202B) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

  Column(
    modifier = modifier.fillMaxWidth().background(barBg),
  ) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      // Left: Hamburger Menu and App Logo / Title
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(
          onClick = onMenuClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("top_menu_button"),
        ) {
          DynamicAppIcon(
            spec = appIcons.topMenu,
            defaultIcon = Icons.Filled.Menu,
            contentDescription = "Menu",
            tint = barContent,
            size = 25.dp,
          )
        }

        when (activeTab) {
          MainNavTab.HOME -> {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onMenuClick() }
                  .padding(vertical = 2.dp, horizontal = 4.dp),
            ) {
              DynamicBrandLogo(
                logoUrl = appIcons.appLogoUrl,
                modifier = Modifier.size(36.dp),
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "z9fohTV",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    letterSpacing = (-0.3).sp,
                  ),
                  color = barContent,
                  maxLines = 1,
                )
                Box(
                  modifier =
                    Modifier
                      .size(6.dp)
                      .clip(CircleShape)
                      .background(ElectricCrimson),
                )
              }
            }
          }
          MainNavTab.ADMIN -> {
            Text(
              text = activeTab.localizedLabel(language),
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, fontSize = 19.sp),
              color = AmberGold,
            )
          }
          else -> {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .width(3.5.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ElectricCrimson),
              )
              Text(
                text = activeTab.localizedLabel(language),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, fontSize = 19.sp),
                color = barContent,
              )
            }
          }
        }
      }

      // Right: Search, Settings, Downloads
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        IconButton(
          onClick = onSearchClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("top_search_action_button"),
        ) {
          DynamicAppIcon(
            spec = appIcons.topSearch,
            defaultIcon = Icons.Filled.Search,
            contentDescription = "Search",
            tint = barContent,
            size = 23.dp,
          )
        }

        IconButton(
          onClick = onSettingsClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("top_settings_action_button"),
        ) {
          DynamicAppIcon(
            spec = appIcons.topSettings,
            defaultIcon = Icons.Filled.Settings,
            contentDescription = "Settings",
            tint = if (activeTab == MainNavTab.SETTINGS) ElectricCrimson else barContent,
            size = 22.dp,
          )
        }

        IconButton(
          onClick = onDownloadClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("top_download_action_button"),
        ) {
          DynamicAppIcon(
            spec = appIcons.topDownload,
            defaultIcon = Icons.Filled.FileDownload,
            contentDescription = "Download & Updates",
            tint = barContent,
            size = 23.dp,
          )
        }
      }
    }
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(hairlineColor),
    )
  }
}

/**
 * Floating Translucent Capsule 6-Icon Bottom Navigation Pill
 * 1. Home
 * 2. Movies (Clapperboard)
 * 3. TV Shows (Film Reel)
 * 4. Live TV (TV with antennas)
 * 5. Events / Schedule (Star Calendar)
 * 6. Profile / Account & Settings
 */
@Composable
fun ModernIptvBottomDock(
  activeTab: MainNavTab,
  appIcons: AppIconsConfig = AppIconsConfig(),
  language: AppLanguage = AppLanguage.BADINI,
  activeColor: Color = ElectricCrimson,
  onSelectTab: (MainNavTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalIsDarkTheme.current
  val profileActive =
    activeTab == MainNavTab.SETTINGS ||
      activeTab == MainNavTab.FAVORITES ||
      activeTab == MainNavTab.ABOUT ||
      activeTab == MainNavTab.ADMIN

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.BottomCenter,
  ) {
    Surface(
      shape = RoundedCornerShape(50),
      color = Color.Transparent,
      shadowElevation = 0.dp,
      border =
        BorderStroke(
          width = 1.dp,
          color = if (isDark) Color(0xFF232634) else Color(0x22000000),
        ),
      modifier =
        Modifier
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .height(64.dp),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              brush =
                if (isDark) {
                  Brush.verticalGradient(
                    colors = listOf(Color(0xF511131A), Color(0xFA0C0D12)),
                  )
                } else {
                  Brush.verticalGradient(
                    colors = listOf(Color(0xF7FFFFFF), Color(0xF2F2F3F7)),
                  )
                },
            ),
      ) {
        Row(
          modifier =
            Modifier
              .fillMaxSize()
              .padding(horizontal = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          // 1. Home
          DockTabItem(
            title = MainNavTab.HOME.localizedLabel(language),
            selected = activeTab == MainNavTab.HOME,
            icon = NavDockIcons.HomeHouse,
            customSpec = appIcons.navHome,
            activeColor = activeColor,
            testTag = "nav_tab_home",
            onClick = { onSelectTab(MainNavTab.HOME) },
            modifier = Modifier.weight(1f),
          )

          // 2. Movies (Clapperboard)
          DockTabItem(
            title = MainNavTab.MOVIES.localizedLabel(language),
            selected = activeTab == MainNavTab.MOVIES,
            icon = Icons.Filled.Movie,
            customSpec = appIcons.navMovies,
            activeColor = activeColor,
            testTag = "nav_tab_movies",
            onClick = { onSelectTab(MainNavTab.MOVIES) },
            modifier = Modifier.weight(1f),
          )

          // 3. TV Shows (Film Reel)
          DockTabItem(
            title = MainNavTab.TV_SHOWS.localizedLabel(language),
            selected = activeTab == MainNavTab.TV_SHOWS,
            icon = NavDockIcons.FilmReel,
            customSpec = appIcons.navLibrary,
            activeColor = activeColor,
            testTag = "nav_tab_tv_shows",
            onClick = { onSelectTab(MainNavTab.TV_SHOWS) },
            modifier = Modifier.weight(1f),
          )

          // 4. Live TV (Retro TV)
          DockTabItem(
            title = MainNavTab.GUIDE.localizedLabel(language),
            selected = activeTab == MainNavTab.GUIDE,
            icon = NavDockIcons.RetroLiveTv,
            customSpec = appIcons.navLiveTv,
            activeColor = activeColor,
            testTag = "nav_tab_guide",
            onClick = { onSelectTab(MainNavTab.GUIDE) },
            modifier = Modifier.weight(1f),
          )

          // 5. Events (Star Calendar)
          DockTabItem(
            title = MainNavTab.MATCHES.localizedLabel(language),
            selected = activeTab == MainNavTab.MATCHES,
            icon = NavDockIcons.EventStarCalendar,
            customSpec = appIcons.navEvents,
            activeColor = activeColor,
            testTag = "nav_tab_matches",
            onClick = { onSelectTab(MainNavTab.MATCHES) },
            modifier = Modifier.weight(1f),
          )

          // 6. Profile / Account & Settings
          DockTabItem(
            title = MainNavTab.SETTINGS.localizedLabel(language),
            selected = profileActive,
            icon = if (profileActive) Icons.Filled.Person else Icons.Outlined.Person,
            customSpec = appIcons.topSettings,
            activeColor = activeColor,
            testTag = "nav_tab_profile",
            onClick = { onSelectTab(MainNavTab.SETTINGS) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun DockTabItem(
  title: String,
  selected: Boolean,
  icon: ImageVector,
  customSpec: String = "",
  activeColor: Color = ElectricCrimson,
  testTag: String = "",
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalIsDarkTheme.current
  val inactiveColor = if (isDark) Color(0xFFB3B8C8) else Color(0xFF424554)
  val contentColor by animateColorAsState(
    targetValue = if (selected) Color.White else inactiveColor,
    animationSpec = tween(70),
    label = "dock_icon_tint",
  )
  val iconScale by animateFloatAsState(
    targetValue = if (selected) 1.06f else 1f,
    animationSpec = tween(70),
    label = "dock_icon_scale",
  )
  val pillBg by animateColorAsState(
    targetValue =
      when {
        selected -> activeColor
        else -> Color.Transparent
      },
    animationSpec = tween(70),
    label = "dock_pill_bg",
  )

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .height(54.dp)
        .clip(CircleShape)
        .clickable { onClick() }
        .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier
          .size(width = 50.dp, height = 44.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(pillBg)
          .then(
            if (selected) {
              Modifier.border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.22f),
                shape = RoundedCornerShape(16.dp),
              )
            } else {
              Modifier
            },
          ),
      contentAlignment = Alignment.Center,
    ) {
      val iconMod =
        Modifier.graphicsLayer {
          scaleX = iconScale
          scaleY = iconScale
        }
      if (customSpec.isNotBlank()) {
        Box(modifier = iconMod) {
          DynamicAppIcon(
            spec = customSpec,
            defaultIcon = icon,
            contentDescription = title,
            tint = contentColor,
            size = 24.dp,
          )
        }
      } else {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = contentColor,
          modifier = iconMod.size(24.dp),
        )
      }
    }
  }
}

/**
 * Slide-in Modern IPTV Menu Drawer (OzTV Style)
 * Displays app branding, developer z9foh27, language switch, social channels, updates, admin access.
 */
@Composable
fun ModernIptvSideDrawer(
  isOpen: Boolean,
  onClose: () -> Unit,
  userDisplayName: String,
  userEmail: String,
  isAdmin: Boolean,
  currentLanguage: AppLanguage,
  socialAccounts: SocialAccountsConfig,
  appIcons: AppIconsConfig = AppIconsConfig(),
  onSelectLanguage: (AppLanguage) -> Unit,
  onNavigateTab: (MainNavTab) -> Unit,
  onOpenUpdateDownload: (String) -> Unit,
  onSignInClick: () -> Unit,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current

  fun openSocialLink(rawUrl: String) {
    val clean = rawUrl.trim()
    if (clean.startsWith("http://") || clean.startsWith("https://")) {
      runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean)).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
      }
    }
  }

  AnimatedVisibility(
    visible = isOpen,
    enter = fadeIn(tween(110)) + slideInHorizontally(animationSpec = tween(120), initialOffsetX = { -it }),
    exit = fadeOut(tween(90)) + slideOutHorizontally(animationSpec = tween(100), targetOffsetX = { -it }),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      // Backdrop scrim
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable { onClose() }
      )

      val resolvedSocials = remember(socialAccounts) { socialAccounts.toResolvedList() }

      // Drawer panel
      val isDark = LocalIsDarkTheme.current
      Surface(
        color = if (isDark) Color(0xFF0D0E12) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isDark) Color(0xFF1E202B) else MaterialTheme.colorScheme.outline),
        modifier =
          Modifier
            .fillMaxHeight()
            .widthIn(min = 280.dp, max = 340.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
      ) {
        LazyColumn(
          contentPadding = PaddingValues(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          // Header: Logo + App Name + Close
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                DynamicBrandLogo(
                  logoUrl = appIcons.appLogoUrl,
                  modifier = Modifier.size(48.dp),
                )
                Column {
                  Text(
                    text = "z9fohTV",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              IconButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }

          // Developer Credit Badge (z9foh27)
          item {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isDark) Color(0xFF17192A) else MaterialTheme.colorScheme.surfaceVariant,
              border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.45f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.WorkspacePremium,
                  contentDescription = null,
                  tint = AmberGold,
                  modifier = Modifier.size(24.dp),
                )
                Column {
                  Text(
                    text =
                      when (currentLanguage) {
                        AppLanguage.ARABIC -> "المطور: z9foh27"
                        AppLanguage.ENGLISH -> "Developer: z9foh27"
                        AppLanguage.BADINI, AppLanguage.SORANI -> "گەشەپێدەر: z9foh27"
                      },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text =
                      when (currentLanguage) {
                        AppLanguage.ARABIC -> "z9foh TV + Pro • النسخة العربية"
                        AppLanguage.ENGLISH -> "z9foh TV + Pro Edition"
                        AppLanguage.BADINI, AppLanguage.SORANI -> "z9foh TV + Pro Kurdish Edition"
                      },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          // Navigation Links
          item {
            val drawerStrings = remember(currentLanguage) { AppStrings.get(currentLanguage) }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              DrawerMenuRow(
                title = drawerStrings.home,
                icon = Icons.Filled.Home,
                customSpec = appIcons.navHome,
                onClick = {
                  onNavigateTab(MainNavTab.HOME)
                  onClose()
                },
              )
              DrawerMenuRow(
                title = drawerStrings.guide,
                icon = Icons.Filled.LiveTv,
                customSpec = appIcons.navLiveTv,
                onClick = {
                  onNavigateTab(MainNavTab.GUIDE)
                  onClose()
                },
              )
              DrawerMenuRow(
                title = drawerStrings.movies,
                icon = Icons.Filled.Movie,
                customSpec = appIcons.navMovies,
                onClick = {
                  onNavigateTab(MainNavTab.MOVIES)
                  onClose()
                },
              )
              DrawerMenuRow(
                title = drawerStrings.tvShows,
                icon = Icons.Filled.Tv,
                customSpec = appIcons.navLibrary,
                onClick = {
                  onNavigateTab(MainNavTab.TV_SHOWS)
                  onClose()
                },
              )
              DrawerMenuRow(
                title = drawerStrings.matchesHeader,
                icon = Icons.Filled.CalendarMonth,
                customSpec = appIcons.navEvents,
                onClick = {
                  onNavigateTab(MainNavTab.MATCHES)
                  onClose()
                },
              )
              DrawerMenuRow(
                title = drawerStrings.favorites,
                icon = Icons.Filled.Favorite,
                customSpec = appIcons.navFavorites,
                tint = Color(0xFFE91E63),
                onClick = {
                  onNavigateTab(MainNavTab.FAVORITES)
                  onClose()
                },
              )
              DrawerMenuRow(
                title = drawerStrings.about,
                icon = Icons.Filled.Info,
                customSpec = appIcons.navAbout,
                onClick = {
                  onNavigateTab(MainNavTab.ABOUT)
                  onClose()
                },
              )
              DrawerMenuRow(
                title = MainNavTab.SETTINGS.localizedLabel(currentLanguage),
                icon = Icons.Filled.Settings,
                customSpec = appIcons.topSettings,
                onClick = {
                  onNavigateTab(MainNavTab.SETTINGS)
                  onClose()
                },
              )
              if (isAdmin) {
                DrawerMenuRow(
                  title = drawerStrings.admin,
                  icon = Icons.Filled.AdminPanelSettings,
                  customSpec = appIcons.navAdmin,
                  tint = AmberGold,
                  onClick = {
                    onNavigateTab(MainNavTab.ADMIN)
                    onClose()
                  },
                )
              }
            }
          }

          // Language Selector
          item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(Icons.Filled.Language, contentDescription = null, tint = CyanSport, modifier = Modifier.size(18.dp))
                Text(
                  text = AppStrings.get(currentLanguage).selectLanguage,
                  style = MaterialTheme.typography.labelMedium,
                  color = TextSecondary,
                )
              }
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AppLanguage.entries.chunked(2).forEach { rowLangs ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    rowLangs.forEach { lang ->
                      val active = currentLanguage == lang
                      Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) NeonPurple else MidnightCard,
                        border = BorderStroke(1.dp, if (active) NeonPurple else Color(0xFF26283C)),
                        modifier =
                          Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectLanguage(lang) }
                            .testTag("drawer_lang_${lang.code}"),
                      ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                          Text(
                            text = lang.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                              fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                              fontSize = 11.5.sp,
                            ),
                            color = if (active) Color.White else TextSecondary,
                            textAlign = TextAlign.Center,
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

          // Social Accounts Row (If configured by admin)
          if (resolvedSocials.isNotEmpty()) {
            item {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = socialAccounts.sectionTitleKu.ifBlank { "پەیوەندی و سۆشیال میدیا" },
                  style = MaterialTheme.typography.labelMedium,
                  color = TextSecondary,
                )
                LazyRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  items(items = resolvedSocials, key = { it.platform.name }) { acc ->
                    SocialBadgeButton(
                      label = acc.platform.label,
                      color = Color(acc.platform.accentHex),
                    ) {
                      openSocialLink(acc.url)
                    }
                  }
                }
              }
            }
          }

          // Account Sign In / Sign Out
          item {
            if (userEmail.isNotBlank()) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF141624),
                border = BorderStroke(1.dp, Color(0xFF222438)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = userDisplayName.ifBlank { "User" },
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                      color = TextPrimary,
                    )
                    Text(
                      text = userEmail,
                      style = MaterialTheme.typography.bodySmall,
                      color = TextMuted,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.Logout,
                      contentDescription = "Sign Out",
                      tint = Color(0xFFFF5252),
                    )
                  }
                }
              }
            } else {
              Button(
                onClick = onSignInClick,
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp),
              ) {
                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = AppStrings.get(currentLanguage).signInGoogle,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DrawerMenuRow(
  title: String,
  icon: ImageVector,
  customSpec: String = "",
  tint: Color = MaterialTheme.colorScheme.onSurface,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier =
      Modifier
        .fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable { onClick() },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        DynamicAppIcon(
          spec = customSpec,
          defaultIcon = icon,
          contentDescription = null,
          tint = tint,
          size = 20.dp,
        )
        Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun SocialBadgeButton(
  label: String,
  color: Color,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = color.copy(alpha = 0.16f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
    modifier =
      Modifier
        .clip(RoundedCornerShape(10.dp))
        .clickable { onClick() },
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = color,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
    )
  }
}

/**
 * Hero Cinematic Banner (Screenshot 4 & 2)
 * Full-width backdrop banner with floating poster on the left, title, metadata ("Movie • ★ 6 • 2026"),
 * and PLAY / Favorite action buttons.
 */
@Composable
fun HeroCinematicBanner(
  title: String,
  subtitle: String,
  backdropUrl: String?,
  posterUrl: String?,
  rating: Double = 6.0,
  year: String = "2026",
  isFavorite: Boolean = false,
  pageCount: Int = 5,
  currentPage: Int = 0,
  onPlayClick: () -> Unit,
  onFavoriteClick: () -> Unit,
  modifier: Modifier = Modifier,
  showDots: Boolean = true,
) {
  val isLowRamOrTv = com.example.util.rememberIsLowRamOrTvDevice()
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(256.dp)
          .clip(RoundedCornerShape(18.dp))
          .background(Color(0xFF0D0E12))
          .border(1.dp, Color(0xFF1E202B), RoundedCornerShape(18.dp)),
    ) {
      val context = LocalContext.current
      val backdropData = backdropUrl ?: posterUrl
      val backdropRequest =
        remember(backdropData, context, isLowRamOrTv) {
          ImageRequest.Builder(context)
            .data(backdropData)
            .size(if (isLowRamOrTv) 640 else 960, if (isLowRamOrTv) 360 else 540)
            .precision(Precision.INEXACT)
            .crossfade(true)
            .build()
        }
      AsyncImage(
        model = backdropRequest,
        contentDescription = title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )

      // Smooth left-to-right & bottom-to-top obsidian vignette gradient
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.horizontalGradient(
                0.0f to Color(0xCC08090E),
                0.5f to Color(0x5508090E),
                1.0f to Color.Transparent,
              )
            )
      )
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0.0f to Color.Transparent,
                0.42f to Color(0x7008090E),
                0.78f to Color(0xE808090E),
                1.0f to Color(0xFF08090E),
              )
            )
      )

      // Top-right Rating Pill
      if (rating > 0.0) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xCC0D0E12),
          border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
          modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Star,
              contentDescription = null,
              tint = AmberGold,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = String.format(java.util.Locale.US, "%.1f", rating),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
          }
        }
      }

      // Content row at bottom
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .align(Alignment.BottomStart)
            .padding(14.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Floating poster thumbnail
        Surface(
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
          modifier =
            Modifier
              .width(80.dp)
              .height(114.dp)
              .clip(RoundedCornerShape(12.dp)),
        ) {
          val posterData = posterUrl ?: backdropUrl
          val posterRequest =
            remember(posterData, context) {
              ImageRequest.Builder(context)
                .data(posterData)
                .size(220, 320)
                .precision(Precision.INEXACT)
                .crossfade(false)
                .build()
            }
          AsyncImage(
            model = posterRequest,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }

        // Details and actions
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Black,
              fontSize = 18.sp,
              lineHeight = 22.sp,
            ),
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = ElectricCrimson.copy(alpha = 0.22f),
              border = BorderStroke(1.dp, ElectricCrimson.copy(alpha = 0.55f)),
            ) {
              Text(
                text = subtitle.ifBlank { "HD" },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }
            if (year.isNotBlank()) {
              Text(
                text = year,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = TextSecondary,
              )
            }
          }

          // Action Buttons: Crimson PLAY Pill Button + Glass Heart Button
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            var playFocused by remember { mutableStateOf(false) }
            val playScale by animateFloatAsState(
              targetValue = if (playFocused && !isLowRamOrTv) 1.05f else 1f,
              animationSpec = tween(140),
              label = "hero_play_scale",
            )
            Surface(
              shape = RoundedCornerShape(50.dp),
              color = ElectricCrimson,
              border = if (playFocused) BorderStroke(2.dp, Color.White) else null,
              modifier =
                (if (!isLowRamOrTv) {
                  Modifier.graphicsLayer {
                    scaleX = playScale
                    scaleY = playScale
                  }
                } else {
                  Modifier
                })
                  .minimumInteractiveComponentSize()
                  .height(40.dp)
                  .clip(RoundedCornerShape(50.dp))
                  .onFocusChanged { playFocused = it.isFocused }
                  .clickable { onPlayClick() }
                  .testTag("hero_play_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.PlayArrow,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "PLAY",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
            }

            var favFocused by remember { mutableStateOf(false) }
            val favScale by animateFloatAsState(
              targetValue = if (favFocused && !isLowRamOrTv) 1.06f else 1f,
              animationSpec = tween(140),
              label = "hero_fav_scale",
            )
            Surface(
              shape = CircleShape,
              color = if (isFavorite) ElectricCrimson.copy(alpha = 0.25f) else Color(0x6613151E),
              border =
                BorderStroke(
                  width = if (favFocused) 2.dp else 1.dp,
                  color =
                    when {
                      favFocused -> Color.White
                      isFavorite -> ElectricCrimson
                      else -> Color(0x44FFFFFF)
                    },
                ),
              modifier =
                (if (!isLowRamOrTv) {
                  Modifier.graphicsLayer {
                    scaleX = favScale
                    scaleY = favScale
                  }
                } else {
                  Modifier
                })
                  .minimumInteractiveComponentSize()
                  .size(40.dp)
                  .clip(CircleShape)
                  .onFocusChanged { favFocused = it.isFocused }
                  .clickable { onFavoriteClick() }
                  .testTag("hero_fav_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                  contentDescription = "Favorite",
                  tint = if (isFavorite) ElectricCrimson else Color.White,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }
    }

    if (showDots && pageCount > 1) {
      // Pager dots indicator
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
      repeat(pageCount) { idx ->
        val active = idx == currentPage
        Box(
          modifier =
            Modifier
              .padding(horizontal = 3.dp)
              .height(5.dp)
              .width(if (active) 16.dp else 5.dp)
              .clip(CircleShape)
              .background(if (active) Color.White else Color.White.copy(alpha = 0.35f))
        )
      }
      }
    }
  }
}

/**
 * Circular Channel Card (Screenshot 4 Live TV horizontal row)
 * Big circular channel emblem centered, channel name below in bold white.
 */
@Composable
fun CircularChannelCard(
  channel: TvChannel,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (isFocused) 1.07f else 1f,
    animationSpec = tween(75),
    label = "circular_channel_scale",
  )

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isFocused) Color(0xFF1F171C) else Color(0xFF13151E),
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color = if (isFocused) Color.White else Color(0xFF1E202B),
      ),
    modifier =
      modifier
        .then(
          if (scale != 1f) {
            Modifier.graphicsLayer {
              scaleX = scale
              scaleY = scale
            }
          } else {
            Modifier
          }
        )
        .width(108.dp)
        .height(116.dp)
        .clip(RoundedCornerShape(18.dp))
        .onFocusChanged { isFocused = it.isFocused }
        .clickable { onClick() }
        .testTag("circular_channel_${channel.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      // Circular logo badge
      Box(
        modifier =
          Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.dp, Color(0x33FFFFFF), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        if (!channel.logoUrl.isNullOrBlank()) {
          val context = LocalContext.current
          var loadFailed by remember(channel.logoUrl) { mutableStateOf(false) }
          if (loadFailed) {
            Text(
              text = channel.name.take(2).uppercase(),
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
              color = Color(channel.accentColorHex),
            )
          } else {
            val request =
              remember(channel.logoUrl, context) {
                ImageRequest.Builder(context)
                  .data(channel.logoUrl)
                  .size(104, 104)
                  .precision(Precision.INEXACT)
                  .crossfade(false)
                  .build()
              }
            AsyncImage(
              model = request,
              contentDescription = channel.name,
              contentScale = ContentScale.Fit,
              onError = { loadFailed = true },
              modifier = Modifier.size(38.dp),
            )
          }
        } else if (channel.category == ChannelCategory.UHD_4K) {
          Image(
            painter = painterResource(id = R.drawable.logo_4k_uhd),
            contentDescription = channel.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        } else if (channel.category == ChannelCategory.OSN) {
          Image(
            painter = painterResource(id = R.drawable.logo_osn),
            contentDescription = channel.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          Text(
            text = channel.name.take(2).uppercase(),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = Color(channel.accentColorHex),
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = channel.nameKu.ifBlank { channel.name },
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

/**
 * Trending VOD Poster Card (Screenshot 4 & 2)
 * Vertical poster with star rating badge top right ("★ 6"), year badge bottom left ("2026").
 */
@Composable
fun TrendingVodCard(
  item: VodItem,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  progressFraction: Float? = null,
) {
  var isFocused by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (isFocused) 1.05f else 1f,
    animationSpec = tween(75),
    label = "vod_card_scale",
  )

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (isFocused) Color(0xFF1F171C) else Color(0xFF13151E),
    border =
      BorderStroke(
        width = if (isFocused) 2.dp else 1.dp,
        color = if (isFocused) Color.White else Color(0xFF1E202B),
      ),
    modifier =
      modifier
        .then(
          if (scale != 1f) {
            Modifier.graphicsLayer {
              scaleX = scale
              scaleY = scale
            }
          } else {
            Modifier
          }
        )
        .clip(RoundedCornerShape(12.dp))
        .onFocusChanged { isFocused = it.isFocused }
        .clickable { onClick() }
        .testTag("trending_vod_${item.id}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .aspectRatio(0.67f)
            .background(Color(0xFF171923)),
      ) {
        val context = LocalContext.current
        val posterData = item.posterUrl ?: item.backdropUrl
        val request =
          remember(posterData, context) {
            ImageRequest.Builder(context)
              .data(posterData)
              .size(220, 320)
              .precision(Precision.INEXACT)
              .crossfade(false)
              .build()
          }
        AsyncImage(
          model = request,
          contentDescription = item.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )

        // Crimson quality badge top-left
        if (item.qualityBadge.isNotBlank()) {
          Box(
            modifier =
              Modifier
                .align(Alignment.TopStart)
                .padding(5.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(ElectricCrimson.copy(alpha = 0.92f))
                .padding(horizontal = 5.dp, vertical = 2.dp),
          ) {
            Text(
              text = item.qualityBadge,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
              ),
              color = Color.White,
            )
          }
        }

        // Rating badge top right (e.g. ★ 8.2)
        if (item.rating > 0.0) {
          Row(
            modifier =
              Modifier
                .align(Alignment.TopEnd)
                .padding(5.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xCC0A0B0F))
                .padding(horizontal = 5.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Star,
              contentDescription = null,
              tint = AmberGold,
              modifier = Modifier.size(10.dp),
            )
            Text(
              text = String.format(java.util.Locale.US, "%.1f", item.rating),
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
              ),
              color = Color.White,
            )
          }
        }

        if (progressFraction != null && progressFraction > 0.02f) {
          Box(
            modifier =
              Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(3.5.dp)
                .background(Color.White.copy(alpha = 0.24f)),
          ) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                  .height(3.5.dp)
                  .background(ElectricCrimson),
            )
          }
        }
      }

      // Title + year footer
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = item.titleKu.ifBlank { item.title },
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp),
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (item.year.isNotBlank()) {
          Text(
            text = item.year,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = TextSecondary,
            maxLines = 1,
          )
        }
      }
    }
  }
}
