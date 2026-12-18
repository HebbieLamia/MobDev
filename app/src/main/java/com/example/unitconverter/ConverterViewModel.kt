package com.example.unitconverter

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

class ConverterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ConverterUiState())
    val uiState: StateFlow<ConverterUiState> = _uiState.asStateFlow()

    fun onEvent(event: ConverterEvent) {
        when (event) {
            is ConverterEvent.OnCategorySelected -> {
                _uiState.update { it.copy(selectedCategory = event.category, isSwapped = false) }
                calculate()
            }
            is ConverterEvent.OnInputChanged -> {
                _uiState.update { it.copy(inputValue = event.value) }
                calculate()
            }
            ConverterEvent.OnSwapUnits -> {
                _uiState.update { it.copy(isSwapped = !it.isSwapped) }
                calculate()
            }
        }
    }

    private fun calculate() {
        val state = _uiState.value
        val raw = state.inputValue.trim().replace(',', '.')

        if (raw.isEmpty()) {
            _uiState.update { it.copy(result = null, errorMessage = null) }
            return
        }

        val number = raw.toDoubleOrNull()
        if (number == null) {
            _uiState.update { it.copy(result = null, errorMessage = "Введите корректное число") }
            return
        }

        val converted = when (state.selectedCategory) {
            Category.TEMPERATURE -> if (!state.isSwapped) (number * 9 / 5) + 32 else (number - 32) * 5 / 9
            Category.LENGTH -> if (!state.isSwapped) number * 0.621371 else number / 0.621371
            Category.MASS -> if (!state.isSwapped) number * 2.20462 else number / 2.20462
        }

        val formatted = String.format(Locale.US, "%.2f", converted)
        _uiState.update { it.copy(result = "$formatted ${state.toUnit}", errorMessage = null) }
    }
}

