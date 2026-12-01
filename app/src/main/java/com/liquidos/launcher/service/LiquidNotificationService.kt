package com.liquidos.launcher.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.liquidos.launcher.data.repository.NotificationRepoImpl
import com.liquidos.launcher.domain.model.InlineReplyAction
import com.liquidos.launcher.domain.model.LiquidNotification

class LiquidNotificationService : NotificationListenerService() {

    override fun onListenerConnected() {
        val active = activeNotifications.orEmpty().mapNotNull { it.toLiquidNotification() }
        NotificationRepoImpl.replaceAll(active)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        sbn.toLiquidNotification()?.let { NotificationRepoImpl.upsert(it) }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        NotificationRepoImpl.remove(sbn.key)
    }

    private fun StatusBarNotification.toLiquidNotification(): LiquidNotification? {
        if (isOngoing) return null
        val extras = notification.extras ?: return null
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (title.isBlank() && text.isBlank()) return null

        val replyAction = notification.actions
            ?.firstNotNullOfOrNull { action ->
                val remoteInput = action.remoteInputs?.firstOrNull()
                if (remoteInput != null && action.actionIntent != null) {
                    InlineReplyAction(action.actionIntent, remoteInput)
                } else {
                    null
                }
            }

        val isUrgent = replyAction != null ||
            notification.category in setOf(
                Notification.CATEGORY_MESSAGE,
                Notification.CATEGORY_CALL,
                Notification.CATEGORY_ALARM,
                Notification.CATEGORY_REMINDER
            )

        return LiquidNotification(
            key = key,
            packageName = packageName,
            title = title.ifBlank { packageName },
            text = text,
            timestamp = postTime,
            groupKey = groupKey,
            isUrgent = isUrgent,
            replyAction = replyAction
        )
    }
}
