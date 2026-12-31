package com.fitbs.app.ui.screens.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitbs.app.data.local.entity.ScheduleBlockEntity
import com.fitbs.app.ui.components.EmptyState
import com.fitbs.app.ui.components.FitBSAccentBar
import com.fitbs.app.ui.components.FitBSBadge
import com.fitbs.app.ui.components.FitBSChoiceChip
import com.fitbs.app.ui.components.FitBSHeroCard
import com.fitbs.app.ui.components.FitBSInlineBanner
import com.fitbs.app.ui.components.FitBSScreenHeader
import com.fitbs.app.ui.components.FitBSSectionHeader
import com.fitbs.app.ui.components.FitBSTextField
import com.fitbs.app.ui.components.FitBSWeekDayStrip
import com.fitbs.app.ui.components.SectionCard
import com.fitbs.app.ui.components.StatPill
import com.fitbs.app.ui.theme.BlackSecondary
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.LocalFitBSDarkTheme
import com.fitbs.app.ui.theme.OrangePrimary
import java.time.LocalDate

private val SCHEDULE_TYPES = listOf(
    "WORK" to "Trabajo",
    "UNIVERSITY" to "Universidad",
    "GYM" to "Gimnasio",
    "MEAL" to "Comida",
    "SLEEP" to "Descanso",
    "PERSONAL" to "Personal"
)

@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel = viewModel(factory = ScheduleViewModel.Factory)
) {
    val blocks by viewModel.blocks.collectAsState()
    val todayDow = LocalDate.now().dayOfWeek.value
    var selectedDay by remember { mutableStateOf(todayDow) }
    var editing by remember { mutableStateOf<ScheduleBlockEntity?>(null) }
    var showNew by remember { mutableStateOf(false) }

    val dayBlocks = blocks.filter { it.dayOfWeek == selectedDay }.sortedBy { it.startTime }
    val daysWithBlocks = blocks.map { it.dayOfWeek }.toSet()
    val dayMinutes = dayBlocks.sumOf { blockMinutes(it.startTime, it.endTime) }
    val weekMinutes = blocks.sumOf { blockMinutes(it.startTime, it.endTime) }
    val activeDays = daysWithBlocks.size

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNew = true },
                containerColor = OrangePrimary,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(0.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar actividad")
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
            FitBSScreenHeader(
                eyebrow = "AGENDA",
                title = "Tu semana",
                subtitle = "Organiza trabajo, universidad, gimnasio y descanso"
            )

            FitBSWeekDayStrip(
                selectedDay = selectedDay,
                onSelectDay = { selectedDay = it },
                daysWithRoutine = daysWithBlocks,
                todayDay = todayDow
            )

            FitBSHeroCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        FitBSBadge(if (selectedDay == todayDow) "HOY" else "AGENDA DEL DÍA")
                        Spacer(Modifier.height(FitBSSpacing.EyebrowToTitle))
                        Text(
                            text = dayName(selectedDay),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                        Text(
                            text = if (dayBlocks.isEmpty()) "Sin actividades programadas"
                            else "${dayBlocks.size} actividad(es) · ${formatMinutes(dayMinutes)} planificados",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatPill(
                        label = "ACTIVIDADES",
                        value = "${dayBlocks.size}",
                        modifier = Modifier.weight(1f)
                    )
                    StatPill(
                        label = "TIEMPO DEL DÍA",
                        value = formatMinutes(dayMinutes),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            FitBSSectionHeader(
                title = "Horario de ${dayName(selectedDay)}",
                subtitle = if (dayBlocks.isEmpty()) null else "Ordenado por hora de inicio",
                actionLabel = "Agregar",
                onAction = { showNew = true }
            )

            if (dayBlocks.isEmpty()) {
                EmptyState(
                    message = "Sin actividades programadas para ${dayName(selectedDay)}.",
                    actionLabel = "Agregar actividad",
                    onAction = { showNew = true }
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(FitBSSpacing.ItemGap)) {
                    dayBlocks.forEachIndexed { index, block ->
                        ScheduleTimelineRow(
                            block = block,
                            showConnector = index < dayBlocks.lastIndex,
                            onEdit = { editing = block },
                            onDelete = { viewModel.delete(block.id) }
                        )
                    }
                }
            }

            FitBSSectionHeader(
                title = "Resumen semanal",
                subtitle = "$activeDays día(s) activo(s) · ${blocks.size} actividad(es) · ${formatMinutes(weekMinutes)}"
            )

            SectionCard {
                WeekActivityBars(
                    blocks = blocks,
                    selectedDay = selectedDay,
                    onSelectDay = { selectedDay = it }
                )
            }

            Spacer(Modifier.height(72.dp))
        }
    }

    val target = editing ?: if (showNew) {
        ScheduleBlockEntity(
            title = "",
            type = "PERSONAL",
            dayOfWeek = selectedDay,
            startTime = "08:00",
            endTime = "09:00"
        )
    } else null
    if (target != null) {
        ScheduleDialog(
            initial = target,
            onDismiss = { editing = null; showNew = false },
            onSave = {
                viewModel.addOrUpdate(it)
                selectedDay = it.dayOfWeek
                editing = null
                showNew = false
            }
        )
    }
}

@Composable
private fun ScheduleTimelineRow(
    block: ScheduleBlockEntity,
    showConnector: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.width(58.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = block.startTime,
                style = FitBSType.Chip,
                color = OrangePrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = block.endTime,
                style = FitBSType.CaptionEmphasis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (showConnector) {
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(30.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(OrangePrimary.copy(alpha = 0.35f))
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(modifier = Modifier.padding(14.dp)) {
                FitBSAccentBar(modifier = Modifier.height(44.dp))
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    FitBSBadge(typeLabel(block.type))
                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                    Text(
                        text = block.title,
                        style = FitBSType.BodyLargeEmphasis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                    Text(
                        text = "${block.startTime} - ${block.endTime} · ${formatMinutes(blockMinutes(block.startTime, block.endTime))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (block.notes.isNotBlank()) {
                        Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                        Text(
                            text = block.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekActivityBars(
    blocks: List<ScheduleBlockEntity>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit
) {
    val counts = (1..7).associateWith { day -> blocks.count { it.dayOfWeek == day } }
    val maxCount = (counts.values.maxOrNull() ?: 1).coerceAtLeast(1)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        (1..7).forEach { day ->
            val count = counts[day] ?: 0
            val selected = day == selectedDay
            val barHeight = if (count == 0) 6.dp else (18 + 54 * count / maxCount).dp
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) OrangePrimary.copy(alpha = 0.14f)
                        else Color.Transparent
                    )
                    .padding(vertical = 8.dp, horizontal = 2.dp)
                    .clickable { onSelectDay(day) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (count == 0) "·" else "$count",
                    style = FitBSType.Badge,
                    color = if (selected) OrangePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .height(barHeight)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (count == 0) MaterialTheme.colorScheme.surfaceVariant
                            else if (selected) OrangePrimary
                            else OrangePrimary.copy(alpha = 0.45f)
                        )
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = dayShortName(day),
                    style = FitBSType.Badge,
                    color = if (selected) OrangePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ScheduleDialog(
    initial: ScheduleBlockEntity,
    onDismiss: () -> Unit,
    onSave: (ScheduleBlockEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var type by remember { mutableStateOf(initial.type.ifBlank { "PERSONAL" }) }
    var day by remember { mutableStateOf(initial.dayOfWeek) }
    var start by remember { mutableStateOf(initial.startTime) }
    var end by remember { mutableStateOf(initial.endTime) }
    var notes by remember { mutableStateOf(initial.notes) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (LocalFitBSDarkTheme.current) BlackSecondary else MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (initial.id == 0L) "Agregar actividad" else "Editar actividad",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(FitBSSpacing.ItemGap)
            ) {
                FitBSTextField(value = title, onValueChange = { title = it }, label = "Título")
                Text(
                    text = "TIPO",
                    style = FitBSType.Eyebrow,
                    color = OrangePrimary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SCHEDULE_TYPES.forEach { (key, label) ->
                        FitBSChoiceChip(
                            label = label,
                            selected = type == key,
                            onClick = { type = key }
                        )
                    }
                }
                Text(
                    text = "DÍA",
                    style = FitBSType.Eyebrow,
                    color = OrangePrimary
                )
                FitBSWeekDayStrip(
                    selectedDay = day,
                    onSelectDay = { day = it }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FitBSTextField(
                        value = start,
                        onValueChange = { start = it },
                        label = "Inicio (HH:mm)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    FitBSTextField(
                        value = end,
                        onValueChange = { end = it },
                        label = "Fin (HH:mm)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                FitBSTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Notas",
                    singleLine = false
                )
                if (error != null) {
                    FitBSInlineBanner(error!!, isError = true)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank() || !start.matches(Regex("\\d{2}:\\d{2}")) || !end.matches(Regex("\\d{2}:\\d{2}"))) {
                    error = "Completa el título y las horas en formato HH:mm."
                } else {
                    onSave(
                        initial.copy(
                            title = title.trim(),
                            type = type.trim().uppercase(),
                            dayOfWeek = day,
                            startTime = start,
                            endTime = end,
                            notes = notes.trim()
                        )
                    )
                }
            }) {
                Text("Guardar", style = FitBSType.TextButton, color = OrangePrimary)
            }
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

private fun dayShortName(day: Int): String = when (day) {
    1 -> "L"
    2 -> "M"
    3 -> "X"
    4 -> "J"
    5 -> "V"
    6 -> "S"
    7 -> "D"
    else -> "·"
}

private fun typeLabel(type: String): String = SCHEDULE_TYPES.firstOrNull { it.first == type }?.second ?: "Personal"

private fun blockMinutes(start: String, end: String): Int {
    val s = parseTime(start) ?: return 0
    val e = parseTime(end) ?: return 0
    return (e - s).let { if (it < 0) it + 24 * 60 else it }
}

private fun parseTime(time: String): Int? {
    val parts = time.split(":")
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    return h * 60 + m
}

private fun formatMinutes(total: Int): String {
    val hours = total / 60
    val mins = total % 60
    return when {
        hours == 0 -> "$mins min"
        mins == 0 -> "$hours h"
        else -> "$hours h $mins min"
    }
}
