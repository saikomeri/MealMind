package com.sai.mealmind.domain.repository

import com.sai.mealmind.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {
    suspend fun getRecipeById(id: String): Recipe?
    suspend fun searchRecipes(query: String): Result<List<Recipe>>
    suspend fun getRecipesByIngredients(ingredients: List<String>): Result<List<Recipe>>
    fun getFavoriteRecipes(): Flow<List<Recipe>>
    suspend fun toggleFavorite(recipeId: String)
    suspend fun saveRecipe(recipe: Recipe)
}
