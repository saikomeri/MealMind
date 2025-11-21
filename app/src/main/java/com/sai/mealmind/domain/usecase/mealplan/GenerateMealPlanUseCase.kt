package com.sai.mealmind.domain.usecase.mealplan

import com.sai.mealmind.domain.model.MealPlan
import com.sai.mealmind.domain.model.UserProfile
import com.sai.mealmind.domain.repository.MealPlanRepository
import javax.inject.Inject

class GenerateMealPlanUseCase @Inject constructor(
    private val mealPlanRepository: MealPlanRepository
) {
    suspend operator fun invoke(userProfile: UserProfile): Result<MealPlan> {
        return mealPlanRepository.generateMealPlan(userProfile)
    }
}
