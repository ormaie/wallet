package com.gemwallet.android.ui.components.list_item

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.gemwallet.android.ui.components.GemSwitch
import com.gemwallet.android.ui.components.list_item.property.PropertyItem
import com.gemwallet.android.ui.components.list_item.property.PropertyTitleText
import com.gemwallet.android.ui.models.ListPosition

@Composable
fun SwitchProperty(text: String, checked: Boolean, listPosition: ListPosition = ListPosition.Single, onCheckedChange: (Boolean) -> Unit) {
    PropertyItem(
        title = { PropertyTitleText(text) },
        data = {
            GemSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.semantics { contentDescription = text },
            )
        },
        listPosition = listPosition,
    )
}
