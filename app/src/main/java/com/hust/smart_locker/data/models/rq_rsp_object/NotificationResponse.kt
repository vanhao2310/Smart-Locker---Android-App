package com.hust.smart_locker.data.models.rq_rsp_object

import com.hust.smart_locker.data.models.Notification

data class NotificationResponse(
    val notifications: List<Notification>
)
