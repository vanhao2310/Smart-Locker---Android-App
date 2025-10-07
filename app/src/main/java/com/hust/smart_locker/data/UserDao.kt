package com.hust.smart_locker.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hust.smart_locker.model.User

@Dao
interface UserDao {

    @Query("SELECT * FROM users LIMIT 1")
    fun getLoggedInUser(): LiveData<User>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: User)
}
