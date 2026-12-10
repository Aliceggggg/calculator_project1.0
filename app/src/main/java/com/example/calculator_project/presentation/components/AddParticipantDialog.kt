package com.example.calculator_project.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.calculator_project.domain.model.Participant
import com.example.calculator_project.domain.model.ParticipantType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddParticipantDialog(
    existingParticipants: List<Participant>,
    participantToEdit: Participant? = null,
    onDismiss: () -> Unit,
    onSave: (String, ParticipantType, Double) -> Unit
) {
    // Заполняем поля данными, если это редактирование
    var name by remember { mutableStateOf(participantToEdit?.name ?: "") }
    var weightString by remember { mutableStateOf(participantToEdit?.maxCarryWeight?.toString() ?: "") }
    var type by remember { mutableStateOf(participantToEdit?.type ?: ParticipantType.WOMAN) }
    var expanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (participantToEdit == null) "Новый участник" else "Редактировать участника") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMessage = null },
                    label = { Text("Имя") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = weightString,
                    onValueChange = {
                        if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) {
                            weightString = it
                            errorMessage = null
                        }
                    },
                    label = { Text("Максимальный вес (кг)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = when(type) {
                            ParticipantType.MAN -> "Мужчина"
                            ParticipantType.WOMAN -> "Женщина"
                            ParticipantType.CHILD -> "Ребёнок"
                        },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Тип участника") },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(text = { Text("Мужчина") }, onClick = { type = ParticipantType.MAN; expanded = false; errorMessage = null })
                        DropdownMenuItem(text = { Text("Женщина") }, onClick = { type = ParticipantType.WOMAN; expanded = false; errorMessage = null })
                        DropdownMenuItem(text = { Text("Ребёнок") }, onClick = { type = ParticipantType.CHILD; expanded = false; errorMessage = null })
                    }
                }
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmedName = name.trim()
                    val weight = weightString.toDoubleOrNull()

                    if (trimmedName.isEmpty()) {
                        errorMessage = "Введите имя"
                        return@TextButton
                    }

                    // ВАЖНО: при редактировании мы не должны ругаться на самого себя
                    if (existingParticipants.any { it.name.equals(trimmedName, ignoreCase = true) && it.id != participantToEdit?.id }) {
                        errorMessage = "Участник с таким именем уже есть"
                        return@TextButton
                    }

                    val maxAllowed = when (type) {
                        ParticipantType.MAN -> 30.0
                        ParticipantType.WOMAN -> 15.0
                        ParticipantType.CHILD -> 8.0
                    }

                    if (weight == null || weight <= 0.0) {
                        errorMessage = "Введите корректный вес"
                        return@TextButton
                    }

                    if (weight > maxAllowed) {
                        errorMessage = "Максимум для этого типа: $maxAllowed кг"
                        return@TextButton
                    }

                    onSave(trimmedName, type, weight)
                }
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}