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
import com.simats.ssai.data.models.LoginRequest
import com.simats.ssai.data.repositories.AuthRepository
import com.simats.ssai.databinding.ActivityLoginBinding
import com.simats.ssai.ui.viewmodels.AuthViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory

class LoginFragment : Fragment() {

    private var _binding: ActivityLoginBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: AuthViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ActivityLoginBinding.inflate(inflater, container, false)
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

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(requireContext(), "Please enter a valid email address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.login(LoginRequest(email, password))
        }

        binding.btnRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        binding.btnForgotPassword.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_forgotPasswordFragment)
        }

        observeLogin()
    }

    private fun observeLogin() {
        viewModel.loginStatus.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.btnLogin.isEnabled = false
                    // Show loading if needed
                }
                is Resource.Success -> {
                    binding.btnLogin.isEnabled = true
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
                        
                        Toast.makeText(requireContext(), "Login Successful", Toast.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_loginFragment_to_dashboardFragment)
                    }
                }
                is Resource.Error -> {
                    binding.btnLogin.isEnabled = true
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
