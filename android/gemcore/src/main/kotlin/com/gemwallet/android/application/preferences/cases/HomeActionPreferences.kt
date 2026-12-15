package com.gemwallet.android.application.preferences.cases

import kotlinx.coroutines.flow.Flow

interface HomeActionPreferences {
    val showInline: Flow<Boolean>

    suspend fun setInline(enabled: Boolean)
}
