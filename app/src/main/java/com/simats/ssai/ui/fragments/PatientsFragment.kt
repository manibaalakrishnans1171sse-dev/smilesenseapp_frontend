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
import com.simats.ssai.data.repositories.PatientRepository
import com.simats.ssai.databinding.FragmentPatientsBinding
import com.simats.ssai.ui.adapters.PatientAdapter
import com.simats.ssai.ui.viewmodels.PatientViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory

class PatientsFragment : Fragment() {

    private var _binding: FragmentPatientsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: PatientViewModel
    private lateinit var adapter: PatientAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPatientsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = PatientRepository(com.simats.ssai.data.api.RetrofitClient.getInstance(requireContext()))
        val factory = ViewModelFactory(patientRepository = repository)
        viewModel = ViewModelProvider(this, factory)[PatientViewModel::class.java]

        setupRecyclerView()
        setupClickListeners()
        observeData()
        
        viewModel.getPatients()
    }

    private fun setupRecyclerView() {
        adapter = PatientAdapter(emptyList()) { patient ->
            val bundle = Bundle().apply {
                patient.id?.let { putInt("patientId", it) }
            }
            findNavController().navigate(R.id.action_patientsFragment_to_patientDetailsFragment, bundle)
        }
        binding.rvPatients.layoutManager = LinearLayoutManager(context)
        binding.rvPatients.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnAddPatient.setOnClickListener {
            findNavController().navigate(R.id.action_patientsFragment_to_addPatientFragment)
        }

        binding.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val count = adapter.filter(s?.toString() ?: "")
                binding.emptyState.visibility = if (count == 0 && !s.isNullOrEmpty()) View.VISIBLE else View.GONE
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun observeData() {
        viewModel.patients.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    // Show loading
                }
                is Resource.Success -> {
                    adapter.updateData(resource.data ?: emptyList())
                }
                is Resource.Error -> {
                    Toast.makeText(requireContext(), resource.errorMessage, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}