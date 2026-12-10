package com.example.calculator_project.presentation.screens.calculator

import com.example.calculator_project.domain.model.MealType
import com.example.calculator_project.domain.model.ParticipantLoad
import com.example.calculator_project.domain.model.ProductSummary

data class TripReport(
    val groupName: String,
    val daysCount: Int,
    val participantCount: Int,
    val loadLevel: String,
    val totalWeightKg: Double,
    val mealPlan: Map<MealType, List<MealPlanItem>>,
    val products: List<ProductSummary>,
    val participantLoads: List<ParticipantLoad>
)