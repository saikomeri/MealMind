package com.sai.mealmind.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

data class OnboardingUiState(
    val currentStep: Int = 0,
    val totalSteps: Int = 5,
    val selectedDiets: Set<DietaryPreference> = setOf(DietaryPreference.NONE),
    val selectedAllergies: Set<Allergy> = emptySet(),
    val householdSize: Int = 1,
    val budgetMin: Float = 50f,
    val budgetMax: Float = 150f,
    val cookingSkill: CookingSkill = CookingSkill.INTERMEDIATE,
    val isComplete: Boolean = false
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun nextStep() {
        _uiState.update { state ->
            if (state.currentStep < state.totalSteps - 1) {
                state.copy(currentStep = state.currentStep + 1)
            } else {
                state
            }
        }
    }

    fun previousStep() {
        _uiState.update { state ->
            if (state.currentStep > 0) {
                state.copy(currentStep = state.currentStep - 1)
            } else {
                state
            }
        }
    }

    fun toggleDietaryPreference(preference: DietaryPreference) {
        _uiState.update { state ->
            val newSelection = state.selectedDiets.toMutableSet()
            if (preference == DietaryPreference.NONE) {
                newSelection.clear()
                newSelection.add(DietaryPreference.NONE)
            } else {
                newSelection.remove(DietaryPreference.NONE)
                if (newSelection.contains(preference)) {
                    newSelection.remove(preference)
                    if (newSelection.isEmpty()) {
                        newSelection.add(DietaryPreference.NONE)
                    }
                } else {
                    newSelection.add(preference)
                }
            }
            state.copy(selectedDiets = newSelection)
        }
    }

    fun toggleAllergy(allergy: Allergy) {
        _uiState.update { state ->
            val newSelection = state.selectedAllergies.toMutableSet()
            if (newSelection.contains(allergy)) {
                newSelection.remove(allergy)
            } else {
                newSelection.add(allergy)
            }
            state.copy(selectedAllergies = newSelection)
        }
    }

    fun updateHouseholdSize(size: Int) {
        _uiState.update { it.copy(householdSize = size.coerceIn(1, 12)) }
    }

    fun updateBudgetRange(min: Float, max: Float) {
        _uiState.update {
            it.copy(
                budgetMin = min.coerceIn(20f, 500f),
                budgetMax = max.coerceIn(min + 10f, 500f)
            )
        }
    }

    fun selectCookingSkill(skill: CookingSkill) {
        _uiState.update { it.copy(cookingSkill = skill) }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            val state = _uiState.value
            val profile = UserProfile(
                dietaryPreferences = state.selectedDiets.toList(),
                allergies = state.selectedAllergies.toList(),
                householdSize = state.householdSize,
                weeklyBudgetMin = state.budgetMin,
                weeklyBudgetMax = state.budgetMax,
                cookingSkill = state.cookingSkill,
                hasCompletedOnboarding = true
            )
            userPreferences.updateProfile(profile)
            _uiState.update { it.copy(isComplete = true) }
        }
    }
}
