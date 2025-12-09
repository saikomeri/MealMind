package com.sai.mealmind.di

import android.content.Context
import androidx.room.Room
import com.sai.mealmind.data.local.MealMindDatabase
import com.sai.mealmind.data.local.dao.GroceryDao
import com.sai.mealmind.data.local.dao.MealPlanDao
import com.sai.mealmind.data.local.dao.RecipeDao
import com.sai.mealmind.data.local.preferences.UserPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MealMindDatabase {
        return Room.databaseBuilder(
            context,
            MealMindDatabase::class.java,
            MealMindDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideMealPlanDao(database: MealMindDatabase): MealPlanDao {
        return database.mealPlanDao()
    }

    @Provides
    @Singleton
    fun provideRecipeDao(database: MealMindDatabase): RecipeDao {
        return database.recipeDao()
    }

    @Provides
    @Singleton
    fun provideGroceryDao(database: MealMindDatabase): GroceryDao {
        return database.groceryDao()
    }

    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences {
        return UserPreferences(context)
    }
}
