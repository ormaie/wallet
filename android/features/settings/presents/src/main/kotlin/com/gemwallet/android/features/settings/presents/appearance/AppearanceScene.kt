package com.gemwallet.android.features.settings.presents.appearance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.list_item.ListItemDefaults
import com.gemwallet.android.ui.components.list_item.ListItemImage
import com.gemwallet.android.ui.components.list_item.ListItemModel
import com.gemwallet.android.ui.components.list_item.ListItemSymbol
import com.gemwallet.android.ui.components.list_item.OptionPickerRow
import com.gemwallet.android.ui.components.list_item.SubheaderItem
import com.gemwallet.android.ui.components.screen.Scene
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.localization.stringRes
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.style.icon
import com.gemwallet.android.ui.style.iconRotation
import com.gemwallet.android.ui.theme.compactIconSize
import com.gemwallet.android.ui.theme.hairlineThickness
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingMiddle
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.space2
import com.wallet.core.primitives.Appearance
import uniffi.gemstone.GemHeaderButtonKind

private val layoutPreviewHeight = 82.dp
private val previewActions = listOf(GemHeaderButtonKind.SEND, GemHeaderButtonKind.RECEIVE, GemHeaderButtonKind.SWAP, GemHeaderButtonKind.BUY)

@Composable
internal fun AppearanceScene(appearance: Appearance, inlineActions: Boolean, onAction: (AppearanceAction) -> Unit) {
    Scene(
        title = stringResource(id = R.string.settings_appearance_title),
        onClose = { onAction(AppearanceAction.Cancel) },
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            ActionPlacementPicker(
                inlineActions = inlineActions,
                onChange = { onAction(AppearanceAction.SetInlineActions(it)) },
            )
            Spacer(Modifier.height(paddingSmall))
            OptionPickerRow(
                model = ListItemModel(
                    title = stringResource(R.string.settings_appearance_theme),
                    subtitle = stringResource(appearance.stringRes()),
                    image = ListItemImage.Symbol(ListItemSymbol.SettingsTheme),
                ),
                listPosition = ListPosition.Single,
                current = appearance,
                options = Appearance.entries,
                label = { stringResource(it.stringRes()) },
                onSelect = { onAction(AppearanceAction.SetAppearance(it)) },
                modifier = Modifier.testTag("theme_mode"),
            )
        }
    }
}

@Composable
internal fun ActionPlacementPicker(inlineActions: Boolean, onChange: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    SubheaderItem(
        title = stringResource(R.string.wallet_quick_actions),
        modifier = Modifier.padding(top = paddingSmall, bottom = paddingMiddle),
    )
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(horizontal = ListItemDefaults.horizontalPadding).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(paddingMiddle),
    ) {
        listOf(false, true).forEach { inline ->
            val selected = inlineActions == inline
            Surface(
                selected = selected,
                onClick = { if (!selected) onChange(inline) },
                modifier = Modifier.weight(1f).fillMaxHeight().semantics { role = Role.RadioButton }
                    .testTag(if (inline) "actions_inline" else "actions_menu"),
                color = colors.background,
                contentColor = colors.onSurface,
                shape = RoundedCornerShape(paddingDefault),
                border = if (selected) BorderStroke(space2, colors.onSurface) else null,
            ) {
                Column(Modifier.padding(paddingMiddle), verticalArrangement = Arrangement.spacedBy(paddingSmall)) {
                    LayoutPreview(inline)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(paddingSmall)) {
                        Text(
                            text = stringResource(if (inline) R.string.wallet_actions_inline else R.string.wallet_actions_menu),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (selected) {
                            Icon(AppIcons.Check, contentDescription = null, modifier = Modifier.size(compactIconSize))
                        } else {
                            Spacer(Modifier.size(compactIconSize))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LayoutPreview(inline: Boolean) {
    val colors = MaterialTheme.colorScheme
    val tunePainter = rememberVectorPainter(AppIcons.Tune)
    val shortcuts = if (inline) previewActions.map { rememberVectorPainter(it.icon()) } else emptyList()
    Canvas(Modifier.fillMaxWidth().height(layoutPreviewHeight)) {
        val w = size.width
        val h = size.height
        val unit = minOf(w / 12, h / 8)
        val radius = CornerRadius(unit * .5f)
        drawRoundRect(colors.surface, cornerRadius = radius)
        drawRoundRect(colors.onSurface, Offset(w * .09f, h * .12f), Size(w * .43f, h * .12f), radius)
        if (inline) {
            shortcuts.forEachIndexed { index, painter ->
                val center = Offset(w * (.17f + .22f * index), h * .39f)
                drawCircle(colors.background, unit * .8f, center)
                val iconSize = unit
                rotate(previewActions[index].iconRotation, center) {
                    translate(center.x - iconSize / 2, center.y - iconSize / 2) {
                        with(painter) { draw(Size(iconSize, iconSize), colorFilter = ColorFilter.tint(colors.onSurface)) }
                    }
                }
            }
        }
        val headingY = h * (if (inline) .59f else .36f)
        val iconSize = unit * 1.2f
        drawRoundRect(colors.onSurface, Offset(w * .09f, headingY - unit * .22f), Size(w * .2f, unit * .44f), radius)
        translate(left = w * .93f - iconSize, top = headingY - iconSize / 2f) {
            with(tunePainter) {
                draw(Size(iconSize, iconSize), colorFilter = ColorFilter.tint(colors.onSurface))
            }
        }
        val y = headingY + h * .10f
        drawRoundRect(colors.background, Offset(.07f * w, y), Size(.86f * w, h * .92f - y), radius)
        val rowHeight = h * .23f
        if (!inline) {
            val dividerY = y + rowHeight
            drawLine(colors.outlineVariant, Offset(.07f * w, dividerY), Offset(.93f * w, dividerY), hairlineThickness.toPx())
        }
        repeat(if (inline) 1 else 2) { index ->
            val cy = y + rowHeight * (.5f + index)
            drawCircle(colors.secondary, unit * .54f, Offset(.17f * w, cy))
            drawLine(colors.secondary, Offset(.28f * w, cy), Offset(.53f * w, cy), unit * .45f)
            drawLine(colors.secondary, Offset(.72f * w, cy), Offset(.86f * w, cy), unit * .45f)
        }
    }
}
