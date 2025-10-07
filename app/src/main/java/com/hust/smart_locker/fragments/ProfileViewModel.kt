package com.hust.smart_locker.fragments

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.hust.smart_locker.data.AppDatabase
import com.hust.smart_locker.data.UserDao
import com.hust.smart_locker.data.UserRepository
import com.hust.smart_locker.model.User
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val userRepository: UserRepository
    val user: LiveData<User>

    init {
        val userDao = AppDatabase.getDatabase(application).userDao()
        userRepository = UserRepository(userDao as UserDao)
        user = userRepository.getLoggedInUser()
    }
}
