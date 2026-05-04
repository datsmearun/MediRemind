package com.mediremind.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediremind.app.data.preferences.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val language: String = "English",
    val notificationSound: Boolean = true,
    val dndOverride: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                appPreferences.language,
                appPreferences.notificationSound,
                appPreferences.dndOverride
            ) { lang, sound, dnd ->
                SettingsUiState(language = lang, notificationSound = sound, dndOverride = dnd)
            }.collect { state -> _uiState.value = state }
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch { appPreferences.setLanguage(lang) }
    }

    fun setNotificationSound(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setNotificationSound(enabled) }
    }

    fun setDndOverride(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setDndOverride(enabled) }
    }
}
