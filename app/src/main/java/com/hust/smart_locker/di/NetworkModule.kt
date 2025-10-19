package com.hust.smart_locker.di

import com.hust.smart_locker.data.local.SessionManager
import android.content.Context
import com.hust.smart_locker.data.remote.RetrofitInstance
import com.hust.smart_locker.data.remote.SmartLockerApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideRetrofit(@ApplicationContext context: Context): Retrofit {
        return RetrofitInstance.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideApi(retrofit: Retrofit): SmartLockerApi {
        return retrofit.create(SmartLockerApi::class.java)
    }
}