package com.sai.mealmind.util

import com.sai.mealmind.domain.model.NutritionInfo

object NutritionCalculator {

    data class DailyTargets(
        val calories: Int = Constants.DEFAULT_DAILY_CALORIES,
        val protein: Float = Constants.DEFAULT_DAILY_PROTEIN,
        val carbs: Float = Constants.DEFAULT_DAILY_CARBS,
        val fat: Float = Constants.DEFAULT_DAILY_FAT,
        val fiber: Float = Constants.DEFAULT_DAILY_FIBER
    )

    fun calculateProgress(current: NutritionInfo, targets: DailyTargets = DailyTargets()): NutritionProgress {
        return NutritionProgress(
            caloriesPercent = (current.calories.toFloat() / targets.calories).coerceIn(0f, 1f),
            proteinPercent = (current.protein / targets.protein).coerceIn(0f, 1f),
            carbsPercent = (current.carbs / targets.carbs).coerceIn(0f, 1f),
            fatPercent = (current.fat / targets.fat).coerceIn(0f, 1f),
            fiberPercent = (current.fiber / targets.fiber).coerceIn(0f, 1f)
        )
    }

    fun calculateCalorieBreakdown(nutrition: NutritionInfo): CalorieBreakdown {
        val proteinCals = nutrition.protein * 4f
        val carbsCals = nutrition.carbs * 4f
        val fatCals = nutrition.fat * 9f
        val totalCals = proteinCals + carbsCals + fatCals

        return if (totalCals > 0) {
            CalorieBreakdown(
                proteinPercent = proteinCals / totalCals,
                carbsPercent = carbsCals / totalCals,
                fatPercent = fatCals / totalCals
            )
        } else {
            CalorieBreakdown()
        }
    }

    fun adjustTargetsForHousehold(targets: DailyTargets, householdSize: Int): DailyTargets {
        return targets.copy(
            calories = targets.calories * householdSize,
            protein = targets.protein * householdSize,
            carbs = targets.carbs * householdSize,
            fat = targets.fat * householdSize,
            fiber = targets.fiber * householdSize
        )
    }

    data class NutritionProgress(
        val caloriesPercent: Float = 0f,
        val proteinPercent: Float = 0f,
        val carbsPercent: Float = 0f,
        val fatPercent: Float = 0f,
        val fiberPercent: Float = 0f
    )

    data class CalorieBreakdown(
        val proteinPercent: Float = 0.33f,
        val carbsPercent: Float = 0.34f,
        val fatPercent: Float = 0.33f
    )
}
