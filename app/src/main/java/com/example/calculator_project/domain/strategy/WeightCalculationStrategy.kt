package com.example.calculator_project.domain.strategy

// 1. Интерфейс стратегии
interface WeightCalculationStrategy {
    fun calculate(weight: Int): Double
}

// 2. Стратегия для сырого веса (без изменений)
class RawWeightStrategy : WeightCalculationStrategy {
    override fun calculate(weight: Int): Double = weight.toDouble()
}

// 3. Стратегия для готовки (например, вес увеличивается на 20% при варке)
class CookedWeightStrategy : WeightCalculationStrategy {
    override fun calculate(weight: Int): Double = weight * 1.2
}