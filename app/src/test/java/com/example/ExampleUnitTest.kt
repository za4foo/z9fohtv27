package com.example

import com.example.data.ChannelFirestorePayloads
import com.example.data.VodFirestorePayloads
import com.example.model.AppIconSlot
import com.example.model.AppIconsConfig
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.AppThemeMode
import com.example.model.ChannelCategory
import com.example.model.ChannelCategoryOrder
import com.example.model.ChannelListOrderHelper
import com.example.model.MatchDateDay
import com.example.model.MatchFilter
import com.example.model.MatchStatus
import com.example.model.TvChannel
import com.example.model.VodItem
import com.example.model.VodType
import com.example.model.localizedLabel
import com.example.model.normalizeHttpUrlInput
import com.example.player.ExoPlayerSupport
import com.example.ui.MainNavTab
import com.example.ui.screens.isAnimeVodItem
import com.example.ui.screens.isShortVodItem
import com.example.ui.screens.matchesVodGenre
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun normalizeHttpUrlInput_lowercasesOnlySchemeAndTrims() {
    assertEquals(
      "https://Example.com/Live/Stream.m3u8?Token=AbC",
      normalizeHttpUrlInput("  Https://Example.com/Live/Stream.m3u8?Token=AbC  "),
    )
    assertEquals(
      "http://cdn.site.org/video.mp4",
      normalizeHttpUrlInput("HTTP://cdn.site.org/video.mp4"),
    )
    assertEquals(
      "rtmp://legacy.example/live",
      normalizeHttpUrlInput(" rtmp://legacy.example/live "),
    )
  }

  @Test
  fun payloadHttpValidators_acceptCapitalizedSchemes() {
    assertTrue(ChannelFirestorePayloads.isValidHttpUrl("  Https://stream.example.com/live.m3u8 "))
    assertTrue(VodFirestorePayloads.isValidHttpUrl("HTTP://vod.example.com/movie.mp4"))
    assertFalse(ChannelFirestorePayloads.isValidHttpUrl("ftp://example.com/live.m3u8"))
    assertFalse(VodFirestorePayloads.isValidHttpUrl("https://"))
  }

  @Test
  fun vodShortFilter_distinguishesShortsFromFeatureFilmsAndSeries() {
    val shortFilm =
      VodItem(
        id = "s1",
        title = "Quick Tale",
        titleKu = "چیرۆکا کورت",
        mediaType = VodType.MOVIE,
        genre = "Drama",
        streamUrl = "https://example.com/s1.mp4",
        durationOrSeasons = "25m",
      )
    val kurdishShort = shortFilm.copy(id = "s2", genre = "کورتەفلم", durationOrSeasons = "")
    val featureFilm = shortFilm.copy(id = "f1", durationOrSeasons = "2h 10m")
    val series = shortFilm.copy(id = "sr1", mediaType = VodType.SERIES, durationOrSeasons = "2 Seasons")

    assertTrue(isShortVodItem(shortFilm))
    assertTrue(isShortVodItem(kurdishShort))
    assertFalse(isShortVodItem(featureFilm))
    assertFalse(isShortVodItem(series))
  }

  @Test
  fun vodAnimeAndGenreFilters_matchKurdishAndEnglishLabels() {
    val anime =
      VodItem(
        id = "a1",
        title = "Hero",
        titleKu = "قارەمان",
        mediaType = VodType.SERIES,
        genre = "ئەنیمێ • Action",
        streamUrl = "https://example.com/a1.m3u8",
      )
    val kurdishAction =
      VodItem(
        id = "k1",
        title = "Duhok Story",
        titleKu = "چیرۆکا دهۆکێ",
        mediaType = VodType.MOVIE,
        genre = "کوردی • ئەکشن",
        streamUrl = "https://example.com/k1.mp4",
      )

    assertTrue(isAnimeVodItem(anime))
    assertTrue(matchesVodGenre(anime, "Animation"))
    assertTrue(matchesVodGenre(anime, "Action"))
    assertFalse(isAnimeVodItem(kurdishAction))
    assertTrue(matchesVodGenre(kurdishAction, "Kurdish"))
    assertTrue(matchesVodGenre(kurdishAction, "Action"))
    assertFalse(matchesVodGenre(kurdishAction, "Comedy"))
  }

  @Test
  fun arabicLanguage_isRegisteredAndProvidesLocalizedStringsAndLabels() {
    assertEquals(AppLanguage.ARABIC, AppLanguage.fromCode("ar"))
    assertEquals("العربية", AppLanguage.ARABIC.label)

    val arStrings = AppStrings.get(AppLanguage.ARABIC)
    assertEquals("الرئيسية", arStrings.home)
    assertEquals("القنوات", arStrings.guide)
    assertEquals("الأفلام", arStrings.movies)
    assertEquals("المباريات", arStrings.matches)
    assertEquals("المفضلة", arStrings.favorites)
    assertEquals("مباشر", arStrings.liveBadge)

    assertEquals("الكل", ChannelCategory.ALL.localizedLabel(AppLanguage.ARABIC))
    assertEquals("رياضة", ChannelCategory.SPORTS.localizedLabel(AppLanguage.ARABIC))
    assertEquals("أطفال", ChannelCategory.KIDS.localizedLabel(AppLanguage.ARABIC))
    assertEquals("المفضلة", ChannelCategory.FAVORITES.localizedLabel(AppLanguage.ARABIC))

    assertEquals("مباشر", MatchStatus.LIVE.localizedLabel(AppLanguage.ARABIC))
    assertEquals("قادمة", MatchStatus.UPCOMING.localizedLabel(AppLanguage.ARABIC))
    assertEquals("انتهت", MatchStatus.FINISHED.localizedLabel(AppLanguage.ARABIC))
    assertEquals("اليوم", MatchDateDay.TODAY.localizedLabel(AppLanguage.ARABIC))
    assertEquals("الكل", MatchFilter.ALL.localizedLabel(AppLanguage.ARABIC))

    assertEquals("فيلم", VodType.MOVIE.localizedLabel(AppLanguage.ARABIC))
    assertEquals("مسلسل", VodType.SERIES.localizedLabel(AppLanguage.ARABIC))
    assertEquals("داكن (Dark)", AppThemeMode.DARK.localizedLabel(AppLanguage.ARABIC))
    assertEquals("الإعدادات", MainNavTab.SETTINGS.localizedLabel(AppLanguage.ARABIC))
  }

  @Test
  fun kurdSportCategory_isOrderedNormalizedLocalizedAndMappedInIcons() {
    assertTrue(ChannelCategoryOrder.defaultOrder.contains(ChannelCategory.KURD_SPORT))
    assertTrue(ChannelCategoryOrder.resolve("KURDISH,LOCAL").contains(ChannelCategory.KURD_SPORT))
    assertEquals(
      ChannelCategory.KURD_SPORT,
      ChannelFirestorePayloads.normalizeCategory(ChannelCategory.KURD_SPORT),
    )

    AppLanguage.entries.forEach { lang ->
      assertEquals("Kurd Sport", ChannelCategory.KURD_SPORT.localizedLabel(lang))
    }

    val updatedIcons = AppIconSlot.CAT_KURD_SPORT.writeTo(AppIconsConfig(), "icon:trophy")
    assertEquals("icon:trophy", updatedIcons.categorySpecFor(ChannelCategory.KURD_SPORT))
    assertEquals("icon:trophy", AppIconSlot.CAT_KURD_SPORT.readFrom(updatedIcons))
    assertEquals(ChannelCategory.KURD_SPORT, AppIconSlot.CAT_KURD_SPORT.toChannelCategory())
    assertEquals(1, updatedIcons.customizedCount())
  }

  @Test
  fun soloSportCategory_isOrderedNormalizedLocalizedAndMappedInIcons() {
    assertTrue(ChannelCategoryOrder.defaultOrder.contains(ChannelCategory.SOLO_SPORT))
    assertTrue(ChannelCategoryOrder.resolve("KURDISH,LOCAL").contains(ChannelCategory.SOLO_SPORT))
    assertEquals(
      ChannelCategory.SOLO_SPORT,
      ChannelFirestorePayloads.normalizeCategory(ChannelCategory.SOLO_SPORT),
    )

    AppLanguage.entries.forEach { lang ->
      assertEquals("Solo Sport", ChannelCategory.SOLO_SPORT.localizedLabel(lang))
    }

    val updatedIcons = AppIconSlot.CAT_SOLO_SPORT.writeTo(AppIconsConfig(), "icon:trophy")
    assertEquals("icon:trophy", updatedIcons.categorySpecFor(ChannelCategory.SOLO_SPORT))
    assertEquals("icon:trophy", AppIconSlot.CAT_SOLO_SPORT.readFrom(updatedIcons))
    assertEquals(ChannelCategory.SOLO_SPORT, AppIconSlot.CAT_SOLO_SPORT.toChannelCategory())
    assertEquals(1, updatedIcons.customizedCount())
  }

  @Test
  fun kurdMoviesCategory_isOrderedNormalizedLocalizedAndMappedInIcons() {
    assertTrue(ChannelCategoryOrder.defaultOrder.contains(ChannelCategory.KURD_MOVIES))
    assertTrue(ChannelCategoryOrder.resolve("KURDISH,LOCAL").contains(ChannelCategory.KURD_MOVIES))
    assertEquals(
      ChannelCategory.KURD_MOVIES,
      ChannelFirestorePayloads.normalizeCategory(ChannelCategory.KURD_MOVIES),
    )

    AppLanguage.entries.forEach { lang ->
      assertEquals("Kurd Movies", ChannelCategory.KURD_MOVIES.localizedLabel(lang))
    }

    val updatedIcons = AppIconSlot.CAT_KURD_MOVIES.writeTo(AppIconsConfig(), "icon:movie")
    assertEquals("icon:movie", updatedIcons.categorySpecFor(ChannelCategory.KURD_MOVIES))
    assertEquals("icon:movie", AppIconSlot.CAT_KURD_MOVIES.readFrom(updatedIcons))
    assertEquals(ChannelCategory.KURD_MOVIES, AppIconSlot.CAT_KURD_MOVIES.toChannelCategory())
    assertEquals(1, updatedIcons.customizedCount())
  }

  @Test
  fun localCategory_isLabeledKurdishLocalAcrossLanguages() {
    assertEquals("کوردی نافخۆیی", ChannelCategory.LOCAL.localizedLabel(AppLanguage.BADINI))
    assertEquals("کوردی ناوخۆیی", ChannelCategory.LOCAL.localizedLabel(AppLanguage.SORANI))
    assertEquals("كردية محلية", ChannelCategory.LOCAL.localizedLabel(AppLanguage.ARABIC))
    assertEquals("Kurdish Local", ChannelCategory.LOCAL.localizedLabel(AppLanguage.ENGLISH))
  }

  @Test
  fun channelListOrderHelper_appliesCustomOrderAndPreservesNewChannels() {
    val channels =
      listOf("c1", "c2", "c3", "c4").map { id ->
        TvChannel(
          id = id,
          name = id,
          nameKu = id,
          category = ChannelCategory.KURDISH,
          streamUrl = "https://example.com/$id.m3u8",
        )
      }

    val reordered =
      ChannelListOrderHelper.applyOrder(
        channels = channels,
        orderedIds = listOf("c3", "missing_id", "c1", "c3"),
      )

    assertEquals(listOf("c3", "c1", "c2", "c4"), reordered.map { it.id })
    assertEquals(channels, ChannelListOrderHelper.applyOrder(channels, emptyList()))
  }

  @Test
  fun channelListOrderHelper_movesChannelsUpAndDownAcrossFilteredNeighbors() {
    val baseIds = listOf("a", "b", "c", "d", "e")

    val movedDownAcrossGap =
      ChannelListOrderHelper.moveChannelToTarget(
        currentIds = baseIds,
        channelId = "a",
        targetChannelId = "c",
      )
    assertEquals(listOf("b", "c", "a", "d", "e"), movedDownAcrossGap)

    val movedBackUp =
      ChannelListOrderHelper.moveChannelToTarget(
        currentIds = movedDownAcrossGap,
        channelId = "a",
        targetChannelId = "c",
      )
    assertEquals(listOf("b", "a", "c", "d", "e"), movedBackUp)

    val unchanged =
      ChannelListOrderHelper.moveChannelToTarget(
        currentIds = baseIds,
        channelId = "missing",
        targetChannelId = "c",
      )
    assertEquals(baseIds, unchanged)
  }

  @Test
  fun resolveBufferProfile_capsMemoryAndPreventsFhdStallsOnTvAndMobile() {
    val tvLive = ExoPlayerSupport.resolveBufferProfile(isVod = false, isLowRamOrTv = true)
    val mobileLive = ExoPlayerSupport.resolveBufferProfile(isVod = false, isLowRamOrTv = false)
    val tvVod = ExoPlayerSupport.resolveBufferProfile(isVod = true, isLowRamOrTv = true)
    val mobileVod = ExoPlayerSupport.resolveBufferProfile(isVod = true, isLowRamOrTv = false)

    assertEquals(350, tvLive.bufferForPlaybackMs)
    assertEquals(350, mobileLive.bufferForPlaybackMs)
    assertEquals(2_400, tvLive.minBufferMs)
    assertEquals(16_000, tvLive.maxBufferMs)
    assertEquals(1_200, tvLive.bufferForPlaybackAfterRebufferMs)
    assertEquals(1_200, mobileLive.bufferForPlaybackAfterRebufferMs)
    assertTrue(tvLive.maxBufferMs < mobileLive.maxBufferMs)
    assertEquals(0, tvLive.backBufferMs)

    assertEquals(450, tvVod.bufferForPlaybackMs)
    assertEquals(20_000, tvVod.maxBufferMs)
    assertEquals(6_000, tvVod.backBufferMs)
    assertTrue(tvVod.maxBufferMs < mobileVod.maxBufferMs)
    assertTrue(tvVod.backBufferMs < mobileVod.backBufferMs)
  }

  @Test
  fun sanitizeRedirectLocationAndNormalizePlayableUrl_stripPipeSuffixAndEncodeSpaces() {
    assertEquals(
      "http://cdn.example.com/live/view.m3u8",
      ExoPlayerSupport.sanitizeRedirectLocation("  http://cdn.example.com/live/view.m3u8|116  "),
    )
    assertEquals(
      "http://cdn.example.com/my%20stream.m3u8",
      ExoPlayerSupport.sanitizeRedirectLocation("http://cdn.example.com/my stream.m3u8|token=abc"),
    )
    assertEquals(
      "http://api.example.com/api.php/video.m3u8?id=100&cat=200.embed",
      ExoPlayerSupport.normalizePlayableUrl("http://api.example.com/api.php/video.m3u8?id=100&cat=200.embed|116"),
    )
  }
}
