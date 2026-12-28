package com.example.data

import com.example.model.normalizeHttpUrlInput
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

data class M3uParsedChannel(
  val tempId: String,
  val name: String,
  val streamUrl: String,
  val logoUrl: String? = null,
  val groupTitle: String = "",
  val qualityBadge: String = "HD",
  val selected: Boolean = true,
)

object M3uPlaylistParser {
  private val attrRegex = Regex("""([A-Za-z0-9_-]+)="([^"]*)"""")

  fun parse(rawText: String): List<M3uParsedChannel> {
    if (rawText.isBlank()) return emptyList()
    val lines = rawText.lineSequence().map { it.trim() }.toList()
    val results = ArrayList<M3uParsedChannel>()
    val seenUrls = HashSet<String>()

    var pendingName: String? = null
    var pendingLogo: String? = null
    var pendingGroup: String = ""

    for (line in lines) {
      if (line.isEmpty()) continue
      if (line.startsWith("#EXTINF", ignoreCase = true)) {
        val headerPart = line.substringBeforeLast(',', missingDelimiterValue = line)
        val displayTitle = line.substringAfterLast(',', missingDelimiterValue = "").trim()
        val attrs =
          attrRegex.findAll(headerPart).associate { match ->
            match.groupValues[1].lowercase(Locale.US) to match.groupValues[2].trim()
          }
        val tvgName = attrs["tvg-name"].orEmpty()
        pendingName = displayTitle.ifBlank { tvgName }.take(80)
        pendingLogo =
          attrs["tvg-logo"]
            ?.let { normalizeHttpUrlInput(it) }
            ?.takeIf { ChannelFirestorePayloads.isValidHttpUrl(it) }
        pendingGroup = attrs["group-title"].orEmpty().take(60)
      } else if (line.startsWith("#")) {
        continue
      } else {
        val url = normalizeHttpUrlInput(line)
        if (ChannelFirestorePayloads.isValidHttpUrl(url) && seenUrls.add(url.lowercase(Locale.US))) {
          val resolvedName =
            pendingName
              ?.takeIf { it.isNotBlank() }
              ?: deriveFallbackNameFromUrl(url, results.size + 1)
          val quality = detectQualityBadge(resolvedName, pendingGroup, url)
          results.add(
            M3uParsedChannel(
              tempId = "m3u_${results.size}_${url.hashCode()}",
              name = resolvedName.take(80),
              streamUrl = url,
              logoUrl = pendingLogo,
              groupTitle = pendingGroup,
              qualityBadge = quality,
              selected = true,
            ),
          )
        }
        pendingName = null
        pendingLogo = null
        pendingGroup = ""
      }
    }
    return results
  }

  suspend fun fetchFromUrl(
    client: OkHttpClient,
    playlistUrl: String,
  ): Result<List<M3uParsedChannel>> =
    withContext(Dispatchers.IO) {
      runCatching {
        val cleanUrl = normalizeHttpUrlInput(playlistUrl)
        require(ChannelFirestorePayloads.isValidHttpUrl(cleanUrl)) {
          "Please enter a valid http:// or https:// M3U playlist URL"
        }
        val req =
          Request.Builder()
            .url(cleanUrl)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
            .get()
            .build()
        client.newCall(req).execute().use { resp ->
          if (!resp.isSuccessful) {
            error("HTTP ${resp.code} while loading M3U playlist")
          }
          val body = resp.body ?: error("Empty response from M3U URL")
          val text = body.string().take(4 * 1024 * 1024)
          val parsed = parse(text)
          require(parsed.isNotEmpty()) {
            "No valid stream URLs found in this M3U playlist"
          }
          parsed
        }
      }
    }

  private fun deriveFallbackNameFromUrl(url: String, index: Int): String {
    val lastSeg =
      url.substringBefore('?')
        .substringAfterLast('/', "")
        .substringBeforeLast('.')
        .trim()
    return if (lastSeg.length in 2..40) lastSeg else "Channel $index"
  }

  private fun detectQualityBadge(name: String, group: String, url: String): String {
    val combined = "$name $group $url".uppercase(Locale.US)
    return when {
      combined.contains("4K") || combined.contains("UHD") || combined.contains("2160") -> "4K"
      combined.contains("FHD") || combined.contains("1080") -> "FHD"
      combined.contains("HD") || combined.contains("720") -> "HD"
      combined.contains("SD") || combined.contains("480") -> "SD"
      else -> "FHD"
    }
  }
}
