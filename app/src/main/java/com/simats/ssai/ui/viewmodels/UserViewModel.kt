package com.simats.ssai.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.ssai.data.models.UserProfile
import com.simats.ssai.data.repositories.UserRepository
import kotlinx.coroutines.launch

class UserViewModel(private val repository: UserRepository) : ViewModel() {

    private val _profileData = MutableLiveData<Resource<UserProfile>>()
    val profileData: LiveData<Resource<UserProfile>> = _profileData

    private val _updateStatus = MutableLiveData<Resource<UserProfile>>()
    val updateStatus: LiveData<Resource<UserProfile>> = _updateStatus

    fun fetchProfile() = viewModelScope.launch {
        _profileData.value = Resource.Loading()
        try {
            val response = repository.getProfile()
            if (response.isSuccessful && response.body() != null) {
                _profileData.value = Resource.Success(response.body()!!)
            } else {
                _profileData.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _profileData.value = Resource.Error(e.message ?: "An error occurred")
        }
    }

    fun updateProfile(name: String, clinicName: String) = viewModelScope.launch {
        _updateStatus.value = Resource.Loading()
        try {
            val response = repository.updateProfile(name, clinicName)
            if (response.isSuccessful && response.body() != null) {
                _updateStatus.value = Resource.Success(response.body()!!)
            } else {
                _updateStatus.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _updateStatus.value = Resource.Error(e.message ?: "An error occurred")
        }
    }

    fun uploadProfilePhoto(image: okhttp3.MultipartBody.Part) = viewModelScope.launch {
        _updateStatus.value = Resource.Loading()
        try {
            val response = repository.uploadProfilePhoto(image)
            if (response.isSuccessful && response.body() != null) {
                _updateStatus.value = Resource.Success(response.body()!!)
            } else {
                _updateStatus.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _updateStatus.value = Resource.Error(e.message ?: "An error occurred")
        }
    }
}
