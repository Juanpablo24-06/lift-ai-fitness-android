package com.example.app_de_ejercicios.ui.screens.flows

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.app_de_ejercicios.data.BodyMeasure
import com.example.app_de_ejercicios.data.EthosRepository
import com.example.app_de_ejercicios.data.EthosStateCodec
import com.example.app_de_ejercicios.ui.components.EthosCard
import com.example.app_de_ejercicios.ui.components.EthosPrimaryButton

@Composable
fun AddMeasureScreen(onBack: () -> Unit, onSave: (BodyMeasure) -> Unit) {
    var weight by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var arm by remember { mutableStateOf("") }
    var leg by remember { mutableStateOf("") }
    var hip by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(EthosRepository.todayIso()) }
    var error by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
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
            EthosCard {
                MeasureField("Fecha", date) { date = it }
                MeasureField("Peso corporal (kg)", weight, numeric = true) { weight = it }
                MeasureField("Cintura", waist, numeric = true) { waist = it }
                MeasureField("Pecho", chest, numeric = true) { chest = it }
                MeasureField("Brazo", arm, numeric = true) { arm = it }
                MeasureField("Pierna", leg, numeric = true) { leg = it }
                MeasureField("Cadera", hip, numeric = true) { hip = it }
                MeasureField("Nota opcional", note) { note = it }
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            }
        }
        item {
            EthosPrimaryButton("Guardar medida", onClick = {
                val hasAnyValue = listOf(weight, waist, chest, arm, leg, hip, note).any { it.isNotBlank() }
                if (!hasAnyValue) error = "Agrega al menos un dato o una nota." else onSave(BodyMeasure(EthosStateCodec.newId("measure"), date, weight, waist, chest, arm, leg, hip, note))
            })
        }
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
