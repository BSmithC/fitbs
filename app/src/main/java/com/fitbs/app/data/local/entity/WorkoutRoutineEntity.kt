package com.fitbs.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_routines")
data class WorkoutRoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dayOfWeek: Int, // 1=Monday ... 7=Sunday (java.time.DayOfWeek), 0 = unassigned
    val muscleGroups: String,
    val scheduledTime: String = "18:00",
    val imageResName: String = "",
    val difficulty: String = "Intermedio",
    val durationMinutes: Int = 45,
    val isUserCreated: Boolean = false
)
