package com.fitbs.app.ui.screens.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitbs.app.data.local.entity.ScheduleBlockEntity
import com.fitbs.app.ui.components.EmptyState
import com.fitbs.app.ui.components.SectionCard
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType

@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel = viewModel(factory = ScheduleViewModel.Factory)
) {
    val blocks by viewModel.blocks.collectAsState()
    var editing by remember { mutableStateOf<ScheduleBlockEntity?>(null) }
    var showNew by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNew = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(0.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = FitBSSpacing.ScreenHorizontal, vertical = FitBSSpacing.ScreenTop),
            verticalArrangement = Arrangement.spacedBy(FitBSSpacing.SectionGap)
        ) {
            Column {
                Text(
                    text = "Calendario y horarios",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(FitBSSpacing.TitleToSubtitle))
                Text(
                    text = "Edita tu horario de trabajo, universidad, gimnasio y descanso.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val days = (1..7).toList()
            days.forEach { day ->
                val dayBlocks = blocks.filter { it.dayOfWeek == day }
                SectionCard(title = dayName(day), subtitle = "${dayBlocks.size} actividad(es)") {
                    if (dayBlocks.isEmpty()) {
                        EmptyState("Sin actividades programadas.")
                    } else {
                        dayBlocks.forEach { block ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        block.title,
                                        style = FitBSType.BodyLargeEmphasis
                                    )
                                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                                    Text(
                                        "${typeLabel(block.type)} · ${block.startTime} - ${block.endTime}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (block.notes.isNotBlank()) {
                                        Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                                        Text(
                                            block.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { editing = block }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { viewModel.delete(block.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(60.dp))
        }
    }

    val target = editing ?: if (showNew) ScheduleBlockEntity(title = "", type = "PERSONAL", dayOfWeek = 1, startTime = "08:00", endTime = "09:00") else null
    if (target != null) {
        ScheduleDialog(
            initial = target,
            onDismiss = { editing = null; showNew = false },
            onSave = {
                viewModel.addOrUpdate(it)
                editing = null
                showNew = false
            }
        )
    }
}

@Composable
private fun ScheduleDialog(
    initial: ScheduleBlockEntity,
    onDismiss: () -> Unit,
    onSave: (ScheduleBlockEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var type by remember { mutableStateOf(initial.type) }
    var day by remember { mutableStateOf(initial.dayOfWeek.toString()) }
    var start by remember { mutableStateOf(initial.startTime) }
    var end by remember { mutableStateOf(initial.endTime) }
    var notes by remember { mutableStateOf(initial.notes) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial.id == 0L) "Agregar actividad" else "Editar actividad",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(FitBSSpacing.ItemGap)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") })
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Tipo (WORK/UNIVERSITY/GYM/MEAL/SLEEP/PERSONAL)") })
                OutlinedTextField(value = day, onValueChange = { day = it.filter(Char::isDigit) }, label = { Text("Día (1=Lun ... 7=Dom)") })
                OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Inicio (HH:mm)") })
                OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("Fin (HH:mm)") })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notas") })
                if (error != null) {
                    Text(
                        error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val dayInt = day.toIntOrNull()
                if (title.isBlank() || dayInt == null || dayInt !in 1..7 || !start.matches(Regex("\\d{2}:\\d{2}")) || !end.matches(Regex("\\d{2}:\\d{2}"))) {
                    error = "Completa título, día (1-7) y horas en formato HH:mm."
                } else {
                    onSave(initial.copy(title = title.trim(), type = type.trim().uppercase(), dayOfWeek = dayInt, startTime = start, endTime = end, notes = notes.trim()))
                }
            }) { Text("Guardar", style = FitBSType.TextButton, color = MaterialTheme.colorScheme.primary) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", style = FitBSType.TextButton)
            }
        }
    )
}

private fun dayName(day: Int): String = when (day) {
    1 -> "Lunes"
    2 -> "Martes"
    3 -> "Miércoles"
    4 -> "Jueves"
    5 -> "Viernes"
    6 -> "Sábado"
    7 -> "Domingo"
    else -> "Día"
}

private fun typeLabel(type: String): String = when (type) {
    "WORK" -> "Trabajo"
    "UNIVERSITY" -> "Universidad"
    "GYM" -> "Gimnasio"
    "MEAL" -> "Comida"
    "SLEEP" -> "Descanso"
    else -> "Personal"
}
