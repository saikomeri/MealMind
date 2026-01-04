package com.sai.mealmind.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sai.mealmind.data.local.preferences.UserPreferences
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val userProfile by userPreferences.userProfile
                .collectAsStateWithLifecycle(initialValue = null)

            userProfile?.let { profile ->
                MealMindApp(
                    isDarkMode = profile.isDarkMode,
                    hasCompletedOnboarding = profile.hasCompletedOnboarding
                )
            }
        }
    }
}
