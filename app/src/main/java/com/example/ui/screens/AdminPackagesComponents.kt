package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CustomPackageFirestorePayloads
import com.example.model.AppLanguage
import com.example.model.ChannelCategory
import com.example.model.ChannelCategoryOrder
import com.example.model.CustomChannelPackage
import com.example.model.TvChannel
import com.example.model.localizedLabel
import com.example.model.normalizeHttpUrlInput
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun AdminPackageBadge(
  nameKu: String,
  nameEn: String,
  logoUrl: String?,
  accentColorHex: Long,
  sizeDp: Int = 46,
) {
  val accent = Color(accentColorHex)
  val initials =
    remember(nameEn, nameKu) {
      val src = nameEn.trim().ifBlank { nameKu.trim() }
      src.take(2).uppercase().ifBlank { "PK" }
    }
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = accent.copy(alpha = 0.2f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
    modifier = Modifier.size(sizeDp.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      if (!logoUrl.isNullOrBlank()) {
        AsyncImage(
          model = logoUrl,
          contentDescription = nameKu,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
        )
      } else {
        Text(
          text = initials,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = Color.White,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
internal fun AdminCustomPackageRowCard(
  pkg: CustomChannelPackage,
  channelCount: Int,
  isMutating: Boolean,
  isBuiltIn: Boolean = false,
  hasBuiltInOverride: Boolean = false,
  onManageChannels: () -> Unit,
  onToggleStatus: () -> Unit,
  onEdit: () -> Unit,
  onRequestDelete: () -> Unit,
) {
  val isPublished = pkg.status == "published"
  val statusColor = if (isPublished) EmeraldLive else AmberGold
  val accent = Color(pkg.accentColorHex)

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().testTag("admin_package_row_${pkg.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = !isMutating) { onEdit() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AdminPackageBadge(
          nameKu = pkg.nameKu,
          nameEn = pkg.nameEn,
          logoUrl = pkg.logoUrl,
          accentColorHex = pkg.accentColorHex,
          sizeDp = 50,
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = pkg.nameKu,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = if (isBuiltIn) Color.White.copy(alpha = 0.08f) else CyanSport.copy(alpha = 0.16f),
            ) {
              Text(
                text =
                  when {
                    isBuiltIn && hasBuiltInOverride -> "بنەڕەت • دەستکاریکری"
                    isBuiltIn -> "بنەڕەت"
                    else -> "تایبەت"
                  },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (isBuiltIn && !hasBuiltInOverride) TextSecondary else CyanSport,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
          Text(
            text = "${pkg.nameEn} • ڕیزبەندی #${pkg.sortOrder}",
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier = Modifier.size(8.dp).clip(CircleShape).background(accent),
            )
            Text(
              text = "$channelCount کەناڵ د ناڤ دا",
              style = MaterialTheme.typography.labelSmall,
              color = CyanSport,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = statusColor.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
        ) {
          Text(
            text = if (isPublished) "بەلاڤکری" else "ڤەشارتی",
            style = MaterialTheme.typography.labelSmall,
            color = statusColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onManageChannels,
          enabled = !isMutating,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, CyanSport.copy(alpha = 0.55f)),
          modifier = Modifier.height(48.dp).testTag("admin_pkg_channels_${pkg.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.LiveTv,
            contentDescription = null,
            tint = CyanSport,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "کەناڵێن پاکێجی ($channelCount)",
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
          IconButton(
            onClick = onToggleStatus,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_pkg_toggle_${pkg.id}"),
          ) {
            Icon(
              imageVector = if (isPublished) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
              contentDescription = "Toggle visibility ${pkg.nameKu}",
              tint = statusColor,
            )
          }
          IconButton(
            onClick = onEdit,
            enabled = !isMutating,
            modifier = Modifier.testTag("admin_pkg_edit_${pkg.id}"),
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = "Edit ${pkg.nameKu}",
              tint = CyanSport,
            )
          }
          if (!isBuiltIn || hasBuiltInOverride) {
            IconButton(
              onClick = onRequestDelete,
              enabled = !isMutating,
              modifier = Modifier.testTag("admin_pkg_delete_${pkg.id}"),
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = if (isBuiltIn) "Reset ${pkg.nameKu}" else "Delete ${pkg.nameKu}",
                tint = if (isBuiltIn) AmberGold else ElectricCrimson,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun AdminBuiltInPackagesOverviewCard(
  allChannels: List<TvChannel>,
  categoryOrderCsv: String,
) {
  val ordered = remember(categoryOrderCsv) { ChannelCategoryOrder.resolve(categoryOrderCsv) }
  val counts = remember(allChannels) { allChannels.groupingBy { it.category }.eachCount() }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, GlassStroke),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Layers,
          contentDescription = null,
          tint = AmberGold,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = "پاکێجێن بنەڕەت یێن بەرنامەی (${ordered.size})",
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )
      }
      Text(
        text = "بۆ گوهۆڕینا ڕیزبەندیا پاکێجێن بنەڕەت، بڕۆ بەشێ «ڕێکخستن».",
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
        color = TextSecondary,
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ordered.chunked(2).forEach { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            pair.forEach { cat ->
              val cnt = counts[cat] ?: 0
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MidnightSurface,
                border = BorderStroke(1.dp, GlassStroke),
                modifier = Modifier.weight(1f),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = cat.labelKu,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ElectricCrimson.copy(alpha = 0.16f),
                  ) {
                    Text(
                      text = "$cnt",
                      style = MaterialTheme.typography.labelSmall,
                      color = AmberGold,
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                  }
                }
              }
            }
            if (pair.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun AdminPackageEditorDialog(
  initialPackage: CustomChannelPackage?,
  defaultSortOrder: Int,
  onDismiss: () -> Unit,
  onSave: (
    nameKu: String,
    nameEn: String,
    logoUrl: String?,
    accentColorHex: Long,
    sortOrder: Int,
    status: String,
  ) -> Unit,
) {
  var nameKu by remember(initialPackage?.id) { mutableStateOf(initialPackage?.nameKu ?: "") }
  var nameEn by remember(initialPackage?.id) { mutableStateOf(initialPackage?.nameEn ?: "") }
  var logoUrl by remember(initialPackage?.id) { mutableStateOf(initialPackage?.logoUrl ?: "") }
  var sortOrderText by remember(initialPackage?.id) {
    mutableStateOf((initialPackage?.sortOrder ?: defaultSortOrder).toString())
  }
  var accentColorHex by remember(initialPackage?.id) {
    mutableLongStateOf(initialPackage?.accentColorHex ?: 0xFFFF2E4CL)
  }
  var status by remember(initialPackage?.id) { mutableStateOf(initialPackage?.status ?: "published") }

  val isBuiltInPkg =
    remember(initialPackage?.id) {
      ChannelCategoryOrder.builtInCategoryFromPackageId(initialPackage?.id) != null
    }
  val cleanNameKu = nameKu.trim().ifBlank { nameEn.trim() }
  val cleanNameEn = nameEn.trim().ifBlank { cleanNameKu }
  val cleanLogo = normalizeHttpUrlInput(logoUrl)
  val parsedOrder = sortOrderText.trim().toIntOrNull()?.coerceIn(0, 10000) ?: 10
  val isNameValid = cleanNameKu.length in 1..60 && cleanNameEn.length in 1..60
  val isLogoValid = cleanLogo.isEmpty() || CustomPackageFirestorePayloads.isValidHttpUrl(cleanLogo)
  val isFormValid = isNameValid && isLogoValid

  val accentPalette =
    remember(initialPackage?.accentColorHex) {
      val base =
        listOf(
          0xFFFF2E4CL,
          0xFF10B981L,
          0xFF06B6D4L,
          0xFFFFBE3DL,
          0xFF6366F1L,
          0xFFEC4899L,
        )
      val initialHex = initialPackage?.accentColorHex
      if (initialHex != null && initialHex !in base) listOf(initialHex) + base.dropLast(1) else base
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextPrimary,
    title = {
      Text(
        text =
          when {
            initialPackage == null -> "زیادکرنا پاکێجێ نوو"
            isBuiltInPkg -> "دەستکاریکرنا پاکێجێ بنەڕەت"
            else -> "دەستکاریکرنا پاکێجی"
          },
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Live preview card
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MidnightCard,
          border = BorderStroke(1.dp, Color(accentColorHex).copy(alpha = 0.55f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AdminPackageBadge(
              nameKu = cleanNameKu.ifBlank { "پاکێج" },
              nameEn = cleanNameEn.ifBlank { "PK" },
              logoUrl = cleanLogo.takeIf { isLogoValid && it.isNotEmpty() },
              accentColorHex = accentColorHex,
              sizeDp = 46,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = cleanNameKu.ifBlank { "ناڤێ پاکێجی" },
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = cleanNameEn.ifBlank { "Package Preview" },
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        OutlinedTextField(
          value = nameKu,
          onValueChange = { if (it.length <= 60) nameKu = it },
          label = { Text("ناڤێ پاکێجی ب کوردی (مثال: سپۆرتا کوردی)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_pkg_input_name_ku"),
        )

        OutlinedTextField(
          value = nameEn,
          onValueChange = { if (it.length <= 60) nameEn = it },
          label = { Text("ناڤ ب ئینگلیزی / کورت (مثال: Kurd Sports)") },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_pkg_input_name_en"),
        )

        OutlinedTextField(
          value = logoUrl,
          onValueChange = { if (it.length <= 1000) logoUrl = it },
          label = { Text("لینکێ لۆگۆی (نەپێدڤی یە - https://...)") },
          singleLine = true,
          isError = cleanLogo.isNotEmpty() && !isLogoValid,
          trailingIcon = {
            if (logoUrl.isNotEmpty()) {
              IconButton(onClick = { logoUrl = "" }) {
                Icon(Icons.Filled.Close, contentDescription = "Clear logo URL", tint = TextSecondary)
              }
            }
          },
          supportingText =
            if (cleanLogo.isNotEmpty() && !isLogoValid) {
              { Text("تکایە لینکەکێ دروست بنڤیسە ب http:// یان https://", color = ElectricCrimson) }
            } else null,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_pkg_input_logo_url"),
        )

        OutlinedTextField(
          value = sortOrderText,
          onValueChange = { txt -> if (txt.length <= 5 && txt.all { it.isDigit() }) sortOrderText = txt },
          label = { Text("ڕیزبەندی (0 - 10000)") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_pkg_input_sort_order"),
        )

        Text(
          text = "ڕەنگێ پاکێجی • Color",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          accentPalette.forEach { hex ->
            val selected = accentColorHex == hex
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(Color(hex))
                  .clickable { accentColorHex = hex },
            ) {
              if (selected) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = "Selected color",
                  tint = MidnightBg,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }

        StatusSelectorRow(
          status = status,
          onSelectStatus = { status = it },
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            cleanNameKu,
            cleanNameEn,
            cleanLogo.ifEmpty { null },
            accentColorHex,
            parsedOrder,
            status,
          )
        },
        enabled = isFormValid,
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
        modifier = Modifier.height(48.dp).testTag("admin_save_package_button"),
      ) {
        Text("پاشەکەوتکرن", color = TextPrimary)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.height(48.dp),
      ) {
        Text("هەڵوەشاندن", color = TextSecondary)
      }
    },
  )
}

@Composable
internal fun ManagePackageChannelsDialog(
  pkg: CustomChannelPackage,
  allChannels: List<TvChannel>,
  builtInPackageOverrides: Map<ChannelCategory, CustomChannelPackage> = emptyMap(),
  isMutating: Boolean,
  onToggleChannelAssignment: (TvChannel, assign: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  val filtered =
    remember(allChannels, searchQuery, pkg.id) {
      val q = searchQuery.trim().lowercase()
      val base =
        if (q.isEmpty()) allChannels
        else allChannels.filter {
          it.name.lowercase().contains(q) || it.nameKu.lowercase().contains(q)
        }
      base.sortedByDescending { it.belongsToPackage(pkg.id) }
    }
  val assignedCount = remember(allChannels, pkg.id) { allChannels.count { it.belongsToPackage(pkg.id) } }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightSurface,
    titleContentColor = TextPrimary,
    textContentColor = TextPrimary,
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "کەناڵێن پاکێجێ «${pkg.nameKu}»",
          style = MaterialTheme.typography.titleLarge,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "$assignedCount کەناڵ د ڤی پاکێجی دا هەنە",
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
          color = CyanSport,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("لێگەریان د ناڤ کەناڵان دا...", color = TextMuted) },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricCrimson) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextSecondary)
              }
            }
          },
          singleLine = true,
          colors = adminFieldColors(),
          modifier = Modifier.fillMaxWidth().testTag("admin_pkg_channels_search"),
        )

        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(items = filtered, key = { it.id }) { ch ->
            val assigned = ch.belongsToPackage(pkg.id)
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (assigned) ElectricCrimson.copy(alpha = 0.14f) else MidnightCardElevated,
              border = BorderStroke(1.dp, if (assigned) ElectricCrimson.copy(alpha = 0.6f) else GlassStroke),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable(enabled = !isMutating) {
                    onToggleChannelAssignment(ch, !assigned)
                  },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Checkbox(
                  checked = assigned,
                  enabled = !isMutating,
                  onCheckedChange = { checked -> onToggleChannelAssignment(ch, checked) },
                  colors =
                    CheckboxDefaults.colors(
                      checkedColor = ElectricCrimson,
                      uncheckedColor = TextMuted,
                      checkmarkColor = Color.White,
                    ),
                )
                ChannelEmblem(channel = ch, sizeDp = 36)
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = ch.nameKu,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${ch.name} • ${ch.category.localizedLabel(AppLanguage.BADINI, builtInPackageOverrides)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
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
        onClick = onDismiss,
        colors = ButtonDefaults.buttonColors(containerColor = ElectricCrimson),
        modifier = Modifier.height(48.dp),
      ) {
        Text("تەمام", color = TextPrimary)
      }
    },
  )
}
