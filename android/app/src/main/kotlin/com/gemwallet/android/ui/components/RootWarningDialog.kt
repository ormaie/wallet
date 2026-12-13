package com.gemwallet.android.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import com.gemwallet.android.AppUrl
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.dialog.GemAlertAction
import com.gemwallet.android.ui.components.dialog.GemAlertDialog
import com.gemwallet.android.ui.open
import uniffi.gemstone.DocsUrl

@Composable
fun RootWarningDialog(onCancel: () -> Unit, onIgnore: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    GemAlertDialog(
        title = stringResource(R.string.rootcheck_security_alert),
        message = stringResource(R.string.rootcheck_body),
        onDismissRequest = onIgnore,
        link = GemAlertAction(stringResource(R.string.common_learn_more)) {
            uriHandler.open(context, AppUrl.docs(DocsUrl.RootedDevice))
        },
        confirm = GemAlertAction(stringResource(R.string.rootcheck_exit), onClick = onCancel),
        secondary = GemAlertAction(stringResource(R.string.rootcheck_ignore), destructive = true, onClick = onIgnore),
    )
}
