package com.example.calculator_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.calculator_project.presentation.navigation.AppNavigation
import com.example.calculator_project.ui.theme.Calculator_projectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val prefs = remember { context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE) }

            // Вызываем isSystemInDarkTheme() ДО блока remember
            val systemTheme = isSystemInDarkTheme()

            var isDarkTheme by remember {
                mutableStateOf(prefs.getBoolean("is_dark_theme", systemTheme))
            }

            // Функция переключения
            val toggleTheme = {
                val newTheme = !isDarkTheme
                isDarkTheme = newTheme
                prefs.edit().putBoolean("is_dark_theme", newTheme).apply()
            }

            Calculator_projectTheme(darkTheme = isDarkTheme) {
                AppNavigation(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = toggleTheme
                )
            }
        }
    }
}