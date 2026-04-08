package com.simats.ssai.ui.fragments

import android.os.Bundle
import android.widget.Toast
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.simats.ssai.R
import com.simats.ssai.data.repositories.AnalysisRepository
import com.simats.ssai.databinding.FragmentComparisonBinding
import com.simats.ssai.databinding.ItemClinicalMetricBinding
import com.simats.ssai.ui.viewmodels.AnalysisViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory
import java.util.Locale

class ComparisonFragment : Fragment() {

    private var _binding: FragmentComparisonBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: AnalysisViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentComparisonBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = AnalysisRepository(com.simats.ssai.data.api.RetrofitClient.getInstance(requireContext()))
        val factory = ViewModelFactory(analysisRepository = repository)
        viewModel = ViewModelProvider(this, factory)[AnalysisViewModel::class.java]

        val analysisId = arguments?.getInt("analysisId") ?: -1

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnConfirm.setOnClickListener {
            findNavController().popBackStack(R.id.dashboardFragment, false)
        }
        
        if (analysisId != -1) {
            viewModel.getAnalysisDetails(analysisId)
        }
        
        observeData()
    }
    
    private fun observeData() {
        viewModel.analysisDetail.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> { }
                is Resource.Success -> {
                    val detail = resource.data
                    if (detail != null) {
                        displayDetails(detail)
                    }
                }
                is Resource.Error -> {
                    Toast.makeText(requireContext(), "Error: ${resource.errorMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    
    private fun displayDetails(detail: com.simats.ssai.data.models.AnalysisDetailResponse) {
        val baseUrl = com.simats.ssai.data.api.RetrofitClient.BASE_URL.removeSuffix("/api/")
        
        fun getFullUrl(url: String?): String? {
            if (url == null) return null
            if (url.startsWith("http")) return url
            return "$baseUrl/${url.removePrefix("/")}"
        }

        val token = com.simats.ssai.utils.SessionManager(requireContext()).fetchAuthToken()
        fun getGlideUrl(url: String?): Any? {
            val full = getFullUrl(url) ?: return null
            if (token == null) return full
            return com.bumptech.glide.load.model.GlideUrl(full, 
                com.bumptech.glide.load.model.LazyHeaders.Builder()
                    .addHeader("Authorization", "Bearer $token")
                    .build())
        }

        // Load images
        val originalGlideUrl = getGlideUrl(detail.originalImageUrl)
        val annotatedGlideUrl = getGlideUrl(detail.annotatedImageUrl)

        originalGlideUrl?.let {
            Glide.with(this).load(it).placeholder(R.drawable.ic_smile).into(binding.ivBaseline)
        }
            
        annotatedGlideUrl?.let {
            Glide.with(this).load(it).placeholder(R.drawable.ic_smile).into(binding.ivPostOp)
        }

        // Handle Tab Changes
        binding.tabLayout.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                updateViewMode(tab?.position ?: 0)
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })

        binding.comparisonSlider.addOnChangeListener { _, value, _ ->
            binding.cardPostOp.alpha = value
        }
            
        // Display metrics
        binding.layoutMetrics.removeAllViews()
        val metrics = detail.metrics
        val metricsList = listOf(
            Triple("Interpupillary Dis (IPD)", metrics.interPupillaryDistance, "mm"),
            Triple("Smile Arc Angle", metrics.smileArcAngle, "°"),
            Triple("Occlusal Cant", metrics.occlusalCant, "°"),
            Triple("Midline Deviation", metrics.midlineDeviation, "mm"),
            Triple("Gum Exposure", metrics.gumExposure, "mm"),
            Triple("Tooth Exposure", metrics.toothExposure, "mm"),
            Triple("Lip Deviation", metrics.lipDeviation, "mm")
        )

        for ((name, value, unit) in metricsList) {
            if (value != null) {
                val metricBinding = ItemClinicalMetricBinding.inflate(layoutInflater, binding.layoutMetrics, false)
                metricBinding.tvMetricLabel.text = name
                metricBinding.tvMetricValue.text = String.format(Locale.US, "%.1f %s", value, unit)
                metricBinding.tvMetricReference.text = "Reference: -- $unit" 
                binding.layoutMetrics.addView(metricBinding.root)
            }
        }
        
        // Initial state
        updateViewMode(0)
    }

    private fun updateViewMode(position: Int) {
        when (position) {
            0 -> { // Side-by-Side (Programmatically adjust layout)
                binding.cardBaseline.visibility = View.VISIBLE
                binding.cardPostOp.visibility = View.VISIBLE
                binding.cardBaseline.alpha = 1.0f
                binding.cardPostOp.alpha = 1.0f
                binding.comparisonSlider.visibility = View.GONE
                
                // Set constraints for side-by-side if needed, 
                // but since they are in a FrameLayout, we'll just resize them
                val params1 = binding.cardBaseline.layoutParams as android.widget.FrameLayout.LayoutParams
                params1.width = resources.displayMetrics.widthPixels / 2 - 40
                params1.gravity = android.view.Gravity.START
                binding.cardBaseline.layoutParams = params1

                val params2 = binding.cardPostOp.layoutParams as android.widget.FrameLayout.LayoutParams
                params2.width = resources.displayMetrics.widthPixels / 2 - 40
                params2.gravity = android.view.Gravity.END
                binding.cardPostOp.layoutParams = params2
            }
            1 -> { // Overlay
                binding.cardBaseline.visibility = View.VISIBLE
                binding.cardPostOp.visibility = View.VISIBLE
                binding.cardBaseline.alpha = 1.0f
                binding.cardPostOp.alpha = 0.6f
                binding.comparisonSlider.visibility = View.GONE
                
                val params = android.widget.FrameLayout.LayoutParams(
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                )
                binding.cardBaseline.layoutParams = params
                binding.cardPostOp.layoutParams = params
            }
            2 -> { // Slider
                binding.cardBaseline.visibility = View.VISIBLE
                binding.cardPostOp.visibility = View.VISIBLE
                binding.cardBaseline.alpha = 1.0f
                binding.comparisonSlider.visibility = View.VISIBLE
                binding.comparisonSlider.value = 1.0f
                
                val params = android.widget.FrameLayout.LayoutParams(
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                )
                binding.cardBaseline.layoutParams = params
                binding.cardPostOp.layoutParams = params
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}