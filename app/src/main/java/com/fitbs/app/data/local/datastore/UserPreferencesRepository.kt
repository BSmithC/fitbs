package com.fitbs.app.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fitbs.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "fitbs_preferences")

data class UserProfile(
    val name: String = "Benjamin",
    val age: Int = 21,
    val sex: String = "Masculino",
    val heightCm: Int = 175,
    val initialWeightLb: Double = 170.0,
    val targetWeightLb: Double = 155.0,
    val targetMinLb: Double = 155.0,
    val targetMaxLb: Double = 157.0,
    val calorieTarget: Int = 2150,
    val proteinTargetG: Int = 145,
    val carbTargetG: Int = 240,
    val fatTargetG: Int = 65,
    val bedtime: String = "23:00",
    val activityLevel: String = "Moderado",
    val dietPreference: String = "Variada",
    val photoUri: String = ""
)

data class WaterState(
    val dateEpochDay: Long = LocalDate.now().toEpochDay(),
    val glasses: Int = 0,
    val targetGlasses: Int = 8
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("name")
        val AGE = intPreferencesKey("age")
        val SEX = stringPreferencesKey("sex")
        val HEIGHT_CM = intPreferencesKey("height_cm")
        val INITIAL_WEIGHT = stringPreferencesKey("initial_weight_lb")
        val TARGET_WEIGHT = stringPreferencesKey("target_weight_lb")
        val TARGET_MIN = stringPreferencesKey("target_min_lb")
        val TARGET_MAX = stringPreferencesKey("target_max_lb")
        val CALORIE_TARGET = intPreferencesKey("calorie_target")
        val PROTEIN_TARGET = intPreferencesKey("protein_target_g")
        val BEDTIME = stringPreferencesKey("bedtime")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WATER_DATE = longPreferencesKey("water_date")
        val WATER_GLASSES = intPreferencesKey("water_glasses")
        val WATER_TARGET = intPreferencesKey("water_target")
        val SEED_DONE = booleanPreferencesKey("seed_done")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val CARB_TARGET = intPreferencesKey("carb_target_g")
        val FAT_TARGET = intPreferencesKey("fat_target_g")
        val ACTIVITY_LEVEL = stringPreferencesKey("activity_level")
        val DIET_PREFERENCE = stringPreferencesKey("diet_preference")
        val PHOTO_URI = stringPreferencesKey("profile_photo_uri")
    }

    val profileFlow: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            name = prefs[Keys.NAME] ?: "Benjamin",
            age = prefs[Keys.AGE] ?: 21,
            sex = prefs[Keys.SEX] ?: "Masculino",
            heightCm = prefs[Keys.HEIGHT_CM] ?: 175,
            initialWeightLb = prefs[Keys.INITIAL_WEIGHT]?.toDoubleOrNull() ?: 170.0,
            targetWeightLb = prefs[Keys.TARGET_WEIGHT]?.toDoubleOrNull() ?: 155.0,
            targetMinLb = prefs[Keys.TARGET_MIN]?.toDoubleOrNull() ?: 155.0,
            targetMaxLb = prefs[Keys.TARGET_MAX]?.toDoubleOrNull() ?: 157.0,
            calorieTarget = prefs[Keys.CALORIE_TARGET] ?: 2150,
            proteinTargetG = prefs[Keys.PROTEIN_TARGET] ?: 145,
            carbTargetG = prefs[Keys.CARB_TARGET] ?: 240,
            fatTargetG = prefs[Keys.FAT_TARGET] ?: 65,
            bedtime = prefs[Keys.BEDTIME] ?: "23:00",
            activityLevel = prefs[Keys.ACTIVITY_LEVEL] ?: "Moderado",
            dietPreference = prefs[Keys.DIET_PREFERENCE] ?: "Variada",
            photoUri = prefs[Keys.PHOTO_URI] ?: ""
        )
    }

    val themeModeFlow: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        runCatching { ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }

    val waterFlow: Flow<WaterState> = context.dataStore.data.map { prefs ->
        val today = LocalDate.now().toEpochDay()
        val storedDate = prefs[Keys.WATER_DATE] ?: today
        val glasses = if (storedDate == today) prefs[Keys.WATER_GLASSES] ?: 0 else 0
        WaterState(
            dateEpochDay = today,
            glasses = glasses,
            targetGlasses = prefs[Keys.WATER_TARGET] ?: 8
        )
    }

    val seedDoneFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.SEED_DONE] ?: false }

    val isLoggedInFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.IS_LOGGED_IN] ?: false }
    val userEmailFlow: Flow<String> = context.dataStore.data.map { it[Keys.USER_EMAIL] ?: "" }
    val rememberMeFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.REMEMBER_ME] ?: false }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NAME] = profile.name
            prefs[Keys.AGE] = profile.age
            prefs[Keys.SEX] = profile.sex
            prefs[Keys.HEIGHT_CM] = profile.heightCm
            prefs[Keys.INITIAL_WEIGHT] = profile.initialWeightLb.toString()
            prefs[Keys.TARGET_WEIGHT] = profile.targetWeightLb.toString()
            prefs[Keys.TARGET_MIN] = profile.targetMinLb.toString()
            prefs[Keys.TARGET_MAX] = profile.targetMaxLb.toString()
            prefs[Keys.CALORIE_TARGET] = profile.calorieTarget
            prefs[Keys.PROTEIN_TARGET] = profile.proteinTargetG
            prefs[Keys.CARB_TARGET] = profile.carbTargetG
            prefs[Keys.FAT_TARGET] = profile.fatTargetG
            prefs[Keys.BEDTIME] = profile.bedtime
            prefs[Keys.ACTIVITY_LEVEL] = profile.activityLevel
            prefs[Keys.DIET_PREFERENCE] = profile.dietPreference
            prefs[Keys.PHOTO_URI] = profile.photoUri
        }
    }

    suspend fun login(email: String, rememberMe: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.USER_EMAIL] = email
            prefs[Keys.REMEMBER_ME] = rememberMe
        }
    }

    suspend fun registerUser(name: String, email: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NAME] = name
            prefs[Keys.USER_EMAIL] = email
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.REMEMBER_ME] = true
        }
    }

    /**
     * Clears the local demo session. Profile/preferences data remain on device.
     */
    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
            prefs[Keys.REMEMBER_ME] = false
            prefs[Keys.USER_EMAIL] = ""
        }
    }

    /**
     * Invalidates a non-restorable session (logged in but "remember me" was disabled).
     * Used on cold start so the user is not restored silently without consent.
     */
    suspend fun clearTransientSession() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
            prefs[Keys.REMEMBER_ME] = false
            prefs[Keys.USER_EMAIL] = ""
        }
    }

    suspend fun addWater(delta: Int) {
        context.dataStore.edit { prefs ->
            val today = LocalDate.now().toEpochDay()
            val storedDate = prefs[Keys.WATER_DATE] ?: today
            val current = if (storedDate == today) prefs[Keys.WATER_GLASSES] ?: 0 else 0
            prefs[Keys.WATER_DATE] = today
            prefs[Keys.WATER_GLASSES] = (current + delta).coerceIn(0, 30)
        }
    }

    suspend fun setWaterTarget(target: Int) {
        context.dataStore.edit { it[Keys.WATER_TARGET] = target.coerceIn(1, 20) }
    }

    suspend fun markSeedDone() {
        context.dataStore.edit { it[Keys.SEED_DONE] = true }
    }
}
