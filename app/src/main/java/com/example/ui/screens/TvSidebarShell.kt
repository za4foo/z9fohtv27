package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import android.view.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.model.AppIconsConfig
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.DynamicAppIcon
import com.example.model.DynamicBrandLogo
import com.example.ui.MainNavTab
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.TextSecondary

internal val TvSidebarBg = Color(0xFF0D0E12)
internal val TvSidebarBorder = Color(0xFF1E202B)
internal val TvSidebarPillActive = ElectricCrimson
internal val TvSidebarPillFocusedIdle = Color(0xFF1C1F2B)

private sealed interface TvSidebarEntry {
  val id: String
  val defaultIcon: ImageVector

  data class Tab(val tab: MainNavTab, override val defaultIcon: ImageVector) : TvSidebarEntry {
    override val id: String = tab.name.lowercase()
  }

  data object Search : TvSidebarEntry {
    override val id: String = "search"
    override val defaultIcon: ImageVector = Icons.Filled.Search
  }
}

@Composable
internal fun TvSidebarShell(
  activeTab: MainNavTab,
  isSearchOpen: Boolean,
  isAdmin: Boolean,
  language: AppLanguage,
  appIcons: AppIconsConfig,
  activeItemFocusRequester: FocusRequester,
  onSelectTab: (MainNavTab) -> Unit,
  onOpenSearch: () -> Unit,
  onMoveFocusRightToContent: (() -> Boolean)? = null,
  modifier: Modifier = Modifier,
) {
  val strings = remember(language) { AppStrings.get(language) }
  val entries =
    remember(isAdmin) {
      buildList {
        add(TvSidebarEntry.Tab(MainNavTab.HOME, Icons.Filled.Home))
        add(TvSidebarEntry.Tab(MainNavTab.MOVIES, Icons.Filled.Movie))
        add(TvSidebarEntry.Tab(MainNavTab.TV_SHOWS, Icons.Filled.Tv))
        add(TvSidebarEntry.Tab(MainNavTab.GUIDE, Icons.Filled.LiveTv))
        add(TvSidebarEntry.Tab(MainNavTab.MATCHES, Icons.Filled.CalendarMonth))
        add(TvSidebarEntry.Tab(MainNavTab.FAVORITES, Icons.Filled.Favorite))
        add(TvSidebarEntry.Search)
        add(TvSidebarEntry.Tab(MainNavTab.SETTINGS, Icons.Filled.Settings))
        if (isAdmin) {
          add(TvSidebarEntry.Tab(MainNavTab.ADMIN, Icons.Filled.AdminPanelSettings))
        }
      }
    }

  val searchLabel =
    when (language) {
      AppLanguage.ENGLISH -> "Search"
      AppLanguage.ARABIC -> "بحث"
      AppLanguage.SORANI -> "گەڕان"
      AppLanguage.BADINI -> "لێگەریان"
    }

  val tvSeriesLabel =
    when (language) {
      AppLanguage.ENGLISH -> "TV Shows"
      AppLanguage.ARABIC -> "المسلسلات"
      AppLanguage.SORANI -> "زنجیرەکان"
      AppLanguage.BADINI -> "زنجیرە"
    }

  Row(modifier = modifier.fillMaxHeight()) {
    Column(
      modifier =
        Modifier
          .width(204.dp)
          .fillMaxHeight()
          .background(TvSidebarBg)
          .statusBarsPadding()
          .padding(horizontal = 12.dp, vertical = 14.dp)
          .focusGroup()
          .testTag("tv_sidebar_shell"),
    ) {
      // Brand Header
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        DynamicBrandLogo(
          logoUrl = appIcons.appLogoUrl,
          modifier = Modifier.size(38.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Text(
              text = "z9fohTV",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                letterSpacing = (-0.3).sp,
              ),
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Box(
              modifier =
                Modifier
                  .size(6.dp)
                  .clip(CircleShape)
                  .background(TvSidebarPillActive),
            )
          }
          Text(
            text =
              when (language) {
                AppLanguage.ENGLISH -> "TV Edition"
                AppLanguage.ARABIC -> "نسخة التلفاز"
                else -> "نسخا تەلەفزیۆنێ"
              },
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 10.sp,
              fontWeight = FontWeight.Medium,
            ),
            color = TextSecondary.copy(alpha = 0.78f),
            maxLines = 1,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      HorizontalDivider(color = TvSidebarBorder, thickness = 1.dp)
      Spacer(modifier = Modifier.height(12.dp))

      // Scrollable menu list so short TV boxes never clip Settings/Admin
      Column(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        entries.forEach { entry ->
          val isSelected =
            when (entry) {
              TvSidebarEntry.Search -> isSearchOpen
              is TvSidebarEntry.Tab -> !isSearchOpen && activeTab == entry.tab
            }
          val label =
            when (entry) {
              TvSidebarEntry.Search -> searchLabel
              is TvSidebarEntry.Tab ->
                when (entry.tab) {
                  MainNavTab.HOME -> strings.home
                  MainNavTab.MOVIES -> strings.movies
                  MainNavTab.TV_SHOWS -> tvSeriesLabel
                  MainNavTab.GUIDE -> strings.guide
                  MainNavTab.MATCHES -> strings.matches
                  MainNavTab.FAVORITES -> strings.favorites
                  MainNavTab.SETTINGS ->
                    when (language) {
                      AppLanguage.ENGLISH -> "Settings"
                      AppLanguage.ARABIC -> "الإعدادات"
                      else -> "ڕێکخستن"
                    }
                  MainNavTab.ADMIN -> strings.admin
                  MainNavTab.ABOUT -> strings.about
                }
            }
          val customIconSpec =
            when (entry) {
              TvSidebarEntry.Search -> appIcons.topSearch
              is TvSidebarEntry.Tab ->
                when (entry.tab) {
                  MainNavTab.HOME -> appIcons.navHome
                  MainNavTab.MOVIES -> appIcons.navMovies
                  MainNavTab.TV_SHOWS -> appIcons.navLibrary
                  MainNavTab.GUIDE -> appIcons.navLiveTv
                  MainNavTab.MATCHES -> appIcons.navEvents
                  MainNavTab.FAVORITES -> appIcons.navFavorites
                  MainNavTab.ABOUT -> appIcons.navAbout
                  MainNavTab.SETTINGS -> appIcons.topSettings
                  MainNavTab.ADMIN -> appIcons.navAdmin
                }
            }
          val isAdminEntry = entry is TvSidebarEntry.Tab && entry.tab == MainNavTab.ADMIN

          var focused by remember { mutableStateOf(false) }

          val containerColor =
            when {
              isSelected -> TvSidebarPillActive
              focused -> TvSidebarPillFocusedIdle
              else -> Color.Transparent
            }
          val contentTint =
            when {
              isSelected -> Color.White
              focused -> Color.White
              isAdminEntry -> AmberGold
              else -> Color(0xFFB3B8C8)
            }
          val borderStroke =
            when {
              focused -> BorderStroke(2.dp, Color.White)
              isSelected -> BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
              else -> null
            }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = containerColor,
            border = borderStroke,
            modifier =
              Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .then(
                  if (isSelected) Modifier.focusRequester(activeItemFocusRequester) else Modifier
                )
                .clip(RoundedCornerShape(12.dp))
                .onFocusChanged { focused = it.isFocused }
                .onPreviewKeyEvent { event ->
                  if (event.type == KeyEventType.KeyDown) {
                    when (event.nativeKeyEvent.keyCode) {
                      KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (onMoveFocusRightToContent != null) {
                          onMoveFocusRightToContent()
                        } else {
                          false
                        }
                      }
                      KeyEvent.KEYCODE_DPAD_LEFT -> true
                      else -> false
                    }
                  } else {
                    false
                  }
                }
                .clickable {
                  when (entry) {
                    TvSidebarEntry.Search -> onOpenSearch()
                    is TvSidebarEntry.Tab -> {
                      if (isSelected && onMoveFocusRightToContent != null) {
                        onMoveFocusRightToContent()
                      } else {
                        onSelectTab(entry.tab)
                      }
                    }
                  }
                }
                .testTag("tv_sidebar_${entry.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              if (customIconSpec.isNotBlank()) {
                DynamicAppIcon(
                  spec = customIconSpec,
                  defaultIcon = entry.defaultIcon,
                  contentDescription = label,
                  tint = contentTint,
                  size = 21.dp,
                )
              } else {
                Icon(
                  imageVector = entry.defaultIcon,
                  contentDescription = label,
                  tint = contentTint,
                  modifier = Modifier.size(21.dp),
                )
              }
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                  fontSize = 14.sp,
                  fontWeight = if (isSelected || focused) FontWeight.Bold else FontWeight.Medium,
                ),
                color = contentTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
              Brush.horizontalGradient(
                listOf(Color(0xFF151720), Color(0xFF11131A))
              )
            )
            .border(1.dp, TvSidebarBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
      ) {
        Text(
          text = "z9fohTV • v${BuildConfig.VERSION_NAME}",
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
          ),
          color = TextSecondary.copy(alpha = 0.72f),
          maxLines = 1,
        )
      }
    }

    VerticalDivider(color = TvSidebarBorder, thickness = 1.dp)
  }
}
