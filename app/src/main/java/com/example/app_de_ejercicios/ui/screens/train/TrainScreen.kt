package com.example.app_de_ejercicios.ui.screens.train

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.EthosRepository
import com.example.app_de_ejercicios.data.EthosStateCodec
import com.example.app_de_ejercicios.data.RoutineExercise
import com.example.app_de_ejercicios.data.RoutineSetPlan
import com.example.app_de_ejercicios.data.SavedExercise
import com.example.app_de_ejercicios.data.TrackingMode
import com.example.app_de_ejercicios.data.WorkoutExerciseLog
import com.example.app_de_ejercicios.data.WorkoutSetLog
import com.example.app_de_ejercicios.data.WorkoutSession
import com.example.app_de_ejercicios.data.buildWorkoutSessionFromLogs
import com.example.app_de_ejercicios.data.completedSetCount
import com.example.app_de_ejercicios.data.effectiveSetPlans
import com.example.app_de_ejercicios.training.TrainingSessionNotificationService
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
    onFullScreenModeChange: (Boolean) -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Todos") }
    var exerciseSearchOpen by remember { mutableStateOf(false) }
    var openedExercise by remember { mutableStateOf<SavedExercise?>(null) }
    var renderedExercise by remember { mutableStateOf<SavedExercise?>(null) }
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

    val detailOpen = openedExercise != null

    LaunchedEffect(openedExercise) {
        openedExercise?.let { renderedExercise = it }
    }

    LaunchedEffect(detailOpen) {
        onFullScreenModeChange(detailOpen)
    }

    if (detailOpen) {
        BackHandler { openedExercise = null }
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
        onDispose {
            onSearchModeChange(false)
            onFullScreenModeChange(false)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                                renderedExercise = it
                                openedExercise = it
                            },
                            onOpenLibrary = onOpenExerciseLibrary,
                        )
                    }
                }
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
                showCreateActions = false,
                showReadySummary = false,
            )
            item {
                LastSessionsCard(state = state)
            }
        }
        AnimatedVisibility(
            visible = !detailOpen,
            modifier = Modifier.align(Alignment.BottomEnd),
            enter = fadeIn(animationSpec = tween(120)),
            exit = fadeOut(animationSpec = tween(90)),
        ) {
            AddRoutineFab(
                onClick = onCreateRoutine,
                modifier = Modifier.padding(end = 22.dp, bottom = 118.dp),
            )
        }
        AnimatedVisibility(
            visible = detailOpen,
            enter = fadeIn(animationSpec = tween(150)) +
                slideInVertically(animationSpec = tween(190), initialOffsetY = { it / 10 }),
            exit = fadeOut(animationSpec = tween(120)) +
                slideOutVertically(animationSpec = tween(170), targetOffsetY = { it / 10 }),
        ) {
            renderedExercise?.let { exercise ->
                EthosExerciseDetailScreen(
                    exercise = exercise,
                    onBack = { openedExercise = null },
                    bottomPadding = 24.dp,
                )
            }
        }
    }
}

@Composable
private fun AddRoutineFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .size(64.dp)
            .noRippleClickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 8.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Add, contentDescription = "Crear rutina", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(30.dp))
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
    val context = LocalContext.current
    val routine = state.activeRoutine
    val exercises = BaseExercises.all + state.customExercises
    val items = routine?.exercises.orEmpty()
    var exerciseIndex by remember { mutableIntStateOf(0) }
    var setIndex by remember { mutableIntStateOf(1) }
    var restRemaining by remember { mutableIntStateOf(0) }
    var restWasRunning by remember { mutableStateOf(false) }
    var timerSeconds by remember { mutableIntStateOf(0) }
    var timerRunning by remember { mutableStateOf(false) }
    var repsInput by remember { mutableStateOf("") }
    var durationInput by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("") }
    var resistanceInput by remember { mutableStateOf("") }
    var finished by remember { mutableStateOf(false) }
    var showCancelConfirm by remember { mutableStateOf(false) }
    var alertedTimerDone by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    val completedLogs = remember { mutableStateListOf<WorkoutExerciseLog>() }
    val startedAt = remember { System.currentTimeMillis() }

    val item = items.getOrNull(exerciseIndex)
    val exercise = item?.let { configured -> exercises.firstOrNull { it.id == configured.exerciseId } }
    val plans = item?.effectiveSetPlans().orEmpty()
    val plan = plans.getOrNull(setIndex - 1)

    BackHandler(enabled = routine != null && !finished) { showCancelConfirm = true }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            (context as? Activity)?.let {
                ActivityCompat.requestPermissions(it, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 4101)
            }
        }
    }

    LaunchedEffect(finished) {
        while (!finished) {
            delay(1000)
            elapsedSeconds += 1
        }
    }

    DisposableEffect(routine?.id) {
        if (routine != null) {
            TrainingSessionNotificationService.startOrUpdate(
                context = context,
                routineName = routine.name,
                startedAt = startedAt,
                phase = "Entrenando",
            )
        }
        onDispose {
            if (routine != null) TrainingSessionNotificationService.stop(context)
        }
    }

    LaunchedEffect(routine?.id, exercise?.name, restRemaining, timerSeconds, timerRunning, setIndex, exerciseIndex, finished) {
        if (routine != null && !finished) {
            val phase = when {
                restRemaining > 0 -> "Descanso"
                exercise != null -> "${exercise.name} · serie $setIndex/${plans.size.coerceAtLeast(1)}"
                else -> "Entrenando"
            }
            val remaining = when {
                restRemaining > 0 -> restRemaining
                exercise?.trackingMode == TrackingMode.TIME -> timerSeconds
                else -> 0
            }
            TrainingSessionNotificationService.startOrUpdate(context, routine.name, startedAt, phase, remaining)
        }
    }

    LaunchedEffect(exerciseIndex, setIndex, plan?.durationSeconds) {
        val currentPlan = plan ?: RoutineSetPlan(durationSeconds = item?.durationSeconds ?: exercise?.durationSeconds ?: 45)
        timerSeconds = currentPlan.durationSeconds
        durationInput = currentPlan.durationSeconds.toString()
        repsInput = currentPlan.reps
        weightInput = ""
        resistanceInput = ""
        timerRunning = false
        alertedTimerDone = false
    }
    LaunchedEffect(timerRunning, timerSeconds) {
        if (timerRunning && timerSeconds > 0) {
            delay(1000)
            timerSeconds -= 1
        } else if (timerSeconds == 0 && timerRunning) {
            timerRunning = false
        }
    }
    LaunchedEffect(timerSeconds, exercise?.trackingMode, alertedTimerDone) {
        if (exercise?.trackingMode == TrackingMode.TIME && timerSeconds == 0 && !alertedTimerDone) {
            alertedTimerDone = true
            TrainingSessionNotificationService.alert(context, "Tiempo terminado. Pasa al registro o al descanso.")
        }
    }
    LaunchedEffect(restRemaining) {
        if (restRemaining > 0) {
            delay(1000)
            restRemaining -= 1
        } else if (restWasRunning) {
            restWasRunning = false
            TrainingSessionNotificationService.alert(context, "Descanso terminado. Siguiente serie lista.")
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
                IconButton(onClick = { if (routine == null || finished) onBack() else showCancelConfirm = true }, modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás")
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Sesion activa", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Tiempo total ${formatSeconds(elapsedSeconds)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (showCancelConfirm) {
            item {
                CancelSessionCard(
                    onKeepTraining = { showCancelConfirm = false },
                    onCancel = {
                        TrainingSessionNotificationService.stop(context)
                        onBack()
                    },
                )
            }
        }
        if (routine != null && item != null && exercise != null && !finished) {
            item {
                SessionProgressPanel(
                    routineName = routine.name,
                    exerciseIndex = exerciseIndex,
                    totalExercises = items.size,
                    completedSets = completedLogs.sumOf { it.completedSetCount() },
                )
            }
        }
        if (routine == null || item == null || exercise == null) {
            item {
                FreeSessionRecorder(
                    onBack = onBack,
                    onFinish = { minutes ->
                        onFinish(
                            WorkoutSession(
                                id = EthosStateCodec.newId("session"),
                                routineId = "free",
                                date = EthosRepository.todayIso(),
                                minutes = minutes,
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
                        TrainingSessionNotificationService.stop(context)
                        onFinish(buildWorkoutSessionFromLogs(routine.id, EthosRepository.todayIso(), elapsedMinutes(startedAt), completedLogs))
                    })
                }
            }
        } else {
            item {
                RoutineExerciseOverview(
                    items = items,
                    exercises = exercises,
                    currentIndex = exerciseIndex,
                    setIndex = setIndex,
                    totalSets = plans.size.coerceAtLeast(item.sets.coerceAtLeast(1)),
                )
            }
            if (restRemaining > 0) {
                item {
                    RestPanel(restRemaining = restRemaining, onSkipRest = { restRemaining = 0 })
                }
            } else {
                item {
                    ExerciseTrackingCard(
                        exercise = exercise,
                        item = item,
                        plan = plan ?: RoutineSetPlan(durationSeconds = item.durationSeconds, reps = item.reps, restSeconds = item.restSeconds),
                        timerSeconds = timerSeconds,
                        timerRunning = timerRunning,
                        repsInput = repsInput,
                        durationInput = durationInput,
                        weightInput = weightInput,
                        resistanceInput = resistanceInput,
                        onTimerToggle = { timerRunning = !timerRunning },
                        onTimerReset = { timerSeconds = durationInput.toIntOrNull() ?: plan?.durationSeconds ?: item.durationSeconds },
                        onRepsChange = { repsInput = it.filter(Char::isDigit).take(4) },
                        onDurationChange = {
                            durationInput = it.filter(Char::isDigit).take(4)
                            timerSeconds = durationInput.toIntOrNull() ?: timerSeconds
                        },
                        onWeightChange = { weightInput = it.filterDecimal().take(6) },
                        onResistanceChange = { resistanceInput = it },
                    )
                }
                item {
                    SessionActionPanel(
                        onCompleteSet = {
                            val currentPlan = plan ?: RoutineSetPlan(
                                setNumber = setIndex,
                                reps = item.reps,
                                durationSeconds = item.durationSeconds,
                                restSeconds = item.restSeconds,
                            )
                            val duration = durationInput.toIntOrNull() ?: currentPlan.durationSeconds
                            val reps = repsInput.toIntOrNull() ?: currentPlan.reps.toIntOrNull() ?: 0
                            val weight = weightInput.ifBlank { resistanceInput }
                            completedLogs.add(
                                WorkoutExerciseLog(
                                    exerciseId = item.exerciseId,
                                    section = item.section,
                                    setsCompleted = 1,
                                    repsCompleted = reps,
                                    durationSeconds = if (exercise.trackingMode == TrackingMode.TIME) duration else 0,
                                    weightText = weight,
                                    setLogs = listOf(
                                        WorkoutSetLog(
                                            setNumber = setIndex,
                                            repsCompleted = reps,
                                            durationSeconds = if (exercise.trackingMode == TrackingMode.TIME) duration else 0,
                                            weightText = weight,
                                            restSeconds = currentPlan.restSeconds,
                                        ),
                                    ),
                                ),
                            )
                            val isLastSet = setIndex >= plans.size.coerceAtLeast(item.sets.coerceAtLeast(1))
                            val isLastExercise = exerciseIndex >= items.lastIndex
                            when {
                                isLastSet && isLastExercise -> finished = true
                                isLastSet -> {
                                    exerciseIndex += 1
                                    setIndex = 1
                                    restRemaining = currentPlan.restSeconds
                                    restWasRunning = currentPlan.restSeconds > 0
                                }
                                else -> {
                                    setIndex += 1
                                    restRemaining = currentPlan.restSeconds
                                    restWasRunning = currentPlan.restSeconds > 0
                                }
                            }
                        },
                        onSkipExercise = {
                            if (exerciseIndex >= items.lastIndex) {
                                finished = true
                            } else {
                                exerciseIndex += 1
                                setIndex = 1
                                restRemaining = plan?.restSeconds ?: item.restSeconds
                                restWasRunning = restRemaining > 0
                            }
                        },
                        onFinishWorkout = { finished = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionProgressPanel(routineName: String, exerciseIndex: Int, totalExercises: Int, completedSets: Int) {
    val progress = if (totalExercises == 0) 0f else (exerciseIndex + 1).toFloat() / totalExercises.toFloat()
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = ethosTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.1f, lightAlpha = 0.08f), shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(routineName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Ejercicio ${exerciseIndex + 1} de $totalExercises · $completedSets series registradas", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("${((progress * 100).toInt()).coerceIn(0, 100)}%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
                Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
            }
        }
    }
}

@Composable
private fun RestPanel(restRemaining: Int, onSkipRest: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(58.dp).clip(CircleShape).background(ethosTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.18f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text("Descanso", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Respira y prepara la siguiente serie.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${restRemaining}s", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                EthosSecondaryButton("Saltar", onSkipRest)
            }
        }
    }
}

@Composable
private fun SessionActionPanel(onCompleteSet: () -> Unit, onSkipExercise: () -> Unit, onFinishWorkout: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            EthosPrimaryButton("Completar serie", onCompleteSet, icon = Icons.Rounded.Check)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SessionSecondaryAction("Saltar ejercicio", onSkipExercise, Modifier.weight(1f))
                SessionSecondaryAction("Terminar", onFinishWorkout, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SessionSecondaryAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.height(52.dp).noRippleClickable(onClick = onClick), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh, shadowElevation = 0.dp) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun CancelSessionCard(onKeepTraining: () -> Unit, onCancel: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = ethosTintedSurface(EthosAccentOrange, darkAlpha = 0.12f), shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Cancelar sesion?", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text("Si sales ahora, esta sesion no se guardara.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EthosPrimaryButton("Seguir entrenando", onKeepTraining, Modifier.weight(1f))
                EthosSecondaryButton("Cancelar", onCancel, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FreeSessionRecorder(onBack: () -> Unit, onFinish: (Int) -> Unit) {
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            elapsedSeconds += 1
        }
    }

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
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(formatSeconds(elapsedSeconds), style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Cronómetro libre", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    EthosPrimaryButton(if (running) "Pausar" else "Iniciar", { running = !running }, Modifier.weight(1f), icon = Icons.Rounded.PlayArrow)
                    EthosSecondaryButton("Reiniciar", { elapsedSeconds = 0; running = false }, Modifier.weight(1f))
                }
            }
        }
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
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
        EthosPrimaryButton("Guardar sesión libre", { onFinish((elapsedSeconds / 60).coerceAtLeast(1)) }, icon = Icons.Rounded.Check)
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
private fun RoutineExerciseOverview(
    items: List<RoutineExercise>,
    exercises: List<SavedExercise>,
    currentIndex: Int,
    setIndex: Int,
    totalSets: Int,
) {
    EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Ejercicios",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Serie $setIndex/$totalSets",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(12.dp))
        items.forEachIndexed { index, item ->
            val exercise = exercises.firstOrNull { it.id == item.exerciseId }
            CompactSessionExerciseRow(
                title = exercise?.name ?: "Ejercicio",
                subtitle = buildString {
                    append("${item.effectiveSetPlans().size.coerceAtLeast(item.sets)} series")
                    append(" · descanso ${formatRest(item.restSeconds)}")
                    exercise?.mainMuscle?.takeIf { it.isNotBlank() }?.let { append(" · $it") }
                },
                illustration = exercise?.illustration.orEmpty(),
                state = when {
                    index < currentIndex -> SessionExerciseState.DONE
                    index == currentIndex -> SessionExerciseState.CURRENT
                    else -> SessionExerciseState.PENDING
                },
            )
            if (index < items.lastIndex) Spacer(Modifier.height(8.dp))
        }
    }
}

private enum class SessionExerciseState { DONE, CURRENT, PENDING }

@Composable
private fun CompactSessionExerciseRow(title: String, subtitle: String, illustration: String, state: SessionExerciseState) {
    val accent = when (state) {
        SessionExerciseState.DONE -> MaterialTheme.colorScheme.primary
        SessionExerciseState.CURRENT -> EthosAccentOrange
        SessionExerciseState.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (state == SessionExerciseState.CURRENT) ethosTintedSurface(accent, darkAlpha = 0.12f) else MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(ethosTintedSurface(accent, darkAlpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                if (hasEthosIllustration(illustration)) {
                    EthosIllustration(ethosIllustrationRes(illustration), size = 38.dp)
                } else {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Text(
                when (state) {
                    SessionExerciseState.DONE -> "Hecho"
                    SessionExerciseState.CURRENT -> "Ahora"
                    SessionExerciseState.PENDING -> "Luego"
                },
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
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
    plan: RoutineSetPlan,
    timerSeconds: Int,
    timerRunning: Boolean,
    repsInput: String,
    durationInput: String,
    weightInput: String,
    resistanceInput: String,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onRepsChange: (String) -> Unit,
    onDurationChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onResistanceChange: (String) -> Unit,
) {
    EthosCard {
        when (exercise.trackingMode) {
            TrackingMode.TIME -> {
                Text("Temporizador", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(formatSeconds(timerSeconds), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Objetivo: ${plan.durationSeconds}s · descanso ${plan.restSeconds}s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumberSessionField(durationInput, onDurationChange, "Tiempo usado", Modifier.weight(1f), KeyboardType.Number)
                    NumberSessionField(weightInput, onWeightChange, "Peso (kg)", Modifier.weight(1f), KeyboardType.Decimal)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EthosPrimaryButton(if (timerRunning) "Pausar" else "Iniciar", onTimerToggle, Modifier.weight(1f))
                    EthosSecondaryButton("Reiniciar", onTimerReset, Modifier.weight(1f))
                }
            }
            TrackingMode.WEIGHT_REPS -> {
                Text("Peso + repeticiones", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Descanso previsto: ${plan.restSeconds}s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                InputRow(repsInput, weightInput, onRepsChange, onWeightChange)
            }
            TrackingMode.RESISTANCE -> {
                Text("Resistencia", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Descanso previsto: ${plan.restSeconds}s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(resistanceInput, onResistanceChange, label = { Text("Banda / resistencia") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                NumberSessionField(repsInput, onRepsChange, "Repeticiones", Modifier.fillMaxWidth().padding(top = 8.dp), KeyboardType.Number)
            }
            TrackingMode.REPS -> {
                Text("Repeticiones", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Descanso previsto: ${plan.restSeconds}s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                InputRow(repsInput, weightInput, onRepsChange, onWeightChange)
            }
        }
    }
}

@Composable
private fun InputRow(repsInput: String, weightInput: String, onRepsChange: (String) -> Unit, onWeightChange: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NumberSessionField(repsInput, onRepsChange, "Reps", Modifier.weight(1f), KeyboardType.Number)
        NumberSessionField(weightInput, onWeightChange, "Peso (kg)", Modifier.weight(1f), KeyboardType.Decimal)
    }
}

@Composable
private fun NumberSessionField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier,
    keyboardType: KeyboardType,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            onValueChange(
                if (keyboardType == KeyboardType.Decimal) raw.filterDecimal().take(6) else raw.filter(Char::isDigit).take(4),
            )
        },
        label = { Text(label) },
        modifier = modifier,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    )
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

private fun formatRest(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return when {
        safe < 60 -> "${safe}s"
        safe % 60 == 0 -> "${safe / 60} min"
        else -> "${safe / 60}m ${safe % 60}s"
    }
}

private fun String.filterDecimal(): String {
    var dotSeen = false
    return buildString {
        this@filterDecimal.forEach { char ->
            when {
                char.isDigit() -> append(char)
                char == '.' && !dotSeen -> {
                    append(char)
                    dotSeen = true
                }
                char == ',' && !dotSeen -> {
                    append('.')
                    dotSeen = true
                }
            }
        }
    }
}

private fun trackingLabel(mode: TrackingMode): String = when (mode) {
    TrackingMode.REPS -> "Reps"
    TrackingMode.TIME -> "Tiempo"
    TrackingMode.WEIGHT_REPS -> "Peso"
    TrackingMode.RESISTANCE -> "Resistencia"
}

private fun elapsedMinutes(startedAtMillis: Long): Int =
    (((System.currentTimeMillis() - startedAtMillis) / 60_000L).toInt()).coerceAtLeast(1)
