package com.gemwallet.android.features.settings.presents.integration

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gemwallet.android.features.settings.presents.appearance.AppearanceAction
import com.gemwallet.android.features.settings.presents.appearance.AppearanceScene
import com.gemwallet.android.ui.theme.WalletTheme
import com.wallet.core.primitives.Appearance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppearanceSceneTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun changingQuickActionsAndThemeUpdatesStateAndCancelClosesScreen() {
        var latestAppearance = Appearance.System
        var latestInline = false
        var canceled = false

        composeRule.setContent {
            WalletTheme {
                var appearance by remember { mutableStateOf(Appearance.System) }
                var inline by remember { mutableStateOf(false) }
                AppearanceScene(
                    appearance = appearance,
                    inlineActions = inline,
                    onAction = { action ->
                        when (action) {
                            AppearanceAction.Cancel -> canceled = true

                            is AppearanceAction.SetAppearance -> {
                                appearance = action.appearance
                                latestAppearance = action.appearance
                            }

                            is AppearanceAction.SetInlineActions -> {
                                inline = action.enabled
                                latestInline = action.enabled
                            }
                        }
                    },
                )
            }
        }

        composeRule.onNodeWithTag("actions_menu").assertIsSelected()
        composeRule.onNodeWithTag("actions_inline").performClick().assertIsSelected()
        assertEquals(true, latestInline)

        composeRule.onNodeWithTag("theme_mode").performClick()
        composeRule.onNodeWithText("Dark").performClick()
        assertEquals(Appearance.Dark, latestAppearance)

        composeRule.onNodeWithContentDescription("Back").performClick()
        assertTrue(canceled)
    }
}
