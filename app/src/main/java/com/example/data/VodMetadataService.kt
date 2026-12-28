package com.example.data

import com.example.model.VodItem
import com.example.model.VodType
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

data class VodCastMember(
  val name: String,
  val character: String = "",
  val photoUrl: String? = null,
)

data class VodEpisodeInfo(
  val season: Int,
  val episode: Int,
  val title: String,
  val duration: String = "",
  val summary: String = "",
  val imageUrl: String? = null,
  val streamUrl: String? = null,
)

data class VodEnrichedDetails(
  val tagline: String = "",
  val overview: String = "",
  val runtimeLabel: String = "",
  val genres: List<String> = emptyList(),
  val rating: Double? = null,
  val year: String = "",
  val backdropUrl: String? = null,
  val trailerUrl: String? = null,
  val cast: List<VodCastMember> = emptyList(),
  val episodes: List<VodEpisodeInfo> = emptyList(),
  val isLoaded: Boolean = true,
)

data class AdminVodAutoFillResult(
  val posterUrl: String?,
  val genre: String,
  val year: String,
  val durationOrSeasons: String,
  val description: String,
  val episodes: List<VodEpisodeInfo> = emptyList(),
)

object VodMetadataService {
  private val cache = ConcurrentHashMap<String, VodEnrichedDetails>()

  private val client: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(4, TimeUnit.SECONDS)
      .readTimeout(5, TimeUnit.SECONDS)
      .followRedirects(true)
      .build()
  }

  private val htmlTagRegex = Regex("<[^>]+>")
  private val whitespaceRegex = Regex("\\s+")

  fun getCached(vod: VodItem): VodEnrichedDetails? = cache[cacheKey(vod)]

  suspend fun fetchDetails(vod: VodItem): VodEnrichedDetails {
    val key = cacheKey(vod)
    cache[key]?.let { return it }

    val enriched =
      withContext(Dispatchers.IO) {
        val cleanTitle = normalizeTitleQuery(vod.title.ifBlank { vod.titleKu })
        if (cleanTitle.isBlank()) {
          buildBaselineDetails(vod)
        } else {
          val fetched =
            if (vod.mediaType == VodType.SERIES) {
              fetchSeriesFromTvMaze(vod, cleanTitle) ?: fetchMovieFromPublicApis(vod, cleanTitle)
            } else {
              fetchMovieFromPublicApis(vod, cleanTitle) ?: fetchSeriesFromTvMaze(vod, cleanTitle)
            }
          fetched ?: buildBaselineDetails(vod)
        }
      }

    cache[key] = enriched
    return enriched
  }

  suspend fun autoFillAdminMetadata(
    queryTitle: String,
    mediaType: VodType,
  ): AdminVodAutoFillResult? {
    val clean = normalizeTitleQuery(queryTitle)
    if (clean.isBlank()) return null
    val probeItem =
      VodItem(
        id = "probe_${clean.lowercase()}",
        title = clean,
        titleKu = clean,
        mediaType = mediaType,
        genre = "",
        streamUrl = "https://example.com/probe.mp4",
      )
    val enriched =
      withTimeoutOrNull(4_500L) {
        withContext(Dispatchers.IO) {
          if (mediaType == VodType.SERIES) {
            fetchSeriesFromTvMaze(probeItem, clean) ?: fetchMovieFromPublicApis(probeItem, clean)
          } else {
            fetchMovieFromPublicApis(probeItem, clean) ?: fetchSeriesFromTvMaze(probeItem, clean)
          }
        }
      } ?: return null
    val hasUsefulData =
      !enriched.backdropUrl.isNullOrBlank() ||
        enriched.overview.isNotBlank() ||
        enriched.genres.isNotEmpty() ||
        enriched.year.isNotBlank() ||
        enriched.runtimeLabel.isNotBlank()
    if (!hasUsefulData) return null
    return AdminVodAutoFillResult(
      posterUrl = enriched.backdropUrl,
      genre = enriched.genres.take(3).joinToString(", "),
      year = enriched.year,
      durationOrSeasons = enriched.runtimeLabel,
      description = enriched.overview.take(290),
      episodes = enriched.episodes,
    )
  }

  private fun cacheKey(vod: VodItem): String =
    "${vod.mediaType.name}:${vod.title.ifBlank { vod.titleKu }.trim().lowercase()}:${vod.year}"

  private fun normalizeTitleQuery(raw: String): String =
    raw
      .replace(Regex("""\(\d{4}\)"""), " ")
      .replace(Regex("""\[(4K|HD|FHD|UHD|SD|CAM|WEB|DUB|SUB).*?]""", RegexOption.IGNORE_CASE), " ")
      .replace(whitespaceRegex, " ")
      .trim()

  private fun buildBaselineDetails(vod: VodItem): VodEnrichedDetails =
    VodEnrichedDetails(
      tagline = "",
      overview = vod.description.trim(),
      runtimeLabel = vod.durationOrSeasons.trim(),
      genres = parseGenres(vod.genre),
      rating = vod.rating.takeIf { it > 0.0 },
      year = vod.year.trim(),
      backdropUrl = vod.backdropUrl ?: vod.posterUrl,
      cast = emptyList(),
      episodes = emptyList(),
      isLoaded = true,
    )

  internal fun parseGenres(rawGenre: String): List<String> =
    rawGenre
      .split(',', '/', '|', '•', '&')
      .map { it.trim() }
      .filter { it.isNotBlank() }
      .distinct()
      .take(5)

  private fun stripHtml(raw: String?): String =
    raw
      .orEmpty()
      .replace(htmlTagRegex, " ")
      .replace("&amp;", "&")
      .replace("&quot;", "\"")
      .replace("&#39;", "'")
      .replace(whitespaceRegex, " ")
      .trim()

  private fun formatMinutes(minutes: Int): String {
    if (minutes <= 0) return ""
    val h = minutes / 60
    val m = minutes % 60
    return when {
      h > 0 && m > 0 -> "${h}h ${m}m"
      h > 0 -> "${h}h"
      else -> "${m}m"
    }
  }

  private suspend fun fetchSeriesFromTvMaze(
    vod: VodItem,
    cleanTitle: String,
  ): VodEnrichedDetails? {
    val encoded = encodeUrl(cleanTitle)
    val url = "https://api.tvmaze.com/singlesearch/shows?q=$encoded&embed[]=cast&embed[]=episodes"
    val body = executeGet(url) ?: return null
    return runCatching {
      val json = JSONObject(body)
      val summary = stripHtml(json.optString("summary"))
      val genresJson = json.optJSONArray("genres")
      val apiGenres =
        buildList {
          if (genresJson != null) {
            for (i in 0 until genresJson.length()) {
              val g = genresJson.optString(i).trim()
              if (g.isNotBlank()) add(g)
            }
          }
        }
      val ratingObj = json.optJSONObject("rating")
      val apiRating = ratingObj?.optDouble("average")?.takeIf { !it.isNaN() && it > 0.0 }
      val premiered = json.optString("premiered").take(4)
      val avgRuntime = json.optInt("averageRuntime", json.optInt("runtime", 0))
      val imageObj = json.optJSONObject("image")
      val backdrop =
        imageObj?.optString("original")?.takeIf { it.isNotBlank() }
          ?: imageObj?.optString("medium")?.takeIf { it.isNotBlank() }

      val embedded = json.optJSONObject("_embedded")
      val castArray = embedded?.optJSONArray("cast") ?: JSONArray()
      val castList =
        buildList {
          val seen = HashSet<String>()
          val limit = minOf(castArray.length(), 15)
          for (i in 0 until limit) {
            val entry = castArray.optJSONObject(i) ?: continue
            val person = entry.optJSONObject("person") ?: continue
            val name = person.optString("name").trim()
            if (name.isBlank() || !seen.add(name.lowercase())) continue
            val character = entry.optJSONObject("character")?.optString("name")?.trim().orEmpty()
            val personImg = person.optJSONObject("image")
            val photoUrl =
              personImg?.optString("medium")?.takeIf { it.isNotBlank() }
                ?: personImg?.optString("original")?.takeIf { it.isNotBlank() }
            add(VodCastMember(name = name, character = character, photoUrl = photoUrl))
          }
        }

      val episodesArray = embedded?.optJSONArray("episodes") ?: JSONArray()
      val episodesList =
        buildList {
          for (i in 0 until episodesArray.length()) {
            val ep = episodesArray.optJSONObject(i) ?: continue
            val season = ep.optInt("season", 1)
            val number = ep.optInt("number", i + 1)
            val epTitle = ep.optString("name").trim().ifBlank { "Episode $number" }
            val runtime = ep.optInt("runtime", 0)
            val epSummary = stripHtml(ep.optString("summary"))
            val epImageObj = ep.optJSONObject("image")
            val epThumb =
              epImageObj?.optString("medium")?.takeIf { it.isNotBlank() }
                ?: epImageObj?.optString("original")?.takeIf { it.isNotBlank() }
            add(
              VodEpisodeInfo(
                season = season,
                episode = number,
                title = epTitle,
                duration = if (runtime > 0) "${runtime}m" else "",
                summary = epSummary,
                imageUrl = epThumb,
              ),
            )
          }
        }

      val seasonsCount = episodesList.map { it.season }.distinct().size
      val runtimeLabel =
        when {
          vod.durationOrSeasons.isNotBlank() -> vod.durationOrSeasons.trim()
          seasonsCount > 1 && avgRuntime > 0 -> "$seasonsCount Seasons • ${avgRuntime}m"
          seasonsCount > 0 -> "$seasonsCount Season${if (seasonsCount > 1) "s" else ""}"
          avgRuntime > 0 -> "${avgRuntime}m"
          else -> ""
        }

      VodEnrichedDetails(
        tagline = "",
        overview = vod.description.trim().ifBlank { summary },
        runtimeLabel = runtimeLabel,
        genres = apiGenres.ifEmpty { parseGenres(vod.genre) }.take(5),
        rating = vod.rating.takeIf { it > 0.0 } ?: apiRating,
        year = vod.year.trim().ifBlank { premiered },
        backdropUrl = vod.backdropUrl ?: vod.posterUrl ?: backdrop,
        cast = castList,
        episodes = episodesList,
        isLoaded = true,
      )
    }.getOrNull()
  }

  private suspend fun fetchMovieFromPublicApis(
    vod: VodItem,
    cleanTitle: String,
  ): VodEnrichedDetails? = coroutineScope {
    val itunesDeferred = async { fetchItunesMovieInfo(cleanTitle) }
    val imdbDeferred = async { fetchImdbSuggestion(cleanTitle) }

    val itunes = itunesDeferred.await()
    val imdb = imdbDeferred.await()

    val needsWikiSummary = vod.description.isBlank() && itunes?.overview.isNullOrBlank()
    val wikiSummary =
      if (needsWikiSummary) {
        fetchWikipediaSummary(cleanTitle)
      } else {
        null
      }

    val starNames = imdb?.stars.orEmpty()
    val castWithPhotos =
      if (starNames.isNotEmpty()) {
        withTimeoutOrNull(2_800L) {
          starNames.take(8).map { actorName ->
            async {
              val photo = fetchWikipediaThumbnail(actorName)
              VodCastMember(name = actorName, character = "", photoUrl = photo)
            }
          }.awaitAll()
        } ?: starNames.take(8).map { VodCastMember(name = it) }
      } else {
        emptyList()
      }

    val mergedOverview =
      vod.description.trim()
        .ifBlank { itunes?.overview.orEmpty() }
        .ifBlank { wikiSummary.orEmpty() }

    val mergedGenres =
      buildList {
        addAll(parseGenres(vod.genre))
        itunes?.primaryGenre?.takeIf { it.isNotBlank() }?.let { add(it) }
      }.distinct().take(5)

    val runtime =
      vod.durationOrSeasons.trim().ifBlank { itunes?.runtimeLabel.orEmpty() }

    val resolvedYear =
      vod.year.trim().ifBlank { itunes?.year.orEmpty() }.ifBlank { imdb?.year.orEmpty() }

    val resolvedBackdrop =
      vod.backdropUrl
        ?: vod.posterUrl
        ?: imdb?.imageUrl
        ?: itunes?.artworkUrl

    if (
      mergedOverview.isBlank() &&
      castWithPhotos.isEmpty() &&
      runtime.isBlank() &&
      resolvedBackdrop == null
    ) {
      return@coroutineScope null
    }

    VodEnrichedDetails(
      tagline = "",
      overview = mergedOverview,
      runtimeLabel = runtime,
      genres = mergedGenres,
      rating = vod.rating.takeIf { it > 0.0 },
      year = resolvedYear,
      backdropUrl = resolvedBackdrop,
      trailerUrl = itunes?.previewUrl,
      cast = castWithPhotos,
      episodes = emptyList(),
      isLoaded = true,
    )
  }

  private data class ItunesMovieData(
    val overview: String,
    val primaryGenre: String,
    val year: String,
    val runtimeLabel: String,
    val artworkUrl: String?,
    val previewUrl: String?,
  )

  private fun fetchItunesMovieInfo(title: String): ItunesMovieData? {
    val url =
      "https://itunes.apple.com/search?term=${encodeUrl(title)}&media=movie&entity=movie&limit=3"
    val body = executeGet(url) ?: return null
    return runCatching {
      val root = JSONObject(body)
      val results = root.optJSONArray("results") ?: return@runCatching null
      if (results.length() == 0) return@runCatching null
      var best = results.optJSONObject(0) ?: return@runCatching null
      val targetLower = title.lowercase()
      for (i in 0 until results.length()) {
        val obj = results.optJSONObject(i) ?: continue
        val trackName = obj.optString("trackName").lowercase()
        if (trackName == targetLower || trackName.contains(targetLower)) {
          best = obj
          break
        }
      }
      val overview = best.optString("longDescription").ifBlank { best.optString("shortDescription") }.trim()
      val genre = best.optString("primaryGenreName").trim()
      val releaseYear = best.optString("releaseDate").take(4)
      val timeMs = best.optLong("trackTimeMillis", 0L)
      val runtimeLabel = formatMinutes((timeMs / 60_000L).toInt())
      val art =
        best.optString("artworkUrl100")
          .takeIf { it.isNotBlank() }
          ?.replace("100x100bb", "600x600bb")
      val preview = best.optString("previewUrl").takeIf { it.startsWith("http") }
      ItunesMovieData(
        overview = overview,
        primaryGenre = genre,
        year = releaseYear,
        runtimeLabel = runtimeLabel,
        artworkUrl = art,
        previewUrl = preview,
      )
    }.getOrNull()
  }

  private data class ImdbSuggestionData(
    val stars: List<String>,
    val year: String,
    val imageUrl: String?,
  )

  private fun fetchImdbSuggestion(title: String): ImdbSuggestionData? {
    val normalized = title.trim().lowercase().replace(Regex("[^a-z0-9 ]"), " ").trim()
    val firstChar = normalized.firstOrNull { it.isLetterOrDigit() } ?: return null
    val slug = encodeUrl(normalized.replace(whitespaceRegex, "_"))
    val url = "https://v3.sg.media-imdb.com/suggestion/$firstChar/$slug.json"
    val body = executeGet(url) ?: return null
    return runCatching {
      val root = JSONObject(body)
      val list = root.optJSONArray("d") ?: return@runCatching null
      if (list.length() == 0) return@runCatching null
      var best: JSONObject? = null
      for (i in 0 until list.length()) {
        val item = list.optJSONObject(i) ?: continue
        val qid = item.optString("qid")
        if (qid == "movie" || qid == "tvSeries" || qid == "tvMiniSeries") {
          best = item
          break
        }
      }
      val chosen = best ?: list.optJSONObject(0) ?: return@runCatching null
      val starsRaw = chosen.optString("s")
      val stars =
        starsRaw
          .split(',')
          .map { it.trim() }
          .filter { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
      val year = chosen.optInt("y", 0).takeIf { it > 1900 }?.toString().orEmpty()
      val imgUrl = chosen.optJSONObject("i")?.optString("imageUrl")?.takeIf { it.isNotBlank() }
      ImdbSuggestionData(stars = stars, year = year, imageUrl = imgUrl)
    }.getOrNull()
  }

  private fun fetchWikipediaSummary(title: String): String? {
    val slug = encodeUrl(title.replace(' ', '_'))
    val url = "https://en.wikipedia.org/api/rest_v1/page/summary/$slug"
    val body = executeGet(url) ?: return null
    return runCatching {
      val obj = JSONObject(body)
      val extract = obj.optString("extract").trim()
      extract.takeIf { it.length > 35 }
    }.getOrNull()
  }

  private fun fetchWikipediaThumbnail(actorName: String): String? {
    val slug = encodeUrl(actorName.replace(' ', '_'))
    val url = "https://en.wikipedia.org/api/rest_v1/page/summary/$slug"
    val body = executeGet(url) ?: return null
    return runCatching {
      val obj = JSONObject(body)
      obj.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() }
    }.getOrNull()
  }

  private fun encodeUrl(value: String): String =
    URLEncoder.encode(value, "UTF-8").replace("+", "%20")

  private fun executeGet(url: String): String? =
    runCatching {
      val request =
        Request.Builder()
          .url(url)
          .header("User-Agent", "Mozilla/5.0 (Android; Mobile) Z9fohTV/2.25")
          .build()
      client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) return@use null
        response.body?.string()
      }
    }.getOrNull()
}
