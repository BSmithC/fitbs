package com.fitbs.app.ui.screens.training

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitbs.app.data.local.entity.ExerciseEntity
import com.fitbs.app.data.local.entity.WorkoutRoutineEntity
import com.fitbs.app.ui.components.EmptyState

import com.fitbs.app.ui.components.FitBSButton
import com.fitbs.app.ui.components.FitBSOutlinedButton
import com.fitbs.app.ui.components.ProgressRow
import com.fitbs.app.ui.components.SectionCard
import com.fitbs.app.ui.components.StatPill
import com.fitbs.app.ui.theme.OrangePrimary
import kotlinx.coroutines.delay

@Composable
fun ActiveWorkoutScreen(
    routine: WorkoutRoutineEntity,
    exercises: List<ExerciseEntity>,
    onFinishWorkout: (List<ExerciseEntity>) -> Unit,
    onCancel: () -> Unit
) {
    var currentExerciseIndex by remember { mutableStateOf(0) }
    var currentSetIndex by remember { mutableStateOf(1) }
    var isResting by remember { mutableStateOf(false) }
    var restSecondsRemaining by remember { mutableStateOf(0) }
    var isRestRunning by remember { mutableStateOf(false) }
    var completedExercises by remember { mutableStateOf(setOf<Long>()) }

    val currentExercise = exercises.getOrNull(currentExerciseIndex)

    // Rest Countdown Timer
    LaunchedEffect(isRestRunning, restSecondsRemaining) {
        if (isRestRunning && restSecondsRemaining > 0) {
            delay(1000)
            restSecondsRemaining -= 1
        } else if (restSecondsRemaining <= 0) {
            isRestRunning = false
            isResting = false
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ENTRENAMIENTO EN CURSO",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OrangePrimary
                    )
                    Text(
                        text = routine.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                FitBSOutlinedButton(
                    text = "Salir",
                    onClick = onCancel,
                    modifier = Modifier.width(90.dp)
                )
            }

            if (currentExercise == null || exercises.isEmpty()) {
                EmptyState("No hay ejercicios disponibles en esta rutina.")
            } else {
                // Workout Overall Progress
                val workoutProgress = (currentExerciseIndex.toFloat() / exercises.size.toFloat()).coerceIn(0f, 1f)
                ProgressRow(
                    label = "Progreso del entrenamiento",
                    value = "Ejercicio ${currentExerciseIndex + 1} de ${exercises.size}",
                    progress = workoutProgress
                )

                // Current Exercise Card
                SectionCard(
                    title = currentExercise.name,
                    subtitle = "Grupo Muscular: ${currentExercise.muscleGroup}"
                ) {
                    // Exercise Technique Illustration
                    ExerciseTechniqueGraphic(
                        exerciseName = currentExercise.name,
                        muscleGroup = currentExercise.muscleGroup
                    )
                    Spacer(Modifier.height(14.dp))

                    // Exercise Current Set Specs
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatPill(
                            label = "Serie Actual",
                            value = "Serie $currentSetIndex / ${currentExercise.sets}",
                            modifier = Modifier.weight(1f)
                        )
                        StatPill(
                            label = "Repeticiones",
                            value = currentExercise.reps,
                            modifier = Modifier.weight(1f)
                        )
                        StatPill(
                            label = "Carga",
                            value = if (currentExercise.weightLb > 0) "${currentExercise.weightLb} lb" else "Sin peso",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Rest Timer Section
                if (isResting && restSecondsRemaining > 0) {
                    SectionCard(
                        title = "Tiempo de Descanso",
                        subtitle = "Recuperación para la siguiente serie"
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "%02d:%02d".format(restSecondsRemaining / 60, restSecondsRemaining % 60),
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Black,
                                color = OrangePrimary
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FitBSOutlinedButton(
                                    text = "+10s",
                                    onClick = { restSecondsRemaining += 10 },
                                    modifier = Modifier.weight(1f)
                                )
                                FitBSButton(
                                    text = "Saltar descanso",
                                    onClick = {
                                        restSecondsRemaining = 0
                                        isRestRunning = false
                                        isResting = false
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                } else {
                    // Execution Action Buttons
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FitBSButton(
                            text = "Completar Serie $currentSetIndex",
                            onClick = {
                                if (currentSetIndex < currentExercise.sets) {
                                    currentSetIndex += 1
                                    // Start rest timer
                                    restSecondsRemaining = currentExercise.restSeconds
                                    isRestRunning = true
                                    isResting = true
                                } else {
                                    // Exercise Completed
                                    completedExercises = completedExercises + currentExercise.id
                                    if (currentExerciseIndex < exercises.size - 1) {
                                        currentExerciseIndex += 1
                                        currentSetIndex = 1
                                        restSecondsRemaining = currentExercise.restSeconds
                                        isRestRunning = true
                                        isResting = true
                                    } else {
                                        onFinishWorkout(exercises)
                                    }
                                }
                            }
                        )

                        if (currentExerciseIndex < exercises.size - 1) {
                            FitBSOutlinedButton(
                                text = "Siguiente Ejercicio →",
                                onClick = {
                                    completedExercises = completedExercises + currentExercise.id
                                    currentExerciseIndex += 1
                                    currentSetIndex = 1
                                    isResting = false
                                }
                            )
                        } else {
                            FitBSOutlinedButton(
                                text = "Finalizar Entrenamiento ✓",
                                onClick = { onFinishWorkout(exercises) }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
