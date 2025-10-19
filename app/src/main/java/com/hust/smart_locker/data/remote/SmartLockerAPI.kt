package com.hust.smart_locker.data.remote

import com.hust.smart_locker.data.models.HistoryResponse
import com.hust.smart_locker.data.models.ListLockerResponse
import com.hust.smart_locker.data.models.LoginRequest
import com.hust.smart_locker.data.models.LoginResponse
import com.hust.smart_locker.data.models.Notification
import com.hust.smart_locker.data.models.NotificationResponse
import com.hust.smart_locker.data.models.UpdateNotificationRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface SmartLockerApi {
    @POST("users/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("control/")
    suspend fun getAllLockers(): Response<ListLockerResponse>

    @GET("logs/user/")
    suspend fun getAllHistoryByUserId(@Query("userId") userId: Int): Response<HistoryResponse>


    @GET("notifications/user/")
    suspend fun getAllNotificationsByUserId(@Query("userId") userId: Int): Response<NotificationResponse>
    @PUT("notifications")
    suspend fun updateNotificationStatus(@Body request: UpdateNotificationRequest): Response<Notification>
}
