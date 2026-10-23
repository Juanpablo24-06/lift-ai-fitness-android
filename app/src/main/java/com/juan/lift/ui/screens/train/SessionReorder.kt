package com.juan.lift.ui.screens.train

import kotlin.math.max

/**
 * Resolves a drag preview slot without letting tiny pointer oscillations around
 * an item's midpoint repeatedly swap the preview back and forth.
 */
internal fun reorderTargetWithHysteresis(
    sourceIndex: Int,
    currentTargetIndex: Int,
    dragDistancePx: Float,
    itemStepPx: Float,
    itemCount: Int,
    hysteresisFraction: Float = 0.1f,
): Int {
    if (itemCount <= 0 || itemStepPx <= 0f || sourceIndex !in 0 until itemCount) return sourceIndex

    val lastIndex = itemCount - 1
    var target = currentTargetIndex.coerceIn(0, lastIndex)
    val visualPosition = sourceIndex + (dragDistancePx / itemStepPx)
    val threshold = 0.5f + max(0f, hysteresisFraction)

    while (target < lastIndex && visualPosition > target + threshold) target += 1
    while (target > 0 && visualPosition < target - threshold) target -= 1
    return target
}
