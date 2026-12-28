package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppIconsConfigPayloads
import com.example.model.AppIconGroup
import com.example.model.AppIconPresets
import com.example.model.AppIconSlot
import com.example.model.AppIconsConfig
import com.example.model.ChannelCategory
import com.example.model.CustomChannelPackage
import com.example.model.DynamicAppIcon
import com.example.model.DynamicBrandLogo
import com.example.model.TvChannel
import com.example.ui.components.CategoryPackageLogoBadge
import com.example.ui.components.ChannelEmblem
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanSport
import com.example.ui.theme.ElectricCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class AdminIconsSubTab(val labelKu: String) {
  CATEGORIES("لۆگۆیێن پاکێجان"),
  ALL_SLOTS("هەمی ئایکۆن"),
  NAVIGATION("سەرەکی و مینیۆ"),
  CHANNEL_LOGOS("لۆگۆیێن کەناڵان"),
}

@Composable
internal fun AdminIconsEditorSection(
  currentConfig: AppIconsConfig,
  allChannels: List<TvChannel>,
  builtInPackageOverrides: Map<ChannelCategory, CustomChannelPackage> = emptyMap(),
  isMutating: Boolean,
  onSaveIconsConfig: (AppIconsConfig) -> Unit,
  onUpdateChannelLogo: (TvChannel, String?) -> Unit,
) {
  var draftConfig by remember { mutableStateOf(currentConfig) }
  var selectedSubTab by remember { mutableStateOf(AdminIconsSubTab.CATEGORIES) }
  var channelQuery by remember { mutableStateOf("") }
  var activeSlotPicker by remember { mutableStateOf<AppIconSlot?>(null) }
  var channelLogoTarget by remember { mutableStateOf<TvChannel?>(null) }
  var showResetConfirm by remember { mutableStateOf(false) }

  LaunchedEffect(currentConfig) {
    draftConfig = currentConfig
  }

  val hasUnsavedChanges = draftConfig != currentConfig

  val displayedSlots =
    remember(selectedSubTab) {
      val activeSlots = AppIconSlot.entries.filter { it != AppIconSlot.NAV_LIBRARY }
      when (selectedSubTab) {
        AdminIconsSubTab.ALL_SLOTS -> activeSlots
        AdminIconsSubTab.NAVIGATION ->
          activeSlots.filter {
            it.group == AppIconGroup.BRAND_AND_TOP || it.group == AppIconGroup.NAVIGATION
          }
        AdminIconsSubTab.CATEGORIES ->
          activeSlots.filter { it.group == AppIconGroup.CATEGORIES }
        AdminIconsSubTab.CHANNEL_LOGOS -> emptyList()
      }
    }

  val filteredChannels =
    remember(allChannels, channelQuery) {
      val q = channelQuery.trim().lowercase()
      if (q.isEmpty()) allChannels
      else allChannels.filter {
        it.name.lowercase().contains(q) || it.nameKu.lowercase().contains(q)
      }
    }

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Summary & Action Header Card
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MidnightCard,
      border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.5f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = NeonPurple.copy(alpha = 0.18f),
            modifier = Modifier.size(42.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Palette,
                contentDescription = null,
                tint = NeonPurple,
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "گوهۆڕینا هەمی ئایکۆنێن بەرنامەی",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = TextPrimary,
            )
            Text(
              text = "ئایکۆنێن ئامادە یان لینکێ وێنەی (URL) بۆ هەر بەشەکێ دابنێ.",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
        }

        // Sub-tabs
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(AdminIconsSubTab.entries) { subTab ->
            val selected = selectedSubTab == subTab
            Surface(
              shape = RoundedCornerShape(50.dp),
              color = if (selected) NeonPurple else MidnightSurface,
              border = BorderStroke(1.dp, if (selected) NeonPurple else GlassStroke),
              modifier =
                Modifier.height(48.dp)
                  .clip(RoundedCornerShape(50.dp))
                  .clickable { selectedSubTab = subTab }
                  .testTag("admin_icons_tab_${subTab.name.lowercase()}"),
            ) {
              Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                Text(
                  text = subTab.labelKu,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (selected) Color.White else TextSecondary,
                )
              }
            }
          }
        }

        if (selectedSubTab != AdminIconsSubTab.CHANNEL_LOGOS) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = { onSaveIconsConfig(draftConfig) },
              enabled = !isMutating && hasUnsavedChanges,
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = EmeraldLive,
                  disabledContainerColor = EmeraldLive.copy(alpha = 0.25f),
                ),
              modifier = Modifier.weight(1f).height(48.dp).testTag("admin_icons_save_button"),
            ) {
              Icon(Icons.Filled.Save, contentDescription = null, tint = MidnightBg, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (hasUnsavedChanges) "پاشەکەوتکرنا گوهۆڕینان" else "پاشەکەوتکریە",
                color = MidnightBg,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            OutlinedButton(
              onClick = { showResetConfirm = true },
              enabled = !isMutating && draftConfig.customizedCount() > 0,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.55f)),
              modifier = Modifier.height(48.dp).testTag("admin_icons_reset_all_button"),
            ) {
              Icon(Icons.Filled.Restore, contentDescription = "Reset all", tint = AmberGold, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("بنەڕەت", color = AmberGold)
            }
          }
        }
      }
    }

    if (selectedSubTab == AdminIconsSubTab.CHANNEL_LOGOS) {
      OutlinedTextField(
        value = channelQuery,
        onValueChange = { channelQuery = it },
        placeholder = { Text("لێگەریان ل ناڤ کەناڵان...", color = TextMuted) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CyanSport) },
        trailingIcon = {
          if (channelQuery.isNotEmpty()) {
            IconButton(
              onClick = { channelQuery = "" },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextSecondary)
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = adminFieldColors(),
        modifier = Modifier.fillMaxWidth().testTag("admin_icons_channel_search"),
      )

      filteredChannels.forEach { channel ->
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MidnightCard,
          border = BorderStroke(1.dp, GlassStroke),
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .clickable(enabled = !isMutating) { channelLogoTarget = channel }
              .testTag("admin_channel_logo_row_${channel.id}"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            ChannelEmblem(channel = channel, sizeDp = 46)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = channel.nameKu,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = channel.logoUrl?.takeIf { it.isNotBlank() } ?: "لۆگۆیا ئاسایی (حرف/ڕەنگ)",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = CyanSport.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.45f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Filled.Edit, contentDescription = null, tint = CyanSport, modifier = Modifier.size(15.dp))
                Text("گوهۆڕین", style = MaterialTheme.typography.labelSmall, color = CyanSport)
              }
            }
          }
        }
      }
    } else {
      displayedSlots.forEach { slot ->
        val currentSpec = slot.readFrom(draftConfig)
        val isCustomized = currentSpec.isNotBlank()
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MidnightCard,
          border = BorderStroke(1.dp, if (isCustomized) NeonPurple.copy(alpha = 0.55f) else GlassStroke),
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .clickable(enabled = !isMutating) { activeSlotPicker = slot }
              .testTag("admin_icon_slot_${slot.key}"),
        ) {
          val categoryForSlot = remember(slot) { slot.toChannelCategory() }
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (categoryForSlot != null) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, if (isCustomized) NeonPurple else GlassStroke),
                modifier = Modifier.size(width = 58.dp, height = 44.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  CategoryPackageLogoBadge(
                    category = categoryForSlot,
                    allChannels = allChannels,
                    iconsConfig = draftConfig,
                    builtInPackageOverrides = builtInPackageOverrides,
                    width = 42.dp,
                    height = 28.dp,
                    cornerRadius = 6.dp,
                  )
                }
              }
            } else {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, if (isCustomized) NeonPurple else GlassStroke),
                modifier = Modifier.size(48.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  if (slot == AppIconSlot.APP_LOGO) {
                    DynamicBrandLogo(
                      logoUrl = currentSpec,
                      modifier = Modifier.fillMaxSize().padding(4.dp),
                    )
                  } else {
                    DynamicAppIcon(
                      spec = currentSpec,
                      defaultIcon = slot.defaultIcon,
                      contentDescription = slot.titleKu,
                      tint = if (isCustomized) NeonPurple else TextPrimary,
                      size = 24.dp,
                    )
                  }
                }
              }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = slot.titleKu,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = slot.subtitleKu,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = AppIconPresets.describeSpec(currentSpec),
                style = MaterialTheme.typography.labelSmall,
                color = if (isCustomized) CyanSport else TextSecondary,
              )
            }

            if (isCustomized) {
              IconButton(
                onClick = { draftConfig = slot.writeTo(draftConfig, "") },
                enabled = !isMutating,
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Filled.Restore,
                  contentDescription = "Reset icon",
                  tint = AmberGold,
                  modifier = Modifier.size(20.dp),
                )
              }
            }

            IconButton(
              onClick = { activeSlotPicker = slot },
              enabled = !isMutating,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Edit icon",
                tint = CyanSport,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    }
  }

  val slotTarget = activeSlotPicker
  if (slotTarget != null) {
    AdminIconSlotPickerDialog(
      slot = slotTarget,
      currentValue = slotTarget.readFrom(draftConfig),
      currentConfig = draftConfig,
      allChannels = allChannels,
      onDismiss = { activeSlotPicker = null },
      onApply = { newValue ->
        val updated = slotTarget.writeTo(draftConfig, newValue)
        draftConfig = updated
        activeSlotPicker = null
        onSaveIconsConfig(updated)
      },
    )
  }

  val logoChannel = channelLogoTarget
  if (logoChannel != null) {
    AdminQuickChannelLogoDialog(
      channel = logoChannel,
      onDismiss = { channelLogoTarget = null },
      onSaveLogo = { newLogoUrl ->
        onUpdateChannelLogo(logoChannel, newLogoUrl)
        channelLogoTarget = null
      },
    )
  }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      containerColor = MidnightSurface,
      titleContentColor = TextPrimary,
      textContentColor = TextSecondary,
      title = { Text("زڤڕاندنا هەمی ئایکۆنان؟", style = MaterialTheme.typography.titleLarge) },
      text = {
        Text(
          text = "ئەرێ تە دڤێت هەمی ئایکۆنێن بەرنامەی بزڤڕینیە بارێ بنەڕەت؟",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showResetConfirm = false
            val resetConfig = AppIconsConfig()
            draftConfig = resetConfig
            onSaveIconsConfig(resetConfig)
          },
          colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
          modifier = Modifier.height(48.dp),
        ) {
          Text("بەلێ، بزڤڕینە", color = MidnightBg, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showResetConfirm = false },
          modifier = Modifier.height(48.dp),
        ) {
          Text("نەخێر", color = TextSecondary)
        }
      },
    )
  }
}

@Composable
private fun AdminIconSlotPickerDialog(
  slot: AppIconSlot,
  currentValue: String,
  currentConfig: AppIconsConfig,
  allChannels: List<TvChannel>,
  onDismiss: () -> Unit,
  onApply: (String) -> Unit,
) {
  val categoryForSlot = remember(slot) { slot.toChannelCategory() }
  var useUrlMode by remember(slot) {
    mutableStateOf(
      slot.isLogoImageOnly ||
        AppIconPresets.isImageUrl(currentValue) ||
        (categoryForSlot != null && !currentValue.startsWith("icon:"))
    )
  }
  var selectedPresetSpec by remember(slot) {
    mutableStateOf(if (currentValue.startsWith("icon:")) currentValue else "")
  }
  var imageUrlInput by remember(slot) {
    mutableStateOf(if (AppIconPresets.isImageUrl(currentValue)) currentValue else "")
  }
  var urlError by remember { mutableStateOf<String?>(null) }

  val livePreviewSpec = if (useUrlMode) imageUrlInput.trim() else selectedPresetSpec
  val previewConfig =
    remember(currentConfig, slot, livePreviewSpec) {
      slot.writeTo(currentConfig, livePreviewSpec)
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
    modifier = Modifier.fillMaxWidth(0.94f),
    containerColor = MidnightSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = slot.titleKu, style = MaterialTheme.typography.titleLarge)
        Text(text = slot.subtitleKu, style = MaterialTheme.typography.bodySmall, color = TextMuted)
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (categoryForSlot != null) {
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Surface(
              shape = RoundedCornerShape(50.dp),
              color = NeonPurple,
              border = BorderStroke(1.5.dp, CyanSport),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                CategoryPackageLogoBadge(
                  category = categoryForSlot,
                  allChannels = allChannels,
                  iconsConfig = previewConfig,
                  width = 34.dp,
                  height = 24.dp,
                  cornerRadius = 5.dp,
                )
                Text(
                  text = categoryForSlot.labelKu,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
            }
          }
        }

        if (!slot.isLogoImageOnly) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (useUrlMode) NeonPurple else MidnightCard,
              border = BorderStroke(1.dp, if (useUrlMode) NeonPurple else GlassStroke),
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { useUrlMode = true },
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text("وێنە ب لینک (URL)", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
              }
            }
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (!useUrlMode) NeonPurple else MidnightCard,
              border = BorderStroke(1.dp, if (!useUrlMode) NeonPurple else GlassStroke),
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { useUrlMode = false },
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text("ئایکۆنێن ئامادە", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }

        if (useUrlMode) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (categoryForSlot == null) {
              Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                  shape = RoundedCornerShape(18.dp),
                  color = MidnightCardElevated,
                  border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.5f)),
                  modifier = Modifier.size(72.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    if (slot == AppIconSlot.APP_LOGO) {
                      DynamicBrandLogo(
                        logoUrl = imageUrlInput,
                        modifier = Modifier.fillMaxSize().padding(6.dp),
                      )
                    } else {
                      DynamicAppIcon(
                        spec = imageUrlInput,
                        defaultIcon = slot.defaultIcon,
                        contentDescription = slot.titleKu,
                        tint = TextPrimary,
                        size = 42.dp,
                      )
                    }
                  }
                }
              }
            }

            OutlinedTextField(
              value = imageUrlInput,
              onValueChange = {
                imageUrlInput = it
                urlError = null
              },
              label = { Text("لینکێ وێنەی (https://... PNG / JPG / WebP)") },
              leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null, tint = CyanSport) },
              singleLine = true,
              colors = adminFieldColors(),
              modifier = Modifier.fillMaxWidth().testTag("admin_icon_url_input"),
            )
            if (urlError != null) {
              Text(
                text = urlError!!,
                color = ElectricCrimson,
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        } else {
          LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp),
          ) {
            items(items = AppIconPresets.items, key = { it.key }) { preset ->
              val specKey = "icon:${preset.key}"
              val selected = selectedPresetSpec == specKey
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (selected) NeonPurple.copy(alpha = 0.28f) else MidnightCard,
                border = BorderStroke(1.5.dp, if (selected) NeonPurple else GlassStroke),
                modifier =
                  Modifier.height(62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { selectedPresetSpec = specKey }
                    .testTag("icon_preset_${preset.key}"),
              ) {
                Column(
                  modifier = Modifier.fillMaxSize().padding(4.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center,
                ) {
                  Icon(
                    imageVector = preset.icon,
                    contentDescription = preset.label,
                    tint = if (selected) Color.White else TextSecondary,
                    modifier = Modifier.size(24.dp),
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = preset.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (selected) Color.White else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (useUrlMode) {
            val clean = com.example.model.normalizeHttpUrlInput(imageUrlInput)
            if (clean.isNotEmpty() && !AppIconsConfigPayloads.isSafeLogoUrl(clean)) {
              urlError = "پێدڤیە لینک ب https:// یان http:// دەستپێبکەت"
              return@Button
            }
            onApply(clean)
          } else {
            onApply(selectedPresetSpec)
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
        modifier = Modifier.height(48.dp).testTag("admin_icon_apply_button"),
      ) {
        Text("پاشەکەوتکرن", color = MidnightBg, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        TextButton(
          onClick = { onApply("") },
          modifier = Modifier.height(48.dp),
        ) {
          Text("بنەڕەت", color = AmberGold)
        }
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.height(48.dp),
        ) {
          Text("لابردن", color = TextSecondary)
        }
      }
    },
  )
}

@Composable
private fun AdminQuickChannelLogoDialog(
  channel: TvChannel,
  onDismiss: () -> Unit,
  onSaveLogo: (String?) -> Unit,
) {
  var logoInput by remember(channel) { mutableStateOf(channel.logoUrl.orEmpty()) }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = {
      Text(
        text = "لۆگۆیا ${channel.nameKu}",
        style = MaterialTheme.typography.titleLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          ChannelEmblem(
            channel = channel.copy(logoUrl = logoInput.trim().takeIf { it.isNotEmpty() }),
            sizeDp = 68,
          )
        }
        OutlinedTextField(
          value = logoInput,
          onValueChange = {
            logoInput = it
            errorText = null
          },
          label = { Text("لینکێ لۆگۆیا کەناڵی (https://...)") },
          leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null, tint = CyanSport) },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_quick_channel_logo_input"),
        )
        if (errorText != null) {
          Text(text = errorText!!, color = ElectricCrimson, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val clean = com.example.model.normalizeHttpUrlInput(logoInput)
          if (clean.isNotEmpty() && !AppIconsConfigPayloads.isSafeLogoUrl(clean)) {
            errorText = "لینک دڤێت ب https:// یان http:// دەستپێبکەت"
            return@Button
          }
          onSaveLogo(clean.takeIf { it.isNotEmpty() })
        },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
        modifier = Modifier.height(48.dp),
      ) {
        Text("پاشەکەوتکرن", color = MidnightBg, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        TextButton(
          onClick = { onSaveLogo(null) },
          modifier = Modifier.height(48.dp),
        ) {
          Text("لابردنا لۆگۆی", color = AmberGold)
        }
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.height(48.dp),
        ) {
          Text("نەخێر", color = TextSecondary)
        }
      }
    },
  )
}
