package com.fitbs.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.fitbs.app.data.local.db.FitBSDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Recordatorio FitBS"
        val type = intent.getStringExtra(EXTRA_TYPE) ?: "CUSTOM"
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = FitBSDatabase.getInstance(context)
                val reminder = if (reminderId > 0) db.reminderDao().getById(reminderId) else null

                // Reschedule next occurrence even if we skip this one
                if (reminder != null && reminder.enabled) {
                    ReminderScheduler.schedule(context, reminder)
                }

                val blocked = isBlockedNow(db)
                if (!blocked) {
                    val message = messageFor(type, title)
                    val channel = if (type == "WATER") NotificationHelper.CHANNEL_WATER else NotificationHelper.CHANNEL_REMINDERS
                    NotificationHelper.showReminder(
                        context = context,
                        id = (reminderId.takeIf { it > 0 } ?: System.currentTimeMillis()).toInt(),
                        title = title,
                        message = message,
                        channelId = channel
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun isBlockedNow(db: FitBSDatabase): Boolean {
        val now = LocalDateTime.now()
        val day = now.dayOfWeek.value
        val time = "%02d:%02d".format(now.hour, now.minute)
        val blocks = db.scheduleDao().getEnabledForDay(day)
        return blocks.any { b ->
            (b.type == "WORK" || b.type == "UNIVERSITY") && time >= b.startTime && time < b.endTime
        }
    }

    private fun messageFor(type: String, title: String): String = when (type) {
        "MEAL" -> "Es hora de tu registro/comida: $title."
        "WATER" -> "Toma un vaso de agua y mantén tu hidratación al día."
        "WORKOUT" -> "Hora de entrenar. Marca tus ejercicios al completarlos."
        "SLEEP" -> "Prepárate para dormir. Un buen descanso mejora tu progreso."
        "WEIGHT" -> "Registra tu peso semanal para ver tu progreso real."
        else -> "Recordatorio: $title."
    }

    companion object {
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_TYPE = "extra_type"
    }
}
