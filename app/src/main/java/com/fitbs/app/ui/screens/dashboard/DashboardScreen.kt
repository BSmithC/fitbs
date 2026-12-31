package com.fitbs.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitbs.app.ui.components.EmptyState
import com.fitbs.app.ui.components.FitBSAccentBar
import com.fitbs.app.ui.components.FitBSAdaptiveRow
import com.fitbs.app.ui.components.FitBSBadge
import com.fitbs.app.ui.components.FitBSHeroCard
import com.fitbs.app.ui.components.FitBSMacroBar
import com.fitbs.app.ui.components.FitBSRingProgress
import com.fitbs.app.ui.components.FitBSSectionHeader
import com.fitbs.app.ui.components.FitBSWaterGlasses
import com.fitbs.app.ui.components.FitBSWeightChart
import com.fitbs.app.ui.components.SectionCard
import com.fitbs.app.ui.components.UserHeaderAvatar
import com.fitbs.app.ui.components.rememberProfilePhoto
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.OrangePrimary
import com.fitbs.app.ui.theme.OrangeSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    onNavigateToNutrition: () -> Unit = {},
    onNavigateToTraining: () -> Unit = {},
    onNavigateToProgress: () -> Unit = {},
    onNavigateToSchedule: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile
    val photo = rememberProfilePhoto(profile.photoUri)

    val currentWeight = state.latestWeight ?: profile.initialWeightLb
    val totalToLose = (profile.initialWeightLb - profile.targetWeightLb).coerceAtLeast(0.1)
    val weightProgress = ((profile.initialWeightLb - currentWeight) / totalToLose).toFloat().coerceIn(0f, 1f)
    val lostSoFar = profile.initialWeightLb - currentWeight
    val remainingCalories = (profile.calorieTarget - state.todayCalories).roundToInt()
    val calorieProgress = (state.todayCalories / profile.calorieTarget.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f)
    val waterProgress = (state.water.glasses.toFloat() / state.water.targetGlasses.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f)

    val dateText = LocalDate.now().format(
        DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-ES"))
    ).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.forLanguageTag("es-ES")) else it.toString() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = FitBSSpacing.ScreenHorizontal, vertical = FitBSSpacing.ScreenTop),
        verticalArrangement = Arrangement.spacedBy(FitBSSpacing.SectionGap)
    ) {
        UserHeaderAvatar(
            userName = profile.name,
            dateText = dateText,
            photoBitmap = photo,
            onAvatarClick = onNavigateToProfile
        )

        // Hero: physical progress with ring + real weight history sparkline
        FitBSHeroCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    FitBSBadge("PROGRESO FÍSICO")
                    Spacer(Modifier.height(FitBSSpacing.EyebrowToTitle))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = fmt1(currentWeight),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "lb",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                    Text(
                        text = "Meta ${fmt1(profile.targetWeightLb)} lb · ${if (lostSoFar >= 0) "−${fmt1(lostSoFar)}" else "+${fmt1(-lostSoFar)}"} lb desde el inicio",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(12.dp))
                FitBSRingProgress(progress = weightProgress, size = 100.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(weightProgress * 100).roundToInt()}%",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "de meta",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniMetric("Inicial", "${fmt1(profile.initialWeightLb)} lb", Modifier.weight(1f))
                MiniMetric("Objetivo", "${fmt1(profile.targetWeightLb)} lb", Modifier.weight(1f))
                MiniMetric("Faltan", "${fmt1((currentWeight - profile.targetWeightLb).coerceAtLeast(0.0))} lb", Modifier.weight(1f))
            }
            if (state.weightHistory.size >= 2) {
                val recent = state.weightHistory.takeLast(8)
                Spacer(Modifier.height(12.dp))
                FitBSWeightChart(
                    values = recent.map { it.dateEpochDay to it.weightLb },
                    targetWeight = profile.targetWeightLb,
                    height = 96.dp
                )
            }
        }

        // Asymmetric daily nutrition block
        FitBSSectionHeader(
            title = "Tu día en números",
            subtitle = state.completedTodayHint,
            actionLabel = "Alimentación",
            onAction = onNavigateToNutrition
        )
        FitBSAdaptiveRow(firstWeight = 0.95f, secondWeight = 1.05f,
            first = {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FitBSRingProgress(
                            progress = calorieProgress,
                            size = 76.dp,
                            strokeWidth = 7.dp
                        ) {
                            Text(
                                text = state.todayCalories.roundToInt().toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CALORÍAS",
                                style = FitBSType.Eyebrow,
                                color = OrangePrimary
                            )
                            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                            Text(
                                text = "de ${profile.calorieTarget} kcal",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                            Text(
                                text = if (remainingCalories >= 0) "$remainingCalories kcal disponibles" else "${-remainingCalories} kcal excedidas",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            second = {
                SectionCard {
                    Text(
                        text = "MACRONUTRIENTES",
                        style = FitBSType.Eyebrow,
                        color = OrangePrimary
                    )
                    Spacer(Modifier.height(FitBSSpacing.ItemGap))
                    FitBSMacroBar("Proteína", state.todayProtein, profile.proteinTargetG.toDouble(), "g")
                    Spacer(Modifier.height(FitBSSpacing.ItemGap))
                    FitBSMacroBar("Carbohidratos", state.todayCarbs, profile.carbTargetG.toDouble(), "g")
                    Spacer(Modifier.height(FitBSSpacing.ItemGap))
                    FitBSMacroBar("Grasas", state.todayFat, profile.fatTargetG.toDouble(), "g")
                }
            }
        )

        // Hydration
        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(OrangePrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.WaterDrop, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hidratación", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                    Text(
                        text = "${state.water.glasses} de ${state.water.targetGlasses} vasos · ${(waterProgress * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            FitBSWaterGlasses(
                glasses = state.water.glasses,
                target = state.water.targetGlasses,
                onAdd = { viewModel.addWater(1) },
                onRemove = { viewModel.addWater(-1) }
            )
        }

        // Upcoming: two visually different interactive tiles
        FitBSSectionHeader(title = "A continuación", subtitle = "Tus próximos compromisos del día")
        FitBSAdaptiveRow(
            first = {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, OrangePrimary.copy(alpha = 0.45f)),
                    onClick = onNavigateToTraining
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(OrangePrimary.copy(alpha = 0.16f), Color.Transparent)))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("PRÓXIMO ENTRENAMIENTO", style = FitBSType.Eyebrow, color = OrangePrimary)
                            }
                            Spacer(Modifier.height(FitBSSpacing.EyebrowToTitle))
                            Text(state.nextWorkout, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(FitBSSpacing.ItemGap))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Ir a entrenamiento", style = FitBSType.Chip, color = OrangePrimary)
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
            },
            second = {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    onClick = onNavigateToNutrition
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("PRÓXIMA COMIDA", style = FitBSType.Eyebrow, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(FitBSSpacing.EyebrowToTitle))
                        Text(state.nextMeal, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(FitBSSpacing.ItemGap))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Registrar comida", style = FitBSType.Chip, color = OrangePrimary)
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        )

        // Daily activity metrics + agenda timeline
        FitBSSectionHeader(
            title = "Actividad diaria",
            subtitle = "Registros reales de hoy y últimos 7 días",
            actionLabel = "Agenda",
            onAction = onNavigateToSchedule
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniMetric("Comidas", state.todayMealCount.toString(), Modifier.weight(1f))
            MiniMetric("Ejercicios", state.todayCompletedExercises.toString(), Modifier.weight(1f))
            MiniMetric("Sesiones 7d", state.weeklyWorkoutSessions.toString(), Modifier.weight(1f))
        }
        SectionCard {
            if (state.todaySchedule.isEmpty()) {
                EmptyState("No hay actividades programadas para hoy.")
            } else {
                Column {
                    state.todaySchedule.forEachIndexed { index, block ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(OrangePrimary)
                                )
                                if (index != state.todaySchedule.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(40.dp)
                                            .background(OrangePrimary.copy(alpha = 0.35f))
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(block.title, style = FitBSType.BodyLargeEmphasis)
                                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                                    Text(typeLabel(block.type), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                FitBSBadge("${block.startTime} – ${block.endTime}")
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MiniMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
            Text(value, style = MaterialTheme.typography.titleMedium, color = OrangePrimary)
        }
    }
}

private fun fmt1(value: Double): String = String.format(Locale.US, "%.1f", value)

private fun typeLabel(type: String): String = when (type) {
    "WORK" -> "Trabajo"
    "UNIVERSITY" -> "Universidad"
    "GYM" -> "Gimnasio"
    "MEAL" -> "Comida"
    "SLEEP" -> "Descanso"
    else -> "Personal"
}
