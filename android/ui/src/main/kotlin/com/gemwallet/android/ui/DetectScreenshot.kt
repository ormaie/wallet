package com.gemwallet.android.ui

import android.app.Activity
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import com.gemwallet.android.AppUrl
import com.gemwallet.android.ui.components.dialog.GemAlertAction
import com.gemwallet.android.ui.components.dialog.GemAlertDialog
import com.gemwallet.android.ui.localization.screenshotDetectedDescriptionRes
import uniffi.gemstone.GemWalletSecretKind

@Composable
fun DetectScreenshot(kind: GemWalletSecretKind?) {
    if (kind == null) return
    val context = LocalContext.current
    var showWarning by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val activity = context.findActivity()
        if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val callback = Activity.ScreenCaptureCallback { showWarning = true }
            activity.registerScreenCaptureCallback(activity.mainExecutor, callback)
            onDispose { activity.unregisterScreenCaptureCallback(callback) }
        } else {
            onDispose { }
        }
    }

    if (showWarning) {
        ScreenshotDetectedDialog(
            kind = kind,
            onDismiss = { showWarning = false },
        )
    }
}

@Composable
private fun ScreenshotDetectedDialog(kind: GemWalletSecretKind, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    GemAlertDialog(
        title = stringResource(R.string.secret_phrase_screenshot_detected_title),
        message = stringResource(kind.screenshotDetectedDescriptionRes()),
        onDismissRequest = onDismiss,
        confirm = GemAlertAction(stringResource(R.string.common_done), onClick = onDismiss),
        secondary = GemAlertAction(stringResource(R.string.common_learn_more)) {
            uriHandler.open(context, AppUrl.secretSecurity(kind))
            onDismiss()
        },
    )
}
