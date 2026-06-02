package com.discipline.planner.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.discipline.planner.settings.SettingsRepository
import kotlinx.coroutines.flow.first

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        NotificationHelper.createChannels(applicationContext)
        val settings = SettingsRepository(applicationContext).settings.first()
        if (settings.morningPlan) {
            NotificationHelper.show(applicationContext, 1001, "План дня", "Выберите главные задачи на сегодня")
        }
        if (settings.eveningReview) {
            NotificationHelper.show(applicationContext, 1002, "Вечерний отчёт", "Как прошёл день?")
        }
        return Result.success()
    }
}
