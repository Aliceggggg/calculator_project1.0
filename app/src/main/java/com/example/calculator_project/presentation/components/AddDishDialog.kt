package com.example.calculator_project.presentation.components

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.input.TextFieldValue

@Composable
fun AddDishDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {

    var dishName by remember {
        mutableStateOf(
            TextFieldValue("")
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Новое блюдо")
        },

        text = {

            OutlinedTextField(
                value = dishName,
                onValueChange = {
                    dishName = it
                },
                label = {
                    Text("Название")
                }
            )
        },

        confirmButton = {

            Button(
                onClick = {
                    onSave(
                        dishName.text
                    )
                }
            ) {
                Text("Сохранить")
            }

        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {
                Text("Отмена")
            }

        }
    )
}