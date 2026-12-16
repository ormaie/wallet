package com.gemwallet.android.ui.integration

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gemwallet.android.ui.components.TabsBar
import com.gemwallet.android.ui.theme.WalletTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TabsBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun largeLabelsRemainSeparateAndSelectableInANarrowHeader() {
        var selected by mutableStateOf("价格")
        var lineHeight = 0f
        composeRule.setContent {
            val density = Density(LocalDensity.current.density, fontScale = 2f)
            CompositionLocalProvider(LocalDensity provides density) {
                WalletTheme(darkTheme = true) {
                    lineHeight = with(density) { MaterialTheme.typography.labelLarge.lineHeight.toPx() }
                    Box(Modifier.width(200.dp)) {
                        TabsBar(listOf("价格", "百分比"), selected, { selected = it }) { it }
                    }
                }
            }
        }

        val price = composeRule.onNodeWithText("价格").assertIsSelected()
        val percent = composeRule.onNodeWithText("百分比").assertIsDisplayed().assertIsNotSelected()
        val left = price.fetchSemanticsNode().boundsInRoot
        val right = percent.fetchSemanticsNode().boundsInRoot
        assertTrue(left.right <= right.left)
        assertTrue(right.height >= lineHeight)
        percent.performClick().assertIsSelected()
        price.assertIsNotSelected()
    }

    @Test
    fun scrollableSuggestionsReturnTheValueForTheTappedLabel() {
        val suggestions = listOf("100", "250", "500", "1000", "10000")
        var chosen = ""
        composeRule.setContent {
            WalletTheme {
                Box(Modifier.width(160.dp)) {
                    TabsBar(suggestions, "", { chosen = it }, scrollable = true, equalWidth = false) { it }
                }
            }
        }

        composeRule.onNodeWithText("10000").performScrollTo().assertIsDisplayed().performClick()
        assertEquals("10000", chosen)
    }
}
