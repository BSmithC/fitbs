package com.fitbs.app.ui.screens.profile

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitbs.app.data.local.datastore.UserProfile
import com.fitbs.app.ui.components.FitBSAdaptiveRow
import com.fitbs.app.ui.components.FitBSBadge
import com.fitbs.app.ui.components.FitBSButton
import com.fitbs.app.ui.components.FitBSChoiceChip
import com.fitbs.app.ui.components.FitBSConfirmDialog
import com.fitbs.app.ui.components.FitBSHeroCard
import com.fitbs.app.ui.components.FitBSInlineBanner
import com.fitbs.app.ui.components.FitBSOutlinedButton
import com.fitbs.app.ui.components.FitBSScreenHeader
import com.fitbs.app.ui.components.FitBSSectionHeader
import com.fitbs.app.ui.components.FitBSTextField
import com.fitbs.app.ui.components.SectionCard
import com.fitbs.app.ui.components.StatPill
import com.fitbs.app.ui.components.rememberProfilePhoto
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.OrangePrimary
import com.fitbs.app.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import java.util.Locale

private val SEX_OPTIONS = listOf("Masculino", "Femenino", "Otro")
private val ACTIVITY_OPTIONS = listOf("Sedentario", "Ligero", "Moderado", "Activo", "Muy activo")
private val DIET_OPTIONS = listOf("Equilibrada", "Alta proteína", "Baja en carbohidratos", "Vegetariana")

@Composable
fun ProfileScreen(
    onOpenSchedule: () -> Unit,
    onOpenAlarms: () -> Unit,
    onLogout: () -> Unit = {},
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile
    val context = LocalContext.current
    val photo = rememberProfilePhoto(profile.photoUri)

    var name by remember { mutableStateOf(profile.name) }
    var age by remember { mutableStateOf(profile.age.toString()) }
    var sex by remember { mutableStateOf(profile.sex) }
    var height by remember { mutableStateOf(profile.heightCm.toString()) }
    var bedtime by remember { mutableStateOf(profile.bedtime) }
    var initialWeight by remember { mutableStateOf(profile.initialWeightLb.toString()) }
    var targetWeight by remember { mutableStateOf(profile.targetWeightLb.toString()) }
    var targetMin by remember { mutableStateOf(profile.targetMinLb.toString()) }
    var targetMax by remember { mutableStateOf(profile.targetMaxLb.toString()) }
    var calories by remember { mutableStateOf(profile.calorieTarget.toString()) }
    var protein by remember { mutableStateOf(profile.proteinTargetG.toString()) }
    var carbs by remember { mutableStateOf(profile.carbTargetG.toString()) }
    var fat by remember { mutableStateOf(profile.fatTargetG.toString()) }
    var activityLevel by remember { mutableStateOf(profile.activityLevel) }
    var dietPreference by remember { mutableStateOf(profile.dietPreference) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(profile) {
        name = profile.name
        age = profile.age.toString()
        sex = SEX_OPTIONS.find { it.equals(profile.sex, ignoreCase = true) } ?: profile.sex
        height = profile.heightCm.toString()
        bedtime = profile.bedtime
        initialWeight = fmt1(profile.initialWeightLb)
        targetWeight = fmt1(profile.targetWeightLb)
        targetMin = fmt1(profile.targetMinLb)
        targetMax = fmt1(profile.targetMaxLb)
        calories = profile.calorieTarget.toString()
        protein = profile.proteinTargetG.toString()
        carbs = profile.carbTargetG.toString()
        fat = profile.fatTargetG.toString()
        activityLevel = ACTIVITY_OPTIONS.find { it.equals(profile.activityLevel, ignoreCase = true) }
            ?: profile.activityLevel
        dietPreference = DIET_OPTIONS.find { it.equals(profile.dietPreference, ignoreCase = true) }
            ?: profile.dietPreference
    }

    LaunchedEffect(message) {
        if (message != null) {
            delay(2800)
            message = null
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.savePhotoUri(uri.toString())
            message = "Foto de perfil actualizada."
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
            eyebrow = "PERFIL",
            title = "Tu espacio",
            subtitle = "Datos personales, objetivos y preferencias de la app"
        )

        if (message != null) FitBSInlineBanner(message!!, onDismiss = { message = null })

        // Hero identity with editable photo
        FitBSHeroCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    com.fitbs.app.ui.components.FitBSAvatar(
                        name = profile.name,
                        photoBitmap = photo,
                        size = 76.dp
                    )
                    Surface(
                        shape = CircleShape,
                        color = OrangePrimary,
                        modifier = Modifier.size(28.dp)
                    ) {
                        IconButton(onClick = { photoPicker.launch("image/*") }) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Cambiar foto de perfil",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    FitBSBadge("ATLETA FITBS")
                    Spacer(Modifier.height(FitBSSpacing.EyebrowToTitle))
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                    Text(
                        text = state.email.ifBlank { "Sesión local de demostración" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill("Peso actual", state.latestWeight?.let { "${fmt1(it)} lb" } ?: "Sin registro", Modifier.weight(1f))
                StatPill("Meta", "${fmt1(profile.targetWeightLb)} lb", Modifier.weight(1f))
                StatPill("Nivel", profile.activityLevel, Modifier.weight(1f))
            }
            if (profile.photoUri.isNotBlank()) {
                Spacer(Modifier.height(FitBSSpacing.ItemGap))
                TextButton(onClick = {
                    viewModel.savePhotoUri("")
                    message = "Foto de perfil eliminada."
                }) {
                    Text("Quitar foto", color = OrangePrimary, style = FitBSType.TextButton)
                }
            }
        }

        // Appearance
        SectionCard {
            FitBSSectionHeader(title = "Apariencia", subtitle = "El tema se aplica a toda la aplicación")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FitBSChoiceChip(
                        label = mode.label,
                        selected = state.themeMode == mode,
                        onClick = { viewModel.setTheme(mode) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Personal data
        SectionCard {
            FitBSSectionHeader(title = "Datos personales", subtitle = "Usados para tus objetivos y cálculos")
            FitBSTextField(value = name, onValueChange = { name = it }, label = "Nombre")
            Spacer(Modifier.height(FitBSSpacing.ItemGap))
            FitBSAdaptiveRow(
                first = {
                    FitBSTextField(
                        value = age,
                        onValueChange = { age = it.filter(Char::isDigit) },
                        label = "Edad",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                },
                second = {
                    FitBSTextField(
                        value = height,
                        onValueChange = { height = it.filter(Char::isDigit) },
                        label = "Estatura (cm)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            )
            Spacer(Modifier.height(FitBSSpacing.ItemGap))
            Text("Sexo / Género", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SEX_OPTIONS.forEach { option ->
                    FitBSChoiceChip(
                        label = option,
                        selected = sex.equals(option, ignoreCase = true),
                        onClick = { sex = option },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(FitBSSpacing.ItemGap))
            FitBSTextField(value = bedtime, onValueChange = { bedtime = it }, label = "Hora de descanso (HH:mm)")
        }

        // Goals and nutrition preferences
        SectionCard {
            FitBSSectionHeader(title = "Objetivos físicos", subtitle = "Pesos en libras (lb)")
            FitBSAdaptiveRow(
                first = {
                    FitBSTextField(
                        value = initialWeight,
                        onValueChange = { initialWeight = it.filterDecimal() },
                        label = "Peso inicial (lb)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                },
                second = {
                    FitBSTextField(
                        value = targetWeight,
                        onValueChange = { targetWeight = it.filterDecimal() },
                        label = "Peso objetivo (lb)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            )
            Spacer(Modifier.height(FitBSSpacing.ItemGap))
            FitBSAdaptiveRow(
                first = {
                    FitBSTextField(
                        value = targetMin,
                        onValueChange = { targetMin = it.filterDecimal() },
                        label = "Rango mínimo (lb)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                },
                second = {
                    FitBSTextField(
                        value = targetMax,
                        onValueChange = { targetMax = it.filterDecimal() },
                        label = "Rango máximo (lb)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            )
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            FitBSSectionHeader(title = "Preferencias nutricionales", subtitle = "Objetivos diarios y estilo de alimentación")
            FitBSAdaptiveRow(
                first = {
                    FitBSTextField(
                        value = calories,
                        onValueChange = { calories = it.filter(Char::isDigit) },
                        label = "Calorías (kcal)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                },
                second = {
                    FitBSTextField(
                        value = protein,
                        onValueChange = { protein = it.filter(Char::isDigit) },
                        label = "Proteína (g)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            )
            Spacer(Modifier.height(FitBSSpacing.ItemGap))
            FitBSAdaptiveRow(
                first = {
                    FitBSTextField(
                        value = carbs,
                        onValueChange = { carbs = it.filter(Char::isDigit) },
                        label = "Carbohidratos (g)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                },
                second = {
                    FitBSTextField(
                        value = fat,
                        onValueChange = { fat = it.filter(Char::isDigit) },
                        label = "Grasas (g)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            )
            Spacer(Modifier.height(12.dp))
            Text("Nivel de actividad", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            ) {
                ACTIVITY_OPTIONS.forEach { option ->
                    FitBSChoiceChip(
                        label = option,
                        selected = activityLevel.equals(option, ignoreCase = true),
                        onClick = { activityLevel = option },
                        modifier = Modifier.widthIn(min = 96.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Preferencia alimentaria", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            FitBSAdaptiveRow(
                first = {
                    FitBSChoiceChip(
                        label = DIET_OPTIONS[0],
                        selected = dietPreference.equals(DIET_OPTIONS[0], ignoreCase = true),
                        onClick = { dietPreference = DIET_OPTIONS[0] }
                    )
                },
                second = {
                    FitBSChoiceChip(
                        label = DIET_OPTIONS[1],
                        selected = dietPreference.equals(DIET_OPTIONS[1], ignoreCase = true),
                        onClick = { dietPreference = DIET_OPTIONS[1] }
                    )
                }
            )
            Spacer(Modifier.height(6.dp))
            FitBSAdaptiveRow(
                first = {
                    FitBSChoiceChip(
                        label = DIET_OPTIONS[2],
                        selected = dietPreference.equals(DIET_OPTIONS[2], ignoreCase = true),
                        onClick = { dietPreference = DIET_OPTIONS[2] }
                    )
                },
                second = {
                    FitBSChoiceChip(
                        label = DIET_OPTIONS[3],
                        selected = dietPreference.equals(DIET_OPTIONS[3], ignoreCase = true),
                        onClick = { dietPreference = DIET_OPTIONS[3] }
                    )
                }
            )
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            if (validationError != null) {
                FitBSInlineBanner(validationError!!, isError = true, onDismiss = { validationError = null })
                Spacer(Modifier.height(FitBSSpacing.ItemGap))
            }
            FitBSButton(text = "Guardar cambios", onClick = {
                val a = age.toIntOrNull()
                val h = height.toIntOrNull()
                val iw = initialWeight.toDoubleOrNull()
                val tw = targetWeight.toDoubleOrNull()
                val tmin = targetMin.toDoubleOrNull()
                val tmax = targetMax.toDoubleOrNull()
                val cal = calories.toIntOrNull()
                val p = protein.toIntOrNull()
                val c = carbs.toIntOrNull()
                val f = fat.toIntOrNull()
                validationError = when {
                    name.isBlank() -> "El nombre no puede estar vacío."
                    a == null || a !in 10..120 -> "Ingresa una edad válida (10–120)."
                    h == null || h !in 80..250 -> "Ingresa una estatura válida en cm (80–250)."
                    iw == null || tw == null || tmin == null || tmax == null ||
                        iw <= 0 || tw <= 0 || tmin <= 0 || tmax < tmin -> "Revisa los pesos y el rango objetivo."
                    cal == null || cal < 500 || cal > 8000 -> "Ingresa un objetivo de calorías válido."
                    p == null || c == null || f == null || p < 0 || c < 0 || f < 0 -> "Revisa los objetivos de macronutrientes."
                    !bedtime.matches(Regex("\\d{2}:\\d{2}")) -> "La hora de descanso debe tener formato HH:mm."
                    else -> null
                }
                if (validationError == null) {
                    viewModel.saveProfile(
                        UserProfile(
                            name = name.trim(),
                            age = a!!,
                            sex = sex.ifBlank { profile.sex },
                            heightCm = h!!,
                            initialWeightLb = iw!!,
                            targetWeightLb = tw!!,
                            targetMinLb = tmin!!,
                            targetMaxLb = tmax!!,
                            calorieTarget = cal!!,
                            proteinTargetG = p!!,
                            carbTargetG = c!!,
                            fatTargetG = f!!,
                            bedtime = bedtime.trim(),
                            activityLevel = activityLevel.ifBlank { ACTIVITY_OPTIONS[2] },
                            dietPreference = dietPreference.ifBlank { DIET_OPTIONS[0] },
                            photoUri = profile.photoUri
                        )
                    )
                    message = "Perfil guardado correctamente."
                }
            })
        }

        // Schedule & notifications
        FitBSSectionHeader(title = "Horarios y alertas", subtitle = "Organiza tu agenda y tus recordatorios")
        FitBSAdaptiveRow(
            first = {
                Surface(
                    onClick = onOpenSchedule,
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                                .background(OrangePrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = OrangePrimary)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Calendario semanal", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                            Text("Bloques de entrenamiento, comidas y descanso", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("→", color = OrangePrimary, style = FitBSType.TextButton)
                    }
                }
            },
            second = {
                Surface(
                    onClick = onOpenAlarms,
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, OrangePrimary.copy(alpha = 0.4f))
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                                .background(OrangePrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = OrangePrimary)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Recordatorios", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                            Text("${state.enabledReminders} recordatorio(s) activos", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("→", color = OrangePrimary, style = FitBSType.TextButton)
                    }
                }
            }
        )

        // Account
        SectionCard {
            FitBSSectionHeader(title = "Cuenta", subtitle = "Sesión y privacidad")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, tint = OrangePrimary)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Sesión local", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                    Text(
                        text = "Los datos se guardan solo en este dispositivo. Sin servidor activo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            FitBSOutlinedButton(
                text = "Cerrar sesión",
                onClick = { showLogoutDialog = true },
                leadingIcon = Icons.AutoMirrored.Filled.ExitToApp
            )
        }
        Spacer(Modifier.height(8.dp))
    }

    if (showLogoutDialog) {
        FitBSConfirmDialog(
            title = "Cerrar sesión",
            message = "Tu información y registros permanecen guardados en el dispositivo. ¿Deseas salir de la sesión local?",
            confirmLabel = "Cerrar sesión",
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

private fun String.filterDecimal(): String =
    filter { it.isDigit() || it == '.' || it == ',' }.replace(',', '.')

private fun fmt1(v: Double): String = String.format(Locale.US, "%.1f", v)
