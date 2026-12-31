package com.fitbs.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedule_blocks")
data class ScheduleBlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String, // WORK, UNIVERSITY, GYM, MEAL, SLEEP, PERSONAL
    val dayOfWeek: Int, // 1=Mon..7=Sun
    val startTime: String, // HH:mm
    val endTime: String,   // HH:mm
    val enabled: Boolean = true,
    val notes: String = ""
)
