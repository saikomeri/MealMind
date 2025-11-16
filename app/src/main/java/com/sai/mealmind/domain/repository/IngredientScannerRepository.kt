package com.sai.mealmind.domain.repository

import android.graphics.Bitmap
import com.sai.mealmind.domain.model.Recipe

interface IngredientScannerRepository {
    suspend fun scanImage(bitmap: Bitmap): Result<List<String>>
    suspend fun suggestRecipes(ingredients: List<String>): Result<List<Recipe>>
}
