package com.gemwallet.android.ui.integration

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gemwallet.android.testkit.mockGemAssetItemRow
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.GemSwitch
import com.gemwallet.android.ui.components.list_item.AssetItemAction
import com.gemwallet.android.ui.components.list_item.AssetListItem
import com.gemwallet.android.ui.components.list_item.GemListRowView
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.theme.WalletTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import uniffi.gemstone.GemAssetItemTrailing
import uniffi.gemstone.GemListRow
import uniffi.gemstone.GemListRowIcon
import uniffi.gemstone.GemListRowTitle
import uniffi.gemstone.GemLocalizedText
import uniffi.gemstone.GemRowAction

@RunWith(AndroidJUnit4::class)
class GemSwitchTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun tapTogglesStateAndEmitsHapticFeedback() {
        var checked by mutableStateOf(false)
        val haptics = mutableListOf<HapticFeedbackType>()
        val recorder = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                haptics += hapticFeedbackType
            }
        }

        composeRule.setContent {
            WalletTheme {
                CompositionLocalProvider(LocalHapticFeedback provides recorder) {
                    GemSwitch(
                        checked = checked,
                        onCheckedChange = { checked = it },
                        modifier = Modifier
                            .testTag("switch")
                            .semantics { contentDescription = "Toggle" },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("switch")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .assertIsOff()
            .performClick()

        composeRule.onNodeWithTag("switch").assertIsOn().performClick()
        composeRule.onNodeWithTag("switch").assertIsOff()
        assertEquals(listOf(HapticFeedbackType.ContextClick, HapticFeedbackType.ContextClick), haptics)
    }

    @Test
    fun disabledSwitchIgnoresClicks() {
        var changed = false

        composeRule.setContent {
            WalletTheme {
                GemSwitch(
                    checked = true,
                    enabled = false,
                    onCheckedChange = { changed = true },
                    modifier = Modifier.testTag("disabled_switch"),
                )
            }
        }

        composeRule.onNodeWithTag("disabled_switch")
            .assertIsOn()
            .assertIsNotEnabled()
            .performClick()

        assertEquals(false, changed)
    }

    @Test
    fun assetToggleRowPreservesTestTagAndSwitchSemantics() {
        val actions = mutableListOf<AssetItemAction>()

        composeRule.setContent {
            WalletTheme {
                AssetListItem(
                    row = mockGemAssetItemRow(title = "Ethereum", trailing = GemAssetItemTrailing.Toggle(isOn = true)),
                    listPosition = ListPosition.Single,
                    onAction = { actions += it },
                )
            }
        }

        composeRule.onNodeWithTag("asset_toggle")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .assertIsOn()
            .performClick()

        assertEquals(listOf(AssetItemAction.Switch(false)), actions)
    }

    @Test
    fun listRowToggleInvokesCallbackWithRowAction() {
        val events = mutableListOf<Pair<GemRowAction, Boolean>>()

        composeRule.setContent {
            WalletTheme {
                GemListRowView(
                    row = GemListRow.Toggle(
                        label = GemLocalizedText.RowTitle(GemListRowTitle.HIDE_BALANCE),
                        icon = GemListRowIcon.NONE,
                        isOn = false,
                        action = GemRowAction.HideBalance,
                    ),
                    listPosition = ListPosition.Single,
                    onToggle = { action, value -> events += action to value },
                )
            }
        }

        val label = composeRule.activity.getString(R.string.settings_hide_balance)
        composeRule.onNodeWithContentDescription(label)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .assertIsOff()
            .performClick()

        assertEquals(listOf(GemRowAction.HideBalance to true), events)
    }
}
