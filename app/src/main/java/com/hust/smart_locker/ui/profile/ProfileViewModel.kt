package com.hust.smart_locker.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hust.smart_locker.data.models.Card
import com.hust.smart_locker.data.models.User
import com.hust.smart_locker.data.models.rq_rsp_object.CardRegistrationRequest
import com.hust.smart_locker.data.repository.CardRepository
import com.hust.smart_locker.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val cardRepository: CardRepository
): ViewModel() {
    private val _userLiveData: MediatorLiveData<User> = MediatorLiveData<User>()
    val userLiveData: LiveData<User> = _userLiveData

    private val _logoutResult = MutableLiveData<Boolean>()
    val logoutResult: LiveData<Boolean> = _logoutResult

    private val _card = MutableLiveData<Card?>()
    val card: LiveData<Card?> = _card

    private val _cardRegistrationRequest = MutableLiveData<CardRegistrationRequest?>()
    val cardRegistrationRequest: LiveData<CardRegistrationRequest?> = _cardRegistrationRequest

    private val _isLoadingCard = MutableLiveData<Boolean>()
    val isLoadingCard: LiveData<Boolean> = _isLoadingCard

    private val _cardError = MutableLiveData<String?>()
    val cardError: LiveData<String?> = _cardError

    private val _lockCardResult = MutableLiveData<Result<Card>>()
    val lockCardResult: LiveData<Result<Card>> = _lockCardResult

    init {
        observeUserFromDB()
        loadCard()
    }

    private fun observeUserFromDB() {
        val user = userRepository.getUserInfo()
        // MediatorLiveData cho phép lắng nghe LiveData khác
        // Chỉ emit giá trị khi user không null
        _userLiveData.addSource(user) { u ->
            if (u != null) {
                _userLiveData.value = u
                // Load card when user is available
                loadCard()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                userRepository.logout()
                _logoutResult.postValue(true)
            } catch (e: Exception) {
                _logoutResult.postValue(false)
            }
        }
    }

    fun loadCard() {
        viewModelScope.launch {
            _isLoadingCard.value = true
            _cardError.value = null
            val result = cardRepository.getMyCard()
            result.onSuccess { card ->
                _card.value = card
                _isLoadingCard.value = false
            }.onFailure { e ->
                _cardError.value = e.message
                _isLoadingCard.value = false
            }
        }
    }

    fun registerCard() {
        viewModelScope.launch {
            _isLoadingCard.value = true
            _cardError.value = null
            val result = cardRepository.registerCard()
            result.onSuccess { request ->
                _cardRegistrationRequest.value = request
                _isLoadingCard.value = false
                // Reload card after registration
                loadCard()
            }.onFailure { e ->
                _cardError.value = e.message
                _isLoadingCard.value = false
            }
        }
    }

    fun lockCard(isLocked: Boolean) {
        viewModelScope.launch {
            _isLoadingCard.value = true
            _cardError.value = null
            val result = cardRepository.lockCard(isLocked)
            result.onSuccess { card ->
                if (card != null) {
                    _card.value = card
                    _lockCardResult.postValue(Result.success(card))
                }
                _isLoadingCard.value = false
            }.onFailure { e ->
                _cardError.value = e.message
                _isLoadingCard.value = false
                _lockCardResult.postValue(Result.failure(e))
            }
        }
    }

}