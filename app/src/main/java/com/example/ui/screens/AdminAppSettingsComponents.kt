package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.data.AppUpdateConfigPayloads
import com.example.data.SocialAccountsConfigPayloads
import com.example.model.AppHomeConfig
import com.example.model.AppIconsConfig
import com.example.model.AppLanguage
import com.example.model.AppUpdateConfig
import com.example.model.ChannelCategory
import com.example.model.ChannelCategoryOrder
import com.example.model.CustomChannelPackage
import com.example.model.SocialAccountsConfig
import com.example.model.SocialPlatform
import com.example.model.TvChannel
import com.example.model.localizedLabel
import com.example.model.toResolvedList
import com.example.ui.components.CategoryPackageLogoBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanSport
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassFill
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TealBadgeBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun AdminAppSettingsCard(
  currentConfig: AppHomeConfig,
  allChannels: List<TvChannel> = emptyList(),
  iconsConfig: AppIconsConfig = AppIconsConfig(),
  builtInPackageOverrides: Map<ChannelCategory, CustomChannelPackage> = emptyMap(),
  isMutating: Boolean,
  onSaveConfig: (AppHomeConfig) -> Unit,
  onEditBuiltInPackage: ((CustomChannelPackage) -> Unit)? = null,
) {
  var announcementText by remember { mutableStateOf(currentConfig.announcementText) }
  var showFeaturedSlides by remember { mutableStateOf(currentConfig.showFeaturedSlides) }
  var showSpotlight by remember { mutableStateOf(currentConfig.showSpotlight) }
  var showCategoryBento by remember { mutableStateOf(currentConfig.showCategoryBento) }
  var showMoviesSection by remember { mutableStateOf(currentConfig.showMoviesSection) }
  var showKurdishSection by remember { mutableStateOf(currentConfig.showKurdishSection) }
  var showInternationalSection by remember { mutableStateOf(currentConfig.showInternationalSection) }
  var showSportsSection by remember { mutableStateOf(currentConfig.showSportsSection) }
  var showLocalSection by remember { mutableStateOf(currentConfig.showLocalSection) }
  var kurdishTitle by remember { mutableStateOf(currentConfig.kurdishSectionTitle) }
  var internationalTitle by remember { mutableStateOf(currentConfig.internationalSectionTitle) }
  var sportsTitle by remember { mutableStateOf(currentConfig.sportsSectionTitle) }
  var localTitle by remember { mutableStateOf(currentConfig.localSectionTitle) }
  var moviesTitle by remember { mutableStateOf(currentConfig.moviesSectionTitle) }
  var orderedCategories by remember {
    mutableStateOf(ChannelCategoryOrder.resolve(currentConfig.categoryOrderCsv))
  }

  LaunchedEffect(currentConfig) {
    announcementText = currentConfig.announcementText
    showFeaturedSlides = currentConfig.showFeaturedSlides
    showSpotlight = currentConfig.showSpotlight
    showCategoryBento = currentConfig.showCategoryBento
    showMoviesSection = currentConfig.showMoviesSection
    showKurdishSection = currentConfig.showKurdishSection
    showInternationalSection = currentConfig.showInternationalSection
    showSportsSection = currentConfig.showSportsSection
    showLocalSection = currentConfig.showLocalSection
    kurdishTitle = currentConfig.kurdishSectionTitle
    internationalTitle = currentConfig.internationalSectionTitle
    sportsTitle = currentConfig.sportsSectionTitle
    localTitle = currentConfig.localSectionTitle
    moviesTitle = currentConfig.moviesSectionTitle
    orderedCategories = ChannelCategoryOrder.resolve(currentConfig.categoryOrderCsv)
  }

  fun buildConfigSnapshot(orderOverride: List<com.example.model.ChannelCategory> = orderedCategories): AppHomeConfig =
    AppHomeConfig(
      announcementText = announcementText.trim(),
      showFeaturedSlides = showFeaturedSlides,
      showSpotlight = showSpotlight,
      showCategoryBento = showCategoryBento,
      showMoviesSection = showMoviesSection,
      showKurdishSection = showKurdishSection,
      showInternationalSection = showInternationalSection,
      showSportsSection = showSportsSection,
      showLocalSection = showLocalSection,
      kurdishSectionTitle = kurdishTitle.trim(),
      internationalSectionTitle = internationalTitle.trim(),
      sportsSectionTitle = sportsTitle.trim(),
      localSectionTitle = localTitle.trim(),
      moviesSectionTitle = moviesTitle.trim(),
      categoryOrderCsv = ChannelCategoryOrder.encode(orderOverride),
    )

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightCard,
      border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.45f)),
      modifier = Modifier.fillMaxWidth().testTag("admin_package_order_card"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Filled.SwapVert, contentDescription = null, tint = CyanSport)
          Text(
            text = "ڕێزکرنا پاکێجان • Package Order",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
        }
        Text(
          text = "جهێ پاکێجان ب سەرکەڤتن و داکەڤتن بگوهۆڕە — دێ ل Home و Live Player و Live TV ئێکسەر هێتە گوهۆڕین.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          orderedCategories.forEachIndexed { index, category ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MidnightCardElevated,
              border = BorderStroke(1.dp, GlassStroke),
              modifier = Modifier.fillMaxWidth().testTag("admin_pkg_order_row_${category.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = TealBadgeBg,
                  modifier = Modifier.size(28.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = "${index + 1}",
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                      color = CyanSport,
                    )
                  }
                }
                val pkgOverride = builtInPackageOverrides[category]
                val displayLabel = category.localizedLabel(AppLanguage.BADINI, builtInPackageOverrides)
                val isHidden = pkgOverride?.status == "hidden"
                CategoryPackageLogoBadge(
                  category = category,
                  allChannels = allChannels,
                  iconsConfig = iconsConfig,
                  builtInPackageOverrides = builtInPackageOverrides,
                  width = 34.dp,
                  height = 24.dp,
                  cornerRadius = 6.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = displayLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isHidden) TextMuted else TextPrimary,
                    maxLines = 1,
                  )
                  if (isHidden) {
                    Text(
                      text = "ڤەشارتی",
                      style = MaterialTheme.typography.labelSmall,
                      color = AmberGold,
                      maxLines = 1,
                    )
                  }
                }
                if (onEditBuiltInPackage != null) {
                  IconButton(
                    onClick = {
                      val editablePkg =
                        pkgOverride?.copy(
                          id = category.builtInPackageId(),
                          nameKu = pkgOverride.nameKu.ifBlank { category.labelKu },
                          nameEn = pkgOverride.nameEn.ifBlank { category.labelEn },
                          isCustom = false,
                        )
                          ?: CustomChannelPackage(
                            id = category.builtInPackageId(),
                            nameKu = category.labelKu,
                            nameEn = category.labelEn,
                            logoUrl = null,
                            accentColorHex = category.defaultAccentColorHex(),
                            sortOrder = (index + 1) * 10,
                            status = "published",
                            isCustom = false,
                          )
                      onEditBuiltInPackage(editablePkg)
                    },
                    enabled = !isMutating,
                    modifier = Modifier.testTag("admin_pkg_order_edit_${category.name.lowercase()}"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Edit,
                      contentDescription = "Edit $displayLabel",
                      tint = CyanSport,
                    )
                  }
                }
                IconButton(
                  onClick = {
                    if (index > 0) {
                      val mutable = orderedCategories.toMutableList()
                      val item = mutable.removeAt(index)
                      mutable.add(index - 1, item)
                      orderedCategories = mutable
                    }
                  },
                  enabled = index > 0 && !isMutating,
                  modifier = Modifier.testTag("admin_pkg_move_up_${category.name.lowercase()}"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = "Move ${category.labelEn} up",
                    tint = if (index > 0) CyanSport else TextMuted.copy(alpha = 0.35f),
                  )
                }
                IconButton(
                  onClick = {
                    if (index < orderedCategories.lastIndex) {
                      val mutable = orderedCategories.toMutableList()
                      val item = mutable.removeAt(index)
                      mutable.add(index + 1, item)
                      orderedCategories = mutable
                    }
                  },
                  enabled = index < orderedCategories.lastIndex && !isMutating,
                  modifier = Modifier.testTag("admin_pkg_move_down_${category.name.lowercase()}"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Move ${category.labelEn} down",
                    tint = if (index < orderedCategories.lastIndex) CyanSport else TextMuted.copy(alpha = 0.35f),
                  )
                }
              }
            }
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              val resetOrder = ChannelCategoryOrder.defaultOrder
              orderedCategories = resetOrder
              onSaveConfig(buildConfigSnapshot(orderOverride = resetOrder))
            },
            enabled = !isMutating,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CyanSport),
            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_reset_pkg_order_button"),
          ) {
            Icon(Icons.Filled.Restore, contentDescription = null, tint = CyanSport, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("بنەڕەت", color = CyanSport)
          }
          Button(
            onClick = { onSaveConfig(buildConfigSnapshot()) },
            enabled = !isMutating,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
            modifier = Modifier.weight(1.5f).height(48.dp).testTag("admin_save_pkg_order_button"),
          ) {
            Icon(Icons.Filled.Save, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("پاشەکەوتکرنا ڕێزێ", color = TextPrimary)
          }
        }
      }
    }
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightCard,
      border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Filled.Campaign, contentDescription = null, tint = AmberGold)
          Text(
            text = "ئاگاداری ل سەرێ بەرنامەی • Announcement",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
        }
        Text(
          text = "ئەگەر بنڤیسی دێ ل سەرێ شاشەیا سەرەکی بۆ هەمی بکارهێنەران دەرکەڤیت.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
        OutlinedTextField(
          value = announcementText,
          onValueChange = { if (it.length <= 240) announcementText = it },
          label = { Text("پەیاما ئاگاداریێ (بۆ ڤالا هێلان دێ ڤەشارتی بیت)") },
          maxLines = 3,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_config_announcement"),
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightCard,
      border = BorderStroke(1.dp, GlassStroke),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "دیارکرن و ڤەشارتنا بەشێن سەرەکی",
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )
        SectionToggleRow(
          label = "سلایدەرێ وێنەیان • Featured Slides",
          checked = showFeaturedSlides,
          onCheckedChange = { showFeaturedSlides = it },
        )
        SectionToggleRow(
          label = "پەنجەرەیا تایبەت • Spotlight",
          checked = showSpotlight,
          onCheckedChange = { showSpotlight = it },
        )
        SectionToggleRow(
          label = "کارتێن پۆلان • Category Grid",
          checked = showCategoryBento,
          onCheckedChange = { showCategoryBento = it },
        )
        SectionToggleRow(
          label = "بەشێ فلم و زنجیران • Movies & Series",
          checked = showMoviesSection,
          onCheckedChange = { showMoviesSection = it },
        )
        SectionToggleRow(
          label = "کەناڵێن کوردی • Kurdish Channels",
          checked = showKurdishSection,
          onCheckedChange = { showKurdishSection = it },
        )
        SectionToggleRow(
          label = "کەناڵێن جیهانی • International",
          checked = showInternationalSection,
          onCheckedChange = { showInternationalSection = it },
        )
        SectionToggleRow(
          label = "کەناڵێن وەرزشی • Sports",
          checked = showSportsSection,
          onCheckedChange = { showSportsSection = it },
        )
        SectionToggleRow(
          label = "کەناڵێن نافخۆیی • Local",
          checked = showLocalSection,
          onCheckedChange = { showLocalSection = it },
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightCard,
      border = BorderStroke(1.dp, GlassStroke),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "گوهۆڕینا ناڤێن بەشێن سەرەکی",
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )
        Text(
          text = "ئەگەر ڤالا بهێلی دێ ناڤێ بنەڕەت یێ هەلبژارتیێ زمانی هێتە بکارئینان.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextMuted,
        )
        OutlinedTextField(
          value = moviesTitle,
          onValueChange = { if (it.length <= 80) moviesTitle = it },
          label = { Text("ناڤێ بەشێ فلم و زنجیران") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_config_movies_title"),
        )
        OutlinedTextField(
          value = kurdishTitle,
          onValueChange = { if (it.length <= 80) kurdishTitle = it },
          label = { Text("ناڤێ بەشێ کەناڵێن کوردی") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_config_kurdish_title"),
        )
        OutlinedTextField(
          value = internationalTitle,
          onValueChange = { if (it.length <= 80) internationalTitle = it },
          label = { Text("ناڤێ بەشێ کەناڵێن جیهانی") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_config_intl_title"),
        )
        OutlinedTextField(
          value = sportsTitle,
          onValueChange = { if (it.length <= 80) sportsTitle = it },
          label = { Text("ناڤێ بەشێ کەناڵێن وەرزشی") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_config_sports_title"),
        )
        OutlinedTextField(
          value = localTitle,
          onValueChange = { if (it.length <= 80) localTitle = it },
          label = { Text("ناڤێ بەشێ کەناڵێن نافخۆیی") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_config_local_title"),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedButton(
        onClick = { onSaveConfig(AppHomeConfig()) },
        enabled = !isMutating,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyanSport),
        modifier = Modifier.weight(1f).height(50.dp).testTag("admin_reset_config_button"),
      ) {
        Icon(Icons.Filled.Restore, contentDescription = null, tint = CyanSport)
        Spacer(Modifier.width(6.dp))
        Text("بنەڕەت", color = CyanSport)
      }

      Button(
        onClick = { onSaveConfig(buildConfigSnapshot()) },
        enabled = !isMutating,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
        modifier = Modifier.weight(1.6f).height(50.dp).testTag("admin_save_config_button"),
      ) {
        Icon(Icons.Filled.Save, contentDescription = null, tint = TextPrimary)
        Spacer(Modifier.width(6.dp))
        Text("پاشەکەوتکرن", color = TextPrimary)
      }
    }
  }
}

@Composable
private fun SectionToggleRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MidnightCardElevated,
    border = BorderStroke(1.dp, if (checked) EmeraldLive.copy(alpha = 0.45f) else GlassStroke),
    modifier = Modifier.fillMaxWidth().height(54.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = if (checked) TextPrimary else TextSecondary,
        modifier = Modifier.weight(1f),
      )
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors =
          SwitchDefaults.colors(
            checkedThumbColor = MidnightSurface,
            checkedTrackColor = EmeraldLive,
          ),
      )
    }
  }
}

@Composable
internal fun AdminAppUpdateCard(
  currentConfig: AppUpdateConfig,
  isMutating: Boolean,
  onSaveUpdateConfig: (AppUpdateConfig) -> Unit,
  onPreviewUpdate: (AppUpdateConfig) -> Unit,
) {
  val currentBuild = BuildConfig.VERSION_CODE
  val currentVerName = BuildConfig.VERSION_NAME
  val defaultVersionCode = (currentBuild + 1).coerceAtLeast(currentConfig.latestVersionCode)

  var enabled by remember { mutableStateOf(currentConfig.enabled) }
  var versionCodeText by remember { mutableStateOf(defaultVersionCode.toString()) }
  var versionName by remember { mutableStateOf(currentConfig.latestVersionName.ifBlank { "${currentBuild + 1}.0" }) }
  var downloadUrl by remember { mutableStateOf(currentConfig.downloadUrl) }
  var titleKu by remember { mutableStateOf(currentConfig.titleKu) }
  var releaseNotesKu by remember { mutableStateOf(currentConfig.releaseNotesKu) }

  LaunchedEffect(currentConfig) {
    enabled = currentConfig.enabled
    versionCodeText =
      if (currentConfig.latestVersionCode > currentBuild) currentConfig.latestVersionCode.toString()
      else (currentBuild + 1).toString()
    versionName =
      if (currentConfig.latestVersionCode > currentBuild) currentConfig.latestVersionName
      else "${currentBuild + 1}.0"
    downloadUrl = currentConfig.downloadUrl
    titleKu = currentConfig.titleKu
    releaseNotesKu = currentConfig.releaseNotesKu
  }

  val parsedCode = versionCodeText.trim().toIntOrNull()?.coerceIn(1, 1_000_000) ?: (currentBuild + 1)
  val trimmedUrl = com.example.model.normalizeHttpUrlInput(downloadUrl)
  val urlValid = AppUpdateConfigPayloads.isValidDownloadUrl(trimmedUrl)
  val canPublish = !isMutating && urlValid && titleKu.trim().isNotEmpty()

  fun buildDraft(enableFlag: Boolean): AppUpdateConfig =
    AppUpdateConfig(
      enabled = enableFlag,
      latestVersionCode = parsedCode,
      latestVersionName = versionName.trim().ifBlank { "$parsedCode.0" },
      downloadUrl = trimmedUrl,
      titleKu = titleKu.trim().ifBlank { "وەشانەکا نوو یا زافو تیڤی بەردەستە" },
      releaseNotesKu = releaseNotesKu.trim(),
      forceUpdate = false,
    )

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Live App Version & Broadcast Status Card
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightCard,
      border =
        BorderStroke(
          width = 1.dp,
          color = if (currentConfig.enabled) EmeraldLive.copy(alpha = 0.55f) else GlassStroke,
        ),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = EmeraldLive)
            Text(
              text = "بەشێ نویکرنا بەرنامەی • App Update",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }

          Surface(
            shape = RoundedCornerShape(50.dp),
            color = if (currentConfig.enabled) TealBadgeBg else GlassFill,
            border =
              BorderStroke(
                1.dp,
                if (currentConfig.enabled) EmeraldLive.copy(alpha = 0.5f) else GlassStroke,
              ),
          ) {
            Text(
              text = if (currentConfig.enabled) "چالاکە" else "ڕاوەستیایە",
              style = MaterialTheme.typography.labelSmall,
              color = if (currentConfig.enabled) EmeraldLive else TextSecondary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        Text(
          text = "وەشانا نها د ڤی بەرنامەی دا: v$currentVerName (Build $currentBuild)",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
        Text(
          text =
            "دەمێ تو نویکرنەکێ چالاک دکەی و ژمارا Build ژ $currentBuild بلندتر بیت، پەنجەرەیا نویکرنێ ب شێوەیەکێ ئارەزوومەندانە بۆ خەلکی دەرکەڤیت: یێ ڤیا دێ نویکەت، یێ نەڤیا دشێت ب ئاسایی بەرنامەی بکاربینیت.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted,
        )
      }
    }

    // Form card
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightCard,
      border = BorderStroke(1.dp, GlassStroke),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SectionToggleRow(
          label = "ئاگاداریا نویکرنێ چالاک بکە • Broadcast Update",
          checked = enabled,
          onCheckedChange = { enabled = it },
        )

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = EmeraldLive.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Text(
              text = "ب کەیفا بکارهێنەری • Optional Update",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = EmeraldLive,
            )
            Text(
              text = "بکارهێنەر ب ئازادی دشێت نویکەت یان ب هەلبژارتنا (نەخێر، پاشتر) بەردەوام بیت بێی ڕاوەستاندن.",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = versionCodeText,
            onValueChange = { input ->
              versionCodeText = input.filter { it.isDigit() }.take(6)
            },
            label = { Text("ژمارا Build (Code)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = adminFieldColors(),
            modifier = Modifier.weight(1f).testTag("admin_update_version_code"),
          )

          OutlinedButton(
            onClick = {
              val next = (parsedCode + 1).coerceAtLeast(currentBuild + 1)
              versionCodeText = next.toString()
              versionName = "$next.0"
            },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CyanSport),
            modifier = Modifier.height(52.dp).testTag("admin_update_bump_btn"),
          ) {
            Text("+1", color = CyanSport, fontWeight = FontWeight.Bold)
          }

          OutlinedTextField(
            value = versionName,
            onValueChange = { if (it.length <= 32) versionName = it },
            label = { Text("وەشان (v3.0)") },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.weight(1f).testTag("admin_update_version_name"),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(
            value = downloadUrl,
            onValueChange = { if (it.length <= 1000) downloadUrl = it },
            label = { Text("لینکێ دابەزاندنا APK یان Play Store (https://...)") },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_update_download_url"),
          )

          OutlinedButton(
            onClick = {
              downloadUrl =
                "https://ais-dev-2cjmq6v6oayttp3puufr6v-319440359618.europe-west2.run.app/app-debug.apk"
            },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
            modifier = Modifier.height(48.dp).testTag("admin_update_fill_server_url"),
          ) {
            Icon(Icons.Filled.Link, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("لینکێ APK یێ سێرڤەری دانێ", color = AmberGold, fontSize = 12.sp)
          }
        }

        if (!urlValid) {
          Text(
            text = "پێدڤیە لینک ب https:// یان http:// دەستپێبکەت دا بکارهێنەر بشێت دابەزینیت.",
            style = MaterialTheme.typography.bodySmall,
            color = AmberGold,
          )
        }

        OutlinedTextField(
          value = titleKu,
          onValueChange = { if (it.length <= 120) titleKu = it },
          label = { Text("سەردێرێ پەنجەرەیا نویکرنێ") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_update_title"),
        )

        OutlinedTextField(
          value = releaseNotesKu,
          onValueChange = { if (it.length <= 600) releaseNotesKu = it },
          label = { Text("گوهۆڕین و تێبینیێن وەشانێ (Release Notes)") },
          minLines = 3,
          maxLines = 5,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_update_notes"),
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = { onPreviewUpdate(buildDraft(true)) },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyanSport),
        modifier = Modifier.weight(1f).height(50.dp).testTag("admin_update_preview_btn"),
      ) {
        Icon(Icons.Filled.Preview, contentDescription = null, tint = CyanSport, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("پێشدیتن", color = CyanSport, maxLines = 1)
      }

      OutlinedButton(
        onClick = {
          enabled = false
          onSaveUpdateConfig(buildDraft(false))
        },
        enabled = !isMutating,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, TextSecondary.copy(alpha = 0.5f)),
        modifier = Modifier.weight(1f).height(50.dp).testTag("admin_update_disable_btn"),
      ) {
        Text("ڕاوەستاندن", color = TextSecondary, maxLines = 1)
      }
    }

    Button(
      onClick = {
        enabled = true
        onSaveUpdateConfig(buildDraft(true))
      },
      enabled = canPublish,
      shape = RoundedCornerShape(16.dp),
      colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
      modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_update_publish_btn"),
    ) {
      Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = TextPrimary)
      Spacer(Modifier.width(8.dp))
      Text("فرێکرن و بەلاڤکرنا نویکرنێ", color = TextPrimary, fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
internal fun AppUpdatePromptDialog(
  updateConfig: AppUpdateConfig,
  currentVersionName: String,
  currentVersionCode: Int,
  isPreview: Boolean = false,
  onOpenDownload: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    properties =
      DialogProperties(
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
      ),
    containerColor = MidnightSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    icon = {
      Box(
        modifier =
          Modifier.size(54.dp)
            .clip(CircleShape)
            .background(ElectricCrimson.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.NewReleases,
          contentDescription = "App Update",
          tint = ElectricCrimson,
          modifier = Modifier.size(30.dp),
        )
      }
    },
    title = {
      Text(
        text = updateConfig.titleKu.ifBlank { "وەشانەکا نوو یا زافو تیڤی بەردەستە" },
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MidnightCardElevated,
          border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "نها: v$currentVersionName ($currentVersionCode)",
              style = MaterialTheme.typography.labelMedium,
              color = TextSecondary,
            )
            Text(
              text = "نوو: v${updateConfig.latestVersionName} (${updateConfig.latestVersionCode})",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = EmeraldLive,
            )
          }
        }

        if (updateConfig.releaseNotesKu.isNotBlank()) {
          Text(
            text = updateConfig.releaseNotesKu,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
          )
        }

        Text(
          text = "نویکرن ب کەیفا تە یە: ئەگەر تە دڤێت نها نویکە، یان دشێی پاشتر ژ بەشێ دەربارە (About) نویکەی.",
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onOpenDownload(updateConfig.downloadUrl) },
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
        modifier = Modifier.height(48.dp).testTag("app_update_download_button"),
      ) {
        Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = TextPrimary)
        Spacer(Modifier.width(6.dp))
        Text("نویکرن نها", color = TextPrimary, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp).testTag("app_update_later_button"),
      ) {
        Text(if (isPreview) "گرتن" else "نەخێر، پاشتر", color = TextSecondary)
      }
    },
  )
}

@Composable
internal fun AdminSocialAccountsCard(
  currentConfig: SocialAccountsConfig,
  isMutating: Boolean,
  onSaveSocialConfig: (SocialAccountsConfig) -> Unit,
) {
  var sectionTitleKu by remember { mutableStateOf(currentConfig.sectionTitleKu) }
  var instagram by remember { mutableStateOf(currentConfig.instagram) }
  var telegram by remember { mutableStateOf(currentConfig.telegram) }
  var tiktok by remember { mutableStateOf(currentConfig.tiktok) }
  var youtube by remember { mutableStateOf(currentConfig.youtube) }
  var facebook by remember { mutableStateOf(currentConfig.facebook) }
  var snapchat by remember { mutableStateOf(currentConfig.snapchat) }
  var xTwitter by remember { mutableStateOf(currentConfig.xTwitter) }
  var whatsappOrWebsite by remember { mutableStateOf(currentConfig.whatsappOrWebsite) }

  LaunchedEffect(currentConfig) {
    sectionTitleKu = currentConfig.sectionTitleKu
    instagram = currentConfig.instagram
    telegram = currentConfig.telegram
    tiktok = currentConfig.tiktok
    youtube = currentConfig.youtube
    facebook = currentConfig.facebook
    snapchat = currentConfig.snapchat
    xTwitter = currentConfig.xTwitter
    whatsappOrWebsite = currentConfig.whatsappOrWebsite
  }

  val draft =
    SocialAccountsConfig(
      sectionTitleKu = sectionTitleKu.trim().ifEmpty { "هەژمارێن سۆشیال میدیا" },
      instagram = instagram.trim(),
      telegram = telegram.trim(),
      tiktok = tiktok.trim(),
      youtube = youtube.trim(),
      facebook = facebook.trim(),
      snapchat = snapchat.trim(),
      xTwitter = xTwitter.trim(),
      whatsappOrWebsite = whatsappOrWebsite.trim(),
    )
  val allValuesSafe =
    listOf(
      draft.instagram,
      draft.telegram,
      draft.tiktok,
      draft.youtube,
      draft.facebook,
      draft.snapchat,
      draft.xTwitter,
      draft.whatsappOrWebsite,
    ).all { SocialAccountsConfigPayloads.isSafeValue(it) }
  val activeCount = draft.toResolvedList().size

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightCard,
      border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.45f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.AlternateEmail, contentDescription = null, tint = CyanSport)
            Text(
              text = "بەشێ ئەکاونت و سۆشیال میدیا",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }

          Surface(
            shape = RoundedCornerShape(50.dp),
            color = TealBadgeBg,
            border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.45f)),
          ) {
            Text(
              text = "$activeCount هەژمار",
              style = MaterialTheme.typography.labelSmall,
              color = EmeraldLive,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        Text(
          text = "ئەکاونت و لینکێن ل ڤێرێ دنڤیسی دێ ل بەشێ دەربارە (About) بۆ هەمی بکارهێنەران دیار بن. دشێی @username یان لینکێ تەمام (https://...) بنڤیسی.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightCard,
      border = BorderStroke(1.dp, GlassStroke),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = sectionTitleKu,
          onValueChange = { if (it.length <= 120) sectionTitleKu = it },
          label = { Text("سەردێرێ بەشێ هەژماران ل About") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_social_section_title"),
        )

        SocialFieldRow(
          platform = SocialPlatform.INSTAGRAM,
          value = instagram,
          onValueChange = { if (it.length <= 300) instagram = it },
          placeholder = "@z9foh27 یان https://instagram.com/...",
          tag = "admin_social_instagram",
        )
        SocialFieldRow(
          platform = SocialPlatform.TELEGRAM,
          value = telegram,
          onValueChange = { if (it.length <= 300) telegram = it },
          placeholder = "@z9fohtv یان https://t.me/...",
          tag = "admin_social_telegram",
        )
        SocialFieldRow(
          platform = SocialPlatform.TIKTOK,
          value = tiktok,
          onValueChange = { if (it.length <= 300) tiktok = it },
          placeholder = "@z9fohtv یان https://tiktok.com/@...",
          tag = "admin_social_tiktok",
        )
        SocialFieldRow(
          platform = SocialPlatform.YOUTUBE,
          value = youtube,
          onValueChange = { if (it.length <= 300) youtube = it },
          placeholder = "@z9fohtv یان https://youtube.com/...",
          tag = "admin_social_youtube",
        )
        SocialFieldRow(
          platform = SocialPlatform.FACEBOOK,
          value = facebook,
          onValueChange = { if (it.length <= 300) facebook = it },
          placeholder = "ناڤێ پەیجی یان https://facebook.com/...",
          tag = "admin_social_facebook",
        )
        SocialFieldRow(
          platform = SocialPlatform.SNAPCHAT,
          value = snapchat,
          onValueChange = { if (it.length <= 300) snapchat = it },
          placeholder = "@username یان https://snapchat.com/add/...",
          tag = "admin_social_snapchat",
        )
        SocialFieldRow(
          platform = SocialPlatform.X_TWITTER,
          value = xTwitter,
          onValueChange = { if (it.length <= 300) xTwitter = it },
          placeholder = "@z9foh27 یان https://x.com/...",
          tag = "admin_social_x",
        )
        SocialFieldRow(
          platform = SocialPlatform.WHATSAPP_WEB,
          value = whatsappOrWebsite,
          onValueChange = { if (it.length <= 300) whatsappOrWebsite = it },
          placeholder = "+964... یان https://...",
          tag = "admin_social_whatsapp_web",
        )

        if (!allValuesSafe) {
          Text(
            text = "تکایە بتنێ @username یان لینکێ دروست ب https:// بنڤیسە.",
            style = MaterialTheme.typography.bodySmall,
            color = AmberGold,
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedButton(
        onClick = {
          instagram = ""
          telegram = ""
          tiktok = ""
          youtube = ""
          facebook = ""
          snapchat = ""
          xTwitter = ""
          whatsappOrWebsite = ""
          onSaveSocialConfig(SocialAccountsConfig())
        },
        enabled = !isMutating,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CyanSport),
        modifier = Modifier.weight(1f).height(50.dp).testTag("admin_social_clear_button"),
      ) {
        Icon(Icons.Filled.Restore, contentDescription = null, tint = CyanSport)
        Spacer(Modifier.width(6.dp))
        Text("پاککرن", color = CyanSport)
      }

      Button(
        onClick = { onSaveSocialConfig(draft) },
        enabled = !isMutating && allValuesSafe,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
        modifier = Modifier.weight(1.6f).height(50.dp).testTag("admin_social_save_button"),
      ) {
        Icon(Icons.Filled.Save, contentDescription = null, tint = TextPrimary)
        Spacer(Modifier.width(6.dp))
        Text("پاشەکەوتکرن", color = TextPrimary, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
private fun SocialFieldRow(
  platform: SocialPlatform,
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  tag: String,
) {
  val accent = Color(platform.accentHex)
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(platform.label) },
    placeholder = { Text(placeholder, color = TextMuted, fontSize = 12.sp) },
    leadingIcon = {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.2f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier.padding(start = 8.dp),
      ) {
        Text(
          text = platform.shortTag,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = accent,
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
        )
      }
    },
    singleLine = true,
    isError = !SocialAccountsConfigPayloads.isSafeValue(value),
    colors = adminFieldColors(),
    modifier = Modifier.fillMaxWidth().testTag(tag),
  )
}


