package com.gemwallet.android.ui.components.list_head

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.DisplayText
import com.gemwallet.android.ui.components.HideToggle
import com.gemwallet.android.ui.components.InfoBottomSheet
import com.gemwallet.android.ui.components.NumericText
import com.gemwallet.android.ui.components.image.AssetIcon
import com.gemwallet.android.ui.components.image.IconWithBadge
import com.gemwallet.android.ui.components.infoSheet
import com.gemwallet.android.ui.components.isHidden
import com.gemwallet.android.ui.components.list_item.ListItemImage
import com.gemwallet.android.ui.components.list_item.ListItemTextStyle
import com.gemwallet.android.ui.components.list_item.color
import com.gemwallet.android.ui.components.mask
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.localization.stringRes
import com.gemwallet.android.ui.style.icon
import com.gemwallet.android.ui.style.iconRotation
import com.gemwallet.android.ui.theme.SceneSizing
import com.gemwallet.android.ui.theme.Spacer16
import com.gemwallet.android.ui.theme.Spacer8
import com.gemwallet.android.ui.theme.WalletTheme
import com.gemwallet.android.ui.theme.alpha40
import com.gemwallet.android.ui.theme.headerIconSize
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingHalfSmall
import com.gemwallet.android.ui.theme.paddingMiddle
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.smallIconSize
import com.gemwallet.android.ui.theme.space10
import com.gemwallet.android.ui.theme.space2
import com.gemwallet.android.ui.theme.tinyIconSize
import uniffi.gemstone.GemAssetIcon
import uniffi.gemstone.GemHeaderActions
import uniffi.gemstone.GemHeaderButton
import uniffi.gemstone.GemHeaderButtonAction
import uniffi.gemstone.GemHeaderButtonKind
import uniffi.gemstone.GemInfoTopic
import uniffi.gemstone.GemValueHeaderIcon

private val headerChangeTextHeight = 24.dp
private val headerButtonSize = 56.dp

@Composable
fun AmountListHead(
    amount: String,
    hideToggle: HideToggle? = null,
    equivalent: String? = null,
    icon: GemValueHeaderIcon? = null,
    changedValue: String? = null,
    changeStyle: ListItemTextStyle = ListItemTextStyle.Secondary,
    onClick: (() -> Unit)? = null,
    onSubtitleClick: (() -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
) {
    val hidden = hideToggle.isHidden
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                when {
                    onClick == null -> Modifier
                    icon == null -> Modifier.clickable(onClick = onClick)
                    else -> Modifier.headerClick(interactionSource, onClick)
                },
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = paddingDefault, end = paddingDefault, bottom = paddingSmall),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box {
                when (icon) {
                    is GemValueHeaderIcon.Asset -> HeaderIcon(icon.icon)
                    is GemValueHeaderIcon.Image -> IconWithBadge(image = ListItemImage.Url(icon.url, icon.placeholder), size = headerIconSize)
                    null -> Unit
                }
                if (onClick != null && icon != null) {
                    HeaderHighlight(interactionSource, CircleShape)
                }
            }

            icon?.let { Spacer16() }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(paddingHalfSmall),
            ) {
                DisplayText(
                    text = amount,
                    hideToggle = hideToggle,
                )
                if (!equivalent.isNullOrEmpty()) {
                    NumericText(
                        modifier = Modifier.fillMaxWidth(),
                        text = equivalent,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.secondary,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    )
                }
                changedValue?.let { value ->
                    val highlightColor = changeStyle.color()
                    val changeTextStyle = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Row(
                        modifier = Modifier
                            .then(
                                if (onSubtitleClick != null) {
                                    Modifier
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button, onClick = onSubtitleClick)
                                        .padding(horizontal = paddingSmall)
                                } else {
                                    Modifier
                                },
                            )
                            .heightIn(min = headerChangeTextHeight),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(space2),
                    ) {
                        NumericText(
                            text = hideToggle.mask(value),
                            color = highlightColor,
                            style = changeTextStyle,
                        )
                        if (onSubtitleClick != null) {
                            Icon(
                                imageVector = AppIcons.ShowChart,
                                tint = MaterialTheme.colorScheme.secondary,
                                contentDescription = null,
                                modifier = Modifier.size(tinyIconSize),
                            )
                        }
                    }
                }
            }
            if (actions != null) {
                Spacer(modifier = Modifier.size(space10))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    actions()
                }
            }
        }
    }
}

@Composable
fun HeaderIcon(icon: GemAssetIcon, iconSize: Dp = headerIconSize) {
    AssetIcon(icon, size = iconSize, badgeBackgroundColor = MaterialTheme.colorScheme.surface)
}

@Composable
fun AssetHeadActions(actions: GemHeaderActions, onAction: (GemHeaderButtonAction) -> Unit) {
    val buttons = when (actions) {
        GemHeaderActions.WatchOnly -> {
            AssetWatchOnly()
            return
        }

        is GemHeaderActions.Buttons -> actions.buttons
    }
    Row(
        modifier = Modifier.widthIn(max = SceneSizing.contentMaxWidth).fillMaxWidth(),
    ) {
        buttons.forEach { button ->
            AmountHeadAction(button, Modifier.weight(1f)) { onAction(button.action) }
        }
    }
}

@Composable
private fun AssetWatchOnly() {
    var showInfoSheet by rememberSaveable { mutableStateOf(false) }
    val openWatchWalletInfo = { showInfoSheet = true }
    Button(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("watchWalletBanner"),
        onClick = openWatchWalletInfo,
        enabled = true,
        shape = RoundedCornerShape(paddingDefault),
        colors = ButtonDefaults
            .buttonColors(
                contentColor = MaterialTheme.colorScheme.onSurface,
                containerColor = MaterialTheme.colorScheme.background,
            ),
        contentPadding = PaddingValues(
            horizontal = paddingDefault,
            vertical = paddingMiddle,
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = AppIcons.Visibility,
                contentDescription = null,
            )
            Spacer8()
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(id = R.string.wallet_watch_tooltip_title),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.W400,
            )
            Spacer8()
            IconButton(
                modifier = Modifier
                    .size(smallIconSize)
                    .testTag("watchWalletInfo"),
                onClick = openWatchWalletInfo,
            ) {
                Icon(
                    imageVector = AppIcons.InfoOutlined,
                    contentDescription = stringResource(R.string.common_learn_more),
                )
            }
        }
    }
    InfoBottomSheet(item = if (showInfoSheet) GemInfoTopic.WatchWallet.infoSheet() else null, onClose = { showInfoSheet = false })
}

@Composable
fun AmountHeadAction(button: GemHeaderButton, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(paddingDefault))
            .clickable(enabled = button.isEnabled, role = Role.Button, onClick = onClick)
            .testTag("${button.kind.name.lowercase()}_button")
            .alpha(if (button.isEnabled) 1f else alpha40)
            .padding(vertical = space2),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(paddingSmall),
    ) {
        Surface(color = MaterialTheme.colorScheme.background, shape = CircleShape, shadowElevation = space2) {
            Box(Modifier.size(headerButtonSize), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = button.kind.icon(),
                    contentDescription = null,
                    modifier = Modifier.size(smallIconSize).rotate(button.kind.iconRotation),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Text(
            text = stringResource(button.kind.stringRes()),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(locale = "ru", device = Devices.PIXEL)
@Preview(locale = "ru", device = Devices.PIXEL_8)
@Preview(locale = "ru", device = Devices.PIXEL_9)
@Composable
fun PreviewAssetHeadActions() {
    WalletTheme {
        AssetHeadActions(
            GemHeaderActions.Buttons(
                listOf(
                    GemHeaderButton(GemHeaderButtonKind.SEND, GemHeaderButtonAction.Send(null), isEnabled = true),
                    GemHeaderButton(GemHeaderButtonKind.RECEIVE, GemHeaderButtonAction.Receive(null), isEnabled = true),
                    GemHeaderButton(GemHeaderButtonKind.BUY, GemHeaderButtonAction.Buy(null), isEnabled = true),
                    GemHeaderButton(GemHeaderButtonKind.SWAP, GemHeaderButtonAction.Swap(null, null), isEnabled = true),
                ),
            ),
            onAction = {},
        )
    }
}
