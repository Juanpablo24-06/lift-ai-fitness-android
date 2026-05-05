package com.example.app_de_ejercicios.ui.screens.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.data.AvatarChoice
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.EthosProfile
import com.example.app_de_ejercicios.data.UnitPreference
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosQuickActionCard
import com.example.app_de_ejercicios.ui.components.EthosSettingsRow
import com.example.app_de_ejercicios.ui.components.avatarRes
import com.example.app_de_ejercicios.ui.screens.onboarding.ChipSection
import com.example.app_de_ejercicios.ui.screens.onboarding.MultiChipSection

private enum class ProfileEditor { IDENTITY, OBJECTIVE, EQUIPMENT, NOTIFICATIONS, UNITS, HELP }

private val objectiveOptions = listOf(
    "Ganar fuerza",
    "Construir músculo",
    "Mejorar salud",
    "Mejorar movilidad",
    "Bajar estrés",
    "Otro",
)

@Composable
fun ProfileScreen(state: EthosAppState, onSaveProfile: (EthosProfile) -> Unit) {
    var profile by remember(state.profile) { mutableStateOf(state.profile) }
    var editor by remember { mutableStateOf<ProfileEditor?>(null) }
    var error by remember { mutableStateOf("") }

    fun persist(next: EthosProfile) {
        profile = next
        if (next.name.isNotBlank()) onSaveProfile(next)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                EthosIllustration(avatarRes(profile.avatar), size = 96.dp)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = profile.name.ifBlank { "Tu perfil" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = profile.objective.ifBlank { "Define tu objetivo" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = profile.equipment.joinToString().ifBlank { "Equipo pendiente" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Text(
                    text = "Preferencias locales",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(10.dp))
                EthosSettingsRow(Icons.Rounded.Person, "Editar perfil", profile.name.ifBlank { "Nombre y avatar" }, onClick = { editor = toggle(editor, ProfileEditor.IDENTITY) })
                if (editor == ProfileEditor.IDENTITY) {
                    IdentityEditor(profile) { persist(it) }
                    SaveButton(
                        profile = profile,
                        onSaveProfile = onSaveProfile,
                        onError = { error = it },
                        onDone = { editor = null },
                    )
                }

                EthosSettingsRow(Icons.Rounded.TrackChanges, "Objetivo", profile.objective.ifBlank { "Sin definir" }, onClick = { editor = toggle(editor, ProfileEditor.OBJECTIVE) })
                if (editor == ProfileEditor.OBJECTIVE) {
                    ChipSection("Objetivo principal", objectiveOptions, objectiveIndex(profile.objective)) {
                        persist(profile.copy(objective = objectiveOptions[it]))
                    }
                }

                EthosSettingsRow(Icons.Rounded.FitnessCenter, "Equipo disponible", profile.equipment.joinToString().ifBlank { "Aún no configurado" }, onClick = { editor = toggle(editor, ProfileEditor.EQUIPMENT) })
                if (editor == ProfileEditor.EQUIPMENT) {
                    MultiChipSection("Equipo", listOf("Sin equipo", "Mancuernas", "Bandas", "Banco", "Gimnasio", "Otro"), profile.equipment) {
                        persist(profile.copy(equipment = if (it in profile.equipment) profile.equipment - it else profile.equipment + it))
                    }
                }

                EthosSettingsRow(Icons.Rounded.Notifications, "Notificaciones", notificationSummary(profile), onClick = { editor = toggle(editor, ProfileEditor.NOTIFICATIONS) })
                if (editor == ProfileEditor.NOTIFICATIONS) {
                    NotificationEditor(profile, onChange = ::persist)
                }

                EthosSettingsRow(Icons.Rounded.Straighten, "Unidades", if (profile.units == UnitPreference.KG) "kg" else "lb", onClick = { editor = toggle(editor, ProfileEditor.UNITS) })
                if (editor == ProfileEditor.UNITS) {
                    ChipSection("Unidad de peso", listOf("kg", "lb"), if (profile.units == UnitPreference.KG) 0 else 1) {
                        persist(profile.copy(units = if (it == 0) UnitPreference.KG else UnitPreference.LB))
                    }
                }
            }
        }
        item {
            EthosCard {
                Text(
                    text = "Accesos rápidos",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    BoxQuickAction(
                        icon = Icons.Rounded.Edit,
                        title = "Editar perfil",
                        modifier = Modifier.weight(1f),
                        onClick = { editor = toggle(editor, ProfileEditor.IDENTITY) },
                    )
                    BoxQuickAction(
                        icon = Icons.Rounded.Notifications,
                        title = "Recordatorios",
                        modifier = Modifier.weight(1f),
                        onClick = { editor = toggle(editor, ProfileEditor.NOTIFICATIONS) },
                    )
                    BoxQuickAction(
                        icon = Icons.Rounded.HelpOutline,
                        title = "Ayuda",
                        modifier = Modifier.weight(1f),
                        onClick = { editor = toggle(editor, ProfileEditor.HELP) },
                    )
                }
                if (editor == ProfileEditor.HELP) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Puedes ajustar tu perfil local, los recordatorios y el equipo disponible sin salir de esta pantalla.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (error.isNotBlank()) {
            item {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun IdentityEditor(profile: EthosProfile, onChange: (EthosProfile) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = profile.name,
            onValueChange = { onChange(profile.copy(name = it)) },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))
        ChipSection("Avatar", listOf("Hombre", "Mujer", "Neutral"), AvatarChoice.entries.indexOf(profile.avatar)) {
            onChange(profile.copy(avatar = AvatarChoice.entries[it]))
        }
    }
}

@Composable
private fun NotificationEditor(profile: EthosProfile, onChange: (EthosProfile) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Recordatorios",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            Switch(checked = profile.notificationsEnabled, onCheckedChange = { onChange(profile.copy(notificationsEnabled = it)) })
        }
        OutlinedTextField(
            value = profile.reminderTime,
            onValueChange = {
                onChange(profile.copy(reminderTime = it.filter { char -> char.isDigit() || char == ':' }.take(5)))
            },
            label = { Text("Hora") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        MultiChipSection("Días activos", listOf("L", "M", "X", "J", "V", "S", "D"), profile.reminderDays.map { dayLabel(it) }.toSet()) { label ->
            val day = dayNumber(label)
            onChange(profile.copy(reminderDays = if (day in profile.reminderDays) profile.reminderDays - day else profile.reminderDays + day))
        }
    }
}

@Composable
private fun SaveButton(
    profile: EthosProfile,
    onSaveProfile: (EthosProfile) -> Unit,
    onError: (String) -> Unit,
    onDone: () -> Unit,
) {
    Spacer(Modifier.height(10.dp))
    EthosPrimaryButton("Guardar perfil", onClick = {
        if (profile.name.isBlank()) {
            onError("El nombre no puede quedar vacío.")
        } else {
            onSaveProfile(profile)
            onError("")
            onDone()
        }
    })
}

@Composable
private fun BoxQuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(modifier = modifier.clickable(onClick = onClick)) {
        EthosQuickActionCard(icon, title, modifier = Modifier.fillMaxWidth())
    }
}

private fun toggle(current: ProfileEditor?, next: ProfileEditor): ProfileEditor? = if (current == next) null else next

private fun objectiveIndex(objective: String): Int {
    return objectiveOptions.indexOf(objective).takeIf { it >= 0 } ?: 2
}

private fun notificationSummary(profile: EthosProfile): String =
    if (!profile.notificationsEnabled) "Desactivadas" else "${profile.reminderTime} · ${profile.reminderDays.size.takeIf { it > 0 } ?: 7} días"

private fun dayLabel(day: Int): String = listOf("L", "M", "X", "J", "V", "S", "D").getOrElse(day - 1) { "L" }
private fun dayNumber(label: String): Int = listOf("L", "M", "X", "J", "V", "S", "D").indexOf(label).takeIf { it >= 0 }?.plus(1) ?: 1
