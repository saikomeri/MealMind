package com.sai.mealmind.data.remote.dto

import com.google.gson.annotations.SerializedName

// Search response wrapper
data class SpoonacularSearchResponse(
    @SerializedName("results") val results: List<SpoonacularRecipeDto>? = null,
    @SerializedName("offset") val offset: Int = 0,
    @SerializedName("number") val number: Int = 10,
    @SerializedName("totalResults") val totalResults: Int = 0
)

// Recipe detail
data class SpoonacularRecipeDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String = "",
    @SerializedName("image") val image: String = "",
    @SerializedName("imageType") val imageType: String = "",
    @SerializedName("summary") val summary: String = "",
    @SerializedName("readyInMinutes") val readyInMinutes: Int = 30,
    @SerializedName("preparationMinutes") val preparationMinutes: Int = 15,
    @SerializedName("servings") val servings: Int = 4,
    @SerializedName("sourceUrl") val sourceUrl: String = "",
    @SerializedName("extendedIngredients") val extendedIngredients: List<SpoonacularIngredientDto>? = null,
    @SerializedName("analyzedInstructions") val analyzedInstructions: List<SpoonacularInstructionGroup>? = null,
    @SerializedName("nutrition") val nutrition: SpoonacularNutritionDto? = null,
    @SerializedName("vegetarian") val vegetarian: Boolean = false,
    @SerializedName("vegan") val vegan: Boolean = false,
    @SerializedName("glutenFree") val glutenFree: Boolean = false,
    @SerializedName("dairyFree") val dairyFree: Boolean = false,
    @SerializedName("dishTypes") val dishTypes: List<String>? = null
)

data class SpoonacularIngredientDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("amount") val amount: Float = 0f,
    @SerializedName("unit") val unit: String = "",
    @SerializedName("aisle") val aisle: String = ""
)

data class SpoonacularInstructionGroup(
    @SerializedName("name") val name: String = "",
    @SerializedName("steps") val steps: List<SpoonacularStep>? = null
)

data class SpoonacularStep(
    @SerializedName("number") val number: Int = 0,
    @SerializedName("step") val step: String = ""
)

data class SpoonacularNutritionDto(
    @SerializedName("nutrients") val nutrients: List<SpoonacularNutrient>? = null
)

data class SpoonacularNutrient(
    @SerializedName("name") val name: String = "",
    @SerializedName("amount") val amount: Float = 0f,
    @SerializedName("unit") val unit: String = ""
)

// Find by ingredients response
data class SpoonacularByIngredientDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String = "",
    @SerializedName("image") val image: String = "",
    @SerializedName("usedIngredientCount") val usedIngredientCount: Int = 0,
    @SerializedName("missedIngredientCount") val missedIngredientCount: Int = 0,
    @SerializedName("likes") val likes: Int = 0
)
