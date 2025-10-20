package com.hust.smart_locker.data.repository

import android.util.Log
import androidx.lifecycle.LiveData
import com.hust.smart_locker.data.local.Dao
import com.hust.smart_locker.data.models.Notification
import com.hust.smart_locker.data.models.rq_rsp_object.NotificationResponse
import com.hust.smart_locker.data.models.rq_rsp_object.UpdateNotificationRequest
import com.hust.smart_locker.data.remote.SmartLockerApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val apiService: SmartLockerApi,
    private val dao: Dao
) {
    suspend fun getNotificationsRemote(userId: Int): Result<NotificationResponse> {
        return withContext(Dispatchers.IO) {
            try{
                val response = apiService.getAllNotificationsByUserId(userId)
                if (response.isSuccessful) {
                    val notificationResponse = response.body()
                    if (notificationResponse != null) {
                        dao.insertListNotification(notificationResponse.notifications)
                        Result.success(notificationResponse)
                    } else {
                        Log.e("Error", "Get list notifications response body is null")
                        Result.failure(Exception("Response body is null"))
                    }
                } else {
                    Log.e("Error", response.toString())
                    Log.e("Error", "Get list notifications failed with code: ${response.code()}")
                    Result.failure(Exception("Error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e("Error", e.toString())
                Result.failure(e)
            }
        }
    }

    suspend fun updateNotificationStatus(notificationId: Int, isRead: Boolean) {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.updateNotificationStatus(UpdateNotificationRequest(notificationId, isRead))
                if (response.isSuccessful) {
                    val notification = response.body()
                    Log.e("Log", notification.toString())
                    if (notification != null) {
                        dao.updateNotification(notification)
                    } else {
                        Log.e("Error", "Update notification response body is null")
                    }
                } else {
                    Log.e("Error", "Update notification failed with code: ${response.code()} response msg: ${response.message()}")
                }
            } catch (e: Exception) {
                Log.e("Error", e.toString())
            }
        }
    }

    fun getAllNotificationsFromDB(): LiveData<List<Notification>> {
        return dao.getAllNotifications()
    }
}