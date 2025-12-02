package com.sai.mealmind.data.mapper

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sai.mealmind.data.local.entity.RecipeEntity
import com.sai.mealmind.data.remote.dto.SpoonacularRecipeDto
import com.sai.mealmind.domain.model.GroceryCategory
import com.sai.mealmind.domain.model.Ingredient
import com.sai.mealmind.domain.model.MealType
import com.sai.mealmind.domain.model.NutritionInfo
import com.sai.mealmind.domain.model.Recipe

object RecipeMapper {

    private val gson = Gson()

    fun entityToDomain(entity: RecipeEntity): Recipe {
        val ingredientType = object : TypeToken<List<Ingredient>>() {}.type
        val instructionType = object : TypeToken<List<String>>() {}.type
        val tagType = object : TypeToken<List<String>>() {}.type

        return Recipe(
            id = entity.id,
            title = entity.title,
            description = entity.description,
            imageUrl = entity.imageUrl,
            cookingTimeMinutes = entity.cookingTimeMinutes,
            prepTimeMinutes = entity.prepTimeMinutes,
            servings = entity.servings,
            difficulty = entity.difficulty,
            ingredients = try {
                gson.fromJson(entity.ingredientsJson, ingredientType) ?: emptyList()
            } catch (_: Exception) { emptyList() },
            instructions = try {
                gson.fromJson(entity.instructionsJson, instructionType) ?: emptyList()
            } catch (_: Exception) { emptyList() },
            nutritionInfo = try {
                gson.fromJson(entity.nutritionJson, NutritionInfo::class.java) ?: NutritionInfo()
            } catch (_: Exception) { NutritionInfo() },
            tags = try {
                gson.fromJson(entity.tagsJson, tagType) ?: emptyList()
            } catch (_: Exception) { emptyList() },
            isFavorite = entity.isFavorite,
            sourceUrl = entity.sourceUrl,
            mealType = try {
                MealType.valueOf(entity.mealType)
            } catch (_: Exception) { MealType.DINNER }
        )
    }

    fun domainToEntity(recipe: Recipe): RecipeEntity {
        return RecipeEntity(
            id = recipe.id,
            title = recipe.title,
            description = recipe.description,
            imageUrl = recipe.imageUrl,
            cookingTimeMinutes = recipe.cookingTimeMinutes,
            prepTimeMinutes = recipe.prepTimeMinutes,
            servings = recipe.servings,
            difficulty = recipe.difficulty,
            ingredientsJson = gson.toJson(recipe.ingredients),
            instructionsJson = gson.toJson(recipe.instructions),
            nutritionJson = gson.toJson(recipe.nutritionInfo),
            tagsJson = gson.toJson(recipe.tags),
            isFavorite = recipe.isFavorite,
            sourceUrl = recipe.sourceUrl,
            mealType = recipe.mealType.name
        )
    }

    fun spoonacularToDomain(dto: SpoonacularRecipeDto): Recipe {
        val ingredients = dto.extendedIngredients?.map { ing ->
            Ingredient(
                name = ing.name,
                amount = ing.amount,
                unit = ing.unit,
                category = GroceryCategory.fromIngredientName(ing.name)
            )
        } ?: emptyList()

        val instructions = dto.analyzedInstructions
            ?.flatMap { group -> group.steps?.map { it.step } ?: emptyList() }
            ?: emptyList()

        val nutrition = dto.nutrition?.nutrients?.let { nutrients ->
            NutritionInfo(
                calories = nutrients.findNutrient("Calories")?.toInt() ?: 0,
                protein = nutrients.findNutrient("Protein") ?: 0f,
                carbs = nutrients.findNutrient("Carbohydrates") ?: 0f,
                fat = nutrients.findNutrient("Fat") ?: 0f,
                fiber = nutrients.findNutrient("Fiber") ?: 0f,
                sugar = nutrients.findNutrient("Sugar") ?: 0f,
                sodium = nutrients.findNutrient("Sodium") ?: 0f
            )
        } ?: NutritionInfo()

        val tags = buildList {
            dto.dishTypes?.let { addAll(it) }
            if (dto.vegetarian) add("vegetarian")
            if (dto.vegan) add("vegan")
            if (dto.glutenFree) add("gluten-free")
            if (dto.dairyFree) add("dairy-free")
        }

        val mealType = when {
            dto.dishTypes?.any { it.contains("breakfast") } == true -> MealType.BREAKFAST
            dto.dishTypes?.any { it.contains("lunch") } == true -> MealType.LUNCH
            dto.dishTypes?.any { it.contains("snack") || it.contains("appetizer") } == true -> MealType.SNACK
            else -> MealType.DINNER
        }

        val difficulty = when {
            (dto.readyInMinutes) <= 20 -> "Easy"
            (dto.readyInMinutes) <= 45 -> "Medium"
            else -> "Hard"
        }

        return Recipe(
            id = dto.id.toString(),
            title = dto.title,
            description = dto.summary.replace(Regex("<[^>]*>"), "").take(200),
            imageUrl = dto.image,
            cookingTimeMinutes = dto.readyInMinutes - dto.preparationMinutes,
            prepTimeMinutes = dto.preparationMinutes,
            servings = dto.servings,
            difficulty = difficulty,
            ingredients = ingredients,
            instructions = instructions,
            nutritionInfo = nutrition,
            tags = tags,
            sourceUrl = dto.sourceUrl,
            mealType = mealType
        )
    }

    private fun List<com.sai.mealmind.data.remote.dto.SpoonacularNutrient>.findNutrient(
        name: String
    ): Float? = find { it.name.equals(name, ignoreCase = true) }?.amount
}
