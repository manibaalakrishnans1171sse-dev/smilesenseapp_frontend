package com.simats.ssai.data.repositories

import com.simats.ssai.data.api.ApiService
import com.simats.ssai.data.models.Patient
import com.simats.ssai.data.models.ReportDto
import retrofit2.Response

class PatientRepository(private val apiService: ApiService) {

    suspend fun getPatients(): Response<List<Patient>> {
        return apiService.getPatients()
    }

    suspend fun createPatient(patient: Patient): Response<Patient> {
        return apiService.createPatient(patient)
    }

    suspend fun getPatientDetails(id: Int): Response<Patient> {
        return apiService.getPatientDetails(id)
    }

    suspend fun getPatientReports(id: Int): Response<List<ReportDto>> {
        return apiService.getPatientReports(id)
    }
}
