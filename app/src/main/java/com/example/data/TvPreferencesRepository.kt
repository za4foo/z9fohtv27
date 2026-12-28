package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ChannelCategory
import com.example.model.StreamServerOption
import com.example.model.TvChannel
import com.example.model.VodWatchProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "z9fohtv_prefs")

class TvPreferencesRepository(private val context: Context) {

  suspend fun warmUp() {
    runCatching { context.dataStore.data.first() }
  }

  private object Keys {
    val FAVORITE_IDS = stringSetPreferencesKey("favorite_channel_ids")
    val CUSTOM_CHANNELS = stringPreferencesKey("custom_channels_json")
    val LAST_WATCHED_ID = stringPreferencesKey("last_watched_channel_id")
    val RECENT_IDS = stringPreferencesKey("recent_channel_ids_json")
    val APP_LANGUAGE = stringPreferencesKey("app_language_code")
    val DISMISSED_UPDATE_VERSION_CODE = intPreferencesKey("dismissed_update_version_code")
    val HIDE_TELEGRAM_JOIN_PROMPT = booleanPreferencesKey("hide_telegram_join_prompt")
    val LIVE_EVENT_NOTIFICATIONS = booleanPreferencesKey("live_event_notifications")
    val PARENTAL_CONTROLS_ENABLED = booleanPreferencesKey("parental_controls_enabled")
    val PARENTAL_PIN = stringPreferencesKey("parental_pin")
    val APP_THEME_MODE = stringPreferencesKey("app_theme_mode")
    val PREFERRED_AUDIO_CODE = stringPreferencesKey("preferred_audio_code")
    val PREFERRED_SUBTITLE_CODE = stringPreferencesKey("preferred_subtitle_code")
    val SUBTITLE_STYLE_JSON = stringPreferencesKey("subtitle_style_json")
    val MAX_SIMULTANEOUS_DOWNLOADS = intPreferencesKey("max_simultaneous_downloads")
    val DOWNLOAD_ON_WIFI_ONLY = booleanPreferencesKey("download_on_wifi_only")
    val LAST_SEEN_NOTIFICATION_ID = stringPreferencesKey("last_seen_notification_id")
    val STREAM_SERVERS_JSON = stringPreferencesKey("channel_stream_servers_json")
    val CUSTOM_CHANNEL_ORDER = stringPreferencesKey("custom_channel_order_json")
    val VOD_WATCH_PROGRESS_JSON = stringPreferencesKey("vod_watch_progress_json")
    val VOD_WATCHLIST_IDS = stringSetPreferencesKey("vod_watchlist_ids")
  }

  val appLanguage: Flow<com.example.model.AppLanguage> =
    context.dataStore.data.map { prefs ->
      com.example.model.AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE] ?: com.example.model.AppLanguage.BADINI.code)
    }

  suspend fun setLanguage(lang: com.example.model.AppLanguage) {
    context.dataStore.edit { prefs -> prefs[Keys.APP_LANGUAGE] = lang.code }
  }

  val dismissedUpdateVersionCode: Flow<Int> =
    context.dataStore.data.map { prefs -> prefs[Keys.DISMISSED_UPDATE_VERSION_CODE] ?: 0 }

  suspend fun setDismissedUpdateVersionCode(versionCode: Int) {
    context.dataStore.edit { prefs -> prefs[Keys.DISMISSED_UPDATE_VERSION_CODE] = versionCode }
  }

  val hideTelegramJoinPrompt: Flow<Boolean> =
    context.dataStore.data.map { prefs -> prefs[Keys.HIDE_TELEGRAM_JOIN_PROMPT] ?: false }

  suspend fun setHideTelegramJoinPrompt(hide: Boolean) {
    context.dataStore.edit { prefs -> prefs[Keys.HIDE_TELEGRAM_JOIN_PROMPT] = hide }
  }

  val lastSeenNotificationId: Flow<String> =
    context.dataStore.data.map { prefs -> prefs[Keys.LAST_SEEN_NOTIFICATION_ID] ?: "" }

  suspend fun setLastSeenNotificationId(notificationId: String) {
    context.dataStore.edit { prefs -> prefs[Keys.LAST_SEEN_NOTIFICATION_ID] = notificationId }
  }

  val userSettings: Flow<com.example.model.UserSettingsState> =
    context.dataStore.data.map { prefs ->
      com.example.model.UserSettingsState(
        liveEventNotifications = prefs[Keys.LIVE_EVENT_NOTIFICATIONS] ?: true,
        parentalControlsEnabled = prefs[Keys.PARENTAL_CONTROLS_ENABLED] ?: false,
        parentalPin = prefs[Keys.PARENTAL_PIN] ?: "",
        themeMode = com.example.model.AppThemeMode.fromCode(prefs[Keys.APP_THEME_MODE]),
        preferredAudioCode =
          prefs[Keys.PREFERRED_AUDIO_CODE] ?: com.example.model.MediaLanguageOption.SYSTEM_DEFAULT.code,
        preferredSubtitleCode =
          prefs[Keys.PREFERRED_SUBTITLE_CODE] ?: com.example.model.MediaLanguageOption.SYSTEM_DEFAULT.code,
        subtitleStyle = com.example.model.SubtitleStyleConfig.fromJsonString(prefs[Keys.SUBTITLE_STYLE_JSON]),
        maxSimultaneousDownloads = (prefs[Keys.MAX_SIMULTANEOUS_DOWNLOADS] ?: 2).coerceIn(1, 4),
        downloadOnWifiOnly = prefs[Keys.DOWNLOAD_ON_WIFI_ONLY] ?: true,
      )
    }

  suspend fun setLiveEventNotifications(enabled: Boolean) {
    context.dataStore.edit { prefs -> prefs[Keys.LIVE_EVENT_NOTIFICATIONS] = enabled }
  }

  suspend fun enableParentalControls(pin: String) {
    context.dataStore.edit { prefs ->
      prefs[Keys.PARENTAL_CONTROLS_ENABLED] = true
      prefs[Keys.PARENTAL_PIN] = pin
    }
  }

  suspend fun disableParentalControls() {
    context.dataStore.edit { prefs ->
      prefs[Keys.PARENTAL_CONTROLS_ENABLED] = false
    }
  }

  suspend fun setThemeMode(mode: com.example.model.AppThemeMode) {
    context.dataStore.edit { prefs -> prefs[Keys.APP_THEME_MODE] = mode.code }
  }

  suspend fun setPreferredAudioCode(code: String) {
    context.dataStore.edit { prefs -> prefs[Keys.PREFERRED_AUDIO_CODE] = code }
  }

  suspend fun setPreferredSubtitleCode(code: String) {
    context.dataStore.edit { prefs -> prefs[Keys.PREFERRED_SUBTITLE_CODE] = code }
  }

  suspend fun setSubtitleStyle(style: com.example.model.SubtitleStyleConfig) {
    context.dataStore.edit { prefs -> prefs[Keys.SUBTITLE_STYLE_JSON] = style.toJsonString() }
  }

  suspend fun setMaxSimultaneousDownloads(count: Int) {
    context.dataStore.edit { prefs -> prefs[Keys.MAX_SIMULTANEOUS_DOWNLOADS] = count.coerceIn(1, 4) }
  }

  suspend fun setDownloadOnWifiOnly(wifiOnly: Boolean) {
    context.dataStore.edit { prefs -> prefs[Keys.DOWNLOAD_ON_WIFI_ONLY] = wifiOnly }
  }

  suspend fun clearAllUserData() {
    context.dataStore.edit { prefs -> prefs.clear() }
  }

  val favoriteIds: Flow<Set<String>> =
    context.dataStore.data.map { prefs -> prefs[Keys.FAVORITE_IDS] ?: emptySet() }

  val customChannels: Flow<List<TvChannel>> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.CUSTOM_CHANNELS] ?: "[]"
      parseCustomChannels(raw)
    }

  val lastWatchedChannelId: Flow<String?> =
    context.dataStore.data.map { prefs -> prefs[Keys.LAST_WATCHED_ID] }

  val recentChannelIds: Flow<List<String>> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.RECENT_IDS] ?: "[]"
      parseRecentIds(raw)
    }

  val customChannelOrderIds: Flow<List<String>> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.CUSTOM_CHANNEL_ORDER] ?: "[]"
      parseRecentIds(raw)
    }

  suspend fun saveCustomChannelOrder(orderedIds: List<String>) {
    context.dataStore.edit { prefs ->
      val cleaned = orderedIds.filter { it.isNotBlank() }.distinct()
      if (cleaned.isEmpty()) {
        prefs.remove(Keys.CUSTOM_CHANNEL_ORDER)
      } else {
        prefs[Keys.CUSTOM_CHANNEL_ORDER] = serializeRecentIds(cleaned)
      }
    }
  }

  suspend fun clearCustomChannelOrder() {
    context.dataStore.edit { prefs ->
      prefs.remove(Keys.CUSTOM_CHANNEL_ORDER)
    }
  }

  suspend fun toggleFavorite(channelId: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.FAVORITE_IDS]?.toMutableSet() ?: mutableSetOf()
      if (current.contains(channelId)) {
        current.remove(channelId)
      } else {
        current.add(channelId)
      }
      prefs[Keys.FAVORITE_IDS] = current
    }
  }

  suspend fun setLastWatched(channelId: String) {
    context.dataStore.edit { prefs -> prefs[Keys.LAST_WATCHED_ID] = channelId }
  }

  suspend fun addRecentChannel(channelId: String) {
    context.dataStore.edit { prefs ->
      val current = parseRecentIds(prefs[Keys.RECENT_IDS] ?: "[]").toMutableList()
      current.remove(channelId)
      current.add(0, channelId)
      if (current.size > 10) {
        current.removeAt(current.size - 1)
      }
      prefs[Keys.RECENT_IDS] = serializeRecentIds(current)
    }
  }

  suspend fun addCustomChannel(channel: TvChannel) {
    context.dataStore.edit { prefs ->
      val existing = parseCustomChannels(prefs[Keys.CUSTOM_CHANNELS] ?: "[]").toMutableList()
      existing.add(0, channel)
      prefs[Keys.CUSTOM_CHANNELS] = serializeCustomChannels(existing)
    }
  }

  suspend fun removeCustomChannel(channelId: String) {
    context.dataStore.edit { prefs ->
      val existing = parseCustomChannels(prefs[Keys.CUSTOM_CHANNELS] ?: "[]")
        .filterNot { it.id == channelId }
      prefs[Keys.CUSTOM_CHANNELS] = serializeCustomChannels(existing)
    }
  }

  val streamServersByMediaId: Flow<Map<String, List<StreamServerOption>>> =
    context.dataStore.data.map { prefs ->
      parseStreamServersMap(prefs[Keys.STREAM_SERVERS_JSON] ?: "{}")
    }

  suspend fun addStreamServer(mediaId: String, name: String, streamUrl: String): StreamServerOption {
    val newServer =
      StreamServerOption(
        id = "srv_${System.currentTimeMillis()}",
        name = name.trim().ifBlank { "Server" },
        streamUrl = streamUrl.trim(),
        isCustom = true,
      )
    context.dataStore.edit { prefs ->
      val map = parseStreamServersMap(prefs[Keys.STREAM_SERVERS_JSON] ?: "{}").toMutableMap()
      val updatedList = (map[mediaId].orEmpty() + newServer)
      map[mediaId] = updatedList
      prefs[Keys.STREAM_SERVERS_JSON] = serializeStreamServersMap(map)
    }
    return newServer
  }

  suspend fun removeStreamServer(mediaId: String, serverId: String) {
    context.dataStore.edit { prefs ->
      val map = parseStreamServersMap(prefs[Keys.STREAM_SERVERS_JSON] ?: "{}").toMutableMap()
      val updatedList = map[mediaId].orEmpty().filterNot { it.id == serverId }
      if (updatedList.isEmpty()) map.remove(mediaId) else map[mediaId] = updatedList
      prefs[Keys.STREAM_SERVERS_JSON] = serializeStreamServersMap(map)
    }
  }

  val vodWatchProgressMap: Flow<Map<String, VodWatchProgress>> =
    context.dataStore.data.map { prefs ->
      VodWatchProgress.decodeMap(prefs[Keys.VOD_WATCH_PROGRESS_JSON] ?: "[]")
    }

  suspend fun saveVodWatchProgress(progress: VodWatchProgress) {
    if (progress.vodId.isBlank() || progress.durationMs <= 0L) return
    context.dataStore.edit { prefs ->
      val current =
        VodWatchProgress.decodeMap(prefs[Keys.VOD_WATCH_PROGRESS_JSON] ?: "[]").toMutableMap()
      current[progress.storageKey] = progress
      if (progress.storageKey != progress.vodId) {
        current[progress.vodId] = progress
      }
      prefs[Keys.VOD_WATCH_PROGRESS_JSON] = VodWatchProgress.encodeMap(current)
    }
  }

  suspend fun clearVodWatchProgress(vodId: String) {
    if (vodId.isBlank()) return
    context.dataStore.edit { prefs ->
      val current =
        VodWatchProgress.decodeMap(prefs[Keys.VOD_WATCH_PROGRESS_JSON] ?: "[]").toMutableMap()
      val keysToRemove = current.values.filter { it.vodId == vodId }.map { it.storageKey }
      keysToRemove.forEach { current.remove(it) }
      current.remove(vodId)
      prefs[Keys.VOD_WATCH_PROGRESS_JSON] = VodWatchProgress.encodeMap(current)
    }
  }

  val vodWatchlistIds: Flow<Set<String>> =
    context.dataStore.data.map { prefs -> prefs[Keys.VOD_WATCHLIST_IDS] ?: emptySet() }

  suspend fun toggleVodWatchlist(vodId: String) {
    if (vodId.isBlank()) return
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.VOD_WATCHLIST_IDS]?.toMutableSet() ?: mutableSetOf()
      if (current.contains(vodId)) {
        current.remove(vodId)
      } else {
        current.add(vodId)
      }
      prefs[Keys.VOD_WATCHLIST_IDS] = current
    }
  }

  private fun serializeRecentIds(ids: List<String>): String {
    val arr = JSONArray()
    ids.forEach { arr.put(it) }
    return arr.toString()
  }

  private fun parseRecentIds(raw: String): List<String> {
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val id = arr.optString(i)
          if (id.isNotBlank()) add(id)
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun serializeCustomChannels(channels: List<TvChannel>): String {
    val arr = JSONArray()
    channels.forEach { ch ->
      val obj = JSONObject().apply {
        put("id", ch.id)
        put("name", ch.name)
        put("nameKu", ch.nameKu)
        put("category", ch.category.name)
        put("streamUrl", ch.streamUrl)
        put("qualityBadge", ch.qualityBadge)
        put("tagline", ch.tagline)
        put("accentColorHex", ch.accentColorHex)
      }
      arr.put(obj)
    }
    return arr.toString()
  }

  private fun parseCustomChannels(raw: String): List<TvChannel> {
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.getJSONObject(i)
          val category = runCatching {
            ChannelCategory.valueOf(obj.optString("category", ChannelCategory.LOCAL.name))
          }.getOrDefault(ChannelCategory.LOCAL)
          add(
            TvChannel(
              id = obj.getString("id"),
              name = obj.getString("name"),
              nameKu = obj.optString("nameKu", obj.getString("name")),
              category = category,
              streamUrl = obj.getString("streamUrl"),
              qualityBadge = obj.optString("qualityBadge", "HD"),
              tagline = obj.optString("tagline", "کەناڵێ تایبەت • Custom"),
              accentColorHex = obj.optLong("accentColorHex", 0xFFE11D48L),
              isCustom = true,
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun serializeStreamServersMap(map: Map<String, List<StreamServerOption>>): String {
    val root = JSONObject()
    map.forEach { (mediaId, list) ->
      val arr = JSONArray()
      list.forEach { srv ->
        arr.put(
          JSONObject().apply {
            put("id", srv.id)
            put("name", srv.name)
            put("streamUrl", srv.streamUrl)
            put("isCustom", srv.isCustom)
          }
        )
      }
      root.put(mediaId, arr)
    }
    return root.toString()
  }

  private fun parseStreamServersMap(raw: String): Map<String, List<StreamServerOption>> {
    return runCatching {
      val root = JSONObject(raw)
      buildMap {
        val keys = root.keys()
        while (keys.hasNext()) {
          val mediaId = keys.next()
          val arr = root.optJSONArray(mediaId) ?: continue
          val list =
            buildList {
              for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val url = obj.optString("streamUrl")
                if (id.isNotBlank() && url.isNotBlank()) {
                  add(
                    StreamServerOption(
                      id = id,
                      name = obj.optString("name", "Server ${i + 2}"),
                      streamUrl = url,
                      isCustom = obj.optBoolean("isCustom", true),
                    )
                  )
                }
              }
            }
          if (list.isNotEmpty()) put(mediaId, list)
        }
      }
    }.getOrDefault(emptyMap())
  }
}
