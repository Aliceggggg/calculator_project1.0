package com.example.calculator_project.presentation.screens.dishes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.* // <-- Здесь скрыты нужные импорты
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator_project.CalculatorApplication
import com.example.calculator_project.domain.model.Dish
import com.example.calculator_project.presentation.components.DishItem

// ВАЖНО: Явно добавляем эти два импорта, если их не было!
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DishesScreen(
    onAddDishClick: () -> Unit,
    onDishClick: (Dish) -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as CalculatorApplication

    val viewModel: DishesViewModel = viewModel(
        factory = DishesViewModelFactory(application.dishRepository)
    )

    // Если здесь ошибка про delegate, значит не хватает импорта getValue
    val uiState by viewModel.uiState.collectAsState()

    var showFilterMenu by remember { mutableStateOf(false) }

    var dishToDelete by remember { mutableStateOf<Dish?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Блюда") },
                actions = {
                    IconButton(onClick = { showFilterMenu = true }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Фильтр")
                    }

                    DropdownMenu(
                        expanded = showFilterMenu,
                        onDismissRequest = { showFilterMenu = false },
                        modifier = Modifier.heightIn(max = 400.dp)
                    ) {
                        if (uiState.allIngredients.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Нет ингредиентов") },
                                onClick = { }
                            )
                        }

                        uiState.allIngredients.forEach { ingredient ->
                            val isExcluded = uiState.excludedIngredients.contains(ingredient)

                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = isExcluded,
                                            onCheckedChange = {
                                                viewModel.toggleExcludedIngredient(ingredient)
                                            }
                                        )
                                        Text(
                                            text = "Без: $ingredient",
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    }
                                },
                                onClick = {
                                    viewModel.toggleExcludedIngredient(ingredient)
                                }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAddDishClick() }) {
                Text("+")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item {
                Text(
                    text = "Показано блюд: ${uiState.dishCount}",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (uiState.dishes.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Список блюд пуст",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Кнопка принудительной загрузки заготовок
                        Button(
                            onClick = { viewModel.loadDefaultDishes() }
                        ) {
                            Text("Загрузить стандартные блюда")
                        }
                    }
                }
            }

            items(uiState.dishes) { dish ->
                DishItem(
                    dish = dish,
                    onClick = { onDishClick(dish) },
                    onDeleteClick = { dishToDelete = dish }
                )
            }
        }
    }

    // ОКНО ПОДТВЕРЖДЕНИЯ УДАЛЕНИЯ
    if (dishToDelete != null) {
        AlertDialog(
            onDismissRequest = { dishToDelete = null },
            title = { Text("Удалить блюдо?") },
            text = { Text("Вы уверены, что хотите удалить «${dishToDelete!!.name}»? Это действие нельзя отменить.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteDish(dishToDelete!!)
                        dishToDelete = null // Закрываем окно
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { dishToDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}