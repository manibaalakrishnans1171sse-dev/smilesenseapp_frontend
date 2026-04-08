package com.simats.ssai.ui.fragments

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.simats.ssai.R
import com.simats.ssai.databinding.FragmentSplashBinding
import com.simats.ssai.utils.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set initial state for elements before animating
        binding.ivLogo.scaleX = 0f
        binding.ivLogo.scaleY = 0f
        binding.ivLogo.alpha = 0f

        binding.tvAppName.translationY = 50f
        binding.tvAppName.alpha = 0f

        binding.tvTagline.translationY = 50f
        binding.tvTagline.alpha = 0f

        animateSplash()
    }

    private fun animateSplash() {
        // Logo Animation: Scale up with slight overshoot
        val logoScaleX = ObjectAnimator.ofFloat(binding.ivLogo, View.SCALE_X, 0f, 1f)
        val logoScaleY = ObjectAnimator.ofFloat(binding.ivLogo, View.SCALE_Y, 0f, 1f)
        val logoAlpha = ObjectAnimator.ofFloat(binding.ivLogo, View.ALPHA, 0f, 1f)
        
        logoScaleX.interpolator = OvershootInterpolator(1.2f)
        logoScaleY.interpolator = OvershootInterpolator(1.2f)

        val logoAnim = AnimatorSet().apply {
            playTogether(logoScaleX, logoScaleY, logoAlpha)
            duration = 800
        }

        // App Name Animation: Fade in and slide up
        val nameAlpha = ObjectAnimator.ofFloat(binding.tvAppName, View.ALPHA, 0f, 1f)
        val nameMove = ObjectAnimator.ofFloat(binding.tvAppName, View.TRANSLATION_Y, 50f, 0f)
        val nameAnim = AnimatorSet().apply {
            playTogether(nameAlpha, nameMove)
            interpolator = AccelerateDecelerateInterpolator()
            duration = 600
        }

        // Tagline Animation: Fade in and slide up
        val taglineAlpha = ObjectAnimator.ofFloat(binding.tvTagline, View.ALPHA, 0f, 1f)
        val taglineMove = ObjectAnimator.ofFloat(binding.tvTagline, View.TRANSLATION_Y, 50f, 0f)
        val taglineAnim = AnimatorSet().apply {
            playTogether(taglineAlpha, taglineMove)
            interpolator = AccelerateDecelerateInterpolator()
            duration = 600
        }

        // Chain animations sequentially
        val fullAnim = AnimatorSet().apply {
            playSequentially(logoAnim, nameAnim, taglineAnim)
            start()
        }

        // Delay then navigate
        viewLifecycleOwner.lifecycleScope.launch {
            delay(2800) // Total time on screen
            navigateNext()
        }
    }

    private fun navigateNext() {
        if (!isAdded) return
        val sessionManager = SessionManager(requireContext())
        if (sessionManager.fetchAuthToken() != null) {
            findNavController().navigate(R.id.action_splashFragment_to_dashboardFragment)
        } else {
            findNavController().navigate(R.id.action_splashFragment_to_onboardingFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
