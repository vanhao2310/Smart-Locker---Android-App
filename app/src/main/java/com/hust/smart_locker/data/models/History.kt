package com.hust.smart_locker.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName

@Entity(tableName = "use_log")
data class History (
    @PrimaryKey val id: Int,
    @SerialName("user_id") val userId: Int,
    @SerialName("locker_id") val lockerId: String,
    val action: String,
    @SerialName("created_at")val time: String,
)