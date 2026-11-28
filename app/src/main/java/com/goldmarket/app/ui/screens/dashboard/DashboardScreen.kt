
package com.goldmarket.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.goldmarket.app.R
import com.goldmarket.app.ui.theme.GoldPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = viewModel()
) {
    val goldColor = Color(0xFFD4AF37)
    val darkColor = Color(0xFF121212)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "بازار طلا",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            navController.navigate("settings")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "تنظیمات"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF7F7F7)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Welcome Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = darkColor
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF1C1C1C),
                                        Color(0xFF3A3018),
                                        Color(0xFF121212)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(
                                    id = R.drawable.gold_logo
                                ),
                                contentDescription = "Gold Market Logo",
                                modifier = Modifier.size(90.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "به بازار طلا خوش آمدید",
                                color = goldColor,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "مدیریت هوشمند فروش و موجودی طلا",
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Menu Title
            item {
                Text(
                    text = "دسترسی سریع",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Menu Items
            items(
                items = dashboardMenuItems,
                key = { it.title }
            ) { menuItem ->

                MenuCard(
                    item = menuItem,
                    onClick = {
                        navController.navigate(menuItem.route)
                    }
                )
            }

            // Low Stock Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFE59B22),
                            modifier = Modifier.size(28.dp)
                        )

                        Spacer(modifier = Modifier.size(12.dp))

                        Column {
                            Text(
                                text = "هشدار موجودی",
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "موجودی کالاها را بررسی کنید",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class DashboardMenuItem(
    val title: String,
    val subtitle: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val dashboardMenuItems = listOf(
    DashboardMenuItem(
        title = "فروش سریع",
        subtitle = "ثبت فروش جدید",
        route = "quick_sale",
        icon = Icons.Default.ShoppingCart
    ),
    DashboardMenuItem(
        title = "کالاها",
        subtitle = "مدیریت محصولات و موجودی",
        route = "products",
        icon = Icons.Default.Inventory
    ),
    DashboardMenuItem(
        title = "دسته‌بندی",
        subtitle = "مدیریت دسته‌بندی کالاها",
        route = "categories",
        icon = Icons.Default.Category
    ),
    DashboardMenuItem(
        title = "بایگانی فروش",
        subtitle = "مشاهده فروش‌های ثبت‌شده",
        route = "sales_archive",
        icon = Icons.Default.Archive
    ),
    DashboardMenuItem(
        title = "بدهکاران",
        subtitle = "مدیریت حساب مشتریان",
        route = "debtors",
        icon = Icons.Default.People
    ),
    DashboardMenuItem(
        title = "ماشین حساب",
        subtitle = "محاسبات قیمت و وزن",
        route = "calculator",
        icon = Icons.Default.Calculate
    ),
    DashboardMenuItem(
        title = "اسکن بارکد",
        subtitle = "اسکن بارکد محصولات",
        route = "barcode_scanner",
        icon = Icons.Default.QrCodeScanner
    ),
    DashboardMenuItem(
        title = "تنظیمات",
        subtitle = "تنظیمات برنامه",
        route = "settings",
        icon = Icons.Default.Settings
    )
)

@Composable
private fun MenuCard(
    item: DashboardMenuItem,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        color = Color(0xFFF5E8BE),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = Color(0xFF9C791A),
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.size(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF222222),
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.subtitle,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
