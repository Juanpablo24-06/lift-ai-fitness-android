package com.example.app_de_ejercicios.ui.screens.profile

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.data.AvatarChoice
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.EthosProfile
import com.example.app_de_ejercicios.data.ThemePreference
import com.example.app_de_ejercicios.data.UnitPreference
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSettingsRow
import com.example.app_de_ejercicios.ui.components.avatarRes
import com.example.app_de_ejercicios.ui.components.noRippleClickable
import com.example.app_de_ejercicios.ui.screens.onboarding.ChipSection
import com.example.app_de_ejercicios.ui.screens.onboarding.MultiChipSection
import com.example.app_de_ejercicios.ui.theme.BottomNavClearance
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.EthosAccentOrange
import com.example.app_de_ejercicios.ui.theme.EthosAccentViolet
import com.example.app_de_ejercicios.ui.theme.ethosSoftSurface
import com.example.app_de_ejercicios.ui.theme.ethosTintedSurface

private enum class ProfileEditor { IDENTITY, OBJECTIVE, EQUIPMENT, NOTIFICATIONS, UNITS, THEME, HELP }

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
        onSaveProfile(next)
        error = ""
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = BottomNavClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item { ProfileHeader(profile = profile) }
        item {
            IdentityCard(profile = profile, onClick = { editor = toggle(editor, ProfileEditor.IDENTITY) })
            if (editor == ProfileEditor.IDENTITY) {
                EthosCard {
                    IdentityEditor(profile) { persist(it) }
                    SaveButton(profile, onSaveProfile, { error = it }) { editor = null }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Entrenamiento", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                PreferenceBlock(Icons.Rounded.TrackChanges, "Objetivo", profile.objective.ifBlank { "Pendiente" }, EthosAccentGreen) { editor = toggle(editor, ProfileEditor.OBJECTIVE) }
                if (editor == ProfileEditor.OBJECTIVE) {
                    EthosCard { ChipSection("Objetivo principal", objectiveOptions, objectiveIndex(profile.objective)) { persist(profile.copy(objective = objectiveOptions[it])) } }
                }
                PreferenceBlock(Icons.Rounded.FitnessCenter, "Equipo disponible", profile.equipment.joinToString().ifBlank { "Pendiente" }, EthosAccentOrange) { editor = toggle(editor, ProfileEditor.EQUIPMENT) }
                if (editor == ProfileEditor.EQUIPMENT) {
                    EthosCard { MultiChipSection("Equipo", listOf("Sin equipo", "Mancuernas", "Bandas", "Banco", "Gimnasio", "Otro"), profile.equipment) { persist(profile.copy(equipment = if (it in profile.equipment) profile.equipment - it else profile.equipment + it)) } }
                }
                PreferenceBlock(Icons.Rounded.Tune, "Preferencias", "Unidades y experiencia", EthosAccentViolet) { editor = toggle(editor, ProfileEditor.UNITS) }
                if (editor == ProfileEditor.UNITS) {
                    EthosCard { ChipSection("Unidad de peso", listOf("kg", "lb"), if (profile.units == UnitPreference.KG) 0 else 1) { persist(profile.copy(units = if (it == 0) UnitPreference.KG else UnitPreference.LB)) } }
                }
                PreferenceBlock(Icons.Rounded.DarkMode, "Tema", themeSummary(profile), EthosAccentGreen) { editor = toggle(editor, ProfileEditor.THEME) }
                if (editor == ProfileEditor.THEME) {
                    EthosCard {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            ChipSection("Tema", listOf("Claro", "Oscuro", "Sistema"), ThemePreference.entries.indexOf(profile.theme)) {
                                persist(profile.copy(theme = ThemePreference.entries[it]))
                            }
                            DynamicColorRow(
                                enabled = profile.dynamicColorEnabled,
                                onChange = { persist(profile.copy(dynamicColorEnabled = it)) },
                            )
                        }
                    }
                }
                PreferenceBlock(Icons.Rounded.Notifications, "Recordatorios", notificationSummary(profile), EthosAccentViolet) { editor = toggle(editor, ProfileEditor.NOTIFICATIONS) }
                if (editor == ProfileEditor.NOTIFICATIONS) {
                    EthosCard { NotificationEditor(profile, onChange = ::persist) }
                }
                PreferenceBlock(Icons.Rounded.Favorite, "Molestias o lesiones", "Ninguna indicada", EthosAccentOrange) { }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Datos locales", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                EthosCard {
                    EthosSettingsRow(Icons.Rounded.FileDownload, "Exportar datos", "Guarda una copia local")
                    EthosSettingsRow(Icons.Rounded.Folder, "Copia local", "Respaldo en este dispositivo")
                }
            }
        }
        if (error.isNotBlank()) {
            item { Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
private fun ProfileHeader(profile: EthosProfile) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Perfil", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Ajustes locales y preferencias.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun IdentityCard(profile: EthosProfile, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().noRippleClickable(onClick = onClick), shape = MaterialTheme.shapes.extraLarge, color = ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.06f, lightAlpha = 0.08f), shadowElevation = 0.dp) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(86.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                Box(contentAlignment = Alignment.Center) {
                    EthosIllustration(avatarRes(profile.avatar), size = 72.dp)
                }
            }
            Column(Modifier.weight(1f).padding(start = 16.dp)) {
                Text(profile.name.ifBlank { "Juan" }, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(if (profile.name.isBlank()) "Sin cuenta" else "Perfil local", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Datos en este dispositivo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun PreferenceBlock(icon: ImageVector, title: String, value: String, accent: Color, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().height(82.dp).noRippleClickable(onClick = onClick), shape = MaterialTheme.shapes.large, color = ethosSoftSurface(), shadowElevation = 0.dp) {
        Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun IdentityEditor(profile: EthosProfile, onChange: (EthosProfile) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        OutlinedTextField(value = profile.name, onValueChange = { onChange(profile.copy(name = it)) }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(12.dp))
        ChipSection("Avatar", listOf("Hombre", "Mujer", "Neutral"), AvatarChoice.entries.indexOf(profile.avatar)) {
            onChange(profile.copy(avatar = AvatarChoice.entries[it]))
        }
    }
}

@Composable
private fun NotificationEditor(profile: EthosProfile, onChange: (EthosProfile) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Recordatorios", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            Switch(checked = profile.notificationsEnabled, onCheckedChange = { onChange(profile.copy(notificationsEnabled = it)) })
        }
        OutlinedTextField(
            value = profile.reminderTime,
            onValueChange = { onChange(profile.copy(reminderTime = it.filter { char -> char.isDigit() || char == ':' }.take(5))) },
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
private fun SaveButton(profile: EthosProfile, onSaveProfile: (EthosProfile) -> Unit, onError: (String) -> Unit, onDone: () -> Unit) {
    Spacer(Modifier.height(10.dp))
    EthosPrimaryButton("Guardar perfil", onClick = {
        onSaveProfile(profile)
        onError("")
        onDone()
    })
}

private fun toggle(current: ProfileEditor?, next: ProfileEditor): ProfileEditor? = if (current == next) null else next

private fun objectiveIndex(objective: String): Int = objectiveOptions.indexOf(objective).takeIf { it >= 0 } ?: 2

private fun notificationSummary(profile: EthosProfile): String =
    if (!profile.notificationsEnabled) "Sin recordatorios activos" else "${profile.reminderTime} · ${profile.reminderDays.size.takeIf { it > 0 } ?: 7} días"

@Composable
private fun DynamicColorRow(enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(ethosTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.14f, lightAlpha = 0.1f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text("Material You", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text("Solo acentos del teléfono; mantiene tarjetas Ethos.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = enabled, onCheckedChange = onChange)
    }
}

private fun themeSummary(profile: EthosProfile): String {
    val base = when (profile.theme) {
        ThemePreference.LIGHT -> "Claro"
        ThemePreference.DARK -> "Oscuro"
        ThemePreference.SYSTEM -> "Sistema"
    }
    return if (profile.dynamicColorEnabled) "$base · Material You" else base
}

private fun dayLabel(day: Int): String = listOf("L", "M", "X", "J", "V", "S", "D").getOrElse(day - 1) { "L" }
private fun dayNumber(label: String): Int = listOf("L", "M", "X", "J", "V", "S", "D").indexOf(label).takeIf { it >= 0 }?.plus(1) ?: 1
