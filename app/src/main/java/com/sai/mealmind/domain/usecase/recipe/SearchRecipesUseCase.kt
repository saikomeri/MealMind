package com.sai.mealmind.domain.usecase.recipe

import com.sai.mealmind.domain.model.Recipe
import com.sai.mealmind.domain.repository.RecipeRepository
import javax.inject.Inject

class SearchRecipesUseCase @Inject constructor(
    private val recipeRepository: RecipeRepository
) {
    suspend operator fun invoke(query: String): Result<List<Recipe>> {
        return recipeRepository.searchRecipes(query)
    }
}
