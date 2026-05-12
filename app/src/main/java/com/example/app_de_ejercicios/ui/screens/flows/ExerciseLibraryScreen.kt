package com.example.app_de_ejercicios.ui.screens.flows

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
import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.BaseExercises
import com.example.app_de_ejercicios.data.EthosAppState
import com.example.app_de_ejercicios.data.SavedExercise
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosExerciseDetailScreen
import com.example.app_de_ejercicios.ui.components.EthosFilterChip
import com.example.app_de_ejercicios.ui.components.EthosIllustration
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton
import com.example.app_de_ejercicios.ui.components.EthosSearchBar
import com.example.app_de_ejercicios.ui.components.ethosIllustrationRes
import com.example.app_de_ejercicios.ui.components.hasEthosIllustration
import com.example.app_de_ejercicios.ui.components.noRippleClickable
import com.example.app_de_ejercicios.ui.theme.EthosAccentGreen
import com.example.app_de_ejercicios.ui.theme.EthosAccentViolet
import com.example.app_de_ejercicios.ui.theme.ethosTintedSurface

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
        illustration = "ethos_exercise_goblet_squat",
        type = "Fuerza",
        equipment = "Mancuernas",
    ),
    SpotlightExercise(
        title = "Flexiones",
        subtitle = "Fuerza · Pecho",
        illustration = "ethos_exercise_push_up",
        type = "Fuerza",
        equipment = "Sin equipo",
    ),
    SpotlightExercise(
        title = "Remo con Mancuernas",
        subtitle = "Fuerza · Espalda",
        illustration = "ethos_exercise_dumbbell_row",
        type = "Fuerza",
        equipment = "Mancuernas",
    ),
    SpotlightExercise(
        title = "Plancha",
        subtitle = "Core · Core",
        illustration = "ethos_exercise_plank",
        type = "Core",
        equipment = "Sin equipo",
    ),
    SpotlightExercise(
        title = "Movilidad de hombros",
        subtitle = "Movilidad · Hombros",
        illustration = "ethos_exercise_wall_slide",
        type = "Movilidad",
        equipment = "Sin equipo",
    ),
)

@Composable
fun ExerciseLibraryScreen(
    state: EthosAppState,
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
    val visibleBaseExercises = BaseExercises.all.filter { exercise ->
        val matchesQuery = query.isBlank() ||
            exercise.name.contains(query, ignoreCase = true) ||
            exercise.type.contains(query, ignoreCase = true) ||
            exercise.mainMuscle.contains(query, ignoreCase = true) ||
            exercise.secondaryMuscles.contains(query, ignoreCase = true) ||
            exercise.equipment.contains(query, ignoreCase = true) ||
            exercise.description.contains(query, ignoreCase = true)
        val matchesFilter = when (filter) {
            "Todos" -> true
            "Sin equipo" -> exercise.equipment == "Sin equipo"
            else -> exercise.type == filter || exercise.mainMuscle == filter
        }
        matchesQuery && matchesFilter
    }.take(80)
    val visibleCustomExercises = state.customExercises.filter { exercise ->
        val matchesQuery = query.isBlank() ||
            exercise.name.contains(query, ignoreCase = true) ||
            exercise.type.contains(query, ignoreCase = true) ||
            exercise.mainMuscle.contains(query, ignoreCase = true) ||
            exercise.equipment.contains(query, ignoreCase = true)
        val matchesFilter = when (filter) {
            "Todos" -> true
            "Sin equipo" -> exercise.equipment == "Sin equipo"
            else -> exercise.type == filter
        }
        matchesQuery && matchesFilter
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
                    EthosIllustration(
                        resId = R.drawable.ethos_checklist_dumbbells,
                        size = 52.dp,
                    )
                }
            }

            item {
                EthosSearchBar(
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
                    items(filters.size) { index ->
                        val label = filters[index]
                        EthosFilterChip(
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
                    CustomLibraryCard(
                        exercises = visibleCustomExercises,
                        onOpenExercise = ::openExercise,
                        onDeleteExercise = onDeleteExercise,
                    )
                }
            }

            item {
                SectionLabel("Catálogo base · ${BaseExercises.all.size} ejercicios")
            }

            if (visibleBaseExercises.isEmpty()) {
                item {
                    EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Text(
                            text = "No hay ejercicios que coincidan con este filtro.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(visibleBaseExercises.size) { index ->
                    val exercise = visibleBaseExercises[index]
                    BaseExerciseRow(
                        exercise = exercise,
                        onClick = { openExercise(exercise) },
                    )
                }
            }

            item {
                EthosPrimaryButton(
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
                EthosExerciseDetailScreen(exercise = exercise, onBack = { openedExercise = null })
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
    EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                EthosIllustration(
                    resId = R.drawable.ethos_checklist,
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
private fun CustomLibraryCard(
    exercises: List<SavedExercise>,
    onOpenExercise: (SavedExercise) -> Unit,
    onDeleteExercise: (String) -> Unit,
) {
    EthosCard(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Tu biblioteca",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            if (exercises.isEmpty()) {
                Text(
                    text = "No hay ejercicios personalizados que coincidan con este filtro.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                exercises.forEach { exercise ->
                    CustomExerciseRow(
                        exercise = exercise,
                        onClick = { onOpenExercise(exercise) },
                        onDelete = { onDeleteExercise(exercise.id) },
                    )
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
    ExerciseLibraryRow(exercise = exercise, onClick = onClick, trailing = { DeleteCircleButton(onClick = onDelete) })
}

@Composable
private fun ExerciseLibraryRow(
    exercise: SavedExercise,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    EthosCard(modifier = Modifier.noRippleClickable(onClick = onClick), color = MaterialTheme.colorScheme.surface) {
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
                    color = EthosAccentViolet,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun ExerciseLibraryThumb(exercise: SavedExercise) {
    if (hasEthosIllustration(exercise.illustration)) {
        Surface(
            modifier = Modifier.size(46.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                EthosIllustration(ethosIllustrationRes(exercise.illustration), size = 42.dp)
            }
        }
    } else {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(ethosTintedSurface(EthosAccentViolet, darkAlpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = EthosAccentViolet, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun AddCircleButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(42.dp).noRippleClickable(onClick = onClick),
        shape = CircleShape,
        color = ethosTintedSurface(EthosAccentGreen, darkAlpha = 0.12f),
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
