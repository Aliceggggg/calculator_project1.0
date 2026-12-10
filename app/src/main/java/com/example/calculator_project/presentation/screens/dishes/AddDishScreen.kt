package com.example.calculator_project.presentation.screens.dishes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator_project.CalculatorApplication
import com.example.calculator_project.domain.model.Ingredient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDishScreen(
    dishId: Long?,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as CalculatorApplication
    val viewModel: AddDishViewModel = viewModel(
        factory = AddDishViewModelFactory(application.dishRepository, dishId)
    )

    val uiState by viewModel.uiState.collectAsState()

    var ingredientToDelete by remember { mutableStateOf<Ingredient?>(null) }

    // -ДИАЛОГ ПРОВЕРКИ ОПЕЧАТОК
    if (uiState.suggestedReplacement != null) {
        AlertDialog(
            onDismissRequest = { viewModel.confirmSuggestion(false) },
            title = { Text("Возможная опечатка") },
            text = { Text("Вы имели в виду «${uiState.suggestedReplacement}»?") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmSuggestion(true) }) {
                    Text("Да, исправить")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.confirmSuggestion(false) }) {
                    Text("Нет, оставить как есть")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (dishId == null) "Новое блюдо" else "Редактировать блюдо") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) { Text("Отмена") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // 1. Название и Описание
            OutlinedTextField(
                value = uiState.dishName,
                onValueChange = viewModel::onDishNameChange,
                label = { Text("Название блюда") },
                modifier = Modifier.fillMaxWidth()
            )
            if (uiState.dishNameError != null) {
                Text(uiState.dishNameError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = uiState.dishDescription,
                onValueChange = viewModel::onDishDescriptionChange,
                label = { Text("Рецепт / Описание") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Блок добавления/редактирования ингредиента
            Text(
                text = if (uiState.editingIngredientId == null) "Добавить ингредиент" else "Редактирование ингредиента",
                style = MaterialTheme.typography.titleMedium,
                color = if (uiState.editingIngredientId == null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.ingredientName,
                    onValueChange = viewModel::onIngredientNameChange,
                    label = { Text("Название") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = uiState.ingredientWeight,
                    onValueChange = viewModel::onIngredientWeightChange,
                    label = { Text("Вес (г)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(100.dp)
                )
            }

            if (uiState.ingredientError != null) {
                Text(
                    text = uiState.ingredientError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Кнопки Добавить/Сохранить и Отмена
            Row(modifier = Modifier.fillMaxWidth()) {
                if (uiState.editingIngredientId != null) {
                    OutlinedButton(
                        onClick = viewModel::cancelEditing,
                        modifier = Modifier.weight(1f).padding(end = 4.dp)
                    ) {
                        Text("Отмена")
                    }
                }
                Button(
                    onClick = viewModel::addOrUpdateIngredient,
                    modifier = Modifier.weight(2f),
                    enabled = uiState.ingredientName.isNotBlank() && uiState.ingredientWeight.isNotBlank()
                ) {
                    Text(if (uiState.editingIngredientId == null) "Добавить в список" else "Сохранить изменения")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Список ингредиентов
            Text("Ингредиенты:", style = MaterialTheme.typography.titleMedium)
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(uiState.ingredients) { ingredient ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { viewModel.startEditingIngredient(ingredient) } // Делаем кликабельным
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${ingredient.name} - ${ingredient.weight} г")
                            Row {
                                IconButton(onClick = { viewModel.startEditingIngredient(ingredient) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Редактировать", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { ingredientToDelete = ingredient }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                                }
                            }
                        }
                    }
                }
            }

            // 4. Кнопка сохранения блюда
            Button(
                onClick = { viewModel.saveDish { onBackClick() } },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.dishName.isNotBlank()
            ) {
                Text("Сохранить блюдо")
            }
        }
    }

    // ОКНО ПОДТВЕРЖДЕНИЯ УДАЛЕНИЯ ИНГРЕДИЕНТА
    if (ingredientToDelete != null) {
        AlertDialog(
            onDismissRequest = { ingredientToDelete = null },
            title = { Text("Удалить ингредиент?") },
            text = { Text("Убрать «${ingredientToDelete!!.name}» из рецепта?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeIngredient(ingredientToDelete!!)
                        ingredientToDelete = null
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { ingredientToDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}