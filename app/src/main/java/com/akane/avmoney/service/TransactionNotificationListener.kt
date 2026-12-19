package com.akane.avmoney.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.akane.avmoney.data.AvMoneyRepository

class TransactionNotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return

        // Ignore our own notifications and persistent/ongoing system notifications
        if (pkg == packageName) return
        if (sbn.isOngoing) return

        val repo = AvMoneyRepository.getInstance(applicationContext)
        val monitored = repo.isPackageMonitored(pkg) ?: return

        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val normalText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty()

        val body = buildString {
            if (bigText.isNotBlank()) {
                append(bigText)
            } else if (normalText.isNotBlank()) {
                append(normalText)
            }
            if (subText.isNotBlank() && !this.contains(subText)) {
                if (isNotEmpty()) append(" ")
                append(subText)
            }
        }.trim()

        if (title.isBlank() && body.isBlank()) return

        val pending = repo.processIncomingNotification(
            packageName = pkg,
            appName = monitored.displayName,
            title = title,
            text = body
        )

        if (pending != null) {
            WaitingRoomNotifier.notifyPending(applicationContext, pending)
        }
    }
}
