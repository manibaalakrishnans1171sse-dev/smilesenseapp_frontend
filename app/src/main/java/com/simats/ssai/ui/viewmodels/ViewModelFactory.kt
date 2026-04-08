package com.simats.ssai.ui.viewmodels

import androidx.lifecycle.*
import com.simats.ssai.data.repositories.AuthRepository
import com.simats.ssai.data.repositories.PatientRepository
import com.simats.ssai.data.repositories.AnalysisRepository
import com.simats.ssai.data.repositories.UserRepository

class ViewModelFactory(
    private val authRepository: AuthRepository? = null,
    private val patientRepository: PatientRepository? = null,
    private val analysisRepository: AnalysisRepository? = null,
    private val userRepository: UserRepository? = null
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(authRepository!!) as T
        }
        if (modelClass.isAssignableFrom(PatientViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PatientViewModel(patientRepository!!) as T
        }
        if (modelClass.isAssignableFrom(AnalysisViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AnalysisViewModel(analysisRepository!!) as T
        }
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserViewModel(userRepository!!) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

