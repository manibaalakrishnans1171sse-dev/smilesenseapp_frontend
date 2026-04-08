package com.simats.ssai.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.simats.ssai.data.api.RetrofitClient
import com.simats.ssai.data.models.Patient
import com.simats.ssai.data.repositories.PatientRepository
import com.simats.ssai.databinding.FragmentAddPatientBinding
import com.simats.ssai.ui.viewmodels.PatientViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory

class AddPatientFragment : Fragment() {

    private var _binding: FragmentAddPatientBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: PatientViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddPatientBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = PatientRepository(com.simats.ssai.data.api.RetrofitClient.getInstance(requireContext()))
        val factory = ViewModelFactory(patientRepository = repository)
        viewModel = ViewModelProvider(this, factory)[PatientViewModel::class.java]

        // Setup gender dropdown
        val genders = arrayOf("Male", "Female", "Other")
        val adapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, genders)
        binding.actvGender.setAdapter(adapter)

        binding.btnAdd.setOnClickListener {
            val name = binding.etName.text.toString()
            val ageStr = binding.etAge.text.toString()
            val gender = binding.actvGender.text.toString()
            val email = binding.etEmail.text.toString()
            val phone = binding.etPhone.text.toString()
            
            val age = ageStr.toIntOrNull()
            
            if (name.isNotEmpty() && email.isNotEmpty()) {
                viewModel.createPatient(Patient(
                    name = name, 
                    age = age, 
                    gender = if (gender.isNotEmpty()) gender else null, 
                    email = email, 
                    phone = phone
                ))
            } else {
                Toast.makeText(requireContext(), "Name and Email are required", Toast.LENGTH_SHORT).show()
            }
        }

        observeData()
    }

    private fun observeData() {
        viewModel.createPatientStatus.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.btnAdd.isEnabled = false
                }
                is Resource.Success -> {
                    binding.btnAdd.isEnabled = true
                    Toast.makeText(requireContext(), "Patient added successfully", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
                is Resource.Error -> {
                    binding.btnAdd.isEnabled = true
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
