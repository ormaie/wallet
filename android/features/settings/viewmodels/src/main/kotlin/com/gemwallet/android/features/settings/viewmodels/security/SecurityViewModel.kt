package com.gemwallet.android.features.settings.viewmodels.security

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemwallet.android.application.IoDispatcher
import com.gemwallet.android.application.WalletPasswordProtection
import com.gemwallet.android.application.preferences.cases.ObservablePreferences
import com.gemwallet.android.application.security.cases.ScreenPrivacy
import com.gemwallet.android.application.security.cases.SecurityPreferences
import com.gemwallet.android.ext.GemConstants
import com.gemwallet.android.ext.errorText
import com.gemwallet.android.ext.runCatchingCancellable
import com.gemwallet.android.features.settings.viewmodels.security.models.LockPeriodOption
import com.gemwallet.android.ui.localization.stringRes
import com.gemwallet.android.ui.localization.text
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uniffi.gemstone.GemGroup
import uniffi.gemstone.GemSecurityInput
import uniffi.gemstone.GemSettingsServiceInterface
import uniffi.gemstone.lockPeriodFromMinutes
import javax.inject.Inject

@HiltViewModel
class SecurityViewModel @Inject constructor(
    private val securityPreferences: SecurityPreferences,
    private val passwordProtection: WalletPasswordProtection,
    private val preferences: ObservablePreferences,
    private val settingsService: GemSettingsServiceInterface,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {

    val error = MutableStateFlow<String?>(null)

    val isUpdatingAuthentication = MutableStateFlow(false)

    private val authRequired = MutableStateFlow(securityPreferences.authRequired())

    init {
        viewModelScope.launch(ioDispatcher) {
            runCatchingCancellable {
                authRequired.value = securityPreferences.isLockEnabled()
            }.onFailure { error.value = it.errorText().text(context) }
        }
    }

    val lockPeriods = GemConstants.lockPeriods.map { LockPeriodOption(it.minutes().toInt(), it.stringRes()) }

    val lockInterval = securityPreferences.getLockInterval()

    val sections = combine(authRequired, lockInterval, preferences.isHideBalances(), securityPreferences.screenPrivacy()) { authRequired, lockInterval, _, privacy ->
        sections(authRequired, lockInterval, privacy)
    }
        .flowOn(ioDispatcher)
        .catch { error.value = it.errorText().text(context) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private fun sections(authRequired: Boolean, lockInterval: Int, privacy: ScreenPrivacy): List<GemGroup> = settingsService.securitySections(
        GemSecurityInput(
            authenticationEnabled = authRequired,
            authenticationName = null,
            lockPeriod = lockPeriodFromMinutes(lockInterval.toUInt()),
            privacyCover = privacy.cover,
            blockScreenshots = privacy.blockScreenshots,
        ),
    )

    fun setAuthRequired(required: Boolean) {
        if (isUpdatingAuthentication.value) return
        isUpdatingAuthentication.value = true
        viewModelScope.launch(ioDispatcher) {
            try {
                runCatchingCancellable {
                    passwordProtection.setAuthenticationRequired(required)
                    securityPreferences.setAuthRequired(required)
                    authRequired.value = required
                }.onFailure { error.value = it.errorText().text(context) }
            } finally {
                isUpdatingAuthentication.value = false
            }
        }
    }

    fun clearError() {
        error.value = null
    }

    fun setPrivacyCover(enabled: Boolean) = updatePrivacy { securityPreferences.setPrivacyCover(enabled) }

    fun setBlockScreenshots(enabled: Boolean) = updatePrivacy { securityPreferences.setBlockScreenshots(enabled) }

    private fun updatePrivacy(write: () -> Unit) = viewModelScope.launch(ioDispatcher) {
        runCatchingCancellable { write() }.onFailure { error.value = it.errorText().text(context) }
    }

    fun setLockInterval(minutes: Int) = viewModelScope.launch(ioDispatcher) {
        securityPreferences.setLockInterval(minutes)
    }

    fun setHideBalances() {
        viewModelScope.launch(ioDispatcher) {
            preferences.hideBalances()
        }
    }
}
