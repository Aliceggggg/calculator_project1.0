package com.example.calculator_project.presentation.screens.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator_project.domain.model.*
import com.example.calculator_project.domain.repository.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.calculator_project.data.export.PoiExcelExporter
import android.net.Uri

class CalculatorViewModel(
    private val groupRepository: GroupRepository,
    private val dishRepository: DishRepository,
    private val participantRepository: ParticipantRepository,
    private val savedTripRepository: SavedTripRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripCalculatorUiState())
    val uiState: StateFlow<TripCalculatorUiState> = _uiState

    init {
        viewModelScope.launch {
            groupRepository.getAllGroups().collect { groups ->
                _uiState.update { it.copy(groups = groups) }
            }
        }
        viewModelScope.launch {
            dishRepository.getAllDishes().collect { dishes ->
                _uiState.update { it.copy(dishes = dishes) }
            }
        }
    }

    fun updateDaysCount(value: String) = _uiState.update { it.copy(daysCount = value) }
    fun updateLoadLevel(level: LoadLevel) = _uiState.update { it.copy(loadLevel = level) }
    fun updateTransportCapacity(value: String) =
        _uiState.update { it.copy(transportCapacity = value) }

    fun selectGroup(group: Group) {
        _uiState.update { it.copy(selectedGroup = group) }
        viewModelScope.launch {
            participantRepository.getParticipantsByGroupId(group.id).collect { participants ->
                _uiState.update { it.copy(participants = participants) }
            }
        }
    }

    fun toggleActiveMeal(meal: MealType) {
        _uiState.update {
            val active = it.activeMeals.toMutableSet()
            if (active.contains(meal)) active.remove(meal) else active.add(meal)
            it.copy(activeMeals = active)
        }
    }

    // 1. Выбор блюда (учитывает конкретный прием пищи)
    fun toggleDish(dish: Dish, meal: MealType) {
        _uiState.update {
            val selected = it.selectedDishes.toMutableList()
            // Ищем конкретное блюдо ДЛЯ КОНКРЕТНОГО приема пищи
            val existing = selected.find { sel -> sel.dish.id == dish.id && sel.mealType == meal }

            if (existing != null) {
                selected.remove(existing)
            } else {
                // Добавляем новое блюдо для этого приема
                selected.add(DishSelection(dish = dish, mealType = meal, mealsCount = 1))
            }
            it.copy(selectedDishes = selected)
        }
    }

    // 2. Изменение количества приемов для конкретного блюда и приема
    fun updateDishMeals(dishId: Long, meal: MealType, mealsCount: Int) {
        if (mealsCount < 1) return
        _uiState.update {
            val selected = it.selectedDishes.map { sel ->
                if (sel.dish.id == dishId && sel.mealType == meal) sel.copy(mealsCount = mealsCount) else sel
            }
            it.copy(selectedDishes = selected)
        }
    }

    // 3. Кнопка "Каждый день"
    fun setEveryDay(dishId: Long, meal: MealType) {
        val days = _uiState.value.daysCount.toIntOrNull() ?: 1
        updateDishMeals(dishId, meal, days)
    }

    // 4. Главный расчет
    fun calculateProducts() {
        val state = _uiState.value

        // --- ПРОВЕРКИ ---
        if (state.selectedGroup == null) {
            _uiState.update { it.copy(calculationError = "Сначала выберите группу участников!") }
            return
        }
        if (state.participants.isEmpty()) {
            _uiState.update { it.copy(calculationError = "В выбранной группе нет участников! Добавьте их.") }
            return
        }
        val days = state.daysCount.toIntOrNull()
        if (days == null || days <= 0) {
            _uiState.update { it.copy(calculationError = "Укажите корректное количество дней (больше 0)!") }
            return
        }
        if (state.activeMeals.isEmpty()) {
            _uiState.update { it.copy(calculationError = "Выберите хотя бы один прием пищи в день!") }
            return
        }
        if (state.selectedDishes.isEmpty()) {
            _uiState.update { it.copy(calculationError = "Вы не выбрали ни одного блюда для похода!") }
            return
        }

        _uiState.update { it.copy(calculationError = null) }

        // --- СЧЕТ ПРОДУКТОВ ---
        val groupSize = state.participants.size
        val groupedProducts = mutableMapOf<String, Int>()

        state.selectedDishes.forEach { selection ->
            selection.dish.ingredients.forEach { ingredient ->
                val totalIngredientWeight = ingredient.weight * selection.mealsCount * groupSize
                groupedProducts[ingredient.name] =
                    groupedProducts.getOrDefault(ingredient.name, 0) + totalIngredientWeight
            }
        }

        val result = groupedProducts.map { ProductSummary(name = it.key, weight = it.value) }
        val totalWeightGrams = result.sumOf { it.weight }
        val totalWeightKg = totalWeightGrams / 1000.0

        // --- ФОРМИРОВАНИЕ МЕНЮ ПО ПРИЕМАМ ПИЩИ ---
        val calculatedMealPlan = mutableMapOf<MealType, List<MealPlanItem>>()
        val groupedByMeal = state.selectedDishes.groupBy { it.mealType }

        groupedByMeal.forEach { (mealType, selections) ->
            val planItems = selections.map { selection ->
                val dishBaseWeight = selection.dish.ingredients.sumOf { it.weight }
                val totalDishWeight = dishBaseWeight * selection.mealsCount * groupSize

                MealPlanItem(
                    dish = selection.dish,
                    timesEaten = selection.mealsCount,
                    totalWeightGrams = totalDishWeight
                )
            }
            calculatedMealPlan[mealType] = planItems
        }

        // --- ПРОВЕРКА ЛИМИТОВ И СОХРАНЕНИЕ ---
        if (state.loadLevel == LoadLevel.TRANSPORT) {
            val transportCapacityKg = state.transportCapacity.toDoubleOrNull() ?: 0.0
            if (totalWeightKg > transportCapacityKg) {
                _uiState.update {
                    it.copy(
                        calculationError = "Вес продуктов (%.2f кг) превышает грузоподъемность транспорта (%.2f кг)!".format(
                            totalWeightKg,
                            transportCapacityKg
                        ),
                        calculatedProducts = emptyList(),
                        participantLoads = emptyList(),
                        calculatedMealPlan = emptyMap(),
                        totalWeight = 0
                    )
                }
                return
            }
            _uiState.update {
                it.copy(
                    calculationError = null,
                    calculatedProducts = result,
                    totalWeight = totalWeightGrams,
                    participantLoads = emptyList(),
                    calculatedMealPlan = calculatedMealPlan
                )
            }
        } else {
            val participants = state.participants
            val groupCapacityKg = participants.sumOf { it.maxCarryWeight }

            if (totalWeightKg > groupCapacityKg) {
                _uiState.update {
                    it.copy(
                        calculationError = "Вес продуктов (%.2f кг) превышает общую грузоподъемность группы (%.2f кг)!".format(
                            totalWeightKg,
                            groupCapacityKg
                        ),
                        calculatedProducts = emptyList(),
                        participantLoads = emptyList(),
                        calculatedMealPlan = emptyMap(),
                        totalWeight = 0
                    )
                }
                return
            }

            val participantLoads = mutableListOf<ParticipantLoad>()
            if (groupCapacityKg > 0) {
                participants.forEach { participant ->
                    val share = participant.maxCarryWeight / groupCapacityKg
                    participantLoads.add(
                        ParticipantLoad(
                            participantName = participant.name,
                            assignedWeight = totalWeightKg * share
                        )
                    )
                }
            }

            _uiState.update {
                it.copy(
                    calculationError = null,
                    calculatedProducts = result,
                    totalWeight = totalWeightGrams,
                    participantLoads = participantLoads,
                    calculatedMealPlan = calculatedMealPlan
                )
            }
        }
    }


    fun buildReport(): TripReport? {
        val state = _uiState.value

        val group = state.selectedGroup ?: return null
        val days = state.daysCount.toIntOrNull() ?: return null

        return TripReport(
            groupName = group.name,
            daysCount = days,
            participantCount = state.participants.size,
            loadLevel = state.loadLevel.name,
            // Переводим в килограммы и называем переменную правильно
            totalWeightKg = state.totalWeight / 1000.0,
            mealPlan = state.calculatedMealPlan,
            // ДОБАВЛЯЕМ продукты!
            products = state.calculatedProducts,
            participantLoads = state.participantLoads
        )
    }

    fun exportToExcel(context: Context, onResult: (Uri?) -> Unit) {
        val report = buildReport()

        if (report == null || report.products.isEmpty()) {
            onResult(null)
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val exporter = PoiExcelExporter(context)
            val fileUri = exporter.exportReport(
                groupName = report.groupName,
                daysCount = report.daysCount,
                totalWeightKg = report.totalWeightKg,
                mealPlan = report.mealPlan,
                products = report.products,
                participantLoads = report.participantLoads
            )

            withContext(Dispatchers.Main) {
                onResult(fileUri)
            }
        }
    }

    fun saveCurrentTrip(customName: String, onResult: (Boolean) -> Unit) {
        val report = buildReport()
        if (report == null) {
            onResult(false)
            return
        }

        viewModelScope.launch {
            val savedTrip = SavedTrip(
                // Если пользователь ввел имя — берем его, иначе название группы
                groupName = if (customName.isBlank()) report.groupName else customName,
                daysCount = report.daysCount,
                totalWeightKg = report.totalWeightKg,
                date = System.currentTimeMillis(),
                mealPlan = report.mealPlan,
                products = report.products,
                participantLoads = report.participantLoads
            )
            savedTripRepository.saveTrip(savedTrip)
            onResult(true)
        }
    }
}