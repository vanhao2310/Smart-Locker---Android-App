package com.hust.smart_locker.data.repository

import android.util.Log
import androidx.lifecycle.LiveData
import com.hust.smart_locker.data.local.Dao
import com.hust.smart_locker.data.models.rq_rsp_object.LoginRequest
import com.hust.smart_locker.data.models.rq_rsp_object.SignupRequest
import com.hust.smart_locker.data.models.User
import com.hust.smart_locker.data.remote.SmartLockerApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import javax.inject.Inject
import javax.inject.Singleton


@Singleton  //chi tao 1 instance duy nhat
class UserRepository @Inject constructor(
    private val apiService: SmartLockerApi,
    private val dao: Dao,
    private val sessionManager: com.hust.smart_locker.data.local.SessionManager
) {

    suspend fun login(username: String, password: String): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                val loginRequest = LoginRequest(username, password)
                val response = apiService.login(loginRequest)

                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse != null) {
                        // Xóa dữ liệu cũ của user trước đó trước khi insert user mới
                        clearAllUserData()
                        val user = loginResponse.toUserEntity()
                        dao.insertUser(user)
                        Result.success(user)
                    } else {
                        Result.failure(Exception("Login response body is null"))
                    }
                } else {
                    Result.failure(Exception(when (response.code()) {
                        400 -> "Tài khoản hoặc mật khẩu không đúng"
                        500 -> "Lỗi server"
                        else -> "Lỗi đăng nhập"
                    }))
                }
            } catch (e: Exception) {
                Log.e("Error", e.toString())
                Result.failure(e)
            }

        }
    }

    fun getUserInfo(): LiveData<User> {
        return dao.getUser()
    }

    suspend fun signup(fullName: String, username: String, email: String, password: String, confirmPassword: String): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                val signupRequest = SignupRequest(fullName, username, email, password, confirmPassword)
                val response = apiService.signup(signupRequest)

                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse != null) {
                        clearAllUserData()
                        val user = loginResponse.toUserEntity()
                        dao.insertUser(user)
                        Result.success(user)
                    } else {
                        Result.failure(Exception("Signup response body is null"))
                    }
                } else {
                    Result.failure(Exception(when (response.code()) {
                        400 -> "Dữ liệu không hợp lệ hoặc tài khoản đã tồn tại"
                        500 -> "Lỗi server"
                        else -> "Lỗi đăng ký"
                    }))
                }
            } catch (e: Exception) {
                Log.e("Error", e.toString())
                Result.failure(e)
            }
        }
    }

    suspend fun logout() {
        withContext(Dispatchers.IO) {
            clearAllUserData()
            sessionManager.clearAuthToken()
        }
    }

    private suspend fun clearAllUserData() {
        dao.clearUser()
        dao.clearHistory()
        dao.clearNotifications()
        dao.clearLockers()
    }

}


