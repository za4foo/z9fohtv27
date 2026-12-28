package com.example.model

data class PromoSlide(
  val id: String,
  val titleKu: String,
  val subtitleKu: String,
  val imageUrl: String,
  val categoryTag: String,
  val targetChannelId: String,
  val sortOrder: Int = 0,
  val status: String = "published",
  val isCustom: Boolean = false,
)

data class AppHomeConfig(
  val announcementText: String = "",
  val showFeaturedSlides: Boolean = true,
  val showSpotlight: Boolean = true,
  val showCategoryBento: Boolean = true,
  val showMoviesSection: Boolean = true,
  val showKurdishSection: Boolean = true,
  val showInternationalSection: Boolean = true,
  val showSportsSection: Boolean = true,
  val showLocalSection: Boolean = true,
  val kurdishSectionTitle: String = "",
  val internationalSectionTitle: String = "",
  val sportsSectionTitle: String = "",
  val localSectionTitle: String = "",
  val moviesSectionTitle: String = "",
  val categoryOrderCsv: String = "",
)

data class AppUpdateConfig(
  val enabled: Boolean = false,
  val latestVersionCode: Int = 7,
  val latestVersionName: String = "2.5",
  val downloadUrl: String = "",
  val titleKu: String = "وەشانەکا نوو یا زافو تیڤی بەردەستە",
  val releaseNotesKu: String = "باشترکرنا خێرایی و دیزاینا بەرنامەی، ل گەل زێدەکرنا کەناڵێن نوو.",
  val forceUpdate: Boolean = false,
)

data class AppNotificationConfig(
  val enabled: Boolean = false,
  val notificationId: String = "",
  val titleKu: String = "",
  val messageKu: String = "",
)

data class SocialAccountsConfig(
  val sectionTitleKu: String = "هەژمارێن سۆشیال میدیا",
  val instagram: String = "",
  val telegram: String = "",
  val tiktok: String = "",
  val youtube: String = "",
  val facebook: String = "",
  val snapchat: String = "",
  val xTwitter: String = "",
  val whatsappOrWebsite: String = "",
)

enum class SocialPlatform(
  val label: String,
  val accentHex: Long,
  val shortTag: String,
) {
  INSTAGRAM("Instagram", 0xFFE1306CL, "IG"),
  TELEGRAM("Telegram", 0xFF229ED9L, "TG"),
  TIKTOK("TikTok", 0xFF00E5FFL, "TT"),
  YOUTUBE("YouTube", 0xFFFF2448L, "YT"),
  FACEBOOK("Facebook", 0xFF3B82F6L, "FB"),
  SNAPCHAT("Snapchat", 0xFFFACC15L, "SC"),
  X_TWITTER("X (Twitter)", 0xFFE2E8F0L, "X"),
  WHATSAPP_WEB("WhatsApp / Web", 0xFF25D366L, "WEB"),
}

data class ResolvedSocialAccount(
  val platform: SocialPlatform,
  val displayText: String,
  val url: String,
)

fun SocialAccountsConfig.toResolvedList(): List<ResolvedSocialAccount> {
  val entries =
    listOf(
      SocialPlatform.INSTAGRAM to instagram,
      SocialPlatform.TELEGRAM to telegram,
      SocialPlatform.TIKTOK to tiktok,
      SocialPlatform.YOUTUBE to youtube,
      SocialPlatform.FACEBOOK to facebook,
      SocialPlatform.SNAPCHAT to snapchat,
      SocialPlatform.X_TWITTER to xTwitter,
      SocialPlatform.WHATSAPP_WEB to whatsappOrWebsite,
    )
  return entries.mapNotNull { (platform, raw) ->
    val clean = raw.trim()
    if (clean.isEmpty()) return@mapNotNull null
    val resolvedUrl = resolveSocialUrl(platform, clean) ?: return@mapNotNull null
    val display =
      if (clean.startsWith("http://", ignoreCase = true) || clean.startsWith("https://", ignoreCase = true)) {
        clean.removePrefix("https://").removePrefix("http://").removePrefix("www.").trimEnd('/')
      } else if (clean.startsWith("@") || platform == SocialPlatform.WHATSAPP_WEB) {
        clean
      } else {
        "@$clean"
      }
    ResolvedSocialAccount(
      platform = platform,
      displayText = display,
      url = resolvedUrl,
    )
  }
}

fun SocialAccountsConfig.resolvedTelegramUrl(fallback: String = "https://t.me/z9fohtv"): String {
  val clean = telegram.trim()
  if (clean.isEmpty()) return fallback
  return resolveSocialUrl(SocialPlatform.TELEGRAM, clean) ?: fallback
}

private fun resolveSocialUrl(platform: SocialPlatform, raw: String): String? {
  val trimmed = raw.trim()
  if (trimmed.isEmpty()) return null
  if (trimmed.startsWith("https://", ignoreCase = true) || trimmed.startsWith("http://", ignoreCase = true)) {
    return trimmed
  }
  // Reject non-http schemes like javascript:, file:, etc.
  if (trimmed.contains("://") || trimmed.startsWith("javascript:", ignoreCase = true)) {
    return null
  }
  val handle = trimmed.trimStart('@').trimStart('/')
  if (handle.isEmpty()) return null
  return when (platform) {
    SocialPlatform.INSTAGRAM -> "https://instagram.com/$handle"
    SocialPlatform.TELEGRAM -> "https://t.me/$handle"
    SocialPlatform.TIKTOK -> "https://www.tiktok.com/@$handle"
    SocialPlatform.YOUTUBE -> "https://www.youtube.com/@$handle"
    SocialPlatform.FACEBOOK -> "https://www.facebook.com/$handle"
    SocialPlatform.SNAPCHAT -> "https://www.snapchat.com/add/$handle"
    SocialPlatform.X_TWITTER -> "https://x.com/$handle"
    SocialPlatform.WHATSAPP_WEB -> {
      val digitsOnly = handle.filter { it.isDigit() }
      if (handle.startsWith("+") || (digitsOnly.length >= 7 && digitsOnly.length == handle.replace(" ", "").length)) {
        "https://wa.me/$digitsOnly"
      } else {
        "https://$handle"
      }
    }
  }
}

object DefaultPromoCatalog {
  val slides: List<PromoSlide> =
    listOf(
      PromoSlide(
        id = "slide_avengers",
        titleKu = "Avengers: Doomsday",
        subtitleKu = "Movie • ★ 6 • 2026",
        imageUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?q=80&w=1400&auto=format&fit=crop",
        categoryTag = "Movie • 2026",
        targetChannelId = "vod_avengers_doomsday",
        sortOrder = 0,
      ),
      PromoSlide(
        id = "slide_1",
        titleKu = "یارییا لوتکە • خولا یانەیێن ئەوروپا",
        subtitleKu = "نها ب کوالیتیا FHD ڕاستەوخۆ ل بی ئێن سپۆرت ١",
        imageUrl =
          "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?q=80&w=1000&auto=format&fit=crop",
        categoryTag = "وەرزشی • Sports",
        targetChannelId = "bein_sports_1",
        sortOrder = 1,
      ),
      PromoSlide(
        id = "slide_2",
        titleKu = "ڕووماڵا جیهانی و ژوورەکا هەواڵان",
        subtitleKu = "دووماهیک پێشهاتێن سیاسی و ئابووری ل جیهانێ",
        imageUrl =
          "https://images.unsplash.com/photo-1585829365295-ab7cd400c167?q=80&w=1000&auto=format&fit=crop",
        categoryTag = "هەواڵ • News",
        targetChannelId = "rudaw_tv",
        sortOrder = 2,
      ),
      PromoSlide(
        id = "slide_3",
        titleKu = "کەلتوور و سەرگوزەشتێن کوردستانێ",
        subtitleKu = "گەشتەکا سەرنجڕاکێش د گەل وار تیڤی و ئاڤا",
        imageUrl =
          "https://images.unsplash.com/photo-1516483638261-f4dbaf036963?q=80&w=1000&auto=format&fit=crop",
        categoryTag = "کوردی • Culture",
        targetChannelId = "waar_tv",
        sortOrder = 3,
      ),
    )
}
