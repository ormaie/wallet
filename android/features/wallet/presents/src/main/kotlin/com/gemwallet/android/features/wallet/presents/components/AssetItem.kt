package com.gemwallet.android.features.wallet.presents.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.gemwallet.android.domains.asset.aggregates.AssetInfoDataAggregate
import com.gemwallet.android.domains.balance.hiddenWhen
import com.gemwallet.android.model.text
import com.gemwallet.android.ui.components.NumericText
import com.gemwallet.android.ui.components.image.AssetIcon
import com.gemwallet.android.ui.components.list_item.Badge
import com.gemwallet.android.ui.components.list_item.ListItemTitleText
import com.gemwallet.android.ui.components.list_item.listItem
import com.gemwallet.android.ui.localization.string
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingMiddle
import com.gemwallet.android.ui.theme.space2
import com.wallet.core.primitives.AssetId
import uniffi.gemstone.GemAssetItemTrailing
import uniffi.gemstone.GemLocalizedText

@Composable
internal fun AssetItem(
    listPosition: ListPosition,
    item: AssetInfoDataAggregate,
    isBalanceHidden: Boolean,
    onAssetClick: (AssetId) -> Unit,
    onAssetLongClick: (AssetId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val row = item.row
    val hidden = isBalanceHidden || item.hideBalance
    val balance = row.trailing as? GemAssetItemTrailing.Value
    val change = row.subtitleExtra?.string(context)
    val quantity = (balance?.value?.text as? GemLocalizedText.Number)?.number
    val price = (row.subtitle?.text as? GemLocalizedText.Number)?.number
    val fiat = balance?.extra?.string(context) ?: if (quantity?.value == 0.0 && price != null) {
        price.copy(value = 0.0, exact = null).text()
    } else {
        "—"
    }
    Row(
        modifier = Modifier.listItem(listPosition).then(modifier)
            .combinedClickable(onClick = { onAssetClick(item.id) }, onLongClick = { onAssetLongClick(item.id) })
            .fillMaxWidth().padding(horizontal = paddingDefault, vertical = paddingMiddle),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(paddingMiddle),
    ) {
        AssetIcon(row.icon)
        Column(Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(space2)) {
            ListItemTitleText(row.title, { Badge(text = row.titleExtra) })
            balance?.let {
                NumericText(
                    text = it.value.string(context).hiddenWhen(hidden),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.MiddleEllipsis,
                )
            }
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(space2)) {
            NumericText(
                text = fiat.hiddenWhen(hidden),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 17.sp, stepSize = 1.sp),
                overflow = TextOverflow.MiddleEllipsis,
            )
            if (!change.isNullOrBlank()) {
                NumericText(
                    text = change,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
