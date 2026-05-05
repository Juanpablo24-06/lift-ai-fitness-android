package com.example.app_de_ejercicios.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.AvatarChoice
import com.example.app_de_ejercicios.data.EthosProfile
import com.example.app_de_ejercicios.data.ThemePreference
import com.example.app_de_ejercicios.data.UnitPreference
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosFilterChip
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton

@Composable
fun OnboardingScreen(onFinish: (EthosProfile) -> Unit) {
    var step by remember { mutableIntStateOf(1) }
    var name by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf(AvatarChoice.NEUTRAL) }
    var objective by remember { mutableStateOf("Mejorar salud") }
    var equipment by remember { mutableStateOf(setOf("Sin equipo")) }
    var units by remember { mutableStateOf(UnitPreference.KG) }
    var theme by remember { mutableStateOf(ThemePreference.LIGHT) }
    var error by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            when (step) {
                1 -> WelcomeStep { step = 2 }
                2 -> BasicStep(name, { name = it }, avatar, { avatar = it }, objective, { objective = it }, error) {
                    if (name.isBlank()) error = "Escribe tu nombre para continuar." else {
                        error = ""
                        step = 3
                    }
                }
                3 -> PrefsStep(equipment, { item ->
                    equipment = if (item in equipment) equipment - item else equipment + item
                }, units, { units = it }, theme, { theme = it }) {
                    onFinish(EthosProfile(name.trim(), avatar, objective, equipment, units, theme))
                }
            }
        }
    }
}

@Composable
private fun WelcomeStep(onNext: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("Ethos", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                EthosIllustration(R.drawable.ethos_home_equipment, size = 220.dp)
                Text("Tu compañero para crear rutinas, entrenar y ver tu progreso con calma.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        EthosPrimaryButton("Comenzar", onNext)
    }
}

@Composable
private fun BasicStep(name: String, onName: (String) -> Unit, avatar: AvatarChoice, onAvatar: (AvatarChoice) -> Unit, objective: String, onObjective: (String) -> Unit, error: String, onNext: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Datos básicos", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = name, onValueChange = onName, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        ChipSection("Avatar", AvatarChoice.entries.map { it.nameLabel() }, AvatarChoice.entries.indexOf(avatar)) { onAvatar(AvatarChoice.entries[it]) }
        ChipSection("Objetivo principal", listOf("Ganar fuerza", "Ganar músculo", "Mejorar salud", "Mejorar postura/movilidad", "Bajar estrés", "Otro"), listOf("Ganar fuerza", "Ganar músculo", "Mejorar salud", "Mejorar postura/movilidad", "Bajar estrés", "Otro").indexOf(objective).coerceAtLeast(0)) { onObjective(listOf("Ganar fuerza", "Ganar músculo", "Mejorar salud", "Mejorar postura/movilidad", "Bajar estrés", "Otro")[it]) }
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        EthosPrimaryButton("Continuar", onNext)
    }
}

@Composable
private fun PrefsStep(equipment: Set<String>, toggleEquipment: (String) -> Unit, units: UnitPreference, onUnits: (UnitPreference) -> Unit, theme: ThemePreference, onTheme: (ThemePreference) -> Unit, onFinish: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Preferencias", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        MultiChipSection("Equipo disponible", listOf("Sin equipo", "Mancuernas", "Bandas", "Banco", "Gimnasio", "Otro"), equipment, toggleEquipment)
        ChipSection("Unidad de peso", listOf("kg", "lb"), if (units == UnitPreference.KG) 0 else 1) { onUnits(if (it == 0) UnitPreference.KG else UnitPreference.LB) }
        ChipSection("Tema", listOf("Claro", "Oscuro", "Sistema"), ThemePreference.entries.indexOf(theme)) { onTheme(ThemePreference.entries[it]) }
        EthosPrimaryButton("Entrar a la app", onFinish)
    }
}

@Composable
fun ChipSection(title: String, options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
    options.chunked(2).forEachIndexed { rowIndex, row ->
        Row(Modifier.fillMaxWidth().padding(top = 7.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEachIndexed { localIndex, option ->
                val index = rowIndex * 2 + localIndex
                EthosFilterChip(option, selectedIndex == index, Modifier.weight(1f), onClick = { onSelect(index) })
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
fun MultiChipSection(title: String, options: List<String>, selected: Set<String>, onToggle: (String) -> Unit) {
    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
    options.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { option -> EthosFilterChip(option, option in selected, Modifier.weight(1f), onClick = { onToggle(option) }) }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

private fun AvatarChoice.nameLabel(): String = when (this) {
    AvatarChoice.MAN -> "Hombre"
    AvatarChoice.WOMAN -> "Mujer"
    AvatarChoice.NEUTRAL -> "Neutral"
}
