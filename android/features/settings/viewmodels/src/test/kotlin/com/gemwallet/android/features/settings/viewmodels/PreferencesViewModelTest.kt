package com.gemwallet.android.features.settings.viewmodels

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.gemwallet.android.application.preferences.cases.ObservablePreferences
import com.gemwallet.android.application.session.cases.GetCurrentCurrency
import com.gemwallet.android.testkit.MainDispatcherRule
import com.gemwallet.android.testkit.mockGemGroup
import com.wallet.core.primitives.Appearance
import com.wallet.core.primitives.Currency
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import uniffi.gemstone.GemListItem
import uniffi.gemstone.GemListRow
import uniffi.gemstone.GemListRowIcon
import uniffi.gemstone.GemListRowTitle
import uniffi.gemstone.GemRowAction
import uniffi.gemstone.GemSettingsServiceInterface

@OptIn(ExperimentalCoroutinesApi::class)
class PreferencesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private val currency = MutableStateFlow(Currency.USD)
    private var sectionRequests = 0
    private val preferences = mockk<ObservablePreferences>(relaxed = true) {
        every { appearance() } returns MutableStateFlow(Appearance.System)
    }
    private val getCurrentCurrency = object : GetCurrentCurrency {
        override fun getCurrency() = currency
    }
    private val settingsService = mockk<GemSettingsServiceInterface>(relaxed = true) {
        every { preferencesSections(any(), any()) } answers {
            sectionRequests += 1
            listOf(
                mockGemGroup(items = listOf(GemListItem.Row(GemListRow.Link(GemListRowTitle.CURRENCY, null, GemListRowIcon.CURRENCY, GemRowAction.Currency)))),
            )
        }
    }

    private lateinit var viewModel: PreferencesViewModel

    @Before
    fun setUp() {
        viewModel = PreferencesViewModel(
            preferences,
            settingsService,
            getCurrentCurrency,
            ioDispatcher = testDispatcher,
            context = mockk<Context> { every { getString(any()) } returns "None" },
        )
    }

    @After
    fun tearDown() = runTest(testDispatcher) {
        viewModel.viewModelScope.coroutineContext.job.cancelAndJoin()
    }

    @Test
    fun `a new currency asks core for the sections again`() = runTest(testDispatcher) {
        viewModel.sections.first { it.isNotEmpty() }
        val requests = sectionRequests

        currency.value = Currency.GBP
        advanceUntilIdle()

        assertEquals(requests + 1, sectionRequests)
    }
}
