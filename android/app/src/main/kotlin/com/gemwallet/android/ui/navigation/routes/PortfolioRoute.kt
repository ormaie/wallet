package com.gemwallet.android.ui.navigation.routes

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.gemwallet.android.features.wallet.presents.PortfolioScreen
import kotlinx.serialization.Serializable

@Serializable
data object PortfolioRoute : NavKey

fun EntryProviderScope<NavKey>.portfolioScreen(onCancel: () -> Unit) {
    entry<PortfolioRoute> {
        PortfolioScreen(onCancel = onCancel)
    }
}
