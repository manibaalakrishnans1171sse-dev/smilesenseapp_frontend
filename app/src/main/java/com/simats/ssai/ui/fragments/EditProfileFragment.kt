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
import com.simats.ssai.data.repositories.UserRepository
import com.simats.ssai.databinding.FragmentEditProfileBinding
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.UserViewModel
import com.simats.ssai.ui.viewmodels.ViewModelFactory
import com.simats.ssai.utils.SessionManager
import okhttp3.MediaType.Companion.toMediaTypeOrNull

class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: UserViewModel
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        val api = RetrofitClient.getInstance(requireContext())
        val repo = UserRepository(api)
        val factory = ViewModelFactory(userRepository = repo)
        viewModel = ViewModelProvider(this, factory)[UserViewModel::class.java]

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        loadProfilePhoto()

        val pickMedia = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                uploadPhoto(uri)
            }
        }

        binding.btnChangePhoto.setOnClickListener {
            pickMedia.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        // Pre-fill from session cache
        binding.etFullName.setText(sessionManager.getUserName())
        binding.etClinicName.setText(sessionManager.getClinicName())
        binding.etEmail.setText(sessionManager.getUserEmail())

        binding.btnSaveProfile.setOnClickListener {
            val name = binding.etFullName.text.toString().trim()
            val clinic = binding.etClinicName.text.toString().trim()
            if (name.isEmpty()) {
                binding.etFullName.error = "Name cannot be empty"
                return@setOnClickListener
            }
            viewModel.updateProfile(name, clinic)
        }

        observeViewModel()
    }

    private fun loadProfilePhoto() {
        val photoUrl = sessionManager.getProfilePic()
        if (photoUrl != null) {
            val baseUrl = com.simats.ssai.data.api.RetrofitClient.BASE_URL.removeSuffix("/api/")
            val fullUrl = if (photoUrl.startsWith("http")) photoUrl else "$baseUrl/${photoUrl.removePrefix("/")}"
            
            val token = sessionManager.fetchAuthToken()
            val glideUrl = if (token != null) {
                com.bumptech.glide.load.model.GlideUrl(fullUrl, 
                    com.bumptech.glide.load.model.LazyHeaders.Builder()
                        .addHeader("Authorization", "Bearer $token")
                        .build())
            } else fullUrl

            com.bumptech.glide.Glide.with(this)
                .load(glideUrl)
                .placeholder(com.simats.ssai.R.drawable.ic_profile)
                .error(com.simats.ssai.R.drawable.ic_profile)
                .into(binding.ivEditProfilePhoto)
        }
    }

    private fun uploadPhoto(uri: android.net.Uri) {
        val inputStream = requireContext().contentResolver.openInputStream(uri)
        val file = java.io.File(requireContext().cacheDir, "temp_profile.jpg")
        val outputStream = java.io.FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        
        val requestFile = okhttp3.RequestBody.create("image/jpeg".toMediaTypeOrNull(), file)
        val body = okhttp3.MultipartBody.Part.createFormData("image", file.name, requestFile)
        
        viewModel.uploadProfilePhoto(body)
    }

    private fun observeViewModel() {
        viewModel.updateStatus.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnSaveProfile.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSaveProfile.isEnabled = true
                    resource.data?.let { profile ->
                        // Update session cache so settings screen reflects changes immediately
                        sessionManager.saveUser(
                            profile.name ?: "",
                            profile.email ?: sessionManager.getUserEmail() ?: "",
                            profile.clinicName ?: "",
                            profile.profilePictureUrl
                        )
                        loadProfilePhoto()
                    }
                    Toast.makeText(requireContext(), "Profile updated!", Toast.LENGTH_SHORT).show()
                    // findNavController().navigateUp() // Don't navigate up yet if we just uploaded a photo
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSaveProfile.isEnabled = true
                    Toast.makeText(requireContext(), "Error: ${resource.errorMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
