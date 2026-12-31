package com.fitbs.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fitbs.app.data.local.db.FitBSDatabase
import java.time.LocalDateTime

class WaterReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val db = FitBSDatabase.getInstance(applicationContext)
        val now = LocalDateTime.now()
        val day = now.dayOfWeek.value
        val time = "%02d:%02d".format(now.hour, now.minute)
        val blocks = db.scheduleDao().getEnabledForDay(day)
        val blocked = blocks.any { b ->
            (b.type == "WORK" || b.type == "UNIVERSITY") && time >= b.startTime && time < b.endTime
        }
        // Also avoid night hours (simple guard)
        val hour = now.hour
        if (blocked || hour < 8 || hour >= 22) return Result.success()

        NotificationHelper.showReminder(
            context = applicationContext,
            id = 1001,
            title = "Hidratación",
            message = "Toma un vaso de agua y mantén tu hidratación al día.",
            channelId = NotificationHelper.CHANNEL_WATER
        )
        return Result.success()
    }

    companion object {
        const val UNIQUE_NAME = "fitbs_water_reminder"
    }
}
