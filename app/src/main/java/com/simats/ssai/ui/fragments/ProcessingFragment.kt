package com.simats.ssai.ui.fragments

import android.net.Uri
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
import com.simats.ssai.data.repositories.AnalysisRepository
import com.simats.ssai.databinding.FragmentProcessingBinding
import com.simats.ssai.ui.viewmodels.AnalysisViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory
import com.simats.ssai.utils.FileUtils

class ProcessingFragment : Fragment() {

    private var _binding: FragmentProcessingBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: AnalysisViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProcessingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = AnalysisRepository(com.simats.ssai.data.api.RetrofitClient.getInstance(requireContext()))
        val factory = ViewModelFactory(analysisRepository = repository)
        viewModel = ViewModelProvider(this, factory)[AnalysisViewModel::class.java]

        val imageUri = arguments?.getParcelable<Uri>("imageUri")
        val patientId = arguments?.getInt("patientId")

        if (imageUri != null && patientId != null && patientId > 0) {
            uploadImage(imageUri, patientId)
        } else {
            val errorMsg = if (imageUri == null) "No image selected" else "No patient selected"
            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }

        observeData()
    }

    private fun uploadImage(uri: Uri, patientId: Int?) {
        val multipart = FileUtils.getMultipartFromUri(requireContext(), uri, "image")
        viewModel.analyzeSmile(multipart, patientId)
    }

    private fun observeData() {
        viewModel.analysisResult.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.tvStatus.text = "AI Analyzing Smile..."
                }
                is Resource.Success -> {
                    val bundle = Bundle().apply {
                        putSerializable("analysisResult", resource.data)
                    }
                    findNavController().navigate(R.id.action_processingFragment_to_analysisResultFragment, bundle)
                }
                is Resource.Error -> {
                    Toast.makeText(requireContext(), resource.errorMessage, Toast.LENGTH_LONG).show()
                    findNavController().popBackStack()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}