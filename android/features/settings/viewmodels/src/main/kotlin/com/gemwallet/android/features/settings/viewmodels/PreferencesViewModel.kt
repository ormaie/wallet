package com.gemwallet.android.features.settings.viewmodels

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemwallet.android.application.IoDispatcher
import com.gemwallet.android.application.preferences.cases.ObservablePreferences
import com.gemwallet.android.application.session.cases.GetCurrentCurrency
import com.gemwallet.android.ui.localization.stringRes
import com.wallet.core.primitives.Appearance
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uniffi.gemstone.GemSettingsServiceInterface
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class PreferencesViewModel @Inject constructor(
    private val preferences: ObservablePreferences,
    private val settingsService: GemSettingsServiceInterface,
    getCurrentCurrency: GetCurrentCurrency,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {

    private val currency = getCurrentCurrency.getCurrency()

    private val language = MutableStateFlow(languageText { context.resources.configuration })

    val appearance = preferences.appearance()
        .stateIn(viewModelScope, SharingStarted.Eagerly, Appearance.System)

    val sections = combine(currency, appearance, language) { _, appearance, language ->
        settingsService.preferencesSections(language, context.getString(appearance.stringRes()))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun setLanguage(configuration: Configuration) {
        language.value = languageText { configuration }
    }

    fun setAppearance(appearance: Appearance) = viewModelScope.launch(ioDispatcher) {
        preferences.setAppearance(appearance)
    }

    private fun languageText(configuration: () -> Configuration): String? = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> configuration().locales.get(0).displayLanguage.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
        }

        else -> null
    }
}
