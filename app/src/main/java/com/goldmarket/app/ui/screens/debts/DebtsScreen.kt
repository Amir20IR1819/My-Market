package com.goldmarket.app.ui.screens.debts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.goldmarket.app.data.model.Debt
import com.goldmarket.app.ui.theme.GoldPrimary
import com.goldmarket.app.util.DateUtils
import com.goldmarket.app.util.DateType
import com.goldmarket.app.util.PriceFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtsScreen(
    navController: NavController,
    viewModel: DebtsViewModel = viewModel(factory = DebtsViewModel.Factory)
) {
    val debts by viewModel.debts.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("بدهکاران", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "بازگشت")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = GoldPrimary,
                contentColor = Color.Black
            ) {
                Icon(Icons.Default.Add, contentDescription = "افزودن بدهکار")
            }
        }
    ) { padding ->
        if (debts.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("هیچ بدهکاری ثبت نشده", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(debts) { debt ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (debt.isSettled) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(debt.customerName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(
                                    PriceFormatter.formatWithToman(debt.amount),
                                    fontWeight = FontWeight.Bold,
                                    color = if (debt.isSettled) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                            if (!debt.description.isNullOrBlank()) {
                                Text(debt.description, fontSize = 13.sp, color = Color.Gray)
                            }
                            Text(DateUtils.format(debt.createdAt, DateType.SHAMSI), fontSize = 12.sp, color = Color.Gray)

                            if (!debt.isSettled) {
                                Spacer(Modifier.height(8.dp))
                                Row {
                                    TextButton(onClick = { viewModel.settleDebt(debt) }) {
                                        Icon(Icons.Default.Check, null, tint = Color(0xFF2E7D32))
                                        Spacer(Modifier.width(4.dp))
                                        Text("تسویه شد", color = Color(0xFF2E7D32))
                                    }
                                    TextButton(onClick = { viewModel.deleteDebt(debt) }) {
                                        Icon(Icons.Default.Delete, null, tint = Color.Red)
                                        Spacer(Modifier.width(4.dp))
                                        Text("حذف", color = Color.Red)
                                    }
                                }
                            } else {
                                Text("تسویه شده", color = Color(0xFF2E7D32), fontSize = 13.sp)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("ثبت بدهکار") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام مشتری") }, singleLine = true)
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it.filter { c -> c.isDigit() } },
                        label = { Text("مبلغ (تومان)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("توضیحات (اختیاری)") })
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank() && amount.isNotBlank()) {
                            viewModel.addDebt(name, amount.toLong(), description.ifBlank { null })
                            showAddDialog = false
                        }
                    }
                ) { Text("ثبت") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("انصراف") }
            }
        )
    }
}
