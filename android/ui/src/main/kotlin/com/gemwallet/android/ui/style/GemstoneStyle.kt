package com.gemwallet.android.ui.style

import androidx.annotation.DrawableRes
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import com.gemwallet.android.domains.asset.iconChain
import com.gemwallet.android.ext.toChain
import com.gemwallet.android.ext.toPrimitives
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.buttons.secondaryActionButtonColors
import com.gemwallet.android.ui.components.empty.EmptyStateImage
import com.gemwallet.android.ui.components.fields.AmountSymbolPlacement
import com.gemwallet.android.ui.components.fields.AmountSymbolUIModel
import com.gemwallet.android.ui.components.image.listItemImage
import com.gemwallet.android.ui.components.list_item.ListItemImage
import com.gemwallet.android.ui.components.list_item.ListItemImageStyle
import com.gemwallet.android.ui.components.list_item.ListItemSymbol
import com.gemwallet.android.ui.components.list_item.ListItemTextStyle
import com.gemwallet.android.ui.components.list_item.SwapProgressMarkerUIModel
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.theme.pendingColor
import com.wallet.core.primitives.Chain
import com.wallet.core.primitives.Currency
import uniffi.gemstone.GemAcquireOption
import uniffi.gemstone.GemAmountField
import uniffi.gemstone.GemAmountKeyboard
import uniffi.gemstone.GemAmountSymbol
import uniffi.gemstone.GemAmountSymbolPlacement
import uniffi.gemstone.GemAssetIcon
import uniffi.gemstone.GemAssetMenuIcon
import uniffi.gemstone.GemAssetSectionKind
import uniffi.gemstone.GemBannerButton
import uniffi.gemstone.GemBannerIcon
import uniffi.gemstone.GemChartStyle
import uniffi.gemstone.GemEmptyStateImage
import uniffi.gemstone.GemFiatTransactionBadge
import uniffi.gemstone.GemHeaderButtonKind
import uniffi.gemstone.GemInfoImage
import uniffi.gemstone.GemKeystoreAuthentication
import uniffi.gemstone.GemListRowIcon
import uniffi.gemstone.GemNameIndicator
import uniffi.gemstone.GemNoticeKind
import uniffi.gemstone.GemPriceAlertToggle
import uniffi.gemstone.GemSecurityReminderItem
import uniffi.gemstone.GemSubmitMessage
import uniffi.gemstone.GemSwapProgressMarker
import uniffi.gemstone.GemSwapProgressStep
import uniffi.gemstone.GemToastIcon
import uniffi.gemstone.GemTransactionStateTone
import uniffi.gemstone.GemValueTone
import uniffi.gemstone.GemWalletPlaceholder
import uniffi.gemstone.GemWalletRow

@Composable
fun GemAssetSectionKind.icon(): ImageVector? = when (this) {
    GemAssetSectionKind.POPULAR -> AppIcons.StarOutlined
    GemAssetSectionKind.PINNED -> AppIcons.PushPin
    GemAssetSectionKind.ASSETS -> null
}

@DrawableRes
fun GemToastIcon.iconRes(): Int = when (this) {
    GemToastIcon.PIN -> R.drawable.ic_push_pin
    GemToastIcon.UNPIN -> R.drawable.keep_off
    GemToastIcon.PRICE_ALERT -> R.drawable.ic_notifications
}

@DrawableRes
fun GemSubmitMessage.iconRes(): Int = when (this) {
    is GemSubmitMessage.Warning -> R.drawable.ic_error
}

@DrawableRes
fun GemAssetMenuIcon.iconRes(): Int = when (this) {
    GemAssetMenuIcon.PIN -> R.drawable.ic_push_pin
    GemAssetMenuIcon.UNPIN -> R.drawable.keep_off
    GemAssetMenuIcon.HIDE -> R.drawable.ic_visibility_off
    GemAssetMenuIcon.ADD_TO_WALLET -> R.drawable.ic_add_circle_outlined
    GemAssetMenuIcon.COPY -> R.drawable.ic_content_copy_outlined
}

@Composable
fun GemHeaderButtonKind.icon(): ImageVector = when (this) {
    GemHeaderButtonKind.SEND -> AppIcons.ArrowUpward
    GemHeaderButtonKind.RECEIVE -> AppIcons.ArrowDownward
    GemHeaderButtonKind.BUY -> AppIcons.Add
    GemHeaderButtonKind.SWAP -> AppIcons.Swap
    GemHeaderButtonKind.MORE -> AppIcons.MoreVert
}

val GemHeaderButtonKind.iconRotation: Float
    get() = if (this == GemHeaderButtonKind.SEND || this == GemHeaderButtonKind.RECEIVE) 45f else 0f

@DrawableRes
fun GemTransactionStateTone.badgeIconRes(): Int = when (this) {
    GemTransactionStateTone.PENDING -> R.drawable.transaction_state_pending

    GemTransactionStateTone.SUCCESS -> R.drawable.transaction_state_success

    GemTransactionStateTone.ERROR,
    GemTransactionStateTone.REFUNDED,
    -> R.drawable.transaction_state_error
}

@Composable
fun GemTransactionStateTone.color(): Color = when (this) {
    GemTransactionStateTone.PENDING,
    GemTransactionStateTone.REFUNDED,
    -> pendingColor

    GemTransactionStateTone.SUCCESS -> MaterialTheme.colorScheme.tertiary

    GemTransactionStateTone.ERROR -> MaterialTheme.colorScheme.error
}

fun GemValueTone.textStyle(): ListItemTextStyle = when (this) {
    GemValueTone.PLAIN -> ListItemTextStyle.Body
    GemValueTone.NEUTRAL -> ListItemTextStyle.Secondary
    GemValueTone.POSITIVE -> ListItemTextStyle.Positive
    GemValueTone.WARNING -> ListItemTextStyle.Warning
    GemValueTone.NEGATIVE -> ListItemTextStyle.Negative
}

fun GemValueTone.subtitleStyle(): ListItemTextStyle = when (this) {
    GemValueTone.PLAIN -> ListItemTextStyle.Secondary
    GemValueTone.NEUTRAL, GemValueTone.POSITIVE, GemValueTone.WARNING, GemValueTone.NEGATIVE -> textStyle()
}

@Composable
fun GemNoticeKind.color(): Color = when (this) {
    GemNoticeKind.ERROR -> MaterialTheme.colorScheme.error
    GemNoticeKind.WARNING, GemNoticeKind.INFO -> pendingColor
}

fun GemListRowIcon.image(): ListItemImage? = when (this) {
    GemListRowIcon.NONE -> null
    GemListRowIcon.APP_LOGO -> ListItemImage.Drawable(R.drawable.ic_gem_foreground)
    GemListRowIcon.WALLETS -> ListItemImage.Symbol(ListItemSymbol.SettingsWallets)
    GemListRowIcon.SECURITY -> ListItemImage.Symbol(ListItemSymbol.SettingsSecurity)
    GemListRowIcon.NOTIFICATIONS -> ListItemImage.Symbol(ListItemSymbol.SettingsNotifications)
    GemListRowIcon.PRICE_ALERTS -> ListItemImage.Symbol(ListItemSymbol.SettingsPriceAlerts)
    GemListRowIcon.PREFERENCES -> ListItemImage.Symbol(ListItemSymbol.SettingsPreferences)
    GemListRowIcon.WALLET_CONNECT -> ListItemImage.Symbol(ListItemSymbol.SettingsWalletConnect)
    GemListRowIcon.ABOUT_US -> ListItemImage.Symbol(ListItemSymbol.SettingsAboutUs)
    GemListRowIcon.DEVELOPER -> ListItemImage.Symbol(ListItemSymbol.SettingsDeveloper)
    GemListRowIcon.CURRENCY -> ListItemImage.Symbol(ListItemSymbol.SettingsCurrency)
    GemListRowIcon.LANGUAGE -> ListItemImage.Symbol(ListItemSymbol.SettingsLanguage)
    GemListRowIcon.APPEARANCE -> ListItemImage.Symbol(ListItemSymbol.SettingsAppearance)
    GemListRowIcon.NETWORKS -> ListItemImage.Symbol(ListItemSymbol.SettingsNetworks)
    GemListRowIcon.CONTACTS -> ListItemImage.Symbol(ListItemSymbol.SettingsContacts)
    GemListRowIcon.PIN -> ListItemImage.Symbol(ListItemSymbol.Pin)
    GemListRowIcon.UNPIN -> ListItemImage.Symbol(ListItemSymbol.Unpin)
    GemListRowIcon.ADD_TO_WALLET -> ListItemImage.Symbol(ListItemSymbol.AddCircle)
}

fun GemAcquireOption.image(): ListItemImage = ListItemImage.Symbol(
    when (this) {
        GemAcquireOption.BUY -> ListItemSymbol.Buy
        GemAcquireOption.SWAP -> ListItemSymbol.Swap
        GemAcquireOption.RECEIVE -> ListItemSymbol.Receive
    },
    style = ListItemImageStyle.Action,
)

@Composable
fun GemKeystoreAuthentication.icon(): ImageVector? = when (this) {
    GemKeystoreAuthentication.BIOMETRICS -> AppIcons.Fingerprint
    GemKeystoreAuthentication.PASSCODE -> AppIcons.Lock
    GemKeystoreAuthentication.NONE -> null
}

@Composable
fun GemNoticeKind.icon(): ImageVector = when (this) {
    GemNoticeKind.ERROR, GemNoticeKind.WARNING -> AppIcons.Warning
    GemNoticeKind.INFO -> AppIcons.Info
}

@Composable
fun GemChartStyle.icon(): ImageVector = when (this) {
    GemChartStyle.LINE -> AppIcons.ShowChart
    GemChartStyle.CANDLES -> AppIcons.CandlestickChart
}

@Composable
fun GemValueTone.color(): Color = when (this) {
    GemValueTone.PLAIN -> MaterialTheme.colorScheme.onSurface
    GemValueTone.NEUTRAL -> MaterialTheme.colorScheme.secondary
    GemValueTone.POSITIVE -> MaterialTheme.colorScheme.tertiary
    GemValueTone.WARNING -> pendingColor
    GemValueTone.NEGATIVE -> MaterialTheme.colorScheme.error
}

fun uniffi.gemstone.VerificationStatus.textStyle(): ListItemTextStyle = when (this) {
    uniffi.gemstone.VerificationStatus.VERIFIED -> ListItemTextStyle.Positive
    uniffi.gemstone.VerificationStatus.UNVERIFIED -> ListItemTextStyle.Warning
    uniffi.gemstone.VerificationStatus.SUSPICIOUS -> ListItemTextStyle.Negative
}

fun uniffi.gemstone.VerificationStatus.badgeImage(): ListItemImage = ListItemImage.Drawable(
    when (this) {
        uniffi.gemstone.VerificationStatus.VERIFIED -> R.drawable.transaction_state_success
        uniffi.gemstone.VerificationStatus.UNVERIFIED -> R.drawable.unverified
        uniffi.gemstone.VerificationStatus.SUSPICIOUS -> R.drawable.suspicious
    },
    style = ListItemImageStyle.Avatar,
)

fun GemFiatTransactionBadge.textStyle(): ListItemTextStyle = when (this) {
    GemFiatTransactionBadge.PENDING -> ListItemTextStyle.Warning
    GemFiatTransactionBadge.FAILED -> ListItemTextStyle.Negative
}

fun GemSwapProgressStep.textStyle(): ListItemTextStyle = when (this) {
    GemSwapProgressStep.COMPLETED -> ListItemTextStyle.Positive

    GemSwapProgressStep.PENDING -> ListItemTextStyle.Primary

    GemSwapProgressStep.WAITING -> ListItemTextStyle.Faded

    GemSwapProgressStep.FAILED,
    GemSwapProgressStep.REVERTED,
    -> ListItemTextStyle.Negative

    GemSwapProgressStep.REFUNDED -> ListItemTextStyle.Warning
}

fun GemEmptyStateImage.image(): EmptyStateImage = when (this) {
    GemEmptyStateImage.NFTS -> EmptyStateImage.Drawable(R.drawable.empty_nfts)
    GemEmptyStateImage.PRICE_ALERTS -> EmptyStateImage.Drawable(R.drawable.empty_notifications)
    GemEmptyStateImage.CONTACTS -> EmptyStateImage.Drawable(R.drawable.empty_contacts)
    GemEmptyStateImage.ACTIVITY -> EmptyStateImage.Drawable(R.drawable.empty_activity)
    GemEmptyStateImage.STAKE -> EmptyStateImage.Drawable(R.drawable.empty_stake)
    GemEmptyStateImage.WALLET_CONNECT -> EmptyStateImage.Drawable(R.drawable.empty_dapps)
    GemEmptyStateImage.SEARCH -> EmptyStateImage.Vector(R.drawable.ic_search)
    GemEmptyStateImage.WALLET -> EmptyStateImage.Vector(R.drawable.ic_wallet)
}

fun GemNameIndicator.symbol(): ListItemSymbol = when (this) {
    GemNameIndicator.ERROR -> ListItemSymbol.Error
    GemNameIndicator.LOADING, GemNameIndicator.SUCCESS -> ListItemSymbol.CheckCircle
}

fun GemNameIndicator.style(): ListItemTextStyle = when (this) {
    GemNameIndicator.ERROR -> ListItemTextStyle.Negative
    GemNameIndicator.LOADING, GemNameIndicator.SUCCESS -> ListItemTextStyle.Positive
}

fun GemAmountField.amountSymbol(): AmountSymbolUIModel = AmountSymbolUIModel(
    symbol = when (val symbol = symbol) {
        is GemAmountSymbol.Asset -> symbol.symbol
        is GemAmountSymbol.Currency -> java.util.Currency.getInstance(symbol.currency.toPrimitives().string).symbol
    },
    placement = when (placement) {
        GemAmountSymbolPlacement.LEADING -> AmountSymbolPlacement.Leading
        GemAmountSymbolPlacement.TRAILING -> AmountSymbolPlacement.Trailing
    },
)

fun GemAmountKeyboard.keyboardType(): KeyboardType = when (this) {
    GemAmountKeyboard.DECIMAL -> KeyboardType.Decimal
    GemAmountKeyboard.WHOLE -> KeyboardType.Number
}

@Composable
fun GemBannerButton.colors(): ButtonColors = when (this) {
    GemBannerButton.BUY -> ButtonDefaults.buttonColors()
    GemBannerButton.RECEIVE -> secondaryActionButtonColors()
}

fun GemBannerIcon.image(): ListItemImage = when (this) {
    is GemBannerIcon.Network -> ListItemImage.Asset(chain)
    GemBannerIcon.Warning -> ListItemImage.Symbol(ListItemSymbol.Warning, tint = ListItemTextStyle.Secondary, style = ListItemImageStyle.Banner)
    GemBannerIcon.Suspicious -> ListItemImage.Drawable(R.drawable.suspicious, style = ListItemImageStyle.Banner)
    GemBannerIcon.Bitcoin -> ListItemImage.Symbol(ListItemSymbol.CurrencyBitcoin, tint = ListItemTextStyle.Secondary, style = ListItemImageStyle.Banner)
}

fun GemInfoImage.listItemImage(): ListItemImage? = when (this) {
    GemInfoImage.Logo -> ListItemImage.Drawable(R.drawable.ic_splash, style = ListItemImageStyle.Avatar)
    GemInfoImage.NetworkFee -> ListItemImage.Drawable(R.drawable.ic_network_fee, style = ListItemImageStyle.Avatar)
    GemInfoImage.WatchWallet -> ListItemImage.Drawable(R.drawable.watch_badge, style = ListItemImageStyle.Avatar)
    is GemInfoImage.AssetStatus -> status.badgeImage()
    is GemInfoImage.SwapProvider -> provider.listItemImage()
    is GemInfoImage.Asset -> ListItemImage.Asset(icon)
    is GemInfoImage.TransactionState -> ListItemImage.Asset(icon)
}

fun GemInfoImage.badgeImage(): ListItemImage? = when (this) {
    is GemInfoImage.Asset -> icon.badgeImage()
    is GemInfoImage.TransactionState -> ListItemImage.Drawable(tone.badgeIconRes(), style = ListItemImageStyle.Avatar)
    GemInfoImage.Logo, GemInfoImage.NetworkFee, GemInfoImage.WatchWallet, is GemInfoImage.AssetStatus, is GemInfoImage.SwapProvider -> null
}

fun GemSwapProgressMarker.markerUIModel(): SwapProgressMarkerUIModel = when (this) {
    GemSwapProgressMarker.CHECK -> SwapProgressMarkerUIModel.Icon(ListItemSymbol.Check)
    GemSwapProgressMarker.CROSS -> SwapProgressMarkerUIModel.Icon(ListItemSymbol.Close)
    GemSwapProgressMarker.SWAP -> SwapProgressMarkerUIModel.Icon(ListItemSymbol.Swap)
    GemSwapProgressMarker.SPINNER -> SwapProgressMarkerUIModel.Spinner
    GemSwapProgressMarker.DOTS -> SwapProgressMarkerUIModel.Dots
}

fun GemPriceAlertToggle.symbol(): ListItemSymbol = when (this) {
    GemPriceAlertToggle.ENABLED -> ListItemSymbol.Notifications
    GemPriceAlertToggle.DISABLED -> ListItemSymbol.NotificationsOutlined
}

@Composable
fun GemSecurityReminderItem.accentColor(): Color = when (this) {
    is GemSecurityReminderItem.KeepSafe -> MaterialTheme.colorScheme.primary
    is GemSecurityReminderItem.DoNotShare -> pendingColor
    is GemSecurityReminderItem.NoRecovery -> MaterialTheme.colorScheme.error
}

@Composable
fun GemValueTone.buttonColor(): Color = when (this) {
    GemValueTone.POSITIVE -> MaterialTheme.colorScheme.tertiary
    GemValueTone.NEGATIVE -> MaterialTheme.colorScheme.error
    GemValueTone.PLAIN, GemValueTone.NEUTRAL, GemValueTone.WARNING -> MaterialTheme.colorScheme.primary
}

fun GemWalletRow.listItemImage(): ListItemImage = walletListItemImage(imageUrl, placeholder)

fun walletListItemImage(imageUrl: String?, placeholder: GemWalletPlaceholder): ListItemImage = imageUrl?.takeIf { it.isNotEmpty() }?.let { ListItemImage.Stored(it) } ?: when (placeholder) {
    GemWalletPlaceholder.Multicoin -> ListItemImage.Drawable(R.drawable.multicoin_wallet, style = ListItemImageStyle.Avatar)
    is GemWalletPlaceholder.Chain -> placeholder.chain.toChain().listItemImage()
}

fun GemWalletRow.badgeImage(): ListItemImage? = if (showsWatchBadge) {
    ListItemImage.Drawable(R.drawable.watch_badge, style = ListItemImageStyle.Avatar)
} else {
    null
}

fun Chain.listItemImage(): ListItemImage = ListItemImage.Asset(iconChain().string)

fun GemAssetIcon.badgeImage(): ListItemImage? = badge?.let { ListItemImage.Asset(it) }
