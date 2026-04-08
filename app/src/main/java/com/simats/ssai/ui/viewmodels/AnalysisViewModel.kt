package com.simats.ssai.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.ssai.data.models.AnalysisResponse
import com.simats.ssai.data.models.MessageResponse
import com.simats.ssai.data.repositories.AnalysisRepository
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

class AnalysisViewModel(private val repository: AnalysisRepository) : ViewModel() {

    private val _analysisResult = MutableLiveData<Resource<AnalysisResponse>>()
    val analysisResult: LiveData<Resource<AnalysisResponse>> = _analysisResult

    private val _exportStatus = MutableLiveData<Resource<MessageResponse>>()
    val exportStatus: LiveData<Resource<MessageResponse>> = _exportStatus

    private val _analysisDetail = MutableLiveData<Resource<com.simats.ssai.data.models.AnalysisDetailResponse>>()
    val analysisDetail: LiveData<Resource<com.simats.ssai.data.models.AnalysisDetailResponse>> = _analysisDetail

    private val _downloadStatus = MutableLiveData<Resource<okhttp3.ResponseBody>>()
    val downloadStatus: LiveData<Resource<okhttp3.ResponseBody>> = _downloadStatus

    fun analyzeSmile(image: MultipartBody.Part, patientId: Int?) = viewModelScope.launch {
        _analysisResult.value = Resource.Loading()
        try {
            val response = repository.analyzeSmile(image, patientId)
            if (response.isSuccessful && response.body() != null) {
                _analysisResult.value = Resource.Success(response.body()!!)
            } else {
                _analysisResult.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _analysisResult.value = Resource.Error(e.message ?: "An error occurred")
        }
    }

    fun exportReport(analysisId: Int) = viewModelScope.launch {
        _exportStatus.value = Resource.Loading()
        try {
            val response = repository.exportReport(analysisId)
            if (response.isSuccessful && response.body() != null) {
                _exportStatus.value = Resource.Success(response.body()!!)
            } else {
                _exportStatus.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _exportStatus.value = Resource.Error(e.message ?: "An error occurred")
        }
    }

    private val _patientReports = MutableLiveData<Resource<List<com.simats.ssai.data.models.ReportDto>>>()
    val patientReports: LiveData<Resource<List<com.simats.ssai.data.models.ReportDto>>> = _patientReports

    fun getPatientReports(patientId: Int) = viewModelScope.launch {
        _patientReports.value = Resource.Loading()
        try {
            val response = repository.getPatientReports(patientId)
            if (response.isSuccessful && response.body() != null) {
                _patientReports.value = Resource.Success(response.body()!!)
            } else {
                _patientReports.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _patientReports.value = Resource.Error(e.message ?: "An error occurred")
        }
    }

    fun getAnalysisDetails(id: Int) = viewModelScope.launch {
        _analysisDetail.value = Resource.Loading()
        try {
            val response = repository.getAnalysisDetails(id)
            if (response.isSuccessful && response.body() != null) {
                _analysisDetail.value = Resource.Success(response.body()!!)
            } else {
                _analysisDetail.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _analysisDetail.value = Resource.Error(e.message ?: "An error occurred")
        }
    }

    fun downloadReport(id: Int) = viewModelScope.launch {
        _downloadStatus.value = Resource.Loading()
        try {
            val response = repository.downloadReport(id)
            if (response.isSuccessful && response.body() != null) {
                _downloadStatus.value = Resource.Success(response.body()!!)
            } else {
                _downloadStatus.value = Resource.Error(response.message())
            }
        } catch (e: Exception) {
            _downloadStatus.value = Resource.Error(e.message ?: "An error occurred")
        }
    }
}
