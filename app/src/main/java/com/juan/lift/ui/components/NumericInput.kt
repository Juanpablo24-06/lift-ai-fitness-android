package com.juan.lift.ui.components

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/** Filters numeric input while mapping the selection to the retained characters. */
internal fun normalizeNumberInput(value: TextFieldValue, decimal: Boolean, maxLength: Int): TextFieldValue {
    fun clean(text: String): String {
        var separator = false
        return text.filter { char ->
            when {
                char in '0'..'9' -> true
                decimal && (char == '.' || char == ',') && !separator -> {
                    separator = true
                    true
                }
                else -> false
            }
        }.take(maxLength)
    }
    val text = clean(value.text)
    if (text == value.text) return value
    return TextFieldValue(text, TextRange(
        clean(value.text.take(value.selection.start)).length,
        clean(value.text.take(value.selection.end)).length,
    ))
}
