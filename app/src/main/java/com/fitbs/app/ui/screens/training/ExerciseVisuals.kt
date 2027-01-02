package com.fitbs.app.ui.screens.training

import android.content.Context
import androidx.annotation.DrawableRes
import com.fitbs.app.R
import com.fitbs.app.data.local.entity.ExerciseEntity
import com.fitbs.app.data.local.entity.WorkoutRoutineEntity
import java.util.Locale

enum class MovementPattern(val label: String) {
    PRESS("Empuje"),
    SQUAT("Sentadilla"),
    LUNGE("Zancada"),
    HINGE("Bisagra de cadera"),
    PULL("Tirón"),
    CURL("Flexión de brazo"),
    CORE("Core"),
    RAISE("Elevación"),
    CUSTOM("Personalizado")
}

data class ExerciseVisualGuide(
    val pattern: MovementPattern,
    val startLabel: String,
    val endLabel: String,
    val startingPosition: String,
    val movement: String,
    val technique: String,
    val commonMistakes: String,
    @DrawableRes val startRes: Int = 0,
    @DrawableRes val endRes: Int = 0
)

object ExerciseVisuals {

    /** Local images are resolved by resource name; when missing, a per-pattern diagram is drawn. */
    @DrawableRes
    fun resolveImage(context: Context, exercise: ExerciseEntity, isEnd: Boolean): Int {
        val explicit = if (isEnd) exercise.imageEndResName else exercise.imageStartResName
        if (explicit.isNotBlank()) {
            val res = context.resources.getIdentifier(explicit.trim(), "drawable", context.packageName)
            if (res != 0) return res
        }
        val slug = slug(exercise.name)
        if (slug.isNotBlank()) {
            val phase = if (isEnd) "end" else "start"
            val res = context.resources.getIdentifier("exercise_${slug}_$phase", "drawable", context.packageName)
            if (res != 0) return res
        }
        return 0
    }

    @DrawableRes
    fun resolveRoutineImage(context: Context, routine: WorkoutRoutineEntity): Int {
        if (routine.imageResName.isNotBlank()) {
            val res = context.resources.getIdentifier(routine.imageResName.trim(), "drawable", context.packageName)
            if (res != 0) return res
        }
        return routineImage(routine)
    }

    fun patternFor(exercise: ExerciseEntity): MovementPattern {
        val key = normalize(exercise.name)
        return when {
            key.contains("press banca") || key.contains("press inclinado") || key.contains("press militar") ||
                key.contains("press de") || key.contains("flexion") || key.contains("fondos") ||
                key.contains("extension de triceps") -> MovementPattern.PRESS
            key.contains("sentadilla") || key.contains("prensa") -> MovementPattern.SQUAT
            key.contains("zancada") || key.contains("step") -> MovementPattern.LUNGE
            key.contains("peso muerto") || key.contains("hip thrust") || key.contains("puente") ||
                key.contains("abduccion") -> MovementPattern.HINGE
            key.contains("jalon") || key.contains("remo") -> MovementPattern.PULL
            key.contains("curl") -> MovementPattern.CURL
            key.contains("plancha") || key.contains("crunch") || key.contains("abdominal") ||
                key.contains("elevacion de piernas") -> MovementPattern.CORE
            key.contains("elevaciones") || key.contains("elevacion lateral") -> MovementPattern.RAISE
            else -> if (exercise.isCustom) MovementPattern.CUSTOM else MovementPattern.PRESS
        }
    }

    fun guide(exercise: ExerciseEntity): ExerciseVisualGuide {
        val pattern = patternFor(exercise)
        val base = when (pattern) {
            MovementPattern.PRESS -> ExerciseVisualGuide(
                pattern, "Posición inicial", "Ejecución",
                "Acuéstate o siéntate firme, omóplatos estables, pies apoyados y abdomen activo.",
                "Baja la carga con control hasta un rango cómodo y empuja sin bloquear los codos.",
                "Mantén muñecas alineadas con los antebrazos y respiración constante (exhala al empujar).",
                "Arquear la zona lumbar, botar la carga, bloquear codos o usar impulso del torso."
            )
            MovementPattern.SQUAT -> ExerciseVisualGuide(
                pattern, "Posición inicial", "Posición final",
                "Pies al ancho de hombros, pecho alto, columna neutra y core activado.",
                "Baja llevando cadera atrás y rodillas alineadas con los pies, luego sube empujando el suelo.",
                "Distribuye el peso en todo el pie, controla la bajada y evita que las rodillas colapsen hacia adentro.",
                "Redondear la espalda, levantar talones, bajar de forma brusca o no alcanzar un rango controlado."
            )
            MovementPattern.LUNGE -> ExerciseVisualGuide(
                pattern, "Posición inicial", "Ejecución",
                "De pie, tronco erguido y paso largo hacia adelante o atrás.",
                "Baja verticalmente hasta que ambos codos/rodillas formen ángulos cómodos y regresa con control.",
                "Mantén la rodilla alineada con la punta del pie y el peso centrado para no perder equilibrio.",
                "Inclinarse demasiado al frente, apoyar la rodilla de forma brusca o acortar el paso."
            )
            MovementPattern.HINGE -> ExerciseVisualGuide(
                pattern, "Posición inicial", "Extensión",
                "Pies firmes, rodillas ligeramente flexionadas y columna neutra antes de iniciar.",
                "Desplaza la cadera hacia atrás con la carga cerca del cuerpo y extiende cadera al subir.",
                "Aprieta glúteos al final sin hiperextender la zona lumbar; el movimiento nace de la cadera.",
                "Redondear la espalda, alejar la carga del cuerpo o subir con impulso lumbar."
            )
            MovementPattern.PULL -> ExerciseVisualGuide(
                pattern, "Posición inicial", "Contracción",
                "Hombros relajados y bajos, brazos extendidos y agarre firme.",
                "Lleva los codos hacia atrás y abajo acercando la carga al torso, sin encoger los hombros.",
                "Controla tanto la subida como el regreso; evita balancear el tronco.",
                "Usar impulso del cuerpo, elevar hombros hacia las orejas o soltar la carga sin control."
            )
            MovementPattern.CURL -> ExerciseVisualGuide(
                pattern, "Posición inicial", "Contracción",
                "Brazos extendidos junto al torso, codos fijos y muñecas neutras.",
                "Flexiona los codos subiendo la carga sin mover los brazos hacia adelante y baja lento.",
                "Mantén el tronco quieto y elige un peso que permita completar el rango sin balanceo.",
                "Balancear la espalda, abrir los codos o dejar caer la carga en la fase descendente."
            )
            MovementPattern.CORE -> ExerciseVisualGuide(
                pattern, "Posición inicial", "Contracción",
                "Alinea cabeza, hombros, cadera y piernas; activa el abdomen antes de moverte.",
                "Mantén la tensión controlada durante el tiempo o repeticiones sin hundir la zona lumbar.",
                "Respira de forma continua, evita tensar el cuello y prioriza estabilidad sobre velocidad.",
                "Hundir la lumbar, levantar la cadera, contener la respiración o acelerar el movimiento."
            )
            MovementPattern.RAISE -> ExerciseVisualGuide(
                pattern, "Posición inicial", "Elevación",
                "Brazos relajados junto al cuerpo, postura erguida y hombros estables.",
                "Eleva los brazos lateralmente hasta la altura de los hombros con control y baja despacio.",
                "Evita encoger los hombros y usa una carga que permita una trayectoria limpia.",
                "Balancear el tronco, subir por encima del hombro con molestias o usar peso excesivo."
            )
            MovementPattern.CUSTOM -> ExerciseVisualGuide(
                pattern, "Posición inicial", "Ejecución",
                "Colócate en una postura estable y define un rango de movimiento cómodo y seguro.",
                "Ejecuta el movimiento de forma lenta y controlada, manteniendo la postura durante toda la serie.",
                "Prioriza la técnica, respira con ritmo constante y detente si aparece dolor articular.",
                "Usar impulso, acelerar el gesto o cargar más peso del que permite una técnica limpia."
            )
        }
        // Image resources (when available) are resolved against Context in ExerciseDiagram.
        return base
    }

    fun instructions(exercise: ExerciseEntity): String {
        if (exercise.instructions.isNotBlank()) return exercise.instructions
        val g = guide(exercise)
        return "${g.startingPosition} ${g.movement}"
    }

    fun commonMistakes(exercise: ExerciseEntity): String {
        if (exercise.commonMistakes.isNotBlank()) return exercise.commonMistakes
        return guide(exercise).commonMistakes
    }

    fun routineOptions(): List<RoutineVisualOption> = listOf(
        RoutineVisualOption("routine_strength", "Fuerza"),
        RoutineVisualOption("routine_lower", "Piernas"),
        RoutineVisualOption("routine_default", "General"),
        RoutineVisualOption("exercise_strength", "Técnica"),
        RoutineVisualOption("exercise_cardio", "Cardio")
    )

    @DrawableRes
    fun routineImage(routine: WorkoutRoutineEntity): Int {
        val g = routine.muscleGroups.lowercase(Locale.getDefault())
        return when {
            g.contains("pierna") || g.contains("gl") -> R.drawable.routine_lower
            g.contains("pecho") || g.contains("espalda") || g.contains("hombro") ||
                g.contains("b") || g.contains("tr") -> R.drawable.routine_strength
            else -> R.drawable.routine_default
        }
    }

    fun slug(name: String): String = normalize(name)
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')

    private fun normalize(value: String): String = value.lowercase(Locale.getDefault())
        .replace("á", "a").replace("é", "e").replace("í", "i")
        .replace("ó", "o").replace("ú", "u").replace("ñ", "n")
}

data class RoutineVisualOption(val resName: String, val label: String)
