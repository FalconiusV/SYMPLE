package com.example.symple03.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1, // singleton
    val name: String = "",
    val averageCycleLength: Int = 28,
    val lastSignInTimestamp: Long = 0L
)
