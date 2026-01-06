package com.sai.mealmind.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.sai.mealmind.R
import com.sai.mealmind.data.local.preferences.UserPreferences
import com.sai.mealmind.domain.model.MealType
import com.sai.mealmind.domain.usecase.mealplan.GetCurrentPlanUseCase
import com.sai.mealmind.presentation.MainActivity
import com.sai.mealmind.util.Constants
import com.sai.mealmind.util.DateUtils
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.LocalTime
import java.util.concurrent.TimeUnit

@HiltWorker
class MealReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val getCurrentPlanUseCase: GetCurrentPlanUseCase,
    private val userPreferences: UserPreferences
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val profile = userPreferences.userProfile.first()

        if (!profile.notificationsEnabled) {
            return Result.success()
        }

        val mealPlan = getCurrentPlanUseCase().first() ?: return Result.success()

        val todayIndex = DateUtils.todayDayIndex(mealPlan.weekStartDate)
        val todayPlan = mealPlan.days.getOrNull(todayIndex) ?: return Result.success()

        val currentHour = LocalTime.now().hour

        val mealToNotify = when {
            currentHour in 6..9 -> {
                todayPlan.breakfast?.let { MealType.BREAKFAST to it.title }
            }
            currentHour in 11..13 -> {
                todayPlan.lunch?.let { MealType.LUNCH to it.title }
            }
            currentHour in 17..19 -> {
                todayPlan.dinner?.let { MealType.DINNER to it.title }
            }
            else -> null
        }

        mealToNotify?.let { (mealType, recipeTitle) ->
            showNotification(mealType, recipeTitle)
        }

        return Result.success()
    }

    private fun showNotification(mealType: MealType, recipeTitle: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Constants.MEAL_REMINDER_CHANNEL_ID,
                Constants.MEAL_REMINDER_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders for upcoming meals"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationId = when (mealType) {
            MealType.BREAKFAST -> Constants.NOTIFICATION_ID_BREAKFAST
            MealType.LUNCH -> Constants.NOTIFICATION_ID_LUNCH
            MealType.DINNER -> Constants.NOTIFICATION_ID_DINNER
            MealType.SNACK -> Constants.NOTIFICATION_ID_BREAKFAST
        }

        val notification = NotificationCompat.Builder(applicationContext, Constants.MEAL_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Time for ${mealType.displayName}!")
            .setContentText(recipeTitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText("Your ${mealType.displayName.lowercase()} is ready to prepare: $recipeTitle"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }

    companion object {
        fun schedule(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<MealReminderWorker>(
                1, TimeUnit.HOURS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                Constants.MEAL_REMINDER_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(Constants.MEAL_REMINDER_WORK_NAME)
        }
    }
}
