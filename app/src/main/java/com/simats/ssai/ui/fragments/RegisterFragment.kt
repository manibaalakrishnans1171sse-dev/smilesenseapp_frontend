package com.simats.ssai.ui.fragments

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
import com.simats.ssai.data.models.RegisterRequest
import com.simats.ssai.data.repositories.AuthRepository
import com.simats.ssai.databinding.FragmentRegisterBinding
import com.simats.ssai.ui.viewmodels.AuthViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: AuthViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = AuthRepository(com.simats.ssai.data.api.RetrofitClient.getInstance(requireContext()))
        val factory = ViewModelFactory(authRepository = repository)
        viewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        binding.ivPasswordToggle.setOnClickListener {
            val selection = binding.etPassword.selectionEnd
            if (binding.etPassword.inputType == (android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                binding.etPassword.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                binding.ivPasswordToggle.setImageResource(R.drawable.ic_eye_off)
            } else {
                binding.etPassword.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                binding.ivPasswordToggle.setImageResource(R.drawable.ic_eye)
            }
            binding.etPassword.setSelection(selection)
        }

        binding.ivConfirmPasswordToggle.setOnClickListener {
            val selection = binding.etConfirmPassword.selectionEnd
            if (binding.etConfirmPassword.inputType == (android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                binding.etConfirmPassword.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                binding.ivConfirmPasswordToggle.setImageResource(R.drawable.ic_eye_off)
            } else {
                binding.etConfirmPassword.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                binding.ivConfirmPasswordToggle.setImageResource(R.drawable.ic_eye)
            }
            binding.etConfirmPassword.setSelection(selection)
        }

        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()
            val clinicName = binding.etHospital.text.toString().trim()
            
            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || clinicName.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Name validation: Letters and spaces only
            if (!name.matches(Regex("^[a-zA-Z\\s.]+$"))) {
                Toast.makeText(requireContext(), "Name should only contain letters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Email validation
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(requireContext(), "Please enter a valid email address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Password match validation
            if (password != confirmPassword) {
                Toast.makeText(requireContext(), "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(requireContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.register(RegisterRequest(email, password, name, clinicName))
        }

        binding.btnLoginNavigate.setOnClickListener {
            findNavController().popBackStack()
        }

        observeRegistration()
    }

    private fun observeRegistration() {
        viewModel.registerStatus.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.btnRegister.isEnabled = false
                }
                is Resource.Success -> {
                    binding.btnRegister.isEnabled = true
                    val authResponse = resource.data
                    if (authResponse != null) {
                        val sessionManager = com.simats.ssai.utils.SessionManager(requireContext())
                        sessionManager.saveAuthToken(authResponse.access_token)
                        sessionManager.saveUser(
                            authResponse.user.name ?: "Clinician",
                            authResponse.user.email,
                            authResponse.user.clinicName ?: "SmileSense AI Clinic"
                        )
                        
                        // Reset Retrofit to use new token
                        com.simats.ssai.data.api.RetrofitClient.resetClient()
                        
                        Toast.makeText(requireContext(), "Account created successfully!", Toast.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_registerFragment_to_dashboardFragment)
                    }
                }
                is Resource.Error -> {
                    binding.btnRegister.isEnabled = true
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
