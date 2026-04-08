package com.simats.ssai.data.models

import com.google.gson.annotations.SerializedName

data class UserProfile(
    val name: String?,
    val email: String?,
    @SerializedName("clinic_name") val clinicName: String?,
    @SerializedName("profile_picture_url") val profilePictureUrl: String?
)

data class UpdateProfileRequest(
    val name: String,
    @SerializedName("clinic_name") val clinicName: String
)
