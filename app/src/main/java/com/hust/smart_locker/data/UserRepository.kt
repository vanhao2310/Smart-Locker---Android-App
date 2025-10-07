package com.hust.smart_locker.data

import androidx.lifecycle.LiveData
import com.hust.smart_locker.model.User

class UserRepository(private val userDao: UserDao) {

    fun getLoggedInUser(): LiveData<User> {
        return userDao.getLoggedInUser()
    }

    suspend fun insert(user: User) {
        userDao.insert(user)
    }
}
