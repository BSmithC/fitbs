package com.fitbs.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fitbs.app.data.local.datastore.UserProfile
import com.fitbs.app.data.local.datastore.WaterState
import com.fitbs.app.data.local.entity.ExerciseLogEntity
import com.fitbs.app.data.local.entity.MealLogEntity
import com.fitbs.app.data.local.entity.ScheduleBlockEntity
import com.fitbs.app.data.local.entity.WeightEntryEntity
import com.fitbs.app.data.local.entity.WorkoutRoutineEntity
import com.fitbs.app.data.repository.AppContainer
import com.fitbs.app.ui.fitBSApp
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class DashboardUiState(
    val profile: UserProfile = UserProfile(),
    val water: WaterState = WaterState(),
    val weightHistory: List<WeightEntryEntity> = emptyList(),
    val latestWeight: Double? = null,
    val todayCalories: Double = 0.0,
    val todayProtein: Double = 0.0,
    val todayCarbs: Double = 0.0,
    val todayFat: Double = 0.0,
    val todayMealCount: Int = 0,
    val todayCompletedExercises: Int = 0,
    val weeklyWorkoutSessions: Int = 0,
    val nextWorkout: String = "Sin entrenamiento programado",
    val nextMeal: String = "Sin comida programada",
    val todaySchedule: List<ScheduleBlockEntity> = emptyList(),
    val completedTodayHint: String = "Registra comidas, agua y entrenamiento para ver tu avance."
)

class DashboardViewModel(private val container: AppContainer) : ViewModel() {
    private val today = LocalDate.now().toEpochDay()

    val uiState: StateFlow<DashboardUiState> = combine(
        listOf(
            container.userPreferences.profileFlow,
            container.userPreferences.waterFlow,
            container.weightDao.observeAll(),
            container.mealLogDao.observeByDate(today),
            container.workoutDao.observeRoutines(),
            container.scheduleDao.observeAll(),
            container.workoutDao.observeLogsForDate(today),
            container.workoutDao.observeRecentLogs()
        )
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val profile = values[0] as UserProfile
        @Suppress("UNCHECKED_CAST")
        val water = values[1] as WaterState
        @Suppress("UNCHECKED_CAST")
        val weights = values[2] as List<WeightEntryEntity>
        @Suppress("UNCHECKED_CAST")
        val meals = values[3] as List<MealLogEntity>
        @Suppress("UNCHECKED_CAST")
        val routines = values[4] as List<WorkoutRoutineEntity>
        @Suppress("UNCHECKED_CAST")
        val schedule = values[5] as List<ScheduleBlockEntity>
        @Suppress("UNCHECKED_CAST")
        val todayExerciseLogs = values[6] as List<ExerciseLogEntity>
        @Suppress("UNCHECKED_CAST")
        val recentExerciseLogs = values[7] as List<ExerciseLogEntity>

        val now = LocalDateTime.now()
        val dow = now.dayOfWeek.value
        val fmt = DateTimeFormatter.ofPattern("HH:mm")

        val nextWorkout = routines
            .mapNotNull { r ->
                val t = runCatching { LocalTime.parse(r.scheduledTime, fmt) }.getOrNull() ?: return@mapNotNull null
                val dayOffset = ((r.dayOfWeek - dow) + 7) % 7
                val candidateDate = now.toLocalDate().plusDays(dayOffset.toLong())
                var candidate = candidateDate.atTime(t)
                if (candidate.isBefore(now)) candidate = candidate.plusDays(7)
                candidate to r
            }
            .minByOrNull { it.first }
            ?.let { (_, r) -> "${dayNameEs(r.dayOfWeek)} ${r.scheduledTime} · ${r.name}" }
            ?: "Sin entrenamiento programado"

        val nextMeal = schedule
            .filter { it.type == "MEAL" && it.enabled }
            .mapNotNull { b ->
                val t = runCatching { LocalTime.parse(b.startTime, fmt) }.getOrNull() ?: return@mapNotNull null
                val dayOffset = ((b.dayOfWeek - dow) + 7) % 7
                val candidateDate = now.toLocalDate().plusDays(dayOffset.toLong())
                var candidate = candidateDate.atTime(t)
                if (candidate.isBefore(now)) candidate = candidate.plusDays(7)
                candidate to b
            }
            .minByOrNull { it.first }
            ?.let { (_, b) -> "${b.title} · ${b.startTime}" }
            ?: "Sin comida programada"

        val todaySchedule = schedule.filter { it.dayOfWeek == dow && it.enabled }
            .sortedBy { it.startTime }

        val weekStart = today - 6
        val weeklySessions = recentExerciseLogs
            .filter { it.completed && it.dateEpochDay >= weekStart }
            .map { it.dateEpochDay }
            .distinct()
            .size

        DashboardUiState(
            profile = profile,
            water = water,
            weightHistory = weights.sortedBy { it.dateEpochDay },
            latestWeight = weights.maxByOrNull { it.dateEpochDay }?.weightLb,
            todayCalories = meals.sumOf { it.calories },
            todayProtein = meals.sumOf { it.protein },
            todayCarbs = meals.sumOf { it.carbs },
            todayFat = meals.sumOf { it.fat },
            todayMealCount = meals.size,
            todayCompletedExercises = todayExerciseLogs.count { it.completed },
            weeklyWorkoutSessions = weeklySessions,
            nextWorkout = nextWorkout,
            nextMeal = nextMeal,
            todaySchedule = todaySchedule,
            completedTodayHint = if (meals.isEmpty()) {
                "Registra tus comidas para ver el resumen real del día."
            } else {
                "Llevas ${meals.size} registro(s) de comida hoy."
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun addWater(delta: Int) {
        viewModelScope.launch { container.userPreferences.addWater(delta) }
    }

    companion object {
        fun dayNameEs(dayOfWeek: Int): String = when (dayOfWeek) {
            1 -> "Lunes"
            2 -> "Martes"
            3 -> "Miércoles"
            4 -> "Jueves"
            5 -> "Viernes"
            6 -> "Sábado"
            7 -> "Domingo"
            else -> ""
        }

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DashboardViewModel(fitBSApp().container)
            }
        }
    }
}
