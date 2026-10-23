package com.juan.lift.ui.screens.flows

import com.juan.lift.ui.navigation.registerContextDock
import com.juan.lift.ui.navigation.DockAction
import com.juan.lift.ui.navigation.AppRoute
import java.text.Normalizer
import java.util.Locale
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.juan.lift.data.ExerciseEquipment
import com.juan.lift.data.TrackingMode
import com.juan.lift.ui.components.LiftPrimaryButton
import com.juan.lift.ui.components.RoutineHeaderContentTop
import com.juan.lift.ui.components.RoutineScreenHeader
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.LiftAccentGreen
import com.juan.lift.ui.theme.liftTintedSurface
import kotlinx.coroutines.delay

@Composable
fun ExerciseEquipmentSelectorScreen(
    model: CreateExerciseViewModel,
    onBack: () -> Unit,
) {
    val draft by model.uiState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val custom = draft.selectorText
    val error = draft.selectorError
    val filtered = remember(query) {
        ExerciseEquipmentOptions.filter { equipmentLabel(it).normalizedText().contains(query.normalizedText()) }
    }
    SelectorScaffold(
        title = "Equipamiento",
        subtitle = "Elige una opción explícita para que Lift sugiera un registro adecuado.",
        onBack = onBack,
    ) {
        item { SelectorSearch(query, { query = it }, "Buscar equipamiento") }
        if (filtered.isEmpty()) {
            item { EmptySelectorState("No encontramos ese equipamiento.") }
        }
        items(filtered, key = { it.name }) { option ->
            SelectionOptionRow(
                title = equipmentLabel(option),
                selected = draft.equipment == option,
                onClick = {
                    if (option == ExerciseEquipment.OTHER) {
                        model.chooseEquipment(option)
                    } else {
                        model.chooseEquipment(option)
                        onBack()
                    }
                },
            )
        }
        if (draft.equipment == ExerciseEquipment.OTHER) {
            item {
                CustomValueEditor(
                    value = custom,
                    placeholder = "Nombre del equipamiento",
                    error = error,
                    onValueChange = {
                        model.changeSelectorText(it)
                    },
                    onConfirm = {
                        model.confirmCustomValue()?.let { value ->
                            model.chooseEquipment(ExerciseEquipment.OTHER, value)
                            onBack()
                        }
                    },
                )
            }
        }
    }
}

@Composable
fun ExercisePrimaryMuscleSelectorScreen(
    model: CreateExerciseViewModel,
    onBack: () -> Unit,
) {
    val draft by model.uiState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val custom = draft.selectorText
    val error = draft.selectorError
    val filtered = remember(query) {
        ExerciseMuscleOptions.filter { it.normalizedText().contains(query.normalizedText()) }
    }
    SelectorScaffold(
        title = "Músculo primario",
        subtitle = "Selecciona el grupo que más trabaja durante el movimiento.",
        onBack = onBack,
    ) {
        item { SelectorSearch(query, { query = it }, "Buscar músculo", autoFocus = true) }
        if (filtered.isEmpty()) {
            item { EmptySelectorState("No encontramos ese grupo muscular.") }
        } else {
            items(filtered, key = { it }) { option ->
                SelectionOptionRow(
                    title = option,
                    selected = draft.primaryMuscle == option,
                    onClick = {
                        if (option == OtherMuscleOption) {
                            model.choosePrimaryMuscle(option)
                        } else {
                            model.choosePrimaryMuscle(option)
                            onBack()
                        }
                    },
                )
            }
        }
        if (draft.primaryMuscle == OtherMuscleOption) {
            item {
                CustomValueEditor(
                    value = custom,
                    placeholder = "Nombre del músculo",
                    error = error,
                    onValueChange = {
                        model.changeSelectorText(it)
                    },
                    onConfirm = {
                        model.confirmCustomValue()?.let { value ->
                            model.choosePrimaryMuscle(OtherMuscleOption, value)
                            onBack()
                        }
                    },
                )
            }
        }
    }
}

@Composable
fun ExerciseSecondaryMusclesSelectorScreen(
    model: CreateExerciseViewModel,
    onBack: () -> Unit,
) {
    val draft by model.uiState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val custom = draft.selectorText
    var customEditorVisible by remember { mutableStateOf(false) }
    val error = draft.selectorError
    val pending = draft.pendingSecondaryMuscles
    val primary = draft.resolvedPrimaryMuscle()
    val filtered = remember(query, primary) {
        ExerciseMuscleOptions
            .filterNot { it != OtherMuscleOption && it.equals(primary, ignoreCase = true) }
            .filter { it.normalizedText().contains(query.normalizedText()) }
    }
    fun confirmSelection() {
        model.confirmSecondarySelection()
        onBack()
    }
    val usesContextDock = registerContextDock(AppRoute.CREAR_EJERCICIO_SECONDARY_MUSCLES,
        DockAction("Confirmar", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary,
            icon = Icons.Rounded.Check, onClick = ::confirmSelection))
    SelectorScaffold(
        title = "Otros músculos",
        subtitle = "Marca los músculos secundarios. Puedes elegir varios o ninguno.",
        onBack = onBack,
        sharedBottom = usesContextDock,
        bottomContent = {
            if (!usesContextDock) LiftPrimaryButton(
                text = "Confirmar",
                onClick = ::confirmSelection,
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Rounded.Check,
            )
        },
    ) {
        item { SelectorSearch(query, { query = it }, "Buscar músculo", autoFocus = true) }
        if (filtered.isEmpty()) {
            item { EmptySelectorState("No encontramos ese grupo muscular.") }
        } else {
            items(filtered, key = { it }) { option ->
                if (option == OtherMuscleOption) {
                    SelectionOptionRow(
                        title = option,
                        selected = false,
                        onClick = { customEditorVisible = true },
                    )
                } else {
                    SelectionOptionRow(
                        title = option,
                        selected = pending.any { it.equals(option, ignoreCase = true) },
                        onClick = {
                            model.togglePendingSecondary(option)
                        },
                    )
                }
            }
        }
        if (customEditorVisible) {
            item {
                CustomValueEditor(
                    value = custom,
                    placeholder = "Otro músculo",
                    error = error,
                    onValueChange = {
                        model.changeSelectorText(it)
                    },
                    onConfirm = {
                        if (model.addCustomSecondary()) customEditorVisible = false
                    },
                )
            }
        }
    }
}

@Composable
fun ExerciseTrackingTypeSelectorScreen(
    model: CreateExerciseViewModel,
    onBack: () -> Unit,
) {
    val draft by model.uiState.collectAsStateWithLifecycle()
    val suggestions = suggestedTrackingModes(draft.equipment)
    val ordered = remember(suggestions) {
        TrackingMode.entries.sortedBy { if (it in suggestions) 0 else 1 }
    }
    SelectorScaffold(
        title = "Tipo de registro",
        subtitle = "Define qué datos completarás en cada serie. Las opciones sugeridas aparecen primero.",
        onBack = onBack,
    ) {
        items(ordered, key = { it.name }) { mode ->
            TrackingTypeRow(
                mode = mode,
                selected = draft.trackingMode == mode,
                suggested = mode in suggestions,
                onClick = {
                    model.chooseTrackingMode(mode)
                    onBack()
                },
            )
        }
    }
}

@Composable
private fun SelectorScaffold(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    bottomContent: (@Composable () -> Unit)? = null,
    sharedBottom: Boolean = false,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                top = RoutineHeaderContentTop,
                end = 20.dp,
                bottom = if (bottomContent == null) 28.dp else 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            item {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            content()
        }
        RoutineScreenHeader(title = title, onBack = onBack, modifier = Modifier.align(Alignment.TopCenter))
        if (bottomContent != null && !sharedBottom) {
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter),
                color = MaterialTheme.colorScheme.background,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    bottomContent()
                }
            }
        }
    }
}

@Composable
private fun SelectionOptionRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = if (selected) liftTintedSurface(LiftAccentGreen, darkAlpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            if (selected) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = "Seleccionado",
                    tint = LiftAccentGreen,
                )
            }
        }
    }
}

@Composable
private fun TrackingTypeRow(
    mode: TrackingMode,
    selected: Boolean,
    suggested: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = if (selected) {
            liftTintedSurface(LiftAccentGreen, darkAlpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
    ) {
        Row(
            Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        trackingModeLabel(mode),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    if (suggested) {
                        Text(
                            "Sugerido",
                            modifier = Modifier.padding(start = 8.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = LiftAccentGreen,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    trackingModeExample(mode),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (selected) {
                Icon(Icons.Rounded.Check, contentDescription = "Seleccionado", tint = LiftAccentGreen)
            } else {
                Box(
                    Modifier
                        .size(22.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape),
                )
            }
        }
    }
}

@Composable
private fun SelectorSearch(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    autoFocus: Boolean = false,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        if (autoFocus) {
            delay(100)
            runCatching { focusRequester.requestFocus() }
            keyboardController?.show()
        }
    }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
        shape = CircleShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LiftAccentGreen.copy(alpha = 0.42f),
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f),
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Composable
private fun CustomValueEditor(
    value: String,
    placeholder: String,
    error: String,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        delay(100)
        runCatching { focusRequester.requestFocus() }
        keyboardController?.show()
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            placeholder = { Text(placeholder) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = {
                keyboardController?.hide()
                onConfirm()
            }),
            shape = MaterialTheme.shapes.large,
        )
        if (error.isNotBlank()) {
            Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        LiftPrimaryButton("Confirmar", onConfirm, Modifier.fillMaxWidth(), icon = Icons.Rounded.Check)
    }
}

@Composable
private fun EmptySelectorState(message: String) {
    Text(
        message,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

private fun String.normalizedText(): String = Normalizer
    .normalize(trim(), Normalizer.Form.NFD)
    .replace("\\p{Mn}+".toRegex(), "")
    .lowercase(Locale.ROOT)
