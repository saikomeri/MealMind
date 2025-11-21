package com.sai.mealmind.domain.usecase.mealplan

import com.sai.mealmind.domain.model.MealType
import com.sai.mealmind.domain.model.Recipe
import com.sai.mealmind.domain.model.UserProfile
import com.sai.mealmind.domain.repository.MealPlanRepository
import javax.inject.Inject

class SwapMealUseCase @Inject constructor(
    private val mealPlanRepository: MealPlanRepository
) {
    suspend operator fun invoke(
        mealPlanId: String,
        dayIndex: Int,
        mealType: MealType,
        userProfile: UserProfile
    ): Result<Recipe> {
        return mealPlanRepository.swapMeal(mealPlanId, dayIndex, mealType, userProfile)
    }
}
