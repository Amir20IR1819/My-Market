
package com.goldmarket.app.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.goldmarket.app.R
import com.goldmarket.app.ui.navigation.Screen
import com.goldmarket.app.ui.theme.GoldPrimary
import com.goldmarket.app.util.PriceFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = viewModel()
) {
    val recentlyUpdated by viewModel.recentlyUpdated.collectAsState()
    val lowStock by viewModel.lowStock.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Gold Market",
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(
                        onClick = {
                            navController.navigate(Screen.Settings.route)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "تنظیمات"
                        )
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            // بنر خوش‌آمدگویی و لوگو
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Transparent
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFB8860B),
                                        Color(0xFFFFD700)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.gold_logo),
                                contentDescription = "Gold Market Logo",
                                modifier = Modifier.size(90.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "سلام، خوش اومدید",
                                color = Color.Black,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "سیستم مدیریت سوپرمارکت Gold Market",
                                color = Color.Black.copy(alpha = 0.8f),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // اعلان قیمت‌های جدید
            item {
                AnimatedVisibility(
                    visible = recentlyUpdated.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF3E0)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NewReleases,
                                    contentDescription = null,
                                    tint = Color(0xFFE65100)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(
                                    text = "قیمت‌های جدید",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE65100)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            recentlyUpdated.take(3).forEach { product ->
                                Text(
                                    text = "• ${product.name} → ${
                                        PriceFormatter.formatWithToman(product.priceSingle)
                                    }",
                                    fontSize = 13.sp,
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }
            }

            // عنوان منوی اصلی
            item {
                Text(
                    text = "منوی اصلی",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // کارت‌های منو
            item {
                val menuItems = listOf(
                    MenuItem(
                        "فروش سریع",
                        Icons.Rounded.PointOfSale,
                        Screen.Invoice.route,
                        Color(0xFF4CAF50)
                    ),
                    MenuItem(
                        "کالاها",
                        Icons.Rounded.Inventory2,
                        Screen.Products.route,
                        Color(0xFF2196F3)
                    ),
                    MenuItem(
                        "دسته‌بندی",
                        Icons.Rounded.Category,
                        Screen.Categories.route,
                        Color(0xFF9C27B0)
                    ),
                    MenuItem(
                        "بایگانی فروش",
                        Icons.Rounded.History,
                        Screen.SalesArchive.route,
                        Color(0xFF607D8B)
                    ),
                    MenuItem(
                        "بدهکاران",
                        Icons.Rounded.AccountBalanceWallet,
                        Screen.Debts.route,
                        Color(0xFFE91E63)
                    ),
                    MenuItem(
                        "ماشین حساب",
                        Icons.Rounded.Calculate,
                        Screen.Calculator.route,
                        Color(0xFFFF9800)
                    ),
                    MenuItem(
                        "اسکن بارکد",
                        Icons.Rounded.QrCodeScanner,
                        Screen.BarcodeScanner.route,
                        Color(0xFF00BCD4)
                    ),
                    MenuItem(
                        "تنظیمات",
                        Icons.Rounded.Settings,
                        Screen.Settings.route,
                        Color(0xFF795548)
                    )
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    menuItems.chunked(2).forEach { rowItems ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { menuItem ->

                                MenuCard(
                                    title = menuItem.title,
                                    icon = menuItem.icon,
                                    color = menuItem.color,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        navController.navigate(menuItem.route)
                                    }
                                )
                            }

                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // هشدار کمبود موجودی
            if (lowStock.isNotEmpty()) {

                item {
                    Text(
                        text = "هشدار کمبود موجودی",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFFC62828),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(lowStock.take(5)) { product ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBEE)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = Color(0xFFC62828)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = product.name,
                                    fontWeight = FontWeight.Medium
                                )

                                Text(
                                    text = "موجودی: ${product.stock}",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }

            // فاصله انتهای صفحه
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// کارت منوی داشبورد
@Composable
fun MenuCard(
    title: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(110.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontersically,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

// مدل آیتم منو
data class MenuItem(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val color: Color
)
