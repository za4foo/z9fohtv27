package com.example.util

import android.app.ActivityManager
import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.BatteryManager
import android.view.InputDevice
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Detects Android TV, Google TV, Fire TV, and uncertified AOSP Android TV boxes / HDMI sticks.
 */
object TvDeviceUtils {
  @Volatile private var cachedIsTv: Boolean? = null
  @Volatile private var cachedIsLowRam: Boolean? = null

  private fun hasTvBuildCharacteristic(): Boolean =
    runCatching {
      val sp = Class.forName("android.os.SystemProperties")
      val get = sp.getMethod("get", String::class.java, String::class.java)
      val chars = (get.invoke(null, "ro.build.characteristics", "") as? String).orEmpty().lowercase()
      chars.split(',').any { it.trim() == "tv" || it.trim() == "television" }
    }.getOrDefault(false)

  private fun isBatteryAbsent(context: Context): Boolean =
    runCatching {
      val statusIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
      statusIntent != null && !statusIntent.getBooleanExtra(BatteryManager.EXTRA_PRESENT, true)
    }.getOrDefault(false)

  fun isTvDevice(context: Context): Boolean {
    cachedIsTv?.let { return it }
    val appCtx = context.applicationContext ?: context
    val config = appCtx.resources.configuration
    val uiModeManager = appCtx.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    val isTvMode = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    val pm = appCtx.packageManager
    val hasLeanback =
      pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
        pm.hasSystemFeature("android.software.leanback_only")
    @Suppress("DEPRECATION")
    val hasTelevision =
      pm.hasSystemFeature(PackageManager.FEATURE_TELEVISION) ||
        pm.hasSystemFeature("android.hardware.type.television")
    val hasHdmiCec = pm.hasSystemFeature("android.hardware.hdmi.cec")
    val noTouchscreenFeature = !pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN)
    val isNoTouchConfig = config.touchscreen == Configuration.TOUCHSCREEN_NOTOUCH
    val isDpadNav = config.navigation == Configuration.NAVIGATION_DPAD

    var hasPhysicalTouchscreen = false
    var hasDpadInput = false
    runCatching {
      for (id in InputDevice.getDeviceIds()) {
        val dev = InputDevice.getDevice(id) ?: continue
        if (dev.isVirtual) continue
        val src = dev.sources
        if ((src and InputDevice.SOURCE_TOUCHSCREEN) == InputDevice.SOURCE_TOUCHSCREEN) {
          hasPhysicalTouchscreen = true
        }
        if ((src and InputDevice.SOURCE_DPAD) == InputDevice.SOURCE_DPAD) {
          hasDpadInput = true
        }
      }
    }

    val hasTelephony = pm.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)
    val hasMultitouch = pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH)
    val hasCamera = pm.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    val hasMotionSensors =
      pm.hasSystemFeature(PackageManager.FEATURE_SENSOR_ACCELEROMETER) ||
        pm.hasSystemFeature(PackageManager.FEATURE_SENSOR_GYROSCOPE) ||
        pm.hasSystemFeature(PackageManager.FEATURE_SENSOR_COMPASS)
    val isWideScreen = config.screenWidthDp >= 600 && config.screenWidthDp > config.screenHeightDp

    val isOfficialTv =
      isTvMode ||
        hasLeanback ||
        hasTelevision ||
        hasHdmiCec ||
        noTouchscreenFeature ||
        isNoTouchConfig ||
        isDpadNav ||
        hasTvBuildCharacteristic()

    val isHardwareTvBox =
      !hasPhysicalTouchscreen && (
        hasDpadInput ||
          (!hasTelephony && config.screenWidthDp >= 540) ||
          (config.screenWidthDp >= 700 && config.screenWidthDp > config.screenHeightDp)
        )

    val isAospWallBox =
      !hasTelephony &&
        isWideScreen &&
        (!hasMultitouch || isBatteryAbsent(appCtx) || (!hasCamera && !hasMotionSensors))

    return (isOfficialTv || isHardwareTvBox || isAospWallBox).also {
      cachedIsTv = it
    }
  }

  fun isLowRamDevice(context: Context): Boolean {
    cachedIsLowRam?.let { return it }
    val appCtx = context.applicationContext ?: context
    val am = appCtx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val result =
      when {
        am?.isLowRamDevice == true -> true
        (am?.memoryClass ?: 256) <= 192 -> true
        else -> isTvDevice(appCtx) && (am?.memoryClass ?: 256) <= 256
      }
    return result.also { cachedIsLowRam = it }
  }
}

@Composable
fun rememberIsTvDevice(): Boolean {
  val context = LocalContext.current
  return remember(context) { TvDeviceUtils.isTvDevice(context) }
}

@Composable
fun rememberIsLowRamOrTvDevice(): Boolean {
  val context = LocalContext.current
  return remember(context) {
    TvDeviceUtils.isTvDevice(context) || TvDeviceUtils.isLowRamDevice(context)
  }
}
