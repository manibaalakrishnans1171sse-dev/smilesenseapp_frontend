package com.simats.ssai.ui.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.core.content.ContextCompat
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.simats.ssai.R
import com.simats.ssai.databinding.FragmentImageInputBinding
import java.io.File

class ImageInputFragment : Fragment() {

    private var _binding: FragmentImageInputBinding? = null
    private val binding get() = _binding!!
    
    private var photoUri: Uri? = null

    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            val uri = photoUri ?: getTempUri()
            navigateToProcessing(uri)
        }
    }

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { navigateToProcessing(it) }
    }

    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCamera()
        } else {
            Toast.makeText(requireContext(), "Camera permission is required to analyze smile", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        savedInstanceState?.getString("photo_uri")?.let {
            photoUri = Uri.parse(it)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        photoUri?.let { outState.putString("photo_uri", it.toString()) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentImageInputBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val patientId = arguments?.getInt("patientId") ?: -1
        if (patientId <= 0) {
            Toast.makeText(requireContext(), "Please select a patient first", Toast.LENGTH_LONG).show()
            findNavController().navigate(R.id.action_imageInputFragment_to_patientsFragment)
            return
        }

        binding.btnCamera.setOnClickListener {
            checkPermissionAndLaunchCamera()
        }

        binding.btnGallery.setOnClickListener {
            pickPhoto.launch("image/*")
        }
    }

    private fun checkPermissionAndLaunchCamera() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                launchCamera()
            }
            else -> {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun launchCamera() {
        try {
            photoUri = getTempUri()
            takePhoto.launch(photoUri)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error opening camera: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getTempUri(): Uri {
        val photoFile = File(requireContext().cacheDir, "temp_photo.jpg")
        if (!photoFile.exists()) {
            photoFile.createNewFile()
        }
        return FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.provider", photoFile)
    }

    private fun navigateToProcessing(uri: Uri) {
        val patientId = arguments?.getInt("patientId")
        val bundle = Bundle().apply {
            putParcelable("imageUri", uri)
            patientId?.let { putInt("patientId", it) }
        }
        findNavController().navigate(R.id.action_imageInputFragment_to_processingFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}