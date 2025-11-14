package com.sai.mealmind.domain.model

data class UserProfile(
    val dietaryPreferences: List<DietaryPreference> = listOf(DietaryPreference.NONE),
    val allergies: List<Allergy> = emptyList(),
    val householdSize: Int = 1,
    val weeklyBudgetMin: Float = 50f,
    val weeklyBudgetMax: Float = 150f,
    val cookingSkill: CookingSkill = CookingSkill.INTERMEDIATE,
    val hasCompletedOnboarding: Boolean = false,
    val isDarkMode: Boolean = false,
    val isMetric: Boolean = true,
    val breakfastReminderTime: String = "07:00",
    val lunchReminderTime: String = "12:00",
    val dinnerReminderTime: String = "18:00",
    val notificationsEnabled: Boolean = true
)
