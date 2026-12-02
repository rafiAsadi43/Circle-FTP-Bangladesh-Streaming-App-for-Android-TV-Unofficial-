package com.example.ui.components

import android.view.KeyEvent
import android.view.SoundEffectConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TvCyan
import com.example.ui.theme.TvFocusBackground
import com.example.ui.theme.TvFocusBorder
import com.example.ui.theme.TvSurface
import com.example.ui.theme.TvSurfaceBorder

@Composable
fun TvFocusableCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    focusedScale: Float = 1.05f,
    focusRequester: FocusRequester? = null,
    defaultColor: Color = TvSurface,
    focusedColor: Color = TvFocusBackground,
    borderColor: Color = TvSurfaceBorder,
    focusedBorderColor: Color = TvFocusBorder,
    borderWidth: Dp = 1.dp,
    focusedBorderWidth: Dp = 2.5.dp,
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1.0f,
        animationSpec = tween(durationMillis = 150),
        label = "tv_card_scale"
    )

    val currentBgColor by animateColorAsState(
        targetValue = if (isFocused) focusedColor else defaultColor,
        animationSpec = tween(durationMillis = 150),
        label = "tv_card_bg"
    )

    val currentBorderColor by animateColorAsState(
        targetValue = if (isFocused) focusedBorderColor else borderColor,
        animationSpec = tween(durationMillis = 150),
        label = "tv_card_border"
    )

    val currentBorderWidth = if (isFocused) focusedBorderWidth else borderWidth

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isFocused) 12.dp else 2.dp,
                shape = shape,
                ambientColor = if (isFocused) TvCyan else Color.Black,
                spotColor = if (isFocused) TvCyan else Color.Black
            )
            .clip(shape)
            .background(currentBgColor)
            .border(
                BorderStroke(currentBorderWidth, currentBorderColor),
                shape = shape
            )
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focusState ->
                if (focusState.isFocused && !isFocused) {
                    try {
                        view.playSoundEffect(SoundEffectConstants.NAVIGATION_RIGHT)
                    } catch (_: Exception) {}
                }
                isFocused = focusState.isFocused
            }
            .focusable(interactionSource = interactionSource)
            .onKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_UP) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_DPAD_CENTER,
                        KeyEvent.KEYCODE_ENTER,
                        KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                            try {
                                view.playSoundEffect(SoundEffectConstants.CLICK)
                            } catch (_: Exception) {}
                            onClick()
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                try {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                } catch (_: Exception) {}
                onClick()
            }
    ) {
        content(isFocused)
    }
}
