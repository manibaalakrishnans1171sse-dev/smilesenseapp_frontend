package com.simats.ssai.data.repositories

import com.simats.ssai.data.api.ApiService
import com.simats.ssai.data.models.UpdateProfileRequest

class UserRepository(private val api: ApiService) {
    suspend fun getProfile() = api.getProfile()
    suspend fun updateProfile(name: String, clinicName: String) =
        api.updateProfile(UpdateProfileRequest(name, clinicName))
    
    suspend fun uploadProfilePhoto(image: okhttp3.MultipartBody.Part) =
        api.uploadProfilePhoto(image)
}
