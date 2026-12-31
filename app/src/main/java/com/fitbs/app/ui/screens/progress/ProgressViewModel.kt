package com.fitbs.app.ui.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fitbs.app.data.local.datastore.UserProfile
import com.fitbs.app.data.local.entity.MeasurementEntryEntity
import com.fitbs.app.data.local.entity.WeightEntryEntity
import com.fitbs.app.data.repository.AppContainer
import com.fitbs.app.ui.fitBSApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ProgressUiState(
    val profile: UserProfile = UserProfile(),
    val weights: List<WeightEntryEntity> = emptyList(),
    val filteredWeights: List<WeightEntryEntity> = emptyList(),
    val measurements: List<MeasurementEntryEntity> = emptyList(),
    val weeklyWorkoutsCompleted: Int = 0,
    val previousWeekWorkoutsCompleted: Int = 0,
    val currentWeekAvgWeight: Double? = null,
    val previousWeekAvgWeight: Double? = null,
    val selectedDays: Int = 30
)

class ProgressViewModel(private val container: AppContainer) : ViewModel() {

    private val _selectedDays = MutableStateFlow(30)

    val uiState: StateFlow<ProgressUiState> = combine(
        container.userPreferences.profileFlow,
        container.weightDao.observeAll(),
        container.measurementDao.observeAll(),
        container.workoutDao.observeRecentLogs(),
        _selectedDays
    ) { profile, weights, measurements, logs, days ->
        val todayEpoch = LocalDate.now().toEpochDay()
        val cutoffEpoch = todayEpoch - days
        val weekStart = todayEpoch - 6
        val previousWeekStart = todayEpoch - 13
        val weekly = logs.count { it.completed && it.dateEpochDay >= weekStart }
        val previousWeek = logs.count { it.completed && it.dateEpochDay in previousWeekStart..(weekStart - 1) }

        val currentWeekWeights = weights.filter { it.dateEpochDay >= weekStart }.map { it.weightLb }
        val previousWeekWeights = weights.filter { it.dateEpochDay in previousWeekStart..(weekStart - 1) }.map { it.weightLb }

        ProgressUiState(
            profile = profile,
            weights = weights.sortedBy { it.dateEpochDay },
            filteredWeights = weights.filter { it.dateEpochDay >= cutoffEpoch }.sortedBy { it.dateEpochDay },
            measurements = measurements,
            weeklyWorkoutsCompleted = weekly,
            previousWeekWorkoutsCompleted = previousWeek,
            currentWeekAvgWeight = currentWeekWeights.average().takeIf { currentWeekWeights.isNotEmpty() },
            previousWeekAvgWeight = previousWeekWeights.average().takeIf { previousWeekWeights.isNotEmpty() },
            selectedDays = days
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressUiState())

    fun selectTimeRange(days: Int) {
        _selectedDays.value = days
    }

    fun addWeight(weightLb: Double, note: String) {
        viewModelScope.launch {
            container.weightDao.insert(
                WeightEntryEntity(
                    dateEpochDay = LocalDate.now().toEpochDay(),
                    weightLb = weightLb,
                    note = note.trim()
                )
            )
        }
    }

    fun deleteWeight(entry: WeightEntryEntity) {
        viewModelScope.launch { container.weightDao.delete(entry) }
    }

    fun addMeasurement(waist: Double?, chest: Double?, hip: Double?, arm: Double?, leg: Double?, note: String) {
        viewModelScope.launch {
            container.measurementDao.insert(
                MeasurementEntryEntity(
                    dateEpochDay = LocalDate.now().toEpochDay(),
                    waistCm = waist,
                    chestCm = chest,
                    hipCm = hip,
                    armCm = arm,
                    legCm = leg,
                    note = note.trim()
                )
            )
        }
    }

    fun deleteMeasurement(entry: MeasurementEntryEntity) {
        viewModelScope.launch { container.measurementDao.delete(entry) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ProgressViewModel(fitBSApp().container) }
        }
    }
}
