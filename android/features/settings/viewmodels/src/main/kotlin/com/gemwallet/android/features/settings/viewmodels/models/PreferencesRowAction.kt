package com.gemwallet.android.features.settings.viewmodels.models

import uniffi.gemstone.GemListRow
import uniffi.gemstone.GemRowAction

sealed interface PreferencesRowAction {
    data class Open(val action: PreferencesAction) : PreferencesRowAction
    data object Language : PreferencesRowAction
}

fun GemListRow.preferencesAction(): PreferencesRowAction? = when (action()) {
    GemRowAction.Currency -> PreferencesRowAction.Open(PreferencesAction.Currencies)
    GemRowAction.Networks -> PreferencesRowAction.Open(PreferencesAction.Networks)
    GemRowAction.Contacts -> PreferencesRowAction.Open(PreferencesAction.Contacts)
    GemRowAction.Language -> PreferencesRowAction.Language
    else -> null
}
