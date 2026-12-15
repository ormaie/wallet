package com.gemwallet.android.features.wallet.viewmodels

import com.gemwallet.android.application.IoDispatcher
import com.gemwallet.android.application.session.cases.GetSession
import com.gemwallet.android.data.services.store.queries.BannersQuery
import com.gemwallet.android.data.services.store.queries.ChainAssetQuery
import com.gemwallet.android.ext.toAssetId
import com.gemwallet.android.ext.toGem
import com.gemwallet.android.ext.toIdentifier
import com.wallet.core.primitives.AssetId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import uniffi.gemstone.GemAssetDetailsInput
import uniffi.gemstone.GemAssetDetailsServiceInterface
import uniffi.gemstone.GemHeaderActions
import uniffi.gemstone.feeAssetId
import javax.inject.Inject

class WalletAssetButtons @Inject constructor(
    private val session: GetSession,
    private val assets: ChainAssetQuery,
    private val banners: BannersQuery,
    private val details: GemAssetDetailsServiceInterface,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    operator fun invoke(walletId: String, assetId: AssetId): Flow<GemHeaderActions?> = flow<GemHeaderActions?> {
        val feeId = feeAssetId(assetId.toIdentifier()).toAssetId() ?: assetId
        val buttons = combine(session(), assets(walletId, assetId, feeId), banners()) { current, chain, warnings ->
            if (current == null || current.wallet.id.id != walletId || chain == null) return@combine null
            details.details(
                GemAssetDetailsInput(
                    wallet = current.wallet.toGem(),
                    assetData = chain.assetData.toGem(),
                    currency = current.currency.toGem(),
                    banners = warnings.map { it.toGem() },
                    feeBalanceMetadata = chain.feeAssetData.balance.metadata?.toGem(),
                ),
            ).header.actions
        }
        emitAll(buttons)
    }.flowOn(ioDispatcher)
}
