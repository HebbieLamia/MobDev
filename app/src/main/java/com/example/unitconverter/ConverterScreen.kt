package com.example.unitconverter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ConverterScreen(
    viewModel: ConverterViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    ConverterContent(
        state = state,
        onEvent = viewModel::onEvent
    )
}

@Composable
fun ConverterContent(
    state: ConverterUiState,
    onEvent: (ConverterEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Конвертер величин",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Category.entries.forEach { category ->
                FilterChip(
                    selected = state.selectedCategory == category,
                    onClick = { onEvent(ConverterEvent.OnCategorySelected(category)) },
                    label = { Text(category.title, fontSize = 13.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        OutlinedTextField(
            value = state.inputValue,
            onValueChange = { onEvent(ConverterEvent.OnInputChanged(it)) },
            label = { Text("Значение (${state.fromUnit})") },
            isError = state.errorMessage != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Перевод: ${state.fromUnit} ➔ ${state.toUnit}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            OutlinedButton(
                onClick = { onEvent(ConverterEvent.OnSwapUnits) }
            ) {
                Text("⇄ Поменять", fontSize = 14.sp)
            }
        }

        ResultCard(
            result = state.result,
            errorMessage = state.errorMessage
        )
    }
}

@Composable
fun ResultCard(
    result: String?,
    errorMessage: String?
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(
                color = if (errorMessage != null) MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            errorMessage != null -> {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            result != null -> {
                Text(
                    text = result,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            else -> {
                Text(
                    text = "Введите число для расчёта",
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.6f),
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ConverterScreenPreview() {
    MaterialTheme {
        ConverterContent(
            state = ConverterUiState(
                selectedCategory = Category.TEMPERATURE,
                inputValue = "25",
                result = "77.00 °F"
            ),
            onEvent = {}
        )
    }
}