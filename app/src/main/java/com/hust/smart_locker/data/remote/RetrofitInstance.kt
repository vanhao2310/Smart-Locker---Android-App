package com.hust.smart_locker.data.remote

import com.hust.smart_locker.data.local.SessionManager
import android.content.Context
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    private const val BASE_URL = "http://10.0.2.2:3000/api/"

    fun getInstance(context: Context): Retrofit {
        val sessionManager = SessionManager(context)

        val okHttpClient = OkHttpClient.Builder()
            // Interceptor 1: Thêm cookie đã lưu vào header của request
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                val token = sessionManager.fetchAuthToken()
                if (token != null) {
                    val newRequest = originalRequest.newBuilder()
                        .header("Cookie", token)
                        .build()
                    chain.proceed(newRequest)
                } else {
                    chain.proceed(originalRequest)
                }
            }
            // Interceptor 2: Đọc và lưu cookie từ response
            .addInterceptor { chain ->
                val originalResponse = chain.proceed(chain.request())
                // Kiểm tra header "Set-Cookie"
                if (originalResponse.headers("Set-Cookie").isNotEmpty()) {
                    val cookie = originalResponse.headers("Set-Cookie")[0]

                    sessionManager.saveAuthToken(cookie.substringBefore(";"))
                }
                originalResponse
            }
            .build()



        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}