package ao.co.isptec.aplm.lab3p2.ui.calculator

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CalculatorViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onAChange(a: String) {
        _uiState.value = _uiState.value.copy(a = a)
    }

    fun onBChange(b: String) {
        _uiState.value = _uiState.value.copy(b = b)
    }

    fun onResultChange(result: String) {
        _uiState.value = _uiState.value.copy(result = result)
    }
    fun onOperationChange(operation: String) {
        _uiState.value = _uiState.value.copy(operation = operation)
    }
    fun calculate(operation: String) {
        val a = _uiState.value.a.toDoubleOrNull() ?: 0.0
        val b = _uiState.value.b.toDoubleOrNull() ?: 0.0
        val result = when (operation) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> if(b != 0.0) a / b else Double.NaN
            else -> 0.0
        }
        _uiState.value = _uiState.value.copy(result = result.toString())

    }
}