package com.example.symple03.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.symple03.R
import com.example.symple03.databinding.FragmentSettingsBinding
import com.example.symple03.utils.WorkManagerScheduler
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SettingsViewModel by viewModels()

    @Inject
    lateinit var workManagerScheduler: WorkManagerScheduler

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.username.observe(viewLifecycleOwner) { name ->
            binding.etSettingsName.setText(name)
        }

        viewModel.notificationHour.observe(viewLifecycleOwner) { hour ->
            val minute = viewModel.notificationMinute.value ?: 0
            binding.btnNotificationTime.text = getString(R.string.settings_notification_time, hour, minute)
        }

        viewModel.notificationMinute.observe(viewLifecycleOwner) { minute ->
            val hour = viewModel.notificationHour.value ?: 9
            binding.btnNotificationTime.text = getString(R.string.settings_notification_time, hour, minute)
        }

        viewModel.cycleLength.observe(viewLifecycleOwner) { length ->
            binding.sliderSettingsCycle.value = length.toFloat()
            binding.tvSettingsCycleValue.text = length.toString()
        }

        viewModel.saved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                Toast.makeText(requireContext(), getString(R.string.settings_saved), Toast.LENGTH_SHORT).show()
                workManagerScheduler.scheduleAll()
            }
        }

        viewModel.dataReset.observe(viewLifecycleOwner) { reset ->
            if (reset) {
                Toast.makeText(requireContext(), getString(R.string.settings_data_reset), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.sliderSettingsCycle.addOnChangeListener { _, value, _ ->
            binding.tvSettingsCycleValue.text = value.toInt().toString()
        }

        binding.btnNotificationTime.setOnClickListener {
            showTimePicker()
        }

        binding.btnSaveSettings.setOnClickListener {
            val name = binding.etSettingsName.text?.toString()?.trim() ?: ""
            val cycleLength = binding.sliderSettingsCycle.value.toInt()
            viewModel.saveSettings(name, cycleLength)
        }

        binding.btnReset.setOnClickListener {
            showResetDialog()
        }
    }

    private fun showTimePicker() {
        val hour = viewModel.notificationHour.value ?: 9
        val minute = viewModel.notificationMinute.value ?: 0

        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(hour)
            .setMinute(minute)
            .setTitleText(getString(R.string.settings_notification))
            .build()

        picker.addOnPositiveButtonClickListener {
            viewModel.saveNotificationTime(picker.hour, picker.minute)
        }

        picker.show(childFragmentManager, "time_picker")
    }

    private fun showResetDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.settings_reset_confirm_title))
            .setMessage(getString(R.string.settings_reset_confirm_message))
            .setPositiveButton(getString(R.string.settings_reset_confirm)) { _, _ ->
                viewModel.resetData()
            }
            .setNegativeButton(getString(R.string.settings_cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
