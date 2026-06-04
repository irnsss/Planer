package com.discipline.planner.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.discipline.planner.data.entity.HabitEntity
import com.discipline.planner.data.entity.ItemStatus
import com.discipline.planner.data.local.AppDatabase
import com.discipline.planner.settings.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val MORNING_WORK = "reminder_morning_plan"
    private const val EVENING_WORK = "reminder_evening_review"
    private const val TASK_REMINDER_TAG = "task_reminders"
    private const val HABIT_REMINDER_TAG = "habit_reminders"
    private const val RESET_PREFS = "reminder_scheduler"
    private const val RESET_UNTAGGED_WORK = "reset_untagged_work_v1"

    suspend fun scheduleAll(context: Context) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        NotificationHelper.createChannels(appContext)
        val workManager = WorkManager.getInstance(appContext)
        val settings = SettingsRepository(appContext).settings.first()
        val prefs = appContext.getSharedPreferences(RESET_PREFS, Context.MODE_PRIVATE)

        if (!prefs.getBoolean(RESET_UNTAGGED_WORK, false)) {
            cancelAndWait { workManager.cancelAllWork() }
            prefs.edit().putBoolean(RESET_UNTAGGED_WORK, true).apply()
        }

        cancelAndWait { workManager.cancelUniqueWork(MORNING_WORK) }
        cancelAndWait { workManager.cancelUniqueWork(EVENING_WORK) }
        cancelAndWait { workManager.cancelAllWorkByTag(TASK_REMINDER_TAG) }
        cancelAndWait { workManager.cancelAllWorkByTag(HABIT_REMINDER_TAG) }

        if (settings.morningPlan) {
            enqueueDaily(
                workManager = workManager,
                uniqueName = MORNING_WORK,
                id = 1001,
                title = "План дня",
                text = "Выберите главные задачи на сегодня",
                time = settings.morningPlanTime
            )
        }
        if (settings.eveningReview) {
            enqueueDaily(
                workManager = workManager,
                uniqueName = EVENING_WORK,
                id = 1002,
                title = "Вечерний отчёт",
                text = "Как прошёл день?",
                time = settings.eveningReviewTime
            )
        }

        val db = AppDatabase.get(appContext)
        if (settings.taskReminders) {
            val now = LocalDateTime.now()
            db.taskDao().observeAll().first()
                .filter { it.status == ItemStatus.PLANNED && it.date >= now.toLocalDate() && it.time != null }
                .take(40)
                .forEach { task ->
                    val dateTime = LocalDateTime.of(task.date, task.time ?: LocalTime.NOON)
                    if (dateTime.isAfter(now)) {
                        enqueueOnce(
                            workManager = workManager,
                            uniqueName = "reminder_task_${task.id}",
                            id = (2000 + task.id).toInt(),
                            title = "Задача: ${task.title}",
                            text = task.description.ifBlank { "Время выполнить задачу" },
                            dateTime = dateTime,
                            tag = TASK_REMINDER_TAG
                        )
                    }
                }
        }

        if (settings.habitReminders) {
            val today = LocalDate.now()
            db.habitDao().observeActive().first()
                .filter { it.reminderTime != null }
                .take(40)
                .forEach { habit ->
                    val nextDate = nextHabitDate(habit, today)
                    val reminderTime = habit.reminderTime ?: return@forEach
                    val dateTime = LocalDateTime.of(nextDate, reminderTime)
                    val nextDateTime = if (dateTime.isAfter(LocalDateTime.now())) dateTime else LocalDateTime.of(nextHabitDate(habit, today.plusDays(1)), reminderTime)
                    enqueueOnce(
                        workManager = workManager,
                        uniqueName = "reminder_habit_${habit.id}",
                        id = (4000 + habit.id).toInt(),
                        title = "Привычка: ${habit.title}",
                        text = habit.description.ifBlank { "Отметьте выполнение привычки" },
                        dateTime = nextDateTime,
                        reschedule = true,
                        tag = HABIT_REMINDER_TAG
                    )
                }
        }
    }

    private fun cancelAndWait(operation: () -> androidx.work.Operation) {
        runCatching { operation().result.get() }
    }

    private fun enqueueDaily(
        workManager: WorkManager,
        uniqueName: String,
        id: Int,
        title: String,
        text: String,
        time: LocalTime
    ) {
        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delayUntil(LocalDateTime.of(LocalDate.now(), time)), TimeUnit.MILLISECONDS)
            .setInputData(notificationData(id, title, text))
            .build()
        workManager.enqueueUniquePeriodicWork(uniqueName, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    private fun enqueueOnce(
        workManager: WorkManager,
        uniqueName: String,
        id: Int,
        title: String,
        text: String,
        dateTime: LocalDateTime,
        reschedule: Boolean = false,
        tag: String
    ) {
        val request = OneTimeWorkRequestBuilder<DailyReminderWorker>()
            .setInitialDelay(delayUntil(dateTime), TimeUnit.MILLISECONDS)
            .setInputData(notificationData(id, title, text, reschedule))
            .addTag(tag)
            .build()
        workManager.enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, request)
    }

    private fun notificationData(id: Int, title: String, text: String, reschedule: Boolean = false) =
        workDataOf(
            DailyReminderWorker.KEY_ID to id,
            DailyReminderWorker.KEY_TITLE to title,
            DailyReminderWorker.KEY_TEXT to text,
            DailyReminderWorker.KEY_RESCHEDULE to reschedule
        )

    private fun delayUntil(target: LocalDateTime): Long {
        val now = LocalDateTime.now()
        val next = if (target.isAfter(now)) target else target.plusDays(1)
        return Duration.between(now, next).toMillis().coerceAtLeast(1_000L)
    }

    private fun nextHabitDate(habit: HabitEntity, start: LocalDate): LocalDate {
        val days = habit.daysOfWeek.split(",").mapNotNull { it.toIntOrNull() }.toSet().ifEmpty { (1..7).toSet() }
        return generateSequence(start) { it.plusDays(1) }
            .first { it.dayOfWeek.value in days }
    }
}
