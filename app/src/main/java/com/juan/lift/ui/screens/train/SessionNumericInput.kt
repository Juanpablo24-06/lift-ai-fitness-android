package com.juan.lift.ui.screens.train

import androidx.compose.ui.text.input.TextFieldValue
import com.juan.lift.ui.components.normalizeNumberInput

/** Sanitize pasted/typed numbers without moving the cursor to the end. */
internal fun normalizeSessionNumberInput(
    value: TextFieldValue,
    decimal: Boolean,
    maxLength: Int,
): TextFieldValue = normalizeNumberInput(value, decimal, maxLength)
