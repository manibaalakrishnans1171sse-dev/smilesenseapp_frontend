package com.simats.ssai.data.repositories

import com.simats.ssai.data.api.ApiService
import com.simats.ssai.data.models.AnalysisResponse
import com.simats.ssai.data.models.MessageResponse
import okhttp3.MultipartBody
import retrofit2.Response

class AnalysisRepository(private val apiService: ApiService) {

    suspend fun analyzeSmile(image: MultipartBody.Part, patientId: Int?): Response<AnalysisResponse> {
        return apiService.analyzeSmile(image, patientId)
    }

    suspend fun exportReport(analysisId: Int): Response<MessageResponse> {
        return apiService.exportReport(analysisId)
    }

    suspend fun getPatientReports(patientId: Int) = apiService.getPatientReports(patientId)

    suspend fun getAnalysisDetails(id: Int) = apiService.getAnalysisDetails(id)

    suspend fun downloadReport(id: Int) = apiService.downloadReport(id)
}
