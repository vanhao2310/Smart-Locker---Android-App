package com.hust.smart_locker.ui.history

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.smart_locker.data.models.History
import com.hust.smart_locker.data.models.User
import com.hust.smart_locker.data.repository.HistoryRepository
import com.hust.smart_locker.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val userRepository: UserRepository
): ViewModel() {
    private val _userLiveData: MediatorLiveData<User> = MediatorLiveData<User>()
    val userLiveData: LiveData<User> = _userLiveData

    private val _historiesLiveData: MediatorLiveData<List<History>> =
        MediatorLiveData<List<History>>()
    val historiesLiveData: LiveData<List<History>> = _historiesLiveData

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        observeUserFromDB()
        observeHistoriesFromDB()
    }

    private fun observeHistoriesFromDB() {
        val histories = historyRepository.getAllHistoriesDB()
        _historiesLiveData.addSource(histories) { h ->
            _historiesLiveData.value = h
        }
    }

    private fun observeUserFromDB() {
        val user = userRepository.getUserInfo()
        _userLiveData.addSource(user) { u ->
            _userLiveData.value = u
            if (u != null) {
                refresh(u.id)   // gọi khi chắc chắn có user id
            }
        }
    }

    private fun refresh(userId: Int) {
        viewModelScope.launch {
            try{
                _isLoading.value = true
                historyRepository.getAllHistoriesRemote(userId)
            } catch (e: Exception) {
                Log.e("Error", e.toString())
                _historiesLiveData.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            try{
                _isLoading.value = true
                val userId = userLiveData.value?.id ?: return@launch
                historyRepository.getAllHistoriesRemote(userId)
            } catch (e: Exception) {
                Log.e("Error", e.toString())
                _historiesLiveData.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}