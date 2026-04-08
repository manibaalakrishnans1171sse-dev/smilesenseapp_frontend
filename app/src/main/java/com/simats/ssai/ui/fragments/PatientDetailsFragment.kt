package com.simats.ssai.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.ssai.R
import com.simats.ssai.data.api.RetrofitClient
import com.simats.ssai.data.repositories.AnalysisRepository
import com.simats.ssai.databinding.FragmentPatientDetailsBinding
import com.simats.ssai.ui.adapters.TimelineAdapter
import com.simats.ssai.data.repositories.PatientRepository
import com.simats.ssai.ui.viewmodels.AnalysisViewModel
import com.simats.ssai.ui.viewmodels.PatientViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory

class PatientDetailsFragment : Fragment() {

    private var _binding: FragmentPatientDetailsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: AnalysisViewModel
    private lateinit var patientViewModel: PatientViewModel
    private lateinit var adapter: TimelineAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPatientDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = AnalysisRepository(com.simats.ssai.data.api.RetrofitClient.getInstance(requireContext()))
        val patientRepository = PatientRepository(com.simats.ssai.data.api.RetrofitClient.getInstance(requireContext()))
        val factory = ViewModelFactory(analysisRepository = repository, patientRepository = patientRepository)
        viewModel = ViewModelProvider(this, factory)[AnalysisViewModel::class.java]
        patientViewModel = ViewModelProvider(this, factory)[PatientViewModel::class.java]

        val patientId = arguments?.getInt("patientId") ?: -1
        
        setupPastAnalyses()
        setupClickListeners(patientId)
        
        if (patientId != -1) {
            viewModel.getPatientReports(patientId)
            patientViewModel.getPatientDetails(patientId)
        }
        
        observeData()
        observePatientDetails()
    }

    private fun setupClickListeners(patientId: Int) {
        binding.btnNewAnalysis.setOnClickListener {
            val bundle = Bundle().apply {
                putInt("patientId", patientId)
            }
            findNavController().navigate(R.id.action_patientDetailsFragment_to_imageInputFragment, bundle)
        }
        binding.btnViewReports.setOnClickListener {
            val bundle = Bundle().apply {
                putInt("patientId", patientId)
            }
            findNavController().navigate(R.id.action_patientDetailsFragment_to_patientTimelineFragment, bundle)
        }
    }

    private fun setupPastAnalyses() {
        adapter = TimelineAdapter(emptyList()) { report ->
            // Navigate to report preview
            val bundle = Bundle().apply {
                putInt("analysisId", report.analysis_id)
            }
            findNavController().navigate(R.id.action_patientDetailsFragment_to_reportPreviewFragment, bundle)
        }
        binding.rvPastAnalyses.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPastAnalyses.adapter = adapter
    }

    private fun observeData() {
        // Observe patient reports
        viewModel.patientReports.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    // Show loading
                }
                is Resource.Success -> {
                    val reports = resource.data ?: emptyList()
                    adapter.updateData(reports)
                    
                    if (reports.isEmpty()) {
                        binding.rvPastAnalyses.visibility = View.GONE
                    } else {
                        binding.rvPastAnalyses.visibility = View.VISIBLE
                    }
                }
                is Resource.Error -> {
                    Toast.makeText(requireContext(), "Failed to load history: ${resource.errorMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun observePatientDetails() {
        patientViewModel.patientDetails.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.tvPatientName.text = "Loading..."
                }
                is Resource.Success -> {
                    val patient = resource.data
                    binding.tvPatientName.text = patient?.name ?: "Unknown Patient"
                    
                    val age = patient?.age?.toString() ?: "N/A"
                    val gender = patient?.gender ?: "N/A"
                    binding.tvPatientInfo.text = "Age: $age | $gender"
                }
                is Resource.Error -> {
                    binding.tvPatientName.text = "Error"
                    Toast.makeText(requireContext(), "Failed to load patient: ${resource.errorMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}