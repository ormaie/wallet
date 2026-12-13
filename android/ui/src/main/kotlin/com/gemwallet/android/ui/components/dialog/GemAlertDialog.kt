package com.gemwallet.android.ui.components.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gemwallet.android.ui.theme.hairlineThickness
import com.gemwallet.android.ui.theme.isLightSurface
import com.gemwallet.android.ui.theme.mainActionHeight
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingMiddle
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.space24
import com.gemwallet.android.ui.theme.space8

private val dialogMaxWidth = 320.dp
private val dialogCorner = 20.dp

class GemAlertAction(val label: String, val destructive: Boolean = false, val onClick: () -> Unit)

@Composable
fun GemAlertDialog(
    message: String,
    confirm: GemAlertAction,
    onDismissRequest: (() -> Unit)?,
    title: String? = null,
    secondary: GemAlertAction? = null,
    link: GemAlertAction? = null,
) {
    val dismissible = onDismissRequest != null
    Dialog(
        onDismissRequest = { onDismissRequest?.invoke() },
        properties = DialogProperties(
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = dismissible,
            usePlatformDefaultWidth = false,
        ),
    ) {
        val colors = MaterialTheme.colorScheme
        Surface(
            modifier = Modifier.padding(paddingDefault).widthIn(max = dialogMaxWidth).fillMaxWidth(),
            shape = RoundedCornerShape(dialogCorner),
            color = if (colors.isLightSurface) colors.background else colors.surfaceContainerHighest,
            shadowElevation = space8,
        ) {
            Column {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(space24),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(space8),
                ) {
                    if (title != null) {
                        Text(
                            text = title,
                            modifier = Modifier.semantics { heading() },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center,
                    )
                    if (link != null) {
                        ActionButton(link, Modifier.fillMaxWidth())
                    }
                }
                HorizontalDivider(thickness = hairlineThickness)
                DialogActions(confirm, secondary)
            }
        }
    }
}

@Composable
private fun DialogActions(confirm: GemAlertAction, secondary: GemAlertAction?) {
    if (secondary == null) {
        ActionButton(confirm, Modifier.fillMaxWidth())
        return
    }

    BoxWithConstraints {
        val measurer = rememberTextMeasurer()
        val style = MaterialTheme.typography.titleMedium
        val available = with(LocalDensity.current) {
            (constraints.maxWidth - hairlineThickness.roundToPx()) / 2 - paddingMiddle.roundToPx() * 2
        }
        val stacked = listOf(secondary, confirm).any {
            measurer.measure(it.label, style, softWrap = false).size.width > available
        }
        if (stacked) {
            Column {
                ActionButton(secondary, Modifier.fillMaxWidth())
                HorizontalDivider(thickness = hairlineThickness)
                ActionButton(confirm, Modifier.fillMaxWidth())
            }
        } else {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                ActionButton(secondary, Modifier.weight(1f).fillMaxHeight())
                VerticalDivider(thickness = hairlineThickness)
                ActionButton(confirm, Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
}

@Composable
private fun ActionButton(action: GemAlertAction, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val color = when {
        action.destructive && colors.isLightSurface -> Color(0xFFD92D20)
        action.destructive -> Color(0xFFFF7773)
        colors.isLightSurface -> colors.primary
        else -> Color(0xFF78A5FF)
    }
    Box(
        modifier = modifier
            .heightIn(min = mainActionHeight)
            .clickable(role = Role.Button, onClick = action.onClick)
            .padding(horizontal = paddingMiddle, vertical = paddingSmall),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = action.label,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            textAlign = TextAlign.Center,
        )
    }
}
