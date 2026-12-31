package com.fitbs.app.ui.screens.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fitbs.app.data.local.entity.ExerciseEntity
import com.fitbs.app.data.local.entity.ExerciseLogEntity
import com.fitbs.app.data.local.entity.WorkoutRoutineEntity
import com.fitbs.app.data.repository.AppContainer
import com.fitbs.app.ui.fitBSApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class RoutineWithExercises(
    val routine: WorkoutRoutineEntity,
    val exercises: List<ExerciseEntity>
)

data class TrainingUiState(
    val routines: List<RoutineWithExercises> = emptyList(),
    val todayLogs: List<ExerciseLogEntity> = emptyList(),
    val recentLogs: List<ExerciseLogEntity> = emptyList(),
    val todayEpochDay: Long = LocalDate.now().toEpochDay(),
    val selectedDayOfWeek: Int = LocalDate.now().dayOfWeek.value,
    val isSessionActive: Boolean = false,
    val sessionStartedAtMillis: Long? = null,
    val restSecondsRemaining: Int = 0,
    val restRunning: Boolean = false
)

class TrainingViewModel(private val container: AppContainer) : ViewModel() {
    private val today = LocalDate.now().toEpochDay()

    private val mutableExtras = MutableStateFlow(
        ExtraState(
            selectedDayOfWeek = LocalDate.now().dayOfWeek.value,
            isSessionActive = false,
            sessionStartedAtMillis = null,
            restSecondsRemaining = 0,
            restRunning = false
        )
    )

    private data class ExtraState(
        val selectedDayOfWeek: Int,
        val isSessionActive: Boolean,
        val sessionStartedAtMillis: Long?,
        val restSecondsRemaining: Int,
        val restRunning: Boolean
    )

    val uiState: StateFlow<TrainingUiState> = combine(
        container.workoutDao.observeRoutines(),
        container.workoutDao.observeExercises(),
        container.workoutDao.observeLogsForDate(today),
        container.workoutDao.observeRecentLogs(),
        mutableExtras
    ) { routines, exercises, todayLogs, recentLogs, extras ->
        val grouped = routines.map { r ->
            RoutineWithExercises(r, exercises.filter { it.routineId == r.id })
        }
        TrainingUiState(
            routines = grouped,
            todayLogs = todayLogs,
            recentLogs = recentLogs,
            todayEpochDay = today,
            selectedDayOfWeek = extras.selectedDayOfWeek,
            isSessionActive = extras.isSessionActive,
            sessionStartedAtMillis = extras.sessionStartedAtMillis,
            restSecondsRemaining = extras.restSecondsRemaining,
            restRunning = extras.restRunning
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrainingUiState())

    fun selectDay(dayOfWeek: Int) {
        mutableExtras.update { it.copy(selectedDayOfWeek = dayOfWeek) }
    }

    fun startSession() {
        mutableExtras.update {
            it.copy(isSessionActive = true, sessionStartedAtMillis = System.currentTimeMillis())
        }
    }

    fun finishSession() {
        mutableExtras.update {
            it.copy(isSessionActive = false, sessionStartedAtMillis = null, restRunning = false, restSecondsRemaining = 0)
        }
    }

    fun startRest(seconds: Int) {
        mutableExtras.update { it.copy(restSecondsRemaining = seconds.coerceAtLeast(0), restRunning = seconds > 0) }
    }

    fun pauseRest() {
        mutableExtras.update { it.copy(restRunning = false) }
    }

    fun resumeRest() {
        mutableExtras.update { it.copy(restRunning = it.restSecondsRemaining > 0) }
    }

    fun resetRest() {
        mutableExtras.update { it.copy(restRunning = false, restSecondsRemaining = 0) }
    }

    fun tickRest() {
        mutableExtras.update { current ->
            if (!current.restRunning || current.restSecondsRemaining <= 0) current
            else {
                val next = current.restSecondsRemaining - 1
                current.copy(restSecondsRemaining = next, restRunning = next > 0)
            }
        }
    }

    fun logProgress(
        exercise: ExerciseEntity,
        completed: Boolean,
        weightLb: Double,
        notes: String = ""
    ) {
        viewModelScope.launch {
            if (completed) {
                container.workoutDao.upsertLog(
                    ExerciseLogEntity(
                        exerciseId = exercise.id,
                        dateEpochDay = today,
                        completed = true,
                        weightLb = weightLb.coerceAtLeast(0.0),
                        notes = notes.trim()
                    )
                )
            } else {
                container.workoutDao.deleteLogForExerciseDate(exercise.id, today)
            }
        }
    }

    fun toggleCompleted(exercise: ExerciseEntity, completed: Boolean, weightLb: Double) {
        logProgress(exercise, completed, weightLb)
    }

    fun updateExercise(exercise: ExerciseEntity) {
        viewModelScope.launch { container.workoutDao.updateExercise(exercise) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { TrainingViewModel(fitBSApp().container) }
        }
    }
}
