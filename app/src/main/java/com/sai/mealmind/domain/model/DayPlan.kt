package com.sai.mealmind.domain.model

data class DayPlan(
    val dayOfWeek: String,
    val date: String,
    val breakfast: Recipe? = null,
    val lunch: Recipe? = null,
    val dinner: Recipe? = null,
    val snack: Recipe? = null
) {
    val totalNutrition: NutritionInfo
        get() = listOfNotNull(
            breakfast?.nutritionInfo,
            lunch?.nutritionInfo,
            dinner?.nutritionInfo,
            snack?.nutritionInfo
        ).fold(NutritionInfo()) { acc, info -> acc + info }

    val meals: List<Pair<MealType, Recipe?>>
        get() = listOf(
            MealType.BREAKFAST to breakfast,
            MealType.LUNCH to lunch,
            MealType.DINNER to dinner,
            MealType.SNACK to snack
        )
}
