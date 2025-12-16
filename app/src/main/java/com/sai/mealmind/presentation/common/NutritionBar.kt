package com.sai.mealmind.presentation.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sai.mealmind.domain.model.NutritionInfo
import com.sai.mealmind.presentation.theme.CalorieOrange
import com.sai.mealmind.presentation.theme.CarbsYellow
import com.sai.mealmind.presentation.theme.FatRed
import com.sai.mealmind.presentation.theme.FiberGreen
import com.sai.mealmind.presentation.theme.ProteinBlue
import com.sai.mealmind.util.NutritionCalculator

@Composable
fun NutritionBar(
    label: String,
    currentValue: Float,
    targetValue: Float,
    color: Color,
    unit: String = "g",
    modifier: Modifier = Modifier
) {
    var targetProgress by remember { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 800),
        label = "progress"
    )

    LaunchedEffect(currentValue, targetValue) {
        targetProgress = if (targetValue > 0) {
            (currentValue / targetValue).coerceIn(0f, 1f)
        } else 0f
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (unit == "kcal") {
                    "${currentValue.toInt()} / ${targetValue.toInt()} $unit"
                } else {
                    "${"%.1f".format(currentValue)} / ${"%.0f".format(targetValue)}$unit"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color.copy(alpha = 0.15f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun NutritionSummaryCard(
    nutritionInfo: NutritionInfo,
    targets: NutritionCalculator.DailyTargets = NutritionCalculator.DailyTargets(),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NutritionBar(
            label = "Calories",
            currentValue = nutritionInfo.calories.toFloat(),
            targetValue = targets.calories.toFloat(),
            color = CalorieOrange,
            unit = "kcal"
        )
        NutritionBar(
            label = "Protein",
            currentValue = nutritionInfo.protein,
            targetValue = targets.protein,
            color = ProteinBlue
        )
        NutritionBar(
            label = "Carbs",
            currentValue = nutritionInfo.carbs,
            targetValue = targets.carbs,
            color = CarbsYellow
        )
        NutritionBar(
            label = "Fat",
            currentValue = nutritionInfo.fat,
            targetValue = targets.fat,
            color = FatRed
        )
        NutritionBar(
            label = "Fiber",
            currentValue = nutritionInfo.fiber,
            targetValue = targets.fiber,
            color = FiberGreen
        )
    }
}

@Composable
fun NutritionChips(
    nutritionInfo: NutritionInfo,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        NutritionChip(label = "Cal", value = "${nutritionInfo.calories}", color = CalorieOrange)
        NutritionChip(label = "Protein", value = "${"%.0f".format(nutritionInfo.protein)}g", color = ProteinBlue)
        NutritionChip(label = "Carbs", value = "${"%.0f".format(nutritionInfo.carbs)}g", color = CarbsYellow)
        NutritionChip(label = "Fat", value = "${"%.0f".format(nutritionInfo.fat)}g", color = FatRed)
    }
}

@Composable
private fun NutritionChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = color
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color.copy(alpha = 0.7f)
        )
    }
}
