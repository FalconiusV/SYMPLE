package com.example.symple03.data.local.dao

import androidx.room.*
import com.example.symple03.data.local.entity.UserProfile

@Dao
interface UserProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: UserProfile)

    @Update
    suspend fun update(profile: UserProfile)

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun get(): UserProfile?

    @Query("DELETE FROM user_profile")
    suspend fun deleteAll()
}
