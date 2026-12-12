package com.gemwallet.android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation3.runtime.NavKey
import com.gemwallet.android.domains.swap.SwapItemType
import com.gemwallet.android.model.Session
import com.gemwallet.android.ui.LocalNavigationService
import com.wallet.core.primitives.AssetId
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable

@Serializable
data object WalletRootRoute : NavKey

data class SwapSelection(val itemType: SwapItemType, val assetId: AssetId)

@Composable
fun rememberWalletNavigationState(startDestination: NavKey, currentTab: MutableState<String>, session: StateFlow<Session?>): WalletNavigator {
    val navigationService = LocalNavigationService.current
    val scope = rememberCoroutineScope()
    val backStack = rememberWalletNavBackStack(startDestination)
    return remember(backStack, currentTab, navigationService, session, scope) {
        WalletNavigator(
            backStack = backStack,
            currentTab = currentTab,
            navigationService = navigationService,
            session = session,
            scope = scope,
        )
    }
}
