package com.sai.mealmind.presentation.mealplan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sai.mealmind.data.local.preferences.UserPreferences
import com.sai.mealmind.domain.model.DayPlan
import com.sai.mealmind.domain.model.MealPlan
import com.sai.mealmind.domain.model.MealType
import com.sai.mealmind.domain.usecase.mealplan.GenerateMealPlanUseCase
import com.sai.mealmind.domain.usecase.mealplan.GetCurrentPlanUseCase
import com.sai.mealmind.domain.usecase.mealplan.SwapMealUseCase
import com.sai.mealmind.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MealPlanUiState(
    val mealPlan: MealPlan? = null,
    val selectedDayIndex: Int = 0,
    val isLoading: Boolean = false,
    val isGenerating: Boolean = false,
    val isSwapping: Boolean = false,
    val weekLabel: String = "",
    val error: String? = null
) {
    val selectedDay: DayPlan?
        get() = mealPlan?.days?.getOrNull(selectedDayIndex)

    val dayLabels: List<String>
        get() = mealPlan?.days?.map {
            DateUtils.dayOfWeekShort(it.date)
        } ?: DateUtils.daysOfWeek().map { it.take(3) }
}

@HiltViewModel
class MealPlanViewModel @Inject constructor(
    private val getCurrentPlanUseCase: GetCurrentPlanUseCase,
    private val generateMealPlanUseCase: GenerateMealPlanUseCase,
    private val swapMealUseCase: SwapMealUseCase,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(MealPlanUiState())
    val uiState: StateFlow<MealPlanUiState> = _uiState.asStateFlow()

    init {
        loadMealPlan()
    }

    private fun loadMealPlan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getCurrentPlanUseCase().collect { mealPlan ->
                val todayIndex = mealPlan?.let {
                    DateUtils.todayDayIndex(it.weekStartDate)
                } ?: 0

                _uiState.update {
                    it.copy(
                        mealPlan = mealPlan,
                        selectedDayIndex = todayIndex,
                        weekLabel = mealPlan?.weekStartDate?.let { date ->
                            DateUtils.weekRangeDisplay(date)
                        } ?: "",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun selectDay(index: Int) {
        _uiState.update { it.copy(selectedDayIndex = index) }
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

    fun swapMeal(dayIndex: Int, mealType: MealType) {
        val planId = _uiState.value.mealPlan?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSwapping = true, error = null) }
            val profile = userPreferences.userProfile.first()
            swapMealUseCase(planId, dayIndex, mealType, profile)
                .onSuccess {
                    _uiState.update { it.copy(isSwapping = false) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isSwapping = false,
                            error = throwable.message ?: "Failed to swap meal"
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
