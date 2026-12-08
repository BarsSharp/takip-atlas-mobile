package com.takipatlas.mobile.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A stable numeric Instagram PK is the identity; usernames can change. */
@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val pk: String,
    val username: String,
    val lastSeenAt: Long
)
