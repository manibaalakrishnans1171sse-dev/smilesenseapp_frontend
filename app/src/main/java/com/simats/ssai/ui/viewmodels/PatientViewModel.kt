package com.simats.ssai.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.ssai.data.models.Patient
import com.simats.ssai.data.repositories.PatientRepository
import kotlinx.coroutines.launch

class PatientViewModel(private val repository: PatientRepository) : ViewModel() {

    private val _patients = MutableLiveData<Resource<List<Patient>>>()
    val patients: LiveData<Resource<List<Patient>>> = _patients

    private val _createPatientStatus = MutableLiveData<Resource<Patient>>()
    val createPatientStatus: LiveData<Resource<Patient>> = _createPatientStatus

    private val _patientDetails = MutableLiveData<Resource<Patient>>()
    val patientDetails: LiveData<Resource<Patient>> = _patientDetails

    fun getPatients() = viewModelScope.launch {
        _patients.value = Resource.Loading()
        try {
            val response = repository.getPatients()
            if (response.isSuccessful && response.body() != null) {
                _patients.value = Resource.Success(response.body()!!)
            } else {
                _patients.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _patients.value = Resource.Error(e.message ?: "An error occurred")
        }
    }

    fun createPatient(patient: Patient) = viewModelScope.launch {
        _createPatientStatus.value = Resource.Loading()
        try {
            val response = repository.createPatient(patient)
            if (response.isSuccessful && response.body() != null) {
                _createPatientStatus.value = Resource.Success(response.body()!!)
            } else {
                _createPatientStatus.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _createPatientStatus.value = Resource.Error(e.message ?: "An error occurred")
        }
    }

    fun getPatientDetails(id: Int) = viewModelScope.launch {
        _patientDetails.value = Resource.Loading()
        try {
            val response = repository.getPatientDetails(id)
            if (response.isSuccessful && response.body() != null) {
                _patientDetails.value = Resource.Success(response.body()!!)
            } else {
                _patientDetails.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _patientDetails.value = Resource.Error(e.message ?: "An error occurred")
        }
    }
}
