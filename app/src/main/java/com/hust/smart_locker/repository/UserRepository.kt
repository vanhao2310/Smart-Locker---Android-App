package com.hust.smart_locker.repository

import androidx.lifecycle.LiveData
import com.hust.smart_locker.data.dao.UserDao
import com.hust.smart_locker.model.User
import com.hust.smart_locker.service.ApiService

class UserRepository(private val apiService: ApiService, private val userDao: UserDao) {

    suspend fun login(username: String, password: String): User? {
        val response = apiService.login(username, password)
        if (response.isSuccessful) {
            return response.body()
        } else {
            throw Exception(response.errorBody()?.string())
        }
    }

    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    fun getUser(): LiveData<User?> {
        return userDao.getUser()
    }

    suspend fun deleteAllUsers() {
        userDao.deleteAllUsers()
    }
}
