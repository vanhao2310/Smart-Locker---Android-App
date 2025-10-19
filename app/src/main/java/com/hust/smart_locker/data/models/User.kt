package com.hust.smart_locker.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Int,
    val email: String,
    val username: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("is_block")val isBlock: Boolean
)
