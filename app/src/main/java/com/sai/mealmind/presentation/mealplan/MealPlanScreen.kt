package com.sai.mealmind.presentation.mealplan

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sai.mealmind.presentation.common.EmptyState
import com.sai.mealmind.presentation.common.NutritionChips
import com.sai.mealmind.presentation.mealplan.components.DayCard
import com.sai.mealmind.util.DateUtils

@Composable
fun MealPlanScreen(
    onNavigateToRecipe: (String) -> Unit,
    viewModel: MealPlanViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Meal Plan",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (uiState.weekLabel.isNotEmpty()) {
                    Text(
                        text = uiState.weekLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (uiState.mealPlan != null) {
                // Day Tabs
                ScrollableTabRow(
                    selectedTabIndex = uiState.selectedDayIndex,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary,
                    edgePadding = 16.dp,
                    divider = {}
                ) {
                    uiState.dayLabels.forEachIndexed { index, label ->
                        val isToday = uiState.mealPlan?.days?.getOrNull(index)?.let {
                            DateUtils.isToday(it.date)
                        } ?: false

                        Tab(
                            selected = uiState.selectedDayIndex == index,
                            onClick = { viewModel.selectDay(index) },
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(vertical = 12.dp, horizontal = 8.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .then(
                                        if (uiState.selectedDayIndex == index) {
                                            Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (uiState.selectedDayIndex == index) FontWeight.Bold else FontWeight.Normal,
                                    color = if (uiState.selectedDayIndex == index) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                if (isToday) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }
                        }
                    }
                }

                // Day content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    uiState.selectedDay?.let { dayPlan ->
                        // Nutrition chips for the day
                        NutritionChips(
                            nutritionInfo = dayPlan.totalNutrition,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        DayCard(
                            dayPlan = dayPlan,
                            onRecipeClick = onNavigateToRecipe,
                            onSwapMeal = { mealType ->
                                viewModel.swapMeal(uiState.selectedDayIndex, mealType)
                            },
                            isSwapping = uiState.isSwapping
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            } else if (!uiState.isLoading) {
                EmptyState(
                    icon = Icons.Default.CalendarMonth,
                    title = "No meal plan",
                    subtitle = "Generate an AI-powered weekly meal plan tailored to your preferences.",
                    actionLabel = if (uiState.isGenerating) null else "Generate Meal Plan",
                    onAction = if (uiState.isGenerating) null else viewModel::generateMealPlan
                )

                if (uiState.isGenerating) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Creating your meal plan...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Regenerate FAB when plan exists
        if (uiState.mealPlan != null && !uiState.isGenerating) {
            Button(
                onClick = viewModel::generateMealPlan,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Regenerate")
            }
        }

        // Error snackbar
        AnimatedVisibility(
            visible = uiState.error != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            uiState.error?.let { error ->
                Snackbar(
                    action = {
                        TextButton(onClick = viewModel::clearError) {
                            Text("Dismiss")
                        }
                    }
                ) {
                    Text(error)
                }
            }
        }
    }
}
