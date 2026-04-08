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
import com.simats.ssai.data.models.ResetPasswordRequest
import com.simats.ssai.data.repositories.AuthRepository
import com.simats.ssai.databinding.FragmentResetPasswordBinding
import com.simats.ssai.ui.viewmodels.AuthViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory

class ResetPasswordFragment : Fragment() {

    private var _binding: FragmentResetPasswordBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AuthViewModel
    private var userEmail: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        userEmail = arguments?.getString("email")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResetPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = AuthRepository(RetrofitClient.getInstance(requireContext()))
        val factory = ViewModelFactory(authRepository = repository)
        viewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        binding.btnResetPassword.setOnClickListener {
            val otp = binding.etOtp.text.toString().trim()
            val newPassword = binding.etNewPassword.text.toString().trim()

            if (otp.length == 6 && newPassword.length >= 8 && userEmail != null) {
                val request = ResetPasswordRequest(userEmail!!, otp, newPassword)
                viewModel.resetPassword(request)
            } else {
                Toast.makeText(requireContext(), "Please provide correct OTP and 8+ char password", Toast.LENGTH_SHORT).show()
            }
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.resetStatus.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.btnResetPassword.isEnabled = false
                    binding.btnResetPassword.text = "Resetting..."
                }
                is Resource.Success -> {
                    binding.btnResetPassword.isEnabled = true
                    binding.btnResetPassword.text = "Reset Password"
                    Toast.makeText(requireContext(), "Password reset successful! Please login.", Toast.LENGTH_LONG).show()
                    findNavController().navigate(R.id.loginFragment)
                }
                is Resource.Error -> {
                    binding.btnResetPassword.isEnabled = true
                    binding.btnResetPassword.text = "Reset Password"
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
