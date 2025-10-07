package com.hust.smart_locker.service

import com.hust.smart_locker.model.User
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface ApiService {

    @FormUrlEncoded
    @POST("api/users/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<User>
}
