package com.sai.mealmind.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sai.mealmind.domain.model.Allergy
import com.sai.mealmind.domain.model.CookingSkill
import com.sai.mealmind.domain.model.DietaryPreference
import com.sai.mealmind.domain.model.UserProfile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val DIETARY_PREFERENCES = stringPreferencesKey("dietary_preferences")
        val ALLERGIES = stringPreferencesKey("allergies")
        val HOUSEHOLD_SIZE = intPreferencesKey("household_size")
        val BUDGET_MIN = floatPreferencesKey("budget_min")
        val BUDGET_MAX = floatPreferencesKey("budget_max")
        val COOKING_SKILL = stringPreferencesKey("cooking_skill")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val IS_METRIC = booleanPreferencesKey("is_metric")
        val BREAKFAST_REMINDER = stringPreferencesKey("breakfast_reminder")
        val LUNCH_REMINDER = stringPreferencesKey("lunch_reminder")
        val DINNER_REMINDER = stringPreferencesKey("dinner_reminder")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    val userProfile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            dietaryPreferences = prefs[Keys.DIETARY_PREFERENCES]?.split(",")
                ?.mapNotNull { name ->
                    try { DietaryPreference.valueOf(name) } catch (_: Exception) { null }
                } ?: listOf(DietaryPreference.NONE),
            allergies = prefs[Keys.ALLERGIES]?.split(",")
                ?.mapNotNull { name ->
                    try { Allergy.valueOf(name) } catch (_: Exception) { null }
                } ?: emptyList(),
            householdSize = prefs[Keys.HOUSEHOLD_SIZE] ?: 1,
            weeklyBudgetMin = prefs[Keys.BUDGET_MIN] ?: 50f,
            weeklyBudgetMax = prefs[Keys.BUDGET_MAX] ?: 150f,
            cookingSkill = prefs[Keys.COOKING_SKILL]?.let {
                try { CookingSkill.valueOf(it) } catch (_: Exception) { CookingSkill.INTERMEDIATE }
            } ?: CookingSkill.INTERMEDIATE,
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            isDarkMode = prefs[Keys.DARK_MODE] ?: false,
            isMetric = prefs[Keys.IS_METRIC] ?: true,
            breakfastReminderTime = prefs[Keys.BREAKFAST_REMINDER] ?: "07:00",
            lunchReminderTime = prefs[Keys.LUNCH_REMINDER] ?: "12:00",
            dinnerReminderTime = prefs[Keys.DINNER_REMINDER] ?: "18:00",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
        )
    }

    suspend fun updateProfile(profile: UserProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DIETARY_PREFERENCES] = profile.dietaryPreferences.joinToString(",") { it.name }
            prefs[Keys.ALLERGIES] = profile.allergies.joinToString(",") { it.name }
            prefs[Keys.HOUSEHOLD_SIZE] = profile.householdSize
            prefs[Keys.BUDGET_MIN] = profile.weeklyBudgetMin
            prefs[Keys.BUDGET_MAX] = profile.weeklyBudgetMax
            prefs[Keys.COOKING_SKILL] = profile.cookingSkill.name
            prefs[Keys.ONBOARDING_COMPLETED] = profile.hasCompletedOnboarding
            prefs[Keys.DARK_MODE] = profile.isDarkMode
            prefs[Keys.IS_METRIC] = profile.isMetric
            prefs[Keys.BREAKFAST_REMINDER] = profile.breakfastReminderTime
            prefs[Keys.LUNCH_REMINDER] = profile.lunchReminderTime
            prefs[Keys.DINNER_REMINDER] = profile.dinnerReminderTime
            prefs[Keys.NOTIFICATIONS_ENABLED] = profile.notificationsEnabled
        }
    }

    suspend fun setOnboardingCompleted() {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
