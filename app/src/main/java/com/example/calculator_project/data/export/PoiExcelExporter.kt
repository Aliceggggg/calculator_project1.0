package com.example.calculator_project.data.export

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.calculator_project.domain.model.MealType
import com.example.calculator_project.domain.model.ParticipantLoad
import com.example.calculator_project.domain.model.ProductSummary
import com.example.calculator_project.presentation.screens.calculator.MealPlanItem
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PoiExcelExporter(
    private val context: Context
) {
    fun exportReport(
        groupName: String,
        daysCount: Int,
        totalWeightKg: Double,
        mealPlan: Map<MealType, List<MealPlanItem>>,
        products: List<ProductSummary>,
        participantLoads: List<ParticipantLoad>
    ): Uri? {
        try {
            val workbook = XSSFWorkbook()
            // ... (ТВОЙ КОД СОЗДАНИЯ ВСЕХ 4 ЛИСТОВ БЕЗ ИЗМЕНЕНИЙ) ...

            // --- ЛИСТ 1 ---
            val sheetOverview = workbook.createSheet("Общая информация")
            var rowNum = 0
            var row = sheetOverview.createRow(rowNum++)
            row.createCell(0).setCellValue("Название группы:")
            row.createCell(1).setCellValue(groupName)
            row = sheetOverview.createRow(rowNum++)
            row.createCell(0).setCellValue("Количество дней:")
            row.createCell(1).setCellValue(daysCount.toDouble())
            row = sheetOverview.createRow(rowNum++)
            row.createCell(0).setCellValue("Общий вес продуктов (кг):")
            row.createCell(1).setCellValue(totalWeightKg)

            // --- ЛИСТ 2 ---
            val sheetMenu = workbook.createSheet("Меню")
            rowNum = 0
            row = sheetMenu.createRow(rowNum++)
            row.createCell(0).setCellValue("Прием пищи")
            row.createCell(1).setCellValue("Блюдо")
            row.createCell(2).setCellValue("Кол-во раз")
            row.createCell(3).setCellValue("Вес на группу (кг)")
            mealPlan.forEach { (mealType, items) ->
                items.forEach { item ->
                    row = sheetMenu.createRow(rowNum++)
                    row.createCell(0).setCellValue(mealType.displayName)
                    row.createCell(1).setCellValue(item.dish.name)
                    row.createCell(2).setCellValue(item.timesEaten.toDouble())
                    row.createCell(3).setCellValue(item.totalWeightGrams / 1000.0)
                }
            }

            // --- ЛИСТ 3 ---
            val sheetShopping = workbook.createSheet("Список закупок")
            rowNum = 0
            row = sheetShopping.createRow(rowNum++)
            row.createCell(0).setCellValue("Продукт")
            row.createCell(1).setCellValue("Общий вес (г)")
            products.forEach { product ->
                row = sheetShopping.createRow(rowNum++)
                row.createCell(0).setCellValue(product.name)
                row.createCell(1).setCellValue(product.weight.toDouble())
            }

            // --- ЛИСТ 4 ---
            if (participantLoads.isNotEmpty()) {
                val sheetLoads = workbook.createSheet("Нагрузка")
                rowNum = 0
                row = sheetLoads.createRow(rowNum++)
                row.createCell(0).setCellValue("Участник")
                row.createCell(1).setCellValue("Нагрузка (кг)")
                participantLoads.forEach { load ->
                    row = sheetLoads.createRow(rowNum++)
                    row.createCell(0).setCellValue(load.participantName)
                    row.createCell(1).setCellValue(load.assignedWeight)
                }
            }

            // 2. Сохраняем во внутреннюю кэш-папку приложения
            val timeStamp = SimpleDateFormat("yyyy_MM_dd", Locale.getDefault()).format(Date())
            val fileName = "TripReport_$timeStamp.xlsx"

            // Создаем папку для шаринга
            val shareDir = File(context.cacheDir, "shared_files")
            if (!shareDir.exists()) shareDir.mkdirs()

            val file = File(shareDir, fileName)
            val outputStream = file.outputStream()

            workbook.write(outputStream)
            outputStream.close()
            workbook.close()

            // 3. Получаем безопасный Uri через FileProvider
            return FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}