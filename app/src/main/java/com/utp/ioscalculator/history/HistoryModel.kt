package com.utp.ioscalculator.history

// Modelo que representa 1 operación del historial
data class HistoryItem(
    val id: Int,
    val operation: String, // Ej: "1+3*5" en una linea
    val result: String     // Ej: "16" y esta en otra linea :)
)

// Objeto singleton que guarda el historial
object HistoryModel {

    // Lista donde se guardan todas las operaciones
    val historyList = mutableListOf<HistoryItem>()
    private var currentId = 0 // Para asignar IDs únicos a cada operación

    // Función para agregar una operación
    fun addOperation(operation: String, result: String) {
        historyList.add(HistoryItem(currentId++, operation, result)) // Agrega un nuevo HistoryItem con ID único
    }

    // Función para limpiar historial
    fun clearHistory() {
        historyList.clear()
    }
    // Función para eliminar operaciones por ID
    fun deleteByIds(ids: List<Int>) {
        historyList.removeAll { it.id in ids }
    }

    // y yap
}

