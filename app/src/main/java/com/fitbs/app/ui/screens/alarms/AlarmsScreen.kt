package com.fitbs.app.ui.screens.alarms

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitbs.app.data.local.entity.ReminderSettingEntity
import com.fitbs.app.notifications.ReminderScheduler
import com.fitbs.app.ui.components.EmptyState
import com.fitbs.app.ui.components.FitBSOutlinedButton
import com.fitbs.app.ui.components.SectionCard
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType

@Composable
fun AlarmsScreen(
    viewModel: AlarmsViewModel = viewModel(factory = AlarmsViewModel.Factory)
) {
    val reminders by viewModel.reminders.collectAsState()
    val context = LocalContext.current
    var editing by remember { mutableStateOf<ReminderSettingEntity?>(null) }
    var showNew by remember { mutableStateOf(false) }
    var permissionMsg by remember { mutableStateOf<String?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionMsg = if (granted) "Permiso de notificaciones concedido." else "Sin permiso de notificaciones, los recordatorios pueden no mostrarse."
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNew = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(0.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar alarma")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = FitBSSpacing.ScreenHorizontal, vertical = FitBSSpacing.ScreenTop),
            verticalArrangement = Arrangement.spacedBy(FitBSSpacing.SectionGap)
        ) {
            Column {
                Text(
                    text = "Alarmas y recordatorios",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(FitBSSpacing.TitleToSubtitle))
                Text(
                    text = "Programa recordatorios en el teléfono y sincroniza con tu smartwatch.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard(title = "Permisos y sincronización") {
                Text(
                    "Estado de notificaciones: " + if (hasNotificationPermission(context)) "permitidas" else "no concedidas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(FitBSSpacing.ItemGap))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FitBSOutlinedButton(
                        text = "Permisos",
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                if (hasNotificationPermission(context)) {
                                    permissionMsg = "El permiso ya está concedido."
                                } else {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                permissionMsg = "No se requiere permiso adicional."
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    FitBSOutlinedButton(
                        text = "Reloj sistema",
                        onClick = { ReminderScheduler.openSystemClockApp(context) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (permissionMsg != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(permissionMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Wear OS: los recordatorios se reflejan como notificaciones cuando el reloj está vinculado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionCard(title = "Recordatorios configurados") {
                if (reminders.isEmpty()) {
                    EmptyState("No hay recordatorios configurados.")
                } else {
                    reminders.forEach { reminder ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(reminder.title, style = FitBSType.BodyLargeEmphasis)
                                Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                                Text(
                                    "${formatTime(reminder.hour, reminder.minute)} · ${daysLabel(reminder.daysOfWeek)} · ${typeLabel(reminder.type)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                                Text(
                                    if (reminder.enabled) "Activo" else "Desactivado",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (reminder.enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column {
                                Switch(
                                    checked = reminder.enabled,
                                    onCheckedChange = { viewModel.toggle(reminder, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                                        uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { editing = reminder }) { Icon(Icons.Default.Edit, contentDescription = null); Text(" Editar") }
                            TextButton(onClick = { ReminderScheduler.openAlarmEditor(context, reminder.hour, reminder.minute, reminder.title) }) { Text("Abrir en reloj") }
                            TextButton(onClick = { viewModel.delete(reminder) }) { Icon(Icons.Default.Delete, contentDescription = null); Text(" Borrar") }
                        }
                    }
                }
            }
            Spacer(Modifier.height(60.dp))
        }
    }

    val target = editing ?: if (showNew) ReminderSettingEntity(key = "custom_${System.currentTimeMillis()}", title = "", type = "CUSTOM", hour = 8, minute = 0, daysOfWeek = "1,2,3,4,5,6,7", enabled = true) else null
    if (target != null) {
        ReminderDialog(
            initial = target,
            onDismiss = { editing = null; showNew = false },
            onSave = {
                viewModel.save(it)
                editing = null
                showNew = false
            }
        )
    }
}

@Composable
private fun ReminderDialog(
    initial: ReminderSettingEntity,
    onDismiss: () -> Unit,
    onSave: (ReminderSettingEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var hour by remember { mutableStateOf(initial.hour.toString()) }
    var minute by remember { mutableStateOf(initial.minute.toString().padStart(2, '0')) }
    var days by remember { mutableStateOf(initial.daysOfWeek) }
    var type by remember { mutableStateOf(initial.type) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial.id == 0L) "Nueva alarma" else "Editar alarma",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(FitBSSpacing.ItemGap)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nombre") })
                OutlinedTextField(value = hour, onValueChange = { hour = it.filter(Char::isDigit).take(2) }, label = { Text("Hora (0-23)") })
                OutlinedTextField(value = minute, onValueChange = { minute = it.filter(Char::isDigit).take(2) }, label = { Text("Minuto (0-59)") })
                OutlinedTextField(value = days, onValueChange = { days = it }, label = { Text("Días (1=Lun ... 7=Dom, separados por coma)") })
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Tipo (MEAL/WATER/WORKOUT/SLEEP/WEIGHT/CUSTOM)") })
                if (error != null) {
                    Text(
                        error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val h = hour.toIntOrNull()
                val m = minute.toIntOrNull()
                val validDays = days.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..7 }
                if (title.isBlank() || h == null || h !in 0..23 || m == null || m !in 0..59 || validDays.isEmpty()) {
                    error = "Completa nombre, hora válida y días."
                } else {
                    onSave(initial.copy(title = title.trim(), hour = h, minute = m, daysOfWeek = validDays.joinToString(","), type = type.trim().uppercase().ifBlank { "CUSTOM" }))
                }
            }) { Text("Guardar", style = FitBSType.TextButton, color = MaterialTheme.colorScheme.primary) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", style = FitBSType.TextButton)
            }
        }
    )
}

private fun hasNotificationPermission(context: android.content.Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else true
}

private fun formatTime(hour: Int, minute: Int): String = "%02d:%02d".format(hour, minute)

private fun daysLabel(days: String): String {
    val map = mapOf(1 to "Lun", 2 to "Mar", 3 to "Mié", 4 to "Jue", 5 to "Vie", 6 to "Sáb", 7 to "Dom")
    val parts = days.split(",").mapNotNull { it.trim().toIntOrNull() }.sorted().map { map[it] ?: it.toString() }
    return if (parts.size == 7) "Todos los días" else parts.joinToString(", ")
}

private fun typeLabel(type: String): String = when (type) {
    "MEAL" -> "Comida"
    "WATER" -> "Agua"
    "WORKOUT" -> "Entrenamiento"
    "SLEEP" -> "Descanso"
    "WEIGHT" -> "Peso"
    else -> "Personal"
}
