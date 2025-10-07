package com.hust.smart_locker.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.hust.smart_locker.data.AppDatabase
import com.hust.smart_locker.model.User
import com.hust.smart_locker.repository.UserRepository
import com.hust.smart_locker.service.ApiClient
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val userRepository: UserRepository

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        val userDao = AppDatabase.getDatabase(application).userDao()
        userRepository = UserRepository(ApiClient.apiService, userDao)
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            try {
                val loggedInUser = userRepository.login(username, password)
                _user.postValue(loggedInUser)
                if (loggedInUser != null) {
                    userRepository.insertUser(loggedInUser)
                }
            } catch (e: Exception) {
                _error.postValue(e.message)
            }
        }
    }
}
