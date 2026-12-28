package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request

enum class SpeedTestPhase {
  IDLE,
  CHECKING_PING,
  TESTING_DOWNLOAD,
  COMPLETED,
  ERROR,
}

enum class NetworkTransportType {
  WIFI,
  ETHERNET,
  CELLULAR,
  OTHER,
  OFFLINE,
}

enum class StreamQualityTier {
  UNKNOWN,
  SD_LOW,
  HD_720P,
  FHD_1080P,
  UHD_4K,
}

data class SpeedTestState(
  val phase: SpeedTestPhase = SpeedTestPhase.IDLE,
  val transport: NetworkTransportType = NetworkTransportType.OTHER,
  val currentMbps: Double = 0.0,
  val averageMbps: Double = 0.0,
  val peakMbps: Double = 0.0,
  val pingMs: Int? = null,
  val jitterMs: Int? = null,
  val bytesDownloaded: Long = 0L,
  val progress: Float = 0f,
  val qualityTier: StreamQualityTier = StreamQualityTier.UNKNOWN,
  val errorMessage: String? = null,
)

object NetworkSpeedTester {

  private const val PING_PROBE_URL = "https://speed.cloudflare.com/__down?bytes=0"
  private const val PING_FALLBACK_URL = "https://www.gstatic.com/generate_204"
  private val DOWNLOAD_ENDPOINTS =
    listOf(
      "https://speed.cloudflare.com/__down?bytes=20000000",
      "https://proof.ovh.net/files/10Mb.dat",
    )

  private val client: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(6, TimeUnit.SECONDS)
      .readTimeout(8, TimeUnit.SECONDS)
      .callTimeout(14, TimeUnit.SECONDS)
      .followRedirects(true)
      .retryOnConnectionFailure(false)
      .build()
  }

  fun detectTransport(context: Context): NetworkTransportType {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
      ?: return NetworkTransportType.OTHER
    val network = cm.activeNetwork ?: return NetworkTransportType.OFFLINE
    val caps = cm.getNetworkCapabilities(network) ?: return NetworkTransportType.OFFLINE
    val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    if (!hasInternet) return NetworkTransportType.OFFLINE
    return when {
      caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkTransportType.ETHERNET
      caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkTransportType.WIFI
      caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkTransportType.CELLULAR
      else -> NetworkTransportType.OTHER
    }
  }

  fun evaluateTier(mbps: Double): StreamQualityTier =
    when {
      mbps >= 25.0 -> StreamQualityTier.UHD_4K
      mbps >= 10.0 -> StreamQualityTier.FHD_1080P
      mbps >= 5.0 -> StreamQualityTier.HD_720P
      mbps > 0.0 -> StreamQualityTier.SD_LOW
      else -> StreamQualityTier.UNKNOWN
    }

  fun runSpeedTest(context: Context): Flow<SpeedTestState> =
    flow {
      val transport = detectTransport(context.applicationContext)
      if (transport == NetworkTransportType.OFFLINE) {
        emit(
          SpeedTestState(
            phase = SpeedTestPhase.ERROR,
            transport = transport,
            errorMessage = "NO_INTERNET",
          )
        )
        return@flow
      }

      emit(
        SpeedTestState(
          phase = SpeedTestPhase.CHECKING_PING,
          transport = transport,
          progress = 0.06f,
        )
      )

      val pingSamples = measureLatencySamples()
      currentCoroutineContext().ensureActive()

      val pingMs =
        if (pingSamples.isNotEmpty()) {
          val sorted = pingSamples.sorted()
          sorted[sorted.size / 2]
        } else {
          null
        }
      val jitterMs =
        if (pingSamples.size >= 2) {
          val diffs = pingSamples.zipWithNext { a, b -> kotlin.math.abs(a - b) }
          diffs.sum() / diffs.size
        } else {
          null
        }

      emit(
        SpeedTestState(
          phase = SpeedTestPhase.TESTING_DOWNLOAD,
          transport = transport,
          pingMs = pingMs,
          jitterMs = jitterMs,
          progress = 0.14f,
        )
      )

      var finalState: SpeedTestState? = null
      var lastException: Exception? = null

      for (endpoint in DOWNLOAD_ENDPOINTS) {
        currentCoroutineContext().ensureActive()
        try {
          val state =
            measureDownload(
              url = endpoint,
              transport = transport,
              pingMs = pingMs,
              jitterMs = jitterMs,
            ) { progressState ->
              emit(progressState)
            }
          finalState = state
          break
        } catch (ce: CancellationException) {
          throw ce
        } catch (e: Exception) {
          lastException = e
        }
      }

      if (finalState != null) {
        emit(finalState)
      } else {
        emit(
          SpeedTestState(
            phase = SpeedTestPhase.ERROR,
            transport = transport,
            pingMs = pingMs,
            jitterMs = jitterMs,
            errorMessage = lastException?.message ?: "SPEED_TEST_FAILED",
          )
        )
      }
    }.flowOn(Dispatchers.IO)

  private suspend fun measureLatencySamples(): List<Int> {
    val samples = mutableListOf<Int>()
    val urls = listOf(PING_PROBE_URL, PING_PROBE_URL, PING_PROBE_URL, PING_FALLBACK_URL)
    for ((index, url) in urls.withIndex()) {
      currentCoroutineContext().ensureActive()
      val elapsed =
        runCatching {
          val req =
            Request.Builder()
              .url(url)
              .cacheControl(CacheControl.FORCE_NETWORK)
              .header("User-Agent", "z9fohTV-SpeedTest/1.0")
              .get()
              .build()
          val startNs = SystemClock.elapsedRealtimeNanos()
          client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful && resp.code != 204) {
              throw IOException("HTTP ${resp.code}")
            }
            resp.body?.byteStream()?.use { stream ->
              val discard = ByteArray(1024)
              while (stream.read(discard) != -1) {
                // drain tiny payload
              }
            }
          }
          val endNs = SystemClock.elapsedRealtimeNanos()
          ((endNs - startNs) / 1_000_000L).toInt().coerceAtLeast(1)
        }.getOrNull()

      // Skip first cold TLS handshake if we already have or will get warmer samples
      if (elapsed != null && (index > 0 || samples.isEmpty())) {
        if (index == 0) {
          // keep warm-up only as fallback if subsequent probes fail
          samples.add(elapsed)
        } else {
          if (samples.size == 1 && index == 1) {
            samples.clear()
          }
          samples.add(elapsed)
        }
      }
    }
    return samples
  }

  private suspend fun measureDownload(
    url: String,
    transport: NetworkTransportType,
    pingMs: Int?,
    jitterMs: Int?,
    onProgress: suspend (SpeedTestState) -> Unit,
  ): SpeedTestState {
    val req =
      Request.Builder()
        .url(url)
        .cacheControl(CacheControl.FORCE_NETWORK)
        .header("User-Agent", "z9fohTV-SpeedTest/1.0")
        .header("Accept-Encoding", "identity")
        .get()
        .build()

    val maxDurationMs = 5_000L
    val emitIntervalMs = 120L

    client.newCall(req).execute().use { resp ->
      if (!resp.isSuccessful) {
        throw IOException("HTTP ${resp.code}")
      }
      val body = resp.body ?: throw IOException("Empty response body")
      val stream = body.byteStream()
      val buffer = ByteArray(32 * 1024)

      val testStartMs = SystemClock.elapsedRealtime()
      var windowStartMs = testStartMs
      var lastEmitMs = testStartMs
      var totalBytes = 0L
      var windowBytes = 0L
      var peakMbps = 0.0
      var smoothedMbps = 0.0

      stream.use { input ->
        while (true) {
          currentCoroutineContext().ensureActive()
          val read = input.read(buffer)
          if (read == -1) break
          totalBytes += read
          windowBytes += read

          val nowMs = SystemClock.elapsedRealtime()
          val totalElapsedMs = (nowMs - testStartMs).coerceAtLeast(1L)
          val windowElapsedMs = (nowMs - windowStartMs).coerceAtLeast(1L)

          if (nowMs - lastEmitMs >= emitIntervalMs) {
            val windowMbps = (windowBytes * 8.0) / (windowElapsedMs / 1000.0) / 1_000_000.0
            val avgMbps = (totalBytes * 8.0) / (totalElapsedMs / 1000.0) / 1_000_000.0
            // Ignore initial 250ms TCP slow-start ramp for peak accuracy
            if (totalElapsedMs >= 250L && windowMbps > peakMbps) {
              peakMbps = windowMbps
            }
            smoothedMbps =
              if (smoothedMbps <= 0.0) windowMbps
              else smoothedMbps * 0.45 + windowMbps * 0.55

            val downloadFraction = (totalElapsedMs.toFloat() / maxDurationMs.toFloat()).coerceIn(0f, 1f)
            val overallProgress = 0.14f + downloadFraction * 0.84f

            onProgress(
              SpeedTestState(
                phase = SpeedTestPhase.TESTING_DOWNLOAD,
                transport = transport,
                currentMbps = smoothedMbps,
                averageMbps = avgMbps,
                peakMbps = peakMbps.coerceAtLeast(avgMbps),
                pingMs = pingMs,
                jitterMs = jitterMs,
                bytesDownloaded = totalBytes,
                progress = overallProgress,
                qualityTier = evaluateTier(avgMbps),
              )
            )

            lastEmitMs = nowMs
            if (windowElapsedMs >= 450L) {
              windowStartMs = nowMs
              windowBytes = 0L
            }
          }

          if (totalElapsedMs >= maxDurationMs) {
            break
          }
        }
      }

      val finalElapsedSec = ((SystemClock.elapsedRealtime() - testStartMs).coerceAtLeast(100L)) / 1000.0
      if (totalBytes <= 0L) {
        throw IOException("Zero bytes received")
      }
      val finalAvgMbps = (totalBytes * 8.0) / finalElapsedSec / 1_000_000.0
      val finalPeak = peakMbps.coerceAtLeast(finalAvgMbps)

      return SpeedTestState(
        phase = SpeedTestPhase.COMPLETED,
        transport = transport,
        currentMbps = finalAvgMbps,
        averageMbps = finalAvgMbps,
        peakMbps = finalPeak,
        pingMs = pingMs,
        jitterMs = jitterMs,
        bytesDownloaded = totalBytes,
        progress = 1f,
        qualityTier = evaluateTier(finalAvgMbps),
      )
    }
  }
}
