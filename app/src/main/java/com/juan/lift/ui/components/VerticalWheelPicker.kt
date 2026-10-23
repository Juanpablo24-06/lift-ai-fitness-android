package com.juan.lift.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs

private const val WheelCycleCount = 1_001

@Stable
class VerticalWheelPickerState<T> internal constructor(initialValue: T) {
    var selectedValue: T by mutableStateOf(initialValue)
        internal set

    internal var currentValueProvider: (() -> T)? = null

    fun currentValue(): T = currentValueProvider?.invoke() ?: selectedValue
}

@Composable
fun <T> rememberVerticalWheelPickerState(initialValue: T): VerticalWheelPickerState<T> =
    remember { VerticalWheelPickerState(initialValue) }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T> VerticalWheelPicker(
    values: List<T>,
    selectedValue: T,
    onValueChange: (T) -> Unit,
    formatter: (T) -> String,
    modifier: Modifier = Modifier,
    state: VerticalWheelPickerState<T>? = null,
    cyclic: Boolean = true,
    visibleItemCount: Int = 3,
    itemHeight: Dp = 52.dp,
) {
    require(values.isNotEmpty()) { "VerticalWheelPicker requires at least one value." }
    val selectedIndex = values.indexOf(selectedValue).takeIf { it >= 0 } ?: 0
    val virtualCount = if (cyclic && values.size > 1) values.size * WheelCycleCount else values.size
    val initialIndex = remember(values.size, cyclic) {
        if (cyclic && values.size > 1) {
            val middleCycle = WheelCycleCount / 2
            middleCycle * values.size + selectedIndex
        } else {
            selectedIndex
        }
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val density = LocalDensity.current
    val containerHeight = itemHeight * visibleItemCount
    val verticalPadding = (containerHeight - itemHeight) / 2
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val view = LocalView.current
    val isDragged by listState.interactionSource.collectIsDraggedAsState()
    var userScrollActive by remember(listState) { mutableStateOf(false) }
    var lastHapticValue by remember(values) { mutableStateOf<T?>(null) }

    LaunchedEffect(isDragged, listState.isScrollInProgress) {
        if (isDragged) userScrollActive = true
        if (!listState.isScrollInProgress && !isDragged) userScrollActive = false
    }

    DisposableEffect(state, listState, values, selectedIndex) {
        state?.currentValueProvider = {
            val centeredIndex = listState.centeredItemIndex() ?: initialIndex
            values[centeredIndex.mod(values.size)]
        }
        onDispose {
            state?.currentValueProvider = null
        }
    }

    LaunchedEffect(listState, values, cyclic) {
        snapshotFlow { listState.centeredItemIndex() }
            .distinctUntilChanged()
            .collect { centeredIndex ->
                centeredIndex ?: return@collect
                val value = values[centeredIndex.mod(values.size)]
                state?.selectedValue = value
                if (lastHapticValue == null) {
                    lastHapticValue = value
                } else if (userScrollActive && lastHapticValue != value) {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    lastHapticValue = value
                } else if (!userScrollActive) {
                    lastHapticValue = value
                }
                latestOnValueChange(value)
            }
    }

    LaunchedEffect(selectedIndex, values.size, cyclic) {
        state?.selectedValue = values[selectedIndex]
        if (listState.isScrollInProgress) return@LaunchedEffect
        val current = listState.centeredItemIndex() ?: initialIndex
        if (current.mod(values.size) != selectedIndex) {
            val target = if (cyclic && values.size > 1) {
                current - current.mod(values.size) + selectedIndex
            } else {
                selectedIndex
            }.coerceIn(0, virtualCount - 1)
            listState.animateScrollToItem(target)
        }
    }

    Surface(
        modifier = modifier.height(containerHeight),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.34f)),
        shadowElevation = 0.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)),
            )
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = verticalPadding),
                flingBehavior = flingBehavior,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(
                    count = virtualCount,
                    key = { index -> index },
                    contentType = { "wheel-value" },
                ) { virtualIndex ->
                    val distance by rememberWheelDistance(listState, virtualIndex, itemHeight)
                    val absoluteDistance = abs(distance)
                    val scale = (1f - absoluteDistance * 0.16f).coerceIn(0.68f, 1f)
                    val alpha = (1f - absoluteDistance * 0.34f).coerceIn(0.16f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                                rotationX = (distance * -32f).coerceIn(-68f, 68f)
                                cameraDistance = 18f * density.density
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = formatter(values[virtualIndex.mod(values.size)]),
                            style = if (absoluteDistance < 0.48f) {
                                MaterialTheme.typography.headlineMedium
                            } else {
                                MaterialTheme.typography.titleLarge
                            },
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (absoluteDistance < 0.48f) FontWeight.Black else FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberWheelDistance(
    listState: LazyListState,
    index: Int,
    itemHeight: Dp,
) = remember(listState, index, itemHeight) {
    derivedStateOf {
        val layoutInfo = listState.layoutInfo
        val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
        val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
            ?: return@derivedStateOf 4f
        val itemCenter = itemInfo.offset + itemInfo.size / 2f
        (itemCenter - viewportCenter) / itemInfo.size.coerceAtLeast(1)
    }
}

private fun LazyListState.centeredItemIndex(): Int? {
    val layoutInfo = layoutInfo
    val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
    return layoutInfo.visibleItemsInfo.minByOrNull { item ->
        abs((item.offset + item.size / 2f) - viewportCenter)
    }?.index
}
