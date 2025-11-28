package com.sai.mealmind.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String = "",
    val imageUrl: String = "",
    val cookingTimeMinutes: Int = 30,
    val prepTimeMinutes: Int = 15,
    val servings: Int = 4,
    val difficulty: String = "Medium",
    val ingredientsJson: String = "[]",
    val instructionsJson: String = "[]",
    val nutritionJson: String = "{}",
    val tagsJson: String = "[]",
    val isFavorite: Boolean = false,
    val sourceUrl: String = "",
    val mealType: String = "DINNER",
    val createdAt: Long = System.currentTimeMillis()
)
