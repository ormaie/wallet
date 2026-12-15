package com.gemwallet.android.features.wallet.presents.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.gemwallet.android.domains.asset.aggregates.AssetInfoDataAggregate
import com.gemwallet.android.features.wallet.presents.WalletAction
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.clipboard.rememberClipboard
import com.gemwallet.android.ui.components.list_item.AssetContextActions
import com.gemwallet.android.ui.components.list_item.ListItem
import com.gemwallet.android.ui.components.list_item.assetContextMenuItems
import com.gemwallet.android.ui.components.screen.ModalBottomSheet
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.icons.cachedDrawablePainter
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.smallIconSize
import com.gemwallet.android.ui.theme.space24
import uniffi.gemstone.GemHeaderActions

@Composable
internal fun WalletAssetsHeading(count: Int, showMenu: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = space24, end = paddingDefault, top = paddingSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(paddingSmall),
    ) {
        Text(
            text = stringResource(R.string.assets_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Surface(shape = CircleShape, color = colors.onSurface.copy(alpha = .07f), contentColor = colors.onSurface) {
            Text(count.toString(), modifier = Modifier.padding(horizontal = paddingSmall), style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onClick, modifier = Modifier.testTag(if (showMenu) "walletActions" else "manage")) {
            Icon(
                imageVector = if (showMenu) AppIcons.MoreVert else AppIcons.Tune,
                contentDescription = stringResource(if (showMenu) R.string.wallet_quick_actions else R.string.wallet_manage_token_list),
                modifier = Modifier.rotate(if (showMenu) 90f else 0f),
            )
        }
    }
}

@Composable
internal fun WalletActionsSheet(isVisible: Boolean, buttons: GemHeaderActions.Buttons, onDismiss: () -> Unit, onAction: (WalletAction.Navigation) -> Unit) {
    ModalBottomSheet(isVisible = isVisible, onDismissRequest = onDismiss, title = stringResource(R.string.wallet_quick_actions)) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = paddingDefault)) {
            WalletButtons(buttons) {
                onDismiss()
                onAction(it)
            }
            ListItem(
                modifier = Modifier.testTag("manage").clickable {
                    onDismiss()
                    onAction(WalletAction.Manage)
                },
                listPosition = ListPosition.Single,
                leading = { Icon(AppIcons.Tune, null) },
                title = { Text(stringResource(R.string.wallet_manage_token_list)) },
                trailing = { Icon(AppIcons.KeyboardArrowRight, null) },
            )
        }
    }
}

@Composable
internal fun WalletAssetSheet(
    item: AssetInfoDataAggregate,
    actions: AssetContextActions,
    buttons: GemHeaderActions.Buttons?,
    onDismiss: () -> Unit,
    onAction: (WalletAction.Navigation) -> Unit,
) {
    val clipboard = rememberClipboard()
    val options = remember(clipboard, item.id, item.accountAddress, item.pinned, actions) {
        assetContextMenuItems(clipboard, item.id, item.accountAddress, item.pinned, true, actions)
    }
    ModalBottomSheet(isVisible = true, onDismissRequest = onDismiss, title = item.row.title) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = paddingDefault)) {
            if (buttons != null) {
                WalletButtons(buttons) {
                    onDismiss()
                    onAction(it)
                }
            }
            options.forEachIndexed { index, option ->
                ListItem(
                    modifier = Modifier.clickable {
                        onDismiss()
                        option.onClick()
                    },
                    listPosition = ListPosition.getPosition(index, options.size),
                    leading = { Icon(cachedDrawablePainter(option.iconRes), null, Modifier.size(smallIconSize)) },
                    title = { Text(stringResource(option.titleRes)) },
                )
            }
        }
    }
}
