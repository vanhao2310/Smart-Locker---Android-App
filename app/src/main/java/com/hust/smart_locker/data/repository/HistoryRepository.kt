package com.hust.smart_locker.data.repository

import android.util.Log
import androidx.lifecycle.LiveData
import com.hust.smart_locker.data.local.Dao
import com.hust.smart_locker.data.models.History
import com.hust.smart_locker.data.models.rq_rsp_object.HistoriesResponse
import com.hust.smart_locker.data.remote.SmartLockerApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepository @Inject constructor(
    private val apiService: SmartLockerApi,
    private val dao: Dao
) {
    suspend fun getAllHistoriesRemote(userId: Int): Result<HistoriesResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getAllUseLogByUserId(userId)
                if (response.isSuccessful) {
                    val historyResponse = response.body()
                    if (historyResponse != null) {
                        dao.insertListHistory(historyResponse.histories)
                        Result.success(historyResponse)
                    } else {
                        Log.e("Error", "Get list notifications response body is null")
                        Result.failure(Exception("Response body is null"))
                    }
                } else {
                    Log.e("Error", response.toString())
                    Log.e("Error", "Get list notifications failed with code: ${response.code()}")
                    Result.failure(Exception("Error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Log.e("Error", e.toString())
                Result.failure(e)
            }
        }
    }

    fun getAllHistoriesDB(): LiveData<List<History>> {
        return dao.getAllHistory()
    }
}