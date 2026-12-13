package com.gemwallet.android.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf
import com.gemwallet.android.application.security.cases.AuthRequester
import com.gemwallet.android.application.security.cases.ScreenPrivacy
import com.gemwallet.android.model.AuthRequest

fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }

    return null
}

fun Context.requestAuth(auth: AuthRequest, onCancel: () -> Unit = {}, onSuccess: () -> Unit) {
    (findActivity() as? AuthRequester)?.requestAuth(auth, onCancel, onSuccess)
}

fun Context.shareText(subject: String?, text: String?, chooserTitle: String) {
    val intent = Intent(Intent.ACTION_SEND)
    intent.type = "text/plain"
    intent.putExtra(Intent.EXTRA_SUBJECT, subject)
    intent.putExtra(Intent.EXTRA_TEXT, text)

    startActivity(Intent.createChooser(intent, chooserTitle))
}

val LocalWindowPrivacy = staticCompositionLocalOf<WindowPrivacy> { error("Missing window privacy") }

class WindowPrivacy(private val window: Window, private val onChange: (ScreenPrivacy) -> Unit) {
    private var sensitiveScreens = 0
    private var protectSnapshot = false
    private val protected = ScreenPrivacy(cover = true, blockScreenshots = true)
    private var preferences = protected

    init {
        applyProtection()
    }

    fun update(privacy: ScreenPrivacy) {
        preferences = privacy
        applyProtection()
    }

    fun protectBackgroundSnapshot(enabled: Boolean) {
        protectSnapshot = enabled
        applyProtection()
    }

    internal fun enterSensitiveScreen() {
        if (++sensitiveScreens == 1) applyProtection()
    }

    internal fun leaveSensitiveScreen() {
        if (--sensitiveScreens == 0) applyProtection()
    }

    private fun applyProtection() {
        val effective = if (sensitiveScreens > 0) protected else preferences
        if (effective.blockScreenshots || (protectSnapshot && effective.cover)) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onChange(effective)
    }
}

@Composable
fun DisableScreenShooting() {
    val privacy = LocalWindowPrivacy.current
    DisposableEffect(privacy) {
        privacy.enterSensitiveScreen()
        onDispose { privacy.leaveSensitiveScreen() }
    }
}
