package com.example.model

import org.json.JSONObject

enum class AppThemeMode(
  val code: String,
  val labelEn: String,
  val labelKu: String,
  val labelAr: String,
) {
  LIGHT("light", "Light", "ڕووناک (Light)", "فاتح (Light)"),
  DARK("dark", "Dark", "تاری (Dark)", "داكن (Dark)"),
  SYSTEM("system", "System Default", "وەک سیستەمی (System)", "افتراضي النظام (System)");

  fun localizedLabel(lang: AppLanguage): String =
    when (lang) {
      AppLanguage.ENGLISH -> labelEn
      AppLanguage.ARABIC -> labelAr
      AppLanguage.BADINI, AppLanguage.SORANI -> labelKu
    }

  companion object {
    fun fromCode(code: String?): AppThemeMode =
      entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DARK
  }
}

enum class SubtitleFontFamily(val code: String, val label: String) {
  DEFAULT("default", "Default"),
  SANS("sans", "Sans"),
  SERIF("serif", "Serif"),
  MONO("mono", "Mono");

  companion object {
    fun fromCode(code: String?): SubtitleFontFamily =
      entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DEFAULT
  }
}

enum class SubtitleEdgeType(val code: String, val label: String) {
  NONE("none", "None"),
  OUTLINE("outline", "Outline"),
  SHADOW("shadow", "Shadow");

  companion object {
    fun fromCode(code: String?): SubtitleEdgeType =
      entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NONE
  }
}

data class SubtitleStyleConfig(
  val fontFamily: SubtitleFontFamily = SubtitleFontFamily.DEFAULT,
  val textSizePercent: Int = 100,
  val textColorHex: Long = 0xFFFFFFFFL,
  val textOpacityPercent: Int = 100,
  val edgeType: SubtitleEdgeType = SubtitleEdgeType.NONE,
  val backgroundOpacityPercent: Int = 0,
  val verticalPositionPercent: Int = 0,
) {
  fun toJsonString(): String =
    JSONObject()
      .apply {
        put("fontFamily", fontFamily.code)
        put("textSizePercent", textSizePercent)
        put("textColorHex", textColorHex)
        put("textOpacityPercent", textOpacityPercent)
        put("edgeType", edgeType.code)
        put("backgroundOpacityPercent", backgroundOpacityPercent)
        put("verticalPositionPercent", verticalPositionPercent)
      }
      .toString()

  companion object {
    val PRESET_COLORS: List<Long> =
      listOf(
        0xFFFFFFFFL,
        0xFFEAB308L,
        0xFF38BDF8L,
        0xFF4ADE80L,
        0xFFEF4444L,
        0xFFA78BFAL,
      )

    fun fromJsonString(raw: String?): SubtitleStyleConfig {
      if (raw.isNullOrBlank()) return SubtitleStyleConfig()
      return runCatching {
        val obj = JSONObject(raw)
        SubtitleStyleConfig(
          fontFamily = SubtitleFontFamily.fromCode(obj.optString("fontFamily")),
          textSizePercent = obj.optInt("textSizePercent", 100).coerceIn(50, 200),
          textColorHex = obj.optLong("textColorHex", 0xFFFFFFFFL),
          textOpacityPercent = obj.optInt("textOpacityPercent", 100).coerceIn(25, 100),
          edgeType = SubtitleEdgeType.fromCode(obj.optString("edgeType")),
          backgroundOpacityPercent = obj.optInt("backgroundOpacityPercent", 0).coerceIn(0, 100),
          verticalPositionPercent = obj.optInt("verticalPositionPercent", 0).coerceIn(0, 30),
        )
      }.getOrDefault(SubtitleStyleConfig())
    }
  }
}

enum class MediaLanguageOption(
  val code: String,
  val label: String,
  val bcp47: String?,
  val subtitleOnly: Boolean = false,
) {
  SYSTEM_DEFAULT("system", "System Default", null),
  DISABLED("off", "Disabled (Off)", "", subtitleOnly = true),
  KURDISH("ku", "Kurdish (کوردی)", "ku"),
  ENGLISH("en", "English", "en"),
  ARABIC("ar", "Arabic", "ar"),
  TURKISH("tr", "Turkish", "tr"),
  FRENCH("fr", "French", "fr"),
  SPANISH("es", "Spanish", "es"),
  PORTUGUESE("pt", "Portuguese", "pt"),
  GERMAN("de", "German", "de"),
  ITALIAN("it", "Italian", "it"),
  RUSSIAN("ru", "Russian", "ru"),
  CHINESE("zh", "Chinese", "zh"),
  HINDI("hi", "Hindi", "hi", subtitleOnly = true);

  companion object {
    val audioOptions: List<MediaLanguageOption> = entries.filterNot { it.subtitleOnly }
    val subtitleOptions: List<MediaLanguageOption> = entries.toList()

    fun fromCode(code: String?): MediaLanguageOption =
      entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SYSTEM_DEFAULT
  }
}

data class UserSettingsState(
  val liveEventNotifications: Boolean = true,
  val parentalControlsEnabled: Boolean = false,
  val parentalPin: String = "",
  val themeMode: AppThemeMode = AppThemeMode.DARK,
  val preferredAudioCode: String = MediaLanguageOption.SYSTEM_DEFAULT.code,
  val preferredSubtitleCode: String = MediaLanguageOption.SYSTEM_DEFAULT.code,
  val subtitleStyle: SubtitleStyleConfig = SubtitleStyleConfig(),
  val maxSimultaneousDownloads: Int = 2,
  val downloadOnWifiOnly: Boolean = true,
) {
  val preferredAudioOption: MediaLanguageOption
    get() = MediaLanguageOption.fromCode(preferredAudioCode)

  val preferredSubtitleOption: MediaLanguageOption
    get() = MediaLanguageOption.fromCode(preferredSubtitleCode)
}

object AppSupportConstants {
  const val WEBSITE_URL = "https://z9tvplus.carrd.co/"
  const val DOWNLOADER_CODE_PHONE = "1947668"
  const val DOWNLOADER_CODE_TV = "7137206"
  const val DOWNLOADER_CODE = DOWNLOADER_CODE_PHONE
}
