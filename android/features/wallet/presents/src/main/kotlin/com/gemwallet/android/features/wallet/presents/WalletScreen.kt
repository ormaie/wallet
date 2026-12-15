package com.gemwallet.android.features.wallet.presents

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gemwallet.android.features.wallet.presents.components.WalletAssetSheet
import com.gemwallet.android.features.wallet.viewmodels.WalletViewModel
import com.gemwallet.android.ui.components.list_item.AssetContextActions
import com.gemwallet.android.ui.components.screen.ToastEffect
import com.gemwallet.android.ui.theme.space0
import com.wallet.core.primitives.AssetId
import uniffi.gemstone.GemHeaderActions

@Composable
fun WalletScreen(
    onAction: (WalletAction.Navigation) -> Unit,
    inlineActions: Boolean = false,
    onContentReady: () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    bottomPadding: Dp = space0,
    viewModel: WalletViewModel = hiltViewModel(),
) {
    val importing by viewModel.isLoadingAssets.collectAsStateWithLifecycle()
    val pinnedAssets by viewModel.pinnedAssets.collectAsStateWithLifecycle()
    val unpinnedAssets by viewModel.unpinnedAssets.collectAsStateWithLifecycle()
    val homeState by viewModel.homeState.collectAsStateWithLifecycle()
    val collections by viewModel.collections.collectAsStateWithLifecycle()
    val isBalanceHidden by viewModel.isBalanceHidden.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    val snackbar = remember { SnackbarHostState() }
    ToastEffect(viewModel.toastEvents, snackbar)

    val currentOnContentReady by rememberUpdatedState(onContentReady)
    LaunchedEffect(homeState != null) {
        if (homeState != null) currentOnContentReady()
    }

    val currentWalletId by viewModel.currentWalletId.collectAsStateWithLifecycle()
    var previousWalletId by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(currentWalletId) {
        val walletId = currentWalletId?.id ?: return@LaunchedEffect
        if (previousWalletId != null && previousWalletId != walletId) {
            listState.scrollToItem(0)
        }
        previousWalletId = walletId
    }

    val assetActions = remember(viewModel) {
        AssetContextActions(
            onTogglePin = viewModel::togglePin,
            onHide = viewModel::hideAsset,
        )
    }

    val walletId = currentWalletId?.id
    var selectedId by remember(walletId) { mutableStateOf<AssetId?>(null) }
    val selected = selectedId?.let { id ->
        pinnedAssets.firstOrNull { it.id == id } ?: unpinnedAssets.firstOrNull { it.id == id }
    }
    LaunchedEffect(selectedId, selected == null) {
        if (selected == null) selectedId = null
    }
    if (selected != null && walletId != null) {
        key(walletId, selected.id) {
            val flow = remember(viewModel) { viewModel.assetButtons(walletId, selected.id) }
            val available by flow.collectAsStateWithLifecycle(initialValue = null)
            WalletAssetSheet(
                item = selected,
                actions = assetActions,
                buttons = if (homeState?.header?.actions is GemHeaderActions.Buttons) available as? GemHeaderActions.Buttons else null,
                onDismiss = { selectedId = null },
                onAction = onAction,
            )
        }
    }

    WalletScene(
        homeState = homeState,
        collections = collections,
        isBalanceHidden = isBalanceHidden,
        importing = importing,
        pinnedAssets = pinnedAssets,
        unpinnedAssets = unpinnedAssets,
        isRefreshing = isRefreshing,
        snackbar = snackbar,
        listState = listState,
        inlineActions = inlineActions,
        onAssetLongClick = { selectedId = it },
        bottomPadding = bottomPadding,
    ) { action ->
        when (action) {
            WalletAction.Refresh -> viewModel.onRefresh()
            WalletAction.HideBalances -> viewModel.hideBalances()
            is WalletAction.CloseBanner -> viewModel.closeBanner(action.key)
            is WalletAction.Navigation -> onAction(action)
        }
    }
}
