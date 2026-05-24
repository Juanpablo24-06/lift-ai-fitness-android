package com.juan.lift.ui.screens.flows

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juan.lift.R
import com.juan.lift.data.ExerciseCatalogSnapshot
import com.juan.lift.data.LiftAppState
import com.juan.lift.data.SavedExercise
import com.juan.lift.data.exerciseCatalogSnapshot
import com.juan.lift.ui.components.LiftCard
import com.juan.lift.ui.components.LiftExerciseDetailScreen
import com.juan.lift.ui.components.LiftFilterChip
import com.juan.lift.ui.components.LiftIllustration
import com.juan.lift.ui.components.LiftPrimaryButton
import com.juan.lift.ui.components.LiftSearchBar
import com.juan.lift.ui.components.LiftSecondaryButton
import com.juan.lift.ui.components.liftIllustrationRes
import com.juan.lift.ui.components.liftIllustrationThumbRes
import com.juan.lift.ui.components.hasLiftIllustration
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftTintedSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private data class SpotlightExercise(
    val title: String,
    val subtitle: String,
    val illustration: String,
    val type: String,
    val equipment: String,
)

private val spotlightExercises = listOf(
    SpotlightExercise(
        title = "Sentadilla Goblet",
        subtitle = "Fuerza · Piernas",
        illustration = "lift_exercise_goblet_squat",
        type = "Fuerza",
        equipment = "Mancuernas",
    ),
    SpotlightExercise(
        title = "Flexiones",
        subtitle = "Fuerza · Pecho",
        illustration = "lift_exercise_push_up",
        type = "Fuerza",
        equipment = "Sin equipo",
    ),
    SpotlightExercise(
        title = "Remo con Mancuernas",
        subtitle = "Fuerza · Espalda",
        illustration = "lift_exercise_dumbbell_row",
        type = "Fuerza",
        equipment = "Mancuernas",
    ),
    SpotlightExercise(
        title = "Plancha",
        subtitle = "Core · Core",
        illustration = "lift_exercise_plank",
        type = "Core",
        equipment = "Sin equipo",
    ),
    SpotlightExercise(
        title = "Movilidad de hombros",
        subtitle = "Movilidad · Hombros",
        illustration = "lift_exercise_wall_slide",
        type = "Movilidad",
        equipment = "Sin equipo",
    ),
)

private const val BaseExercisePageSize = 40
private const val CustomExercisePageSize = 40

@Composable
fun ExerciseLibraryScreen(
    state: LiftAppState,
    onBack: () -> Unit,
    onCreateExercise: () -> Unit,
    onDeleteExercise: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Todos") }
    var openedExercise by remember { mutableStateOf<SavedExercise?>(null) }
    var renderedExercise by remember { mutableStateOf<SavedExercise?>(null) }
    val listState = rememberLazyListState()
    val filters = listOf("Todos", "Fuerza", "Movilidad", "Core", "Piernas", "Espalda", "Sin equipo")
    var catalog by remember(state.customExercises) { mutableStateOf<ExerciseCatalogSnapshot?>(null) }
    var loadingCatalog by remember(state.customExercises) { mutableStateOf(true) }
    var visibleBaseExercises by remember(state.customExercises) { mutableStateOf(emptyList<SavedExercise>()) }
    var visibleCustomExercises by remember(state.customExercises) { mutableStateOf(emptyList<SavedExercise>()) }
    var baseExerciseLimit by remember(state.customExercises) { mutableStateOf(BaseExercisePageSize) }
    var hasMoreBaseExercises by remember(state.customExercises) { mutableStateOf(false) }
    var customExerciseLimit by remember(state.customExercises) { mutableStateOf(CustomExercisePageSize) }
    var hasMoreCustomExercises by remember(state.customExercises) { mutableStateOf(false) }

    LaunchedEffect(query, filter) {
        baseExerciseLimit = BaseExercisePageSize
        customExerciseLimit = CustomExercisePageSize
    }

    LaunchedEffect(state.customExercises) {
        loadingCatalog = true
        catalog = withContext(Dispatchers.Default) {
            exerciseCatalogSnapshot(state.customExercises)
        }
    }

    LaunchedEffect(catalog, query, filter, baseExerciseLimit, customExerciseLimit) {
        val currentCatalog = catalog ?: return@LaunchedEffect
        loadingCatalog = true
        if (query.isNotBlank()) delay(90)
        val results = withContext(Dispatchers.Default) {
            val base = currentCatalog.filterBaseExercises(query = query, filter = filter, limit = baseExerciseLimit + 1)
            val custom = currentCatalog.filterCustomExercises(query = query, filter = filter, limit = customExerciseLimit + 1)
            base to custom
        }
        val (base, custom) = results
        hasMoreBaseExercises = base.size > baseExerciseLimit
        visibleBaseExercises = base.take(baseExerciseLimit)
        hasMoreCustomExercises = custom.size > customExerciseLimit
        visibleCustomExercises = custom.take(customExerciseLimit)
        loadingCatalog = false
    }

    LaunchedEffect(catalog) {
        val currentCatalog = catalog ?: return@LaunchedEffect
        delay(350)
        withContext(Dispatchers.Default) {
            currentCatalog.prewarmSearchIndexes()
        }
    }

    fun openExercise(exercise: SavedExercise) {
        renderedExercise = exercise
        openedExercise = exercise
    }

    if (openedExercise != null) {
        BackHandler { openedExercise = null }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 20.dp, top = 44.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás")
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp),
                    ) {
                        Text(
                            text = "Biblioteca",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Explora ejercicios base y guarda tus propios movimientos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    LiftIllustration(
                        resId = R.drawable.lift_checklist_dumbbells,
                        size = 52.dp,
                    )
                }
            }

            item {
                LiftSearchBar(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Buscar ejercicio",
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
                            onClick = { filter = label },
                        )
                    }
                }
            }

            item {
                if (state.customExercises.isEmpty()) {
                    PersonalLibraryEmptyCard(onCreateExercise = onCreateExercise)
                } else {
                    CustomLibraryHeaderCard()
                }
            }

            if (state.customExercises.isNotEmpty()) {
                if (loadingCatalog && visibleCustomExercises.isEmpty()) {
                    item {
                        LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Text(
                                text = "Preparando biblioteca personal...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else if (visibleCustomExercises.isEmpty()) {
                    item {
                        LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Text(
                                text = "No hay ejercicios personalizados que coincidan con este filtro.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    items(visibleCustomExercises, key = { it.id }, contentType = { "custom-exercise" }) { exercise ->
                        CustomExerciseRow(
                            exercise = exercise,
                            onClick = { openExercise(exercise) },
                            onDelete = { onDeleteExercise(exercise.id) },
                        )
                    }
                    if (hasMoreCustomExercises) {
                        item {
                            LiftSecondaryButton(
                                text = "Mostrar más",
                                onClick = { customExerciseLimit += CustomExercisePageSize },
                            )
                        }
                    }
                }
            }

            item {
                SectionLabel(catalog?.let { "Catálogo base · ${it.baseCount} ejercicios" } ?: "Catálogo base")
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
            } else if (visibleBaseExercises.isEmpty()) {
                item {
                    LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Text(
                            text = "No hay ejercicios que coincidan con este filtro.",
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
                            text = "Mostrar más",
                            onClick = { baseExerciseLimit += BaseExercisePageSize },
                        )
                    }
                }
            }

            item {
                LiftPrimaryButton(
                    text = "Crear ejercicio",
                    onClick = onCreateExercise,
                    icon = Icons.Rounded.Add,
                )
            }
        }
        AnimatedVisibility(
            visible = openedExercise != null,
            enter = fadeIn(animationSpec = tween(150)) +
                slideInVertically(animationSpec = tween(190), initialOffsetY = { it / 10 }),
            exit = fadeOut(animationSpec = tween(120)) +
                slideOutVertically(animationSpec = tween(170), targetOffsetY = { it / 10 }),
        ) {
            renderedExercise?.let { exercise ->
                LiftExerciseDetailScreen(exercise = exercise, onBack = { openedExercise = null })
            }
        }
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                LiftIllustration(
                    resId = R.drawable.lift_checklist,
                    size = 84.dp,
                    modifier = Modifier.padding(8.dp),
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp),
            ) {
                Text(
                    text = "Tu biblioteca está vacía",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Crea tu primer ejercicio personalizado para guardarlo aquí.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AddCircleButton(onClick = onCreateExercise)
        }
    }
}

@Composable
private fun CustomLibraryHeaderCard() {
    LiftCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Text(
            text = "Tu biblioteca",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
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
    ExerciseLibraryRow(exercise = exercise, onClick = onClick, trailing = { DeleteCircleButton(onClick = onDelete) })
}

@Composable
private fun ExerciseLibraryRow(
    exercise: SavedExercise,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    LiftCard(modifier = Modifier.noRippleClickable(onClick = onClick), color = MaterialTheme.colorScheme.surface) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ExerciseLibraryThumb(exercise = exercise)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${exercise.type} · ${exercise.mainMuscle} · ${exercise.equipment}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = exercise.description.ifBlank { "Toca para abrir su ficha completa." },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (trailing != null) {
                trailing()
            } else {
                Text(
                    text = "Abrir",
                    style = MaterialTheme.typography.labelMedium,
                    color = LiftAccentViolet,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun ExerciseLibraryThumb(exercise: SavedExercise) {
    if (hasLiftIllustration(exercise.illustration)) {
        Surface(
            modifier = Modifier.size(46.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                LiftIllustration(liftIllustrationThumbRes(exercise.illustration), size = 42.dp)
            }
        }
    } else {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(liftTintedSurface(LiftAccentViolet, darkAlpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = LiftAccentViolet, modifier = Modifier.size(22.dp))
        }
    }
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
private fun DeleteCircleButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(42.dp).noRippleClickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Eliminar ejercicio",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
