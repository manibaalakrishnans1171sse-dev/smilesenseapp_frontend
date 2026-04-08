package com.simats.ssai.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.ssai.R
import com.simats.ssai.data.api.RetrofitClient
import com.simats.ssai.data.models.Patient
import com.simats.ssai.data.repositories.PatientRepository
import com.simats.ssai.databinding.FragmentDashboardBinding
import com.simats.ssai.ui.adapters.RecentPatientAdapter
import com.simats.ssai.ui.viewmodels.PatientViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: PatientViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = com.simats.ssai.utils.SessionManager(requireContext())
        binding.tvUserName.text = sessionManager.getUserName()

        val repository = PatientRepository(com.simats.ssai.data.api.RetrofitClient.getInstance(requireContext()))
        val factory = ViewModelFactory(patientRepository = repository)
        viewModel = ViewModelProvider(this, factory)[PatientViewModel::class.java]

        setupClickListeners()
        setupRecyclerView()
        observeData()
        
        viewModel.getPatients()
    }

    private fun setupClickListeners() {
        binding.btnViewAllPatients.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_patientsFragment)
        }

        binding.cardNewAnalysis.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_patientsFragment)
        }
        
        binding.ivProfile.setOnClickListener {
            showProfilePopup(it)
        }

        // Futuristic Micro-animations
        val pulseAnim = android.view.animation.AnimationUtils.loadAnimation(requireContext(), R.anim.anim_pulse)
        binding.cardNewAnalysis.startAnimation(pulseAnim)
    }

    private fun showProfilePopup(anchor: View) {
        val popupView = LayoutInflater.from(requireContext()).inflate(R.layout.layout_profile_popup, null)
        val popupWindow = android.widget.PopupWindow(
            popupView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )

        // Bind data
        val sessionManager = com.simats.ssai.utils.SessionManager(requireContext())
        popupView.findViewById<android.widget.TextView>(R.id.tvPopupName).text = sessionManager.getUserName()
        popupView.findViewById<android.widget.TextView>(R.id.tvPopupEmail).text = sessionManager.getUserEmail()

        // Handle settings click
        popupView.findViewById<View>(R.id.btnPopupSettings).setOnClickListener {
            popupWindow.dismiss()
            findNavController().navigate(R.id.settingsFragment)
        }

        // Show the popup
        popupWindow.elevation = 10f
        popupWindow.showAsDropDown(anchor, -150, 10) 
    }

    private fun setupRecyclerView() {
        binding.rvRecentPatients.layoutManager = LinearLayoutManager(context)
        // Adapter will be set when data is available
    }

    private fun observeData() {
        viewModel.patients.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    // Show progress if needed
                }
                is Resource.Success -> {
                    val patients = resource.data ?: emptyList()
                    updateDashboard(patients)
                }
                is Resource.Error -> {
                    // Handle error (e.g., show empty state)
                }
            }
        }
    }

    private fun updateDashboard(patients: List<Patient>) {
        // Take top 3 for recent patients
        val recentPatients = patients.take(3)
        binding.rvRecentPatients.adapter = RecentPatientAdapter(recentPatients) { patient ->
            val bundle = Bundle().apply {
                patient.id?.let { putInt("patientId", it) }
            }
            findNavController().navigate(R.id.action_dashboardFragment_to_patientDetailsFragment, bundle)
        }
        
        // Update stats (mocked for now, but linked to data count)
        binding.metricAnalyses.tvMetricValue.text = patients.size.toString()
        binding.metricReview.tvMetricTitle.text = "Success Rate"
        binding.metricReview.tvMetricValue.text = if (patients.isNotEmpty()) "92%" else "0%"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}