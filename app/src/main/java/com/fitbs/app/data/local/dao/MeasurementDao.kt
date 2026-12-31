package com.fitbs.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.fitbs.app.data.local.entity.MeasurementEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MeasurementDao {
    @Query("SELECT * FROM measurement_entries ORDER BY dateEpochDay DESC, id DESC")
    fun observeAll(): Flow<List<MeasurementEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MeasurementEntryEntity)

    @Delete
    suspend fun delete(entry: MeasurementEntryEntity)
}
