package com.hust.smart_locker.data.repository

import android.util.Log
import com.hust.smart_locker.data.models.Card
import com.hust.smart_locker.data.models.rq_rsp_object.CardRegistrationRequest
import com.hust.smart_locker.data.models.rq_rsp_object.CardRegistrationResponse
import com.hust.smart_locker.data.models.rq_rsp_object.CardResponse
import com.hust.smart_locker.data.models.rq_rsp_object.LockCardRequest
import com.hust.smart_locker.data.remote.SmartLockerApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CardRepository @Inject constructor(
    private val apiService: SmartLockerApi
) {
    suspend fun getMyCard(): Result<Card?> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getMyCard()
                if (response.isSuccessful) {
                    val cardResponse = response.body()
                    if (cardResponse != null) {
                        Result.success(cardResponse.card)
                    } else {
                        Result.success(null)
                    }
                } else {
                    when (response.code()) {
                        404 -> {
                            // Card not found - user doesn't have a card
                            Result.success(null)
                        }
                        401 -> {
                            Result.failure(Exception("Unauthorized"))
                        }
                        else -> {
                            Log.e("Error", "Get card failed with code: ${response.code()}")
                            Result.failure(Exception("Error: ${response.code()}"))
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("Error", e.toString())
                Result.failure(e)
            }
        }
    }

    suspend fun registerCard(): Result<CardRegistrationRequest?> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.registerCard()
                // Success code is 201 according to API spec
                if (response.isSuccessful && (response.code() == 200 || response.code() == 201)) {
                    val registrationResponse = response.body()
                    if (registrationResponse != null) {
                        Log.d("CardRepository", "Card registration successful: ${registrationResponse.request}")
                        Result.success(registrationResponse.request)
                    } else {
                        Log.e("Error", "Register card response body is null")
                        Result.failure(Exception("Response body is null"))
                    }
                } else {
                    // Read error body for better error message
                    val errorBody = try {
                        response.errorBody()?.string() ?: ""
                    } catch (e: Exception) {
                        "Cannot read error body: ${e.message}"
                    }
                    
                    Log.e("Error", "Register card failed with code: ${response.code()}")
                    Log.e("Error", "Error body: $errorBody")
                    Log.e("Error", "Response headers: ${response.headers()}")
                    
                    // Try to parse error message from JSON response
                    val errorMessage = try {
                        if (errorBody.isNotEmpty() && errorBody.contains("message")) {
                            // Simple JSON parsing for error message
                            val messageMatch = Regex("\"message\"\\s*:\\s*\"([^\"]+)\"").find(errorBody)
                            messageMatch?.groupValues?.get(1) ?: errorBody
                        } else {
                            errorBody
                        }
                    } catch (e: Exception) {
                        errorBody
                    }
                    
                    when (response.code()) {
                        400 -> {
                            // Error format: {"message": "User already has a card"}
                            val message = if (errorMessage.isNotEmpty() && errorMessage != errorBody) {
                                if (errorMessage.contains("already has", ignoreCase = true)) {
                                    "Người dùng đã có thẻ"
                                } else {
                                    errorMessage
                                }
                            } else {
                                "Người dùng đã có thẻ"
                            }
                            Result.failure(Exception(message))
                        }
                        401 -> {
                            Result.failure(Exception("Chưa đăng nhập hoặc token không hợp lệ"))
                        }
                        404 -> {
                            // 404 might mean endpoint not found
                            val message = if (errorMessage.contains("not found", ignoreCase = true)) {
                                errorMessage
                            } else {
                                "Không tìm thấy endpoint. Vui lòng kiểm tra lại kết nối server."
                            }
                            Result.failure(Exception(message))
                        }
                        500 -> {
                            Result.failure(Exception("Lỗi server: $errorMessage"))
                        }
                        else -> {
                            val message = if (errorMessage.isNotEmpty() && errorMessage != errorBody) {
                                errorMessage
                            } else if (errorBody.isNotEmpty()) {
                                errorBody
                            } else {
                                "Lỗi: ${response.code()}"
                            }
                            Result.failure(Exception(message))
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("Error", "Exception in registerCard: ${e.message}", e)
                Result.failure(Exception("Lỗi kết nối: ${e.message}"))
            }
        }
    }

    suspend fun lockCard(isLocked: Boolean): Result<Card?> {
        return withContext(Dispatchers.IO) {
            try {
                val request = LockCardRequest(isLocked)
                val response = apiService.lockCard(request)
                if (response.isSuccessful) {
                    val cardResponse = response.body()
                    if (cardResponse != null) {
                        Log.d("CardRepository", "Card lock/unlock successful: ${cardResponse.card}")
                        Result.success(cardResponse.card)
                    } else {
                        Log.e("Error", "Lock card response body is null")
                        Result.failure(Exception("Response body is null"))
                    }
                } else {
                    // Read error body for better error message
                    val errorBody = try {
                        response.errorBody()?.string() ?: ""
                    } catch (e: Exception) {
                        "Cannot read error body: ${e.message}"
                    }
                    
                    Log.e("Error", "Lock card failed with code: ${response.code()}")
                    Log.e("Error", "Error body: $errorBody")
                    
                    // Try to parse error message from JSON response
                    val errorMessage = try {
                        if (errorBody.isNotEmpty() && errorBody.contains("message")) {
                            val messageMatch = Regex("\"message\"\\s*:\\s*\"([^\"]+)\"").find(errorBody)
                            messageMatch?.groupValues?.get(1) ?: errorBody
                        } else if (errorBody.isNotEmpty() && errorBody.contains("error")) {
                            val errorMatch = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errorBody)
                            errorMatch?.groupValues?.get(1) ?: errorBody
                        } else {
                            errorBody
                        }
                    } catch (e: Exception) {
                        errorBody
                    }
                    
                    when (response.code()) {
                        400 -> {
                            Result.failure(Exception(errorMessage.ifEmpty { "Dữ liệu không hợp lệ" }))
                        }
                        401 -> {
                            Result.failure(Exception("Chưa đăng nhập hoặc token không hợp lệ"))
                        }
                        404 -> {
                            Result.failure(Exception(errorMessage.ifEmpty { "Không tìm thấy thẻ" }))
                        }
                        500 -> {
                            Result.failure(Exception("Lỗi server: $errorMessage"))
                        }
                        else -> {
                            val message = if (errorMessage.isNotEmpty() && errorMessage != errorBody) {
                                errorMessage
                            } else if (errorBody.isNotEmpty()) {
                                errorBody
                            } else {
                                "Lỗi: ${response.code()}"
                            }
                            Result.failure(Exception(message))
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("Error", "Exception in lockCard: ${e.message}", e)
                Result.failure(Exception("Lỗi kết nối: ${e.message}"))
            }
        }
    }
}

