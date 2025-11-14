package com.sai.mealmind.domain.model

data class Ingredient(
    val name: String,
    val amount: Float,
    val unit: String,
    val category: GroceryCategory = GroceryCategory.OTHER
)
