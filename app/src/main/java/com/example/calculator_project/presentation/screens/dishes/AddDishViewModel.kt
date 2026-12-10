package com.example.calculator_project.presentation.screens.dishes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator_project.domain.model.Dish
import com.example.calculator_project.domain.model.Ingredient
import com.example.calculator_project.domain.repository.DishRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

class AddDishViewModel(
    private val repository: DishRepository,
    private val dishId: Long? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddDishUiState())
    val uiState: StateFlow<AddDishUiState> = _uiState

    init {
        viewModelScope.launch {
            // Загружаем все уникальные ингредиенты для проверки опечаток
            val allDishes = repository.getAllDishes().first()
            val uniqueIngredients = allDishes.flatMap { it.ingredients }.map { it.name }.toSet()
            _uiState.update { it.copy(allExistingIngredients = uniqueIngredients) }

            // Если редактируем блюдо, загружаем его данные
            if (dishId != null && dishId != 0L) {
                repository.getDishById(dishId)?.let { dish ->
                    _uiState.update {
                        it.copy(
                            dishName = dish.name,
                            dishDescription = dish.description,
                            ingredients = dish.ingredients
                        )
                    }
                }
            }
        }
    }

    // --- ФОРМАТИРОВАНИЕ (Первая заглавная) ---
    private fun String.capitalizeFirst(): String {
        if (this.isEmpty()) return this
        return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    }

    fun onDishNameChange(name: String) {
        _uiState.update { it.copy(dishName = name, dishNameError = null) }
    }

    fun onDishDescriptionChange(desc: String) {
        _uiState.update { it.copy(dishDescription = desc) }
    }

    fun onIngredientNameChange(name: String) {
        _uiState.update { it.copy(ingredientName = name, ingredientError = null) }
    }

    fun onIngredientWeightChange(weight: String) {
        _uiState.update { it.copy(ingredientWeight = weight, ingredientError = null) }
    }

    // --- РЕДАКТИРОВАНИЕ ИНГРЕДИЕНТА ---
    fun startEditingIngredient(ingredient: Ingredient) {
        _uiState.update {
            it.copy(
                editingIngredientId = ingredient.id,
                ingredientName = ingredient.name,
                ingredientWeight = ingredient.weight.toString(),
                ingredientError = null
            )
        }
    }

    fun cancelEditing() {
        _uiState.update {
            it.copy(
                editingIngredientId = null,
                ingredientName = "",
                ingredientWeight = "",
                ingredientError = null
            )
        }
    }

    // --- ДОБАВЛЕНИЕ / СОХРАНЕНИЕ ИНГРЕДИЕНТА ---
    fun addOrUpdateIngredient() {
        val currentState = _uiState.value
        // Применяем форматирование (первая буква заглавная)
        val rawName = currentState.ingredientName.trim()
        val formattedName = rawName.capitalizeFirst()
        val weightString = currentState.ingredientWeight.trim()

        if (formattedName.isEmpty()) {
            _uiState.update { it.copy(ingredientError = "Введите название") }
            return
        }
        val weight = weightString.toIntOrNull()
        if (weight == null || weight <= 0) {
            _uiState.update { it.copy(ingredientError = "Вес должен быть больше 0") }
            return
        }

        // Проверка на дубликат (исключая текущий редактируемый ингредиент)
        if (currentState.ingredients.any { it.name.equals(formattedName, ignoreCase = true) && it.id != currentState.editingIngredientId }) {
            _uiState.update { it.copy(ingredientError = "Такой ингредиент уже есть в блюде") }
            return
        }

        // Проверка на опечатки (только если мы добавляем НОВЫЙ ингредиент)
        if (currentState.editingIngredientId == null) {
            val suggestion = findSimilarIngredient(formattedName, currentState.allExistingIngredients)
            if (suggestion != null && suggestion != formattedName) {
                // Нашли похожий! Показываем плашку
                _uiState.update { it.copy(suggestedReplacement = suggestion) }
                return // Прерываем добавление, ждем ответа пользователя
            }
        }

        // Если всё ок, сохраняем
        saveIngredientToState(formattedName, weight)
    }

    // --- ПОДТВЕРЖДЕНИЕ ЗАМЕНЫ (Опечатка) ---
    fun confirmSuggestion(isAccepted: Boolean) {
        val currentState = _uiState.value
        val weight = currentState.ingredientWeight.toIntOrNull() ?: return

        // Если нажали "Да" — берем предложенный вариант, иначе — то, что написал пользователь
        val finalName = if (isAccepted) {
            currentState.suggestedReplacement ?: currentState.ingredientName
        } else {
            currentState.ingredientName.capitalizeFirst()
        }

        _uiState.update { it.copy(suggestedReplacement = null) }
        saveIngredientToState(finalName, weight)
    }

    private fun saveIngredientToState(name: String, weight: Int) {
        val currentState = _uiState.value
        val editingId = currentState.editingIngredientId

        if (editingId != null) {
            // Обновляем существующий
            val newList = currentState.ingredients.map {
                if (it.id == editingId) it.copy(name = name, weight = weight) else it
            }
            _uiState.update {
                it.copy(ingredients = newList, editingIngredientId = null, ingredientName = "", ingredientWeight = "")
            }
        } else {
            // Добавляем новый
            val newIngredient = Ingredient(id = System.currentTimeMillis(), name = name, weight = weight)
            _uiState.update {
                it.copy(ingredients = it.ingredients + newIngredient, ingredientName = "", ingredientWeight = "")
            }
        }
    }

    fun removeIngredient(ingredient: Ingredient) {
        _uiState.update { it.copy(ingredients = it.ingredients - ingredient) }
    }

    fun saveDish(onSuccess: () -> Unit) {
        val currentState = _uiState.value
        val trimmedName = currentState.dishName.trim().capitalizeFirst() // Форматируем название блюда

        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(dishNameError = "Название блюда не может быть пустым") }
            return
        }

        viewModelScope.launch {
            val existingDishes = repository.getAllDishes().first()
            if (existingDishes.any { it.name.equals(trimmedName, ignoreCase = true) && it.id != (dishId ?: 0L) }) {
                _uiState.update { it.copy(dishNameError = "Блюдо с таким названием уже есть") }
                return@launch
            }

            val dishToSave = Dish(
                id = dishId ?: 0L,
                name = trimmedName,
                description = if (currentState.dishDescription.isBlank()) "Рецепт пока не добавлен" else currentState.dishDescription,
                ingredients = currentState.ingredients
            )

            if (dishId != null && dishId != 0L) {
                repository.updateDish(dishToSave)
            } else {
                repository.addDish(dishToSave)
            }
            onSuccess()
        }
    }

    // --- АЛГОРИТМ ПОИСКА ОПЕЧАТОК (Расстояние Левенштейна) ---
    private fun findSimilarIngredient(input: String, existing: Set<String>): String? {
        if (input.length < 3) return null // Слишком короткие слова не проверяем
        var closestMatch: String? = null
        var minDistance = 3 // Максимально допустимое количество ошибок (например, "сол" и "соль" - 1 ошибка)

        for (ingredient in existing) {
            // Сравниваем в нижнем регистре, чтобы не ловить ложные срабатывания из-за букв
            val distance = levenshtein(input.lowercase(), ingredient.lowercase())
            if (distance < minDistance) {
                minDistance = distance
                closestMatch = ingredient
            }
        }
        return closestMatch
    }

    // Функция расчета расстояния Левенштейна
    private fun levenshtein(lhs: CharSequence, rhs: CharSequence): Int {
        val lhsLength = lhs.length + 1
        val rhsLength = rhs.length + 1
        var cost = Array(lhsLength) { it }
        var newCost = Array(lhsLength) { 0 }

        for (i in 1 until rhsLength) {
            newCost[0] = i
            for (j in 1 until lhsLength) {
                val match = if (lhs[j - 1] == rhs[i - 1]) 0 else 1
                val costReplace = cost[j - 1] + match
                val costInsert = cost[j] + 1
                val costDelete = newCost[j - 1] + 1
                newCost[j] = minOf(costInsert, costDelete, costReplace)
            }
            val swap = cost
            cost = newCost
            newCost = swap
        }
        return cost[lhsLength - 1]
    }
}