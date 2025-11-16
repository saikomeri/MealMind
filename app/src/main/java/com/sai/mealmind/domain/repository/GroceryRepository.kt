package com.sai.mealmind.domain.repository

import com.sai.mealmind.domain.model.GroceryItem
import com.sai.mealmind.domain.model.MealPlan
import kotlinx.coroutines.flow.Flow

interface GroceryRepository {
    fun getGroceryItems(): Flow<List<GroceryItem>>
    suspend fun generateFromMealPlan(mealPlan: MealPlan): List<GroceryItem>
    suspend fun toggleItem(itemId: String)
    suspend fun clearCheckedItems()
    suspend fun clearAll()
    suspend fun saveGroceryItems(items: List<GroceryItem>)
    fun getShareableList(items: List<GroceryItem>): String
}
