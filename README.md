# MealMind

An AI-powered meal planning Android app built with Kotlin, Jetpack Compose, and Material 3. MealMind generates personalized weekly meal plans based on dietary preferences, allergies, budget, and cooking skill level.

## Features

- **AI-Powered Meal Planning** - Generate 7-day meal plans using Google Gemini AI, tailored to dietary restrictions, allergies, household size, budget, and cooking skill
- **Smart Grocery Lists** - Auto-generated grocery lists from meal plans, grouped by category with estimated pricing and shareable format
- **Ingredient Scanner** - CameraX-powered scanner with ML Kit image labeling to detect ingredients and suggest matching recipes
- **Recipe Details** - Step-by-step instructions, scalable servings, full nutrition breakdowns, and favorites
- **Nutrition Tracking** - Daily and weekly nutrition summaries with animated progress bars for calories, protein, carbs, fat, and fiber
- **Meal Reminders** - Periodic WorkManager notifications for upcoming meals
- **Onboarding Flow** - Multi-step setup for diet preferences, allergies, household size, budget, and cooking experience
- **Dark Mode** - Full light and dark theme support with a warm orange/green color palette

## Architecture

Clean Architecture with MVVM, organized in three layers:

```
com.sai.mealmind/
  data/           # Room DB, DAOs, DataStore, Retrofit APIs, Mappers, Repository implementations
  domain/         # Models, Repository interfaces, Use Cases
  presentation/   # Composable screens, ViewModels, Theme, Navigation
  di/             # Hilt dependency injection modules
  util/           # Constants, DateUtils, NutritionCalculator
  worker/         # WorkManager periodic tasks
```

## Tech Stack

| Category | Libraries |
|---|---|
| UI | Jetpack Compose, Material 3, Compose Navigation |
| DI | Hilt |
| Persistence | Room, DataStore Preferences |
| Networking | Retrofit, OkHttp, Gson |
| AI / ML | Google Gemini API, ML Kit Image Labeling |
| Camera | CameraX |
| Images | Coil |
| Async | Kotlin Coroutines, Flow |
| Background | WorkManager |
| Permissions | Accompanist Permissions |

## Setup

1. Clone the repository
2. Open in Android Studio (Hedgehog or later)
3. Add your API keys in `app/build.gradle.kts`:
   ```kotlin
   buildConfigField("String", "GEMINI_API_KEY", "\"your_gemini_key\"")
   buildConfigField("String", "SPOONACULAR_API_KEY", "\"your_spoonacular_key\"")
   ```
4. Build and run on a device or emulator (API 26+)

## Screenshots

_Coming soon_

## Requirements

- Android 8.0 (API 26) or higher
- Camera permission for ingredient scanning
- Internet connection for AI meal plan generation and recipe search
