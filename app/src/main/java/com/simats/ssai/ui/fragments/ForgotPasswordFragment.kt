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
import com.simats.ssai.data.repositories.AuthRepository
import com.simats.ssai.databinding.FragmentForgotPasswordBinding
import com.simats.ssai.ui.viewmodels.AuthViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory

class ForgotPasswordFragment : Fragment() {

    private var _binding: FragmentForgotPasswordBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AuthViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForgotPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = AuthRepository(RetrofitClient.getInstance(requireContext()))
        val factory = ViewModelFactory(authRepository = repository)
        viewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        binding.btnSendOtp.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isNotEmpty()) {
                viewModel.forgotPassword(email)
            } else {
                Toast.makeText(requireContext(), "Please enter your email", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnBackToLogin.setOnClickListener {
            findNavController().navigateUp()
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.forgotStatus.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.btnSendOtp.isEnabled = false
                    binding.btnSendOtp.text = "Sending..."
                }
                is Resource.Success -> {
                    binding.btnSendOtp.isEnabled = true
                    binding.btnSendOtp.text = "Send OTP"
                    Toast.makeText(requireContext(), resource.data?.message ?: "OTP Sent", Toast.LENGTH_SHORT).show()
                    
                    // Navigate to Reset Password Fragment and pass email
                    val bundle = Bundle().apply {
                        putString("email", binding.etEmail.text.toString().trim())
                    }
                    findNavController().navigate(R.id.resetPasswordFragment, bundle)
                }
                is Resource.Error -> {
                    binding.btnSendOtp.isEnabled = true
                    binding.btnSendOtp.text = "Send OTP"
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
