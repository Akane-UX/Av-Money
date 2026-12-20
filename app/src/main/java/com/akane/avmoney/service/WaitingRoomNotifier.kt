package com.akane.avmoney.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.akane.avmoney.MainActivity
import com.akane.avmoney.R
import com.akane.avmoney.data.AvMoneyRepository
import com.akane.avmoney.data.ClassificationConfidence
import com.akane.avmoney.data.PendingTransaction

object WaitingRoomNotifier {

    const val CHANNEL_ID = "av_money_waiting_room"
    const val EXTRA_OPEN_WAITING_ROOM = "open_waiting_room"
    const val EXTRA_PENDING_ID = "pending_id"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Ruang Tunggu Transaksi",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifikasi interaktif saat Av-Money mendeteksi transaksi baru untuk dikonfirmasi kategorinya."
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun notifyPending(context: Context, pending: PendingTransaction) {
        ensureChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val notifId = notificationIdFor(pending.id)
        val formattedAmount = AvMoneyRepository.formatRupiah(pending.amount)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_WAITING_ROOM, true)
            putExtra(EXTRA_PENDING_ID, pending.id)
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when {
            pending.type == com.akane.avmoney.data.TransactionType.INCOME ->
                "Pemasukan $formattedAmount (${pending.sourceAppName})"
            pending.confidence == ClassificationConfidence.HIGH || pending.confidence == ClassificationConfidence.MEDIUM ->
                "Transaksi $formattedAmount (${pending.sourceAppName})"
            else ->
                "${pending.type.label} $formattedAmount — Perlu Kategori"
        }

        val body = when {
            pending.type == com.akane.avmoney.data.TransactionType.INCOME ->
                "Dana masuk (${pending.merchantName}) di Ruang Tunggu. Mau dimasukkan ke kategori mana?"
            pending.suggestedCategoryName != null ->
                "${pending.merchantName} terdeteksi. Masukkan ke \"${pending.suggestedCategoryName}\" atau pilih kategori lain?"
            else ->
                "${pending.merchantName} masuk Ruang Tunggu. Mau dimasukkan ke pengeluaran yang mana?"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_wallet)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)

        // Action 1: 1-Tap confirm suggested category (if auto-classified)
        if (pending.suggestedCategoryId != null && pending.suggestedCategoryName != null) {
            val confirmIntent = Intent(context, PendingActionReceiver::class.java).apply {
                action = PendingActionReceiver.ACTION_CONFIRM_PENDING
                putExtra(PendingActionReceiver.EXTRA_PENDING_ID, pending.id)
                putExtra(PendingActionReceiver.EXTRA_CATEGORY_ID, pending.suggestedCategoryId)
            }
            val confirmPi = PendingIntent.getBroadcast(
                context,
                notifId * 10 + 1,
                confirmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "✓ ${pending.suggestedCategoryName}", confirmPi)
        }

        // Action 2: Open Waiting Room to choose/edit category
        builder.addAction(0, "Pilih Kategori", openPendingIntent)

        // Action 3: Dismiss
        val dismissIntent = Intent(context, PendingActionReceiver::class.java).apply {
            action = PendingActionReceiver.ACTION_DISMISS_PENDING
            putExtra(PendingActionReceiver.EXTRA_PENDING_ID, pending.id)
        }
        val dismissPi = PendingIntent.getBroadcast(
            context,
            notifId * 10 + 2,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        builder.addAction(0, "Abaikan", dismissPi)

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, builder.build())
        }
    }

    fun cancel(context: Context, pendingId: Long) {
        NotificationManagerCompat.from(context).cancel(notificationIdFor(pendingId))
    }

    private fun notificationIdFor(pendingId: Long): Int = (5000 + (pendingId % 100_000)).toInt()
}
