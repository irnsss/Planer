# Discipline Planner

Discipline Planner is an offline-first Android MVP for daily discipline planning. The interface is in Russian and focuses on tasks, habits, goals, schedule items, reminders, evening reviews, and simple discipline statistics.

## Stack

- Kotlin
- Jetpack Compose
- Material 3
- MVVM
- Room Database
- DataStore Preferences
- WorkManager and Android NotificationManager
- Navigation Compose
- Coroutines and Flow

## How to Run

1. Open this folder in Android Studio: `DisciplinePlanner`.
2. Let Android Studio sync Gradle dependencies.
3. Use JDK 17 or newer for Gradle.
4. Run the `app` configuration on an emulator or Android device.

## Main Functions

- Today dashboard with greeting, date, discipline score, completion counters, tasks, habits, and schedule.
- Tasks with filters: today, tomorrow, overdue, completed.
- Create, edit, delete, complete, fail, and move tasks.
- Active habits with daily completion/failure tracking and streak counters.
- Goals with progress calculated from linked tasks.
- Daily schedule timeline-style list.
- Statistics screen with daily and weekly discipline score plus a custom Compose bar chart.
- Evening review form.
- Settings stored in DataStore.
- Local notifications and Android 13+ notification permission handling.
- Seed data on first launch.

## Future Improvements

- Exact time-based scheduling for each task and habit reminder.
- Rich date/time pickers in edit forms.
- Dedicated tablet layout.
- Export/import of local data.
- More detailed habit analytics.
