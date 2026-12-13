package com.gemwallet.android

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PrivacyCoverTest {

    private var gemFocused = false
    private var gemLocked = false

    @Test
    fun leavingGemCoversAfterAMoment() = runTest {
        val cover = cover()

        cover.onFocusChanged(false)
        advanceTimeBy(100)
        assertFalse(cover.isCovered.value)

        advanceTimeBy(100)
        assertTrue(cover.isCovered.value)
    }

    @Test
    fun aGemWindowTakingFocusDoesNotCover() = runTest {
        val cover = cover()
        gemFocused = true

        cover.onFocusChanged(false)
        settle()

        assertFalse(cover.isCovered.value)
    }

    @Test
    fun regainingFocusUncoversAtOnce() = runTest {
        val cover = cover()
        cover.onFocusChanged(false)
        settle()

        cover.onFocusChanged(true)

        assertFalse(cover.isCovered.value)
    }

    @Test
    fun aGemPromptKeepsTheCoverDownUntilGemHasFocusAgain() = runTest {
        val cover = cover()

        cover.onPromptShown()
        cover.onFocusChanged(false)
        settle()
        cover.onPromptEnded()
        settle()
        assertFalse(cover.isCovered.value)

        cover.onFocusChanged(true)
        cover.onFocusChanged(false)
        settle()
        assertTrue(cover.isCovered.value)
    }

    @Test
    fun gemGainingFocusBeforeItsPromptAppearsKeepsTheCoverDown() = runTest {
        val cover = cover()
        cover.onFocusChanged(false)
        settle()

        cover.onPromptShown()
        cover.onFocusChanged(true)
        cover.onFocusChanged(false)
        settle()
        assertFalse(cover.isCovered.value)

        cover.onPromptEnded()
        cover.onFocusChanged(true)
        cover.onFocusChanged(false)
        settle()
        assertTrue(cover.isCovered.value)
    }

    @Test
    fun aPromptThatEndedBeforeLeavingDoesNotKeepTheCoverDown() = runTest {
        val cover = cover()

        cover.onPromptShown()
        cover.onPromptEnded()
        cover.onFocusChanged(false)
        settle()

        assertTrue(cover.isCovered.value)
    }

    @Test
    fun stoppingCoversAtOnceEvenDuringAPrompt() = runTest {
        val cover = cover()
        cover.onPromptShown()
        cover.onFocusChanged(false)

        cover.onStop()

        assertTrue(cover.isCovered.value)
    }

    @Test
    fun returningUncoversAtOnce() = runTest {
        val cover = cover()
        cover.onStop()

        cover.onReturn()

        assertFalse(cover.isCovered.value)
    }

    @Test
    fun returningCancelsACoverStillToCome() = runTest {
        val cover = cover()
        cover.onFocusChanged(false)

        cover.onReturn()
        settle()

        assertFalse(cover.isCovered.value)
    }

    @Test
    fun disabledCoverLeavesTheWindowVisible() = runTest {
        val cover = cover(enabled = false)

        cover.onFocusChanged(false)
        settle()
        cover.onStop()

        assertFalse(cover.isCovered.value)
    }

    @Test
    fun aLockedGemIsLeftToItsLockWindow() = runTest {
        val cover = cover()
        gemLocked = true

        cover.onFocusChanged(false)
        settle()
        cover.onStop()

        assertFalse(cover.isCovered.value)
    }

    @Test
    fun privacyChangesWhileAwayTakeEffectWithoutAnotherFocusEvent() = runTest {
        val cover = cover(enabled = false)
        cover.onFocusChanged(false)
        cover.isEnabled = true
        settle()
        assertTrue(cover.isCovered.value)
        cover.isEnabled = false
        assertFalse(cover.isCovered.value)
        cover.onStop()
        cover.isEnabled = true
        assertTrue(cover.isCovered.value)
    }

    private fun TestScope.cover(enabled: Boolean = true) = PrivacyCover(backgroundScope, { gemFocused }, { gemLocked }).also { it.isEnabled = enabled }

    private fun TestScope.settle() {
        advanceTimeBy(1_000)
        runCurrent()
    }
}
