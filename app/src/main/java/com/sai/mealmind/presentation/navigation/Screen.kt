package com.sai.mealmind.presentation.navigation

import com.sai.mealmind.util.Constants

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Dashboard : Screen("dashboard")
    data object MealPlan : Screen("meal_plan")
    data object RecipeDetail : Screen("recipe_detail/{${Constants.ARG_RECIPE_ID}}") {
        fun createRoute(recipeId: String) = "recipe_detail/$recipeId"
    }
    data object GroceryList : Screen("grocery_list")
    data object Scanner : Screen("scanner")
    data object Settings : Screen("settings")
}
