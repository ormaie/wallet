package com.gemwallet.android.ui.integration

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.SearchBar
import com.gemwallet.android.ui.theme.WalletTheme
import com.gemwallet.android.ui.theme.actionIconSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SearchBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun largeTextFitsAndClearingRestoresTheHint() {
        val query = TextFieldState()
        var hint = ""
        var clear = ""
        composeRule.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 2f)) {
                WalletTheme {
                    hint = stringResource(android.R.string.search_go)
                    clear = stringResource(R.string.filter_clear)
                    SearchBar(query, modifier = Modifier.testTag("search"))
                }
            }
        }
        val field = composeRule.onNode(hasSetTextAction())
        val bounds = composeRule.onNodeWithTag("search").fetchSemanticsNode().boundsInRoot
        assertTrue("大字号搜索框高度为 $bounds", bounds.height > with(composeRule.density) { actionIconSize.toPx() })
        composeRule.onNodeWithText(hint).assertIsDisplayed()
        field.performTextInput("BTC")
        composeRule.onNodeWithContentDescription(clear).assertIsDisplayed().performClick()
        composeRule.onNodeWithText(hint).assertIsDisplayed()
        assertEquals("", query.text.toString())
    }
}
