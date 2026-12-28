package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.model.AppStrings
import com.example.model.ResolvedSocialAccount
import com.example.model.toResolvedList
import com.example.ui.TvUiState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanSport
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassFill
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TealBadgeBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AboutTab(
  uiState: TvUiState,
  strings: AppStrings,
  bottomPadding: Dp,
  onOpenUpdateDownload: (String) -> Unit,
) {
  val updateConfig = uiState.appUpdateConfig
  val hasUpdate =
    updateConfig.enabled &&
      updateConfig.downloadUrl.isNotBlank() &&
      updateConfig.latestVersionCode > BuildConfig.VERSION_CODE
  val resolvedSocialAccounts =
    remember(uiState.socialAccounts) { uiState.socialAccounts.toResolvedList() }

  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxSize().testTag("about_tab_screen"),
  ) {
    // Brand Hero Card: App Logo + App Name + Version
    item {
      Surface(
        shape = RoundedCornerShape(26.dp),
        color = MidnightCard,
        border = BorderStroke(1.dp, ElectricCrimson.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color(0xFF281224), MidnightCardElevated, MidnightCard)
                )
              )
              .padding(horizontal = 22.dp, vertical = 26.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(104.dp)
                .shadow(
                  elevation = 16.dp,
                  shape = CircleShape,
                  ambientColor = ElectricCrimson,
                  spotColor = ElectricCrimson,
                )
                .clip(CircleShape)
                .background(
                  Brush.radialGradient(
                    colors = listOf(ElectricCrimson.copy(alpha = 0.25f), MidnightCard)
                  )
                )
                .padding(14.dp),
            contentAlignment = Alignment.Center,
          ) {
            Image(
              painter = painterResource(id = R.drawable.z9foh_logo),
              contentDescription = stringResource(id = R.string.app_name),
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize(),
            )
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(id = R.string.app_name),
              fontFamily = OutfitFontFamily,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 26.sp,
              color = TextPrimary,
              modifier = Modifier.testTag("about_app_name"),
            )
            Text(
              text = stringResource(id = R.string.brand_subtitle),
              style = MaterialTheme.typography.titleMedium,
              color = TextSecondary,
            )
          }

          Surface(
            shape = RoundedCornerShape(50.dp),
            color = TealBadgeBg,
            border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.45f)),
          ) {
            Text(
              text = "${strings.versionLabel}: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
              style = MaterialTheme.typography.labelMedium,
              color = EmeraldLive,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }

          Text(
            text = strings.aboutDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
          )
        }
      }
    }

    // Developer Credit Card: z9foh27
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MidnightCard,
        border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).testTag("about_developer_card"),
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .background(
                Brush.horizontalGradient(
                  colors = listOf(CyanSport.copy(alpha = 0.14f), MidnightCard)
                )
              )
              .padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = CyanSport.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.45f)),
            modifier = Modifier.size(52.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Code,
                contentDescription = strings.developerLabel,
                tint = CyanSport,
                modifier = Modifier.size(26.dp),
              )
            }
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = strings.developerLabel,
              style = MaterialTheme.typography.labelMedium,
              color = TextSecondary,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "z9foh27",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = TextPrimary,
                modifier = Modifier.testTag("about_developer_name"),
              )
              Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Verified Developer",
                tint = CyanSport,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }

    // Social Media Accounts Card (managed in Admin Panel -> Account)
    if (resolvedSocialAccounts.isNotEmpty() || uiState.isAdmin) {
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MidnightCard,
          border = BorderStroke(1.dp, GlassStroke),
          modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).testTag("about_social_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.AlternateEmail,
                contentDescription = null,
                tint = CyanSport,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = uiState.socialAccounts.sectionTitleKu.ifBlank { "هەژمارێن سۆشیال میدیا" },
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
              )
            }

            if (resolvedSocialAccounts.isEmpty()) {
              Text(
                text = "هێشتا تە چ هەژمارێن سۆشیال میدیا نەدانانە. ژ پانێلێ ڕێڤەبەری -> بەشێ (ئەکاونت) لینک یان ناڤێ هەژماران زێدە بکە دا ل ڤێرێ بۆ هەمیان دیار بن.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
              )
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                resolvedSocialAccounts.forEach { account ->
                  AboutSocialAccountRow(
                    account = account,
                    onClick = { onOpenUpdateDownload(account.url) },
                  )
                }
              }
            }
          }
        }
      }
    }

    // Stats & Info Card
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MidnightCard,
        border = BorderStroke(1.dp, GlassStroke),
        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = AmberGold, modifier = Modifier.size(20.dp))
            Text(
              text = strings.aboutHeader,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            AboutStatCard(
              icon = Icons.Filled.LiveTv,
              label = strings.guide,
              value = "${uiState.allChannels.size}",
              accent = ElectricCrimson,
              modifier = Modifier.weight(1f),
            )
            AboutStatCard(
              icon = Icons.Filled.Movie,
              label = strings.movies,
              value = "${uiState.vodItems.size}",
              accent = AmberGold,
              modifier = Modifier.weight(1f),
            )
          }

          if (hasUpdate) {
            Button(
              onClick = { onOpenUpdateDownload(updateConfig.downloadUrl) },
              colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("about_update_button"),
            ) {
              Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = TextPrimary)
              Spacer(Modifier.width(8.dp))
              Text(
                text =
                  when (uiState.language) {
                    com.example.model.AppLanguage.ARABIC -> "التحديث إلى v${updateConfig.latestVersionName}"
                    com.example.model.AppLanguage.ENGLISH -> "Update to v${updateConfig.latestVersionName}"
                    else -> "نویکرن بۆ v${updateConfig.latestVersionName}"
                  },
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Text(
            text = "© 2026 z9fohtv • Developed by z9foh27",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

@Composable
private fun AboutStatCard(
  icon: ImageVector,
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = GlassFill,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = accent,
        modifier = Modifier.size(22.dp),
      )
      Column {
        Text(
          text = value,
          fontFamily = OutfitFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = TextPrimary,
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
        )
      }
    }
  }
}

@Composable
private fun AboutSocialAccountRow(
  account: ResolvedSocialAccount,
  onClick: () -> Unit,
) {
  val accent = Color(account.platform.accentHex)
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MidnightCardElevated,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
    modifier =
      Modifier.fillMaxWidth()
        .height(58.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag("about_social_${account.platform.name.lowercase()}"),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        modifier = Modifier.size(38.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = account.platform.shortTag,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = accent,
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = account.platform.label,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          maxLines = 1,
        )
        Text(
          text = account.displayText,
          style = MaterialTheme.typography.bodySmall,
          color = accent,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Icon(
        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
        contentDescription = account.platform.label,
        tint = TextSecondary,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}
