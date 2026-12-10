package com.example.calculator_project.presentation.screens.groups

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator_project.CalculatorApplication
import com.example.calculator_project.domain.model.Group

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsScreen(
    onGroupClick: (Long) -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as CalculatorApplication
    val viewModel: GroupsViewModel = viewModel(
        factory = GroupsViewModelFactory(application.groupRepository)
    )

    val uiState by viewModel.uiState.collectAsState()

    // Переменные для диалога создания
    var showDialog by remember { mutableStateOf(false) }
    var newGroupName by remember { mutableStateOf("") }
    var groupError by remember { mutableStateOf<String?>(null) }

    // ПЕРЕМЕННАЯ ДЛЯ УДАЛЕНИЯ
    var groupToDelete by remember { mutableStateOf<Group?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Группы") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Text("+")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(uiState.groups) { group ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = group.name,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )

                        Row {
                            // Кнопка перехода к участникам
                            IconButton(onClick = { onGroupClick(group.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Участники",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Кнопка удаления (ТЕПЕРЬ ОНА ТОЛЬКО ВЫЗЫВАЕТ ОКНО)
                            IconButton(onClick = { groupToDelete = group }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Удалить",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ДИАЛОГ СОЗДАНИЯ ГРУППЫ
    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                groupError = null
            },
            title = { Text("Новая группа") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newGroupName,
                        onValueChange = {
                            newGroupName = it
                            groupError = null
                        },
                        label = { Text("Название группы") }
                    )

                    if (groupError != null) {
                        Text(
                            text = groupError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmedName = newGroupName.trim()
                        if (trimmedName.isEmpty()) {
                            groupError = "Введите название группы"
                            return@TextButton
                        }
                        if (uiState.groups.any { it.name.equals(trimmedName, ignoreCase = true) }) {
                            groupError = "Группа с таким названием уже есть"
                            return@TextButton
                        }

                        viewModel.addGroup(trimmedName)
                        newGroupName = ""
                        showDialog = false
                    }
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                    groupError = null
                }) {
                    Text("Отмена")
                }
            }
        )
    }

    // ДИАЛОГ ПОДТВЕРЖДЕНИЯ УДАЛЕНИЯ
    if (groupToDelete != null) {
        AlertDialog(
            onDismissRequest = { groupToDelete = null },
            title = { Text("Удалить группу?") },
            text = { Text("Вы уверены, что хотите удалить группу «${groupToDelete!!.name}»? Все участники группы также будут удалены.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteGroup(groupToDelete!!)
                        groupToDelete = null // Закрываем окно
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { groupToDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}