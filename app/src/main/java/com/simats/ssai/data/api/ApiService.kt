package com.simats.ssai.data.api

import com.simats.ssai.data.models.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<MessageResponse>

    @POST("reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<MessageResponse>

    // Profile
    @GET("profile")
    suspend fun getProfile(): Response<UserProfile>

    @PUT("profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<UserProfile>

    @Multipart
    @POST("profile/upload-photo")
    suspend fun uploadProfilePhoto(@Part image: MultipartBody.Part): Response<UserProfile>

    // Patients
    @GET("patients")
    suspend fun getPatients(): Response<List<Patient>>

    @POST("add-patient")
    suspend fun createPatient(@Body patient: Patient): Response<Patient>

    @GET("patient/{id}")
    suspend fun getPatientDetails(@Path("id") id: Int): Response<Patient>

    @GET("patient/{id}/reports")
    suspend fun getPatientReports(@Path("id") id: Int): Response<List<ReportDto>>

    // Analysis
    @Multipart
    @POST("analyze-smile")
    suspend fun analyzeSmile(
        @Part image: MultipartBody.Part,
        @Query("patient_id") patientId: Int? = null
    ): Response<AnalysisResponse>

    @GET("analysis/{id}")
    suspend fun getAnalysisDetails(@Path("id") id: Int): Response<AnalysisDetailResponse>

    @POST("export-report/{analysis_id}")
    suspend fun exportReport(@Path("analysis_id") analysisId: Int): Response<MessageResponse>

    @GET("export-report/{analysis_id}")
    @Streaming
    suspend fun downloadReport(@Path("analysis_id") analysisId: Int): Response<okhttp3.ResponseBody>
}

