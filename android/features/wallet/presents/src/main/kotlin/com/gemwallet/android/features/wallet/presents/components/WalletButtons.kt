package com.gemwallet.android.features.wallet.presents.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gemwallet.android.ext.toAssetId
import com.gemwallet.android.features.wallet.presents.WalletAction
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.localization.stringRes
import com.gemwallet.android.ui.theme.alpha40
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingMiddle
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.smallIconSize
import com.gemwallet.android.ui.theme.space2
import uniffi.gemstone.GemHeaderActions
import uniffi.gemstone.GemHeaderButtonAction
import uniffi.gemstone.GemHeaderButtonKind

private val buttonSize = 56.dp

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
            val title = stringResource(button.kind.stringRes())
            val icon = when (button.kind) {
                GemHeaderButtonKind.SEND -> AppIcons.ArrowUpward
                GemHeaderButtonKind.RECEIVE -> AppIcons.ArrowDownward
                GemHeaderButtonKind.BUY -> AppIcons.Add
                GemHeaderButtonKind.SWAP -> AppIcons.Swap
                GemHeaderButtonKind.MORE -> AppIcons.MoreVert
            }
            val diagonal = button.kind == GemHeaderButtonKind.SEND || button.kind == GemHeaderButtonKind.RECEIVE
            Column(
                modifier = Modifier.weight(1f)
                    .clip(RoundedCornerShape(paddingDefault))
                    .clickable(enabled = button.isEnabled, role = Role.Button) { onAction(destination) }
                    .testTag("${button.kind.name.lowercase()}_button")
                    .alpha(if (button.isEnabled) 1f else alpha40)
                    .padding(vertical = space2),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(paddingSmall),
            ) {
                Surface(color = MaterialTheme.colorScheme.background, shape = CircleShape, shadowElevation = space2) {
                    Box(Modifier.size(buttonSize), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(smallIconSize).rotate(if (diagonal) 45f else 0f),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
