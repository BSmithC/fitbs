package com.fitbs.app.ui.screens.training

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.fitbs.app.data.local.entity.ExerciseEntity

@Composable
fun ExerciseTechniqueGraphic(
    exerciseName: String,
    muscleGroup: String,
    modifier: Modifier = Modifier
) {
    val fake = ExerciseEntity(
        routineId = 0L,
        name = exerciseName,
        muscleGroup = muscleGroup,
        sets = 0,
        reps = ""
    )
    ExerciseDiagram(exercise = fake, phase = GuidePhase.START, modifier = modifier, showCaption = false)
}
