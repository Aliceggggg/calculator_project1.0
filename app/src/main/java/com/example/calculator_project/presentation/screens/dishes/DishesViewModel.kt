package com.example.calculator_project.presentation.screens.dishes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator_project.domain.model.Dish
import com.example.calculator_project.domain.model.Ingredient
import com.example.calculator_project.domain.model.MealType
import com.example.calculator_project.domain.repository.DishRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DishesViewModel(
    private val repository: DishRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DishUiState())
    val uiState: StateFlow<DishUiState> = _uiState

    private var allDishes: List<Dish> = emptyList()
    private var isSeeded = false

    init {
        viewModelScope.launch {
            repository.getAllDishes().collect { dishes ->
                if (dishes.isEmpty() && !isSeeded) {
                    isSeeded = true
                    seedDefaultDishes()
                } else {
                    allDishes = dishes
                    updateFilteredDishes()
                }
            }
        }
    }

    fun toggleExcludedIngredient(ingredientName: String) {
        _uiState.update { currentState ->
            val newExcluded = currentState.excludedIngredients.toMutableSet()
            if (newExcluded.contains(ingredientName)) {
                newExcluded.remove(ingredientName)
            } else {
                newExcluded.add(ingredientName)
            }
            currentState.copy(excludedIngredients = newExcluded)
        }
        updateFilteredDishes()
    }

    // Функция для изменения строки поиска
    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        updateFilteredDishes() // Применяем фильтр при каждом вводе буквы
    }

    // Обновляем функцию фильтрации
    private fun updateFilteredDishes() {
        val currentState = _uiState.value

        // Начинаем с полного списка
        var filtered = allDishes

        // Фильтруем по ингредиентам (твоя старая логика)
        if (currentState.excludedIngredients.isNotEmpty()) {
            filtered = filtered.filter { dish ->
                dish.ingredients.none { it.name in currentState.excludedIngredients }
            }
        }

        // Фильтруем по названию (поиск)
        if (currentState.searchQuery.isNotBlank()) {
            filtered = filtered.filter { dish ->
                dish.name.contains(currentState.searchQuery.trim(), ignoreCase = true)
            }
        }

        // Собираем уникальные ингредиенты
        val uniqueIngredients = allDishes
            .flatMap { it.ingredients }
            .map { it.name }
            .distinct()
            .sorted()

        _uiState.update {
            it.copy(
                dishes = filtered,
                dishCount = filtered.size,
                allIngredients = uniqueIngredients
            )
        }
    }
    fun deleteDish(dish: Dish) {
        viewModelScope.launch {
            repository.deleteDish(dish)
        }
    }

    private suspend fun seedDefaultDishes() {
        val defaults = listOf(
            Dish(
                name = "Гречка с тушёнкой",
                description = "Классика похода. Варим гречку, в конце добавляем тушёнку и специи. Сытно и быстро.",
                ingredients = listOf(
                    Ingredient(name = "Гречка", weight = 200),
                    Ingredient(name = "Тушёнка", weight = 300),
                    Ingredient(name = "Лук сушеный", weight = 20),
                    Ingredient(name = "Соль", weight = 10)
                ),
                mealTypes = listOf(MealType.LUNCH, MealType.DINNER)
            ),
            Dish(
                name = "Макароны с сыром и колбасой",
                description = "Быстрый ужин. Варим макароны, сливаем воду, добавляем нарезанную колбасу и плавленый сыр.",
                ingredients = listOf(
                    Ingredient(name = "Макароны", weight = 250),
                    Ingredient(name = "Колбаса сырокопченая", weight = 200),
                    Ingredient(name = "Сыр плавленый", weight = 100)
                ),
                mealTypes = listOf(MealType.LUNCH, MealType.DINNER)
            ),
            Dish(
                name = "Овсянка с сухофруктами",
                description = "Идеальный завтрак. Заливаем овсянку кипятком, добавляем сухофрукты, орехи и сахар по вкусу.",
                ingredients = listOf(
                    Ingredient(name = "Овсяные хлопья", weight = 150),
                    Ingredient(name = "Сухофрукты", weight = 100),
                    Ingredient(name = "Сахар", weight = 50)
                ),
                mealTypes = listOf(MealType.BREAKFAST, MealType.SNACK)
            ),
            Dish(
                name = "Суп из пакета",
                description = "Самый ленивый вариант обеда. Кипятим воду, высыпаем содержимое пакета, варим 10 минут.",
                ingredients = listOf(
                    Ingredient(name = "Суп в пакете", weight = 60),
                    Ingredient(name = "Сухарики", weight = 50)
                ),
                mealTypes = listOf(MealType.LUNCH, MealType.DINNER)
            ),
            Dish(
                name = "Рис с курицей и овощами",
                description = "Варим рис. Отдельно обжариваем курицу (или берем тушеную), смешиваем с рисом и сушеными овощами.",
                ingredients = listOf(
                    Ingredient(name = "Рис", weight = 250),
                    Ingredient(name = "Курица сублимированная", weight = 150),
                    Ingredient(name = "Овощная смесь", weight = 50)
                ),
                mealTypes = listOf(MealType.LUNCH, MealType.DINNER)
            ),
            Dish(
                name = "Бутерброды с паштетом",
                description = "Перекус на привале. Хлеб (или галеты) намазываем паштетом.",
                ingredients = listOf(
                    Ingredient(name = "Хлеб/Галеты", weight = 200),
                    Ingredient(name = "Паштет", weight = 150)
                ),
                mealTypes = listOf(MealType.LUNCH, MealType.DINNER,MealType.BREAKFAST, MealType.SNACK)
            ),
            Dish(
                name = "Чай с сахаром и лимоном",
                description = "Согревающий напиток. Кипятим воду, завариваем чай, добавляем сахар и сушеный лимон.",
                ingredients = listOf(
                    Ingredient(name = "Чай в пакетиках", weight = 20),
                    Ingredient(name = "Сахар", weight = 100),
                    Ingredient(name = "Лимон сушеный", weight = 30)
                ),
                mealTypes = listOf(MealType.BREAKFAST, MealType.SNACK)
            ),
            Dish(
                name = "Картофельное пюре с луком",
                description = "Быстрый гарнир. Заливаем пюре кипятком, добавляем обжаренный сушеный лук и масло.",
                ingredients = listOf(
                    Ingredient(name = "Пюре картофельное", weight = 200),
                    Ingredient(name = "Лук сушеный", weight = 30),
                    Ingredient(name = "Масло топленое", weight = 50)
                ),
                mealTypes = listOf(MealType.LUNCH, MealType.DINNER)
            ),
            Dish(
                name = "Кускус с овощами",
                description = "Заливаем кускус кипятком на 5 минут. Добавляем сушеные овощи и специи.",
                ingredients = listOf(
                    Ingredient(name = "Кускус", weight = 200),
                    Ingredient(name = "Овощная смесь", weight = 50),
                    Ingredient(name = "Специи", weight = 10)
                ),
                mealTypes = listOf(MealType.LUNCH, MealType.DINNER)
            ),
            Dish(
                name = "Энергетический перекус",
                description = "Смесь орехов, сухофруктов и шоколада для быстрого восстановления сил на переходе.",
                ingredients = listOf(
                    Ingredient(name = "Орехи", weight = 100),
                    Ingredient(name = "Изюм", weight = 100),
                    Ingredient(name = "Шоколад", weight = 100)
                ),
                mealTypes = listOf(MealType.BREAKFAST, MealType.SNACK)
            )
        )

        defaults.forEach { dish ->
            repository.addDish(dish)
        }
    }

    fun loadDefaultDishes() {
        viewModelScope.launch {
            seedDefaultDishes()
        }
    }

    // Экспорт блюда в JSON-строку
    fun exportDishToJson(dish: Dish): String {
        return Gson().toJson(dish)
    }

    // Импорт блюда из JSON-строки
    fun importDishFromJson(json: String, onResult: (Boolean) -> Unit) {
        try {
            val gson = Gson()
            val importedDish = gson.fromJson(json, Dish::class.java)

            if (importedDish != null && importedDish.name.isNotBlank()) {
                viewModelScope.launch {
                    // Сбрасываем ID в 0, чтобы база данных сама присвоила новый
                    val dishToSave = importedDish.copy(id = 0)
                    repository.addDish(dishToSave)
                    onResult(true)
                }
            } else {
                onResult(false)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            onResult(false)
        }
    }
}