package com.example.calculator_project.data.export

import com.example.calculator_project.presentation.screens.calculator.TripReport

interface ExcelExporter {

    suspend fun export(
        report: TripReport
    )

}