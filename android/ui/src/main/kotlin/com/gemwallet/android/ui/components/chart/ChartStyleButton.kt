package com.gemwallet.android.ui.components.chart

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.gemwallet.android.ui.components.buttons.ToolbarIconButton
import com.gemwallet.android.ui.localization.stringRes
import com.gemwallet.android.ui.style.icon
import uniffi.gemstone.GemChartStyle

@Composable
fun ChartStyleButton(style: GemChartStyle, onClick: (GemChartStyle) -> Unit) {
    ToolbarIconButton(
        icon = style.icon(),
        label = stringResource(style.stringRes()),
        onClick = { onClick(style) },
        modifier = Modifier.testTag("chart_style_switch"),
    )
}
