package com.juan.lift.data

import org.junit.Assert.assertEquals
import org.junit.Test

class TextFormattingTest {
    @Test
    fun usesSingularOnlyForOne() {
        assertEquals("0 series", countLabel(0, "serie", "series"))
        assertEquals("1 serie", countLabel(1, "serie", "series"))
        assertEquals("2 series", countLabel(2, "serie", "series"))
    }
}
