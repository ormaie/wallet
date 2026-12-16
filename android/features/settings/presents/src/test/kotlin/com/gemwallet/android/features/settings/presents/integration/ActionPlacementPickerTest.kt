package com.gemwallet.android.features.settings.presents.integration

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gemwallet.android.features.settings.presents.appearance.ActionPlacementPicker
import com.gemwallet.android.ui.theme.WalletTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
class ActionPlacementPickerTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(qualifiers = "ru-w320dp-h640dp")
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun compactCardsKeepTheirBoundsWhenTheSelectionMoves() {
        composeRule.setContent {
            WalletTheme(darkTheme = true) {
                var inline by remember { mutableStateOf(false) }
                Column { ActionPlacementPicker(inline) { inline = it } }
            }
        }

        val menu = composeRule.onNodeWithTag("actions_menu")
        val inline = composeRule.onNodeWithTag("actions_inline")
        val menuBounds = menu.fetchSemanticsNode().boundsInRoot
        val inlineBounds = inline.fetchSemanticsNode().boundsInRoot
        assertEquals(menuBounds.height, inlineBounds.height, 1f)
        inline.performClick().assertIsSelected()
        assertEquals(menuBounds, menu.fetchSemanticsNode().boundsInRoot)
        assertEquals(inlineBounds, inline.fetchSemanticsNode().boundsInRoot)
    }

    @Test
    fun selectingEitherPlacementClearsTheOther() {
        composeRule.setContent {
            WalletTheme {
                var inline by remember { mutableStateOf(false) }
                Column { ActionPlacementPicker(inline) { inline = it } }
            }
        }
        composeRule.onNodeWithTag("actions_menu").assertIsSelected()
        composeRule.onNodeWithTag("actions_inline").performClick().assertIsSelected()
        composeRule.onNodeWithTag("actions_menu").assertIsNotSelected().performClick().assertIsSelected()
        composeRule.onNodeWithTag("actions_inline").assertIsNotSelected()
    }
}
