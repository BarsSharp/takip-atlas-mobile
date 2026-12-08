package com.takipatlas.mobile.data

import androidx.room.Database
import androidx.room.RoomDatabase

/** Only the initial table. Further schema changes require migrations, never destructive fallback. */
@Database(entities = [AccountEntity::class], version = 1, exportSchema = true)
abstract class AtlasDatabase : RoomDatabase() {
    abstract fun accounts(): AccountDao
}
