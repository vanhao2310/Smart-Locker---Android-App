package com.hust.smart_locker.data.models.rq_rsp_object

import com.hust.smart_locker.data.models.User

data class LoginResponse(
    val id: Int,
    val email: String,
    val username: String,
    val fullName: String,
    val isBlock: Boolean,
    val message: String
) {
    // Hàm tiện ích để chuyển từ Response sang Entity User
    fun toUserEntity(): User {
        return User(id, email, username, fullName, isBlock)
    }
}
