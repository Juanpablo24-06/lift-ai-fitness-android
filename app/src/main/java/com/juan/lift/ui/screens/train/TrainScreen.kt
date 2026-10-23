package com.juan.lift.ui.screens.train

import com.juan.lift.ui.components.SharedMotionSource
import com.juan.lift.ui.components.sharedLiftElement
import com.juan.lift.ui.components.sharedLiftText
import androidx.activity.compose.BackHandler
import com.juan.lift.ui.components.LiftScreenOverlay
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.juan.lift.R
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.actualCompletedExerciseCount
import com.juan.lift.data.actualMinutes
import com.juan.lift.data.countLabel
import com.juan.lift.ui.components.LiftCard
import com.juan.lift.ui.components.LiftFilterChip
import com.juan.lift.ui.components.LiftExerciseDetailScreen
import com.juan.lift.ui.components.ExerciseVisual
import com.juan.lift.ui.components.LiftIllustration
import com.juan.lift.ui.components.LiftSearchBar
import com.juan.lift.ui.components.LiftSecondaryButton
import com.juan.lift.ui.components.LiftSettingsRow
import com.juan.lift.ui.components.SectionTitle
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.screens.routines.routinesSectionItems
import com.juan.lift.ui.MainOverviewViewModel
import com.juan.lift.ui.screens.flows.ExerciseSearchViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.juan.lift.ui.theme.BottomNavClearance
import com.juan.lift.ui.theme.liftBlueSurface
import com.juan.lift.ui.theme.liftTintedSurface
import kotlinx.coroutines.delay

private val trainSearchFilters = listOf("Todos", "Fuerza", "Movilidad", "Core", "Piernas", "Espalda", "Sin equipo")

@Composable
fun TrainScreen(
    state: LiftAppState,
    overviewModel: MainOverviewViewModel,
    searchModel: ExerciseSearchViewModel,
    onCreateRoutine: () -> Unit,
    onCreateExercise: () -> Unit,
    onStartRoutine: (String) -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    onOpenSessionHistory: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onToggleRoutine: (String, Boolean) -> Unit,
    activeSessionVisible: Boolean = false,
    activeSessionRoutineId: String? = null,
    onSearchModeChange: (Boolean) -> Unit = {},
    onFullScreenModeChange: (Boolean) -> Unit = {},
    contentBottomPadding: androidx.compose.ui.unit.Dp = BottomNavClearance,
) {
    val overview by overviewModel.uiState.collectAsStateWithLifecycle()
    val search by searchModel.uiState.collectAsStateWithLifecycle()
    val query = search.query
    val filter = search.filter
    var exerciseSearchOpen by remember { mutableStateOf(false) }
    var openedExercise by remember { mutableStateOf<SavedExercise?>(null) }
    var renderedExercise by remember { mutableStateOf<SavedExercise?>(null) }
    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val searchFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val exerciseCatalog = search.catalog
    val visibleExercises = search.results
    val searchLoading = search.loading
    val routineSectionState = overview.routines

    val detailOpen = openedExercise != null


    LaunchedEffect(openedExercise) {
        openedExercise?.let { renderedExercise = it }
    }

    LaunchedEffect(detailOpen, exerciseSearchOpen) {
        onFullScreenModeChange(detailOpen || exerciseSearchOpen)
    }

    if (detailOpen) {
        BackHandler { openedExercise = null }
    } else if (exerciseSearchOpen) {
        BackHandler {
            exerciseSearchOpen = false
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
        }
    }

    LaunchedEffect(exerciseSearchOpen) {
        onSearchModeChange(exerciseSearchOpen)
        if (exerciseSearchOpen) {
            delay(120)
            runCatching { searchFocusRequester.requestFocus() }
            keyboardController?.show()
        }
    }

    LaunchedEffect(exerciseSearchOpen) { searchModel.setEnabled(exerciseSearchOpen) }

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
            contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = contentBottomPadding),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column {
                    Text("Entrenar", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                }
            }
            item {
                ExerciseSearchBox(
                    totalCount = exerciseCatalog?.totalCount,
                    onOpen = {
                        exerciseSearchOpen = true
                    },
                )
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
                activeSessionRoutineId = activeSessionRoutineId,
                showSectionTitle = false,
                showCreateActions = false,
                showReadySummary = false,
            )
            item {
                LastSessionsCard(sessions = overview.recentSessions, onOpenHistory = onOpenSessionHistory)
            }
        }
        LiftScreenOverlay(
            visible = exerciseSearchOpen,
            modifier = Modifier.fillMaxSize().zIndex(2f),
        ) {
            SharedMotionSource(visible = !detailOpen) {
            ExerciseSearchOverlay(
                query = query,
                onQueryChange = searchModel::changeQuery,
                filter = filter,
                onFilterChange = searchModel::chooseFilter,
                exercises = visibleExercises,
                totalCount = exerciseCatalog?.totalCount,
                loading = searchLoading || exerciseCatalog == null,
                focusRequester = searchFocusRequester,
                listState = searchListState,
                onClose = {
                    exerciseSearchOpen = false
                    focusManager.clearFocus(force = true)
                    keyboardController?.hide()
                },
                onOpenExercise = {
                    focusManager.clearFocus(force = true)
                    keyboardController?.hide()
                    renderedExercise = it
                    openedExercise = it
                },
                onOpenLibrary = {
                    exerciseSearchOpen = false
                    focusManager.clearFocus(force = true)
                    keyboardController?.hide()
                    onOpenExerciseLibrary()
                },
                onResetSearch = {
                    searchModel.clearSearch()
                },
            )
        }
        }
        LiftScreenOverlay(
            visible = detailOpen,
            modifier = Modifier.fillMaxSize().zIndex(3f),
        ) {
            renderedExercise?.let { exercise ->
                LiftExerciseDetailScreen(
                    exercise = exercise,
                    onBack = { openedExercise = null },
                    bottomPadding = 24.dp,
                    state = state,
                    onOpenRoutine = { routineId ->
                        openedExercise = null
                        onOpenRoutine(routineId)
                    },
                )
            }
        }
    }
}

@Composable
private fun ExerciseSearchBox(
    totalCount: Int?,
    onOpen: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(60.dp).noRippleClickable(onClick = onOpen),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 0.dp,
    ) {
        Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text("Buscar ejercicios", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(
                    totalCount?.let { "$it ejercicios disponibles" } ?: "Por nombre, músculo o equipo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text("Abrir", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ExerciseSearchOverlay(
    query: String,
    onQueryChange: (String) -> Unit,
    filter: String,
    onFilterChange: (String) -> Unit,
    exercises: List<SavedExercise>,
    totalCount: Int?,
    loading: Boolean,
    focusRequester: FocusRequester,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onClose: () -> Unit,
    onOpenExercise: (SavedExercise) -> Unit,
    onOpenLibrary: () -> Unit,
    onResetSearch: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, top = 16.dp, end = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Buscar ejercicios", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("Encuentra el movimiento y abre su detalle.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onClose, modifier = Modifier.size(52.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(27.dp))
                }
            }
            LiftSearchBar(
                value = query,
                onValueChange = onQueryChange,
                placeholder = "Nombre, músculo o equipo",
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                items(trainSearchFilters, key = { it }) { option ->
                    LiftFilterChip(label = option, selected = filter == option, onClick = { onFilterChange(option) })
                }
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().imePadding(),
            contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Resultados", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text(
                            totalCount?.let { "Catálogo · $it ejercicios" } ?: "Preparando catálogo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    LiftSecondaryButton("Ver todo", onOpenLibrary)
                }
            }
            when {
                loading -> item {
                    SearchStateCard(
                        title = "Preparando ejercicios",
                        description = "Cargamos el catálogo al abrir la búsqueda para mantener Entrenar liviano.",
                    )
                }
                exercises.isEmpty() -> item {
                    SearchStateCard(
                        title = "No hay coincidencias",
                        description = "Probá con otro nombre, músculo o equipo.",
                        action = if (query.isNotBlank() || filter != trainSearchFilters.first()) onResetSearch else null,
                    )
                }
                else -> items(exercises, key = { it.id }, contentType = { "exercise-search-row" }) { exercise ->
                    ExerciseInfoRow(exercise = exercise, onClick = { onOpenExercise(exercise) })
                }
            }
        }
    }
}

@Composable
private fun SearchStateCard(
    title: String,
    description: String,
    action: (() -> Unit)? = null,
) {
    LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = liftTintedSurface(MaterialTheme.colorScheme.primary, darkAlpha = 0.14f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (action != null) {
                LiftSecondaryButton("Limpiar", action)
            }
        }
    }
}

@Composable
private fun ExerciseInfoRow(exercise: SavedExercise, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.sharedLiftElement("exercise:${exercise.id}:visual")) { ExerciseThumb(exercise = exercise, size = 48) }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    exercise.name,
                    modifier = Modifier.sharedLiftText("exercise:${exercise.id}:name"),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
                Text(
                    "${exercise.mainMuscle} · ${exercise.equipment}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = "Ver detalle",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun ExerciseThumb(exercise: SavedExercise, size: Int) {
    ExerciseVisual(exercise = exercise, size = size.dp)
}

@Composable
private fun LastSessionsCard(sessions: List<com.juan.lift.data.WorkoutSession>, onOpenHistory: () -> Unit) {
    if (sessions.isEmpty()) {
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
        SectionTitle("Últimas sesiones")
        Spacer(Modifier.height(10.dp))
        LiftCard(color = MaterialTheme.colorScheme.surface) {
            sessions.forEach { session ->
                LiftSettingsRow(
                    icon = Icons.Rounded.Timer,
                    title = session.date,
                    value = "${session.actualMinutes()} min · ${countLabel(session.actualCompletedExerciseCount(), "ejercicio", "ejercicios")}",
                    onClick = onOpenHistory,
                )
            }
        }
    }
}
