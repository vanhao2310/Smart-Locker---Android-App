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
}