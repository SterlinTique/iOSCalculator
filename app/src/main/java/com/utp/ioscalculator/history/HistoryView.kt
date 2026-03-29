package com.utp.ioscalculator.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HistoryView(
    navController: NavController,
    viewModel: HistoryViewModel = viewModel(),
    onItemClick: (String, String) -> Unit
) {

    val history = viewModel.history.value
    val isEditing = viewModel.isEditing.value
    val selected = viewModel.selectedItems.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .padding(16.dp)
    ) {

        // encabezado con botones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            // boton izquierda
            Text(
                text = if (isEditing) "Cancelar" else "Editar",
                color = Color.Gray,
                modifier = Modifier.clickable {
                    viewModel.toggleEdit()
                }
            )

            // boton derecho
            Text(
                text = if (isEditing) {
                    if (selected.isEmpty()) "Borrar todo" else "Borrar"
                } else "X",
                color = Color.Gray,
                modifier = Modifier.clickable {

                    if (isEditing) {
                        viewModel.deleteSelectedOrAll()
                    } else {
                        navController.popBackStack()
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // lista de operaciones
        LazyColumn {

            items(history) { item ->

                val isSelected = selected.contains(item.id)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {

                            if (isEditing) {
                                viewModel.toggleSelection(item.id)
                            } else {
                                // devolver operación a calculadora
                                onItemClick(item.operation, item.result)
                                navController.popBackStack()
                            }
                        }
                        .background( // Resalta el fondo si el item está seleccionado
                            if (isSelected) Color(0xFF3A3A3A) else Color.Transparent
                        )
                        .padding(vertical = 12.dp)
                ) {

                    Text(
                        text = item.operation,
                        color = Color.Gray,
                        fontSize = 14.sp
                    )

                    Text(
                        text = item.result,
                        color = Color.White,
                        fontSize = 24.sp
                    )
                }
            }
        }
    }
}
@Preview
@Composable
fun test(){
    val navController = rememberNavController()
    HistoryView(
        navController = navController,
        onItemClick = {_, _ -> }) // Para la preview no necesitamos hacer nada cuando se clickea un item, así que pasamos una lambda vacía.
}

