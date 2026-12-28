package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.DynamicBrandLogo
import com.example.ui.theme.CyanSport
import com.example.ui.theme.NeonPurple

@Composable
fun AppSplashOverlay(
  appLogoUrl: String,
  language: AppLanguage,
  modifier: Modifier = Modifier,
) {
  var started by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { started = true }

  val scale by
    animateFloatAsState(
      targetValue = if (started) 1f else 0.86f,
      animationSpec =
        spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMediumLow,
        ),
      label = "splash_scale",
    )
  val alpha by
    animateFloatAsState(
      targetValue = if (started) 1f else 0f,
      animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
      label = "splash_alpha",
    )
  val barWidth by
    animateDpAsState(
      targetValue = if (started) 56.dp else 12.dp,
      animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
      label = "splash_bar_width",
    )

  val appName = stringResource(id = R.string.app_name)
  val tagline =
    when (language) {
      AppLanguage.BADINI -> "باشترین ئەزموونا تەلەڤزیۆنێ"
      AppLanguage.SORANI -> "باشترین ئەزموونی تەلەڤزیۆن"
      AppLanguage.ARABIC -> "أفضل تجربة تلفزيونية"
      AppLanguage.ENGLISH -> "Best TV Experience"
    }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors =
              listOf(
                Color(0xFF000000),
                Color(0xFF050507),
                Color(0xFF020203),
                Color(0xFF000000),
              )
          )
        )
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = {},
        )
        .testTag("app_splash_overlay"),
    contentAlignment = Alignment.Center,
  ) {
    // Subtle neutral dark radial sheen behind the launch logo (no red backdrop)
    Box(
      modifier =
        Modifier
          .size(340.dp)
          .background(
            Brush.radialGradient(
              colors =
                listOf(
                  Color(0xFF1B1C22).copy(alpha = 0.35f),
                  Color(0xFF0E0F13).copy(alpha = 0.18f),
                  Color.Transparent,
                )
            ),
            shape = CircleShape,
          )
    )

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier =
        Modifier
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 32.dp)
          .scale(scale)
          .alpha(alpha),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        Box(
          modifier =
            Modifier
              .size(66.dp)
              .background(
                Color.Black,
                shape = RoundedCornerShape(16.dp),
              ),
          contentAlignment = Alignment.Center,
        ) {
          DynamicBrandLogo(
            logoUrl = appLogoUrl,
            modifier =
              Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(15.dp)),
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
          text = appName,
          style =
            MaterialTheme.typography.displayMedium.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 36.sp,
              letterSpacing = (-0.5).sp,
            ),
          color = Color.White,
          maxLines = 1,
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Box(
        modifier =
          Modifier
            .width(barWidth)
            .height(3.5.dp)
            .clip(CircleShape)
            .background(
              Brush.horizontalGradient(
                colors =
                  listOf(
                    NeonPurple.copy(alpha = 0.65f),
                    CyanSport.copy(alpha = 0.85f),
                    NeonPurple.copy(alpha = 0.65f),
                  )
              )
            )
      )

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = tagline,
        style =
          MaterialTheme.typography.bodyLarge.copy(
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            letterSpacing = 0.2.sp,
          ),
        color = Color(0xFFD5CDE6),
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(26.dp))

      CircularProgressIndicator(
        color = NeonPurple,
        trackColor = Color(0x337C4DFF),
        strokeWidth = 2.8.dp,
        modifier = Modifier.size(28.dp).testTag("app_splash_loader"),
      )
    }

    Text(
      text = "زافو تيڤي +",
      style =
        MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
        ),
      color = Color(0xFF9C92B8),
      modifier =
        Modifier
          .align(Alignment.BottomCenter)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(bottom = 24.dp)
          .alpha(alpha),
    )
  }
}
