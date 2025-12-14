package com.sai.mealmind.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sai.mealmind.presentation.dashboard.DashboardScreen
import com.sai.mealmind.presentation.grocery.GroceryListScreen
import com.sai.mealmind.presentation.mealplan.MealPlanScreen
import com.sai.mealmind.presentation.onboarding.OnboardingScreen
import com.sai.mealmind.presentation.recipe.RecipeDetailScreen
import com.sai.mealmind.presentation.scanner.ScannerScreen
import com.sai.mealmind.presentation.settings.SettingsScreen
import com.sai.mealmind.util.Constants

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToMealPlan = {
                    navController.navigate(Screen.MealPlan.route)
                },
                onNavigateToRecipe = { recipeId ->
                    navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                },
                onNavigateToGrocery = {
                    navController.navigate(Screen.GroceryList.route)
                },
                onNavigateToScanner = {
                    navController.navigate(Screen.Scanner.route)
                }
            )
        }

        composable(Screen.MealPlan.route) {
            MealPlanScreen(
                onNavigateToRecipe = { recipeId ->
                    navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                }
            )
        }

        composable(
            route = Screen.RecipeDetail.route,
            arguments = listOf(
                navArgument(Constants.ARG_RECIPE_ID) { type = NavType.StringType }
            )
        ) {
            RecipeDetailScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.GroceryList.route) {
            GroceryListScreen()
        }

        composable(Screen.Scanner.route) {
            ScannerScreen(
                onNavigateToRecipe = { recipeId ->
                    navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen()
        }
    }
}
