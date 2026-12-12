package com.gemwallet.android.features.transfer.presents.amount

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.gemwallet.android.ext.toPrimitives
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.TabsBar
import com.gemwallet.android.ui.components.list_item.SubheaderItem
import com.gemwallet.android.ui.components.list_item.property.PropertyValidatorItem
import com.gemwallet.android.ui.localization.string
import com.gemwallet.android.ui.localization.stringRes
import com.gemwallet.android.ui.models.ListPosition
import com.wallet.core.primitives.Resource
import uniffi.gemstone.GemAmountExtras

@Composable
fun ProviderExtras(extras: GemAmountExtras, onPickValidator: () -> Unit, onSelectResource: (Resource) -> Unit) {
    Column {
        when (extras) {
            GemAmountExtras.None -> Unit

            is GemAmountExtras.Resources -> TabsBar(
                tabs = extras.options.map { it.toPrimitives() },
                selected = extras.selected.toPrimitives(),
                onSelect = onSelectResource,
            ) { item ->
                Text(stringResource(item.stringRes()))
            }

            is GemAmountExtras.Validator -> {
                SubheaderItem(R.string.stake_validator)
                PropertyValidatorItem(
                    validator = extras.row,
                    listPosition = ListPosition.Single,
                    onClick = if (extras.canSelect) onPickValidator else null,
                )
            }

            is GemAmountExtras.Provider -> {
                SubheaderItem(R.string.common_provider)
                PropertyValidatorItem(validator = extras.row, listPosition = ListPosition.Single)
            }
        }
    }
}
