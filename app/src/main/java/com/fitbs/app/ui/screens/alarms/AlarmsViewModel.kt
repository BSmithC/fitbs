package com.fitbs.app.ui.screens.alarms

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fitbs.app.data.local.entity.ReminderSettingEntity
import com.fitbs.app.notifications.ReminderScheduler
import com.fitbs.app.ui.fitBSApp
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class NextReminderUi(
    val id: Long,
    val title: String,
    val type: String,
    val whenText: String
)

data class AlarmsUiState(
    val reminders: List<ReminderSettingEntity> = emptyList(),
    val activeCount: Int = 0,
    val nextReminder: NextReminderUi? = null
)

class AlarmsViewModel(application: Application) : AndroidViewModel(application) {
    private val container = getApplication<com.fitbs.app.FitBSApp>().container

    val uiState: StateFlow<AlarmsUiState> = container.reminderDao.observeAll()
        .map { list ->
            val active = list.filter { it.enabled }
            val next = active
                .mapNotNull { r -> ReminderScheduler.nextTriggerDateTime(r)?.let { r to it } }
                .minByOrNull { it.second }
            AlarmsUiState(
                reminders = list,
                activeCount = active.size,
                nextReminder = next?.let { (r, dt) -> NextReminderUi(r.id, r.title, r.type, formatNext(dt)) }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AlarmsUiState())

    fun toggle(reminder: ReminderSettingEntity, enabled: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(enabled = enabled)
            container.reminderDao.update(updated)
            syncSchedules()
        }
    }

    fun toggleNotifications(reminder: ReminderSettingEntity, notifyEnabled: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(notifyEnabled = notifyEnabled)
            container.reminderDao.update(updated)
            syncSchedules()
        }
    }

    fun save(reminder: ReminderSettingEntity) {
        viewModelScope.launch {
            if (reminder.id == 0L) {
                container.reminderDao.insert(reminder.copy(key = reminder.key.ifBlank { "custom_${System.currentTimeMillis()}" }))
            } else {
                container.reminderDao.update(reminder)
            }
            syncSchedules()
        }
    }

    fun delete(reminder: ReminderSettingEntity) {
        viewModelScope.launch {
            container.reminderDao.deleteById(reminder.id)
            syncSchedules()
        }
    }

    fun resyncAll() {
        viewModelScope.launch { syncSchedules() }
    }

    private suspend fun syncSchedules() {
        val all = container.reminderDao.getAll()
        ReminderScheduler.sync(getApplication(), all)
    }

    companion object {
        private val dayFmt = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", Locale.forLanguageTag("es-ES"))

        private fun formatNext(dt: LocalDateTime): String {
            val now = LocalDateTime.now()
            val today = now.toLocalDate()
            val tomorrow = today.plusDays(1)
            val time = "%02d:%02d".format(dt.hour, dt.minute)
            return when (dt.toLocalDate()) {
                today -> "Hoy · $time"
                tomorrow -> "Mañana · $time"
                else -> dt.format(dayFmt).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.forLanguageTag("es-ES")) else it.toString() }
            }
        }

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { AlarmsViewModel(this.fitBSApp()) }
        }
    }
}
