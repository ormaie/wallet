package com.gemwallet.android.features.settings.presents.appearance

import com.wallet.core.primitives.Appearance

internal sealed interface AppearanceAction {
    data object Cancel : AppearanceAction
    data class SetAppearance(val appearance: Appearance) : AppearanceAction
    data class SetInlineActions(val enabled: Boolean) : AppearanceAction
}
