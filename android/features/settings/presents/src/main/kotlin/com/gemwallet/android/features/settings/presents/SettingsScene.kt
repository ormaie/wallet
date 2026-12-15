package com.gemwallet.android.features.settings.presents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gemwallet.android.features.settings.viewmodels.models.settingsAction
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.RootTabPage
import com.gemwallet.android.ui.components.list_item.GemListRowView
import com.gemwallet.android.ui.components.list_item.rows
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.models.actions.SettingsAction
import com.gemwallet.android.ui.theme.compactIconSize
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingMiddle
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.space0
import com.gemwallet.android.ui.theme.space2
import com.gemwallet.android.ui.theme.space24
import uniffi.gemstone.GemGroup

private val layoutPreviewHeight = 82.dp

@Composable
fun SettingsScene(
    sections: List<GemGroup>,
    onAction: (SettingsAction) -> Unit,
    scrollState: ScrollState,
    inlineActions: Boolean,
    onInlineActionsChange: (Boolean) -> Unit,
    bottomPadding: Dp = space0,
) {
    RootTabPage(title = stringResource(R.string.settings_title)) {
        Column(Modifier.fillMaxSize().verticalScroll(scrollState)) {
            ActionPlacementPicker(inlineActions, onInlineActionsChange)
            Spacer(Modifier.height(paddingSmall))
            sections.forEach { section ->
                section.rows.forEachIndexed { index, row ->
                    val action = row.settingsAction()
                    GemListRowView(
                        row = row,
                        listPosition = ListPosition.getPosition(index, section.rows.size),
                        modifier = if (action != null) Modifier.clickable { onAction(action) } else Modifier,
                    )
                }
            }
            Spacer(Modifier.height(bottomPadding + paddingDefault))
        }
    }
}

@Composable
internal fun ActionPlacementPicker(inlineActions: Boolean, onChange: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = stringResource(R.string.wallet_quick_actions),
        modifier = Modifier.padding(start = space24, top = paddingDefault, bottom = paddingMiddle),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = paddingDefault).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(paddingMiddle),
    ) {
        listOf(false, true).forEach { inline ->
            val selected = inlineActions == inline
            Surface(
                selected = selected,
                onClick = { if (!selected) onChange(inline) },
                modifier = Modifier.weight(1f).semantics { role = Role.RadioButton }
                    .testTag(if (inline) "actions_inline" else "actions_menu"),
                color = colors.background,
                contentColor = colors.onSurface,
                shape = RoundedCornerShape(paddingDefault),
                border = if (selected) BorderStroke(space2, colors.onSurface) else null,
            ) {
                Column(Modifier.padding(paddingMiddle), verticalArrangement = Arrangement.spacedBy(paddingSmall)) {
                    LayoutPreview(inline)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(if (inline) R.string.wallet_actions_inline else R.string.wallet_actions_menu),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        if (selected) Icon(AppIcons.Check, contentDescription = null, modifier = Modifier.size(compactIconSize))
                    }
                }
            }
        }
    }
}

@Composable
private fun LayoutPreview(inline: Boolean) {
    val colors = MaterialTheme.colorScheme
    Canvas(Modifier.fillMaxWidth().height(layoutPreviewHeight)) {
        val w = size.width
        val h = size.height
        val unit = minOf(w / 12, h / 8)
        val radius = CornerRadius(unit * .5f)
        drawRoundRect(colors.surface, cornerRadius = radius)
        drawRoundRect(colors.onSurface, Offset(w * .09f, h * .12f), Size(w * .43f, h * .12f), radius)
        if (inline) {
            repeat(4) { drawCircle(colors.background, unit * .88f, Offset(w * (.17f + .22f * it), h * .44f)) }
        } else {
            repeat(3) { drawCircle(colors.onSurface, unit * .15f, Offset(w * (.80f + .05f * it), h * .34f)) }
        }
        val y = h * (if (inline) .62f else .42f)
        drawRoundRect(colors.background, Offset(.07f * w, y), Size(.86f * w, h * .92f - y), radius)
        repeat(if (inline) 1 else 2) { index ->
            val cy = y + h * (.14f + .22f * index)
            drawCircle(colors.secondary, unit * .54f, Offset(.17f * w, cy))
            drawLine(colors.secondary, Offset(.28f * w, cy), Offset(.53f * w, cy), unit * .45f)
            drawLine(colors.secondary, Offset(.72f * w, cy), Offset(.86f * w, cy), unit * .45f)
        }
    }
}
