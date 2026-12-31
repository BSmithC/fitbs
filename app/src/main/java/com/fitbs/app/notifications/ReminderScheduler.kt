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
        if (!reminder.enabled) return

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
        if (!reminder.enabled) {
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
        val days = reminder.daysOfWeek.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
        if (days.isEmpty()) return null
        val now = LocalDateTime.now()
        for (offset in 0..7) {
            val candidateDate = now.toLocalDate().plusDays(offset.toLong())
            val dayOfWeek = candidateDate.dayOfWeek.value // 1=Mon..7=Sun
            if (dayOfWeek !in days) continue
            var candidate = candidateDate.atTime(reminder.hour, reminder.minute)
            if (offset == 0 && !candidate.isAfter(now)) continue
            return candidate.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        return null
    }
}
