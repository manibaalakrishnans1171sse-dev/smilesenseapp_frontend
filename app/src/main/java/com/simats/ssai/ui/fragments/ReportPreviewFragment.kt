package com.simats.ssai.ui.fragments

import android.Manifest
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.simats.ssai.R
import com.simats.ssai.data.api.RetrofitClient
import com.simats.ssai.data.repositories.AnalysisRepository
import com.simats.ssai.databinding.FragmentReportPreviewBinding
import com.simats.ssai.databinding.ItemClinicalMetricBinding
import com.simats.ssai.ui.viewmodels.AnalysisViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.Locale

class ReportPreviewFragment : Fragment() {

    private var _binding: FragmentReportPreviewBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: AnalysisViewModel
    private var analysisId: Int = -1

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startDownload()
        } else {
            Toast.makeText(requireContext(), "Permission denied. Notification won't be shown.", Toast.LENGTH_SHORT).show()
            startDownload()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportPreviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = AnalysisRepository(RetrofitClient.getInstance(requireContext()))
        val factory = ViewModelFactory(analysisRepository = repository)
        viewModel = ViewModelProvider(this, factory)[AnalysisViewModel::class.java]

        analysisId = arguments?.getInt("analysisId") ?: -1

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        if (analysisId != -1) {
            binding.progressBar.visibility = View.VISIBLE
            viewModel.getAnalysisDetails(analysisId)
        } else {
            Toast.makeText(requireContext(), "Invalid Analysis ID", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }

        binding.btnExport.setOnClickListener {
            checkPermissionAndDownload()
        }

        observeData()
    }

    private fun checkPermissionAndDownload() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                startDownload()
            }
        } else {
            startDownload()
        }
    }

    private fun startDownload() {
        if (analysisId != -1) {
            viewModel.downloadReport(analysisId)
        }
    }

    private fun getSeverityLabel(score: Double?): String {
        if (score == null) return "Unknown"
        return when {
            score < 20 -> "Minimal"
            score < 40 -> "Mild"
            score < 60 -> "Moderate"
            score < 80 -> "Significant"
            else -> "Severe"
        }
    }

    private fun observeData() {
        viewModel.analysisDetail.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    resource.data?.let { detail ->
                        // ── Header info ──────────────────────────────────────
                        val patientName = detail.patientName ?: "Patient ${detail.patientId}"
                        val age = detail.patientAge?.toString() ?: "N/A"
                        val gender = detail.patientGender ?: "N/A"
                        
                        binding.tvPatientInfo.text = "Patient: $patientName | Age: $age | $gender"
                        binding.tvReportFileInfo.text = "SS_Report_${detail.analysisId}.pdf"

                        val pct = detail.metrics.symmetryPercentage
                        binding.tvConfidenceInfo.text = if (pct != null)
                            String.format(Locale.getDefault(), "AI Symmetry: %.1f%%", pct) else "N/A"

                        // ── Symmetry card ─────────────────────────────────────
                        val status = detail.metrics.symmetryStatus ?: "Unknown"
                        val sevScore = detail.metrics.severityScore
                        binding.tvSymmetryStatus.text = status.replaceFirstChar { it.uppercase() }
                        binding.tvSeverityLabel.text = "Severity: ${getSeverityLabel(sevScore)}"
                        binding.tvSymmetryPct.text = if (pct != null)
                            String.format(Locale.getDefault(), "%.1f%%", pct) else "—%"

                        val isSymmetric = status.equals("symmetric", ignoreCase = true)
                        val accentColor = if (isSymmetric)
                            requireContext().getColor(R.color.success_green)
                        else
                            requireContext().getColor(R.color.error_red)
                        binding.tvSymmetryStatus.setTextColor(accentColor)
                        binding.tvSymmetryPct.setTextColor(accentColor)

                        // ── Landmark image (annotated) ──────────────────────
                        detail.annotatedImageUrl?.let { url ->
                            val baseUrl = RetrofitClient.BASE_URL.removeSuffix("/api/")
                            val fullUrl = if (url.startsWith("http")) url else "$baseUrl/${url.removePrefix("/")}"
                            
                            val token = com.simats.ssai.utils.SessionManager(requireContext()).fetchAuthToken()
                            val glideUrl = if (token != null) {
                                com.bumptech.glide.load.model.GlideUrl(fullUrl, 
                                    com.bumptech.glide.load.model.LazyHeaders.Builder()
                                        .addHeader("Authorization", "Bearer $token")
                                        .build())
                            } else fullUrl

                            Glide.with(this)
                                .load(glideUrl)
                                .placeholder(R.drawable.ic_reports)
                                .error(R.drawable.ic_reports)
                                .into(binding.ivReportPreview)
                        }

                        // ── Full clinical metrics list ───────────────────────
                        binding.layoutReportMetrics.removeAllViews()
                        val m = detail.metrics
                        val metricsList = listOf(
                            Triple("Interpupillary Distance (IPD)", m.interPupillaryDistance, "px"),
                            Triple("Smile Arc Angle", m.smileArcAngle, "°"),
                            Triple("Occlusal Cant", m.occlusalCant, "°"),
                            Triple("Midline Deviation", m.midlineDeviation, "px"),
                            Triple("Gum Exposure", m.gumExposure, "px"),
                            Triple("Tooth Exposure", m.toothExposure, "px"),
                            Triple("Lip Deviation", m.lipDeviation, "px"),
                            Triple("Severity Score", m.severityScore, "/ 100")
                        )
                        for ((name, value, unit) in metricsList) {
                            val row = ItemClinicalMetricBinding.inflate(layoutInflater, binding.layoutReportMetrics, false)
                            row.tvMetricLabel.text = name
                            row.tvMetricValue.text = if (value != null)
                                String.format(Locale.US, "%.1f %s", value, unit) else "N/A"
                            row.tvMetricReference.text = ""
                            binding.layoutReportMetrics.addView(row.root)
                        }
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "Error: ${resource.errorMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.downloadStatus.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.btnExport.isEnabled = false
                    binding.btnExport.text = "Downloading..."
                }
                is Resource.Success -> {
                    binding.btnExport.isEnabled = true
                    binding.btnExport.text = "Export as PDF"
                    resource.data?.let { body ->
                        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                            try {
                                val uri = saveFilePublic(body.byteStream(), "SS_Report_$analysisId.pdf")
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    if (uri != null) {
                                        showNotification(uri, "SS_Report_$analysisId.pdf")
                                    } else {
                                        Toast.makeText(requireContext(), "Failed to save file", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } catch (e: Exception) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    Toast.makeText(requireContext(), "Error saving: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                }
                is Resource.Error -> {
                    binding.btnExport.isEnabled = true
                    binding.btnExport.text = "Export as PDF"
                    Toast.makeText(requireContext(), "Download failed: ${resource.errorMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun saveFilePublic(inputStream: InputStream, fileName: String): Uri? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }

                val resolver = requireContext().contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                
                uri?.let {
                    resolver.openOutputStream(it)?.use { outputStream ->
                        val buffer = ByteArray(4096)
                        var bytesRead: Int
                        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                            outputStream.write(buffer, 0, bytesRead)
                        }
                    }
                }
                uri
            } else {
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    val buffer = ByteArray(4096)
                    var bytesRead: Int
                    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                        out.write(buffer, 0, bytesRead)
                    }
                }
                MediaScannerConnection.scanFile(requireContext(), arrayOf(file.absolutePath), arrayOf("application/pdf"), null)
                Uri.fromFile(file)
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Failed to save file: ${e.message}", Toast.LENGTH_SHORT).show()
            null
        } finally {
            inputStream.close()
        }
    }

    private fun showNotification(uri: Uri, fileName: String) {
        val openIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        val pendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        else PendingIntent.FLAG_UPDATE_CURRENT
        
        val pi = PendingIntent.getActivity(requireContext(), 0, openIntent, pendingFlags)

        val channelId = "pdf_download"
        val nm = requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "PDF Downloads", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "System notifications for report downloads"
            }
            nm.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(requireContext(), channelId)
            .setSmallIcon(R.drawable.ic_download)
            .setContentTitle("Report Downloaded")
            .setContentText("$fileName — Download folder")
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
            
        nm.notify(analysisId, notification)

        Toast.makeText(requireContext(), "PDF saved to Downloads! Tap notification to open.", Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}