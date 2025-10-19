package com.hust.smart_locker.data.models

data class UpdateNotificationRequest(
    val notificationId: Int,
    val isRead: Boolean,
)