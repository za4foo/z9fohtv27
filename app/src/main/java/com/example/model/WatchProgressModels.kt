package com.example.model

import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

data class VodWatchProgress(
  val storageKey: String,
  val vodId: String,
  val season: Int? = null,
  val episode: Int? = null,
  val episodeTitle: String = "",
  val positionMs: Long = 0L,
  val durationMs: Long = 0L,
  val updatedAtMs: Long = 0L,
) {
  val progressFraction: Float
    get() =
      if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
      else 0f

  val isCompleted: Boolean
    get() = durationMs > 0L && positionMs >= (durationMs * 0.94).toLong()

  val hasResumableProgress: Boolean
    get() = positionMs >= 10_000L && !isCompleted

  companion object {
    fun episodeStorageKey(vodId: String, season: Int?, episode: Int?): String =
      if (season != null && episode != null) "${vodId}::s${season}_e${episode}" else vodId

    fun formatDurationMs(ms: Long): String {
      val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
      val h = totalSec / 3600
      val m = (totalSec % 3600) / 60
      val s = totalSec % 60
      return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
      else String.format(Locale.US, "%02d:%02d", m, s)
    }

    fun encodeMap(map: Map<String, VodWatchProgress>): String {
      val arr = JSONArray()
      map.values
        .sortedByDescending { it.updatedAtMs }
        .take(160)
        .forEach { item ->
          arr.put(
            JSONObject().apply {
              put("storageKey", item.storageKey)
              put("vodId", item.vodId)
              if (item.season != null) put("season", item.season)
              if (item.episode != null) put("episode", item.episode)
              put("episodeTitle", item.episodeTitle)
              put("positionMs", item.positionMs)
              put("durationMs", item.durationMs)
              put("updatedAtMs", item.updatedAtMs)
            },
          )
        }
      return arr.toString()
    }

    fun decodeMap(raw: String): Map<String, VodWatchProgress> {
      if (raw.isBlank() || raw == "{}" || raw == "[]") return emptyMap()
      return runCatching {
        val arr = JSONArray(raw)
        buildMap {
          for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val storageKey = obj.optString("storageKey")
            val vodId = obj.optString("vodId")
            if (storageKey.isBlank() || vodId.isBlank()) continue
            val season = if (obj.has("season") && !obj.isNull("season")) obj.optInt("season") else null
            val episode = if (obj.has("episode") && !obj.isNull("episode")) obj.optInt("episode") else null
            put(
              storageKey,
              VodWatchProgress(
                storageKey = storageKey,
                vodId = vodId,
                season = season,
                episode = episode,
                episodeTitle = obj.optString("episodeTitle", ""),
                positionMs = obj.optLong("positionMs", 0L).coerceAtLeast(0L),
                durationMs = obj.optLong("durationMs", 0L).coerceAtLeast(0L),
                updatedAtMs = obj.optLong("updatedAtMs", 0L).coerceAtLeast(0L),
              ),
            )
          }
        }
      }.getOrDefault(emptyMap())
    }
  }
}
