package com.liquidos.launcher.data.repository

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.app.RemoteInput
import com.liquidos.launcher.domain.model.LiquidNotification
import com.liquidos.launcher.domain.model.NotificationSummaryState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Event-driven in-memory notification store populated by LiquidNotificationService.
 */
object NotificationRepoImpl {

    private val _notifications = MutableStateFlow<List<LiquidNotification>>(emptyList())
    private val _summaryState = MutableStateFlow(NotificationSummaryState())
    val summaryState: StateFlow<NotificationSummaryState> = _summaryState.asStateFlow()

    fun upsert(notification: LiquidNotification) {
        _notifications.update { list ->
            (list.filterNot { it.key == notification.key } + notification)
                .sortedByDescending { it.timestamp }
        }
        recompute()
    }

    fun remove(key: String) {
        _notifications.update { list -> list.filterNot { it.key == key } }
        recompute()
    }

    fun replaceAll(items: List<LiquidNotification>) {
        _notifications.value = items.sortedByDescending { it.timestamp }
        recompute()
    }

    fun clearForPackage(packageName: String) {
        _notifications.update { list -> list.filterNot { it.packageName == packageName } }
        recompute()
    }

    fun clearAll() {
        _notifications.value = emptyList()
        recompute()
    }

    fun sendInlineReply(context: Context, notification: LiquidNotification, replyText: String): Boolean {
        val action = notification.replyAction ?: return false
        if (replyText.isBlank()) return false
        return runCatching {
            val fillInIntent = Intent()
            val results = Bundle().apply {
                putCharSequence(action.remoteInput.resultKey, replyText)
            }
            RemoteInput.addResultsToIntent(arrayOf(action.remoteInput), fillInIntent, results)
            action.pendingIntent.send(context, 0, fillInIntent)
            remove(notification.key)
            true
        }.getOrDefault(false)
    }

    private fun recompute() {
        val all = _notifications.value
        val badges = all.groupingBy { it.packageName }.eachCount()
        _summaryState.value = NotificationSummaryState(
            urgentNotifications = all.filter { it.isUrgent },
            scheduledSummary = all.filterNot { it.isUrgent },
            badgeCountsByPackage = badges
        )
    }
}
