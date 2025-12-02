package com.sai.mealmind.data.mapper

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.sai.mealmind.data.local.entity.MealPlanEntity
import com.sai.mealmind.domain.model.DayPlan
import com.sai.mealmind.domain.model.GroceryCategory
import com.sai.mealmind.domain.model.Ingredient
import com.sai.mealmind.domain.model.MealPlan
import com.sai.mealmind.domain.model.MealType
import com.sai.mealmind.domain.model.NutritionInfo
import com.sai.mealmind.domain.model.Recipe
import com.sai.mealmind.util.DateUtils
import java.util.UUID

object MealPlanMapper {

    private val gson = Gson()

    fun entityToDomain(entity: MealPlanEntity): MealPlan {
        val days = try {
            parseDaysJson(entity.daysJson)
        } catch (_: Exception) {
            emptyList()
        }

        return MealPlan(
            id = entity.id,
            weekStartDate = entity.weekStartDate,
            days = days,
            isFavorite = entity.isFavorite,
            createdAt = entity.createdAt
        )
    }

    fun domainToEntity(mealPlan: MealPlan, isCurrent: Boolean = false): MealPlanEntity {
        return MealPlanEntity(
            id = mealPlan.id,
            weekStartDate = mealPlan.weekStartDate,
            daysJson = gson.toJson(mealPlan.days.map { dayToPlanMap(it) }),
            isFavorite = mealPlan.isFavorite,
            isCurrent = isCurrent,
            createdAt = mealPlan.createdAt
        )
    }

    fun geminiJsonToMealPlan(json: String, weekStartDate: String): MealPlan {
        val root = JsonParser.parseString(json).asJsonObject
        val daysArray = root.getAsJsonArray("days")
        val dates = DateUtils.weekDates(weekStartDate)

        val days = daysArray.mapIndexed { index, dayElement ->
            val dayObj = dayElement.asJsonObject
            val date = dates.getOrElse(index) { "" }
            DayPlan(
                dayOfWeek = dayObj.get("dayOfWeek")?.asString ?: DateUtils.daysOfWeek().getOrElse(index) { "" },
                date = date,
                breakfast = dayObj.getAsJsonObject("breakfast")?.let { parseRecipe(it, MealType.BREAKFAST) },
                lunch = dayObj.getAsJsonObject("lunch")?.let { parseRecipe(it, MealType.LUNCH) },
                dinner = dayObj.getAsJsonObject("dinner")?.let { parseRecipe(it, MealType.DINNER) },
                snack = dayObj.getAsJsonObject("snack")?.let { parseRecipe(it, MealType.SNACK) }
            )
        }

        return MealPlan(
            id = UUID.randomUUID().toString(),
            weekStartDate = weekStartDate,
            days = days
        )
    }

    fun geminiJsonToRecipe(json: String, mealType: MealType): Recipe {
        val obj = JsonParser.parseString(json).asJsonObject
        return parseRecipe(obj, mealType)
    }

    fun geminiJsonToRecipeList(json: String): List<Recipe> {
        val array = JsonParser.parseString(json).asJsonArray
        return array.map { parseRecipe(it.asJsonObject, MealType.DINNER) }
    }

    private fun parseRecipe(obj: com.google.gson.JsonObject, mealType: MealType): Recipe {
        val ingredients = obj.getAsJsonArray("ingredients")?.map { ingEl ->
            val ingObj = ingEl.asJsonObject
            Ingredient(
                name = ingObj.get("name")?.asString ?: "",
                amount = ingObj.get("amount")?.asFloat ?: 0f,
                unit = ingObj.get("unit")?.asString ?: "",
                category = GroceryCategory.fromIngredientName(ingObj.get("name")?.asString ?: "")
            )
        } ?: emptyList()

        val instructions = obj.getAsJsonArray("instructions")?.map { it.asString } ?: emptyList()

        val nutritionObj = obj.getAsJsonObject("nutrition")
        val nutrition = if (nutritionObj != null) {
            NutritionInfo(
                calories = nutritionObj.get("calories")?.asInt ?: 0,
                protein = nutritionObj.get("protein")?.asFloat ?: 0f,
                carbs = nutritionObj.get("carbs")?.asFloat ?: 0f,
                fat = nutritionObj.get("fat")?.asFloat ?: 0f,
                fiber = nutritionObj.get("fiber")?.asFloat ?: 0f
            )
        } else {
            NutritionInfo()
        }

        val difficulty = obj.get("difficulty")?.asString ?: "Medium"

        return Recipe(
            id = UUID.randomUUID().toString(),
            title = obj.get("title")?.asString ?: "Untitled",
            description = obj.get("description")?.asString ?: "",
            cookingTimeMinutes = obj.get("cookingTimeMinutes")?.asInt ?: 30,
            prepTimeMinutes = obj.get("prepTimeMinutes")?.asInt ?: 15,
            servings = obj.get("servings")?.asInt ?: 4,
            difficulty = difficulty,
            ingredients = ingredients,
            instructions = instructions,
            nutritionInfo = nutrition,
            mealType = mealType
        )
    }

    private fun parseDaysJson(json: String): List<DayPlan> {
        val array = JsonParser.parseString(json).asJsonArray
        return array.map { dayEl ->
            val dayObj = dayEl.asJsonObject
            DayPlan(
                dayOfWeek = dayObj.get("dayOfWeek")?.asString ?: "",
                date = dayObj.get("date")?.asString ?: "",
                breakfast = dayObj.getAsJsonObject("breakfast")?.let { parseRecipe(it, MealType.BREAKFAST) },
                lunch = dayObj.getAsJsonObject("lunch")?.let { parseRecipe(it, MealType.LUNCH) },
                dinner = dayObj.getAsJsonObject("dinner")?.let { parseRecipe(it, MealType.DINNER) },
                snack = dayObj.getAsJsonObject("snack")?.let { parseRecipe(it, MealType.SNACK) }
            )
        }
    }

    private fun dayToPlanMap(dayPlan: DayPlan): Map<String, Any?> {
        return mapOf(
            "dayOfWeek" to dayPlan.dayOfWeek,
            "date" to dayPlan.date,
            "breakfast" to dayPlan.breakfast?.let { recipeToMap(it) },
            "lunch" to dayPlan.lunch?.let { recipeToMap(it) },
            "dinner" to dayPlan.dinner?.let { recipeToMap(it) },
            "snack" to dayPlan.snack?.let { recipeToMap(it) }
        )
    }

    private fun recipeToMap(recipe: Recipe): Map<String, Any?> {
        return mapOf(
            "title" to recipe.title,
            "description" to recipe.description,
            "cookingTimeMinutes" to recipe.cookingTimeMinutes,
            "prepTimeMinutes" to recipe.prepTimeMinutes,
            "servings" to recipe.servings,
            "difficulty" to recipe.difficulty,
            "ingredients" to recipe.ingredients.map { mapOf("name" to it.name, "amount" to it.amount, "unit" to it.unit) },
            "instructions" to recipe.instructions,
            "nutrition" to mapOf(
                "calories" to recipe.nutritionInfo.calories,
                "protein" to recipe.nutritionInfo.protein,
                "carbs" to recipe.nutritionInfo.carbs,
                "fat" to recipe.nutritionInfo.fat,
                "fiber" to recipe.nutritionInfo.fiber
            )
        )
    }
}
