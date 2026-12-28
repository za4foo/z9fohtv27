package com.example.model

import org.json.JSONArray
import org.json.JSONObject

fun normalizeHttpUrlInput(url: String): String {
  val trimmed = url.trim()
  return when {
    trimmed.startsWith("https://", ignoreCase = true) -> "https://" + trimmed.substring(8)
    trimmed.startsWith("http://", ignoreCase = true) -> "http://" + trimmed.substring(7)
    else -> trimmed
  }
}

data class StreamServerOption(
  val id: String,
  val name: String,
  val streamUrl: String,
  val isCustom: Boolean = false,
  val season: Int? = null,
  val episode: Int? = null,
  val episodeTitle: String = "",
  val thumbnailUrl: String? = null,
)

object StreamServerJsonCodec {
  private val validHttpRegex = Regex("^https?://.+")

  fun isValidUrl(url: String): Boolean {
    val clean = normalizeHttpUrlInput(url)
    return clean.length in 8..1000 && validHttpRegex.matches(clean)
  }

  fun encode(servers: List<StreamServerOption>): String {
    if (servers.isEmpty()) return ""
    val arr = JSONArray()
    servers.forEachIndexed { idx, srv ->
      val cleanUrl = normalizeHttpUrlInput(srv.streamUrl)
      if (!isValidUrl(cleanUrl)) return@forEachIndexed
      val cleanName = srv.name.trim().ifBlank { "Server ${idx + 2}" }.take(60)
      val cleanId = srv.id.trim().ifBlank { "srv_${idx + 2}" }.take(64)
      arr.put(
        JSONObject().apply {
          put("id", cleanId)
          put("name", cleanName)
          put("streamUrl", cleanUrl)
          srv.season?.let { if (it > 0) put("season", it) }
          srv.episode?.let { if (it > 0) put("episode", it) }
          if (srv.episodeTitle.isNotBlank()) {
            put("episodeTitle", srv.episodeTitle.trim().take(80))
          }
          val cleanThumb = srv.thumbnailUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { isValidUrl(it) }
          if (cleanThumb != null) {
            put("thumbnailUrl", cleanThumb)
          }
        }
      )
    }
    return if (arr.length() == 0) "" else arr.toString()
  }

  fun decode(raw: String?, markAsCustom: Boolean = false): List<StreamServerOption> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val url = obj.optString("streamUrl").trim()
          if (!isValidUrl(url)) continue
          val id = obj.optString("id").trim().ifBlank { "srv_admin_${i + 2}" }
          val name = obj.optString("name").trim().ifBlank { "Server ${i + 2}" }
          val season = if (obj.has("season")) obj.optInt("season", 0).takeIf { it > 0 } else null
          val episode = if (obj.has("episode")) obj.optInt("episode", 0).takeIf { it > 0 } else null
          val episodeTitle = obj.optString("episodeTitle").trim()
          val thumb = obj.optString("thumbnailUrl").trim().takeIf { isValidUrl(it) }
          add(
            StreamServerOption(
              id = id,
              name = name,
              streamUrl = url,
              isCustom = markAsCustom,
              season = season,
              episode = episode,
              episodeTitle = episodeTitle,
              thumbnailUrl = thumb,
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }
}
