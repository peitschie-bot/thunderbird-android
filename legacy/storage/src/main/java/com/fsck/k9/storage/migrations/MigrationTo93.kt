package com.fsck.k9.storage.migrations

import android.database.sqlite.SQLiteDatabase

/**
 * Adds the `aggregate_tab` column to the `folders` table.
 *
 * The column marks a folder as being an aggregate (label) tab, e.g. a Gmail-style category tab
 * that spans multiple IMAP folders.
 */
internal class MigrationTo93(private val db: SQLiteDatabase) {
    fun addFoldersAggregateTabColumn() {
        db.execSQL("ALTER TABLE folders ADD aggregate_tab INTEGER DEFAULT 0")
    }
}
