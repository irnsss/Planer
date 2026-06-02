package com.discipline.planner.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.discipline.planner.ui.screen.EveningReviewScreen
import com.discipline.planner.ui.screen.GoalEditorScreen
import com.discipline.planner.ui.screen.GoalsScreen
import com.discipline.planner.ui.screen.HabitEditorScreen
import com.discipline.planner.ui.screen.HabitsScreen
import com.discipline.planner.ui.screen.ScheduleScreen
import com.discipline.planner.ui.screen.SettingsScreen
import com.discipline.planner.ui.screen.StatisticsScreen
import com.discipline.planner.ui.screen.TaskEditorScreen
import com.discipline.planner.ui.screen.TasksScreen
import com.discipline.planner.ui.screen.TodayScreen
import com.discipline.planner.ui.theme.DisciplinePlannerTheme
import com.discipline.planner.ui.viewmodel.SettingsViewModel

object Routes {
    const val Today = "today"
    const val Tasks = "tasks"
    const val Habits = "habits"
    const val Goals = "goals"
    const val Schedule = "schedule"
    const val Statistics = "statistics"
    const val EveningReview = "evening_review"
    const val AddTask = "add_task"
    const val AddHabit = "add_habit"
    const val AddGoal = "add_goal"
    const val Settings = "settings"
}

private data class Tab(val route: String, val label: String)

private val bottomTabs = listOf(
    Tab(Routes.Today, "План"),
    Tab(Routes.Tasks, "Задачи"),
    Tab(Routes.Habits, "Привычки"),
    Tab(Routes.Goals, "Цели"),
    Tab(Routes.Statistics, "Стат.")
)

@Composable
fun DisciplinePlannerApp(settingsVm: SettingsViewModel = viewModel()) {
    val settings by settingsVm.settings.collectAsState()
    DisciplinePlannerTheme(settings.themeMode) {
        val nav = rememberNavController()
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = { BottomNavigation(nav) }
        ) { padding ->
            NavHost(navController = nav, startDestination = Routes.Today, modifier = Modifier.padding(padding)) {
                composable(Routes.Today) { TodayScreen(nav) }
                composable(Routes.Tasks) { TasksScreen(nav) }
                composable(Routes.Habits) { HabitsScreen(nav) }
                composable(Routes.Goals) { GoalsScreen(nav) }
                composable(Routes.Schedule) { ScheduleScreen() }
                composable(Routes.Statistics) { StatisticsScreen() }
                composable(Routes.EveningReview) { EveningReviewScreen() }
                composable(Routes.Settings) { SettingsScreen() }
                composable(Routes.AddTask) { TaskEditorScreen(nav = nav) }
                composable(
                    "edit_task/{taskId}",
                    arguments = listOf(navArgument("taskId") { type = NavType.LongType })
                ) { entry -> TaskEditorScreen(taskId = entry.arguments?.getLong("taskId"), nav = nav) }
                composable(Routes.AddHabit) { HabitEditorScreen(nav = nav) }
                composable(
                    "edit_habit/{habitId}",
                    arguments = listOf(navArgument("habitId") { type = NavType.LongType })
                ) { entry -> HabitEditorScreen(habitId = entry.arguments?.getLong("habitId"), nav = nav) }
                composable(Routes.AddGoal) { GoalEditorScreen(nav = nav) }
                composable(
                    "edit_goal/{goalId}",
                    arguments = listOf(navArgument("goalId") { type = NavType.LongType })
                ) { entry -> GoalEditorScreen(goalId = entry.arguments?.getLong("goalId"), nav = nav) }
            }
        }
    }
}

@Composable
private fun BottomNavigation(nav: NavHostController) {
    val currentEntry by nav.currentBackStackEntryAsState()
    val current = currentEntry?.destination?.route
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        bottomTabs.forEach { tab ->
            val selected = current == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    nav.navigate(tab.route) {
                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Text(if (selected) "●" else "·", color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) },
                label = { Text(tab.label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
