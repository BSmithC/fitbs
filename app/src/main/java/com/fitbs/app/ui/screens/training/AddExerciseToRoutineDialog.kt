package com.fitbs.app.ui.screens.training

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fitbs.app.data.local.entity.ExerciseEntity
import com.fitbs.app.data.seed.SeedData

import com.fitbs.app.ui.components.FitBSButton
import com.fitbs.app.ui.components.FitBSOutlinedButton
import com.fitbs.app.ui.components.FitBSTextField
import com.fitbs.app.ui.theme.OrangePrimary

@Composable
fun AddExerciseToRoutineDialog(
    onDismiss: () -> Unit,
    onSaveExercise: (selectedDay: Int, exercise: ExerciseEntity) -> Unit,
    onCreateCustom: () -> Unit
) {
    var step by remember { mutableStateOf(1) } // 1 = Catalog Search, 2 = Day & Config
    var searchQuery by remember { mutableStateOf("") }
    var selectedMuscleFilter by remember { mutableStateOf("TODOS") }
    var selectedTemplateExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

    // Configuration state for step 2
    var selectedDay by remember { mutableStateOf(1) } // 1=Lunes ... 7=Domingo
    var setsText by remember { mutableStateOf("4") }
    var repsText by remember { mutableStateOf("10-12") }
    var weightText by remember { mutableStateOf("30") }
    var restText by remember { mutableStateOf("60") }
    var notesText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val muscleGroups = listOf("TODOS", "Pecho", "Espalda", "Hombros", "Bíceps", "Tríceps", "Piernas", "Glúteos", "Abdomen", "Pantorrillas")
    val daysOfWeek = listOf(1 to "Lunes", 2 to "Martes", 3 to "Miércoles", 4 to "Jueves", 5 to "Viernes", 6 to "Sábado", 7 to "Domingo")

    val catalog = remember { SeedData.catalogExercises() }
    val filteredCatalog = remember(searchQuery, selectedMuscleFilter) {
        catalog.filter { ex ->
            val matchesQuery = searchQuery.isBlank() || ex.name.contains(searchQuery, ignoreCase = true) || ex.muscleGroup.contains(searchQuery, ignoreCase = true)
            val matchesMuscle = selectedMuscleFilter == "TODOS" || ex.muscleGroup.equals(selectedMuscleFilter, ignoreCase = true)
            matchesQuery && matchesMuscle
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (step == 2) {
                    IconButton(onClick = { step = 1 }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = OrangePrimary)
                    }
                }
                Text(
                    text = if (step == 1) "Seleccionar Ejercicio" else "Configurar para Rutina",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step == 1) {
                    // STEP 1: Search & Filter Catalog
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Buscar en el catálogo...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = OrangePrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Text("Grupo Muscular", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        muscleGroups.take(5).forEach { muscle ->
                            FilterChip(
                                selected = selectedMuscleFilter == muscle,
                                onClick = { selectedMuscleFilter = muscle },
                                label = { Text(muscle, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OrangePrimary, selectedLabelColor = Color.White)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        muscleGroups.drop(5).forEach { muscle ->
                            FilterChip(
                                selected = selectedMuscleFilter == muscle,
                                onClick = { selectedMuscleFilter = muscle },
                                label = { Text(muscle, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OrangePrimary, selectedLabelColor = Color.White)
                            )
                        }
                    }

                    FitBSOutlinedButton(
                        text = "+ Crear ejercicio personalizado",
                        onClick = onCreateCustom
                    )

                    Spacer(Modifier.height(4.dp))

                    filteredCatalog.forEach { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedTemplateExercise = item
                                    setsText = item.sets.toString()
                                    repsText = item.reps
                                    restText = item.restSeconds.toString()
                                    step = 2
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${item.muscleGroup} · ${item.sets} series × ${item.reps}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OrangePrimary
                                    )
                                }
                                TextButton(onClick = {
                                    selectedTemplateExercise = item
                                    setsText = item.sets.toString()
                                    repsText = item.reps
                                    restText = item.restSeconds.toString()
                                    step = 2
                                }) {
                                    Text("Seleccionar", fontWeight = FontWeight.Bold, color = OrangePrimary)
                                }
                            }
                        }
                    }
                } else {
                    // STEP 2: Configure & Select Day
                    val ex = selectedTemplateExercise
                    if (ex != null) {
                        Text(
                            text = ex.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Grupo Muscular: ${ex.muscleGroup}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OrangePrimary
                        )

                        // 2-Step Technique Preview
                        ExerciseTechniqueGraphic(
                            exerciseName = ex.name,
                            muscleGroup = ex.muscleGroup
                        )
                        Spacer(Modifier.height(8.dp))

                        // Day Picker (Lunes - Domingo)
                        Text("Día de entrenamiento asignado", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            daysOfWeek.chunked(4).forEach { rowDays ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowDays.forEach { (dayNum, dayNameStr) ->
                                        val isSelected = selectedDay == dayNum
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { selectedDay = dayNum },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) OrangePrimary else MaterialTheme.colorScheme.surfaceVariant,
                                            border = BorderStroke(1.dp, if (isSelected) OrangePrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = dayNameStr,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Configuration inputs
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FitBSTextField(value = setsText, onValueChange = { setsText = it.filter(Char::isDigit) }, label = "Series", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            FitBSTextField(value = repsText, onValueChange = { repsText = it }, label = "Repeticiones", modifier = Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FitBSTextField(value = weightText, onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' } }, label = "Peso (lb)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            FitBSTextField(value = restText, onValueChange = { restText = it.filter(Char::isDigit) }, label = "Descanso (seg)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        }
                        FitBSTextField(value = notesText, onValueChange = { notesText = it }, label = "Notas personales (opcional)")

                        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            if (step == 2) {
                FitBSButton(
                    text = "Guardar en mi rutina",
                    onClick = {
                        val ex = selectedTemplateExercise
                        val s = setsText.toIntOrNull()
                        val w = weightText.toDoubleOrNull() ?: 0.0
                        val r = restText.toIntOrNull() ?: 60

                        if (ex == null || s == null || s <= 0) {
                            error = "Ingresa un número de series válido."
                        } else {
                            val configuredExercise = ex.copy(
                                sets = s,
                                reps = repsText.ifBlank { "10-12" },
                                weightLb = w,
                                restSeconds = r,
                                notes = notesText.trim()
                            )
                            onSaveExercise(selectedDay, configuredExercise)
                        }
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
