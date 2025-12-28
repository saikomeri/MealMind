package com.sai.mealmind.presentation.scanner

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sai.mealmind.domain.model.Recipe
import com.sai.mealmind.domain.usecase.scanner.ScanIngredientsUseCase
import com.sai.mealmind.domain.usecase.scanner.SuggestRecipesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScannerUiState(
    val detectedIngredients: List<String> = emptyList(),
    val suggestedRecipes: List<Recipe> = emptyList(),
    val isScanning: Boolean = false,
    val isLoadingRecipes: Boolean = false,
    val hasCameraPermission: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val scanIngredientsUseCase: ScanIngredientsUseCase,
    private val suggestRecipesUseCase: SuggestRecipesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    fun updateCameraPermission(granted: Boolean) {
        _uiState.update { it.copy(hasCameraPermission = granted) }
    }

    fun scanImage(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true, error = null) }
            scanIngredientsUseCase(bitmap)
                .onSuccess { ingredients ->
                    _uiState.update {
                        it.copy(
                            detectedIngredients = ingredients,
                            isScanning = false
                        )
                    }
                    if (ingredients.isNotEmpty()) {
                        loadSuggestedRecipes(ingredients)
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isScanning = false,
                            error = throwable.message ?: "Failed to scan image"
                        )
                    }
                }
        }
    }

    private fun loadSuggestedRecipes(ingredients: List<String>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRecipes = true) }
            suggestRecipesUseCase(ingredients)
                .onSuccess { recipes ->
                    _uiState.update {
                        it.copy(
                            suggestedRecipes = recipes,
                            isLoadingRecipes = false
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoadingRecipes = false,
                            error = throwable.message ?: "Failed to load recipe suggestions"
                        )
                    }
                }
        }
    }

    fun removeIngredient(ingredient: String) {
        _uiState.update {
            it.copy(detectedIngredients = it.detectedIngredients - ingredient)
        }
    }

    fun clearResults() {
        _uiState.update {
            it.copy(
                detectedIngredients = emptyList(),
                suggestedRecipes = emptyList(),
                error = null
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
