package com.fitbs.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminder_settings")
data class ReminderSettingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val key: String, // unique logical key
    val title: String,
    val type: String, // MEAL, WATER, WORKOUT, SLEEP, WEIGHT, CUSTOM
    val hour: Int,
    val minute: Int,
    val daysOfWeek: String, // comma-separated 1-7
    val enabled: Boolean = true,
    val openClockApp: Boolean = false
)
