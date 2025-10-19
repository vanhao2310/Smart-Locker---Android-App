package com.hust.smart_locker.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName

@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey val id: Int,
    val title: String,
    val content: String,
    @SerialName("is_read")val isRead: Boolean,
    @SerialName("user_id")val userId: Int,
    @SerialName("created_at")val time: String
)
