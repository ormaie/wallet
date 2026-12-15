package com.gemwallet.android.features.settings.viewmodels.appearance

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemwallet.android.application.IoDispatcher
import com.gemwallet.android.application.preferences.cases.HomeActionPreferences
import com.gemwallet.android.application.preferences.cases.ObservablePreferences
import com.wallet.core.primitives.Appearance
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class AppearanceViewModel @Inject constructor(
    private val preferences: ObservablePreferences,
    private val homeActions: HomeActionPreferences,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    val appearance: StateFlow<Appearance> = preferences.appearance()
        .stateIn(viewModelScope, SharingStarted.Eagerly, Appearance.System)

    val inlineActions: StateFlow<Boolean> = homeActions.showInline
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setAppearance(appearance: Appearance) {
        viewModelScope.launch(ioDispatcher) {
            preferences.setAppearance(appearance)
        }
    }

    fun setInlineActions(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            try {
                homeActions.setInline(enabled)
            } catch (error: IOException) {
                Log.e("HomeLayout", "Unable to save quick action placement", error)
            }
        }
    }
}
