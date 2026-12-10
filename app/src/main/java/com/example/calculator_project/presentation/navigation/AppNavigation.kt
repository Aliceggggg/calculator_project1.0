package com.example.calculator_project.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate // <-- Новая иконка
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.calculator_project.presentation.screens.calculator.CalculatorScreen
import com.example.calculator_project.presentation.screens.dishes.AddDishScreen
import com.example.calculator_project.presentation.screens.dishes.DishesScreen
import com.example.calculator_project.presentation.screens.groups.GroupsScreen
import com.example.calculator_project.presentation.screens.groups.ParticipantsScreen
import com.example.calculator_project.presentation.screens.settings.SettingsScreen
import com.example.calculator_project.presentation.screens.trips.SavedTripDetailsScreen
import com.example.calculator_project.presentation.screens.trips.TripsScreen

@Composable
fun AppNavigation(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()

    // Возвращаем 5 вкладок
    val screens = listOf(
        Screen.Dishes,
        Screen.Groups,
        Screen.Calculator,
        Screen.Trips,
        Screen.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                screens.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = when(screen) {
                                    is Screen.Dishes -> Icons.Default.Home
                                    is Screen.Groups -> Icons.Default.List
                                    is Screen.Calculator -> Icons.Default.Calculate // <-- Иконка калькулятора
                                    is Screen.Trips -> Icons.Default.DateRange
                                    is Screen.Settings -> Icons.Default.Settings
                                    else -> Icons.Default.Home
                                },
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(
                                when(screen) {
                                    is Screen.Dishes -> "Блюда"
                                    is Screen.Groups -> "Группы"
                                    is Screen.Calculator -> "Расчёт" // <-- Новое название
                                    is Screen.Trips -> "История"
                                    is Screen.Settings -> "Настройки"
                                    else -> ""
                                }
                            )
                        },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
        // Мы убрали floatingActionButton, так как вернули калькулятор в нижнее меню
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dishes.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dishes.route) {
                DishesScreen(
                    onAddDishClick = { navController.navigate(Screen.AddDish.createRoute()) },
                    onDishClick = { dish -> navController.navigate(Screen.AddDish.createRoute(dish.id)) }
                )
            }

            composable(
                route = Screen.AddDish.route,
                arguments = listOf(navArgument("dishId") { type = NavType.LongType; defaultValue = -1L })
            ) { backStackEntry ->
                val dishId = backStackEntry.arguments?.getLong("dishId")?.takeIf { it != -1L }
                AddDishScreen(
                    dishId = dishId,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Groups.route) {
                GroupsScreen(
                    onGroupClick = { groupId -> navController.navigate("participants/$groupId") }
                )
            }

            composable(
                route = "participants/{groupId}",
                arguments = listOf(navArgument("groupId") { type = NavType.LongType })
            ) { backStackEntry ->
                val groupId = backStackEntry.arguments?.getLong("groupId") ?: 0L
                ParticipantsScreen(groupId = groupId)
            }

            composable(Screen.Calculator.route) {
                CalculatorScreen()
            }

            composable(Screen.Trips.route) {
                TripsScreen(
                    onTripClick = { tripId -> navController.navigate(Screen.SavedTripDetails.createRoute(tripId)) }
                )
            }

            composable(
                route = Screen.SavedTripDetails.route,
                arguments = listOf(navArgument("tripId") { type = NavType.LongType })
            ) { backStackEntry ->
                val tripId = backStackEntry.arguments?.getLong("tripId") ?: 0L
                SavedTripDetailsScreen(
                    tripId = tripId,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme
                )
            }
        }
    }
}
