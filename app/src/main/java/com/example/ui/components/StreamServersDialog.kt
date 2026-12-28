package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.model.StreamServerOption

private val ServerGlassBg = Color(0xE61A1C24)
private val ServerGlassBorder = Color(0x40FFFFFF)
private val ServerRedAccent = Color(0xFFE50914)
private val ServerRedBright = Color(0xFFFF1E27)
private val ServerSelectedBg = Color(0x6B741118)
private val ServerUnselectedBg = Color(0x28FFFFFF)
private val ServerUnselectedBorder = Color(0x47FFFFFF)
private val ServerUnselectedBadgeBg = Color(0x5A757C8A)

private fun serversSubtitleFor(language: AppLanguage, count: Int): String =
  when (language) {
    AppLanguage.BADINI -> "$count سێرڤەرێن بەردەست"
    AppLanguage.SORANI -> "$count سێرڤەری بەردەست"
    AppLanguage.ARABIC -> "$count سيرفرات متاحة"
    AppLanguage.ENGLISH -> "$count available stream servers"
  }

@Composable
fun StreamServersDialog(
  language: AppLanguage,
  servers: List<StreamServerOption>,
  selectedServerId: String,
  onSelectServer: (StreamServerOption) -> Unit,
  onDismiss: () -> Unit,
) {
  val subtitle = remember(language, servers.size) { serversSubtitleFor(language, servers.size) }

  Dialog(
    onDismissRequest = onDismiss,
    properties =
      DialogProperties(
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
        usePlatformDefaultWidth = false,
      ),
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = ServerGlassBg,
      border = BorderStroke(1.dp, ServerGlassBorder),
      tonalElevation = 10.dp,
      shadowElevation = 24.dp,
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .widthIn(max = 540.dp)
          .testTag("player_servers_dialog"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f),
          ) {
            Surface(
              shape = CircleShape,
              color = ServerRedAccent.copy(alpha = 0.22f),
              border = BorderStroke(1.dp, ServerRedAccent.copy(alpha = 0.72f)),
              modifier = Modifier.size(44.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.Dns,
                  contentDescription = null,
                  tint = ServerRedBright,
                  modifier = Modifier.size(22.dp),
                )
              }
            }

            Column {
              Text(
                text =
                  when (language) {
                    AppLanguage.ARABIC -> "السيرفرات"
                    AppLanguage.BADINI, AppLanguage.SORANI -> "سێرڤەر"
                    AppLanguage.ENGLISH -> "Servers"
                  },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 21.sp),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = Color(0xFFC7CCD6),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Surface(
            shape = CircleShape,
            color = Color(0x30FFFFFF),
            border = BorderStroke(1.dp, Color(0x45FFFFFF)),
            modifier =
              Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onDismiss)
                .testTag("servers_dialog_close_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close",
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 310.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          itemsIndexed(servers, key = { _, item -> item.id }) { index, server ->
            val selected = server.id == selectedServerId
            var isFocused by remember { mutableStateOf(false) }

            Surface(
              shape = RoundedCornerShape(20.dp),
              color =
                when {
                  selected -> ServerSelectedBg
                  isFocused -> Color(0x3FFFFFFF)
                  else -> ServerUnselectedBg
                },
              border =
                BorderStroke(
                  width = if (selected || isFocused) 1.5.dp else 1.dp,
                  color =
                    when {
                      selected -> ServerRedAccent
                      isFocused -> Color.White.copy(alpha = 0.85f)
                      else -> ServerUnselectedBorder
                    },
                ),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .heightIn(min = 66.dp)
                  .clip(RoundedCornerShape(20.dp))
                  .onFocusChanged { isFocused = it.isFocused }
                  .clickable(role = Role.Button) { onSelectServer(server) }
                  .testTag("server_option_card_${index + 1}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(14.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) ServerRedAccent else ServerUnselectedBadgeBg,
                    modifier = Modifier.size(40.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = "S${index + 1}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                        color = Color.White,
                      )
                    }
                  }

                  Text(
                    text = server.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.5.sp),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                }

                if (selected) {
                  Surface(
                    shape = CircleShape,
                    color = ServerRedAccent,
                    modifier = Modifier.size(28.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
