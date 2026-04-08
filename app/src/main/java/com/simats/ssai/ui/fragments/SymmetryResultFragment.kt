package com.simats.ssai.ui.fragments

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.simats.ssai.R
import com.simats.ssai.data.models.AnalysisResponse
import com.simats.ssai.data.repositories.AnalysisRepository
import com.simats.ssai.databinding.FragmentSymmetryResultBinding
import com.simats.ssai.ui.viewmodels.AnalysisViewModel
import com.simats.ssai.ui.viewmodels.Resource
import com.simats.ssai.ui.viewmodels.ViewModelFactory
import java.util.Locale

class SymmetryResultFragment : Fragment() {

    private var _binding: FragmentSymmetryResultBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: AnalysisViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSymmetryResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = AnalysisRepository(com.simats.ssai.data.api.RetrofitClient.getInstance(requireContext()))
        val factory = ViewModelFactory(analysisRepository = repository)
        viewModel = ViewModelProvider(this, factory)[AnalysisViewModel::class.java]

        val result = arguments?.getSerializable("analysisResult") as? AnalysisResponse
        if (result != null) {
            displaySymmetryResult(result)
        } else {
            Toast.makeText(requireContext(), "Error loading results", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }

        binding.btnBackToDashboard.setOnClickListener {
            // Need to change the ID once nav_graph is updated, assuming it's action_symmetryResultFragment_to_dashboardFragment
            findNavController().navigate(R.id.action_symmetryResultFragment_to_dashboardFragment)
        }

        binding.btnGenerateReport.setOnClickListener {
            result?.let { viewModel.exportReport(it.analysisId) }
        }

        observeData()
    }

    private fun displaySymmetryResult(result: AnalysisResponse) {
        val symmetryStatus = result.metrics.symmetryStatus ?: "Unknown"
        val symmetryPercentage = result.metrics.symmetryPercentage ?: 0.0

        binding.tvSymmetryPercentage.text = String.format(Locale.getDefault(), "%.1f%%", symmetryPercentage)
        binding.tvSymmetryStatus.text = symmetryStatus

        if (symmetryStatus == "Symmetric") {
            binding.tvSymmetryStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.success_green))
            binding.ivSymmetryStatus.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.success_green))
        } else {
            binding.tvSymmetryStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.warning_orange))
            binding.ivSymmetryStatus.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.warning_orange))
        }
    }

    private fun observeData() {
        viewModel.exportStatus.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.btnGenerateReport.isEnabled = false
                }
                is Resource.Success -> {
                    binding.btnGenerateReport.isEnabled = true
                    Toast.makeText(requireContext(), "Report generated successfully", Toast.LENGTH_SHORT).show()
                }
                is Resource.Error -> {
                    binding.btnGenerateReport.isEnabled = true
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
