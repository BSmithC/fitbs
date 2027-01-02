package com.fitbs.app.ui.screens.alarms

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitbs.app.data.local.entity.ReminderSettingEntity
import com.fitbs.app.notifications.ReminderScheduler
import com.fitbs.app.ui.components.EmptyState
import com.fitbs.app.ui.components.FitBSBadge
import com.fitbs.app.ui.components.FitBSButton
import com.fitbs.app.ui.components.FitBSChoiceChip
import com.fitbs.app.ui.components.FitBSHeroCard
import com.fitbs.app.ui.components.FitBSInlineBanner
import com.fitbs.app.ui.components.FitBSOutlinedButton
import com.fitbs.app.ui.components.FitBSScreenHeader
import com.fitbs.app.ui.components.FitBSSectionHeader
import com.fitbs.app.ui.components.FitBSTextField
import com.fitbs.app.ui.components.SectionCard
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.OrangePrimary

private data class ReminderCategory(
    val type: String,
    val label: String,
    val icon: ImageVector
)

private val categories = listOf(
    ReminderCategory("MEAL", "Alimentación", Icons.Default.Restaurant),
    ReminderCategory("WATER", "Agua", Icons.Default.LocalDrink),
    ReminderCategory("WORKOUT", "Entrenamiento", Icons.Default.FitnessCenter),
    ReminderCategory("SLEEP", "Descanso", Icons.Default.Bedtime),
    ReminderCategory("WEIGHT", "Registro de peso", Icons.Default.MonitorWeight),
    ReminderCategory("CUSTOM", "Personalizado", Icons.Default.Tune)
)

private fun categoryFor(type: String) = categories.firstOrNull { it.type == type } ?: categories.last()

@Composable
fun AlarmsScreen(
    viewModel: AlarmsViewModel = viewModel(factory = AlarmsViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var editing by remember { mutableStateOf<ReminderSettingEntity?>(null) }
    var showNew by remember { mutableStateOf(false) }
    var permissionMsg by remember { mutableStateOf<String?>(null) }
    var selectedFilter by remember { mutableStateOf("ALL") }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionMsg = if (granted) "Permiso de notificaciones concedido." else "Sin permiso de notificaciones, los recordatorios pueden no mostrarse."
        if (granted) viewModel.resyncAll()
    }

    LaunchedEffect(Unit) { viewModel.resyncAll() }

    val filtered = remember(state.reminders, selectedFilter) {
        if (selectedFilter == "ALL") state.reminders else state.reminders.filter { it.type == selectedFilter }
    }
    val grouped = remember(filtered) { filtered.groupBy { it.type } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = FitBSSpacing.ScreenHorizontal, vertical = FitBSSpacing.ScreenTop),
        verticalArrangement = Arrangement.spacedBy(FitBSSpacing.SectionGap)
    ) {
        FitBSScreenHeader(
            eyebrow = "RECORDATORIOS",
            title = "Tus alertas",
            subtitle = "Organiza hábitos, horarios y avisos importantes"
        )

        if (permissionMsg != null) {
            FitBSInlineBanner(permissionMsg!!, onDismiss = { permissionMsg = null })
        }

        FitBSHeroCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(OrangePrimary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = OrangePrimary)
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Resumen de recordatorios", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                    Text(
                        "${state.activeCount} activo(s) · ${state.reminders.size} en total",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FitBSBadge(if (state.activeCount > 0) "ACTIVOS" else "SIN ACTIVOS", filled = state.activeCount > 0)
            }
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Próximo recordatorio", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.nextReminder?.title ?: "No hay recordatorios activos",
                            style = FitBSType.BodyLargeEmphasis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = state.nextReminder?.whenText ?: "Activa uno para ver el próximo aviso",
                            style = MaterialTheme.typography.bodySmall,
                            color = OrangePrimary
                        )
                    }
                }
            }
            Spacer(Modifier.height(FitBSSpacing.CardHeaderToContent))
            FitBSButton(
                text = "Crear recordatorio",
                onClick = { showNew = true },
                leadingIcon = Icons.Default.Add
            )
        }

        SectionCard(title = "Permisos y sistema", subtitle = "Necesarios para avisos confiables") {
            val granted = hasNotificationPermission(context)
            Text(
                "Notificaciones: ${if (granted) "permitidas" else "no concedidas"}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (granted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(FitBSSpacing.ItemGap))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FitBSOutlinedButton(
                    text = "Permitir avisos",
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            if (hasNotificationPermission(context)) {
                                permissionMsg = "El permiso ya está concedido."
                            } else {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            permissionMsg = "No se requiere permiso adicional en esta versión de Android."
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                FitBSOutlinedButton(
                    text = "Reloj del sistema",
                    onClick = { ReminderScheduler.openSystemClockApp(context) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Los recordatorios se programan con AlarmManager/WorkManager y se reprograman al reiniciar el dispositivo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        FitBSSectionHeader(title = "Categorías", subtitle = "Filtra por tipo de recordatorio")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FitBSChoiceChip("Todos", selectedFilter == "ALL", { selectedFilter = "ALL" }, Modifier.weight(1f))
            FitBSChoiceChip("Comida", selectedFilter == "MEAL", { selectedFilter = "MEAL" }, Modifier.weight(1f))
            FitBSChoiceChip("Agua", selectedFilter == "WATER", { selectedFilter = "WATER" }, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FitBSChoiceChip("Entreno", selectedFilter == "WORKOUT", { selectedFilter = "WORKOUT" }, Modifier.weight(1f))
            FitBSChoiceChip("Descanso", selectedFilter == "SLEEP", { selectedFilter = "SLEEP" }, Modifier.weight(1f))
            FitBSChoiceChip("Peso", selectedFilter == "WEIGHT", { selectedFilter = "WEIGHT" }, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FitBSChoiceChip("Personal", selectedFilter == "CUSTOM", { selectedFilter = "CUSTOM" }, Modifier.weight(1f))
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.weight(1f))
        }

        FitBSSectionHeader(
            title = "Recordatorios configurados",
            subtitle = "Activa, edita o elimina según tu rutina"
        )

        if (filtered.isEmpty()) {
            EmptyState(
                "No hay recordatorios en esta categoría.",
                actionLabel = "Crear recordatorio",
                onAction = { showNew = true }
            )
        } else {
            val order = categories.map { it.type }
            order.filter { grouped.containsKey(it) }.forEach { type ->
                val cat = categoryFor(type)
                val items = grouped[type].orEmpty()
                CategoryHeader(cat, items.count { it.enabled }, items.size)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.animateContentSize()) {
                    items.forEach { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            category = cat,
                            onToggle = { viewModel.toggle(reminder, it) },
                            onEdit = { editing = reminder },
                            onDelete = { viewModel.delete(reminder) }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    val target = editing ?: if (showNew) ReminderSettingEntity(
        key = "custom_${System.currentTimeMillis()}",
        title = "",
        description = "",
        type = "CUSTOM",
        hour = 8,
        minute = 0,
        daysOfWeek = "1,2,3,4,5,6,7",
        enabled = true,
        notifyEnabled = true
    ) else null

    if (target != null) {
        ReminderDialog(
            initial = target,
            onDismiss = { editing = null; showNew = false },
            onSave = {
                viewModel.save(it)
                editing = null
                showNew = false
            },
            onDelete = if (target.id != 0L) {
                {
                    viewModel.delete(target)
                    editing = null
                    showNew = false
                }
            } else null
        )
    }
}

@Composable
private fun CategoryHeader(category: ReminderCategory, active: Int, total: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(OrangePrimary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(category.icon, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(category.label, style = MaterialTheme.typography.titleMedium)
            Text("$active de $total activo(s)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ReminderCard(
    reminder: ReminderSettingEntity,
    category: ReminderCategory,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = if (reminder.enabled) OrangePrimary else MaterialTheme.colorScheme.outline
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (reminder.enabled) OrangePrimary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().animateContentSize()
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(132.dp)
                    .background(if (reminder.enabled) OrangePrimary else MaterialTheme.colorScheme.surfaceVariant)
            )
            Column(modifier = Modifier.weight(1f).padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(OrangePrimary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(category.icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(reminder.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = reminder.enabled,
                        onCheckedChange = onToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = OrangePrimary,
                            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }
                if (reminder.description.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        reminder.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    FitBSBadge(ReminderScheduler.formatTime(reminder.hour, reminder.minute), filled = reminder.enabled)
                    Text(
                        ReminderScheduler.formatDays(reminder.daysOfWeek),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (reminder.enabled) "Activo" else "Inactivo",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (reminder.enabled) OrangePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        if (reminder.notifyEnabled) "Notificación: sí" else "Notificación: no",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Editar", color = OrangePrimary, style = FitBSType.TextButton)
                    }
                    TextButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Eliminar", color = MaterialTheme.colorScheme.onSurfaceVariant, style = FitBSType.TextButton)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderDialog(
    initial: ReminderSettingEntity,
    onDismiss: () -> Unit,
    onSave: (ReminderSettingEntity) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(initial.title) }
    var description by remember { mutableStateOf(initial.description) }
    var type by remember { mutableStateOf(initial.type) }
    var hour by remember { mutableStateOf(initial.hour.toString().padStart(2, '0')) }
    var minute by remember { mutableStateOf(initial.minute.toString().padStart(2, '0')) }
    var selectedDays by remember { mutableStateOf(ReminderScheduler.parseDays(initial.daysOfWeek).ifEmpty { setOf(1,2,3,4,5,6,7) }) }
    var enabled by remember { mutableStateOf(initial.enabled) }
    var notifyEnabled by remember { mutableStateOf(initial.notifyEnabled) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(if (initial.id == 0L) "Nuevo recordatorio" else "Editar recordatorio", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(FitBSSpacing.ItemGap)
            ) {
                FitBSTextField(value = title, onValueChange = { title = it }, label = "Nombre")
                FitBSTextField(value = description, onValueChange = { description = it }, label = "Descripción (opcional)", singleLine = false)

                Text("Categoría", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.take(3).forEach { cat ->
                        FitBSChoiceChip(cat.label, type == cat.type, { type = cat.type }, Modifier.weight(1f))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.drop(3).forEach { cat ->
                        FitBSChoiceChip(cat.label, type == cat.type, { type = cat.type }, Modifier.weight(1f))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FitBSTextField(value = hour, onValueChange = { hour = it.filter(Char::isDigit).take(2) }, label = "Hora (0-23)", modifier = Modifier.weight(1f))
                    FitBSTextField(value = minute, onValueChange = { minute = it.filter(Char::isDigit).take(2) }, label = "Min (0-59)", modifier = Modifier.weight(1f))
                }

                Text("Días de repetición", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val dayLabels = listOf(1 to "L", 2 to "M", 3 to "M", 4 to "J", 5 to "V", 6 to "S", 7 to "D")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dayLabels.forEach { (day, label) ->
                        val selected = day in selectedDays
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) OrangePrimary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f).clickable {
                                selectedDays = if (selected) selectedDays - day else selectedDays + day
                            }
                        ) {
                            Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Text(label, style = FitBSType.Chip, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FitBSChoiceChip("Todos", selectedDays.size == 7, { selectedDays = setOf(1,2,3,4,5,6,7) }, Modifier.weight(1f))
                    FitBSChoiceChip("Lun-Vie", selectedDays == setOf(1,2,3,4,5), { selectedDays = setOf(1,2,3,4,5) }, Modifier.weight(1f))
                    FitBSChoiceChip("Fin de semana", selectedDays == setOf(6,7), { selectedDays = setOf(6,7) }, Modifier.weight(1f))
                }

                ToggleRow("Recordatorio activo", "Se programará según los días elegidos", enabled) { enabled = it }
                ToggleRow("Notificación", "Mostrar aviso en el dispositivo", notifyEnabled) { notifyEnabled = it }

                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val h = hour.toIntOrNull()
                val m = minute.toIntOrNull()
                val days = selectedDays.sorted()
                error = when {
                    title.isBlank() -> "Escribe un nombre para el recordatorio."
                    h == null || h !in 0..23 -> "Ingresa una hora válida (0-23)."
                    m == null || m !in 0..59 -> "Ingresa minutos válidos (0-59)."
                    days.isEmpty() -> "Selecciona al menos un día."
                    else -> null
                }
                if (error == null) {
                    onSave(
                        initial.copy(
                            title = title.trim(),
                            description = description.trim(),
                            type = type,
                            hour = h!!,
                            minute = m!!,
                            daysOfWeek = days.joinToString(","),
                            enabled = enabled,
                            notifyEnabled = notifyEnabled,
                            key = initial.key.ifBlank { "custom_${System.currentTimeMillis()}" }
                        )
                    )
                }
            }) { Text("Guardar", color = OrangePrimary, style = FitBSType.TextButton) }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Eliminar", color = MaterialTheme.colorScheme.onSurfaceVariant, style = FitBSType.TextButton) }
                }
                TextButton(onClick = onDismiss) { Text("Cancelar", style = FitBSType.TextButton) }
            }
        }
    )
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = FitBSType.BodyEmphasis)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = OrangePrimary)
        )
    }
}

private fun hasNotificationPermission(context: android.content.Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else true
}
