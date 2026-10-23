package com.juan.lift.ui.screens.flows

import com.juan.lift.ui.navigation.registerContextDock
import com.juan.lift.ui.navigation.DockAction
import com.juan.lift.ui.navigation.AppRoute
import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.rememberUpdatedState
import com.juan.lift.data.ExerciseVisualType
import com.juan.lift.data.SavedExercise
import com.juan.lift.ui.components.ExerciseVisual
import com.juan.lift.ui.components.LiftFilterChip
import com.juan.lift.ui.components.LiftPrimaryButton
import com.juan.lift.ui.components.RoutineHeaderContentTop
import com.juan.lift.ui.components.RoutineScreenHeader
import com.juan.lift.data.local.ExerciseImageFiles
import com.juan.lift.ui.components.noRippleClickable
import com.juan.lift.ui.theme.LiftAccentGreen
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val exerciseIconOptions = listOf(
    "lift_dumbbell_single",
    "lift_exercise_push_up",
    "lift_exercise_plank",
    "lift_exercise_wall_slide",
    "lift_exercise_goblet_squat",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateExerciseScreen(
    model: CreateExerciseViewModel,
    existingExerciseNames: Collection<String>,
    onBack: () -> Unit,
    onOpenEquipment: () -> Unit,
    onOpenPrimaryMuscle: () -> Unit,
    onOpenSecondaryMuscles: () -> Unit,
    onOpenTrackingType: () -> Unit,
    onSave: (SavedExercise) -> Unit,
) {
    val state by model.uiState.collectAsStateWithLifecycle()
    val draft by rememberUpdatedState(state)
    val context = LocalContext.current
    val images = remember(context) { ExerciseImageFiles(File(context.filesDir, "exercise_images")) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var visualSheetOpen by remember { mutableStateOf(false) }
    var iconSheetOpen by remember { mutableStateOf(false) }
    var pendingImagePath by remember { mutableStateOf<String?>(null) }
    var imageEditorOpen by remember { mutableStateOf(false) }
    var exitConfirmationOpen by remember { mutableStateOf(false) }
    var saveConfirmationOpen by remember { mutableStateOf(false) }
    var cameraTargetPath by remember { mutableStateOf<String?>(null) }
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val copied = images.importImage { context.contentResolver.openInputStream(uri) }
                if (copied != null) {
                    pendingImagePath = copied
                    imageEditorOpen = true
                } else {
                    model.reportImageError("No se pudo guardar la imagen elegida.")
                }
            }
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val path = cameraTargetPath
        cameraTargetPath = null
        if (saved && path != null) {
            pendingImagePath = path
            imageEditorOpen = true
        } else if (path != null) {
            images.deleteOwned(path)
        }
    }
    fun discardAndBack() {
        if (draft.visualType == ExerciseVisualType.IMAGE) {
            images.deleteOwned(draft.visualReference)
        }
        onBack()
    }
    fun requestExit() {
        if (draft.submitInProgress) return
        if (draft.hasUserData()) exitConfirmationOpen = true else discardAndBack()
    }
    BackHandler(onBack = ::requestExit)

    fun requestSave() {
        if (draft.submitInProgress) return
        if (!model.validate(existingExerciseNames)) {
            scope.launch { listState.animateScrollToItem(0) }
        } else {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            saveConfirmationOpen = true
        }
    }
    val usesContextDock = registerContextDock(
        AppRoute.CREAR_EJERCICIO,
        DockAction(if (draft.submitInProgress) "Creando…" else "Crear ejercicio",
            MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary, onClick = ::requestSave),
        hidden = imeVisible || imageEditorOpen,
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!usesContextDock && !imeVisible) {
                LiftPrimaryButton(
                    text = if (draft.submitInProgress) "Creando…" else "Crear ejercicio",
                    onClick = ::requestSave,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
        },
    ) { scaffoldPadding ->
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().imePadding(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    top = RoutineHeaderContentTop,
                    end = 20.dp,
                    bottom = scaffoldPadding.calculateBottomPadding() + if (usesContextDock && !imeVisible) 112.dp else 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                item {
                    IdentityRow(
                        draft = draft,
                        onNameChange = { model.changeText(ExerciseTextField.NAME, it) },
                        onVisualClick = {
                            model.clearError()
                            visualSheetOpen = true
                        },
                    )
                }
                if (draft.error.isNotBlank()) {
                    item {
                        ValidationMessage(draft.error)
                    }
                }
                item {
                    OutlinedTextField(
                        value = draft.description,
                        onValueChange = {
                            model.changeText(ExerciseTextField.DESCRIPTION, it)
                            model.clearError()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Descripción breve (opcional)") },
                        placeholder = { Text("Qué trabaja y cómo se realiza") },
                        minLines = 2,
                        maxLines = 4,
                        shape = MaterialTheme.shapes.extraLarge,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        colors = exerciseTextFieldColors(),
                    )
                }
                item {
                    CreationSectionTitle(
                        title = "Cómo se registra",
                        subtitle = "Define el equipo, los músculos y los datos de cada serie.",
                    )
                }
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Column {
                            SelectorRow(
                                "Equipamiento",
                                draft.resolvedEquipment().ifBlank { "Seleccionar" },
                                onClick = {
                                    model.clearError()
                                    onOpenEquipment()
                                },
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 18.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f))
                            SelectorRow(
                                "Grupo muscular primario",
                                draft.resolvedPrimaryMuscle().ifBlank { "Seleccionar" },
                                onClick = {
                                    model.clearError()
                                    onOpenPrimaryMuscle()
                                },
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 18.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f))
                            SelectorRow(
                                "Otros músculos",
                                secondaryMusclesSummary(draft.secondaryMuscles),
                                onClick = {
                                    model.clearError()
                                    onOpenSecondaryMuscles()
                                },
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 18.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f))
                            SelectorRow(
                                "Tipo de ejercicio",
                                draft.trackingMode?.let(::trackingModeLabel) ?: "Seleccionar",
                                onClick = {
                                    model.clearError()
                                    onOpenTrackingType()
                                },
                            )
                        }
                    }
                }
                item {
                    CreationSectionTitle(
                        title = "Dificultad",
                        subtitle = "Opcional. Describe la experiencia necesaria, no la intensidad del día.",
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ExerciseDifficultyOptions, key = { it }) { option ->
                            LiftFilterChip(
                                label = option,
                                selected = draft.difficulty == option,
                                onClick = {
                                    model.toggleDifficulty(option)
                                    model.clearError()
                                },
                            )
                        }
                    }
                }
                item {
                    CreationSectionTitle(
                        title = "Configuración inicial",
                        subtitle = "Estos valores se proponen al añadirlo a una rutina y se pueden cambiar después.",
                    )
                }
                item {
                    ExerciseDefaultsCard(draft = draft, onTextChange = model::changeText)
                }
                item {
                    CreationSectionTitle(
                        title = "Indicaciones",
                        subtitle = "Agrega solo las claves necesarias para ejecutar el movimiento con claridad.",
                    )
                }
                items(draft.instructions, key = { it.id }) { instruction ->
                    InstructionRow(
                        number = draft.instructions.indexOfFirst { it.id == instruction.id } + 1,
                        value = instruction.text,
                        canDelete = draft.instructions.size > 1,
                        onChange = { value ->
                            model.editInstruction(instruction.id, value)
                        },
                        onDelete = { model.removeInstruction(instruction.id) },
                    )
                }
                item {
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .noRippleClickable {
                                model.addInstruction()
                            },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Add, contentDescription = "Añadir indicación")
                        }
                    }
                }
            }
            RoutineScreenHeader(
                title = "Nuevo ejercicio",
                onBack = ::requestExit,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }

    if (visualSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { visualSheetOpen = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VisualAction("Añadir imagen", Icons.Rounded.PhotoLibrary) {
                    visualSheetOpen = false
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                VisualAction("Usar cámara", Icons.Rounded.PhotoCamera) {
                    visualSheetOpen = false
                    val target = images.createCameraFile()
                    cameraTargetPath = target.absolutePath
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.exercise-images",
                        target,
                    )
                    runCatching { cameraLauncher.launch(uri) }
                        .onFailure {
                            cameraTargetPath = null
                            images.deleteOwned(target.absolutePath)
                            model.reportImageError("No se pudo abrir la cámara.")
                        }
                }
                if (draft.visualType == ExerciseVisualType.IMAGE && draft.visualReference.isNotBlank()) {
                    VisualAction("Ajustar encuadre", Icons.Rounded.Tune) {
                        visualSheetOpen = false
                        pendingImagePath = draft.visualReference
                        imageEditorOpen = true
                    }
                }
                VisualAction("Elegir icono", Icons.Rounded.Image) {
                    visualSheetOpen = false
                    iconSheetOpen = true
                }
                if (draft.visualType != ExerciseVisualType.DEFAULT) {
                    VisualAction("Quitar imagen", Icons.Rounded.DeleteOutline) {
                        if (draft.visualType == ExerciseVisualType.IMAGE) {
                            images.deleteOwned(draft.visualReference)
                        }
                        model.chooseVisual(ExerciseVisualType.DEFAULT, "", 1f, 0f, 0f)
                        visualSheetOpen = false
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (iconSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { iconSheetOpen = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text("Elegir icono", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    exerciseIconOptions.forEach { asset ->
                        ExerciseVisual(
                            visualType = ExerciseVisualType.ICON,
                            visualReference = asset,
                            size = 58.dp,
                            modifier = Modifier.noRippleClickable {
                                if (draft.visualType == ExerciseVisualType.IMAGE) {
                                    images.deleteOwned(draft.visualReference)
                                }
                                model.chooseVisual(ExerciseVisualType.ICON, asset, 1f, 0f, 0f)
                                iconSheetOpen = false
                            },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (imageEditorOpen && pendingImagePath != null) {
        PhotoPositionDialog(
            imagePath = requireNotNull(pendingImagePath),
            initialScale = if (pendingImagePath == draft.visualReference) draft.visualScale else 1f,
            initialOffsetX = if (pendingImagePath == draft.visualReference) draft.visualOffsetX else 0f,
            initialOffsetY = if (pendingImagePath == draft.visualReference) draft.visualOffsetY else 0f,
            onCancel = {
                if (pendingImagePath != draft.visualReference) {
                    pendingImagePath?.let(images::deleteOwned)
                }
                pendingImagePath = null
                imageEditorOpen = false
            },
            onConfirm = { scale, offsetX, offsetY ->
                val confirmedPath = pendingImagePath ?: return@PhotoPositionDialog
                if (draft.visualType == ExerciseVisualType.IMAGE &&
                    draft.visualReference.isNotBlank() &&
                    draft.visualReference != confirmedPath
                ) {
                    images.deleteOwned(draft.visualReference)
                }
                model.chooseVisual(ExerciseVisualType.IMAGE, confirmedPath, scale, offsetX, offsetY)
                pendingImagePath = null
                imageEditorOpen = false
            },
        )
    }

    if (exitConfirmationOpen) {
        ExitExerciseConfirmationDialog(
            onContinue = { exitConfirmationOpen = false },
            onDiscard = {
                exitConfirmationOpen = false
                discardAndBack()
            },
        )
    }

    if (saveConfirmationOpen) {
        SaveExerciseConfirmationDialog(
            draft = draft,
            onContinue = { saveConfirmationOpen = false },
            onConfirm = {
                saveConfirmationOpen = false
                model.submit(existingExerciseNames, onSave)
            },
        )
    }
}

@Composable
private fun IdentityRow(draft: ExerciseCreationState, onNameChange: (String) -> Unit, onVisualClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ExerciseVisual(
            visualType = draft.visualType,
            visualReference = draft.visualReference,
            size = 80.dp,
            visualScale = draft.visualScale,
            visualOffsetX = draft.visualOffsetX,
            visualOffsetY = draft.visualOffsetY,
            modifier = Modifier
                .semantics {
                    role = Role.Button
                    contentDescription = "Cambiar imagen del ejercicio"
                }
                .noRippleClickable(onClick = onVisualClick),
        )
        OutlinedTextField(
            value = draft.name,
            onValueChange = {
                onNameChange(it)
            },
            modifier = Modifier.weight(1f),
            label = { Text("Nombre") },
            placeholder = { Text("Press de banca") },
            singleLine = true,
            shape = MaterialTheme.shapes.extraLarge,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LiftAccentGreen.copy(alpha = 0.45f),
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
        )
    }
}

@Composable
private fun CreationSectionTitle(
    title: String,
    subtitle: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ExerciseDefaultsCard(draft: ExerciseCreationState, onTextChange: (ExerciseTextField, String) -> Unit) {
    val trackingFields = draft.trackingMode?.let(::fieldsForTracking)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CreationNumberField(
                    label = "Series",
                    value = draft.defaultSets,
                    supportingText = "1–20",
                    onValueChange = {
                        onTextChange(ExerciseTextField.SETS, it)
                    },
                    modifier = Modifier.weight(1f),
                )
                when {
                    trackingFields?.repetitions == true -> CreationNumberField(
                        label = "Repeticiones",
                        value = draft.defaultReps,
                        supportingText = "1–999",
                        onValueChange = {
                            onTextChange(ExerciseTextField.REPS, it)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    trackingFields?.duration == true -> CreationNumberField(
                        label = "Duración (s)",
                        value = draft.durationSeconds,
                        supportingText = "5–3600",
                        onValueChange = {
                            onTextChange(ExerciseTextField.DURATION, it)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    else -> Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            "Registro",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "Elige un tipo",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            CreationNumberField(
                label = "Descanso entre series (s)",
                value = draft.restSeconds,
                supportingText = "Entre 5 y 300 segundos",
                onValueChange = {
                    onTextChange(ExerciseTextField.REST, it)
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CreationNumberField(
    label: String,
    value: String,
    supportingText: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { next -> onValueChange(next.filter(Char::isDigit).take(4)) },
        modifier = modifier,
        label = { Text(label) },
        supportingText = { Text(supportingText) },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = exerciseTextFieldColors(),
    )
}

@Composable
private fun exerciseTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LiftAccentGreen.copy(alpha = 0.45f),
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
)

@Composable
private fun ValidationMessage(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun SaveExerciseConfirmationDialog(
    draft: ExerciseCreationState,
    onContinue: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onContinue) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("¿Crear este ejercicio?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Se guardará en tu biblioteca personal y podrás usarlo en tus rutinas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(draft.name.trim(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            listOf(draft.resolvedPrimaryMuscle(), draft.resolvedEquipment(), draft.trackingMode?.let(::trackingModeLabel))
                                .filterNotNull()
                                .filter(String::isNotBlank)
                                .joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = buildString {
                                append("${draft.defaultSets} series")
                                val mode = draft.trackingMode
                                if (mode != null && fieldsForTracking(mode).repetitions) append(" · ${draft.defaultReps} reps")
                                if (mode != null && fieldsForTracking(mode).duration) append(" · ${draft.durationSeconds} s")
                                append(" · ${draft.restSeconds} s de descanso")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                LiftPrimaryButton(
                    text = "Confirmar y guardar",
                    onClick = onConfirm,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Check,
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .noRippleClickable(onClick = onContinue),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Seguir editando", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SelectorRow(title: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .noRippleClickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = "Abrir $title",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun InstructionRow(
    number: Int,
    value: String,
    canDelete: Boolean,
    onChange: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val requester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            number.toString(),
            modifier = Modifier.padding(top = 17.dp).size(28.dp),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier
                .weight(1f)
                .bringIntoViewRequester(requester)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        scope.launch {
                            delay(220)
                            requester.bringIntoView()
                        }
                    }
                },
            placeholder = { Text("Escribe una indicación") },
            minLines = 2,
            shape = MaterialTheme.shapes.large,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LiftAccentGreen.copy(alpha = 0.4f),
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
        )
        if (canDelete) {
            Surface(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .size(48.dp)
                    .noRippleClickable(onClick = onDelete),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Close, contentDescription = "Eliminar indicación")
                }
            }
        }
    }
}

@Composable
private fun PhotoPositionDialog(
    imagePath: String,
    initialScale: Float,
    initialOffsetX: Float,
    initialOffsetY: Float,
    onCancel: () -> Unit,
    onConfirm: (Float, Float, Float) -> Unit,
) {
    var scale by remember(imagePath) { mutableFloatStateOf(initialScale.coerceIn(1f, 4f)) }
    var offsetX by remember(imagePath) {
        mutableFloatStateOf(initialOffsetX.coerceIn(-maxCropOffset(initialScale), maxCropOffset(initialScale)))
    }
    var offsetY by remember(imagePath) {
        mutableFloatStateOf(initialOffsetY.coerceIn(-maxCropOffset(initialScale), maxCropOffset(initialScale)))
    }
    val density = LocalDensity.current
    val previewSize = 260.dp
    val previewSizePx = with(density) { previewSize.toPx() }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        val nextScale = (scale * zoomChange).coerceIn(1f, 4f)
        val maxOffset = maxCropOffset(nextScale)
        scale = nextScale
        offsetX = (offsetX + panChange.x / previewSizePx).coerceIn(-maxOffset, maxOffset)
        offsetY = (offsetY + panChange.y / previewSizePx).coerceIn(-maxOffset, maxOffset)
    }

    Dialog(onDismissRequest = onCancel) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    "Ajustar imagen",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Arrastra para ubicarla y pellizca para acercar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ExerciseVisual(
                    visualType = ExerciseVisualType.IMAGE,
                    visualReference = imagePath,
                    size = previewSize,
                    visualScale = scale,
                    visualOffsetX = offsetX,
                    visualOffsetY = offsetY,
                    modifier = Modifier.transformable(transformState),
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .noRippleClickable(onClick = onCancel),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Cancelar", fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1.25f)
                            .height(54.dp)
                            .noRippleClickable { onConfirm(scale, offsetX, offsetY) },
                        shape = CircleShape,
                        color = LiftAccentGreen,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Usar imagen", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExitExerciseConfirmationDialog(
    onContinue: () -> Unit,
    onDiscard: () -> Unit,
) {
    Dialog(onDismissRequest = onContinue) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("¿Salir sin crear el ejercicio?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Los datos que ingresaste se descartarán.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LiftPrimaryButton("Seguir editando", onContinue, Modifier.fillMaxWidth())
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .noRippleClickable(onClick = onDiscard),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Descartar y salir", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .noRippleClickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(icon, contentDescription = null)
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun secondaryMusclesSummary(items: List<String>): String = when {
    items.isEmpty() -> "Opcional"
    items.size <= 2 -> items.joinToString(", ")
    else -> "${items.take(2).joinToString(", ")} y ${items.size - 2} más"
}

private fun maxCropOffset(scale: Float): Float = ((scale.coerceIn(1f, 4f) - 1f) / 2f).coerceAtMost(1f)
