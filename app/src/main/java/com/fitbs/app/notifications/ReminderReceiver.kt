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

                // Reschedule next occurrence (or clear) based on current persisted state.
                if (reminder != null) {
                    ReminderScheduler.schedule(context, reminder)
                }

                val shouldNotify = reminder?.enabled == true && reminder.notifyEnabled
                val blocked = isBlockedNow(db)
                if (shouldNotify && !blocked) {
                    val message = messageFor(reminder.type, reminder.title, reminder.description)
                    val channel = if (reminder.type == "WATER") NotificationHelper.CHANNEL_WATER else NotificationHelper.CHANNEL_REMINDERS
                    val notifId = (reminder.id % Int.MAX_VALUE).toInt().let { if (it == 0) reminder.hashCode() else it }
                    NotificationHelper.showReminder(
                        context = context,
                        id = notifId,
                        title = reminder.title,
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

    private fun messageFor(type: String, title: String, description: String): String {
        val custom = description.trim()
        if (custom.isNotBlank()) return custom
        return when (type) {
            "MEAL" -> "Es hora de $title. Registra tu comida para mantener tu control."
            "WATER" -> "Toma un vaso de agua y mantén tu hidratación al día."
            "WORKOUT" -> "Hora de entrenar. Registra tu sesión cuando la completes."
            "SLEEP" -> "Prepárate para dormir. Un buen descanso mejora tu progreso."
            "WEIGHT" -> "Registra tu peso para ver tu progreso real."
            else -> "Aviso: $title"
        }
    }

    companion object {
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_TYPE = "extra_type"
    }
}

