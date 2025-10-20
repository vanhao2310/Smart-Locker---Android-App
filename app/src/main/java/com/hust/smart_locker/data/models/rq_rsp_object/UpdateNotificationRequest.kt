package com.hust.smart_locker.data.models.rq_rsp_object

data class UpdateNotificationRequest(
    val notificationId: Int,
    val isRead: Boolean,
)