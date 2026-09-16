package com.duochat.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.duochat.app.MainActivity
import com.duochat.app.R

object NotificationHelper {

    private const val CHANNEL_MESSAGES_ID = "duochat_messages_channel"
    private const val CHANNEL_MESSAGES_NAME = "Pesan DuoChat"

    private const val CHANNEL_CALLS_ID = "duochat_calls_channel"
    private const val CHANNEL_CALLS_NAME = "Panggilan Masuk DuoChat"

    private const val NOTIFICATION_ID_CALL = 2001

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // 1. Channel Pesan Masuk (High Priority + Sound + Vibrate)
            val messageChannel = NotificationChannel(
                CHANNEL_MESSAGES_ID,
                CHANNEL_MESSAGES_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Pemberitahuan pesan masuk dari pasangan"
                enableVibration(true)
                enableLights(true)
                vibrationPattern = longArrayOf(0, 200, 100, 200)
            }

            // 2. Channel Panggilan Masuk (Max Priority + Ringtone)
            val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .build()

            val callChannel = NotificationChannel(
                CHANNEL_CALLS_ID,
                CHANNEL_CALLS_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Pemberitahuan panggilan suara dan video dari pasangan"
                setSound(ringtoneUri, audioAttributes)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 1000, 500, 1000)
            }

            notificationManager.createNotificationChannel(messageChannel)
            notificationManager.createNotificationChannel(callChannel)
        }
    }

    /**
     * Menampilkan heads-up banner notifikasi saat ada pesan baru masuk dari pasangan.
     */
    fun showIncomingMessageNotification(
        context: Context,
        senderName: String,
        messageText: String,
        conversationId: String? = null
    ) {
        createNotificationChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_chat", true)
            if (conversationId != null) putExtra("conversation_id", conversationId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_MESSAGES_ID)
            .setSmallIcon(R.drawable.app_logo)
            .setContentTitle(senderName)
            .setContentText(messageText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(messageText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                (System.currentTimeMillis() % 10000).toInt(),
                notification
            )
        } catch (_: SecurityException) {
            // Izin POST_NOTIFICATIONS belum diberikan
        }
    }

    /**
     * Menampilkan notifikasi panggilan masuk dengan tombol Terima dan Tolak.
     */
    fun showIncomingCallNotification(
        context: Context,
        callerName: String,
        isVideo: Boolean
    ) {
        createNotificationChannels(context)

        val acceptIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_call", true)
            putExtra("is_video", isVideo)
        }
        val acceptPendingIntent = PendingIntent.getActivity(
            context,
            101,
            acceptIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val callType = if (isVideo) "Panggilan Video Masuk" else "Panggilan Suara Masuk"

        val notification = NotificationCompat.Builder(context, CHANNEL_CALLS_ID)
            .setSmallIcon(R.drawable.app_logo)
            .setContentTitle(callerName)
            .setContentText(callType)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(acceptPendingIntent)
            .addAction(android.R.drawable.sym_action_call, "Terima", acceptPendingIntent)
            .setFullScreenIntent(acceptPendingIntent, true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_CALL, notification)
        } catch (_: SecurityException) {}
    }

    fun cancelCallNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.cancel(NOTIFICATION_ID_CALL)
    }
}
