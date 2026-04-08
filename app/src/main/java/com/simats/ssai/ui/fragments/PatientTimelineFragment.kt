package com.simats.ssai.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.ssai.R
import com.simats.ssai.databinding.FragmentPatientTimelineBinding
import androidx.lifecycle.ViewModelProvider
import com.simats.ssai.data.repositories.AnalysisRepository
import com.simats.ssai.data.repositories.PatientRepository
import com.simats.ssai.ui.adapters.TimelineAdapter
import com.simats.ssai.ui.viewmodels.AnalysisViewModel
import com.simats.ssai.ui.viewmodels.PatientViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory

class PatientTimelineFragment : Fragment() {

    private var _binding: FragmentPatientTimelineBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: AnalysisViewModel
    private lateinit var patientViewModel: PatientViewModel
    private lateinit var adapter: TimelineAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPatientTimelineBinding.inflate(inflater, container, false)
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

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.fabNewAnalysis.setOnClickListener {
            val bundle = Bundle().apply {
                putInt("patientId", patientId)
            }
            findNavController().navigate(R.id.action_patientTimelineFragment_to_imageInputFragment, bundle)
        }
        
        setupTimeline()
        
        if (patientId != -1) {
            viewModel.getPatientReports(patientId)
            patientViewModel.getPatientDetails(patientId)
        }
        
        observeData()
    }

    private fun setupTimeline() {
        adapter = TimelineAdapter(emptyList()) { report ->
            val bundle = Bundle().apply {
                putInt("analysisId", report.analysis_id)
            }
            findNavController().navigate(R.id.action_patientTimelineFragment_to_reportPreviewFragment, bundle)
        }
        binding.rvTimeline.layoutManager = LinearLayoutManager(context)
        binding.rvTimeline.adapter = adapter
    }

    private fun observeData() {
        viewModel.patientReports.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> { }
                is Resource.Success -> {
                    adapter.updateData(resource.data ?: emptyList())
                }
                is Resource.Error -> { }
            }
        }
        
        patientViewModel.patientDetails.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                binding.tvPatientNameHeader.text = resource.data?.name
                binding.tvPatientIdHeader.text = "ID: #${resource.data?.id}"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}