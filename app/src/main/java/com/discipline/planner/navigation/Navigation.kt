package com.discipline.planner.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.ui.graphics.Color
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
import com.discipline.planner.ui.screen.FinanceAccountsScreen
import com.discipline.planner.ui.screen.FinanceAddOperationScreen
import com.discipline.planner.ui.screen.FinanceAnalyticsScreen
import com.discipline.planner.ui.screen.FinanceBudgetScreen
import com.discipline.planner.ui.screen.FinanceOperationsScreen
import com.discipline.planner.ui.screen.FinanceOverviewScreen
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
import com.discipline.planner.ui.screen.WorkspaceSelectionScreen
import com.discipline.planner.ui.theme.DisciplinePlannerTheme
import com.discipline.planner.ui.viewmodel.SettingsViewModel

object Routes {
    const val Workspace = "workspace"
    const val Today = "today"
    const val Tasks = "tasks"
    const val Habits = "habits"
    const val Goals = "goals"
    const val Schedule = "schedule"
    const val Statistics = "statistics"
    const val FinanceOverview = "finance/overview"
    const val FinanceOperations = "finance/operations"
    const val FinanceBudget = "finance/budget"
    const val FinanceAnalytics = "finance/analytics"
    const val FinanceAccounts = "finance/accounts"
    const val FinanceAddOperation = "finance/add_operation"
    const val EveningReview = "evening_review"
    const val AddTask = "add_task"
    const val AddHabit = "add_habit"
    const val AddGoal = "add_goal"
    const val Settings = "settings"
    const val SettingsNotifications = "settings/notifications"
}

private data class Tab(val route: String, val label: String, val icon: String)

private val bottomTabs = listOf(
    Tab(Routes.Today, "План", "⌂"),
    Tab(Routes.Tasks, "Задачи", "≡"),
    Tab(Routes.Habits, "Прив.", "▣"),
    Tab(Routes.Goals, "Цели", "◎"),
    Tab(Routes.Statistics, "Стат.", "▥")
)

private val financeTabs = listOf(
    Tab(Routes.FinanceOverview, "Обзор", "⌂"),
    Tab(Routes.FinanceOperations, "Операции", "≡"),
    Tab(Routes.FinanceAnalytics, "Аналитика", "▥"),
    Tab(Routes.FinanceAccounts, "Счета", "▣")
)

@Composable
fun DisciplinePlannerApp(
    settingsVm: SettingsViewModel = viewModel(),
    onRequestNotificationPermission: () -> Unit = {}
) {
    val settings by settingsVm.settings.collectAsState()
    DisciplinePlannerTheme(settings.themeMode) {
        val nav = rememberNavController()
        val currentEntry by nav.currentBackStackEntryAsState()
        val current = currentEntry?.destination?.route
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                when {
                    current == Routes.Workspace || current == null -> Unit
                    current == Routes.Settings -> Unit
                    current == Routes.SettingsNotifications -> Unit
                    current == Routes.FinanceAddOperation -> Unit
                    current in financeTabs.map { it.route } -> FinanceBottomNavigation(nav)
                    else -> DisciplineBottomNavigation(nav)
                }
            }
        ) { padding ->
            NavHost(navController = nav, startDestination = Routes.Workspace, modifier = Modifier.padding(padding)) {
                composable(Routes.Workspace) { WorkspaceSelectionScreen(nav, onRequestNotificationPermission) }
                composable(Routes.Today) { TodayScreen(nav, onRequestNotificationPermission) }
                composable(Routes.Tasks) { TasksScreen(nav) }
                composable(Routes.Habits) { HabitsScreen(nav) }
                composable(Routes.Goals) { GoalsScreen(nav) }
                composable(Routes.Schedule) { ScheduleScreen(nav) }
                composable(Routes.Statistics) { StatisticsScreen() }
                composable(Routes.FinanceOverview) { FinanceOverviewScreen(nav) }
                composable(Routes.FinanceOperations) { FinanceOperationsScreen(nav) }
                composable(Routes.FinanceAddOperation) { FinanceAddOperationScreen(nav) }
                composable(Routes.FinanceBudget) { FinanceBudgetScreen() }
                composable(Routes.FinanceAnalytics) { FinanceAnalyticsScreen() }
                composable(Routes.FinanceAccounts) { FinanceAccountsScreen() }
                composable(Routes.EveningReview) { EveningReviewScreen() }
                composable(Routes.Settings) { SettingsScreen(nav, onRequestNotificationPermission) }
                composable(Routes.SettingsNotifications) { SettingsScreen(nav, onRequestNotificationPermission, initialTab = "notifications") }
                composable(Routes.AddTask) { TaskEditorScreen(nav = nav) }
                composable(
                    "add_task_goal/{goalId}",
                    arguments = listOf(navArgument("goalId") { type = NavType.LongType })
                ) { entry -> TaskEditorScreen(nav = nav, initialGoalId = entry.arguments?.getLong("goalId")) }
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
private fun DisciplineBottomNavigation(nav: NavHostController) {
    val currentEntry by nav.currentBackStackEntryAsState()
    val current = currentEntry?.destination?.route
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        bottomTabs.forEach { tab ->
            val selected = current == tab.route
            val accent = MaterialTheme.colorScheme.primary
            NavigationBarItem(
                selected = selected,
                onClick = {
                    nav.navigate(tab.route) {
                        popUpTo(Routes.Today) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Text(tab.icon, color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant) },
                label = { Text(tab.label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = accent,
                    selectedTextColor = accent,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun FinanceBottomNavigation(nav: NavHostController) {
    val currentEntry by nav.currentBackStackEntryAsState()
    val current = currentEntry?.destination?.route
    val accent = Color(0xFF00DDE8)
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        financeTabs.forEach { tab ->
            val selected = current == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    nav.navigate(tab.route) {
                        popUpTo(Routes.FinanceOverview) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Text(tab.icon, color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant) },
                label = { Text(tab.label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = accent,
                    selectedTextColor = accent,
                    indicatorColor = Color(0xFF06363A),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
