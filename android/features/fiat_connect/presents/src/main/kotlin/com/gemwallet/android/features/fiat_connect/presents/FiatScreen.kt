package com.gemwallet.android.features.fiat_connect.presents

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gemwallet.android.ext.errorText
import com.gemwallet.android.features.fiat_connect.viewmodels.FiatViewModel
import com.gemwallet.android.ui.ObserveStartedState
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.InfoBottomSheet
import com.gemwallet.android.ui.components.TabsBar
import com.gemwallet.android.ui.components.infoSheet
import com.gemwallet.android.ui.components.screen.LoadingScene
import com.gemwallet.android.ui.components.screen.SceneTitle
import com.gemwallet.android.ui.components.screen.showSnackbar
import com.gemwallet.android.ui.localization.actionRes
import com.gemwallet.android.ui.localization.text
import com.gemwallet.android.ui.localization.titleRes
import com.gemwallet.android.ui.models.actions.CancelAction
import com.wallet.core.primitives.Asset
import com.wallet.core.primitives.FiatQuoteType
import kotlinx.coroutines.launch

@Composable
fun FiatScreen(cancelAction: CancelAction, onFiatTransactions: () -> Unit, viewModel: FiatViewModel = hiltViewModel()) {
    val infoSheet by viewModel.infoSheet.collectAsStateWithLifecycle()
    InfoBottomSheet(item = infoSheet?.infoSheet(), onClose = { viewModel.infoSheet.value = null })
    val type by viewModel.type.collectAsStateWithLifecycle()
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val asset by viewModel.assetInfoUIModel.collectAsStateWithLifecycle()
    val providers by viewModel.providers.collectAsStateWithLifecycle()
    val selectedProvider by viewModel.selectedProvider.collectAsStateWithLifecycle()
    val providerListItem by viewModel.providerListItem.collectAsStateWithLifecycle()
    val rateRow by viewModel.rateRow.collectAsStateWithLifecycle()
    val showsTypePicker by viewModel.showsTypePicker.collectAsStateWithLifecycle()

    ObserveStartedState(viewModel::setRefreshEnabled)

    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val title = stringResource(type.actionRes())
    val currentAssetInfo = asset ?: return LoadingScene(title = title, onCancel = { cancelAction() })
    val currentAsset = currentAssetInfo.asset

    FiatScene(
        asset = currentAsset,
        assetInfo = currentAssetInfo,
        snackbar = snackbar,
        viewState = viewState,
        type = type,
        providers = providers,
        selectedProvider = selectedProvider,
        providerListItem = providerListItem,
        rateRow = rateRow,
        amount = viewModel.amount,
        suggestedAmounts = viewModel.suggestedAmounts,
        titleContent = {
            FiatTitle(
                asset = currentAsset,
                type = type,
                showsTypePicker = showsTypePicker,
                onTypeClick = viewModel::setType,
            )
        },
    ) { action ->
        when (action) {
            is FiatAction.SelectAmount -> viewModel.selectAmount(action.amount)

            is FiatAction.SelectProvider -> viewModel.setProvider(action.provider)

            FiatAction.RetryQuote -> viewModel.retry()

            FiatAction.Continue -> scope.launch {
                viewModel.continueToProvider { uriHandler.openUri(it) }
                    .onFailure { snackbar.showSnackbar(it.errorText().text(context), R.drawable.ic_error) }
            }

            FiatAction.OpenTransactions -> onFiatTransactions()

            FiatAction.Cancel -> cancelAction()
        }
    }
}

@Composable
private fun FiatTitle(asset: Asset, type: FiatQuoteType, showsTypePicker: Boolean, onTypeClick: (FiatQuoteType) -> Unit) {
    if (showsTypePicker) {
        TabsBar(FiatQuoteType.entries, type, onTypeClick) { item ->
            stringResource(item.actionRes())
        }
    } else {
        SceneTitle(stringResource(type.titleRes(), asset.name))
    }
}
