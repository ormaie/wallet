package com.gemwallet.android.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.fields.RequestFocusAfterNavTransition
import com.gemwallet.android.ui.components.list_item.listItem
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.theme.actionIconSize
import com.gemwallet.android.ui.theme.space10

@Composable
fun SearchBar(query: TextFieldState, modifier: Modifier = Modifier.listItem(ListPosition.Single), autoFocus: Boolean = false) {
    val focusRequester = remember { FocusRequester() }

    RequestFocusAfterNavTransition(
        focusRequester = focusRequester,
        enabled = autoFocus,
    )

    val label = stringResource(android.R.string.search_go)
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = actionIconSize),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = focusRequester::requestFocus) {
            Icon(AppIcons.Search, contentDescription = label, tint = colors.secondary)
        }
        BasicTextField(
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .padding(vertical = space10),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
            cursorBrush = SolidColor(colors.primary),
            state = query,
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            decorator = TextFieldDecorator { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.text.isEmpty()) {
                        Text(label, maxLines = 1, color = colors.secondary, style = MaterialTheme.typography.bodyLarge)
                    }
                    innerTextField()
                }
            },
        )
        if (query.text.isNotEmpty()) {
            IconButton(onClick = { query.clearText() }) {
                Icon(AppIcons.Close, contentDescription = stringResource(R.string.filter_clear), tint = colors.secondary)
            }
        }
    }
}
