package com.simats.ssai.ui.viewmodels

sealed class Resource<T>(
    val data: T? = null,
    val errorMessage: String? = null
) {
    class Success<T>(data: T) : Resource<T>(data = data)
    class Error<T>(message: String, data: T? = null) : Resource<T>(data = data, errorMessage = message)
    class Loading<T> : Resource<T>()
}
