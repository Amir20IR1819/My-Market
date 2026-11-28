package com.goldmarket.app.ui.screens.archive

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.goldmarket.app.util.DateUtils
import com.goldmarket.app.util.DateType
import com.goldmarket.app.util.PriceFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesArchiveScreen(
    navController: NavController,
    viewModel: SalesArchiveViewModel = viewModel(factory = SalesArchiveViewModel.Factory)
) {
    val invoices by viewModel.invoices.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("بایگانی فروش", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "بازگشت")
                    }
                }
            )
        }
    ) { padding ->
        if (invoices.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("هنوز فاکتوری ثبت نشده", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(invoices) { invoice ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(invoice.invoiceNumber, fontWeight = FontWeight.Bold)
                                Text(
                                    PriceFormatter.formatWithToman(invoice.finalAmount),
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (!invoice.customerName.isNullOrBlank()) {
                                Text("مشتری: ${invoice.customerName}", fontSize = 13.sp)
                            }
                            Text(
                                DateUtils.format(invoice.createdAt, DateType.SHAMSI),
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            if (invoice.discount > 0) {
                                Text("تخفیف: ${PriceFormatter.formatWithToman(invoice.discount)}", fontSize = 12.sp, color = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }
}
