package com.example.data

import androidx.annotation.Keep
import com.example.model.ChannelCategory
import com.example.model.CustomChannelPackage
import com.example.model.StreamServerJsonCodec
import com.example.model.StreamServerOption
import com.example.model.TvChannel
import com.example.model.normalizeHttpUrlInput
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreChannel(
  @DocumentId val id: String = "",
  val name: String = "",
  val nameKu: String = "",
  val category: String = ChannelCategory.KURDISH.name,
  val streamUrl: String = "",
  val logoUrl: String? = null,
  val serversJson: String? = null,
  val qualityBadge: String = "FHD",
  val tagline: String = "",
  val accentColorHex: Long = 0xFFFF2E4CL,
  val status: String = "published",
  val customPackageId: String? = null,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toTvChannel(): TvChannel {
    val safeCategory =
      enumValues<ChannelCategory>().firstOrNull {
        it.name == category && it != ChannelCategory.ALL && it != ChannelCategory.FAVORITES
      } ?: ChannelCategory.LOCAL
    return TvChannel(
      id = id,
      name = name,
      nameKu = nameKu.ifBlank { name },
      category = safeCategory,
      streamUrl = streamUrl,
      logoUrl = logoUrl?.takeIf { it.isNotBlank() },
      qualityBadge = qualityBadge.ifBlank { "HD" },
      tagline = tagline,
      accentColorHex = accentColorHex,
      isCustom = true,
      status = if (status == "hidden") "hidden" else "published",
      backupServers = StreamServerJsonCodec.decode(serversJson, markAsCustom = false),
      customPackageId = customPackageId?.takeIf { it.isNotBlank() },
    )
  }
}

@Keep
@IgnoreExtraProperties
data class FirestoreFavorite(
  @DocumentId val id: String = "",
  val userId: String = "",
  val channelId: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

object ChannelFirestorePayloads {
  private val validHttpRegex = Regex("^https?://.+")
  private val validIdRegex = Regex("^[a-zA-Z0-9_\\-]+$")

  fun isValidChannelId(id: String): Boolean =
    id.length in 1..128 && validIdRegex.matches(id)

  fun isValidHttpUrl(url: String): Boolean {
    val clean = normalizeHttpUrlInput(url)
    return clean.length in 8..1000 && validHttpRegex.matches(clean)
  }

  fun normalizeCategory(category: ChannelCategory): ChannelCategory =
    when (category) {
      ChannelCategory.KURDISH,
      ChannelCategory.LOCAL,
      ChannelCategory.INTERNATIONAL,
      ChannelCategory.SPORTS,
      ChannelCategory.BEIN_SPORTS,
      ChannelCategory.ALWAN_SPORT,
      ChannelCategory.SOLO_SPORT,
      ChannelCategory.KURD_SPORT,
      ChannelCategory.KURD_MOVIES,
      ChannelCategory.BEIN_ENTERTAINMENT,
      ChannelCategory.MBC,
      ChannelCategory.MOVIE,
      ChannelCategory.QURAN,
      ChannelCategory.KIDS,
      ChannelCategory.TURKISH,
      ChannelCategory.UHD_4K,
      ChannelCategory.OSN -> category
      else -> ChannelCategory.LOCAL
    }

  fun toCreateMap(
    name: String,
    nameKu: String,
    category: ChannelCategory,
    streamUrl: String,
    logoUrl: String?,
    qualityBadge: String,
    tagline: String,
    accentColorHex: Long,
    status: String,
    createdBy: String,
    backupServers: List<StreamServerOption> = emptyList(),
    customPackageId: String? = null,
  ): Map<String, Any> {
    val cleanLogo = logoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
    val cleanServersJson = StreamServerJsonCodec.encode(backupServers).takeIf { it.isNotEmpty() }
    val cleanPkgId = customPackageId?.trim()?.takeIf { it.isNotEmpty() && isValidChannelId(it) }
    val raw: Map<String, Any?> =
      mapOf(
        "name" to name.trim(),
        "nameKu" to nameKu.trim().ifEmpty { name.trim() },
        "category" to normalizeCategory(category).name,
        "streamUrl" to normalizeHttpUrlInput(streamUrl),
        "logoUrl" to cleanLogo,
        "serversJson" to cleanServersJson,
        "qualityBadge" to qualityBadge.trim().ifEmpty { "FHD" },
        "tagline" to tagline.trim(),
        "accentColorHex" to accentColorHex,
        "status" to if (status == "hidden") "hidden" else "published",
        "customPackageId" to cleanPkgId,
        "createdBy" to createdBy,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return raw.filterValues { it != null }.mapValues { it.value!! }
  }

  fun toUpdateMap(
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
  ): Map<String, Any> {
    val cleanLogo = logoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
    val cleanServersJson = StreamServerJsonCodec.encode(backupServers).takeIf { it.isNotEmpty() }
    val cleanPkgId = customPackageId?.trim()?.takeIf { it.isNotEmpty() && isValidChannelId(it) }
    val updates =
      mutableMapOf<String, Any>(
        "name" to name.trim(),
        "nameKu" to nameKu.trim().ifEmpty { name.trim() },
        "category" to normalizeCategory(category).name,
        "streamUrl" to normalizeHttpUrlInput(streamUrl),
        "qualityBadge" to qualityBadge.trim().ifEmpty { "FHD" },
        "tagline" to tagline.trim(),
        "accentColorHex" to accentColorHex,
        "status" to if (status == "hidden") "hidden" else "published",
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    if (cleanLogo != null) {
      updates["logoUrl"] = cleanLogo
    } else {
      updates["logoUrl"] = FieldValue.delete()
    }
    if (cleanServersJson != null) {
      updates["serversJson"] = cleanServersJson
    } else {
      updates["serversJson"] = FieldValue.delete()
    }
    if (cleanPkgId != null) {
      updates["customPackageId"] = cleanPkgId
    } else {
      updates["customPackageId"] = FieldValue.delete()
    }
    return updates
  }
}

@Keep
@IgnoreExtraProperties
data class FirestoreCustomPackage(
  @DocumentId val id: String = "",
  val nameKu: String = "",
  val nameEn: String = "",
  val logoUrl: String? = null,
  val accentColorHex: Long = 0xFFE50914L,
  val sortOrder: Int = 100,
  val status: String = "published",
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCustomChannelPackage(): CustomChannelPackage =
    CustomChannelPackage(
      id = id,
      nameKu = nameKu.ifBlank { nameEn },
      nameEn = nameEn.ifBlank { nameKu },
      logoUrl = logoUrl?.takeIf { it.isNotBlank() },
      accentColorHex = accentColorHex,
      sortOrder = sortOrder,
      status = if (status == "hidden") "hidden" else "published",
      isCustom = true,
    )
}

object CustomPackageFirestorePayloads {
  private val validHttpRegex = Regex("^https?://.+")
  private val validIdRegex = Regex("^[a-zA-Z0-9_\\-]+$")

  fun isValidId(id: String): Boolean = id.length in 1..64 && validIdRegex.matches(id)

  fun isValidHttpUrl(url: String): Boolean {
    val clean = normalizeHttpUrlInput(url)
    return clean.length in 8..1000 && validHttpRegex.matches(clean)
  }

  fun toCreateMap(
    nameKu: String,
    nameEn: String,
    logoUrl: String?,
    accentColorHex: Long,
    sortOrder: Int,
    status: String,
    createdBy: String,
  ): Map<String, Any> {
    val cleanLogo = logoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
    val raw: Map<String, Any?> =
      mapOf(
        "nameKu" to nameKu.trim().ifEmpty { nameEn.trim() },
        "nameEn" to nameEn.trim().ifEmpty { nameKu.trim() },
        "logoUrl" to cleanLogo,
        "accentColorHex" to accentColorHex,
        "sortOrder" to sortOrder.coerceIn(0, 10000),
        "status" to if (status == "hidden") "hidden" else "published",
        "createdBy" to createdBy,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return raw.filterValues { it != null }.mapValues { it.value!! }
  }

  fun toUpdateMap(
    nameKu: String,
    nameEn: String,
    logoUrl: String?,
    accentColorHex: Long,
    sortOrder: Int,
    status: String,
  ): Map<String, Any> {
    val cleanLogo = logoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
    val updates =
      mutableMapOf<String, Any>(
        "nameKu" to nameKu.trim().ifEmpty { nameEn.trim() },
        "nameEn" to nameEn.trim().ifEmpty { nameKu.trim() },
        "accentColorHex" to accentColorHex,
        "sortOrder" to sortOrder.coerceIn(0, 10000),
        "status" to if (status == "hidden") "hidden" else "published",
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    if (cleanLogo != null) {
      updates["logoUrl"] = cleanLogo
    } else {
      updates["logoUrl"] = FieldValue.delete()
    }
    return updates
  }
}

@Keep
@IgnoreExtraProperties
data class FirestoreVodItem(
  @DocumentId val id: String = "",
  val title: String = "",
  val titleKu: String = "",
  val mediaType: String = com.example.model.VodType.MOVIE.name,
  val genre: String = "",
  val streamUrl: String = "",
  val posterUrl: String? = null,
  val serversJson: String? = null,
  val year: String = "2025",
  val durationOrSeasons: String = "",
  val description: String = "",
  val qualityBadge: String = "FHD",
  val accentColorHex: Long = 0xFFE11D48L,
  val status: String = "published",
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toVodItem(): com.example.model.VodItem {
    val safeType =
      enumValues<com.example.model.VodType>().firstOrNull { it.name == mediaType }
        ?: com.example.model.VodType.MOVIE
    return com.example.model.VodItem(
      id = id,
      title = title,
      titleKu = titleKu.ifBlank { title },
      mediaType = safeType,
      genre = genre.ifBlank { safeType.labelKuFallback() },
      streamUrl = streamUrl,
      posterUrl = posterUrl?.takeIf { it.isNotBlank() },
      year = year.ifBlank { "2025" },
      durationOrSeasons = durationOrSeasons,
      description = description,
      qualityBadge = qualityBadge.ifBlank { "FHD" },
      accentColorHex = accentColorHex,
      status = if (status == "hidden") "hidden" else "published",
      backupServers = StreamServerJsonCodec.decode(serversJson, markAsCustom = false),
    )
  }
}

private fun com.example.model.VodType.labelKuFallback(): String =
  when (this) {
    com.example.model.VodType.MOVIE -> "فلم"
    com.example.model.VodType.SERIES -> "زنجیرە"
  }

object VodFirestorePayloads {
  private val validHttpRegex = Regex("^https?://.+")
  private val validIdRegex = Regex("^[a-zA-Z0-9_\\-]+$")

  fun isValidVodId(id: String): Boolean =
    id.length in 1..128 && validIdRegex.matches(id)

  fun isValidHttpUrl(url: String): Boolean {
    val clean = normalizeHttpUrlInput(url)
    return clean.length in 8..1000 && validHttpRegex.matches(clean)
  }

  fun toCreateMap(
    title: String,
    titleKu: String,
    mediaType: com.example.model.VodType,
    genre: String,
    streamUrl: String,
    posterUrl: String?,
    year: String,
    durationOrSeasons: String,
    description: String,
    qualityBadge: String,
    accentColorHex: Long,
    status: String,
    createdBy: String,
    backupServers: List<StreamServerOption> = emptyList(),
  ): Map<String, Any> {
    val cleanPoster = posterUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
    val cleanServersJson = StreamServerJsonCodec.encode(backupServers).takeIf { it.isNotEmpty() }
    val raw: Map<String, Any?> =
      mapOf(
        "title" to title.trim(),
        "titleKu" to titleKu.trim().ifEmpty { title.trim() },
        "mediaType" to mediaType.name,
        "genre" to genre.trim().ifEmpty { mediaType.labelKuFallback() },
        "streamUrl" to normalizeHttpUrlInput(streamUrl),
        "posterUrl" to cleanPoster,
        "serversJson" to cleanServersJson,
        "year" to year.trim().ifEmpty { "2025" },
        "durationOrSeasons" to durationOrSeasons.trim(),
        "description" to description.trim(),
        "qualityBadge" to qualityBadge.trim().ifEmpty { "FHD" },
        "accentColorHex" to accentColorHex,
        "status" to if (status == "hidden") "hidden" else "published",
        "createdBy" to createdBy,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return raw.filterValues { it != null }.mapValues { it.value!! }
  }

  fun toUpdateMap(
    title: String,
    titleKu: String,
    mediaType: com.example.model.VodType,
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
  ): Map<String, Any> {
    val cleanPoster = posterUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
    val cleanServersJson = StreamServerJsonCodec.encode(backupServers).takeIf { it.isNotEmpty() }
    val updates =
      mutableMapOf<String, Any>(
        "title" to title.trim(),
        "titleKu" to titleKu.trim().ifEmpty { title.trim() },
        "mediaType" to mediaType.name,
        "genre" to genre.trim().ifEmpty { mediaType.labelKuFallback() },
        "streamUrl" to normalizeHttpUrlInput(streamUrl),
        "year" to year.trim().ifEmpty { "2025" },
        "durationOrSeasons" to durationOrSeasons.trim(),
        "description" to description.trim(),
        "qualityBadge" to qualityBadge.trim().ifEmpty { "FHD" },
        "accentColorHex" to accentColorHex,
        "status" to if (status == "hidden") "hidden" else "published",
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    if (cleanPoster != null) {
      updates["posterUrl"] = cleanPoster
    } else {
      updates["posterUrl"] = FieldValue.delete()
    }
    if (cleanServersJson != null) {
      updates["serversJson"] = cleanServersJson
    } else {
      updates["serversJson"] = FieldValue.delete()
    }
    return updates
  }
}

@Keep
@IgnoreExtraProperties
data class FirestorePromoSlide(
  @DocumentId val id: String = "",
  val titleKu: String = "",
  val subtitleKu: String = "",
  val imageUrl: String = "",
  val categoryTag: String = "",
  val targetChannelId: String = "",
  val sortOrder: Int = 0,
  val status: String = "published",
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toPromoSlide(): com.example.model.PromoSlide =
    com.example.model.PromoSlide(
      id = id,
      titleKu = titleKu,
      subtitleKu = subtitleKu,
      imageUrl = imageUrl,
      categoryTag = categoryTag,
      targetChannelId = targetChannelId,
      sortOrder = sortOrder.coerceIn(0, 1000),
      status = if (status == "hidden") "hidden" else "published",
      isCustom = true,
    )
}

object PromoSlidePayloads {
  private val validHttpRegex = Regex("^https?://.+")
  private val validIdRegex = Regex("^[a-zA-Z0-9_\\-]+$")

  fun isValidId(id: String): Boolean = id.length in 1..128 && validIdRegex.matches(id)

  fun isValidHttpUrl(url: String): Boolean {
    val clean = normalizeHttpUrlInput(url)
    return clean.length in 8..1000 && validHttpRegex.matches(clean)
  }

  fun toCreateMap(
    titleKu: String,
    subtitleKu: String,
    imageUrl: String,
    categoryTag: String,
    targetChannelId: String,
    sortOrder: Int,
    status: String,
    createdBy: String,
  ): Map<String, Any> =
    mapOf(
      "titleKu" to titleKu.trim(),
      "subtitleKu" to subtitleKu.trim(),
      "imageUrl" to normalizeHttpUrlInput(imageUrl),
      "categoryTag" to categoryTag.trim(),
      "targetChannelId" to targetChannelId.trim(),
      "sortOrder" to sortOrder.coerceIn(0, 1000),
      "status" to if (status == "hidden") "hidden" else "published",
      "createdBy" to createdBy,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )

  fun toUpdateMap(
    titleKu: String,
    subtitleKu: String,
    imageUrl: String,
    categoryTag: String,
    targetChannelId: String,
    sortOrder: Int,
    status: String,
  ): Map<String, Any> =
    mapOf(
      "titleKu" to titleKu.trim(),
      "subtitleKu" to subtitleKu.trim(),
      "imageUrl" to normalizeHttpUrlInput(imageUrl),
      "categoryTag" to categoryTag.trim(),
      "targetChannelId" to targetChannelId.trim(),
      "sortOrder" to sortOrder.coerceIn(0, 1000),
      "status" to if (status == "hidden") "hidden" else "published",
      "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreEpgProgram(
  @DocumentId val id: String = "",
  val channelId: String = "",
  val titleKu: String = "",
  val titleEn: String = "",
  val startTime: String = "",
  val endTime: String = "",
  val category: String = "",
  val liveNow: Boolean = false,
  val descriptionKu: String = "",
  val descriptionEn: String = "",
  val status: String = "published",
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toTvProgram(): com.example.model.TvProgram =
    com.example.model.TvProgram(
      id = id,
      channelId = channelId,
      titleKu = titleKu,
      titleEn = titleEn,
      startTime = startTime,
      endTime = endTime,
      category = category,
      isLive = liveNow,
      descriptionKu = descriptionKu,
      descriptionEn = descriptionEn,
      status = if (status == "hidden") "hidden" else "published",
      isCustom = true,
    )
}

object EpgProgramPayloads {
  private val validIdRegex = Regex("^[a-zA-Z0-9_\\-]+$")

  fun isValidId(id: String): Boolean = id.length in 1..128 && validIdRegex.matches(id)

  fun toCreateMap(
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
    createdBy: String,
  ): Map<String, Any> =
    mapOf(
      "channelId" to channelId.trim(),
      "titleKu" to titleKu.trim(),
      "titleEn" to titleEn.trim(),
      "startTime" to startTime.trim(),
      "endTime" to endTime.trim(),
      "category" to category.trim(),
      "liveNow" to liveNow,
      "descriptionKu" to descriptionKu.trim(),
      "descriptionEn" to descriptionEn.trim(),
      "status" to if (status == "hidden") "hidden" else "published",
      "createdBy" to createdBy,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )

  fun toUpdateMap(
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
  ): Map<String, Any> =
    mapOf(
      "channelId" to channelId.trim(),
      "titleKu" to titleKu.trim(),
      "titleEn" to titleEn.trim(),
      "startTime" to startTime.trim(),
      "endTime" to endTime.trim(),
      "category" to category.trim(),
      "liveNow" to liveNow,
      "descriptionKu" to descriptionKu.trim(),
      "descriptionEn" to descriptionEn.trim(),
      "status" to if (status == "hidden") "hidden" else "published",
      "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreAppHomeConfig(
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
  val updatedBy: String = "",
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toAppHomeConfig(): com.example.model.AppHomeConfig =
    com.example.model.AppHomeConfig(
      announcementText = announcementText,
      showFeaturedSlides = showFeaturedSlides,
      showSpotlight = showSpotlight,
      showCategoryBento = showCategoryBento,
      showMoviesSection = showMoviesSection,
      showKurdishSection = showKurdishSection,
      showInternationalSection = showInternationalSection,
      showSportsSection = showSportsSection,
      showLocalSection = showLocalSection,
      kurdishSectionTitle = kurdishSectionTitle,
      internationalSectionTitle = internationalSectionTitle,
      sportsSectionTitle = sportsSectionTitle,
      localSectionTitle = localSectionTitle,
      moviesSectionTitle = moviesSectionTitle,
      categoryOrderCsv = categoryOrderCsv,
    )
}

object AppHomeConfigPayloads {
  fun toMap(config: com.example.model.AppHomeConfig, updatedBy: String): Map<String, Any> =
    mapOf(
      "announcementText" to config.announcementText.trim().take(240),
      "showFeaturedSlides" to config.showFeaturedSlides,
      "showSpotlight" to config.showSpotlight,
      "showCategoryBento" to config.showCategoryBento,
      "showMoviesSection" to config.showMoviesSection,
      "showKurdishSection" to config.showKurdishSection,
      "showInternationalSection" to config.showInternationalSection,
      "showSportsSection" to config.showSportsSection,
      "showLocalSection" to config.showLocalSection,
      "kurdishSectionTitle" to config.kurdishSectionTitle.trim().take(80),
      "internationalSectionTitle" to config.internationalSectionTitle.trim().take(80),
      "sportsSectionTitle" to config.sportsSectionTitle.trim().take(80),
      "localSectionTitle" to config.localSectionTitle.trim().take(80),
      "moviesSectionTitle" to config.moviesSectionTitle.trim().take(80),
      "categoryOrderCsv" to config.categoryOrderCsv.trim().take(600),
      "updatedBy" to updatedBy,
      "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreAppUpdateConfig(
  val enabled: Boolean = false,
  val latestVersionCode: Long = 2L,
  val latestVersionName: String = "2.0",
  val downloadUrl: String = "",
  val titleKu: String = "وەشانەکا نوو یا زافو تیڤی بەردەستە",
  val releaseNotesKu: String = "",
  val forceUpdate: Boolean = false,
  val updatedBy: String = "",
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toAppUpdateConfig(): com.example.model.AppUpdateConfig =
    com.example.model.AppUpdateConfig(
      enabled = enabled,
      latestVersionCode = latestVersionCode.toInt().coerceIn(1, 1_000_000),
      latestVersionName = latestVersionName.ifBlank { "2.0" },
      downloadUrl = downloadUrl,
      titleKu = titleKu.ifBlank { "وەشانەکا نوو یا زافو تیڤی بەردەستە" },
      releaseNotesKu = releaseNotesKu,
      forceUpdate = forceUpdate,
    )
}

object AppUpdateConfigPayloads {
  private val validHttpRegex = Regex("^https?://.+")

  fun isValidDownloadUrl(url: String): Boolean {
    val clean = normalizeHttpUrlInput(url)
    return clean.length in 8..1000 && validHttpRegex.matches(clean)
  }

  fun toMap(config: com.example.model.AppUpdateConfig, updatedBy: String): Map<String, Any> {
    val cleanUrl = normalizeHttpUrlInput(config.downloadUrl).take(1000)
    val cleanTitle = config.titleKu.trim().ifEmpty { "وەشانەکا نوو یا زافو تیڤی بەردەستە" }.take(120)
    val cleanVersionName = config.latestVersionName.trim().ifEmpty { "2.0" }.take(32)
    return mapOf(
      "enabled" to config.enabled,
      "latestVersionCode" to config.latestVersionCode.coerceIn(1, 1_000_000),
      "latestVersionName" to cleanVersionName,
      "downloadUrl" to cleanUrl,
      "titleKu" to cleanTitle,
      "releaseNotesKu" to config.releaseNotesKu.trim().take(600),
      "forceUpdate" to config.forceUpdate,
      "updatedBy" to updatedBy,
      "updatedAt" to FieldValue.serverTimestamp(),
    )
  }
}

@Keep
@IgnoreExtraProperties
data class FirestoreAppNotificationConfig(
  val enabled: Boolean = false,
  val notificationId: String = "",
  val titleKu: String = "",
  val messageKu: String = "",
  val updatedBy: String = "",
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toAppNotificationConfig(): com.example.model.AppNotificationConfig =
    com.example.model.AppNotificationConfig(
      enabled = enabled,
      notificationId = notificationId,
      titleKu = titleKu,
      messageKu = messageKu,
    )
}

object AppNotificationConfigPayloads {
  private val validIdRegex = Regex("^[a-zA-Z0-9_\\-]+$")

  fun isValidNotificationId(id: String): Boolean =
    id.length in 1..64 && validIdRegex.matches(id)

  fun toMap(
    config: com.example.model.AppNotificationConfig,
    updatedBy: String,
  ): Map<String, Any> {
    val cleanId = config.notificationId.trim().take(64)
    val cleanTitle = config.titleKu.trim().take(120)
    val cleanMessage = config.messageKu.trim().take(600)
    return mapOf(
      "enabled" to config.enabled,
      "notificationId" to cleanId,
      "titleKu" to cleanTitle,
      "messageKu" to cleanMessage,
      "updatedBy" to updatedBy,
      "updatedAt" to FieldValue.serverTimestamp(),
    )
  }
}

@Keep
@IgnoreExtraProperties
data class FirestoreSocialAccountsConfig(
  val sectionTitleKu: String = "هەژمارێن سۆشیال میدیا",
  val instagram: String = "",
  val telegram: String = "",
  val tiktok: String = "",
  val youtube: String = "",
  val facebook: String = "",
  val snapchat: String = "",
  val xTwitter: String = "",
  val whatsappOrWebsite: String = "",
  val updatedBy: String = "",
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toSocialAccountsConfig(): com.example.model.SocialAccountsConfig =
    com.example.model.SocialAccountsConfig(
      sectionTitleKu = sectionTitleKu.ifBlank { "هەژمارێن سۆشیال میدیا" },
      instagram = instagram,
      telegram = telegram,
      tiktok = tiktok,
      youtube = youtube,
      facebook = facebook,
      snapchat = snapchat,
      xTwitter = xTwitter,
      whatsappOrWebsite = whatsappOrWebsite,
    )
}

object SocialAccountsConfigPayloads {
  fun isSafeValue(value: String): Boolean {
    val clean = value.trim()
    if (clean.length > 300) return false
    if (clean.isEmpty()) return true
    if (clean.startsWith("javascript:", ignoreCase = true) ||
      clean.startsWith("file:", ignoreCase = true) ||
      clean.startsWith("content:", ignoreCase = true)
    ) {
      return false
    }
    return !clean.contains("://") ||
      clean.startsWith("https://", ignoreCase = true) ||
      clean.startsWith("http://", ignoreCase = true)
  }

  fun toMap(config: com.example.model.SocialAccountsConfig, updatedBy: String): Map<String, Any> =
    mapOf(
      "sectionTitleKu" to config.sectionTitleKu.trim().ifEmpty { "هەژمارێن سۆشیال میدیا" }.take(120),
      "instagram" to config.instagram.trim().take(300),
      "telegram" to config.telegram.trim().take(300),
      "tiktok" to config.tiktok.trim().take(300),
      "youtube" to config.youtube.trim().take(300),
      "facebook" to config.facebook.trim().take(300),
      "snapchat" to config.snapchat.trim().take(300),
      "xTwitter" to config.xTwitter.trim().take(300),
      "whatsappOrWebsite" to config.whatsappOrWebsite.trim().take(300),
      "updatedBy" to updatedBy,
      "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreAppIconsConfig(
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
  val updatedBy: String = "",
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toAppIconsConfig(): com.example.model.AppIconsConfig =
    com.example.model.AppIconsConfig(
      appLogoUrl = appLogoUrl,
      topMenu = topMenu,
      topSearch = topSearch,
      topSettings = topSettings,
      topDownload = topDownload,
      navHome = navHome,
      navLiveTv = navLiveTv,
      navMovies = navMovies,
      navEvents = navEvents,
      navLibrary = navLibrary,
      navFavorites = navFavorites,
      navAbout = navAbout,
      navAdmin = navAdmin,
      catAll = catAll,
      catFavorites = catFavorites,
      catKurdish = catKurdish,
      catLocal = catLocal,
      catSports = catSports,
      catBeinSports = catBeinSports,
      catAlwanSport = catAlwanSport,
      catSoloSport = catSoloSport,
      catKurdSport = catKurdSport,
      catKurdMovies = catKurdMovies,
      catBeinEnt = catBeinEnt,
      catMbc = catMbc,
      catMovie = catMovie,
      catQuran = catQuran,
      catKids = catKids,
      catTurkish = catTurkish,
      cat4kUhd = cat4kUhd,
      catOsn = catOsn,
      catInternational = catInternational,
    )
}

object AppIconsConfigPayloads {
  private val validHttpRegex = Regex("^https?://.+")
  private val validIconPresetRegex = Regex("^icon:[a-zA-Z0-9_]{1,40}$")

  fun isSafeLogoUrl(value: String): Boolean {
    val clean = normalizeHttpUrlInput(value)
    if (clean.isEmpty()) return true
    return clean.length in 8..1000 && validHttpRegex.matches(clean)
  }

  fun isSafeIconValue(value: String): Boolean {
    val clean = normalizeHttpUrlInput(value)
    if (clean.isEmpty()) return true
    if (validIconPresetRegex.matches(clean)) return true
    return clean.length in 8..1000 && validHttpRegex.matches(clean)
  }

  fun toMap(config: com.example.model.AppIconsConfig, updatedBy: String): Map<String, Any> =
    mapOf(
      "appLogoUrl" to normalizeHttpUrlInput(config.appLogoUrl).take(1000),
      "topMenu" to normalizeHttpUrlInput(config.topMenu).take(1000),
      "topSearch" to normalizeHttpUrlInput(config.topSearch).take(1000),
      "topSettings" to normalizeHttpUrlInput(config.topSettings).take(1000),
      "topDownload" to normalizeHttpUrlInput(config.topDownload).take(1000),
      "navHome" to normalizeHttpUrlInput(config.navHome).take(1000),
      "navLiveTv" to normalizeHttpUrlInput(config.navLiveTv).take(1000),
      "navMovies" to normalizeHttpUrlInput(config.navMovies).take(1000),
      "navEvents" to normalizeHttpUrlInput(config.navEvents).take(1000),
      "navLibrary" to normalizeHttpUrlInput(config.navLibrary).take(1000),
      "navFavorites" to normalizeHttpUrlInput(config.navFavorites).take(1000),
      "navAbout" to normalizeHttpUrlInput(config.navAbout).take(1000),
      "navAdmin" to normalizeHttpUrlInput(config.navAdmin).take(1000),
      "catAll" to normalizeHttpUrlInput(config.catAll).take(1000),
      "catFavorites" to normalizeHttpUrlInput(config.catFavorites).take(1000),
      "catKurdish" to normalizeHttpUrlInput(config.catKurdish).take(1000),
      "catLocal" to normalizeHttpUrlInput(config.catLocal).take(1000),
      "catSports" to normalizeHttpUrlInput(config.catSports).take(1000),
      "catBeinSports" to normalizeHttpUrlInput(config.catBeinSports).take(1000),
      "catAlwanSport" to normalizeHttpUrlInput(config.catAlwanSport).take(1000),
      "catSoloSport" to normalizeHttpUrlInput(config.catSoloSport).take(1000),
      "catKurdSport" to normalizeHttpUrlInput(config.catKurdSport).take(1000),
      "catKurdMovies" to normalizeHttpUrlInput(config.catKurdMovies).take(1000),
      "catBeinEnt" to normalizeHttpUrlInput(config.catBeinEnt).take(1000),
      "catMbc" to normalizeHttpUrlInput(config.catMbc).take(1000),
      "catMovie" to normalizeHttpUrlInput(config.catMovie).take(1000),
      "catQuran" to normalizeHttpUrlInput(config.catQuran).take(1000),
      "catKids" to normalizeHttpUrlInput(config.catKids).take(1000),
      "catTurkish" to normalizeHttpUrlInput(config.catTurkish).take(1000),
      "cat4kUhd" to normalizeHttpUrlInput(config.cat4kUhd).take(1000),
      "catOsn" to normalizeHttpUrlInput(config.catOsn).take(1000),
      "catInternational" to normalizeHttpUrlInput(config.catInternational).take(1000),
      "updatedBy" to updatedBy,
      "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreMatchItem(
  @DocumentId val id: String = "",
  val homeTeam: String = "",
  val awayTeam: String = "",
  val homeLogoUrl: String? = null,
  val awayLogoUrl: String? = null,
  val homeScore: Int? = null,
  val awayScore: Int? = null,
  val leagueName: String = "",
  val matchTimeText: String = "",
  val dateKey: String = "",
  val matchStatus: String = com.example.model.MatchStatus.UPCOMING.name,
  val targetChannelId: String = "bein_sports_1",
  val channelLabel: String = "beIN Sports 1",
  val status: String = "published",
  val accentColorHex: Long = 0xFF10B981L,
  val createdBy: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toMatchFixture(): com.example.model.MatchFixture {
    val safeMatchStatus =
      enumValues<com.example.model.MatchStatus>().firstOrNull { it.name == matchStatus }
        ?: com.example.model.MatchStatus.UPCOMING
    return com.example.model.MatchFixture(
      id = id,
      homeTeam = homeTeam,
      awayTeam = awayTeam,
      homeLogoUrl = homeLogoUrl?.takeIf { it.isNotBlank() },
      awayLogoUrl = awayLogoUrl?.takeIf { it.isNotBlank() },
      homeScore = homeScore?.coerceIn(0, 99),
      awayScore = awayScore?.coerceIn(0, 99),
      leagueName = leagueName,
      matchTimeText = matchTimeText,
      dateKey = dateKey,
      startEpochMillis = 0L,
      matchStatus = safeMatchStatus,
      targetChannelId = targetChannelId.ifBlank { "bein_sports_1" },
      channelLabel = channelLabel.ifBlank { "beIN Sports 1" },
      publishStatus = if (status == "hidden") "hidden" else "published",
      isAdminCustom = true,
      accentColorHex = accentColorHex,
    )
  }
}

object MatchFirestorePayloads {
  private val validHttpRegex = Regex("^https?://.+")
  private val validIdRegex = Regex("^[a-zA-Z0-9_\\-]+$")
  private val validDateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}$")

  fun isValidId(id: String): Boolean = id.length in 1..128 && validIdRegex.matches(id)

  fun isValidHttpUrl(url: String): Boolean {
    val clean = normalizeHttpUrlInput(url)
    return clean.length in 8..1000 && validHttpRegex.matches(clean)
  }

  fun isValidDateKey(dateKey: String): Boolean = validDateRegex.matches(dateKey)

  fun toCreateMap(
    homeTeam: String,
    awayTeam: String,
    homeLogoUrl: String?,
    awayLogoUrl: String?,
    homeScore: Int?,
    awayScore: Int?,
    leagueName: String,
    matchTimeText: String,
    dateKey: String,
    matchStatus: com.example.model.MatchStatus,
    targetChannelId: String,
    channelLabel: String,
    status: String,
    accentColorHex: Long,
    createdBy: String,
  ): Map<String, Any> {
    val cleanHomeLogo = homeLogoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
    val cleanAwayLogo = awayLogoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
    val raw: Map<String, Any?> =
      mapOf(
        "homeTeam" to homeTeam.trim(),
        "awayTeam" to awayTeam.trim(),
        "homeLogoUrl" to cleanHomeLogo,
        "awayLogoUrl" to cleanAwayLogo,
        "homeScore" to homeScore?.coerceIn(0, 99),
        "awayScore" to awayScore?.coerceIn(0, 99),
        "leagueName" to leagueName.trim(),
        "matchTimeText" to matchTimeText.trim(),
        "dateKey" to dateKey.trim(),
        "matchStatus" to matchStatus.name,
        "targetChannelId" to targetChannelId.trim(),
        "channelLabel" to channelLabel.trim().ifEmpty { "beIN Sports 1" },
        "status" to if (status == "hidden") "hidden" else "published",
        "accentColorHex" to accentColorHex,
        "createdBy" to createdBy,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    return raw.filterValues { it != null }.mapValues { it.value!! }
  }

  fun toUpdateMap(
    homeTeam: String,
    awayTeam: String,
    homeLogoUrl: String?,
    awayLogoUrl: String?,
    homeScore: Int?,
    awayScore: Int?,
    leagueName: String,
    matchTimeText: String,
    dateKey: String,
    matchStatus: com.example.model.MatchStatus,
    targetChannelId: String,
    channelLabel: String,
    status: String,
    accentColorHex: Long,
  ): Map<String, Any> {
    val cleanHomeLogo = homeLogoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
    val cleanAwayLogo = awayLogoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
    val updates =
      mutableMapOf<String, Any>(
        "homeTeam" to homeTeam.trim(),
        "awayTeam" to awayTeam.trim(),
        "leagueName" to leagueName.trim(),
        "matchTimeText" to matchTimeText.trim(),
        "dateKey" to dateKey.trim(),
        "matchStatus" to matchStatus.name,
        "targetChannelId" to targetChannelId.trim(),
        "channelLabel" to channelLabel.trim().ifEmpty { "beIN Sports 1" },
        "status" to if (status == "hidden") "hidden" else "published",
        "accentColorHex" to accentColorHex,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    if (cleanHomeLogo != null) updates["homeLogoUrl"] = cleanHomeLogo else updates["homeLogoUrl"] = FieldValue.delete()
    if (cleanAwayLogo != null) updates["awayLogoUrl"] = cleanAwayLogo else updates["awayLogoUrl"] = FieldValue.delete()
    if (homeScore != null) updates["homeScore"] = homeScore.coerceIn(0, 99) else updates["homeScore"] = FieldValue.delete()
    if (awayScore != null) updates["awayScore"] = awayScore.coerceIn(0, 99) else updates["awayScore"] = FieldValue.delete()
    return updates
  }
}




