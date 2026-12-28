package com.example.model

enum class MatchStatus(
  val labelBadini: String,
  val labelSorani: String,
  val labelAr: String,
  val labelEn: String,
) {
  LIVE("ڕاستەوخۆ", "ڕاستەوخۆ", "مباشر", "LIVE"),
  UPCOMING("ده‌ستپێنه‌كرییه‌", "دەستی پێنەکردووە", "قادمة", "Upcoming"),
  FINISHED("ب دووماهی هات", "کۆتایی هات", "انتهت", "FT");

  fun localizedLabel(lang: AppLanguage): String =
    when (lang) {
      AppLanguage.BADINI -> labelBadini
      AppLanguage.SORANI -> labelSorani
      AppLanguage.ARABIC -> labelAr
      AppLanguage.ENGLISH -> labelEn
    }

  fun cardBadgeLabel(lang: AppLanguage): String =
    when (this) {
      LIVE -> localizedLabel(lang)
      UPCOMING ->
        when (lang) {
          AppLanguage.BADINI -> "دەستپێنەکرییە"
          AppLanguage.SORANI -> "دەستی پێنەکردووە"
          AppLanguage.ARABIC -> "لم تبدأ بعد"
          AppLanguage.ENGLISH -> "Not Started Yet"
        }
      FINISHED ->
        when (lang) {
          AppLanguage.BADINI -> "ب دووماهی هات"
          AppLanguage.SORANI -> "کۆتایی هات"
          AppLanguage.ARABIC -> "انتهت المباراة"
          AppLanguage.ENGLISH -> "Match Ended"
        }
    }
}

enum class MatchDateDay(val dayOffset: Int) {
  YESTERDAY(-1),
  TODAY(0),
  TOMORROW(1),
  DAY_AFTER(2);

  fun localizedLabel(lang: AppLanguage): String {
    val strings = AppStrings.get(lang)
    return when (this) {
      YESTERDAY -> strings.yesterday
      TODAY -> strings.today
      TOMORROW -> strings.tomorrow
      DAY_AFTER ->
        when (lang) {
          AppLanguage.ENGLISH -> "Day After"
          AppLanguage.ARABIC -> "بعد غد"
          AppLanguage.SORANI -> "دووسبەی"
          AppLanguage.BADINI -> "پاش سوباهی"
        }
    }
  }

  fun shortDateLabel(): String {
    val cal = java.util.Calendar.getInstance()
    cal.add(java.util.Calendar.DAY_OF_YEAR, dayOffset)
    return java.text.SimpleDateFormat("dd/MM", java.util.Locale.US).format(cal.time)
  }
}

enum class MatchFilter {
  ALL,
  LIVE,
  UPCOMING,
  FINISHED;

  fun localizedLabel(lang: AppLanguage): String {
    val strings = AppStrings.get(lang)
    return when (this) {
      ALL -> strings.allFilter
      LIVE -> strings.liveBadge
      UPCOMING -> MatchStatus.UPCOMING.localizedLabel(lang)
      FINISHED -> MatchStatus.FINISHED.localizedLabel(lang)
    }
  }
}

data class MatchFixture(
  val id: String,
  val homeTeam: String,
  val awayTeam: String,
  val homeLogoUrl: String? = null,
  val awayLogoUrl: String? = null,
  val homeScore: Int? = null,
  val awayScore: Int? = null,
  val leagueName: String,
  val leagueCode: String = "",
  val leagueLogoUrl: String? = null,
  val matchTimeText: String,
  val matchTimeSubText: String = "",
  val dateKey: String,
  val startEpochMillis: Long = 0L,
  val matchStatus: MatchStatus = MatchStatus.UPCOMING,
  val targetChannelId: String = "bein_sports_1",
  val channelLabel: String = "beIN Sports 1",
  val commentator: String = "Hassan Aidaroos",
  val publishStatus: String = "published",
  val isAdminCustom: Boolean = false,
  val accentColorHex: Long = 0xFFE50914L,
)

data class LeagueDirectoryItem(
  val code: String,
  val displayName: String,
  val displayNameKu: String,
  val logoUrl: String,
  val is365Scores: Boolean = false,
  val compId365: Int = 0,
  val espnSlug: String = "",
)

data class StandingTeamRow(
  val rank: Int,
  val teamName: String,
  val logoUrl: String?,
  val played: Int,
  val won: Int,
  val drawn: Int,
  val lost: Int,
  val goalDiff: Int,
  val points: Int,
)

data class FootballNewsItem(
  val id: String,
  val title: String,
  val summary: String,
  val imageUrl: String?,
  val articleUrl: String,
  val dateText: String,
  val isArabic: Boolean,
)

data class HighlightClipItem(
  val id: String,
  val title: String,
  val summary: String,
  val thumbnailUrl: String?,
  val clipApiId: String,
  val directVideoUrl: String = "",
  val webUrl: String,
  val dateText: String,
)

data class HighlightLeagueSummary(
  val code: String,
  val displayName: String,
  val logoUrl: String,
  val count: Int,
  val clips: List<HighlightClipItem>,
)

object DefaultMatchCatalog {
  val fixtures: List<MatchFixture> = listOf(
    MatchFixture(
      id = "def_match_iraq_shorta_airforce",
      homeTeam = "Al Shorta",
      awayTeam = "Air Force",
      homeLogoUrl = "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitors/11277",
      awayLogoUrl = "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitors/11276",
      leagueName = "Iraq Stars League",
      leagueCode = "iraq.1",
      leagueLogoUrl = "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitions/6822",
      matchTimeText = "16:30",
      matchTimeSubText = "16:30 KSA | 13:30 GMT",
      dateKey = "today",
      matchStatus = MatchStatus.UPCOMING,
      targetChannelId = "bein_sports_1",
      channelLabel = "Iraqia Sport",
      commentator = "Jamal Darraji",
      accentColorHex = 0xFFE50914L,
    ),
    MatchFixture(
      id = "def_match_lyon_crystal",
      homeTeam = "LYON",
      awayTeam = "CRYSTAL PALACE",
      homeLogoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/160.png",
      awayLogoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/384.png",
      leagueName = "UEFA Europa League",
      leagueCode = "uefa.europa",
      leagueLogoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/2310.png",
      matchTimeText = "19:45",
      matchTimeSubText = "19:45 KSA | 16:45 GMT",
      dateKey = "today",
      matchStatus = MatchStatus.UPCOMING,
      targetChannelId = "bein_sports_1",
      channelLabel = "beIN Sports 1",
      commentator = "Hassan Aidaroos",
      accentColorHex = 0xFFE50914L,
    ),
    MatchFixture(
      id = "def_match_hilal_nassr",
      homeTeam = "AL HILAL",
      awayTeam = "AL NASSR",
      homeLogoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/7318.png",
      awayLogoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/7317.png",
      leagueName = "Saudi Pro League",
      leagueCode = "sau.1",
      leagueLogoUrl = "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitions/649",
      matchTimeText = "21:00",
      matchTimeSubText = "21:00 KSA | 18:00 GMT",
      dateKey = "today",
      matchStatus = MatchStatus.LIVE,
      targetChannelId = "ssc_sports_1",
      channelLabel = "SSC Sports 1",
      commentator = "Faris Awadh",
      accentColorHex = 0xFFFFC107L,
    ),
    MatchFixture(
      id = "def_match_arsenal_chelsea",
      homeTeam = "ARSENAL",
      awayTeam = "CHELSEA",
      homeLogoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/359.png",
      awayLogoUrl = "https://a.espncdn.com/i/teamlogos/soccer/500/363.png",
      leagueName = "Premier League",
      leagueCode = "eng.1",
      leagueLogoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/23.png",
      matchTimeText = "18:30",
      matchTimeSubText = "18:30 KSA | 15:30 GMT",
      dateKey = "today",
      matchStatus = MatchStatus.UPCOMING,
      targetChannelId = "bein_sports_1",
      channelLabel = "beIN Sports 1",
      commentator = "Khalil Al Balushi",
      accentColorHex = 0xFF00E5FFL,
    ),
  )
}
