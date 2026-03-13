package com.example.symple03.ui.settings

import androidx.lifecycle.*
import com.example.symple03.data.local.PreferencesManager
import com.example.symple03.data.repository.MenstrualRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val repository: MenstrualRepository
) : ViewModel() {

    private val _username = MutableLiveData<String>()
    val username: LiveData<String> = _username

    private val _notificationHour = MutableLiveData<Int>()
    val notificationHour: LiveData<Int> = _notificationHour

    private val _notificationMinute = MutableLiveData<Int>()
    val notificationMinute: LiveData<Int> = _notificationMinute

    private val _cycleLength = MutableLiveData<Int>()
    val cycleLength: LiveData<Int> = _cycleLength

    private val _saved = MutableLiveData<Boolean>()
    val saved: LiveData<Boolean> = _saved

    private val _dataReset = MutableLiveData<Boolean>()
    val dataReset: LiveData<Boolean> = _dataReset

    init {
        loadPreferences()
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            _username.value = preferencesManager.username.first()
            _notificationHour.value = preferencesManager.notificationHour.first()
            _notificationMinute.value = preferencesManager.notificationMinute.first()
            _cycleLength.value = preferencesManager.averageCycleLength.first()
        }
    }

    fun saveSettings(name: String, cycleLength: Int) {
        viewModelScope.launch {
            preferencesManager.setUsername(name)
            preferencesManager.setAverageCycleLength(cycleLength)
            _saved.value = true
        }
    }

    fun saveNotificationTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesManager.setNotificationTime(hour, minute)
            _notificationHour.value = hour
            _notificationMinute.value = minute
        }
    }

    fun resetData() {
        viewModelScope.launch {
            repository.resetAllData()
            _dataReset.value = true
        }
    }
}
