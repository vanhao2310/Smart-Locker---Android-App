package com.hust.smart_locker.ui.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.smart_locker.data.models.Locker
import com.hust.smart_locker.data.models.User
import com.hust.smart_locker.data.repository.LockerRepository
import com.hust.smart_locker.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val lockerRepository: LockerRepository
): ViewModel() {
    private val _userLiveData: MediatorLiveData<User> = MediatorLiveData<User>()
    val userLiveData: LiveData<User> = _userLiveData

    private val _lockersLiveData = MediatorLiveData<List<Locker>>()
    val lockersLiveData: LiveData<List<Locker>> = _lockersLiveData

    private val _actionMessage = MutableLiveData<String>()
    val actionMessage: LiveData<String> = _actionMessage

    fun clearActionMessage() {
        _actionMessage.value = ""
    }

    private val _emptyCount = MutableLiveData(0)
    val emptyCount: LiveData<Int> = _emptyCount

    private val _usingCount = MutableLiveData(0)
    val usingCount: LiveData<Int> = _usingCount

    private val _errorCount = MutableLiveData(0)
    val errorCount: LiveData<Int> = _errorCount

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        observeUserFromDB()
        refresh()
        observeLockersFromDB()
    }

    private fun observeUserFromDB() {
        // Lấy LiveData từ repository (Room)
        val user = userRepository.getUserInfo()
        // MediatorLiveData cho phép lắng nghe LiveData khác
        _userLiveData.addSource(user) { u ->
            _userLiveData.value = u
        }
    }

    private fun observeLockersFromDB() {
        val lockers = lockerRepository.getAllLockersFromDB()
        _lockersLiveData.addSource(lockers) { l ->
            _lockersLiveData.value = l

            //update status card
            val connectedLockers = l.filter { it.connectionStatus.equals("CONNECTED", ignoreCase = true) }
            val disconnectedCount = l.size - connectedLockers.size

            _emptyCount.value = connectedLockers.count { it.status.equals("FREE", ignoreCase = true) }
            _usingCount.value = connectedLockers.count { it.status.equals("IN_USE", ignoreCase = true) }
            _errorCount.value = disconnectedCount + connectedLockers.count {
                !it.status.equals("FREE", ignoreCase = true) && !it.status.equals("IN_USE", ignoreCase = true)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                lockerRepository.refreshLockers()

            } catch (e: Exception) {
                Log.e("Error", e.toString())
                _lockersLiveData.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun borrowLocker(locker: Locker) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val result = lockerRepository.borrowLocker(locker.id)
                if (result.isSuccess) {
                    _actionMessage.value = "Mượn tủ thành công!"
                    lockerRepository.refreshLockers()
                } else {
                    val error = result.exceptionOrNull()
                    val errorMsg = error?.message ?: "Không xác định"
                    _actionMessage.value = "Mượn tủ thất bại: $errorMsg"
                    Log.e("Locker", "Borrow failed: $errorMsg", error)
                }
            } catch (e: Exception) {
                _actionMessage.value = "Mượn tủ thất bại: ${e.message ?: "Lỗi không xác định"}"
                Log.e("Locker", "Borrow exception: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun openLocker(locker: Locker) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val result = lockerRepository.openLocker(locker.id)
                if (result.isSuccess) {
                    _actionMessage.value = "Mở tủ thành công!"
                    lockerRepository.refreshLockers()
                } else {
                    val error = result.exceptionOrNull()
                    val errorMsg = error?.message ?: "Không xác định"
                    _actionMessage.value = "Mở tủ thất bại: $errorMsg"
                    Log.e("Locker", "Open failed: $errorMsg", error)
                }
            } catch (e: Exception) {
                _actionMessage.value = "Mở tủ thất bại: ${e.message ?: "Lỗi không xác định"}"
                Log.e("Locker", "Open exception: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun returnLocker(locker: Locker) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val result = lockerRepository.returnLocker(locker.id)
                if (result.isSuccess) {
                    _actionMessage.value = "Trả tủ thành công!"
                    lockerRepository.refreshLockers()
                } else {
                    val error = result.exceptionOrNull()
                    val errorMsg = error?.message ?: "Không xác định"
                    _actionMessage.value = "Trả tủ thất bại: $errorMsg"
                    Log.e("Locker", "Return failed: $errorMsg", error)
                }
            } catch (e: Exception) {
                _actionMessage.value = "Trả tủ thất bại: ${e.message ?: "Lỗi không xác định"}"
                Log.e("Locker", "Return exception: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

}