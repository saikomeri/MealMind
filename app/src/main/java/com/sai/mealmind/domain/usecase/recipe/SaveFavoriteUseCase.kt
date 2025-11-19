package com.sai.mealmind.domain.usecase.recipe

import com.sai.mealmind.domain.repository.RecipeRepository
import javax.inject.Inject

class SaveFavoriteUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    suspend operator fun invoke(recipeId: String) {
        recipeRepository.toggleFavorite(recipeId)
    }
}
