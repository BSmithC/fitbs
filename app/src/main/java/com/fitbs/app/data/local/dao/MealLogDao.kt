package com.fitbs.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.fitbs.app.data.local.entity.MealLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealLogDao {
    @Query("SELECT * FROM meal_logs WHERE dateEpochDay = :dateEpochDay ORDER BY createdAtMillis DESC")
    fun observeByDate(dateEpochDay: Long): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs ORDER BY dateEpochDay DESC, createdAtMillis DESC LIMIT 100")
    fun observeRecent(): Flow<List<MealLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MealLogEntity)

    @Delete
    suspend fun delete(entry: MealLogEntity)
}
