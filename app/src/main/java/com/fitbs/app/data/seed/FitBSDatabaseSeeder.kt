package com.fitbs.app.data.seed

import android.content.Context
import com.fitbs.app.data.repository.AppContainer
import com.fitbs.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.first

object FitBSDatabaseSeeder {

    suspend fun seedIfNeeded(container: AppContainer, context: Context) {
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
        }

        val reminders = container.reminderDao.getAll()
        if (reminders.isNotEmpty()) {
            ReminderScheduler.sync(context, reminders)
        }

        container.userPreferences.markSeedDone()
    }
}
