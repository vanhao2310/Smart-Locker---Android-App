package com.hust.smart_locker.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hust.smart_locker.data.models.History
import com.hust.smart_locker.data.models.Locker
import com.hust.smart_locker.data.models.Notification
import com.hust.smart_locker.data.models.User

@Dao
interface Dao {

    //User Dao
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)
    @Query("SELECT * FROM users LIMIT 1")
    fun getUser(): LiveData<User>
    @Update
    fun updateUserInfo(user: User)
    @Query("DELETE FROM users")
    suspend fun clearUser()


    //Locker Dao
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListLocker(lockers: List<Locker>)
    @Update
    suspend fun updateLocker(locker: Locker)
    @Query("SELECT * FROM lockers")
    fun getAllLockers(): LiveData<List<Locker>>
    @Query("DELETE FROM lockers")
    suspend fun clearLockers()


    //Notification Dao
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListNotification(notifications: List<Notification>)
    @Update
    suspend fun updateNotification(notification: Notification)
    @Query("SELECT * FROM notifications ORDER BY time DESC")
    fun getAllNotifications(): LiveData<List<Notification>>
    @Query("DELETE FROM notifications")
    suspend fun clearNotifications()


    //History Dao
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListHistory(histories: List<History>)
    @Query("SELECT * FROM use_log ORDER BY time DESC")
    fun getAllHistory(): LiveData<List<History>>
    @Query("DELETE FROM use_log")
    suspend fun clearHistory()

}