package com.sai.mealmind.data.remote

import com.sai.mealmind.data.remote.dto.SpoonacularByIngredientDto
import com.sai.mealmind.data.remote.dto.SpoonacularRecipeDto
import com.sai.mealmind.data.remote.dto.SpoonacularSearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SpoonacularApiService {

    @GET("recipes/complexSearch")
    suspend fun searchRecipes(
        @Query("apiKey") apiKey: String,
        @Query("query") query: String,
        @Query("number") number: Int = 10,
        @Query("addRecipeInformation") addRecipeInfo: Boolean = true,
        @Query("addRecipeNutrition") addNutrition: Boolean = true,
        @Query("fillIngredients") fillIngredients: Boolean = true
    ): SpoonacularSearchResponse

    @GET("recipes/{id}/information")
    suspend fun getRecipeInformation(
        @Path("id") id: Int,
        @Query("apiKey") apiKey: String,
        @Query("includeNutrition") includeNutrition: Boolean = true
    ): SpoonacularRecipeDto

    @GET("recipes/findByIngredients")
    suspend fun findByIngredients(
        @Query("apiKey") apiKey: String,
        @Query("ingredients") ingredients: String,
        @Query("number") number: Int = 10,
        @Query("ranking") ranking: Int = 1,
        @Query("ignorePantry") ignorePantry: Boolean = true
    ): List<SpoonacularByIngredientDto>
}
