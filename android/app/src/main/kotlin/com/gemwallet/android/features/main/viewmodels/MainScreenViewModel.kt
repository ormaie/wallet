package com.gemwallet.android.features.main.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gemwallet.android.PendingNavigationCoordinator
import com.gemwallet.android.application.session.cases.GetCurrentWalletId
import com.gemwallet.android.data.services.store.queries.TransactionsCountQuery
import com.gemwallet.android.ext.toPrimitives
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uniffi.gemstone.pendingActivityFilters
import uniffi.gemstone.showsScanReceiveSelector
import java.io.IOException
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MainScreenViewModel @Inject constructor(
    getCurrentWalletId: GetCurrentWalletId,
    private val pendingNavigationCoordinator: PendingNavigationCoordinator,
    transactionsCountQuery: TransactionsCountQuery,
    private val homeActions: HomeActionPreference,
) : ViewModel() {
    val inlineActions = homeActions.showInline.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setInlineActions(enabled: Boolean) {
        viewModelScope.launch {
            try {
                homeActions.setInline(enabled)
            } catch (error: IOException) {
                Log.e("HomeLayout", "Unable to save quick action placement", error)
            }
        }
    }

    val pendingTxCount: StateFlow<Int> = getCurrentWalletId()
        .flatMapLatest { walletId -> transactionsCountQuery(walletId, pendingActivityFilters().toPrimitives()) }
        .filterNotNull()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val showsScanReceiveSelector: StateFlow<Boolean> = getCurrentWalletId()
        .map { showsScanReceiveSelector(it.id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun onScan(code: String) = pendingNavigationCoordinator.pendScan(code)
}
