package com.gemwallet.android.ui.components.fields

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import com.gemwallet.android.ui.components.GemTextField
import com.gemwallet.android.ui.components.clipboard.rememberClipboard
import com.gemwallet.android.ui.components.keyboardFollowsFocus
import com.gemwallet.android.ui.theme.paddingSmall
import uniffi.gemstone.GemNameIndicator

@Composable
fun ColumnScope.AddressChainField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    floatingLabel: (@Composable () -> Unit)? = null,
    indicator: GemNameIndicator? = null,
    error: String = "",
    editable: Boolean = true,
    onPaste: ((String) -> Unit)? = null,
    onQrScanner: (() -> Unit)? = null,
    onSubmit: (() -> Unit)? = null,
) {
    val clipboard = rememberClipboard()

    GemTextField(
        modifier = modifier
            .fillMaxWidth()
            .keyboardFollowsFocus(),
        value = value,
        singleLine = true,
        readOnly = !editable,
        label = label,
        error = error,
        floatingLabel = floatingLabel,
        onValueChange = onValueChange,
        keyboardOptions = if (onSubmit == null) KeyboardOptions.Default else KeyboardOptions(imeAction = ImeAction.Done),
        onKeyboardAction = onSubmit?.let { submit -> KeyboardActionHandler { submit() } },
        trailing = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(paddingSmall),
            ) {
                NameResolveIndicator(indicator)
                TransferTextFieldActions(
                    value = value,
                    paste = { clipboard.paste()?.let(onPaste ?: onValueChange) },
                    qrScanner = onQrScanner,
                    onClean = { onValueChange("") },
                )
            }
        },
    )
}
