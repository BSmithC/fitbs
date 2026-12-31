package com.fitbs.app

import android.app.Application
import com.fitbs.app.data.repository.AppContainer
import com.fitbs.app.data.seed.SeedData
import com.fitbs.app.notifications.NotificationHelper
import com.fitbs.app.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FitBSApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannels(this)
        appScope.launch {
            seedIfNeeded()
        }
    }

    private suspend fun seedIfNeeded() {
        val done = container.userPreferences.seedDoneFlow.first()
        if (done) return

        if (container.foodDao.count() == 0) {
            container.foodDao.insertAll(SeedData.foodItems())
        }
        if (container.workoutDao.routineCount() == 0) {
            val routines = SeedData.routines()
            container.workoutDao.insertRoutines(routines)
            container.workoutDao.insertExercises(SeedData.exercises())
        }
        if (container.scheduleDao.count() == 0) {
            container.scheduleDao.insertAll(SeedData.scheduleBlocks())
        }
        if (container.reminderDao.count() == 0) {
            container.reminderDao.insertAll(SeedData.reminderSettings())
            val enabled = container.reminderDao.getEnabled()
            ReminderScheduler.scheduleAll(this, enabled)
        }
        container.userPreferences.markSeedDone()
    }
}
