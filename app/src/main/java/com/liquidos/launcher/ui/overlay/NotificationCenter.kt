package com.liquidos.launcher.ui.overlay

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidos.launcher.data.repository.NotificationRepoImpl
import com.liquidos.launcher.domain.model.LiquidNotification
import com.liquidos.launcher.domain.model.NotificationSummaryState
import com.liquidos.launcher.ui.components.LiquidGlassSurface
import com.liquidos.launcher.ui.theme.LiquidColors
import com.liquidos.launcher.ui.theme.LiquidTypography
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationCenterOverlay(
    summaryState: NotificationSummaryState,
    specularOffset: Offset,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val timeText = remember {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }
    var summaryExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LiquidColors.OverlayScrim.copy(alpha = 0.55f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = timeText,
                    color = Color.White,
                    fontSize = 70.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-1.5).sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidGlassSurface(
                        cornerRadius = 20.dp,
                        specularOffset = specularOffset,
                        modifier = Modifier.clickable { NotificationRepoImpl.clearAll() }
                    ) {
                        Text(
                            text = "✕",
                            style = LiquidTypography.cardTitle,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                    LiquidGlassSurface(
                        cornerRadius = 20.dp,
                        specularOffset = specularOffset,
                        modifier = Modifier.clickable { onDismiss() }
                    ) {
                        Text(
                            text = "Tutup",
                            style = LiquidTypography.cardTitle,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val hasAny = summaryState.urgentNotifications.isNotEmpty() ||
                summaryState.scheduledSummary.isNotEmpty()

            if (!hasAny) {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    specularOffset = specularOffset
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "Tidak ada notifikasi", style = LiquidTypography.cardTitle)
                        Text(
                            text = "Aktifkan Akses Notifikasi agar pesan, badge, dan balas cepat muncul di sini.",
                            style = LiquidTypography.cardBody
                        )
                        Text(
                            text = "Buka Pengaturan Akses Notifikasi →",
                            style = LiquidTypography.cardTitle.copy(color = LiquidColors.ConnectivityBlue),
                            modifier = Modifier.clickable {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            }
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(summaryState.urgentNotifications, key = { it.key }) { item ->
                        NotificationCard(
                            notification = item,
                            specularOffset = specularOffset,
                            onSendReply = { text ->
                                NotificationRepoImpl.sendInlineReply(context, item, text)
                            }
                        )
                    }

                    if (summaryState.scheduledSummary.isNotEmpty()) {
                        item(key = "scheduled_summary") {
                            ScheduledSummaryCard(
                                notifications = summaryState.scheduledSummary,
                                expanded = summaryExpanded,
                                specularOffset = specularOffset,
                                onToggleExpand = { summaryExpanded = !summaryExpanded }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    notification: LiquidNotification,
    specularOffset: Offset,
    onSendReply: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var replyText by remember { mutableStateOf("") }

    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        cornerRadius = 22.dp,
        specularOffset = specularOffset
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = notification.title,
                style = LiquidTypography.cardTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = notification.text,
                style = LiquidTypography.cardBody,
                maxLines = if (expanded) 6 else 2,
                overflow = TextOverflow.Ellipsis
            )

            AnimatedVisibility(visible = expanded && notification.replyAction != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        placeholder = { Text("Balas cepat...", style = LiquidTypography.cardBody) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(LiquidColors.ConnectivityBlue)
                            .clickable {
                                if (replyText.isNotBlank()) {
                                    onSendReply(replyText)
                                    replyText = ""
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(text = "Kirim", style = LiquidTypography.cardTitle)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduledSummaryCard(
    notifications: List<LiquidNotification>,
    expanded: Boolean,
    specularOffset: Offset,
    onToggleExpand: () -> Unit
) {
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleExpand() },
        cornerRadius = 22.dp,
        specularOffset = specularOffset
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Ringkasan Terjadwal", style = LiquidTypography.cardTitle)
                Text(
                    text = "${notifications.size} notifikasi",
                    style = LiquidTypography.cardBody
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    notifications.forEach { n ->
                        Text(
                            text = "• ${n.title}: ${n.text}",
                            style = LiquidTypography.cardBody,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
