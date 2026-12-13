package com.gemwallet.android.ui.integration

import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gemwallet.android.application.security.cases.ScreenPrivacy
import com.gemwallet.android.ui.DisableScreenShooting
import com.gemwallet.android.ui.LocalWindowPrivacy
import com.gemwallet.android.ui.WindowPrivacy
import com.gemwallet.android.ui.findActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DisableScreenShootingTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var leaving by mutableStateOf(true)
    private var entering by mutableStateOf(false)
    private lateinit var window: Window
    private lateinit var privacy: WindowPrivacy
    private lateinit var effective: ScreenPrivacy

    private val isSecure: Boolean
        get() {
            composeRule.waitForIdle()
            return window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0
        }

    private fun showScreens() {
        composeRule.setContent {
            window = requireNotNull(LocalContext.current.findActivity()).window
            privacy = remember { WindowPrivacy(window) { effective = it }.apply { update(ScreenPrivacy(false, false)) } }
            CompositionLocalProvider(LocalWindowPrivacy provides privacy) {
                if (leaving) DisableScreenShooting()
                if (entering) DisableScreenShooting()
            }
        }
    }

    @Test
    fun theWindowStaysSecureUntilTheLastSecretScreenLeaves() {
        showScreens()
        assertEquals(true, isSecure)
        assertEquals(true, effective.cover)

        entering = true
        assertEquals(true, isSecure)

        leaving = false
        assertEquals(true, isSecure)

        entering = false
        assertEquals(false, isSecure)
        assertEquals(false, effective.cover)
    }

    @Test
    fun leavingASecretRestoresTheCurrentGlobalRestriction() {
        showScreens()
        composeRule.runOnIdle { privacy.update(ScreenPrivacy(false, true)) }
        leaving = false
        assertEquals(true, isSecure)
        assertEquals(false, effective.cover)
        composeRule.runOnIdle { privacy.update(ScreenPrivacy(false, false)) }
        assertEquals(false, isSecure)
    }

    @Test
    fun legacyPreviewProtectionDoesNotBlockForegroundScreenshots() {
        leaving = false
        showScreens()
        composeRule.runOnIdle { privacy.update(ScreenPrivacy(true, false)) }
        assertEquals(false, isSecure)
        composeRule.runOnIdle { privacy.protectBackgroundSnapshot(true) }
        assertEquals(true, isSecure)
        composeRule.runOnIdle { privacy.protectBackgroundSnapshot(false) }
        assertEquals(false, isSecure)
    }
}
