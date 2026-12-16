package ao.co.isptec.aplm.lab3p2.ui.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CalculatorScreen(
    calculatorViewModel: CalculatorViewModel = viewModel(),
    modifier: Modifier = Modifier
) {

    val uiState by calculatorViewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.padding(16.dp).verticalScroll(rememberScrollState()).imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),


    ) {
        OutlinedTextField(
            value = uiState.a,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            onValueChange = calculatorViewModel::onAChange,
            label = { Text("Value A") }
        )
        OutlinedTextField(
            value = uiState.b,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            onValueChange = calculatorViewModel::onBChange,
            label = { Text("Value B") }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { calculatorViewModel.calculate("+") }) {
                Text("+")
            }
            Button(onClick = { calculatorViewModel.calculate("-") }) {
                Text("-")
            }
            Button(onClick = { calculatorViewModel.calculate("*") }) {
                Text("*")
            }
            Button(onClick = { calculatorViewModel.calculate("/") }) {
                Text("÷")
            }
        }

        Text("Result: ${uiState.result}")
    }
}

