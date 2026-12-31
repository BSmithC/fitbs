package com.fitbs.app.ui.screens.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fitbs.app.data.local.entity.ExerciseEntity
import com.fitbs.app.data.local.entity.ExerciseLogEntity
import com.fitbs.app.data.repository.AppContainer
import com.fitbs.app.ui.fitBSApp
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExerciseDetailUiState(
    val exercise: ExerciseEntity? = null,
    val logs: List<ExerciseLogEntity> = emptyList()
)

class ExerciseDetailViewModel(
    private val exerciseId: Long,
    private val container: AppContainer
) : ViewModel() {

    val uiState: StateFlow<ExerciseDetailUiState> = combine(
        container.workoutDao.observeExercise(exerciseId),
        container.workoutDao.observeExerciseLogs(exerciseId)
    ) { exercise, logs ->
        ExerciseDetailUiState(exercise = exercise, logs = logs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExerciseDetailUiState())

    fun saveExercise(exercise: ExerciseEntity) {
        viewModelScope.launch { container.workoutDao.updateExercise(exercise) }
    }

    companion object {
        fun Factory(exerciseId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ExerciseDetailViewModel(exerciseId, fitBSApp().container)
            }
        }
    }
}
