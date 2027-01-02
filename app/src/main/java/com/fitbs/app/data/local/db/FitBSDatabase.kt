package com.fitbs.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 2,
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

        /**
         * v1 -> v2: non-destructive additive migration.
         * - Reminders: description + notifyEnabled
         * - Routines/Exercises: visual metadata, custom flags, ordering
         * - Exercise logs: real session metrics
         * Existing rows are preserved with safe defaults.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE reminder_settings ADD COLUMN description TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE reminder_settings ADD COLUMN notifyEnabled INTEGER NOT NULL DEFAULT 1")

                db.execSQL("ALTER TABLE workout_routines ADD COLUMN imageResName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE workout_routines ADD COLUMN difficulty TEXT NOT NULL DEFAULT 'Intermedio'")
                db.execSQL("ALTER TABLE workout_routines ADD COLUMN durationMinutes INTEGER NOT NULL DEFAULT 45")
                db.execSQL("ALTER TABLE workout_routines ADD COLUMN isUserCreated INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE exercises ADD COLUMN imageStartResName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN imageEndResName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN instructions TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN commonMistakes TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN isCustom INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE exercises ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE exercise_logs ADD COLUMN setsCompleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE exercise_logs ADD COLUMN repsCompleted TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercise_logs ADD COLUMN durationSeconds INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * v2 -> v3: exercises/routines gain visual/metadata fields and exercise_logs gains
         * real-session metrics. All additive with defaults so existing data is preserved.
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workout_routines ADD COLUMN imageResName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE workout_routines ADD COLUMN difficulty TEXT NOT NULL DEFAULT 'Intermedio'")
                db.execSQL("ALTER TABLE workout_routines ADD COLUMN durationMinutes INTEGER NOT NULL DEFAULT 45")
                db.execSQL("ALTER TABLE workout_routines ADD COLUMN isUserCreated INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE exercises ADD COLUMN imageStartResName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN imageEndResName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN instructions TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN commonMistakes TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN isCustom INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE exercises ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE exercise_logs ADD COLUMN setsCompleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE exercise_logs ADD COLUMN repsCompleted TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercise_logs ADD COLUMN durationSeconds INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): FitBSDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FitBSDatabase::class.java,
                    "fitbs.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(false)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
