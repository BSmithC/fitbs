package com.fitbs.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.fitbs.app.MainActivity
import com.fitbs.app.R

object NotificationHelper {
    const val CHANNEL_REMINDERS = "fitbs_reminders"
    const val CHANNEL_WATER = "fitbs_water"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val reminders = NotificationChannel(
                CHANNEL_REMINDERS,
                "Recordatorios FitBS",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Recordatorios de comidas, entrenamiento, sueño y actividades"
            }
            val water = NotificationChannel(
                CHANNEL_WATER,
                "Hidratación",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Recordatorios flexibles de agua"
            }
            manager.createNotificationChannel(reminders)
            manager.createNotificationChannel(water)
        }
    }

    fun showReminder(context: Context, id: Int, title: String, message: String, channelId: String = CHANNEL_REMINDERS) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS may be denied on Android 13+
        }
    }
}
