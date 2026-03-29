package com.utp.ioscalculator.calculator

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.utp.ioscalculator.history.HistoryModel
import com.utp.ioscalculator.navigation.SavedState

class CalculatorViewModel: ViewModel() {

    private val model = CalculatorModel()
    val operationText = mutableStateOf("")
    val result = mutableStateOf("0")
    var contentResult = mutableListOf("0")
    private var isCalculated = false

    fun showContent() {
        result.value = if (contentResult.isNotEmpty()) {
            contentResult.joinToString("").replace(".", ",")
        } else {
            "0"
        }
    }

    private fun isOperator(s: String): Boolean = s == "÷" || s == "x" || s == "-" || s == "+" || s == "%"

    fun manageClickButtons(valueButton: String) {
        if (valueButton.isEmpty()) return

        if (result.value == "Error") {
            contentResult.clear()
            if (valueButton == "AC") {
                contentResult.add("0")
                isCalculated = false
                showContent()
                return
            }
            // Si no es AC, limpiamos y dejamos que el flujo siga para añadir el nuevo número
        }

        when (valueButton) {
            "AC" -> {
                contentResult.clear()
                contentResult.add("0")
                operationText.value = ""
                isCalculated = false
            }
            "" ->{
                // Por Ahora no deveria hacer nada el convertidor
                println("Cambio de modo Presionado")
            }
            "⁺/₋" -> {
                val lastIndex = contentResult.size - 1
                if (lastIndex >= 0) {
                    val last = contentResult[lastIndex]
                    if (!isOperator(last)) {
                        val currentVal = last.toDoubleOrNull() ?: 0.0
                        if (currentVal != 0.0) {
                            val toggled = if (last.startsWith("-")) last.substring(1) else "-$last"
                            contentResult[lastIndex] = toggled
                        }
                    }
                }
                isCalculated = false
            }
            "÷", "x", "-", "+" -> {
                val last = contentResult.lastOrNull()
                if (last != null) {
                    if (isOperator(last)) {
                        // pa evitar lo del que el - remplace el signo en una * o /
                        if (valueButton == "-" && last != "-") {
                            contentResult.add("-")
                        } else { // reemplaza normalmente el operador
                            contentResult[contentResult.size - 1] = valueButton
                        }
                    } else {
                        contentResult.add(valueButton)
                    }
                }
                isCalculated = false
            }
            "%" -> {
                val lastIndex = contentResult.size - 1
                if (lastIndex >= 0 && !isOperator(contentResult[lastIndex])) {
                    val lastNumberStr = contentResult[lastIndex].replace(",", ".")
                    val currentVal = lastNumberStr.toDoubleOrNull() ?: 0.0

                    // REGLA DE ORO: ¿Hay un número y un operador antes? (ej: "2", "-")
                    if (contentResult.size >= 3) {
                        val previousNumber = contentResult[lastIndex - 2].replace(",", ".").toDoubleOrNull() ?: 0.0
                        // Calculamos el porcentaje relativo
                        val relativePercent = (previousNumber * currentVal) / 100
                        contentResult[lastIndex] = relativePercent.toString()
                    } else {
                        // Si es un número solo (ej: "45%"), solo dividimos por 100
                        val absolutePercent = currentVal / 100
                        contentResult[lastIndex] = absolutePercent.toString()
                    }
                }
            }
            "=" -> {
                calculateResult()
            }
            "," -> {
                if (isCalculated) {
                    contentResult.clear()
                    contentResult.add("0.")
                    isCalculated = false
                } else {
                    val lastIndex = contentResult.size - 1
                    if (lastIndex >= 0) {
                        val last = contentResult[lastIndex]
                        if (!isOperator(last)) {
                            if (!last.contains(".")) {
                                contentResult[lastIndex] = "$last."
                            }
                        } else {
                            contentResult.add("0.")
                        }
                    } else {
                        contentResult.add("0.")
                    }
                }
            }
            else -> { // Digits
                if (isCalculated) {
                    contentResult.clear()
                    contentResult.add(valueButton)
                    isCalculated = false
                } else {
                    val lastIndex = contentResult.size - 1
                    if (lastIndex < 0 || isOperator(contentResult[lastIndex])) {
                        contentResult.add(valueButton)
                    } else {
                        val last = contentResult[lastIndex]
                        if (last == "0") {
                            contentResult[lastIndex] = valueButton
                        } else {
                            contentResult[lastIndex] = last + valueButton
                        }
                    }
                }
            }
        }
        showContent()
    }

    fun calculateResult() {
        // 1. Limpieza: Si el usuario pulsa "=" y lo último es un operador (ej: "5 +"), lo quitamos.
        if (contentResult.isNotEmpty() && isOperator(contentResult.last())) {
            contentResult.removeAt(contentResult.size - 1)
        }

        // 2. Validación: Necesitamos al menos un número, un operador y otro número.
        if (contentResult.size < 3) return

        try {
            // Iniciamos con el primer número (cambiando coma por punto para el Double)
            var currentTotal = contentResult[0].replace(",", ".").toDoubleOrNull() ?: 0.0

            var i = 1
            while (i < contentResult.size - 1) {
                val operator = contentResult[i]
                // Verificamos si el siguiente número es negativo (ej: "5 + -3")
                val isNegative = contentResult[i + 1] == "-"
                val nextNumStr = if (isNegative && i + 2 < contentResult.size) {
                    "-" + contentResult[i + 2]
                } else {
                    contentResult[i + 1]
                }
                // Convertimos el siguiente número a Double, manejando la coma decimal
                val nextNum = nextNumStr.replace(",", ".").toDoubleOrNull() ?: 0.0

                currentTotal = when (operator) {
                    "+" -> model.add(currentTotal, nextNum)
                    "-" -> model.subtract(currentTotal, nextNum)
                    "x" -> model.multiply(currentTotal, nextNum)
                    "÷" -> {
                        if (nextNum == 0.0) throw ArithmeticException("DivByZero")
                        model.divide(currentTotal, nextNum)
                    }
                    else -> currentTotal
                }
                i += if (isNegative) 3 else 2 // Si el siguiente número es negativo, saltamos 3 (operador, "-", número), sino saltamos 2 (operador, número)
            }

            // 2.5 Guardamos la operación completa y el resultado en el historial
            val operation = contentResult.joinToString(" ")
            val result = formatResult(currentTotal)

            // Actualizamos el estado para mostrar la operación y el resultado en la pantalla
            operationText.value = operation
            // Guardamos en el historial
            HistoryModel.addOperation(operation, result)

            // 3. Éxito: Limpiamos la lista y guardamos el resultado formateado
            contentResult.clear()
            contentResult.add(formatResult(currentTotal))
            isCalculated = true

        } catch (e: Exception) {
            // 4. Error: Si algo falla (como dividir por cero), mostramos "Error"
            contentResult.clear()
            contentResult.add("Error")
            isCalculated = true
        }
        showContent()
    }

    // Función auxiliar para que el número se vea limpio (sin .0 innecesario)
    private fun formatResult(value: Double): String {
        return if (value % 1 == 0.0) {
            value.toLong().toString()
        } else {
            // Limitamos decimales para que no se salga de la pantalla
            "%.8f".format(value).trimEnd('0').trimEnd('.', ',')
        }
    }

    fun add(num1: String?, num2: String?): String {
        val n1 = num1?.toDoubleOrNull() ?: 0.0
        val n2 = num2?.toDoubleOrNull() ?: 0.0
        return model.add(n1, n2).toString()
    }

    fun subtract(num1: String?, num2: String?): String {
        val n1 = num1?.toDoubleOrNull() ?: 0.0
        val n2 = num2?.toDoubleOrNull() ?: 0.0
        return model.subtract(n1, n2).toString()
    }

    fun multiply(num1: String?, num2: String?): String {
        val n1 = num1?.toDoubleOrNull() ?: 0.0
        val n2 = num2?.toDoubleOrNull() ?: 0.0
        return model.multiply(n1, n2).toString()
    }

    fun divide(num1: String?, num2: String?): String {
        val n1 = num1?.toDoubleOrNull() ?: 0.0
        val n2 = num2?.toDoubleOrNull() ?: 0.0
        return if (n2 != 0.0) {
            model.divide(n1, n2).toString()
        } else {
            "Sin definir"
        }
    }

    fun loadFromHistory() {
        SavedState.operation?.let { op ->
            val res = SavedState.result // El resultado también lo guardamos en el estado compartido para mostrarlo al cargar la operación desde el historial

            // operación va a la caja pequeña
            operationText.value = op

            // resultado va a la caja grande
            contentResult.clear()
            contentResult.add(res ?: "0")

            isCalculated = true // para que al cargar desde el historial, si el usuario empieza a escribir un número, se reemplace el resultado
            showContent()

            // limpiamos estado compartido
            SavedState.operation = null
            SavedState.result = null
        }
    }
}
