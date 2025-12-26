package com.sai.mealmind.presentation.recipe

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sai.mealmind.domain.model.Recipe
import com.sai.mealmind.domain.usecase.recipe.GetRecipeUseCase
import com.sai.mealmind.domain.usecase.recipe.SaveFavoriteUseCase
import com.sai.mealmind.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecipeDetailUiState(
    val recipe: Recipe? = null,
    val scaledRecipe: Recipe? = null,
    val servings: Int = 4,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val displayRecipe: Recipe?
        get() = scaledRecipe ?: recipe
}

@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRecipeUseCase: GetRecipeUseCase,
    private val saveFavoriteUseCase: SaveFavoriteUseCase
) : ViewModel() {

    private val recipeId: String = checkNotNull(savedStateHandle[Constants.ARG_RECIPE_ID])

    private val _uiState = MutableStateFlow(RecipeDetailUiState())
    val uiState: StateFlow<RecipeDetailUiState> = _uiState.asStateFlow()

    init {
        loadRecipe()
    }

    private fun loadRecipe() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val recipe = getRecipeUseCase(recipeId)
            _uiState.update {
                it.copy(
                    recipe = recipe,
                    scaledRecipe = recipe,
                    servings = recipe?.servings ?: 4,
                    isLoading = false,
                    error = if (recipe == null) "Recipe not found" else null
                )
            }
        }
    }

    fun updateServings(newServings: Int) {
        val clamped = newServings.coerceIn(1, 20)
        _uiState.update { state ->
            state.copy(
                servings = clamped,
                scaledRecipe = state.recipe?.scaleServings(clamped)
            )
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            saveFavoriteUseCase(recipeId)
            _uiState.update { state ->
                val updated = state.recipe?.copy(isFavorite = !(state.recipe.isFavorite))
                state.copy(
                    recipe = updated,
                    scaledRecipe = updated?.scaleServings(state.servings)
                )
            }
        }
    }
}
