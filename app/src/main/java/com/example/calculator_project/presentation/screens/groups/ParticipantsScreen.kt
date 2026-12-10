package com.example.calculator_project.presentation.screens.groups

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator_project.CalculatorApplication
import com.example.calculator_project.domain.model.Participant
import com.example.calculator_project.domain.model.ParticipantType
import com.example.calculator_project.presentation.components.AddParticipantDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParticipantsScreen(groupId: Long) {
    val context = LocalContext.current
    val application = context.applicationContext as CalculatorApplication
    val viewModel: ParticipantsViewModel = viewModel(
        factory = ParticipantsViewModelFactory(application.participantRepository, groupId)
    )

    val uiState by viewModel.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    // хранит участника, которого мы редактируем (или null, если создаем нового)
    var participantToEdit by remember { mutableStateOf<Participant?>(null) }

    var participantToDelete by remember { mutableStateOf<Participant?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Участники похода") }) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    participantToEdit = null // Сбрасываем, значит будем создавать
                    showDialog = true
                }
            ) {
                Text("+")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            items(uiState.participants) { participant ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clickable { // НОВОЕ: Делаем карточку кликабельной
                            participantToEdit = participant
                            showDialog = true
                        }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = participant.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = when(participant.type) {
                                    ParticipantType.MAN -> "Мужчина"
                                    ParticipantType.WOMAN -> "Женщина"
                                    ParticipantType.CHILD -> "Ребёнок"
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(text = "Может нести: ${participant.maxCarryWeight} кг", style = MaterialTheme.typography.bodyMedium)
                        }

                        IconButton(onClick = { participantToDelete = participant }) {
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

    // Вызов диалога
    if (showDialog) {
        AddParticipantDialog(
            existingParticipants = uiState.participants,
            participantToEdit = participantToEdit,
            onDismiss = {
                showDialog = false
                participantToEdit = null
            },
            onSave = { name, type, weight ->
                val currentEditing = participantToEdit
                if (currentEditing == null) {
                    // Если никого не редактировали — создаем нового
                    viewModel.addParticipant(name, type, weight)
                } else {
                    // Если редактировали — обновляем существующего
                    viewModel.updateParticipant(
                        currentEditing.copy(
                            name = name,
                            type = type,
                            maxCarryWeight = weight
                        )
                    )
                }
                showDialog = false
                participantToEdit = null
            }
        )
    }

    // ОКНО ПОДТВЕРЖДЕНИЯ УДАЛЕНИЯ УЧАСТНИКА
    if (participantToDelete != null) {
        AlertDialog(
            onDismissRequest = { participantToDelete = null },
            title = { Text("Удалить участника?") },
            text = { Text("Вы уверены, что хотите удалить «${participantToDelete!!.name}» из группы?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteParticipant(participantToDelete!!)
                        participantToDelete = null
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { participantToDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}