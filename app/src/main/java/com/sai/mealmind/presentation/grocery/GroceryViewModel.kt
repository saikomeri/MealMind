package com.sai.mealmind.presentation.grocery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sai.mealmind.domain.model.GroceryCategory
import com.sai.mealmind.domain.model.GroceryItem
import com.sai.mealmind.domain.repository.GroceryRepository
import com.sai.mealmind.domain.usecase.grocery.GenerateGroceryListUseCase
import com.sai.mealmind.domain.usecase.grocery.ShareGroceryListUseCase
import com.sai.mealmind.domain.usecase.grocery.ToggleGroceryItemUseCase
import com.sai.mealmind.domain.usecase.mealplan.GetCurrentPlanUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GroceryUiState(
    val groupedItems: Map<GroceryCategory, List<GroceryItem>> = emptyMap(),
    val isLoading: Boolean = false,
    val isGenerating: Boolean = false,
    val estimatedTotal: Float = 0f,
    val checkedCount: Int = 0,
    val totalCount: Int = 0,
    val shareText: String? = null,
    val error: String? = null
)

@HiltViewModel
class GroceryViewModel @Inject constructor(
    private val groceryRepository: GroceryRepository,
    private val generateGroceryListUseCase: GenerateGroceryListUseCase,
    private val toggleGroceryItemUseCase: ToggleGroceryItemUseCase,
    private val shareGroceryListUseCase: ShareGroceryListUseCase,
    private val getCurrentPlanUseCase: GetCurrentPlanUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GroceryUiState())
    val uiState: StateFlow<GroceryUiState> = _uiState.asStateFlow()

    init {
        loadGroceryItems()
    }

    private fun loadGroceryItems() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            groceryRepository.getGroceryItems().collect { items ->
                val grouped = items.groupBy { it.category }
                    .toSortedMap(compareBy { it.ordinal })
                _uiState.update {
                    it.copy(
                        groupedItems = grouped,
                        estimatedTotal = items.sumOf { item -> item.estimatedPrice.toDouble() }.toFloat(),
                        checkedCount = items.count { item -> item.isChecked },
                        totalCount = items.size,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun toggleItem(itemId: String) {
        viewModelScope.launch {
            toggleGroceryItemUseCase(itemId)
        }
    }

    fun generateFromCurrentPlan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, error = null) }
            val mealPlan = getCurrentPlanUseCase().first()
            if (mealPlan != null) {
                try {
                    generateGroceryListUseCase(mealPlan)
                    _uiState.update { it.copy(isGenerating = false) }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            error = e.message ?: "Failed to generate grocery list"
                        )
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        error = "No meal plan found. Generate a meal plan first."
                    )
                }
            }
        }
    }

    fun shareList() {
        val allItems = _uiState.value.groupedItems.values.flatten()
        if (allItems.isNotEmpty()) {
            val text = shareGroceryListUseCase(allItems)
            _uiState.update { it.copy(shareText = text) }
        }
    }

    fun clearShareText() {
        _uiState.update { it.copy(shareText = null) }
    }

    fun clearCheckedItems() {
        viewModelScope.launch {
            groceryRepository.clearCheckedItems()
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            groceryRepository.clearAll()
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
