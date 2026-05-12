package com.example.app_de_ejercicios.ui.screens.train

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsGymnastics
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.EthosRepository
import com.example.app_de_ejercicios.data.EthosStateCodec
import com.example.app_de_ejercicios.data.RoutineExercise
import com.example.app_de_ejercicios.data.SavedExercise
import com.example.app_de_ejercicios.data.TrackingMode
import com.example.app_de_ejercicios.data.WorkoutExerciseLog
import com.example.app_de_ejercicios.data.WorkoutSession
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosExerciseRow
import com.example.app_de_ejercicios.ui.components.EthosFilterChip
import com.example.app_de_ejercicios.ui.components.EthosExerciseDetailScreen
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSearchBar
import com.example.app_de_ejercicios.ui.components.EthosSecondaryButton
import com.example.app_de_ejercicios.ui.components.EthosSettingsRow
import com.example.app_de_ejercicios.ui.components.SectionTitle
import com.example.app_de_ejercicios.ui.components.ethosIllustrationRes
import com.example.app_de_ejercicios.ui.components.hasEthosIllustration
import com.example.app_de_ejercicios.ui.components.noRippleClickable
import com.example.app_de_ejercicios.ui.screens.routines.routinesSectionItems
import com.example.app_de_ejercicios.ui.theme.BottomNavClearance
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.EthosAccentOrange
import com.example.app_de_ejercicios.ui.theme.EthosAccentViolet
import com.example.app_de_ejercicios.ui.theme.ethosBlueSurface
import com.example.app_de_ejercicios.ui.theme.ethosTintedSurface
import kotlinx.coroutines.delay

@Composable
fun TrainScreen(
    state: EthosAppState,
    onCreateRoutine: () -> Unit,
    onStartWorkout: () -> Unit,
    onStartRoutine: (String) -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onToggleRoutine: (String, Boolean) -> Unit,
    onSearchModeChange: (Boolean) -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Todos") }
    var exerciseSearchOpen by remember { mutableStateOf(false) }
    var openedExercise by remember { mutableStateOf<SavedExercise?>(null) }
    val listState = rememberLazyListState()
    val searchFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val filters = listOf("Todos", "Fuerza", "Movilidad", "Core", "Sin equipo")
    val exerciseCatalog = remember(state.customExercises) {
        (BaseExercises.all + state.customExercises).distinctBy { it.id }
    }
    val visibleExercises = remember(query, filter, state.customExercises) {
        exerciseCatalog
            .filter { exercise ->
                val matchesQuery = query.isBlank() ||
                    exercise.name.contains(query, ignoreCase = true) ||
                    exercise.type.contains(query, ignoreCase = true) ||
                    exercise.mainMuscle.contains(query, ignoreCase = true) ||
                    exercise.secondaryMuscles.contains(query, ignoreCase = true) ||
                    exercise.equipment.contains(query, ignoreCase = true) ||
                    exercise.description.contains(query, ignoreCase = true)
                val matchesFilter = when (filter) {
                    "Todos" -> true
                    "Sin equipo" -> exercise.equipment.equals("Sin equipo", ignoreCase = true)
                    else -> exercise.type.equals(filter, ignoreCase = true) || exercise.mainMuscle.equals(filter, ignoreCase = true)
                }
                matchesQuery && matchesFilter
            }
            .take(12)
    }

    openedExercise?.let { exercise ->
        BackHandler { openedExercise = null }
        EthosExerciseDetailScreen(
            exercise = exercise,
            onBack = { openedExercise = null },
            bottomPadding = BottomNavClearance,
        )
        return
    }

    LaunchedEffect(exerciseSearchOpen) {
        onSearchModeChange(exerciseSearchOpen)
        if (exerciseSearchOpen) {
            delay(120)
            runCatching { searchFocusRequester.requestFocus() }
            keyboardController?.show()
        }
    }

    DisposableEffect(Unit) {
        onDispose { onSearchModeChange(false) }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = BottomNavClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column {
                Text("Entrenar", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Rutinas, búsqueda de ejercicios y sesión activa.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            ExerciseSearchBox(
                open = exerciseSearchOpen,
                query = query,
                onQueryChange = { query = it },
                totalCount = exerciseCatalog.size,
                focusRequester = searchFocusRequester,
                onOpen = { exerciseSearchOpen = true },
                onClose = {
                    exerciseSearchOpen = false
                    query = ""
                    filter = "Todos"
                    focusManager.clearFocus(force = true)
                    keyboardController?.hide()
                },
            )
        }
        item {
            AnimatedVisibility(
                visible = exerciseSearchOpen,
                enter = fadeIn() + expandVertically(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        items(filters) { option ->
                            EthosFilterChip(label = option, selected = filter == option, onClick = { filter = option })
                        }
                    }
                    ExerciseSearchResults(
                        exercises = visibleExercises,
                        totalCount = exerciseCatalog.size,
                        onOpenExercise = {
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                            openedExercise = it
                        },
                        onOpenLibrary = onOpenExerciseLibrary,
                    )
                }
            }
        }
        item {
            StartTrainingCard(state = state, onStartWorkout = onStartWorkout)
        }
        item {
            SectionTitle("Planes guardados")
        }
        routinesSectionItems(
            state = state,
            onCreateRoutine = onCreateRoutine,
            onOpenRoutine = onOpenRoutine,
            onToggleRoutine = onToggleRoutine,
            onStartRoutine = onStartRoutine,
            showSectionTitle = false,
        )
        item {
            LastSessionsCard(state = state)
        }
    }
}

@Composable
private fun ExerciseSearchBox(
    open: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    totalCount: Int,
    focusRequester: FocusRequester,
    onOpen: () -> Unit,
    onClose: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (open) 72.dp else 66.dp)
            .then(if (open) Modifier else Modifier.noRippleClickable(onClick = onOpen)),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 0.dp,
    ) {
        Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (open) {
                EthosSearchBar(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = "Buscar ejercicio",
                    modifier = Modifier.weight(1f).focusRequester(focusRequester),
                )
                IconButton(onClick = onClose, modifier = Modifier.padding(start = 6.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar buscador", tint = MaterialTheme.colorScheme.primary)
                }
            } else {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(ethosTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Buscar ejercicios", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("$totalCount ejercicios disponibles", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Abrir", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun StartTrainingCard(state: EthosAppState, onStartWorkout: () -> Unit) {
    val routine = state.activeRoutine
    EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).clip(CircleShape).background(ethosTintedSurface(EthosAccentOrange, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = EthosAccentOrange, modifier = Modifier.size(30.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(routine?.name ?: "Entrenamiento libre", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(
                    if (routine == null) "Registra una sesión sin rutina o activa un plan guardado."
                    else "${routine.durationMinutes} min · ${routine.exercises.size} ejercicios preparados",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        EthosPrimaryButton(if (routine == null) "Entrenar libre" else "Comenzar entrenamiento", onClick = onStartWorkout, icon = Icons.Rounded.PlayArrow)
    }
}

@Composable
private fun ExerciseSearchResults(
    exercises: List<SavedExercise>,
    totalCount: Int,
    onOpenExercise: (SavedExercise) -> Unit,
    onOpenLibrary: () -> Unit,
) {
    EthosCard(modifier = Modifier.animateContentSize(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Ejercicios", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("$totalCount movimientos disponibles", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            EthosSecondaryButton("Ver todo", onOpenLibrary)
        }
        Spacer(Modifier.height(10.dp))
        if (exercises.isEmpty()) {
            Text("No encontramos ejercicios con esa búsqueda.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            exercises.forEachIndexed { index, exercise ->
                if (index > 0) Spacer(Modifier.height(10.dp))
                ExerciseInfoRow(
                    exercise = exercise,
                    onClick = { onOpenExercise(exercise) },
                )
            }
        }
    }
}

@Composable
private fun ExerciseInfoRow(exercise: SavedExercise, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().noRippleClickable(onClick = onClick), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ExerciseThumb(exercise = exercise, size = 42)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(exercise.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                Text("${exercise.type} · ${exercise.mainMuscle} · ${exercise.equipment}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                Text(exercise.description.ifBlank { "Toca para ver el detalle." }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            Text("${exercise.restSeconds}s", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ExerciseThumb(exercise: SavedExercise, size: Int) {
    if (hasEthosIllustration(exercise.illustration)) {
        Surface(
            modifier = Modifier.size(size.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                EthosIllustration(ethosIllustrationRes(exercise.illustration), size = (size - 4).dp)
            }
        }
    } else {
        Box(Modifier.size(size.dp).clip(CircleShape).background(ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = EthosAccentViolet, modifier = Modifier.size((size / 2).dp))
        }
    }
}

@Composable
private fun FreeTrainingDial(onStartWorkout: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface, shadowElevation = 0.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)) {
            Box(modifier = Modifier.size(252.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val radius = size.minDimension * 0.43f
                    drawCircle(
                        color = androidx.compose.ui.graphics.Color(0xFFE6E0C6),
                        radius = radius,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f),
                    )
                    repeat(48) { index ->
                        val angle = Math.toRadians((index * 7.5 - 90).toDouble())
                        val start = radius + if (index % 4 == 0) 10f else 18f
                        val end = radius + 25f
                        val sx = center.x + kotlin.math.cos(angle).toFloat() * start
                        val sy = center.y + kotlin.math.sin(angle).toFloat() * start
                        val ex = center.x + kotlin.math.cos(angle).toFloat() * end
                        val ey = center.y + kotlin.math.sin(angle).toFloat() * end
                        drawLine(
                            color = androidx.compose.ui.graphics.Color(0xFFD4D7C8),
                            start = androidx.compose.ui.geometry.Offset(sx, sy),
                            end = androidx.compose.ui.geometry.Offset(ex, ey),
                            strokeWidth = 2f,
                        )
                    }
                }
                Surface(modifier = Modifier.size(138.dp).noRippleClickable(onClick = onStartWorkout), shape = CircleShape, color = MaterialTheme.colorScheme.primary, shadowElevation = 8.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
                        Text("Registrar\nahora", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
            }
            Text("Entrenamiento libre", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text("Empieza cuando quieras.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun UtilityTiles() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        UtilityTile(Icons.Rounded.Timer, "Temporizador", "Enfócate", ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.08f), Modifier.weight(1f))
        UtilityTile(Icons.Rounded.FlashOn, "Ejercicio rápido", "Registra", ethosTintedSurface(EthosAccentOrange, darkAlpha = 0.1f), Modifier.weight(1f))
        UtilityTile(Icons.Rounded.EditNote, "Nota", "Guarda", ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.1f), Modifier.weight(1f))
    }
}

@Composable
private fun UtilityTile(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Surface(modifier = modifier.height(104.dp), shape = MaterialTheme.shapes.large, color = color) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun LastSessionsCard(state: EthosAppState) {
    if (state.sessions.isEmpty()) {
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = ethosBlueSurface(), shadowElevation = 0.dp) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Última sesión", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    Text("Sin sesiones todavía", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Cuando completes tu primer entrenamiento, aquí verás tu resumen.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                EthosIllustration(R.drawable.ethos_checklist, size = 92.dp)
            }
        }
    } else {
        SectionTitle("Últimas sesiones")
        Spacer(Modifier.height(10.dp))
        EthosCard(color = MaterialTheme.colorScheme.surface) {
            state.sessions.takeLast(3).reversed().forEach { session ->
                EthosSettingsRow(
                    icon = Icons.Rounded.Timer,
                    title = session.date,
                    value = "${session.minutes} min · ${session.completedExercises} ejercicios",
                )
            }
        }
    }
}

@Composable
fun ActiveSessionScreen(state: EthosAppState, onBack: () -> Unit, onFinish: (WorkoutSession) -> Unit) {
    KeepScreenOn()
    val routine = state.activeRoutine
    val exercises = BaseExercises.all + state.customExercises
    val items = routine?.exercises.orEmpty()
    var exerciseIndex by remember { mutableIntStateOf(0) }
    var setIndex by remember { mutableIntStateOf(1) }
    var restRemaining by remember { mutableIntStateOf(0) }
    var timerSeconds by remember { mutableIntStateOf(0) }
    var timerRunning by remember { mutableStateOf(false) }
    var repsInput by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("") }
    var resistanceInput by remember { mutableStateOf("") }
    var finished by remember { mutableStateOf(false) }
    val completedLogs = remember { mutableStateListOf<WorkoutExerciseLog>() }
    val startedAt = remember { System.currentTimeMillis() }

    val item = items.getOrNull(exerciseIndex)
    val exercise = item?.let { configured -> exercises.firstOrNull { it.id == configured.exerciseId } }

    LaunchedEffect(exerciseIndex, item?.durationSeconds) {
        timerSeconds = item?.durationSeconds ?: exercise?.durationSeconds ?: 45
        repsInput = item?.reps.orEmpty()
        weightInput = ""
        resistanceInput = ""
        setIndex = 1
        timerRunning = false
    }
    LaunchedEffect(timerRunning, timerSeconds) {
        if (timerRunning && timerSeconds > 0) {
            delay(1000)
            timerSeconds -= 1
        } else if (timerSeconds == 0) {
            timerRunning = false
        }
    }
    LaunchedEffect(restRemaining) {
        if (restRemaining > 0) {
            delay(1000)
            restRemaining -= 1
        }
    }
    LaunchedEffect(restRemaining, finished) {
        if (restRemaining == 0 && !finished && item != null && exerciseIndex < items.size) {
            timerRunning = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás")
                }
                Text("Sesión activa", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            }
        }
        if (routine == null || item == null || exercise == null) {
            item {
                FreeSessionRecorder(
                    onBack = onBack,
                    onFinish = {
                        onFinish(
                            WorkoutSession(
                                id = EthosStateCodec.newId("session"),
                                routineId = "free",
                                date = EthosRepository.todayIso(),
                                minutes = elapsedMinutes(startedAt),
                                completedExercises = 0,
                            ),
                        )
                    },
                )
            }
        } else if (finished) {
            item {
                EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    EthosIllustration(R.drawable.ethos_checklist, size = 112.dp)
                    Text("Entrenamiento completado", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("${routine.name} · ${completedLogs.map { it.exerciseId }.toSet().size} ejercicios registrados", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(14.dp))
                    EthosPrimaryButton("Guardar sesión", onClick = {
                        onFinish(routineSessionLog(routine.id, elapsedMinutes(startedAt), completedLogs))
                    })
                }
            }
        } else {
            item {
                EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    CurrentExerciseBlock(
                        exercise = exercise,
                        item = item,
                        exerciseNumber = exerciseIndex + 1,
                        totalExercises = items.size,
                        setIndex = setIndex,
                    )
                }
            }
            item {
                NextExerciseBlock(
                    nextItem = items.getOrNull(exerciseIndex + 1),
                    exercises = exercises,
                )
            }
            if (restRemaining > 0) {
                item {
                    EthosCard {
                        Text("Descanso", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text("${restRemaining}s", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("Respira y prepara la siguiente serie.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        EthosSecondaryButton("Saltar descanso", onClick = { restRemaining = 0 })
                    }
                }
            } else {
                item {
                    ExerciseTrackingCard(
                        exercise = exercise,
                        item = item,
                        timerSeconds = timerSeconds,
                        timerRunning = timerRunning,
                        repsInput = repsInput,
                        weightInput = weightInput,
                        resistanceInput = resistanceInput,
                        onTimerToggle = { timerRunning = !timerRunning },
                        onTimerReset = { timerSeconds = item.durationSeconds },
                        onRepsChange = { repsInput = it },
                        onWeightChange = { weightInput = it },
                        onResistanceChange = { resistanceInput = it },
                    )
                }
                item {
                    EthosPrimaryButton("Completar serie", onClick = {
                        completedLogs.add(
                            WorkoutExerciseLog(
                                exerciseId = item.exerciseId,
                                section = item.section,
                                setsCompleted = 1,
                                repsCompleted = repsInput.toIntOrNull() ?: item.reps.toIntOrNull() ?: 0,
                                durationSeconds = if (exercise.trackingMode == TrackingMode.TIME) item.durationSeconds else 0,
                                weightText = weightInput.ifBlank { resistanceInput },
                            ),
                        )
                        val isLastSet = setIndex >= item.sets
                        val isLastExercise = exerciseIndex >= items.lastIndex
                        when {
                            isLastSet && isLastExercise -> finished = true
                            isLastSet -> {
                                exerciseIndex += 1
                                restRemaining = item.restSeconds
                            }
                            else -> {
                                setIndex += 1
                                restRemaining = item.restSeconds
                            }
                        }
                    })
                    EthosSecondaryButton("Saltar ejercicio", onClick = {
                        if (exerciseIndex >= items.lastIndex) {
                            finished = true
                        } else {
                            exerciseIndex += 1
                            restRemaining = item.restSeconds
                        }
                    })
                    EthosSecondaryButton("Terminar entrenamiento", onClick = { finished = true })
                }
            }
        }
    }
}

@Composable
private fun FreeSessionRecorder(onBack: () -> Unit, onFinish: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Entrenamiento libre",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            EthosSecondaryButton("Salir", onBack)
        }
        Text(
            "Registra lo que quieras, a tu ritmo.",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        EthosIllustration(R.drawable.ethos_train_start, size = 168.dp)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
        ) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(modifier = Modifier.size(82.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("Añade tu primer ejercicio", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Toca para buscar en la biblioteca o crear uno nuevo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Plantilla de serie", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text("Personaliza al registrar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("60s", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FreeSeriesPill("Serie", "1", Modifier.weight(1f))
                    FreeSeriesPill("Reps", "-", Modifier.weight(1f))
                    FreeSeriesPill("Peso", "-", Modifier.weight(1f))
                    FreeSeriesPill("Descanso", "60s", Modifier.weight(1.2f))
                }
            }
        }
        EthosPrimaryButton("Comenzar registro", onFinish, icon = Icons.Rounded.PlayArrow)
    }
}

@Composable
private fun FreeSeriesPill(label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier.height(58.dp), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CurrentExerciseBlock(
    exercise: SavedExercise,
    item: RoutineExercise,
    exerciseNumber: Int,
    totalExercises: Int,
    setIndex: Int,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(128.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (hasEthosIllustration(exercise.illustration)) {
                    EthosIllustration(ethosIllustrationRes(exercise.illustration), size = 122.dp)
                } else {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = EthosAccentViolet, modifier = Modifier.size(44.dp))
                }
            }
        }
        Column(Modifier.weight(1f)) {
            Text("Ejercicio $exerciseNumber de $totalExercises", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(exercise.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text(exercise.description.ifBlank { "Movimiento de ${exercise.type.lowercase()} para trabajar ${exercise.mainMuscle.lowercase()}." }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SessionDataPill(Icons.Rounded.SportsGymnastics, "Serie", "$setIndex/${item.sets}", Modifier.weight(1f))
        SessionDataPill(Icons.Rounded.Timer, "Registro", trackingLabel(exercise.trackingMode), Modifier.weight(1f))
    }
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SessionDataPill(Icons.Rounded.Info, "Músculo", exercise.mainMuscle, Modifier.weight(1f))
        SessionDataPill(Icons.Rounded.Schedule, "Descanso", "${item.restSeconds}s", Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Text("Equipo: ${exercise.equipment} · Método: ${exercise.registerMethod}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun NextExerciseBlock(nextItem: RoutineExercise?, exercises: List<SavedExercise>) {
    EthosCard(color = MaterialTheme.colorScheme.surface) {
        Text("Después viene", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        val next = nextItem?.let { item -> exercises.firstOrNull { it.id == item.exerciseId } }
        if (next == null) {
            Text("Último ejercicio de la rutina", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text("Al completar la última serie podrás guardar la sesión.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            if (hasEthosIllustration(next.illustration)) {
                EthosExerciseRow(
                    ethosIllustrationRes(next.illustration),
                    next.name,
                    "${next.type} · ${next.mainMuscle} · ${nextItem?.sets ?: 3} series",
                    trailing = "${nextItem?.restSeconds ?: next.restSeconds}s",
                )
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(CircleShape).background(ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = EthosAccentViolet, modifier = Modifier.size(22.dp))
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(next.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text("${next.type} · ${next.mainMuscle} · ${nextItem?.sets ?: 3} series", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${nextItem?.restSeconds ?: next.restSeconds}s", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SessionDataPill(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier.height(58.dp), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
        Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(30.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            }
            Column(Modifier.padding(start = 8.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ExerciseTrackingCard(
    exercise: SavedExercise,
    item: RoutineExercise,
    timerSeconds: Int,
    timerRunning: Boolean,
    repsInput: String,
    weightInput: String,
    resistanceInput: String,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onRepsChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onResistanceChange: (String) -> Unit,
) {
    EthosCard {
        when (exercise.trackingMode) {
            TrackingMode.TIME -> {
                Text("Temporizador", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(formatSeconds(timerSeconds), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Objetivo: ${item.durationSeconds}s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EthosPrimaryButton(if (timerRunning) "Pausar" else "Iniciar", onTimerToggle, Modifier.weight(1f))
                    EthosSecondaryButton("Reiniciar", onTimerReset, Modifier.weight(1f))
                }
            }
            TrackingMode.WEIGHT_REPS -> {
                Text("Peso + repeticiones", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                InputRow(repsInput, weightInput, onRepsChange, onWeightChange)
            }
            TrackingMode.RESISTANCE -> {
                Text("Resistencia", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                OutlinedTextField(resistanceInput, onResistanceChange, label = { Text("Banda / resistencia") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(repsInput, onRepsChange, label = { Text("Repeticiones") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), singleLine = true)
            }
            TrackingMode.REPS -> {
                Text("Repeticiones", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                OutlinedTextField(repsInput, onRepsChange, label = { Text("Repeticiones") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
        }
    }
}

@Composable
private fun InputRow(repsInput: String, weightInput: String, onRepsChange: (String) -> Unit, onWeightChange: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(repsInput, onRepsChange, label = { Text("Reps") }, modifier = Modifier.weight(1f), singleLine = true)
        OutlinedTextField(weightInput, onWeightChange, label = { Text("Peso") }, modifier = Modifier.weight(1f), singleLine = true)
    }
}

@Composable
private fun KeepScreenOn() {
    val activity = LocalContext.current as? Activity
    DisposableEffect(activity) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}

private fun formatSeconds(total: Int): String {
    val minutes = total.coerceAtLeast(0) / 60
    val seconds = total.coerceAtLeast(0) % 60
    return "%02d:%02d".format(minutes, seconds)
}

private fun trackingLabel(mode: TrackingMode): String = when (mode) {
    TrackingMode.REPS -> "Reps"
    TrackingMode.TIME -> "Tiempo"
    TrackingMode.WEIGHT_REPS -> "Peso"
    TrackingMode.RESISTANCE -> "Resistencia"
}

private fun routineSessionLog(routineId: String, minutes: Int, rawLogs: List<WorkoutExerciseLog>): WorkoutSession {
    val logs = rawLogs
        .groupBy { it.exerciseId to it.section }
        .map { (key, values) ->
            WorkoutExerciseLog(
                exerciseId = key.first,
                section = key.second,
                setsCompleted = values.sumOf { it.setsCompleted },
                repsCompleted = values.sumOf { it.repsCompleted },
                durationSeconds = values.sumOf { it.durationSeconds },
                weightText = values.lastOrNull { it.weightText.isNotBlank() }?.weightText.orEmpty(),
            )
        }
    return WorkoutSession(
        id = EthosStateCodec.newId("session"),
        routineId = routineId,
        date = EthosRepository.todayIso(),
        minutes = minutes,
        completedExercises = logs.size,
        completedSets = logs.sumOf { it.setsCompleted },
        completedReps = logs.sumOf { it.repsCompleted },
        exerciseLogs = logs,
    )
}

private fun elapsedMinutes(startedAtMillis: Long): Int =
    (((System.currentTimeMillis() - startedAtMillis) / 60_000L).toInt()).coerceAtLeast(1)
