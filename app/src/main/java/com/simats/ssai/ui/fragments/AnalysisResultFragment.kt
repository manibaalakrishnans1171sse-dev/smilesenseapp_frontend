package com.simats.ssai.ui.fragments

import com.bumptech.glide.Glide

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.simats.ssai.R
import com.simats.ssai.data.api.RetrofitClient
import com.simats.ssai.data.models.AnalysisResponse
import com.simats.ssai.data.repositories.AnalysisRepository
import com.simats.ssai.databinding.FragmentAnalysisResultBinding
import com.simats.ssai.databinding.ItemClinicalMetricBinding
import com.simats.ssai.ui.viewmodels.AnalysisViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory
import java.util.Locale

class AnalysisResultFragment : Fragment() {

    private var _binding: FragmentAnalysisResultBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: AnalysisViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnalysisResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = AnalysisRepository(com.simats.ssai.data.api.RetrofitClient.getInstance(requireContext()))
        val factory = ViewModelFactory(analysisRepository = repository)
        viewModel = ViewModelProvider(this, factory)[AnalysisViewModel::class.java]

        val result = arguments?.getSerializable("analysisResult") as? AnalysisResponse
        if (result != null) {
            displayResult(result)
            // Load image if URLs are already present
            if (result.annotatedImageUrl != null || result.originalImageUrl != null) {
                loadImage(result.annotatedImageUrl ?: result.originalImageUrl)
            }
            // Still fetch details if something is missing
            if (result.annotatedImageUrl == null || result.originalImageUrl == null) {
                viewModel.getAnalysisDetails(result.analysisId)
            }
        } else {
            Toast.makeText(requireContext(), "Error loading results", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }

        binding.btnNext.setOnClickListener {
            result?.let { analysisResult ->
                val bundle = Bundle().apply {
                    putSerializable("analysisResult", analysisResult)
                }
                findNavController().navigate(R.id.action_analysisResultFragment_to_symmetryResultFragment, bundle)
            }
        }

        binding.chipInspect.setOnClickListener {
            result?.let { analysisResult ->
                val bundle = Bundle().apply {
                    putInt("analysisId", analysisResult.analysisId)
                }
                findNavController().navigate(R.id.action_analysisResultFragment_to_comparisonFragment, bundle)
            }
        }

        observeImageLoading()
    }

    private fun observeImageLoading() {
        viewModel.analysisDetail.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> { }
                is Resource.Success -> {
                    resource.data?.let { detail ->
                        loadImage(detail.annotatedImageUrl ?: detail.originalImageUrl)
                    }
                }
                is Resource.Error -> {
                    Toast.makeText(requireContext(), "Failed to load image details", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadImage(imageUrl: String?) {
        if (imageUrl == null) return
        val baseUrl = RetrofitClient.BASE_URL.removeSuffix("/api/")
        val fullUrl = if (imageUrl.startsWith("http")) imageUrl else {
            val path = imageUrl.removePrefix("/")
            "$baseUrl/$path"
        }
        
        val token = com.simats.ssai.utils.SessionManager(requireContext()).fetchAuthToken()
        val glideUrl = if (token != null) {
            com.bumptech.glide.load.model.GlideUrl(fullUrl, 
                com.bumptech.glide.load.model.LazyHeaders.Builder()
                    .addHeader("Authorization", "Bearer $token")
                    .build())
        } else fullUrl

        Glide.with(this)
            .load(glideUrl)
            .placeholder(R.drawable.ic_smile)
            .error(R.drawable.ic_reports)
            .into(binding.ivPatientResult)
    }

    private fun displayResult(result: AnalysisResponse) {
        // Map Severity Score to Asymmetry Index UI if asymmetry_index is not provided
        val mainScore = result.metrics.asymmetryIndex ?: result.metrics.severityScore ?: 0.0
        binding.tvAsymmetryScore.text = String.format(Locale.getDefault(), "%.2f", mainScore)
        binding.tvSmileArc.text = String.format(Locale.getDefault(), "%.1f°", result.metrics.smileArcAngle ?: 0.0)
        
        binding.layoutMetrics.removeAllViews()
        
        val metricsMap = mapOf(
            "Inter Pupillary Distance" to result.metrics.interPupillaryDistance,
            "Occlusal Cant" to result.metrics.occlusalCant,
            "Midline Deviation" to result.metrics.midlineDeviation,
            "Gum Exposure" to result.metrics.gumExposure,
            "Tooth Exposure" to result.metrics.toothExposure,
            "Lip Deviation" to result.metrics.lipDeviation
        )
        
        metricsMap.forEach { (key, value) ->
            if (value != null) {
                val metricBinding = ItemClinicalMetricBinding.inflate(layoutInflater, binding.layoutMetrics, false)
                metricBinding.tvMetricLabel.text = key
                metricBinding.tvMetricValue.text = String.format(Locale.getDefault(), "%.2f", value)
                metricBinding.tvMetricReference.text = "Clinical Standard"
                metricBinding.tvMetricChange.visibility = View.GONE
                binding.layoutMetrics.addView(metricBinding.root)
            }
        }
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}