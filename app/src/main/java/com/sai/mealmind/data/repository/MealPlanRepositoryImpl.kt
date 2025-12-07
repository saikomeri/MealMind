package com.sai.mealmind.data.repository

import com.sai.mealmind.BuildConfig
import com.sai.mealmind.data.local.dao.MealPlanDao
import com.sai.mealmind.data.local.dao.RecipeDao
import com.sai.mealmind.data.mapper.MealPlanMapper
import com.sai.mealmind.data.mapper.RecipeMapper
import com.sai.mealmind.data.remote.GeminiApiService
import com.sai.mealmind.data.remote.dto.buildGeminiRequest
import com.sai.mealmind.data.remote.dto.extractJson
import com.sai.mealmind.domain.model.MealPlan
import com.sai.mealmind.domain.model.MealType
import com.sai.mealmind.domain.model.Recipe
import com.sai.mealmind.domain.model.UserProfile
import com.sai.mealmind.domain.repository.MealPlanRepository
import com.sai.mealmind.util.Constants
import com.sai.mealmind.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealPlanRepositoryImpl @Inject constructor(
    private val mealPlanDao: MealPlanDao,
    private val recipeDao: RecipeDao,
    private val geminiApiService: GeminiApiService
) : MealPlanRepository {

    override fun getCurrentMealPlan(): Flow<MealPlan?> {
        return mealPlanDao.getCurrentMealPlan().map { entity ->
            entity?.let { MealPlanMapper.entityToDomain(it) }
        }
    }

    override fun getSavedMealPlans(): Flow<List<MealPlan>> {
        return mealPlanDao.getSavedMealPlans().map { entities ->
            entities.map { MealPlanMapper.entityToDomain(it) }
        }
    }

    override suspend fun generateMealPlan(userProfile: UserProfile): Result<MealPlan> {
        return try {
            val prompt = String.format(
                Constants.MEAL_PLAN_PROMPT,
                userProfile.dietaryPreferences.joinToString(", ") { it.displayName },
                userProfile.allergies.joinToString(", ") { it.displayName }.ifEmpty { "None" },
                userProfile.householdSize,
                "%.0f".format(userProfile.weeklyBudgetMin),
                "%.0f".format(userProfile.weeklyBudgetMax),
                userProfile.cookingSkill.displayName
            )

            val response = geminiApiService.generateContent(
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = buildGeminiRequest(prompt)
            )

            val json = response.extractJson()
                ?: return Result.failure(Exception("Failed to parse meal plan from AI response"))

            val weekStart = DateUtils.currentWeekStartString()
            val mealPlan = MealPlanMapper.geminiJsonToMealPlan(json, weekStart)

            // Save all recipes to local database
            mealPlan.allRecipes.forEach { recipe ->
                recipeDao.insertRecipe(RecipeMapper.domainToEntity(recipe))
            }

            // Save as current plan
            mealPlanDao.clearCurrentPlan()
            mealPlanDao.insertMealPlan(MealPlanMapper.domainToEntity(mealPlan, isCurrent = true))

            Result.success(mealPlan)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun swapMeal(
        mealPlanId: String,
        dayIndex: Int,
        mealType: MealType,
        userProfile: UserProfile
    ): Result<Recipe> {
        return try {
            val prompt = String.format(
                Constants.SWAP_MEAL_PROMPT,
                mealType.displayName.lowercase(),
                userProfile.dietaryPreferences.joinToString(", ") { it.displayName },
                userProfile.allergies.joinToString(", ") { it.displayName }.ifEmpty { "None" },
                userProfile.cookingSkill.displayName,
                userProfile.householdSize
            )

            val response = geminiApiService.generateContent(
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = buildGeminiRequest(prompt)
            )

            val json = response.extractJson()
                ?: return Result.failure(Exception("Failed to parse recipe from AI response"))

            val newRecipe = MealPlanMapper.geminiJsonToRecipe(json, mealType)

            // Save new recipe
            recipeDao.insertRecipe(RecipeMapper.domainToEntity(newRecipe))

            // Update the meal plan entity
            val entity = mealPlanDao.getMealPlanById(mealPlanId)
            if (entity != null) {
                val mealPlan = MealPlanMapper.entityToDomain(entity)
                val updatedDays = mealPlan.days.toMutableList()
                if (dayIndex in updatedDays.indices) {
                    val day = updatedDays[dayIndex]
                    updatedDays[dayIndex] = when (mealType) {
                        MealType.BREAKFAST -> day.copy(breakfast = newRecipe)
                        MealType.LUNCH -> day.copy(lunch = newRecipe)
                        MealType.DINNER -> day.copy(dinner = newRecipe)
                        MealType.SNACK -> day.copy(snack = newRecipe)
                    }
                }
                val updatedPlan = mealPlan.copy(days = updatedDays)
                mealPlanDao.updateMealPlan(MealPlanMapper.domainToEntity(updatedPlan, entity.isCurrent))
            }

            Result.success(newRecipe)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveMealPlan(mealPlan: MealPlan) {
        mealPlanDao.insertMealPlan(MealPlanMapper.domainToEntity(mealPlan))
    }

    override suspend fun deleteMealPlan(mealPlanId: String) {
        mealPlanDao.deleteMealPlan(mealPlanId)
    }

    override suspend fun toggleFavorite(mealPlanId: String) {
        mealPlanDao.toggleFavorite(mealPlanId)
    }
}
