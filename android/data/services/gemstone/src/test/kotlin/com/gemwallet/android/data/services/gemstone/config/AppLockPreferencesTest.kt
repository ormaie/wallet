package com.gemwallet.android.data.services.gemstone.config

import com.gemwallet.android.application.WalletPasswordProtection
import com.gemwallet.android.application.security.cases.ScreenPrivacy
import com.gemwallet.android.data.services.store.ConfigStore
import com.gemwallet.android.testkit.SecureStoreMock
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uniffi.gemstone.GemSecureStore

@OptIn(ExperimentalCoroutinesApi::class)
class AppLockPreferencesTest {

    private val configStore = mockk<ConfigStore>(relaxed = true)
    private val secureStore = mockk<GemSecureStore>(relaxed = true)
    private val passwordProtection = mockk<WalletPasswordProtection> { every { authenticationRequired() } returns false }

    @Test
    fun creatingItReadsNoSecureValue() {
        subject()

        verify(exactly = 0) { secureStore.get(any()) }
    }

    @Test
    fun authRequired_readsTheEncryptedValue() {
        every { secureStore.get("auth_required") } returns "true"
        every { configStore.getBoolean("auth", any()) } returns false

        assertTrue(subject().authRequired())
    }

    @Test
    fun authRequired_fallsBackToTheStoredFlagBeforeTheFirstWrite() {
        every { secureStore.get("auth_required") } returns null
        every { configStore.getBoolean("auth", any()) } returns true

        assertTrue(subject().authRequired())
    }

    @Test
    fun authRequired_isFalseWhenNeitherStoreHasIt() {
        every { secureStore.get("auth_required") } returns null
        every { configStore.getBoolean("auth", any()) } returns false

        assertFalse(subject().authRequired())
    }

    @Test
    fun lockChecksReadTheEncryptedValueOnce() {
        every { secureStore.get("auth_required") } returns "true"
        val subject = subject()

        assertTrue(subject.isLockEnabled())
        assertTrue(subject.authRequired())

        verify(exactly = 1) { secureStore.get("auth_required") }
    }

    @Test
    fun lockStaysEnabledForAProtectedPasswordKeysetWhenTheFlagWasTamperedOff() = runTest {
        every { secureStore.get("auth_required") } returns "false"
        every { passwordProtection.authenticationRequired() } returns true
        val subject = subject()

        assertTrue(subject.isLockEnabled())
        every { secureStore.get("privacy_cover") } returns null
        assertTrue(subject.screenPrivacy().first().cover)
    }

    @Test
    fun coverInheritsTheLockOnceAndSurvivesLaterLockChangesAndRestarts() = runTest {
        for (locked in listOf(true, false)) {
            val store = SecureStoreMock(mutableMapOf("auth_required" to locked.toString()))
            val subject = subject(store)
            assertEquals(ScreenPrivacy(locked, false), subject.screenPrivacy().first())
            subject.setAuthRequired(!locked)
            assertEquals(!locked, subject.isLockEnabled())
            assertEquals(ScreenPrivacy(locked, false), subject(store).screenPrivacy().first())
        }
    }

    @Test
    fun privacyChoicesSurviveRestartAndEitherOneHidesThePreview() = runTest {
        val store = SecureStoreMock()
        val subject = subject(store)
        for (cover in listOf(true, false)) {
            for (block in listOf(false, true)) {
                subject.setPrivacyCover(cover)
                subject.setBlockScreenshots(block)
                val stored = subject(store).screenPrivacy().first()
                assertEquals(ScreenPrivacy(cover, block), stored)
                assertEquals(cover || block, stored.hidePreview)
            }
        }
    }

    @Test
    fun lockInterval_readsTheEncryptedValue() = runTest {
        every { secureStore.get("lock_interval") } returns "7"
        val subject = subject()

        assertEquals(7, subject.lockInterval())
        assertEquals(7, subject.getLockInterval().first())
    }

    @Test
    fun setLockInterval_writesTheEncryptedValue() = runTest {
        every { secureStore.get("lock_interval") } returns "7"
        val subject = subject()

        subject.setLockInterval(5)

        verify { secureStore.set("lock_interval", "5") }
        assertEquals(5, subject.getLockInterval().first())
    }

    @Test
    fun setAuthRequired_writesTheEncryptedStore() {
        subject().setAuthRequired(true)

        verify { secureStore.set("auth_required", "true") }
        verify(exactly = 0) { configStore.putBoolean(any(), any()) }
    }

    private fun subject(store: GemSecureStore = secureStore) = AppLockPreferences(
        configStore = configStore,
        secureStore = store,
        passwordProtection = passwordProtection,
        ioDispatcher = UnconfinedTestDispatcher(),
    )
}
