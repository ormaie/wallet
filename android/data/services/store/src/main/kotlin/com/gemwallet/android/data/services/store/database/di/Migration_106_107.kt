package com.gemwallet.android.data.services.store.database.di

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migration_106_107 : Migration(106, 107) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE search RENAME TO search_old")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `search` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`query` TEXT NOT NULL, " +
                "`assetId` TEXT, " +
                "`listId` TEXT, " +
                "`priority` INTEGER NOT NULL, " +
                "FOREIGN KEY(`assetId`) REFERENCES `asset`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                "FOREIGN KEY(`listId`) REFERENCES `asset_lists`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL(
            "INSERT INTO search (id, `query`, assetId, listId, priority) " +
                "SELECT id, `query`, assetId, listId, priority FROM search_old WHERE perpetualId IS NULL " +
                "AND (assetId IS NULL OR assetId NOT IN (SELECT id FROM asset WHERE type = 'Perpetual'))",
        )
        db.execSQL("DROP TABLE search_old")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_search_query ON search (`query`)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_search_assetId_query ON search (assetId, `query`)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_search_listId_query ON search (listId, `query`)")
        db.execSQL("DROP TABLE perpetuals_positions")
        db.execSQL("DROP TABLE perpetuals")
        db.execSQL("DELETE FROM recent_assets WHERE type = 'Perpetual'")
        db.execSQL("DELETE FROM banners WHERE event = 'TradePerpetuals'")
        db.execSQL("DELETE FROM balances WHERE asset_id IN (SELECT id FROM asset WHERE type = 'Perpetual')")
    }
}
