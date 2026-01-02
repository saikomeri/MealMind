package com.sai.mealmind.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sai.mealmind.data.local.MealMindDatabase
import com.sai.mealmind.data.local.preferences.UserPreferences
import com.sai.mealmind.domain.model.Allergy
import com.sai.mealmind.domain.model.CookingSkill
import com.sai.mealmind.domain.model.DietaryPreference
import com.sai.mealmind.domain.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val userProfile: UserProfile = UserProfile(),
    val isLoading: Boolean = false,
    val showClearDataDialog: Boolean = false,
    val dataCleared: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val database: MealMindDatabase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            userPreferences.userProfile.collect { profile ->
                _uiState.update {
                    it.copy(userProfile = profile, isLoading = false)
                }
            }
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setDarkMode(enabled)
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            val updated = _uiState.value.userProfile.copy(notificationsEnabled = enabled)
            userPreferences.updateProfile(updated)
        }
    }

    fun toggleMetric(isMetric: Boolean) {
        viewModelScope.launch {
            val updated = _uiState.value.userProfile.copy(isMetric = isMetric)
            userPreferences.updateProfile(updated)
        }
    }

    fun updateDietaryPreferences(preferences: List<DietaryPreference>) {
        viewModelScope.launch {
            val updated = _uiState.value.userProfile.copy(dietaryPreferences = preferences)
            userPreferences.updateProfile(updated)
        }
    }

    fun updateAllergies(allergies: List<Allergy>) {
        viewModelScope.launch {
            val updated = _uiState.value.userProfile.copy(allergies = allergies)
            userPreferences.updateProfile(updated)
        }
    }

    fun updateCookingSkill(skill: CookingSkill) {
        viewModelScope.launch {
            val updated = _uiState.value.userProfile.copy(cookingSkill = skill)
            userPreferences.updateProfile(updated)
        }
    }

    fun updateHouseholdSize(size: Int) {
        viewModelScope.launch {
            val updated = _uiState.value.userProfile.copy(householdSize = size.coerceIn(1, 12))
            userPreferences.updateProfile(updated)
        }
    }

    fun updateBudget(min: Float, max: Float) {
        viewModelScope.launch {
            val updated = _uiState.value.userProfile.copy(
                weeklyBudgetMin = min,
                weeklyBudgetMax = max
            )
            userPreferences.updateProfile(updated)
        }
    }

    fun showClearDataDialog() {
        _uiState.update { it.copy(showClearDataDialog = true) }
    }

    fun dismissClearDataDialog() {
        _uiState.update { it.copy(showClearDataDialog = false) }
    }

    fun clearAllData() {
        viewModelScope.launch {
            database.clearAllTables()
            userPreferences.clearAll()
            _uiState.update {
                it.copy(
                    showClearDataDialog = false,
                    dataCleared = true
                )
            }
        }
    }

    fun resetDataClearedFlag() {
        _uiState.update { it.copy(dataCleared = false) }
    }
}
