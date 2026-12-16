package com.gemwallet.android.features.wallet.presents.integration

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gemwallet.android.features.wallet.presents.WalletDetailAction
import com.gemwallet.android.features.wallet.presents.WalletDetailScene
import com.gemwallet.android.testkit.mockGemWalletDetails
import com.gemwallet.android.testkit.mockGemWalletRow
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.theme.WalletTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WalletDetailSceneTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var wallet by mutableStateOf(mockGemWalletDetails(row = mockGemWalletRow(name = "Main")))

    @Test
    fun cancellingTheDeletePromptLeavesTheWalletUntouched() {
        val actions = mutableListOf<WalletDetailAction>()
        val context = ApplicationProvider.getApplicationContext<Context>()
        composeRule.setContent {
            WalletTheme {
                WalletDetailScene(wallet = wallet, onAction = { actions.add(it) })
            }
        }

        composeRule.onNodeWithTag("delete").performScrollTo().performClick()
        composeRule.onNodeWithText(context.getString(R.string.common_cancel)).assertIsDisplayed().performClick()
        composeRule.onNodeWithText(context.getString(R.string.common_warning)).assertDoesNotExist()
        composeRule.onNodeWithTag("delete").assertIsDisplayed()
        assertTrue(actions.isEmpty())
    }

    @Test
    fun aSavedNameComingBackDoesNotOverwriteTheTypedName() {
        composeRule.setContent {
            WalletTheme {
                WalletDetailScene(wallet = wallet, onAction = {})
            }
        }
        composeRule.onNode(hasSetTextAction()).performTextInput(" wallet")

        wallet = mockGemWalletDetails(row = mockGemWalletRow(name = "Main w"))

        composeRule.onNode(hasSetTextAction()).assert(hasText("Main wallet"))
    }
}
