package com.juan.lift.ui.components

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.juan.lift.data.ExerciseVisualType
import com.juan.lift.data.SavedExercise
import com.juan.lift.ui.theme.LiftAccentViolet
import com.juan.lift.ui.theme.liftTintedSurface
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ExerciseVisual(
    exercise: SavedExercise,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    ExerciseVisual(
        visualType = exercise.visualType,
        visualReference = exercise.visualReference,
        legacyIllustration = exercise.illustration,
        size = size,
        modifier = modifier,
        visualScale = exercise.visualScale,
        visualOffsetX = exercise.visualOffsetX,
        visualOffsetY = exercise.visualOffsetY,
    )
}

@Composable
fun ExerciseVisual(
    visualType: ExerciseVisualType,
    visualReference: String,
    size: Dp,
    modifier: Modifier = Modifier,
    legacyIllustration: String = "",
    visualScale: Float = 1f,
    visualOffsetX: Float = 0f,
    visualOffsetY: Float = 0f,
) {
    val density = LocalDensity.current
    val imageBitmap by produceState<ImageBitmap?>(null, visualType, visualReference) {
        value = if (visualType == ExerciseVisualType.IMAGE && visualReference.isNotBlank()) {
            withContext(Dispatchers.IO) {
                runCatching { loadExerciseBitmap(visualReference)?.asImageBitmap() }.getOrNull()
            }
        } else {
            null
        }
    }
    val iconAsset = when {
        visualType == ExerciseVisualType.ICON && visualReference.isNotBlank() -> visualReference
        visualType == ExerciseVisualType.DEFAULT && hasLiftIllustration(legacyIllustration) -> legacyIllustration
        else -> ""
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(liftTintedSurface(LiftAccentViolet, darkAlpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        when {
            imageBitmap != null -> Image(
                bitmap = imageBitmap!!,
                contentDescription = "Imagen del ejercicio",
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val safeScale = visualScale.coerceIn(1f, 4f)
                        val maxOffset = ((safeScale - 1f) / 2f).coerceAtMost(1f)
                        scaleX = safeScale
                        scaleY = safeScale
                        translationX = with(density) { size.toPx() } * visualOffsetX.coerceIn(-maxOffset, maxOffset)
                        translationY = with(density) { size.toPx() } * visualOffsetY.coerceIn(-maxOffset, maxOffset)
                    },
                contentScale = ContentScale.Crop,
            )
            iconAsset.isNotBlank() -> LiftIllustration(
                resId = liftIllustrationRes(iconAsset),
                size = size - 8.dp,
            )
            else -> Icon(
                imageVector = Icons.Rounded.FitnessCenter,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.46f),
            )
        }
    }
}

private fun loadExerciseBitmap(path: String): Bitmap? {
    val source = ImageDecoder.createSource(File(path))
    return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
        var sampleSize = 1
        while (
            info.size.width / sampleSize > 1_440 ||
            info.size.height / sampleSize > 1_440
        ) {
            sampleSize *= 2
        }
        decoder.setTargetSampleSize(sampleSize)
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
    }
}
