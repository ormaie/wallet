package com.gemwallet.android.features.swap.presents.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.dialog.GemAlertAction
import com.gemwallet.android.ui.components.dialog.GemAlertDialog
import com.gemwallet.android.ui.components.dialog.WarningHaptic
import com.gemwallet.android.ui.localization.string
import com.wallet.core.primitives.Asset
import uniffi.gemstone.GemSwapPriceImpactRow

@Composable
internal fun PriceImpactWarningDialog(isVisible: Boolean, priceImpact: GemSwapPriceImpactRow?, asset: Asset?, onDismiss: () -> Unit, onContinue: () -> Unit) {
    val warning = priceImpact?.warning
    if (!isVisible || warning == null || asset == null) {
        return
    }

    WarningHaptic()
    GemAlertDialog(
        title = stringResource(R.string.swap_price_impact_warning_title),
        message = warning.string(LocalContext.current),
        onDismissRequest = onDismiss,
        confirm = GemAlertAction(stringResource(R.string.common_continue), destructive = true) {
            onContinue()
            onDismiss()
        },
        secondary = GemAlertAction(stringResource(R.string.common_cancel), onClick = onDismiss),
    )
}
