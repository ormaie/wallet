package com.gemwallet.android.ui.components.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.gemwallet.android.ui.R

@Composable
fun ErrorDialog(message: String?, onDismiss: () -> Unit, title: String? = null) {
    message ?: return

    GemAlertDialog(
        title = title,
        message = message,
        onDismissRequest = onDismiss,
        confirm = GemAlertAction(stringResource(R.string.common_done), onClick = onDismiss),
    )
}
