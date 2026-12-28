package com.example.model

enum class AppLanguage(
  val code: String,
  val label: String,
) {
  BADINI("ku_badini", "کوردی (بادینی)"),
  SORANI("ku_sorani", "کوردی (سۆرانی)"),
  ARABIC("ar", "العربية"),
  ENGLISH("en", "English");

  companion object {
    fun fromCode(code: String): AppLanguage =
      entries.firstOrNull { it.code == code } ?: BADINI
  }
}

fun ChannelCategory.localizedLabel(lang: AppLanguage): String =
  when (lang) {
    AppLanguage.BADINI -> labelKu
    AppLanguage.SORANI -> when (this) {
      ChannelCategory.ALL -> "هەموو"
      ChannelCategory.KURDISH -> "کوردی"
      ChannelCategory.LOCAL -> "کوردی ناوخۆیی"
      ChannelCategory.INTERNATIONAL -> "جیهانی"
      ChannelCategory.SPORTS -> "وەرزشی"
      ChannelCategory.BEIN_SPORTS -> "beIN Sports"
      ChannelCategory.ALWAN_SPORT -> "Alwan Sport"
      ChannelCategory.SOLO_SPORT -> "Solo Sport"
      ChannelCategory.KURD_SPORT -> "Kurd Sport"
      ChannelCategory.KURD_MOVIES -> "Kurd Movies"
      ChannelCategory.BEIN_ENTERTAINMENT -> "beIN Entertainment"
      ChannelCategory.MBC -> "MBC"
      ChannelCategory.MOVIE -> "Movie"
      ChannelCategory.QURAN -> "قورئان"
      ChannelCategory.KIDS -> "منداڵان"
      ChannelCategory.TURKISH -> "تورکی"
      ChannelCategory.UHD_4K -> "4K UHD"
      ChannelCategory.OSN -> "OSN"
      ChannelCategory.FAVORITES -> "دڵخوازەکان"
    }
    AppLanguage.ARABIC -> when (this) {
      ChannelCategory.ALL -> "الكل"
      ChannelCategory.KURDISH -> "كردية"
      ChannelCategory.LOCAL -> "كردية محلية"
      ChannelCategory.INTERNATIONAL -> "عالمية"
      ChannelCategory.SPORTS -> "رياضة"
      ChannelCategory.BEIN_SPORTS -> "beIN Sports"
      ChannelCategory.ALWAN_SPORT -> "Alwan Sport"
      ChannelCategory.SOLO_SPORT -> "Solo Sport"
      ChannelCategory.KURD_SPORT -> "Kurd Sport"
      ChannelCategory.KURD_MOVIES -> "Kurd Movies"
      ChannelCategory.BEIN_ENTERTAINMENT -> "beIN Entertainment"
      ChannelCategory.MBC -> "MBC"
      ChannelCategory.MOVIE -> "Movie"
      ChannelCategory.QURAN -> "القرآن الكريم"
      ChannelCategory.KIDS -> "أطفال"
      ChannelCategory.TURKISH -> "تركية"
      ChannelCategory.UHD_4K -> "4K UHD"
      ChannelCategory.OSN -> "OSN"
      ChannelCategory.FAVORITES -> "المفضلة"
    }
    AppLanguage.ENGLISH -> labelEn
  }

fun ChannelCategory.localizedLabel(
  lang: AppLanguage,
  builtInPackageOverrides: Map<ChannelCategory, CustomChannelPackage>,
): String {
  val override = builtInPackageOverrides[this] ?: return localizedLabel(lang)
  val customKu = override.nameKu.trim()
  val customEn = override.nameEn.trim()
  return when (lang) {
    AppLanguage.ENGLISH -> if (customEn.isNotEmpty() && customEn != labelEn) customEn else localizedLabel(lang)
    AppLanguage.BADINI -> customKu.ifEmpty { localizedLabel(lang) }
    AppLanguage.SORANI, AppLanguage.ARABIC -> if (customKu.isNotEmpty() && customKu != labelKu) customKu else localizedLabel(lang)
  }
}

data class AppStrings(
  val home: String,
  val guide: String,
  val movies: String,
  val epg: String,
  val sports: String,
  val tvShows: String,
  val favorites: String,
  val admin: String,
  val searchHint: String,
  val searchMoviesHint: String,
  val liveBadge: String,
  val recentlyWatched: String,
  val recentlySubtitle: String,
  val accountTitle: String,
  val selectLanguage: String,
  val guestUser: String,
  val verifiedAdmin: String,
  val signInGoogle: String,
  val signOut: String,
  val close: String,
  val seeAll: String,
  val channelsCountUnit: String,
  val kurdishChannels: String,
  val kurdishSubtitle: String,
  val internationalChannels: String,
  val internationalSubtitle: String,
  val sportsChannels: String,
  val sportsSubtitle: String,
  val localChannels: String,
  val localSubtitle: String,
  val moviesShowcaseTitle: String,
  val moviesShowcaseSubtitle: String,
  val allFilter: String,
  val moviesFilter: String,
  val seriesFilter: String,
  val watchNow: String,
  val emptyMoviesTitle: String,
  val emptyMoviesSubtitle: String,
  val addFromAdmin: String,
  val browseChannels: String,
  val emptyFavorites: String,
  val emptySearch: String,
  val epgHeader: String,
  val about: String,
  val aboutHeader: String,
  val developerLabel: String,
  val versionLabel: String,
  val aboutDescription: String,
  val matches: String,
  val matchesHeader: String,
  val matchesSubtitle: String,
  val yesterday: String,
  val today: String,
  val tomorrow: String,
  val watchMatch: String,
  val emptyMatches: String,
  val refreshMatches: String,
) {
  companion object {
    fun get(lang: AppLanguage): AppStrings =
      when (lang) {
        AppLanguage.BADINI -> AppStrings(
          home = "سەرەکی",
          guide = "کەناڵ",
          movies = "فلم",
          epg = "خشتە",
          sports = "وەرزش",
          tvShows = "بەرنامەیێن تیڤی",
          favorites = "دڵخواز",
          admin = "ڕێڤەبەر",
          searchHint = "گەڕیان ل دووڤ کەناڵان...",
          searchMoviesHint = "گەڕیان ل دووڤ فلم و زنجیران...",
          liveBadge = "ڕاستەوخۆ",
          recentlyWatched = "دواترین کەناڵێن لێدایی",
          recentlySubtitle = "هەر ل ڤێرێ بەردەوام بە",
          accountTitle = "هەژمار و زمان • Account",
          selectLanguage = "زمان • Language",
          guestUser = "بکارهێنەرێ گشتی (Guest)",
          verifiedAdmin = "ڕێڤەبەر • Verified Admin",
          signInGoogle = "چوونا ژوور ب گووگل",
          signOut = "دەرکەفتن • Sign out",
          close = "گرتن",
          seeAll = "هەمی",
          channelsCountUnit = "کەناڵ",
          kurdishChannels = "کەناڵێن کوردی",
          kurdishSubtitle = "هەواڵ، خێزانی و کولتووری",
          internationalChannels = "کەناڵێن جیهانی",
          internationalSubtitle = "هەواڵ و ئابووری و زانست",
          sportsChannels = "وەرزشی ڕاستەوخۆ",
          sportsSubtitle = "یارێن تۆپا پێ و خولێن جیهانی",
          localChannels = "کەناڵێن کوردی نافخۆیی",
          localSubtitle = "کەناڵێن ناوخۆ و عێراقی",
          moviesShowcaseTitle = "فلم و زنجیرە",
          moviesShowcaseSubtitle = "فلم و زنجیرەیێن نوو و هەڵبژارتی",
          allFilter = "هەمی",
          moviesFilter = "فلم",
          seriesFilter = "زنجیرە",
          watchNow = "تەماشەکرن",
          emptyMoviesTitle = "هێشتا چ فلم یان زنجیرە نینن",
          emptyMoviesSubtitle = "پشتی ڕێڤەبەر فلم و زنجیران زێدە بکەت ل ڤێرێ دێ دەرکەڤن.",
          addFromAdmin = "زێدەکرن ژ Admin Panel",
          browseChannels = "کەناڵان ببینە",
          emptyFavorites = "هێشتا چ کەناڵ د دڵخوازان دا نینن",
          emptySearch = "چ کەناڵ نەهاتە دیتن",
          epgHeader = "خشتەیا بەرنامەیێن تەلەڤزیۆنی • EPG",
          about = "دەربارە",
          aboutHeader = "دەربارەی بەرنامەی • About",
          developerLabel = "دروستکەر و گەشەپێدەر",
          versionLabel = "وەشان",
          aboutDescription = "بەرنامەیێ z9fohtv (زافو تیڤی +) بۆ تەماشەکرنا کەناڵێن کوردی، نافخۆیی، جیهانی، وەرزشی و فلم و زنجیران ب شێوەیێ ڕاستەوخۆ و کوالیتیا بەرز.",
          matches = "یاری",
          matchesHeader = "جەدوەلێ یاریان",
          matchesSubtitle = "یاریێن تۆپا پێ یێن ئەڤرۆ و ڕاستەوخۆ",
          yesterday = "دووهی",
          today = "ئەڤرۆ",
          tomorrow = "سوباهی",
          watchMatch = "تەماشەکرنا یاریێ",
          emptyMatches = "بۆ ڤێ ڕۆژێ چ یاری نەهاتنە دیتن",
          refreshMatches = "نووکرن",
        )
        AppLanguage.SORANI -> AppStrings(
          home = "سەرەکی",
          guide = "کەناڵەکان",
          movies = "فیلم",
          epg = "خشتە",
          sports = "وەرزش",
          tvShows = "بەرنامە تیڤییەکان",
          favorites = "دڵخوازەکان",
          admin = "بەڕێوەبەر",
          searchHint = "گەڕان بەدوای کەناڵەکاندا...",
          searchMoviesHint = "گەڕان بەدوای فیلم و زنجیرەدا...",
          liveBadge = "ڕاستەوخۆ",
          recentlyWatched = "دوایین کەناڵە بینراوەکان",
          recentlySubtitle = "لێرەوە بەردەوام بە",
          accountTitle = "هەژمار و زمان • Account",
          selectLanguage = "زمان • Language",
          guestUser = "بەکارهێنەری گشتی (Guest)",
          verifiedAdmin = "بەڕێوەبەر • Verified Admin",
          signInGoogle = "چوونەژوورەوە بە گووگڵ",
          signOut = "چوونەدەرەوە • Sign out",
          close = "داخستن",
          seeAll = "هەموو",
          channelsCountUnit = "کەناڵ",
          kurdishChannels = "کەناڵە کوردییەکان",
          kurdishSubtitle = "هەواڵ، خێزانی و کولتووری",
          internationalChannels = "کەناڵە جیهانییەکان",
          internationalSubtitle = "هەواڵ، ئابووری و زانست",
          sportsChannels = "وەرزشی ڕاستەوخۆ",
          sportsSubtitle = "یارییەکانی تۆپی پێ و خولە جیهانییەکان",
          localChannels = "کەناڵە کوردییە ناوخۆییەکان",
          localSubtitle = "کەناڵە ناوخۆیی و عێراقییەکان",
          moviesShowcaseTitle = "فیلم و زنجیرە",
          moviesShowcaseSubtitle = "نوێترین فیلم و زنجیرە هەڵبژێردراوەکان",
          allFilter = "هەموو",
          moviesFilter = "فیلم",
          seriesFilter = "زنجیرە",
          watchNow = "سەیرکردن",
          emptyMoviesTitle = "هێشتا هیچ فیلم و زنجیرەیەک نییە",
          emptyMoviesSubtitle = "کاتێک بەڕێوەبەر فیلم یان زنجیرە زیاد دەکات لێرەدا دەردەکەون.",
          addFromAdmin = "زیادکردن لە Admin Panel",
          browseChannels = "بینینی کەناڵەکان",
          emptyFavorites = "هێشتا هیچ کەناڵێک لە دڵخوازەکاندا نییە",
          emptySearch = "هیچ کەناڵێک نەدۆزرایەوە",
          epgHeader = "خشتەی بەرنامە تەلەڤزیۆنییەکان • EPG",
          about = "دەربارە",
          aboutHeader = "دەربارەی بەرنامە • About",
          developerLabel = "دروستکەر و گەشەپێدەر",
          versionLabel = "وەشان",
          aboutDescription = "بەرنامەی z9fohtv (زافو تیڤی +) بۆ بینینی کەناڵە کوردییەکان، ناوخۆیی، جیهانی، وەرزشی و فیلم و زنجیرەکان بە شێوەی ڕاستەوخۆ و کوالیتی بەرز.",
          matches = "یاری",
          matchesHeader = "خشتەی یارییەکان",
          matchesSubtitle = "یارییە ڕاستەوخۆ و نوێیەکانی تۆپی پێ",
          yesterday = "دوێنێ",
          today = "ئەمڕۆ",
          tomorrow = "سبەینێ",
          watchMatch = "سەیرکردنی یاری",
          emptyMatches = "هیچ یارییەک بۆ ئەم ڕۆژە نەدۆزرایەوە",
          refreshMatches = "نوێکردنەوە",
        )
        AppLanguage.ARABIC -> AppStrings(
          home = "الرئيسية",
          guide = "القنوات",
          movies = "الأفلام",
          epg = "الدليل",
          sports = "الرياضة",
          tvShows = "برامج تلفزيونية",
          favorites = "المفضلة",
          admin = "الإدارة",
          searchHint = "ابحث عن القنوات...",
          searchMoviesHint = "ابحث عن الأفلام والمسلسلات...",
          liveBadge = "مباشر",
          recentlyWatched = "شوهد مؤخراً",
          recentlySubtitle = "أكمل من حيث توقفت",
          accountTitle = "الحساب واللغة",
          selectLanguage = "اللغة",
          guestUser = "زائر (Guest)",
          verifiedAdmin = "مشرف معتمد",
          signInGoogle = "تسجيل الدخول عبر Google",
          signOut = "تسجيل الخروج",
          close = "إغلاق",
          seeAll = "عرض الكل",
          channelsCountUnit = "قناة",
          kurdishChannels = "القنوات الكردية",
          kurdishSubtitle = "الأخبار والأسرة والثقافة",
          internationalChannels = "القنوات العالمية",
          internationalSubtitle = "أخبار العالم والاقتصاد والعلوم",
          sportsChannels = "الرياضة المباشرة",
          sportsSubtitle = "كرة القدم والبطولات العالمية",
          localChannels = "القنوات الكردية المحلية",
          localSubtitle = "القنوات المحلية والعراقية",
          moviesShowcaseTitle = "الأفلام والمسلسلات",
          moviesShowcaseSubtitle = "أحدث الأفلام والمسلسلات المختارة",
          allFilter = "الكل",
          moviesFilter = "أفلام",
          seriesFilter = "مسلسلات",
          watchNow = "شاهد الآن",
          emptyMoviesTitle = "لا توجد أفلام أو مسلسلات بعد",
          emptyMoviesSubtitle = "عندما يضيف المشرف أفلاماً أو مسلسلات ستظهر هنا.",
          addFromAdmin = "إضافة من لوحة الإدارة",
          browseChannels = "تصفح القنوات",
          emptyFavorites = "لا توجد قنوات مفضلة بعد",
          emptySearch = "لم يتم العثور على قنوات مطابقة",
          epgHeader = "دليل البرامج التلفزيونية • EPG",
          about = "حول التطبيق",
          aboutHeader = "عن التطبيق",
          developerLabel = "تصميم وتطوير",
          versionLabel = "الإصدار",
          aboutDescription = "تطبيق z9fohtv لبث القنوات الكردية والمحلية والعالمية والرياضية المباشرة مع الأفلام والمسلسلات بجودة عالية.",
          matches = "المباريات",
          matchesHeader = "جدول المباريات",
          matchesSubtitle = "مباريات كرة القدم اليوم والمباشرة",
          yesterday = "الأمس",
          today = "اليوم",
          tomorrow = "غداً",
          watchMatch = "مشاهدة المباراة",
          emptyMatches = "لا توجد مباريات لهذا اليوم",
          refreshMatches = "تحديث",
        )
        AppLanguage.ENGLISH -> AppStrings(
          home = "Home",
          guide = "Channels",
          movies = "Movies",
          epg = "TV Guide",
          sports = "Sports",
          tvShows = "TV Shows",
          favorites = "Favorites",
          admin = "Admin",
          searchHint = "Search channels...",
          searchMoviesHint = "Search movies & series...",
          liveBadge = "LIVE",
          recentlyWatched = "Recently Watched",
          recentlySubtitle = "Pick up right where you left off",
          accountTitle = "Account & Language",
          selectLanguage = "Language",
          guestUser = "Guest Viewer",
          verifiedAdmin = "Verified Admin",
          signInGoogle = "Sign in with Google",
          signOut = "Sign out",
          close = "Close",
          seeAll = "See All",
          channelsCountUnit = "Channels",
          kurdishChannels = "Kurdish Channels",
          kurdishSubtitle = "News, family & cultural broadcasts",
          internationalChannels = "International Channels",
          internationalSubtitle = "Global news, business & science",
          sportsChannels = "Live Sports",
          sportsSubtitle = "Football & international tournaments",
          localChannels = "Kurdish Local Channels",
          localSubtitle = "Regional & Iraqi broadcasts",
          moviesShowcaseTitle = "Movies & Series",
          moviesShowcaseSubtitle = "Featured films and series on demand",
          allFilter = "All",
          moviesFilter = "Movies",
          seriesFilter = "Series",
          watchNow = "Watch Now",
          emptyMoviesTitle = "No movies or series yet",
          emptyMoviesSubtitle = "Movies and series added from the Admin Panel will appear here.",
          addFromAdmin = "Add via Admin Panel",
          browseChannels = "Browse Channels",
          emptyFavorites = "No favorite channels yet",
          emptySearch = "No matching channels found",
          epgHeader = "TV Program Schedule • EPG Guide",
          about = "About",
          aboutHeader = "About the App",
          developerLabel = "Created & Developed by",
          versionLabel = "Version",
          aboutDescription = "z9fohtv streams Kurdish, local, international, and live sports channels alongside movies and series in high definition.",
          matches = "Matches",
          matchesHeader = "Match Schedule",
          matchesSubtitle = "Live & today's football fixtures",
          yesterday = "Yesterday",
          today = "Today",
          tomorrow = "Tomorrow",
          watchMatch = "Watch Match",
          emptyMatches = "No matches found for this day",
          refreshMatches = "Refresh",
        )
      }
  }
}
