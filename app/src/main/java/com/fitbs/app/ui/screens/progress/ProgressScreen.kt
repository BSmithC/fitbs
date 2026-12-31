package com.fitbs.app.ui.screens.progress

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitbs.app.data.local.entity.MeasurementEntryEntity
import com.fitbs.app.data.local.entity.WeightEntryEntity
import com.fitbs.app.ui.components.EmptyState
import com.fitbs.app.ui.components.FitBSAccentBar
import com.fitbs.app.ui.components.FitBSBadge
import com.fitbs.app.ui.components.FitBSButton
import com.fitbs.app.ui.components.FitBSConfirmDialog
import com.fitbs.app.ui.components.FitBSHeroCard
import com.fitbs.app.ui.components.FitBSInlineBanner
import com.fitbs.app.ui.components.FitBSOutlinedButton
import com.fitbs.app.ui.components.FitBSRingProgress
import com.fitbs.app.ui.components.FitBSScreenHeader
import com.fitbs.app.ui.components.FitBSSectionHeader
import com.fitbs.app.ui.components.SectionCard
import com.fitbs.app.ui.components.StatPill
import com.fitbs.app.ui.components.TimeFilterChips
import com.fitbs.app.ui.components.FitBSWeightChart
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.OrangePrimary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel = viewModel(factory = ProgressViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile

    var showWeightDialog by remember { mutableStateOf(false) }
    var showMeasureDialog by remember { mutableStateOf(false) }
    var weightToDelete by remember { mutableStateOf<WeightEntryEntity?>(null) }
    var measurementToDelete by remember { mutableStateOf<MeasurementEntryEntity?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    val latest = state.weights.maxByOrNull { it.dateEpochDay }?.weightLb
    val initial = state.weights.minByOrNull { it.dateEpochDay }?.weightLb
    val diffSinceInitial = if (latest != null && initial != null) initial - latest else null
    val rangeProgress = ((profile.initialWeightLb - (latest ?: profile.initialWeightLb)) /
        (profile.initialWeightLb - profile.targetWeightLb).coerceAtLeast(0.1)).toFloat().coerceIn(0f, 1f)
    val inTargetRange = latest != null && latest >= profile.targetMinLb && latest <= profile.targetMaxLb
    val weekDelta = if (state.currentWeekAvgWeight != null && state.previousWeekAvgWeight != null) {
        state.previousWeekAvgWeight!! - state.currentWeekAvgWeight!!
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = FitBSSpacing.ScreenHorizontal, vertical = FitBSSpacing.ScreenTop),
        verticalArrangement = Arrangement.spacedBy(FitBSSpacing.SectionGap)
    ) {
        FitBSScreenHeader(
            eyebrow = "PROGRESO",
            title = "Evolución física",
            subtitle = "Estadísticas calculadas únicamente con tus registros guardados"
        )

        if (message != null) FitBSInlineBanner(message!!, onDismiss = { message = null })

        TimeFilterChips(
            selectedDays = state.selectedDays,
            onSelectDays = viewModel::selectTimeRange
        )

        // Hero: initial / current / goal with progress ring
        FitBSHeroCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    FitBSBadge("PESO ACTUAL")
                    Spacer(Modifier.height(FitBSSpacing.EyebrowToTitle))
                    Text(
                        text = latest?.let { fmt1(it) } ?: "Sin datos",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                    Text(
                        text = if (diffSinceInitial != null) {
                            "${if (diffSinceInitial >= 0) "−" else "+"}${fmt1(abs(diffSinceInitial))} lb desde tu primer registro"
                        } else "Registra tu peso para empezar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FitBSRingProgress(progress = rangeProgress, size = 88.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${(rangeProgress * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(2.dp))
                        Text("meta", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill("Inicial", "${fmt1(profile.initialWeightLb)} lb", Modifier.weight(1f))
                StatPill("Objetivo", "${fmt1(profile.targetWeightLb)} lb", Modifier.weight(1f))
                StatPill(
                    "Diferencia",
                    diffSinceInitial?.let { "${if (it >= 0) "−" else "+"}${fmt1(abs(it))} lb" } ?: "—",
                    Modifier.weight(1f)
                )
            }
        }

        // Evolution chart (real saved data within selected range)
        FitBSSectionHeader(
            title = "Gráfica de evolución",
            subtitle = "Últimos ${state.selectedDays} días · línea punteada = peso objetivo"
        )
        SectionCard {
            if (state.filteredWeights.size < 2) {
                EmptyState(
                    "No hay al menos 2 registros de peso en los últimos ${state.selectedDays} días.",
                    actionLabel = "Registrar peso",
                    onAction = { showWeightDialog = true }
                )
            } else {
                FitBSWeightChart(
                    values = state.filteredWeights.map { it.dateEpochDay to it.weightLb },
                    targetWeight = profile.targetWeightLb,
                    height = 210.dp
                )
            }
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            FitBSButton(text = "Registrar peso", onClick = { showWeightDialog = true })
            Spacer(Modifier.height(FitBSSpacing.ItemGap))
            if (state.weights.isEmpty()) {
                EmptyState("No hay registros de peso guardados.")
            } else {
                state.weights.reversed().take(8).forEach { entry ->
                    WeightEntryRow(
                        entry = entry,
                        onDelete = { weightToDelete = entry }
                    )
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        // Weekly comparison
        FitBSSectionHeader(title = "Comparación semanal", subtitle = "Últimos 7 días frente a la semana anterior")
        SectionCard {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ComparisonTile(
                    label = "Peso medio",
                    current = state.currentWeekAvgWeight?.let { "${fmt1(it)} lb" } ?: "Sin datos",
                    previous = state.previousWeekAvgWeight?.let { "${fmt1(it)} lb" } ?: "Sin datos",
                    delta = weekDelta?.let { "${if (it >= 0) "−" else "+"}${fmt1(abs(it))} lb" },
                    modifier = Modifier.weight(1f)
                )
                ComparisonTile(
                    label = "Sesiones completadas",
                    current = "${state.weeklyWorkoutsCompleted}",
                    previous = "${state.previousWeekWorkoutsCompleted}",
                    delta = if (state.weeklyWorkoutsCompleted - state.previousWeekWorkoutsCompleted > 0) {
                        "+${state.weeklyWorkoutsCompleted - state.previousWeekWorkoutsCompleted}"
                    } else null,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Goals reached (only verifiable facts)
        FitBSSectionHeader(title = "Objetivos alcanzados", subtitle = "Estado real según tus datos")
        SectionCard {
            GoalStatusRow(
                achieved = inTargetRange,
                label = "Dentro del rango objetivo",
                detail = "${fmt1(profile.targetMinLb)} – ${fmt1(profile.targetMaxLb)} lb${if (latest != null) " · actual ${fmt1(latest)} lb" else ""}"
            )
            GoalStatusRow(
                achieved = (diffSinceInitial ?: 0.0) > 0,
                label = "Reducción de peso registrada",
                detail = diffSinceInitial?.let { "${fmt1(abs(it))} lb menos que en tu primer registro" }
                    ?: "Necesitas al menos 2 registros de peso"
            )
            GoalStatusRow(
                achieved = state.weeklyWorkoutsCompleted > 0,
                label = "Entrenamientos esta semana",
                detail = "${state.weeklyWorkoutsCompleted} sesión(es) con ejercicios completados"
            )
            GoalStatusRow(
                achieved = state.weights.size >= 2,
                label = "Seguimiento de evolución",
                detail = "${state.weights.size} registro(s) de peso guardados"
            )
        }

        // Body measurements
        FitBSSectionHeader(title = "Medidas corporales", subtitle = "Cintura, pecho, cadera, brazo y pierna")
        SectionCard {
            FitBSOutlinedButton(text = "Registrar medidas", onClick = { showMeasureDialog = true })
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            if (state.measurements.isEmpty()) {
                EmptyState("No hay medidas registradas.")
            } else {
                state.measurements.take(8).forEach { m ->
                    val date = LocalDate.ofEpochDay(m.dateEpochDay)
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    val parts = listOfNotNull(
                        m.waistCm?.let { "Cintura ${fmt1(it)} cm" },
                        m.chestCm?.let { "Pecho ${fmt1(it)} cm" },
                        m.hipCm?.let { "Cadera ${fmt1(it)} cm" },
                        m.armCm?.let { "Brazo ${fmt1(it)} cm" },
                        m.legCm?.let { "Pierna ${fmt1(it)} cm" }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FitBSAccentBar(modifier = Modifier.height(40.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(date, style = FitBSType.BodyLargeEmphasis)
                            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                            Text(parts.joinToString(" · ").ifBlank { "Sin valores" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (m.note.isNotBlank()) {
                                Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                                Text(m.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { measurementToDelete = m }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar medidas", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (showWeightDialog) {
        AddWeightDialog(
            onDismiss = { showWeightDialog = false },
            onSave = { weight, note ->
                viewModel.addWeight(weight, note)
                showWeightDialog = false
                message = "Peso registrado correctamente."
            }
        )
    }
    if (showMeasureDialog) {
        AddMeasurementDialog(
            onDismiss = { showMeasureDialog = false },
            onSave = { waist, chest, hip, arm, leg, note ->
                viewModel.addMeasurement(waist, chest, hip, arm, leg, note)
                showMeasureDialog = false
                message = "Medidas registradas correctamente."
            }
        )
    }
    weightToDelete?.let { entry ->
        FitBSConfirmDialog(
            title = "Eliminar registro",
            message = "¿Eliminar el peso de ${fmt1(entry.weightLb)} lb del ${dateText(entry.dateEpochDay)}?",
            confirmLabel = "Eliminar",
            onConfirm = {
                viewModel.deleteWeight(entry)
                weightToDelete = null
                message = "Registro eliminado."
            },
            onDismiss = { weightToDelete = null }
        )
    }
    measurementToDelete?.let { entry ->
        FitBSConfirmDialog(
            title = "Eliminar medidas",
            message = "¿Eliminar las medidas registradas el ${dateText(entry.dateEpochDay)}?",
            confirmLabel = "Eliminar",
            onConfirm = {
                viewModel.deleteMeasurement(entry)
                measurementToDelete = null
                message = "Medidas eliminadas."
            },
            onDismiss = { measurementToDelete = null }
        )
    }
}

@Composable
private fun WeightEntryRow(entry: WeightEntryEntity, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FitBSAccentBar(modifier = Modifier.height(34.dp))
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("${dateText(entry.dateEpochDay)} · ${fmt1(entry.weightLb)} lb", style = FitBSType.BodyLargeEmphasis)
            if (entry.note.isNotBlank()) {
                Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                Text(entry.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Eliminar peso", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ComparisonTile(label: String, current: String, previous: String, delta: String?, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
            Text(current, style = MaterialTheme.typography.headlineSmall, color = OrangePrimary)
            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
            Text("Semana anterior: $previous", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (delta != null) {
                Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                FitBSBadge("Variación $delta")
            }
        }
    }
}

@Composable
private fun GoalStatusRow(achieved: Boolean, label: String, detail: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(13.dp),
            color = if (achieved) OrangePrimary else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(26.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = if (achieved) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(5.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = FitBSType.BodyLargeEmphasis)
            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AddWeightDialog(onDismiss: () -> Unit, onSave: (Double, String) -> Unit) {
    var weight by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Registrar peso", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(FitBSSpacing.ItemGap)) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it.filterNum() },
                    label = { Text("Peso (lb)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Nota (opcional)") }, modifier = Modifier.fillMaxWidth())
                if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val w = weight.toDoubleOrNull()
                if (w == null || w <= 0 || w > 800) error = "Ingresa un peso válido en lb."
                else onSave(w, note)
            }) { Text("Guardar", style = FitBSType.TextButton, color = OrangePrimary) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", style = FitBSType.TextButton)
            }
        }
    )
}

@Composable
private fun AddMeasurementDialog(
    onDismiss: () -> Unit,
    onSave: (Double?, Double?, Double?, Double?, Double?, String) -> Unit
) {
    var waist by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var hip by remember { mutableStateOf("") }
    var arm by remember { mutableStateOf("") }
    var leg by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Registrar medidas", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(FitBSSpacing.ItemGap)
            ) {
                OutlinedTextField(value = waist, onValueChange = { waist = it.filterNum() }, label = { Text("Cintura (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = chest, onValueChange = { chest = it.filterNum() }, label = { Text("Pecho (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = hip, onValueChange = { hip = it.filterNum() }, label = { Text("Cadera (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = arm, onValueChange = { arm = it.filterNum() }, label = { Text("Brazo (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = leg, onValueChange = { leg = it.filterNum() }, label = { Text("Pierna (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Nota (opcional)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(waist.num(), chest.num(), hip.num(), arm.num(), leg.num(), note)
            }) { Text("Guardar", style = FitBSType.TextButton, color = OrangePrimary) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", style = FitBSType.TextButton)
            }
        }
    )
}

private fun String.filterNum(): String = filter { it.isDigit() || it == '.' || it == ',' }.replace(',', '.')
private fun String.num(): Double? = toDoubleOrNull()?.takeIf { it > 0 }
private fun fmt1(v: Double): String = String.format(Locale.US, "%.1f", v)
private fun dateText(epochDay: Long): String = LocalDate.ofEpochDay(epochDay)
    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
