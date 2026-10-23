package com.juan.lift.ui.navigation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.juan.lift.ui.components.DockLiquidTravel

/** Keep animation frames out of the shell's presentation; drawing observes them directly. */
@Stable
internal class DockIndicatorState(initialPosition: Float, private val lastPosition: Float = 2f) {
    var position by mutableFloatStateOf(initialPosition.takeIf(Float::isFinite)?.coerceIn(0f, lastPosition) ?: 0f)
        private set
    var travel by mutableStateOf<DockLiquidTravel?>(null)
        private set

    fun beginTravel(target: Float) {
        if (target.isFinite()) travel = DockLiquidTravel(position, target.coerceIn(0f, lastPosition))
    }

    fun followTravel(from: Float, to: Float) {
        if (from.isFinite() && to.isFinite()) {
            val start = from.coerceIn(0f, lastPosition)
            val end = to.coerceIn(0f, lastPosition)
            if (travel?.from != start || travel?.to != end) travel = DockLiquidTravel(start, end)
        }
    }

    fun updatePosition(value: Float) {
        if (value.isFinite()) position = value.coerceIn(0f, lastPosition)
    }
}
