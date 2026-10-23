package com.juan.lift.ui.screens.flows

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.juan.lift.data.BodyMeasure


import com.juan.lift.data.UnitPreference
import com.juan.lift.ui.components.LiftCard
import com.juan.lift.ui.components.LiftPrimaryButton
import com.juan.lift.ui.theme.liftSoftSurface


@Composable
fun AddMeasureScreen(weightUnit: UnitPreference, onBack: () -> Unit, onSave: (BodyMeasure) -> Unit) {
    val model: AddMeasureViewModel = viewModel()
    val state by model.uiState.collectAsStateWithLifecycle()
    val weight = state[MeasureInputField.WEIGHT]
    val waist = state[MeasureInputField.WAIST]
    val chest = state[MeasureInputField.CHEST]
    val arm = state[MeasureInputField.ARM]
    val leg = state[MeasureInputField.LEG]
    val hip = state[MeasureInputField.HIP]
    val note = state[MeasureInputField.NOTE]
    val date = state[MeasureInputField.DATE]
    val error = state.error

    val weightUnitLabel = if (weightUnit == UnitPreference.LB) "lb" else "kg"
    val lengthUnitLabel = if (weightUnit == UnitPreference.LB) "in" else "cm"

    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás")
                }
                Text("Añadir medida", Modifier.padding(start = 12.dp), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Text(
                "Registra solo lo que quieras seguir. Todo queda guardado en este dispositivo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            MeasureSection(title = "Registro") {
                MeasureField("Fecha (AAAA-MM-DD)", date) { model.change(MeasureInputField.DATE, it) }
                MeasureField("Peso corporal ($weightUnitLabel)", weight, numeric = true) { model.change(MeasureInputField.WEIGHT, it) }
            }
        }
        item {
            MeasureSection(title = "Contornos · $lengthUnitLabel") {
                MeasureField("Cintura ($lengthUnitLabel)", waist, numeric = true) { model.change(MeasureInputField.WAIST, it) }
                MeasureField("Pecho ($lengthUnitLabel)", chest, numeric = true) { model.change(MeasureInputField.CHEST, it) }
                MeasureField("Brazo ($lengthUnitLabel)", arm, numeric = true) { model.change(MeasureInputField.ARM, it) }
                MeasureField("Pierna ($lengthUnitLabel)", leg, numeric = true) { model.change(MeasureInputField.LEG, it) }
                MeasureField("Cadera ($lengthUnitLabel)", hip, numeric = true) { model.change(MeasureInputField.HIP, it) }
            }
        }
        item {
            MeasureSection(title = "Nota") {
                MeasureField("Nota opcional", note) { model.change(MeasureInputField.NOTE, it) }
            }
        }
        item {
            if (error.isNotBlank()) {
                Text(
                    error,
                    modifier = Modifier.padding(bottom = 10.dp),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            LiftPrimaryButton("Guardar medida", onClick = { model.submit(weightUnit, onSave) })
        }
    }
}

@Composable
private fun MeasureSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    LiftCard(color = liftSoftSurface()) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )
        Column(content = content)
    }
}

@Composable
private fun MeasureField(label: String, value: String, numeric: Boolean = false, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = if (numeric) value.filterDecimal() else value,
        onValueChange = { raw -> onValueChange(if (numeric) raw.filterDecimal().take(6) else raw) },
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        shape = MaterialTheme.shapes.large,
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text),
    )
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
