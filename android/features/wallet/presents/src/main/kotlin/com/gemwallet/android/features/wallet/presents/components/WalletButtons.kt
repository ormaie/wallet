package com.gemwallet.android.features.wallet.presents.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.gemwallet.android.ext.toAssetId
import com.gemwallet.android.features.wallet.presents.WalletAction
import com.gemwallet.android.ui.components.list_head.AmountHeadAction
import com.gemwallet.android.ui.theme.paddingMiddle
import uniffi.gemstone.GemHeaderActions
import uniffi.gemstone.GemHeaderButtonAction
import uniffi.gemstone.GemHeaderButtonKind

internal fun GemHeaderButtonAction.destination(): WalletAction.Navigation? = when (this) {
    is GemHeaderButtonAction.Send -> if (assetId == null) WalletAction.Send else assetId?.toAssetId()?.let { WalletAction.SendAsset(it) }
    is GemHeaderButtonAction.Receive -> if (assetId == null) WalletAction.Receive else assetId?.toAssetId()?.let { WalletAction.ReceiveAsset(it) }
    is GemHeaderButtonAction.Buy -> if (assetId == null) WalletAction.Buy else assetId?.toAssetId()?.let { WalletAction.BuyAsset(it) }
    is GemHeaderButtonAction.Swap -> if (payAssetId == null) WalletAction.Swap else payAssetId?.toAssetId()?.let { WalletAction.SwapAsset(it, receiveAssetId?.toAssetId()) }
    GemHeaderButtonAction.SendCollectible, GemHeaderButtonAction.CollectibleMenu -> null
}

@Composable
internal fun WalletButtons(actions: GemHeaderActions.Buttons, onAction: (WalletAction.Navigation) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(paddingMiddle),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        actions.buttons.sortedBy { it.kind == GemHeaderButtonKind.BUY }.forEach { button ->
            val destination = button.action.destination() ?: return@forEach
            AmountHeadAction(button, Modifier.weight(1f)) { onAction(destination) }
        }
    }
}
