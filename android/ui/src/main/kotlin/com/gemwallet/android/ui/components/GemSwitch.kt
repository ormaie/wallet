package com.gemwallet.android.ui.components

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gemwallet.android.ui.theme.WalletTheme
import com.gemwallet.android.ui.theme.alpha40
import com.gemwallet.android.ui.theme.hairlineThickness
import com.gemwallet.android.ui.theme.isLightSurface
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.space2
import kotlin.math.roundToInt

private val switchTrackWidth = 51.dp
private val switchTrackHeight = 31.dp
private val switchThumbPadding = space2
private val switchThumbDiameter = switchTrackHeight - switchThumbPadding * 2
private val switchPressedThumbWidth = 32.dp
private val switchThumbShadowElevation = space2

private const val TRACK_COLOR_ANIMATION_MS = 220
private const val THUMB_PROGRESS_DAMPING = 0.78f
private const val ANIMATION_VISIBILITY_THRESHOLD = 0.001f
private const val LIGHT_THUMB_SHADOW_ALPHA = 0.22f
private const val DARK_THUMB_SHADOW_ALPHA = 0.45f
private const val LIGHT_THUMB_BORDER_ALPHA = 0.05f
private const val DARK_THUMB_BORDER_ALPHA = 0.12f

private val thumbProgressSpec = spring<Float>(
    dampingRatio = THUMB_PROGRESS_DAMPING,
    stiffness = Spring.StiffnessMedium,
    visibilityThreshold = ANIMATION_VISIBILITY_THRESHOLD,
)
private val thumbWidthSpec = spring<Dp>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMedium,
)

@Composable
fun GemSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isLight = MaterialTheme.colorScheme.isLightSurface

    val uncheckedTrackColor = if (isLight) {
        MaterialTheme.colorScheme.surfaceContainerHighest
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val trackColorState = animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else uncheckedTrackColor,
        animationSpec = tween(durationMillis = TRACK_COLOR_ANIMATION_MS),
        label = "gem_switch_track",
    )
    val thumbProgressState = animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = thumbProgressSpec,
        visibilityThreshold = ANIMATION_VISIBILITY_THRESHOLD,
        label = "gem_switch_progress",
    )
    val thumbWidthState = animateDpAsState(
        targetValue = if (isPressed && enabled) switchPressedThumbWidth else switchThumbDiameter,
        animationSpec = thumbWidthSpec,
        label = "gem_switch_thumb_width",
    )
    val thumbShadowColor = Color.Black.copy(
        alpha = if (isLight) LIGHT_THUMB_SHADOW_ALPHA else DARK_THUMB_SHADOW_ALPHA,
    )
    val thumbBorderColor = Color.Black.copy(
        alpha = if (isLight) LIGHT_THUMB_BORDER_ALPHA else DARK_THUMB_BORDER_ALPHA,
    )

    Box(
        modifier = modifier
            .size(width = switchTrackWidth, height = switchTrackHeight)
            .graphicsLayer { alpha = if (enabled) 1f else alpha40 }
            .clip(CircleShape)
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = { next ->
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onCheckedChange(next)
                },
            )
            .drawBehind { drawRect(trackColorState.value) },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layout { measurable, constraints ->
                    val trackWidthPx = constraints.maxWidth
                    val trackHeightPx = constraints.maxHeight
                    val paddingPx = switchThumbPadding.roundToPx()
                    val thumbHeightPx = switchThumbDiameter.roundToPx()
                    val thumbWidthPx = thumbWidthState.value.roundToPx()
                    val maxOffsetPx = (trackWidthPx - paddingPx * 2 - thumbWidthPx).coerceAtLeast(0)
                    val offsetX = (paddingPx + (maxOffsetPx * thumbProgressState.value).roundToInt())
                        .coerceIn(0, (trackWidthPx - thumbWidthPx).coerceAtLeast(0))
                    val offsetY = (trackHeightPx - thumbHeightPx) / 2
                    val placeable = measurable.measure(Constraints.fixed(thumbWidthPx, thumbHeightPx))
                    layout(trackWidthPx, trackHeightPx) {
                        placeable.placeRelative(x = offsetX, y = offsetY)
                    }
                }
                .shadow(
                    elevation = switchThumbShadowElevation,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = thumbShadowColor,
                    spotColor = thumbShadowColor,
                )
                .background(Color.White, CircleShape)
                .border(hairlineThickness, thumbBorderColor, CircleShape),
        )
    }
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewGemSwitch() {
    WalletTheme {
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingDefault),
            horizontalArrangement = Arrangement.spacedBy(paddingDefault),
        ) {
            GemSwitch(checked = true, onCheckedChange = {})
            GemSwitch(checked = false, onCheckedChange = {})
            GemSwitch(checked = true, enabled = false, onCheckedChange = {})
        }
    }
}
