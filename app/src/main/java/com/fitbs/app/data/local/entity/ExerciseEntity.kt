package com.fitbs.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val name: String,
    val muscleGroup: String,
    val sets: Int,
    val reps: String,
    val restSeconds: Int = 60,
    val weightLb: Double = 0.0,
    val isHomeAlternative: Boolean = false,
    val notes: String = "",
    val imageStartResName: String = "",
    val imageEndResName: String = "",
    val instructions: String = "",
    val commonMistakes: String = "",
    val isCustom: Boolean = false,
    val sortOrder: Int = 0
)
