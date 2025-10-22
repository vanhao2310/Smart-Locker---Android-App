package com.hust.smart_locker.ui.notification

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.smart_locker.data.models.Notification
import com.hust.smart_locker.data.models.User
import com.hust.smart_locker.data.repository.NotificationRepository
import com.hust.smart_locker.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository
): ViewModel() {
    private val _userLiveData: MediatorLiveData<User> = MediatorLiveData<User>()
    val userLiveData: LiveData<User> = _userLiveData
    private val _notificationsLiveData: MediatorLiveData<List<Notification>> = MediatorLiveData<List<Notification>>()
    val notificationsLiveData: LiveData<List<Notification>> = _notificationsLiveData

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        observeUserFromDB()
        observeNotificationsFromDB()
    }

    private fun observeUserFromDB() {
        val user = userRepository.getUserInfo()
        _userLiveData.addSource(user) {u ->
            _userLiveData.value = u
            if (u != null) {
                refresh(u.id)   // gọi khi chắc chắn có user id
            }
        }
    }


    private fun observeNotificationsFromDB() {
        val notifications = notificationRepository.getAllNotificationsFromDB()
        _notificationsLiveData.addSource(notifications) { n ->
            _notificationsLiveData.value = n
        }
    }

    fun updateNotificationStatus(notificationId: Int, isRead: Boolean) {
        viewModelScope.launch {
            try {
                notificationRepository.updateNotificationStatus(notificationId, isRead)
            } catch (e: Exception) {
                Log.e("Error", e.toString())
            }
        }
    }

    private fun refresh(userId: Int) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                notificationRepository.getNotificationsRemote(userId)
            } catch (e: Exception) {
                Log.e("Error", e.toString())
                _notificationsLiveData.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val userId = userLiveData.value?.id ?: return@launch
                notificationRepository.getNotificationsRemote(userId)
            } catch (e: Exception) {
                Log.e("Error", e.toString())
                _notificationsLiveData.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }


}