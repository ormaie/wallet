package com.gemwallet.android.features.wallet.presents

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.buttons.ToolbarIconButton
import com.gemwallet.android.ui.components.image.ListItemImageView
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.style.listItemImage
import com.gemwallet.android.ui.theme.listItemIconSize
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingMiddle
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.space2
import com.gemwallet.android.ui.theme.tinyIconSize
import uniffi.gemstone.GemWalletRow

private const val ScanActionTag = "assetsScanAction"
private const val SearchActionTag = "search"
private const val WalletBarTag = "walletBar"

@Composable
internal fun WalletTopBar(walletRow: GemWalletRow?, onShowWallets: () -> Unit, onSearch: () -> Unit, onScan: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = paddingDefault, vertical = paddingMiddle),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(paddingSmall),
    ) {
        Row(
            modifier = Modifier.weight(1f).clip(CircleShape).clickable(onClick = onShowWallets).testTag(WalletBarTag),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(paddingSmall),
        ) {
            if (walletRow != null) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.background, shadowElevation = space2) {
                    ListItemImageView(walletRow.listItemImage(), modifier = Modifier.padding(space2), size = listItemIconSize)
                }
            }
            Text(
                text = walletRow?.name.orEmpty(),
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(AppIcons.ExpandMore, null, Modifier.size(tinyIconSize), tint = MaterialTheme.colorScheme.secondary)
        }
        ToolbarIconButton(AppIcons.Search, stringResource(android.R.string.search_go), onSearch, Modifier.testTag(SearchActionTag))
        ToolbarIconButton(AppIcons.QrCodeScanner, stringResource(R.string.wallet_scan_qr_code), onScan, Modifier.testTag(ScanActionTag))
    }
}
