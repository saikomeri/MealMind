package com.sai.mealmind.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sai.mealmind.data.local.dao.GroceryDao
import com.sai.mealmind.data.local.dao.MealPlanDao
import com.sai.mealmind.data.local.dao.RecipeDao
import com.sai.mealmind.data.local.entity.GroceryItemEntity
import com.sai.mealmind.data.local.entity.MealPlanEntity
import com.sai.mealmind.data.local.entity.RecipeEntity

@Database(
    entities = [
        MealPlanEntity::class,
        RecipeEntity::class,
        GroceryItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MealMindDatabase : RoomDatabase() {
    abstract fun mealPlanDao(): MealPlanDao
    abstract fun recipeDao(): RecipeDao
    abstract fun groceryDao(): GroceryDao

    companion object {
        const val DATABASE_NAME = "mealmind_db"
    }
}
