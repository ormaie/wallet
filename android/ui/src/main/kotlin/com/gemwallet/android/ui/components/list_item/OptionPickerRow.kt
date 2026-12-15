package com.gemwallet.android.ui.components.list_item

import android.graphics.Rect
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import com.gemwallet.android.ui.components.GemDropdownMenu
import com.gemwallet.android.ui.components.GemDropdownMenuDivider
import com.gemwallet.android.ui.components.GemDropdownMenuItem
import com.gemwallet.android.ui.components.list_item.property.DataBadgeChevron
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.theme.adaptivePadding
import com.gemwallet.android.ui.theme.menuWindowMargin
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingSmall
import uniffi.gemstone.GemListRow
import kotlin.math.max

@Composable
fun <T> OptionPickerRow(row: GemListRow, listPosition: ListPosition, current: T?, options: List<T>, label: @Composable (T) -> String, onSelect: (T) -> Unit) {
    OptionPickerRow(
        current = current,
        options = options,
        label = label,
        onSelect = onSelect,
    ) { onOpen ->
        GemListRowView(row = row, listPosition = listPosition, onSelect = { onOpen() })
    }
}

@Composable
fun <T> OptionPickerRow(
    model: ListItemModel,
    listPosition: ListPosition,
    current: T?,
    options: List<T>,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    OptionPickerRow(
        current = current,
        options = options,
        label = label,
        onSelect = onSelect,
    ) { onOpen ->
        ListItem(
            model = model,
            listPosition = listPosition,
            modifier = modifier.clickable(onClick = onOpen),
            minHeight = ListItemDefaults.plainMinHeight,
            accessory = { DataBadgeChevron() },
        )
    }
}

@Composable
private fun <T> OptionPickerRow(current: T?, options: List<T>, label: @Composable (T) -> String, onSelect: (T) -> Unit, content: @Composable (onOpen: () -> Unit) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var menuMaxHeight by remember { mutableStateOf(Dp.Unspecified) }
    val density = LocalDensity.current
    val view = LocalView.current

    Box {
        content { expanded = true }
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = adaptivePadding(default = paddingDefault, compact = paddingSmall)),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .onGloballyPositioned { coordinates ->
                        val visible = Rect().also(view::getWindowVisibleDisplayFrame)
                        val top = coordinates.positionInWindow().y
                        val available = max(top - visible.top, visible.bottom - top - coordinates.size.height)
                        menuMaxHeight = with(density) { (available - menuWindowMargin.toPx()).coerceAtLeast(0f).toDp() }
                    },
            ) {
                GemDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.heightIn(max = menuMaxHeight),
                ) {
                    options.forEachIndexed { index, option ->
                        if (index > 0) GemDropdownMenuDivider()
                        GemDropdownMenuItem(
                            text = label(option),
                            isSelected = option == current,
                            onClick = {
                                onSelect(option)
                                expanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}
