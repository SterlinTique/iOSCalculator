package com.utp.ioscalculator.history

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class HistoryViewModel : ViewModel() {

    // Estado observable (lista que usa la UI)
    var history = mutableStateOf(listOf<HistoryItem>()) // Inicialmente vacía, pero se llenará con el contenido de HistoryModel
    var isEditing = mutableStateOf(false) // Para controlar el modo de edición
    var selectedItems = mutableStateOf(setOf<Int>()) // Para almacenar los índices de los elementos seleccionados

    init {
        // Carga inicial del historial
        history.value = HistoryModel.historyList.toList()
    }

    // Actualiza la lista (importante para refrescar UI)
    fun updateHistory() {
        history.value = HistoryModel.historyList.toList()
    }

    fun toggleEdit() { // Cambia entre modo edición y modo normal
        isEditing.value = !isEditing.value // Cambia el estado de edición
        selectedItems.value = emptySet() // Limpia la selección al cambiar de modo
    }

    fun toggleSelection(id: Int) { // Agrega o quita un elemento de la selección
        val current = selectedItems.value.toMutableSet() // Para modificar el set, lo convertimos a mutableSet

        if (current.contains(id)) { // Si ya está seleccionado, lo deseleccionamos
            current.remove(id)
        } else {
            current.add(id)
        }

        selectedItems.value = current // Actualizamos el estado con el nuevo set
    }

    // Elimina los elementos seleccionados o todo el historial si no hay selección
    fun deleteSelectedOrAll() {
        if (selectedItems.value.isEmpty()) {
            HistoryModel.clearHistory()
        } else {
            HistoryModel.deleteByIds(selectedItems.value.toList())
        }

        updateHistory()
        selectedItems.value = emptySet()
        isEditing.value = false // asi volvemos al modo normal después de eliminar
    }
}