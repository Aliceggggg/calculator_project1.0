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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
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

    var showImportDialog by remember { mutableStateOf(false) }

    var importJsonText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Блюда") },
                actions = {
                    IconButton(onClick = {
                        importJsonText = ""
                        showImportDialog = true
                    }) {
                        Icon(Icons.Default.Download, contentDescription = "Импорт")
                    }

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
                        } else {
                            // ЗАГОЛОВОК МЕНЮ
                            Text(
                                text = "Исключить продукты:",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            HorizontalDivider() // Визуальный разделитель
                        }

                        uiState.allIngredients.forEach { ingredient ->
                            val isExcluded = uiState.excludedIngredients.contains(ingredient)
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = isExcluded,
                                            onCheckedChange = { viewModel.toggleExcludedIngredient(ingredient) }
                                        )
                                        Text(
                                            text = ingredient,
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    }
                                },
                                onClick = { viewModel.toggleExcludedIngredient(ingredient) }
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

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    label = { Text("Поиск по названию") },
                    placeholder = { Text("Например: Гречка") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Поиск")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    singleLine = true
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
                    onDeleteClick = { dishToDelete = dish },
                    onShareClick = {
                        val json = viewModel.exportDishToJson(dish)
                        val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, json)
                        }
                        context.startActivity(android.content.Intent.createChooser(shareIntent, "Поделиться рецептом"))
                    }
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

    // ДИАЛОГ ИМПОРТА РЕЦЕПТА
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Импорт рецепта") },
            text = {
                Column {
                    Text("Вставьте текст рецепта (JSON), которым с вами поделились:", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = importJsonText,
                        onValueChange = { importJsonText = it },
                        label = { Text("Код рецепта") },
                        modifier = Modifier.fillMaxWidth().height(150.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.importDishFromJson(importJsonText) { success ->
                            if (success) {
                                android.widget.Toast.makeText(context, "Блюдо успешно добавлено!", android.widget.Toast.LENGTH_SHORT).show()
                                showImportDialog = false
                            } else {
                                android.widget.Toast.makeText(context, "Ошибка: неверный код рецепта", android.widget.Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                ) {
                    Text("Импортировать")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}