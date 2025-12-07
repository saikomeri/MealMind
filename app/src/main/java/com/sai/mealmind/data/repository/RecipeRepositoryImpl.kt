package com.sai.mealmind.data.repository

import com.sai.mealmind.BuildConfig
import com.sai.mealmind.data.local.dao.RecipeDao
import com.sai.mealmind.data.mapper.RecipeMapper
import com.sai.mealmind.data.remote.SpoonacularApiService
import com.sai.mealmind.domain.model.Recipe
import com.sai.mealmind.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeRepositoryImpl @Inject constructor(
    private val recipeDao: RecipeDao,
    private val spoonacularApiService: SpoonacularApiService
) : RecipeRepository {

    override suspend fun getRecipeById(id: String): Recipe? {
        // Try local first
        val localRecipe = recipeDao.getRecipeById(id)
        if (localRecipe != null) {
            return RecipeMapper.entityToDomain(localRecipe)
        }

        // Try remote if ID is numeric (Spoonacular ID)
        return try {
            val numericId = id.toIntOrNull() ?: return null
            val dto = spoonacularApiService.getRecipeInformation(
                id = numericId,
                apiKey = BuildConfig.SPOONACULAR_API_KEY
            )
            val recipe = RecipeMapper.spoonacularToDomain(dto)
            recipeDao.insertRecipe(RecipeMapper.domainToEntity(recipe))
            recipe
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun searchRecipes(query: String): Result<List<Recipe>> {
        return try {
            val response = spoonacularApiService.searchRecipes(
                apiKey = BuildConfig.SPOONACULAR_API_KEY,
                query = query
            )
            val recipes = response.results?.map { RecipeMapper.spoonacularToDomain(it) } ?: emptyList()

            // Cache results locally
            recipes.forEach { recipe ->
                recipeDao.insertRecipe(RecipeMapper.domainToEntity(recipe))
            }

            Result.success(recipes)
        } catch (e: Exception) {
            // Fall back to local search
            try {
                val localResults = recipeDao.searchRecipes(query)
                Result.success(localResults.map { RecipeMapper.entityToDomain(it) })
            } catch (_: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getRecipesByIngredients(ingredients: List<String>): Result<List<Recipe>> {
        return try {
            val ingredientString = ingredients.joinToString(",")
            val results = spoonacularApiService.findByIngredients(
                apiKey = BuildConfig.SPOONACULAR_API_KEY,
                ingredients = ingredientString
            )

            // Fetch full details for each result
            val recipes = results.mapNotNull { byIngredient ->
                try {
                    val dto = spoonacularApiService.getRecipeInformation(
                        id = byIngredient.id,
                        apiKey = BuildConfig.SPOONACULAR_API_KEY
                    )
                    RecipeMapper.spoonacularToDomain(dto)
                } catch (_: Exception) {
                    null
                }
            }

            Result.success(recipes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getFavoriteRecipes(): Flow<List<Recipe>> {
        return recipeDao.getFavoriteRecipes().map { entities ->
            entities.map { RecipeMapper.entityToDomain(it) }
        }
    }

    override suspend fun toggleFavorite(recipeId: String) {
        recipeDao.toggleFavorite(recipeId)
    }

    override suspend fun saveRecipe(recipe: Recipe) {
        recipeDao.insertRecipe(RecipeMapper.domainToEntity(recipe))
    }
}
