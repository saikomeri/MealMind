package com.sai.mealmind.domain.usecase.recipe

import com.sai.mealmind.domain.model.Recipe
import com.sai.mealmind.domain.repository.RecipeRepository
import javax.inject.Inject

class GetRecipeUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    suspend operator fun invoke(recipeId: String): Recipe? {
        return recipeRepository.getRecipeById(recipeId)
    }
}
