package com.example.calculator_project.presentation.screens.trips

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator_project.CalculatorApplication
import com.example.calculator_project.data.export.PoiExcelExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedTripDetailsScreen(
    tripId: Long,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as CalculatorApplication
    val viewModel: SavedTripDetailsViewModel = viewModel(
        factory = SavedTripDetailsViewModelFactory(application.savedTripRepository, tripId)
    )

    val trip by viewModel.trip.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали похода") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        if (trip == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val t = trip!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(t.groupName, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Дней: ${t.daysCount}", style = MaterialTheme.typography.titleMedium)
                Text("Общий вес: ${String.format("%.2f", t.totalWeightKg)} кг", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

                Spacer(modifier = Modifier.height(24.dp))

                // Меню по приемам пищи
                Text("Меню по приемам пищи", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                t.mealPlan.forEach { (mealType, items) ->
                    Text(mealType.displayName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
                    items.forEach { item ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(item.dish.name, style = MaterialTheme.typography.bodyLarge)
                                Text("Раз: ${item.timesEaten} | Вес: ${String.format("%.2f", item.totalWeightGrams / 1000.0)} кг", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Список продуктов
                Text("Список продуктов", style = MaterialTheme.typography.titleLarge)
                t.products.forEach { product ->
                    Text("• ${product.name}: ${product.weight} г")
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Кнопка Поделиться
                Button(
                    onClick = {
                        coroutineScope.launch(Dispatchers.IO) {
                            val exporter = PoiExcelExporter(context)
                            val uri = exporter.exportReport(
                                groupName = t.groupName,
                                daysCount = t.daysCount,
                                totalWeightKg = t.totalWeightKg,
                                mealPlan = t.mealPlan,
                                products = t.products,
                                participantLoads = t.participantLoads
                            )
                            withContext(Dispatchers.Main) {
                                if (uri != null) {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Отправить отчет"))
                                } else {
                                    Toast.makeText(context, "Ошибка экспорта", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Text("Поделиться (.xlsx)")
                }
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}