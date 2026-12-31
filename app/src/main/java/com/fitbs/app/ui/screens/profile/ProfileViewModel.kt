package com.fitbs.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fitbs.app.data.local.datastore.UserProfile
import com.fitbs.app.data.local.entity.WeightEntryEntity
import com.fitbs.app.data.repository.AppContainer
import com.fitbs.app.ui.fitBSApp
import com.fitbs.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val email: String = "",
    val latestWeight: Double? = null,
    val enabledReminders: Int = 0
)

class ProfileViewModel(private val container: AppContainer) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        container.userPreferences.profileFlow,
        container.userPreferences.themeModeFlow,
        container.userPreferences.userEmailFlow,
        container.weightDao.observeLatest(),
        container.reminderDao.observeAll()
    ) { profile, theme, email, latestWeight: WeightEntryEntity?, reminders ->
        ProfileUiState(
            profile = profile,
            themeMode = theme,
            email = email,
            latestWeight = latestWeight?.weightLb,
            enabledReminders = reminders.count { it.enabled }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch { container.userPreferences.saveProfile(profile) }
    }

    fun savePhotoUri(uri: String) {
        viewModelScope.launch {
            container.userPreferences.saveProfile(currentProfile().copy(photoUri = uri))
        }
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { container.userPreferences.setThemeMode(mode) }
    }

    private suspend fun currentProfile(): UserProfile =
        container.userPreferences.profileFlow.first()

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ProfileViewModel(fitBSApp().container) }
        }
    }
}
