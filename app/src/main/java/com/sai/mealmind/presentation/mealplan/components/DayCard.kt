package com.sai.mealmind.presentation.mealplan.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sai.mealmind.domain.model.DayPlan
import com.sai.mealmind.domain.model.MealType
import com.sai.mealmind.util.DateUtils

@Composable
fun DayCard(
    dayPlan: DayPlan,
    onRecipeClick: (String) -> Unit,
    onSwapMeal: (MealType) -> Unit,
    isSwapping: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = DateUtils.formatFullDisplay(dayPlan.date),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(4.dp))

        dayPlan.meals.forEach { (mealType, recipe) ->
            MealCard(
                mealType = mealType,
                recipe = recipe,
                onRecipeClick = {
                    recipe?.let { onRecipeClick(it.id) }
                },
                onSwap = { onSwapMeal(mealType) },
                isSwapping = isSwapping
            )
        }
    }
}
