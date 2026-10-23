package com.juan.lift.ui.screens.flows

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.juan.lift.ui.components.SharedMotionSource
import com.juan.lift.ui.components.sharedLiftElement
import com.juan.lift.ui.components.sharedLiftText
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import com.juan.lift.ui.components.LiftScreenOverlay
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.SavedExercise
import com.juan.lift.ui.components.LiftCard
import com.juan.lift.ui.components.LiftExerciseDetailScreen
import com.juan.lift.ui.components.ExerciseVisual
import com.juan.lift.ui.components.LiftFilterChip
import com.juan.lift.ui.components.LiftSearchBar
import com.juan.lift.ui.components.LiftSecondaryButton
import com.juan.lift.ui.components.RoutineHeaderContentTop
import com.juan.lift.ui.components.RoutineScreenHeader
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftTintedSurface
import androidx.compose.ui.window.Dialog

private const val BaseExercisePageSize = 40
private const val CustomExercisePageSize = 40

@Composable
fun ExerciseLibraryScreen(
    state: LiftAppState,
    model: ExerciseSearchViewModel,
    onBack: () -> Unit,
    onCreateExercise: () -> Unit,
    onDeleteExercise: (String) -> Unit,
    onOpenRoutine: (String) -> Unit,
) {
    val search by model.uiState.collectAsStateWithLifecycle()
    val query = search.query
    val filter = search.filter
    var openedExercise by remember { mutableStateOf<SavedExercise?>(null) }
    var renderedExercise by remember { mutableStateOf<SavedExercise?>(null) }
    var pendingDelete by remember { mutableStateOf<SavedExercise?>(null) }
    val listState = rememberLazyListState()
    val filters = listOf("Todos", "Fuerza", "Movilidad", "Core", "Piernas", "Espalda", "Sin equipo")
    val catalog = search.catalog
    val loadingCatalog = search.loading
    val visibleBaseExercises = search.base
    val visibleCustomExercises = search.custom
    val hasMoreBaseExercises = search.hasMoreBase
    val hasMoreCustomExercises = search.hasMoreCustom
    val browsingAll = query.isBlank() && filter == "Todos"
    val noResults = !loadingCatalog && visibleBaseExercises.isEmpty() && visibleCustomExercises.isEmpty()

    fun openExercise(exercise: SavedExercise) {
        renderedExercise = exercise
        openedExercise = exercise
    }

    if (openedExercise != null) {
        BackHandler { openedExercise = null }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SharedMotionSource(visible = openedExercise == null) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(
                start = 20.dp,
                top = RoutineHeaderContentTop,
                end = 20.dp,
                bottom = 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Encuentra un movimiento",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Busca por nombre, músculo o equipo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                LiftSearchBar(
                    value = query,
                    onValueChange = model::changeQuery,
                    placeholder = "Buscar por nombre, músculo o equipo",
                )
            }

            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filters, key = { it }) { label ->
                        LiftFilterChip(
                            label = label,
                            selected = filter == label,
                            onClick = { model.chooseFilter(label) },
                        )
                    }
                }
            }

            if (!browsingAll) {
                item {
                    ActiveSearchSummary(
                        query = query,
                        filter = filter,
                        onClear = {
                            model.clearSearch()
                        },
                    )
                }
            }

            if (browsingAll) {
                item {
                    if (state.customExercises.isEmpty()) {
                        PersonalLibraryEmptyCard(onCreateExercise = onCreateExercise)
                    } else {
                        CustomLibraryHeaderCard(count = state.customExercises.size, onCreateExercise = onCreateExercise)
                    }
                }
            }

            if (noResults) {
                item {
                    SearchEmptyCard(
                        query = query,
                        filter = filter,
                        onClear = {
                            model.clearSearch()
                        },
                    )
                }
            } else {
                if (visibleCustomExercises.isNotEmpty()) {
                    if (!browsingAll) {
                        item { SectionLabel("Tus ejercicios") }
                    }
                    items(visibleCustomExercises, key = { it.id }, contentType = { "custom-exercise" }) { exercise ->
                        CustomExerciseRow(
                            exercise = exercise,
                            onClick = { openExercise(exercise) },
                            onDelete = { pendingDelete = exercise },
                        )
                    }
                    if (hasMoreCustomExercises) {
                        item {
                            LiftSecondaryButton(
                                text = "Mostrar más ejercicios propios",
                                onClick = { model.showMoreCustom() },
                            )
                        }
                    }
                } else if (loadingCatalog && browsingAll && state.customExercises.isNotEmpty()) {
                    item {
                        LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Text(
                                text = "Preparando biblioteca personal...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                if (visibleBaseExercises.isNotEmpty() || loadingCatalog) {
                    item {
                        SectionLabel(catalog?.let { "Catálogo base · ${it.baseCount} ejercicios" } ?: "Catálogo base")
                    }
                }

                if (loadingCatalog && visibleBaseExercises.isEmpty()) {
                    item {
                        LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Text(
                                text = "Preparando catálogo...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    items(visibleBaseExercises, key = { it.id }, contentType = { "base-exercise" }) { exercise ->
                        BaseExerciseRow(
                            exercise = exercise,
                            onClick = { openExercise(exercise) },
                        )
                    }
                    if (hasMoreBaseExercises) {
                        item {
                            LiftSecondaryButton(
                                text = "Mostrar más del catálogo",
                                onClick = { model.showMoreBase() },
                            )
                        }
                    }
                }
            }
        }
        }
        RoutineScreenHeader(
            title = "Biblioteca de ejercicios",
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter),
        )
        LiftScreenOverlay(
            visible = openedExercise != null,
            modifier = Modifier.fillMaxSize(),
        ) {
            renderedExercise?.let { exercise ->
                LiftExerciseDetailScreen(
                    exercise = exercise,
                    onBack = { openedExercise = null },
                    state = state,
                    onOpenRoutine = onOpenRoutine,
                )
            }
        }
    }

    pendingDelete?.let { exercise ->
        DeleteExerciseDialog(
            exerciseName = exercise.name,
            onCancel = { pendingDelete = null },
            onConfirm = {
                pendingDelete = null
                onDeleteExercise(exercise.id)
            },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun PersonalLibraryEmptyCard(onCreateExercise: () -> Unit) {
    LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Tus ejercicios",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Todavía no creaste movimientos propios. Puedes guardar uno con su equipo, registro e indicaciones.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LiftSecondaryButton(
                text = "Crear mi primer ejercicio",
                onClick = onCreateExercise,
            )
        }
    }
}

@Composable
private fun CustomLibraryHeaderCard(count: Int, onCreateExercise: () -> Unit) {
    LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Tu biblioteca",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = if (count == 1) "1 ejercicio personalizado" else "$count ejercicios personalizados",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AddCircleButton(onClick = onCreateExercise)
        }
    }
}

@Composable
private fun ActiveSearchSummary(
    query: String,
    filter: String,
    onClear: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = query.trim().takeIf(String::isNotBlank)?.let { "Resultados para “$it”" } ?: "Resultados filtrados",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (filter != "Todos") {
                    Text(
                        text = "Filtro: $filter",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = "Limpiar",
                modifier = Modifier.noRippleClickable(onClick = onClear),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SearchEmptyCard(
    query: String,
    filter: String,
    onClear: () -> Unit,
) {
    LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "No encontramos ejercicios",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = when {
                    query.isNotBlank() && filter != "Todos" -> "Prueba con otro nombre o quita el filtro $filter."
                    query.isNotBlank() -> "Prueba con el nombre, un músculo o el equipo usando menos palabras."
                    else -> "No hay ejercicios disponibles para el filtro $filter."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LiftSecondaryButton(text = "Limpiar búsqueda", onClick = onClear)
        }
    }
}

@Composable
private fun DeleteExerciseDialog(
    exerciseName: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onCancel) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "¿Eliminar este ejercicio?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "“$exerciseName” dejará de estar en tu biblioteca y se quitará de las rutinas que lo usen. Si una rutina queda vacía, se pausará. Esta acción no se puede deshacer.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LiftSecondaryButton(text = "Conservar ejercicio", onClick = onCancel)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .noRippleClickable(onClick = onConfirm),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Eliminar definitivamente",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BaseExerciseRow(exercise: SavedExercise, onClick: () -> Unit) {
    ExerciseLibraryRow(exercise = exercise, onClick = onClick)
}

@Composable
private fun CustomExerciseRow(
    exercise: SavedExercise,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    ExerciseLibraryRow(
        exercise = exercise,
        onClick = onClick,
        trailing = { DeleteCircleButton(exerciseName = exercise.name, onClick = onDelete) },
    )
}

@Composable
private fun ExerciseLibraryRow(
    exercise: SavedExercise,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    LiftCard(
        modifier = Modifier.noRippleClickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.sharedLiftElement("exercise:${exercise.id}:visual")) { ExerciseLibraryThumb(exercise = exercise) }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(
                    text = exercise.name,
                    modifier = Modifier.sharedLiftText("exercise:${exercise.id}:name"),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${exercise.mainMuscle} · ${exercise.equipment}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (trailing != null) {
                trailing()
            } else {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Ver detalle",
                    tint = LiftAccentViolet,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun ExerciseLibraryThumb(exercise: SavedExercise) {
    ExerciseVisual(exercise = exercise, size = 46.dp)
}

@Composable
private fun AddCircleButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(42.dp).noRippleClickable(onClick = onClick),
        shape = CircleShape,
        color = liftTintedSurface(LiftAccentGreen, darkAlpha = 0.12f),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Añadir ejercicio",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun DeleteCircleButton(exerciseName: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(42.dp).noRippleClickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Eliminar $exerciseName",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
