package com.juan.lift.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class VerticalWheelPickerStateTest {
    @Test
    fun currentValueReadsTheLiveCenteredItemBeforeIdleStateArrives() {
        val state = VerticalWheelPickerState(60)
        state.currentValueProvider = { 65 }

        assertEquals(65, state.currentValue())
    }
}
