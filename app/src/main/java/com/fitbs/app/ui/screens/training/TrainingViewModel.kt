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

data class WorkoutSessionState(
    val routineId: Long = 0L,
    val exerciseIndex: Int = 0,
    val setsCompleted: Int = 0,
    val reps: String = "",
    val weightLb: Double = 0.0,
    val startedAtMillis: Long? = null,
    val finished: Boolean = false
)

data class TrainingUiState(
    val routines: List<RoutineWithExercises> = emptyList(),
    val todayLogs: List<ExerciseLogEntity> = emptyList(),
    val recentLogs: List<ExerciseLogEntity> = emptyList(),
    val todayEpochDay: Long = LocalDate.now().toEpochDay(),
    val selectedDayOfWeek: Int = LocalDate.now().dayOfWeek.value,
    val isSessionActive: Boolean = false,
    val sessionStartedAtMillis: Long? = null,
    val session: WorkoutSessionState = WorkoutSessionState(),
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
            session = WorkoutSessionState(),
            restSecondsRemaining = 0,
            restRunning = false
        )
    )

    private data class ExtraState(
        val selectedDayOfWeek: Int,
        val isSessionActive: Boolean,
        val sessionStartedAtMillis: Long?,
        val session: WorkoutSessionState,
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
            RoutineWithExercises(
                r,
                exercises.filter { it.routineId == r.id }.sortedWith(compareBy<ExerciseEntity> { it.sortOrder }.thenBy { it.id })
            )
        }
        TrainingUiState(
            routines = grouped,
            todayLogs = todayLogs,
            recentLogs = recentLogs,
            todayEpochDay = today,
            selectedDayOfWeek = extras.selectedDayOfWeek,
            isSessionActive = extras.isSessionActive,
            sessionStartedAtMillis = extras.sessionStartedAtMillis,
            session = extras.session,
            restSecondsRemaining = extras.restSecondsRemaining,
            restRunning = extras.restRunning
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrainingUiState())

    fun selectDay(dayOfWeek: Int) {
        mutableExtras.update { it.copy(selectedDayOfWeek = dayOfWeek) }
    }

    fun startSession(routine: RoutineWithExercises) {
        val first = routine.exercises.firstOrNull()
        mutableExtras.update {
            it.copy(
                isSessionActive = true,
                sessionStartedAtMillis = System.currentTimeMillis(),
                session = WorkoutSessionState(
                    routineId = routine.routine.id,
                    exerciseIndex = 0,
                    setsCompleted = 0,
                    reps = first?.reps.orEmpty(),
                    weightLb = first?.weightLb ?: 0.0,
                    startedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    fun finishSession() {
        mutableExtras.update {
            it.copy(
                isSessionActive = false,
                sessionStartedAtMillis = null,
                session = WorkoutSessionState(finished = true),
                restRunning = false,
                restSecondsRemaining = 0
            )
        }
    }

    fun setSessionExercise(index: Int, exercises: List<ExerciseEntity>) {
        val safe = index.coerceIn(0, exercises.lastIndex.coerceAtLeast(0))
        val ex = exercises.getOrNull(safe)
        mutableExtras.update { current ->
            current.copy(
                session = current.session.copy(
                    exerciseIndex = safe,
                    setsCompleted = 0,
                    reps = ex?.reps.orEmpty(),
                    weightLb = ex?.weightLb ?: 0.0
                )
            )
        }
    }

    fun updateSessionReps(reps: String) {
        mutableExtras.update { it.copy(session = it.session.copy(reps = reps)) }
    }

    fun updateSessionWeight(weight: Double) {
        mutableExtras.update { it.copy(session = it.session.copy(weightLb = weight.coerceAtLeast(0.0))) }
    }

    /** Persists each completed set immediately so progress survives closing the app. */
    fun completeSet(exercise: ExerciseEntity, startedAtMillis: Long?) {
        val current = mutableExtras.value.session
        val nextSets = current.setsCompleted + 1
        val duration = if (startedAtMillis != null) ((System.currentTimeMillis() - startedAtMillis) / 1000).toInt() else 0
        viewModelScope.launch {
            container.workoutDao.upsertLog(
                ExerciseLogEntity(
                    exerciseId = exercise.id,
                    dateEpochDay = today,
                    completed = true,
                    weightLb = current.weightLb.coerceAtLeast(0.0),
                    notes = "Serie $nextSets de ${exercise.sets}",
                    setsCompleted = nextSets,
                    repsCompleted = current.reps.ifBlank { exercise.reps },
                    durationSeconds = duration
                )
            )
        }
        mutableExtras.update { it.copy(session = it.session.copy(setsCompleted = nextSets)) }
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
                        notes = notes.trim(),
                        setsCompleted = exercise.sets,
                        repsCompleted = exercise.reps,
                        durationSeconds = 0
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

    fun deleteExercise(exercise: ExerciseEntity) {
        viewModelScope.launch { container.workoutDao.deleteExerciseById(exercise.id) }
    }

    fun saveRoutine(routine: WorkoutRoutineEntity) {
        viewModelScope.launch {
            if (routine.id == 0L) container.workoutDao.insertRoutine(routine)
            else container.workoutDao.updateRoutine(routine)
        }
    }

    fun deleteRoutine(routine: WorkoutRoutineEntity) {
        viewModelScope.launch {
            container.workoutDao.deleteLogsForRoutine(routine.id)
            container.workoutDao.deleteExercisesForRoutine(routine.id)
            container.workoutDao.deleteRoutineById(routine.id)
        }
    }

    fun duplicateRoutine(routine: WorkoutRoutineEntity, exercises: List<ExerciseEntity>) {
        viewModelScope.launch {
            val newId = container.workoutDao.insertRoutine(
                routine.copy(
                    id = 0,
                    name = "${routine.name} (copia)",
                    isUserCreated = true
                )
            )
            exercises.sortedWith(compareBy<ExerciseEntity> { it.sortOrder }.thenBy { it.id }).forEachIndexed { index, ex ->
                container.workoutDao.insertExercise(ex.copy(id = 0, routineId = newId, sortOrder = index))
            }
        }
    }

    fun addExerciseToRoutine(routineId: Long, exercise: ExerciseEntity) {
        viewModelScope.launch {
            val existing = container.workoutDao.getExercisesForRoutine(routineId)
            container.workoutDao.insertExercise(
                exercise.copy(
                    id = 0,
                    routineId = routineId,
                    sortOrder = existing.size,
                    isCustom = exercise.isCustom || exercise.id == 0L
                )
            )
        }
    }

    fun moveExercise(routineId: Long, exerciseId: Long, up: Boolean) {
        viewModelScope.launch {
            val list = container.workoutDao.getExercisesForRoutine(routineId).toMutableList()
            val idx = list.indexOfFirst { it.id == exerciseId }
            val target = idx + if (up) -1 else 1
            if (idx < 0 || target !in list.indices) return@launch
            val item = list.removeAt(idx)
            list.add(target, item)
            list.forEachIndexed { order, ex -> container.workoutDao.updateExercise(ex.copy(sortOrder = order)) }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { TrainingViewModel(fitBSApp().container) }
        }
    }
}
