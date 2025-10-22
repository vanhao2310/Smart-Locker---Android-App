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
                    val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                    Result.failure(Exception("Error ${response.code()}: $errorMsg"))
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
                    val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                    Result.failure(Exception("Error ${response.code()}: $errorMsg"))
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
                    val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                    Result.failure(Exception("Error ${response.code()}: $errorMsg"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

}