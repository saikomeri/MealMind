package com.sai.mealmind.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sai.mealmind.data.local.entity.MealPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealPlanDao {

    @Query("SELECT * FROM meal_plans WHERE isCurrent = 1 LIMIT 1")
    fun getCurrentMealPlan(): Flow<MealPlanEntity?>

    @Query("SELECT * FROM meal_plans WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getSavedMealPlans(): Flow<List<MealPlanEntity>>

    @Query("SELECT * FROM meal_plans ORDER BY createdAt DESC")
    fun getAllMealPlans(): Flow<List<MealPlanEntity>>

    @Query("SELECT * FROM meal_plans WHERE id = :id")
    suspend fun getMealPlanById(id: String): MealPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlan(mealPlan: MealPlanEntity)

    @Update
    suspend fun updateMealPlan(mealPlan: MealPlanEntity)

    @Query("UPDATE meal_plans SET isCurrent = 0")
    suspend fun clearCurrentPlan()

    @Query("UPDATE meal_plans SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: String)

    @Query("DELETE FROM meal_plans WHERE id = :id")
    suspend fun deleteMealPlan(id: String)

    @Query("DELETE FROM meal_plans")
    suspend fun deleteAll()
}
