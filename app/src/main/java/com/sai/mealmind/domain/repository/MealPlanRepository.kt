package com.sai.mealmind.domain.repository

import com.sai.mealmind.domain.model.MealPlan
import com.sai.mealmind.domain.model.MealType
import com.sai.mealmind.domain.model.Recipe
import com.sai.mealmind.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface MealPlanRepository {
    fun getCurrentMealPlan(): Flow<MealPlan?>
    fun getSavedMealPlans(): Flow<List<MealPlan>>
    suspend fun generateMealPlan(userProfile: UserProfile): Result<MealPlan>
    suspend fun swapMeal(mealPlanId: String, dayIndex: Int, mealType: MealType, userProfile: UserProfile): Result<Recipe>
    suspend fun saveMealPlan(mealPlan: MealPlan)
    suspend fun deleteMealPlan(mealPlanId: String)
    suspend fun toggleFavorite(mealPlanId: String)
}
