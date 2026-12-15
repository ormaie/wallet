package com.gemwallet.android.features.main.viewmodels

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.gemwallet.android.application.preferences.cases.HomeActionPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

private val Context.homeLayout by preferencesDataStore(name = "home_layout")
private val inlineActions = booleanPreferencesKey("inline_actions")

class HomeActionPreference @Inject constructor(@param:ApplicationContext private val context: Context) : HomeActionPreferences {
    override val showInline = context.homeLayout.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[inlineActions] ?: false }

    override suspend fun setInline(enabled: Boolean) {
        context.homeLayout.edit { it[inlineActions] = enabled }
    }
}
