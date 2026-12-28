package com.example.model

enum class ChannelCategory(
  val labelKu: String,
  val labelEn: String,
) {
  ALL(labelKu = "هەمی", labelEn = "All"),
  KURDISH(labelKu = "کوردی", labelEn = "Kurdish"),
  LOCAL(labelKu = "کوردی نافخۆیی", labelEn = "Kurdish Local"),
  INTERNATIONAL(labelKu = "جیهانی", labelEn = "International"),
  SPORTS(labelKu = "وەرزشی", labelEn = "Sports"),
  BEIN_SPORTS(labelKu = "beIN Sports", labelEn = "beIN Sports"),
  ALWAN_SPORT(labelKu = "Alwan Sport", labelEn = "Alwan Sport"),
  SOLO_SPORT(labelKu = "Solo Sport", labelEn = "Solo Sport"),
  KURD_SPORT(labelKu = "Kurd Sport", labelEn = "Kurd Sport"),
  KURD_MOVIES(labelKu = "Kurd Movies", labelEn = "Kurd Movies"),
  BEIN_ENTERTAINMENT(labelKu = "beIN Entertainment", labelEn = "beIN Entertainment"),
  MBC(labelKu = "MBC", labelEn = "MBC"),
  MOVIE(labelKu = "Movie", labelEn = "Movie"),
  QURAN(labelKu = "قورئان", labelEn = "Quran"),
  KIDS(labelKu = "زارۆکان", labelEn = "Kids"),
  TURKISH(labelKu = "تورکی", labelEn = "Turkish"),
  UHD_4K(labelKu = "4K UHD", labelEn = "4K UHD"),
  OSN(labelKu = "OSN", labelEn = "OSN"),
  FAVORITES(labelKu = "دڵخواز", labelEn = "Favorites");

  fun builtInPackageId(): String = "builtin_pkg_${name.lowercase()}"

  fun defaultAccentColorHex(): Long =
    when (this) {
      KURDISH -> 0xFF10B981L
      LOCAL -> 0xFF06B6D4L
      TURKISH -> 0xFFEF4444L
      UHD_4K -> 0xFFF59E0BL
      OSN -> 0xFFE11D8CL
      INTERNATIONAL -> 0xFF3B82F6L
      SPORTS -> 0xFFE50914L
      BEIN_SPORTS -> 0xFFDC2626L
      ALWAN_SPORT -> 0xFF10B981L
      SOLO_SPORT -> 0xFFF59E0BL
      KURD_SPORT -> 0xFF059669L
      KURD_MOVIES -> 0xFFE11D48L
      BEIN_ENTERTAINMENT -> 0xFF8B5CF6L
      MBC -> 0xFFD946EFL
      MOVIE -> 0xFFF59E0BL
      QURAN -> 0xFF10B981L
      KIDS -> 0xFFFBBF24L
      ALL, FAVORITES -> 0xFFE50914L
    }
}

object ChannelCategoryOrder {
  val defaultOrder: List<ChannelCategory> =
    listOf(
      ChannelCategory.KURDISH,
      ChannelCategory.LOCAL,
      ChannelCategory.TURKISH,
      ChannelCategory.UHD_4K,
      ChannelCategory.OSN,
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
    )

  private val builtInByPkgId: Map<String, ChannelCategory> =
    defaultOrder.associateBy { it.builtInPackageId() }

  fun builtInCategoryFromPackageId(packageId: String?): ChannelCategory? =
    packageId?.trim()?.lowercase()?.let { builtInByPkgId[it] }

  fun resolve(orderCsv: String): List<ChannelCategory> {
    if (orderCsv.isBlank()) return defaultOrder
    val parsed =
      orderCsv
        .split(',')
        .mapNotNull { raw ->
          val key = raw.trim()
          if (key.isEmpty()) null
          else defaultOrder.firstOrNull { it.name.equals(key, ignoreCase = true) }
        }
        .distinct()
    val missing = defaultOrder.filter { it !in parsed }
    return parsed + missing
  }

  fun buildBuiltInPackages(
    orderCsv: String,
    overridesByCategory: Map<ChannelCategory, CustomChannelPackage>,
  ): List<CustomChannelPackage> {
    val ordered = resolve(orderCsv)
    return ordered
      .mapIndexed { idx, cat ->
        val defaultSort = (idx + 1) * 10
        val override = overridesByCategory[cat]
        if (override != null) {
          override.copy(
            id = cat.builtInPackageId(),
            nameKu = override.nameKu.ifBlank { cat.labelKu },
            nameEn = override.nameEn.ifBlank { cat.labelEn },
            isCustom = false,
          )
        } else {
          CustomChannelPackage(
            id = cat.builtInPackageId(),
            nameKu = cat.labelKu,
            nameEn = cat.labelEn,
            logoUrl = null,
            accentColorHex = cat.defaultAccentColorHex(),
            sortOrder = defaultSort,
            status = "published",
            isCustom = false,
          )
        }
      }
      .sortedWith(compareBy<CustomChannelPackage>({ it.sortOrder }, { ordered.indexOf(builtInCategoryFromPackageId(it.id)) }))
  }

  fun resolveVisible(
    orderCsv: String,
    overridesByCategory: Map<ChannelCategory, CustomChannelPackage>,
  ): List<ChannelCategory> {
    if (overridesByCategory.isEmpty()) return resolve(orderCsv)
    return buildBuiltInPackages(orderCsv, overridesByCategory)
      .filter { it.status == "published" }
      .mapNotNull { builtInCategoryFromPackageId(it.id) }
  }

  fun encode(order: List<ChannelCategory>): String =
    order
      .filter { it in defaultOrder }
      .distinct()
      .joinToString(",") { it.name }
}

data class CustomChannelPackage(
  val id: String,
  val nameKu: String,
  val nameEn: String,
  val logoUrl: String? = null,
  val accentColorHex: Long = 0xFFE50914L,
  val sortOrder: Int = 100,
  val status: String = "published",
  val isCustom: Boolean = true,
) {
  fun localizedName(language: AppLanguage): String =
    when (language) {
      AppLanguage.ENGLISH -> nameEn.ifBlank { nameKu }
      else -> nameKu.ifBlank { nameEn }
    }
}

data class TvChannel(
  val id: String,
  val name: String,
  val nameKu: String,
  val category: ChannelCategory,
  val streamUrl: String,
  val logoUrl: String? = null,
  val qualityBadge: String = "HD",
  val tagline: String = "",
  val accentColorHex: Long = 0xFFD11F2E,
  val isCustom: Boolean = false,
  val status: String = "published",
  val backupServers: List<StreamServerOption> = emptyList(),
  val customPackageId: String? = null,
) {
  fun belongsToPackage(packageId: String): Boolean {
    val builtInCat = ChannelCategoryOrder.builtInCategoryFromPackageId(packageId)
    return if (builtInCat != null) {
      category == builtInCat || customPackageId == packageId
    } else {
      customPackageId == packageId
    }
  }
}

object ChannelListOrderHelper {
  fun applyOrder(
    channels: List<TvChannel>,
    orderedIds: List<String>,
  ): List<TvChannel> {
    if (orderedIds.isEmpty() || channels.size <= 1) return channels
    val byId = channels.associateBy { it.id }
    val seen = HashSet<String>(channels.size)
    val ordered = ArrayList<TvChannel>(channels.size)
    orderedIds.forEach { id ->
      if (seen.add(id)) {
        byId[id]?.let { ordered.add(it) }
      }
    }
    channels.forEach { channel ->
      if (seen.add(channel.id)) {
        ordered.add(channel)
      }
    }
    return ordered
  }

  fun moveChannelToTarget(
    currentIds: List<String>,
    channelId: String,
    targetChannelId: String,
  ): List<String> {
    if (channelId == targetChannelId) return currentIds
    val mutable = currentIds.distinct().toMutableList()
    val fromIndex = mutable.indexOf(channelId)
    val toIndex = mutable.indexOf(targetChannelId)
    if (fromIndex < 0 || toIndex < 0 || fromIndex == toIndex) return currentIds
    val moved = mutable.removeAt(fromIndex)
    mutable.add(toIndex, moved)
    return mutable
  }
}
