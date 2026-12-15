package com.gemwallet.android.features.settings.viewmodels.appearance

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.gemwallet.android.application.preferences.cases.HomeActionPreferences
import com.gemwallet.android.application.preferences.cases.ObservablePreferences
import com.gemwallet.android.testkit.MainDispatcherRule
import com.wallet.core.primitives.Appearance
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.job
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AppearanceViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private val appearanceFlow = MutableStateFlow(Appearance.System)
    private val inlineFlow = MutableStateFlow(false)
    private val preferences = mockk<ObservablePreferences>(relaxed = true) {
        every { appearance() } returns appearanceFlow
    }
    private val homeActions = mockk<HomeActionPreferences>(relaxed = true) {
        every { showInline } returns inlineFlow
    }

    private lateinit var viewModel: AppearanceViewModel

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.e(any(), any(), any()) } returns 0
        viewModel = AppearanceViewModel(
            preferences = preferences,
            homeActions = homeActions,
            ioDispatcher = testDispatcher,
        )
    }

    @After
    fun tearDown() = runTest(testDispatcher) {
        viewModel.viewModelScope.coroutineContext.job.cancelAndJoin()
        unmockkStatic(Log::class)
    }

    @Test
    fun `appearance reflects and updates stored preference`() = runTest(testDispatcher) {
        advanceUntilIdle()
        assertEquals(Appearance.System, viewModel.appearance.value)

        appearanceFlow.value = Appearance.Dark
        advanceUntilIdle()
        assertEquals(Appearance.Dark, viewModel.appearance.value)

        viewModel.setAppearance(Appearance.Light)
        advanceUntilIdle()

        verify(exactly = 1) { preferences.setAppearance(Appearance.Light) }
    }

    @Test
    fun `inline actions reflects and saves quick action placement`() = runTest(testDispatcher) {
        coEvery { homeActions.setInline(true) } returns Unit
        advanceUntilIdle()
        assertEquals(false, viewModel.inlineActions.value)

        inlineFlow.value = true
        advanceUntilIdle()
        assertEquals(true, viewModel.inlineActions.value)

        viewModel.setInlineActions(true)
        advanceUntilIdle()

        coVerify(exactly = 1) { homeActions.setInline(true) }
    }

    @Test
    fun `saving quick action placement ignores storage IO errors`() = runTest(testDispatcher) {
        coEvery { homeActions.setInline(true) } throws IOException("disk full")

        viewModel.setInlineActions(true)
        advanceUntilIdle()

        coVerify(exactly = 1) { homeActions.setInline(true) }
    }
}
