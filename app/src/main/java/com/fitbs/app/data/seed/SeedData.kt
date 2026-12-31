package com.fitbs.app.data.seed

import com.fitbs.app.data.local.entity.ExerciseEntity
import com.fitbs.app.data.local.entity.FoodItemEntity
import com.fitbs.app.data.local.entity.ReminderSettingEntity
import com.fitbs.app.data.local.entity.ScheduleBlockEntity
import com.fitbs.app.data.local.entity.WorkoutRoutineEntity

object SeedData {
    fun foodItems(): List<FoodItemEntity> = listOf(
        FoodItemEntity(name = "Huevos", caloriesPer100g = 143.0, proteinPer100g = 13.0, carbsPer100g = 1.1, fatPer100g = 10.0, referenceServingName = "1 huevo grande (50 g)", referenceServingGrams = 50.0, isEstimate = true),
        FoodItemEntity(name = "Avena", caloriesPer100g = 389.0, proteinPer100g = 16.9, carbsPer100g = 66.3, fatPer100g = 6.9, referenceServingName = "1/2 taza (40 g)", referenceServingGrams = 40.0, isEstimate = true),
        FoodItemEntity(name = "Guineo", caloriesPer100g = 89.0, proteinPer100g = 1.1, carbsPer100g = 22.8, fatPer100g = 0.3, referenceServingName = "1 mediano (118 g)", referenceServingGrams = 118.0, isEstimate = true),
        FoodItemEntity(name = "Pechuga de pollo", caloriesPer100g = 165.0, proteinPer100g = 31.0, carbsPer100g = 0.0, fatPer100g = 3.6, referenceServingName = "1 porción (120 g)", referenceServingGrams = 120.0, isEstimate = true),
        FoodItemEntity(name = "Arroz blanco cocido", caloriesPer100g = 130.0, proteinPer100g = 2.7, carbsPer100g = 28.2, fatPer100g = 0.3, referenceServingName = "1 taza (158 g)", referenceServingGrams = 158.0, isEstimate = true),
        FoodItemEntity(name = "Habichuelas cocidas", caloriesPer100g = 127.0, proteinPer100g = 8.7, carbsPer100g = 22.8, fatPer100g = 0.5, referenceServingName = "1/2 taza (90 g)", referenceServingGrams = 90.0, isEstimate = true),
        FoodItemEntity(name = "Pescado (tilapia)", caloriesPer100g = 96.0, proteinPer100g = 20.1, carbsPer100g = 0.0, fatPer100g = 1.7, referenceServingName = "1 filete (120 g)", referenceServingGrams = 120.0, isEstimate = true),
        FoodItemEntity(name = "Batata cocida", caloriesPer100g = 86.0, proteinPer100g = 1.6, carbsPer100g = 20.1, fatPer100g = 0.1, referenceServingName = "1 mediana (130 g)", referenceServingGrams = 130.0, isEstimate = true),
        FoodItemEntity(name = "Yogur griego natural", caloriesPer100g = 59.0, proteinPer100g = 10.3, carbsPer100g = 3.6, fatPer100g = 0.4, referenceServingName = "1 vaso (170 g)", referenceServingGrams = 170.0, isEstimate = true),
        FoodItemEntity(name = "Almendras", caloriesPer100g = 579.0, proteinPer100g = 21.2, carbsPer100g = 21.6, fatPer100g = 49.9, referenceServingName = "1 puñado (28 g)", referenceServingGrams = 28.0, isEstimate = true),
        FoodItemEntity(name = "Vegetales mixtos", caloriesPer100g = 35.0, proteinPer100g = 2.0, carbsPer100g = 7.0, fatPer100g = 0.2, referenceServingName = "1 taza (100 g)", referenceServingGrams = 100.0, isEstimate = true)
    )

    fun routines(): List<WorkoutRoutineEntity> = listOf(
        WorkoutRoutineEntity(id = 1, name = "Pecho, hombros y tríceps", dayOfWeek = 1, muscleGroups = "Pecho, Hombros, Tríceps", scheduledTime = "18:00"),
        WorkoutRoutineEntity(id = 2, name = "Piernas y abdomen", dayOfWeek = 3, muscleGroups = "Piernas, Abdomen", scheduledTime = "18:00"),
        WorkoutRoutineEntity(id = 3, name = "Espalda, bíceps y pecho", dayOfWeek = 6, muscleGroups = "Espalda, Bíceps, Pecho", scheduledTime = "13:30"),
        WorkoutRoutineEntity(id = 4, name = "Piernas, glúteos y abdomen", dayOfWeek = 7, muscleGroups = "Piernas, Glúteos, Abdomen", scheduledTime = "09:00")
    )

    fun exercises(): List<ExerciseEntity> = listOf(
        // Lunes
        ExerciseEntity(routineId = 1, name = "Press de banca", muscleGroup = "Pecho", sets = 4, reps = "8-12", restSeconds = 90),
        ExerciseEntity(routineId = 1, name = "Press inclinado con mancuernas", muscleGroup = "Pecho", sets = 3, reps = "10-12", restSeconds = 75),
        ExerciseEntity(routineId = 1, name = "Elevaciones laterales", muscleGroup = "Hombros", sets = 3, reps = "12-15", restSeconds = 60),
        ExerciseEntity(routineId = 1, name = "Press militar", muscleGroup = "Hombros", sets = 3, reps = "8-10", restSeconds = 90),
        ExerciseEntity(routineId = 1, name = "Extensión de tríceps en polea", muscleGroup = "Tríceps", sets = 3, reps = "10-12", restSeconds = 60),
        ExerciseEntity(routineId = 1, name = "Fondos en banco", muscleGroup = "Tríceps", sets = 3, reps = "12-15", restSeconds = 60, isHomeAlternative = true),
        ExerciseEntity(routineId = 1, name = "Flexiones", muscleGroup = "Pecho", sets = 3, reps = "12-20", restSeconds = 60, isHomeAlternative = true),

        // Miércoles
        ExerciseEntity(routineId = 2, name = "Sentadilla", muscleGroup = "Piernas", sets = 4, reps = "8-12", restSeconds = 120),
        ExerciseEntity(routineId = 2, name = "Prensa de piernas", muscleGroup = "Piernas", sets = 3, reps = "10-12", restSeconds = 90),
        ExerciseEntity(routineId = 2, name = "Zancadas", muscleGroup = "Piernas", sets = 3, reps = "10 por pierna", restSeconds = 75),
        ExerciseEntity(routineId = 2, name = "Peso muerto rumano", muscleGroup = "Piernas", sets = 3, reps = "10-12", restSeconds = 90),
        ExerciseEntity(routineId = 2, name = "Plancha", muscleGroup = "Abdomen", sets = 3, reps = "30-45 seg", restSeconds = 45),
        ExerciseEntity(routineId = 2, name = "Crunch abdominal", muscleGroup = "Abdomen", sets = 3, reps = "15-20", restSeconds = 45, isHomeAlternative = true),
        ExerciseEntity(routineId = 2, name = "Sentadilla sin peso", muscleGroup = "Piernas", sets = 3, reps = "15-20", restSeconds = 60, isHomeAlternative = true),

        // Sábado
        ExerciseEntity(routineId = 3, name = "Jalón al pecho", muscleGroup = "Espalda", sets = 4, reps = "8-12", restSeconds = 90),
        ExerciseEntity(routineId = 3, name = "Remo con mancuerna", muscleGroup = "Espalda", sets = 3, reps = "10-12", restSeconds = 75),
        ExerciseEntity(routineId = 3, name = "Curl con barra", muscleGroup = "Bíceps", sets = 3, reps = "10-12", restSeconds = 60),
        ExerciseEntity(routineId = 3, name = "Curl martillo", muscleGroup = "Bíceps", sets = 3, reps = "12", restSeconds = 60),
        ExerciseEntity(routineId = 3, name = "Press de banca plano", muscleGroup = "Pecho", sets = 3, reps = "8-10", restSeconds = 90),
        ExerciseEntity(routineId = 3, name = "Remo con mochila", muscleGroup = "Espalda", sets = 3, reps = "12-15", restSeconds = 60, isHomeAlternative = true),
        ExerciseEntity(routineId = 3, name = "Curl con botellas/mochila", muscleGroup = "Bíceps", sets = 3, reps = "12-15", restSeconds = 60, isHomeAlternative = true),

        // Domingo
        ExerciseEntity(routineId = 4, name = "Hip thrust", muscleGroup = "Glúteos", sets = 4, reps = "10-12", restSeconds = 90),
        ExerciseEntity(routineId = 4, name = "Peso muerto sumo", muscleGroup = "Piernas", sets = 3, reps = "8-10", restSeconds = 120),
        ExerciseEntity(routineId = 4, name = "Step-ups", muscleGroup = "Piernas", sets = 3, reps = "10 por pierna", restSeconds = 75),
        ExerciseEntity(routineId = 4, name = "Abducción de cadera", muscleGroup = "Glúteos", sets = 3, reps = "12-15", restSeconds = 60),
        ExerciseEntity(routineId = 4, name = "Elevación de piernas", muscleGroup = "Abdomen", sets = 3, reps = "12-15", restSeconds = 45),
        ExerciseEntity(routineId = 4, name = "Puente de glúteos", muscleGroup = "Glúteos", sets = 3, reps = "15-20", restSeconds = 45, isHomeAlternative = true),
        ExerciseEntity(routineId = 4, name = "Abdominales bicicleta", muscleGroup = "Abdomen", sets = 3, reps = "20", restSeconds = 45, isHomeAlternative = true)
    )

    fun scheduleBlocks(): List<ScheduleBlockEntity> = listOf(
        // Trabajo L-V
        ScheduleBlockEntity(title = "Trabajo", type = "WORK", dayOfWeek = 1, startTime = "08:00", endTime = "17:00"),
        ScheduleBlockEntity(title = "Trabajo", type = "WORK", dayOfWeek = 2, startTime = "08:00", endTime = "17:00"),
        ScheduleBlockEntity(title = "Trabajo", type = "WORK", dayOfWeek = 3, startTime = "08:00", endTime = "17:00"),
        ScheduleBlockEntity(title = "Trabajo", type = "WORK", dayOfWeek = 4, startTime = "08:00", endTime = "17:00"),
        ScheduleBlockEntity(title = "Trabajo", type = "WORK", dayOfWeek = 5, startTime = "08:00", endTime = "17:00"),
        // Universidad
        ScheduleBlockEntity(title = "Universidad", type = "UNIVERSITY", dayOfWeek = 2, startTime = "19:00", endTime = "22:00"),
        ScheduleBlockEntity(title = "Universidad", type = "UNIVERSITY", dayOfWeek = 4, startTime = "18:00", endTime = "21:00"),
        ScheduleBlockEntity(title = "Universidad", type = "UNIVERSITY", dayOfWeek = 5, startTime = "17:00", endTime = "22:00", notes = "Conflicto con salida del trabajo: configurar conexión desde el trabajo."),
        ScheduleBlockEntity(title = "Universidad", type = "UNIVERSITY", dayOfWeek = 6, startTime = "08:00", endTime = "12:00"),
        ScheduleBlockEntity(title = "Universidad", type = "UNIVERSITY", dayOfWeek = 6, startTime = "19:00", endTime = "20:00"),
        // Gimnasio
        ScheduleBlockEntity(title = "Gimnasio", type = "GYM", dayOfWeek = 1, startTime = "18:00", endTime = "19:30"),
        ScheduleBlockEntity(title = "Gimnasio", type = "GYM", dayOfWeek = 3, startTime = "18:00", endTime = "19:30"),
        ScheduleBlockEntity(title = "Gimnasio", type = "GYM", dayOfWeek = 6, startTime = "13:30", endTime = "15:00"),
        ScheduleBlockEntity(title = "Gimnasio", type = "GYM", dayOfWeek = 7, startTime = "09:00", endTime = "10:30"),
        // Descanso
        ScheduleBlockEntity(title = "Hora de dormir", type = "SLEEP", dayOfWeek = 1, startTime = "23:00", endTime = "23:30"),
        ScheduleBlockEntity(title = "Hora de dormir", type = "SLEEP", dayOfWeek = 2, startTime = "23:00", endTime = "23:30"),
        ScheduleBlockEntity(title = "Hora de dormir", type = "SLEEP", dayOfWeek = 3, startTime = "23:00", endTime = "23:30"),
        ScheduleBlockEntity(title = "Hora de dormir", type = "SLEEP", dayOfWeek = 4, startTime = "23:00", endTime = "23:30"),
        ScheduleBlockEntity(title = "Hora de dormir", type = "SLEEP", dayOfWeek = 5, startTime = "23:00", endTime = "23:30"),
        ScheduleBlockEntity(title = "Hora de dormir", type = "SLEEP", dayOfWeek = 6, startTime = "23:00", endTime = "23:30"),
        ScheduleBlockEntity(title = "Hora de dormir", type = "SLEEP", dayOfWeek = 7, startTime = "23:00", endTime = "23:30"),
        // Comidas
        ScheduleBlockEntity(title = "Desayuno", type = "MEAL", dayOfWeek = 1, startTime = "06:30", endTime = "07:00"),
        ScheduleBlockEntity(title = "Desayuno", type = "MEAL", dayOfWeek = 2, startTime = "06:30", endTime = "07:00"),
        ScheduleBlockEntity(title = "Desayuno", type = "MEAL", dayOfWeek = 3, startTime = "06:30", endTime = "07:00"),
        ScheduleBlockEntity(title = "Desayuno", type = "MEAL", dayOfWeek = 4, startTime = "06:30", endTime = "07:00"),
        ScheduleBlockEntity(title = "Desayuno", type = "MEAL", dayOfWeek = 5, startTime = "06:30", endTime = "07:00"),
        ScheduleBlockEntity(title = "Desayuno", type = "MEAL", dayOfWeek = 6, startTime = "06:30", endTime = "07:00"),
        ScheduleBlockEntity(title = "Desayuno", type = "MEAL", dayOfWeek = 7, startTime = "06:30", endTime = "07:00")
    )

    fun reminderSettings(): List<ReminderSettingEntity> = listOf(
        ReminderSettingEntity(key = "breakfast", title = "Desayuno", type = "MEAL", hour = 6, minute = 30, daysOfWeek = "1,2,3,4,5,6,7", enabled = true),
        ReminderSettingEntity(key = "snack_am", title = "Merienda (mañana)", type = "MEAL", hour = 10, minute = 30, daysOfWeek = "1,2,3,4,5,6,7", enabled = true),
        ReminderSettingEntity(key = "lunch", title = "Almuerzo", type = "MEAL", hour = 12, minute = 30, daysOfWeek = "1,2,3,4,5,6,7", enabled = true),
        ReminderSettingEntity(key = "snack_pm", title = "Merienda (tarde)", type = "MEAL", hour = 16, minute = 0, daysOfWeek = "1,2,3,4,5,6,7", enabled = true),
        ReminderSettingEntity(key = "dinner", title = "Cena", type = "MEAL", hour = 20, minute = 0, daysOfWeek = "1,2,3,4,5,6,7", enabled = true),
        ReminderSettingEntity(key = "water", title = "Beber agua", type = "WATER", hour = 9, minute = 0, daysOfWeek = "1,2,3,4,5,6,7", enabled = true),
        ReminderSettingEntity(key = "gym_mon", title = "Entrenamiento (lunes)", type = "WORKOUT", hour = 18, minute = 0, daysOfWeek = "1", enabled = true),
        ReminderSettingEntity(key = "gym_wed", title = "Entrenamiento (miércoles)", type = "WORKOUT", hour = 18, minute = 0, daysOfWeek = "3", enabled = true),
        ReminderSettingEntity(key = "gym_sat", title = "Entrenamiento (sábado)", type = "WORKOUT", hour = 13, minute = 30, daysOfWeek = "6", enabled = true),
        ReminderSettingEntity(key = "gym_sun", title = "Entrenamiento (domingo)", type = "WORKOUT", hour = 9, minute = 0, daysOfWeek = "7", enabled = true),
        ReminderSettingEntity(key = "sleep", title = "Preparación para dormir", type = "SLEEP", hour = 23, minute = 0, daysOfWeek = "1,2,3,4,5,6,7", enabled = true),
        ReminderSettingEntity(key = "weekly_weight", title = "Registro semanal de peso", type = "WEIGHT", hour = 8, minute = 0, daysOfWeek = "1", enabled = true),
        ReminderSettingEntity(key = "friday_class_connect", title = "Conectar a clase (viernes, desde trabajo)", type = "CUSTOM", hour = 16, minute = 50, daysOfWeek = "5", enabled = true)
    )
}
