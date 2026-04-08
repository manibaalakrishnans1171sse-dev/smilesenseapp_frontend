package com.simats.ssai.ui.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.simats.ssai.databinding.FragmentContactSupportBinding

class ContactSupportFragment : Fragment() {

    private var _binding: FragmentContactSupportBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactSupportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbarSupport.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnEmailSupport.setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:") 
                putExtra(Intent.EXTRA_EMAIL, arrayOf("support@smilesense.ai"))
                putExtra(Intent.EXTRA_SUBJECT, "SmileSense AI Support Request")
                putExtra(Intent.EXTRA_TEXT, "Hello Support Team, \n\nI need help with...")
            }
            
            try {
                startActivity(Intent.createChooser(emailIntent, "Send Email"))
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "No email app found.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
