package com.fitbs.app.ui.screens.training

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitbs.app.data.local.entity.ExerciseEntity
import com.fitbs.app.ui.components.EmptyState
import com.fitbs.app.ui.components.FitBSAccentBar
import com.fitbs.app.ui.components.FitBSBackTopBar
import com.fitbs.app.ui.components.FitBSBadge
import com.fitbs.app.ui.components.FitBSButton
import com.fitbs.app.ui.components.FitBSHeroCard
import com.fitbs.app.ui.components.FitBSInlineBanner
import com.fitbs.app.ui.components.FitBSOutlinedButton
import com.fitbs.app.ui.components.FitBSSectionHeader
import com.fitbs.app.ui.components.FitBSTextField
import com.fitbs.app.ui.components.SectionCard
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.OrangePrimary
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ExerciseDetailScreen(
    exerciseId: Long,
    onBack: () -> Unit,
    trainingViewModel: TrainingViewModel,
    onStartRest: (Int) -> Unit = {},
    viewModel: ExerciseDetailViewModel = viewModel(factory = ExerciseDetailViewModel.Factory(exerciseId))
) {
    val detail by viewModel.uiState.collectAsState()
    val trainingState by trainingViewModel.uiState.collectAsState()
    val exercise = detail.exercise

    var weightText by remember(exercise) { mutableStateOf("") }
    var notes by remember(exercise) { mutableStateOf("") }
    var showEdit by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(message) {
        if (message != null) {
            delay(2600)
            message = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = FitBSSpacing.ScreenHorizontal, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(FitBSSpacing.SectionGap)
    ) {
        FitBSBackTopBar(title = "Detalle del ejercicio", onBack = onBack)

        if (exercise == null) {
            EmptyState("No se encontró el ejercicio.")
            return@Column
        }

        if (message != null) FitBSInlineBanner(message!!, onDismiss = { message = null })

        FitBSHeroCard {
            FitBSBadge(exercise.muscleGroup.uppercase())
            Spacer(Modifier.height(FitBSSpacing.EyebrowToTitle))
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(FitBSSpacing.ItemGap))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            ) {
                FitBSBadge("${exercise.sets} series")
                FitBSBadge(exercise.reps)
                FitBSBadge("${exercise.restSeconds} s descanso")
                if (exercise.isHomeAlternative) FitBSBadge("Alternativa casa")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SpecTile("Series", exercise.sets.toString(), Modifier.weight(1f))
            SpecTile("Repeticiones", exercise.reps, Modifier.weight(1f))
            SpecTile("Descanso", "${exercise.restSeconds}s", Modifier.weight(1f))
        }
        SpecTile("Carga habitual", if (exercise.weightLb > 0) "${fmt1(exercise.weightLb)} lb" else "Sin registro", Modifier.fillMaxWidth())

        if (trainingState.restSecondsRemaining > 0) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = OrangePrimary.copy(alpha = 0.12f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = OrangePrimary)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Descanso activo: ${formatDuration(trainingState.restSecondsRemaining)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = OrangePrimary
                    )
                }
            }
        }

        SectionCard {
            FitBSSectionHeader(title = "Registrar progreso", subtitle = "Guarda la carga utilizada hoy")
            FitBSTextField(
                value = weightText,
                onValueChange = { weightText = it.filterNum() },
                label = "Peso utilizado (lb)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Spacer(Modifier.height(10.dp))
            FitBSTextField(
                value = notes,
                onValueChange = { notes = it },
                label = "Notas de la serie (opcional)",
                singleLine = false
            )
            Spacer(Modifier.height(14.dp))
            val todayLog = trainingState.todayLogs.find { it.exerciseId == exercise.id }
            val completed = todayLog?.completed == true
            FitBSButton(
                text = if (completed) "Actualizar progreso de hoy" else "Marcar como completado",
                onClick = {
                    val weight = weightText.toDoubleOrNull() ?: todayLog?.weightLb ?: exercise.weightLb
                    trainingViewModel.logProgress(exercise, true, weight, notes)
                    message = "Progreso guardado para hoy."
                }
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FitBSOutlinedButton(
                    text = "Descanso ${exercise.restSeconds}s",
                    onClick = {
                        onStartRest(exercise.restSeconds)
                        message = "Temporizador de descanso iniciado."
                    },
                    modifier = Modifier.weight(1f)
                )
                if (completed) {
                    FitBSOutlinedButton(
                        text = "Desmarcar",
                        onClick = {
                            trainingViewModel.logProgress(exercise, false, 0.0)
                            message = "Registro de hoy eliminado."
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            FitBSOutlinedButton(
                text = "Editar series, repeticiones o carga",
                onClick = { showEdit = true }
            )
        }

        SectionCard {
            FitBSSectionHeader(title = "Historial del ejercicio", subtitle = "Registros reales guardados")
            if (detail.logs.isEmpty()) {
                EmptyState("Todavía no hay registros de progreso para este ejercicio.")
            } else {
                detail.logs.take(10).forEach { log ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FitBSAccentBar(modifier = Modifier.height(32.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = LocalDate.ofEpochDay(log.dateEpochDay).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                                style = FitBSType.BodyLargeEmphasis
                            )
                            if (log.notes.isNotBlank()) {
                                Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                                Text(log.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(
                            text = if (log.weightLb > 0) "${fmt1(log.weightLb)} lb" else "Sin carga",
                            style = FitBSType.Chip,
                            color = OrangePrimary
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (showEdit) {
        exercise?.let { safeExercise ->
            EditExerciseDialog(
                exercise = safeExercise,
            onDismiss = { showEdit = false },
            onSave = { updated ->
                viewModel.saveExercise(updated)
                showEdit = false
                message = "Ejercicio actualizado."
            }
            )
        }
    }
}

@Composable
private fun SpecTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
            Text(value, style = MaterialTheme.typography.titleMedium, color = OrangePrimary)
        }
    }
}

@Composable
private fun EditExerciseDialog(
    exercise: ExerciseEntity,
    onDismiss: () -> Unit,
    onSave: (ExerciseEntity) -> Unit
) {
    var sets by remember { mutableStateOf(exercise.sets.toString()) }
    var reps by remember { mutableStateOf(exercise.reps) }
    var rest by remember { mutableStateOf(exercise.restSeconds.toString()) }
    var weight by remember { mutableStateOf(if (exercise.weightLb > 0) fmt1(exercise.weightLb) else "") }
    var notes by remember { mutableStateOf(exercise.notes) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Editar ejercicio", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(FitBSSpacing.ItemGap)
            ) {
                OutlinedTextField(value = sets, onValueChange = { sets = it.filter { c -> c.isDigit() } }, label = { Text("Series") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = reps, onValueChange = { reps = it }, label = { Text("Repeticiones") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = rest, onValueChange = { rest = it.filter { c -> c.isDigit() } }, label = { Text("Descanso (segundos)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = weight, onValueChange = { weight = it.filterNum() }, label = { Text("Carga habitual (lb)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notas") }, modifier = Modifier.fillMaxWidth())
                if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val s = sets.toIntOrNull()
                val r = rest.toIntOrNull()
                val w = weight.toDoubleOrNull()
                if (s == null || s <= 0 || r == null || r < 0 || reps.isBlank() || (weight.isNotBlank() && w == null)) {
                    error = "Revisa los valores ingresados."
                } else {
                    onSave(
                        exercise.copy(
                            sets = s,
                            reps = reps.trim(),
                            restSeconds = r,
                            weightLb = w ?: 0.0,
                            notes = notes.trim()
                        )
                    )
                }
            }) { Text("Guardar", color = OrangePrimary, style = FitBSType.TextButton) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", style = FitBSType.TextButton)
            }
        }
    )
}

private fun String.filterNum(): String = filter { it.isDigit() || it == '.' || it == ',' }.replace(',', '.')
private fun fmt1(v: Double): String = String.format(Locale.US, "%.1f", v)
private fun formatDuration(seconds: Int): String = "%02d:%02d".format(seconds / 60, seconds % 60)
