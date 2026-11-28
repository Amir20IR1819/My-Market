package com.goldmarket.app.ui.screens.calculator

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.goldmarket.app.ui.theme.GoldPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(navController: NavController) {
    var display by remember { mutableStateOf("0") }
    var operand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var newInput by remember { mutableStateOf(true) }

    fun onNumber(num: String) {
        if (newInput) {
            display = num
            newInput = false
        } else {
            if (display == "0") display = num else display += num
        }
    }

    fun onOperator(op: String) {
        val current = display.toDoubleOrNull() ?: 0.0
        if (operand != null && pendingOp != null && !newInput) {
            val result = when (pendingOp) {
                "+" -> operand!! + current
                "-" -> operand!! - current
                "×" -> operand!! * current
                "÷" -> if (current != 0.0) operand!! / current else 0.0
                else -> current
            }
            display = if (result % 1.0 == 0.0) result.toLong().toString() else result.toString()
            operand = result
        } else {
            operand = current
        }
        pendingOp = op
        newInput = true
    }

    fun onEquals() {
        onOperator("=")
        pendingOp = null
        operand = null
        newInput = true
    }

    fun onClear() {
        display = "0"
        operand = null
        pendingOp = null
        newInput = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ماشین حساب", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
                    Text(
                        text = display,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.End
                    )
                }
            }

            val buttons = listOf(
                listOf("C", "÷", "×", "⌫"),
                listOf("7", "8", "9", "-"),
                listOf("4", "5", "6", "+"),
                listOf("1", "2", "3", "="),
                listOf("0", "00", ".", "=")
            )

            buttons.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { label ->
                        val isOp = label in listOf("+", "-", "×", "÷", "=", "C", "⌫")
                        Button(
                            onClick = {
                                when (label) {
                                    "C" -> onClear()
                                    "⌫" -> {
                                        display = if (display.length > 1) display.dropLast(1) else "0"
                                    }
                                    in listOf("+", "-", "×", "÷") -> onOperator(label)
                                    "=" -> onEquals()
                                    else -> onNumber(label)
                                }
                            },
                            modifier = Modifier.weight(1f).height(64.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    label == "=" || label == "C" -> GoldPrimary
                                    isOp -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                contentColor = if (label == "=" || label == "C") Color.Black else MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text(label, fontSize = 22.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}
