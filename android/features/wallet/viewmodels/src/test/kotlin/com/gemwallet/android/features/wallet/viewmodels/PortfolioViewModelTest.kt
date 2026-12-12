package com.gemwallet.android.features.wallet.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemwallet.android.application.session.cases.GetSession
import com.gemwallet.android.ext.toGem
import com.gemwallet.android.model.Session
import com.gemwallet.android.testkit.MainDispatcherRule
import com.gemwallet.android.testkit.mockPortfolioChartData
import com.gemwallet.android.testkit.mockPortfolioData
import com.gemwallet.android.testkit.mockSession
import com.wallet.core.primitives.ChartPeriod
import com.wallet.core.primitives.ChartValuePercentage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.job
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import uniffi.gemstone.ChartDateValue
import uniffi.gemstone.GemChartPhase
import uniffi.gemstone.GemListRow
import uniffi.gemstone.GemListRowTitle
import uniffi.gemstone.GemLoadState
import uniffi.gemstone.GemPortfolioResult
import uniffi.gemstone.GemServiceException
import uniffi.gemstone.PortfolioData
import uniffi.gemstone.PortfolioStatistic
import uniffi.gemstone.portfolioSession
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalCoroutinesApi::class)
class PortfolioViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private val session = mockSession()
    private val sessionFlow = MutableStateFlow<Session?>(session)
    private val viewModels = mutableListOf<ViewModel>()

    private val getSession = mockk<GetSession> {
        every { this@mockk.invoke() } returns sessionFlow
    }
    private val service = mockk<uniffi.gemstone.GemPortfolioServiceInterface>()
    private val allPeriods = portfolioSession().viewState().periods

    private fun stubPortfolio(period: ChartPeriod, data: PortfolioData) {
        coEvery {
            service.refresh(any(), match { request -> request.period == period.toGem() })
        } answers { GemPortfolioResult(request = secondArg(), state = GemLoadState.Data, data = data) }
    }

    @After
    fun tearDown() {
        viewModels.forEach { viewModel ->
            val job = viewModel.viewModelScope.coroutineContext.job
            job.cancel()
            while (!job.isCompleted) {
                testDispatcher.scheduler.advanceUntilIdle()
            }
        }
        viewModels.clear()
    }

    @Test
    fun `renders chart when portfolio has values`() = runTest(testDispatcher) {
        val values = listOf(10.0, 12.0, 14.0).mapIndexed { index, value -> ChartDateValue(date = TimeUnit.SECONDS.toMillis(index + 1L), value = value) }
        stubPortfolio(ChartPeriod.All, mockPortfolioData(charts = listOf(mockPortfolioChartData(values = values)), availablePeriods = allPeriods))

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(3, (viewModel.uiState.value.chartUIState.phase as? GemChartPhase.Data)?.data?.values?.size)
    }

    @Test
    fun `initial request uses all period by default`() = runTest(testDispatcher) {
        val values = listOf(1.0, 2.0).mapIndexed { index, value -> ChartDateValue(date = TimeUnit.SECONDS.toMillis(index + 1L), value = value) }
        stubPortfolio(ChartPeriod.All, mockPortfolioData(charts = listOf(mockPortfolioChartData(values = values)), availablePeriods = allPeriods))

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(ChartPeriod.All, viewModel.uiState.value.chartUIState.period)
        coVerify(exactly = 1) {
            service.refresh(session.wallet.toGem(), match { it.period == ChartPeriod.All.toGem() })
        }
    }

    @Test
    fun `selecting period updates state and refetches`() = runTest(testDispatcher) {
        val allValues = listOf(1.0, 2.0).mapIndexed { index, value -> ChartDateValue(date = TimeUnit.SECONDS.toMillis(index + 1L), value = value) }
        val monthValues = listOf(1.0, 2.0, 3.0).mapIndexed { index, value -> ChartDateValue(date = TimeUnit.SECONDS.toMillis(index + 1L), value = value) }
        stubPortfolio(ChartPeriod.All, mockPortfolioData(charts = listOf(mockPortfolioChartData(values = allValues)), availablePeriods = allPeriods))
        stubPortfolio(ChartPeriod.Month, mockPortfolioData(charts = listOf(mockPortfolioChartData(values = monthValues)), availablePeriods = allPeriods))
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(2, (viewModel.uiState.value.chartUIState.phase as? GemChartPhase.Data)?.data?.values?.size)

        viewModel.setPeriod(ChartPeriod.Month)
        advanceUntilIdle()

        val state = viewModel.uiState.value.chartUIState
        assertEquals(ChartPeriod.Month, state.period)
        assertEquals(3, (state.phase as? GemChartPhase.Data)?.data?.values?.size)
        coVerifyOrder {
            service.refresh(any(), match { it.period == ChartPeriod.All.toGem() })
            service.refresh(any(), match { it.period == ChartPeriod.Month.toGem() })
        }
        coVerify(exactly = 2) { service.refresh(any(), any()) }
    }

    @Test
    fun `a failed portfolio request shows no data and only being offline shows an error`() = runTest(testDispatcher) {
        coEvery { service.refresh(any(), any()) } answers {
            GemPortfolioResult(request = secondArg(), state = GemLoadState.Error(GemServiceException.Gateway("network down")), data = null)
        }
        val failed = createViewModel()
        advanceUntilIdle()

        assertEquals(GemChartPhase.NoData, failed.uiState.value.chartUIState.phase)

        coEvery { service.refresh(any(), any()) } answers {
            GemPortfolioResult(request = secondArg(), state = GemLoadState.Error(GemServiceException.Offline()), data = null)
        }
        val offline = createViewModel()
        advanceUntilIdle()

        assertTrue(offline.uiState.value.chartUIState.phase is GemChartPhase.Failed)
    }

    @Test
    fun `a refresh after a failed load asks again and stops the spinner`() = runTest(testDispatcher) {
        coEvery { service.refresh(any(), any()) } answers {
            GemPortfolioResult(request = secondArg(), state = GemLoadState.Error(GemServiceException.Offline()), data = null)
        }
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.refresh()
        advanceUntilIdle()

        coVerify(exactly = 2) { service.refresh(any(), any()) }
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    @Test
    fun `flat chart without variation is empty`() = runTest(testDispatcher) {
        val values = listOf(5.0, 5.0, 5.0).mapIndexed { index, value -> ChartDateValue(date = TimeUnit.SECONDS.toMillis(index + 1L), value = value) }
        stubPortfolio(ChartPeriod.All, mockPortfolioData(charts = listOf(mockPortfolioChartData(values = values)), availablePeriods = allPeriods))

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(GemChartPhase.NoData, viewModel.uiState.value.chartUIState.phase)
    }

    @Test
    fun `exposes all time statistics from portfolio`() = runTest(testDispatcher) {
        val values = listOf(1.0, 2.0).mapIndexed { index, value -> ChartDateValue(date = TimeUnit.SECONDS.toMillis(index + 1L), value = value) }
        val allTimeHigh = ChartValuePercentage(date = 1L, value = 99f, percentage = 5f).toGem()
        stubPortfolio(
            ChartPeriod.All,
            mockPortfolioData(charts = listOf(mockPortfolioChartData(values = values)), statistics = listOf(PortfolioStatistic.AllTimeHigh(allTimeHigh)), availablePeriods = allPeriods),
        )

        val viewModel = createViewModel()
        advanceUntilIdle()

        val row = viewModel.uiState.value.statistics.single()
        assertTrue(row is GemListRow.AllTime && row.title == GemListRowTitle.ALL_TIME_HIGH)
        assertEquals(5.0, (row as GemListRow.AllTime).change.value, 0.0)
        assertEquals(99.0, row.value.value, 0.0)
    }

    private fun createViewModel() = PortfolioViewModel(
        service = service,
        getSession = getSession,
        observeRefreshInterval = mockk(relaxed = true),
        ioDispatcher = testDispatcher,
    ).also(viewModels::add)
}
