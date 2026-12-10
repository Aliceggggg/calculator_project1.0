package com.example.calculator_project.presentation.navigation

sealed class Screen(val route: String) {
    object Dishes : Screen("dishes")
    object Groups : Screen("groups")
    object Calculator : Screen("calculator")
    object Trips : Screen("trips")
    object AddDish : Screen("add_dish?dishId={dishId}") {
        fun createRoute(dishId: Long? = null) = "add_dish?dishId=${dishId ?: -1L}"
    }

    object SavedTripDetails : Screen("saved_trip_details/{tripId}") {
        fun createRoute(tripId: Long) = "saved_trip_details/$tripId"
    }

    object Settings : Screen("settings")
}