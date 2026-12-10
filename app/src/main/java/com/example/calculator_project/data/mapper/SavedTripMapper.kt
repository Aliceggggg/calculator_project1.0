package com.example.calculator_project.data.mapper

import com.example.calculator_project.data.local.entity.SavedTripEntity
import com.example.calculator_project.domain.model.*
import com.example.calculator_project.presentation.screens.calculator.MealPlanItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

private val gson = Gson()

fun SavedTripEntity.toDomain(): SavedTrip {
    val mealPlanType = object : TypeToken<Map<MealType, List<MealPlanItem>>>() {}.type
    val productsType = object : TypeToken<List<ProductSummary>>() {}.type
    val loadsType = object : TypeToken<List<ParticipantLoad>>() {}.type

    return SavedTrip(
        id = id,
        groupName = groupName,
        daysCount = daysCount,
        totalWeightKg = totalWeightKg,
        date = date,
        mealPlan = gson.fromJson(mealPlanJson, mealPlanType) ?: emptyMap(),
        products = gson.fromJson(productsJson, productsType) ?: emptyList(),
        participantLoads = gson.fromJson(participantLoadsJson, loadsType) ?: emptyList()
    )
}

fun SavedTrip.toEntity(): SavedTripEntity {
    return SavedTripEntity(
        id = id,
        groupName = groupName,
        daysCount = daysCount,
        totalWeightKg = totalWeightKg,
        date = date,
        mealPlanJson = gson.toJson(mealPlan),
        productsJson = gson.toJson(products),
        participantLoadsJson = gson.toJson(participantLoads)
    )
}