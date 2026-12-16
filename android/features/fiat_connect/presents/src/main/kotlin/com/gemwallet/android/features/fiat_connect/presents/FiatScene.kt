package com.gemwallet.android.features.fiat_connect.presents

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gemwallet.android.domains.asset.aggregates.AssetInfoDataAggregate
import com.gemwallet.android.domains.asset.aggregates.trailingValue
import com.gemwallet.android.ext.toPrimitives
import com.gemwallet.android.model.text
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.SuggestionButton
import com.gemwallet.android.ui.components.buttons.MainActionButton
import com.gemwallet.android.ui.components.buttons.ToolbarIconButton
import com.gemwallet.android.ui.components.fields.AmountField
import com.gemwallet.android.ui.components.image.listItemImage
import com.gemwallet.android.ui.components.list_item.AssetListItem
import com.gemwallet.android.ui.components.list_item.GemListRowView
import com.gemwallet.android.ui.components.list_item.ListItem
import com.gemwallet.android.ui.components.list_item.ListItemDefaults
import com.gemwallet.android.ui.components.list_item.ListItemModel
import com.gemwallet.android.ui.components.list_item.ListItemSupportText
import com.gemwallet.android.ui.components.list_item.property.DataBadgeChevron
import com.gemwallet.android.ui.components.screen.Scene
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.localization.quotesMessage
import com.gemwallet.android.ui.localization.string
import com.gemwallet.android.ui.localization.stringRes
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.models.buttonState
import com.gemwallet.android.ui.style.amountSymbol
import com.gemwallet.android.ui.style.keyboardType
import com.gemwallet.android.ui.theme.Spacer16
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.space1
import com.wallet.core.primitives.Asset
import com.wallet.core.primitives.FiatQuoteType
import uniffi.gemstone.GemFiatButtonAction
import uniffi.gemstone.GemFiatQuotePhase
import uniffi.gemstone.GemFiatQuoteRow
import uniffi.gemstone.GemFiatSuggestedAmount
import uniffi.gemstone.GemFiatViewState
import uniffi.gemstone.GemListRow
import uniffi.gemstone.GemProviderRow

private val loadingIndicatorSize = 30.dp
private val presetMinWidth = 80.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun FiatScene(
    asset: Asset,
    assetInfo: AssetInfoDataAggregate?,
    viewState: GemFiatViewState,
    type: FiatQuoteType,
    providers: List<GemProviderRow>,
    selectedProvider: GemFiatQuoteRow?,
    providerListItem: ListItemModel?,
    rateRow: GemListRow?,
    amount: TextFieldState,
    suggestedAmounts: List<GemFiatSuggestedAmount>,
    snackbar: SnackbarHostState,
    titleContent: @Composable () -> Unit,
    onAction: (FiatAction) -> Unit,
) {
    val isShowProviders = remember { mutableStateOf(false) }
    Scene(
        titleContent = titleContent,
        onClose = { onAction(FiatAction.Cancel) },
        snackbar = snackbar,
        actions = {
            ToolbarIconButton(
                icon = AppIcons.History,
                label = stringResource(R.string.activity_title),
                onClick = { onAction(FiatAction.OpenTransactions) },
            )
        },
        mainAction = {
            MainActionButton(
                title = stringResource(viewState.buttonAction.stringRes()),
                state = viewState.buttonState.buttonState(),
                onClick = {
                    when (viewState.buttonAction) {
                        GemFiatButtonAction.RETRY_QUOTE -> onAction(FiatAction.RetryQuote)
                        GemFiatButtonAction.CONTINUE -> onAction(FiatAction.Continue)
                    }
                },
            )
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer16()
            AmountField(
                modifier = Modifier.testTag("amountInputField"),
                state = amount,
                symbol = viewState.amountField.amountSymbol(),
                equivalent = selectedProvider?.let { it.cryptoEstimateText(it.cryptoAmount.text()) } ?: " ",
                error = viewState.amountError?.string(LocalContext.current).orEmpty(),
                keyboardType = viewState.amountField.keyboard.keyboardType(),
                maximumFractionDigits = 0,
                textStyle = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.SemiBold),
                onNext = { },
            )
            Spacer16()
            if (suggestedAmounts.isNotEmpty()) {
                FiatSuggestionRow(
                    suggestedAmounts = suggestedAmounts,
                    selectedAmount = amount.text.toString(),
                    onLotSelect = { onAction(FiatAction.SelectAmount(it)) },
                )
            }
            AssetListItem(
                asset = asset,
                listPosition = ListPosition.Single,
                support = { ListItemSupportText(assetInfo?.row?.trailingValue?.text?.string(LocalContext.current) ?: " ") },
            )

            val quotesMessage = viewState.quotesMessage(LocalContext.current)
            when {
                viewState.phase is GemFiatQuotePhase.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(paddingDefault),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(loadingIndicatorSize)
                                .align(Alignment.Center),
                            strokeWidth = space1,
                        )
                    }
                }

                quotesMessage != null -> {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(paddingDefault),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error,
                        text = quotesMessage,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }

                selectedProvider != null -> {
                    providerListItem?.let {
                        ListItem(
                            model = it,
                            listPosition = if (rateRow != null) ListPosition.First else ListPosition.Single,
                            modifier = Modifier.clickable(enabled = viewState.canSelectProvider) { isShowProviders.value = true }.testTag("fiat_provider"),
                            accessory = {
                                DataBadgeChevron(
                                    image = selectedProvider.provider.toPrimitives().listItemImage(),
                                    isShowChevron = viewState.canSelectProvider,
                                )
                            },
                        )
                    }
                    rateRow?.let {
                        GemListRowView(row = it, listPosition = if (providerListItem != null) ListPosition.Last else ListPosition.Single)
                    }
                }
            }
        }
    }

    FiatProvidersList(
        isShow = isShowProviders,
        providers = providers,
        onProviderSelect = { onAction(FiatAction.SelectProvider(it)) },
    )
}

@Composable
private fun FiatSuggestionRow(suggestedAmounts: List<GemFiatSuggestedAmount>, selectedAmount: String, onLotSelect: (GemFiatSuggestedAmount) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = ListItemDefaults.horizontalPadding, vertical = paddingSmall),
        horizontalArrangement = Arrangement.spacedBy(paddingSmall),
        verticalArrangement = Arrangement.spacedBy(paddingSmall),
    ) {
        suggestedAmounts.forEach { suggestion ->
            SuggestionButton(
                label = suggestion.value.text(),
                modifier = Modifier.weight(1f).widthIn(min = presetMinWidth).testTag("fiat_preset_${suggestion.amount}"),
                isSelected = selectedAmount == suggestion.amount.toString(),
                onClick = { onLotSelect(suggestion) },
            )
        }
    }
}
