package com.goldmarket.app.ui.screens.invoice

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.goldmarket.app.data.model.Product
import com.goldmarket.app.ui.theme.GoldPrimary
import com.goldmarket.app.util.PriceFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceScreen(
    navController: NavController,
    viewModel: InvoiceViewModel = viewModel(factory = InvoiceViewModel.Factory)
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val customerName by viewModel.customerName.collectAsState()
    val discount by viewModel.discount.collectAsState()
    val freeAmount by viewModel.freeAmount.collectAsState()
    val totalAmount by viewModel.totalAmount.collectAsState()
    val finalAmount by viewModel.finalAmount.collectAsState()

    var showSearch by remember { mutableStateOf(false) }
    var showDiscountDialog by remember { mutableStateOf(false) }
    var showFreeAmountDialog by remember { mutableStateOf(false) }
    var showCustomerDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("فاکتور فروش", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                actions = {
                    IconButton(onClick = { showSearch = !showSearch }) {
                        Icon(Icons.Default.Search, contentDescription = "جستجو کالا")
                    }
                    IconButton(onClick = { showCustomerDialog = true }) {
                        Icon(Icons.Default.Person, contentDescription = "نام مشتری")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // خلاصه مبالغ
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("جمع کل:")
                        Text(PriceFormatter.formatWithToman(totalAmount), fontWeight = FontWeight.Medium)
                    }
                    if (discount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("تخفیف:", color = Color(0xFFE53935))
                            Text("- ${PriceFormatter.formatWithToman(discount)}", color = Color(0xFFE53935))
                        }
                    }
                    if (freeAmount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("مبلغ آزاد:")
                            Text(PriceFormatter.formatWithToman(freeAmount))
                        }
                    }
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("مبلغ نهایی:", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            PriceFormatter.formatWithToman(finalAmount),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF2E7D32)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDiscountDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("تخفیف")
                        }
                        OutlinedButton(
                            onClick = { showFreeAmountDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("مبلغ آزاد")
                        }
                        Button(
                            onClick = {
                                viewModel.saveInvoice {
                                    showSuccessDialog = true
                                }
                            },
                            modifier = Modifier.weight(1.5f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = Color.Black
                            ),
                            enabled = cartItems.isNotEmpty()
                        ) {
                            Text("ثبت فاکتور", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // نوار جستجو
            AnimatedVisibility(visible = showSearch) {
                Column {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        placeholder = { Text("نام یا بارکد کالا...") },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (searchResults.isNotEmpty()) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                                .padding(horizontal = 16.dp)
                        ) {
                            items(searchResults) { product ->
                                ListItem(
                                    headlineContent = { Text(product.name) },
                                    supportingContent = {
                                        Text(PriceFormatter.formatWithToman(product.priceSingle))
                                    },
                                    modifier = Modifier.clickable {
                                        viewModel.addToCart(product)
                                        viewModel.onSearchQueryChange("")
                                        showSearch = false
                                    }
                                )
                                Divider()
                            }
                        }
                    }
                }
            }

            // لیست سبد خرید
            if (cartItems.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("سبد خرید خالی است", color = Color.Gray)
                        Text("از جستجو کالا اضافه کنید", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cartItems, key = { it.product.id }) { item ->
                        CartItemRow(
                            item = item,
                            onQuantityChange = { viewModel.updateQuantity(item.product.id, it) },
                            onRemove = { viewModel.removeFromCart(item.product.id) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(120.dp)) }
                }
            }
        }
    }

    // دیالوگ تخفیف
    if (showDiscountDialog) {
        var discountText by remember { mutableStateOf(discount.toString()) }
        AlertDialog(
            onDismissRequest = { showDiscountDialog = false },
            title = { Text("اعمال تخفیف") },
            text = {
                OutlinedTextField(
                    value = discountText,
                    onValueChange = { discountText = it.filter { c -> c.isDigit() } },
                    label = { Text("مبلغ تخفیف (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setDiscount(discountText.toLongOrNull() ?: 0L)
                    showDiscountDialog = false
                }) { Text("اعمال") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscountDialog = false }) { Text("انصراف") }
            }
        )
    }

    // دیالوگ مبلغ آزاد
    if (showFreeAmountDialog) {
        var freeText by remember { mutableStateOf(freeAmount.toString()) }
        AlertDialog(
            onDismissRequest = { showFreeAmountDialog = false },
            title = { Text("مبلغ آزاد") },
            text = {
                OutlinedTextField(
                    value = freeText,
                    onValueChange = { freeText = it.filter { c -> c.isDigit() } },
                    label = { Text("مبلغ آزاد (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setFreeAmount(freeText.toLongOrNull() ?: 0L)
                    showFreeAmountDialog = false
                }) { Text("اعمال") }
            },
            dismissButton = {
                TextButton(onClick = { showFreeAmountDialog = false }) { Text("انصراف") }
            }
        )
    }

    // دیالوگ نام مشتری
    if (showCustomerDialog) {
        var nameText by remember { mutableStateOf(customerName) }
        AlertDialog(
            onDismissRequest = { showCustomerDialog = false },
            title = { Text("نام مشتری") },
            text = {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("نام مشتری (اختیاری)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setCustomerName(nameText)
                    showCustomerDialog = false
                }) { Text("تأیید") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomerDialog = false }) { Text("انصراف") }
            }
        )
    }

    // دیالوگ موفقیت
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                viewModel.clearCart()
            },
            title = { Text("فاکتور ثبت شد") },
            text = { Text("فاکتور با موفقیت ذخیره شد.") },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    viewModel.clearCart()
                }) { Text("باشه") }
            }
        )
    }
}

@Composable
fun CartItemRow(
    item: CartItem,
    onQuantityChange: (Double) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.product.name, fontWeight = FontWeight.Medium)
                Text(
                    PriceFormatter.formatWithToman(item.unitPrice),
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Text(
                    "جمع: ${PriceFormatter.formatWithToman(item.totalPrice)}",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            }

            // کنترل تعداد
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    if (item.quantity > 1) onQuantityChange(item.quantity - 1)
                    else onRemove()
                }) {
                    Icon(Icons.Default.Remove, contentDescription = null)
                }
                Text(
                    text = item.quantity.toInt().toString(),
                    modifier = Modifier.width(32.dp),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { onQuantityChange(item.quantity + 1) }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }

            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Red)
            }
        }
    }
}
