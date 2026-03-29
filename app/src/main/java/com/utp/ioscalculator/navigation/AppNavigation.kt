package com.utp.ioscalculator.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.utp.ioscalculator.history.HistoryView
import com.utp.ioscalculator.calculator.ShowCalculator

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "calculator"
    ) {

        composable("calculator") {
            ShowCalculator(navController = navController)
        }

        composable("history") { // se pasa el estado seleccionado al hacer clic en un elemento
            HistoryView(
                navController = navController,
                onItemClick = { operation, result ->
                    SavedState.operation = operation // Guardamos temporalmente el estado seleccionado
                    SavedState.result = result
                })
        }
    }
}


object SavedState {// Objeto para guardar el estado seleccionado entre pantallas
    var operation: String? = null // Aquí se guardará la operación seleccionada en el historial
    var result: String? = null // Y aquí el de resultado
}