package com.juan.lift.ui.components

data class RoutineDragAnchor(
    val grabOffsetY: Float,
) {
    companion object {
        fun capture(pointerRootY: Float, itemTopRootY: Float): RoutineDragAnchor =
            RoutineDragAnchor(grabOffsetY = pointerRootY - itemTopRootY)
    }

    fun overlayTop(pointerRootY: Float, hostTopRootY: Float): Float =
        pointerRootY - hostTopRootY - grabOffsetY
}

class RoutineExpansionState(initialExpandedIds: Set<String> = emptySet()) {
    var expandedIds: Set<String> = initialExpandedIds
        private set

    private var beforeReorder: Set<String>? = null

    fun toggle(uiId: String) {
        expandedIds = if (uiId in expandedIds) expandedIds - uiId else expandedIds + uiId
    }

    fun expand(uiId: String) {
        expandedIds = expandedIds + uiId
    }

    fun retain(existingIds: Set<String>) {
        expandedIds = expandedIds.intersect(existingIds)
    }

    fun beginReorder() {
        if (beforeReorder == null) beforeReorder = expandedIds
        expandedIds = emptySet()
    }

    fun finishReorder() {
        expandedIds = beforeReorder.orEmpty()
        beforeReorder = null
    }
}
