package com.fitbs.app.ui.screens.training

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitbs.app.data.local.entity.ExerciseEntity
import com.fitbs.app.data.local.entity.WorkoutRoutineEntity
import com.fitbs.app.ui.components.EmptyState
import com.fitbs.app.ui.components.FitBSAccentBar
import com.fitbs.app.ui.components.FitBSBadge
import com.fitbs.app.ui.components.FitBSButton
import com.fitbs.app.ui.components.FitBSChoiceChip
import com.fitbs.app.ui.components.FitBSConfirmDialog
import com.fitbs.app.ui.components.FitBSHeroCard
import com.fitbs.app.ui.components.FitBSInlineBanner
import com.fitbs.app.ui.components.FitBSRingProgress
import com.fitbs.app.ui.components.FitBSScreenHeader
import com.fitbs.app.ui.components.FitBSSectionHeader
import com.fitbs.app.ui.components.FitBSWeekDayStrip
import com.fitbs.app.ui.components.SectionCard
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.OrangePrimary
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TrainingScreen(
    onStartActiveWorkout: (WorkoutRoutineEntity) -> Unit = {},
    onOpenExerciseDetail: (Long) -> Unit = {},
    viewModel: TrainingViewModel = viewModel(factory = TrainingViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    var elapsedSeconds by remember { mutableStateOf(0) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var showHomeOnly by remember { mutableStateOf(false) }
    var selectedExerciseForDetail by remember { mutableStateOf<ExerciseEntity?>(null) }
    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var showCreateCustomDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.isSessionActive, state.sessionStartedAtMillis) {
        if (state.isSessionActive && state.sessionStartedAtMillis != null) {
            val startedAt = state.sessionStartedAtMillis!!
            while (true) {
                elapsedSeconds = ((System.currentTimeMillis() - startedAt) / 1000).toInt()
                delay(1000)
            }
        } else {
            elapsedSeconds = 0
        }
    }
    LaunchedEffect(state.restRunning) {
        if (state.restRunning) {
            while (true) {
                delay(1000)
                viewModel.tickRest()
            }
        }
    }
    LaunchedEffect(message) {
        if (message != null) {
            delay(2600)
            message = null
        }
    }

    val todayDow = LocalDate.now().dayOfWeek.value
    val selectedRoutine = state.routines.find { it.routine.dayOfWeek == state.selectedDayOfWeek }
    val isToday = state.selectedDayOfWeek == todayDow
    val totalExercises = selectedRoutine?.exercises?.size ?: 0
    val gymExercises = selectedRoutine?.exercises?.filter { !it.isHomeAlternative } ?: emptyList()
    val homeExercises = selectedRoutine?.exercises?.filter { it.isHomeAlternative } ?: emptyList()
    val completedCount = if (isToday && totalExercises > 0) {
        selectedRoutine?.exercises?.count { ex -> state.todayLogs.any { it.exerciseId == ex.id && it.completed } } ?: 0
    } else 0
    val sessionProgress = if (totalExercises > 0) completedCount.toFloat() / totalExercises else 0f
    val routineMuscles = selectedRoutine?.exercises?.map { it.muscleGroup }?.distinct()?.joinToString(" · ").orEmpty()
    val historyGrouped = state.recentLogs
        .filter { it.completed }
        .groupBy { it.dateEpochDay }
        .toList()
        .sortedByDescending { it.first }
        .take(5)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = FitBSSpacing.ScreenHorizontal, vertical = FitBSSpacing.ScreenTop),
        verticalArrangement = Arrangement.spacedBy(FitBSSpacing.SectionGap)
    ) {
        FitBSScreenHeader(
            eyebrow = "ENTRENAMIENTO GYM & CASA",
            title = "Tu rutina diaria",
            subtitle = "Rutinas estructuradas, cargas, series e ilustraciones técnicas"
        )

        if (message != null) FitBSInlineBanner(message!!, onDismiss = { message = null })

        // Add Exercise Main Action Button
        FitBSButton(
            text = "+ Agregar ejercicio a la rutina",
            onClick = { showAddExerciseDialog = true },
            leadingIcon = Icons.Default.Add
        )

        // Weekly calendar strip
        FitBSWeekDayStrip(
            selectedDay = state.selectedDayOfWeek,
            onSelectDay = viewModel::selectDay,
            daysWithRoutine = state.routines.map { it.routine.dayOfWeek }.toSet(),
            todayDay = todayDow
        )

        // Hero: day routine with session controls & Start Workout Mode button
        FitBSHeroCard {
            val routineToStart = selectedRoutine?.routine
            if (routineToStart == null || selectedRoutine == null) {
                EmptyState("No hay rutina asignada para ${dayName(state.selectedDayOfWeek)}. Selecciona otro día.")
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        FitBSBadge("${dayName(state.selectedDayOfWeek)} · ${routineToStart.scheduledTime}")
                        Spacer(Modifier.height(FitBSSpacing.EyebrowToTitle))
                        Text(
                            text = routineToStart.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                        Text(
                            text = "Músculos: ${routineMuscles.ifBlank { "General" }} · ${routineToStart.durationMinutes} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isToday) {
                        Spacer(Modifier.width(10.dp))
                        FitBSRingProgress(progress = sessionProgress, size = 72.dp, strokeWidth = 7.dp) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$completedCount/$totalExercises", style = FitBSType.BodyEmphasis)
                                Spacer(Modifier.height(2.dp))
                                Text("ejerc.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
                if (isToday) {
                    if (state.isSessionActive) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(OrangePrimary.copy(alpha = 0.12f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = OrangePrimary)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("SESIÓN EN CURSO", style = FitBSType.Eyebrow, color = OrangePrimary)
                                Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                                Text(formatDuration(elapsedSeconds), style = MaterialTheme.typography.titleLarge)
                            }
                            FitBSButton(
                                text = "Finalizar",
                                onClick = { showFinishDialog = true },
                                leadingIcon = Icons.Default.Stop,
                                modifier = Modifier.width(140.dp)
                            )
                        }
                    } else {
                        FitBSButton(
                            text = "Iniciar Modo Entrenamiento",
                            onClick = {
                                viewModel.startSession(selectedRoutine)
                                onStartActiveWorkout(routineToStart)
                            },
                            leadingIcon = Icons.Default.PlayArrow
                        )
                    }
                } else {
                    Text(
                        text = "Los registros de progreso se activan el día de la rutina.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Active rest timer
        if (state.restSecondsRemaining > 0 || state.restRunning) {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DESCANSO", style = FitBSType.Eyebrow, color = OrangePrimary)
                        Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                        Text(
                            text = formatDuration(state.restSecondsRemaining),
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    val running = state.restRunning
                    FitBSChoiceChip(
                        label = if (running) "Pausar" else "Reanudar",
                        selected = false,
                        onClick = { if (running) viewModel.pauseRest() else viewModel.resumeRest() }
                    )
                    Spacer(Modifier.width(6.dp))
                    FitBSChoiceChip("Reiniciar", selected = false, onClick = viewModel::resetRest)
                }
            }
        }

        // Exercise list
        if (selectedRoutine != null) {
            FitBSSectionHeader(
                title = "Ejercicios de la Rutina",
                subtitle = "Toca la (i) para ver la técnica explicada de 2 pasos"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FitBSChoiceChip("Todos", !showHomeOnly, { showHomeOnly = false }, Modifier.weight(1f))
                FitBSChoiceChip("En casa", showHomeOnly, { showHomeOnly = true }, Modifier.weight(1f))
            }
            val visible = if (showHomeOnly) homeExercises else gymExercises
            if (visible.isEmpty()) {
                EmptyState(if (showHomeOnly) "No hay alternativas para entrenar en casa este día." else "No hay ejercicios registrados en esta rutina.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    visible.forEach { exercise ->
                        ExerciseRow(
                            exercise = exercise,
                            completed = isToday && state.todayLogs.any { it.exerciseId == exercise.id && it.completed },
                            loggedWeight = state.todayLogs.find { it.exerciseId == exercise.id }?.weightLb ?: exercise.weightLb,
                            enabledCheck = isToday,
                            onToggle = { checked ->
                                viewModel.logProgress(
                                    exercise,
                                    checked,
                                    state.todayLogs.find { it.exerciseId == exercise.id }?.weightLb ?: exercise.weightLb
                                )
                            },
                            onOpenDetail = {
                                selectedExerciseForDetail = exercise
                                onOpenExerciseDetail(exercise.id)
                            },
                            onStartRest = { viewModel.startRest(exercise.restSeconds) }
                        )
                    }
                }
            }
            if (!showHomeOnly && homeExercises.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    onClick = { showHomeOnly = true }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = OrangePrimary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Alternativas en casa", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                            Text("${homeExercises.size} ejercicios sin equipo para este día", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("Ver →", color = OrangePrimary, style = FitBSType.TextButton)
                    }
                }
            }
        }

        // Session history from real logs
        FitBSSectionHeader(title = "Historial de Sesiones", subtitle = "Ejercicios completados")
        SectionCard {
            if (historyGrouped.isEmpty()) {
                EmptyState("Aún no has registrado sesiones completadas.")
            } else {
                historyGrouped.forEach { (day, logs) ->
                    val date = LocalDate.ofEpochDay(day).format(
                        DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale.forLanguageTag("es-ES"))
                    ).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.forLanguageTag("es-ES")) else it.toString() }
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        FitBSAccentBar(modifier = Modifier.height(48.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(date, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                            Text(
                                text = "${logs.size} ejercicio(s) completado(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val names = logs.take(3).joinToString(", ") { exName(state, it.exerciseId) }
                            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                            Text(names, style = FitBSType.CaptionEmphasis, color = OrangePrimary)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (showFinishDialog) {
        FitBSConfirmDialog(
            title = "Finalizar entrenamiento",
            message = "Duración: ${formatDuration(elapsedSeconds)} · $completedCount de $totalExercises ejercicios completados. ¿Deseas cerrar la sesión?",
            confirmLabel = "Finalizar",
            onConfirm = {
                viewModel.finishSession()
                showFinishDialog = false
                message = "Sesión finalizada y guardada."
            },
            onDismiss = { showFinishDialog = false }
        )
    }

    if (showAddExerciseDialog) {
        AddExerciseToRoutineDialog(
            onDismiss = { showAddExerciseDialog = false },
            onSaveExercise = { dayNum, exerciseConfigured ->
                val targetRoutine = state.routines.find { it.routine.dayOfWeek == dayNum }
                if (targetRoutine != null) {
                    viewModel.addExerciseToRoutine(targetRoutine.routine.id, exerciseConfigured)
                    message = "Ejercicio '${exerciseConfigured.name}' agregado a la rutina del ${dayName(dayNum)}."
                } else {
                    val newRoutine = WorkoutRoutineEntity(
                        name = "Rutina del ${dayName(dayNum)}",
                        dayOfWeek = dayNum,
                        muscleGroups = exerciseConfigured.muscleGroup,
                        isUserCreated = true
                    )
                    viewModel.saveRoutine(newRoutine)
                    viewModel.addExerciseToRoutine(newRoutine.id, exerciseConfigured)
                    message = "Rutina creada y ejercicio '${exerciseConfigured.name}' guardado."
                }
                showAddExerciseDialog = false
            },
            onCreateCustom = {
                showAddExerciseDialog = false
                showCreateCustomDialog = true
            }
        )
    }

    if (showCreateCustomDialog) {
        CreateCustomExerciseDialog(
            onDismiss = { showCreateCustomDialog = false },
            onSaveCustomExercise = { customEx ->
                val targetRoutine = selectedRoutine?.routine ?: state.routines.firstOrNull()?.routine
                if (targetRoutine != null) {
                    viewModel.addExerciseToRoutine(targetRoutine.id, customEx)
                    message = "Ejercicio personalizado '${customEx.name}' creado y guardado."
                }
                showCreateCustomDialog = false
            }
        )
    }

    selectedExerciseForDetail?.let { ex ->
        ExerciseDetailDialog(
            exercise = ex,
            onDismiss = { selectedExerciseForDetail = null }
        )
    }
}

@Composable
private fun ExerciseRow(
    exercise: ExerciseEntity,
    completed: Boolean,
    loggedWeight: Double,
    enabledCheck: Boolean,
    onToggle: (Boolean) -> Unit,
    onOpenDetail: () -> Unit,
    onStartRest: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (completed) OrangePrimary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenDetail)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = completed,
                onCheckedChange = { onToggle(!completed) },
                enabled = enabledCheck,
                colors = CheckboxDefaults.colors(
                    checkedColor = OrangePrimary,
                    uncheckedColor = MaterialTheme.colorScheme.outline
                )
            )
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (completed) OrangePrimary else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                ) {
                    FitBSBadge("${exercise.sets} × ${exercise.reps}")
                    FitBSBadge("${exercise.restSeconds}s descanso", filled = false)
                    if (exercise.isHomeAlternative) FitBSBadge("CASA")
                }
                Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                Text(
                    text = "${exercise.muscleGroup} · ${if (loggedWeight > 0) "${fmt1(loggedWeight)} lb" else "Sin carga registrada"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onOpenDetail) {
                Icon(Icons.Default.Info, contentDescription = "Ver técnica explicada", tint = OrangePrimary)
            }
        }
    }
}

private fun exName(state: TrainingUiState, exerciseId: Long): String =
    state.routines.flatMap { it.exercises }.find { it.id == exerciseId }?.name ?: "Ejercicio"

private fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}

private fun fmt1(v: Double): String = String.format(Locale.US, "%.1f", v)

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
