package com.example.calculator_project.domain.model

class DishBuilder {
    private var id: Long = 0
    private var name: String = ""
    private var description: String = ""
    private var ingredients: List<Ingredient> = emptyList()

    fun setName(name: String) = apply { this.name = name }
    fun setDescription(description: String) = apply { this.description = description }
    fun setIngredients(ingredients: List<Ingredient>) = apply { this.ingredients = ingredients }

    fun build(): Dish {
        return Dish(id, name, description, ingredients)
    }
}