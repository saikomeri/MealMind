package com.sai.mealmind.domain.usecase.grocery

import com.sai.mealmind.domain.model.GroceryItem
import com.sai.mealmind.domain.model.MealPlan
import com.sai.mealmind.domain.repository.GroceryRepository
import javax.inject.Inject

class GenerateGroceryListUseCase @Inject constructor(
    private val groceryRepository: GroceryRepository
) {
    suspend operator fun invoke(mealPlan: MealPlan): List<GroceryItem> {
        val items = groceryRepository.generateFromMealPlan(mealPlan)
        groceryRepository.saveGroceryItems(items)
        return items
    }
}
