package com.hust.smart_locker.data.models.rq_rsp_object

import com.google.gson.annotations.SerializedName

data class CardRegistrationRequest(
    @SerializedName("request_id")
    val requestId: Int,
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("process_status")
    val processStatus: String, // REQUEST, APPROVED, REJECTED
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

