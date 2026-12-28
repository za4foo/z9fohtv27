package com.example

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.ChannelCatalog
import com.example.data.TvPreferencesRepository
import com.example.util.TvDeviceUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class Z9fohApplication : Application(), ImageLoaderFactory {

  private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private val isLowRamOrTv: Boolean by lazy {
    TvDeviceUtils.isTvDevice(this) || TvDeviceUtils.isLowRamDevice(this)
  }

  override fun onCreate() {
    super.onCreate()
    // Pre-warm heavy singletons & caches off the main thread so Activity/Compose Frame 1 opens immediately.
    appScope.launch {
      runCatching {
        TvDeviceUtils.isTvDevice(this@Z9fohApplication)
        TvDeviceUtils.isLowRamDevice(this@Z9fohApplication)
      }
      runCatching { Coil.imageLoader(this@Z9fohApplication) }
      runCatching { ChannelCatalog.defaultChannels.size }
      runCatching { TvPreferencesRepository(this@Z9fohApplication).warmUp() }
      runCatching { Firebase.auth.currentUser }
      runCatching {
        FirebaseFirestore.getInstance(getString(R.string.firestore_database_id))
      }
    }
  }

  override fun newImageLoader(): ImageLoader {
    val imageDispatcher =
      Dispatcher().apply {
        maxRequests = if (isLowRamOrTv) 32 else 64
        maxRequestsPerHost = if (isLowRamOrTv) 10 else 16
      }

    val imageHttpClient =
      OkHttpClient.Builder()
        .dispatcher(imageDispatcher)
        .connectionPool(ConnectionPool(16, 120, TimeUnit.SECONDS))
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .writeTimeout(4, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .retryOnConnectionFailure(true)
        .build()

    return ImageLoader.Builder(this)
      .okHttpClient(imageHttpClient)
      .memoryCache {
        MemoryCache.Builder(this)
          .maxSizePercent(if (isLowRamOrTv) 0.18 else 0.28)
          .build()
      }
      .diskCache {
        DiskCache.Builder()
          .directory(cacheDir.resolve("image_cache"))
          .maxSizeBytes(if (isLowRamOrTv) 80L * 1024L * 1024L else 140L * 1024L * 1024L)
          .build()
      }
      .allowHardware(true)
      .allowRgb565(true)
      .respectCacheHeaders(false)
      .crossfade(false)
      .build()
  }

  override fun onLowMemory() {
    super.onLowMemory()
    runCatching {
      coil.Coil.imageLoader(this).memoryCache?.clear()
    }
  }

  @Suppress("DEPRECATION")
  override fun onTrimMemory(level: Int) {
    super.onTrimMemory(level)
    if (level >= TRIM_MEMORY_MODERATE) {
      runCatching {
        coil.Coil.imageLoader(this).memoryCache?.trimMemory(level)
      }
    }
  }
}
