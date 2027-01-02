package com.fitbs.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.AlarmClock
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.fitbs.app.data.local.entity.ReminderSettingEntity
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    fun scheduleAll(context: Context, reminders: List<ReminderSettingEntity>) {
        reminders.forEach { schedule(context, it) }
    }

    fun schedule(context: Context, reminder: ReminderSettingEntity) {
        if (reminder.type == "WATER") {
            scheduleWater(context, reminder)
            return
        }
        cancelAlarm(context, reminder.id)
        if (!reminder.enabled || !reminder.notifyEnabled) return

        val nextTrigger = nextTriggerMillis(reminder) ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = pendingIntent(context, reminder)

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else true

        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTrigger, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTrigger, pendingIntent)
            }
        } catch (_: SecurityException) {
            // Fallback to inexact alarm when exact alarms are not permitted.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTrigger, pendingIntent)
        }
    }

    fun cancel(context: Context, reminder: ReminderSettingEntity) {
        if (reminder.type == "WATER") {
            WorkManager.getInstance(context).cancelUniqueWork(WaterReminderWorker.UNIQUE_NAME)
        } else {
            cancelAlarm(context, reminder.id)
        }
    }

    /**
     * Reschedules enabled reminders and cancels any active alarm/work whose reminder was
     * disabled or deleted. Prevents duplicates/stale alarms after edits.
     */
    fun sync(context: Context, reminders: List<ReminderSettingEntity>) {
        val activeIds = reminders.map { it.id }.toSet()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val knownIds = prefs.getStringSet(KEY_KNOWN_IDS, emptySet()).orEmpty().mapNotNull { it.toLongOrNull() }.toSet()

        // Cancel removed reminders
        (knownIds - activeIds).forEach { oldId ->
            cancelAlarm(context, oldId)
        }

        // Water is a single periodic worker: cancel if no enabled water reminder exists.
        val hasEnabledWater = reminders.any { it.type == "WATER" && it.enabled && it.notifyEnabled }
        if (!hasEnabledWater) {
            WorkManager.getInstance(context).cancelUniqueWork(WaterReminderWorker.UNIQUE_NAME)
        }

        reminders.forEach { schedule(context, it) }
        prefs.edit().putStringSet(KEY_KNOWN_IDS, activeIds.map { it.toString() }.toSet()).apply()
    }

    private fun cancelAlarm(context: Context, reminderId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun scheduleWater(context: Context, reminder: ReminderSettingEntity) {
        val wm = WorkManager.getInstance(context)
        if (!reminder.enabled || !reminder.notifyEnabled) {
            wm.cancelUniqueWork(WaterReminderWorker.UNIQUE_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<WaterReminderWorker>(2, TimeUnit.HOURS)
            .build()
        wm.enqueueUniquePeriodicWork(
            WaterReminderWorker.UNIQUE_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun openSystemClockApp(context: Context) {
        val intents = listOf(
            Intent(AlarmClock.ACTION_SHOW_ALARMS),
            Intent(AlarmClock.ACTION_SHOW_TIMERS)
        )
        for (intent in intents) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                return
            }
        }
        val fallback = Intent(AlarmClock.ACTION_SET_ALARM).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (fallback.resolveActivity(context.packageManager) != null) {
            context.startActivity(fallback)
        }
    }

    fun openAlarmEditor(context: Context, hour: Int, minute: Int, message: String) {
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_MESSAGE, "FitBS: ")
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            openSystemClockApp(context)
        }
    }

    private fun pendingIntent(context: Context, reminder: ReminderSettingEntity): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminder.id)
            putExtra(ReminderReceiver.EXTRA_TITLE, reminder.title)
            putExtra(ReminderReceiver.EXTRA_TYPE, reminder.type)
        }
        return PendingIntent.getBroadcast(
            context,
            reminder.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun nextTriggerMillis(reminder: ReminderSettingEntity): Long? {
        val days = parseDays(reminder.daysOfWeek)
        if (days.isEmpty()) return null
        val now = LocalDateTime.now()
        for (offset in 0..7) {
            val candidateDate = now.toLocalDate().plusDays(offset.toLong())
            val dayOfWeek = candidateDate.dayOfWeek.value // 1=Mon..7=Sun
            if (dayOfWeek !in days) continue
            val candidate = candidateDate.atTime(reminder.hour, reminder.minute)
            if (offset == 0 && !candidate.isAfter(now)) continue
            return candidate.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        return null
    }

    fun nextTriggerDateTime(reminder: ReminderSettingEntity): LocalDateTime? {
        val days = parseDays(reminder.daysOfWeek)
        if (days.isEmpty()) return null
        val now = LocalDateTime.now()
        for (offset in 0..7) {
            val candidateDate = now.toLocalDate().plusDays(offset.toLong())
            val dayOfWeek = candidateDate.dayOfWeek.value
            if (dayOfWeek !in days) continue
            val candidate = candidateDate.atTime(reminder.hour, reminder.minute)
            if (offset == 0 && !candidate.isAfter(now)) continue
            return candidate
        }
        return null
    }

    fun formatDays(daysOfWeek: String): String {
        val days = parseDays(daysOfWeek).sorted()
        if (days.isEmpty()) return "Sin días"
        if (days == listOf(1, 2, 3, 4, 5, 6, 7)) return "Todos los días"
        if (days == listOf(1, 2, 3, 4, 5)) return "Lun a Vie"
        if (days == listOf(6, 7)) return "Fin de semana"
        val labels = mapOf(1 to "Lun", 2 to "Mar", 3 to "Mié", 4 to "Jue", 5 to "Vie", 6 to "Sáb", 7 to "Dom")
        return days.joinToString(", ") { labels[it] ?: it.toString() }
    }

    fun formatTime(hour: Int, minute: Int): String = "%02d:%02d".format(hour, minute)

    fun parseDays(daysOfWeek: String): Set<Int> =
        daysOfWeek.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..7 }.toSet()

    private const val PREFS_NAME = "fitbs_reminder_scheduler"
    private const val KEY_KNOWN_IDS = "known_reminder_ids"
}
