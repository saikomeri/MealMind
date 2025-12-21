package com.sai.mealmind.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sai.mealmind.data.local.preferences.UserPreferences
import com.sai.mealmind.domain.model.DayPlan
import com.sai.mealmind.domain.model.MealPlan
import com.sai.mealmind.domain.model.NutritionInfo
import com.sai.mealmind.domain.model.UserProfile
import com.sai.mealmind.domain.usecase.mealplan.GenerateMealPlanUseCase
import com.sai.mealmind.domain.usecase.mealplan.GetCurrentPlanUseCase
import com.sai.mealmind.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val todayPlan: DayPlan? = null,
    val mealPlan: MealPlan? = null,
    val todayNutrition: NutritionInfo = NutritionInfo(),
    val isLoading: Boolean = false,
    val isGenerating: Boolean = false,
    val error: String? = null,
    val todayLabel: String = ""
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getCurrentPlanUseCase: GetCurrentPlanUseCase,
    private val generateMealPlanUseCase: GenerateMealPlanUseCase,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadCurrentPlan()
    }

    private fun loadCurrentPlan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getCurrentPlanUseCase().collect { mealPlan ->
                val todayPlan = mealPlan?.let { plan ->
                    val todayIndex = DateUtils.todayDayIndex(plan.weekStartDate)
                    plan.days.getOrNull(todayIndex)
                }
                _uiState.update {
                    it.copy(
                        mealPlan = mealPlan,
                        todayPlan = todayPlan,
                        todayNutrition = todayPlan?.totalNutrition ?: NutritionInfo(),
                        todayLabel = DateUtils.formatFullDisplay(DateUtils.todayString()),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun generateMealPlan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, error = null) }
            val profile = userPreferences.userProfile.first()
            generateMealPlanUseCase(profile)
                .onSuccess {
                    _uiState.update { it.copy(isGenerating = false) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            error = throwable.message ?: "Failed to generate meal plan"
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
