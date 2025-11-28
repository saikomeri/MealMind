package com.sai.mealmind.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grocery_items")
data class GroceryItemEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val amount: Float,
    val unit: String,
    val category: String,
    val estimatedPrice: Float = 0f,
    val isChecked: Boolean = false,
    val mealPlanId: String = ""
)
