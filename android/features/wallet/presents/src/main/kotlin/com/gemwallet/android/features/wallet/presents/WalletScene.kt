@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.gemwallet.android.features.wallet.presents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.gemwallet.android.domains.asset.aggregates.AssetInfoDataAggregate
import com.gemwallet.android.features.assets.presents.banner.Banner
import com.gemwallet.android.features.nft.presents.CollectionsPreviewAction
import com.gemwallet.android.features.nft.presents.CollectionsPreviewSection
import com.gemwallet.android.features.wallet.presents.components.WalletActionsSheet
import com.gemwallet.android.features.wallet.presents.components.WalletAssetsHeading
import com.gemwallet.android.features.wallet.presents.components.WalletHeader
import com.gemwallet.android.features.wallet.presents.components.assets
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.screen.PullToRefreshBox
import com.gemwallet.android.ui.components.screen.SnackbarHost
import com.gemwallet.android.ui.open
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.space0
import com.gemwallet.android.ui.theme.space2
import com.wallet.core.primitives.AssetId
import uniffi.gemstone.GemAssetSectionKind
import uniffi.gemstone.GemHeaderActions
import uniffi.gemstone.GemNftEntry
import uniffi.gemstone.GemWalletBannerDestination
import uniffi.gemstone.GemWalletHomeViewState

private const val WalletHeaderItemKey = "assets_head"
private const val InAppUpdateBannerItemKey = "in_app_update_banner"
private const val BannersItemKey = "banners"
private const val ImportingItemKey = "importing"
private const val AssetsHeadingKey = "assets_heading"
private const val CollectionsSectionItemKey = "collections_section"
private const val AssetsListTag = "assets_list"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WalletScene(
    homeState: GemWalletHomeViewState?,
    collections: List<GemNftEntry>,
    isBalanceHidden: Boolean,
    importing: Boolean,
    pinnedAssets: List<AssetInfoDataAggregate>,
    unpinnedAssets: List<AssetInfoDataAggregate>,
    isRefreshing: Boolean,
    snackbar: SnackbarHostState,
    listState: LazyListState,
    inlineActions: Boolean,
    onAssetLongClick: (AssetId) -> Unit,
    bottomPadding: Dp = space0,
    onAction: (WalletAction) -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    val menu = (homeState?.header?.actions as? GemHeaderActions.Buttons)?.takeIf { !inlineActions && it.buttons.isNotEmpty() }
    var showMenu by rememberSaveable(menu != null, homeState?.walletRow?.name) { mutableStateOf(false) }
    if (menu != null) {
        WalletActionsSheet(showMenu, menu, onDismiss = { showMenu = false }, onAction = onAction)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            WalletTopBar(
                walletRow = homeState?.walletRow,
                onShowWallets = { onAction(WalletAction.ShowWallets) },
                onSearch = { onAction(WalletAction.Search) },
                onScan = { onAction(WalletAction.Scan) },
            )
        },
        snackbarHost = {
            Box(modifier = Modifier.padding(bottom = bottomPadding)) {
                SnackbarHost(snackbar)
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        PullToRefreshBox(
            modifier = Modifier.padding(top = it.calculateTopPadding()),
            isRefreshing = isRefreshing,
            onRefresh = { onAction(WalletAction.Refresh) },
        ) {
            val onAssetClick = remember<(AssetId) -> Unit>(onAction) { { onAction(WalletAction.OpenAsset(it)) } }
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .testTag(AssetsListTag),
                state = listState,
                contentPadding = PaddingValues(bottom = bottomPadding),
            ) {
                item(key = WalletHeaderItemKey, contentType = WalletHeaderItemKey) {
                    WalletHeader(
                        header = homeState?.header,
                        isBalanceHidden = isBalanceHidden,
                        inlineActions = inlineActions,
                        onAction = onAction,
                    )
                }
                item(key = InAppUpdateBannerItemKey, contentType = InAppUpdateBannerItemKey) {
                    InAppUpdateBanner()
                }
                homeState?.banner?.let { banner ->
                    item(key = BannersItemKey, contentType = BannersItemKey) {
                        Banner(
                            banner = banner.row,
                            destination = banner.destination,
                            onSelect = { destination ->
                                when (destination) {
                                    is GemWalletBannerDestination.Url -> uriHandler.open(context, destination.url)
                                }
                            },
                            onClose = { onAction(WalletAction.CloseBanner(it)) },
                            onBuy = { onAction(WalletAction.Buy) },
                            onReceive = { onAction(WalletAction.Receive) },
                        )
                    }
                }
                if (importing) {
                    item(key = ImportingItemKey, contentType = ImportingItemKey) {
                        Row(
                            modifier = Modifier.padding(paddingDefault),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(paddingSmall),
                        ) {
                            Text(
                                text = "${stringResource(R.string.common_loading)}…",
                            )
                            CircularWavyProgressIndicator(
                                modifier = Modifier.size(paddingDefault),
                                stroke = Stroke(
                                    width = with(LocalDensity.current) { space2.toPx() },
                                    cap = StrokeCap.Round,
                                ),
                                trackStroke = Stroke(
                                    width = with(LocalDensity.current) { space2.toPx() },
                                    cap = StrokeCap.Round,
                                ),
                            )
                        }
                    }
                }
                item(key = AssetsHeadingKey, contentType = AssetsHeadingKey) {
                    WalletAssetsHeading(count = pinnedAssets.size + unpinnedAssets.size, showMenu = menu != null) {
                        if (menu != null) showMenu = true else onAction(WalletAction.Manage)
                    }
                }
                assets(
                    items = pinnedAssets,
                    onAssetLongClick = onAssetLongClick,
                    group = GemAssetSectionKind.PINNED,
                    onAssetClick = onAssetClick,
                    isBalanceHidden = isBalanceHidden,
                )
                assets(
                    items = unpinnedAssets,
                    onAssetLongClick = onAssetLongClick,
                    group = GemAssetSectionKind.ASSETS,
                    onAssetClick = onAssetClick,
                    isBalanceHidden = isBalanceHidden,
                )
                if (homeState?.showCollections == true) {
                    item(key = CollectionsSectionItemKey, contentType = CollectionsSectionItemKey) {
                        CollectionsPreviewSection(
                            collections = collections,
                            onAction = { action ->
                                when (action) {
                                    CollectionsPreviewAction.OpenCollections -> onAction(WalletAction.OpenCollections)
                                    is CollectionsPreviewAction.OpenCollection -> onAction(WalletAction.OpenNftCollection(action.collectionId))
                                    is CollectionsPreviewAction.OpenAsset -> onAction(WalletAction.OpenNftAsset(action.assetId))
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
