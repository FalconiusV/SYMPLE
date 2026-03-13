package com.example.symple03.di

import com.example.symple03.data.local.PreferencesManager
import com.example.symple03.data.local.dao.MenstrualCycleDao
import com.example.symple03.data.local.dao.MenstrualDayDao
import com.example.symple03.data.local.dao.UserProfileDao
import com.example.symple03.data.repository.MenstrualRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideMenstrualRepository(
        dayDao: MenstrualDayDao,
        cycleDao: MenstrualCycleDao,
        userProfileDao: UserProfileDao,
        preferencesManager: PreferencesManager
    ): MenstrualRepository {
        return MenstrualRepository(dayDao, cycleDao, userProfileDao, preferencesManager)
    }
}
