package com.sai.mealmind.util

object Constants {

    // API
    const val GEMINI_MODEL = "gemini-pro"
    const val GEMINI_GENERATE_CONTENT_PATH = "v1beta/models/{model}:generateContent"
    const val SPOONACULAR_RECIPES_PATH = "recipes/complexSearch"
    const val SPOONACULAR_RECIPE_INFO_PATH = "recipes/{id}/information"
    const val SPOONACULAR_FIND_BY_INGREDIENTS_PATH = "recipes/findByIngredients"

    // Database
    const val DATABASE_NAME = "mealmind_db"

    // Nutrition defaults (daily recommended)
    const val DEFAULT_DAILY_CALORIES = 2000
    const val DEFAULT_DAILY_PROTEIN = 50f
    const val DEFAULT_DAILY_CARBS = 275f
    const val DEFAULT_DAILY_FAT = 78f
    const val DEFAULT_DAILY_FIBER = 28f

    // Meal plan
    const val DAYS_IN_WEEK = 7
    const val MEALS_PER_DAY = 4

    // Budget estimation multipliers
    const val PRODUCE_PRICE_PER_UNIT = 1.50f
    const val DAIRY_PRICE_PER_UNIT = 3.00f
    const val MEAT_PRICE_PER_UNIT = 5.00f
    const val PANTRY_PRICE_PER_UNIT = 2.00f
    const val OTHER_PRICE_PER_UNIT = 2.50f

    // Worker
    const val MEAL_REMINDER_WORK_NAME = "meal_reminder_work"
    const val MEAL_REMINDER_CHANNEL_ID = "meal_reminders"
    const val MEAL_REMINDER_CHANNEL_NAME = "Meal Reminders"
    const val KEY_MEAL_TYPE = "meal_type"
    const val KEY_RECIPE_TITLE = "recipe_title"

    // Notification
    const val NOTIFICATION_ID_BREAKFAST = 1001
    const val NOTIFICATION_ID_LUNCH = 1002
    const val NOTIFICATION_ID_DINNER = 1003

    // Navigation argument keys
    const val ARG_RECIPE_ID = "recipeId"
    const val ARG_MEAL_PLAN_ID = "mealPlanId"

    // Scanning
    const val MIN_CONFIDENCE_THRESHOLD = 0.7f
    const val MAX_SCAN_LABELS = 15

    // Gemini prompt templates
    const val MEAL_PLAN_PROMPT = """Generate a 7-day meal plan as JSON. Each day has breakfast, lunch, dinner, snack.
User profile:
- Diet: %s
- Allergies: %s
- Household size: %d
- Budget: $%s-$%s/week
- Cooking skill: %s

Return ONLY valid JSON with this structure:
{
  "days": [
    {
      "dayOfWeek": "Monday",
      "breakfast": { "title": "", "description": "", "cookingTimeMinutes": 0, "prepTimeMinutes": 0, "servings": 0, "difficulty": "", "ingredients": [{"name": "", "amount": 0.0, "unit": ""}], "instructions": [""], "nutrition": {"calories": 0, "protein": 0.0, "carbs": 0.0, "fat": 0.0, "fiber": 0.0} },
      "lunch": { ... },
      "dinner": { ... },
      "snack": { ... }
    }
  ]
}"""

    const val SWAP_MEAL_PROMPT = """Suggest a single alternative %s recipe as JSON.
User profile:
- Diet: %s
- Allergies: %s
- Cooking skill: %s

Return ONLY valid JSON:
{ "title": "", "description": "", "cookingTimeMinutes": 0, "prepTimeMinutes": 0, "servings": %d, "difficulty": "", "ingredients": [{"name": "", "amount": 0.0, "unit": ""}], "instructions": [""], "nutrition": {"calories": 0, "protein": 0.0, "carbs": 0.0, "fat": 0.0, "fiber": 0.0} }"""

    const val SUGGEST_RECIPES_PROMPT = """Given these ingredients: %s
Suggest 5 recipes that use some or all of them. Return ONLY valid JSON array:
[{ "title": "", "description": "", "cookingTimeMinutes": 0, "prepTimeMinutes": 0, "servings": 4, "difficulty": "", "ingredients": [{"name": "", "amount": 0.0, "unit": ""}], "instructions": [""], "nutrition": {"calories": 0, "protein": 0.0, "carbs": 0.0, "fat": 0.0, "fiber": 0.0} }]"""
}
