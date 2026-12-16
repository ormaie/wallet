package com.gemwallet.android.features.nft.presents.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.gemwallet.android.ui.components.GemDropdownMenu
import com.gemwallet.android.ui.components.GemDropdownMenuDivider
import com.gemwallet.android.ui.components.GemDropdownMenuGroupDivider
import com.gemwallet.android.ui.components.GemDropdownMenuItem
import com.gemwallet.android.ui.components.list_head.AmountHeadAction
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.localization.stringRes
import com.gemwallet.android.ui.theme.paddingDefault
import uniffi.gemstone.GemCollectibleAction
import uniffi.gemstone.GemCollectibleMenuRow
import uniffi.gemstone.GemHeaderActions
import uniffi.gemstone.GemHeaderButtonAction

@Composable
fun NftHeaderActions(header: GemHeaderActions, actions: List<GemCollectibleMenuRow>, onSend: () -> Unit, onAction: (GemCollectibleAction) -> Unit) {
    var isMenuExpanded by remember { mutableStateOf(false) }
    val buttons = (header as? GemHeaderActions.Buttons)?.buttons.orEmpty()

    Row(
        modifier = Modifier.width(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(paddingDefault),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        buttons.forEach { button ->
            when (button.action) {
                GemHeaderButtonAction.CollectibleMenu -> Box(modifier = Modifier.weight(1f)) {
                    AmountHeadAction(button, Modifier.fillMaxWidth()) { isMenuExpanded = true }
                    GemDropdownMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false },
                    ) {
                        actions.forEachIndexed { index, item ->
                            if (index > 0) {
                                if (item.isDestructive != actions[index - 1].isDestructive) {
                                    GemDropdownMenuGroupDivider()
                                } else {
                                    GemDropdownMenuDivider()
                                }
                            }
                            GemDropdownMenuItem(
                                text = stringResource(item.action.stringRes()),
                                trailingIcon = item.action.icon(),
                                isDestructive = item.isDestructive,
                                onClick = {
                                    isMenuExpanded = false
                                    onAction(item.action)
                                },
                            )
                        }
                    }
                }

                is GemHeaderButtonAction.Send, is GemHeaderButtonAction.Receive, is GemHeaderButtonAction.Buy, is GemHeaderButtonAction.Swap,
                GemHeaderButtonAction.SendCollectible,
                -> AmountHeadAction(button, Modifier.weight(1f), onClick = onSend)
            }
        }
    }
}

@Composable
private fun GemCollectibleAction.icon(): ImageVector = when (this) {
    GemCollectibleAction.SAVE_IMAGE -> AppIcons.Image
    GemCollectibleAction.SET_AVATAR -> AppIcons.Wallet
    GemCollectibleAction.REFRESH -> AppIcons.Refresh
    GemCollectibleAction.REPORT -> AppIcons.Warning
}
