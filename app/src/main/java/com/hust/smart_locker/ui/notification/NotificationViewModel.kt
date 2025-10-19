package com.hust.smart_locker.ui.notification

import androidx.lifecycle.ViewModel
import com.hust.smart_locker.data.repository.NotificationRepository
import com.hust.smart_locker.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository
): ViewModel(){

}