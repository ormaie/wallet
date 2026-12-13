package com.gemwallet.android.ui.components.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.gemwallet.android.ui.R

@Composable
fun DeleteConfirmationDialog(prompt: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    WarningHaptic()
    GemAlertDialog(
        title = stringResource(R.string.common_warning),
        message = prompt,
        onDismissRequest = onDismiss,
        confirm = GemAlertAction(stringResource(R.string.common_delete), destructive = true, onClick = onConfirm),
        secondary = GemAlertAction(stringResource(R.string.common_cancel), onClick = onDismiss),
    )
}
