package com.gemwallet.android.ui.integration

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gemwallet.android.ui.components.dialog.GemAlertAction
import com.gemwallet.android.ui.components.dialog.GemAlertDialog
import com.gemwallet.android.ui.theme.WalletTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GemAlertDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun shortActionsShareTheRowAndRunOnlyTheirOwnCallbacks() {
        val events = mutableListOf<String>()
        composeRule.setContent {
            WalletTheme {
                GemAlertDialog(
                    title = "Warning",
                    message = "Review the quote.",
                    onDismissRequest = { events.add("dismiss") },
                    confirm = GemAlertAction("Continue", destructive = true) { events.add("continue") },
                    secondary = GemAlertAction("Cancel") { events.add("cancel") },
                    link = GemAlertAction("Learn more") { events.add("link") },
                )
            }
        }

        val cancel = composeRule.onNodeWithText("Cancel")
        val confirm = composeRule.onNodeWithText("Continue")
        val left = cancel.fetchSemanticsNode().boundsInRoot
        val right = confirm.fetchSemanticsNode().boundsInRoot
        assertEquals(left.top, right.top, 1f)
        assertEquals(left.width, right.width, 1f)
        composeRule.onNodeWithText("Learn more").performClick()
        cancel.performClick()
        confirm.performClick()
        assertEquals(listOf("link", "cancel", "continue"), events)
    }

    @Test
    fun longActionsStackAndStayVisibleWithAScrollableMessage() {
        val label = "Open application installation settings"
        composeRule.setContent {
            WalletTheme(darkTheme = true) {
                GemAlertDialog(
                    message = "A long message. ".repeat(200),
                    onDismissRequest = {},
                    confirm = GemAlertAction(label) {},
                    secondary = GemAlertAction("Cancel") {},
                )
            }
        }

        val cancel = composeRule.onNodeWithText("Cancel").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val confirm = composeRule.onNodeWithText(label).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue(cancel.bottom <= confirm.top)
    }

    @Test
    fun aRequiredUpdateOnlyOffersTheUpdateAction() {
        var updates = 0
        composeRule.setContent {
            WalletTheme {
                GemAlertDialog(
                    message = "Update required.",
                    onDismissRequest = null,
                    confirm = GemAlertAction("Update") { updates++ },
                )
            }
        }

        composeRule.onAllNodes(hasClickAction()).assertCountEquals(1)
        composeRule.onNodeWithText("Update").performClick()
        assertEquals(1, updates)
    }
}
