package com.fitbs.app.ui.screens.training

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitbs.app.data.local.entity.ExerciseEntity

import com.fitbs.app.ui.components.StatPill
import com.fitbs.app.ui.theme.OrangePrimary

@Composable
fun ExerciseDetailDialog(
    exercise: ExerciseEntity,
    onDismiss: () -> Unit
) {
    val materialStr = when {
        exercise.notes.isNotBlank() -> exercise.notes
        exercise.isHomeAlternative -> "Material en casa: Mochila / Botellas / Peso corporal"
        else -> "Equipamiento de Gimnasio"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Grupo Muscular: ${exercise.muscleGroup}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = OrangePrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Material Needed Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = OrangePrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, OrangePrimary.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = "MATERIAL: $materialStr",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OrangePrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Technique Graphic Component (Initial & Final Position)
                ExerciseTechniqueGraphic(
                    exerciseName = exercise.name,
                    muscleGroup = exercise.muscleGroup
                )

                // Exercise Specs Row
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatPill("Series", "${exercise.sets}", Modifier.weight(1f))
                    StatPill("Reps", exercise.reps, Modifier.weight(1f))
                    StatPill("Descanso", "${exercise.restSeconds}s", Modifier.weight(1f))
                }

                // Execution Instructions
                Column {
                    Text(
                        text = "Técnica Correcta",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = exercise.instructions.ifBlank {
                            "Mantén la espalda recta y el abdomen contraído. Realiza una fase concéntrica controlada de 2 segundos y desciende sintiendo la tensión muscular."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Common Mistakes to Avoid
                Column {
                    Text(
                        text = "Errores Frecuentes a Evitar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = exercise.commonMistakes.ifBlank {
                            "Evita utilizar inercia o balanceo del torso. No hiperextiendas las articulaciones al final del movimiento."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Entendido", fontWeight = FontWeight.Bold, color = OrangePrimary)
            }
        }
    )
}
