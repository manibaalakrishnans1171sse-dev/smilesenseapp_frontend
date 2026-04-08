package com.simats.ssai.data.models

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class AnalysisResponse(
    @SerializedName("analysis_id") val analysisId: Int,
    val metrics: AnalysisMetrics,
    val landmarks: Map<String, List<Int>>,
    val message: String,
    @SerializedName("original_image_url") val originalImageUrl: String? = null,
    @SerializedName("annotated_image_url") val annotatedImageUrl: String? = null
) : Serializable

data class AnalysisMetrics(
    @SerializedName("asymmetry_index") val asymmetryIndex: Double?,
    @SerializedName("smile_arc_angle") val smileArcAngle: Double?,
    @SerializedName("inter_pupillary_distance") val interPupillaryDistance: Double?,
    @SerializedName("occlusal_cant") val occlusalCant: Double?,
    @SerializedName("midline_deviation") val midlineDeviation: Double?,
    @SerializedName("gum_exposure") val gumExposure: Double?,
    @SerializedName("tooth_exposure") val toothExposure: Double?,
    @SerializedName("lip_deviation") val lipDeviation: Double?,
    @SerializedName("severity_score") val severityScore: Double?,
    @SerializedName("symmetry_status") val symmetryStatus: String?,
    @SerializedName("symmetry_percentage") val symmetryPercentage: Double?
) : Serializable

data class PatientReportsResponse(
    val patient_id: Int,
    val reports: List<ReportDto>
) : Serializable

data class ReportDto(
    @SerializedName("report_id") val id: Int,
    val analysis_id: Int,
    val file_path: String,
    val created_at: String
) : Serializable

data class AnalysisDetailResponse(
    @SerializedName("analysis_id") val analysisId: Int,
    @SerializedName("patient_id") val patientId: Int,
    @SerializedName("patient_name") val patientName: String?,
    @SerializedName("patient_age") val patientAge: Int?,
    @SerializedName("patient_gender") val patientGender: String?,
    val status: String,
    @SerializedName("created_at") val createdAt: String,
    val metrics: AnalysisMetrics,
    @SerializedName("original_image_url") val originalImageUrl: String?,
    @SerializedName("annotated_image_url") val annotatedImageUrl: String?
) : Serializable
