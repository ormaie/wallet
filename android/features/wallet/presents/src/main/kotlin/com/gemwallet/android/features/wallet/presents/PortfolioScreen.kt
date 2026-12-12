package com.gemwallet.android.features.wallet.presents

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gemwallet.android.features.wallet.viewmodels.PortfolioViewModel
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.RefreshOnTimer
import com.gemwallet.android.ui.components.chart.ChartSection
import com.gemwallet.android.ui.components.list_item.GemListRowView
import com.gemwallet.android.ui.components.list_item.SubheaderItem
import com.gemwallet.android.ui.components.list_item.property.itemsPositioned
import com.gemwallet.android.ui.components.screen.PullToRefreshBox
import com.gemwallet.android.ui.components.screen.Scene
import uniffi.gemstone.GemChartPhase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreen(onCancel: () -> Unit, viewModel: PortfolioViewModel = hiltViewModel()) {
    val refreshIntervalMillis by viewModel.refreshIntervalMillis.collectAsStateWithLifecycle()
    RefreshOnTimer(refreshIntervalMillis, viewModel::refresh)

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scene(
        titleContent = {
            Text(stringResource(R.string.wallet_portfolio_title))
        },
        onClose = onCancel,
    ) {
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = viewModel::refresh,
            containerColor = PullToRefreshDefaults.indicatorContainerColor,
        ) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item(key = "portfolio_chart", contentType = "portfolio_chart") {
                    ChartSection(
                        state = uiState.chartUIState,
                        onPeriodSelect = viewModel::setPeriod,
                        onZoom = viewModel::onZoom,
                        onPan = viewModel::onPan,
                    )
                }
                if (uiState.chartUIState.phase is GemChartPhase.Data || uiState.chartUIState.phase is GemChartPhase.NoData) {
                    if (uiState.statistics.isNotEmpty()) {
                        item(key = "portfolio_info_header", contentType = "subheader") { SubheaderItem(R.string.common_info) }
                        itemsPositioned(
                            items = uiState.statistics,
                            key = { index, _ -> "portfolio_stat_$index" },
                            contentType = { _, _ -> "portfolio_stat" },
                        ) { position, row -> GemListRowView(row = row, listPosition = position) }
                    }
                }
            }
        }
    }
}
