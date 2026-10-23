package com.juan.lift.ui.screens.train

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionNumericInputTest {
    @Test fun `typing in the middle preserves cursor and decimal separator`() {
        val value = TextFieldValue("12,50", TextRange(2))
        assertEquals(value, normalizeSessionNumberInput(value, true, 6))
    }

    @Test fun `paste removes invalid characters and maps selection`() {
        val result = normalizeSessionNumberInput(TextFieldValue("1a2,3.4kg", TextRange(8, 2)), true, 6)
        assertEquals("12,34", result.text)
        assertEquals(TextRange(5, 1), result.selection)
    }

    @Test fun `duration stays raw while editing including empty and leading zeros`() {
        for (text in listOf("", "0", "0060")) {
            val value = TextFieldValue(text, TextRange(text.length))
            assertEquals(value, normalizeSessionNumberInput(value, false, 5))
        }
    }

    @Test fun `length limit also bounds cursor`() {
        val result = normalizeSessionNumberInput(TextFieldValue("123456", TextRange(6)), false, 4)
        assertEquals("1234", result.text)
        assertEquals(TextRange(4), result.selection)
    }
}
