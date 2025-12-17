package com.hust.smart_locker.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "use_log")
data class History (
    @PrimaryKey val id: Int,
    val userId: Int,
    val lockerId: String,
    val action: String,
    val method: String, // MOBILE_APP, RFID_CARD, ADMIN
    @SerializedName("created_at")val time: String,
    // userType được bỏ qua (không cần lưu vào database)
)