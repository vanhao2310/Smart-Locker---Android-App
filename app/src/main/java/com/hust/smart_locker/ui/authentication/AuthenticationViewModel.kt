package com.hust.smart_locker.ui.authentication

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.smart_locker.data.models.User
import com.hust.smart_locker.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthenticationViewModel @Inject constructor(
    private val userRepository: UserRepository
): ViewModel() {
    private val _loginResult = MutableLiveData<Result<User>>()
    val loginResult: LiveData<Result<User>> = _loginResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun login(username: String, password: String) {
        viewModelScope.launch {
            viewModelScope.launch {
                try {
                    _isLoading.value = true
                    val result = userRepository.login(username, password)
                    _loginResult.postValue(result)
                } catch (e: Exception) {
                    _loginResult.value = Result.failure(e)
                } finally {
                    _isLoading.value = false
                }

            }
        }
    }

    fun signup(fullName: String, username: String, email: String, password: String, confirmPassword: String) {
        if (password != confirmPassword) {
            _loginResult.value = Result.failure(Exception("Mật khẩu không khớp"))
            return
        }
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val result = userRepository.signup(fullName, username, email, password, confirmPassword)
                _loginResult.postValue(result)
            } catch (e: Exception) {
                _loginResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}