package com.juan.lift.ui.screens.train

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
import androidx.compose.runtime.derivedStateOf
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
import com.juan.lift.R
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.LiftRepository
import com.juan.lift.data.LiftStateCodec
import com.juan.lift.data.ExerciseCatalogSnapshot
import com.juan.lift.data.RoutineExercise
import com.juan.lift.data.RoutineSetPlan
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.TrackingMode
import com.juan.lift.data.WorkoutExerciseLog
import com.juan.lift.data.WorkoutSetLog
import com.juan.lift.data.WorkoutSession
import com.juan.lift.data.buildWorkoutSessionFromLogs
import com.juan.lift.data.completedLoggedSetCount
import com.juan.lift.data.effectiveSetPlans
import com.juan.lift.data.exerciseCatalogSnapshot
import com.juan.lift.data.totalPlannedSetCount
import com.juan.lift.training.TrainingSessionNotificationService
import com.juan.lift.ui.components.LiftCard
import com.juan.lift.ui.components.LiftFilterChip
import com.juan.lift.ui.components.LiftExerciseDetailScreen
import com.juan.lift.ui.components.LiftIllustration
import com.juan.lift.ui.components.LiftPrimaryButton
import com.juan.lift.ui.components.LiftSearchBar
import com.juan.lift.ui.components.LiftSecondaryButton
import com.juan.lift.ui.components.LiftSettingsRow
import com.juan.lift.ui.components.SectionTitle
import com.juan.lift.ui.components.liftIllustrationRes
import com.juan.lift.ui.components.liftIllustrationThumbRes
import com.juan.lift.ui.components.hasLiftIllustration
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.screens.routines.routinesSectionItems
import com.juan.lift.ui.screens.routines.rememberRoutineSectionState
import com.juan.lift.ui.theme.BottomNavClearance
import com.juan.lift.ui.theme.LiftAccentOrange
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftBlueSurface
import com.juan.lift.ui.theme.liftTintedSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun TrainScreen(
    state: LiftAppState,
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
    var exerciseCatalog by remember(state.customExercises) { mutableStateOf<ExerciseCatalogSnapshot?>(null) }
    var visibleExercises by remember(state.customExercises) { mutableStateOf(emptyList<SavedExercise>()) }
    var searchLoading by remember(state.customExercises) { mutableStateOf(false) }
    val routineSectionState = rememberRoutineSectionState(state)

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

    LaunchedEffect(exerciseSearchOpen, state.customExercises) {
        if (!exerciseSearchOpen) {
            searchLoading = false
            return@LaunchedEffect
        }
        if (exerciseCatalog != null) return@LaunchedEffect
        searchLoading = true
        exerciseCatalog = withContext(Dispatchers.Default) {
            exerciseCatalogSnapshot(state.customExercises)
        }
    }

    LaunchedEffect(exerciseSearchOpen, exerciseCatalog, query, filter) {
        if (!exerciseSearchOpen) return@LaunchedEffect
        val catalog = exerciseCatalog ?: return@LaunchedEffect
        searchLoading = true
        if (query.isNotBlank()) delay(90)
        visibleExercises = withContext(Dispatchers.Default) {
            catalog.filterExercises(query = query, filter = filter, limit = 12)
        }
        searchLoading = false
    }

    LaunchedEffect(exerciseSearchOpen, exerciseCatalog) {
        if (!exerciseSearchOpen) return@LaunchedEffect
        val catalog = exerciseCatalog ?: return@LaunchedEffect
        delay(350)
        withContext(Dispatchers.Default) {
            catalog.prewarmSearchIndexes()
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
                    totalCount = exerciseCatalog?.totalCount,
                    focusRequester = searchFocusRequester,
                    onOpen = { exerciseSearchOpen = true },
                    onClose = {
                        exerciseSearchOpen = false
                        query = ""
                        filter = "Todos"
                        visibleExercises = emptyList()
                        searchLoading = false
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
                            items(filters, key = { it }) { option ->
                                LiftFilterChip(label = option, selected = filter == option, onClick = { filter = option })
                            }
                        }
                        ExerciseSearchResults(
                            exercises = visibleExercises,
                            totalCount = exerciseCatalog?.totalCount,
                            loading = searchLoading || exerciseCatalog == null,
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
                sectionState = routineSectionState,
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
                LiftExerciseDetailScreen(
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
    totalCount: Int?,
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
                LiftSearchBar(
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
                    Modifier.size(40.dp).clip(CircleShape).background(liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Buscar ejercicios", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(
                        totalCount?.let { "$it ejercicios disponibles" } ?: "Busca sin cargar el catálogo al entrar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text("Abrir", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ExerciseSearchResults(
    exercises: List<SavedExercise>,
    totalCount: Int?,
    loading: Boolean,
    onOpenExercise: (SavedExercise) -> Unit,
    onOpenLibrary: () -> Unit,
) {
    LiftCard(modifier = Modifier.animateContentSize(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Ejercicios", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(
                    totalCount?.let { "$it movimientos disponibles" } ?: "Preparando catálogo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LiftSecondaryButton("Ver todo", onOpenLibrary)
        }
        Spacer(Modifier.height(10.dp))
        if (loading) {
            Text("Preparando ejercicios...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else if (exercises.isEmpty()) {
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
    if (hasLiftIllustration(exercise.illustration)) {
        Surface(
            modifier = Modifier.size(size.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                LiftIllustration(liftIllustrationThumbRes(exercise.illustration), size = (size - 4).dp)
            }
        }
    } else {
        Box(Modifier.size(size.dp).clip(CircleShape).background(liftTintedSurface(LiftAccentViolet, darkAlpha = 0.12f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = LiftAccentViolet, modifier = Modifier.size((size / 2).dp))
        }
    }
}

@Composable
private fun LastSessionsCard(state: LiftAppState) {
    if (state.sessions.isEmpty()) {
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = liftBlueSurface(), shadowElevation = 0.dp) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Última sesión", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    Text("Sin sesiones todavía", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Cuando completes tu primer entrenamiento, aquí verás tu resumen.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                LiftIllustration(R.drawable.lift_checklist, size = 92.dp)
            }
        }
    } else {
        val recentSessions = remember(state.sessions) { state.sessions.takeLast(3).reversed() }
        SectionTitle("Últimas sesiones")
        Spacer(Modifier.height(10.dp))
        LiftCard(color = MaterialTheme.colorScheme.surface) {
            recentSessions.forEach { session ->
                LiftSettingsRow(
                    icon = Icons.Rounded.Timer,
                    title = session.date,
                    value = "${session.minutes} min · ${session.completedExercises} ejercicios",
                )
            }
        }
    }
}

@Composable
fun ActiveSessionScreen(state: LiftAppState, onBack: () -> Unit, onFinish: (WorkoutSession) -> Unit) {
    KeepScreenOn()
    val context = LocalContext.current
    val routine = state.activeRoutine
    val items = routine?.exercises.orEmpty()
    var exerciseCatalog by remember(routine?.id, state.customExercises) { mutableStateOf<ExerciseCatalogSnapshot?>(null) }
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
    val exercise = item?.let { configured -> exerciseCatalog?.find(configured.exerciseId) }
    val plans = remember(item) { item?.effectiveSetPlans().orEmpty() }
    val plan = plans.getOrNull(setIndex - 1)
    val totalSetCount = remember(items) { totalPlannedSetCount(items) }
    val completedSetCount by remember {
        derivedStateOf { completedLoggedSetCount(completedLogs) }
    }
    val completedExerciseCount by remember {
        derivedStateOf { completedLogs.asSequence().map { it.exerciseId }.toSet().size }
    }
    val overviewRows = remember(items, exerciseCatalog) {
        val catalog = exerciseCatalog
        items.mapIndexed { index, routineExercise ->
            val savedExercise = catalog?.find(routineExercise.exerciseId)
            val setCount = routineExercise.effectiveSetPlans().size.coerceAtLeast(routineExercise.sets)
            SessionExerciseOverviewRow(
                index = index,
                title = savedExercise?.name ?: "Ejercicio",
                subtitle = buildString {
                    append("$setCount series")
                    append(" · descanso ${formatRest(routineExercise.restSeconds)}")
                    savedExercise?.mainMuscle?.takeIf { it.isNotBlank() }?.let { append(" · $it") }
                },
                illustration = savedExercise?.illustration.orEmpty(),
            )
        }
    }
    val sessionProgress by remember(totalSetCount) {
        derivedStateOf {
            if (totalSetCount == 0) 0f else completedSetCount.toFloat().div(totalSetCount).coerceIn(0f, 1f)
        }
    }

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

    LaunchedEffect(routine?.id, state.customExercises) {
        if (routine == null || items.isEmpty()) return@LaunchedEffect
        exerciseCatalog = withContext(Dispatchers.Default) {
            exerciseCatalogSnapshot(state.customExercises)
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
                    completedSets = completedSetCount,
                    totalSets = totalSetCount,
                    progress = sessionProgress,
                )
            }
        }
        if (routine == null || item == null) {
            item {
                FreeSessionRecorder(
                    onBack = onBack,
                    onFinish = { minutes ->
                        onFinish(
                            WorkoutSession(
                                id = LiftStateCodec.newId("session"),
                                routineId = "free",
                                date = LiftRepository.todayIso(),
                                minutes = minutes,
                                completedExercises = 0,
                            ),
                        )
                    },
                )
            }
        } else if (exerciseCatalog == null) {
            item {
                LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Text("Preparando sesión", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Cargando ejercicios sin bloquear el entrenamiento.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else if (exercise == null) {
            item {
                FreeSessionRecorder(
                    onBack = onBack,
                    onFinish = { minutes ->
                        onFinish(
                            WorkoutSession(
                                id = LiftStateCodec.newId("session"),
                                routineId = "free",
                                date = LiftRepository.todayIso(),
                                minutes = minutes,
                                completedExercises = 0,
                            ),
                        )
                    },
                )
            }
        } else if (finished) {
            item {
                LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    LiftIllustration(R.drawable.lift_checklist, size = 112.dp)
                    Text("Entrenamiento completado", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("${routine.name} · $completedExerciseCount ejercicios registrados", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(14.dp))
                    LiftPrimaryButton("Guardar sesión", onClick = {
                        TrainingSessionNotificationService.stop(context)
                        onFinish(buildWorkoutSessionFromLogs(routine.id, LiftRepository.todayIso(), elapsedMinutes(startedAt), completedLogs))
                    })
                }
            }
        } else {
            item {
                RoutineExerciseOverview(
                    rows = overviewRows,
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
private fun SessionProgressPanel(
    routineName: String,
    exerciseIndex: Int,
    totalExercises: Int,
    completedSets: Int,
    totalSets: Int,
    progress: Float,
) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.1f, lightAlpha = 0.08f), shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(routineName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Ejercicio ${exerciseIndex + 1} de $totalExercises · $completedSets/$totalSets series", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Box(Modifier.size(58.dp).clip(CircleShape).background(liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.18f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text("Descanso", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text("Respira y prepara la siguiente serie.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${restRemaining}s", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                LiftSecondaryButton("Saltar", onSkipRest)
            }
        }
    }
}

@Composable
private fun SessionActionPanel(onCompleteSet: () -> Unit, onSkipExercise: () -> Unit, onFinishWorkout: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LiftPrimaryButton("Completar serie", onCompleteSet, icon = Icons.Rounded.Check)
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
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = liftTintedSurface(LiftAccentOrange, darkAlpha = 0.12f), shadowElevation = 0.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Cancelar sesion?", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            Text("Si sales ahora, esta sesion no se guardara.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LiftPrimaryButton("Seguir entrenando", onKeepTraining, Modifier.weight(1f))
                LiftSecondaryButton("Cancelar", onCancel, Modifier.weight(1f))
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
            LiftSecondaryButton("Salir", onBack)
        }
        Text(
            "Registra lo que quieras, a tu ritmo.",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LiftIllustration(R.drawable.lift_train_start, size = 168.dp)
        Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(formatSeconds(elapsedSeconds), style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Cronómetro libre", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    LiftPrimaryButton(if (running) "Pausar" else "Iniciar", { running = !running }, Modifier.weight(1f), icon = Icons.Rounded.PlayArrow)
                    LiftSecondaryButton("Reiniciar", { elapsedSeconds = 0; running = false }, Modifier.weight(1f))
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
        LiftPrimaryButton("Guardar sesión libre", { onFinish((elapsedSeconds / 60).coerceAtLeast(1)) }, icon = Icons.Rounded.Check)
    }
}

private data class SessionExerciseOverviewRow(
    val index: Int,
    val title: String,
    val subtitle: String,
    val illustration: String,
)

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
    rows: List<SessionExerciseOverviewRow>,
    currentIndex: Int,
    setIndex: Int,
    totalSets: Int,
) {
    val visibleRows = remember(rows, currentIndex) {
        val start = (currentIndex - 2).coerceAtLeast(0)
        val endExclusive = (start + 7).coerceAtMost(rows.size)
        rows.subList(start, endExclusive)
    }
    val hiddenBefore = visibleRows.firstOrNull()?.index ?: 0
    val hiddenAfter = (rows.lastIndex - (visibleRows.lastOrNull()?.index ?: rows.lastIndex)).coerceAtLeast(0)

    LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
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
        if (hiddenBefore > 0) {
            Text(
                "$hiddenBefore anteriores",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        visibleRows.forEachIndexed { visibleIndex, row ->
            CompactSessionExerciseRow(
                title = row.title,
                subtitle = row.subtitle,
                illustration = row.illustration,
                state = when {
                    row.index < currentIndex -> SessionExerciseState.DONE
                    row.index == currentIndex -> SessionExerciseState.CURRENT
                    else -> SessionExerciseState.PENDING
                },
            )
            if (visibleIndex < visibleRows.lastIndex) Spacer(Modifier.height(8.dp))
        }
        if (hiddenAfter > 0) {
            Text(
                "$hiddenAfter siguientes",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

private enum class SessionExerciseState { DONE, CURRENT, PENDING }

@Composable
private fun CompactSessionExerciseRow(title: String, subtitle: String, illustration: String, state: SessionExerciseState) {
    val accent = when (state) {
        SessionExerciseState.DONE -> MaterialTheme.colorScheme.primary
        SessionExerciseState.CURRENT -> LiftAccentOrange
        SessionExerciseState.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (state == SessionExerciseState.CURRENT) liftTintedSurface(accent, darkAlpha = 0.12f) else MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(liftTintedSurface(accent, darkAlpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                if (hasLiftIllustration(illustration)) {
                    LiftIllustration(liftIllustrationThumbRes(illustration), size = 38.dp)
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
    LiftCard {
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
                    LiftPrimaryButton(if (timerRunning) "Pausar" else "Iniciar", onTimerToggle, Modifier.weight(1f))
                    LiftSecondaryButton("Reiniciar", onTimerReset, Modifier.weight(1f))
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
