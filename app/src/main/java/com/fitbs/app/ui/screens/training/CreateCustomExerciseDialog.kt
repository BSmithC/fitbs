package com.fitbs.app.ui.screens.training

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fitbs.app.data.local.entity.ExerciseEntity
import com.fitbs.app.ui.components.FitBSButton
import com.fitbs.app.ui.components.FitBSTextField
import com.fitbs.app.ui.theme.OrangePrimary

@Composable
fun CreateCustomExerciseDialog(
    onDismiss: () -> Unit,
    onSaveCustomExercise: (ExerciseEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedMuscleGroup by remember { mutableStateOf("Pecho") }
    var setsText by remember { mutableStateOf("4") }
    var repsText by remember { mutableStateOf("10-12") }
    var weightText by remember { mutableStateOf("0") }
    var restText by remember { mutableStateOf("60") }
    var instructionsText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val muscleGroups = listOf("Pecho", "Espalda", "Hombros", "Bíceps", "Tríceps", "Piernas", "Glúteos", "Abdomen", "Pantorrillas")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear Ejercicio Personalizado") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FitBSTextField(value = name, onValueChange = { name = it }, label = "Nombre del ejercicio")

                Text("Grupo Muscular", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    muscleGroups.take(5).forEach { muscle ->
                        FilterChip(
                            selected = selectedMuscleGroup == muscle,
                            onClick = { selectedMuscleGroup = muscle },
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
                            selected = selectedMuscleGroup == muscle,
                            onClick = { selectedMuscleGroup = muscle },
                            label = { Text(muscle, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OrangePrimary, selectedLabelColor = Color.White)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FitBSTextField(value = setsText, onValueChange = { setsText = it.filter(Char::isDigit) }, label = "Series", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    FitBSTextField(value = repsText, onValueChange = { repsText = it }, label = "Repeticiones", modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FitBSTextField(value = weightText, onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' } }, label = "Peso (lb)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    FitBSTextField(value = restText, onValueChange = { restText = it.filter(Char::isDigit) }, label = "Descanso (seg)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                FitBSTextField(value = instructionsText, onValueChange = { instructionsText = it }, label = "Instrucciones de ejecución (opcional)", singleLine = false)

                if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            FitBSButton(
                text = "Crear ejercicio",
                onClick = {
                    val s = setsText.toIntOrNull()
                    val w = weightText.toDoubleOrNull() ?: 0.0
                    val r = restText.toIntOrNull() ?: 60

                    if (name.isBlank() || s == null || s <= 0) {
                        error = "Ingresa nombre y series válidas."
                    } else {
                        val customEx = ExerciseEntity(
                            id = 0,
                            routineId = 0,
                            name = name.trim(),
                            muscleGroup = selectedMuscleGroup,
                            sets = s,
                            reps = repsText.ifBlank { "10-12" },
                            weightLb = w,
                            restSeconds = r,
                            instructions = instructionsText.trim(),
                            isCustom = true
                        )
                        onSaveCustomExercise(customEx)
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
