package com.gemwallet.android.data.services.store.integration

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.gemwallet.android.data.services.store.database.di.Migration_107_108
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Migration_107_108Test {
    private val testDb = "migration-107-108-test"

    @get:Rule
    val helper = gemDatabaseMigrationTestHelper()

    @Before
    fun setUp() {
        InstrumentationRegistry.getInstrumentation().targetContext.deleteDatabase(testDb)
    }

    @Test
    fun removesInAppNotificationsAndKeepsWalletData() {
        helper.createDatabase(testDb, 107).use { database ->
            database.execSQL("INSERT INTO wallets (id, name, type, position, pinned, `index`) VALUES ('wallet', 'Test Wallet', 'Multicoin', 0, 0, 0)")
            database.execSQL(
                "INSERT INTO in_app_notifications (id, wallet_id, read_at, created_at, item) VALUES ('notification', 'wallet', NULL, 1, '{}')",
            )
        }

        helper.runMigrationsAndValidate(testDb, 108, true, Migration_107_108).use { database ->
            database.query("SELECT id, name FROM wallets").use { cursor ->
                assertEquals(1, cursor.count)
                cursor.moveToFirst()
                assertEquals("wallet", cursor.getString(0))
                assertEquals("Test Wallet", cursor.getString(1))
            }
            database.query("SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'in_app_notifications'").use { cursor ->
                assertFalse(cursor.moveToFirst())
            }
        }
    }
}
