package com.discipline.planner

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.discipline.planner.notification.DailyReminderWorker
import java.util.concurrent.TimeUnit

class DisciplinePlannerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "daily_discipline_reminders",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
