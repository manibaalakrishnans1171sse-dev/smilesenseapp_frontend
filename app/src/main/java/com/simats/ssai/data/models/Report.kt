package com.simats.ssai.data.models

data class Report(
    val id: String,
    val title: String,
    val date: String,
    val imageUrl: String? = null
)