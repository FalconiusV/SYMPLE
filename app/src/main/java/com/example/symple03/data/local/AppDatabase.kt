package com.example.symple03.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.symple03.data.local.dao.MenstrualCycleDao
import com.example.symple03.data.local.dao.MenstrualDayDao
import com.example.symple03.data.local.dao.UserProfileDao
import com.example.symple03.data.local.entity.MenstrualCycle
import com.example.symple03.data.local.entity.MenstrualDay
import com.example.symple03.data.local.entity.UserProfile

@Database(
    entities = [MenstrualDay::class, MenstrualCycle::class, UserProfile::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun menstrualDayDao(): MenstrualDayDao
    abstract fun menstrualCycleDao(): MenstrualCycleDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        const val DATABASE_NAME = "symple_database"
    }
}
