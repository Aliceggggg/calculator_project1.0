package com.example.calculator_project.domain.model

import com.example.calculator_project.presentation.screens.calculator.MealPlanItem

data class SavedTrip(
    val id: Long = 0,
    val groupName: String,
    val daysCount: Int,
    val totalWeightKg: Double,
    val date: Long,
    val mealPlan: Map<MealType, List<MealPlanItem>>,
    val products: List<ProductSummary>,
    val participantLoads: List<ParticipantLoad>
)