package com.hust.smart_locker.data.remote

import com.hust.smart_locker.data.models.rq_rsp_object.ListLockerResponse
import com.hust.smart_locker.data.models.rq_rsp_object.LoginRequest
import com.hust.smart_locker.data.models.rq_rsp_object.LoginResponse
import com.hust.smart_locker.data.models.Notification
import com.hust.smart_locker.data.models.rq_rsp_object.HistoriesResponse
import com.hust.smart_locker.data.models.rq_rsp_object.NotificationResponse
import com.hust.smart_locker.data.models.rq_rsp_object.UpdateNotificationRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SmartLockerApi {
    @POST("users/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("control/")
    suspend fun getAllLockers(): Response<ListLockerResponse>
    @POST("control/open")
    suspend fun openLocker(@Body body: Map<String, String>): Response<Map<String, String>>
    @POST("control/borrow")
    suspend fun borrowLocker(@Body body: Map<String, String>): Response<Map<String, String>>
    @POST("control/return")
    suspend fun returnLocker(@Body body: Map<String, String>): Response<Map<String, String>>


    @GET("notifications/user/{userId}")
    suspend fun getAllNotificationsByUserId(@Path("userId") userId: Int): Response<NotificationResponse>
    @PUT("notifications")
    suspend fun updateNotificationStatus(@Body request: UpdateNotificationRequest): Response<Notification>


    @GET("logs/user/{userId}")
    suspend fun getAllUseLogByUserId(@Path("userId") userId: Int): Response<HistoriesResponse>
}
