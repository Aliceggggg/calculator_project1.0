package com.example.calculator_project.presentation.components

import com.example.calculator_project.domain.model.Dish
import com.example.calculator_project.domain.model.Ingredient

// 1. Базовый интерфейс
interface DishView {
    fun render(dish: Dish): String
}

// 2. Базовая реализация (как сейчас)
class BasicDishView : DishView {
    override fun render(dish: Dish): String {
        return "${dish.name}\n${dish.description}\n" +
                dish.ingredients.joinToString("\n") { "• ${it.name} (${it.weight} г)" }
    }
}

// 3. Абстрактный декоратор
abstract class DishDecorator(protected val wrapped: DishView) : DishView {
    override fun render(dish: Dish): String {
        return wrapped.render(dish)
    }
}

// 4. Конкретный декоратор: "Список покупок" (выводит только ингредиенты и жирным шрифтом)
class ShoppingListDecorator(wrapped: DishView) : DishDecorator(wrapped) {
    override fun render(dish: Dish): String {
        val ingredients = dish.ingredients.joinToString("\n") { "[ ] ${it.name} — ${it.weight} г" }
        return "СПИСОК ПОКУПОК ДЛЯ: ${dish.name}\n$ingredients"
    }
}