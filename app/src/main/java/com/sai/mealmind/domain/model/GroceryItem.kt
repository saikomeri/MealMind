package com.sai.mealmind.domain.model

data class GroceryItem(
    val id: String,
    val name: String,
    val amount: Float,
    val unit: String,
    val category: GroceryCategory,
    val estimatedPrice: Float = 0f,
    val isChecked: Boolean = false,
    val mealPlanId: String = ""
)
