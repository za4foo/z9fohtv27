package com.example.data

import com.example.model.FootballNewsItem
import com.example.model.HighlightClipItem
import com.example.model.HighlightLeagueSummary
import com.example.model.LeagueDirectoryItem
import com.example.model.StandingTeamRow
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

object SportsDataService {

  private val client =
    OkHttpClient.Builder()
      .connectTimeout(7, TimeUnit.SECONDS)
      .readTimeout(8, TimeUnit.SECONDS)
      .followRedirects(true)
      .build()

  private data class CachedEntry<T>(
    val data: T,
    val cachedAtMs: Long,
  )

  private const val STANDINGS_CACHE_TTL_MS = 3 * 60_000L
  private const val NEWS_CACHE_TTL_MS = 5 * 60_000L
  private const val HIGHLIGHTS_CACHE_TTL_MS = 10 * 60_000L

  private val standingsCache = ConcurrentHashMap<String, CachedEntry<List<StandingTeamRow>>>()
  private val newsCache = ConcurrentHashMap<Boolean, CachedEntry<List<FootballNewsItem>>>()
  private val highlightsCache = ConcurrentHashMap<String, CachedEntry<List<HighlightLeagueSummary>>>()
  private val clipUrlCache = ConcurrentHashMap<String, String>()

  val STANDINGS_LEAGUES: List<LeagueDirectoryItem> =
    listOf(
      LeagueDirectoryItem(
        code = "iraq.1",
        displayName = "Iraq Stars League",
        displayNameKu = "خولا عێراقێ",
        logoUrl = "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitions/6822",
        is365Scores = true,
        compId365 = 6822,
      ),
      LeagueDirectoryItem(
        code = "uefa.champions",
        displayName = "Champions League",
        displayNameKu = "چامپیۆنز لیگ",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/2.png",
        espnSlug = "uefa.champions",
      ),
      LeagueDirectoryItem(
        code = "eng.1",
        displayName = "Premier League",
        displayNameKu = "پرێمیەر لیگ",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/23.png",
        espnSlug = "eng.1",
      ),
      LeagueDirectoryItem(
        code = "esp.1",
        displayName = "La Liga",
        displayNameKu = "لالیگا",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/15.png",
        espnSlug = "esp.1",
      ),
      LeagueDirectoryItem(
        code = "ita.1",
        displayName = "Serie A",
        displayNameKu = "خولا ئیتالی",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/12.png",
        espnSlug = "ita.1",
      ),
      LeagueDirectoryItem(
        code = "ger.1",
        displayName = "Bundesliga",
        displayNameKu = "بوندێسلیگا",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/10.png",
        espnSlug = "ger.1",
      ),
      LeagueDirectoryItem(
        code = "fra.1",
        displayName = "Ligue 1",
        displayNameKu = "خولا فەرەنسی",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/9.png",
        espnSlug = "fra.1",
      ),
      LeagueDirectoryItem(
        code = "uefa.europa",
        displayName = "Europa League",
        displayNameKu = "یۆرۆپا لیگ",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/2310.png",
        espnSlug = "uefa.europa",
      ),
      LeagueDirectoryItem(
        code = "sau.1",
        displayName = "Saudi Pro League",
        displayNameKu = "خولا سعوودی",
        logoUrl = "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitions/649",
        is365Scores = true,
        compId365 = 649,
      ),
      LeagueDirectoryItem(
        code = "egy.1",
        displayName = "Egyptian League",
        displayNameKu = "خولا مسرێ",
        logoUrl = "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitions/552",
        is365Scores = true,
        compId365 = 552,
      ),
      LeagueDirectoryItem(
        code = "mar.1",
        displayName = "Botola Pro",
        displayNameKu = "خولا مەغریبێ",
        logoUrl = "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitions/572",
        is365Scores = true,
        compId365 = 572,
      ),
      LeagueDirectoryItem(
        code = "qat.1",
        displayName = "Qatar Stars League",
        displayNameKu = "خولا قەتەرێ",
        logoUrl = "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitions/576",
        is365Scores = true,
        compId365 = 576,
      ),
    )

  private val HIGHLIGHT_LEAGUES: List<LeagueDirectoryItem> =
    listOf(
      LeagueDirectoryItem(
        code = "uefa.champions",
        displayName = "UEFA Champions League",
        displayNameKu = "چامپیۆنز لیگ",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/2.png",
        espnSlug = "uefa.champions",
      ),
      LeagueDirectoryItem(
        code = "eng.1",
        displayName = "Premier League",
        displayNameKu = "پرێمیەر لیگ",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/23.png",
        espnSlug = "eng.1",
      ),
      LeagueDirectoryItem(
        code = "esp.1",
        displayName = "La Liga",
        displayNameKu = "لالیگا",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/15.png",
        espnSlug = "esp.1",
      ),
      LeagueDirectoryItem(
        code = "ita.1",
        displayName = "Serie A",
        displayNameKu = "خولا ئیتالی",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/12.png",
        espnSlug = "ita.1",
      ),
      LeagueDirectoryItem(
        code = "ger.1",
        displayName = "Bundesliga",
        displayNameKu = "بوندێسلیگا",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/10.png",
        espnSlug = "ger.1",
      ),
      LeagueDirectoryItem(
        code = "fra.1",
        displayName = "Ligue 1",
        displayNameKu = "خولا فەرەنسی",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/9.png",
        espnSlug = "fra.1",
      ),
      LeagueDirectoryItem(
        code = "uefa.europa",
        displayName = "UEFA Europa League",
        displayNameKu = "یۆرۆپا لیگ",
        logoUrl = "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/2310.png",
        espnSlug = "uefa.europa",
      ),
      LeagueDirectoryItem(
        code = "ksa.1",
        displayName = "Saudi Pro League",
        displayNameKu = "خولا سعوودی",
        logoUrl = "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitions/649",
        espnSlug = "ksa.1",
      ),
    )

  suspend fun fetchStandings(
    league: LeagueDirectoryItem,
    forceRefresh: Boolean = false,
  ): Result<List<StandingTeamRow>> =
    withContext(Dispatchers.IO) {
      val existing = standingsCache[league.code]
      val now = System.currentTimeMillis()
      try {
        if (!forceRefresh && existing != null && (now - existing.cachedAtMs) < STANDINGS_CACHE_TTL_MS) {
          return@withContext Result.success(existing.data)
        }
        val rows =
          if (league.is365Scores) fetch365Standings(league.compId365)
          else fetchEspnStandings(league.espnSlug)
        if (rows.isNotEmpty()) {
          standingsCache[league.code] = CachedEntry(rows, now)
          return@withContext Result.success(rows)
        }
        if (existing != null) {
          return@withContext Result.success(existing.data)
        }
        Result.success(rows)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        if (existing != null) Result.success(existing.data) else Result.failure(e)
      }
    }

  private fun fetch365Standings(compId: Int): List<StandingTeamRow> {
    val url = "https://webws.365scores.com/web/standings/?appTypeId=5&langId=1&competitions=$compId"
    val body = executeGet(url) ?: return emptyList()
    val root = JSONObject(body)
    val standingsArr = root.optJSONArray("standings") ?: return emptyList()
    val first = standingsArr.optJSONObject(0) ?: return emptyList()
    val rows = first.optJSONArray("rows") ?: return emptyList()
    val list = ArrayList<StandingTeamRow>(rows.length())

    for (i in 0 until rows.length()) {
      val row = rows.optJSONObject(i) ?: continue
      val comp = row.optJSONObject("competitor") ?: continue
      val compTeamId = comp.optInt("id", 0)
      val name = comp.optString("shortName").ifBlank { comp.optString("name") }.trim()
      if (name.isBlank()) continue
      val logo =
        if (compTeamId > 0) "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitors/$compTeamId"
        else null

      list.add(
        StandingTeamRow(
          rank = row.optInt("position", i + 1),
          teamName = name,
          logoUrl = logo,
          played = row.optInt("gamePlayed", 0),
          won = row.optInt("gamesWon", 0),
          drawn = row.optInt("gamesEven", 0),
          lost = row.optInt("gamesLost", 0),
          goalDiff = row.optDouble("ratio", 0.0).toInt(),
          points = row.optDouble("points", 0.0).toInt(),
        )
      )
    }
    return list.sortedBy { it.rank }
  }

  private fun fetchEspnStandings(espnSlug: String): List<StandingTeamRow> {
    val url = "https://site.api.espn.com/apis/v2/sports/soccer/$espnSlug/standings"
    val body = executeGet(url) ?: return emptyList()
    val root = JSONObject(body)
    val children = root.optJSONArray("children") ?: return emptyList()
    val firstChild = children.optJSONObject(0) ?: return emptyList()
    val standingsObj = firstChild.optJSONObject("standings") ?: return emptyList()
    val entries = standingsObj.optJSONArray("entries") ?: return emptyList()
    val list = ArrayList<StandingTeamRow>(entries.length())

    for (i in 0 until entries.length()) {
      val entry = entries.optJSONObject(i) ?: continue
      val team = entry.optJSONObject("team") ?: continue
      val teamName = team.optString("shortDisplayName").ifBlank { team.optString("displayName") }.trim()
      if (teamName.isBlank()) continue
      val logos = team.optJSONArray("logos")
      val logo = logos?.optJSONObject(0)?.optString("href")?.takeIf { it.startsWith("http") }

      val stats = entry.optJSONArray("stats") ?: JSONArray()
      var rank = i + 1
      var played = 0
      var won = 0
      var drawn = 0
      var lost = 0
      var gd = 0
      var points = 0
      for (s in 0 until stats.length()) {
        val st = stats.optJSONObject(s) ?: continue
        val statName = st.optString("name")
        val value = st.optDouble("value", 0.0).toInt()
        when (statName) {
          "rank" -> if (value > 0) rank = value
          "gamesPlayed" -> played = value
          "wins" -> won = value
          "ties" -> drawn = value
          "losses" -> lost = value
          "pointDifferential" -> gd = value
          "points" -> points = value
        }
      }

      list.add(
        StandingTeamRow(
          rank = rank,
          teamName = teamName,
          logoUrl = logo,
          played = played,
          won = won,
          drawn = drawn,
          lost = lost,
          goalDiff = gd,
          points = points,
        )
      )
    }
    return list.sortedWith(compareBy<StandingTeamRow> { it.rank }.thenByDescending { it.points })
  }

  suspend fun fetchNews(
    isArabic: Boolean,
    forceRefresh: Boolean = false,
  ): Result<List<FootballNewsItem>> =
    withContext(Dispatchers.IO) {
      val existing = newsCache[isArabic]
      val now = System.currentTimeMillis()
      try {
        if (!forceRefresh && existing != null && (now - existing.cachedAtMs) < NEWS_CACHE_TTL_MS) {
          return@withContext Result.success(existing.data)
        }
        val items =
          if (isArabic) fetchArabicNews() else fetchEnglishNews()
        if (items.isNotEmpty()) {
          newsCache[isArabic] = CachedEntry(items, now)
          return@withContext Result.success(items)
        }
        if (existing != null) {
          return@withContext Result.success(existing.data)
        }
        Result.success(items)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        if (existing != null) Result.success(existing.data) else Result.failure(e)
      }
    }

  private fun fetchArabicNews(): List<FootballNewsItem> {
    val url = "https://www.365scores.com/ar/news/magazine/wp-json/wp/v2/posts?_embed&per_page=15"
    val body = executeGet(url) ?: return emptyList()
    val arr = JSONArray(body)
    val list = ArrayList<FootballNewsItem>(arr.length())
    for (i in 0 until arr.length()) {
      val obj = arr.optJSONObject(i) ?: continue
      val id = obj.optLong("id", i.toLong()).toString()
      val date = obj.optString("date").take(10)
      val link = obj.optString("link").orEmpty()
      val titleHtml = obj.optJSONObject("title")?.optString("rendered").orEmpty()
      val excerptHtml = obj.optJSONObject("excerpt")?.optString("rendered").orEmpty()
      val title = cleanHtmlText(titleHtml)
      val summary = cleanHtmlText(excerptHtml)
      if (title.isBlank()) continue
      val embedded = obj.optJSONObject("_embedded")
      val mediaArr = embedded?.optJSONArray("wp:featuredmedia")
      val imgUrl = mediaArr?.optJSONObject(0)?.optString("source_url")?.takeIf { it.startsWith("http") }

      list.add(
        FootballNewsItem(
          id = "ar_$id",
          title = title,
          summary = summary,
          imageUrl = imgUrl,
          articleUrl = link,
          dateText = date,
          isArabic = true,
        )
      )
    }
    return list
  }

  private fun fetchEnglishNews(): List<FootballNewsItem> {
    val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/news?limit=18"
    val body = executeGet(url) ?: return emptyList()
    val root = JSONObject(body)
    val articles = root.optJSONArray("articles") ?: return emptyList()
    val list = ArrayList<FootballNewsItem>(articles.length())
    for (i in 0 until articles.length()) {
      val art = articles.optJSONObject(i) ?: continue
      val id = art.optString("id").ifBlank { "en_$i" }
      val title = art.optString("headline").trim()
      if (title.isBlank()) continue
      val summary = art.optString("description").trim()
      val published = art.optString("published").take(10)
      val imgUrl =
        art.optJSONArray("images")?.optJSONObject(0)?.optString("url")?.takeIf { it.startsWith("http") }
      val webUrl =
        art.optJSONObject("links")?.optJSONObject("web")?.optString("href").orEmpty()

      list.add(
        FootballNewsItem(
          id = "en_$id",
          title = title,
          summary = summary,
          imageUrl = imgUrl,
          articleUrl = webUrl,
          dateText = published,
          isArabic = false,
        )
      )
    }
    return list
  }

  suspend fun fetchHighlightLeagues(
    isArabic: Boolean,
    forceRefresh: Boolean = false,
  ): Result<List<HighlightLeagueSummary>> =
    withContext(Dispatchers.IO) {
      val cacheKey = if (isArabic) "ar" else "en"
      val existing = highlightsCache[cacheKey]
      val now = System.currentTimeMillis()
      try {
        if (!forceRefresh && existing != null && (now - existing.cachedAtMs) < HIGHLIGHTS_CACHE_TTL_MS) {
          return@withContext Result.success(existing.data)
        }
        val summaries =
          coroutineScope {
            HIGHLIGHT_LEAGUES.map { league ->
              async {
                val clips = fetchLeagueHighlightClips(league.espnSlug)
                HighlightLeagueSummary(
                  code = league.code,
                  displayName = league.displayName,
                  logoUrl = league.logoUrl,
                  count = clips.size,
                  clips = clips,
                )
              }
            }.awaitAll()
          }.filter { it.clips.isNotEmpty() }

        if (summaries.isNotEmpty()) {
          highlightsCache[cacheKey] = CachedEntry(summaries, now)
          return@withContext Result.success(summaries)
        }
        if (existing != null) {
          return@withContext Result.success(existing.data)
        }
        Result.success(summaries)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        if (existing != null) Result.success(existing.data) else Result.failure(e)
      }
    }

  private fun fetchLeagueHighlightClips(espnSlug: String): List<HighlightClipItem> {
    val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/$espnSlug/news?limit=25"
    val body = executeGet(url) ?: return emptyList()
    val root = JSONObject(body)
    val articles = root.optJSONArray("articles") ?: return emptyList()
    val clips = ArrayList<HighlightClipItem>()

    for (i in 0 until articles.length()) {
      val art = articles.optJSONObject(i) ?: continue
      val type = art.optString("type")
      val apiSelf = art.optJSONObject("links")?.optJSONObject("api")?.optJSONObject("self")?.optString("href").orEmpty()
      val isVideoClip = type.equals("Media", ignoreCase = true) || apiSelf.contains("/video/clips/")
      if (!isVideoClip) continue

      val clipId =
        art.optString("id").ifBlank {
          apiSelf.substringAfterLast("/").substringBefore("?")
        }
      if (clipId.isBlank()) continue
      val title = art.optString("headline").trim()
      if (title.isBlank()) continue
      val summary = art.optString("description").trim()
      val thumb =
        art.optJSONArray("images")?.optJSONObject(0)?.optString("url")?.takeIf { it.startsWith("http") }
      val webUrl =
        art.optJSONObject("links")?.optJSONObject("web")?.optString("href").orEmpty()
      val date = art.optString("published").take(10)

      clips.add(
        HighlightClipItem(
          id = "${espnSlug}_$clipId",
          title = title,
          summary = summary,
          thumbnailUrl = thumb,
          clipApiId = clipId,
          webUrl = webUrl,
          dateText = date,
        )
      )
    }
    return clips
  }

  suspend fun resolveHighlightMp4Url(clipApiId: String): String? =
    withContext(Dispatchers.IO) {
      if (clipApiId.isBlank()) return@withContext null
      clipUrlCache[clipApiId]?.let { return@withContext it }

      val url = "https://content.core.api.espn.com/v1/video/clips/$clipApiId"
      val body = executeGet(url) ?: return@withContext null
      val resolved =
        runCatching {
          val root = JSONObject(body)
          val videos = root.optJSONArray("videos") ?: return@runCatching null
          val first = videos.optJSONObject(0) ?: return@runCatching null
          val links = first.optJSONObject("links") ?: return@runCatching null
          val sourceHref = links.optJSONObject("source")?.optString("href")
          val mobileHref = links.optJSONObject("mobile")?.optJSONObject("source")?.optString("href")
          val hdHref = links.optJSONObject("source")?.optJSONObject("HD")?.optString("href")
          listOfNotNull(hdHref, sourceHref, mobileHref).firstOrNull {
            it.startsWith("http")
          }
        }.getOrNull()

      if (!resolved.isNullOrBlank()) {
        clipUrlCache[clipApiId] = resolved
      }
      resolved
    }

  private fun executeGet(url: String): String? {
    val request =
      Request.Builder()
        .url(url)
        .header("User-Agent", "Mozilla/5.0 (Android) z9fohtv/2.0")
        .get()
        .build()
    return runCatching {
      client.newCall(request).execute().use { resp ->
        if (!resp.isSuccessful) null else resp.body?.string()
      }
    }.getOrNull()
  }

  private fun cleanHtmlText(html: String): String {
    if (html.isBlank()) return ""
    return html
      .replace(Regex("<[^>]*>"), " ")
      .replace("&nbsp;", " ")
      .replace("&amp;", "&")
      .replace("&quot;", "\"")
      .replace("&#8217;", "'")
      .replace("&#8211;", "-")
      .replace("&#8230;", "...")
      .replace(Regex("\\s+"), " ")
      .trim()
  }
}
