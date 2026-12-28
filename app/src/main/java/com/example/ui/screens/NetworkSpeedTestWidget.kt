package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.NetworkCheck
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanSport
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.LocalIsDarkTheme
import com.example.util.NetworkSpeedTester
import com.example.util.NetworkTransportType
import com.example.util.SpeedTestPhase
import com.example.util.SpeedTestState
import com.example.util.StreamQualityTier
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@Composable
internal fun NetworkSpeedTestWidget(
  language: AppLanguage,
  cardBg: Color,
  cardBorder: Color,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val isDark = LocalIsDarkTheme.current

  fun tr(en: String, ar: String, ku: String): String =
    when (language) {
      AppLanguage.ENGLISH -> en
      AppLanguage.ARABIC -> ar
      AppLanguage.BADINI, AppLanguage.SORANI -> ku
    }

  var state by remember {
    mutableStateOf(
      SpeedTestState(
        transport = NetworkSpeedTester.detectTransport(context),
      )
    )
  }
  var activeJob by remember { mutableStateOf<Job?>(null) }
  var buttonFocused by remember { mutableStateOf(false) }

  DisposableEffect(Unit) {
    onDispose {
      activeJob?.cancel()
    }
  }

  val isRunning =
    state.phase == SpeedTestPhase.CHECKING_PING ||
      state.phase == SpeedTestPhase.TESTING_DOWNLOAD

  fun startOrStopTest() {
    if (isRunning) {
      activeJob?.cancel()
      activeJob = null
      state =
        SpeedTestState(
          phase = SpeedTestPhase.IDLE,
          transport = NetworkSpeedTester.detectTransport(context),
        )
      return
    }

    activeJob?.cancel()
    activeJob =
      scope.launch {
        NetworkSpeedTester
          .runSpeedTest(context)
          .catch { error ->
            if (error is CancellationException) throw error
            state =
              state.copy(
                phase = SpeedTestPhase.ERROR,
                errorMessage = error.localizedMessage ?: "SPEED_TEST_FAILED",
              )
          }
          .collect { emitted ->
            state = emitted
          }
      }
  }

  val displayMbps =
    when (state.phase) {
      SpeedTestPhase.TESTING_DOWNLOAD -> state.currentMbps
      SpeedTestPhase.COMPLETED -> state.averageMbps
      else -> 0.0
    }

  val tierColor =
    when (state.qualityTier) {
      StreamQualityTier.UHD_4K -> EmeraldLive
      StreamQualityTier.FHD_1080P -> CyanSport
      StreamQualityTier.HD_720P -> AmberGold
      StreamQualityTier.SD_LOW -> ElectricCrimson
      StreamQualityTier.UNKNOWN ->
        if (isRunning) CyanSport else MaterialTheme.colorScheme.onSurfaceVariant
    }

  val gaugeMaxMbps = if (displayMbps > 100.0 || state.peakMbps > 100.0) 200f else 100f
  val targetSweepFraction = (displayMbps.toFloat() / gaugeMaxMbps).coerceIn(0f, 1f)
  val animatedSweepFraction by
    animateFloatAsState(
      targetValue = targetSweepFraction,
      animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
      label = "speedGaugeSweep",
    )

  val transportLabel =
    when (state.transport) {
      NetworkTransportType.WIFI -> tr("Wi-Fi", "Wi-Fi", "Wi-Fi")
      NetworkTransportType.ETHERNET -> tr("Ethernet", "كابل الشبكة", "کابلێ ئینتەرنێتێ")
      NetworkTransportType.CELLULAR -> tr("Mobile Data", "بيانات الهاتف", "داتایا مۆبایلێ")
      NetworkTransportType.OTHER -> tr("Connected", "متصل", "گرێدایە")
      NetworkTransportType.OFFLINE -> tr("Offline", "غير متصل", "بێ ئینتەرنێت")
    }

  val transportIcon =
    when (state.transport) {
      NetworkTransportType.WIFI -> Icons.Outlined.Wifi
      NetworkTransportType.ETHERNET -> Icons.Outlined.Router
      NetworkTransportType.CELLULAR -> Icons.Outlined.SignalCellularAlt
      NetworkTransportType.OTHER -> Icons.Outlined.NetworkCheck
      NetworkTransportType.OFFLINE -> Icons.Outlined.WifiOff
    }

  val phaseText =
    when (state.phase) {
      SpeedTestPhase.IDLE ->
        tr(
          en = "Test speed before streaming HD / 4K",
          ar = "اختبر سرعتك قبل بث قنوات HD / 4K",
          ku = "پێش سەیرکرنا کەناڵێن HD و 4K لەزاتیا ئینتەرنێتێ بپشکنە",
        )
      SpeedTestPhase.CHECKING_PING ->
        tr("Measuring latency...", "جارٍ قياس زمن الاستجابة...", "پێڤانا پینگێ...")
      SpeedTestPhase.TESTING_DOWNLOAD ->
        tr("Testing download speed...", "جارٍ اختبار سرعة التنزيل...", "پشکنینا لەزاتیا داگرتنێ...")
      SpeedTestPhase.COMPLETED ->
        when (state.qualityTier) {
          StreamQualityTier.UHD_4K ->
            tr(
              en = "Excellent! Smooth 4K UHD & Live Sports streaming",
              ar = "ممتاز! مناسب لبث 4K UHD والمباريات المباشرة",
              ku = "نایابە! بۆ پەخشا 4K UHD و یاریێن ڕاستەوخۆ ئامادەیە",
            )
          StreamQualityTier.FHD_1080P ->
            tr(
              en = "Great connection! Full HD 1080p streams smoothly",
              ar = "اتصال رائع! بث Full HD 1080p يعمل بسلاسة",
              ku = "زۆر باشە! کەناڵێن Full HD 1080p ب بێ وەستان کار دکەن",
            )
          StreamQualityTier.HD_720P ->
            tr(
              en = "Good for HD 720p channels (4K may buffer)",
              ar = "جيد لقنوات HD 720p (قد يتقطع 4K)",
              ku = "باشە بۆ HD 720p (بۆ 4K دبیت لاواز بیت)",
            )
          StreamQualityTier.SD_LOW ->
            tr(
              en = "Low speed — SD recommended to avoid buffering",
              ar = "سرعة منخفضة — يُنصح بجودة SD لتجنب التقطيع",
              ku = "لەزاتی لاوازە — کوالیتیا SD باشترە دا نەراوستیت",
            )
          StreamQualityTier.UNKNOWN -> ""
        }
      SpeedTestPhase.ERROR ->
        if (state.errorMessage == "NO_INTERNET") {
          tr(
            en = "No active internet connection detected",
            ar = "لا يوجد اتصال نشط بالإنترنت",
            ku = "چ هێلا ئینتەرنێتێ گرێدای نینە",
          )
        } else {
          tr(
            en = "Speed test couldn't reach test server. Try again.",
            ar = "تعذر الوصول إلى خادم الاختبار. حاول مرة أخرى.",
            ku = "نەشیا بگەهیتە سێرڤەرێ پشکنینێ. جارەکا دی هەول بدە.",
          )
        }
    }

  val metricTileBg = if (isDark) Color(0xFF1A1D2E) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
  val metricTileBorder = if (isDark) Color(0xFF292E45) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = cardBg,
    border = BorderStroke(1.dp, cardBorder),
    modifier = Modifier.fillMaxWidth().testTag("settings_speed_test_card"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  tierColor.copy(alpha = if (isDark) 0.11f else 0.06f),
                  Color.Transparent,
                )
            )
          )
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = ElectricCrimson.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, ElectricCrimson.copy(alpha = 0.35f)),
            modifier = Modifier.size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Outlined.Speed,
                contentDescription = null,
                tint = ElectricCrimson,
                modifier = Modifier.size(22.dp),
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = tr("Network Speed Test", "اختبار سرعة الشبكة", "پشکنینا لەزاتیا ئینتەرنێتێ"),
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = transportIcon,
                contentDescription = null,
                tint = if (state.transport == NetworkTransportType.OFFLINE) ElectricCrimson else CyanSport,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = transportLabel,
                style = MaterialTheme.typography.labelMedium,
                color = if (state.transport == NetworkTransportType.OFFLINE) ElectricCrimson else CyanSport,
                maxLines = 1,
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Button(
          onClick = { startOrStopTest() },
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = if (isRunning) Color(0xFF2B2F42) else ElectricCrimson,
              contentColor = Color.White,
            ),
          border = if (buttonFocused) BorderStroke(2.dp, Color.White) else null,
          modifier =
            Modifier.height(48.dp)
              .onFocusChanged { buttonFocused = it.isFocused }
              .testTag("settings_speed_test_button"),
        ) {
          if (isRunning) {
            Icon(
              imageVector = Icons.Filled.Stop,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = tr("Stop", "إيقاف", "راوەستاندن"),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            )
          } else {
            Icon(
              imageVector =
                if (state.phase == SpeedTestPhase.COMPLETED || state.phase == SpeedTestPhase.ERROR) {
                  Icons.Filled.Refresh
                } else {
                  Icons.Filled.PlayArrow
                },
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text =
                if (state.phase == SpeedTestPhase.COMPLETED) {
                  tr("Retest", "إعادة", "دووبارە")
                } else {
                  tr("Run Test", "بدء الفحص", "دەستپێکرن")
                },
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            )
          }
        }
      }

      // Live Speedometer Gauge + Center Digital Readout
      Box(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        contentAlignment = Alignment.Center,
      ) {
        val trackColor =
          if (isDark) Color(0xFF23273B) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        val tickColor =
          if (isDark) Color(0xFF454B6B) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
        val activeStrokeColor =
          when {
            state.phase == SpeedTestPhase.ERROR -> ElectricCrimson
            state.qualityTier == StreamQualityTier.UHD_4K -> EmeraldLive
            state.qualityTier == StreamQualityTier.FHD_1080P -> CyanSport
            state.qualityTier == StreamQualityTier.HD_720P -> AmberGold
            state.qualityTier == StreamQualityTier.SD_LOW -> ElectricCrimson
            else -> CyanSport
          }

        Canvas(
          modifier = Modifier.width(230.dp).height(124.dp),
        ) {
          val strokeWidth = 14.dp.toPx()
          val arcPadding = strokeWidth / 2f + 10.dp.toPx()
          val arcDiameter = (size.width - arcPadding * 2f).coerceAtLeast(10f)
          val topLeft = Offset((size.width - arcDiameter) / 2f, 12.dp.toPx())
          val arcSize = Size(arcDiameter, arcDiameter)
          val startAngle = 165f
          val totalSweep = 210f

          // Outer subtle tick marks
          val center = Offset(topLeft.x + arcDiameter / 2f, topLeft.y + arcDiameter / 2f)
          val tickRadius = arcDiameter / 2f + strokeWidth * 0.72f
          for (i in 0..10) {
            val angleDeg = startAngle + (totalSweep / 10f) * i
            val rad = angleDeg * (PI / 180.0)
            val tickLen = if (i % 2 == 0) 6.dp.toPx() else 3.5.dp.toPx()
            val p1 =
              Offset(
                x = center.x + ((tickRadius - tickLen) * cos(rad)).toFloat(),
                y = center.y + ((tickRadius - tickLen) * sin(rad)).toFloat(),
              )
            val p2 =
              Offset(
                x = center.x + (tickRadius * cos(rad)).toFloat(),
                y = center.y + (tickRadius * sin(rad)).toFloat(),
              )
            drawLine(
              color = tickColor,
              start = p1,
              end = p2,
              strokeWidth = if (i % 2 == 0) 2.dp.toPx() else 1.2.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }

          // Background Track Arc
          drawArc(
            color = trackColor,
            startAngle = startAngle,
            sweepAngle = totalSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )

          // Active Progress Sweep Arc
          val sweep = totalSweep * animatedSweepFraction
          if (sweep > 0.5f) {
            drawArc(
              brush =
                Brush.horizontalGradient(
                  colors = listOf(ElectricCrimson, AmberGold, CyanSport, activeStrokeColor)
                ),
              startAngle = startAngle,
              sweepAngle = sweep,
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
          }
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(top = 24.dp).testTag("settings_speed_test_result"),
        ) {
          if (state.phase == SpeedTestPhase.CHECKING_PING) {
            CircularProgressIndicator(
              color = CyanSport,
              strokeWidth = 3.dp,
              modifier = Modifier.size(30.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = tr("PING", "استجابة", "پینگ"),
              style = MaterialTheme.typography.labelMedium,
              color = CyanSport,
            )
          } else {
            Text(
              text =
                if (state.phase == SpeedTestPhase.IDLE || state.phase == SpeedTestPhase.ERROR) {
                  "--"
                } else {
                  String.format(Locale.US, "%.1f", displayMbps)
                },
              style =
                MaterialTheme.typography.headlineLarge.copy(
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 34.sp,
                  fontFeatureSettings = "tnum",
                ),
              color =
                if (state.phase == SpeedTestPhase.COMPLETED) activeStrokeColor
                else MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Mbps",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Live progress bar while running
      AnimatedVisibility(visible = isRunning) {
        LinearProgressIndicator(
          progress = { state.progress.coerceIn(0f, 1f) },
          color = CyanSport,
          trackColor = metricTileBg,
          modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
        )
      }

      // Status / Recommendation message
      Text(
        text = phaseText,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
        color =
          when (state.phase) {
            SpeedTestPhase.ERROR -> ElectricCrimson
            SpeedTestPhase.COMPLETED -> tierColor
            else -> MaterialTheme.colorScheme.onSurfaceVariant
          },
      )

      // 3 Telemetry Tiles: Ping | Peak | Stream Quality
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SpeedMetricTile(
          label = tr("Ping", "الاستجابة", "پینگ"),
          value = state.pingMs?.let { "$it ms" } ?: "--",
          accent =
            when {
              state.pingMs == null -> MaterialTheme.colorScheme.onSurfaceVariant
              state.pingMs!! <= 45 -> EmeraldLive
              state.pingMs!! <= 100 -> CyanSport
              else -> AmberGold
            },
          tileBg = metricTileBg,
          tileBorder = metricTileBorder,
          modifier = Modifier.weight(1f),
        )
        SpeedMetricTile(
          label = tr("Peak", "الذروة", "بەرزترین"),
          value =
            if (state.peakMbps > 0.0) String.format(Locale.US, "%.1f Mbps", state.peakMbps) else "--",
          accent = CyanSport,
          tileBg = metricTileBg,
          tileBorder = metricTileBorder,
          modifier = Modifier.weight(1f),
        )
        SpeedMetricTile(
          label = tr("Max Quality", "أعلى جودة", "باشترین کوالیتی"),
          value =
            when (state.qualityTier) {
              StreamQualityTier.UHD_4K -> "4K UHD"
              StreamQualityTier.FHD_1080P -> "1080p FHD"
              StreamQualityTier.HD_720P -> "720p HD"
              StreamQualityTier.SD_LOW -> "SD 480p"
              StreamQualityTier.UNKNOWN -> "--"
            },
          accent = tierColor,
          tileBg = metricTileBg,
          tileBorder = metricTileBorder,
          modifier = Modifier.weight(1f),
        )
      }

      // HD / 4K Compatibility Readiness Chips
      val effectiveMbps =
        when (state.phase) {
          SpeedTestPhase.COMPLETED -> state.averageMbps
          SpeedTestPhase.TESTING_DOWNLOAD -> state.averageMbps
          else -> 0.0
        }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        StreamTierChip(
          label = "SD",
          threshold = "3+",
          supported = effectiveMbps >= 3.0,
          activeColor = AmberGold,
          tileBg = metricTileBg,
          modifier = Modifier.weight(1f),
        )
        StreamTierChip(
          label = "HD 720p",
          threshold = "5+",
          supported = effectiveMbps >= 5.0,
          activeColor = AmberGold,
          tileBg = metricTileBg,
          modifier = Modifier.weight(1f),
        )
        StreamTierChip(
          label = "FHD 1080p",
          threshold = "10+",
          supported = effectiveMbps >= 10.0,
          activeColor = CyanSport,
          tileBg = metricTileBg,
          modifier = Modifier.weight(1f),
        )
        StreamTierChip(
          label = "4K UHD",
          threshold = "25+",
          supported = effectiveMbps >= 25.0,
          activeColor = EmeraldLive,
          tileBg = metricTileBg,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun SpeedMetricTile(
  label: String,
  value: String,
  accent: Color,
  tileBg: Color,
  tileBorder: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = tileBg,
    border = BorderStroke(1.dp, tileBorder),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
        color = accent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun StreamTierChip(
  label: String,
  threshold: String,
  supported: Boolean,
  activeColor: Color,
  tileBg: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (supported) activeColor.copy(alpha = 0.16f) else tileBg,
    border =
      BorderStroke(
        width = 1.dp,
        color = if (supported) activeColor.copy(alpha = 0.55f) else Color.Transparent,
      ),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (supported) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = null,
          tint = activeColor,
          modifier = Modifier.size(13.dp),
        )
        Spacer(modifier = Modifier.width(3.dp))
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.5.sp),
          color = if (supported) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "$threshold Mbps",
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
          color = if (supported) activeColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
          maxLines = 1,
        )
      }
    }
  }
}
