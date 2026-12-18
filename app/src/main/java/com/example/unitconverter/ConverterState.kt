package com.example.unitconverter

enum class Category(val title: String, val unitA: String, val unitB: String) {
    TEMPERATURE("Температура", "°C", "°F"),
    LENGTH("Длина", "км", "мили"),
    MASS("Масса", "кг", "фунты")
}

data class ConverterUiState(
    val selectedCategory: Category = Category.TEMPERATURE,
    val inputValue: String = "",
    val isSwapped: Boolean = false,
    val result: String? = null,
    val errorMessage: String? = null
) {
    val fromUnit: String get() = if (isSwapped) selectedCategory.unitB else selectedCategory.unitA
    val toUnit: String get() = if (isSwapped) selectedCategory.unitA else selectedCategory.unitB
}

sealed interface ConverterEvent {
    data class OnCategorySelected(val category: Category) : ConverterEvent
    data class OnInputChanged(val value: String) : ConverterEvent
    data object OnSwapUnits : ConverterEvent
}

