package com.example.calculator_project.presentation.screens.calculator

import com.example.calculator_project.domain.model.*

data class DishSelection(
    val dish: Dish,
    val mealType: MealType,
    val mealsCount: Int = 1
)

// Модель для отображения готового блюда в меню
data class MealPlanItem(
    val dish: Dish,
    val timesEaten: Int,
    val totalWeightGrams: Int
)

data class TripCalculatorUiState(
    val groups: List<Group> = emptyList(),
    val selectedGroup: Group? = null,
    val participants: List<Participant> = emptyList(),
    val dishes: List<Dish> = emptyList(),
    val selectedDishes: List<DishSelection> = emptyList(),

    val daysCount: String = "",
    val loadLevel: LoadLevel = LoadLevel.INDIVIDUAL,
    val transportCapacity: String = "",
    val activeMeals: Set<MealType> = setOf(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER),

    val calculatedProducts: List<ProductSummary> = emptyList(),
    val participantLoads: List<ParticipantLoad> = emptyList(),

    // Вот то самое поле, которого не хватало!
    val calculatedMealPlan: Map<MealType, List<MealPlanItem>> = emptyMap(),

    val totalWeight: Int = 0,
    val calculationError: String? = null
)