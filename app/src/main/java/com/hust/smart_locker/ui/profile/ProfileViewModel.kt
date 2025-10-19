package com.hust.smart_locker.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import com.hust.smart_locker.data.models.User
import com.hust.smart_locker.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
): ViewModel() {
    private val _userLiveData: MediatorLiveData<User> = MediatorLiveData<User>()
    val userLiveData: LiveData<User> = _userLiveData

    init {
        observeUserFromDB()
    }

    private fun observeUserFromDB() {
        val user = userRepository.getUserInfo()
        // MediatorLiveData cho phép lắng nghe LiveData khác
        _userLiveData.addSource(user) { u ->
            _userLiveData.value = u
        }
    }


}