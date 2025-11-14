package com.sai.mealmind.domain.model

data class NutritionInfo(
    val calories: Int = 0,
    val protein: Float = 0f,
    val carbs: Float = 0f,
    val fat: Float = 0f,
    val fiber: Float = 0f,
    val sugar: Float = 0f,
    val sodium: Float = 0f
) {
    operator fun plus(other: NutritionInfo): NutritionInfo = NutritionInfo(
        calories = this.calories + other.calories,
        protein = this.protein + other.protein,
        carbs = this.carbs + other.carbs,
        fat = this.fat + other.fat,
        fiber = this.fiber + other.fiber,
        sugar = this.sugar + other.sugar,
        sodium = this.sodium + other.sodium
    )

    fun scale(factor: Float): NutritionInfo = NutritionInfo(
        calories = (this.calories * factor).toInt(),
        protein = this.protein * factor,
        carbs = this.carbs * factor,
        fat = this.fat * factor,
        fiber = this.fiber * factor,
        sugar = this.sugar * factor,
        sodium = this.sodium * factor
    )
}
