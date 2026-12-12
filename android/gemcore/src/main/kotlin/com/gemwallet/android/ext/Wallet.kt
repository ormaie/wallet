package com.gemwallet.android.ext

import com.wallet.core.primitives.Account
import com.wallet.core.primitives.AssetId
import com.wallet.core.primitives.Chain
import com.wallet.core.primitives.Wallet
import com.wallet.core.primitives.WalletListItem

fun Wallet.getAccount(chain: Chain): Account? = accounts.firstOrNull { it.chain == chain }

fun Wallet.getAccount(assetId: AssetId): Account? = getAccount(assetId.chain)

val Wallet.chainIds: List<String> get() = accounts.map { it.chain.string }

val Wallet.listItem: WalletListItem get() = WalletListItem(id = id, name = name, index = index, isPinned = isPinned, imageUrl = imageUrl)
