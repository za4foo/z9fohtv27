package com.example.model

enum class VodType(
  val labelBadini: String,
  val labelSorani: String,
  val labelAr: String,
  val labelEn: String,
) {
  MOVIE(labelBadini = "فلم", labelSorani = "فیلم", labelAr = "فيلم", labelEn = "Movie"),
  SERIES(labelBadini = "زنجیرە", labelSorani = "زنجیرە", labelAr = "مسلسل", labelEn = "Series");

  fun localizedLabel(lang: AppLanguage): String =
    when (lang) {
      AppLanguage.BADINI -> labelBadini
      AppLanguage.SORANI -> labelSorani
      AppLanguage.ARABIC -> labelAr
      AppLanguage.ENGLISH -> labelEn
    }
}

enum class VodFilter {
  ALL,
  MOVIES,
  SERIES,
}

data class VodItem(
  val id: String,
  val title: String,
  val titleKu: String,
  val mediaType: VodType,
  val genre: String,
  val streamUrl: String,
  val posterUrl: String? = null,
  val backdropUrl: String? = null,
  val rating: Double = 6.0,
  val year: String = "2026",
  val durationOrSeasons: String = "",
  val description: String = "",
  val qualityBadge: String = "FHD",
  val accentColorHex: Long = 0xFFE50914L,
  val status: String = "published",
  val backupServers: List<StreamServerOption> = emptyList(),
) {
  fun localizedTitle(lang: AppLanguage): String =
    if (lang == AppLanguage.ENGLISH || lang == AppLanguage.ARABIC) {
      title.ifBlank { titleKu }
    } else {
      titleKu.ifBlank { title }
    }
}

object DefaultVodCatalog {
  val items: List<VodItem> = emptyList()
}
