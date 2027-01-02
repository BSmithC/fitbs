package com.fitbs.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercise_logs")
data class ExerciseLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: Long,
    val dateEpochDay: Long,
    val completed: Boolean = true,
    val weightLb: Double = 0.0,
    val notes: String = "",
    val setsCompleted: Int = 0,
    val repsCompleted: String = "",
    val durationSeconds: Int = 0
)
