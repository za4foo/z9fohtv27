package com.example.model

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.R

/**
 * Global Admin-editable App Icons Configuration (/app_config/icons).
 * Each icon field stores:
 *  - "" (empty): use the app's built-in default icon
 *  - "icon:<key>": use one of the curated Material icon presets from AppIconPresets
 *  - "https://..." or "http://...": render a custom remote PNG/JPG/WebP icon image via Coil
 */
data class AppIconsConfig(
  val appLogoUrl: String = "",
  val topMenu: String = "",
  val topSearch: String = "",
  val topSettings: String = "",
  val topDownload: String = "",
  val navHome: String = "",
  val navLiveTv: String = "",
  val navMovies: String = "",
  val navEvents: String = "",
  val navLibrary: String = "",
  val navFavorites: String = "",
  val navAbout: String = "",
  val navAdmin: String = "",
  val catAll: String = "",
  val catFavorites: String = "",
  val catKurdish: String = "",
  val catLocal: String = "",
  val catSports: String = "",
  val catBeinSports: String = "",
  val catAlwanSport: String = "",
  val catSoloSport: String = "",
  val catKurdSport: String = "",
  val catKurdMovies: String = "",
  val catBeinEnt: String = "",
  val catMbc: String = "",
  val catMovie: String = "",
  val catQuran: String = "",
  val catKids: String = "",
  val catTurkish: String = "",
  val cat4kUhd: String = "",
  val catOsn: String = "",
  val catInternational: String = "",
) {
  fun categorySpecFor(category: ChannelCategory): String =
    when (category) {
      ChannelCategory.ALL -> catAll
      ChannelCategory.FAVORITES -> catFavorites
      ChannelCategory.KURDISH -> catKurdish
      ChannelCategory.LOCAL -> catLocal
      ChannelCategory.SPORTS -> catSports
      ChannelCategory.BEIN_SPORTS -> catBeinSports
      ChannelCategory.ALWAN_SPORT -> catAlwanSport
      ChannelCategory.SOLO_SPORT -> catSoloSport
      ChannelCategory.KURD_SPORT -> catKurdSport
      ChannelCategory.KURD_MOVIES -> catKurdMovies
      ChannelCategory.BEIN_ENTERTAINMENT -> catBeinEnt
      ChannelCategory.MBC -> catMbc
      ChannelCategory.MOVIE -> catMovie
      ChannelCategory.QURAN -> catQuran
      ChannelCategory.KIDS -> catKids
      ChannelCategory.TURKISH -> catTurkish
      ChannelCategory.UHD_4K -> cat4kUhd
      ChannelCategory.OSN -> catOsn
      ChannelCategory.INTERNATIONAL -> catInternational
    }

  fun customizedCount(): Int =
    listOf(
      appLogoUrl,
      topMenu,
      topSearch,
      topSettings,
      topDownload,
      navHome,
      navLiveTv,
      navMovies,
      navEvents,
      navFavorites,
      navAbout,
      navAdmin,
      catAll,
      catFavorites,
      catKurdish,
      catLocal,
      catSports,
      catBeinSports,
      catAlwanSport,
      catSoloSport,
      catKurdSport,
      catKurdMovies,
      catBeinEnt,
      catMbc,
      catMovie,
      catQuran,
      catKids,
      catTurkish,
      cat4kUhd,
      catOsn,
      catInternational,
    ).count { it.isNotBlank() }
}

enum class AppIconGroup(val labelKu: String) {
  BRAND_AND_TOP("سەرێ شاشێ و مینیۆ"),
  NAVIGATION("بەشێن سەرەکی"),
  CATEGORIES("پۆلینێن کەناڵا"),
}

enum class AppIconSlot(
  val key: String,
  val group: AppIconGroup,
  val titleKu: String,
  val subtitleKu: String,
  val defaultIcon: ImageVector,
  val isLogoImageOnly: Boolean = false,
) {
  APP_LOGO(
    key = "appLogoUrl",
    group = AppIconGroup.BRAND_AND_TOP,
    titleKu = "لۆگۆیا سەرەکییا بەرنامەی",
    subtitleKu = "ئایکۆنێ ل تەنشت z9fohTV ل سەرێ شاشێ و د مینیۆیێ دا",
    defaultIcon = Icons.Filled.LiveTv,
    isLogoImageOnly = true,
  ),
  TOP_MENU(
    key = "topMenu",
    group = AppIconGroup.BRAND_AND_TOP,
    titleKu = "ئایکۆنێ مینیۆیێ (Menu)",
    subtitleKu = "دوگمەیا ڤەکرنا مینیۆیا لایێ چەپێ",
    defaultIcon = Icons.Filled.Menu,
  ),
  TOP_SEARCH(
    key = "topSearch",
    group = AppIconGroup.BRAND_AND_TOP,
    titleKu = "ئایکۆنێ لێگەریانێ (Search)",
    subtitleKu = "ئایکۆنێ گەڕانێ ل سەرێ شاشێ",
    defaultIcon = Icons.Filled.Search,
  ),
  TOP_SETTINGS(
    key = "topSettings",
    group = AppIconGroup.BRAND_AND_TOP,
    titleKu = "ئایکۆنێ ڕێکخستنێ (Settings)",
    subtitleKu = "ئایکۆنێ سێتینگ ل سەرێ شاشێ",
    defaultIcon = Icons.Filled.Settings,
  ),
  TOP_DOWNLOAD(
    key = "topDownload",
    group = AppIconGroup.BRAND_AND_TOP,
    titleKu = "ئایکۆنێ داگرتنێ (Download)",
    subtitleKu = "ئایکۆنێ نویکرن و داگرتنێ ل سەرێ شاشێ",
    defaultIcon = Icons.Filled.FileDownload,
  ),
  NAV_HOME(
    key = "navHome",
    group = AppIconGroup.NAVIGATION,
    titleKu = "ئایکۆنێ Home (سەرەکی)",
    subtitleKu = "ل بنێ شاشێ و د مینیۆیێ دا",
    defaultIcon = Icons.Filled.Home,
  ),
  NAV_LIVE_TV(
    key = "navLiveTv",
    group = AppIconGroup.NAVIGATION,
    titleKu = "ئایکۆنێ Live TV (کەناڵ)",
    subtitleKu = "ل بنێ شاشێ و د مینیۆیێ دا",
    defaultIcon = Icons.Filled.LiveTv,
  ),
  NAV_MOVIES(
    key = "navMovies",
    group = AppIconGroup.NAVIGATION,
    titleKu = "ئایکۆنێ Movies (فلم)",
    subtitleKu = "ل بنێ شاشێ و د مینیۆیێ دا",
    defaultIcon = Icons.Filled.Explore,
  ),
  NAV_EVENTS(
    key = "navEvents",
    group = AppIconGroup.NAVIGATION,
    titleKu = "ئایکۆنێ Events (یاری)",
    subtitleKu = "ل بنێ شاشێ و د مینیۆیێ دا",
    defaultIcon = Icons.Filled.CalendarMonth,
  ),
  NAV_LIBRARY(
    key = "navLibrary",
    group = AppIconGroup.NAVIGATION,
    titleKu = "ئایکۆنێ Library (زێدەتر)",
    subtitleKu = "دوگمەیا پتر ل بنێ شاشێ",
    defaultIcon = Icons.Filled.GridView,
  ),
  NAV_FAVORITES(
    key = "navFavorites",
    group = AppIconGroup.NAVIGATION,
    titleKu = "ئایکۆنێ دڵخواز (Favorites)",
    subtitleKu = "د مینیۆیێ دا",
    defaultIcon = Icons.Filled.Favorite,
  ),
  NAV_ABOUT(
    key = "navAbout",
    group = AppIconGroup.NAVIGATION,
    titleKu = "ئایکۆنێ دەربارە (About)",
    subtitleKu = "د مینیۆیێ دا",
    defaultIcon = Icons.Filled.Info,
  ),
  NAV_ADMIN(
    key = "navAdmin",
    group = AppIconGroup.NAVIGATION,
    titleKu = "ئایکۆنێ ڕێڤەبەر (Admin)",
    subtitleKu = "د مینیۆیێ دا",
    defaultIcon = Icons.Filled.AdminPanelSettings,
  ),
  CAT_ALL(
    key = "catAll",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا هەمی کەناڵا (All)",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.Podcasts,
  ),
  CAT_FAVORITES(
    key = "catFavorites",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا دڵخواز (Favorites)",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.Favorite,
  ),
  CAT_KURDISH(
    key = "catKurdish",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا کوردی (Kurdish)",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.LiveTv,
  ),
  CAT_LOCAL(
    key = "catLocal",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا کوردی نافخۆیی (Kurdish Local)",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.Tv,
  ),
  CAT_SPORTS(
    key = "catSports",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا وەرزشی (Sports)",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.SportsSoccer,
  ),
  CAT_BEIN_SPORTS(
    key = "catBeinSports",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا beIN Sports",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.SportsSoccer,
  ),
  CAT_ALWAN_SPORT(
    key = "catAlwanSport",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا Alwan Sport",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.SportsSoccer,
  ),
  CAT_SOLO_SPORT(
    key = "catSoloSport",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا Solo Sport",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.SportsSoccer,
  ),
  CAT_KURD_SPORT(
    key = "catKurdSport",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا Kurd Sport",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.SportsSoccer,
  ),
  CAT_KURD_MOVIES(
    key = "catKurdMovies",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا Kurd Movies",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.Movie,
  ),
  CAT_BEIN_ENT(
    key = "catBeinEnt",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا beIN Entertainment",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.Movie,
  ),
  CAT_MBC(
    key = "catMbc",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا MBC",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.Tv,
  ),
  CAT_MOVIE(
    key = "catMovie",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا Movie (کەناڵێن فلمان)",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.Movie,
  ),
  CAT_QURAN(
    key = "catQuran",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا قورئان (Quran)",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.AutoMirrored.Filled.MenuBook,
  ),
  CAT_KIDS(
    key = "catKids",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا زارۆکان (Kids)",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.ChildCare,
  ),
  CAT_TURKISH(
    key = "catTurkish",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا تورکی (Turkish)",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.Tv,
  ),
  CAT_4K_UHD(
    key = "cat4kUhd",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا 4K UHD",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.Hd,
  ),
  CAT_OSN(
    key = "catOsn",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا OSN",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.Movie,
  ),
  CAT_INTERNATIONAL(
    key = "catInternational",
    group = AppIconGroup.CATEGORIES,
    titleKu = "پۆلینا جیهانی (International)",
    subtitleKu = "لۆگۆیا پاکێجێ د Live Player و TV و Home دا",
    defaultIcon = Icons.Filled.Public,
  );

  fun readFrom(config: AppIconsConfig): String =
    when (this) {
      APP_LOGO -> config.appLogoUrl
      TOP_MENU -> config.topMenu
      TOP_SEARCH -> config.topSearch
      TOP_SETTINGS -> config.topSettings
      TOP_DOWNLOAD -> config.topDownload
      NAV_HOME -> config.navHome
      NAV_LIVE_TV -> config.navLiveTv
      NAV_MOVIES -> config.navMovies
      NAV_EVENTS -> config.navEvents
      NAV_LIBRARY -> config.navLibrary
      NAV_FAVORITES -> config.navFavorites
      NAV_ABOUT -> config.navAbout
      NAV_ADMIN -> config.navAdmin
      CAT_ALL -> config.catAll
      CAT_FAVORITES -> config.catFavorites
      CAT_KURDISH -> config.catKurdish
      CAT_LOCAL -> config.catLocal
      CAT_SPORTS -> config.catSports
      CAT_BEIN_SPORTS -> config.catBeinSports
      CAT_ALWAN_SPORT -> config.catAlwanSport
      CAT_SOLO_SPORT -> config.catSoloSport
      CAT_KURD_SPORT -> config.catKurdSport
      CAT_KURD_MOVIES -> config.catKurdMovies
      CAT_BEIN_ENT -> config.catBeinEnt
      CAT_MBC -> config.catMbc
      CAT_MOVIE -> config.catMovie
      CAT_QURAN -> config.catQuran
      CAT_KIDS -> config.catKids
      CAT_TURKISH -> config.catTurkish
      CAT_4K_UHD -> config.cat4kUhd
      CAT_OSN -> config.catOsn
      CAT_INTERNATIONAL -> config.catInternational
    }

  fun writeTo(config: AppIconsConfig, newValue: String): AppIconsConfig {
    val clean = newValue.trim()
    return when (this) {
      APP_LOGO -> config.copy(appLogoUrl = clean)
      TOP_MENU -> config.copy(topMenu = clean)
      TOP_SEARCH -> config.copy(topSearch = clean)
      TOP_SETTINGS -> config.copy(topSettings = clean)
      TOP_DOWNLOAD -> config.copy(topDownload = clean)
      NAV_HOME -> config.copy(navHome = clean)
      NAV_LIVE_TV -> config.copy(navLiveTv = clean)
      NAV_MOVIES -> config.copy(navMovies = clean)
      NAV_EVENTS -> config.copy(navEvents = clean)
      NAV_LIBRARY -> config.copy(navLibrary = clean)
      NAV_FAVORITES -> config.copy(navFavorites = clean)
      NAV_ABOUT -> config.copy(navAbout = clean)
      NAV_ADMIN -> config.copy(navAdmin = clean)
      CAT_ALL -> config.copy(catAll = clean)
      CAT_FAVORITES -> config.copy(catFavorites = clean)
      CAT_KURDISH -> config.copy(catKurdish = clean)
      CAT_LOCAL -> config.copy(catLocal = clean)
      CAT_SPORTS -> config.copy(catSports = clean)
      CAT_BEIN_SPORTS -> config.copy(catBeinSports = clean)
      CAT_ALWAN_SPORT -> config.copy(catAlwanSport = clean)
      CAT_SOLO_SPORT -> config.copy(catSoloSport = clean)
      CAT_KURD_SPORT -> config.copy(catKurdSport = clean)
      CAT_KURD_MOVIES -> config.copy(catKurdMovies = clean)
      CAT_BEIN_ENT -> config.copy(catBeinEnt = clean)
      CAT_MBC -> config.copy(catMbc = clean)
      CAT_MOVIE -> config.copy(catMovie = clean)
      CAT_QURAN -> config.copy(catQuran = clean)
      CAT_KIDS -> config.copy(catKids = clean)
      CAT_TURKISH -> config.copy(catTurkish = clean)
      CAT_4K_UHD -> config.copy(cat4kUhd = clean)
      CAT_OSN -> config.copy(catOsn = clean)
      CAT_INTERNATIONAL -> config.copy(catInternational = clean)
    }
  }

  fun toChannelCategory(): ChannelCategory? =
    when (this) {
      CAT_ALL -> ChannelCategory.ALL
      CAT_FAVORITES -> ChannelCategory.FAVORITES
      CAT_KURDISH -> ChannelCategory.KURDISH
      CAT_LOCAL -> ChannelCategory.LOCAL
      CAT_SPORTS -> ChannelCategory.SPORTS
      CAT_BEIN_SPORTS -> ChannelCategory.BEIN_SPORTS
      CAT_ALWAN_SPORT -> ChannelCategory.ALWAN_SPORT
      CAT_SOLO_SPORT -> ChannelCategory.SOLO_SPORT
      CAT_KURD_SPORT -> ChannelCategory.KURD_SPORT
      CAT_KURD_MOVIES -> ChannelCategory.KURD_MOVIES
      CAT_BEIN_ENT -> ChannelCategory.BEIN_ENTERTAINMENT
      CAT_MBC -> ChannelCategory.MBC
      CAT_MOVIE -> ChannelCategory.MOVIE
      CAT_QURAN -> ChannelCategory.QURAN
      CAT_KIDS -> ChannelCategory.KIDS
      CAT_TURKISH -> ChannelCategory.TURKISH
      CAT_4K_UHD -> ChannelCategory.UHD_4K
      CAT_OSN -> ChannelCategory.OSN
      CAT_INTERNATIONAL -> ChannelCategory.INTERNATIONAL
      else -> null
    }
}

data class IconPresetOption(
  val key: String,
  val label: String,
  val icon: ImageVector,
)

object AppIconPresets {
  val items: List<IconPresetOption> =
    listOf(
      IconPresetOption("home", "Home", Icons.Filled.Home),
      IconPresetOption("live_tv", "Live TV", Icons.Filled.LiveTv),
      IconPresetOption("tv", "TV", Icons.Filled.Tv),
      IconPresetOption("movie", "Movie", Icons.Filled.Movie),
      IconPresetOption("theaters", "Cinema", Icons.Filled.Theaters),
      IconPresetOption("sports_soccer", "Football", Icons.Filled.SportsSoccer),
      IconPresetOption("sports", "Sports", Icons.Filled.Sports),
      IconPresetOption("trophy", "Trophy", Icons.Filled.EmojiEvents),
      IconPresetOption("podcasts", "Broadcast", Icons.Filled.Podcasts),
      IconPresetOption("public", "World", Icons.Filled.Public),
      IconPresetOption("quran", "Quran", Icons.AutoMirrored.Filled.MenuBook),
      IconPresetOption("kids", "Kids", Icons.Filled.ChildCare),
      IconPresetOption("favorite", "Heart", Icons.Filled.Favorite),
      IconPresetOption("star", "Star", Icons.Filled.Star),
      IconPresetOption("bolt", "Fast", Icons.Filled.Bolt),
      IconPresetOption("fire", "Trending", Icons.Filled.LocalFireDepartment),
      IconPresetOption("explore", "Explore", Icons.Filled.Explore),
      IconPresetOption("calendar", "Events", Icons.Filled.CalendarMonth),
      IconPresetOption("grid", "Grid", Icons.Filled.GridView),
      IconPresetOption("apps", "Apps", Icons.Filled.Apps),
      IconPresetOption("search", "Search", Icons.Filled.Search),
      IconPresetOption("settings", "Settings", Icons.Filled.Settings),
      IconPresetOption("download", "Download", Icons.Filled.FileDownload),
      IconPresetOption("menu", "Menu", Icons.Filled.Menu),
      IconPresetOption("info", "Info", Icons.Filled.Info),
      IconPresetOption("admin", "Admin", Icons.Filled.AdminPanelSettings),
      IconPresetOption("play", "Play", Icons.Filled.PlayArrow),
      IconPresetOption("radio", "Radio", Icons.Filled.Radio),
      IconPresetOption("music", "Music", Icons.Filled.MusicNote),
      IconPresetOption("diamond", "VIP", Icons.Filled.Diamond),
      IconPresetOption("crown", "Crown", Icons.Filled.WorkspacePremium),
      IconPresetOption("sparkle", "Magic", Icons.Filled.AutoAwesome),
      IconPresetOption("rocket", "Boost", Icons.Filled.RocketLaunch),
      IconPresetOption("hd", "HD", Icons.Filled.Hd),
    )

  private val mapByKey = items.associateBy { it.key }

  fun isImageUrl(spec: String): Boolean {
    val clean = spec.trim()
    return clean.startsWith("https://", ignoreCase = true) || clean.startsWith("http://", ignoreCase = true)
  }

  fun resolveIcon(spec: String): ImageVector? {
    val clean = spec.trim()
    if (!clean.startsWith("icon:")) return null
    val key = clean.removePrefix("icon:")
    return mapByKey[key]?.icon
  }

  fun describeSpec(spec: String): String {
    val clean = spec.trim()
    return when {
      clean.isEmpty() -> "بنەڕەت • Default"
      isImageUrl(clean) -> "وێنە URL"
      clean.startsWith("icon:") -> mapByKey[clean.removePrefix("icon:")]?.label ?: clean
      else -> "بنەڕەت"
    }
  }
}

@Composable
fun DynamicAppIcon(
  spec: String,
  defaultIcon: ImageVector,
  contentDescription: String?,
  tint: Color,
  size: Dp,
  modifier: Modifier = Modifier,
) {
  val clean = spec.trim()
  if (AppIconPresets.isImageUrl(clean)) {
    val context = LocalContext.current
    var showFallback by remember(clean) { mutableStateOf(false) }
    if (showFallback) {
      Icon(
        imageVector = defaultIcon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size),
      )
    } else {
      val request =
        remember(clean, context) {
          ImageRequest.Builder(context)
            .data(clean)
            .size(128, 128)
            .precision(Precision.INEXACT)
            .crossfade(false)
            .build()
        }
      AsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        onError = { showFallback = true },
        modifier = modifier.size(size).clip(CircleShape),
      )
    }
  } else {
    val resolvedVector = AppIconPresets.resolveIcon(clean) ?: defaultIcon
    Icon(
      imageVector = resolvedVector,
      contentDescription = contentDescription,
      tint = tint,
      modifier = modifier.size(size),
    )
  }
}

@Composable
fun DynamicBrandLogo(
  logoUrl: String,
  modifier: Modifier = Modifier,
) {
  val clean = logoUrl.trim()
  val appName = stringResource(id = R.string.app_name)
  if (AppIconPresets.isImageUrl(clean)) {
    val context = LocalContext.current
    var showFallback by remember(clean) { mutableStateOf(false) }
    if (showFallback) {
      Image(
        painter = painterResource(id = R.drawable.z9foh_logo),
        contentDescription = appName,
        contentScale = ContentScale.Fit,
        modifier = modifier,
      )
    } else {
      val request =
        remember(clean, context) {
          ImageRequest.Builder(context)
            .data(clean)
            .size(192, 192)
            .precision(Precision.INEXACT)
            .crossfade(false)
            .build()
        }
      AsyncImage(
        model = request,
        contentDescription = appName,
        contentScale = ContentScale.Fit,
        onError = { showFallback = true },
        modifier = modifier,
      )
    }
  } else {
    Image(
      painter = painterResource(id = R.drawable.z9foh_logo),
      contentDescription = appName,
      contentScale = ContentScale.Fit,
      modifier = modifier,
    )
  }
}
