package com.example.data

import com.example.model.MatchFixture
import com.example.model.MatchStatus
import com.example.model.normalizeHttpUrlInput
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

class MatchRepository(private val db: FirebaseFirestore) {

  private val auth = Firebase.auth

  private val okHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(6, TimeUnit.SECONDS)
      .readTimeout(6, TimeUnit.SECONDS)
      .followRedirects(true)
      .build()
  }

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun observeAdminMatches(isAdmin: Boolean): Flow<List<MatchFixture>> = flow {
    val uid = auth.currentUser?.uid
    if (isAdmin && uid.isNullOrBlank()) {
      emit(emptyList())
      return@flow
    }
    val query =
      if (isAdmin) {
        db.collection("matches")
      } else {
        db.collection("matches").whereEqualTo("status", "published")
      }
    emitAll(
      query
        .snapshots()
        .map { snapshot ->
          val list =
            snapshot.documents
              .mapNotNull { doc ->
                doc.toObject(
                  FirestoreMatchItem::class.java,
                  DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )?.toMatchFixture()
              }
              .sortedWith(
                compareBy<MatchFixture>(
                  { statusSortWeight(it.matchStatus) },
                  { it.dateKey },
                  { it.matchTimeText },
                )
              )
          if (isAdmin) list else list.filter { it.publishStatus == "published" }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, "matches")
          }
          throw error
        }
    )
  }

  suspend fun saveMatch(
    editingMatchId: String?,
    homeTeam: String,
    awayTeam: String,
    homeLogoUrl: String?,
    awayLogoUrl: String?,
    homeScore: Int?,
    awayScore: Int?,
    leagueName: String,
    matchTimeText: String,
    dateKey: String,
    matchStatus: MatchStatus,
    targetChannelId: String,
    channelLabel: String,
    status: String,
    accentColorHex: Long,
  ): Result<Unit> {
    var docPath = "matches"
    return try {
      val uid = requireUserId()
      val cleanHome = homeTeam.trim()
      val cleanAway = awayTeam.trim()
      val cleanHomeLogo = homeLogoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
      val cleanAwayLogo = awayLogoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
      val cleanLeague = leagueName.trim()
      val cleanTime = matchTimeText.trim()
      val cleanDate = dateKey.trim()
      val cleanChannelId = targetChannelId.trim()
      val cleanChannelLabel = channelLabel.trim().ifEmpty { "beIN Sports 1" }

      require(cleanHome.length in 1..80 && cleanAway.length in 1..80) {
        "Team names must be 1..80 characters"
      }
      if (cleanHomeLogo != null) {
        require(MatchFirestorePayloads.isValidHttpUrl(cleanHomeLogo)) {
          "Home logo URL must start with http:// or https://"
        }
      }
      if (cleanAwayLogo != null) {
        require(MatchFirestorePayloads.isValidHttpUrl(cleanAwayLogo)) {
          "Away logo URL must start with http:// or https://"
        }
      }
      if (homeScore != null) require(homeScore in 0..99) { "Score must be 0..99" }
      if (awayScore != null) require(awayScore in 0..99) { "Score must be 0..99" }
      require(cleanLeague.length in 1..80) { "League name must be 1..80 characters" }
      require(cleanTime.length in 1..32) { "Match time is required" }
      require(MatchFirestorePayloads.isValidDateKey(cleanDate)) {
        "Date must be YYYY-MM-DD"
      }
      require(MatchFirestorePayloads.isValidId(cleanChannelId)) {
        "Select a valid target sports channel"
      }
      require(cleanChannelLabel.length in 1..60) { "Channel label must be 1..60 characters" }

      val docRef =
        if (editingMatchId.isNullOrBlank()) {
          db.collection("matches").document()
        } else {
          require(MatchFirestorePayloads.isValidId(editingMatchId)) { "Invalid match ID" }
          db.collection("matches").document(editingMatchId)
        }
      docPath = docRef.path

      val exists = !editingMatchId.isNullOrBlank() && docRef.get().await().exists()
      if (exists) {
        docRef
          .update(
            MatchFirestorePayloads.toUpdateMap(
              homeTeam = cleanHome,
              awayTeam = cleanAway,
              homeLogoUrl = cleanHomeLogo,
              awayLogoUrl = cleanAwayLogo,
              homeScore = homeScore,
              awayScore = awayScore,
              leagueName = cleanLeague,
              matchTimeText = cleanTime,
              dateKey = cleanDate,
              matchStatus = matchStatus,
              targetChannelId = cleanChannelId,
              channelLabel = cleanChannelLabel,
              status = status,
              accentColorHex = accentColorHex,
            )
          )
          .await()
      } else {
        docRef
          .set(
            MatchFirestorePayloads.toCreateMap(
              homeTeam = cleanHome,
              awayTeam = cleanAway,
              homeLogoUrl = cleanHomeLogo,
              awayLogoUrl = cleanAwayLogo,
              homeScore = homeScore,
              awayScore = awayScore,
              leagueName = cleanLeague,
              matchTimeText = cleanTime,
              dateKey = cleanDate,
              matchStatus = matchStatus,
              targetChannelId = cleanChannelId,
              channelLabel = cleanChannelLabel,
              status = status,
              accentColorHex = accentColorHex,
              createdBy = uid,
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleMatchPublishStatus(match: MatchFixture): Result<Unit> {
    var docPath = "matches/${match.id}"
    return try {
      requireUserId()
      require(MatchFirestorePayloads.isValidId(match.id)) { "Invalid match ID" }
      val nextStatus = if (match.publishStatus == "published") "hidden" else "published"
      val docRef = db.collection("matches").document(match.id)
      docPath = docRef.path
      docRef
        .update(
          mapOf(
            "status" to nextStatus,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteMatch(matchId: String): Result<Unit> {
    var docPath = "matches/$matchId"
    return try {
      requireUserId()
      require(MatchFirestorePayloads.isValidId(matchId)) { "Invalid match ID" }
      val docRef = db.collection("matches").document(matchId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  /**
   * Fetches real football fixtures from ESPN and 365Scores (including Iraq Stars League)
   * for the given day offset. No API key required; handles network failures gracefully via Result.
   */
  suspend fun fetchPublicMatches(dayOffset: Int): Result<List<MatchFixture>> =
    withContext(Dispatchers.IO) {
      try {
        val dateParam = formatEspnDateParam(dayOffset)
        val dateKey = formatIsoDateKey(dayOffset)
        val date365Start = format365DateParam(dayOffset - 1)
        val date365End = format365DateParam(dayOffset + 1)

        val fetchedLists =
          coroutineScope {
            val espnJobs =
              LEAGUE_FEEDS.map { feed ->
                async {
                  fetchLeagueMatches(
                    leagueCode = feed.code,
                    leagueDisplay = feed.displayName,
                    leagueLogoUrl = feed.logoUrl,
                    channelId = feed.defaultChannelId,
                    channelLabel = feed.defaultChannelLabel,
                    accentHex = feed.accentHex,
                    espnDateParam = dateParam,
                    fallbackDateKey = dateKey,
                  )
                }
              }
            val arabAndIraqJob =
              async {
                fetch365ScoresMatches(
                  startDate365 = date365Start,
                  endDate365 = date365End,
                  targetDateKey = dateKey,
                )
              }
            (espnJobs + arabAndIraqJob).awaitAll()
          }

        val combined =
          fetchedLists
            .flatten()
            .distinctBy { "${it.homeTeam.lowercase().trim()}_${it.awayTeam.lowercase().trim()}_${it.dateKey}" }
            .sortedWith(
              compareBy<MatchFixture>(
                { leaguePriorityWeight(it.leagueCode) },
                { statusSortWeight(it.matchStatus) },
                { it.startEpochMillis },
                { it.leagueName },
              )
            )
        Result.success(combined)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

  private fun fetch365ScoresMatches(
    startDate365: String,
    endDate365: String,
    targetDateKey: String,
  ): List<MatchFixture> {
    val url =
      "https://webws.365scores.com/web/games/allscores/?appTypeId=5&langId=1&competitions=6822,649,552,572&startDate=$startDate365&endDate=$endDate365"
    val request =
      Request.Builder()
        .url(url)
        .header("User-Agent", "Mozilla/5.0 (Android) z9fohtv/2.0")
        .get()
        .build()

    return runCatching {
      okHttpClient.newCall(request).execute().use { response ->
        if (!response.isSuccessful) return@use emptyList()
        val body = response.body?.string() ?: return@use emptyList()
        parse365ScoresGames(jsonBody = body, fallbackDateKey = targetDateKey)
          .filter { it.dateKey == targetDateKey }
      }
    }.getOrDefault(emptyList())
  }

  private fun parse365ScoresGames(
    jsonBody: String,
    fallbackDateKey: String,
  ): List<MatchFixture> {
    val root = JSONObject(jsonBody)
    val games = root.optJSONArray("games") ?: return emptyList()
    val results = ArrayList<MatchFixture>(games.length())
    val localTimeFormat = SimpleDateFormat("HH:mm", Locale.US)
    val localDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val ksaTimeFormat =
      SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = TimeZone.getTimeZone("GMT+03:00") }
    val gmtTimeFormat =
      SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }

    for (i in 0 until games.length()) {
      val game = games.optJSONObject(i) ?: continue
      val gameId = game.optLong("id", 0L).takeIf { it > 0L } ?: continue
      val compId = game.optInt("competitionId", 0)
      val meta = LEAGUE_365_META[compId]
      val leagueName =
        meta?.displayName ?: game.optString("competitionDisplayName").ifBlank { "Football" }
      val leagueCode = meta?.code ?: "comp_$compId"
      val leagueLogo =
        "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitions/$compId"

      val homeObj = game.optJSONObject("homeCompetitor") ?: continue
      val awayObj = game.optJSONObject("awayCompetitor") ?: continue
      val homeId = homeObj.optInt("id", 0)
      val awayId = awayObj.optInt("id", 0)
      val homeName =
        homeObj.optString("shortName").ifBlank { homeObj.optString("name") }.trim()
      val awayName =
        awayObj.optString("shortName").ifBlank { awayObj.optString("name") }.trim()
      if (homeName.isBlank() || awayName.isBlank()) continue

      val homeLogo =
        if (homeId > 0) "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitors/$homeId"
        else null
      val awayLogo =
        if (awayId > 0) "https://imagecache.365scores.com/image/upload/f_png,w_128,h_128,c_limit/v1/Competitors/$awayId"
        else null

      val statusGroup = game.optInt("statusGroup", 2)
      val matchStatus =
        when (statusGroup) {
          3 -> MatchStatus.LIVE
          4 -> MatchStatus.FINISHED
          else -> MatchStatus.UPCOMING
        }

      val parsedDate = parseIsoTimestamp(game.optString("startTime"))
      val startEpoch = parsedDate?.time ?: 0L
      val localDateKey =
        if (parsedDate != null) localDateFormat.format(parsedDate) else fallbackDateKey
      val kickoffTime = if (parsedDate != null) localTimeFormat.format(parsedDate) else "--:--"
      val ksaGmtSub =
        if (parsedDate != null) {
          "${ksaTimeFormat.format(parsedDate)} KSA | ${gmtTimeFormat.format(parsedDate)} GMT"
        } else ""

      val gameTimeDisplay = game.optString("gameTimeDisplay").orEmpty()
      val shortStatus = game.optString("shortStatusText").orEmpty()
      val matchTimeText =
        when (matchStatus) {
          MatchStatus.LIVE -> gameTimeDisplay.ifBlank { shortStatus }.ifBlank { "LIVE" }
          MatchStatus.FINISHED -> shortStatus.ifBlank { "FT" }
          MatchStatus.UPCOMING -> kickoffTime
        }

      val showScores = matchStatus != MatchStatus.UPCOMING
      val rawHomeScore = homeObj.optDouble("score", -1.0)
      val rawAwayScore = awayObj.optDouble("score", -1.0)
      val homeScore = if (showScores && rawHomeScore >= 0.0) rawHomeScore.toInt() else null
      val awayScore = if (showScores && rawAwayScore >= 0.0) rawAwayScore.toInt() else null

      val matchLower = "${homeName.lowercase()} ${awayName.lowercase()}"
      val resolvedChannelId =
        when {
          compId == 6822 && (matchLower.contains("zakho") || matchLower.contains("zaxo")) -> "zaxo_sport"
          compId == 6822 && matchLower.contains("duhok") -> "duhok_sport"
          else -> meta?.channelId ?: "bein_sports_1"
        }
      val resolvedChannelLabel =
        when (resolvedChannelId) {
          "zaxo_sport" -> "Zaxo Sport • Iraqia Sport"
          "duhok_sport" -> "Duhok Sport • Iraqia Sport"
          else -> meta?.channelLabel ?: "beIN Sports 1"
        }

      results.add(
        MatchFixture(
          id = "s365_${compId}_$gameId",
          homeTeam = homeName,
          awayTeam = awayName,
          homeLogoUrl = homeLogo,
          awayLogoUrl = awayLogo,
          homeScore = homeScore,
          awayScore = awayScore,
          leagueName = leagueName,
          leagueCode = leagueCode,
          leagueLogoUrl = leagueLogo,
          matchTimeText = matchTimeText,
          matchTimeSubText = ksaGmtSub,
          dateKey = localDateKey,
          startEpochMillis = startEpoch,
          matchStatus = matchStatus,
          targetChannelId = resolvedChannelId,
          channelLabel = resolvedChannelLabel,
          commentator = meta?.commentator ?: "Arabic Commentary",
          publishStatus = "published",
          isAdminCustom = false,
          accentColorHex = meta?.accentHex ?: 0xFFE50914L,
        )
      )
    }

    return results
  }

  private fun fetchLeagueMatches(
    leagueCode: String,
    leagueDisplay: String,
    leagueLogoUrl: String,
    channelId: String,
    channelLabel: String,
    accentHex: Long,
    espnDateParam: String,
    fallbackDateKey: String,
  ): List<MatchFixture> {
    val url =
      "https://site.api.espn.com/apis/site/v2/sports/soccer/$leagueCode/scoreboard?dates=$espnDateParam"
    val request =
      Request.Builder()
        .url(url)
        .header("User-Agent", "z9fohtv-android/2.0")
        .get()
        .build()

    return runCatching {
      okHttpClient.newCall(request).execute().use { response ->
        if (!response.isSuccessful) return@use emptyList()
        val body = response.body?.string() ?: return@use emptyList()
        parseEspnScoreboard(
          jsonBody = body,
          leagueCode = leagueCode,
          leagueDisplay = leagueDisplay,
          leagueLogoUrl = leagueLogoUrl,
          defaultChannelId = channelId,
          defaultChannelLabel = channelLabel,
          accentHex = accentHex,
          fallbackDateKey = fallbackDateKey,
        )
      }
    }.getOrDefault(emptyList())
  }

  private fun parseEspnScoreboard(
    jsonBody: String,
    leagueCode: String,
    leagueDisplay: String,
    leagueLogoUrl: String,
    defaultChannelId: String,
    defaultChannelLabel: String,
    accentHex: Long,
    fallbackDateKey: String,
  ): List<MatchFixture> {
    val root = JSONObject(jsonBody)
    val events = root.optJSONArray("events") ?: return emptyList()
    val results = ArrayList<MatchFixture>(events.length())

    val localTimeFormat = SimpleDateFormat("HH:mm", Locale.US)
    val localDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val ksaTimeFormat =
      SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = TimeZone.getTimeZone("GMT+03:00") }
    val gmtTimeFormat =
      SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }

    for (i in 0 until events.length()) {
      val event = events.optJSONObject(i) ?: continue
      val eventId = event.optString("id").takeIf { it.isNotBlank() } ?: continue
      val competitions = event.optJSONArray("competitions") ?: continue
      val comp = competitions.optJSONObject(0) ?: continue
      val competitors = comp.optJSONArray("competitors") ?: continue
      if (competitors.length() < 2) continue

      var homeObj = competitors.optJSONObject(0)
      var awayObj = competitors.optJSONObject(1)
      for (c in 0 until competitors.length()) {
        val item = competitors.optJSONObject(c) ?: continue
        when (item.optString("homeAway")) {
          "home" -> homeObj = item
          "away" -> awayObj = item
        }
      }
      if (homeObj == null || awayObj == null) continue

      val homeTeamObj = homeObj.optJSONObject("team") ?: continue
      val awayTeamObj = awayObj.optJSONObject("team") ?: continue

      val homeName =
        homeTeamObj.optString("shortDisplayName").ifBlank { homeTeamObj.optString("displayName") }
      val awayName =
        awayTeamObj.optString("shortDisplayName").ifBlank { awayTeamObj.optString("displayName") }
      if (homeName.isBlank() || awayName.isBlank()) continue

      val homeLogo = homeTeamObj.optString("logo").takeIf { it.startsWith("http") }
      val awayLogo = awayTeamObj.optString("logo").takeIf { it.startsWith("http") }

      val statusObj = comp.optJSONObject("status") ?: event.optJSONObject("status")
      val typeObj = statusObj?.optJSONObject("type")
      val state = typeObj?.optString("state") ?: "pre"
      val matchStatus =
        when (state) {
          "in" -> MatchStatus.LIVE
          "post" -> MatchStatus.FINISHED
          else -> MatchStatus.UPCOMING
        }

      val parsedDate = parseIsoTimestamp(event.optString("date"))
      val startEpoch = parsedDate?.time ?: 0L
      val localDateKey =
        if (parsedDate != null) localDateFormat.format(parsedDate) else fallbackDateKey
      val kickoffTime =
        if (parsedDate != null) localTimeFormat.format(parsedDate)
        else typeObj?.optString("shortDetail").orEmpty().ifBlank { "--:--" }
      val ksaGmtSub =
        if (parsedDate != null) {
          "${ksaTimeFormat.format(parsedDate)} KSA | ${gmtTimeFormat.format(parsedDate)} GMT"
        } else ""

      val displayClock = statusObj?.optString("displayClock").orEmpty()
      val shortDetail = typeObj?.optString("shortDetail").orEmpty()
      val matchTimeText =
        when (matchStatus) {
          MatchStatus.LIVE ->
            displayClock.ifBlank { shortDetail }.ifBlank { "LIVE" }
          MatchStatus.FINISHED ->
            shortDetail.ifBlank { "FT" }
          MatchStatus.UPCOMING -> kickoffTime
        }

      val showScores = matchStatus != MatchStatus.UPCOMING
      val homeScore = if (showScores) homeObj.optString("score").toIntOrNull() else null
      val awayScore = if (showScores) awayObj.optString("score").toIntOrNull() else null

      results.add(
        MatchFixture(
          id = "espn_${leagueCode}_$eventId",
          homeTeam = homeName,
          awayTeam = awayName,
          homeLogoUrl = homeLogo,
          awayLogoUrl = awayLogo,
          homeScore = homeScore,
          awayScore = awayScore,
          leagueName = leagueDisplay,
          leagueCode = leagueCode,
          leagueLogoUrl = leagueLogoUrl,
          matchTimeText = matchTimeText,
          matchTimeSubText = ksaGmtSub,
          dateKey = localDateKey,
          startEpochMillis = startEpoch,
          matchStatus = matchStatus,
          targetChannelId = defaultChannelId,
          channelLabel = defaultChannelLabel,
          publishStatus = "published",
          isAdminCustom = false,
          accentColorHex = accentHex,
        )
      )
    }

    return results
  }

  private data class LeagueFeed(
    val code: String,
    val displayName: String,
    val logoUrl: String,
    val defaultChannelId: String,
    val defaultChannelLabel: String,
    val accentHex: Long,
  )

  private data class League365Meta(
    val code: String,
    val displayName: String,
    val channelId: String,
    val channelLabel: String,
    val commentator: String,
    val accentHex: Long,
  )

  companion object {
    private val LEAGUE_FEEDS =
      listOf(
        LeagueFeed(
          "uefa.champions",
          "UEFA Champions League",
          "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/2.png",
          "bein_sports_1",
          "beIN Sports 1",
          0xFFE50914L,
        ),
        LeagueFeed(
          "uefa.europa",
          "UEFA Europa League",
          "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/2310.png",
          "bein_sports_3",
          "beIN Sports 3",
          0xFFF97316L,
        ),
        LeagueFeed(
          "eng.1",
          "Premier League",
          "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/23.png",
          "bein_sports_1",
          "beIN Sports 1",
          0xFF06B6D4L,
        ),
        LeagueFeed(
          "esp.1",
          "La Liga",
          "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/15.png",
          "bein_sports_2",
          "beIN Sports 2",
          0xFFFFBE3DL,
        ),
        LeagueFeed(
          "ita.1",
          "Serie A",
          "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/12.png",
          "ad_sports_1",
          "AD Sports 1",
          0xFF0284C7L,
        ),
        LeagueFeed(
          "ger.1",
          "Bundesliga",
          "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/10.png",
          "bein_sports_4",
          "beIN Sports 4",
          0xFFDC2626L,
        ),
        LeagueFeed(
          "fra.1",
          "Ligue 1",
          "https://a.espncdn.com/combiner/i?img=/i/leaguelogos/soccer/500/9.png",
          "bein_sports_3",
          "beIN Sports 3",
          0xFF10B981L,
        ),
      )

    private val LEAGUE_365_META =
      mapOf(
        6822 to League365Meta("iraq.1", "Iraq Stars League", "bein_sports_1", "Iraqia Sport", "Jamal Darraji", 0xFFE50914L),
        649 to League365Meta("sau.1", "Saudi Pro League", "ssc_sports_1", "SSC Sports 1", "Faris Awadh", 0xFF16A34AL),
        552 to League365Meta("egy.1", "Egyptian Premier League", "bein_sports_1", "ON Sport", "Medhat Shalaby", 0xFFE50914L),
        572 to League365Meta("mar.1", "Botola Pro", "bein_sports_1", "Arryadia TV", "Khalil Al Balushi", 0xFFDC2626L),
      )

    fun formatIsoDateKey(dayOffset: Int): String {
      val cal = Calendar.getInstance()
      cal.add(Calendar.DAY_OF_YEAR, dayOffset)
      return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private fun formatEspnDateParam(dayOffset: Int): String {
      val cal = Calendar.getInstance()
      cal.add(Calendar.DAY_OF_YEAR, dayOffset)
      return SimpleDateFormat("yyyyMMdd", Locale.US).format(cal.time)
    }

    private fun format365DateParam(dayOffset: Int): String {
      val cal = Calendar.getInstance()
      cal.add(Calendar.DAY_OF_YEAR, dayOffset)
      return SimpleDateFormat("dd/MM/yyyy", Locale.US).format(cal.time)
    }

    fun parseIsoTimestamp(raw: String): Date? {
      val trimmed = raw.trim()
      if (trimmed.isEmpty()) return null
      val utcTz = TimeZone.getTimeZone("UTC")
      val clean =
        when {
          trimmed.endsWith("Z") -> trimmed.dropLast(1) + "+0000"
          trimmed.length > 6 && (trimmed[trimmed.length - 6] == '+' || trimmed[trimmed.length - 6] == '-') && trimmed[trimmed.length - 3] == ':' ->
            trimmed.dropLast(3) + trimmed.takeLast(2)
          else -> trimmed
        }
      val patterns =
        listOf(
          "yyyy-MM-dd'T'HH:mm:ssZ",
          "yyyy-MM-dd'T'HH:mmZ",
          "yyyy-MM-dd'T'HH:mm:ss",
          "yyyy-MM-dd'T'HH:mm",
        )
      for (pattern in patterns) {
        val parsed =
          runCatching {
            SimpleDateFormat(pattern, Locale.US).apply { timeZone = utcTz }.parse(clean)
          }.getOrNull()
        if (parsed != null) return parsed
      }
      return null
    }

    private fun leaguePriorityWeight(leagueCode: String): Int =
      when (leagueCode) {
        "iraq.1" -> 0
        "uefa.champions" -> 1
        "eng.1" -> 2
        "esp.1" -> 3
        "sau.1" -> 4
        "ita.1" -> 5
        "ger.1" -> 6
        "fra.1" -> 7
        "uefa.europa" -> 8
        else -> 9
      }

    private fun statusSortWeight(status: MatchStatus): Int =
      when (status) {
        MatchStatus.LIVE -> 0
        MatchStatus.UPCOMING -> 1
        MatchStatus.FINISHED -> 2
      }
  }
}
