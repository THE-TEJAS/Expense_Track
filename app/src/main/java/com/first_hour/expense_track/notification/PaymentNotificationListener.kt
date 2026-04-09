package com.first_hour.expense_track.notification

import android.app.Notification
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.first_hour.expense_track.QuickAddActivity

class PaymentNotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn?.notification ?: return
        val extras = notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val fullText = listOfNotNull(title, text).joinToString(" ").lowercase()

        if (!looksLikePayment(fullText)) return

        val parsed = NotificationParser.parse(title, text) ?: return
        if (System.currentTimeMillis() - lastLaunchAt < 8000) return
        lastLaunchAt = System.currentTimeMillis()

        val intent = Intent(this, QuickAddActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(QuickAddActivity.EXTRA_AMOUNT, parsed.amount)
            putExtra(QuickAddActivity.EXTRA_PAYEE, parsed.payee)
        }
        startActivity(intent)
    }

    private fun looksLikePayment(text: String): Boolean {
        val keywords = listOf("paid", "payment", "debited", "sent", "transfer", "txn", "upi")
        return keywords.any { text.contains(it) }
    }

    companion object {
        private var lastLaunchAt: Long = 0L
    }
}
