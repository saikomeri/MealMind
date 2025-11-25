package com.sai.mealmind.domain.usecase.scanner

import com.sai.mealmind.domain.model.Recipe
import com.sai.mealmind.domain.repository.IngredientScannerRepository
import javax.inject.Inject

class SuggestRecipesUseCase @Inject constructor(
    private val scannerRepository: IngredientScannerRepository
) {
    suspend operator fun invoke(ingredients: List<String>): Result<List<Recipe>> {
        return scannerRepository.suggestRecipes(ingredients)
    }
}
