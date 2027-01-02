package com.fitbs.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.fitbs.app.data.local.entity.ReminderSettingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminder_settings ORDER BY hour ASC, minute ASC")
    fun observeAll(): Flow<List<ReminderSettingEntity>>

    @Query("SELECT * FROM reminder_settings WHERE enabled = 1")
    suspend fun getEnabled(): List<ReminderSettingEntity>

    @Query("SELECT COUNT(*) FROM reminder_settings")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ReminderSettingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ReminderSettingEntity): Long

    @Update
    suspend fun update(item: ReminderSettingEntity)

    @Query("DELETE FROM reminder_settings WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM reminder_settings WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ReminderSettingEntity?

    @Query("SELECT * FROM reminder_settings ORDER BY hour ASC, minute ASC")
    suspend fun getAll(): List<ReminderSettingEntity>
}
