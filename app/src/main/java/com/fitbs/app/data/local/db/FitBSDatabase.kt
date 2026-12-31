package com.fitbs.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fitbs.app.data.local.dao.FoodDao
import com.fitbs.app.data.local.dao.MealLogDao
import com.fitbs.app.data.local.dao.MeasurementDao
import com.fitbs.app.data.local.dao.ReminderDao
import com.fitbs.app.data.local.dao.ScheduleDao
import com.fitbs.app.data.local.dao.WeightDao
import com.fitbs.app.data.local.dao.WorkoutDao
import com.fitbs.app.data.local.entity.ExerciseEntity
import com.fitbs.app.data.local.entity.ExerciseLogEntity
import com.fitbs.app.data.local.entity.FoodItemEntity
import com.fitbs.app.data.local.entity.MealLogEntity
import com.fitbs.app.data.local.entity.MeasurementEntryEntity
import com.fitbs.app.data.local.entity.ReminderSettingEntity
import com.fitbs.app.data.local.entity.ScheduleBlockEntity
import com.fitbs.app.data.local.entity.WeightEntryEntity
import com.fitbs.app.data.local.entity.WorkoutRoutineEntity

@Database(
    entities = [
        WeightEntryEntity::class,
        MeasurementEntryEntity::class,
        FoodItemEntity::class,
        MealLogEntity::class,
        WorkoutRoutineEntity::class,
        ExerciseEntity::class,
        ExerciseLogEntity::class,
        ScheduleBlockEntity::class,
        ReminderSettingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FitBSDatabase : RoomDatabase() {
    abstract fun weightDao(): WeightDao
    abstract fun measurementDao(): MeasurementDao
    abstract fun foodDao(): FoodDao
    abstract fun mealLogDao(): MealLogDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var INSTANCE: FitBSDatabase? = null

        fun getInstance(context: Context): FitBSDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FitBSDatabase::class.java,
                    "fitbs.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
