package com.simats.ssai.data.models

import com.google.gson.annotations.SerializedName

data class Patient(
    val id: Int? = null,
    val name: String,
    val age: Int? = null,
    val gender: String? = null,
    val email: String,
    val phone: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    // Keep UI fields as optional for now if they are used in adapters
    val lastVisited: String? = null,
    val status: String? = null
)