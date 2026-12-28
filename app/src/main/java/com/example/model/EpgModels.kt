package com.example.model

data class TvProgram(
  val channelId: String,
  val titleKu: String,
  val titleEn: String,
  val startTime: String,
  val endTime: String,
  val category: String,
  val isLive: Boolean = false,
  val descriptionKu: String,
  val descriptionEn: String,
  val id: String = "",
  val status: String = "published",
  val isCustom: Boolean = false,
)

object EpgCatalog {
  fun getProgramsForChannel(channelId: String): List<TvProgram> {
    return when (channelId) {
      "rudaw_tv" -> listOf(
        TvProgram(
          channelId = "rudaw_tv",
          titleKu = "ژوورەکا هەواڵان • ڕۆژاڤا و جیهان",
          titleEn = "News Hour & Global Update",
          startTime = "12:00",
          endTime = "14:00",
          category = "هەواڵ • News",
          isLive = true,
          descriptionKu = "پێشکێشکرنا دواترین نووچەیێن سیاسی، ئابووری و جیهانی ب تێر و تەسەلی.",
          descriptionEn = "Comprehensive coverage of latest political, economic, and global news."
        ),
        TvProgram(
          channelId = "rudaw_tv",
          titleKu = "بەرنامێ تایبەت • گەشتەک د مێژوویێ دا",
          titleEn = "Special Report • Historical Journey",
          startTime = "14:00",
          endTime = "16:30",
          category = "دۆکۆمێنتاری • Documentary",
          isLive = false,
          descriptionKu = "دۆکۆمێنتاریەک ل سەر کەلتوور و شوێنەوارێن کوردستانێ.",
          descriptionEn = "A captivating documentary exploring Kurdish culture and historical heritage."
        ),
        TvProgram(
          channelId = "rudaw_tv",
          titleKu = "مژارا سەرەکی • گۆڕەپانا سیاسی",
          titleEn = "Prime Debate • Political Arena",
          startTime = "19:00",
          endTime = "21:30",
          category = "گفتوگۆ • Talk Show",
          isLive = false,
          descriptionKu = "گفتوگۆیا ڕاستەوخۆ ل گەل بەرپرس و کەسایەتیێن ناودار.",
          descriptionEn = "Live debate featuring prominent political figures and analysts."
        ),
        TvProgram(
          channelId = "rudaw_tv",
          titleKu = "شەڤ باش کوردستان • هونەر و مۆسیقا",
          titleEn = "Good Evening Kurdistan • Art & Music",
          startTime = "21:30",
          endTime = "00:00",
          category = "هونەری • Entertainment",
          isLive = false,
          descriptionKu = "بەرنامەکێ هونەری و سەرگەرمکەر ل گەل ستێرێن مۆسیقایێ.",
          descriptionEn = "Entertainment program featuring music stars and cultural performances."
        )
      )
      "waar_tv" -> listOf(
        TvProgram(
          channelId = "waar_tv",
          titleKu = "هەواڵێن نیڤرۆ • ڕووداوێن نافخۆیی",
          titleEn = "Midday News • Local Updates",
          startTime = "12:30",
          endTime = "14:00",
          category = "هەواڵ • News",
          isLive = true,
          descriptionKu = "دووماهیک نووچەیێن هەرێما کوردستانێ و باژێرێن وێ.",
          descriptionEn = "Latest local updates from the Kurdistan Region and cities."
        ),
        TvProgram(
          channelId = "waar_tv",
          titleKu = "ڕەنگ و ڕوویێن کوردستانێ",
          titleEn = "Colors of Kurdistan",
          startTime = "15:00",
          endTime = "17:30",
          category = "کەلتووری • Cultural",
          isLive = false,
          descriptionKu = "سەردانا گوند و دەڤەرێن سەرنجڕاکێشێن کوردستانێ.",
          descriptionEn = "Visiting scenic villages and picturesque regions of Kurdistan."
        ),
        TvProgram(
          channelId = "waar_tv",
          titleKu = "پانۆراما وەرزشی",
          titleEn = "Sports Panorama",
          startTime = "18:00",
          endTime = "20:00",
          category = "وەرزش • Sports",
          isLive = false,
          descriptionKu = "پێداچوونەک ل سەر خولێن ناوخۆیی و یاریێن تەپا پێ.",
          descriptionEn = "Review of local football leagues and sports headlines."
        ),
        TvProgram(
          channelId = "waar_tv",
          titleKu = "دراما کوردی • ژیان و خۆشەویستی",
          titleEn = "Kurdish Drama • Life & Love",
          startTime = "21:00",
          endTime = "22:30",
          category = "دراما • Drama",
          isLive = false,
          descriptionKu = "زنجیرە درامایەکا کوردی یا جێواز.",
          descriptionEn = "An engaging Kurdish serial drama series."
        )
      )
      "kurdistan_24" -> listOf(
        TvProgram(
          channelId = "kurdistan_24",
          titleKu = "بۆتەنا هەواڵان • چاڤدێریا ڕۆژێ",
          titleEn = "News Pulse • Daily Monitor",
          startTime = "11:00",
          endTime = "13:30",
          category = "هەواڵ • News",
          isLive = true,
          descriptionKu = "ڕووماڵا بەردەوام یا ڕووداوێن سیاسی و ئابووری.",
          descriptionEn = "Continuous coverage of political and economic developments."
        ),
        TvProgram(
          channelId = "kurdistan_24",
          titleKu = "ئابووری و بازاڕ • گەشەپێدان",
          titleEn = "Economy & Markets • Growth",
          startTime = "14:00",
          endTime = "15:30",
          category = "ئابووری • Business",
          isLive = false,
          descriptionKu = "ڕەوشا بازارێ و هەڵسەنگاندنا پڕۆژێن ئابووری.",
          descriptionEn = "Market status and economic project evaluation."
        ),
        TvProgram(
          channelId = "kurdistan_24",
          titleKu = "دیدارا تایبەت • گۆشەنیگا",
          titleEn = "Special Interview • Perspective",
          startTime = "18:30",
          endTime = "20:30",
          category = "دیدار • Interview",
          isLive = false,
          descriptionKu = "دیدارەک ل گەل کەسایەتیێن سیاسی و دیپلۆماسی.",
          descriptionEn = "Exclusive interview with political and diplomatic figures."
        )
      )
      "nrt_sport", "bein_sports_1", "ssc_sports_1" -> listOf(
        TvProgram(
          channelId = channelId,
          titleKu = "خولا یانەیێن یۆرۆپا • یارییا ڕاستەوخۆ",
          titleEn = "UEFA Champions League • Live Match",
          startTime = "13:00",
          endTime = "15:00",
          category = "تۆپا پێ • Football",
          isLive = true,
          descriptionKu = "ڕووماڵا ڕاستەوخۆ یا یارییا لوتکە د خولا یانەیێن ئەوروپا دا.",
          descriptionEn = "Live coverage of the top European football blockbuster match."
        ),
        TvProgram(
          channelId = channelId,
          titleKu = "تحلیل و داتایێن یاریێ",
          titleEn = "Match Analysis & Stats",
          startTime = "15:00",
          endTime = "16:30",
          category = "تحلیل • Studio",
          isLive = false,
          descriptionKu = "شڕۆڤەکارێن وەرزشی هەڵسەنگاندنێ بۆ تاتیک و یاریزانان دکەن.",
          descriptionEn = "Expert sports analysts review tactics and player performances."
        ),
        TvProgram(
          channelId = channelId,
          titleKu = "ڤاڤۆرتێن وەرزشی • گوھۆڕینێن زێره‌ڕ",
          titleEn = "Sports Highlights • Golden Goals",
          startTime = "19:00",
          endTime = "21:00",
          category = "کورتە • Highlights",
          isLive = false,
          descriptionKu = "کورتەیەکا جوانترین گۆل و چالاکیێن حەفتیێ.",
          descriptionEn = "A recap of the finest goals and sporting actions of the week."
        ),
        TvProgram(
          channelId = channelId,
          titleKu = "بۆکسینگ و پێشبڕکێن جیهانی",
          titleEn = "World Boxing & Championship",
          startTime = "22:00",
          endTime = "01:00",
          category = "مەیدان • Combat",
          isLive = false,
          descriptionKu = "پێشبڕکێن قورس و سزایێن وەرزشی.",
          descriptionEn = "Heavyweight championship fights and martial arts showcase."
        )
      )
      else -> listOf(
        TvProgram(
          channelId = channelId,
          titleKu = "پەخشا ڕاستەوخۆ یا گشتی",
          titleEn = "General Live Broadcast",
          startTime = "08:00",
          endTime = "18:00",
          category = "گشتی • General",
          isLive = true,
          descriptionKu = "بەردەوامیا پەخشا ئاسایی یا کەناڵی ب کوالیتیا بلند.",
          descriptionEn = "Continuous high quality regular broadcast stream."
        ),
        TvProgram(
          channelId = channelId,
          titleKu = "سینەما و زنجیرە ئێڤار",
          titleEn = "Evening Cinema & Series",
          startTime = "18:00",
          endTime = "23:00",
          category = "سینەما • Cinema",
          isLive = false,
          descriptionKu = "پێشکێشکرنا بەرهەمێن سینەمایی و درامایێن نوو.",
          descriptionEn = "Prime time screening of cinematic features and drama."
        )
      )
    }
  }
}

data class NowAndNextPrograms(
  val now: TvProgram? = null,
  val next: TvProgram? = null,
)

fun TvProgram.localizedTitle(language: AppLanguage): String =
  when (language) {
    AppLanguage.ENGLISH -> titleEn.ifBlank { titleKu }
    else -> titleKu.ifBlank { titleEn }
  }

object EpgScheduleResolver {
  fun parseMinutesOfDay(hhmm: String): Int? {
    val parts = hhmm.trim().split(":")
    if (parts.size < 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].take(2).toIntOrNull() ?: return null
    if (h !in 0..24 || m !in 0..59) return null
    return (h % 24) * 60 + m
  }

  fun currentMinutesOfDay(): Int {
    val cal = java.util.Calendar.getInstance()
    return cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
  }

  fun resolveForChannel(
    channelId: String,
    cloudPrograms: List<TvProgram>,
    nowMinutes: Int = currentMinutesOfDay(),
  ): NowAndNextPrograms {
    val channelCloud =
      cloudPrograms
        .filter { it.channelId == channelId && it.status == "published" }
        .sortedBy { parseMinutesOfDay(it.startTime) ?: Int.MAX_VALUE }
    val programs =
      channelCloud.ifEmpty {
        EpgCatalog.getProgramsForChannel(channelId)
          .sortedBy { parseMinutesOfDay(it.startTime) ?: Int.MAX_VALUE }
      }
    if (programs.isEmpty()) return NowAndNextPrograms()

    val timeMatchedIndex =
      programs.indexOfFirst { prog ->
        val start = parseMinutesOfDay(prog.startTime) ?: return@indexOfFirst false
        val end = parseMinutesOfDay(prog.endTime) ?: return@indexOfFirst false
        if (end >= start) {
          nowMinutes in start until end
        } else {
          nowMinutes >= start || nowMinutes < end
        }
      }
    val liveFlagIndex = programs.indexOfFirst { it.isLive }
    val nowIndex =
      when {
        timeMatchedIndex >= 0 -> timeMatchedIndex
        liveFlagIndex >= 0 -> liveFlagIndex
        else -> 0
      }
    val nowProg = programs[nowIndex]
    val nextProg =
      if (programs.size > 1) {
        programs.getOrNull(nowIndex + 1) ?: programs.firstOrNull { it != nowProg }
      } else {
        null
      }
    return NowAndNextPrograms(now = nowProg, next = nextProg)
  }
}

