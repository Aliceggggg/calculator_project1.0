package com.example.calculator_project.domain.command

import com.example.calculator_project.domain.model.Dish
import com.example.calculator_project.domain.model.Ingredient

// 1. Интерфейс команды
interface Command {
    fun execute(): Dish
    fun undo(): Dish
}

// 2. Конкретная команда: Добавление ингредиента
class AddIngredientCommand(
    private val currentDish: Dish,
    private val ingredient: Ingredient
) : Command {

    // Добавляем ингредиент
    override fun execute(): Dish {
        return currentDish.copy(ingredients = currentDish.ingredients + ingredient)
    }

    // Отменяем добавление (удаляем его)
    override fun undo(): Dish {
        return currentDish // Возвращаем блюдо в исходное состояние
    }
}