package com.hust.smart_locker.data.models.rq_rsp_object

data class SignupRequest(
    val fullName: String,
    val username: String,
    val email: String,
    val password: String,
    val confirmPassword: String
)
