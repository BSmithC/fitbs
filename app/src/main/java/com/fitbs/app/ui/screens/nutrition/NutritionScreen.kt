package com.fitbs.app.ui.screens.nutrition

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitbs.app.data.local.entity.FoodItemEntity
import com.fitbs.app.data.local.entity.MealLogEntity
import com.fitbs.app.ui.components.EmptyState
import com.fitbs.app.ui.components.FitBSAccentBar
import com.fitbs.app.ui.components.FitBSBadge
import com.fitbs.app.ui.components.FitBSBarChart
import com.fitbs.app.ui.components.FitBSButton
import com.fitbs.app.ui.components.FitBSChoiceChip
import com.fitbs.app.ui.components.FitBSExpandableSection
import com.fitbs.app.ui.components.FitBSHeroCard
import com.fitbs.app.ui.components.FitBSInlineBanner
import com.fitbs.app.ui.components.FitBSMacroBar
import com.fitbs.app.ui.components.FitBSRingProgress
import com.fitbs.app.ui.components.FitBSScreenHeader
import com.fitbs.app.ui.components.FitBSSectionHeader
import com.fitbs.app.ui.components.FitBSTextField
import com.fitbs.app.ui.components.SectionCard
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.OrangePrimary
import com.fitbs.app.ui.theme.OrangeSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val MEAL_GROUPS = listOf(
    "Desayuno" to listOf("Desayuno"),
    "Almuerzo" to listOf("Almuerzo"),
    "Cena" to listOf("Cena"),
    "Meriendas" to listOf("Merienda AM", "Merienda PM")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    viewModel: NutritionViewModel = viewModel(factory = NutritionViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile
    val dateText = LocalDate.ofEpochDay(state.selectedDateEpochDay)
        .format(DateTimeFormatter.ofPattern("d 'de' MMMM yyyy", Locale.forLanguageTag("es-ES")))

    var showLogSheet by remember { mutableStateOf(false) }
    var showAddFood by remember { mutableStateOf(false) }
    var detailLog by remember { mutableStateOf<MealLogEntity?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val expandedGroups = remember { mutableStateOf(setOf("Desayuno")) }

    LaunchedEffect(message) {
        if (message != null) {
            kotlinx.coroutines.delay(2800)
            message = null
        }
    }

    val calorieProgress = (state.totalCalories / profile.calorieTarget.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f)
    val remaining = profile.calorieTarget - state.totalCalories.roundToInt()
    val kcalFromMacros = (state.totalProtein * 4 + state.totalCarbs * 4 + state.totalFat * 9).coerceAtLeast(1.0)
    val recentDays = remember(state.recentLogs) {
        val today = LocalDate.now().toEpochDay()
        (0..6).reversed().map { offset ->
            val day = today - offset
            val label = LocalDate.ofEpochDay(day).dayOfWeek.getDisplayName(
                java.time.format.TextStyle.SHORT, Locale.forLanguageTag("es-ES")
            ).take(2).uppercase(Locale.forLanguageTag("es-ES"))
            label to state.recentLogs.filter { it.dateEpochDay == day }.sumOf { it.calories }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = FitBSSpacing.ScreenHorizontal, vertical = FitBSSpacing.ScreenTop),
        verticalArrangement = Arrangement.spacedBy(FitBSSpacing.SectionGap)
    ) {
        FitBSScreenHeader(
            eyebrow = "NUTRICIÓN",
            title = "Alimentación",
            subtitle = dateText
        )

        if (message != null) {
            FitBSInlineBanner(message = message!!, onDismiss = { message = null })
        }

        // Hero calorie intake ring + objective breakdown
        FitBSHeroCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FitBSRingProgress(progress = calorieProgress, size = 112.dp, strokeWidth = 10.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.totalCalories.roundToInt().toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text("kcal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    FitBSBadge("OBJETIVO DIARIO")
                    Spacer(Modifier.height(FitBSSpacing.EyebrowToTitle))
                    Text(
                        text = "${profile.calorieTarget} kcal",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                    Text(
                        text = if (remaining >= 0) "$remaining kcal restantes" else "${-remaining} kcal por encima",
                        style = FitBSType.BodyEmphasis,
                        color = OrangePrimary
                    )
                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                    Text(
                        text = "Proteína ${profile.proteinTargetG} g · Carbohidratos ${profile.carbTargetG} g · Grasas ${profile.fatTargetG} g",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            FitBSButton(
                text = "Registrar alimento",
                onClick = { showLogSheet = true },
                leadingIcon = Icons.Default.Add
            )
        }

        // Macro distribution block
        SectionCard {
            FitBSSectionHeader(title = "Macronutrientes", subtitle = "Consumo frente a tu objetivo guardado")
            FitBSMacroBar("Proteínas", state.totalProtein, profile.proteinTargetG.toDouble(), "g")
            Spacer(Modifier.height(FitBSSpacing.ItemGap))
            FitBSMacroBar("Carbohidratos", state.totalCarbs, profile.carbTargetG.toDouble(), "g")
            Spacer(Modifier.height(FitBSSpacing.ItemGap))
            FitBSMacroBar("Grasas", state.totalFat, profile.fatTargetG.toDouble(), "g")
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            // Calorie share stacked bar
            val pShare = (state.totalProtein * 4 / kcalFromMacros).toFloat().coerceIn(0f, 1f)
            val cShare = (state.totalCarbs * 4 / kcalFromMacros).toFloat().coerceIn(0f, 1f)
            val fShare = (state.totalFat * 9 / kcalFromMacros).toFloat().coerceIn(0f, 1f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(Modifier.weight(pShare.coerceAtLeast(0.001f)).background(OrangePrimary))
                Box(Modifier.weight(cShare.coerceAtLeast(0.001f)).background(OrangeSecondary))
                Box(Modifier.weight(fShare.coerceAtLeast(0.001f)).background(OrangePrimary.copy(alpha = 0.45f)))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendDot("Proteína ${(pShare * 100).roundToInt()}%", OrangePrimary)
                LegendDot("Carbos ${(cShare * 100).roundToInt()}%", OrangeSecondary)
                LegendDot("Grasas ${(fShare * 100).roundToInt()}%", OrangePrimary.copy(alpha = 0.45f))
            }
        }

        // Expandable meals of the day
        FitBSSectionHeader(title = "Comidas del día", subtitle = "Toca una comida para ver sus detalles")
        MEAL_GROUPS.forEach { (groupName, types) ->
            val logs = state.todayLogs.filter { it.mealType in types }
            val kcal = logs.sumOf { it.calories }.roundToInt()
            val expanded = expandedGroups.value.contains(groupName)
            FitBSExpandableSection(
                title = groupName,
                summary = if (logs.isEmpty()) "Sin registros" else "$kcal kcal · ${logs.size} alimento(s)",
                expanded = expanded,
                onToggle = {
                    expandedGroups.value = if (expanded) expandedGroups.value - groupName else expandedGroups.value + groupName
                }
            ) {
                if (logs.isEmpty()) {
                    EmptyState("Aún no has registrado alimentos en $groupName.")
                } else {
                    logs.forEach { log ->
                        MealLogRow(
                            log = log,
                            onOpenDetail = { detailLog = log },
                            onDelete = { viewModel.deleteLog(log) }
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }

        // History chart + real saved logs
        FitBSSectionHeader(title = "Historial", subtitle = "Últimos 7 días con datos guardados")
        SectionCard {
            FitBSBarChart(
                items = recentDays,
                target = profile.calorieTarget.toDouble()
            )
            Spacer(Modifier.height(16.dp))
            if (state.recentLogs.isEmpty()) {
                EmptyState("Todavía no hay comidas registradas en el historial.")
            } else {
                state.recentLogs.take(12).forEach { log ->
                    val date = LocalDate.ofEpochDay(log.dateEpochDay)
                        .format(DateTimeFormatter.ofPattern("dd/MM", Locale.forLanguageTag("es-ES")))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { detailLog = log }
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FitBSAccentBar(modifier = Modifier.height(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.foodName, style = FitBSType.BodyLargeEmphasis)
                            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                            Text(
                                text = "$date · ${log.mealType} · ${log.grams.toInt()} g · P ${fmt1(log.protein)}g · C ${fmt1(log.carbs)}g · G ${fmt1(log.fat)}g",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${log.calories.roundToInt()} kcal",
                            style = FitBSType.Chip,
                            color = OrangePrimary
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (showLogSheet) {
        LogFoodSheet(
            foods = state.foods,
            onDismiss = { showLogSheet = false },
            onLog = { mealType, food, grams ->
                viewModel.logMeal(mealType, food, grams)
                showLogSheet = false
                message = "${food.name} registrado en $mealType."
            },
            onNewFood = {
                showLogSheet = false
                showAddFood = true
            }
        )
    }

    if (showAddFood) {
        AddFoodDialog(
            onDismiss = { showAddFood = false },
            onSave = { name, cal, p, c, f, serving, grams ->
                viewModel.addFood(name, cal, p, c, f, serving, grams)
                showAddFood = false
                message = "Alimento agregado al catálogo."
            }
        )
    }

    detailLog?.let { entry ->
        MealDetailDialog(
            entry = entry,
            onDismiss = { detailLog = null },
            onDelete = {
                viewModel.deleteLog(entry)
                detailLog = null
                message = "Registro eliminado."
            }
        )
    }
}

@Composable
private fun MealLogRow(
    log: MealLogEntity,
    onOpenDetail: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FitBSAccentBar(modifier = Modifier.height(30.dp))
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(log.foodName, style = FitBSType.BodyLargeEmphasis)
            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
            Text(
                text = "${log.grams.toInt()} g · P ${fmt1(log.protein)} g · C ${fmt1(log.carbs)} g · G ${fmt1(log.fat)} g",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "${log.calories.roundToInt()} kcal",
            style = FitBSType.Chip,
            color = OrangePrimary
        )
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Eliminar registro", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogFoodSheet(
    foods: List<FoodItemEntity>,
    onDismiss: () -> Unit,
    onLog: (String, FoodItemEntity, Double) -> Unit,
    onNewFood: () -> Unit
) {
    val categories = listOf("Desayuno", "Almuerzo", "Cena", "Merienda AM", "Merienda PM")
    var mealType by remember { mutableStateOf(categories.first()) }
    var query by remember { mutableStateOf("") }
    var selectedFood by remember(foods) { mutableStateOf(foods.firstOrNull()) }
    var unitMode by remember { mutableStateOf("gramos") }
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val filtered = foods.filter { it.name.contains(query.trim(), ignoreCase = true) }
    val grams = when (unitMode) {
        "unidades" -> (amountText.toDoubleOrNull() ?: 0.0) * (selectedFood?.referenceServingGrams ?: 0.0)
        else -> amountText.toDoubleOrNull() ?: 0.0
    }
    val factor = grams / 100.0
    val preview = selectedFood?.let {
        listOf(it.caloriesPer100g, it.proteinPer100g, it.carbsPer100g, it.fatPer100g).map { v -> v * factor }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Registrar alimento", style = MaterialTheme.typography.headlineSmall)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            ) {
                categories.forEach { cat ->
                    FitBSChoiceChip(
                        label = cat,
                        selected = mealType == cat,
                        onClick = { mealType = cat },
                        modifier = Modifier.widthIn(min = 104.dp)
                    )
                }
            }
            FitBSTextField(
                value = query,
                onValueChange = { query = it },
                label = "Buscar en catálogo",
                leadingIcon = Icons.Default.Search
            )
            if (filtered.isEmpty()) {
                EmptyState("No se encontraron alimentos.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    filtered.take(20).forEach { food ->
                        val chosen = selectedFood?.id == food.id
                        Surface(
                            onClick = {
                                selectedFood = food
                                amountText = food.referenceServingGrams.toInt().toString()
                                error = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (chosen) OrangePrimary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (chosen) OrangePrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(food.name, style = FitBSType.BodyLargeEmphasis)
                                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                                    Text(
                                        text = "${food.caloriesPer100g.toInt()} kcal/100 g · ${food.referenceServingName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (chosen) FitBSBadge("SELECCIONADO")
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FitBSChoiceChip("Gramos", unitMode == "gramos", { unitMode = "gramos" }, Modifier.weight(1f))
                FitBSChoiceChip("Unidades", unitMode == "unidades", { unitMode = "unidades" }, Modifier.weight(1f))
            }
            val amountLabel = if (unitMode == "gramos") "Cantidad (gramos)" else "Número de unidades"
            FitBSTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                label = amountLabel,
                errorText = error,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            selectedFood?.let { food ->
                val reference = when (unitMode) {
                    "unidades" -> "1 unidad = ${food.referenceServingName} (${fmt1(food.referenceServingGrams)} g)"
                    else -> "Porción de referencia: ${food.referenceServingName}"
                }
                Text(reference, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (preview != null && grams > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = OrangePrimary.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "${preview[0].roundToInt()} kcal · P ${fmt1(preview[1])} g · C ${fmt1(preview[2])} g · G ${fmt1(preview[3])} g",
                            style = FitBSType.BodyEmphasis,
                            color = OrangePrimary,
                            modifier = Modifier.fillMaxWidth().padding(12.dp)
                        )
                    }
                }
            }
            FitBSButton(
                text = "Añadir a $mealType",
                onClick = {
                    val food = selectedFood
                    if (food == null) error = "Selecciona un alimento del catálogo."
                    else if (grams <= 0) error = "Ingresa una cantidad válida mayor a 0."
                    else onLog(mealType, food, grams)
                },
                enabled = foods.isNotEmpty()
            )
            TextButton(onClick = onNewFood) {
                Text("+ Crear alimento personalizado", color = OrangePrimary, style = FitBSType.TextButton)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AddFoodDialog(
    onDismiss: () -> Unit,
    onSave: (String, Double, Double, Double, Double, String, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var servingName by remember { mutableStateOf("1 porción (100 g)") }
    var servingGrams by remember { mutableStateOf("100") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Nuevo alimento", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(FitBSSpacing.ItemGap)
            ) {
                Text("Valores nutricionales por cada 100 g", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = calories, onValueChange = { calories = it.filterNum() }, label = { Text("kcal / 100 g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = protein, onValueChange = { protein = it.filterNum() }, label = { Text("Prot. / 100 g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = carbs, onValueChange = { carbs = it.filterNum() }, label = { Text("Carb. / 100 g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fat, onValueChange = { fat = it.filterNum() }, label = { Text("Grasa / 100 g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = servingName, onValueChange = { servingName = it }, label = { Text("Nombre de la unidad") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = servingGrams, onValueChange = { servingGrams = it.filterNum() }, label = { Text("Gramos por unidad") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cal = calories.toDoubleOrNull()
                val p = protein.toDoubleOrNull()
                val c = carbs.toDoubleOrNull()
                val f = fat.toDoubleOrNull()
                val sg = servingGrams.toDoubleOrNull()
                if (name.isBlank() || cal == null || cal < 0 || p == null || c == null || f == null || sg == null || sg <= 0) {
                    error = "Completa todos los campos con valores válidos."
                } else {
                    onSave(name, cal, p, c, f, servingName, sg)
                }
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
private fun MealDetailDialog(
    entry: MealLogEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(entry.foodName, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(FitBSSpacing.ItemGap)) {
                Text(
                    text = "${entry.mealType} · ${LocalDate.ofEpochDay(entry.dateEpochDay).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row {
                    Box(Modifier.size(width = 3.dp, height = 72.dp).clip(RoundedCornerShape(2.dp)).background(Brush.verticalGradient(listOf(OrangeSecondary, OrangePrimary))))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("${entry.calories.roundToInt()} kcal", style = MaterialTheme.typography.headlineMedium, color = OrangePrimary)
                        Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                        Text("Cantidad: ${fmt1(entry.grams)} g", style = FitBSType.BodyEmphasis)
                        Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                        Text("Proteína ${fmt1(entry.protein)} g · Carbohidratos ${fmt1(entry.carbs)} g · Grasas ${fmt1(entry.fat)} g", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", style = FitBSType.TextButton, color = OrangePrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDelete) {
                Text("Eliminar", style = FitBSType.TextButton, color = MaterialTheme.colorScheme.error)
            }
        }
    )
}

private fun String.filterNum(): String = filter { it.isDigit() || it == '.' || it == ',' }.replace(',', '.')
private fun fmt1(v: Double): String = String.format(Locale.US, "%.1f", v)
