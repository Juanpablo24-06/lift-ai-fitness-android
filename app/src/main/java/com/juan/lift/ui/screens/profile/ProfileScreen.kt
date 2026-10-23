package com.juan.lift.ui.screens.profile

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import com.juan.lift.ui.components.LiftScreenOverlay
import com.juan.lift.ui.components.SharedMotionSource
import com.juan.lift.ui.components.sharedLiftElement
import com.juan.lift.ui.components.sharedLiftText
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.juan.lift.data.AvatarChoice
import com.juan.lift.data.BodyMeasure
import com.juan.lift.data.ColorThemePreference
import com.juan.lift.data.LiftProfile
import com.juan.lift.data.SavedRoutine
import com.juan.lift.data.ThemePreference
import com.juan.lift.data.UnitPreference
import com.juan.lift.data.countLabel
import com.juan.lift.ui.components.LiftCard
import com.juan.lift.ui.components.LiftFilterChip
import com.juan.lift.ui.components.LiftIllustration
import com.juan.lift.ui.components.LiftPrimaryButton
import com.juan.lift.ui.components.LiftSecondaryButton
import com.juan.lift.ui.components.avatarRes
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.BottomNavClearance
import com.juan.lift.ui.theme.LiftAccentMint
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftSoftSurface
import com.juan.lift.ui.theme.liftTintedSurface
import com.juan.lift.update.AppUpdateActions
import com.juan.lift.update.AppUpdateUiState
import java.time.LocalTime
import kotlinx.coroutines.launch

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

private const val ProfileUpdatesItemIndex = 5

@Composable
fun ProfileScreen(
    model: ProfileViewModel,
    onAddMeasure: () -> Unit,
    appUpdateState: AppUpdateUiState,
    appUpdateActions: AppUpdateActions,
    onSectionOpenChange: (Boolean) -> Unit = {},
    contentBottomPadding: androidx.compose.ui.unit.Dp = BottomNavClearance,
) {
    val state by model.uiState.collectAsStateWithLifecycle()
    val profile = state.profile
    var section by rememberSaveable { mutableStateOf<ProfileSection?>(null) }
    var renderedSection by rememberSaveable { mutableStateOf<ProfileSection?>(null) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val sectionOpen = section != null

    LaunchedEffect(sectionOpen) {
        onSectionOpenChange(sectionOpen)
    }

    DisposableEffect(Unit) {
        onDispose { onSectionOpenChange(false) }
    }

    if (sectionOpen) {
        BackHandler { section = null }
    }

    Box(Modifier.fillMaxSize()) {
        SharedMotionSource(visible = !sectionOpen) {
            ProfileHome(
                profile = profile,
                contentBottomPadding = contentBottomPadding,
                measures = state.measures,
                routines = state.routines,
                listState = listState,
                appUpdateState = appUpdateState,
                appUpdateActions = appUpdateActions,
                onOpenSection = {
                    if (it == ProfileSection.IDENTITY) model.beginIdentityEditing()
                    renderedSection = it
                    section = it
                },
                onOpenUpdates = { coroutineScope.launch { listState.animateScrollToItem(ProfileUpdatesItemIndex) } },
            )
        }
        LiftScreenOverlay(visible = section != null, modifier = Modifier.fillMaxSize()) {
            renderedSection?.let { selectedSection ->
            ProfileSectionScreen(
                section = selectedSection,
                profile = profile,
                measures = state.measures,
                routines = state.routines,
                onBack = { section = null },
                actions = model,
                identityDraft = state.identityDraft,
                onAddMeasure = onAddMeasure,
                onDeleteMeasure = model::deleteMeasure,
            )
            }
        }
    }
}

@Composable
private fun ProfileHome(
    profile: LiftProfile,
    contentBottomPadding: androidx.compose.ui.unit.Dp,
    measures: List<BodyMeasure>,
    routines: List<SavedRoutine>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    appUpdateState: AppUpdateUiState,
    appUpdateActions: AppUpdateActions,
    onOpenSection: (ProfileSection) -> Unit,
    onOpenUpdates: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = contentBottomPadding),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            ProfileHeader(
                updateAvailable = appUpdateState.release != null,
                onOpenUpdates = onOpenUpdates,
            )
        }
        item {
            IdentityCard(profile = profile, onClick = { onOpenSection(ProfileSection.IDENTITY) })
        }
        item {
            ProfileGroup {
                ProfileActionRow(
                    icon = Icons.Rounded.TrackChanges,
                    title = "Objetivo",
                    value = profile.objective.ifBlank { "Aún no elegido" },
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = { onOpenSection(ProfileSection.OBJECTIVE) },
                )
                ProfileGroupDivider()
                ProfileActionRow(
                    icon = Icons.Rounded.FitnessCenter,
                    title = "Equipo disponible",
                    value = profileEquipmentSummary(profile.equipment),
                    accent = LiftAccentOrange,
                    onClick = { onOpenSection(ProfileSection.EQUIPMENT) },
                )
            }
        }
        item {
            ProfileGroup {
                ProfileActionRow(
                    icon = Icons.Rounded.Scale,
                    title = "Medidas corporales",
                    value = if (measures.isEmpty()) "Sin registros todavía" else countLabel(measures.size, "registro guardado", "registros guardados"),
                    accent = LiftAccentMint,
                    onClick = { onOpenSection(ProfileSection.MEASURES) },
                )
            }
        }
        item {
            ProfileGroup {
                ProfileActionRow(
                    icon = Icons.Rounded.Tune,
                    title = "Unidades",
                    value = if (profile.units == UnitPreference.KG) "Kilogramos (kg)" else "Libras (lb)",
                    accent = LiftAccentViolet,
                    onClick = { onOpenSection(ProfileSection.UNITS) },
                )
                ProfileGroupDivider()
                ProfileActionRow(
                    icon = Icons.Rounded.DarkMode,
                    title = "Tema",
                    value = themeSummary(profile),
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = { onOpenSection(ProfileSection.THEME) },
                )
                ProfileGroupDivider()
                ProfileActionRow(
                    icon = Icons.Rounded.Notifications,
                    title = "Recordatorios",
                    value = notificationSummary(profile, routines),
                    accent = LiftAccentViolet,
                    onClick = { onOpenSection(ProfileSection.NOTIFICATIONS) },
                )
            }
        }
        item(key = "app-updates") {
            AppUpdateSection(state = appUpdateState, actions = appUpdateActions)
        }
    }
}

@Composable
private fun ProfileGroup(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = liftSoftSurface(),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            content()
        }
    }
}

@Composable
private fun ProfileGroupDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .padding(horizontal = 54.dp)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)),
    )
}

@Composable
private fun ProfileSectionScreen(
    section: ProfileSection,
    profile: LiftProfile,
    measures: List<BodyMeasure>,
    routines: List<SavedRoutine>,
    onBack: () -> Unit,
    actions: ProfileViewModel,
    identityDraft: IdentityEditDraft?,
    onAddMeasure: () -> Unit,
    onDeleteMeasure: (String) -> Unit,
) {
    val orderedMeasures = remember(measures) { measures.asReversed() }
    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 44.dp, end = 20.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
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
                identityDraft?.let { draft ->
                    IdentityDetail(draft = draft, onNameChange = actions::changeIdentityName,
                        onAvatarChange = actions::chooseIdentityAvatar,
                        onSave = { if (actions.saveIdentity()) onBack() })
                }
            }
            ProfileSection.OBJECTIVE -> item {
                LiftCard {
                    ChipSection("Objetivo principal", objectiveOptions, objectiveIndex(profile.objective), role = Role.RadioButton) {
                        actions.chooseObjective(objectiveOptions[it])
                    }
                    Spacer(Modifier.height(12.dp))
                    DetailHint(
                        if (profile.objective.isBlank()) {
                            "Guarda una prioridad personal como referencia. No bloquea ejercicios ni rutinas."
                        } else {
                            "Tu prioridad queda guardada como referencia y puedes cambiarla cuando quieras."
                        },
                    )
                }
            }
            ProfileSection.EQUIPMENT -> item {
                LiftCard {
                    MultiChipSection(
                        "Equipo disponible",
                        listOf("Sin equipo", "Mancuernas", "Bandas", "Banco", "Gimnasio", "Otro"),
                        profile.equipment,
                    ) { option ->
                        actions.toggleEquipment(option)
                    }
                    Spacer(Modifier.height(12.dp))
                    DetailHint("Queda guardado en tu perfil para tener tus preferencias y rutinas en un solo lugar.")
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
                    items(orderedMeasures, key = { it.id }) { measure ->
                        MeasureProfileRow(measure = measure, onDelete = { onDeleteMeasure(measure.id) })
                    }
                }
            }
            ProfileSection.UNITS -> item {
                LiftCard {
                    ChipSection("Unidad de peso", listOf("kg", "lb"), if (profile.units == UnitPreference.KG) 0 else 1) {
                        actions.chooseUnits(if (it == 0) UnitPreference.KG else UnitPreference.LB)
                    }
                    Spacer(Modifier.height(12.dp))
                    DetailHint("Las sesiones y medidas usarán esta unidad como referencia visual.")
                }
            }
            ProfileSection.THEME -> item {
                LiftCard {
                    ChipSection("Tema", listOf("Claro", "Oscuro", "Sistema"), ThemePreference.entries.indexOf(profile.theme), role = Role.RadioButton) {
                        actions.chooseTheme(ThemePreference.entries[it])
                    }
                    Spacer(Modifier.height(16.dp))
                    ChipSection("Temática", colorThemeLabels, ColorThemePreference.entries.indexOf(profile.colorTheme), role = Role.RadioButton) {
                        actions.chooseColorTheme(ColorThemePreference.entries[it])
                    }
                    Spacer(Modifier.height(16.dp))
                    DynamicColorRow(
                        enabled = profile.dynamicColorEnabled,
                        available = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                        onChange = actions::setDynamicColorEnabled,
                    )
                    Spacer(Modifier.height(14.dp))
                    MaterialPreview()
                }
            }
            ProfileSection.NOTIFICATIONS -> item {
                LiftCard {
                    NotificationEditor(profile = profile, routines = routines, onChange = actions::setNotificationsEnabled)
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(updateAvailable: Boolean, onOpenUpdates: () -> Unit) {
    Row(verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            Text("Perfil", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        }
        if (updateAvailable) {
            IconButton(onClick = onOpenUpdates) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "Ir a la actualización disponible",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun IdentityCard(profile: LiftProfile, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { role = Role.Button }
            .noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        color = liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.08f, lightAlpha = 0.06f),
        shadowElevation = 0.dp,
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(62.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                Box(contentAlignment = Alignment.Center) {
                    LiftIllustration(avatarRes(profile.avatar), size = 54.dp)
                }
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(profile.name.ifBlank { "Tu perfil local" }, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    profile.objective.ifBlank { "Configura tu identidad y enfoque" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun ProfileActionRow(icon: ImageVector, title: String, value: String, accent: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(vertical = 6.dp)
            .semantics(mergeDescendants = true) { role = Role.Button }
            .noRippleClickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.sharedLiftElement("profile:$title:icon").size(42.dp).clip(CircleShape).background(liftTintedSurface(accent, darkAlpha = 0.16f, lightAlpha = 0.1f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, modifier = Modifier.sharedLiftText("profile:$title:title"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ProfileDetailHeader(title: String, subtitle: String, icon: ImageVector, accent: Color, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.Top) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás", tint = MaterialTheme.colorScheme.onSurface)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, modifier = Modifier.sharedLiftText("profile:$title:title"), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(Modifier.sharedLiftElement("profile:$title:icon").size(42.dp).clip(CircleShape).background(liftTintedSurface(accent, darkAlpha = 0.18f, lightAlpha = 0.1f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun IdentityDetail(
    draft: IdentityEditDraft,
    onNameChange: (String) -> Unit,
    onAvatarChange: (AvatarChoice) -> Unit,
    onSave: () -> Unit,
) {
    LiftCard {
        OutlinedTextField(
            value = draft.name, onValueChange = onNameChange,
            label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, shape = MaterialTheme.shapes.large,
        )
        Spacer(Modifier.height(14.dp))
        ChipSection("Avatar", listOf("Hombre", "Mujer", "Neutral"), AvatarChoice.entries.indexOf(draft.avatar)) {
            onAvatarChange(AvatarChoice.entries[it])
        }
        if (draft.error.isNotBlank()) Text(draft.error, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(18.dp))
        LiftPrimaryButton("Guardar perfil", onClick = onSave)
    }
}

@Composable
private fun NotificationEditor(
    profile: LiftProfile,
    routines: List<SavedRoutine>,
    onChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val permissionRequired = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    var notificationPermissionGranted by remember(context, permissionRequired) {
        mutableStateOf(
            !permissionRequired || ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationPermissionGranted = granted
        if (granted) {
            onChange(true)
        } else if (profile.notificationsEnabled) {
            onChange(false)
        }
    }

    fun requestNotificationPermission() {
        if (permissionRequired && !notificationPermissionGranted) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onChange(true)
        }
    }

    val configuredRoutines = remember(routines) {
        routines.filter { it.hasReminderConfiguration() }.sortedBy { it.name.lowercase() }
    }

    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Recordatorios generales", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                Text(
                    if (profile.notificationsEnabled) "Avisos locales para tus rutinas programadas." else "Están pausados hasta que los actives.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = profile.notificationsEnabled,
                onCheckedChange = { enabled ->
                    if (enabled) requestNotificationPermission() else onChange(false)
                },
                modifier = Modifier.semantics {
                    stateDescription = if (profile.notificationsEnabled) "Activados" else "Desactivados"
                },
            )
        }

        if (permissionRequired && !notificationPermissionGranted) {
            Spacer(Modifier.height(12.dp))
            NotificationPermissionCard(
                enabled = profile.notificationsEnabled,
                onRequest = ::requestNotificationPermission,
            )
        }

        Spacer(Modifier.height(14.dp))
        DetailHint("La hora y los días se definen dentro de cada rutina. Este interruptor solo activa o pausa sus avisos; no crea una alarma global.")
        Spacer(Modifier.height(14.dp))
        RoutineReminderSummaryCard(
            routines = configuredRoutines,
            enabled = profile.notificationsEnabled,
        )
    }
}

@Composable
private fun NotificationPermissionCard(enabled: Boolean, onRequest: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = liftTintedSurface(LiftAccentOrange, darkAlpha = 0.13f, lightAlpha = 0.1f),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (enabled) "Falta permiso para avisos" else "Permiso de avisos pendiente",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                if (enabled) {
                    "Android no permitirá mostrar estos avisos hasta que concedas el permiso de notificaciones."
                } else {
                    "Al activar los recordatorios, Lift te pedirá permiso para mostrar avisos de tus rutinas."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LiftSecondaryButton(
                text = "Conceder permiso",
                onClick = onRequest,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RoutineReminderSummaryCard(routines: List<SavedRoutine>, enabled: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = liftTintedSurface(LiftAccentViolet, darkAlpha = 0.1f, lightAlpha = 0.08f),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(liftTintedSurface(LiftAccentViolet, darkAlpha = 0.22f, lightAlpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = null, tint = LiftAccentViolet, modifier = Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(
                        if (routines.isEmpty()) "Sin rutinas programadas" else "${routines.size} ${if (routines.size == 1) "rutina programada" else "rutinas programadas"}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        if (enabled) "Cada una conserva su propia hora y días." else "Tus horarios se conservan, pero los avisos están pausados.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (routines.isEmpty()) {
                Text(
                    "Edita una rutina activa para elegir su hora y sus días de entrenamiento.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                routines.forEach { routine ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    ) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    routine.name.ifBlank { "Rutina sin nombre" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    routine.reminderSummary(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                if (enabled) "Activo" else "Pausado",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MeasuresSummaryCard(measures: List<BodyMeasure>, onAddMeasure: () -> Unit) {
    LiftCard(color = liftTintedSurface(LiftAccentMint, darkAlpha = 0.09f, lightAlpha = 0.07f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(liftTintedSurface(LiftAccentMint, darkAlpha = 0.22f, lightAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Scale, contentDescription = null, tint = LiftAccentMint, modifier = Modifier.size(26.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(if (measures.isEmpty()) "Sin medidas todavía" else countLabel(measures.size, "medida guardada", "medidas guardadas"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Peso, cintura o notas corporales quedan en tu perfil local.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(16.dp))
        LiftPrimaryButton(if (measures.isEmpty()) "Añadir primera medida" else "Añadir medida", onAddMeasure, icon = Icons.Rounded.Scale)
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
                LiftSecondaryButton("Eliminar", onDelete)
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
        Box(Modifier.size(44.dp).clip(CircleShape).background(liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.2f, lightAlpha = 0.12f)), contentAlignment = Alignment.Center) {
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
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.12f, lightAlpha = 0.08f), shadowElevation = 0.dp) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Vista de acento", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.tertiary).forEach { color ->
                    Box(Modifier.size(18.dp).clip(CircleShape).background(color))
                }
                LiftFilterChip("Activo", selected = true)
                LiftFilterChip("Normal", selected = false)
            }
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
private fun ChipSection(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    role: Role = Role.RadioButton,
    onSelect: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        options.chunked(2).forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEachIndexed { indexInRow, option ->
                    val index = rowIndex * 2 + indexInRow
                    LiftFilterChip(
                        label = option,
                        selected = selectedIndex == index,
                        modifier = Modifier
                            .weight(1f)
                            .semantics(mergeDescendants = true) {
                                this.role = role
                                stateDescription = if (selectedIndex == index) "Seleccionado" else "No seleccionado"
                            },
                        onClick = { onSelect(index) },
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MultiChipSection(
    title: String,
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        options.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { option ->
                    LiftFilterChip(
                        label = option,
                        selected = option in selected,
                        modifier = Modifier
                            .weight(1f)
                            .semantics(mergeDescendants = true) {
                                role = Role.Checkbox
                                stateDescription = if (option in selected) "Seleccionado" else "No seleccionado"
                            },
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
    ProfileSection.EQUIPMENT -> "Equipo disponible"
    ProfileSection.MEASURES -> "Medidas corporales"
    ProfileSection.UNITS -> "Unidades"
    ProfileSection.THEME -> "Tema"
    ProfileSection.NOTIFICATIONS -> "Recordatorios"
}

private fun sectionSubtitle(section: ProfileSection): String = when (section) {
    ProfileSection.IDENTITY -> "Nombre y avatar local."
    ProfileSection.OBJECTIVE -> "Qué quieres priorizar al entrenar."
    ProfileSection.EQUIPMENT -> "Material que tienes disponible."
    ProfileSection.MEASURES -> "Registros corporales guardados en este dispositivo."
    ProfileSection.UNITS -> "Cómo se muestran pesos y medidas."
    ProfileSection.THEME -> "Apariencia y acentos del sistema."
    ProfileSection.NOTIFICATIONS -> "Horario y días de recordatorio."
}

private fun sectionIcon(section: ProfileSection): ImageVector = when (section) {
    ProfileSection.IDENTITY -> Icons.Rounded.Person
    ProfileSection.OBJECTIVE -> Icons.Rounded.TrackChanges
    ProfileSection.EQUIPMENT -> Icons.Rounded.FitnessCenter
    ProfileSection.MEASURES -> Icons.Rounded.Scale
    ProfileSection.UNITS -> Icons.Rounded.Tune
    ProfileSection.THEME -> Icons.Rounded.DarkMode
    ProfileSection.NOTIFICATIONS -> Icons.Rounded.Notifications
}

@Composable
private fun sectionAccent(section: ProfileSection): Color = when (section) {
    ProfileSection.IDENTITY -> MaterialTheme.colorScheme.primary
    ProfileSection.OBJECTIVE -> MaterialTheme.colorScheme.primary
    ProfileSection.EQUIPMENT -> LiftAccentOrange
    ProfileSection.MEASURES -> LiftAccentMint
    ProfileSection.UNITS -> LiftAccentViolet
    ProfileSection.THEME -> MaterialTheme.colorScheme.primary
    ProfileSection.NOTIFICATIONS -> LiftAccentViolet
}

private fun objectiveIndex(objective: String): Int = objectiveOptions.indexOf(objective)

private fun notificationSummary(profile: LiftProfile, routines: List<SavedRoutine>): String {
    if (!profile.notificationsEnabled) return "Desactivados"

    val configured = routines.filter { it.hasReminderConfiguration() }
    return when (configured.size) {
        0 -> "Activos · se configuran en cada rutina"
        1 -> configured.first().reminderSummary()
        else -> "${configured.size} rutinas · horarios propios"
    }
}

private fun themeSummary(profile: LiftProfile): String {
    val base = when (profile.theme) {
        ThemePreference.LIGHT -> "Claro"
        ThemePreference.DARK -> "Oscuro"
        ThemePreference.SYSTEM -> "Sistema"
    }
    val palette = colorThemeLabel(profile.colorTheme)
    val materialYou = profile.dynamicColorEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    return if (materialYou) "$base · $palette · Material You" else "$base · $palette"
}

private fun colorThemeLabel(value: ColorThemePreference): String = when (value) {
    ColorThemePreference.GREEN -> "Verde"
    ColorThemePreference.VIOLET_ORANGE -> "Morado + naranja"
    ColorThemePreference.RED_BLUE -> "Rojo + azul"
}

private fun SavedRoutine.hasReminderConfiguration(): Boolean =
    isEnabled && trainingDays.any { it in 1..7 } && suggestedTime.toReminderTimeOrNull() != null

private fun SavedRoutine.reminderSummary(): String {
    val validDays = trainingDays.filter { it in 1..7 }.distinct().sorted()
    val days = when {
        validDays.isEmpty() || validDays.size == 7 -> "Todos los días"
        validDays.size <= 3 -> validDays.joinToString(" · ", transform = ::routineDayLabel)
        else -> "${validDays.size} días"
    }
    return "${suggestedTime.toReminderTimeOrNull()?.formatReminderTime().orEmpty()} · $days"
}

private fun routineDayLabel(day: Int): String = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom").getOrElse(day - 1) { "Día" }

private fun String.toReminderTimeOrNull(): LocalTime? =
    runCatching { LocalTime.parse(this) }.getOrNull()

private fun LocalTime.formatReminderTime(): String = "%02d:%02d".format(hour, minute)

private fun measureSummary(measure: BodyMeasure): String {
    val parts = buildList {
        if (measure.weight.isNotBlank()) {
            add("${measure.weight} ${if (measure.weightUnit == UnitPreference.LB) "lb" else "kg"}")
        }
        val lengthUnit = if (measure.weightUnit == UnitPreference.LB) "in" else "cm"
        if (measure.waist.isNotBlank()) add("Cintura ${measure.waist} $lengthUnit")
        if (measure.chest.isNotBlank()) add("Pecho ${measure.chest} $lengthUnit")
        if (measure.arm.isNotBlank()) add("Brazo ${measure.arm} $lengthUnit")
        if (measure.leg.isNotBlank()) add("Pierna ${measure.leg} $lengthUnit")
        if (measure.hip.isNotBlank()) add("Cadera ${measure.hip} $lengthUnit")
    }
    return parts.joinToString(" · ").ifBlank { measure.note.ifBlank { "Registro guardado" } }
}
