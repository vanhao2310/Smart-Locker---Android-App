package com.hust.smart_locker.data.repository

import android.util.Log
import androidx.lifecycle.LiveData
import com.hust.smart_locker.data.local.Dao
import com.hust.smart_locker.data.models.rq_rsp_object.ListLockerResponse
import com.hust.smart_locker.data.models.Locker
import com.hust.smart_locker.data.remote.SmartLockerApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LockerRepository @Inject constructor(
    private val apiService: SmartLockerApi,
    private val dao: Dao
) {
    suspend fun refreshLockers(): Result<ListLockerResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getAllLockers()
                if (response.isSuccessful) {
                    val listLockerResponse = response.body()
                    if (listLockerResponse != null) {
                        dao.insertListLocker(listLockerResponse.lockers)
                        Result.success(listLockerResponse)
                    } else {
                        Log.e("Error", "Get list lockers response body is null")
                        Result.failure(Exception("Response body is null"))
                    }
                } else {
                    Log.e("Error", "Get list lockers failed with code: ${response.code()}")
                    Log.e("Error", response.errorBody()?.string() ?: "Unknown error")
                    Result.failure(Exception("Error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e("Error", e.toString())
                Result.failure(e)
            }
        }
    }

    suspend fun insertLockersToDB(lockers: List<Locker>) {
        dao.insertListLocker(lockers)
    }

    suspend fun updateLockerToDB(locker: Locker) {
        dao.updateLocker(locker)

    }

    fun getAllLockersFromDB(): LiveData<List<Locker>> {
        return dao.getAllLockers()
    }

    suspend fun borrowLocker(lockerId: String): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.borrowLocker(
                    mapOf("lockerId" to lockerId)
                )

                if (response.isSuccessful) {
                    val message = response.body()?.get("message")
                    if (message != null) {
                        Result.success(message)
                    } else {
                        Result.failure(Exception("Response message is null"))
                    }
                } else {
                    val errorBody = try {
                        response.errorBody()?.string() ?: ""
                    } catch (e: Exception) {
                        ""
                    }
                    
                    // Try to parse error message from JSON
                    val errorMessage = try {
                        if (errorBody.isNotEmpty() && errorBody.contains("message")) {
                            val messageMatch = Regex("\"message\"\\s*:\\s*\"([^\"]+)\"").find(errorBody)
                            messageMatch?.groupValues?.get(1) ?: errorBody
                        } else if (errorBody.isNotEmpty() && errorBody.contains("error")) {
                            val errorMatch = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errorBody)
                            errorMatch?.groupValues?.get(1) ?: errorBody
                        } else {
                            errorBody.ifEmpty { "Lỗi không xác định" }
                        }
                    } catch (e: Exception) {
                        errorBody.ifEmpty { "Lỗi không xác định" }
                    }
                    
                    val finalMessage = when (response.code()) {
                        400 -> "Dữ liệu không hợp lệ: $errorMessage"
                        401 -> "Chưa đăng nhập hoặc token không hợp lệ"
                        404 -> "Không tìm thấy tủ: $errorMessage"
                        500 -> "Lỗi server: $errorMessage"
                        else -> "Lỗi ${response.code()}: $errorMessage"
                    }
                    
                    Result.failure(Exception(finalMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun openLocker(lockerId: String): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.openLocker(
                    mapOf("lockerId" to lockerId)
                )

                if (response.isSuccessful) {
                    val message = response.body()?.get("message")
                    if (message != null) {
                        Result.success(message)
                    } else {
                        Result.failure(Exception("Response message is null"))
                    }
                } else {
                    val errorBody = try {
                        response.errorBody()?.string() ?: ""
                    } catch (e: Exception) {
                        ""
                    }
                    
                    // Try to parse error message from JSON
                    val errorMessage = try {
                        if (errorBody.isNotEmpty() && errorBody.contains("message")) {
                            val messageMatch = Regex("\"message\"\\s*:\\s*\"([^\"]+)\"").find(errorBody)
                            messageMatch?.groupValues?.get(1) ?: errorBody
                        } else if (errorBody.isNotEmpty() && errorBody.contains("error")) {
                            val errorMatch = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errorBody)
                            errorMatch?.groupValues?.get(1) ?: errorBody
                        } else {
                            errorBody.ifEmpty { "Lỗi không xác định" }
                        }
                    } catch (e: Exception) {
                        errorBody.ifEmpty { "Lỗi không xác định" }
                    }
                    
                    val finalMessage = when (response.code()) {
                        400 -> "Dữ liệu không hợp lệ: $errorMessage"
                        401 -> "Chưa đăng nhập hoặc token không hợp lệ"
                        404 -> "Không tìm thấy tủ: $errorMessage"
                        500 -> "Lỗi server: $errorMessage"
                        else -> "Lỗi ${response.code()}: $errorMessage"
                    }
                    
                    Result.failure(Exception(finalMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun returnLocker(lockerId: String): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.returnLocker(
                    mapOf("lockerId" to lockerId)
                )

                if (response.isSuccessful) {
                    val message = response.body()?.get("message")
                    if (message != null) {
                        Result.success(message)
                    } else {
                        Result.failure(Exception("Response message is null"))
                    }
                } else {
                    val errorBody = try {
                        response.errorBody()?.string() ?: ""
                    } catch (e: Exception) {
                        ""
                    }
                    
                    // Try to parse error message from JSON
                    val errorMessage = try {
                        if (errorBody.isNotEmpty() && errorBody.contains("message")) {
                            val messageMatch = Regex("\"message\"\\s*:\\s*\"([^\"]+)\"").find(errorBody)
                            messageMatch?.groupValues?.get(1) ?: errorBody
                        } else if (errorBody.isNotEmpty() && errorBody.contains("error")) {
                            val errorMatch = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errorBody)
                            errorMatch?.groupValues?.get(1) ?: errorBody
                        } else {
                            errorBody.ifEmpty { "Lỗi không xác định" }
                        }
                    } catch (e: Exception) {
                        errorBody.ifEmpty { "Lỗi không xác định" }
                    }
                    
                    val finalMessage = when (response.code()) {
                        400 -> "Dữ liệu không hợp lệ: $errorMessage"
                        401 -> "Chưa đăng nhập hoặc token không hợp lệ"
                        404 -> "Không tìm thấy tủ: $errorMessage"
                        500 -> "Lỗi server: $errorMessage"
                        else -> "Lỗi ${response.code()}: $errorMessage"
                    }
                    
                    Result.failure(Exception(finalMessage))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

}