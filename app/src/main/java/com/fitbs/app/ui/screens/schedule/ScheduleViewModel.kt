package com.fitbs.app.ui.screens.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fitbs.app.data.local.entity.ScheduleBlockEntity
import com.fitbs.app.data.repository.AppContainer
import com.fitbs.app.ui.fitBSApp
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ScheduleViewModel(private val container: AppContainer) : ViewModel() {
    val blocks: StateFlow<List<ScheduleBlockEntity>> = container.scheduleDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addOrUpdate(block: ScheduleBlockEntity) {
        viewModelScope.launch {
            if (block.id == 0L) container.scheduleDao.insert(block) else container.scheduleDao.update(block)
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch { container.scheduleDao.deleteById(id) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ScheduleViewModel(fitBSApp().container) }
        }
    }
}
