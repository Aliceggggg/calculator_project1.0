package com.example.calculator_project.presentation.screens.calculator

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator_project.CalculatorApplication
import com.example.calculator_project.domain.model.LoadLevel
import com.example.calculator_project.domain.model.MealType
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CalculatorScreen() {
    val context = LocalContext.current
    val application = context.applicationContext as CalculatorApplication
    val viewModel: CalculatorViewModel = viewModel(
        factory = CalculatorViewModelFactory(
            application.groupRepository,
            application.dishRepository,
            application.participantRepository,
            application.savedTripRepository // <-- Не забудь это!
        )
    )

    val uiState by viewModel.uiState.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    var loadLevelExpanded by remember { mutableStateOf(false) }

    // --- ПЕРЕМЕННЫЕ ДЛЯ ОКНА СОХРАНЕНИЯ ---
    var showSaveDialog by remember { mutableStateOf(false) }
    var tripNameInput by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.calculatedMealPlan, uiState.calculationError) {
        if (uiState.calculatedMealPlan.isNotEmpty() || uiState.calculationError != null) {
            coroutineScope.launch {
                scrollState.animateScrollTo(scrollState.maxValue)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text("Калькулятор похода", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        // --- ГРУППА ---
        Text("Группа", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = uiState.selectedGroup?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Выберите группу") },
                modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                uiState.groups.forEach { group ->
                    DropdownMenuItem(
                        text = { Text(group.name) },
                        onClick = { viewModel.selectGroup(group); expanded = false }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- ДНИ ---
        OutlinedTextField(
            value = uiState.daysCount,
            onValueChange = { viewModel.updateDaysCount(it) },
            label = { Text("Количество дней") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- ПРИЕМЫ ПИЩИ ---
        Text("Какие приемы пищи будут в течение дня?", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MealType.values().forEach { meal ->
                FilterChip(
                    selected = uiState.activeMeals.contains(meal),
                    onClick = { viewModel.toggleActiveMeal(meal) },
                    label = { Text(meal.displayName) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- УРОВЕНЬ НАГРУЗКИ ---
        Text("Как доставляем продукты?")
        Spacer(modifier = Modifier.height(8.dp))
        ExposedDropdownMenuBox(expanded = loadLevelExpanded, onExpandedChange = { loadLevelExpanded = !loadLevelExpanded }) {
            OutlinedTextField(
                value = when(uiState.loadLevel) {
                    LoadLevel.INDIVIDUAL -> "Каждый несет сам"
                    LoadLevel.TRANSPORT -> "На транспорте (лодка, авто)"
                },
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = loadLevelExpanded, onDismissRequest = { loadLevelExpanded = false }) {
                DropdownMenuItem(text = { Text("Каждый несет сам") }, onClick = { viewModel.updateLoadLevel(LoadLevel.INDIVIDUAL); loadLevelExpanded = false })
                DropdownMenuItem(text = { Text("На транспорте") }, onClick = { viewModel.updateLoadLevel(LoadLevel.TRANSPORT); loadLevelExpanded = false })
            }
        }

        if (uiState.loadLevel == LoadLevel.TRANSPORT) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = uiState.transportCapacity,
                onValueChange = { viewModel.updateTransportCapacity(it) },
                label = { Text("Грузоподъемность транспорта (кг)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- ВЫБОР БЛЮД ПО КАТЕГОРИЯМ ---
        Text("Выберите блюда", style = MaterialTheme.typography.titleLarge)

        uiState.activeMeals.forEach { meal ->
            val dishesForMeal = uiState.dishes.filter { it.mealTypes.contains(meal) }

            if (dishesForMeal.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(meal.displayName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

                dishesForMeal.forEach { dish ->
                    val selection = uiState.selectedDishes.find { it.dish.id == dish.id && it.mealType == meal }
                    val isSelected = selection != null

                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { viewModel.toggleDish(dish, meal) }
                                )
                                Text(text = dish.name, modifier = Modifier.weight(1f))
                            }

                            if (isSelected) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(start = 48.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { viewModel.updateDishMeals(dish.id, meal, selection!!.mealsCount - 1) }) {
                                        Icon(Icons.Default.Remove, contentDescription = "Меньше")
                                    }
                                    Text("${selection.mealsCount} раз(а)", style = MaterialTheme.typography.titleMedium)
                                    IconButton(onClick = { viewModel.updateDishMeals(dish.id, meal, selection.mealsCount + 1) }) {
                                        Icon(Icons.Default.Add, contentDescription = "Больше")
                                    }

                                    Spacer(modifier = Modifier.weight(1f))
                                    TextButton(onClick = { viewModel.setEveryDay(dish.id, meal) }) {
                                        Text("Каждый день")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.calculateProducts() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Рассчитать")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- РЕЗУЛЬТАТЫ ---
        if (uiState.calculationError != null) {
            Text(
                text = uiState.calculationError!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (uiState.totalWeight > 0) {
            Text(
                text = "Общий вес продуктов: ${String.format("%.2f", uiState.totalWeight / 1000.0)} кг",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // --- БЛОК МЕНЮ ПО ПРИЕМАМ ПИЩИ ---
        if (uiState.calculatedMealPlan.isNotEmpty() && uiState.calculationError == null) {
            Text("Меню по приемам пищи", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))

            uiState.calculatedMealPlan.forEach { (mealType, items) ->
                Text(
                    text = mealType.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                items.forEach { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = item.dish.name, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "Раз: ${item.timesEaten} | Вес на группу: ${String.format("%.2f", item.totalWeightGrams / 1000.0)} кг",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (item.dish.ingredients.isNotEmpty()) {
                                Text(
                                    text = "Состав: " + item.dish.ingredients.joinToString { "${it.name} (${it.weight}г)" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // --- СПИСОК ПРОДУКТОВ ---
        if (uiState.calculatedProducts.isNotEmpty()) {
            Text("Список продуктов", style = MaterialTheme.typography.titleLarge)
            uiState.calculatedProducts.forEach { product ->
                Text("• ${product.name}: ${product.weight} г")
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // --- РАСПРЕДЕЛЕНИЕ НАГРУЗКИ ---
        if (uiState.loadLevel == LoadLevel.INDIVIDUAL && uiState.participantLoads.isNotEmpty()) {
            Text("Кто сколько понесет", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            uiState.participantLoads.forEach { load ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(load.participantName)
                    Text("${String.format("%.2f", load.assignedWeight)} кг", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            }
        } else if (uiState.loadLevel == LoadLevel.TRANSPORT && uiState.totalWeight > 0 && uiState.calculationError == null) {
            Text(
                text = "Транспорт справится с грузом! Никто ничего не несет на себе.",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        // --- БЛОК СОХРАНЕНИЯ И ЭКСПОРТА (В САМОМ НИЗУ) ---
        if (uiState.calculatedProducts.isNotEmpty() && uiState.calculationError == null) {
            Spacer(modifier = Modifier.height(32.dp))

            // Кнопка СОХРАНИТЬ
            Button(
                onClick = {
                    tripNameInput = uiState.selectedGroup?.name ?: "Мой поход"
                    showSaveDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Сохранить поход в историю")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Кнопка ПОДЕЛИТЬСЯ
            Button(
                onClick = {
                    viewModel.exportToExcel(context) { uri ->
                        if (uri != null) {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                putExtra(Intent.EXTRA_SUBJECT, "Отчет о походе")
                                putExtra(Intent.EXTRA_TEXT, "План похода и список продуктов.")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Отправить отчет через..."))
                        } else {
                            Toast.makeText(context, "Ошибка при создании файла", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Text("Поделиться расчетами (.xlsx)")
            }
            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    // --- ДИАЛОГ СОХРАНЕНИЯ (ВНУТРИ ФУНКЦИИ, НО ВНЕ COLUMN) ---
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Название похода") },
            text = {
                OutlinedTextField(
                    value = tripNameInput,
                    onValueChange = { tripNameInput = it },
                    label = { Text("Введите название") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.saveCurrentTrip(tripNameInput) { success ->
                            val msg = if (success) "Поход сохранен!" else "Ошибка сохранения"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                        showSaveDialog = false
                    }
                ) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Отмена") }
            }
        )
    }
}