package com.example.player

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.net.Uri
import android.os.Handler
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.audio.ChannelMixingAudioProcessor
import androidx.media3.common.audio.ChannelMixingMatrix
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.TransferListener
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlaybackException
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.Renderer
import androidx.media3.exoplayer.RenderersFactory
import androidx.media3.exoplayer.audio.AudioCapabilities
import androidx.media3.exoplayer.audio.AudioRendererEventListener
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.drm.DrmSessionManagerProvider
import androidx.media3.exoplayer.hls.DefaultHlsExtractorFactory
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.UnrecognizedInputFormatException
import androidx.media3.exoplayer.video.VideoRendererEventListener
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory
import androidx.media3.extractor.ts.TsExtractor
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.NextRenderersFactory
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.SubtitleView
import com.example.model.MediaLanguageOption
import com.example.model.SubtitleEdgeType
import com.example.model.SubtitleFontFamily
import com.example.model.SubtitleStyleConfig
import com.example.util.TvDeviceUtils
import okhttp3.ConnectionPool
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.Dispatcher
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import java.io.EOFException
import java.io.IOException
import java.io.InterruptedIOException
import java.net.SocketException
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException

enum class StreamQualityTier(
  val shortTag: String,
  val labelKu: String,
  val labelEn: String,
  val maxWidth: Int,
  val maxHeight: Int,
  val maxBitrate: Int,
  val forceHighestBitrate: Boolean,
) {
  AUTO(
    shortTag = "Auto",
    labelKu = "خۆکار (گونجاو ل گەل ئینترنێتێ)",
    labelEn = "Auto (Adaptive)",
    maxWidth = 1920,
    maxHeight = 1080,
    maxBitrate = Int.MAX_VALUE,
    forceHighestBitrate = false,
  ),
  FHD_1080(
    shortTag = "1080p",
    labelKu = "1080p Full HD (باشترین کوالیتی)",
    labelEn = "1080p Full HD",
    maxWidth = 1920,
    maxHeight = 1080,
    maxBitrate = Int.MAX_VALUE,
    forceHighestBitrate = true,
  ),
  HD_720(
    shortTag = "720p",
    labelKu = "720p HD (کوالیتییا ناوەندی)",
    labelEn = "720p HD",
    maxWidth = 1280,
    maxHeight = 720,
    maxBitrate = 3_500_000,
    forceHighestBitrate = true,
  ),
  SD_480(
    shortTag = "480p",
    labelKu = "480p SD (ئینترنێتا کێم)",
    labelEn = "480p SD",
    maxWidth = 854,
    maxHeight = 480,
    maxBitrate = 1_600_000,
    forceHighestBitrate = true,
  ),
  LOW_360(
    shortTag = "360p",
    labelKu = "360p Low (سەیڤکرنا داتایێ)",
    labelEn = "360p Data Saver",
    maxWidth = 640,
    maxHeight = 360,
    maxBitrate = 850_000,
    forceHighestBitrate = true,
  );

  fun steppedHigher(): StreamQualityTier {
    val ordered = listOf(LOW_360, SD_480, HD_720, FHD_1080)
    if (this == AUTO) return FHD_1080
    val idx = ordered.indexOf(this)
    return if (idx in 0 until ordered.lastIndex) ordered[idx + 1] else FHD_1080
  }

  fun steppedLower(): StreamQualityTier {
    val ordered = listOf(LOW_360, SD_480, HD_720, FHD_1080)
    if (this == AUTO) return HD_720
    val idx = ordered.indexOf(this)
    return if (idx > 0) ordered[idx - 1] else LOW_360
  }
}

data class StreamVideoTrackInfo(
  val width: Int,
  val height: Int,
  val bitrateBps: Int,
  val isSelected: Boolean,
) {
  val label: String
    get() = buildString {
      append("${height}p")
      if (bitrateBps > 0) {
        val mbps = bitrateBps / 1_000_000f
        if (mbps >= 1f) {
          append(" • %.1f Mbps".format(mbps))
        } else {
          append(" • ${bitrateBps / 1_000} kbps")
        }
      }
    }
}

data class StreamAudioTrackInfo(
  val id: String,
  val label: String,
  val languageCode: String?,
  val trackGroup: TrackGroup,
  val trackIndex: Int,
  val isSelected: Boolean,
)

data class StreamSubtitleTrackInfo(
  val id: String,
  val label: String,
  val languageCode: String?,
  val trackGroup: TrackGroup,
  val trackIndex: Int,
  val isSelected: Boolean,
)

data class PlayerBufferProfile(
  val minBufferMs: Int,
  val maxBufferMs: Int,
  val bufferForPlaybackMs: Int,
  val bufferForPlaybackAfterRebufferMs: Int,
  val backBufferMs: Int,
)

object ExoPlayerSupport {
  fun resolveBufferProfile(
    isVod: Boolean,
    isLowRamOrTv: Boolean,
  ): PlayerBufferProfile =
    when {
      isVod && isLowRamOrTv ->
        PlayerBufferProfile(
          minBufferMs = 2_400,
          maxBufferMs = 20_000,
          bufferForPlaybackMs = 450,
          bufferForPlaybackAfterRebufferMs = 1_400,
          backBufferMs = 6_000,
        )
      isVod ->
        PlayerBufferProfile(
          minBufferMs = 2_800,
          maxBufferMs = 28_000,
          bufferForPlaybackMs = 450,
          bufferForPlaybackAfterRebufferMs = 1_400,
          backBufferMs = 12_000,
        )
      isLowRamOrTv ->
        PlayerBufferProfile(
          minBufferMs = 2_400,
          maxBufferMs = 16_000,
          bufferForPlaybackMs = 350,
          bufferForPlaybackAfterRebufferMs = 1_200,
          backBufferMs = 0,
        )
      else ->
        PlayerBufferProfile(
          minBufferMs = 2_600,
          maxBufferMs = 22_000,
          bufferForPlaybackMs = 350,
          bufferForPlaybackAfterRebufferMs = 1_200,
          backBufferMs = 0,
        )
    }

  private const val STREAM_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

  private const val IPTV_TS_USER_AGENT =
    "VLC/3.0.20 LibVLC/3.0.20"

  private val sessionCookieJar =
    object : CookieJar {
      private val store = ConcurrentHashMap<String, List<Cookie>>()

      override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (cookies.isNotEmpty()) {
          val now = System.currentTimeMillis()
          val merged =
            (store[url.host].orEmpty().filter { it.expiresAt > now && cookies.none { n -> n.name == it.name } } +
              cookies.filter { it.expiresAt > now })
          store[url.host] = merged
        }
      }

      override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val now = System.currentTimeMillis()
        return store[url.host].orEmpty().filter { it.expiresAt > now && it.matches(url) }
      }
    }

  private val softwareVideoPreferredUrls = ConcurrentHashMap.newKeySet<String>()
  private val rateLimitedHosts = ConcurrentHashMap.newKeySet<String>()
  @Volatile private var lastClosedHost: String? = null
  @Volatile private var lastClosedAtMs: Long = 0L

  fun markHostRateLimited(host: String?) {
    val clean = host?.trim()?.lowercase().orEmpty()
    if (clean.isNotEmpty()) {
      rateLimitedHosts.add(clean)
    }
  }

  fun isHostRateLimited(host: String?): Boolean {
    val clean = host?.trim()?.lowercase().orEmpty()
    return clean.isNotEmpty() && rateLimitedHosts.contains(clean)
  }

  fun prefersSoftwareVideo(url: String?): Boolean {
    val key = url?.trim().orEmpty()
    return key.isNotEmpty() && softwareVideoPreferredUrls.contains(key)
  }

  fun markSoftwareVideoPreferred(url: String?) {
    val key = url?.trim().orEmpty()
    if (key.isNotEmpty()) {
      softwareVideoPreferredUrls.add(key)
    }
  }

  fun clearSoftwareVideoPreferred(url: String?) {
    val key = url?.trim().orEmpty()
    if (key.isNotEmpty()) {
      softwareVideoPreferredUrls.remove(key)
    }
  }

  fun recordStreamClosed(url: String?) {
    val host = runCatching { Uri.parse(url.orEmpty()).host?.lowercase() }.getOrNull()
    if (!host.isNullOrBlank()) {
      lastClosedHost = host
      lastClosedAtMs = System.currentTimeMillis()
    }
  }

  fun remainingHostCooldownMs(url: String?, minGapMs: Long = 1_400L): Long {
    val host = runCatching { Uri.parse(url.orEmpty()).host?.lowercase() }.getOrNull() ?: return 0L
    if (host.isBlank() || host != lastClosedHost) return 0L
    val elapsed = System.currentTimeMillis() - lastClosedAtMs
    return (minGapMs - elapsed).coerceAtLeast(0L)
  }

  fun sanitizeRedirectLocation(rawLocation: String): String {
    val trimmed = rawLocation.trim()
    val withoutPipeMeta = trimmed.substringBefore('|').trim()
    return withoutPipeMeta.replace(" ", "%20")
  }

  private val redirectLocationSanitizer = Interceptor { chain ->
    val response = chain.proceed(chain.request())
    val rawLocation = response.header("Location")
    if (response.isRedirect && !rawLocation.isNullOrBlank()) {
      val cleanLocation = sanitizeRedirectLocation(rawLocation)
      if (cleanLocation.isNotEmpty() && cleanLocation != rawLocation) {
        return@Interceptor response.newBuilder()
          .header("Location", cleanLocation)
          .build()
      }
    }
    response
  }

  private val streamHttpClient: OkHttpClient by lazy {
    val dispatcher =
      Dispatcher().apply {
        maxRequests = 24
        maxRequestsPerHost = 10
      }
    OkHttpClient.Builder()
      .dispatcher(dispatcher)
      .cookieJar(sessionCookieJar)
      .addNetworkInterceptor(redirectLocationSanitizer)
      // Many IPTV/HLS edge servers reset TCP connections on HTTP/2 ALPN.
      .protocols(listOf(Protocol.HTTP_1_1))
      .retryOnConnectionFailure(true)
      .followRedirects(true)
      .followSslRedirects(true)
      .connectTimeout(5, TimeUnit.SECONDS)
      .readTimeout(10, TimeUnit.SECONDS)
      .writeTimeout(6, TimeUnit.SECONDS)
      // Short keep-alive pool avoids lingering TCP slots tripping HTTP 429 on single-connection IPTV lines.
      .connectionPool(ConnectionPool(8, 25, TimeUnit.SECONDS))
      .build()
  }

  private val vodHttpClient: OkHttpClient by lazy {
    val dispatcher =
      Dispatcher().apply {
        maxRequests = 8
        // Serialize VOD Range requests per host so single-connection IPTV movie servers don't throw HTTP 429.
        maxRequestsPerHost = 1
      }
    OkHttpClient.Builder()
      .dispatcher(dispatcher)
      .cookieJar(sessionCookieJar)
      .addNetworkInterceptor(redirectLocationSanitizer)
      // HTTP/1.1 with a tiny keep-alive pool lets MP4/MKV Range seeks reuse one socket cleanly.
      .protocols(listOf(Protocol.HTTP_1_1))
      .retryOnConnectionFailure(true)
      .followRedirects(true)
      .followSslRedirects(true)
      .connectTimeout(12, TimeUnit.SECONDS)
      .readTimeout(25, TimeUnit.SECONDS)
      .writeTimeout(10, TimeUnit.SECONDS)
      .connectionPool(ConnectionPool(2, 15, TimeUnit.SECONDS))
      .build()
  }

  fun resetHttpConnectionPool() {
    runCatching { streamHttpClient.connectionPool.evictAll() }
    runCatching { vodHttpClient.connectionPool.evictAll() }
  }

  fun cancelAllAndResetHttpConnections() {
    runCatching { streamHttpClient.dispatcher.cancelAll() }
    runCatching { vodHttpClient.dispatcher.cancelAll() }
    resetHttpConnectionPool()
  }

  fun safeRelease(player: ExoPlayer) {
    runCatching { player.stop() }
    runCatching { player.clearVideoSurface() }
    runCatching { player.release() }
  }

  @OptIn(UnstableApi::class)
  private fun createStereoDownmixProcessor(): ChannelMixingAudioProcessor =
    ChannelMixingAudioProcessor().apply {
      // Mono -> Stereo (duplicate equally to L/R so mono broadcasts play in both speakers)
      putChannelMixingMatrix(ChannelMixingMatrix(1, 2, floatArrayOf(1f, 1f)))
      // Stereo passthrough (identity)
      putChannelMixingMatrix(ChannelMixingMatrix(2, 2, floatArrayOf(1f, 0f, 0f, 1f)))
      // 3.0 (L, R, C) -> Stereo
      putChannelMixingMatrix(
        ChannelMixingMatrix(
          3,
          2,
          floatArrayOf(
            0.7071f, 0f,
            0f, 0.7071f,
            0.5f, 0.5f,
          ),
        )
      )
      // 4.0 (L, R, Ls, Rs) -> Stereo
      putChannelMixingMatrix(
        ChannelMixingMatrix(
          4,
          2,
          floatArrayOf(
            0.58f, 0f,
            0f, 0.58f,
            0.42f, 0f,
            0f, 0.42f,
          ),
        )
      )
      // 5.0 (L, R, C, Ls, Rs) -> Stereo
      putChannelMixingMatrix(
        ChannelMixingMatrix(
          5,
          2,
          floatArrayOf(
            0.48f, 0f,
            0f, 0.48f,
            0.34f, 0.34f,
            0.34f, 0f,
            0f, 0.34f,
          ),
        )
      )
      // 5.1 (L, R, C, LFE, Ls, Rs) -> Stereo (drop harsh LFE overload, keep crisp dialogue & ambience)
      putChannelMixingMatrix(
        ChannelMixingMatrix(
          6,
          2,
          floatArrayOf(
            0.44f, 0f,
            0f, 0.44f,
            0.31f, 0.31f,
            0.12f, 0.12f,
            0.31f, 0f,
            0f, 0.31f,
          ),
        )
      )
      // 6.1 (L, R, C, LFE, Cs, Ls, Rs) -> Stereo
      putChannelMixingMatrix(
        ChannelMixingMatrix(
          7,
          2,
          floatArrayOf(
            0.40f, 0f,
            0f, 0.40f,
            0.28f, 0.28f,
            0.10f, 0.10f,
            0.20f, 0.20f,
            0.28f, 0f,
            0f, 0.28f,
          ),
        )
      )
      // 7.1 (L, R, C, LFE, Ls, Rs, Lrs, Rrs) -> Stereo
      putChannelMixingMatrix(
        ChannelMixingMatrix(
          8,
          2,
          floatArrayOf(
            0.38f, 0f,
            0f, 0.38f,
            0.27f, 0.27f,
            0.09f, 0.09f,
            0.27f, 0f,
            0f, 0.27f,
            0.22f, 0f,
            0f, 0.22f,
          ),
        )
      )
    }

  @OptIn(UnstableApi::class)
  private fun buildUniversalStereoAudioSink(context: Context): AudioSink =
    DefaultAudioSink.Builder(context)
      // Force decoded PCM only (no AC-3 / E-AC-3 / DTS raw bitstream passthrough silence).
      .setAudioCapabilities(AudioCapabilities.DEFAULT_AUDIO_CAPABILITIES)
      // Force ENCODING_PCM_16BIT so FfmpegAudioRenderer does NOT emit 32-bit float PCM.
      .setEnableFloatOutput(false)
      .setEnableAudioTrackPlaybackParams(false)
      .setAudioProcessors(arrayOf(createStereoDownmixProcessor()))
      .build()

  @OptIn(UnstableApi::class)
  fun buildStreamingExoPlayer(
    context: Context,
    preferSoftwareAudio: Boolean = true,
    preferSoftwareVideo: Boolean = false,
    isVod: Boolean = false,
  ): ExoPlayer {
    val appCtx = context.applicationContext
    val isLowRamOrTv = TvDeviceUtils.isTvDevice(appCtx) || TvDeviceUtils.isLowRamDevice(appCtx)
    val bufferProfile = resolveBufferProfile(isVod = isVod, isLowRamOrTv = isLowRamOrTv)
    val loadControl =
      DefaultLoadControl.Builder()
        .setBufferDurationsMs(
          /* minBufferMs = */ bufferProfile.minBufferMs,
          /* maxBufferMs = */ bufferProfile.maxBufferMs,
          /* bufferForPlaybackMs = */ bufferProfile.bufferForPlaybackMs,
          /* bufferForPlaybackAfterRebufferMs = */ bufferProfile.bufferForPlaybackAfterRebufferMs,
        )
        .setBackBuffer(
          /* backBufferDurationMs = */ bufferProfile.backBufferMs,
          /* retainBackBufferFromKeyframe = */ isVod,
        )
        .setPrioritizeTimeOverSizeThresholds(true)
        .build()

    val trackSelector =
      DefaultTrackSelector(appCtx).apply {
        parameters =
          buildUponParameters()
            .setForceHighestSupportedBitrate(true)
            .setMaxVideoSize(1920, 1080)
            .setExceedVideoConstraintsIfNecessary(true)
            .setExceedRendererCapabilitiesIfNecessary(true)
            .setExceedAudioConstraintsIfNecessary(true)
            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, false)
            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
            .build()
      }

    // Use NextRenderersFactory with universal 16-bit stereo PCM AudioSink.
    // Default (preferSoftwareAudio=true) puts FFmpeg audio decoder ahead of MediaCodec so
    // MP2, AC-3, E-AC-3, DTS, MP3, and quirky LATM/ADTS AAC broadcasts all output clear stereo sound.
    // When preferSoftwareVideo=true, FfmpegVideoRenderer is placed ahead of MediaCodec so HEVC/H.265
    // streams (e.g. beIN Sports Main@L5.1 yuvj420p) render full video on devices with broken HW HEVC.
    val audioExtensionMode =
      if (preferSoftwareAudio) {
        DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
      } else {
        DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON
      }
    val videoExtensionMode =
      if (preferSoftwareVideo) {
        DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
      } else {
        DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON
      }

    val renderersFactory: RenderersFactory =
      try {
        object : NextRenderersFactory(appCtx) {
          override fun buildAudioSink(
            context: Context,
            enableFloatOutput: Boolean,
            enableAudioTrackPlaybackParams: Boolean,
          ): AudioSink = buildUniversalStereoAudioSink(context)

          override fun buildVideoRenderers(
            context: Context,
            extensionRendererMode: Int,
            mediaCodecSelector: MediaCodecSelector,
            enableDecoderFallback: Boolean,
            eventHandler: Handler,
            eventListener: VideoRendererEventListener,
            allowedVideoJoiningTimeMs: Long,
            out: ArrayList<Renderer>,
          ) {
            super.buildVideoRenderers(
              context,
              videoExtensionMode,
              mediaCodecSelector,
              enableDecoderFallback,
              eventHandler,
              eventListener,
              allowedVideoJoiningTimeMs,
              out,
            )
          }

          override fun buildAudioRenderers(
            context: Context,
            extensionRendererMode: Int,
            mediaCodecSelector: MediaCodecSelector,
            enableDecoderFallback: Boolean,
            audioSink: AudioSink,
            eventHandler: Handler,
            eventListener: AudioRendererEventListener,
            out: ArrayList<Renderer>,
          ) {
            super.buildAudioRenderers(
              context,
              audioExtensionMode,
              mediaCodecSelector,
              enableDecoderFallback,
              audioSink,
              eventHandler,
              eventListener,
              out,
            )
          }
        }.apply {
          setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON)
          setEnableAudioTrackPlaybackParams(false)
          setEnableDecoderFallback(true)
        }
      } catch (_: Throwable) {
        object : DefaultRenderersFactory(appCtx) {
          override fun buildAudioSink(
            context: Context,
            enableFloatOutput: Boolean,
            enableAudioTrackPlaybackParams: Boolean,
          ): AudioSink = buildUniversalStereoAudioSink(context)
        }.apply {
          setEnableAudioTrackPlaybackParams(false)
          setEnableDecoderFallback(true)
        }
      }

    // Do NOT enable FLAG_ALLOW_NON_IDR_KEYFRAMES: on live sports MPEG-TS/HLS (e.g. beIN Sports),
    // decoding P/B frames from non-IDR recovery slices leaves uninitialized YUV chroma planes
    // which renders as green screen washout and horizontal tearing until the next full IDR frame.
    val tsExtractorFlags =
      DefaultTsPayloadReaderFactory.FLAG_ENABLE_HDMV_DTS_AUDIO_STREAMS or
        DefaultTsPayloadReaderFactory.FLAG_DETECT_ACCESS_UNITS

    // Tune TsExtractor so Xtream Codes / Stalker raw .ts & extension=ts live streams
    // (including 302 redirects without .ts extension) decode video + audio reliably.
    val extractorsFactory =
      DefaultExtractorsFactory()
        .setConstantBitrateSeekingEnabled(false)
        .setTsExtractorMode(TsExtractor.MODE_MULTI_PMT)
        .setTsExtractorFlags(tsExtractorFlags)
        .setTsExtractorTimestampSearchBytes(TsExtractor.DEFAULT_TIMESTAMP_SEARCH_BYTES * 2)

    val activeOkHttpClient = if (isVod) vodHttpClient else streamHttpClient
    val okHttpDataSourceFactory =
      OkHttpDataSource.Factory(activeOkHttpClient)
        // Xtream/IPTV movie servers expect VLC UA; using it first avoids a 403 -> duplicate fallback socket.
        .setUserAgent(if (isVod) IPTV_TS_USER_AGENT else STREAM_USER_AGENT)
        .setDefaultRequestProperties(
          mapOf(
            "Accept" to "*/*",
          )
        )

    // Fallback native HttpURLConnection uses VLC User-Agent for IPTV servers that reject browsers on .ts/.mp4 streams.
    val nativeHttpDataSourceFactory =
      DefaultHttpDataSource.Factory()
        .setUserAgent(IPTV_TS_USER_AGENT)
        .setAllowCrossProtocolRedirects(true)
        .setKeepPostFor302Redirects(true)
        .setConnectTimeoutMs(if (isVod) 12_000 else 8_000)
        .setReadTimeoutMs(if (isVod) 25_000 else 15_000)
        .setDefaultRequestProperties(
          mapOf(
            "Accept" to "*/*",
          )
        )

    // Browser-like native fallback with same-origin Referer/Origin for movie CDNs that enforce hotlink checks.
    val browserNativeFactory =
      DefaultHttpDataSource.Factory()
        .setUserAgent(STREAM_USER_AGENT)
        .setAllowCrossProtocolRedirects(true)
        .setKeepPostFor302Redirects(true)
        .setConnectTimeoutMs(if (isVod) 12_000 else 8_000)
        .setReadTimeoutMs(if (isVod) 25_000 else 15_000)
        .setDefaultRequestProperties(
          mapOf(
            "Accept" to "*/*",
          )
        )

    val resilientHttpFactory =
      DataSource.Factory {
        ResilientStreamDataSource(
          primaryFactory = okHttpDataSourceFactory,
          fallbackFactory = nativeHttpDataSourceFactory,
          refererFallbackFactory = browserNativeFactory,
          evictOnClose = false,
          isVod = isVod,
          onConnectionReset = ::resetHttpConnectionPool,
        )
      }

    val dataSourceFactory = DefaultDataSource.Factory(appCtx, resilientHttpFactory)

    val loadErrorPolicy =
      object : DefaultLoadErrorHandlingPolicy(if (isVod) 2 else 3) {
        override fun getRetryDelayMsFor(loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo): Long {
          val httpError =
            generateSequence<Throwable>(loadErrorInfo.exception) { it.cause }
              .filterIsInstance<HttpDataSource.InvalidResponseCodeException>()
              .firstOrNull()

          if (httpError != null) {
            when (httpError.responseCode) {
              429 -> {
                resetHttpConnectionPool()
                if (loadErrorInfo.errorCount > 1) return C.TIME_UNSET
                val retryAfterSec =
                  httpError.headerFields["Retry-After"]
                    ?.firstOrNull()
                    ?.trim()
                    ?.toLongOrNull()
                    ?: httpError.headerFields["retry-after"]
                      ?.firstOrNull()
                      ?.trim()
                      ?.toLongOrNull()
                // Single-connection IPTV servers often take 3-5s to reap a closed TCP slot.
                return ((retryAfterSec ?: 4L) * 1000L).coerceIn(3_500L, 6_000L)
              }
              404, 410 -> return C.TIME_UNSET
            }
          }

          val isResetOrSocket =
            generateSequence<Throwable>(loadErrorInfo.exception) { it.cause }
              .any {
                it is SocketException ||
                  it is EOFException ||
                  it is InterruptedIOException ||
                  it is SSLException
              }
          if (isResetOrSocket) {
            resetHttpConnectionPool()
            return (loadErrorInfo.errorCount * 350L).coerceAtMost(1_000L)
          }
          return super.getRetryDelayMsFor(loadErrorInfo)
        }
      }

    // DefaultMediaSourceFactory ignores extractorsFactory for HLS (.m3u8) streams,
    // so route HLS directly through HlsMediaSource.Factory with tuned TS audio flags
    // and chunkless preparation disabled (always inspect actual PMT audio PIDs).
    val hlsMediaSourceFactory =
      HlsMediaSource.Factory(dataSourceFactory)
        .setExtractorFactory(
          DefaultHlsExtractorFactory(tsExtractorFlags, /* exposeCea608WhenMissingDeclarations = */ true)
        )
        .setAllowChunklessPreparation(true)
        .setLoadErrorHandlingPolicy(loadErrorPolicy)

    val defaultMediaSourceFactory =
      DefaultMediaSourceFactory(dataSourceFactory, extractorsFactory)
        .setLoadErrorHandlingPolicy(loadErrorPolicy)

    val routingMediaSourceFactory =
      object : MediaSource.Factory {
        override fun setDrmSessionManagerProvider(
          drmSessionManagerProvider: DrmSessionManagerProvider
        ): MediaSource.Factory {
          hlsMediaSourceFactory.setDrmSessionManagerProvider(drmSessionManagerProvider)
          defaultMediaSourceFactory.setDrmSessionManagerProvider(drmSessionManagerProvider)
          return this
        }

        override fun setLoadErrorHandlingPolicy(
          loadErrorHandlingPolicy: LoadErrorHandlingPolicy
        ): MediaSource.Factory {
          hlsMediaSourceFactory.setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)
          defaultMediaSourceFactory.setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)
          return this
        }

        override fun getSupportedTypes(): IntArray = defaultMediaSourceFactory.supportedTypes

        override fun createMediaSource(mediaItem: MediaItem): MediaSource {
          val mime = mediaItem.localConfiguration?.mimeType
          val uriStr = mediaItem.localConfiguration?.uri?.toString()?.lowercase().orEmpty()
          val path = uriStr.substringBefore('?').substringBefore('#')
          val isHls =
            mime == MimeTypes.APPLICATION_M3U8 ||
              path.endsWith(".m3u8") ||
              uriStr.contains("extension=m3u8") ||
              uriStr.contains("output=m3u8")
          return if (isHls) {
            hlsMediaSourceFactory.createMediaSource(mediaItem)
          } else {
            defaultMediaSourceFactory.createMediaSource(mediaItem)
          }
        }
      }

    val audioAttrs =
      AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
        .build()

    return ExoPlayer.Builder(appCtx, renderersFactory)
      .setMediaSourceFactory(routingMediaSourceFactory)
      .setLoadControl(loadControl)
      .setTrackSelector(trackSelector)
      .setAudioAttributes(audioAttrs, true)
      .setHandleAudioBecomingNoisy(true)
      .setSeekBackIncrementMs(10_000)
      .setSeekForwardIncrementMs(10_000)
      .build()
      .apply {
        playWhenReady = true
        volume = 1f
      }
  }

  @OptIn(UnstableApi::class)
  private class ResilientStreamDataSource(
    private val primaryFactory: HttpDataSource.Factory,
    private val fallbackFactory: HttpDataSource.Factory,
    private val refererFallbackFactory: HttpDataSource.Factory,
    private val evictOnClose: Boolean,
    private val isVod: Boolean,
    private val onConnectionReset: () -> Unit,
  ) : DataSource {
    private val transferListeners = mutableListOf<TransferListener>()
    private var activeSource: DataSource? = null
    private var activeHost: String? = null
    private var reachedEof = false

    override fun addTransferListener(transferListener: TransferListener) {
      transferListeners += transferListener
      activeSource?.addTransferListener(transferListener)
    }

    override fun open(dataSpec: DataSpec): Long {
      val host = dataSpec.uri.host?.lowercase()
      activeHost = host
      reachedEof = false
      // If this movie host already returned 429, pace unfinished Range reconnects so single-line
      // IPTV servers finish reaping the prior TCP slot before the next moov/seek Range arrives.
      if (isVod && isHostRateLimited(host)) {
        val gapMs = remainingHostCooldownMs(dataSpec.uri.toString(), minGapMs = 1_200L)
        if (gapMs > 0L) {
          try {
            Thread.sleep(gapMs)
          } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            throw InterruptedIOException("Interrupted while pacing VOD connection")
          }
        }
      }
      val effectiveSpec =
        if (!isVod && isMpegTsStreamUrl(dataSpec.uri.toString()) && !dataSpec.httpRequestHeaders.containsKey("Connection")) {
          val headers = HashMap(dataSpec.httpRequestHeaders).apply { put("Connection", "close") }
          dataSpec.buildUpon().setHttpRequestHeaders(headers).build()
        } else {
          dataSpec
        }
      val primary = createWithListeners(primaryFactory)
      try {
        activeSource = primary
        return primary.open(effectiveSpec)
      } catch (primaryError: IOException) {
        runCatching { primary.close() }
        activeSource = null
        if (isExactHttp429(primaryError)) {
          markHostRateLimited(host)
          onConnectionReset()
          if (isVod) {
            try {
              Thread.sleep(2_600L)
            } catch (_: InterruptedException) {
              Thread.currentThread().interrupt()
              throw primaryError
            }
            val retryPrimary = createWithListeners(primaryFactory)
            try {
              activeSource = retryPrimary
              return retryPrimary.open(effectiveSpec)
            } catch (retryError: IOException) {
              runCatching { retryPrimary.close() }
              activeSource = null
              if (isExactHttp429(retryError)) {
                onConnectionReset()
              }
              throw retryError
            }
          }
          throw primaryError
        }
        if (hasRateLimitError(primaryError)) {
          throw primaryError
        }
        if (!isRecoverableTransportError(primaryError)) {
          throw primaryError
        }
        onConnectionReset()

        // Fallback 1: Native HttpURLConnection with VLC User-Agent (handles IPTV/Xtream & OkHttp socket resets).
        val fallback = createWithListeners(fallbackFactory)
        try {
          activeSource = fallback
          return fallback.open(dataSpec)
        } catch (fallbackError: IOException) {
          runCatching { fallback.close() }
          activeSource = null
          if (!isRecoverableTransportError(fallbackError)) {
            throw fallbackError
          }

          // Fallback 2: Browser UA + same-origin Referer/Origin for movie CDNs enforcing hotlink checks.
          val scheme = dataSpec.uri.scheme
          val host = dataSpec.uri.host
          if (!scheme.isNullOrBlank() && !host.isNullOrBlank()) {
            val origin = "$scheme://$host"
            val refererHeaders =
              HashMap(dataSpec.httpRequestHeaders).apply {
                put("Referer", "$origin/")
                put("Origin", origin)
              }
            val refererSpec = dataSpec.buildUpon().setHttpRequestHeaders(refererHeaders).build()
            val refererSource = createWithListeners(refererFallbackFactory)
            try {
              activeSource = refererSource
              return refererSource.open(refererSpec)
            } catch (refererError: IOException) {
              runCatching { refererSource.close() }
              activeSource = null
              if (!isRecoverableTransportError(refererError)) {
                throw refererError
              }
            }
          }

          // Fallback 3: If cleartext http:// was reset by a proxy/server, try https:// once.
          if (dataSpec.uri.scheme.equals("http", ignoreCase = true)) {
            val httpsUri = dataSpec.uri.buildUpon().scheme("https").build()
            val httpsSpec = dataSpec.buildUpon().setUri(httpsUri).build()
            val httpsFallback = createWithListeners(fallbackFactory)
            try {
              activeSource = httpsFallback
              return httpsFallback.open(httpsSpec)
            } catch (_: IOException) {
              runCatching { httpsFallback.close() }
              activeSource = null
              throw fallbackError
            }
          }
          throw fallbackError
        }
      }
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
      val source = activeSource ?: throw IOException("Stream source is not open")
      val read = source.read(buffer, offset, length)
      if (read == C.RESULT_END_OF_INPUT) {
        reachedEof = true
      }
      return read
    }

    override fun getUri(): Uri? = activeSource?.uri

    override fun getResponseHeaders(): Map<String, List<String>> =
      activeSource?.responseHeaders ?: emptyMap()

    override fun close() {
      val source = activeSource
      val host = activeHost
      val wasAborted = source != null && !reachedEof
      activeSource = null
      try {
        source?.close()
      } finally {
        if (isVod && wasAborted && !host.isNullOrBlank()) {
          lastClosedHost = host
          lastClosedAtMs = System.currentTimeMillis()
        }
        if (evictOnClose) {
          onConnectionReset()
        }
      }
    }

    private fun createWithListeners(factory: HttpDataSource.Factory): DataSource =
      factory.createDataSource().apply {
        transferListeners.forEach { addTransferListener(it) }
      }

    private fun isExactHttp429(error: Throwable): Boolean =
      generateSequence<Throwable>(error) { it.cause }
        .any { ex -> ex is HttpDataSource.InvalidResponseCodeException && ex.responseCode == 429 }

    private fun hasRateLimitError(error: Throwable): Boolean =
      generateSequence<Throwable>(error) { it.cause }
        .any { ex -> ex is HttpDataSource.InvalidResponseCodeException && ex.responseCode in listOf(404, 410, 429) }

    private fun isRecoverableTransportError(error: Throwable): Boolean {
      // Never hammer 429 (line capacity / rate limit) or 404/410 with extra 0ms fallbacks,
      // even when wrapped inside another HttpDataSourceException or SocketException chain.
      if (hasRateLimitError(error)) return false
      return generateSequence<Throwable>(error) { it.cause }
        .any { ex ->
          when (ex) {
            is SocketException,
            is EOFException,
            is InterruptedIOException,
            is SSLException -> true
            is HttpDataSource.InvalidResponseCodeException -> {
              // Retry immediately only on UA blocks, hotlink 401/403/406/456, or 502/503/504 gateway blips.
              ex.responseCode in listOf(401, 403, 406, 456, 502, 503, 504)
            }
            is HttpDataSource.HttpDataSourceException -> true
            else -> false
          }
        }
    }
  }

  fun applyVideoQualityTier(player: ExoPlayer, tier: StreamQualityTier) {
    player.trackSelectionParameters =
      player.trackSelectionParameters
        .buildUpon()
        .setMaxVideoSize(tier.maxWidth, tier.maxHeight)
        .setMaxVideoBitrate(tier.maxBitrate)
        .setForceHighestSupportedBitrate(tier.forceHighestBitrate)
        .build()
  }

  fun extractVideoTrackInfos(tracks: Tracks): List<StreamVideoTrackInfo> {
    val result = mutableListOf<StreamVideoTrackInfo>()
    for (group in tracks.groups) {
      if (group.type != C.TRACK_TYPE_VIDEO) continue
      for (i in 0 until group.length) {
        if (!group.isTrackSupported(i)) continue
        val format = group.getTrackFormat(i)
        if (format.height <= 0) continue
        result +=
          StreamVideoTrackInfo(
            width = format.width,
            height = format.height,
            bitrateBps = format.bitrate,
            isSelected = group.isTrackSelected(i),
          )
      }
    }
    return result
      .distinctBy { "${it.height}_${it.bitrateBps}" }
      .sortedWith(compareByDescending<StreamVideoTrackInfo> { it.height }.thenByDescending { it.bitrateBps })
  }

  private fun shortAudioCodecLabel(mimeType: String?): String? =
    when (mimeType) {
      MimeTypes.AUDIO_AAC -> "AAC"
      MimeTypes.AUDIO_MPEG -> "MP3"
      MimeTypes.AUDIO_MPEG_L1 -> "MP1"
      MimeTypes.AUDIO_MPEG_L2 -> "MP2"
      MimeTypes.AUDIO_AC3 -> "AC3"
      MimeTypes.AUDIO_E_AC3 -> "EAC3"
      MimeTypes.AUDIO_E_AC3_JOC -> "EAC3+"
      MimeTypes.AUDIO_DTS, MimeTypes.AUDIO_DTS_HD, MimeTypes.AUDIO_DTS_EXPRESS -> "DTS"
      MimeTypes.AUDIO_TRUEHD -> "TrueHD"
      MimeTypes.AUDIO_OPUS -> "Opus"
      MimeTypes.AUDIO_VORBIS -> "Vorbis"
      MimeTypes.AUDIO_FLAC -> "FLAC"
      else -> null
    }

  private fun audioCodecPriority(mimeType: String?): Int =
    when (mimeType) {
      MimeTypes.AUDIO_AAC -> 0
      MimeTypes.AUDIO_MPEG -> 1
      MimeTypes.AUDIO_MPEG_L2 -> 2
      MimeTypes.AUDIO_AC3 -> 3
      MimeTypes.AUDIO_E_AC3, MimeTypes.AUDIO_E_AC3_JOC -> 4
      MimeTypes.AUDIO_OPUS -> 5
      MimeTypes.AUDIO_VORBIS -> 6
      MimeTypes.AUDIO_DTS, MimeTypes.AUDIO_DTS_HD -> 7
      else -> 10
    }

  fun extractAudioTrackInfos(tracks: Tracks): List<StreamAudioTrackInfo> {
    val result = mutableListOf<StreamAudioTrackInfo>()
    var counter = 1
    for ((groupIdx, group) in tracks.groups.withIndex()) {
      if (group.type != C.TRACK_TYPE_AUDIO) continue
      for (i in 0 until group.length) {
        if (!group.isTrackSupported(i)) continue
        val format = group.getTrackFormat(i)
        val lang = format.language?.takeIf { it.isNotBlank() && it != "und" }
        val customLabel = format.label?.takeIf { it.isNotBlank() }
        val codecTag = shortAudioCodecLabel(format.sampleMimeType)
        val chTag =
          when (format.channelCount) {
            1 -> "1.0"
            2 -> "2.0"
            6 -> "5.1"
            8 -> "7.1"
            else -> if (format.channelCount > 0) "${format.channelCount}ch" else null
          }
        val base =
          when {
            customLabel != null && lang != null -> "$customLabel (${lang.uppercase()})"
            customLabel != null -> customLabel
            lang != null -> "Audio $counter (${lang.uppercase()})"
            else -> "Audio Track $counter"
          }
        val meta = listOfNotNull(codecTag, chTag).joinToString(" • ")
        val display = if (meta.isNotEmpty()) "$base • $meta" else base
        result +=
          StreamAudioTrackInfo(
            id = "${groupIdx}_$i",
            label = display,
            languageCode = lang,
            trackGroup = group.mediaTrackGroup,
            trackIndex = i,
            isSelected = group.isTrackSelected(i),
          )
        counter++
      }
    }
    return result
  }

  /**
   * Ensures a decodable audio track is actively selected when a live stream exposes at least one
   * supported audio track (e.g. after switching channels, missing preferred language, or when an
   * unsupported track was picked first).
   */
  fun ensurePlayableAudioTrackSelected(player: ExoPlayer, tracks: Tracks) {
    val audioGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
    if (audioGroups.isEmpty()) return
    val hasSupportedSelectedAudio =
      audioGroups.any { group ->
        (0 until group.length).any { idx ->
          group.isTrackSelected(idx) && group.isTrackSupported(idx)
        }
      }
    if (hasSupportedSelectedAudio) return

    val bestCandidate =
      audioGroups
        .flatMap { group ->
          (0 until group.length)
            .filter { group.isTrackSupported(it) }
            .map { idx -> Triple(group, idx, group.getTrackFormat(idx)) }
        }
        .minByOrNull { (_, _, format) ->
          val codecRank = audioCodecPriority(format.sampleMimeType)
          val stereoBonus = if (format.channelCount in 1..2) 0 else 1
          codecRank * 2 + stereoBonus
        }

    if (bestCandidate != null) {
      val (group, idx, _) = bestCandidate
      runCatching {
        player.trackSelectionParameters =
          player.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, idx))
            .build()
      }
    }
  }

  fun selectAudioTrack(player: ExoPlayer, track: StreamAudioTrackInfo) {
    player.trackSelectionParameters =
      player.trackSelectionParameters
        .buildUpon()
        .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
        .setOverrideForType(TrackSelectionOverride(track.trackGroup, track.trackIndex))
        .build()
  }

  fun resetAudioTrackSelection(player: ExoPlayer) {
    player.trackSelectionParameters =
      player.trackSelectionParameters
        .buildUpon()
        .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
        .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
        .build()
  }

  fun extractSubtitleTrackInfos(tracks: Tracks): List<StreamSubtitleTrackInfo> {
    val result = mutableListOf<StreamSubtitleTrackInfo>()
    var counter = 1
    tracks.groups.forEachIndexed { groupIdx, group ->
      if (group.type != C.TRACK_TYPE_TEXT) return@forEachIndexed
      for (i in 0 until group.length) {
        val format = group.getTrackFormat(i)
        val lang = format.language?.takeIf { it.isNotBlank() && it != "und" }
        val rawLabel = format.label?.takeIf { it.isNotBlank() }
        val display =
          when {
            rawLabel != null && lang != null -> "$rawLabel ($lang)"
            rawLabel != null -> rawLabel
            lang != null -> {
              val loc = Locale.forLanguageTag(lang)
              loc.getDisplayLanguage(Locale.ENGLISH).takeIf { it.isNotBlank() } ?: lang.uppercase()
            }
            else -> "Subtitle $counter"
          }
        result +=
          StreamSubtitleTrackInfo(
            id = "sub_${groupIdx}_$i",
            label = display,
            languageCode = lang,
            trackGroup = group.mediaTrackGroup,
            trackIndex = i,
            isSelected = group.isTrackSelected(i),
          )
        counter++
      }
    }
    return result
  }

  fun selectSubtitleTrack(player: ExoPlayer, track: StreamSubtitleTrackInfo) {
    player.trackSelectionParameters =
      player.trackSelectionParameters
        .buildUpon()
        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
        .setOverrideForType(TrackSelectionOverride(track.trackGroup, track.trackIndex))
        .build()
  }

  fun disableSubtitleTracks(player: ExoPlayer) {
    player.trackSelectionParameters =
      player.trackSelectionParameters
        .buildUpon()
        .clearOverridesOfType(C.TRACK_TYPE_TEXT)
        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
        .build()
  }

  fun resetSubtitleTrackSelection(player: ExoPlayer) {
    player.trackSelectionParameters =
      player.trackSelectionParameters
        .buildUpon()
        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
        .clearOverridesOfType(C.TRACK_TYPE_TEXT)
        .build()
  }

  fun applyMediaPreferences(
    player: ExoPlayer,
    preferredAudioCode: String,
    preferredSubtitleCode: String,
  ) {
    val audioOpt = MediaLanguageOption.fromCode(preferredAudioCode)
    val subOpt = MediaLanguageOption.fromCode(preferredSubtitleCode)
    val builder =
      player.trackSelectionParameters
        .buildUpon()
        .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)

    if (audioOpt.bcp47.isNullOrBlank()) {
      builder.setPreferredAudioLanguages()
    } else {
      builder.setPreferredAudioLanguage(audioOpt.bcp47)
    }

    when {
      subOpt == MediaLanguageOption.DISABLED -> {
        builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
        builder.setPreferredTextLanguages()
      }
      subOpt.bcp47.isNullOrBlank() -> {
        builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
        builder.setPreferredTextLanguages()
      }
      else -> {
        builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
        builder.setPreferredTextLanguage(subOpt.bcp47)
      }
    }

    player.trackSelectionParameters = builder.build()
  }

  @OptIn(UnstableApi::class)
  fun applySubtitleStyling(
    subtitleView: SubtitleView?,
    style: SubtitleStyleConfig,
  ) {
    if (subtitleView == null) return
    subtitleView.setApplyEmbeddedStyles(false)
    subtitleView.setApplyEmbeddedFontSizes(false)

    val textAlpha = ((style.textOpacityPercent / 100f) * 255f).toInt().coerceIn(0, 255)
    val baseColor = style.textColorHex.toInt()
    val foregroundColor =
      AndroidColor.argb(
        textAlpha,
        AndroidColor.red(baseColor),
        AndroidColor.green(baseColor),
        AndroidColor.blue(baseColor),
      )

    val bgAlpha = ((style.backgroundOpacityPercent / 100f) * 255f).toInt().coerceIn(0, 255)
    val backgroundColor = AndroidColor.argb(bgAlpha, 0, 0, 0)

    val edgeType =
      when (style.edgeType) {
        SubtitleEdgeType.NONE -> CaptionStyleCompat.EDGE_TYPE_NONE
        SubtitleEdgeType.OUTLINE -> CaptionStyleCompat.EDGE_TYPE_OUTLINE
        SubtitleEdgeType.SHADOW -> CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW
      }

    val typeface =
      when (style.fontFamily) {
        SubtitleFontFamily.DEFAULT -> Typeface.DEFAULT
        SubtitleFontFamily.SANS -> Typeface.SANS_SERIF
        SubtitleFontFamily.SERIF -> Typeface.SERIF
        SubtitleFontFamily.MONO -> Typeface.MONOSPACE
      }

    subtitleView.setStyle(
      CaptionStyleCompat(
        foregroundColor,
        backgroundColor,
        AndroidColor.TRANSPARENT,
        edgeType,
        AndroidColor.BLACK,
        typeface,
      )
    )

    val baseFraction = SubtitleView.DEFAULT_TEXT_SIZE_FRACTION
    subtitleView.setFractionalTextSize(baseFraction * (style.textSizePercent / 100f))
    val bottomFraction =
      (SubtitleView.DEFAULT_BOTTOM_PADDING_FRACTION + (style.verticalPositionPercent / 100f))
        .coerceIn(0.02f, 0.45f)
    subtitleView.setBottomPaddingFraction(bottomFraction)
  }

  private val XTREAM_RAW_LIVE_REGEX = Regex("/live/[^/]+/[^/]+/\\d+$")

  fun isMpegTsStreamUrl(url: String): Boolean {
    val lower = url.trim().lowercase()
    val path = lower.substringBefore('?').substringBefore('#')
    if (path.endsWith(".m3u8") || lower.contains("extension=m3u8") || lower.contains("output=m3u8")) {
      return false
    }
    return path.endsWith(".ts") ||
      lower.contains("extension=ts") ||
      lower.contains("output=ts") ||
      lower.contains("type=ts") ||
      lower.contains("output=mpegts") ||
      lower.contains("format=ts") ||
      XTREAM_RAW_LIVE_REGEX.containsMatchIn(path)
  }

  /**
   * Builds an alternative .m3u8 URL for Xtream Codes / Stalker .ts channels
   * (e.g. `.../12345.ts` -> `.../12345.m3u8`, `...&extension=ts` -> `...&extension=m3u8`).
   */
  fun rewriteTsToM3u8(url: String): String? {
    val trimmed = url.trim()
    val lower = trimmed.lowercase()
    val path = trimmed.substringBefore('?')
    val query = if (trimmed.contains('?')) "?" + trimmed.substringAfter('?') else ""
    return when {
      path.lowercase().endsWith(".ts") ->
        path.dropLast(3) + ".m3u8" + query
      lower.contains("extension=ts") ->
        trimmed.replace(Regex("extension=ts", RegexOption.IGNORE_CASE), "extension=m3u8")
      lower.contains("output=ts") ->
        trimmed.replace(Regex("output=ts", RegexOption.IGNORE_CASE), "output=m3u8")
      lower.contains("output=mpegts") ->
        trimmed.replace(Regex("output=mpegts", RegexOption.IGNORE_CASE), "output=m3u8")
      else -> null
    }
  }

  private val GOOGLE_DRIVE_FILE_REGEX = Regex("drive\\.google\\.com/file/d/([a-zA-Z0-9_-]+)")

  fun normalizePlayableUrl(url: String): String {
    val trimmed = sanitizeRedirectLocation(url)
    val driveMatch = GOOGLE_DRIVE_FILE_REGEX.find(trimmed)
    if (driveMatch != null) {
      val fileId = driveMatch.groupValues[1]
      return "https://drive.usercontent.google.com/download?id=$fileId&export=download&confirm=t"
    }
    return trimmed
  }

  fun buildStreamMediaItem(
    url: String,
    forceHlsMime: Boolean = false,
    forceTsMime: Boolean = false,
  ): MediaItem {
    val cleanUrl = normalizePlayableUrl(url)
    val lower = cleanUrl.lowercase()
    val path = lower.substringBefore('?').substringBefore('#')
    val isExplicitMp4OrMkv =
      path.endsWith(".mp4") || path.endsWith(".mkv") || path.endsWith(".webm") || path.endsWith(".avi") || path.endsWith(".mov")
    // Honor explicit retry overrides even if the URL path ends with .mp4/.mkv (HLS streams disguised as video files).
    val looksLikeTs =
      forceTsMime || (!forceHlsMime && !isExplicitMp4OrMkv && isMpegTsStreamUrl(cleanUrl))
    val looksLikeHls =
      forceHlsMime ||
        (!looksLikeTs && !isExplicitMp4OrMkv &&
          (path.endsWith(".m3u8") ||
            lower.contains("extension=m3u8") ||
            lower.contains("output=m3u8") ||
            lower.contains("/hls/") ||
            lower.contains("playlist") ||
            lower.contains("master")))

    val builder = MediaItem.Builder().setUri(Uri.parse(cleanUrl))
    when {
      looksLikeTs -> builder.setMimeType(MimeTypes.VIDEO_MP2T)
      looksLikeHls -> builder.setMimeType(MimeTypes.APPLICATION_M3U8)
    }
    return builder.build()
  }

  @OptIn(UnstableApi::class)
  fun isUnrecognizedFormatError(error: PlaybackException): Boolean {
    if (
      error.errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED ||
      error.errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED
    ) {
      return true
    }
    return generateSequence<Throwable>(error) { it.cause }
      .any { it is UnrecognizedInputFormatException }
  }

  fun isConnectionResetOrNetworkError(error: PlaybackException): Boolean {
    if (
      error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
      error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ||
      error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED
    ) {
      return true
    }
    return generateSequence<Throwable>(error) { it.cause }
      .any { it is SocketException }
  }

  /**
   * Returns true when a stream exposes at least one video track group (e.g. HEVC/H.265 beIN Sports)
   * yet the active renderer stack reports zero supported video tracks (causing audio-only playback).
   */
  fun hasUnplayableVideoTrack(tracks: Tracks): Boolean {
    val videoGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_VIDEO }
    if (videoGroups.isEmpty()) return false
    val hasAnySupportedVideo =
      videoGroups.any { group ->
        (0 until group.length).any { idx -> group.isTrackSupported(idx) }
      }
    return !hasAnySupportedVideo
  }

  @OptIn(UnstableApi::class)
  fun isVideoDecoderError(error: PlaybackException): Boolean {
    val isDecoderCode =
      when (error.errorCode) {
        PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
        PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED,
        PlaybackException.ERROR_CODE_DECODING_FAILED,
        PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
        PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES -> true
        else -> false
      }
    if (!isDecoderCode) return false
    val exoErr = error as? ExoPlaybackException
    if (exoErr != null) {
      val mime = exoErr.rendererFormat?.sampleMimeType.orEmpty()
      val rName = exoErr.rendererName.orEmpty()
      if (mime.startsWith("video/", ignoreCase = true)) return true
      if (rName.contains("Video", ignoreCase = true)) return true
    }
    val msg = error.message.orEmpty() + " " + (error.cause?.message.orEmpty())
    return msg.contains("hevc", ignoreCase = true) ||
      msg.contains("h265", ignoreCase = true) ||
      msg.contains("video/", ignoreCase = true) ||
      msg.contains("MediaCodecVideoRenderer", ignoreCase = true)
  }

  fun isAudioError(error: PlaybackException): Boolean {
    if (isVideoDecoderError(error)) return false
    return when (error.errorCode) {
      PlaybackException.ERROR_CODE_AUDIO_TRACK_INIT_FAILED,
      PlaybackException.ERROR_CODE_AUDIO_TRACK_WRITE_FAILED,
      PlaybackException.ERROR_CODE_AUDIO_TRACK_OFFLOAD_INIT_FAILED,
      PlaybackException.ERROR_CODE_AUDIO_TRACK_OFFLOAD_WRITE_FAILED,
      PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
      PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED,
      PlaybackException.ERROR_CODE_DECODING_FAILED,
      PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
      PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES -> true
      else -> false
    }
  }

  fun findHttpError(error: PlaybackException): HttpDataSource.InvalidResponseCodeException? =
    generateSequence<Throwable>(error) { it.cause }
      .filterIsInstance<HttpDataSource.InvalidResponseCodeException>()
      .firstOrNull()

  fun isRateLimitedError(error: PlaybackException): Boolean =
    findHttpError(error)?.responseCode == 429

  fun isNonRetryableHttpError(error: PlaybackException): Boolean {
    val code = findHttpError(error)?.responseCode ?: return false
    return code in listOf(401, 403, 404, 410, 429)
  }

  fun describePlaybackError(error: PlaybackException): String {
    val httpError = findHttpError(error)
    if (httpError != null) {
      val bodyText =
        runCatching {
          httpError.responseBody
            .decodeToString()
            .trim()
            .replace("\n", " ")
            .take(90)
        }.getOrNull()?.takeIf { it.isNotBlank() }
      return when {
        httpError.responseCode == 429 && bodyText?.contains("capacity", ignoreCase = true) == true ->
          "HTTP 429 • هێلا تە ل سەر ئامیرەکێ دی ڤەکرییە — وی بگرە و دووبارە تاقی بکە"
        httpError.responseCode == 429 ->
          "HTTP 429 • گەلەک داخوازی هاتنە کرن — چەند چرکا چاڤەڕێ بە"
        bodyText != null ->
          "HTTP ${httpError.responseCode} • $bodyText"
        else ->
          "HTTP ${httpError.responseCode} (${error.errorCodeName})"
      }
    }
    return error.errorCodeName
  }
}
