package com.hust.smart_locker.data.models

import com.google.gson.annotations.SerializedName

data class Card(
    @SerializedName("cardId")
    val cardId: String,
    @SerializedName("userId")
    val userId: Int,
    @SerializedName("isueDate")
    val issueDate: String,
    @SerializedName("expiryDate")
    val expiryDate: String,
    @SerializedName("status")
    val status: String, // ACTIVE, INACTIVE, etc.
    @SerializedName("isLocked")
    val isLocked: Boolean? = null, // true = khóa, false = mở khóa
    @SerializedName("cardType")
    val cardType: String, // USER, ADMIN, etc.
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

