package com.elnon.launcher.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Optional notification badge counter.
 * Note: Android Go low-RAM builds may disable NotificationListenerService bindings at OS level;
 * all callers safely treat empty counts as normal.
 */
class NotificationBadgeService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        recomputeBadges()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        recomputeBadges()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        recomputeBadges()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        _badgeCounts.value = emptyMap()
    }

    private fun recomputeBadges() {
        val counts = mutableMapOf<String, Int>()
        try {
            activeNotifications?.forEach { sbn ->
                if (!sbn.isOngoing && sbn.packageName != packageName) {
                    counts[sbn.packageName] = (counts[sbn.packageName] ?: 0) + 1
                }
            }
        } catch (_: Exception) {
        }
        _badgeCounts.value = counts
    }

    companion object {
        private val _badgeCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
        val badgeCounts: StateFlow<Map<String, Int>> = _badgeCounts.asStateFlow()
    }
}
