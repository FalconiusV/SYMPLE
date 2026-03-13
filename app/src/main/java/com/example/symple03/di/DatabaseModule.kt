package com.example.symple03.di

import android.content.Context
import androidx.room.Room
import com.example.symple03.data.local.AppDatabase
import com.example.symple03.data.local.PreferencesManager
import com.example.symple03.data.local.dao.MenstrualCycleDao
import com.example.symple03.data.local.dao.MenstrualDayDao
import com.example.symple03.data.local.dao.UserProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideMenstrualDayDao(database: AppDatabase): MenstrualDayDao {
        return database.menstrualDayDao()
    }

    @Provides
    fun provideMenstrualCycleDao(database: AppDatabase): MenstrualCycleDao {
        return database.menstrualCycleDao()
    }

    @Provides
    fun provideUserProfileDao(database: AppDatabase): UserProfileDao {
        return database.userProfileDao()
    }

    @Provides
    @Singleton
    fun providePreferencesManager(@ApplicationContext context: Context): PreferencesManager {
        return PreferencesManager(context)
    }
}
