package com.takipatlas.mobile.data

import android.content.Context
import androidx.room.Room

object AtlasDatabaseFactory {
    @Volatile private var instance: AtlasDatabase? = null

    fun get(context: Context): AtlasDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
            context.applicationContext,
            AtlasDatabase::class.java,
            "takip_atlas_mobile.db"
        ).build().also { instance = it }
    }
}
