package com.hust.smart_locker.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey val id: Int,
    val title: String,
    val content: String,
    @SerializedName("isRead") val isRead: Boolean,
    @SerializedName("created_at") val time: String,
    @SerializedName("userId") val userId: Int,
)
