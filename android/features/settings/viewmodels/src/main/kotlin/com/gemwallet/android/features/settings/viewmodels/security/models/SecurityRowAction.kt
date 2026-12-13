package com.gemwallet.android.features.settings.viewmodels.security.models

import uniffi.gemstone.GemRowAction

sealed interface SecurityRowAction {
    data object Authentication : SecurityRowAction
    data object HideBalance : SecurityRowAction
    data object PrivacyCover : SecurityRowAction
    data object BlockScreenshots : SecurityRowAction
}

fun GemRowAction.securityAction(): SecurityRowAction? = when (this) {
    GemRowAction.Authentication -> SecurityRowAction.Authentication
    GemRowAction.HideBalance -> SecurityRowAction.HideBalance
    GemRowAction.PrivacyCover -> SecurityRowAction.PrivacyCover
    GemRowAction.BlockScreenshots -> SecurityRowAction.BlockScreenshots
    else -> null
}
