package com.discipline.planner.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        NotificationHelper.createChannels(applicationContext)
        val id = inputData.getInt(KEY_ID, 1000)
        val title = inputData.getString(KEY_TITLE) ?: "Планер дисциплины"
        val text = inputData.getString(KEY_TEXT) ?: "Проверьте план на сегодня"
        NotificationHelper.show(applicationContext, id, title, text)
        if (inputData.getBoolean(KEY_RESCHEDULE, false)) {
            ReminderScheduler.scheduleAll(applicationContext)
        }
        return Result.success()
    }

    companion object {
        const val KEY_ID = "id"
        const val KEY_TITLE = "title"
        const val KEY_TEXT = "text"
        const val KEY_RESCHEDULE = "reschedule"
    }
}
