package com.fitbs.app.data.repository

import android.content.Context
import com.fitbs.app.data.local.datastore.UserPreferencesRepository
import com.fitbs.app.data.local.db.FitBSDatabase

class AppContainer(context: Context) {
    private val db = FitBSDatabase.getInstance(context)
    val userPreferences = UserPreferencesRepository(context)
    val authRepository: AuthRepository = LocalDemoAuthRepository(userPreferences)
    val weightDao = db.weightDao()
    val measurementDao = db.measurementDao()
    val foodDao = db.foodDao()
    val mealLogDao = db.mealLogDao()
    val workoutDao = db.workoutDao()
    val scheduleDao = db.scheduleDao()
    val reminderDao = db.reminderDao()
}
