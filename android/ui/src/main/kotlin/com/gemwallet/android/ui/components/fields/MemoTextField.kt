package com.gemwallet.android.ui.components.fields

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.gemwallet.android.ui.components.GemTextField
import com.gemwallet.android.ui.components.clipboard.rememberClipboard
import com.gemwallet.android.ui.components.keyboardFollowsFocus
import com.gemwallet.android.ui.theme.paddingSmall

@Composable
fun MemoTextField(value: String, label: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier, error: String = "", trailingAction: (@Composable () -> Unit)? = null, onQrScanner: (() -> Unit)? = null) {
    val clipboard = rememberClipboard()
    GemTextField(
        modifier = modifier
            .fillMaxWidth()
            .keyboardFollowsFocus(),
        value = value,
        singleLine = true,
        label = label,
        error = error,
        onValueChange = onValueChange,
        trailing = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(paddingSmall),
            ) {
                trailingAction?.invoke()
                TransferTextFieldActions(
                    value = value,
                    paste = { clipboard.paste()?.let(onValueChange) },
                    qrScanner = onQrScanner,
                    onClean = {
                        onValueChange("")
                    },
                )
            }
        },
    )
}
