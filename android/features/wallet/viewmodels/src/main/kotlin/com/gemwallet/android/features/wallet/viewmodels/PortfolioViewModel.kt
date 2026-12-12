package com.gemwallet.android.features.wallet.viewmodels

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemwallet.android.application.IoDispatcher
import com.gemwallet.android.application.connection.cases.ObserveRefreshInterval
import com.gemwallet.android.application.session.cases.GetSession
import com.gemwallet.android.ext.toGem
import com.gemwallet.android.ext.toPrimitives
import com.gemwallet.android.ui.models.ChartUIState
import com.wallet.core.primitives.ChartPeriod
import com.wallet.core.primitives.Wallet
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uniffi.gemstone.GemChartPhase
import uniffi.gemstone.GemListRow
import uniffi.gemstone.GemPortfolioPhase
import uniffi.gemstone.GemPortfolioServiceInterface
import uniffi.gemstone.GemPortfolioViewState
import uniffi.gemstone.GemRefreshKind
import uniffi.gemstone.portfolioSession
import javax.inject.Inject

@Immutable
data class PortfolioUiState(val statistics: List<GemListRow>, val isRefreshing: Boolean, val chartUIState: ChartUIState)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PortfolioViewModel @Inject internal constructor(
    private val service: GemPortfolioServiceInterface,
    getSession: GetSession,
    observeRefreshInterval: ObserveRefreshInterval,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val wallet = MutableStateFlow<Wallet?>(null)
    private val session = MutableStateFlow(portfolioSession())

    val uiState: StateFlow<PortfolioUiState> = session
        .map { it.viewState().uiState() }
        .flowOn(ioDispatcher)
        .stateIn(viewModelScope, SharingStarted.Eagerly, session.value.viewState().uiState())

    val refreshIntervalMillis = observeRefreshInterval.refreshIntervalMillis(GemRefreshKind.CHART)
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    init {
        viewModelScope.launch {
            getSession().filterNotNull().distinctUntilChangedBy { it.wallet.id.id to it.currency }.collect { current ->
                wallet.update { current.wallet }
                session.update { it.onSelectWallet(current.wallet.id.id, current.currency.toGem()) }
            }
        }
        viewModelScope.launch {
            session.distinctUntilChangedBy { it.request() to it.needsLoad() }
                .collectLatest { if (it.needsLoad()) load() }
        }
    }

    fun setPeriod(period: ChartPeriod) = session.update { it.onSelectPeriod(period.toGem()) }

    fun refresh() {
        session.update { it.onRefresh() }
    }

    fun onZoom(magnification: Float, anchor: Float) = session.update { it.onZoom(magnification.toDouble(), anchor.toDouble()) }

    fun onPan(fraction: Float) = session.update { it.onPan(fraction.toDouble()) }

    private suspend fun load() {
        val current = wallet.value ?: return
        val result = withContext(ioDispatcher) { service.refresh(current.toGem(), session.value.request()) }
        session.update { it.onResult(result) }
    }

    private fun GemPortfolioViewState.uiState(): PortfolioUiState = PortfolioUiState(
        statistics = statistics,
        isRefreshing = isRefreshing,
        chartUIState = ChartUIState(period = period.toPrimitives(), periods = periods.map { it.toPrimitives() }, phase = phase.chartPhase()),
    )

    private fun GemPortfolioPhase.chartPhase(): GemChartPhase = when (this) {
        GemPortfolioPhase.Loading -> GemChartPhase.Loading
        is GemPortfolioPhase.Data -> GemChartPhase.Data(chart)
        GemPortfolioPhase.NoData -> GemChartPhase.NoData
        is GemPortfolioPhase.Failed -> GemChartPhase.Failed(error)
    }
}
