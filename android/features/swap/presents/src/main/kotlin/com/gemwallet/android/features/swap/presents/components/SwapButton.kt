package com.gemwallet.android.features.swap.presents.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.gemwallet.android.ui.components.buttons.MainActionButton
import com.gemwallet.android.ui.localization.stringRes
import com.gemwallet.android.ui.models.buttonState
import com.wallet.core.primitives.AssetData
import uniffi.gemstone.GemSwapViewState

@Composable
internal fun SwapButton(viewState: GemSwapViewState, pay: AssetData?, onSwap: () -> Unit) {
    MainActionButton(
        title = stringResource(viewState.buttonAction.stringRes(), pay?.asset?.symbol.orEmpty()),
        state = viewState.buttonState.buttonState(),
        onClick = onSwap,
    )
}
