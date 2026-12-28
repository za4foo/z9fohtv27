package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import coil.annotation.ExperimentalCoilApi
import coil.imageLoader
import com.example.MainActivity
import com.example.R
import com.example.player.ExoPlayerSupport
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SettingsSystemHelper {
  private const val LIVE_EVENT_CHANNEL_ID = "z9fohtv_live_events"
  private const val LIVE_EVENT_NOTIFICATION_ID = 2701
  private const val ANNOUNCEMENTS_CHANNEL_ID = "z9fohtv_app_announcements"

  fun computeAppCacheBytes(context: Context): Long {
    val dirs = listOfNotNull(context.cacheDir, context.externalCacheDir)
    return dirs.sumOf { dirSize(it) }
  }

  private fun dirSize(file: File?): Long {
    if (file == null || !file.exists()) return 0L
    if (file.isFile) return file.length()
    val children = file.listFiles() ?: return 0L
    var total = 0L
    for (child in children) {
      total += dirSize(child)
    }
    return total
  }

  fun formatByteSize(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return if (mb >= 1.0) {
      String.format(Locale.US, "%.1f MB", mb)
    } else {
      String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
    }
  }

  @OptIn(ExperimentalCoilApi::class)
  suspend fun clearAppCache(context: Context): Long =
    withContext(Dispatchers.IO) {
      runCatching {
        context.imageLoader.memoryCache?.clear()
        context.imageLoader.diskCache?.clear()
      }
      runCatching { ExoPlayerSupport.resetHttpConnectionPool() }
      listOfNotNull(context.cacheDir, context.externalCacheDir).forEach { dir ->
        dir.listFiles()?.forEach { child ->
          runCatching { child.deleteRecursively() }
        }
      }
      computeAppCacheBytes(context)
    }

  fun isWifiConnected(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
      caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
  }

  fun copyToClipboard(context: Context, label: String, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
  }

  fun hasNotificationPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
      PackageManager.PERMISSION_GRANTED
  }

  fun showLiveEventAlert(context: Context, title: String, body: String) {
    if (!hasNotificationPermission(context)) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel =
        NotificationChannel(
          LIVE_EVENT_CHANNEL_ID,
          "Live Events & Matches",
          NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
          description = "Alerts for live matches and featured channels on z9fohTV"
        }
      manager.createNotificationChannel(channel)
    }
    val launchIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val pendingIntent =
      PendingIntent.getActivity(
        context,
        0,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val notification =
      NotificationCompat.Builder(context, LIVE_EVENT_CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(body)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .build()
    runCatching { NotificationManagerCompat.from(context).notify(LIVE_EVENT_NOTIFICATION_ID, notification) }
  }

  fun showAdminBroadcastNotification(
    context: Context,
    notificationId: String,
    title: String,
    body: String,
  ) {
    if (!hasNotificationPermission(context)) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel =
        NotificationChannel(
          ANNOUNCEMENTS_CHANNEL_ID,
          "App Announcements",
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = "Important announcements and notifications from z9fohTV admin"
        }
      manager.createNotificationChannel(channel)
    }
    val launchIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val requestCode = notificationId.hashCode() and 0x7FFFFFFF
    val pendingIntent =
      PendingIntent.getActivity(
        context,
        requestCode,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val notification =
      NotificationCompat.Builder(context, ANNOUNCEMENTS_CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title.ifBlank { "z9fohTV" })
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .build()
    val systemId = 3100 + (notificationId.hashCode() and 0x0FFF)
    runCatching { NotificationManagerCompat.from(context).notify(systemId, notification) }
  }
}
