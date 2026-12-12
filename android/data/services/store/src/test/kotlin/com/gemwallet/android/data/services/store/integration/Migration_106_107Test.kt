package com.gemwallet.android.data.services.store.integration

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.gemwallet.android.data.services.store.database.di.Migration_106_107
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Migration_106_107Test {
    private val testDb = "migration-106-107-test"

    @get:Rule
    val helper = gemDatabaseMigrationTestHelper()

    @Before
    fun setUp() {
        InstrumentationRegistry.getInstrumentation().targetContext.deleteDatabase(testDb)
    }

    @Test
    fun removesPerpetualCacheAndKeepsWalletData() {
        helper.createDatabase(testDb, 106).use { database ->
            database.execSQL("INSERT INTO wallets (id, name, type, position, pinned, `index`) VALUES ('wallet', 'Test Wallet', 'Multicoin', 0, 0, 0)")
            database.execSQL(
                "INSERT INTO asset (id, name, symbol, decimals, type, chain, is_enabled, is_buy_enabled, is_sell_enabled, is_swap_enabled, is_stake_enabled, rank) VALUES " +
                    "('hypercore_spot::USDC', 'USDC', 'USDC', 6, 'Spot', 'hypercore', 1, 0, 0, 1, 0, 1), " +
                    "('hypercore_perpetual::USDC', 'USDC', 'USDC', 6, 'Perpetual', 'hypercore', 1, 0, 0, 0, 0, 1)",
            )
            database.execSQL(
                "INSERT INTO balances (asset_id, wallet_id, available, available_amount, frozen, frozen_amount, locked, locked_amount, staked, staked_amount, " +
                    "pending, pending_amount, rewards, rewards_amount, reserved, reserved_amount, withdrawable, withdrawableAmount, total_amount, is_active, is_pinned, is_visible) " +
                    "SELECT id, 'wallet', '70', 70, '0', 0, '0', 0, '0', 0, '0', 0, '0', 0, '0', 0, '0', 0, 70, 1, 0, 1 FROM asset",
            )
            database.execSQL(
                "INSERT INTO perpetuals (id, name, provider, assetId, identifier, price, pricePercentChange24h, openInterest, volume24h, funding, maxLeverage, isIsolatedOnly, isEnabled, isPinned) " +
                    "VALUES ('hypercore_USDC', 'USDC', 'Hypercore', 'hypercore_perpetual::USDC', 'USDC', 1, 0, 0, 0, 0, 1, 0, 1, 0)",
            )
            database.execSQL("INSERT INTO search (`query`, perpetualId, priority) VALUES ('usd', 'hypercore_USDC', 1)")
            database.execSQL("INSERT INTO search (`query`, assetId, priority) VALUES ('usd', 'hypercore_perpetual::USDC', 1)")
            database.execSQL(
                "INSERT INTO recent_assets (asset_id, wallet_id, type, addedAt) VALUES " +
                    "('hypercore_spot::USDC', 'wallet', 'Search', 0), ('hypercore_perpetual::USDC', 'wallet', 'Perpetual', 0)",
            )
            database.execSQL("INSERT INTO asset_lists (id, name, count) VALUES ('stable', 'Stable', 2)")
            database.execSQL("INSERT INTO search (`query`, listId, priority) VALUES ('usd', 'stable', 3)")
            database.execSQL("INSERT INTO search (`query`, assetId, priority) VALUES ('usd', 'hypercore_spot::USDC', 2)")
            database.execSQL("INSERT INTO banners (id, state, event) VALUES ('promo', 'Active', 'TradePerpetuals'), ('warning', 'Active', 'SuspiciousAsset')")
        }

        helper.runMigrationsAndValidate(testDb, 107, true, Migration_106_107).use { database ->
            database.query("SELECT assetId, listId, priority FROM search WHERE `query` = 'usd' ORDER BY priority").use { cursor ->
                assertEquals(2, cursor.count)
                cursor.moveToFirst()
                assertEquals("hypercore_spot::USDC", cursor.getString(0))
                assertEquals(2, cursor.getInt(2))
                cursor.moveToNext()
                assertEquals("stable", cursor.getString(1))
                assertEquals(3, cursor.getInt(2))
            }
            database.query("SELECT asset_id, available FROM balances").use { cursor ->
                assertEquals(1, cursor.count)
                cursor.moveToFirst()
                assertEquals("hypercore_spot::USDC", cursor.getString(0))
                assertEquals("70", cursor.getString(1))
            }
            database.query("SELECT type FROM recent_assets").use { cursor ->
                assertEquals(1, cursor.count)
                cursor.moveToFirst()
                assertEquals("Search", cursor.getString(0))
            }
            database.query("SELECT event FROM banners").use { cursor ->
                assertEquals(1, cursor.count)
                cursor.moveToFirst()
                assertEquals("SuspiciousAsset", cursor.getString(0))
            }
        }
    }
}
