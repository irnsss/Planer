package com.discipline.planner.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.discipline.planner.data.entity.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalTime

private val Context.dataStore by preferencesDataStore("settings")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val taskReminders: Boolean = true,
    val habitReminders: Boolean = true,
    val morningPlan: Boolean = true,
    val eveningReview: Boolean = true,
    val morningPlanTime: LocalTime = LocalTime.of(8, 0),
    val eveningReviewTime: LocalTime = LocalTime.of(21, 30)
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val theme = stringPreferencesKey("theme")
        val taskReminders = booleanPreferencesKey("task_reminders")
        val habitReminders = booleanPreferencesKey("habit_reminders")
        val morningPlan = booleanPreferencesKey("morning_plan")
        val eveningReview = booleanPreferencesKey("evening_review")
        val morningPlanTime = stringPreferencesKey("morning_plan_time")
        val eveningReviewTime = stringPreferencesKey("evening_review_time")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            themeMode = prefs[Keys.theme]?.let(ThemeMode::valueOf) ?: ThemeMode.DARK,
            taskReminders = prefs[Keys.taskReminders] ?: true,
            habitReminders = prefs[Keys.habitReminders] ?: true,
            morningPlan = prefs[Keys.morningPlan] ?: true,
            eveningReview = prefs[Keys.eveningReview] ?: true,
            morningPlanTime = prefs[Keys.morningPlanTime]?.let(LocalTime::parse) ?: LocalTime.of(8, 0),
            eveningReviewTime = prefs[Keys.eveningReviewTime]?.let(LocalTime::parse) ?: LocalTime.of(21, 30)
        )
    }

    suspend fun setTheme(mode: ThemeMode) = context.dataStore.edit { it[Keys.theme] = mode.name }
    suspend fun setTaskReminders(enabled: Boolean) = context.dataStore.edit { it[Keys.taskReminders] = enabled }
    suspend fun setHabitReminders(enabled: Boolean) = context.dataStore.edit { it[Keys.habitReminders] = enabled }
    suspend fun setMorningPlan(enabled: Boolean) = context.dataStore.edit { it[Keys.morningPlan] = enabled }
    suspend fun setEveningReview(enabled: Boolean) = context.dataStore.edit { it[Keys.eveningReview] = enabled }
}
