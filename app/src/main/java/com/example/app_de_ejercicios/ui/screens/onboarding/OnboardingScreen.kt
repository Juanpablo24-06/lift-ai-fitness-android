package com.example.app_de_ejercicios.ui.screens.onboarding

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.AvatarChoice
import com.example.app_de_ejercicios.data.EthosProfile
import com.example.app_de_ejercicios.data.ThemePreference
import com.example.app_de_ejercicios.data.UnitPreference
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.noRippleClickable
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.EthosAccentMint
import com.example.app_de_ejercicios.ui.theme.EthosAccentOrange
import com.example.app_de_ejercicios.ui.theme.EthosAccentViolet
import com.example.app_de_ejercicios.ui.theme.ethosTintedSurface

@Composable
fun OnboardingScreen(onFinish: (EthosProfile) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf(AvatarChoice.NEUTRAL) }
    var focus by remember { mutableStateOf("Entrenar mejor") }
    var equipment by remember { mutableStateOf(setOf("Sin equipo")) }
    var units by remember { mutableStateOf(UnitPreference.KG) }
    var error by remember { mutableStateOf("") }
    val heroScale by animateFloatAsState(targetValue = if (step == 0) 1.04f else 0.96f, animationSpec = tween(520), label = "onboarding-hero-scale")

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        OnboardingBackdrop(step = step)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 22.dp, top = 28.dp, end = 22.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    EthosMarkBubble()
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("Ethos", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text("Rutinas claras, progreso honesto.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StepDots(step = step, total = 4)
                }
            }
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().animateContentSize(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shadowElevation = 0.dp,
                ) {
                    Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        EthosIllustration(
                            resId = when (step) {
                                0 -> R.drawable.ethos_session_character_mat_card
                                1 -> R.drawable.ethos_avatar_profile
                                2 -> R.drawable.ethos_home_equipment
                                else -> R.drawable.ethos_checklist_dumbbells
                            },
                            size = if (step == 1) 150.dp else 210.dp,
                            modifier = Modifier.scale(heroScale),
                        )
                        when (step) {
                            0 -> WelcomeStep()
                            1 -> NameStep(name, { name = it.take(32); error = "" }, avatar, { avatar = it }, error)
                            2 -> SetupStep(focus, { focus = it }, equipment, { item ->
                                equipment = if (item in equipment && equipment.size > 1) equipment - item else equipment + item
                            }, units, { units = it })
                            else -> ReadyStep(name = name.ifBlank { "tu" }, focus = focus, equipment = equipment)
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (step > 0) {
                        Surface(
                            modifier = Modifier.weight(0.42f).height(56.dp).noRippleClickable { step -= 1 },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shadowElevation = 0.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Atrás", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    EthosPrimaryButton(
                        text = if (step == 3) "Entrar a Ethos" else if (step == 0) "Empezar" else "Continuar",
                        onClick = {
                            when {
                                step == 1 && name.isBlank() -> error = "Escribe tu nombre para continuar."
                                step < 3 -> {
                                    error = ""
                                    step += 1
                                }
                                else -> onFinish(
                                    EthosProfile(
                                        name = name.trim(),
                                        avatar = avatar,
                                        objective = focus,
                                        equipment = equipment,
                                        units = units,
                                        theme = ThemePreference.DARK,
                                        dynamicColorEnabled = false,
                                    ),
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        icon = if (step == 3) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeStep() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Entrena sin ruido", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(
            "Crea una rutina simple, registra lo que haces y vuelve mañana con una señal clara de progreso.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun NameStep(
    name: String,
    onName: (String) -> Unit,
    avatar: AvatarChoice,
    onAvatar: (AvatarChoice) -> Unit,
    error: String,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Primero, tú", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = name,
            onValueChange = onName,
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            shape = MaterialTheme.shapes.large,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
        )
        ChoiceRow(
            options = AvatarChoice.entries.map { it.label() },
            selected = avatar.label(),
            onSelect = { label -> onAvatar(AvatarChoice.entries.first { it.label() == label }) },
        )
        if (error.isNotBlank()) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun SetupStep(
    focus: String,
    onFocus: (String) -> Unit,
    equipment: Set<String>,
    onEquipment: (String) -> Unit,
    units: UnitPreference,
    onUnits: (UnitPreference) -> Unit,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Deja tu base lista", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        Text("Esto solo prepara la app. Puedes cambiarlo después en Perfil.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SectionLabel("Enfoque")
        ChoiceRow(listOf("Entrenar mejor", "Fuerza", "Movilidad", "Salud"), focus, onFocus)
        SectionLabel("Equipo")
        MultiChoiceWrap(listOf("Sin equipo", "Mancuernas", "Bandas", "Mat", "Banco"), equipment, onEquipment)
        SectionLabel("Peso")
        ChoiceRow(listOf("kg", "lb"), if (units == UnitPreference.KG) "kg" else "lb") { onUnits(if (it == "kg") UnitPreference.KG else UnitPreference.LB) }
    }
}

@Composable
private fun ReadyStep(name: String, focus: String, equipment: Set<String>) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Listo, $name", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("$focus · ${equipment.joinToString(", ")}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Surface(shape = CircleShape, color = ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.14f), shadowElevation = 0.dp) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = EthosAccentGreen, modifier = Modifier.size(18.dp))
                Text("Todo queda guardado solo en este teléfono", modifier = Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
}

@Composable
private fun ChoiceRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            OnboardingChip(
                label = option,
                selected = selected == option,
                modifier = Modifier.weight(1f),
                onClick = { onSelect(option) },
            )
        }
    }
}

@Composable
private fun MultiChoiceWrap(options: List<String>, selected: Set<String>, onToggle: (String) -> Unit) {
    options.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { option ->
                OnboardingChip(option, option in selected, Modifier.weight(1f)) { onToggle(option) }
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun OnboardingChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(44.dp).noRippleClickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                modifier = Modifier.padding(horizontal = 10.dp),
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun EthosMarkBubble() {
    Surface(modifier = Modifier.size(48.dp), shape = CircleShape, color = ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.16f), shadowElevation = 0.dp) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
private fun StepDots(step: Int, total: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(total) { index ->
            Box(
                Modifier
                    .size(width = if (index == step) 22.dp else 7.dp, height = 7.dp)
                    .clip(CircleShape)
                    .background(if (index == step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest),
            )
        }
    }
}

@Composable
private fun OnboardingBackdrop(step: Int) {
    val accent = when (step) {
        0 -> EthosAccentGreen
        1 -> EthosAccentViolet
        2 -> EthosAccentMint
        else -> EthosAccentOrange
    }
    Canvas(Modifier.fillMaxSize()) {
        drawCircle(accent.copy(alpha = 0.16f), radius = size.width * 0.38f, center = Offset(size.width * 0.84f, size.height * 0.18f))
        drawCircle(EthosAccentViolet.copy(alpha = 0.1f), radius = size.width * 0.26f, center = Offset(size.width * 0.08f, size.height * 0.82f))
        drawEthosPulse(accent, center = Offset(size.width * 0.2f, size.height * 0.25f), radius = 14f)
        drawEthosPulse(EthosAccentOrange, center = Offset(size.width * 0.86f, size.height * 0.72f), radius = 10f)
    }
}

private fun DrawScope.drawEthosPulse(color: Color, center: Offset, radius: Float) {
    val shape = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.36f, center.y - radius * 0.36f)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + radius * 0.36f, center.y + radius * 0.36f)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.36f, center.y + radius * 0.36f)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - radius * 0.36f, center.y - radius * 0.36f)
        close()
    }
    drawPath(shape, color)
}

private fun AvatarChoice.label(): String = when (this) {
    AvatarChoice.MAN -> "Hombre"
    AvatarChoice.WOMAN -> "Mujer"
    AvatarChoice.NEUTRAL -> "Neutral"
}
