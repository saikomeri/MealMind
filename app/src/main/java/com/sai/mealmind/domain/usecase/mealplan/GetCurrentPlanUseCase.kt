package com.sai.mealmind.domain.usecase.mealplan

import com.sai.mealmind.domain.model.MealPlan
import com.sai.mealmind.domain.repository.MealPlanRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCurrentPlanUseCase @Inject constructor(
    private val mealPlanRepository: MealPlanRepository
) {
    operator fun invoke(): Flow<MealPlan?> {
        return mealPlanRepository.getCurrentMealPlan()
    }
}
