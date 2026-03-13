package com.example.symple03.ui.splash

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.AnimationSet
import android.view.animation.TranslateAnimation
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.symple03.R
import com.example.symple03.data.local.PreferencesManager
import com.example.symple03.databinding.FragmentSplashBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var preferencesManager: PreferencesManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Animate elements
        animateSplash()

        Handler(Looper.getMainLooper()).postDelayed({
            navigateNext()
        }, 2500)
    }

    private fun animateSplash() {
        val fadeIn = AlphaAnimation(0f, 1f).apply { duration = 800 }
        val slideUp = AnimationSet(true).apply {
            addAnimation(AlphaAnimation(0f, 1f).apply { duration = 800 })
            addAnimation(TranslateAnimation(0f, 0f, 50f, 0f).apply { duration = 800 })
            startOffset = 400
        }
        val subtitleAnim = AnimationSet(true).apply {
            addAnimation(AlphaAnimation(0f, 1f).apply { duration = 600 })
            startOffset = 800
        }

        binding.tvSplashIcon.startAnimation(fadeIn)
        binding.tvSplashTitle.startAnimation(slideUp)
        binding.tvSplashSubtitle.startAnimation(subtitleAnim)
    }

    private fun navigateNext() {
        if (!isAdded) return
        viewLifecycleOwner.lifecycleScope.launch {
            val onboardingDone = preferencesManager.onboardingCompleted.first()
            if (onboardingDone) {
                findNavController().navigate(R.id.action_splash_to_home)
            } else {
                findNavController().navigate(R.id.action_splash_to_onboarding)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
