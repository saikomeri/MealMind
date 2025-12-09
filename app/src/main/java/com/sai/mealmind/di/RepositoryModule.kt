package com.sai.mealmind.di

import com.sai.mealmind.data.repository.GroceryRepositoryImpl
import com.sai.mealmind.data.repository.IngredientScannerRepositoryImpl
import com.sai.mealmind.data.repository.MealPlanRepositoryImpl
import com.sai.mealmind.data.repository.RecipeRepositoryImpl
import com.sai.mealmind.domain.repository.GroceryRepository
import com.sai.mealmind.domain.repository.IngredientScannerRepository
import com.sai.mealmind.domain.repository.MealPlanRepository
import com.sai.mealmind.domain.repository.RecipeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMealPlanRepository(impl: MealPlanRepositoryImpl): MealPlanRepository

    @Binds
    @Singleton
    abstract fun bindRecipeRepository(impl: RecipeRepositoryImpl): RecipeRepository

    @Binds
    @Singleton
    abstract fun bindGroceryRepository(impl: GroceryRepositoryImpl): GroceryRepository

    @Binds
    @Singleton
    abstract fun bindIngredientScannerRepository(impl: IngredientScannerRepositoryImpl): IngredientScannerRepository
}
