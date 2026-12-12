package com.gemwallet.android.features.wallet.presents

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gemwallet.android.features.assets.presents.select.assetRows
import com.gemwallet.android.features.assets.presents.select.searchState
import com.gemwallet.android.features.wallet.viewmodels.AssetsResultsViewModel
import com.gemwallet.android.ui.components.list_item.AssetContextActions
import com.gemwallet.android.ui.components.list_item.AssetSectionHeaderItem
import com.gemwallet.android.ui.components.screen.PullToRefreshBox
import com.gemwallet.android.ui.components.screen.Scene
import com.gemwallet.android.ui.components.screen.ToastEffect
import com.wallet.core.primitives.Asset
import com.wallet.core.primitives.AssetId
import uniffi.gemstone.GemAssetSectionKind

@Composable
fun AssetsResultsScreen(onAction: (WalletSearchAction) -> Unit, viewModel: AssetsResultsViewModel = hiltViewModel()) {
    val pinned by viewModel.pinnedAssets.collectAsStateWithLifecycle()
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.refreshing.collectAsStateWithLifecycle()
    val longPressedAsset = remember { mutableStateOf<AssetId?>(null) }
    val snackbar = remember { SnackbarHostState() }
    ToastEffect(viewModel.toastEvents, snackbar)

    val onAssetClick: (Asset) -> Unit = {
        viewModel.openRecent(it)
        onAction(WalletSearchAction.OpenAsset(it))
    }
    val contextActions = remember(viewModel) {
        AssetContextActions(
            onTogglePin = viewModel::onTogglePin,
            onAddToWallet = viewModel::onAddToWallet,
        )
    }
    Scene(
        title = viewModel.title,
        snackbar = snackbar,
        onClose = { onAction(WalletSearchAction.Cancel) },
    ) {
        PullToRefreshBox(
            modifier = Modifier.fillMaxSize(),
            isRefreshing = isRefreshing,
            onRefresh = viewModel::refresh,
        ) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                if (state.showsPinned) {
                    item { AssetSectionHeaderItem(GemAssetSectionKind.PINNED) }
                    assetRows(
                        items = pinned,
                        keyPrefix = GemAssetSectionKind.PINNED.name,
                        onSelect = onAssetClick,
                        longPressedAsset = longPressedAsset,
                        contextActions = contextActions,
                    )
                }
                if (state.showsAssets) {
                    assetRows(
                        items = assets,
                        keyPrefix = GemAssetSectionKind.ASSETS.name,
                        onSelect = onAssetClick,
                        longPressedAsset = longPressedAsset,
                        contextActions = contextActions,
                    )
                }
                searchState(state.phase)
            }
        }
    }
}
