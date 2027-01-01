package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/**
 * Applies prominent amber (#FFC107) focus/press highlight:
 * - 3.dp solid amber border from the theme
 * - 1.05x scale animation
 * - Elevated zIndex so scaled items never clip behind siblings
 */
fun Modifier.amberHighlight(
    interactionSource: InteractionSource,
    shape: Shape = RoundedCornerShape(14.dp),
    idleBorderColor: Color = Color.Transparent,
    idleBorderWidthDp: Float = 0f,
    isSelected: Boolean = false
): Modifier = composed {
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val isActive = isFocused || isPressed

    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.05f else 1.0f,
        animationSpec = tween(durationMillis = 120),
        label = "amber_scale"
    )
    val amber = MaterialTheme.colorScheme.secondary
    val borderColor by animateColorAsState(
        targetValue = when {
            isActive -> amber
            isSelected -> amber
            else -> idleBorderColor
        },
        animationSpec = tween(durationMillis = 120),
        label = "amber_border"
    )
    val borderWidth = when {
        isActive -> 3.dp
        isSelected -> 2.dp
        else -> idleBorderWidthDp.dp
    }

    this
        .zIndex(if (isActive) 10f else if (isSelected) 2f else 0f)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (borderWidth > 0.dp && borderColor != Color.Transparent) {
                Modifier.border(borderWidth, borderColor, shape)
            } else {
                Modifier
            }
        )
}
