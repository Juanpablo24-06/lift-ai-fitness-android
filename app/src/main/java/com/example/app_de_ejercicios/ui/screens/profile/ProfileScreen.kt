package com.example.app_de_ejercicios.ui.screens.profile

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.data.AvatarChoice
import com.example.app_de_ejercicios.data.BodyMeasure
import com.example.app_de_ejercicios.data.ColorThemePreference
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.EthosProfile
import com.example.app_de_ejercicios.data.ThemePreference
import com.example.app_de_ejercicios.data.UnitPreference
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosFilterChip
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSecondaryButton
import com.example.app_de_ejercicios.ui.components.avatarRes
import com.example.app_de_ejercicios.ui.components.noRippleClickable
import com.example.app_de_ejercicios.ui.theme.BottomNavClearance
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.EthosAccentMint
import com.example.app_de_ejercicios.ui.theme.EthosAccentOrange
import com.example.app_de_ejercicios.ui.theme.EthosAccentViolet
import com.example.app_de_ejercicios.ui.theme.ethosSoftSurface
import com.example.app_de_ejercicios.ui.theme.ethosTintedSurface

private enum class ProfileSection {
    IDENTITY,
    OBJECTIVE,
    EQUIPMENT,
    MEASURES,
    UNITS,
    THEME,
    NOTIFICATIONS,
}

private val objectiveOptions = listOf(
    "Ganar fuerza",
    "Construir músculo",
    "Mejorar salud",
    "Mejorar movilidad",
    "Bajar estrés",
    "Otro",
)

private val colorThemeLabels = listOf("Verde", "Morado + naranja", "Rojo + azul")

@Composable
fun ProfileScreen(
    state: EthosAppState,
    onSaveProfile: (EthosProfile) -> Unit,
    onAddMeasure: () -> Unit,
    onDeleteMeasure: (String) -> Unit,
    onSectionOpenChange: (Boolean) -> Unit = {},
) {
    var profile by remember(state.profile) { mutableStateOf(state.profile) }
    var section by remember { mutableStateOf<ProfileSection?>(null) }
    var renderedSection by remember { mutableStateOf<ProfileSection?>(null) }
    val sectionOpen = section != null

    fun persist(next: EthosProfile) {
        profile = next
        onSaveProfile(next)
    }

    LaunchedEffect(section) {
        section?.let { renderedSection = it }
    }

    LaunchedEffect(sectionOpen) {
        onSectionOpenChange(sectionOpen)
    }

    DisposableEffect(Unit) {
        onDispose { onSectionOpenChange(false) }
    }

    if (sectionOpen) {
        BackHandler { section = null }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = BottomNavClearance),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item { ProfileHeader() }
            item {
                IdentityCard(profile = profile, onClick = { section = ProfileSection.IDENTITY })
            }
            item {
                SectionLabel("Entrenamiento")
                ProfileActionRow(
                    icon = Icons.Rounded.TrackChanges,
                    title = "Objetivo",
                    value = profile.objective.ifBlank { "Pendiente" },
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = { section = ProfileSection.OBJECTIVE },
                )
                ProfileActionRow(
                    icon = Icons.Rounded.FitnessCenter,
                    title = "Equipo disponible",
                    value = profile.equipment.joinToString().ifBlank { "Pendiente" },
                    accent = EthosAccentOrange,
                    onClick = { section = ProfileSection.EQUIPMENT },
                )
                ProfileActionRow(
                    icon = Icons.Rounded.Scale,
                    title = "Medidas corporales",
                    value = if (state.measures.isEmpty()) "Sin registros" else "${state.measures.size} registros",
                    accent = EthosAccentMint,
                    onClick = { section = ProfileSection.MEASURES },
                )
                ProfileActionRow(
                    icon = Icons.Rounded.Tune,
                    title = "Preferencias",
                    value = if (profile.units == UnitPreference.KG) "Kilogramos" else "Libras",
                    accent = EthosAccentViolet,
                    onClick = { section = ProfileSection.UNITS },
                )
            }
            item {
                SectionLabel("Aplicación")
                ProfileActionRow(
                    icon = Icons.Rounded.DarkMode,
                    title = "Tema",
                    value = themeSummary(profile),
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = { section = ProfileSection.THEME },
                )
                ProfileActionRow(
                    icon = Icons.Rounded.Notifications,
                    title = "Recordatorios",
                    value = notificationSummary(profile),
                    accent = EthosAccentViolet,
                    onClick = { section = ProfileSection.NOTIFICATIONS },
                )
            }
            item {
                LocalDataCard(
                    sessions = state.sessions.size,
                    routines = state.routines.size,
                    exercises = state.customExercises.size,
                )
            }
        }
        AnimatedVisibility(
            visible = sectionOpen,
            enter = fadeIn(animationSpec = tween(150)) +
                slideInVertically(animationSpec = tween(190), initialOffsetY = { it / 10 }),
            exit = fadeOut(animationSpec = tween(120)) +
                slideOutVertically(animationSpec = tween(170), targetOffsetY = { it / 10 }),
        ) {
            renderedSection?.let { selected ->
                ProfileSectionScreen(
                    section = selected,
                    profile = profile,
                    measures = state.measures,
                    onBack = { section = null },
                    onSaveProfile = ::persist,
                    onAddMeasure = onAddMeasure,
                    onDeleteMeasure = onDeleteMeasure,
                )
            }
        }
    }
}

@Composable
private fun ProfileSectionScreen(
    section: ProfileSection,
    profile: EthosProfile,
    measures: List<BodyMeasure>,
    onBack: () -> Unit,
    onSaveProfile: (EthosProfile) -> Unit,
    onAddMeasure: () -> Unit,
    onDeleteMeasure: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ProfileDetailHeader(
                title = sectionTitle(section),
                subtitle = sectionSubtitle(section),
                icon = sectionIcon(section),
                accent = sectionAccent(section),
                onBack = onBack,
            )
        }
        when (section) {
            ProfileSection.IDENTITY -> item {
                IdentityDetail(profile = profile, onSaveProfile = onSaveProfile, onDone = onBack)
            }
            ProfileSection.OBJECTIVE -> item {
                EthosCard {
                    ChipSection("Objetivo principal", objectiveOptions, objectiveIndex(profile.objective)) {
                        onSaveProfile(profile.copy(objective = objectiveOptions[it]))
                    }
                    Spacer(Modifier.height(12.dp))
                    DetailHint("Esto ordena la experiencia, pero no bloquea ejercicios ni rutinas.")
                }
            }
            ProfileSection.EQUIPMENT -> item {
                EthosCard {
                    MultiChipSection(
                        "Equipo disponible",
                        listOf("Sin equipo", "Mancuernas", "Bandas", "Banco", "Gimnasio", "Otro"),
                        profile.equipment,
                    ) { option ->
                        onSaveProfile(profile.copy(equipment = if (option in profile.equipment) profile.equipment - option else profile.equipment + option))
                    }
                    Spacer(Modifier.height(12.dp))
                    DetailHint("Se usa para sugerir ejercicios y entender tus rutinas guardadas.")
                }
            }
            ProfileSection.MEASURES -> {
                item {
                    MeasuresSummaryCard(measures = measures, onAddMeasure = onAddMeasure)
                }
                if (measures.isEmpty()) {
                    item {
                        EmptyMeasuresCard()
                    }
                } else {
                    items(measures.reversed()) { measure ->
                        MeasureProfileRow(measure = measure, onDelete = { onDeleteMeasure(measure.id) })
                    }
                }
            }
            ProfileSection.UNITS -> item {
                EthosCard {
                    ChipSection("Unidad de peso", listOf("kg", "lb"), if (profile.units == UnitPreference.KG) 0 else 1) {
                        onSaveProfile(profile.copy(units = if (it == 0) UnitPreference.KG else UnitPreference.LB))
                    }
                    Spacer(Modifier.height(12.dp))
                    DetailHint("Las sesiones y medidas usarán esta unidad como referencia visual.")
                }
            }
            ProfileSection.THEME -> item {
                EthosCard {
                    ChipSection("Tema", listOf("Claro", "Oscuro", "Sistema"), ThemePreference.entries.indexOf(profile.theme)) {
                        onSaveProfile(profile.copy(theme = ThemePreference.entries[it]))
                    }
                    Spacer(Modifier.height(16.dp))
                    ChipSection("Temática", colorThemeLabels, ColorThemePreference.entries.indexOf(profile.colorTheme)) {
                        onSaveProfile(profile.copy(colorTheme = ColorThemePreference.entries[it]))
                    }
                    Spacer(Modifier.height(16.dp))
                    DynamicColorRow(
                        enabled = profile.dynamicColorEnabled,
                        available = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                        onChange = { onSaveProfile(profile.copy(dynamicColorEnabled = it)) },
                    )
                    Spacer(Modifier.height(14.dp))
                    MaterialPreview()
                }
            }
            ProfileSection.NOTIFICATIONS -> item {
                EthosCard {
                    NotificationEditor(profile = profile, onChange = onSaveProfile)
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader() {
    Column {
        Text("Perfil", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        Text("Ajustes locales y datos del entrenamiento.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun IdentityCard(profile: EthosProfile, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        color = ethosTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.1f, lightAlpha = 0.08f),
        shadowElevation = 0.dp,
    ) {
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
private fun SectionLabel(text: String) {
    Text(
        text,
        modifier = Modifier.padding(bottom = 10.dp),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun ProfileActionRow(icon: ImageVector, title: String, value: String, accent: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(82.dp).padding(bottom = 10.dp).noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = ethosSoftSurface(),
        shadowElevation = 0.dp,
    ) {
        Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(ethosTintedSurface(accent, darkAlpha = 0.2f, lightAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ProfileDetailHeader(title: String, subtitle: String, icon: ImageVector, accent: Color, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.Top) {
        IconButton(onClick = onBack, modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás", tint = MaterialTheme.colorScheme.onSurface)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(Modifier.size(42.dp).clip(CircleShape).background(ethosTintedSurface(accent, darkAlpha = 0.18f, lightAlpha = 0.1f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun IdentityDetail(profile: EthosProfile, onSaveProfile: (EthosProfile) -> Unit, onDone: () -> Unit) {
    var draft by remember(profile) { mutableStateOf(profile) }
    EthosCard {
        OutlinedTextField(
            value = draft.name,
            onValueChange = { draft = draft.copy(name = it.take(32)) },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.large,
        )
        Spacer(Modifier.height(14.dp))
        ChipSection("Avatar", listOf("Hombre", "Mujer", "Neutral"), AvatarChoice.entries.indexOf(draft.avatar)) {
            draft = draft.copy(avatar = AvatarChoice.entries[it])
        }
        Spacer(Modifier.height(18.dp))
        EthosPrimaryButton("Guardar perfil", onClick = {
            onSaveProfile(draft)
            onDone()
        })
    }
}

@Composable
private fun NotificationEditor(profile: EthosProfile, onChange: (EthosProfile) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Recordatorios", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            Switch(checked = profile.notificationsEnabled, onCheckedChange = { onChange(profile.copy(notificationsEnabled = it)) })
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = profile.reminderTime,
            onValueChange = { onChange(profile.copy(reminderTime = formatReminderTimeInput(it))) },
            label = { Text("Hora") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.large,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Spacer(Modifier.height(12.dp))
        MultiChipSection("Días activos", listOf("L", "M", "X", "J", "V", "S", "D"), profile.reminderDays.map { dayLabel(it) }.toSet()) { label ->
            val day = dayNumber(label)
            onChange(profile.copy(reminderDays = if (day in profile.reminderDays) profile.reminderDays - day else profile.reminderDays + day))
        }
    }
}

@Composable
private fun MeasuresSummaryCard(measures: List<BodyMeasure>, onAddMeasure: () -> Unit) {
    EthosCard(color = ethosTintedSurface(EthosAccentMint, darkAlpha = 0.09f, lightAlpha = 0.07f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(ethosTintedSurface(EthosAccentMint, darkAlpha = 0.22f, lightAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Scale, contentDescription = null, tint = EthosAccentMint, modifier = Modifier.size(26.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(if (measures.isEmpty()) "Sin medidas todavía" else "${measures.size} medidas guardadas", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Peso, cintura o notas corporales quedan en tu perfil local.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(16.dp))
        EthosPrimaryButton(if (measures.isEmpty()) "Añadir primera medida" else "Añadir medida", onAddMeasure, icon = Icons.Rounded.Scale)
    }
}

@Composable
private fun EmptyMeasuresCard() {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Text(
            "Añade solo datos que quieras seguir. No se inventan tendencias ni objetivos automáticos.",
            modifier = Modifier.padding(18.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MeasureProfileRow(measure: BodyMeasure, onDelete: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(measure.date, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(measureSummary(measure), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                EthosSecondaryButton("Eliminar", onDelete)
            }
            if (measure.note.isNotBlank()) {
                Text(measure.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DynamicColorRow(enabled: Boolean, available: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(ethosTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.2f, lightAlpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text("Material You", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(
                if (available) "Acentos del teléfono en selección, iconos y controles." else "Disponible desde Android 12.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = enabled && available,
            enabled = available,
            onCheckedChange = onChange,
        )
    }
}

@Composable
private fun MaterialPreview() {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = ethosTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.12f, lightAlpha = 0.08f), shadowElevation = 0.dp) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Vista de acento", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.tertiary).forEach { color ->
                    Box(Modifier.size(18.dp).clip(CircleShape).background(color))
                }
                EthosFilterChip("Activo", selected = true)
                EthosFilterChip("Normal", selected = false)
            }
        }
    }
}

@Composable
private fun LocalDataCard(sessions: Int, routines: Int, exercises: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel("Datos locales")
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LocalDataStat("Sesiones", sessions.toString(), Modifier.weight(1f))
                LocalDataStat("Rutinas", routines.toString(), Modifier.weight(1f))
                LocalDataStat("Ejercicios", exercises.toString(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LocalDataStat(label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier.height(68.dp), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f), shadowElevation = 0.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DetailHint(text: String) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh, shadowElevation = 0.dp) {
        Text(text, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ChipSection(title: String, options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        options.chunked(2).forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEachIndexed { indexInRow, option ->
                    val index = rowIndex * 2 + indexInRow
                    EthosFilterChip(
                        label = option,
                        selected = selectedIndex == index,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelect(index) },
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MultiChipSection(title: String, options: List<String>, selected: Set<String>, onToggle: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        options.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { option ->
                    EthosFilterChip(
                        label = option,
                        selected = option in selected,
                        modifier = Modifier.weight(1f),
                        onClick = { onToggle(option) },
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

private fun sectionTitle(section: ProfileSection): String = when (section) {
    ProfileSection.IDENTITY -> "Identidad"
    ProfileSection.OBJECTIVE -> "Objetivo"
    ProfileSection.EQUIPMENT -> "Equipo"
    ProfileSection.MEASURES -> "Medidas"
    ProfileSection.UNITS -> "Preferencias"
    ProfileSection.THEME -> "Tema"
    ProfileSection.NOTIFICATIONS -> "Recordatorios"
}

private fun sectionSubtitle(section: ProfileSection): String = when (section) {
    ProfileSection.IDENTITY -> "Nombre y avatar local."
    ProfileSection.OBJECTIVE -> "Qué quieres priorizar al entrenar."
    ProfileSection.EQUIPMENT -> "Material que tienes disponible."
    ProfileSection.MEASURES -> "Registros corporales guardados en este dispositivo."
    ProfileSection.UNITS -> "Unidades y preferencias simples."
    ProfileSection.THEME -> "Apariencia y acentos del sistema."
    ProfileSection.NOTIFICATIONS -> "Horario y días de recordatorio."
}

private fun sectionIcon(section: ProfileSection): ImageVector = when (section) {
    ProfileSection.IDENTITY -> Icons.Rounded.TrackChanges
    ProfileSection.OBJECTIVE -> Icons.Rounded.TrackChanges
    ProfileSection.EQUIPMENT -> Icons.Rounded.FitnessCenter
    ProfileSection.MEASURES -> Icons.Rounded.Scale
    ProfileSection.UNITS -> Icons.Rounded.Tune
    ProfileSection.THEME -> Icons.Rounded.DarkMode
    ProfileSection.NOTIFICATIONS -> Icons.Rounded.CalendarMonth
}

@Composable
private fun sectionAccent(section: ProfileSection): Color = when (section) {
    ProfileSection.IDENTITY -> MaterialTheme.colorScheme.primary
    ProfileSection.OBJECTIVE -> MaterialTheme.colorScheme.primary
    ProfileSection.EQUIPMENT -> EthosAccentOrange
    ProfileSection.MEASURES -> EthosAccentMint
    ProfileSection.UNITS -> EthosAccentViolet
    ProfileSection.THEME -> MaterialTheme.colorScheme.primary
    ProfileSection.NOTIFICATIONS -> EthosAccentViolet
}

private fun objectiveIndex(objective: String): Int = objectiveOptions.indexOf(objective).takeIf { it >= 0 } ?: 2

private fun notificationSummary(profile: EthosProfile): String =
    if (!profile.notificationsEnabled) "Sin recordatorios activos" else "${profile.reminderTime} · ${profile.reminderDays.size.takeIf { it > 0 } ?: 7} días"

private fun themeSummary(profile: EthosProfile): String {
    val base = when (profile.theme) {
        ThemePreference.LIGHT -> "Claro"
        ThemePreference.DARK -> "Oscuro"
        ThemePreference.SYSTEM -> "Sistema"
    }
    val palette = colorThemeLabel(profile.colorTheme)
    return if (profile.dynamicColorEnabled) "$base · $palette · Material You" else "$base · $palette"
}

private fun colorThemeLabel(value: ColorThemePreference): String = when (value) {
    ColorThemePreference.GREEN -> "Verde"
    ColorThemePreference.VIOLET_ORANGE -> "Morado + naranja"
    ColorThemePreference.RED_BLUE -> "Rojo + azul"
}

private fun dayLabel(day: Int): String = listOf("L", "M", "X", "J", "V", "S", "D").getOrElse(day - 1) { "L" }
private fun dayNumber(label: String): Int = listOf("L", "M", "X", "J", "V", "S", "D").indexOf(label).takeIf { it >= 0 }?.plus(1) ?: 1

private fun formatReminderTimeInput(raw: String): String {
    val digits = raw.filter(Char::isDigit).take(4)
    return when {
        digits.length <= 2 -> digits
        else -> "${digits.take(2)}:${digits.drop(2)}"
    }
}

private fun measureSummary(measure: BodyMeasure): String {
    val parts = buildList {
        if (measure.weight.isNotBlank()) add("${measure.weight} kg")
        if (measure.waist.isNotBlank()) add("Cintura ${measure.waist}")
        if (measure.chest.isNotBlank()) add("Pecho ${measure.chest}")
        if (measure.arm.isNotBlank()) add("Brazo ${measure.arm}")
        if (measure.leg.isNotBlank()) add("Pierna ${measure.leg}")
        if (measure.hip.isNotBlank()) add("Cadera ${measure.hip}")
    }
    return parts.joinToString(" · ").ifBlank { measure.note.ifBlank { "Registro guardado" } }
}
