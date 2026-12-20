package com.akane.avmoney.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.akane.avmoney.data.AvMoneyRepository

class PendingActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingId = intent.getLongExtra(EXTRA_PENDING_ID, -1L)
        if (pendingId <= 0L) return

        val repo = AvMoneyRepository.getInstance(context)
        when (intent.action) {
            ACTION_CONFIRM_PENDING -> {
                val categoryId = intent.getStringExtra(EXTRA_CATEGORY_ID) ?: return
                val ok = repo.confirmPendingTransaction(
                    pendingId = pendingId,
                    categoryId = categoryId,
                    rememberMerchant = false
                )
                if (ok) {
                    WaitingRoomNotifier.cancel(context, pendingId)
                }
            }
            ACTION_DISMISS_PENDING -> {
                repo.dismissPendingTransaction(pendingId)
                WaitingRoomNotifier.cancel(context, pendingId)
            }
        }
    }

    companion object {
        const val ACTION_CONFIRM_PENDING = "com.akane.avmoney.ACTION_CONFIRM_PENDING"
        const val ACTION_DISMISS_PENDING = "com.akane.avmoney.ACTION_DISMISS_PENDING"
        const val EXTRA_PENDING_ID = "pending_id"
        const val EXTRA_CATEGORY_ID = "category_id"
    }
}
