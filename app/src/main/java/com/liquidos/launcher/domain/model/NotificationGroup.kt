package com.liquidos.launcher.domain.model

import android.app.PendingIntent
import android.app.RemoteInput

data class InlineReplyAction(
    val pendingIntent: PendingIntent,
    val remoteInput: RemoteInput
)

data class LiquidNotification(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val timestamp: Long,
    val groupKey: String?,
    val isUrgent: Boolean,
    val replyAction: InlineReplyAction? = null
)

data class NotificationSummaryState(
    val urgentNotifications: List<LiquidNotification> = emptyList(),
    val scheduledSummary: List<LiquidNotification> = emptyList(),
    val badgeCountsByPackage: Map<String, Int> = emptyMap()
)
