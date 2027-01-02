package com.fitbs.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.fitbs.app.data.local.entity.ExerciseEntity
import com.fitbs.app.data.local.entity.ExerciseLogEntity
import com.fitbs.app.data.local.entity.WorkoutRoutineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_routines ORDER BY CASE WHEN dayOfWeek = 0 THEN 8 ELSE dayOfWeek END ASC, id ASC")
    fun observeRoutines(): Flow<List<WorkoutRoutineEntity>>

    @Query("SELECT * FROM exercises ORDER BY routineId ASC, sortOrder ASC, id ASC")
    fun observeExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :id LIMIT 1")
    fun observeExercise(id: Long): Flow<ExerciseEntity?>

    @Query("SELECT * FROM exercise_logs WHERE dateEpochDay = :dateEpochDay")
    fun observeLogsForDate(dateEpochDay: Long): Flow<List<ExerciseLogEntity>>

    @Query("SELECT * FROM exercise_logs WHERE exerciseId = :exerciseId ORDER BY dateEpochDay DESC LIMIT 30")
    fun observeExerciseLogs(exerciseId: Long): Flow<List<ExerciseLogEntity>>

    @Query("SELECT * FROM exercise_logs ORDER BY dateEpochDay DESC, id DESC LIMIT 200")
    fun observeRecentLogs(): Flow<List<ExerciseLogEntity>>

    @Query("SELECT COUNT(*) FROM workout_routines")
    suspend fun routineCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutines(items: List<WorkoutRoutineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(item: WorkoutRoutineEntity): Long

    @Update
    suspend fun updateRoutine(item: WorkoutRoutineEntity)

    @Query("DELETE FROM workout_routines WHERE id = :id")
    suspend fun deleteRoutineById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(items: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(item: ExerciseEntity): Long

    @Insert
    suspend fun insertLog(log: ExerciseLogEntity)

    @Transaction
    suspend fun upsertLog(log: ExerciseLogEntity) {
        deleteLogForExerciseDate(log.exerciseId, log.dateEpochDay)
        insertLog(log.copy(id = 0))
    }

    @Query("DELETE FROM exercise_logs WHERE exerciseId = :exerciseId AND dateEpochDay = :dateEpochDay")
    suspend fun deleteLogForExerciseDate(exerciseId: Long, dateEpochDay: Long)

    @Query("DELETE FROM exercises WHERE routineId = :routineId")
    suspend fun deleteExercisesForRoutine(routineId: Long)

    @Query("DELETE FROM exercise_logs WHERE exerciseId IN (SELECT id FROM exercises WHERE routineId = :routineId)")
    suspend fun deleteLogsForRoutine(routineId: Long)

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun deleteExerciseById(id: Long)

    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    @Query("SELECT * FROM exercises WHERE routineId = :routineId ORDER BY sortOrder ASC, id ASC")
    suspend fun getExercisesForRoutine(routineId: Long): List<ExerciseEntity>

    @Query("SELECT * FROM workout_routines WHERE id = :id LIMIT 1")
    suspend fun getRoutineById(id: Long): WorkoutRoutineEntity?
}
