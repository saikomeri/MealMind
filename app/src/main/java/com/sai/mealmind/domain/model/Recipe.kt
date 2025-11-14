package com.sai.mealmind.domain.model

data class Recipe(
    val id: String,
    val title: String,
    val description: String = "",
    val imageUrl: String = "",
    val cookingTimeMinutes: Int = 30,
    val prepTimeMinutes: Int = 15,
    val servings: Int = 4,
    val difficulty: String = "Medium",
    val ingredients: List<Ingredient> = emptyList(),
    val instructions: List<String> = emptyList(),
    val nutritionInfo: NutritionInfo = NutritionInfo(),
    val tags: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val sourceUrl: String = "",
    val mealType: MealType = MealType.DINNER
) {
    fun scaleServings(newServings: Int): Recipe {
        val factor = newServings.toFloat() / servings.toFloat()
        return copy(
            servings = newServings,
            ingredients = ingredients.map { it.copy(amount = it.amount * factor) },
            nutritionInfo = nutritionInfo.scale(factor)
        )
    }
}
