package com.fitbs.app.ui.screens.alarms

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fitbs.app.FitBSApp
import com.fitbs.app.data.local.entity.ReminderSettingEntity
import com.fitbs.app.notifications.ReminderScheduler
import com.fitbs.app.ui.fitBSApp
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmsViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as FitBSApp).container

    val reminders: StateFlow<List<ReminderSettingEntity>> = container.reminderDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggle(reminder: ReminderSettingEntity, enabled: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(enabled = enabled)
            container.reminderDao.update(updated)
            ReminderScheduler.schedule(getApplication(), updated)
        }
    }

    fun save(reminder: ReminderSettingEntity) {
        viewModelScope.launch {
            if (reminder.id == 0L) {
                val id = container.reminderDao.insert(reminder)
                ReminderScheduler.schedule(getApplication(), reminder.copy(id = id))
            } else {
                container.reminderDao.update(reminder)
                ReminderScheduler.schedule(getApplication(), reminder)
            }
        }
    }

    fun delete(reminder: ReminderSettingEntity) {
        viewModelScope.launch {
            ReminderScheduler.cancel(getApplication(), reminder)
            container.reminderDao.deleteById(reminder.id)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { AlarmsViewModel(this.fitBSApp()) }
        }
    }
}
