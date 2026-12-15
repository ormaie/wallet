package com.gemwallet.android.ui.style

import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.list_item.ListItemImage
import com.gemwallet.android.ui.components.list_item.ListItemImageStyle
import com.gemwallet.android.ui.components.list_item.ListItemSymbol
import com.gemwallet.android.ui.components.list_item.ListItemTextStyle
import com.gemwallet.android.ui.localization.infoDescriptionRes
import org.junit.Assert.assertEquals
import org.junit.Test
import uniffi.gemstone.GemListRowIcon
import uniffi.gemstone.GemTransactionStateTone

class GemstoneStyleTest {
    @Test
    fun aRefundShowsTheErrorBadgeAndExplainsTheReturnedFunds() {
        assertEquals(R.drawable.transaction_state_error, GemTransactionStateTone.REFUNDED.badgeIconRes())
        assertEquals(R.string.info_transaction_refunded_description, GemTransactionStateTone.REFUNDED.infoDescriptionRes())
        assertEquals(R.drawable.transaction_state_success, GemTransactionStateTone.SUCCESS.badgeIconRes())
        assertEquals(R.string.info_transaction_success_description, GemTransactionStateTone.SUCCESS.infoDescriptionRes())
        assertEquals(R.drawable.transaction_state_pending, GemTransactionStateTone.PENDING.badgeIconRes())
        assertEquals(R.string.info_transaction_pending_description, GemTransactionStateTone.PENDING.infoDescriptionRes())
    }

    @Test
    fun settingsRowIconsMapToMonochromeGlyphSymbols() {
        val expected = listOf(
            GemListRowIcon.WALLETS to ListItemSymbol.SettingsWallets,
            GemListRowIcon.SECURITY to ListItemSymbol.SettingsSecurity,
            GemListRowIcon.NOTIFICATIONS to ListItemSymbol.SettingsNotifications,
            GemListRowIcon.PRICE_ALERTS to ListItemSymbol.SettingsPriceAlerts,
            GemListRowIcon.PREFERENCES to ListItemSymbol.SettingsPreferences,
            GemListRowIcon.WALLET_CONNECT to ListItemSymbol.SettingsWalletConnect,
            GemListRowIcon.ABOUT_US to ListItemSymbol.SettingsAboutUs,
            GemListRowIcon.DEVELOPER to ListItemSymbol.SettingsDeveloper,
            GemListRowIcon.CURRENCY to ListItemSymbol.SettingsCurrency,
            GemListRowIcon.LANGUAGE to ListItemSymbol.SettingsLanguage,
            GemListRowIcon.APPEARANCE to ListItemSymbol.SettingsAppearance,
            GemListRowIcon.NETWORKS to ListItemSymbol.SettingsNetworks,
            GemListRowIcon.CONTACTS to ListItemSymbol.SettingsContacts,
        )
        expected.forEach { (icon, symbol) ->
            assertEquals(
                ListItemImage.Symbol(
                    symbol = symbol,
                    tint = ListItemTextStyle.Body,
                    style = ListItemImageStyle.Glyph,
                ),
                icon.image(),
            )
        }
    }
}
