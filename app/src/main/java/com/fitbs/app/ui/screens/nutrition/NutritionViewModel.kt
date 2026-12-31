package com.fitbs.app.ui.screens.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fitbs.app.data.local.datastore.UserProfile
import com.fitbs.app.data.local.entity.FoodItemEntity
import com.fitbs.app.data.local.entity.MealLogEntity
import com.fitbs.app.data.repository.AppContainer
import com.fitbs.app.ui.fitBSApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class NutritionUiState(
    val profile: UserProfile = UserProfile(),
    val selectedDateEpochDay: Long = LocalDate.now().toEpochDay(),
    val foods: List<FoodItemEntity> = emptyList(),
    val todayLogs: List<MealLogEntity> = emptyList(),
    val recentLogs: List<MealLogEntity> = emptyList(),
    val totalCalories: Double = 0.0,
    val totalProtein: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val totalFat: Double = 0.0
)

class NutritionViewModel(private val container: AppContainer) : ViewModel() {
    private val selectedDate = MutableStateFlow(LocalDate.now().toEpochDay())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val logsForDate = selectedDate.flatMapLatest { container.mealLogDao.observeByDate(it) }

    val uiState: StateFlow<NutritionUiState> = combine(
        container.userPreferences.profileFlow,
        selectedDate,
        container.foodDao.observeAll(),
        logsForDate,
        container.mealLogDao.observeRecent()
    ) { profile, date, foods, todayLogs, recent ->
        NutritionUiState(
            profile = profile,
            selectedDateEpochDay = date,
            foods = foods,
            todayLogs = todayLogs,
            recentLogs = recent,
            totalCalories = todayLogs.sumOf { it.calories },
            totalProtein = todayLogs.sumOf { it.protein },
            totalCarbs = todayLogs.sumOf { it.carbs },
            totalFat = todayLogs.sumOf { it.fat }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NutritionUiState())

    fun setSelectedDate(epochDay: Long) {
        selectedDate.value = epochDay
    }

    fun addFood(
        name: String,
        calories: Double,
        protein: Double,
        carbs: Double,
        fat: Double,
        servingName: String,
        servingGrams: Double
    ) {
        viewModelScope.launch {
            container.foodDao.insert(
                FoodItemEntity(
                    name = name.trim(),
                    caloriesPer100g = calories,
                    proteinPer100g = protein,
                    carbsPer100g = carbs,
                    fatPer100g = fat,
                    referenceServingName = servingName.ifBlank { "100 g" },
                    referenceServingGrams = servingGrams,
                    isEstimate = true,
                    isCustom = true
                )
            )
        }
    }

    fun deleteFood(food: FoodItemEntity) {
        viewModelScope.launch { container.foodDao.delete(food) }
    }

    fun logMeal(mealType: String, food: FoodItemEntity, grams: Double) {
        val factor = grams / 100.0
        val entry = MealLogEntity(
            dateEpochDay = selectedDate.value,
            mealType = mealType,
            foodName = food.name,
            grams = grams,
            calories = food.caloriesPer100g * factor,
            protein = food.proteinPer100g * factor,
            carbs = food.carbsPer100g * factor,
            fat = food.fatPer100g * factor
        )
        viewModelScope.launch { container.mealLogDao.insert(entry) }
    }

    fun deleteLog(entry: MealLogEntity) {
        viewModelScope.launch { container.mealLogDao.delete(entry) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { NutritionViewModel(fitBSApp().container) }
        }
    }
}
