package com.sai.mealmind.data.repository

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.sai.mealmind.BuildConfig
import com.sai.mealmind.data.mapper.MealPlanMapper
import com.sai.mealmind.data.remote.GeminiApiService
import com.sai.mealmind.data.remote.dto.buildGeminiRequest
import com.sai.mealmind.data.remote.dto.extractJson
import com.sai.mealmind.domain.model.Recipe
import com.sai.mealmind.domain.repository.IngredientScannerRepository
import com.sai.mealmind.util.Constants
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class IngredientScannerRepositoryImpl @Inject constructor(
    private val geminiApiService: GeminiApiService
) : IngredientScannerRepository {

    private val foodKeywords = setOf(
        "food", "fruit", "vegetable", "meat", "dairy", "produce", "ingredient",
        "apple", "banana", "orange", "tomato", "carrot", "onion", "chicken",
        "beef", "fish", "egg", "milk", "cheese", "bread", "lettuce", "pepper",
        "potato", "rice", "pasta", "mushroom", "broccoli", "spinach", "garlic",
        "lemon", "lime", "avocado", "cucumber", "celery", "corn", "berry",
        "grape", "mango", "pineapple", "shrimp", "salmon", "tuna", "pork",
        "turkey", "ham", "bacon", "sausage", "butter", "yogurt", "cream"
    )

    override suspend fun scanImage(bitmap: Bitmap): Result<List<String>> {
        return try {
            val labels = detectLabels(bitmap)
            val foodLabels = labels
                .filter { label ->
                    foodKeywords.any { keyword ->
                        label.lowercase().contains(keyword)
                    }
                }
                .distinct()
                .take(Constants.MAX_SCAN_LABELS)

            if (foodLabels.isEmpty()) {
                // Fall back to all labels that could be food-related
                val allLabels = labels.take(Constants.MAX_SCAN_LABELS)
                Result.success(allLabels)
            } else {
                Result.success(foodLabels)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun suggestRecipes(ingredients: List<String>): Result<List<Recipe>> {
        return try {
            val prompt = String.format(
                Constants.SUGGEST_RECIPES_PROMPT,
                ingredients.joinToString(", ")
            )

            val response = geminiApiService.generateContent(
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = buildGeminiRequest(prompt)
            )

            val json = response.extractJson()
                ?: return Result.failure(Exception("Failed to parse recipes from AI response"))

            val recipes = MealPlanMapper.geminiJsonToRecipeList(json)
            Result.success(recipes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun detectLabels(bitmap: Bitmap): List<String> =
        suspendCancellableCoroutine { continuation ->
            val image = InputImage.fromBitmap(bitmap, 0)
            val options = ImageLabelerOptions.Builder()
                .setConfidenceThreshold(Constants.MIN_CONFIDENCE_THRESHOLD)
                .build()
            val labeler = ImageLabeling.getClient(options)

            labeler.process(image)
                .addOnSuccessListener { labels ->
                    val labelTexts = labels.map { it.text }
                    continuation.resume(labelTexts)
                }
                .addOnFailureListener { e ->
                    continuation.resume(emptyList())
                }
        }
}
