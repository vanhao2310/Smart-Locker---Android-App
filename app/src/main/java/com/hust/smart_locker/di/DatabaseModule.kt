package com.hust.smart_locker.di

import android.content.Context
import com.hust.smart_locker.data.local.Dao
import com.hust.smart_locker.data.local.SmartLockerDB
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
    fun provideDatabase(@ApplicationContext context: Context):  SmartLockerDB{
        return SmartLockerDB.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideDao(smartLockerDB: SmartLockerDB): Dao {
        return smartLockerDB.dao()
    }
}