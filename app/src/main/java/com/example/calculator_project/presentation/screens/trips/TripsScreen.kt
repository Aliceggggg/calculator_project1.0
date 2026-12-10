package com.example.calculator_project.presentation.screens.trips

import androidx.compose.foundation.clickable // <-- ДОБАВИЛИ ИМПОРТ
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
import com.example.calculator_project.domain.model.SavedTrip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsScreen(
    onTripClick: (Long) -> Unit // <-- ДОБАВИЛИ ПАРАМЕТР
) {
    val context = LocalContext.current
    val application = context.applicationContext as CalculatorApplication
    val viewModel: TripsViewModel = viewModel(
        factory = TripsViewModelFactory(application.savedTripRepository)
    )

    val trips by viewModel.savedTrips.collectAsState()

    var tripToDelete by remember { mutableStateOf<SavedTrip?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("История походов") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(trips) { trip ->
                val dateString = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(trip.date))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { onTripClick(trip.id) } // <-- ИСПРАВЛЕНА СКОБКА
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = trip.groupName, style = MaterialTheme.typography.titleLarge)
                            IconButton(onClick = { tripToDelete = trip }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Text(text = "Дата: $dateString", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Дней: ${trip.daysCount}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Общий вес: ${String.format(Locale.getDefault(), "%.2f", trip.totalWeightKg)} кг",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    // ОКНО ПОДТВЕРЖДЕНИЯ УДАЛЕНИЯ ПОХОДА
    if (tripToDelete != null) {
        AlertDialog(
            onDismissRequest = { tripToDelete = null },
            title = { Text("Удалить поход?") },
            text = { Text("Вы уверены, что хотите удалить «${tripToDelete!!.groupName}» из истории?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTrip(tripToDelete!!)
                        tripToDelete = null
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { tripToDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}