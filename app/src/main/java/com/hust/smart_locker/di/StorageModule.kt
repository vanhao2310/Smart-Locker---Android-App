package com.hust.smart_locker.di

import com.hust.smart_locker.data.local.SessionManager
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides
    @Singleton
    fun provideStorageManager(@ApplicationContext context: Context): SessionManager{
        return SessionManager(context)
    }
}