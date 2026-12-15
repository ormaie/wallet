package com.gemwallet.android.features.wallet.presents.integration

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gemwallet.android.features.wallet.presents.WalletAction
import com.gemwallet.android.features.wallet.presents.components.WalletActionsSheet
import com.gemwallet.android.features.wallet.presents.components.WalletAssetsHeading
import com.gemwallet.android.features.wallet.presents.components.WalletButtons
import com.gemwallet.android.ui.components.RootTabTheme
import com.gemwallet.android.ui.theme.WalletTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import uniffi.gemstone.GemHeaderActions
import uniffi.gemstone.GemHeaderButton
import uniffi.gemstone.GemHeaderButtonAction
import uniffi.gemstone.GemHeaderButtonKind

@RunWith(AndroidJUnit4::class)
class WalletShortcutsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = GemHeaderActions.Buttons(
        listOf(
            GemHeaderButton(GemHeaderButtonKind.SEND, GemHeaderButtonAction.Send(null), isEnabled = false),
            GemHeaderButton(GemHeaderButtonKind.RECEIVE, GemHeaderButtonAction.Receive(null), isEnabled = true),
        ),
    )

    @Test
    fun menuOpensShortcutsAndDismissesAfterSelection() {
        var destination: WalletAction.Navigation? = null
        composeRule.setContent {
            WalletTheme {
                RootTabTheme {
                    var visible by remember { mutableStateOf(false) }
                    WalletAssetsHeading(count = 2, showMenu = true) { visible = true }
                    WalletActionsSheet(visible, actions, onDismiss = { visible = false }) { destination = it }
                }
            }
        }
        composeRule.onNodeWithTag("send_button").assertDoesNotExist()
        composeRule.onNodeWithTag("walletActions").performClick()
        composeRule.onNodeWithTag("send_button").assertIsNotEnabled()
        composeRule.onNodeWithTag("manage").assertExists()
        composeRule.onNodeWithTag("receive_button").performClick()
        composeRule.onNodeWithTag("receive_button").assertDoesNotExist()
        assertEquals(WalletAction.Receive, destination)
    }

    @Test
    fun inlineShortcutsKeepDisabledActionsAndDirectManagement() {
        var opened = false
        composeRule.setContent {
            WalletTheme {
                RootTabTheme {
                    Column {
                        WalletButtons(actions) {}
                        WalletAssetsHeading(count = 2, showMenu = false) { opened = true }
                    }
                }
            }
        }
        composeRule.onNodeWithTag("send_button").assertIsNotEnabled()
        composeRule.onNodeWithTag("walletActions").assertDoesNotExist()
        composeRule.onNodeWithTag("manage").performClick()
        composeRule.runOnIdle { assertEquals(true, opened) }
    }
}
