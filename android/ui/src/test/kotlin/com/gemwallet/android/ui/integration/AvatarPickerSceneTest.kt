package com.gemwallet.android.ui.integration

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gemwallet.android.ui.components.AvatarPickerScene
import com.gemwallet.android.ui.components.image.AvatarPreset
import com.gemwallet.android.ui.components.image.BoringAvatar
import com.gemwallet.android.ui.components.image.BoringAvatarPalette
import com.gemwallet.android.ui.components.image.BoringAvatarVariant
import com.gemwallet.android.ui.components.image.BoringPaletteMode
import com.gemwallet.android.ui.components.image.StoredAvatarInfo
import com.gemwallet.android.ui.components.image.StoredAvatarSelection
import com.gemwallet.android.ui.components.list_item.ListItemImage
import com.gemwallet.android.ui.theme.WalletTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE], qualifiers = "w411dp-h891dp")
class AvatarPickerSceneTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun walletModeSwitchesTabsScrollsPalettesAndSelectsAvatars() {
        val seed = "0x39B70628bf57Ee6b8CCA6b67C47da7934C1489DA"
        var selectedBoring: BoringAvatar? = null
        var selectedPreset: AvatarPreset? = null
        var removed = false

        composeRule.setContent {
            WalletTheme {
                AvatarPickerScene(
                    heroImage = ListItemImage.Initials("GW"),
                    previewTitle = "Main Wallet 1",
                    previewSubtitle = "Multi-Coin",
                    addressSeed = seed,
                    onClose = {},
                    onRemove = { removed = true },
                    onSelectBoring = { selectedBoring = it },
                    onSelectPreset = { selectedPreset = it },
                    nftContent = { Text(text = "NFT", modifier = Modifier.testTag("nft_body")) },
                )
            }
        }

        composeRule.onNodeWithTag("avatar_preview_title").assertIsDisplayed().assertTextEquals("Main Wallet 1")
        composeRule.onNodeWithTag("avatar_preview_subtitle").assertIsDisplayed().assertTextEquals("Multi-Coin")

        composeRule.onNodeWithTag("avatar_reset_action").assertIsDisplayed().performClick()
        assertEquals(true, removed)

        composeRule.onNodeWithTag("avatar_tab_unique").assertIsDisplayed()
        composeRule.onNodeWithTag("avatar_tab_presets").assertIsDisplayed()
        composeRule.onNodeWithTag("avatar_tab_nft").assertIsDisplayed()

        val obsidianTag = "avatar_boring_${BoringAvatarVariant.Bauhaus.name}_${BoringAvatarPalette.Obsidian.name}"
        composeRule.onNodeWithTag("avatar_boring_row_${BoringAvatarVariant.Bauhaus.name}")
            .performScrollToNode(hasTestTag(obsidianTag))
        composeRule.onNodeWithTag(obsidianTag).assertIsDisplayed().performClick()
        assertEquals(BoringAvatar(seed, BoringAvatarVariant.Bauhaus, BoringAvatarPalette.Obsidian), selectedBoring)

        val beforeUniqueBounds = composeRule.onNodeWithTag("avatar_tab_unique").getUnclippedBoundsInRoot()
        val beforeNftBounds = composeRule.onNodeWithTag("avatar_tab_nft").getUnclippedBoundsInRoot()

        composeRule.onNodeWithTag("avatar_tab_presets").performClick()
        composeRule.waitForIdle()
        assertEquals(beforeUniqueBounds, composeRule.onNodeWithTag("avatar_tab_unique").getUnclippedBoundsInRoot())
        assertEquals(beforeNftBounds, composeRule.onNodeWithTag("avatar_tab_nft").getUnclippedBoundsInRoot())
        composeRule.onNodeWithTag("avatar_preset_${AvatarPreset.GeoCobaltSplit.name}").assertIsDisplayed().performClick()
        assertEquals(AvatarPreset.GeoCobaltSplit, selectedPreset)

        composeRule.onNodeWithTag("avatar_tab_nft").performClick()
        composeRule.waitForIdle()
        assertEquals(beforeUniqueBounds, composeRule.onNodeWithTag("avatar_tab_unique").getUnclippedBoundsInRoot())
        assertEquals(beforeNftBounds, composeRule.onNodeWithTag("avatar_tab_nft").getUnclippedBoundsInRoot())
        composeRule.onNodeWithTag("nft_body").assertIsDisplayed()
    }

    @Test
    fun contactWithoutAddressShowsPresetsDirectlyWithoutTabs() {
        var selectedPreset: AvatarPreset? = null

        composeRule.setContent {
            WalletTheme {
                AvatarPickerScene(
                    heroImage = ListItemImage.Initials("AL"),
                    previewTitle = "Alice",
                    previewSubtitle = null,
                    addressSeed = null,
                    onClose = {},
                    onSelectBoring = {},
                    onSelectPreset = { selectedPreset = it },
                )
            }
        }

        composeRule.onNodeWithTag("avatar_preview_title").assertIsDisplayed().assertTextEquals("Alice")
        composeRule.onNodeWithTag("avatar_preview_subtitle").assertDoesNotExist()
        composeRule.onNodeWithTag("avatar_tab_unique").assertDoesNotExist()
        composeRule.onNodeWithTag("avatar_preset_${AvatarPreset.GeoMonochrome.name}").assertIsDisplayed().performClick()
        assertEquals(AvatarPreset.GeoMonochrome, selectedPreset)
    }

    @Test
    fun preloadedStoredPresetStartsDirectlyOnPresetsTab() {
        composeRule.setContent {
            WalletTheme {
                AvatarPickerScene(
                    heroImage = ListItemImage.Stored("saved_preset.png"),
                    addressSeed = "0x39B70628bf57Ee6b8CCA6b67C47da7934C1489DA",
                    storedAvatarInfo = StoredAvatarInfo(
                        selection = StoredAvatarSelection.Preset(AvatarPreset.GeoVioletPrism),
                    ),
                    onClose = {},
                    onSelectBoring = {},
                    onSelectPreset = {},
                )
            }
        }

        composeRule.onNodeWithTag("avatar_preset_${AvatarPreset.GeoVioletPrism.name}").assertIsDisplayed()
    }

    @Test
    fun preloadedStoredBoringScrollsSelectedPaletteIntoView() {
        val seed = "0x39B70628bf57Ee6b8CCA6b67C47da7934C1489DA"

        composeRule.setContent {
            WalletTheme {
                AvatarPickerScene(
                    heroImage = ListItemImage.Stored("saved_boring.png"),
                    addressSeed = seed,
                    storedAvatarInfo = StoredAvatarInfo(
                        selection = StoredAvatarSelection.Boring(
                            variant = BoringAvatarVariant.Bauhaus,
                            palette = BoringAvatarPalette.Emerald,
                            paletteMode = BoringPaletteMode.Emerald,
                        ),
                    ),
                    onClose = {},
                    onSelectBoring = {},
                    onSelectPreset = {},
                )
            }
        }

        composeRule.onNodeWithTag("avatar_boring_${BoringAvatarVariant.Bauhaus.name}_${BoringAvatarPalette.Emerald.name}")
            .assertIsDisplayed()
    }

    @Test
    fun tappingPartiallyVisibleBoringAvatarScrollsItFullyIntoView() {
        val seed = "0x39B70628bf57Ee6b8CCA6b67C47da7934C1489DA"
        val coralTag = "avatar_boring_${BoringAvatarVariant.Bauhaus.name}_${BoringAvatarPalette.Coral.name}"

        composeRule.setContent {
            WalletTheme {
                AvatarPickerScene(
                    heroImage = ListItemImage.Initials("GW"),
                    addressSeed = seed,
                    onClose = {},
                    onSelectBoring = {},
                    onSelectPreset = {},
                )
            }
        }

        val beforeRight = composeRule.onNodeWithTag(coralTag).getUnclippedBoundsInRoot().right
        composeRule.onNodeWithTag(coralTag).performClick()
        composeRule.waitForIdle()
        val afterRight = composeRule.onNodeWithTag(coralTag).getUnclippedBoundsInRoot().right
        assertTrue("Expected $afterRight < $beforeRight", afterRight < beforeRight)
    }
}
