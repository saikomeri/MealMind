package com.sai.mealmind.domain.model

data class MealPlan(
    val id: String,
    val weekStartDate: String,
    val days: List<DayPlan> = emptyList(),
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val weeklyNutrition: NutritionInfo
        get() = days.map { it.totalNutrition }.fold(NutritionInfo()) { acc, info -> acc + info }

    val averageDailyNutrition: NutritionInfo
        get() = if (days.isNotEmpty()) weeklyNutrition.scale(1f / days.size) else NutritionInfo()

    val allRecipes: List<Recipe>
        get() = days.flatMap { day ->
            listOfNotNull(day.breakfast, day.lunch, day.dinner, day.snack)
        }

    val allIngredients: List<Ingredient>
        get() = allRecipes.flatMap { it.ingredients }
}
