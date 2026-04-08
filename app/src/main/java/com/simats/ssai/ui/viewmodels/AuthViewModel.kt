package com.simats.ssai.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.ssai.data.models.AuthResponse
import com.simats.ssai.data.models.LoginRequest
import com.simats.ssai.data.models.MessageResponse
import com.simats.ssai.data.repositories.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _loginStatus = MutableLiveData<Resource<AuthResponse>>()
    val loginStatus: LiveData<Resource<AuthResponse>> = _loginStatus

    private val _resetStatus = MutableLiveData<Resource<MessageResponse>>()
    val resetStatus: LiveData<Resource<MessageResponse>> = _resetStatus

    private val _registerStatus = MutableLiveData<Resource<AuthResponse>>()
    val registerStatus: LiveData<Resource<AuthResponse>> = _registerStatus

    fun login(request: LoginRequest) = viewModelScope.launch {
        _loginStatus.value = Resource.Loading()
        try {
            val response = repository.login(request)
            if (response.isSuccessful && response.body() != null) {
                _loginStatus.value = Resource.Success(response.body()!!)
            } else {
                _loginStatus.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _loginStatus.value = Resource.Error(e.message ?: "An error occurred")
        }
    }

    fun register(request: com.simats.ssai.data.models.RegisterRequest) = viewModelScope.launch {
        _registerStatus.value = Resource.Loading()
        try {
            val response = repository.register(request)
            if (response.isSuccessful && response.body() != null) {
                _registerStatus.value = Resource.Success(response.body()!!)
            } else {
                _registerStatus.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _registerStatus.value = Resource.Error(e.message ?: "An error occurred")
        }
    }

    private val _forgotStatus = MutableLiveData<Resource<MessageResponse>>()
    val forgotStatus: LiveData<Resource<MessageResponse>> = _forgotStatus

    fun forgotPassword(email: String) = viewModelScope.launch {
        _forgotStatus.value = Resource.Loading()
        try {
            val response = repository.forgotPassword(com.simats.ssai.data.models.ForgotPasswordRequest(email))
            if (response.isSuccessful && response.body() != null) {
                _forgotStatus.value = Resource.Success(response.body()!!)
            } else {
                _forgotStatus.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _forgotStatus.value = Resource.Error(e.message ?: "An error occurred")
        }
    }

    fun resetPassword(request: com.simats.ssai.data.models.ResetPasswordRequest) = viewModelScope.launch {
        _resetStatus.value = Resource.Loading()
        try {
            val response = repository.resetPassword(request)
            if (response.isSuccessful && response.body() != null) {
                _resetStatus.value = Resource.Success(response.body()!!)
            } else {
                _resetStatus.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _resetStatus.value = Resource.Error(e.message ?: "An error occurred")
        }
    }
}
