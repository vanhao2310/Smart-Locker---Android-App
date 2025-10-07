package com.hust.smart_locker.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Int,
    val email: String,
    val username: String,
    val fullName: String,
    val isBlock: Boolean,
    val message: String? = null
)
