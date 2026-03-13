package com.example.symple03.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.symple03.R
import com.example.symple03.data.local.PreferencesManager
import com.example.symple03.data.local.entity.UserProfile
import com.example.symple03.data.repository.MenstrualRepository
import com.example.symple03.databinding.FragmentOnboardingBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class OnboardingFragment : Fragment() {

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var preferencesManager: PreferencesManager

    @Inject
    lateinit var repository: MenstrualRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.sliderCycle.addOnChangeListener { _, value, _ ->
            binding.tvCycleValue.text = value.toInt().toString()
        }

        binding.btnStart.setOnClickListener {
            saveAndNavigate()
        }

        binding.btnSkip.setOnClickListener {
            skipAndNavigate()
        }
    }

    private fun saveAndNavigate() {
        val name = binding.etName.text?.toString()?.trim() ?: ""
        val cycleLength = binding.sliderCycle.value.toInt()

        viewLifecycleOwner.lifecycleScope.launch {
            if (name.isNotEmpty()) {
                preferencesManager.setUsername(name)
            }
            preferencesManager.setAverageCycleLength(cycleLength)
            preferencesManager.setOnboardingCompleted(true)

            repository.updateUserProfile(
                UserProfile(name = name, averageCycleLength = cycleLength)
            )

            findNavController().navigate(R.id.action_onboarding_to_home)
        }
    }

    private fun skipAndNavigate() {
        viewLifecycleOwner.lifecycleScope.launch {
            preferencesManager.setOnboardingCompleted(true)
            findNavController().navigate(R.id.action_onboarding_to_home)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
